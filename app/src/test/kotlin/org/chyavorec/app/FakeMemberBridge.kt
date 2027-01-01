package org.chyavorec.app

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest

/**
 * Фалшивият мост за електронната членска карта (`/api/members/yavorec/v1/…`, договорът на
 * site-yavorec) — за тестовете; истинският мост не се вика никога. Верният вход: № „7“ и ПИН
 * „482915“; ПИН „111111“ — 429 с Retry-After; номер „503“ — мостът не е включен.
 *
 * Проверяващите (етап 2): верният код е [VERIFIER_CODE]; „AAAA-BBBB-CCCC-DDDD“ — 429; „5035-…“ — 503;
 * [verifierRemoved] — 401 на ключовете и проверката; [checkDown] — мостът не отговаря на проверката
 * (тогава телефонът проверява сам с ключовете от тестовия вектор на моста — публичен тестов материал).
 */
class FakeMemberBridge(private val prefix: String = MEMBERS) {
    /** Кой член има вход (с [PIN]). */
    @Volatile var memberNumber = "7"
    @Volatile var validAccess = ""
    @Volatile var refreshAllowed = true
    @Volatile var duesStatus = "unpaid"
    @Volatile var duesYear = 2026
    @Volatile var qrExpiresAt = "2026-12-18T10:05:00Z"
    @Volatile var withPayment = true
    @Volatile var withPass = true
    @Volatile var passExpiresAt = "2027-01-01T10:00:00Z"
    @Volatile var verifierRemoved = false
    @Volatile var checkDown = false
    @Volatile var keysValidUntil = "2027-01-18T00:00:00Z"
    private var seq = 0

    private fun tokens(): MockResponse {
        seq++
        validAccess = "a$seq"
        return MockResponse().setBody("""{"accessToken":"a$seq","refreshToken":"r$seq","expiresIn":3600,"memberNumber":"$memberNumber"}""")
    }

    fun card(): String = """{"organization":"НЧ „Васил Левски – 1922“","memberNumber":"$memberNumber","fullName":"Мария Петрова Иванова",
        "kind":"regular","kindText":"Действителен член","since":"2019-02-01","status":"active","statusText":"Активно членство",
        "duesYear":$duesYear,"duesStatus":"${if (duesStatus == "paid") "paid" else "unpaid"}",
        "qr":{"payload":"$LIVE_QR","expiresAt":"$qrExpiresAt"},${if (withPass) """"pass":{"payload":"$PASS_QR","expiresAt":"$passExpiresAt"},""" else ""}
        "generated":"2026-12-18T09:00:00Z"}"""

    fun dues(): String {
        val payment = if (withPayment) {
            """{"iban":"BG80BNBG96611020345678","holder":"НЧ „Васил Левски – 1922“ – с. Яворец","bank":"Банка ДСК","reason":"Членски внос $duesYear – № 7"}"""
        } else """{"reason":"Членски внос $duesYear – № 7"}"""
        val current = if (duesStatus == "paid") """{"year":$duesYear,"status":"paid","amount":10,"paidOn":"$duesYear-03-02"}"""
        else """{"year":$duesYear,"status":"unpaid","amount":10,"paidOn":null}"""
        val overdue = if (duesStatus == "overdue") "[2024]" else "[]"
        return """{"year":$duesYear,"amount":10,"currency":"EUR","deadline":"$duesYear-12-31","status":"$duesStatus","overdueYears":$overdue,
            "years":[$current,{"year":${duesYear - 1},"status":"paid","amount":10,"paidOn":"${duesYear - 1}-02-14"},
            {"year":${duesYear - 2},"status":"${if (duesStatus == "overdue") "overdue" else "paid"}","amount":8,"paidOn":${if (duesStatus == "overdue") "null" else "\"${duesYear - 2}-05-20\""}}],
            "payment":$payment,"generated":"2026-12-18T09:00:00Z"}"""
    }

    fun install(backend: TestBackend) {
        backend.routes["$prefix/v1/auth/login"] = { r -> login(r) }
        backend.routes["$prefix/v1/auth/refresh"] = { if (refreshAllowed) tokens() else MockResponse().setResponseCode(401).setBody("""{"error":"invalid_token"}""") }
        backend.routes["$prefix/v1/auth/logout"] = { MockResponse().setResponseCode(204) }
        backend.routes["$prefix/v1/me/card"] = { r -> authorized(r) { card() } }
        backend.routes["$prefix/v1/me/dues"] = { r -> authorized(r) { dues() } }
        backend.routes["$prefix/v1/verifier/login"] = { r -> verifierLogin(r) }
        backend.routes["$prefix/v1/verifier/keys"] = { r -> verifierKeys(r) }
        backend.routes["$prefix/v1/verifier/check"] = { r -> verifierCheck(r) }
    }

    private fun verifierBody() = """"verifier":{"id":"v1","name":"Секретар"},"organization":"НЧ „Васил Левски – 1922“, с. Яворец",
        "keys":{"kid":"884e24b8","encKey":"$ENC_KEY","publicKey":"$PUBLIC_KEY","alg":"CHM2"},"keysValidUntil":"$keysValidUntil""""

