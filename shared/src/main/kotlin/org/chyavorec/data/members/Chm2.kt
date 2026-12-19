package org.chyavorec.data.members

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/*
 * QR кодът на членската карта, версия 2 („CHM2:“) — проверката без интернет на телефона на служител.
 * Същият формат като в моста (site-yavorec, api/_lib/members/qr.js):
 *
 *   "CHM2:" + base64url( kid[4] | iv[12] | AES-256-GCM( JSON | подпис[64] ) | tag[16] ),  AAD = "CHM2|" + org
 *
 * Подписът е ECDSA P-256 / SHA-256 във вид IEEE P1363 (r‖s); частният ключ е само на сървъра.
 * Тук нищо не се записва в дневника — нито кодът, нито съдържанието му.
 */

/** Ключовете за проверка, които мостът дава на служителя (`keys` в отговора на вход/опресняване). */
@Serializable
data class VerifierKeys(
    /** Първите 4 байта на кода (hex) — кои ключове са ползвани. */
    val kid: String,
    /** AES-256 ключът, base64. */
    val encKey: String,
    /** Публичният ключ ECDSA P-256 (SPKI DER), base64. */
    val publicKey: String,
    val alg: String? = null,
)

/** Съдържанието на CHM2 кода — данните към момента [iat] (секунди). */
@Serializable
data class Chm2Payload(
    val v: Int,
    /** Кодът на организацията (напр. `yavorec`). */
    val o: String,
    /** `q` — жив код (минути), `p` — офлайн пропуск (дни). */
    val f: String,
    /** Членски номер. */
    val n: Long,
    /** Име. */
    val nm: String,
    /** Вид членство: `regular` | `supporting` | `collective`. */
    val k: String = "",
    /** 1 — активно членство. */
    val ac: Int = 0,
    /** Годината на вноса. */
    val y: Int = 0,
    /** 1 — вносът за [y] е платен. */
    val dp: Int = 0,
    val iat: Long,
    val exp: Long,
) {
    val live: Boolean get() = f == "q"
}

/** Защо кодът не е приет при проверката без интернет. */
enum class Chm2Error {
    /** Не е CHM2 код (друг QR, повреден текст). */
    FORMAT,
    /** Кодът е с други ключове (сменени на сървъра) — нужно е опресняване онлайн. */
    UNKNOWN_KEY,
    /** Шифърът не се отключва — подправен код или чужд ключ. */
    DECRYPT,
    /** Подписът не съвпада. */
    SIGNATURE,
    /** Съдържанието не е за тази организация или не е във версия 2. */
    PAYLOAD,
    /** Срокът на кода е минал. */
    EXPIRED,
}

sealed interface Chm2Result {
    data class Valid(val payload: Chm2Payload) : Chm2Result
    data class Rejected(val error: Chm2Error) : Chm2Result
}

object Chm2 {
    const val PREFIX = "CHM2:"
    private const val KID = 4
    private const val IV = 12
    private const val TAG = 16
    private const val SIG = 64
    /** kid + iv + подпис + tag + поне 2 байта JSON. */
    private const val MIN_RAW = KID + IV + SIG + TAG + 2
    private const val MAX_TEXT = 2000

    private val json = Json { ignoreUnknownKeys = true }

    /** Изглежда ли текстът като CHM2 код (без проверка на ключовете). */
    fun looksLike(text: String): Boolean = text.trim().startsWith(PREFIX)

