package org.chyavorec.app.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.chyavorec.app.data.security.BytesCipher
import org.chyavorec.app.data.security.isUnreadableForever
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.logFailure
import org.chyavorec.data.repository.UnreadableLaunches
import org.chyavorec.data.repository.UnreadableSessionCounter
import org.chyavorec.domain.model.AuthSession
import org.chyavorec.domain.model.SelfDeclaredCard
import org.chyavorec.domain.repository.SelfCardStore
import org.chyavorec.domain.repository.SessionStore
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

private val json = Json { ignoreUnknownKeys = true }

/**
 * Сесията (токени) — шифрована с ключ от Android Keystore в частната папка на
 * приложението. Паролата НЕ се пази никъде. При „не ме помни“ сесията живее
 * само в паметта до затваряне на приложението.
 */
class SecureSessionStore(
    private val file: File,
    private val cipher: BytesCipher,
    /** Изчакването преди втория опит при временна грешка (тестовете подават 0). */
    private val retryDelayMs: Long = 300,
    /** Най-малко толкова между опитите за запис на сесия, която още е само в паметта ([save]). */
    private val rewriteDelayMs: Long = 30_000,
) : SessionStore {
    @Volatile private var memory: AuthSession? = null
    /** Последното четене е спряло на временна грешка (файлът е запазен). */
    @Volatile private var transientFailure = false
    @Volatile private var lost = false

    /** Записът, повторният запис и изтриването — едно наведнъж: закъснял запис не връща сесията след изход. */
    private val writeLock = Mutex()
    /** Сесията трябва да е на диска („запомни ме“), но записът ѝ не е успял — само в паметта е. */
    @Volatile private var unsaved = false
    @Volatile private var lastWriteNanos = 0L

    /** Едно четене наведнъж: останалите изчакват него и вземат резултата му (вж. [load]). */
    private val loadLock = Mutex()
    @Volatile private var loadsDone = 0
    @Volatile private var lastLoad: AuthSession? = null

    /**
     * Старт на процеса: сесията се иска едновременно от няколко места (възстановяване, „Начало“,
     * заеманията, съобщенията, уиджетът). Четенето е едно (файл + Keystore, при временна грешка
     * — и своето изчакване); който е чакал, докато то тече, взема резултата му, а не започва ново.
     * Последователно извикване (след приключилото) чете наново — както преди.
     */
    override suspend fun load(): AuthSession? {
        memory?.let {
            if (!unsaved) return it
            rewrite()
            return memory
        }
        val ticket = loadsDone
        return loadLock.withLock {
            // Докато сме чакали, друго четене е приключило — неговият резултат (save/clear го опресняват).
            if (loadsDone != ticket) return@withLock memory ?: lastLoad
            memory?.let { return@withLock it }
            val result = readFromDisk()
            lastLoad = result
            loadsDone++
            result
        }
    }

    private suspend fun readFromDisk(): AuthSession? {
        return withContext(Dispatchers.IO) {
            if (!file.exists()) {
                transientFailure = false
                return@withContext null
            }
            // Нечетима завинаги сесия (сменен ключ, повреден файл) = изход; временна грешка на
            // Keystore — още един опит, после без сесия сега, но файлът остава (без изход от
            // профила — при следващото четене се опитва отново). Причината — в локалния дневник.
            var result = read()
            if (result.exceptionOrNull()?.let { !isUnreadableForever(it) } == true) {
                delay(retryDelayMs)
                result = read()
            }
            result.logFailure("auth.session-store")
            val error = result.exceptionOrNull()
            transientFailure = error != null && !isUnreadableForever(error)
            if (error != null && !transientFailure) {
                lost = true
                file.delete()
            }
            result.getOrNull()?.also { memory = it }
        }
    }

    private fun read(): Result<AuthSession> =
        runCatching { json.decodeFromString(AuthSession.serializer(), String(cipher.decrypt(file.readBytes()))) }

    override suspend fun unreadableNow(): Boolean = transientFailure && withContext(Dispatchers.IO) { file.exists() }

    override suspend fun lost(): Boolean = lost

    /**
     * Сесията важи веднага в този процес, дори записът на диска да не успее (пълен диск, Keystore не
     * отговаря): сървърът вече я е издал, а старият refresh токен може да е изхарчен — отказът би
     * оставил човека без вход заради файл. Затова грешката е само в дневника, а [load] опитва
     * записа отново ([rewrite]), докато успее.
     *
     * Ако процесът спре преди това: след подновяване на диска е предишната сесия на същия читател —
     * остава, защото може още да важи (мостът може да не сменя refresh токена), а ако не важи, сървърът
     * я отказва и екранът казва „Сесията е изтекла“. Файл, който не е със сигурност на същия читател,
     * се изтрива — следващото пускане не бива да отвори чужд профил.
     */
    override suspend fun save(session: AuthSession, persist: Boolean) = writeLock.withLock {
        val sameReader = memory?.readerId == session.readerId
        memory = session
        lastLoad = session
        transientFailure = false
        lost = false
        unsaved = persist
        withContext(Dispatchers.IO) {
            if (persist) write(session)
            if (!persist || (unsaved && !sameReader)) file.deleteWithTemp()
        }
    }

    private fun write(session: AuthSession) {
        lastWriteNanos = System.nanoTime()
        runCatching { file.writeAtomically(cipher.encrypt(json.encodeToString(AuthSession.serializer(), session).toByteArray())) }
            .logFailure("auth.session-store")
            .onSuccess { unsaved = false }
    }

    /** Нов опит за запис на сесията, която е само в паметта — най-много веднъж на [rewriteDelayMs]. */
    private suspend fun rewrite() = writeLock.withLock {
        val session = memory
        if (unsaved && session != null && System.nanoTime() - lastWriteNanos >= rewriteDelayMs * 1_000_000) {
            withContext(Dispatchers.IO) { write(session) }
        }
    }

    /** При вход е избрано „запомни ме“: файлът съществува или записът му още не е успял. */
    override suspend fun isPersisted(): Boolean = withContext(Dispatchers.IO) { unsaved || file.exists() }

    override suspend fun clear() = writeLock.withLock {
        memory = null
        lastLoad = null
        transientFailure = false
        lost = false
        unsaved = false
        withContext(Dispatchers.IO) { file.deleteWithTemp() }
    }
}

