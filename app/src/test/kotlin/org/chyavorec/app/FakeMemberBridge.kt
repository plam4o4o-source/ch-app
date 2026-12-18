package org.chyavorec.app

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest

/**
 * Фалшивият мост за електронната членска карта (`/api/members/yavorec/v1/…`, договорът на
 * site-yavorec) — за тестовете; истинският мост не се вика никога. Верният вход: № „7“ и ПИН
 * „482915“; ПИН „111111“ — 429 с Retry-After; номер „503“ — мостът не е включен.
 */
class FakeMemberBridge(private val prefix: String = MEMBERS) {
    @Volatile var validAccess = ""
    @Volatile var refreshAllowed = true
    @Volatile var duesStatus = "unpaid"
    @Volatile var duesYear = 2026
    @Volatile var qrExpiresAt = "2026-12-18T10:05:00Z"
    @Volatile var withPayment = true
    private var seq = 0

    private fun tokens(): MockResponse {
        seq++
        validAccess = "a$seq"
        return MockResponse().setBody("""{"accessToken":"a$seq","refreshToken":"r$seq","expiresIn":3600,"memberNumber":"7"}""")
    }

    fun card(): String = """{"organization":"НЧ „Васил Левски – 1922“","memberNumber":"7","fullName":"Мария Петрова Иванова",
        "kind":"regular","kindText":"Действителен член","since":"2019-02-01","status":"active","statusText":"Активно членство",
        "duesYear":$duesYear,"duesStatus":"${if (duesStatus == "paid") "paid" else "unpaid"}",
        "qr":{"payload":"CHM1:eyJuIjoiNyIsImUiOjE3OTcwNzU1MDB9.c2lnbmF0dXJl","expiresAt":"$qrExpiresAt"},"generated":"2026-12-18T09:00:00Z"}"""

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
    }

    fun login(request: RecordedRequest): MockResponse {
        val body = request.body.clone().readUtf8()
        return when {
            "\"memberNumber\":\"503\"" in body -> MockResponse().setResponseCode(503).setBody("""{"error":"not_configured"}""")
            "\"pin\":\"111111\"" in body -> MockResponse().setResponseCode(429).setHeader("Retry-After", "840").setBody("""{"error":"rate_limited"}""")
            "\"memberNumber\":\"7\"" in body && "\"pin\":\"482915\"" in body -> tokens()
            else -> MockResponse().setResponseCode(401).setBody("""{"error":"invalid_credentials"}""")
        }
    }

    fun authorized(request: RecordedRequest, body: () -> String): MockResponse =
        if (request.getHeader("Authorization") == "Bearer $validAccess") MockResponse().setBody(body()) else MockResponse().setResponseCode(401)

    companion object {
        const val MEMBERS = "/api/members/yavorec"
        const val PIN = "482915"
    }
}
