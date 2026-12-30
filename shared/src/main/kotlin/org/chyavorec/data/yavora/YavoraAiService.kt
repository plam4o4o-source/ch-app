package org.chyavorec.data.yavora

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.job
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import okhttp3.OkHttpClient
import okhttp3.Response
import org.chyavorec.core.Timings
import org.chyavorec.core.TrustedLinks
import org.chyavorec.data.yavora.YavoraHttp.Companion.flag
import org.chyavorec.data.yavora.YavoraHttp.Companion.number
import org.chyavorec.data.yavora.YavoraHttp.Companion.text
import java.io.IOException

/**
 * BgGPT и Claude през `<сайта>/api/javora` — договорът е описан в началото на `api/javora.js` на сайта:
 * `GET` → `{ready, claude?}`; `POST {q, terms, prev, stream: true}` → редове JSON (NDJSON): `{step}` … и последен
 * `{done: true, …отговорът}` или `{done: true, status, error}`. Приема се и един JSON без поток.
 *
 * Ключ няма: той е само на сървъра. Заглавието `X-Yavora-App: 1` замества липсващия Origin.
 * Въпрос с лични данни не тръгва изобщо; нищо не се пази и не се записва в дневника.
 */
class YavoraAiService(
    client: OkHttpClient,
    userAgent: String,
    private val baseUrl: String,
    io: CoroutineDispatcher = Dispatchers.IO,
    private val attestation: RequestAttestation = RequestAttestation.None,
) : YavoraAi {
    private val asking = YavoraHttp(client, userAgent, io, ASK_TIMEOUT_SECONDS, attestation)
    private val checking = YavoraHttp(client, userAgent, io, READY_TIMEOUT_SECONDS)
    private val endpoint = baseUrl.trimEnd('/') + PATH

    override suspend fun ready(): YavoraReady = try {
        // Екранът е отворен — токенът се подготвя, за да не чака първият въпрос.
        attestation.warm()
        checking.get(endpoint) { r ->
            val o = if (r.code == 200) YavoraHttp.parse(YavoraHttp.bounded(r, MAX_READY_BYTES).readUtf8()) else null
            YavoraReady(bggpt = o?.flag("ready") == true, claude = o?.flag("claude") == true)
        }
    } catch (_: IOException) {
        YavoraReady()
    }

    /** [onStep] се вика в нишката на мрежата, в реда на стъпките, преди да се върне отговорът. */
    override suspend fun ask(question: String, previous: List<String>, engine: YavoraEngine, onStep: (YavoraStep) -> Unit): YavoraAiReply {
        val q = YavoraText.question(question)
        if (YavoraRules.isPersonal(q)) return failed(YavoraAiReply.Reason.PERSONAL)
        // Същите проверки и текстове като на сървъра — невалидното не тръгва.
        if (q.length < YavoraRules.MIN_QUESTION) return failed(YavoraAiReply.Reason.SERVER, "Напишете въпроса си.")
        if (q.length > engine.maxQuestion) {
            return failed(YavoraAiReply.Reason.SERVER, "Въпросът е твърде дълъг — до ${engine.maxQuestion} знака.")
        }
        val job = currentCoroutineContext().job
        return try {
            // Само колко е отнело и как е завършило — без въпроса и отговора.
            Timings.measure(Timings.Work.YAVORA, ::outcome) {
                asking.post(endpoint, body(q, previous, engine), "application/x-ndjson, application/json") { r ->
                    read(r) { step -> if (job.isActive) onStep(step) }
                }
            }
        } catch (_: YavoraHttp.TooLargeException) {
            failed(YavoraAiReply.Reason.SERVER)
        } catch (_: IOException) {
            failed(YavoraAiReply.Reason.OFFLINE)
        }
    }

    private fun outcome(r: YavoraAiReply): String = when (r) {
        is YavoraAiReply.Found -> "ok"
        is YavoraAiReply.NotFound -> "not_found"
        is YavoraAiReply.Failed -> r.reason.name.lowercase()
    }

    private fun body(q: String, previous: List<String>, engine: YavoraEngine): JsonObject = buildJsonObject {
        put("q", q)
        put("terms", engine.terms)
        putJsonArray("prev") { previousToSend(q, previous).forEach { add(JsonPrimitive(it)) } }
        put("stream", true)
    }

    private fun previousToSend(q: String, previous: List<String>): List<String> = previous.map(YavoraText::question)
        .filter { it != q && it.length in YavoraRules.MIN_QUESTION..YavoraRules.MAX_QUESTION && !YavoraRules.isPersonal(it) }
        .takeLast(YavoraRules.MAX_PREVIOUS)

    private fun read(r: Response, onStep: (YavoraStep) -> Unit): YavoraAiReply {
        val source = YavoraHttp.bounded(r, MAX_REPLY_BYTES)
        if (r.body.contentType()?.subtype?.contains("ndjson") != true) {
            return YavoraHttp.parse(source.readUtf8())?.let { reply(it, r.code) } ?: failed(reasonOf(r.code))
        }
        while (true) {
            // Прекъснат последен ред не е JSON — прескача се и потокът свършва без „done“.
            val row = YavoraHttp.parse(source.readUtf8Line() ?: break) ?: continue
            if (row.flag("done") == true) return reply(row, r.code)
            STEPS[row.text("step")]?.let(onStep)
        }
        return failed(if (r.code == 200) YavoraAiReply.Reason.OFFLINE else reasonOf(r.code))
    }

    /** Отговорът на сървъра; кодът е от HTTP или от полето `status` в последния ред на потока. */
    private fun reply(o: JsonObject, httpCode: Int): YavoraAiReply {
        val code = o.number("status") ?: httpCode
        val error = o.text("error")?.let(YavoraText::question)?.take(MAX_ERROR)?.ifEmpty { null }
        val found = o.flag("found")
        return when {
            o.flag("personal") == true -> failed(YavoraAiReply.Reason.PERSONAL, error)
            o.flag("terms") == true -> failed(YavoraAiReply.Reason.TERMS, error)
            code != 200 || error != null || found == null -> failed(reasonOf(code), error)
            !found -> YavoraAiReply.NotFound(
                article = o.text("article")?.let(YavoraText::question)?.take(MAX_ARTICLE)?.ifEmpty { null },
                near = (o["near"] as? JsonObject)?.let { source(it, YavoraOrigin.SITE) },
                engine = engine(o),
            )
            else -> found(o)
        }
    }

    private fun found(o: JsonObject): YavoraAiReply {
        val answer = YavoraText.paragraphs(o.text("answer").orEmpty()).take(MAX_ANSWER)
        if (answer.isEmpty()) return failed(YavoraAiReply.Reason.SERVER)
        val origin = when (o.text("from")) {
            "wiki" -> YavoraOrigin.WIKI
            "web" -> YavoraOrigin.WEB
            else -> YavoraOrigin.SITE
        }
        val sources = (o["sources"] as? JsonArray).orEmpty().mapNotNull { source(it as? JsonObject ?: return@mapNotNull null, origin) }
        return YavoraAiReply.Found(answer, origin, sources.distinctBy { it.url }.take(MAX_SOURCES), engine(o))
    }

    /** Кой е отговорил: при питане към Claude може да е и резервата. Сървър без полето е само с BgGPT. */
    private fun engine(o: JsonObject) = if (o.text("engine") == "claude") YavoraEngine.CLAUDE else YavoraEngine.BGGPT

    /** Източник от сайта (относителен път), от статия в bg.wikipedia.org или — при [YavoraOrigin.WEB] — страница с https; друг адрес отпада. */
    private fun source(o: JsonObject, origin: YavoraOrigin): YavoraSource? {
        fun field(key: String) = YavoraText.question(o.text(key).orEmpty()).take(MAX_FIELD)
        val raw = o.text("url") ?: return null
        val url = when (origin) {
            YavoraOrigin.SITE -> siteUrl(raw)
            YavoraOrigin.WIKI -> raw.takeIf(::isWikiArticle)
            YavoraOrigin.WEB -> raw.takeIf { TrustedLinks.parse(it)?.scheme == "https" }
        } ?: return null
        val title = field("title").ifEmpty { return null }
        return YavoraSource(title, url, field("kind"), field("date"))
    }

    private fun siteUrl(path: String): String? {
        if (!path.startsWith("/") || path.startsWith("//")) return null
        return (baseUrl.trimEnd('/') + path).takeIf { TrustedLinks.isSiteUrl(it, baseUrl) }
    }

    private fun isWikiArticle(url: String): Boolean {
        val link = TrustedLinks.parse(url) ?: return false
        return url.startsWith(WIKI) && link.scheme == "https" && link.host == "bg.wikipedia.org" && link.port == -1 &&
            url.length > WIKI.length && link.path.split('/').none { it == ".." || it == "." }
    }

    private fun reasonOf(code: Int) = if (code == 429) YavoraAiReply.Reason.BUSY else YavoraAiReply.Reason.SERVER

    private fun failed(reason: YavoraAiReply.Reason, message: String? = null) = YavoraAiReply.Failed(reason, message)

    companion object {
        const val PATH = "/api/javora"

        /** Две питания към модела и Уикипедия — сървърът има до 60 с. */
        const val ASK_TIMEOUT_SECONDS = 60L
        private const val READY_TIMEOUT_SECONDS = 15L
        private const val MAX_READY_BYTES = 4L * 1024
        internal const val MAX_REPLY_BYTES = 64L * 1024
        private const val MAX_ANSWER = 4000
        private const val MAX_ERROR = 300
        private const val MAX_ARTICLE = 80
        private const val MAX_FIELD = 200
        private const val MAX_SOURCES = 5
        private const val WIKI = "https://bg.wikipedia.org/wiki/"
        private val STEPS = mapOf(
            "site" to YavoraStep.SITE, "deep" to YavoraStep.DEEP, "wiki" to YavoraStep.WIKI,
            "web" to YavoraStep.WEB, "write" to YavoraStep.WRITE,
        )
    }
}
