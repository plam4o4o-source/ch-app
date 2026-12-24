package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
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
import org.chyavorec.app.ui.share.GreetingArtRenderer
import org.chyavorec.app.ui.share.GreetingComposerBody
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.FixedClock
import org.chyavorec.domain.occasion.HolidayCalendar
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.io.File
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertTrue

/**
 * Вълна 32 „palette“: четвъртата палитра „Нощ“ (тъмносиньо и виолетово) — „Начало“, каталогът,
 * страницата на книга, събитията, изборът на палитра в настройките и редакторът на честитката,
 * в светла и тъмна тема (и „черно (OLED)“ на „Начало“), шрифт 1.3 и таблет за мострите.
 * Уиджетът — в W32NightWidgetScreenshotTest. Снимки w32-night-*.png.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h1100dp-xhdpi")
class W32NightPaletteScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "/data/news.json" -> MockResponse().setBody(TestResources.text("site-news.json"))
                "/rss.xml" -> MockResponse().setBody(TestResources.text("site-rss.xml"))
                "/javora/index.json" -> MockResponse().setBody(TestResources.text("site-index.json"))
                "/katalog.json" -> MockResponse().setBody(TestResources.text("katalog-sample.json"))
                "/api/calendar" -> MockResponse().setBody("""{"date":"2026-9-26","line":"Преставяне на св. апостол и евангелист **Йоан Богослов**"}""")
                "/data/app-messages.json" -> MockResponse().setBody("[]")
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
        // В мрежата (без лентата „Няма интернет връзка“ в снимките).
        val cm = ApplicationProvider.getApplicationContext<Application>().getSystemService(ConnectivityManager::class.java)
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
    }

    @After fun stop() = server.shutdown()

    private val base get() = server.url("/").toString().trimEnd('/')

    @Composable
    private fun FontScale(scale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = scale), content = content)
    }

    private fun launch(dark: Boolean = false, deepLink: String? = null, oled: Boolean = false, fontScale: Float = 1f) {
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(
            ApplicationProvider.getApplicationContext(), config,
            FixedClock(Instant.parse("2026-09-26T10:00:00Z")), XorTestCipher(), OkHttpClient(),
        )
        val style = ThemeStyle(ThemePalette.NIGHT, oledBlack = oled)
        val mode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT
        // Настройките четат избраната палитра от хранилището (отметката в мострите).
        runBlocking {
            container.settings.setThemeStyle(style)
            container.settings.setTheme(mode)
        }
        val settings = AppSettings(onboardingDone = true, introShown = true, themeMode = mode, themeStyle = style)
        compose.setContent {
            FontScale(fontScale) {
                ChitalishteTheme(mode = mode, style = style) {
                    ChitalishteRoot(container, settings, MutableStateFlow(deepLink), showIntro = false)
                }
            }
        }
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun shown(text: String) {
        compose.waitForIdle()
        val nodes = compose.onAllNodes(hasText(text, substring = true))
        val count = nodes.fetchSemanticsNodes().size
        if ((0 until count).none { runCatching { nodes[it].assertIsDisplayed() }.isSuccess }) {
            throw AssertionError("„$text“ не се вижда на екрана ($count съвпадения в дървото)")
        }
    }

    private fun tab(label: String) {
        val m = hasText(label) and isSelectable()
        compose.waitUntil(10_000) { compose.onAllNodes(m).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(m).onFirst().performClick()
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun home(dark: Boolean, oled: Boolean = false) {
        launch(dark, oled = oled)
        waitFor("Йоан Богослов")
        waitFor("фолклорен събор")
        waitFor("Световен ден")
        shown("Васил Левски – 1922")
    }

    @Test fun homeLight() {
        home(dark = false)
        shot("w32-night-home-light")
    }

    @Test fun homeDark() {
        home(dark = true)
        shot("w32-night-home-dark")
    }

    @Test fun homeOled() {
        home(dark = true, oled = true)
        shot("w32-night-home-oled")
    }

    private fun catalog(dark: Boolean) {
        launch(dark)
        tab("Каталог")
        waitFor("резултата")
        shown("резултата")
    }

    @Test fun catalogLight() {
        catalog(dark = false)
        shot("w32-night-catalog-light")
    }

    @Test fun catalogDark() {
        catalog(dark = true)
        shot("w32-night-catalog-dark")
    }

    /** Книга 302 — на рафта, с всички редове на данните. */
    private fun book(dark: Boolean) {
        launch(dark, deepLink = "$base/elektronen-katalog#zapis=302")
        waitFor("Сигнатура")
    }

    @Test fun bookLight() {
        book(dark = false)
        shot("w32-night-book-light")
    }

    @Test fun bookDark() {
        book(dark = true)
        shot("w32-night-book-dark")
    }

    private fun events(dark: Boolean) {
        launch(dark, deepLink = "events")
        waitFor("Световен ден")
        shown("Новини и събития")
    }

    @Test fun eventsLight() {
        events(dark = false)
        shot("w32-night-events-light")
    }

    @Test fun eventsDark() {
        events(dark = true)
        shot("w32-night-events-dark")
    }

    /** Настройки → мострите: „Нощ“ е избрана (радио група от четири). */
    private fun settings(dark: Boolean, fontScale: Float = 1f) {
        launch(dark, fontScale = fontScale)
        tab("Още")
        waitFor("Настройки")
        compose.onAllNodes(hasText("Настройки")).onFirst().performScrollTo().performClick()
        waitFor("ИЗГЛЕД")
        val night = hasText("Нощ") and isSelectable()
        compose.waitUntil(10_000) { compose.onAllNodes(night).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(night).onFirst().performScrollTo().assertIsSelected()
        shown("Тъмносиньо и виолетово")
        assertTrue(compose.onAllNodes(isSelectable() and hasText("Яворец")).fetchSemanticsNodes().isNotEmpty())
    }

    @Test fun settingsPickerLight() {
        settings(dark = false)
        shot("w32-night-settings-light")
    }

    @Test fun settingsPickerDark() {
        settings(dark = true)
        shot("w32-night-settings-dark")
    }

    @Test fun settingsPickerFont13() {
        settings(dark = false, fontScale = 1.3f)
        shot("w32-night-settings-font13")
    }

    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun settingsPickerTablet() {
        settings(dark = true)
        shot("w32-night-settings-tablet-dark")
    }

    /** Редакторът на честитката в „Нощ“: самата карта е с цветовете на читалището (споделя се навън). */
    private fun greeting(dark: Boolean) {
        GreetingArtRenderer.dispatcher = Dispatchers.Unconfined // рисунката — още в първия кадър
        compose.setContent {
            ChitalishteTheme(mode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT, style = ThemeStyle(ThemePalette.NIGHT)) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    val date = LocalDate.of(2027, 3, 1)
                    GreetingComposerBody(
                        HolidayCalendar.decorFor(date).greeting!!, date, "https://chyavorec.org",
                        rememberTextFieldState("За баба Мария"), busy = false, onShare = { _, _ -> },
                    )
                }
            }
        }
        waitFor("Честитка от Яворец")
    }

    @Test fun greetingLight() {
        greeting(dark = false)
        shot("w32-night-greeting-light")
    }

    @Test fun greetingDark() {
        greeting(dark = true)
        shot("w32-night-greeting-dark")
    }
}
