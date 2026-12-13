package org.chyavorec.app.ui

import android.app.Application
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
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
import org.chyavorec.app.ui.navigation.navigationSettled
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Пазачът на навигацията (виж navigationSettled) върху истинския ChitalishteRoot: бързо двойно
 * „Назад“ връща само един екран назад (не и раздела под него), а двоен тап по ред — един екран.
 * Часовникът на Compose е спрян между двата тапа: вторият идва, докато преходът още тече.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class NavigationGuardUiTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()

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

    private fun launch() {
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
            ChitalishteTheme {
                ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(null), showIntro = false)
            }
        }
    }

    private fun settle() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private val moreTab = hasText("Още") and isSelectable()
    private val settingsTile = hasText("Настройки") and hasClickAction()
    // Заглавието в BackTopBar е без heading — екранът се познава по „Назад“ (в „Още“ го няма).
    private val settingsHeading = hasContentDescription("Назад") and hasClickAction()
    private val back = hasContentDescription("Назад") and hasClickAction()

    /** „Още“ — разделът е отворен и „Настройки“ се вижда. */
    private fun openMore() {
        launch()
        waitFor("45-ти")
        compose.waitUntil(10_000) { compose.onAllNodes(moreTab).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(moreTab).onFirst().performClick()
        settle()
        waitFor("Галерия")
        compose.onAllNodes(settingsTile).onFirst().performScrollTo()
        settle()
    }

    /** Две докосвания едно след друго — без да мине кадър (преходът от първото още не е свършил). */
    private fun doubleTap(matcher: androidx.compose.ui.test.SemanticsMatcher) {
        compose.mainClock.autoAdvance = false
        compose.onAllNodes(matcher).onFirst().performClick()
        compose.onAllNodes(matcher).onFirst().performClick()
        compose.mainClock.autoAdvance = true
        settle()
    }

    private fun assertOnMore() {
        compose.onAllNodes(moreTab).onFirst().assertIsSelected()
        assertTrue(compose.onAllNodes(settingsHeading).fetchSemanticsNodes().isEmpty(), "„Настройки“ още е отворен")
    }

    @Test fun fastDoubleBackPopsOnlyOneScreen() {
        openMore()
        compose.onAllNodes(settingsTile).onFirst().performClick()
        settle()
        compose.waitUntil(10_000) { compose.onAllNodes(settingsHeading).fetchSemanticsNodes().isNotEmpty() }
        // Без пазача второто „Назад“ махаше и „Още“ (→ „Начало“).
        doubleTap(back)
        assertOnMore()
    }

    @Test fun doubleTapOnRowOpensOneScreen() {
        openMore()
        doubleTap(settingsTile)
        compose.waitUntil(10_000) { compose.onAllNodes(settingsHeading).fetchSemanticsNodes().isNotEmpty() }
        // Един екран „Настройки“: едно „Назад“ връща в „Още“ (без пазача — във втория „Настройки“).
        compose.onAllNodes(back).onFirst().performClick()
        settle()
        assertOnMore()
    }

    @Test fun settledOnlyWhenTopIsResumedOrAppInBackground() {
        val resumed = Lifecycle.State.RESUMED
        assertTrue(navigationSettled(resumed, resumed))
        // Преход: екранът отгоре е само STARTED — второто докосване не навигира.
        assertFalse(navigationSettled(Lifecycle.State.STARTED, resumed))
        assertFalse(navigationSettled(Lifecycle.State.CREATED, resumed))
        // Приложението не е на преден план (резултат от друга активност) — навигира.
        assertTrue(navigationSettled(Lifecycle.State.STARTED, Lifecycle.State.STARTED))
        // Графът още не е зададен.
        assertTrue(navigationSettled(null, resumed))
    }
}
