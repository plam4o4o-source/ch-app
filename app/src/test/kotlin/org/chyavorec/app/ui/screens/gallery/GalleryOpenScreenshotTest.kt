package org.chyavorec.app.ui.screens.gallery

import android.app.Application
import android.graphics.Bitmap
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import android.provider.Settings
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.app.AppConfig
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.ChitalishteRoot
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant

/**
 * Предложение 04 (вълна 31): в албума снимката „израства“ от плочката си до прегледа на цял екран,
 * фонът потъмнява до черно; „Назад“ я прибира обратно — в плочката на показаната в момента снимка
 * (и когато тя е била извън видимото — мрежата се превърта до нея), а жестът „назад“ превърта
 * прехода с пръста. При намалено движение — само избледняване. Кадрите са от целия ChitalishteRoot
 * (навигацията и общите елементи), с часовника на теста на пауза.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class GalleryOpenScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val server = MockWebServer()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val path = request.path?.substringBefore('?').orEmpty()
                return when {
                    path == GalleryTestSite.PATH -> MockResponse().setHeader("Content-Type", "text/html; charset=utf-8").setBody(GalleryTestSite.html())
                    path == "/data/app-messages.json" -> MockResponse().setBody("[]")
                    else -> GalleryTestSite.image(path) ?: MockResponse().setResponseCode(404)
                }
            }
        }
        server.start()
        GalleryTestSite.useImageLoader(app)
        // Мрежа „с интернет“ — иначе галерията не тегли.
        org.chyavorec.app.TestBackend.allowNotificationsAndNetwork(app)
    }

    @After fun stop() {
        PhotoMisses.clear()
        GalleryTestSite.resetImageLoader()
        server.shutdown()
    }

    private fun launch(mode: ThemeMode = ThemeMode.LIGHT) {
        val base = server.url("/").toString().trimEnd('/')
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = emptyList(), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(app, config, FixedClock(Instant.parse("2026-12-13T10:00:00Z")), XorTestCipher(), OkHttpClient())
        compose.setContent {
            ChitalishteTheme(mode = mode) {
                ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(null), showIntro = false)
            }
        }
    }

    private fun waitFor(text: String) =
        compose.waitUntil(20_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun tile(n: Int) = compose.onAllNodes(hasContentDescription(GalleryTestSite.title(n))).onFirst()

    /** „Още“ › „Галерия“ › албумът; миниатюрите са заредени. */
    private fun openAlbum() {
        val tab = hasText("Още") and isSelectable()
        compose.waitUntil(15_000) { compose.onAllNodes(tab).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(tab).onFirst().performClick()
        waitFor("Галерия")
        compose.onAllNodes(hasText("Галерия")).onFirst().performScrollTo().performClick()
        waitFor(GalleryTestSite.ALBUM)
        compose.onAllNodes(hasText(GalleryTestSite.ALBUM)).onFirst().performClick()
        compose.waitUntil(20_000) { compose.onAllNodes(hasContentDescription(GalleryTestSite.title(1))).fetchSemanticsNodes().isNotEmpty() }
        // Миниатюрите — от сървъра, декодирани (главната нишка тече, докато waitUntil чака).
        settle(2_000)
    }

    private fun settle(ms: Long = 1_500) {
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(ms)
        compose.waitForIdle()
    }

    private fun shot(name: String) {
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Кадри от прехода: часовникът е на пауза и се придвижва на [steps] (ms от началото). */
    private fun frames(prefix: String, steps: List<Long>, action: () -> Unit) {
        compose.mainClock.autoAdvance = false
        action()
        var at = 0L
        for (t in steps) {
            compose.mainClock.advanceTimeBy(t - at)
            at = t
            shot("$prefix-${"%03d".format(t)}")
        }
        settle()
    }

    @Test fun photoGrowsFromItsTileAndBack() {
        launch()
        openAlbum()
        shot("w31-gallery-open-1-album")
        frames("w31-gallery-open-2", listOf(64L, 160L, 260L)) { tile(1).performClick() }
        shot("w31-gallery-open-3-viewer")
        frames("w31-gallery-close", listOf(64L, 160L, 260L)) { compose.activity.onBackPressedDispatcher.onBackPressed() }
        shot("w31-gallery-close-done")
        tile(1).assertIsDisplayed()
    }

    /** Прелистено до втората снимка — „Назад“ я прибира в нейната плочка, не в първата. */
    @Test fun swipedPhotoReturnsToItsOwnTile() {
        launch()
        openAlbum()
        tile(1).performClick()
        settle()
        compose.onRoot().performTouchInput { swipeLeft() }
        settle()
        frames("w31-gallery-swiped-back", listOf(96L, 200L)) { compose.activity.onBackPressedDispatcher.onBackPressed() }
        tile(2).assertIsDisplayed()
    }

    /** Номерът на показаната снимка — от брояча „N / 30“ в лентата на прегледа. */
    private fun shownPhoto(): Int {
        val counter = Regex("^(\\d+) / ${GalleryTestSite.COUNT}")
        val texts = compose.onAllNodes(hasText(" / ${GalleryTestSite.COUNT}", substring = true)).fetchSemanticsNodes()
            .flatMap { it.config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { t -> t.text } }
        return texts.firstNotNullOfOrNull { counter.find(it)?.groupValues?.get(1)?.toIntOrNull() } ?: error("няма брояч: $texts")
    }

    /** Прелистено далеч (плочката е била под видимото) — мрежата се превърта до нея, а прегледът избледнява. */
    @Test fun farPhotoScrollsTheGridToItsTile() {
        launch()
        openAlbum()
        tile(1).performClick()
        settle()
        var guard = 0
        while (shownPhoto() < GalleryTestSite.COUNT - 3 && guard++ < 60) {
            compose.onRoot().performTouchInput { swipeLeft() }
            settle(600)
        }
        val n = shownPhoto()
        System.err.println("прегледът е на снимка $n")
        frames("w31-gallery-far-back", listOf(96L, 200L)) { compose.activity.onBackPressedDispatcher.onBackPressed() }
        shot("w31-gallery-far-back-done")
        tile(n).assertIsDisplayed()
    }

    /** Жестът „назад“ (Android 14+): преходът следва пръста — снимката е по средата на пътя към плочката. */
    @Test fun predictiveBackScrubsTheTransition() {
        launch()
        openAlbum()
        tile(1).performClick()
        settle()
        val back = compose.activity.onBackPressedDispatcher
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { back.dispatchOnBackStarted(BackEventCompat(10f, 400f, 0f, BackEventCompat.EDGE_LEFT)) }
        compose.mainClock.advanceTimeBy(32)
        // Пръстът се движи постепенно (както жестът): по кадър на всеки 5 %.
        var p = 0f
        fun dragTo(progress: Float) {
            while (p + 0.05f <= progress + 0.001f) {
                p += 0.05f
                val at = p
                compose.runOnUiThread { back.dispatchOnBackProgressed(BackEventCompat(10f + 400f * at, 400f, at, BackEventCompat.EDGE_LEFT)) }
                compose.mainClock.advanceTimeBy(16)
            }
            // Навигацията превърта прехода в своя корутина — няколко кадъра, докато го настигне.
            compose.mainClock.advanceTimeBy(250)
        }
        dragTo(0.3f)
        shot("w31-gallery-predictive-30")
        dragTo(0.6f)
        shot("w31-gallery-predictive-60")
        compose.runOnUiThread { back.onBackPressed() }
        settle()
        tile(1).assertIsDisplayed()
    }

    @Test fun darkTheme() {
        launch(ThemeMode.DARK)
        openAlbum()
        frames("w31-gallery-open-dark", listOf(160L)) { tile(1).performClick() }
    }

    /** Намалено движение („Премахване на анимациите“): без „израстване“ — прегледът само изплува. */
    @Test fun reducedMotionFades() {
        val resolver = app.contentResolver
        Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        try {
            launch()
            openAlbum()
            frames("w31-gallery-open-reduced", listOf(120L)) { tile(1).performClick() }
            shot("w31-gallery-open-reduced-viewer")
        } finally {
            Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }
    }
}
