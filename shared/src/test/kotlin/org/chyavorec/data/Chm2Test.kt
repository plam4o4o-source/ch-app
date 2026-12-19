package org.chyavorec.data

import org.chyavorec.data.members.Chm2
import org.chyavorec.data.members.Chm2Error
import org.chyavorec.data.members.Chm2Result
import org.chyavorec.data.members.VerifierKeys
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * CHM2 кодът на членската карта без интернет — тестовият вектор от моста (site-yavorec,
 * api/_lib/members/qr.js; тайна „chm2-test-vector-secret“, организация „yavorec“). Публичен тестов
 * материал — само тук, в тестовете.
 */
class Chm2Test {
    @Test fun validCode_decryptsAndVerifies() {
        val r = assertIs<Chm2Result.Valid>(Chm2.verify(VALID, KEYS, ORG, NOW))
        val p = r.payload
        assertEquals(2, p.v)
        assertEquals("yavorec", p.o)
        assertEquals("p", p.f)
        assertFalse(p.live)
        assertEquals(7, p.n)
        assertEquals("Мария Петрова", p.nm)
        assertEquals("regular", p.k)
        assertEquals(1, p.ac)
        assertEquals(2026, p.y)
        assertEquals(1, p.dp)
        assertEquals(1797600000, p.iat)
        assertEquals(4102444800, p.exp)
        // Сканираният текст може да дойде с интервал/нов ред в края.
        assertIs<Chm2Result.Valid>(Chm2.verify("$VALID\n", KEYS, ORG, NOW))
    }

    @Test fun tamperedCode_failsToDecrypt() {
        assertEquals(Chm2Result.Rejected(Chm2Error.DECRYPT), Chm2.verify(TAMPERED, KEYS, ORG, NOW))
    }

    @Test fun expiredCode_isRejected() {
        assertEquals(Chm2Result.Rejected(Chm2Error.EXPIRED), Chm2.verify(VALID, KEYS, ORG, 4102444801))
        // Точно в секундата на изтичане — още важи (exp >= сега).
        assertIs<Chm2Result.Valid>(Chm2.verify(VALID, KEYS, ORG, 4102444800))
    }

    @Test fun wrongKid_isUnknownKey() {
        assertEquals(Chm2Result.Rejected(Chm2Error.UNKNOWN_KEY), Chm2.verify(VALID, KEYS.copy(kid = "00000000"), ORG, NOW))
        assertEquals(Chm2Result.Rejected(Chm2Error.UNKNOWN_KEY), Chm2.verify(VALID, KEYS.copy(kid = "нe-hex"), ORG, NOW))
        assertIs<Chm2Result.Valid>(Chm2.verify(VALID, KEYS.copy(kid = "884E24B8"), ORG, NOW), "kid не зависи от регистъра")
    }

    @Test fun otherOrganisationOrKey_isRejected() {
        // AAD е „CHM2|“ + организацията: с друга организация шифърът не се отключва.
        assertEquals(Chm2Result.Rejected(Chm2Error.DECRYPT), Chm2.verify(VALID, KEYS, "other", NOW))
        val otherAes = Base64.getEncoder().encodeToString(ByteArray(32) { 1 })
        assertEquals(Chm2Result.Rejected(Chm2Error.DECRYPT), Chm2.verify(VALID, KEYS.copy(encKey = otherAes), ORG, NOW))
        // Верният шифър, но друг публичен ключ — подписът не съвпада.
        val otherPub = java.security.KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair().public.encoded
        assertEquals(
            Chm2Result.Rejected(Chm2Error.SIGNATURE),
            Chm2.verify(VALID, KEYS.copy(publicKey = Base64.getEncoder().encodeToString(otherPub)), ORG, NOW),
        )
    }

    @Test fun notAChm2Code_isFormatError() {
        for (text in listOf("", "https://chyavorec.org/", "CHM1:abc.def", "CHM2:", "CHM2:!!!", "CHM2:" + "A".repeat(40), "CHM2:" + "A".repeat(2001))) {
            assertEquals(Chm2Result.Rejected(Chm2Error.FORMAT), Chm2.verify(text, KEYS, ORG, NOW), text.take(20))
        }
        assertTrue(Chm2.looksLike(" $VALID"))
        assertFalse(Chm2.looksLike("CHM1:abc"))
    }

