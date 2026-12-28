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
import org.chyavorec.data.members.MemberQrTiming
import org.chyavorec.data.members.organizationNameOrNull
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
    /** Мостът временно не отговаря на подновяването (5xx) — сесията трябва да остане. */
    @Volatile private var refreshDown = false

    private fun tokens(): String {
        tokenSeq++
        validAccess = "a$tokenSeq"
        return """{"accessToken":"a$tokenSeq","refreshToken":"r$tokenSeq","expiresIn":3600,"memberNumber":"7"}"""
    }

    private val card = """{"organization":"НЧ Яворец","memberNumber":"7","fullName":"Мария Петрова","kind":"regular",
        "kindText":"Действителен член","since":"2019-02-01","status":"active","statusText":"Активно членство",
        "duesYear":2026,"duesStatus":"unpaid","qr":{"payload":"CHM2:live","expiresAt":"2026-12-18T10:05:00Z"},
        "pass":{"payload":"CHM2:pass","expiresAt":"2027-01-01T10:00:00Z"},
        "generated":"2026-12-18T09:00:00Z","extra":"непознато поле"}"""
    @Volatile private var dues = """{"year":2026,"amount":10,"currency":"EUR","deadline":"2026-12-31","status":"overdue","overdueYears":[2024],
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
                        "/m/v1/auth/login" -> when {
                            body.contains("\"memberNumber\":\"503\"") -> MockResponse().setResponseCode(503).setBody("""{"error":"not_configured"}""")
                            body.contains("\"pin\":\"111111\"") ->
                                MockResponse().setResponseCode(429).setHeader("Retry-After", "840").setBody("""{"error":"rate_limited"}""")
                            body.contains("\"pin\":\"482915\"") -> MockResponse().setBody(tokens())
                            else -> MockResponse().setResponseCode(401).setBody("""{"error":"invalid_credentials"}""")
                        }
                        "/m/v1/auth/refresh" -> when {
                            refreshDown -> MockResponse().setResponseCode(502)
                            refreshAllowed -> MockResponse().setBody(tokens())
                            else -> MockResponse().setResponseCode(401).setBody("""{"error":"invalid_token"}""")
                        }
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
        assertEquals("CHM2:live", c.qr?.payload)
        assertEquals("CHM2:pass", c.pass?.payload)

        val d = (r.dues() as Outcome.Success).value
        assertEquals("overdue", d.status)
        assertEquals(listOf(2024), d.overdueYears)
        assertFalse(d.currentYearPaid)
        assertEquals(null, d.years.first().amount)
        assertEquals("BG80BNBG96611020345678", d.payment.iban)

        // Кешът пази картата без живия QR (той важи 5 минути), а офлайн пропуска — отделно.
        val cached = assertNotNull(r.cached())
        assertNull(cached.card?.qr)
        assertNull(cached.card?.pass)
        val pass = assertNotNull(cached.pass)
        assertEquals("CHM2:pass", pass.payload)
        assertEquals(Instant.parse("2027-01-01T10:00:00Z").toEpochMilli(), pass.expiresAtMillis)
        assertEquals(clock.now().toEpochMilli(), pass.savedAtMillis)
        assertTrue(pass.validAt(clock.now().toEpochMilli()))
        assertFalse(pass.validAt(Instant.parse("2027-01-01T10:00:00Z").toEpochMilli()))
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
        assertNull(r.offlinePass())
    }

    @Test fun logout_clearsEverything_andTellsBridge() = runTest {
        val r = repo()
        r.login("7", "482915")
        r.card()
        r.logout()
        assertNull(r.session.value)
        assertNull(store.load())
        assertNull(r.cached())
        assertNull(r.offlinePass(), "пропускът не остава след изхода")
        val out = requests.last()
        assertEquals("/m/v1/auth/logout", out.path)
        assertTrue(out.getHeader("Authorization").orEmpty().startsWith("Bearer a"))
        assertEquals(Outcome.Failure(AppError.Unauthorized), r.card())
    }

    /** Последно показаната карта е в паметта (за първия кадър на екрана ѝ) — само за влезлия член. */
    @Test fun recentFollowsTheCacheAndIsForgottenOnLogoutAndNewLogin() = runTest {
        val r = repo()
        assertNull(r.recent())
        r.login("7", "482915")
        r.card()
        assertNull(r.recent(), "още не е четено")
        val cached = assertNotNull(r.cached())
        assertEquals(cached, r.recent())
        assertNull(r.recent()?.card?.qr, "без живия код")
        r.login("8", "482915")
        assertNull(r.recent(), "картата на предишния член не остава")
        r.card()
        r.cached()
        assertNotNull(r.recent())
        r.logout()
        assertNull(r.recent())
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

    @Test fun rateLimited_usesRetryAfter_and503_isServerError() = runTest {
        val r = repo()
        assertEquals(Outcome.Failure(AppError.RateLimited(840)), r.login("7", "111111"))
        assertEquals(Outcome.Failure(AppError.Server(503)), r.login("503", "482915"))
        assertNull(r.session.value)
        // ПИН-ът е само в тялото на заявката — не в адреса и не в заглавките.
        requests.forEach { req ->
            assertFalse(req.path.orEmpty().contains("111111"))
            assertTrue(req.headers.none { (_, v) -> v.contains("111111") })
        }
    }

    @Test fun bridgeDownOnRefresh_keepsSession() = runTest {
        val r = repo()
        r.login("7", "482915")
        r.card()
        validAccess = "друг"
        refreshDown = true
        assertEquals(Outcome.Failure(AppError.Server(502)), r.card())
        assertNotNull(r.session.value, "временна грешка на моста не е изход")
        assertNotNull(store.load())
        assertNotNull(r.cached()?.card)
    }

    @Test fun newLogin_dropsPreviousMembersCache() = runTest {
        val r = repo()
        r.login("7", "482915")
        r.card()
        r.dues()
        assertNotNull(r.cached())
        r.login("8", "482915")
        assertNull(r.cached(), "картата на предишния член не остава")
        assertNull(r.offlinePass(), "нито пропускът му")
    }

    @Test fun paidDuesAreRememberedForTheYearUntilSignOut() = runTest {
        val r = repo()
        r.login("7", "482915")
        assertFalse(r.duesSettled(2026), "още не е питано")
        r.dues()
        assertFalse(r.duesSettled(2026), "неплатен — пита се отново")
        dues = """{"year":2026,"amount":10,"deadline":"2026-12-31","status":"paid","years":[{"year":2026,"status":"paid"}]}"""
        r.dues()
        // И след рестарт; за следващата година — не.
        val again = repo()
        again.ensureLoaded()
        assertTrue(again.duesSettled(2026))
        assertFalse(again.duesSettled(2027))
        // Друг член на същия телефон, после изход — платеното от предишния не важи.
        r.login("8", "482915")
        assertFalse(r.duesSettled(2026))
        r.dues()
        assertTrue(r.duesSettled(2026))
        r.logout()
        assertFalse(r.duesSettled(2026))
    }

    @Test fun settledNeedsTheSameYearPaid() {
        assertTrue(DuesReminder.settled(duesOf("paid", "paid"), 2026))
        assertTrue(DuesReminder.settled(duesOf("overdue", "paid"), 2026), "текущата е платена")
        assertFalse(DuesReminder.settled(duesOf("paid", "paid"), 2027))
        assertFalse(DuesReminder.settled(duesOf("unpaid", "unpaid"), 2026))
    }

    @Test fun reminderSteps() {
        assertEquals(0, DuesReminder.stepFor(LocalDate.of(2026, 11, 30)))
        assertEquals(1, DuesReminder.stepFor(LocalDate.of(2026, 12, 1)))
        assertEquals(1, DuesReminder.stepFor(LocalDate.of(2026, 12, 19)))
        assertEquals(2, DuesReminder.stepFor(LocalDate.of(2026, 12, 20)))
        assertEquals(2, DuesReminder.stepFor(LocalDate.of(2026, 12, 31)))
        assertEquals(0, DuesReminder.stepFor(LocalDate.of(2027, 1, 1)))
    }

    @Test fun qrLifetime_toleratesClockSkew() {
        val now = Instant.parse("2026-12-18T10:00:00Z").toEpochMilli()
        assertEquals(300_000, MemberQrTiming.lifetimeMillis("2026-12-18T10:05:00Z", now))
        assertEquals(120_000, MemberQrTiming.lifetimeMillis("2026-12-18T10:02:00Z", now))
        // Часовникът на телефона е напред (кодът „вече е изтекъл“) или назад с часове — обичайните 5 минути.
        assertEquals(MemberQrTiming.DEFAULT_LIFETIME_MS, MemberQrTiming.lifetimeMillis("2026-12-18T09:50:00Z", now))
        assertEquals(MemberQrTiming.DEFAULT_LIFETIME_MS, MemberQrTiming.lifetimeMillis("2026-12-18T13:00:00Z", now))
        assertEquals(MemberQrTiming.DEFAULT_LIFETIME_MS, MemberQrTiming.lifetimeMillis("не е дата", now))
        assertEquals(255_000, MemberQrTiming.renewAfterMillis(300_000))
        assertEquals(15_000, MemberQrTiming.renewAfterMillis(40_000))
        assertEquals(5_000, MemberQrTiming.renewAfterMillis(10_000))
    }

    /** Вътрешният код на читалището не се показва като име. */
    @Test fun organizationCodeIsNotAName() {
        assertEquals("НЧ Яворец", organizationNameOrNull(" НЧ Яворец "))
        assertEquals(null, organizationNameOrNull("yavorec"))
        assertEquals(null, organizationNameOrNull("  "))
        assertEquals(null, organizationNameOrNull(null))
    }
}
