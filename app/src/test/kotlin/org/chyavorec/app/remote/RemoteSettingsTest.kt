package org.chyavorec.app.remote

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.chyavorec.app.AppConfig
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.data.local.SettingsStore
import org.chyavorec.app.diagnostics.AppDiagnostics
import org.chyavorec.app.diagnostics.AppTelemetry
import org.chyavorec.app.diagnostics.RouteFrames
import org.chyavorec.app.diagnostics.Telemetry
import org.chyavorec.app.network.NetworkLabel
import org.chyavorec.app.ui.components.Season
import org.chyavorec.app.ui.components.decorFor
import org.chyavorec.app.ui.components.seasonFor
import org.chyavorec.app.ui.screens.home.HomeNotice
import org.chyavorec.app.ui.screens.home.homeNotices
import org.chyavorec.core.AppClock
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.Timings
import org.chyavorec.data.yavora.YavoraAi
import org.chyavorec.data.yavora.YavoraAiReply
import org.chyavorec.data.yavora.YavoraEngine
import org.chyavorec.data.yavora.YavoraReady
import org.chyavorec.data.yavora.YavoraStep
import org.chyavorec.domain.model.RemoteFlags
import org.chyavorec.domain.model.RemoteNotice
import org.chyavorec.domain.model.RemoteSeason
import org.chyavorec.domain.occasion.DayDecor
import org.chyavorec.domain.occasion.OccasionEffect
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Дистанционните настройки и отчетите: кога се пита Firebase, какво се променя и какво излиза от телефона. */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class)
class RemoteSettingsTest {
    private val store = SettingsStore(ApplicationProvider.getApplicationContext<WorkerTestApp>())
    private var millis = Instant.parse("2026-12-30T10:00:00Z").toEpochMilli()
    private val clock = object : AppClock {
        override fun now(): Instant = Instant.ofEpochMilli(millis)
        override fun zone(): ZoneId = ZoneOffset.UTC
    }
    private val hour = 3_600_000L

    private class Source(var values: Map<String, String> = emptyMap()) : RemoteConfigSource {
        var calls = 0
        var error: Exception? = null
        override var available = true
        override suspend fun fetch(): Map<String, String> {
            calls++
            error?.let { throw it }
            return values
        }
    }

    @Before fun setUp() = clear()
    @After fun clear() = runBlocking<Unit> {
        store.setRemote("{}", 0)
        store.setRemoteTried(0)
        AppTelemetry.reset()
    }

    @Test fun fetchedAtMostOnceInTwelveHoursAndKept() = runBlocking<Unit> {
        val source = Source(mapOf("yavora_enabled" to "false"))
        val remote = RemoteSettings(source, store, clock)
        assertEquals(false, remote.refresh()?.yavora)
        millis += 12 * hour - 1
        assertNull(remote.refresh())
        assertEquals(1, source.calls)
        // Нов процес: същите стойности, без мрежа.
        assertFalse(SettingsStore(ApplicationProvider.getApplicationContext<WorkerTestApp>()).current().remote.yavora)
        millis += 1
        // Изтрито в конзолата — обратно обичайното.
        source.values = emptyMap()
        assertEquals(RemoteFlags.DEFAULT, remote.refresh())
        assertEquals(2, source.calls)
    }

    @Test fun failureKeepsTheLastValuesAndIsRetriedAfterAnHour() = runBlocking<Unit> {
        val source = Source(mapOf("push_enabled" to "false"))
        val remote = RemoteSettings(source, store, clock)
        remote.refresh()
        millis += 13 * hour
        source.error = IOException("offline")
        assertNull(remote.refresh())
        assertNull(remote.refresh())
        assertEquals(2, source.calls)
        assertFalse(remote.current().push)
        millis += hour
        source.error = null
        source.values = emptyMap()
        assertEquals(true, remote.refresh()?.push)
        source.available = false
        millis += 48 * hour
        assertNull(remote.refresh())
        assertEquals(3, source.calls)
    }

    @Test fun switchedOffYavoraIsNeverAsked() = runBlocking<Unit> {
        var on = false
        var asked = 0
        val ai = SwitchableYavora(object : YavoraAi {
            override suspend fun ready() = YavoraReady(bggpt = true, claude = true)
            override suspend fun ask(question: String, previous: List<String>, engine: YavoraEngine, onStep: (YavoraStep) -> Unit): YavoraAiReply {
                asked++
                return YavoraAiReply.NotFound(null)
            }
        }) { on }
        assertFalse(ai.ready().any)
        assertTrue(ai.ask("въпрос", emptyList(), YavoraEngine.BGGPT) is YavoraAiReply.Failed)
        assertEquals(0, asked)
        on = true
        assertTrue(ai.ready().any)
        ai.ask("въпрос", emptyList(), YavoraEngine.BGGPT)
        assertEquals(1, asked)
    }

    @Test fun homeNoticesFollowTheirTermAndTheReader() {
        val now = clock.now()
        val play = AppConfig.fromBuildConfig().copy(buildType = "play", versionCode = 100)
        val banner = RemoteNotice("b1", "Текст", "", null, now.plusSeconds(60))
        val flags = RemoteFlags(banner = banner, maintenance = banner.copy(id = "m"), recommendedVersion = 200)
        val all = homeNotices(AppSettings(remote = flags), play, now)
        assertEquals(HomeNotice.Kind.entries.toList(), all.map { it.kind })
        // Профилактиката не се скрива, останалите — по едно.
        assertNull(all.first().hideKey)
        assertEquals(listOf(HomeNotice.Kind.MAINTENANCE, HomeNotice.Kind.UPDATE), homeNotices(AppSettings(remote = flags, hiddenNotices = setOf("banner:b1")), play, now).map { it.kind })
        assertEquals(listOf(HomeNotice.Kind.UPDATE), homeNotices(AppSettings(remote = flags), play, now.plusSeconds(60)).map { it.kind })
        // APK от GitHub се обновява сам.
        assertFalse(homeNotices(AppSettings(remote = flags), play.copy(buildType = "release"), now).any { it.kind == HomeNotice.Kind.UPDATE })
        assertTrue(homeNotices(AppSettings(), play, now).isEmpty())
    }

