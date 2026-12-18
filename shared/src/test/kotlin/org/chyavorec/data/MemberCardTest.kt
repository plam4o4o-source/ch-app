package org.chyavorec.data

import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.core.AppError
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.data.members.DuesReminder
import org.chyavorec.data.members.DuesYear
import org.chyavorec.data.members.InMemoryMemberSessionStore
import org.chyavorec.data.members.MemberCardClient
import org.chyavorec.data.members.MemberCardRepository
import org.chyavorec.data.members.MemberDues
import org.chyavorec.domain.repository.InMemoryPayloadCache
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Електронната членска карта срещу фалшив мост (същият договор като api/_lib/members в site-yavorec). */
class MemberCardTest {
    private lateinit var server: MockWebServer
    private val clock = FixedClock(Instant.parse("2026-12-18T10:00:00Z"))
    private val http = HttpFetcher(OkHttpClient.Builder().callTimeout(5, TimeUnit.SECONDS).build(), "test")
    private val requests = CopyOnWriteArrayList<RecordedRequest>()
    private var tokenSeq = 0
    /** Кой access токен мостът приема в момента (иначе 401). */
    @Volatile private var validAccess = ""
    @Volatile private var refreshAllowed = true

    private fun tokens(): String {
        tokenSeq++
        validAccess = "a$tokenSeq"
        return """{"accessToken":"a$tokenSeq","refreshToken":"r$tokenSeq","expiresIn":3600,"memberNumber":"7"}"""
    }

    private val card = """{"organization":"НЧ Яворец","memberNumber":"7","fullName":"Мария Петрова","kind":"regular",
        "kindText":"Действителен член","since":"2019-02-01","status":"active","statusText":"Активно членство",
        "duesYear":2026,"duesStatus":"unpaid","qr":{"payload":"CHM1:abc.def","expiresAt":"2026-12-18T10:05:00Z"},
        "generated":"2026-12-18T09:00:00Z","extra":"непознато поле"}"""
    private val dues = """{"year":2026,"amount":10,"currency":"EUR","deadline":"2026-12-31","status":"overdue","overdueYears":[2024],
        "years":[{"year":2026,"status":"unpaid","amount":null,"paidOn":null},{"year":2025,"status":"paid","amount":10,"paidOn":"2025-03-01"},
        {"year":2024,"status":"overdue"}],"payment":{"iban":"BG80BNBG96611020345678","holder":"НЧ","bank":"Б","reason":"Членски внос 2026 – № 7"}}"""

