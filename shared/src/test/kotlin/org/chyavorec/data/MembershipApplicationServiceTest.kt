package org.chyavorec.data

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.data.http.HttpReply
import org.chyavorec.data.site.MembershipApplicationService
import org.chyavorec.data.site.MembershipSubmitResult
import org.chyavorec.domain.model.MembershipApplication
import org.chyavorec.domain.model.MembershipField
import org.chyavorec.domain.model.MembershipInterest
import org.chyavorec.domain.model.MembershipKind
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * „Стани член“ срещу фалшив сървър (MockWebServer) — никога срещу истинския: той праща писмо
 * до читалището. Заявката трябва да е като тази на браузъра (pages/page-membership.html).
 */
class MembershipApplicationServiceTest {
    private lateinit var server: MockWebServer
    private val http = HttpFetcher(OkHttpClient.Builder().callTimeout(5, TimeUnit.SECONDS).build(), "test-agent")
    private val id = "0f8e2a4c-1b3d-4e5f-9a7b-6c5d4e3f2a1b"

    private val good = MembershipApplication(
        name = " Иван  Петров Иванов ", place = "с. Яворец, ул. Първа 1", phone = "0888 123 456",
        email = "ivan@example.com", kind = MembershipKind.MINOR, parent = "Петър Иванов", org = "не се праща",
        interests = setOf(MembershipInterest.DANCES, MembershipInterest.LIBRARY), note = "Здравейте!\nБлагодаря.", agree = true,
    )

    @BeforeTest fun start() { server = MockWebServer().apply { start() } }
    @AfterTest fun stop() = server.shutdown()

    private fun service() = MembershipApplicationService(http, server.url("/").toString())

    @Test fun requestLooksLikeTheBrowsers() = runTest {
        server.enqueue(MockResponse().setBody("""{"ok":true}""").setHeader("Content-Type", "application/json; charset=utf-8"))
        assertEquals(MembershipSubmitResult.Sent, service().submit(good, fillMs = 42_000, id = id))

        val req = server.takeRequest()
        assertEquals("POST", req.method)
        assertEquals("/api/membership", req.path)
        assertTrue(req.getHeader("Content-Type")!!.startsWith("application/json"))
        assertEquals("test-agent", req.getHeader("User-Agent"))
        // Без Origin: сървърът отказва само чужд Origin, а приложението не праща такъв.
        assertNull(req.getHeader("Origin"))
        assertNull(req.getHeader("Cookie"))

        val body = Json.parseToJsonElement(req.body.readUtf8()).jsonObject
        // Подрязано като на сървъра (вътрешните интервали остават, както ги пази и той).
        assertEquals("Иван  Петров Иванов", body["name"]!!.jsonPrimitive.content)
        assertEquals("с. Яворец, ул. Първа 1", body["place"]!!.jsonPrimitive.content)
        assertEquals("0888 123 456", body["phone"]!!.jsonPrimitive.content)
        assertEquals("ivan@example.com", body["email"]!!.jsonPrimitive.content)
        assertEquals("minor", body["kind"]!!.jsonPrimitive.content)
        assertEquals("Петър Иванов", body["parent"]!!.jsonPrimitive.content)
        // Организацията е само при вид „организация“ — иначе празно, както на сайта.
        assertEquals("", body["org"]!!.jsonPrimitive.content)
        assertEquals(listOf("Библиотека", "Народни танци"), body["ints"]!!.jsonArray.map { it.jsonPrimitive.content })
        assertEquals("Здравейте!\nБлагодаря.", body["note"]!!.jsonPrimitive.content)
        assertTrue(body["agree"]!!.jsonPrimitive.boolean)
        assertEquals("", body["website"]!!.jsonPrimitive.content)
        assertEquals(42_000, body["t"]!!.jsonPrimitive.long)
        assertEquals(id, body["id"]!!.jsonPrimitive.content)
    }

    @Test fun invalidApplicationIsNotSent() = runTest {
        val r = service().submit(good.copy(phone = "12"), fillMs = 9000, id = id)
        assertEquals(MembershipSubmitResult.Invalid(MembershipField.PHONE, null), r)
        assertEquals(0, server.requestCount)
    }

    @Test fun badIdIsLeftOut() {
        val body = Json.parseToJsonElement(MembershipApplicationService.requestJson(good, -5, "кратък")).jsonObject
        assertFalse("id" in body)
        assertEquals(0, body["t"]!!.jsonPrimitive.long)
        assertEquals(JsonPrimitive(true), body["agree"])
    }

    @Test fun fieldErrorFromServer() = runTest {
        server.enqueue(MockResponse().setResponseCode(400).setBody("""{"error":"Моля, напишете телефон за връзка.","field":"mbPhone"}"""))
        assertEquals(
            MembershipSubmitResult.Invalid(MembershipField.PHONE, "Моля, напишете телефон за връзка."),
            service().submit(good, 9000, id),
        )
    }

    @Test fun tooFastIsAGeneralError() = runTest {
        server.enqueue(MockResponse().setResponseCode(400).setBody("""{"error":"Моля, проверете данните и натиснете „Изпрати заявлението“ още веднъж."}"""))
        val r = service().submit(good, 100, id) as MembershipSubmitResult.Invalid
        assertNull(r.field)
        assertTrue(r.message!!.contains("още веднъж"))
    }

    @Test fun rateLimitedAndFallback() = runTest {
        server.enqueue(MockResponse().setResponseCode(429).setBody("""{"error":"Твърде много заявления от този адрес."}"""))
        server.enqueue(MockResponse().setResponseCode(503).setBody("""{"error":"Автоматичното изпращане не е настроено.","fallback":true}"""))
        server.enqueue(MockResponse().setResponseCode(403).setBody("""{"error":"Заявката не е от сайта."}"""))
        server.enqueue(MockResponse().setResponseCode(502).setBody("<html>Bad gateway</html>"))
        assertEquals(MembershipSubmitResult.RateLimited("Твърде много заявления от този адрес."), service().submit(good, 9000, id))
        assertEquals(MembershipSubmitResult.Unavailable("Автоматичното изпращане не е настроено."), service().submit(good, 9000, id))
        assertEquals(MembershipSubmitResult.Unavailable("Заявката не е от сайта."), service().submit(good, 9000, id))
        assertEquals(MembershipSubmitResult.Unavailable(null), service().submit(good, 9000, id))
    }

    @Test fun okWithoutJsonIsNotSuccess() {
        assertEquals(MembershipSubmitResult.Unavailable(null), MembershipApplicationService.parseReply(HttpReply(200, "<html></html>")))
        assertEquals(MembershipSubmitResult.Sent, MembershipApplicationService.parseReply(HttpReply(200, """{"ok":true}""")))
    }

    @Test fun noConnectionKeepsTheDraft() = runTest {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        val noRetry = HttpFetcher(OkHttpClient.Builder().retryOnConnectionFailure(false).callTimeout(5, TimeUnit.SECONDS).build(), "t")
        val r = MembershipApplicationService(noRetry, server.url("/").toString()).submit(good, 9000, id)
        assertEquals(MembershipSubmitResult.Offline, r)
    }

    @Test fun urls() {
        val s = MembershipApplicationService(http, "https://chyavorec.org/")
        assertEquals("https://chyavorec.org/api/membership", s.endpoint)
        assertEquals("https://chyavorec.org/chlenstvo", s.pageUrl)
    }
}
