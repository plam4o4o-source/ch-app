package org.chyavorec.data.yavora

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okhttp3.mockwebserver.SocketPolicy
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** BgGPT и докладите срещу фалшив сървър — договорът от `api/javora.js` и „Готово е, когато“ от заданието. */
class YavoraServicesTest {
    @get:Rule val folder = TemporaryFolder()
    private lateinit var server: MockWebServer
    private lateinit var ai: YavoraAiService
    private lateinit var reports: YavoraReportService
    private lateinit var cache: Cache
    private val steps = CopyOnWriteArrayList<YavoraStep>()
    private val q = "Кога е роден Васил Левски?"

    @BeforeTest fun start() {
        server = MockWebServer().apply { start() }
        cache = Cache(folder.root, 1_000_000)
        val client = OkHttpClient.Builder().cache(cache).callTimeout(45, TimeUnit.SECONDS).build()
        val base = server.url("/").toString()
        ai = YavoraAiService(client, "ChApp/1.0", base)
        reports = YavoraReportService(client, "ChApp/1.0", base)
    }

    @AfterTest fun stop() {
        runCatching { server.shutdown() }
        cache.close()
    }

    private fun json(body: String, code: Int = 200) =
        MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json; charset=utf-8").setBody(body)

    private fun stream(vararg rows: String) =
        MockResponse().setHeader("Content-Type", "application/x-ndjson; charset=utf-8").setChunkedBody(rows.joinToString("") { "$it\n" }, 7)

    private fun ask(question: String = q, previous: List<String> = emptyList(), engine: YavoraEngine = YavoraEngine.BGGPT) =
        runBlocking { ai.ask(question, previous, engine) { steps += it } }

    private fun RecordedRequest.json(): JsonObject = Json.parseToJsonElement(body.readUtf8()).jsonObject

    private fun assertFailed(reason: YavoraAiReply.Reason, message: String?, reply: YavoraAiReply) =
        assertEquals(YavoraAiReply.Failed(reason, message), reply)

    // ── ready ──

    @Test fun readyOnlyWhenTheServerSaysSo() = runBlocking {
        server.enqueue(json("""{"ready":true}"""))
        assertEquals(YavoraReady(bggpt = true), ai.ready())
        assertEquals("GET /api/javora HTTP/1.1", server.takeRequest().requestLine)
        for (r in listOf(json("""{"ready":false}"""), json("""{"ready":"true"}"""), json("""{"ready":true}""", 503), json("<html>"), json("[]"), json("x".repeat(9000)))) {
            server.enqueue(r)
            assertFalse(ai.ready().any)
        }
        server.shutdown()
        assertFalse(ai.ready().any)
    }

    // ── заявката ──

    @Test fun theRequestFollowsTheContractAndCarriesNoOriginOrKey() {
        server.enqueue(json("""{"found":false}"""))
        ask("  Кой\u00A0го \n води?  ", listOf("най-стар въпрос", "x", "тел 0888 123 456", "Какво е Клубът за народни танци?", "пишете на a@b.bg", "Къде е?", "Кой го води?"))
        val r = server.takeRequest()
        assertEquals("POST /api/javora HTTP/1.1", r.requestLine)
        assertEquals("1", r.getHeader("X-Yavora-App"))
        assertEquals("application/json", r.getHeader("Content-Type"))
        assertEquals("ChApp/1.0", r.getHeader("User-Agent"))
        for (h in listOf("Origin", "Referer", "Authorization", "Cookie", "X-Api-Key")) assertNull(r.getHeader(h), h)
        val body = r.json()
        assertEquals(setOf("q", "terms", "prev", "stream"), body.keys)
        assertEquals("Кой го води?", body.getValue("q").jsonPrimitive.content)
        assertEquals("2026-12-a", body.getValue("terms").jsonPrimitive.content)
        assertEquals("true", body.getValue("stream").jsonPrimitive.content)
        // Личните отпадат, остават последните два, без самия въпрос.
        assertEquals(listOf("Какво е Клубът за народни танци?", "Къде е?"), body.getValue("prev").jsonArray.map { it.jsonPrimitive.content })
    }