    fun verifierLogin(request: RecordedRequest): MockResponse {
        val body = request.body.clone().readUtf8()
        return when {
            "\"code\":\"7K3MQ9TX2RWDHB4P\"" in body -> MockResponse().setBody("""{"accessToken":"vt",${verifierBody()}}""")
            "\"code\":\"AAAABBBBCCCCDDDD\"" in body -> MockResponse().setResponseCode(429).setHeader("Retry-After", "900").setBody("""{"error":"rate_limited"}""")
            "\"code\":\"5035" in body -> MockResponse().setResponseCode(503).setBody("""{"error":"unavailable"}""")
            else -> MockResponse().setResponseCode(401).setBody("""{"error":"invalid_code"}""")
        }
    }

    fun verifierKeys(request: RecordedRequest): MockResponse =
        if (request.getHeader("Authorization") == "Bearer vt" && !verifierRemoved) MockResponse().setBody("{${verifierBody()}}")
        else MockResponse().setResponseCode(401).setBody("""{"error":"invalid_token"}""")

    fun verifierCheck(request: RecordedRequest): MockResponse {
        val body = request.body.clone().readUtf8()
        return when {
            checkDown -> MockResponse().setResponseCode(502)
            request.getHeader("Authorization") != "Bearer vt" || verifierRemoved -> MockResponse().setResponseCode(401).setBody("""{"error":"invalid_token"}""")
            PASS_QR in body -> MockResponse().setBody(
                """{"valid":true,"live":false,"issuedAt":"2026-12-18T09:30:00Z","member":{"memberNumber":"7","fullName":"Мария Петрова Иванова",
                "kindText":"Действителен член","status":"active","statusText":"Активно членство","duesYear":2026,"duesStatus":"unpaid",
                "overdueYears":[]},"generated":"2026-12-18T09:00:00Z"}""",
            )
            else -> MockResponse().setBody("""{"valid":false,"reason":"invalid","message":"Това не е членска карта на читалището или кодът е подправен."}""")
        }
    }

    fun login(request: RecordedRequest): MockResponse {
        val body = request.body.clone().readUtf8()
        return when {
            "\"memberNumber\":\"503\"" in body -> MockResponse().setResponseCode(503).setBody("""{"error":"not_configured"}""")
            "\"pin\":\"111111\"" in body -> MockResponse().setResponseCode(429).setHeader("Retry-After", "840").setBody("""{"error":"rate_limited"}""")
            "\"memberNumber\":\"$memberNumber\"" in body && "\"pin\":\"482915\"" in body -> tokens()
            else -> MockResponse().setResponseCode(401).setBody("""{"error":"invalid_credentials"}""")
        }
    }

    fun authorized(request: RecordedRequest, body: () -> String): MockResponse =
        if (request.getHeader("Authorization") == "Bearer $validAccess") MockResponse().setBody(body()) else MockResponse().setResponseCode(401)

    companion object {
        const val MEMBERS = "/api/members/yavorec"
        const val PIN = "482915"
        const val VERIFIER_CODE = "7K3M-Q9TX-2RWD-HB4P"
        /** Тестовият вектор на моста (api/_lib/members/qr.js): офлайн пропуск на № 7, валиден до 2100 г. */
        const val PASS_QR = "CHM2:iE4kuH3ZBCvWH7Bkcst5g5BqXpQxtnac8mkhITRV1GRwKmR_xmoAQSI-vytA_DFdFD-jmp20c_3KIoAPINoHfNVEMNFkw7lCCmPOdGBCZnIc8OZfxRQw0_-HckwjTfdu5nvqB6jMUTbbaGhEe4e_rccfFFDmse7lrZicZf6iMBT5qWdvcAFPvNoGBYu4QG_g3sFL_DIh56mTuwkSW3gIt5tx6KKKVm0WgN_fmb6R851oBom5RrbqpO9Q2i4IEoXq3RfFiF7yizgQCeN6J4Zg4PnWCHnRwUeKZhKJvi4JkN24iK4D_PdkX3eBvw"
        /** „Живият код“ на фалшивия мост — същият вектор с един сменен знак (за екрана е само картинка). */
        const val LIVE_QR = "CHM2:iE4kuH3ZBCvWH7Bkcst5g5BqXpQxtnac8mkAITRV1GRwKmR_xmoAQSI-vytA_DFdFD-jmp20c_3KIoAPINoHfNVEMNFkw7lCCmPOdGBCZnIc8OZfxRQw0_-HckwjTfdu5nvqB6jMUTbbaGhEe4e_rccfFFDmse7lrZicZf6iMBT5qWdvcAFPvNoGBYu4QG_g3sFL_DIh56mTuwkSW3gIt5tx6KKKVm0WgN_fmb6R851oBom5RrbqpO9Q2i4IEoXq3RfFiF7yizgQCeN6J4Zg4PnWCHnRwUeKZhKJvi4JkN24iK4D_PdkX3eBvw"
        private const val ENC_KEY = "qfamAmOmXlkNULZ+xfPJcGvRH0ndv6fjlSRAP83rqYA="
        private const val PUBLIC_KEY = "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEMSJYF7g7qZB34QH9zEKUZaWLjImLSVk+xYzSzf3gJxEJB0+42rJQV76suO5KroC8+8ZLccnU04GM5TAWKtdu+w=="
    }
}