    @Test fun hiddenNoticesAreRemembered() = runBlocking<Unit> {
        repeat(25) { store.hideNotice("banner:$it") }
        val hidden = store.current().hiddenNotices
        assertTrue("banner:24" in hidden && "banner:0" !in hidden)
        assertEquals(20, hidden.size)
    }

    @Test fun seasonAndEffectsNeverTouchAQuietDay() {
        val july = LocalDate.of(2026, 7, 1)
        assertEquals(Season.CHRISTMAS, seasonFor(RemoteSeason.CHRISTMAS, july))
        assertEquals(Season.NONE, seasonFor(RemoteSeason.AUTO, july))
        assertEquals(Season.NONE, seasonFor(RemoteSeason.OFF, LocalDate.of(2026, 12, 25)))
        val christmas = RemoteFlags(season = RemoteSeason.CHRISTMAS)
        assertEquals(OccasionEffect.SNOW, decorFor(christmas, DayDecor.NONE).effect)
        assertEquals(OccasionEffect.NONE, decorFor(christmas, DayDecor(quiet = true)).effect)
        assertEquals(OccasionEffect.NONE, decorFor(RemoteFlags(seasonalAnimations = false), DayDecor(OccasionEffect.LEAVES)).effect)
        assertEquals(OccasionEffect.LEAVES, decorFor(RemoteFlags.DEFAULT, DayDecor(OccasionEffect.LEAVES)).effect)
    }

    @Test fun networkLabelsCarryNoAddressDetails() {
        fun label(url: String) = NetworkLabel.of(url.toHttpUrl(), "chyavorec.org")
        assertEquals("https://chyavorec.org/data/news.json", label("https://www.chyavorec.org/data/news.json?push=12"))
        assertEquals("https://chyavorec.org/api/invlib", label("https://chyavorec.org/api/invlib/lib/v1/me/loans/1234567?pin=0000"))
        assertEquals("https://chyavorec.org/api/members", label("https://chyavorec.org/api/members/org/123"))
        assertEquals("https://chyavorec.org/api/javora", label("https://chyavorec.org/api/javora"))
        assertEquals("https://raw.githubusercontent.com/katalog.json", label("https://raw.githubusercontent.com/a/b/main/katalog.json"))
        for (other in listOf("https://chyavorec.org/news/ime", "https://covers.openlibrary.org/b/isbn/978.jpg", "https://chyavorec.org/api/membership", "https://chyavorec.org/")) {
            assertNull(label(other), other)
        }
    }

    private class Recorder : Telemetry {
        override val available = true
        val got = mutableListOf<String>()
        override fun configure(crashes: Boolean, performance: Boolean) { got += "configure $crashes $performance" }
        override fun nonFatal(place: String, error: Throwable) { got += "$place ${error.message}" }
        override fun sample(name: String, metrics: Map<String, Long>, attributes: Map<String, String>) { got += "$name $metrics $attributes" }
        override fun beginRequest(url: String, method: String): Telemetry.Request? = null
        override fun begin(work: Timings.Work): Timings.Span? = null
    }

    @Test fun nothingLeavesThePhoneWithoutConsent() {
        val t = Recorder()
        AppTelemetry.startup(cold = true, firstFrameMs = 300, fullyDrawnMs = 500)
        AppTelemetry.configure(t, crashes = false, performance = false)
        Diagnostics.record("news", IllegalStateException("x"))
        AppTelemetry.frames(listOf(RouteFrames("home", 1_000, 500)))
        assertEquals(listOf("configure false false"), t.got)
        assertNull(Timings.sink)
        assertNull(AppTelemetry.performance)
    }

    @Test fun withConsentOnlyCleanAndSignificantData() {
        val t = Recorder()
        // Стартът е измерен, преди изборът да е прочетен — изпраща се след това.
        AppTelemetry.startup(cold = true, firstFrameMs = 300, fullyDrawnMs = null)
        AppTelemetry.configure(t, crashes = true, performance = true)
        Diagnostics.record("news", IllegalStateException("карта 1234567"))
        Diagnostics.record("news", IOException("без връзка"))
        Diagnostics.record(AppDiagnostics.CRASH_TAG, IllegalStateException("срив"))
        AppTelemetry.frames(listOf(RouteFrames("home", 1_000, 200, 90), RouteFrames("search", 1_000, 10, 20), RouteFrames("card", 20, 20, 90)))
        assertEquals("app_cold_start {first_frame_ms=300} {}", t.got[1])
        assertTrue(t.got[2].startsWith("news ") && "1234567" !in t.got[2], t.got[2])
        assertEquals("ui_jank {frames=1000, janky=200, worst_ms=90} {screen=home}", t.got[3])
        assertEquals(4, t.got.size)
        AppTelemetry.configure(t, crashes = false, performance = false)
        assertNull(Diagnostics.reporter)
        assertNotNull(t.got.last { it == "configure false false" })
    }
}