    @Test fun personalAndInvalidQuestionsNeverLeaveThePhone() {
        for (p in listOf("Обадете ми се на 0888 123 456", "ivan@abv.bg", "ЕГН 7501020018", "BG80BNBG96611020345678", "0888\u00A0123\u00A0456")) {
            assertFailed(YavoraAiReply.Reason.PERSONAL, null, ask(p))
        }
        assertFailed(YavoraAiReply.Reason.SERVER, "Напишете въпроса си.", ask(" а  "))
        assertFailed(YavoraAiReply.Reason.SERVER, "Въпросът е твърде дълъг — до 300 знака.", ask("а".repeat(301)))
        assertEquals(0, server.requestCount)
        server.enqueue(json("""{"found":false}"""))
        assertIs<YavoraAiReply.NotFound>(ask("а".repeat(300)))
    }

    // ── отговорите ──

    @Test fun anAnswerFromTheSite() {
        server.enqueue(
            stream(
                """{"step":"site"}""",
                """{"done":true,"found":true,"answer":"Във <b>Водица</b>.","from":"site","new":1,"sources":[
                    {"title":"С хоро и песен","url":"/news/voditsa","kind":"новина","date":"27 септември 2026 г."},
                    {"title":"Чужд","url":"//evil.example/x"},{"title":"Чужд","url":"https://evil.example/x"},{"title":"Чужд","url":"/\\evil.example"},
                    {"title":"Скрипт","url":"javascript:alert(1)"},{"title":"","url":"/x"},{"url":"/y"},"боклук",{"title":"Без адрес"}]}""".replace(Regex("\n\\s*"), ""),
            ),
        )
        val source = YavoraSource("С хоро и песен", server.url("/news/voditsa").toString(), "новина", "27 септември 2026 г.")
        // Текстът е обикновен текст — остава, какъвто е, и не се тълкува.
        assertEquals(YavoraAiReply.Found("Във <b>Водица</b>.", YavoraOrigin.SITE, listOf(source)), ask())
        assertEquals(listOf(YavoraStep.SITE), steps)
    }

    @Test fun anAnswerFromWikipedia() {
        val article = "https://bg.wikipedia.org/wiki/%D0%92%D0%B0%D1%81%D0%B8%D0%BB_%D0%9B%D0%B5%D0%B2%D1%81%D0%BA%D0%B8"
        server.enqueue(
            stream(
                """{"step":"site"}""", """{"step":"wiki"}""", """{"step":"нова"}""", "", """{"step":"write"}""",
                """{"done":true,"found":true,"from":"wiki","answer":"На 18 юли 1837 г.","sources":[{"title":"Васил Левски","url":"$article","kind":"Уикипедия","date":""},""" +
                    """{"title":"а","url":"/news/x"},{"title":"б","url":"https://en.wikipedia.org/wiki/X"},{"title":"в","url":"http://bg.wikipedia.org/wiki/X"},""" +
                    """{"title":"г","url":"https://bg.wikipedia.org/wiki/../w/index.php"},{"title":"д","url":"https://bg.wikipedia.org.evil.example/wiki/X"},""" +
                    """{"title":"е","url":"https://bg.wikipedia.org/wiki/"},{"title":"ж","url":"https://bg.wikipedia.org@evil.example/wiki/X"}]}""",
            ),
        )
        assertEquals(YavoraAiReply.Found("На 18 юли 1837 г.", YavoraOrigin.WIKI, listOf(YavoraSource("Васил Левски", article, "Уикипедия"))), ask())
        assertEquals(listOf(YavoraStep.SITE, YavoraStep.WIKI, YavoraStep.WRITE), steps)
    }

