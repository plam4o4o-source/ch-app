package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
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
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.R
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.screens.home.QuickActionsMemo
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
 * „Членска карта“ в бързите действия на „Начало“ — само при вход като член на читалището, и
 * докосването отваря картата. Мостът е фалшив ([FakeMemberBridge]). Снимки home-member-*.png.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class HomeMemberQuickActionTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val bridge = FakeMemberBridge()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val members = FakeMemberBridge.MEMBERS
    private val app get() = ApplicationProvider.getApplicationContext<Application>()

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "$members/v1/auth/login" -> bridge.login(request)
                "$members/v1/auth/refresh" -> MockResponse().setResponseCode(401)
                "$members/v1/auth/logout" -> MockResponse().setResponseCode(204)
                "$members/v1/me/card" -> bridge.authorized(request) { bridge.card() }
                "$members/v1/me/dues" -> bridge.authorized(request) { bridge.dues() }
                "/data/app-messages.json" -> MockResponse().setBody("[]")
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
        // В мрежата (без лентата „Няма интернет връзка“; картата се зарежда от моста).
        val cm = app.getSystemService(ConnectivityManager::class.java)
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
    }

    /** Без членската сесия и без запомненото „член“ за следващите тестове в процеса. */
    @After fun stop() {
        runCatching { server.shutdown() }
        File(app.noBackupFilesDir, "secure/member-session.bin").delete()
        QuickActionsMemo.member = false
    }

    private fun launch(dark: Boolean = false, palette: ThemePalette? = null) {
        val base = server.url("/").toString().trimEnd('/')
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(app, config, FixedClock(Instant.parse("2026-12-21T10:00:00Z")), XorTestCipher(), OkHttpClient())
        runBlocking {
            val repo = container.memberCardRepository
            repo.logout()
            assertIs<Outcome.Success<Unit>>(repo.login("7", FakeMemberBridge.PIN))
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
                ChitalishteRoot(container, settings, MutableStateFlow(null), showIntro = false)
            }
        }
    }

    private val action get() = hasText(app.getString(R.string.qa_member_card)) and hasClickAction()

    private fun waitForAction() =
        compose.waitUntil(15_000) { compose.onAllNodes(action).fetchSemanticsNodes().isNotEmpty() }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun memberCardIsOneTapFromHome() {
        launch()
        waitForAction()
        shot("home-member-quick-actions")
        compose.onNode(action).performClick()
        // Картата на члена (лицето ѝ е едно описание за TalkBack).
        compose.waitUntil(15_000) {
            compose.onAllNodes(hasContentDescription("Мария Петрова Иванова", substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun memberQuickActionNightDark() {
        launch(dark = true, palette = ThemePalette.NIGHT)
        waitForAction()
        shot("home-member-quick-actions-night-dark")
    }
}
