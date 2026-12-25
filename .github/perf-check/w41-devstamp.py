"""TEMPORARY (debug/w30-check, v161check): the devDebug test patches of the 1.2.61 check (wave41). Not app code.
  w39-devstamp.py — no FLAG_SECURE, the demo reader, ЯВОРА answered inside the app + its network guard (unchanged)
  TestSiteFake    — an APPLICATION interceptor on the app's base OkHttp client: while files/fake-site exists it answers
                    /data/news.json and /data/app-messages.json from files/fake-news.json and files/fake-messages.json
                    INSIDE the app (never proceed), with an ETag (sha-1 of the body) and 304 for a matching
                    If-None-Match, so the app's conditional-request path runs as against the site. Each answer adds a
                    line to files/fake-site-log (method, path, status, the If-None-Match given).
  TestSiteGuard   — a NETWORK interceptor: a request to either path that got as far as the network is NOT sent (it
                    throws), adds a line to files/fake-site-leak and prints „SITE-LEAK“ (the harness asserts 0).
Everything else (rss.xml, pictures, other pages) goes to the public site as before — read-only GETs.
"""
import os
import pathlib
import runpy
import sys

here = os.path.dirname(os.path.abspath(__file__))
runpy.run_path(os.path.join(here, 'w39-devstamp.py'), run_name='__main__')

AC = pathlib.Path('app/src/main/kotlin/org/chyavorec/app/di/AppContainer.kt')
s = AC.read_text(encoding='utf-8')
old = '.newBuilder().addNetworkInterceptor(TestYavoraGuard(context.filesDir)).build() }'
if s.count(old) != 1:
    print(f'w41 devstamp: expected 1 match in {AC}: {old!r}')
    sys.exit(1)
s = s.replace(old, '.newBuilder().addInterceptor(TestSiteFake(context.filesDir)).addNetworkInterceptor(TestYavoraGuard(context.filesDir)).addNetworkInterceptor(TestSiteGuard(context.filesDir)).build() }')
AC.write_text(s, encoding='utf-8')
print(f'w41 devstamp: {AC}: ok')

pathlib.Path('app/src/main/kotlin/org/chyavorec/app/di/TestSiteFake.kt').write_text(r'''package org.chyavorec.app.di

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.File
import java.io.IOException
import java.security.MessageDigest

/**
 * TEMPORARY test-only patch of the devDebug build of the emulator check (debug/w30-check, v161check) — not app code.
 * While files/fake-site exists: /data/news.json and /data/app-messages.json are answered from files/ inside the app.
 */
class TestSiteFake(private val files: File) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        val path = req.url.encodedPath
        val name = when (path) {
            "/data/news.json" -> "fake-news.json"
            "/data/app-messages.json" -> "fake-messages.json"
            else -> null
        }
        if (name == null || !File(files, "fake-site").exists()) return chain.proceed(req)
        val body = File(files, name).takeIf { it.exists() }?.readBytes() ?: "[]".toByteArray()
        val etag = "\"" + MessageDigest.getInstance("SHA-1").digest(body).joinToString("") { "%02x".format(it) }.take(20) + "\""
        val inm = req.header("If-None-Match")
        val code = if (inm != null && inm == etag) 304 else 200
        record(files, "fake-site-log", "${req.method} $path $code inm=${inm ?: "-"} etag=$etag")
        val b = Response.Builder().request(req).protocol(Protocol.HTTP_1_1).code(code).message(if (code == 200) "OK" else "Not Modified")
            .header("ETag", etag).header("Cache-Control", "no-cache")
        return if (code == 304) b.body(ByteArray(0).toResponseBody(null)).build()
        else b.body(body.toResponseBody("application/json; charset=utf-8".toMediaType())).build()
    }

    companion object {
        fun record(files: File, name: String, line: String) {
            runCatching { File(files, name).appendText("${System.currentTimeMillis()} $line\n") }
            println("FAKE-SITE $name: $line")
        }
    }
}

/** TEMPORARY test-only guard (v161check): no request to /data/news.json or /data/app-messages.json leaves the phone. */
class TestSiteGuard(private val files: File) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        val path = req.url.encodedPath
        if (path == "/data/news.json" || path == "/data/app-messages.json") {
            TestSiteFake.record(files, "fake-site-leak", "BLOCKED ${req.method} $path")
            println("SITE-LEAK blocked ${req.method} $path")
            throw IOException("blocked by the test guard (v161check)")
        }
        return chain.proceed(req)
    }
}
''', encoding='utf-8')
print('w41 devstamp: TestSiteFake.kt written — news.json / app-messages.json answered inside the app, the guard on the network')
