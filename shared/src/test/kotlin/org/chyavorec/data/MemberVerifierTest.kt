package org.chyavorec.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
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
import org.chyavorec.data.members.CardCheck
import org.chyavorec.data.members.CheckSource
import org.chyavorec.data.members.InMemoryVerifierSessionStore
import org.chyavorec.data.members.InvalidReason
import org.chyavorec.data.members.MemberVerifierClient
import org.chyavorec.data.members.MemberVerifierRepository
import org.chyavorec.data.members.VerifierSession
import org.chyavorec.data.members.VerifierSessionStore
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

/**
 * „Проверка на членска карта“ (служители) срещу фалшив мост — договорът на site-yavorec
 * (v1/verifier/login|keys|check): вход с код, 401/429/503, опресняване на ключовете, спрян достъп,
 * проверка онлайн и — без мост — с ключовете от тестовия вектор ([Chm2Test]).
 */
class MemberVerifierTest {
    private lateinit var server: MockWebServer
    private val clock = FixedClock(Instant.ofEpochSecond(Chm2Test.NOW))
    private val http = HttpFetcher(OkHttpClient.Builder().callTimeout(5, TimeUnit.SECONDS).build(), "test")
    private val requests = CopyOnWriteArrayList<RecordedRequest>()
    private val bodies = CopyOnWriteArrayList<String>()
    private val store = InMemoryVerifierSessionStore()
    @Volatile private var removed = false
    @Volatile private var checkDown = false
    @Volatile private var keysValidUntil = "2027-01-18T00:00:00Z"
    @Volatile private var kid = Chm2Test.KEYS.kid

    private fun keysJson() = """{"kid":"$kid","encKey":"${Chm2Test.KEYS.encKey}","publicKey":"${Chm2Test.KEYS.publicKey}","alg":"CHM2"}"""
    private fun body() = """{"verifier":{"id":"v1","name":"Секретар"},"organization":"НЧ Яворец","keys":${keysJson()},"keysValidUntil":"$keysValidUntil"}"""

