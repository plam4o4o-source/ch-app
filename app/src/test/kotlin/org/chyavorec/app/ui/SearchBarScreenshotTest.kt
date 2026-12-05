package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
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
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.io.File
import java.time.Instant

/**
 * Вълна 27, „search“: разгънатото поле за търсене на „Начало“ — заоблено „хапче“ върху фона
 * (не плоска заглавна лента) в светла и тъмна тема, с шрифт 1.3 и по средата на разгъването
 * и прибирането; бързият отговор от сайта над резултатите (и в английския интерфейс — с
 * етикет, че е на български). Сайтът е подменен с локален сървър (копие на quick-answers.json).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h1100dp-xhdpi")
class SearchBarScreenshotTest {
    // Снимките се правят, докато данните още идват: ефектите тръгват веднага
    // (UnconfinedTestDispatcher, както при старото правило), иначе кадърът е друг.
    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule val compose = createComposeRule(ComposeUiTestConfig(effectContext = UnconfinedTestDispatcher()))
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private val cert = HeldCertificate.Builder().addSubjectAlternativeName("localhost").build()
    private val serverTls = HandshakeCertificates.Builder().heldCertificate(cert).build()
    private val clientTls = HandshakeCertificates.Builder().addTrustedCertificate(cert.certificate).build()
    private val client = OkHttpClient.Builder()
        .sslSocketFactory(clientTls.sslSocketFactory(), clientTls.trustManager)
        .addInterceptor { chain ->
            val url = chain.request().url
            val to = if (url.host == "chyavorec.org") url.newBuilder().host("localhost").port(server.port).build() else url
            chain.proceed(chain.request().newBuilder().url(to).build())
        }
        .build()

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "/data/news.json" -> MockResponse().setBody(TestResources.text("site-news.json"))
                "/rss.xml" -> MockResponse().setBody(TestResources.text("site-rss.xml"))
                "/javora/index.json" -> MockResponse().setBody(TestResources.text("site-index.json"))
                "/javora/quick-answers.json" -> MockResponse().setBody(TestResources.text("site-quick-answers.json"))
                "/katalog.json" -> MockResponse().setBody(TestResources.text("katalog-sample.json"))
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.useHttps(serverTls.sslSocketFactory(), false)
        server.start()
        val cm = ApplicationProvider.getApplicationContext<Application>().getSystemService(ConnectivityManager::class.java)
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
    }

    @After fun stop() = server.shutdown()

    @Composable
    private fun FontScale(scale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = scale), content = content)
    }

    private fun launch(mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        val config = AppConfig(
            siteBaseUrl = "https://chyavorec.org", catalogUrls = listOf("https://chyavorec.org/katalog.json"),
            inflibApiUrl = "", environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(
            ApplicationProvider.getApplicationContext(), config, FixedClock(Instant.parse("2026-12-05T10:00:00Z")), XorTestCipher(), client,
        )
        compose.setContent {
            FontScale(fontScale) {
                ChitalishteTheme(mode = mode) {
                    ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(null), showIntro = false)
                }
            }
        }
        compose.waitUntil(15_000) { compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    /** Докосва полето на „Начало“ (разгръща се в цялото търсене) и пише [query]. */
    private fun search(query: String) {
        compose.onAllNodes(hasSetTextAction()).onFirst().performClick()
        compose.waitUntil(10_000) { compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size >= 2 }
        compose.onAllNodes(hasSetTextAction()).onLast().performTextInput(query)
    }

    private fun shot(name: String, settle: Boolean = true) {
        if (settle) {
            compose.waitForIdle()
            compose.mainClock.advanceTimeBy(1_500)
        }
        // Разгънатото поле е отделен прозорец (диалог) — снимат се всички прозорци.
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun answerLight() {
        launch()
        search("работно време на библиотеката")
        waitFor("Източник: Библиотека")
        waitFor("Понеделник – петък: 08:00 – 12:00 ч.")
        shot("w27-search-answer-light")
    }

    @Test fun answerDark() {
        launch(ThemeMode.DARK)
        search("кой е председателят")
        waitFor("Източник: Контакти")
        shot("w27-search-answer-dark")
    }

    @Config(qualifiers = "en-w411dp-h1100dp-xhdpi")
    @Test fun answerInEnglishUi() {
        launch()
        search("работно време")
        waitFor("Source: Контакти")
        waitFor("QUICK ANSWER · IN BULGARIAN")
        shot("w27-search-answer-en")
    }

    @Test fun barFont13() {
        launch(fontScale = 1.3f)
        search("ден")
        waitFor("СТРАНИЦИ")
        shot("w27-search-bar-font13")
    }

    @Test fun barEmptyDark() {
        launch(ThemeMode.DARK)
        compose.onAllNodes(hasSetTextAction()).onFirst().performClick()
        compose.waitUntil(10_000) { compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size >= 2 }
        shot("w27-search-bar-empty-dark")
    }

    /** По средата на разгъването: „хапчето“ се плъзга нагоре, фонът се появява с преливане. */
    @Test fun barExpanding() {
        launch()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onAllNodes(hasSetTextAction()).onFirst().performClick()
        repeat(6) { compose.mainClock.advanceTimeByFrame() }
        shot("w27-search-bar-expanding", settle = false)
        compose.mainClock.autoAdvance = true
    }

    /** По средата на прибирането (стрелката „Назад“ в полето). */
    @Test fun barCollapsing() {
        launch()
        search("книга")
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.mainClock.autoAdvance = false
        compose.onAllNodes(hasContentDescription("Назад")).onLast().performClick()
        repeat(6) { compose.mainClock.advanceTimeByFrame() }
        shot("w27-search-bar-collapsing", settle = false)
        compose.mainClock.autoAdvance = true
    }
}
