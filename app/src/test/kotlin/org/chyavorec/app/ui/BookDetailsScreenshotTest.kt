package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.app.AppConfig
import org.chyavorec.app.TestResources
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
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
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Страницата на книгата (вълна 31: „най-важното — отпред“): наличността, отделът и лентата
 * „година · сигнатура · раздел · език“ до корицата/под нея, едно главно действие на цялата ширина,
 * под него — свързаната двойка „Попитай“ + „Кажи ми“ (една до друга; при 2× на тесен телефон —
 * една под друга), таблицата — свита до три реда с „Всички“. Тесен (320/360 dp), обикновен
 * (411 dp) телефон и таблет; светла и тъмна тема; 2× шрифт. Снимките — до тези на ScreenshotTest.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h1400dp-xhdpi")
class BookDetailsScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "/katalog.json" -> MockResponse().setBody(TestResources.text("katalog-sample.json"))
                "/data/app-messages.json" -> MockResponse().setBody("[]")
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
    }

    @After fun stop() = server.shutdown()

    /** Мащабът на шрифта, както от системните настройки. */
    @Composable
    private fun FontScale(scale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = scale), content = content)
    }

    /**
     * [inv] 302 — на рафта, с подзаглавие, издател, ключови думи и други екземпляри (всички редове);
     * 136 — не е на рафта и друг екземпляр няма („Попитай“ + „Кажи ми“).
     */
    private fun launch(mode: ThemeMode = ThemeMode.LIGHT, inv: Long = 302, fontScale: Float = 1f) {
        val base = server.url("/").toString().trimEnd('/')
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(
            ApplicationProvider.getApplicationContext(), config,
            FixedClock(Instant.parse("2026-09-26T10:00:00Z")), XorTestCipher(), OkHttpClient(),
        )
        compose.setContent {
            FontScale(fontScale) {
                ChitalishteTheme(mode = mode) {
                    ChitalishteRoot(
                        container, AppSettings(onboardingDone = true, introShown = true),
                        MutableStateFlow("$base/elektronen-katalog#zapis=$inv"), showIntro = false,
                    )
                }
            }
        }
        compose.waitUntil(15_000) { compose.onAllNodes(hasText("Сигнатура")).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun dp(matcher: SemanticsMatcher): androidx.compose.ui.geometry.Rect {
        val node = compose.onAllNodes(matcher).onFirst().fetchSemanticsNode()
        val d = node.layoutInfo.density.density
        val r = node.boundsInRoot
        return androidx.compose.ui.geometry.Rect(r.left / d, r.top / d, r.right / d, r.bottom / d)
    }

    private fun rootWidth() = compose.onRoot().fetchSemanticsNode().let { it.boundsInRoot.width / it.layoutInfo.density.density }

    private val want = hasText("Искам да прочета") and hasClickAction()
    private val ask = hasContentDescription("Попитай библиотеката") and hasClickAction()
    private val notify = hasContentDescription("Кажи ми, когато е на рафта") and isToggleable()

    private fun waitFor(matcher: SemanticsMatcher) =
        compose.waitUntil(15_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    /** Главното действие — на цялата ширина (с полетата 20 dp), под заглавката, не до корицата. */
    private fun assertWantFullWidth() {
        val r = dp(want)
        val width = rootWidth()
        assertTrue(r.left <= 21f && r.right >= width - 21f && r.right <= width, "„Искам да прочета“: ${r.left}..${r.right} в $width dp")
    }

    @Config(qualifiers = "bg-w320dp-h1400dp-xhdpi")
    @Test fun narrowPhoneStacksWantToReadUnderTheCover() {
        launch()
        shot("w24-book-320")
        assertWantFullWidth()
    }

    @Test fun regularPhoneKeepsWantToReadFullWidth() {
        launch()
        shot("w24-book-411")
        assertWantFullWidth()
        // На рафта и без заявки: само главното действие — без „Попитай“ и „Кажи ми“.
        assertTrue(compose.onAllNodes(ask).fetchSemanticsNodes().isEmpty(), "„Попитай“ при книга на рафта")
        assertTrue(compose.onAllNodes(notify).fetchSemanticsNodes().isEmpty(), "„Кажи ми“ при книга на рафта")
        assertEquals(1, compose.onAllNodes(want).fetchSemanticsNodes().size, "едно „Искам да прочета“")
    }

    @Config(qualifiers = "bg-w320dp-h1400dp-xhdpi")
    @Test fun narrowPhoneDark() {
        launch(ThemeMode.DARK)
        shot("w24-book-320-dark")
    }

    /** Не е на рафта: „Попитай“ и „Кажи ми“ — свързани, една до друга, под главното действие. */
    @Test fun notOnShelfPairsAskAndNotify() {
        launch(inv = 136)
        waitFor(ask)
        shot("w31-kniga-411")
        assertWantFullWidth()
        val a = dp(ask)
        val n = dp(notify)
        val w = dp(want)
        assertTrue(a.top >= w.bottom, "двойката е под главното действие")
        assertTrue(kotlin.math.abs(a.top - n.top) < 1f && n.left > a.right && n.left - a.right < 6f, "„Попитай“ ${a} и „Кажи ми“ ${n} — една до друга")
        // Лентата с фактите и свитата таблица: издателството — да, инвентарният номер — след „Всички“.
        assertTrue(compose.onAllNodes(hasText("Издателство")).fetchSemanticsNodes().isNotEmpty())
        assertTrue(compose.onAllNodes(hasText("Инвентарен номер")).fetchSemanticsNodes().isEmpty(), "таблицата не е свита")
        // Клетката е един възел за TalkBack: етикетът и стойността.
        val cell = compose.onAllNodes(hasText("Сигнатура") and hasText("3-К23")).fetchSemanticsNodes()
        assertEquals(1, cell.size, "клетката „Сигнатура“ в лентата")
        assertTrue(cell.single().config.contains(SemanticsProperties.Text))
    }

    /**
     * Емулаторът (1080 × 2400 px, 420 dpi, шрифт 1,0 — w30o36x/shots/owner/phone-light|phone-dark/
     * book-04-off-shelf-ask-notify.jpg): в лентата езикът се пренасяше насред думата („българск / и“) —
     * смален точно до ширината на клетката, а закръглянето на устройството го пренасяше. Тук същата
     * ширина и плътност (411 dp при 420 dpi): четирите факта на един ред, езикът съкратен („бълг.“, както
     * в макета 01-kniga), TalkBack чете цялото име.
     */
    @Config(qualifiers = "bg-w411dp-h914dp-420dpi")
    @Test fun factStripAt420dpi() {
        launch(inv = 136)
        waitFor(ask)
        shot("w31-fix-kniga-420dpi")
        assertFactsOnOneRow()
    }

    @Config(qualifiers = "bg-w411dp-h914dp-420dpi")
    @Test fun factStripAt420dpiDark() {
        launch(ThemeMode.DARK, inv = 136)
        waitFor(ask)
        shot("w31-fix-kniga-420dpi-dark")
        assertFactsOnOneRow()
    }

    /** „Година“ и „Език“ — в един ред на лентата (четири колони), езикът за TalkBack — цял. */
    private fun assertFactsOnOneRow() {
        val year = dp(hasText("Година") and hasText("2010"))
        val language = dp(hasText("Език") and hasText("български"))
        assertTrue(kotlin.math.abs(year.top - language.top) < 1f && language.left > year.right, "четири колони: година $year, език $language")
    }

    @Test fun notOnShelfDark() {
        launch(ThemeMode.DARK, inv = 136)
        waitFor(ask)
        shot("w31-kniga-411-dark")
    }

    /** „Всички“ разгъва цялата таблица (с инвентарния номер и библиотеката). */
    @Test fun allDetailsExpandTheTable() {
        launch(inv = 136)
        waitFor(ask)
        // За екранния четец бутонът казва какво разгъва; на екрана пише само „Всички“.
        compose.onAllNodes(hasContentDescription("Всички библиографски данни") and hasClickAction()).onFirst().performScrollTo().performClick()
        compose.waitUntil(5_000) { compose.onAllNodes(hasText("Инвентарен номер")).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(hasText("Инвентарен номер")).onFirst().performScrollTo()
        shot("w31-kniga-411-all")
        assertTrue(compose.onAllNodes(hasContentDescription("По-малко библиографски данни") and hasClickAction()).fetchSemanticsNodes().isNotEmpty())
    }

    /** 2× на тесен телефон: лентата е 2 × 2, двойката — една под друга, нищо не се къса насред дума. */
    @Config(qualifiers = "bg-w360dp-h1600dp-xhdpi")
    @Test fun largeFontNarrowStacksThePair() {
        launch(inv = 136, fontScale = 2f)
        waitFor(ask)
        shot("w31-kniga-font2-360")
        val a = dp(ask)
        val n = dp(notify)
        assertTrue(n.top >= a.bottom, "при 2× „Кажи ми“ ${n} е под „Попитай“ ${a}")
        compose.assertNoMidWordBreak("Искам да прочета", maxLines = 2)
        compose.assertNoMidWordBreak("Издателство", maxLines = 1)
    }

    @Config(qualifiers = "bg-w411dp-h1400dp-xhdpi")
    @Test fun largeFont13() {
        launch(inv = 136, fontScale = 1.3f)
        waitFor(ask)
        shot("w31-kniga-font13")
        compose.assertNoMidWordBreak("Искам да прочета", maxLines = 2)
    }

    /** Таблет: книгата в десния панел до резултатите — същото подреждане. */
    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun tabletPane() {
        launch(inv = 136)
        waitFor(ask)
        shot("w31-kniga-tablet")
    }

    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun tabletPaneDark() {
        launch(ThemeMode.DARK, inv = 136)
        waitFor(ask)
        shot("w31-kniga-tablet-dark")
    }
}
