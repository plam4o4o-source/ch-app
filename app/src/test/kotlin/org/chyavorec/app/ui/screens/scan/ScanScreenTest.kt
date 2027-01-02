package org.chyavorec.app.ui.screens.scan

import android.app.Application
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.app.AppConfig
import org.chyavorec.app.FakeBarcodeScanner
import org.chyavorec.app.TestResources
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.data.scan.BarcodeScanner
import org.chyavorec.app.data.scan.ScanOutcome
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
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Екранът „Сканиране“ със скенер без Google Play услуги ([FakeBarcodeScanner]): скенерът се
 * отваря сам при отваряне на екрана, разчетеният код показва листа с книгата, а след „Назад“
 * от скенера екранът остава с „Сканирай баркод“ и „Въведи номера на ръка“.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class ScanScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val server = MockWebServer()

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

    private fun launch(scanner: BarcodeScanner, link: MutableStateFlow<String?> = MutableStateFlow("scan")) {
        val base = server.url("/").toString().trimEnd('/')
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(
            ApplicationProvider.getApplicationContext(), config,
            FixedClock(Instant.parse("2026-09-26T10:00:00Z")), XorTestCipher(), OkHttpClient(), scannerOverride = scanner,
        )
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), link, showIntro = false)
            }
        }
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    @Test fun scannedCodeOpensTheBookSheet() {
        val scanner = FakeBarcodeScanner(ScanOutcome.Code("399666"))
        launch(scanner)
        waitFor("Отвори книгата")
        assertEquals(1, scanner.calls)
    }

    @Test fun backFromTheScannerLeavesScanAgainAndManualEntry() {
        val scanner = FakeBarcodeScanner(ScanOutcome.Cancelled)
        launch(scanner)
        waitFor("Сканирай баркода на книгата")
        assertEquals(1, scanner.calls)
        // Без лист и без панела „на ръка“ — само изборът какво нататък.
        assertTrue(compose.onAllNodes(hasText("Отвори книгата")).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isEmpty())
        compose.onAllNodes(hasText("Сканирай баркод") and hasClickAction()).onFirst().performClick()
        compose.waitUntil(5_000) { compose.waitForIdle(); scanner.calls == 2 }
        compose.onAllNodes(hasText("Въведи номера на ръка") and hasClickAction()).onFirst().performClick()
        compose.waitUntil(5_000) { compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
    }

    /** Върнал се през картата на приложението, без отговор от скенера (Android 8–10): бутонът пак работи. */
    @Test fun returningWithoutAnAnswerEnablesTheButtonAgain() {
        val scanner = object : BarcodeScanner {
            @Volatile var calls = 0
            override suspend fun scan(activity: Context): ScanOutcome = if (++calls == 1) awaitCancellation() else ScanOutcome.Cancelled
        }
        launch(scanner)
        waitFor("Сканирай баркода на книгата")
        val button = hasText("Сканирай баркод") and hasClickAction()
        compose.waitUntil(5_000) { compose.waitForIdle(); scanner.calls == 1 }
        compose.onAllNodes(button).onFirst().assertIsNotEnabled()

        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        compose.onAllNodes(button).onFirst().assertIsEnabled().performClick()
        compose.waitUntil(5_000) { compose.waitForIdle(); scanner.calls == 2 }
    }

    /** Скенерът се отваря сам с влизането: закрил е екрана, преди преходът към него да е свършил — бутонът пак се връща. */
    @Test fun scannerOverAScreenStillEnteringDoesNotLockTheButton() {
        val scanner = object : BarcodeScanner {
            @Volatile var calls = 0
            override suspend fun scan(activity: Context): ScanOutcome = if (++calls == 1) awaitCancellation() else ScanOutcome.Cancelled
        }
        val link = MutableStateFlow<String?>(null)
        launch(scanner, link)
        waitFor("Начало")
        // От „Начало“: в отворено приложение екранът влиза с преход, при студен старт — без.
        compose.mainClock.autoAdvance = false
        link.value = "scan"
        val end = System.currentTimeMillis() + 20_000
        while (scanner.calls == 0 && System.currentTimeMillis() < end) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        assertEquals(1, scanner.calls)

        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.mainClock.autoAdvance = true
        waitFor("Сканирай баркода на книгата")
        val button = hasText("Сканирай баркод") and hasClickAction()
        compose.onAllNodes(button).onFirst().assertIsEnabled().performClick()
        compose.waitUntil(5_000) { compose.waitForIdle(); scanner.calls == 2 }
    }
}