    @Test fun notFoundWithAndWithoutAnArticle() {
        server.enqueue(stream("""{"done":true,"found":false,"article":"Васил Левски"}"""))
        assertEquals(YavoraAiReply.NotFound("Васил Левски"), ask())
        server.enqueue(stream("""{"done":true,"found":false}"""))
        assertEquals(YavoraAiReply.NotFound(null), ask())
        server.enqueue(stream("""{"done":true,"found":false,"article":""}"""))
        assertEquals(YavoraAiReply.NotFound(null), ask())
    }

    @Test fun notFoundWithTheNearestPage() {
        val page = YavoraSource("С хоро и песен", server.url("/news/voditsa").toString(), "новина", "27 септември 2026 г.")
        val near = """{"title":"С хоро и песен","url":"/news/voditsa","kind":"новина","date":"27 септември 2026 г."}"""
        server.enqueue(stream("""{"done":true,"found":false,"near":$near}"""))
        assertEquals(YavoraAiReply.NotFound(null, page), ask())
        server.enqueue(stream("""{"done":true,"found":false,"article":"Водица","near":$near}"""))
        assertEquals(YavoraAiReply.NotFound("Водица", page), ask())
        // Само страница от сайта: чужд адрес, празно заглавие и друг вид стойност отпадат.
        listOf(
            """{"title":"а","url":"https://evil.example/x"}""", """{"title":"а","url":"//evil.example/x"}""", """{"title":"","url":"/x"}""",
            """{"title":"а"}""", """[]""", """"/news/x"""", "null",
        ).forEach { bad ->
            server.enqueue(stream("""{"done":true,"found":false,"near":$bad}"""))
            assertEquals(YavoraAiReply.NotFound(null), ask(), bad)
        }
    }

    @Test fun claudeIsAskedWithItsOwnTermsAndLongerQuestions() {
        server.enqueue(json("""{"ready":true,"claude":true}"""))
        assertEquals(YavoraReady(bggpt = true, claude = true), runBlocking { ai.ready() })
        server.enqueue(json("""{"ready":false,"claude":true}"""))
        assertEquals(YavoraReady(claude = true), runBlocking { ai.ready() })
        repeat(2) { server.takeRequest() }
        server.enqueue(json("""{"found":false,"engine":"claude"}"""))
        assertEquals(YavoraAiReply.NotFound(null, engine = YavoraEngine.CLAUDE), ask("а".repeat(600), engine = YavoraEngine.CLAUDE))
        assertEquals("2026-12-c", server.takeRequest().json().getValue("terms").jsonPrimitive.content)
        assertFailed(YavoraAiReply.Reason.SERVER, "Въпросът е твърде дълъг — до 600 знака.", ask("а".repeat(601), engine = YavoraEngine.CLAUDE))
        assertFailed(YavoraAiReply.Reason.PERSONAL, null, ask("Чий е 0888 123 456", engine = YavoraEngine.CLAUDE))
        assertNull(server.takeRequest(200, TimeUnit.MILLISECONDS))
    }

    @Test fun claudeAnswersInParagraphsFromTheInternet() {
        server.enqueue(
            stream(
                """{"step":"site"}""", """{"step":"deep"}""", """{"step":"web"}""", """{"step":"write"}""",
                """{"done":true,"found":true,"from":"web","engine":"claude","answer":"Първи  абзац.\n\nВтори\tабзац.","sources":[""" +
                    """{"title":"Община Габрово","url":"https://gabrovo.bg/bg/news/1?a=b","kind":"gabrovo.bg","date":""},{"title":"а","url":"http://gabrovo.bg/x"},""" +
                    """{"title":"б","url":"/news/x"},{"title":"в","url":"javascript:alert(1)"},{"title":"г","url":"https://gabrovo.bg@evil.example/x"}]}""",
            ),
        )
        val source = YavoraSource("Община Габрово", "https://gabrovo.bg/bg/news/1?a=b", "gabrovo.bg")
        assertEquals(YavoraAiReply.Found("Първи абзац.\n\nВтори абзац.", YavoraOrigin.WEB, listOf(source), YavoraEngine.CLAUDE), ask(engine = YavoraEngine.CLAUDE))
        assertEquals(listOf(YavoraStep.SITE, YavoraStep.DEEP, YavoraStep.WEB, YavoraStep.WRITE), steps)
    }

