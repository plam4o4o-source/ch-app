package org.chyavorec.app.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * AES-256-GCM с ключ, генериран и пазен в Android Keystore. Ключът не може да
 * бъде изваден от устройството; шифрованите данни са безполезни другаде.
 * Формат: [1 байт дължина на IV, при резервния ключ — с бит [SPARE_KEY_BIT]][IV][шифротекст+tag].
 *
 * Ключът НЕ се унищожава при изход: с него е шифрована и ръчно въведената карта
 * (secure/card.bin), която остава след изход от профила. Изтрива се заедно с данните
 * на приложението (при деинсталиране или „Изчисти данните“ от системата).
 *
 * Резервният ключ: Keystore не казва дали грешка при четене на ключа е временна, или ключът е мъртъв
 * завинаги. Затова при запис с неизползваем основен ключ той не се подменя (с него са шифровани и
 * другите файлове — членската сесия, картата), а се пише с резервния. Така новият вход винаги
 * презаписва нечетимия файл, а временната грешка не унищожава нищо.
 */
class KeystoreCipher(
    private val alias: String = "chyavorec_secure_store_v1",
    private val keys: KeySource = AndroidKeySource(),
) {
    private val spareAlias = alias + "_spare"

    /** Ключовете се взимат от Keystore веднъж (всяко четене е IPC към системната услуга). */
    private val cached = ConcurrentHashMap<String, SecretKey>()

    /** Основният ключ е отказал при запис, а резервният е успял — до края на процеса се пише с него. */
    @Volatile private var writeWithSpare = false

    fun encrypt(plain: ByteArray): ByteArray {
        if (writeWithSpare) return encryptWithSpare(plain)
        return try {
            encryptWith(alias, plain)
        } catch (e: Exception) {
            // Не успее ли и резервният, цялата услуга не отговаря — важна е първата грешка.
            runCatching { encryptWithSpare(plain) }.getOrElse { throw e }.also { writeWithSpare = true }
        }
    }

    /** Резервният ключ се подменя, ако не става, а Keystore създава нов: услугата работи, мъртъв е ключът. */
    private fun encryptWithSpare(plain: ByteArray): ByteArray = try {
        encryptWith(spareAlias, plain)
    } catch (_: Exception) {
        // Един по един: вторият не бива да подмени ключа, с който първият току-що е записал нещо.
        synchronized(this) { if (cached[spareAlias] == null) cached[spareAlias] = keys.create(spareAlias) }
        encryptWith(spareAlias, plain)
    }

    private fun encryptWith(alias: String, plain: ByteArray): ByteArray = usingKey(alias, create = true) { key ->
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val head = if (alias == spareAlias) iv.size or SPARE_KEY_BIT else iv.size
        byteArrayOf(head.toByte()) + iv + cipher.doFinal(plain)
    }

    fun decrypt(data: ByteArray): ByteArray {
        require(data.isNotEmpty()) { "corrupt" }
        val spare = data[0].toInt() and SPARE_KEY_BIT != 0
        val ivLen = data[0].toInt() and SPARE_KEY_BIT.inv()
        // AndroidKeyStore дава (и приема) само 12-байтов IV; друга дължина или шифротекст, по-къс
        // от tag-а, е повреден файл — нечетим завинаги ([isUnreadableForever]), а не временна грешка.
        require(ivLen == GCM_IV_BYTES && data.size >= 1 + ivLen + GCM_TAG_BYTES) { "corrupt" }
        val iv = data.copyOfRange(1, 1 + ivLen)
        return usingKey(if (spare) spareAlias else alias, create = false) { key ->
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BYTES * 8, iv))
            cipher.doFinal(data, 1 + ivLen, data.size - 1 - ivLen)
        }
    }

    /** След грешка ключът се взима наново от Keystore: запомненият може да сочи към спряла услуга. */
    private inline fun usingKey(alias: String, create: Boolean, block: (SecretKey) -> ByteArray): ByteArray {
        val key = key(alias, create)
        return try {
            block(key)
        } catch (e: Exception) {
            // Само отказалият: междувременно друг може вече да е сложил нов.
            cached.remove(alias, key)
            throw e
        }
    }

    /** Нов ключ се създава само за запис: при четене липсващият ключ значи, че данните са изгубени. */
    private fun key(alias: String, create: Boolean): SecretKey = cached[alias] ?: synchronized(this) {
        cached[alias]
            ?: (keys.find(alias) ?: if (create) keys.create(alias) else throw KeyLostException()).also { cached[alias] = it }
    }

    private companion object {
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_IV_BYTES = 12
        const val GCM_TAG_BYTES = 16
        const val SPARE_KEY_BIT = 0x40
    }
}