    @BeforeTest fun start() {
        server = MockWebServer().apply {
            dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    requests += request
                    val auth = request.getHeader("Authorization").orEmpty()
                    val body = request.body.readUtf8()
                    return when (request.path) {
                        "/m/v1/auth/login" ->
                            if (body.contains("\"pin\":\"482915\"")) MockResponse().setBody(tokens())
                            else MockResponse().setResponseCode(401).setBody("""{"error":"invalid_credentials"}""")
                        "/m/v1/auth/refresh" ->
                            if (refreshAllowed) MockResponse().setBody(tokens())
                            else MockResponse().setResponseCode(401).setBody("""{"error":"invalid_token"}""")
                        "/m/v1/auth/logout" -> MockResponse().setResponseCode(204)
                        "/m/v1/me/card" -> if (auth == "Bearer $validAccess") MockResponse().setBody(card) else MockResponse().setResponseCode(401)
                        "/m/v1/me/dues" -> if (auth == "Bearer $validAccess") MockResponse().setBody(dues) else MockResponse().setResponseCode(401)
                        else -> MockResponse().setResponseCode(404)
                    }
                }
            }
            start()
        }
    }

    @AfterTest fun stop() = server.shutdown()

    private val cache = InMemoryPayloadCache { clock.now().toEpochMilli() }
    private val store = InMemoryMemberSessionStore()
    private fun repo() = MemberCardRepository(MemberCardClient(http, server.url("/m/").toString()), store, clock, cache)

    @Test fun loginCardDues_andWrongPin() = runTest {
        val r = repo()
        assertEquals(Outcome.Failure(AppError.Unauthorized), r.login("7", "12345"), "ПИН не е 6 цифри — без заявка")
        assertTrue(requests.isEmpty())
        assertEquals(Outcome.Failure(AppError.Unauthorized), r.login("7", "000000"))
        assertNull(r.session.value)
        assertIs<Outcome.Success<Unit>>(r.login("№ 7", "482915"))
        assertTrue(requests.last().body.toString().isNotEmpty())
        assertEquals("7", r.session.value?.memberNumber)
        assertNotNull(store.load())

        val c = (r.card() as Outcome.Success).value
        assertEquals("Мария Петрова", c.fullName)
        assertTrue(c.isActive)
        assertFalse(c.duesPaid)
        assertEquals("CHM1:abc.def", c.qr?.payload)

        val d = (r.dues() as Outcome.Success).value
        assertEquals("overdue", d.status)
        assertEquals(listOf(2024), d.overdueYears)
        assertFalse(d.currentYearPaid)
        assertEquals(null, d.years.first().amount)
        assertEquals("BG80BNBG96611020345678", d.payment.iban)

        // Кешът пази картата без QR (той важи 5 минути).
        val cached = assertNotNull(r.cached())
        assertNull(cached.card?.qr)
        assertEquals("Мария Петрова", cached.card?.fullName)
        assertTrue(cached.fromCache)
    }

    @Test fun expiredAccess_isRenewedOnce() = runTest {
        val r = repo()
        r.login("7", "482915")
        validAccess = "друг" // мостът вече не приема този токен
        assertIs<Outcome.Success<*>>(r.card())
        assertEquals(1, requests.count { it.path == "/m/v1/auth/refresh" })

        clock.advanceSeconds(3600)
        assertIs<Outcome.Success<*>>(r.dues())
        assertEquals(2, requests.count { it.path == "/m/v1/auth/refresh" }, "изтеклият токен се подновява преди заявката")
    }

    @Test fun revokedMember_sessionIsCleared() = runTest {
        val r = repo()
        r.login("7", "482915")
        r.card()
        validAccess = "друг"
        refreshAllowed = false // отписан, оттеглено съгласие или нов ПИН
        assertEquals(Outcome.Failure(AppError.Unauthorized), r.card())
        assertNull(r.session.value)
        assertNull(store.load())
        assertNull(r.cached())
    }

    @Test fun logout_clearsEverything_andTellsBridge() = runTest {
        val r = repo()
        r.login("7", "482915")
        r.card()
        r.logout()
        assertNull(r.session.value)
        assertNull(store.load())
        assertNull(r.cached())
        val out = requests.last()
        assertEquals("/m/v1/auth/logout", out.path)
        assertTrue(out.getHeader("Authorization").orEmpty().startsWith("Bearer a"))
        assertEquals(Outcome.Failure(AppError.Unauthorized), r.card())
    }

    @Test fun sessionIsRestoredFromStore() = runTest {
        repo().login("7", "482915")
        val again = repo()
        assertEquals("7", again.ensureLoaded()?.memberNumber)
        assertIs<Outcome.Success<*>>(again.card())
    }

    private fun duesOf(status: String, current: String) = MemberDues(
        year = 2026, amount = 10.0, deadline = "2026-12-31", status = status,
        years = listOf(DuesYear(2026, current)),
    )

    @Test fun reminder_DecemberOnly_TwiceAtMost() {
        val unpaid = duesOf("unpaid", "unpaid")
        assertNull(DuesReminder.due(unpaid, LocalDate.of(2026, 11, 30), 0))
        assertEquals(1, DuesReminder.due(unpaid, LocalDate.of(2026, 12, 1), 0))
        assertNull(DuesReminder.due(unpaid, LocalDate.of(2026, 12, 10), 1))
        assertEquals(2, DuesReminder.due(unpaid, LocalDate.of(2026, 12, 20), 1))
        assertEquals(2, DuesReminder.due(unpaid, LocalDate.of(2026, 12, 25), 0), "пропуснато първо — само второто")
        assertNull(DuesReminder.due(unpaid, LocalDate.of(2026, 12, 28), 2))
        assertNull(DuesReminder.due(duesOf("paid", "paid"), LocalDate.of(2026, 12, 5), 0))
        assertNull(DuesReminder.due(duesOf("overdue", "paid"), LocalDate.of(2026, 12, 5), 0), "текущата е платена")
        assertNull(DuesReminder.due(unpaid, LocalDate.of(2027, 12, 5), 0), "данните са за друга година")
    }
}