/**
 * Четене на малък шифрован файл ([SecureMemberSessionStore], [SecureVerifierSessionStore]). Нечетим завинаги
 * (сменен ключ, повреден) се изтрива; при временна грешка на Keystore — още един опит след [retryDelayMs], после
 * `null`, но файлът остава и [unreadableNow] казва, че вход ИМА. В дневника ([log]) — само видът на грешката:
 * съобщението на JSON грешка би съдържало част от токена.
 */
internal class SecureFileReader<T>(private val file: File, private val log: String, private val retryDelayMs: Long, private val decode: (ByteArray) -> T) {
    @Volatile private var transientFailure = false

    suspend fun read(): T? = withContext(Dispatchers.IO) {
        if (!file.exists()) {
            transientFailure = false
            return@withContext null
        }
        var result = runCatching { decode(file.readBytes()) }
        if (result.exceptionOrNull()?.let { !isUnreadableForever(it) } == true) {
            delay(retryDelayMs)
            result = runCatching { decode(file.readBytes()) }
        }
        val error = result.exceptionOrNull()
        if (error != null) Diagnostics.note(log, error.javaClass.name)
        transientFailure = error != null && !isUnreadableForever(error)
        if (error != null && !transientFailure) file.delete()
        result.getOrNull()
    }

    /** Файлът е тук, но последното четене е спряло на временна грешка. */
    suspend fun unreadableNow(): Boolean = transientFailure && withContext(Dispatchers.IO) { file.exists() }

    /** Нов запис или изтриване — предишната грешка вече не значи нищо. */
    fun forget() { transientFailure = false }
}

/**
 * Атомарен запис: временен файл до целевия, после преименуване — прекъснат запис (спрян процес, пълен
 * диск) не оставя повреден файл, а предишният остава цял. Грешката се хвърля, временният файл — не остава.
 */
internal fun File.writeAtomically(bytes: ByteArray) {
    parentFile?.mkdirs()
    val tmp = tempFile()
    try {
        FileOutputStream(tmp).use {
            it.write(bytes)
            // Без това след внезапно изключване преименуваният файл може да е празен.
            it.fd.sync()
        }
        if (!tmp.renameTo(this)) {
            delete()
            if (!tmp.renameTo(this)) throw IOException("rename failed")
        }
    } finally {
        tmp.delete()
    }
}

/** Файлът и недовършеният му запис ([writeAtomically]). */
internal fun File.deleteWithTemp() {
    delete()
    tempFile().delete()
}

private fun File.tempFile() = File(parentFile, "$name.tmp")

/**
 * Поредните пускания с временно нечетима сесия — малък файл до нея: броят и моментът на първото
 * (два реда с числа, без шифроване и без нищо от сесията — трябва да се чете и когато Keystore-ът
 * не отговаря). Нула — без файл; стар запис само с брой — моментът е неизвестен (0).
 */
class FileUnreadableSessionCounter(private val file: File) : UnreadableSessionCounter {
    override suspend fun load(): UnreadableLaunches = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext UnreadableLaunches()
        val lines = runCatching { file.readLines() }.getOrDefault(emptyList()).map { it.trim() }
        val count = lines.getOrNull(0)?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        if (count == 0) UnreadableLaunches()
        else UnreadableLaunches(count, lines.getOrNull(1)?.toLongOrNull()?.coerceAtLeast(0) ?: 0)
    }

    override suspend fun save(launches: UnreadableLaunches) {
        withContext(Dispatchers.IO) {
            if (launches.count <= 0) {
                file.delete()
            } else {
                file.parentFile?.mkdirs()
                file.writeText("${launches.count}\n${launches.firstAtMillis}")
            }
        }
    }
}

class SecureSelfCardStore(private val file: File, private val cipher: BytesCipher) : SelfCardStore {
    override suspend fun load(): SelfDeclaredCard? = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext null
        runCatching { json.decodeFromString(SelfDeclaredCard.serializer(), String(cipher.decrypt(file.readBytes()))) }
            .logFailure("card-store")
            .getOrElse { e -> if (isUnreadableForever(e)) file.delete(); null }
    }

    override suspend fun save(card: SelfDeclaredCard) = withContext(Dispatchers.IO) {
        file.writeAtomically(cipher.encrypt(json.encodeToString(SelfDeclaredCard.serializer(), card).toByteArray()))
    }

    override suspend fun clear() = withContext(Dispatchers.IO) { file.deleteWithTemp() }
}