    @BeforeTest fun start() {
        server = MockWebServer().apply {
            dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    requests += request
                    val auth = request.getHeader("Authorization").orEmpty()
                    val b = request.body.readUtf8()
                    bodies += b
                    val authorized = auth == "Bearer vt" && !removed
                    return when (request.path) {
                        "/m/v1/verifier/login" -> when {
                            "\"code\":\"7K3MQ9TX2RWDHB4P\"" in b -> MockResponse().setBody("""{"accessToken":"vt",${body().removePrefix("{")}""")
                            "\"code\":\"AAAABBBBCCCCDDDD\"" in b -> MockResponse().setResponseCode(429).setHeader("Retry-After", "900").setBody("""{"error":"rate_limited"}""")
                            "\"code\":\"5035035035035035\"" in b -> MockResponse().setResponseCode(503).setHeader("Retry-After", "600").setBody("""{"error":"unavailable"}""")
                            else -> MockResponse().setResponseCode(401).setBody("""{"error":"invalid_code"}""")
                        }
                        "/m/v1/verifier/keys" -> if (authorized) MockResponse().setBody(body()) else MockResponse().setResponseCode(401).setBody("""{"error":"invalid_token"}""")
                        "/m/v1/verifier/check" -> when {
                            checkDown -> MockResponse().setResponseCode(502)
                            !authorized -> MockResponse().setResponseCode(401).setBody("""{"error":"invalid_token"}""")
                            "GONE" in b -> MockResponse().setBody("""{"valid":false,"reason":"not_member","message":"…"}""")
                            "OLD" in b -> MockResponse().setBody("""{"valid":false,"reason":"expired","message":"…"}""")
                            "BAD" in b -> MockResponse().setBody("""{"valid":false,"reason":"invalid","message":"…"}""")
                            else -> MockResponse().setBody(
                                """{"valid":true,"live":true,"issuedAt":"2026-12-19T09:58:00Z","member":{"memberNumber":"7","fullName":"Мария Петрова",
                                "kindText":"Действителен член","status":"inactive","statusText":"Неактивно членство","duesYear":2026,"duesStatus":"unpaid",
                                "overdueYears":[2025]},"generated":"2026-12-19T08:00:00Z","extra":1}""",
                            )
                        }
                        else -> MockResponse().setResponseCode(404)
                    }
                }
            }
            start()
        }
    }

    @AfterTest fun stop() = server.shutdown()

    private fun repo() = MemberVerifierRepository(MemberVerifierClient(http, server.url("/m/").toString()), store, clock, "yavorec")

    @Test fun login_normalisesTheCode() = runTest {
        val r = repo()
        assertEquals("7K3MQ9TX2RWDHB4P", MemberVerifierRepository.normalizeCode(" 7k3m-q9tx 2rwd–hb4p "))
        assertIs<Outcome.Success<Unit>>(r.login("7k3m-q9tx 2rwd-HB4P"))
        val s = assertNotNull(r.session.value)
        assertEquals("Секретар", s.verifier.name)
        assertEquals("НЧ Яворец", s.organization)
        assertEquals("884e24b8", s.keys.kid)
        assertTrue(s.keysUsable(clock.now().toEpochMilli()))
        assertNotNull(store.load())
        // Кодът — само в тялото, нормализиран.
        val req = requests.single()
        assertEquals("""{"code":"7K3MQ9TX2RWDHB4P"}""", bodies.single())
        assertFalse(req.path.orEmpty().contains("7K3M"))
    }

    @Test fun login_errors() = runTest {
        val r = repo()
        assertEquals(Outcome.Failure(AppError.Unauthorized), r.login("7K3M-Q9TX"), "непълен код — без заявка")
        assertTrue(requests.isEmpty())
        assertEquals(Outcome.Failure(AppError.Unauthorized), r.login("ZZZZ-ZZZZ-ZZZZ-ZZZZ"))
        assertEquals(Outcome.Failure(AppError.RateLimited(900)), r.login("aaaa-bbbb-cccc-dddd"))
        assertEquals(Outcome.Failure(AppError.Server(503)), r.login("5035-0350-3503-5035"))
        assertNull(r.session.value)
        assertNull(store.load())
    }

    @Test fun keysAreRefreshed() = runTest {
        val r = repo()
        r.login("7K3M-Q9TX-2RWD-HB4P")
        keysValidUntil = "2027-01-19T00:00:00Z"
        assertIs<Outcome.Success<Unit>>(r.refreshKeys())
        assertEquals("2027-01-19T00:00:00Z", r.session.value?.keysValidUntil)
        assertEquals("2027-01-19T00:00:00Z", store.load()?.keysValidUntil)
        assertEquals("Bearer vt", requests.last().getHeader("Authorization"))
    }

    @Test fun removedVerifier_isSignedOutOnKeys() = runTest {
        val r = repo()
        r.login("7K3M-Q9TX-2RWD-HB4P")
        removed = true
        assertEquals(Outcome.Failure(AppError.Unauthorized), r.refreshKeys())
        assertNull(r.session.value)
        assertNull(store.load(), "токенът и ключовете са изтрити")
    }

    @Test fun bridgeDownOnKeys_keepsTheOldKeys() = runTest {
        val r = repo()
        r.login("7K3M-Q9TX-2RWD-HB4P")
        server.shutdown()
        assertEquals(Outcome.Failure(AppError.Network), r.refreshKeys())
        assertNotNull(r.session.value)
        assertNotNull(store.load())
    }

    @Test fun onlineCheck_showsTheCurrentRegister() = runTest {
        val r = repo()
        r.login("7K3M-Q9TX-2RWD-HB4P")
        val v = assertIs<CardCheck.Valid>((r.check(Chm2Test.VALID) as Outcome.Success).value)
        assertEquals(CheckSource.ONLINE, v.source)
        assertTrue(v.live)
        // Текущото състояние по регистъра — не това в кода (там е активен и платен).
        assertFalse(v.member.active)
        assertFalse(v.member.duesPaid)
        assertEquals(listOf(2025), v.member.overdueYears)
        assertEquals("Действителен член", v.member.kindText)
        assertEquals(Instant.parse("2026-12-19T08:00:00Z").toEpochMilli(), v.dataAsOfMillis)
        assertEquals(Instant.parse("2026-12-19T09:58:00Z").toEpochMilli(), v.issuedAtMillis)
        val sent = requests.last()
        assertEquals("/m/v1/verifier/check", sent.path)
        assertEquals("Bearer vt", sent.getHeader("Authorization"))

        assertEquals(CardCheck.Invalid(InvalidReason.NOT_MEMBER, CheckSource.ONLINE), (r.check("CHM2:GONE") as Outcome.Success).value)
        assertEquals(CardCheck.Invalid(InvalidReason.EXPIRED, CheckSource.ONLINE), (r.check("CHM2:OLD") as Outcome.Success).value)
        assertEquals(CardCheck.Invalid(InvalidReason.NOT_A_CARD, CheckSource.ONLINE), (r.check("CHM2:BAD") as Outcome.Success).value)
    }

    @Test fun otherQr_doesNotReachTheBridge() = runTest {
        val r = repo()
        r.login("7K3M-Q9TX-2RWD-HB4P")
        val before = requests.size
        assertEquals(InvalidReason.NOT_A_CARD, ((r.check("https://chyavorec.org/") as Outcome.Success).value as CardCheck.Invalid).reason)
        assertEquals(InvalidReason.NOT_A_CARD, ((r.check("9789540000000") as Outcome.Success).value as CardCheck.Invalid).reason)
        assertEquals(before, requests.size)
    }

    @Test fun withoutBridge_checksOfflineWithTheKeys() = runTest {
        val r = repo()
        r.login("7K3M-Q9TX-2RWD-HB4P")
        checkDown = true
        val v = assertIs<CardCheck.Valid>((r.check(Chm2Test.VALID) as Outcome.Success).value)
        assertEquals(CheckSource.OFFLINE, v.source)
        assertFalse(v.live, "офлайн пропуск (f = p)")
        assertEquals("7", v.member.memberNumber)
        assertEquals("Мария Петрова", v.member.fullName)
        assertEquals("regular", v.member.kind)
        assertTrue(v.member.active)
        assertTrue(v.member.duesPaid)
        assertEquals(2026, v.member.duesYear)
        assertEquals(1797600000_000L, v.dataAsOfMillis)

        assertEquals(CardCheck.Invalid(InvalidReason.NOT_A_CARD, CheckSource.OFFLINE), (r.check(Chm2Test.TAMPERED) as Outcome.Success).value)

        server.shutdown() // и без мрежа изобщо
        assertIs<CardCheck.Valid>((r.check(Chm2Test.VALID) as Outcome.Success).value)
        clock.advanceSeconds(4102444801 - Chm2Test.NOW)
        // Ключовете са изтекли много преди кода.
        assertEquals(CardCheck.KeysExpired, (r.check(Chm2Test.VALID) as Outcome.Success).value)
    }

    /** Прекъснатото първо четене и временната грешка на Keystore не са изход на служителя. */
    @OptIn(ExperimentalCoroutinesApi::class)
    @Test fun interruptedOrFailedFirstReadIsNotASignOut() = runTest {
        repo().login("7K3M-Q9TX-2RWD-HB4P")
        var busy = false
        val slow = object : VerifierSessionStore by store {
            override suspend fun load(): VerifierSession? { delay(100); return if (busy) null else store.load() }
            override suspend fun unreadableNow() = busy
        }
        fun again() = MemberVerifierRepository(MemberVerifierClient(http, server.url("/m/").toString()), slow, clock, "yavorec")
        val r = again()
        val first = launch { r.ensureLoaded() }
        runCurrent()
        first.cancelAndJoin()
        assertEquals("Секретар", r.ensureLoaded()?.verifier?.name)

        busy = true
        val second = again()
        assertNull(second.ensureLoaded())
        busy = false
        assertEquals("Секретар", second.ensureLoaded()?.verifier?.name)
    }

    /**
     * Без интернет в първите дни на новата година: кодът е от декември и носи миналогодишното състояние. По
     * правилото на регистъра членството е активно, ако е платена миналата година (новоприетият миналата
     * година без внос вече не е).
     */
    @Test fun offlineInJanuaryFollowsTheDuesOfLastYear() {
        fun member(active: Boolean, paid: Boolean, duesYear: Int, today: String) = MemberVerifierRepository.activeOn(
            LocalDate.parse(today), active = active, duesYear = duesYear, duesPaid = paid,
        )
        assertFalse(member(active = true, paid = false, duesYear = 2026, today = "2027-01-05"))
        assertTrue(member(active = false, paid = true, duesYear = 2026, today = "2027-01-05"))
        // В същата година — каквото казва кодът.
        assertTrue(member(active = true, paid = false, duesYear = 2026, today = "2026-12-31"))
        assertFalse(member(active = false, paid = true, duesYear = 2026, today = "2026-12-31"))
    }

    @Test fun offline_unknownKey() = runTest {
        keysValidUntil = "2200-01-01T00:00:00Z"
        kid = "00000000"
        val r = repo()
        r.login("7K3M-Q9TX-2RWD-HB4P")
        server.shutdown()
        assertEquals(CardCheck.Invalid(InvalidReason.UNKNOWN_KEY, CheckSource.OFFLINE), (r.check(Chm2Test.VALID) as Outcome.Success).value)
    }

    @Test fun offline_expiredCode() = runTest {
        keysValidUntil = "2200-01-01T00:00:00Z"
        val r = repo()
        r.login("7K3M-Q9TX-2RWD-HB4P")
        server.shutdown()
        clock.advanceSeconds(4102444801 - Chm2Test.NOW)
        assertEquals(CardCheck.Invalid(InvalidReason.EXPIRED, CheckSource.OFFLINE), (r.check(Chm2Test.VALID) as Outcome.Success).value)
    }

    @Test fun removedVerifier_isSignedOutOnCheck() = runTest {
        val r = repo()
        r.login("7K3M-Q9TX-2RWD-HB4P")
        removed = true
        assertEquals(Outcome.Failure(AppError.Unauthorized), r.check(Chm2Test.VALID))
        assertNull(r.session.value)
        assertNull(store.load())
    }

    @Test fun signOut_andRestore() = runTest {
        repo().login("7K3M-Q9TX-2RWD-HB4P")
        val again = repo()
        assertEquals("Секретар", again.ensureLoaded()?.verifier?.name)
        again.signOut()
        assertNull(again.session.value)
        assertNull(store.load())
        assertEquals(Outcome.Failure(AppError.Unauthorized), again.check(Chm2Test.VALID))
    }
}