/** Keystore е отговорил, че ключът, с който са шифровани данните, не съществува. */
class KeyLostException : GeneralSecurityException("key not found")

/** Достъпът до ключовете — отделно, за да се изпробват грешките му и без Android Keystore. */
interface KeySource {
    /** `null` — такъв ключ няма (със сигурност); всяка друга пречка е изключение. */
    fun find(alias: String): SecretKey?
    /** Нов ключ; съществуващият със същото име се заменя. */
    fun create(alias: String): SecretKey
}

class AndroidKeySource : KeySource {
    /**
     * Keystore-ът се отваря едва при първото шифроване/дешифроване — създаването на обекта
     * (напр. с хранилищата на сесията при фоново събуждане) не стига до системната услуга.
     */
    private val keyStore: KeyStore by lazy { KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) } }

    /**
     * getKey, а не getEntry: от Android 12 getEntry връща `null` и когато услугата е върнала грешка
     * (AndroidKeyStoreSpi.engineContainsAlias) — тогава добрият ключ би бил заменен с нов и всичко,
     * шифровано с него, би станало нечетимо. getKey връща `null` само за KEY_NOT_FOUND.
     */
    override fun find(alias: String): SecretKey? = keyStore.getKey(alias, null) as? SecretKey

    override fun create(alias: String): SecretKey {
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
    }
}

/**
 * Шифрованите данни никога няма да се прочетат — само при ясно доказателство: грешен или сменен ключ
 * (AEAD tag), липсващ ([KeyLostException]) или обезсилен ключ, повреден файл (вкл. IV, различен от
 * 12 байта) или JSON (IllegalArgumentException, вкл. SerializationException).
 *
 * Всичко друго може да мине при следващия опит и файлът остава: временно недостъпна услуга на Keystore,
 * ProviderException, KeyStoreException, обвитите от нея InvalidKeyException/IllegalBlockSizeException, а и
 * UnrecoverableKeyException. Последното звучи като „завинаги“, но от Android 12 системата хвърля него за
 * почти всяка грешка при взимане на ключа, и за заета или рестартираща се услуга
 * (AndroidKeyStoreProvider.loadAndroidKeyStoreKeyFromKeystore) — затова не е доказателство.
 *
 * Наистина мъртъв ключ не оставя човека заклещен. Читателската сесия, нечетима няколко поредни
 * пускания на интерфейса (и поне 3 дни), се изтрива (AuthRepository.MAX_UNREADABLE_LAUNCHES,
 * MIN_UNREADABLE_SPAN_MS). Членската сесия, сесията на служителя и ръчно въведената карта нямат такъв
 * брояч: докато не се четат, екранът им е като без вход/карта, а новият вход или запис презаписва файла —
 * с резервния ключ, ако основният не става ([KeystoreCipher]).
 */
fun isUnreadableForever(e: Throwable): Boolean =
    e is AEADBadTagException || e is KeyLostException || e is KeyPermanentlyInvalidatedException || e is IllegalArgumentException

/** Абстракция за тестове (Robolectric няма Android Keystore). */
interface BytesCipher {
    fun encrypt(plain: ByteArray): ByteArray
    fun decrypt(data: ByteArray): ByteArray
}

class KeystoreBytesCipher(private val cipher: KeystoreCipher = KeystoreCipher()) : BytesCipher {
    override fun encrypt(plain: ByteArray) = cipher.encrypt(plain)
    override fun decrypt(data: ByteArray) = cipher.decrypt(data)
}
