"""TEMPORARY (debug/w30-check, v159check): the test patches of the devDebug build of the ЯВОРА check (wave39). Not app
code; applied only in the workflow's dev build.
  w34-devstamp.py --nosecure — no FLAG_SECURE, the demo reader „Тихомир Демо Читател“
  TestYavoraDemo  — an OkHttp interceptor on the two ЯВОРА clients (YavoraAiService, YavoraReportService): it answers
                    /api/javora (GET ready, POST ask — NDJSON with ~1.5 s between the steps) and /api/javora/report
                    INSIDE the app and never calls proceed — nothing of ЯВОРА reaches the site. Flag files in the app's
                    files/ choose the reply: y-notready, y-wiki, y-notfound, y-article, y-near (found:false + near + article, 93a15e5), y-claude (GET claude:true; a POST with terms 2026-12-c is answered by Claude: steps site→deep→wiki→web→write and a long 3-paragraph site answer; y-web — a web answer with an https source; y-reserve — engine bggpt), every POST line in the log ends with terms=…, y-429, y-cut, y-terms,
                    y-report404, y-offline (throws as without a connection), y-fast (0.3 s steps) (default: ready, an answer from the site, report ok). Every answered request adds a
                    line to files/yavora-demo-log (method, path, flags — not the question).
  TestYavoraGuard — a NETWORK interceptor on the app's base OkHttp client (all clients are made from it): a request
                    to a path that starts with /api/javora that got as far as the network is NOT sent — it throws, adds
                    a line to files/yavora-leak-log and prints „YAVORA-LEAK“ (the harness asserts it stays empty).
"""
import os
import pathlib
import runpy
import sys

here = os.path.dirname(os.path.abspath(__file__))
argv = sys.argv
sys.argv = [argv[0], '--nosecure']
try:
    runpy.run_path(os.path.join(here, 'w34-devstamp.py'), run_name='__main__')
except SystemExit as e:
    if e.code not in (0, None):
        raise
sys.argv = argv


def sub(path, old, new):
    p = pathlib.Path(path)
    s = p.read_text(encoding='utf-8')
    n = s.count(old)
    if n != 1:
        print(f'w39 devstamp: {path}: expected 1 match, found {n}: {old!r}')
        sys.exit(1)
    p.write_text(s.replace(old, new), encoding='utf-8')
    print(f'w39 devstamp: {path}: ok')


AC = 'app/src/main/kotlin/org/chyavorec/app/di/AppContainer.kt'
sub(AC, 'val okHttp by lazy { okHttpOverride ?: NetworkModule.okHttp(context, userAgent) }',
    'val okHttp by lazy { okHttpOverride ?: NetworkModule.okHttp(context, userAgent).newBuilder().addNetworkInterceptor(TestYavoraGuard(context.filesDir)).build() }')
sub(AC, 'ai = YavoraAiService(okHttp, userAgent, config.siteBaseUrl),',
    'ai = YavoraAiService(okHttp.newBuilder().addInterceptor(TestYavoraDemo(context.filesDir)).build(), userAgent, config.siteBaseUrl),')
sub(AC, 'reports = YavoraReportService(okHttp, userAgent, config.siteBaseUrl),',
    'reports = YavoraReportService(okHttp.newBuilder().addInterceptor(TestYavoraDemo(context.filesDir)).build(), userAgent, config.siteBaseUrl),')