    /**
     * Проверка без интернет: ключът ([keys]), шифърът, подписът, организацията ([org] — кодът ѝ в
     * адреса на моста, напр. `yavorec`) и срокът спрямо [nowSeconds].
     */
    fun verify(text: String, keys: VerifierKeys, org: String, nowSeconds: Long): Chm2Result {
        val t = text.trim()
        if (!t.startsWith(PREFIX) || t.length > MAX_TEXT) return Chm2Result.Rejected(Chm2Error.FORMAT)
        val raw = try {
            Base64.getUrlDecoder().decode(t.substring(PREFIX.length))
        } catch (_: IllegalArgumentException) {
            return Chm2Result.Rejected(Chm2Error.FORMAT)
        }
        if (raw.size < MIN_RAW) return Chm2Result.Rejected(Chm2Error.FORMAT)
        val kid = hexToBytes(keys.kid) ?: return Chm2Result.Rejected(Chm2Error.UNKNOWN_KEY)
        if (!MessageDigest.isEqual(raw.copyOfRange(0, KID), kid)) return Chm2Result.Rejected(Chm2Error.UNKNOWN_KEY)

        val inner = try {
            val key = Base64.getDecoder().decode(keys.encKey)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG * 8, raw, KID, IV))
            cipher.updateAAD("CHM2|$org".toByteArray(Charsets.UTF_8))
            // Шифърът и tag-ът заедно — както ги очаква Java.
            cipher.doFinal(raw, KID + IV, raw.size - KID - IV)
        } catch (_: GeneralSecurityException) {
            return Chm2Result.Rejected(Chm2Error.DECRYPT)
        } catch (_: IllegalArgumentException) {
            return Chm2Result.Rejected(Chm2Error.DECRYPT)
        }
        if (inner.size <= SIG) return Chm2Result.Rejected(Chm2Error.PAYLOAD)
        val plain = inner.copyOfRange(0, inner.size - SIG)
        val signature = inner.copyOfRange(inner.size - SIG, inner.size)

        val signed = try {
            val pub = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(Base64.getDecoder().decode(keys.publicKey)))
            Signature.getInstance("SHA256withECDSA").run {
                initVerify(pub)
                update(plain)
                verify(p1363ToDer(signature))
            }
        } catch (_: GeneralSecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
        if (!signed) return Chm2Result.Rejected(Chm2Error.SIGNATURE)

        val p = runCatching { json.decodeFromString(Chm2Payload.serializer(), String(plain, Charsets.UTF_8)) }.getOrNull()
            ?: return Chm2Result.Rejected(Chm2Error.PAYLOAD)
        if (p.v != 2 || p.o != org) return Chm2Result.Rejected(Chm2Error.PAYLOAD)
        if (p.exp < nowSeconds) return Chm2Result.Rejected(Chm2Error.EXPIRED)
        return Chm2Result.Valid(p)
    }

    /**
     * Подпис IEEE P1363 (r‖s, по 32 байта) → DER (SEQUENCE от две INTEGER), както го иска
     * `Signature` в Java: без излишни водещи нули и с водещ 0x00, ако старшият бит е 1.
     */
    fun p1363ToDer(sig: ByteArray): ByteArray {
        require(sig.size % 2 == 0 && sig.isNotEmpty()) { "P1363 signature length" }
        val half = sig.size / 2
        val r = derInteger(sig.copyOfRange(0, half))
        val s = derInteger(sig.copyOfRange(half, sig.size))
        val body = r + s
        return derHeader(0x30, body.size) + body
    }

    private fun derInteger(value: ByteArray): ByteArray {
        var start = 0
        while (start < value.size - 1 && value[start] == 0.toByte()) start++
        var v = value.copyOfRange(start, value.size)
        if (v[0].toInt() and 0x80 != 0) v = byteArrayOf(0) + v
        return derHeader(0x02, v.size) + v
    }

    private fun derHeader(tag: Int, length: Int): ByteArray = when {
        length < 0x80 -> byteArrayOf(tag.toByte(), length.toByte())
        length <= 0xFF -> byteArrayOf(tag.toByte(), 0x81.toByte(), length.toByte())
        else -> byteArrayOf(tag.toByte(), 0x82.toByte(), (length shr 8).toByte(), length.toByte())
    }

    private fun hexToBytes(hex: String): ByteArray? {
        if (hex.length != KID * 2) return null
        return ByteArray(KID) { i ->
            val hi = Character.digit(hex[2 * i], 16)
            val lo = Character.digit(hex[2 * i + 1], 16)
            if (hi < 0 || lo < 0) return null
            ((hi shl 4) or lo).toByte()
        }
    }
}
