package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.app.AppConfig
import org.chyavorec.app.FakeBarcodeScanner
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.data.scan.ScanOutcome
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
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
import kotlin.test.assertIs

/**
 * „Проверка на членска карта“ (служители): входът с кода (и 429), „Валидна карта“ онлайн и без
 * интернет (с ключовете на телефона), „Невалидна“, изтеклите ключове и „Сканирай карта“ в „Моето“ — в светла
 * и тъмна тема и в палитрата „Нощ“. Мостът и скенерът са фалшиви. Снимки member-verify-*.png.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h1100dp-xhdpi")
class VerifierScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val bridge = FakeMemberBridge()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val members = FakeMemberBridge.MEMBERS

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "$members/v1/verifier/login" -> bridge.verifierLogin(request)
                "$members/v1/verifier/keys" -> bridge.verifierKeys(request)
                "$members/v1/verifier/check" -> bridge.verifierCheck(request)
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

    @After fun stop() {
        runCatching { server.shutdown() }
    }

    private val base get() = server.url("/").toString().trimEnd('/')

    private fun launch(
        scanned: String? = null,
        deepLink: String? = "my/member-verify",
        dark: Boolean = false,
        palette: ThemePalette? = null,
        signedIn: Boolean = true,
    ) {
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val scanner = FakeBarcodeScanner(if (scanned != null) ScanOutcome.Code(scanned) else ScanOutcome.Cancelled)
        val container = AppContainer(
            ApplicationProvider.getApplicationContext(), config,
            FixedClock(Instant.parse("2026-12-19T10:00:00Z")), XorTestCipher(), OkHttpClient(), scannerOverride = scanner,
        )
        runBlocking {
            val repo = container.memberVerifierRepository
            repo.signOut()
            container.memberCardRepository.logout()
            if (signedIn) assertIs<Outcome.Success<Unit>>(repo.login(FakeMemberBridge.VERIFIER_CODE))
        }
        val style = palette?.let { ThemeStyle(it) } ?: ThemeStyle()
        val mode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT
        runBlocking {
            container.settings.setThemeStyle(style)
            container.settings.setTheme(mode)
        }
        val settings = AppSettings(onboardingDone = true, introShown = true, themeMode = mode, themeStyle = style)
        compose.setContent {
            ChitalishteTheme(mode = mode, style = style) {
                ChitalishteRoot(container, settings, MutableStateFlow(deepLink), showIntro = false)
            }
        }
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun scan() {
        waitFor("Проверяващ: Секретар")
        compose.onAllNodes(hasText("Сканиране на QR код") and hasClickAction()).onFirst().performScrollTo().performClick()
    }

    @Test fun loginLight() {
        launch(signedIn = false)
        waitFor("Код за проверка")
        shot("member-verify-login")
    }

    @Test fun loginRateLimitedNightDark() {
        launch(signedIn = false, dark = true, palette = ThemePalette.NIGHT)
        waitFor("Код за проверка")
        compose.onAllNodes(hasSetTextAction())[0].performTextInput("aaaa-bbbb-cccc-dddd")
        compose.onAllNodes(hasSetTextAction())[0].performImeAction()
        waitFor("Твърде много грешни кодове")
        shot("member-verify-login-429")
    }

    @Test fun readyToScan() {
        launch()
        waitFor("Проверяващ: Секретар")
        waitFor("Проверка и без интернет — до")
        shot("member-verify-ready")
    }

    @Test fun validOnline() {
        launch(scanned = FakeMemberBridge.PASS_QR)
        scan()
        waitFor("Валидна карта")
        waitFor("Проверено онлайн")
        waitFor("Внос: неплатен за 2026")
        shot("member-verify-valid")
    }

    @Test fun validOfflineDark() {
        bridge.checkDown = true
        launch(scanned = FakeMemberBridge.PASS_QR, dark = true)
        scan()
        waitFor("Валидна карта")
        waitFor("Проверено без интернет")
        waitFor("Офлайн пропуск, издаден")
        shot("member-verify-valid-offline-dark")
    }

    @Test fun invalidNightLight() {
        launch(scanned = FakeMemberBridge.LIVE_QR, palette = ThemePalette.NIGHT)
        scan()
        waitFor("Невалидна")
        waitFor("кодът е подправен")
        shot("member-verify-invalid-night-light")
    }

    /** Без мост и с изтекли ключове — проверката без интернет е спряна (и го казва). */
    @Test fun keysExpired() {
        bridge.keysValidUntil = "2026-12-01T00:00:00Z"
        bridge.checkDown = true
        launch(scanned = FakeMemberBridge.PASS_QR)
        scan()
        waitFor("Не може да се провери без интернет")
        shot("member-verify-keys-expired")
    }

    /** „Моето“ (вълна 37): за проверяващия — „Сканирай карта“ най-горе; води към проверката. */
    @Test fun hubTile() {
        launch(deepLink = null)
        val my = hasText("Моето") and isSelectable()
        compose.waitUntil(10_000) { compose.onAllNodes(my).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(my).onFirst().performClick()
        waitFor("Сканирай карта")
        compose.onAllNodes(hasText("Сканирай карта")).onFirst().assertIsDisplayed()
        // Редът „Проверка на членска карта“ в „Моето“ го няма вече (за никого).
        kotlin.test.assertEquals(0, compose.onAllNodes(hasText("Проверка на членска карта")).fetchSemanticsNodes().size)
        shot("member-verify-hub-tile")
        compose.onAllNodes(hasText("Сканирай карта", substring = true) and hasClickAction()).onFirst().performClick()
        waitFor("Проверяващ: Секретар")
    }

    /** Без вход за проверка в „Моето“ няма нищо за нея. */
    @Test fun hubWithoutVerifierHasNoScanButton() {
        launch(deepLink = null, signedIn = false)
        val my = hasText("Моето") and isSelectable()
        compose.waitUntil(10_000) { compose.onAllNodes(my).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(my).onFirst().performClick()
        waitFor("Член съм на читалището")
        kotlin.test.assertEquals(0, compose.onAllNodes(hasText("Сканирай карта")).fetchSemanticsNodes().size)
        kotlin.test.assertEquals(0, compose.onAllNodes(hasText("Проверка на членска карта")).fetchSemanticsNodes().size)
    }
}
