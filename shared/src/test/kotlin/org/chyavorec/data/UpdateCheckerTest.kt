package org.chyavorec.data

import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.data.update.Checksums
import org.chyavorec.data.update.UpdateChecker
import org.chyavorec.data.update.UpdateManifestParser
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UpdateCheckerTest {
    private val manifestUrl = "https://github.com/plam4o4o-source/ch-app/releases/latest/download/update.json"
    private val sha = "a".repeat(64)

    private fun manifest(
        code: Int = 5,
        apk: String = "https://github.com/plam4o4o-source/ch-app/releases/download/v1.1.0/app.apk",
        minSdk: Int = 26,
        hash: String = sha,
        extra: String = "",
    ) = """
        {"versionCode": $code, "versionName": "1.1.0", "apkUrl": "$apk", "sha256": "$hash",
         "size": 12345, "minSdk": $minSdk, "notes": "Нова версия", "releaseUrl": "https://github.com/plam4o4o-source/ch-app/releases/tag/v1.1.0", "extra": 1$extra}
    """.trimIndent()

    @Test fun parsesValidManifest() {
        val info = (UpdateManifestParser.parse(manifest(), manifestUrl) as Outcome.Success).value
        assertEquals(5, info.versionCode)
        assertEquals("1.1.0", info.versionName)
        assertEquals(12345L, info.sizeBytes)
        assertEquals(26, info.minSdk)
        assertEquals("Нова версия", info.notes)
        // Без notes_en (по-старите update.json) — българският текст и в английския интерфейс.
        assertEquals("", info.notesEn)
        assertEquals("Нова версия", info.notesFor(english = true))
    }

    @Test fun englishNotesByUiLanguage() {
        val info = (UpdateManifestParser.parse(manifest(extra = ", \"notes_en\": \" New version \""), manifestUrl) as Outcome.Success).value
        assertEquals("New version", info.notesEn)
        assertEquals("New version", info.notesFor(english = true))
        assertEquals("Нова версия", info.notesFor(english = false))
    }

    @Test fun rejectsApkFromAnotherHost() {
        val r = UpdateManifestParser.parse(manifest(apk = "https://evil.example/app.apk"), manifestUrl)
        assertIs<Outcome.Failure>(r)
    }

    @Test fun rejectsPlainHttpApk() {
        assertFalse(UpdateManifestParser.trustedApkUrl("http://github.com/plam4o4o-source/ch-app/releases/download/v1/x.apk", manifestUrl))
        assertTrue(UpdateManifestParser.trustedApkUrl("https://github.com/plam4o4o-source/ch-app/releases/download/v1/x.apk", manifestUrl))
    }

    /** Същият хост не стига: файлът трябва да е от изданията на същото хранилище. */
    @Test fun rejectsApkFromAnotherRepositoryOnTheSameHost() {
        fun trusted(url: String) = UpdateManifestParser.trustedApkUrl(url, manifestUrl)
        assertFalse(trusted("https://github.com/x.apk"))
        assertFalse(trusted("https://github.com/evil/ch-app/releases/download/v1/x.apk"))
        assertFalse(trusted("https://github.com/plam4o4o-source/other/releases/download/v1/x.apk"))
        assertFalse(trusted("https://github.com/plam4o4o-source/ch-app/archive/x.apk"))
        assertFalse(trusted("https://github.com/plam4o4o-source/ch-app/releases/download/"))
        // „..“ (и кодирано) — OkHttp би излязъл от префикса.
        assertFalse(trusted("https://github.com/plam4o4o-source/ch-app/releases/download/../../../evil/r/releases/download/v1/x.apk"))
        assertFalse(trusted("https://github.com/plam4o4o-source/ch-app/releases/download/%2e%2e/%2E%2E/x.apk"))
        assertFalse(trusted("https://GITHUB.com.evil.example/plam4o4o-source/ch-app/releases/download/v1/x.apk"))
        assertTrue(trusted("https://GitHub.com/plam4o4o-source/ch-app/releases/download/v1.2.47/chitalishte-1.2.47.apk"))
        assertIs<Outcome.Failure>(UpdateManifestParser.parse(manifest(apk = "https://github.com/evil/repo/releases/download/v1/app.apk"), manifestUrl))
    }

    @Test fun rejectsBadChecksumAndMissingFields() {
        assertIs<Outcome.Failure>(UpdateManifestParser.parse(manifest(hash = "xyz"), manifestUrl))
        assertIs<Outcome.Failure>(UpdateManifestParser.parse("""{"versionName":"1"}""", manifestUrl))
        assertIs<Outcome.Failure>(UpdateManifestParser.parse("<html>", manifestUrl))
        assertIs<Outcome.Failure>(UpdateManifestParser.parse(manifest(code = 0), manifestUrl))
    }

    @Test fun uppercaseChecksumIsNormalised() {
        val info = (UpdateManifestParser.parse(manifest(hash = "AB".repeat(32)), manifestUrl) as Outcome.Success).value
        assertEquals("ab".repeat(32), info.sha256)
    }

    @Test fun newerOnlyWhenCodeHigherAndSdkSupported() {
        val info = (UpdateManifestParser.parse(manifest(code = 5, minSdk = 30), manifestUrl) as Outcome.Success).value
        assertTrue(UpdateChecker.isNewer(info, installedVersionCode = 4, sdkInt = 34))
        assertFalse(UpdateChecker.isNewer(info, installedVersionCode = 5, sdkInt = 34))
        assertFalse(UpdateChecker.isNewer(info, installedVersionCode = 6, sdkInt = 34))
        assertFalse(UpdateChecker.isNewer(info, installedVersionCode = 4, sdkInt = 29))
    }

    @Test fun pausedFlagIsTolerant() {
        fun paused(extra: String) = (UpdateManifestParser.parse(manifest(extra = extra), manifestUrl) as Outcome.Success).value.paused
        // Липсва → не е спряно (всички досегашни update.json).
        assertFalse(paused(""))
        assertTrue(paused(""", "paused": true"""))
        assertTrue(paused(""", "paused": "true""""))
        assertTrue(paused(""", "paused": 1"""))
        assertFalse(paused(""", "paused": false"""))
        assertFalse(paused(""", "paused": null"""))
        assertFalse(paused(""", "paused": "no""""))
        // Непознати полета (бележка към спирането, обект) не пречат.
        assertTrue(paused(""", "paused": true, "pausedReason": "срив при вход", "future": {"a": [1]}"""))
    }

    @Test fun pausedVersionIsNotOffered() {
        val info = (UpdateManifestParser.parse(manifest(code = 9, extra = ""","paused":true"""), manifestUrl) as Outcome.Success).value
        assertFalse(UpdateChecker.isNewer(info, installedVersionCode = 4, sdkInt = 34))
        assertTrue(UpdateChecker.isNewer(info.copy(paused = false), installedVersionCode = 4, sdkInt = 34))
    }

    private val dmBase = "https://github.com/plam4o4o-source/ch-app/releases/download/v1.1.0/app"

    private fun dmInfo(dm: String) = (UpdateManifestParser.parse(manifest(extra = """, "dm": $dm"""), manifestUrl) as Outcome.Success).value

    @Test fun dexMetadataParsedAndSelectedBySdk() {
        val info = dmInfo(
            """[{"minSdk": 28, "maxSdk": 30, "url": "$dmBase.v0_1_0_p.dm", "sha256": "${"b".repeat(64)}", "size": 2048},
                {"minSdk": 31, "maxSdk": null, "url": "$dmBase.v0_1_5_s.dm", "sha256": "${"C".repeat(64)}", "size": 4096, "format": "v0_1_5_s"}]""",
        )
        assertEquals(2, info.dexMetadata.size)
        // Под Android 9 — никой (PackageInstaller не приема .dm).
        assertNull(info.dexMetadataFor(26))
        assertNull(info.dexMetadataFor(27))
        assertEquals("$dmBase.v0_1_0_p.dm", info.dexMetadataFor(28)?.url)
        assertEquals("$dmBase.v0_1_0_p.dm", info.dexMetadataFor(30)?.url)
        assertEquals("$dmBase.v0_1_5_s.dm", info.dexMetadataFor(31)?.url)
        // Без горна граница — и бъдещите версии.
        assertEquals("$dmBase.v0_1_5_s.dm", info.dexMetadataFor(40)?.url)
        assertEquals("c".repeat(64), info.dexMetadataFor(36)?.sha256)
        assertEquals(2048L, info.dexMetadataFor(29)?.sizeBytes)
    }

    @Test fun dexMetadataIsOptionalAndNeverBreaksTheManifest() {
        // Липсва (всички досегашни update.json), не е списък или е повреден — обновяването е същото, без .dm.
        assertTrue(dmInfo("[]").dexMetadata.isEmpty())
        assertTrue((UpdateManifestParser.parse(manifest(), manifestUrl) as Outcome.Success).value.dexMetadata.isEmpty())
        assertTrue(dmInfo("null").dexMetadata.isEmpty())
        assertTrue(dmInfo("\"x\"").dexMetadata.isEmpty())
        assertTrue(dmInfo("""{"minSdk": 28}""").dexMetadata.isEmpty())
        assertTrue(dmInfo("[1, \"a\", null, []]").dexMetadata.isEmpty())
        val good = """{"minSdk": 31, "url": "$dmBase.s.dm", "sha256": "${"d".repeat(64)}"}"""
        // Лошите записи се пропускат, добрите остават.
        val info = dmInfo(
            """[
                {"minSdk": 28, "maxSdk": 30, "url": "https://evil.example/x.dm", "sha256": "${"a".repeat(64)}"},
                {"minSdk": 28, "maxSdk": 30, "url": "http://github.com/x.dm", "sha256": "${"a".repeat(64)}"},
                {"minSdk": 28, "maxSdk": 30, "url": "$dmBase.p.dm", "sha256": "xyz"},
                {"minSdk": 26, "maxSdk": 27, "url": "$dmBase.o.dm", "sha256": "${"a".repeat(64)}"},
                {"minSdk": 30, "maxSdk": 28, "url": "$dmBase.p.dm", "sha256": "${"a".repeat(64)}"},
                {"minSdk": 28, "maxSdk": 30, "url": "$dmBase.p.dm", "sha256": "${"a".repeat(64)}", "size": 999999999},
                {"maxSdk": 30, "url": "$dmBase.p.dm", "sha256": "${"a".repeat(64)}"},
                {"minSdk": 28, "maxSdk": 30, "url": 5, "sha256": "${"a".repeat(64)}"},
                $good
            ]""",
        )
        assertEquals(listOf("$dmBase.s.dm"), info.dexMetadata.map { it.url })
        assertNull(info.dexMetadataFor(30))
        assertNull(info.dexMetadataFor(31)?.sizeBytes)
        assertEquals(5, info.versionCode)
    }

    @Test fun checksum() {
        assertEquals(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            Checksums.sha256("".byteInputStream()),
        )
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            Checksums.sha256("abc".byteInputStream()),
        )
    }

    private lateinit var server: MockWebServer
    private val http = HttpFetcher(OkHttpClient.Builder().callTimeout(5, TimeUnit.SECONDS).build(), "test")

    @BeforeTest fun start() { server = MockWebServer().apply { start() } }
    @AfterTest fun stop() = server.shutdown()

    @Test fun checkerReturnsUpdateFromServer() = runTest {
        val url = server.url("/releases/latest/download/update.json").toString()
        val apk = server.url("/releases/download/v1.1.0/app.apk").toString()
        server.enqueue(MockResponse().setBody(manifest(code = 7, apk = apk)))
        val info = (UpdateChecker(http, url).check(installedVersionCode = 3, sdkInt = 34) as Outcome.Success).value
        assertEquals(7, info?.versionCode)
        assertEquals("no-cache", server.takeRequest().getHeader("Cache-Control"))
    }

    @Test fun checkerPausedReportsNoUpdate() = runTest {
        val url = server.url("/update.json").toString()
        server.enqueue(MockResponse().setBody(manifest(code = 7, apk = server.url("/a.apk").toString(), extra = ""","paused":true""")))
        assertNull((UpdateChecker(http, url).check(3, 34) as Outcome.Success).value)
    }

    @Test fun checkerUpToDate() = runTest {
        val url = server.url("/update.json").toString()
        server.enqueue(MockResponse().setBody(manifest(code = 3, apk = server.url("/a.apk").toString())))
        assertNull((UpdateChecker(http, url).check(3, 34) as Outcome.Success).value)
    }

    @Test fun checkerNoReleaseYet() = runTest {
        server.enqueue(MockResponse().setResponseCode(404))
        val r = UpdateChecker(http, server.url("/update.json").toString()).check(3, 34)
        assertEquals(AppError.NotFound, (r as Outcome.Failure).error)
    }

    @Test fun checkerDisabledWithoutUrl() = runTest {
        assertNull((UpdateChecker(http, "").check(3, 34) as Outcome.Success).value)
    }
}
