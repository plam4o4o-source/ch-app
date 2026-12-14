package org.chyavorec.app.ui

import android.app.Application
import androidx.activity.BackEventCompat
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import android.os.Looper
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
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
import org.chyavorec.app.ui.navigation.TransitionBackGuard
import org.chyavorec.app.ui.navigation.navigationSettled
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration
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

    /** Системното „Назад“ (бутонът, жестът) — диспечерът на активността. */
    private lateinit var backDispatcher: OnBackPressedDispatcher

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
            backDispatcher = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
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

    /** Отваря „Още“ › „Настройки“ и изчаква прехода. */
    private fun openSettings() {
        openMore()
        compose.onAllNodes(settingsTile).onFirst().performClick()
        settle()
        compose.waitUntil(10_000) { compose.onAllNodes(settingsHeading).fetchSemanticsNodes().isNotEmpty() }
    }

    /**
     * Две системни „Назад“ едно след друго (бутонът на Android 8, два удара по жеста) — като на
     * емулатора (DBACK-KEY в w30s26 / w30s36x: 1.2.48 и 1.2.49 стигаха до „Начало“): второто идва
     * в същия кадър, докато „Още“ още влиза, и се пренебрегва.
     */
    @Test fun fastDoubleSystemBackPopsOnlyOneScreen() {
        openSettings()
        compose.runOnUiThread {
            backDispatcher.onBackPressed()
            backDispatcher.onBackPressed()
        }
        settle()
        assertOnMore()
        // Преходът е свършил — следващото „Назад“ пак работи (към „Начало“).
        compose.runOnUiThread { backDispatcher.onBackPressed() }
        settle()
        compose.onAllNodes(hasText("Начало") and isSelectable()).onFirst().assertIsSelected()
    }

    /** Предсказуемият жест „назад“ (Android 14+) не се спира от пазача: NavHost го води и маха един екран. */
    @Test fun predictiveBackGesturePopsOneScreen() {
        openSettings()
        compose.runOnUiThread {
            backDispatcher.dispatchOnBackStarted(BackEventCompat(0f, 800f, 0f, BackEventCompat.EDGE_LEFT))
            backDispatcher.dispatchOnBackProgressed(BackEventCompat(300f, 800f, 0.5f, BackEventCompat.EDGE_LEFT))
        }
        compose.waitForIdle()
        // Отказан жест — „Настройки“ остава.
        compose.runOnUiThread { backDispatcher.dispatchOnBackCancelled() }
        settle()
        assertTrue(compose.onAllNodes(settingsHeading).fetchSemanticsNodes().isNotEmpty(), "отказаният жест затвори „Настройки“")
        compose.runOnUiThread {
            backDispatcher.dispatchOnBackStarted(BackEventCompat(0f, 800f, 0f, BackEventCompat.EDGE_LEFT))
            backDispatcher.dispatchOnBackProgressed(BackEventCompat(300f, 800f, 0.6f, BackEventCompat.EDGE_LEFT))
            backDispatcher.onBackPressed()
        }
        settle()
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

    /** Пазачът на системното „Назад“: включен, докато новият екран не е RESUMED; най-много [maxMs]. */
    @Test fun transitionBackGuardFollowsTheArrivingScreen() {
        val owner = object : LifecycleOwner { override val lifecycle = LifecycleRegistry.createUnsafe(this) }
        val host = LifecycleRegistry.createUnsafe(owner).apply { currentState = Lifecycle.State.RESUMED }
        val top = LifecycleRegistry.createUnsafe(owner).apply { currentState = Lifecycle.State.STARTED }
        val guard = TransitionBackGuard(host, maxMs = 1_000)
        guard.arrived(top)
        assertTrue(guard.isEnabled, "екранът още влиза")
        top.currentState = Lifecycle.State.RESUMED
        assertFalse(guard.isEnabled, "преходът свърши")
        // Вече RESUMED — без пазач.
        guard.arrived(top)
        assertFalse(guard.isEnabled)
        // Заседнал преход — пазачът се изключва сам.
        val stuck = LifecycleRegistry.createUnsafe(owner).apply { currentState = Lifecycle.State.STARTED }
        guard.arrived(stuck)
        assertTrue(guard.isEnabled)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1_100))
        assertFalse(guard.isEnabled, "след най-много 1 s")
        // Приложението не е на преден план — не е двойно натискане.
        host.currentState = Lifecycle.State.STARTED
        guard.arrived(LifecycleRegistry.createUnsafe(owner).apply { currentState = Lifecycle.State.STARTED })
        assertFalse(guard.isEnabled)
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
