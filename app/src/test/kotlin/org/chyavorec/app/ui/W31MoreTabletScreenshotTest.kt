package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.io.File
import java.time.Instant
import kotlin.test.assertTrue

/**
 * „Още“ на таблет (вълна 31): бързите бутони и списъкът вляво, разделът — отдясно; отвореният
 * раздел е отбелязан в списъка (и за TalkBack — „избран“). Връзка вътре в раздела не мести отметката.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w1280dp-h800dp-land-hdpi")
class W31MoreTabletScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "/data/news.json" -> MockResponse().setBody(TestResources.text("site-news.json"))
                "/rss.xml" -> MockResponse().setBody(TestResources.text("site-rss.xml"))
                "/javora/index.json" -> MockResponse().setBody(TestResources.text("site-index.json"))
                "/katalog.json" -> MockResponse().setBody(TestResources.text("katalog-sample.json"))
                "/data/app-messages.json" -> MockResponse().setBody("[]")
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
    }

    @After fun stop() = server.shutdown()

    private fun launch(mode: ThemeMode = ThemeMode.LIGHT) {
        val cm = ApplicationProvider.getApplicationContext<Application>().getSystemService(ConnectivityManager::class.java)
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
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
            ChitalishteTheme(mode = mode) {
                ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(null), showIntro = false)
            }
        }
    }

    private fun settle() {
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun openMore() {
        val m = hasText("Още") and isSelectable()
        compose.waitUntil(10_000) { compose.onAllNodes(m).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(m).onFirst().performClick()
        waitFor("Познай Яворец")
    }

    private fun selected(text: String) = compose.onAllNodes(hasText(text) and isSelected()).fetchSemanticsNodes().isNotEmpty()

    private fun shot(name: String) {
        settle()
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun nothingSelectedAtFirst() {
        launch()
        openMore()
        settle()
        // Всичко на един екран вляво: бързите бутони, читалището и заниманията.
        compose.onAllNodes(hasText("Познай Яворец")).onFirst().assertIsDisplayed()
        assertTrue(!selected("За читалището") && !selected("Контакти"))
        shot("w31-more-tablet")
    }

    @Test fun openSectionIsMarkedInTheList() {
        launch()
        openMore()
        compose.onAllNodes(hasText("За читалището") and hasClickAction()).onFirst().performClick()
        settle()
        compose.waitUntil(10_000) { selected("За читалището") }
        shot("w31-more-tablet-selected")
        // Бърз бутон — отметката минава на него.
        compose.onAllNodes(hasText("Контакти") and hasClickAction()).onFirst().performClick()
        settle()
        compose.waitUntil(10_000) { selected("Контакти") }
        assertTrue(!selected("За читалището"))
    }

    @Test fun linkInsideThePaneKeepsTheMark() {
        launch(ThemeMode.DARK)
        openMore()
        compose.onAllNodes(hasText("Настройки") and hasClickAction()).onFirst().performScrollTo().performClick()
        waitFor("Сезонни украси")
        settle()
        assertTrue(selected("Настройки"))
        // „Политика за поверителност“ от „Настройки“ (отдясно — последният ред с този текст) — отметката остава на „Настройки“.
        compose.onAllNodes(hasText("Политика за поверителност") and hasClickAction()).onLast().performScrollTo().performClick()
        waitFor("Кой обработва данните")
        settle()
        assertTrue(selected("Настройки"))
        assertTrue(!selected("Политика за поверителност"))
        shot("w31-more-tablet-selected-dark")
    }
}
