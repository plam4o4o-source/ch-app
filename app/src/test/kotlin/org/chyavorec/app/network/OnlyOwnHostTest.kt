package org.chyavorec.app.network

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.network.NetworkModule.onlyTo
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.IOException
import java.net.InetAddress
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

/** Номерът, ПИН-ът и токените стигат само до своя сървър — и когато той (или нещо по пътя) пренасочи другаде. */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class)
class OnlyOwnHostTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
    }

    @After fun tearDown() = backend.shutdown()

    /** Същият сървър под друго име — за приложението това е чужд адрес. */
    private val foreign get() = backend.base.replace("localhost", "127.0.0.1") + "/foreign"

    @Test fun signInsNeverFollowARedirectToAnotherHost() = runBlocking<Unit> {
        val redirect = { _: okhttp3.mockwebserver.RecordedRequest -> MockResponse().setResponseCode(307).setHeader("Location", foreign) }
        backend.reader()
        backend.json("/foreign", """{"accessToken":"a","refreshToken":"r","expiresIn":3600,"readerId":"R1","memberNumber":"7"}""")
        for (path in listOf("${TestBackend.API}/v1/auth/login", "${FakeMemberBridge.MEMBERS}/v1/auth/login", "${FakeMemberBridge.MEMBERS}/v1/verifier/login")) {
            backend.routes[path] = redirect
        }
        val c = backend.container(app, FixedClock(Instant.parse("2026-12-18T10:00:00Z")))

        assertIs<Outcome.Failure>(c.authRepository.login("0042", "1234".toCharArray(), remember = false))
        assertIs<Outcome.Failure>(c.memberCardRepository.login("7", FakeMemberBridge.PIN))
        assertIs<Outcome.Failure>(c.memberVerifierRepository.login(FakeMemberBridge.VERIFIER_CODE))

        assertEquals(3, backend.requests.count { it.path.orEmpty().endsWith("/login") }, "и трите входа са тръгнали към своя сървър")
        assertEquals(0, backend.count("/foreign"), "нищо не е стигнало до чуждия адрес")
    }

    /** „www.“ е същият сайт; друго име или http вместо https — не. */
    @Test fun theWwwNameIsTheSameSite() {
        val server = MockWebServer()
        server.start()
        try {
            val dns = object : Dns { override fun lookup(hostname: String) = listOf(InetAddress.getByName("127.0.0.1")) }
            val client = OkHttpClient.Builder().dns(dns).onlyTo("http://example.test:${server.port}", "http://api.example.net/v1").build()
            fun post(url: String) = client.newCall(Request.Builder().url(url).post("пин".toRequestBody()).build()).execute().use { it.code }
            fun to(location: String) = MockResponse().setResponseCode(307).setHeader("Location", location)

            server.enqueue(to("http://www.example.test:${server.port}/login"))
            server.enqueue(MockResponse())
            assertEquals(200, post("http://example.test:${server.port}/login"))

            for (other in listOf("http://example.test.evil.net", "http://evil-example.test", "http://127.0.0.1")) {
                server.enqueue(to("$other:${server.port}/login"))
                assertFailsWith<IOException>(other) { post("http://example.test:${server.port}/login") }
            }
            assertEquals(2 + 3, server.requestCount)
        } finally {
            server.shutdown()
        }
    }
}