    /** Claude не отговаря — отговаря резервата и това се вижда. */
    @Test fun theReserveIsNamed() {
        server.enqueue(stream("""{"done":true,"found":true,"from":"site","engine":"bggpt","answer":"Да.","sources":[]}"""))
        assertEquals(YavoraEngine.BGGPT, assertIs<YavoraAiReply.Found>(ask(engine = YavoraEngine.CLAUDE)).engine)
    }

    @Test fun plainJsonIsAcceptedToo() {
        // Повторен въпрос идва от кеша на сървъра — без поток.
        server.enqueue(json("""{"found":true,"from":"site","answer":"Да.","sources":[{"title":"За нас","url":"/about"}]}"""))
        assertEquals(YavoraAiReply.Found("Да.", YavoraOrigin.SITE, listOf(YavoraSource("За нас", server.url("/about").toString()))), ask())
        assertTrue(steps.isEmpty())
    }

    @Test fun tooManyQuestionsOverHttpAndInsideTheStream() {
        val text = "Твърде много въпроси наведнъж. Опитайте пак след минута."
        server.enqueue(json("""{"error":"$text"}""", 429).setHeader("Retry-After", "60"))
        assertFailed(YavoraAiReply.Reason.BUSY, text, ask())
        server.enqueue(stream("""{"step":"site"}""", """{"done":true,"status":429,"error":"$text"}"""))
        assertFailed(YavoraAiReply.Reason.BUSY, text, ask())
    }

    @Test fun termsAndPersonalFromTheServer() {
        server.enqueue(json("""{"error":"Нужно е първо да приемете условията.","terms":true}""", 400))
        assertFailed(YavoraAiReply.Reason.TERMS, "Нужно е първо да приемете условията.", ask())
        server.enqueue(stream("""{"done":true,"status":400,"error":"Лични данни.","personal":true}"""))
        assertFailed(YavoraAiReply.Reason.PERSONAL, "Лични данни.", ask())
    }

    @Test fun serverErrors() {
        for (code in listOf(400, 403, 500, 502, 503, 504)) {
            server.enqueue(json("""{"error":"BgGPT не отговаря."}""", code))
            assertFailed(YavoraAiReply.Reason.SERVER, "BgGPT не отговаря.", ask())
        }
        server.enqueue(stream("""{"done":true,"status":502,"error":"BgGPT не отговаря."}"""))
        assertFailed(YavoraAiReply.Reason.SERVER, "BgGPT не отговаря.", ask())
        for (r in listOf(
            json("<html>грешка</html>"), json("{}"), json("""{"found":"да"}"""), json("""{"found":true,"answer":" "}"""), json("", 404),
            stream("""{"done":true}"""),
        )) {
            server.enqueue(r)
            assertFailed(YavoraAiReply.Reason.SERVER, null, ask())
        }
    }

    // ── връзката ──

    @Test fun aStreamThatEndsWithoutTheAnswerIsOffline() {
        server.enqueue(stream("""{"step":"site"}""", """{"step":"wiki"}"""))
        assertFailed(YavoraAiReply.Reason.OFFLINE, null, ask())
        // Последният ред е отрязан по средата.
        server.enqueue(stream("""{"step":"site"}""", """{"done":true,"found":true,"answer":"Недовърш"""))
        assertFailed(YavoraAiReply.Reason.OFFLINE, null, ask())
        // Връзката пада по време на тялото.
        server.enqueue(stream("""{"step":"site"}""", """{"done":true,"found":false}""" + " ".repeat(20_000)).setSocketPolicy(SocketPolicy.DISCONNECT_DURING_RESPONSE_BODY))
        assertFailed(YavoraAiReply.Reason.OFFLINE, null, ask())
        assertEquals(3, server.requestCount, "въпросът не се праща втори път")
    }