    @Test fun p1363ToDer_minimalIntegers() {
        // r със старши бит 1 → водещ 0x00; s с водещи нули → без тях.
        val r = ByteArray(32) { if (it == 0) 0x80.toByte() else 1 }
        val s = ByteArray(32) { if (it < 3) 0 else 0x11 }
        val der = Chm2.p1363ToDer(r + s)
        val expected = byteArrayOf(0x30, (2 + 33 + 2 + 29).toByte(), 0x02, 33, 0) + r + byteArrayOf(0x02, 29) + s.copyOfRange(3, 32)
        assertContentEquals(expected, der)
        // Нула остава един байт 0x00.
        val zero = Chm2.p1363ToDer(ByteArray(64))
        assertContentEquals(byteArrayOf(0x30, 6, 0x02, 1, 0, 0x02, 1, 0), zero)
    }

    @Test fun p1363ToDer_roundTripsWithJavaSignatures() {
        val pair = java.security.KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair()
        repeat(20) { i ->
            val msg = "съобщение $i".toByteArray()
            val p1363 = derToP1363(java.security.Signature.getInstance("SHA256withECDSA").run { initSign(pair.private); update(msg); sign() })
            val ok = java.security.Signature.getInstance("SHA256withECDSA").run { initVerify(pair.public); update(msg); verify(Chm2.p1363ToDer(p1363)) }
            assertTrue(ok, "подпис $i")
        }
    }

    /** DER → r‖s (по 32 байта) — само за теста. */
    private fun derToP1363(der: ByteArray): ByteArray {
        var i = 2
        fun int(): ByteArray {
            check(der[i] == 0x02.toByte())
            val len = der[i + 1].toInt()
            val v = der.copyOfRange(i + 2, i + 2 + len)
            i += 2 + len
            val trimmed = if (v.size > 32) v.copyOfRange(v.size - 32, v.size) else v
            return ByteArray(32 - trimmed.size) + trimmed
        }
        return int() + int()
    }

    companion object {
        const val ORG = "yavorec"
        /** 19.12.2026 — „сега“ в тестовете. */
        const val NOW = 1797638400L
        val KEYS = VerifierKeys(
            kid = "884e24b8",
            encKey = "qfamAmOmXlkNULZ+xfPJcGvRH0ndv6fjlSRAP83rqYA=",
            publicKey = "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEMSJYF7g7qZB34QH9zEKUZaWLjImLSVk+xYzSzf3gJxEJB0+42rJQV76suO5KroC8+8ZLccnU04GM5TAWKtdu+w==",
        )
        const val VALID = "CHM2:iE4kuH3ZBCvWH7Bkcst5g5BqXpQxtnac8mkhITRV1GRwKmR_xmoAQSI-vytA_DFdFD-jmp20c_3KIoAPINoHfNVEMNFkw7lCCmPOdGBCZnIc8OZfxRQw0_-HckwjTfdu5nvqB6jMUTbbaGhEe4e_rccfFFDmse7lrZicZf6iMBT5qWdvcAFPvNoGBYu4QG_g3sFL_DIh56mTuwkSW3gIt5tx6KKKVm0WgN_fmb6R851oBom5RrbqpO9Q2i4IEoXq3RfFiF7yizgQCeN6J4Zg4PnWCHnRwUeKZhKJvi4JkN24iK4D_PdkX3eBvw"
        const val TAMPERED = "CHM2:iE4kuH3ZBCvWH7Bkcst5g5BqXpQxtnac8mkAITRV1GRwKmR_xmoAQSI-vytA_DFdFD-jmp20c_3KIoAPINoHfNVEMNFkw7lCCmPOdGBCZnIc8OZfxRQw0_-HckwjTfdu5nvqB6jMUTbbaGhEe4e_rccfFFDmse7lrZicZf6iMBT5qWdvcAFPvNoGBYu4QG_g3sFL_DIh56mTuwkSW3gIt5tx6KKKVm0WgN_fmb6R851oBom5RrbqpO9Q2i4IEoXq3RfFiF7yizgQCeN6J4Zg4PnWCHnRwUeKZhKJvi4JkN24iK4D_PdkX3eBvw"
    }
}