pathlib.Path('app/src/main/kotlin/org/chyavorec/app/di/TestYavoraDemo.kt').write_text(r'''package org.chyavorec.app.di

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import okio.BufferedSource
import okio.Source
import okio.Timeout
import okio.buffer
import java.io.File
import java.io.IOException

/**
 * TEMPORARY test-only patch of the devDebug build of the emulator check (debug/w30-check, v159check) — not app code.
 * Answers ЯВОРА's /api/javora and /api/javora/report inside the app; [Interceptor.Chain.proceed] is never called.
 */
class TestYavoraDemo(private val files: File) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        val path = req.url.encodedPath
        val flags = FLAGS.filter { File(files, it).exists() }
        val terms = if (req.method == "POST" && path == "/api/javora") " terms=" + terms(req) else ""
        record(files, "yavora-demo-log", "${req.method} $path ${flags.joinToString(",")}$terms")
        if ("y-offline" in flags) throw IOException("test: no connection")
        val gap = if (File(files, "y-fast").exists()) 300L else 1500L
        return when {
            path == "/api/javora/report" ->
                if ("y-report404" in flags) json(req, 404, "{\"error\":\"not found\"}") else json(req, 200, "{\"ok\":true}")
            path == "/api/javora" && req.method == "GET" -> json(req, 200, when {
                "y-notready" in flags -> "{\"ready\":false}"
                "y-claude" in flags -> "{\"ready\":true,\"claude\":true}"
                else -> "{\"ready\":true}"
            })
            path == "/api/javora" && req.method == "POST" -> {
                val q = question(req)
                val claude = "y-claude" in flags && terms(req) == "2026-12-c"
                when {
                    claude && "y-reserve" in flags -> stream(
                        req,
                        listOf("{\"step\":\"site\"}", "{\"step\":\"write\"}",
                            "{\"done\":true,\"found\":true,\"from\":\"site\",\"engine\":\"bggpt\",\"answer\":\"(тестов отговор на резервата BgGPT) Читалището е отворено от понеделник до петък. Въпрос: " + esc(q) + "\",\"sources\":[{\"title\":\"Контакти\",\"url\":\"/kontakti\",\"kind\":\"страница\",\"date\":\"\"}]}"),
                        gap,
                    )
                    claude && "y-web" in flags -> stream(
                        req,
                        listOf("{\"step\":\"site\"}", "{\"step\":\"web\"}", "{\"step\":\"write\"}",
                            "{\"done\":true,\"found\":true,\"from\":\"web\",\"engine\":\"claude\",\"answer\":\"(тестов отговор на Claude от интернет) Това е проверка на отговор с източник извън сайта. Въпрос: " + esc(q) + "\",\"sources\":[{\"title\":\"Example Domain (тестова страница)\",\"url\":\"https://example.com/\",\"kind\":\"example.com\",\"date\":\"\"}]}"),
                        gap,
                    )
                    claude && "y-429" !in flags && "y-cut" !in flags && "y-terms" !in flags && "y-near" !in flags && "y-notfound" !in flags && "y-article" !in flags -> stream(
                        req,
                        listOf("{\"step\":\"site\"}", "{\"step\":\"deep\"}", "{\"step\":\"wiki\"}", "{\"step\":\"web\"}", "{\"step\":\"write\"}",
                            "{\"done\":true,\"found\":true,\"from\":\"site\",\"engine\":\"claude\",\"answer\":\"" + LONG + " Въпрос: " + esc(q) + "\",\"sources\":[{\"title\":\"Контакти\",\"url\":\"/kontakti\",\"kind\":\"страница\",\"date\":\"\"},{\"title\":\"С хоро и песен във Водица\",\"url\":\"/news/s-horo-i-pesen-vav-voditsa\",\"kind\":\"новина\",\"date\":\"26 септември 2026 г.\"}]}"),
                        gap,
                    )
                    "y-429" in flags -> json(req, 429, "{\"error\":\"Твърде много въпроси за минута. Опитайте след малко.\",\"status\":429}")
                    "y-cut" in flags -> stream(req, listOf("{\"step\":\"site\"}", "{\"step\":\"write\"}", "{\"done\":tr"), gap, cut = true)
                    "y-terms" in flags -> stream(req, listOf("{\"step\":\"site\"}", "{\"done\":true,\"status\":403,\"terms\":true,\"error\":\"Условията на BgGPT са променени.\"}"), gap)
                    "y-near" in flags -> stream(
                        req,
                        listOf("{\"step\":\"site\"}", "{\"step\":\"wiki\"}",
                            "{\"done\":true,\"found\":false,\"article\":\"Водица\",\"near\":{\"title\":\"С хоро и песен във Водица\",\"url\":\"/news/s-horo-i-pesen-vav-voditsa\",\"kind\":\"новина\",\"date\":\"26 септември 2026 г.\"}}"),
                        gap,
                    )
                    "y-notfound" in flags || "y-article" in flags -> stream(
                        req,
                        listOf("{\"step\":\"site\"}", "{\"step\":\"wiki\"}",
                            if ("y-article" in flags) "{\"done\":true,\"found\":false,\"article\":\"Васил Левски\"}" else "{\"done\":true,\"found\":false}"),
                        gap,
                    )
                    "y-wiki" in flags -> stream(
                        req,
                        listOf("{\"step\":\"site\"}", "{\"step\":\"wiki\"}", "{\"step\":\"write\"}",
                            "{\"done\":true,\"found\":true,\"from\":\"wiki\",\"answer\":\"(тестов отговор от Уикипедия) Васил Левски е роден на 18 юли 1837 г. в Карлово. Въпрос: " + esc(q) + "\",\"sources\":[{\"title\":\"Васил Левски\",\"url\":\"https://bg.wikipedia.org/wiki/Васил_Левски\",\"kind\":\"Уикипедия\",\"date\":\"\"}]}"),
                        gap,
                    )
                    else -> stream(
                        req,
                        listOf("{\"step\":\"site\"}", "{\"step\":\"write\"}",
                            "{\"done\":true,\"found\":true,\"from\":\"site\",\"answer\":\"(тестов отговор от сайта) Читалището е отворено от понеделник до петък. Въпрос: " + esc(q) + "\",\"sources\":[{\"title\":\"Контакти\",\"url\":\"/kontakti\",\"kind\":\"страница\",\"date\":\"\"}]}"),
                        gap,
                    )
                }
            }
            else -> json(req, 404, "{\"error\":\"not found\"}")
        }
    }

    private fun question(req: Request): String = runCatching {
        val b = Buffer(); req.body?.writeTo(b)
        Regex("\"q\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").find(b.readUtf8())?.groupValues?.get(1).orEmpty()
    }.getOrDefault("")

    private fun terms(req: Request): String = runCatching {
        val b = Buffer(); req.body?.writeTo(b)
        Regex("\"terms\"\\s*:\\s*\"([^\"]*)\"").find(b.readUtf8())?.groupValues?.get(1).orEmpty()
    }.getOrDefault("")

    private fun esc(s: String) = s.replace("\\", "\\\\").replace("\"", "\\\"").take(120)

    private fun json(req: Request, code: Int, body: String): Response = Response.Builder()
        .request(req).protocol(Protocol.HTTP_1_1).code(code).message(if (code == 200) "OK" else "Error")
        .body(body.toResponseBody("application/json; charset=utf-8".toMediaType())).build()

    private fun stream(req: Request, lines: List<String>, gapMs: Long, cut: Boolean = false): Response = Response.Builder()
        .request(req).protocol(Protocol.HTTP_1_1).code(200).message("OK")
        .body(SlowBody(lines, gapMs, cut)).build()

    private class SlowBody(lines: List<String>, gapMs: Long, cut: Boolean) : ResponseBody() {
        private val src: BufferedSource = SlowLines(lines, gapMs, cut).buffer()
        override fun contentType() = "application/x-ndjson; charset=utf-8".toMediaType()
        override fun contentLength() = -1L
        override fun source(): BufferedSource = src
    }

    /** One line every [gapMs] (the first at once); [cut] — the last line without its newline, then the end. */
    private class SlowLines(private val lines: List<String>, private val gapMs: Long, private val cut: Boolean) : Source {
        private var i = 0
        @Volatile private var closed = false
        override fun read(sink: Buffer, byteCount: Long): Long {
            if (closed || i >= lines.size) return -1
            if (i > 0) Thread.sleep(gapMs)
            if (closed) return -1
            val last = i == lines.size - 1
            val bytes = (lines[i++] + if (cut && last) "" else "\n").toByteArray(Charsets.UTF_8)
            sink.write(bytes)
            return bytes.size.toLong()
        }
        override fun timeout(): Timeout = Timeout.NONE
        override fun close() { closed = true }
    }

    companion object {
        val FLAGS = listOf("y-notready", "y-wiki", "y-notfound", "y-article", "y-429", "y-cut", "y-terms", "y-report404", "y-fast", "y-offline", "y-near", "y-claude", "y-web", "y-reserve")
        /** The long answer of Claude: three paragraphs (a blank line between them, as the server sends them). */
        const val LONG = "(тестов дълъг отговор на Claude, абзац 1) Народно читалище „Васил Левски – 1922“ в село Яворец е основано от местни учители и младежи, които искали селото да има място за книги, четене и събрания. Първите години библиотеката била малка, а представленията се играели в училището. С времето читалището събрало книги, носии и снимки и станало дом на самодейците от селото.\\n\\n(абзац 2) Днес в читалището работят библиотека, фолклорна група „Явор“, клуб за народни танци и детски кръжоци. Групата участва в събори и фестивали в цялата област, а децата се учат на песни, танци и обичаи. Библиотеката дава книги за дома, помага с търсене в каталога и подготвя четения и празници за малки и големи.\\n\\n(абзац 3) Ако искате да научите повече, вижте страниците на сайта за историята, клубовете и събитията или се свържете с читалището по телефона в работно време. Този текст е само тестов отговор за проверката на приложението и не е истинска справка."
        fun record(files: File, name: String, line: String) {
            runCatching { File(files, name).appendText("${System.currentTimeMillis()} $line\n") }
            println("YAVORA-DEMO $name: $line")
        }
    }
}

/** TEMPORARY test-only guard (v159check): no request to /api/javora… leaves the phone, whichever client made it. */
class TestYavoraGuard(private val files: File) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        if (req.url.encodedPath.startsWith("/api/javora")) {
            TestYavoraDemo.record(files, "yavora-leak-log", "BLOCKED ${req.method} ${req.url.encodedPath}")
            println("YAVORA-LEAK blocked ${req.method} ${req.url.encodedPath}")
            throw IOException("blocked by the test guard (v159check)")
        }
        return chain.proceed(req)
    }
}
''', encoding='utf-8')
print('w39 devstamp: TestYavoraDemo.kt written — ЯВОРА answered inside the app, the network guard on the base client')