    @Test fun offline() {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))
        assertFailed(YavoraAiReply.Reason.OFFLINE, null, ask())
        assertEquals(1, server.requestCount)
        server.shutdown()
        assertFailed(YavoraAiReply.Reason.OFFLINE, null, ask())
    }

    @Test fun theQuestionIsSentOnlyOnceAndNeverFollowsARedirect() {
        server.enqueue(json("""{"error":"Зает."}""", 503).setHeader("Retry-After", "0"))
        assertFailed(YavoraAiReply.Reason.SERVER, "Зает.", ask())
        server.enqueue(MockResponse().setResponseCode(307).setHeader("Location", "/other"))
        assertFailed(YavoraAiReply.Reason.SERVER, null, ask())
        server.enqueue(MockResponse().setResponseCode(408))
        assertFailed(YavoraAiReply.Reason.SERVER, null, ask())
        assertEquals(3, server.requestCount)
    }

    @Test fun aHugeReplyIsNotReadToTheEnd() {
        server.enqueue(stream("""{"step":"site"}""", "x".repeat(200_000), """{"done":true,"found":false}""").setChunkedBody("x".repeat(200_000), 8192))
        assertFailed(YavoraAiReply.Reason.SERVER, null, ask())
        server.enqueue(json("x".repeat(200_000)))
        assertFailed(YavoraAiReply.Reason.SERVER, null, ask())
    }

    @Test fun stepsArriveWhileTheAnswerIsStillBeingWritten() = runBlocking {
        val rows = """{"step":"site"}""" + "\n" + """{"step":"write"}""" + "\n"
        val done = """{"done":true,"found":false}""" + "\n"
        // Първите два реда идват веднага, останалото — след пауза.
        server.enqueue(stream().setChunkedBody(rows + done, rows.length).throttleBody(rows.length + 6L, 1500, TimeUnit.MILLISECONDS))
        val written = CompletableDeferred<Unit>()
        val reply = async(Dispatchers.IO) {
            ai.ask(q, emptyList(), YavoraEngine.BGGPT) { steps += it; if (it == YavoraStep.WRITE) written.complete(Unit) }
        }
        withTimeout(10_000) { written.await() }
        assertFalse(reply.isCompleted, "стъпките идват преди отговора")
        assertEquals(listOf(YavoraStep.SITE, YavoraStep.WRITE), steps.toList())
        assertEquals(YavoraAiReply.NotFound(null), reply.await())
    }

    @Test fun cancellingStopsTheCallAtOnce() = runBlocking {
        server.enqueue(stream("""{"step":"site"}""", " ".repeat(5000)).throttleBody(40, 1, TimeUnit.SECONDS))
        val started = CompletableDeferred<Unit>()
        val asking = async(Dispatchers.IO) { ai.ask(q, emptyList(), YavoraEngine.BGGPT) { steps += it; started.complete(Unit) } }
        withTimeout(10_000) { started.await() }
        withTimeout(3_000) { asking.cancelAndJoin() }
        assertTrue(asking.isCancelled)
        delay(50)
        assertEquals(listOf(YavoraStep.SITE), steps.toList())
        // И преди първия байт.
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))
        val waiting = async(Dispatchers.IO) { ai.ask(q, emptyList(), YavoraEngine.BGGPT) {} }
        server.takeRequest(5, TimeUnit.SECONDS)
        server.takeRequest(5, TimeUnit.SECONDS)
        withTimeout(3_000) { waiting.cancelAndJoin() }
        assertTrue(waiting.isCancelled)
    }

    @Test fun nothingIsKeptInTheHttpCache() = runBlocking {
        server.enqueue(json("""{"ready":true}""").setHeader("Cache-Control", "max-age=600"))
        assertEquals(YavoraReady(bggpt = true), ai.ready())
        server.enqueue(json("""{"found":false}""").setHeader("Cache-Control", "max-age=600"))
        ask()
        assertFalse(cache.urls().hasNext())
    }

    // ── App Check ──

    @Test fun theAppCheckTokenIsSentOnlyWhenThereIsOne() {
        val client = OkHttpClient()
        val base = server.url("/").toString()
        var token: String? = "app.check.token"
        var warmed = 0
        val proof = object : RequestAttestation {
            override suspend fun token() = token
            override fun warm() { warmed++ }
        }
        val ai = YavoraAiService(client, "ChApp/1.0", base, attestation = proof)
        val reports = YavoraReportService(client, "ChApp/1.0", base, attestation = proof)
        fun send() {
            server.enqueue(json("""{"found":false}"""))
            runBlocking { ai.ask(q, emptyList(), YavoraEngine.BGGPT) {} }
            server.enqueue(json("""{"ok":true}"""))
            runBlocking { reports.send(YavoraReport(YavoraReportReason.WRONG, q, "Отговор", YavoraOrigin.WIKI)) }
        }
        send()
        repeat(2) { assertEquals("app.check.token", server.takeRequest().getHeader("X-Firebase-AppCheck")) }
        // Без токен (без Google Play, без връзка) — същата заявка като досега.
        token = null
        send()
        repeat(2) {
            val r = server.takeRequest()
            assertNull(r.getHeader("X-Firebase-AppCheck"))
            assertEquals("1", r.getHeader("X-Yavora-App"))
        }
        // Проверката кой е включен не носи токен и не кара Google да проверява телефона — това е отделно решение.
        server.enqueue(json("""{"ready":true}"""))
        runBlocking { ai.ready() }
        assertNull(server.takeRequest().getHeader("X-Firebase-AppCheck"))
        assertEquals(0, warmed)
        runBlocking { ai.prepare() }
        assertEquals(1, warmed)
    }

    // ── докладите ──

    private fun report(question: String = q, reason: YavoraReportReason = YavoraReportReason.WRONG, origin: YavoraOrigin = YavoraOrigin.WIKI) =
        runBlocking { reports.send(YavoraReport(reason, question, "На 18 юли\n1837 г.", origin)) }

    @Test fun aReportFollowsTheContract() {
        server.enqueue(json("""{"ok":true}"""))
        assertEquals(YavoraReportResult.SENT, report())
        val r = server.takeRequest()
        assertEquals("POST /api/javora/report HTTP/1.1", r.requestLine)
        assertEquals("1", r.getHeader("X-Yavora-App"))
        for (h in listOf("Origin", "Referer", "Authorization")) assertNull(r.getHeader(h), h)
        assertEquals(
            mapOf("reason" to "wrong", "q" to q, "answer" to "На 18 юли 1837 г.", "from" to "wiki", "engine" to "bggpt"),
            r.json().mapValues { it.value.jsonPrimitive.content },
        )
    }

    @Test fun aReportNeverCarriesPersonalData() {
        server.enqueue(json("""{"ok":true}"""))
        assertEquals(YavoraReportResult.SENT, report("Чий е 0888 123 456", YavoraReportReason.OFFENSIVE, YavoraOrigin.SITE))
        val body = server.takeRequest().json()
        assertEquals(listOf("", "offensive", "site"), listOf("q", "reason", "from").map { body.getValue(it).jsonPrimitive.content })
    }

    @Test fun aReportThatIsNotAccepted() {
        for (r in listOf(json("""{"error":"Няма такъв адрес."}""", 404), json("""{"ok":false}"""), json("<html>"), json("""{"ok":true}""", 500), json("x".repeat(9000)))) {
            server.enqueue(r)
            assertEquals(YavoraReportResult.UNAVAILABLE, report())
        }
        server.shutdown()
        assertEquals(YavoraReportResult.OFFLINE, report())
    }
}
