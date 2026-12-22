"""TEMPORARY (debug/w30-check, v158check): the test patches of the devDebug builds of the 1.2.58 check (and of the
1.2.57 base dev build for the upgrade). As w37-devstamp.py, plus the flag w38-nodues (the dues request answers 404 →
the dues line „unknown“). Not app code;
applied only in the workflow's dev builds.
  (always)  w34-devstamp.py --nosecure — no FLAG_SECURE, the demo reader „Тихомир Демо Читател“ (the reader services of
            devDebug are the local demo already)
  --member  a demo member of the chitalishte: every request of the member-card client (MemberCardClient →
            /api/members/…) is answered INSIDE the app by TestMemberDemo (an OkHttp interceptor that never calls the
            network) with a demo card and demo dues, so the member states of „Моето“ (member only, the two-card
            wallet) can be reached without the real bridge. The member sign-in screen of this build carries the marker
            „ТЕСТОВО ДЕМО“ in its heading — the harness types the dummy number only when it sees the marker.
            Flag files in the app's files/: w37-unpaid — this year's dues unpaid; w38-nodues — no dues (404).
"""
import os
import pathlib
import runpy
import sys

here = os.path.dirname(os.path.abspath(__file__))
member = '--member' in sys.argv[1:]
argv = sys.argv
sys.argv = [argv[0], '--nosecure']
try:
    runpy.run_path(os.path.join(here, 'w34-devstamp.py'), run_name='__main__')
except SystemExit as e:
    if e.code not in (0, None):
        raise
sys.argv = argv
if not member:
    sys.exit(0)


def sub(path, old, new):
    p = pathlib.Path(path)
    s = p.read_text(encoding='utf-8')
    n = s.count(old)
    if n != 1:
        print(f'w37 devstamp: {path}: expected 1 match, found {n}: {old!r}')
        sys.exit(1)
    p.write_text(s.replace(old, new), encoding='utf-8')
    print(f'w37 devstamp: {path}: ok')


sub('app/src/main/kotlin/org/chyavorec/app/di/AppContainer.kt',
    'private val membersHttp by lazy { HttpFetcher(okHttp.newBuilder().cache(null).build(), userAgent) }',
    'private val membersHttp by lazy { HttpFetcher(okHttp.newBuilder().cache(null).addInterceptor(TestMemberDemo(context.filesDir)).build(), userAgent) }')
sub('app/src/main/res/values/strings.xml',
    '<string name="member_login_heading">Електронна членска карта</string>',
    '<string name="member_login_heading">Електронна членска карта · ТЕСТОВО ДЕМО</string>')

pathlib.Path('app/src/main/kotlin/org/chyavorec/app/di/TestMemberDemo.kt').write_text('''package org.chyavorec.app.di

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * TEMPORARY test-only patch of the devDebug build of the emulator check (debug/w30-check, v157check / v158check) — not app code.
 * Every request of the member-card client is answered here with demo data; [Interceptor.Chain.proceed] is never
 * called, so nothing reaches the network.
 */
class TestMemberDemo(private val files: File) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        val path = req.url.encodedPath
        val now = Instant.now()
        val year = LocalDate.now().year
        val unpaid = File(files, "w37-unpaid").exists()
        val dues = if (unpaid) "unpaid" else "paid"
        val noDues = File(files, "w38-nodues").exists()
        val body = when {
            path.endsWith("/v1/auth/login") || path.endsWith("/v1/auth/refresh") ->
                "{\\"accessToken\\":\\"test-demo-access\\",\\"refreshToken\\":\\"test-demo-refresh\\",\\"expiresIn\\":3600,\\"memberNumber\\":\\"1\\"}"
            path.endsWith("/v1/auth/logout") -> "{}"
            path.endsWith("/v1/me/card") ->
                "{\\"organization\\":\\"yavorec\\",\\"memberNumber\\":\\"1\\",\\"fullName\\":\\"Тихомир Демо Член\\"," +
                    "\\"kind\\":\\"regular\\",\\"kindText\\":\\"Действителен член\\",\\"since\\":\\"2019-03-14\\"," +
                    "\\"status\\":\\"active\\",\\"statusText\\":\\"Активен\\",\\"duesYear\\":$year,\\"duesStatus\\":\\"$dues\\"," +
                    "\\"qr\\":{\\"payload\\":\\"CHM2:TEST-DEMO-NOT-A-CARD\\",\\"expiresAt\\":\\"${now.plus(5, ChronoUnit.MINUTES)}\\"}," +
                    "\\"pass\\":{\\"payload\\":\\"CHM2:TEST-DEMO-PASS\\",\\"expiresAt\\":\\"${now.plus(14, ChronoUnit.DAYS)}\\"}," +
                    "\\"generated\\":\\"$now\\"}"
            path.endsWith("/v1/me/dues") && noDues -> return reply(req, 404, "{\\"error\\":\\"not_found\\"}")
            path.endsWith("/v1/me/dues") ->
                "{\\"year\\":$year,\\"amount\\":10.0,\\"currency\\":\\"EUR\\",\\"deadline\\":\\"$year-12-31\\",\\"status\\":\\"$dues\\"," +
                    "\\"years\\":[" +
                    (if (unpaid) "{\\"year\\":$year,\\"status\\":\\"unpaid\\",\\"amount\\":10.0}"
                    else "{\\"year\\":$year,\\"status\\":\\"paid\\",\\"amount\\":10.0,\\"paidOn\\":\\"$year-03-02\\"}") +
                    ",{\\"year\\":${year - 1},\\"status\\":\\"paid\\",\\"amount\\":10.0,\\"paidOn\\":\\"${year - 1}-02-20\\"}" +
                    ",{\\"year\\":${year - 2},\\"status\\":\\"paid\\",\\"amount\\":10.0,\\"paidOn\\":\\"${year - 2}-04-11\\"}]," +
                    "\\"generated\\":\\"$now\\"}"
            else -> return reply(req, 404, "{\\"error\\":\\"not_found\\"}")
        }
        return reply(req, 200, body)
    }

    private fun reply(req: Request, code: Int, body: String): Response = Response.Builder()
        .request(req)
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message(if (code == 200) "OK" else "Not Found")
        .body(body.toResponseBody("application/json; charset=utf-8".toMediaType()))
        .build()
}
''', encoding='utf-8')
print('w37 devstamp: TestMemberDemo.kt written — the member demo (no network) and the marker in the sign-in heading')
