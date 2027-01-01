package org.chyavorec.app.ui

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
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
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.AppSettings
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
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Електронната членска карта на читалището: входът (и 429 с изчакването), картата с QR кода,
 * QR кодът на цял екран, без връзка (запазената карта без код), „Членски внос“ с „Как да платя“
 * и членската част на „Моето“ — в светла и тъмна тема и в палитрата „Нощ“. Мостът е фалшив
 * ([FakeMemberBridge]). Снимки member-*.png.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h1100dp-xhdpi")
class MemberCardScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val bridge = FakeMemberBridge()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val members = FakeMemberBridge.MEMBERS

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "$members/v1/auth/login" -> bridge.login(request)
                "$members/v1/auth/refresh" -> MockResponse().setResponseCode(401)
                "$members/v1/auth/logout" -> MockResponse().setResponseCode(204)
                "$members/v1/me/card" -> bridge.authorized(request) { bridge.card() }
                "$members/v1/me/dues" -> bridge.authorized(request) { bridge.dues() }
                // Едно съобщение „само за членове“: влезлият член го вижда в „За членове“.
                "/data/app-messages.json" -> MockResponse().setBody(MEMBERS_MESSAGES)
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
        // В мрежата (без лентата „Няма интернет връзка“ в снимките).
        network(online = true)
    }

    private fun network(online: Boolean) {
        val cm = ApplicationProvider.getApplicationContext<Application>().getSystemService(ConnectivityManager::class.java)
        val caps = ShadowNetworkCapabilities.newInstance()
        if (online) {
            shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
    }

    @After fun stop() {
        runCatching { server.shutdown() }
    }

    private val base get() = server.url("/").toString().trimEnd('/')

    private fun container(): AppContainer {
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        return AppContainer(
            ApplicationProvider.getApplicationContext(), config,
            FixedClock(Instant.parse("2026-12-18T10:00:00Z")), XorTestCipher(), OkHttpClient(),
        )
    }

    /**
     * [signedIn] — вход преди показването; [offline] — после телефонът остава без интернет (запазената карта без код);
     * [silent] — интернет има, но сървърът не отговаря.
     */
    private fun launch(
        deepLink: String? = "my/member-card",
        dark: Boolean = false,
        palette: ThemePalette? = null,
        signedIn: Boolean = true,
        offline: Boolean = false,
        silent: Boolean = false,
    ) {
        val container = container()
        runBlocking {
            val repo = container.memberCardRepository
            repo.logout()
            if (signedIn) {
                assertIs<Outcome.Success<Unit>>(repo.login("7", FakeMemberBridge.PIN))
                if (offline || silent) {
                    repo.card()
                    repo.dues()
                }
            }
        }
        if (offline || silent) server.shutdown()
        if (offline) network(online = false)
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

    private fun waitForDescription(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Обръща картата към QR кода (бутонът под нея — същото като докосване на картата). */
    private fun flip() {
        compose.onAllNodes(hasText("Покажи QR кода") and hasClickAction()).onFirst().performScrollTo().performClick()
        compose.waitForIdle()
    }

    private fun card(dark: Boolean = false, palette: ThemePalette? = null) {
        launch(dark = dark, palette = palette)
        // Лицето на картата е едно описание за TalkBack; QR кодът — свое (на гърба).
        waitForDescription("Мария Петрова Иванова")
        flip()
        waitForDescription("QR код на членската карта № 7")
        waitFor("Покажи на цял екран")
    }

    /** Лицето: зелено със злато, „Член от 2019 г. · 7 години“; под него — печатите, „За членове“ и поканата. */
    private fun front(dark: Boolean = false, palette: ThemePalette? = null) {
        launch(dark = dark, palette = palette)
        waitForDescription("Член от 2019 г. · 7 години")
        waitForDescription("2026: още не е платено")
        waitFor("Покажи QR кода")
    }

    @Test fun frontLight() {
        front()
        shot("member-card-front-light")
    }

    @Test fun frontNightDark() {
        front(dark = true, palette = ThemePalette.NIGHT)
        shot("member-card-front-night-dark")
    }

    /** Членът (без читателски вход и карта) вижда съобщенията „само за членове“ — под картата. */
    @Test fun membersCornerShowsMembersMessages() {
        launch()
        waitForDescription("Мария Петрова Иванова")
        waitFor("Общо събрание на членовете")
        compose.onAllNodes(hasText("ЗА ЧЛЕНОВЕ")).onFirst().performScrollTo().assertIsDisplayed()
        compose.onAllNodes(hasText("Общо събрание на членовете")).onFirst().performScrollTo()
        shot("member-card-corner")
    }

    /** „Покани приятел“: системното „Сподели“ с връзката към заявлението и нищо лично. */
    @Test fun inviteSharesOnlyTheJoinLink() {
        launch()
        waitForDescription("Мария Петрова Иванова")
        compose.onAllNodes(hasText("Покани приятел") and hasClickAction()).onFirst().performScrollTo().performClick()
        val chooser = shadowOf(ApplicationProvider.getApplicationContext<Application>()).nextStartedActivity
        assertEquals(Intent.ACTION_CHOOSER, chooser?.action)
        @Suppress("DEPRECATION")
        val send = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        val text = send?.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        assertTrue("https://chyavorec.org/chlenstvo" in text, text)
        assertFalse("Мария" in text || "Иванова" in text || "№ 7" in text, text)
    }

    @Test fun cardLight() {
        card()
        shot("member-card-light")
    }

    @Test fun cardDark() {
        card(dark = true)
        shot("member-card-dark")
    }

    @Test fun cardNightLight() {
        card(palette = ThemePalette.NIGHT)
        shot("member-card-night-light")
    }

    @Test fun cardNightDark() {
        card(dark = true, palette = ThemePalette.NIGHT)
        shot("member-card-night-dark")
    }

    @Test fun qrFullscreen() {
        card()
        compose.onAllNodes(hasText("Покажи на цял екран") and hasClickAction()).onFirst().performScrollTo().performClick()
        waitFor("Членски № 7")
        shot("member-qr-fullscreen")
    }

    /** Без връзка — запазеният офлайн пропуск (14 дни) с „данни към …“. */
    @Test fun offlineShowsThePass() {
        launch(offline = true)
        waitForDescription("Мария Петрова Иванова")
        waitFor("последните запазени данни")
        flip()
        waitFor("Офлайн пропуск, данни към")
        waitForDescription("QR код на членската карта № 7")
        shot("member-card-offline-pass")
    }

    /** Без връзка и с изтекъл пропуск — без QR код, с молба за връзка. */
    @Test fun offlineWithExpiredPassHasNoQr() {
        bridge.passExpiresAt = "2026-12-18T09:00:00Z"
        launch(offline = true, dark = true)
        waitForDescription("Мария Петрова Иванова")
        flip()
        waitFor("Свържете се с интернет за нов код")
        shot("member-card-offline-dark")
    }

    /** Сървърът не отговаря, а телефонът е с интернет — без „няма връзка“ и без молба за интернет. */
    @Test fun silentServerIsNotCalledOffline() {
        bridge.passExpiresAt = "2026-12-18T09:00:00Z"
        launch(silent = true)
        waitForDescription("Мария Петрова Иванова")
        waitFor("Временно не можем да обновим данните")
        flip()
        waitFor("Временно няма нов код")
        for (text in listOf("Няма връзка", "Няма интернет", "Свържете се с интернет")) {
            assertEquals(0, compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().size, text)
        }
        shot("w48-member-card-silent-server")
    }

    @Test fun passFullscreen() {
        launch(offline = true)
        waitForDescription("Мария Петрова Иванова")
        flip()
        waitFor("Офлайн пропуск, данни към")
        compose.onAllNodes(hasText("Покажи на цял екран") and hasClickAction()).onFirst().performScrollTo().performClick()
        waitFor("Членски № 7")
        shot("member-pass-fullscreen")
    }

    private fun login(dark: Boolean = false, palette: ThemePalette? = null) {
        launch(dark = dark, palette = palette, signedIn = false)
        waitFor("Членски номер")
    }

    @Test fun loginLight() {
        login()
        shot("member-login-light")
    }

    @Test fun loginNightDark() {
        login(dark = true, palette = ThemePalette.NIGHT)
        shot("member-login-night-dark")
    }

    @Test fun loginRateLimited() {
        login()
        compose.onAllNodes(hasSetTextAction())[0].performTextInput("7")
        compose.onAllNodes(hasSetTextAction())[1].performTextInput("111111")
        compose.onAllNodes(hasSetTextAction())[1].performImeAction()
        waitFor("Твърде много опити")
        shot("member-login-429")
    }

    @Test fun loginNotSwitchedOnYet() {
        login(dark = true)
        compose.onAllNodes(hasSetTextAction())[0].performTextInput("503")
        compose.onAllNodes(hasSetTextAction())[1].performTextInput(FakeMemberBridge.PIN)
        compose.onAllNodes(hasSetTextAction())[1].performImeAction()
        waitFor("още не е включена")
        shot("member-login-503-dark")
    }

    private fun dues(dark: Boolean = false, palette: ThemePalette? = null) {
        launch(deepLink = "my/member-dues", dark = dark, palette = palette)
        waitFor("Основание за плащане")
        waitFor("BG80 BNBG")
    }

    @Test fun duesLight() {
        dues()
        // Печатите: платените години и текущата (празна, „до 31 декември“).
        waitForDescription("2025: платено на 14 февруари 2025")
        waitForDescription("2024: платено на 20 май 2024")
        waitForDescription("2026: още не е платено, срокът е до 31 декември 2026")
        shot("member-dues-light")
        // Текущият печат води към „Как да платя“.
        compose.onAllNodes(hasContentDescription("2026: още не е платено", substring = true) and hasClickAction()).onFirst().performClick()
        compose.waitForIdle()
        compose.onAllNodes(hasText("BG80 BNBG", substring = true)).onFirst().assertIsDisplayed()
    }

    @Test fun duesDark() {
        bridge.duesStatus = "overdue"
        dues(dark = true)
        waitFor("Неплатени минали години: 2024")
        waitForDescription("2024: неплатено, срокът е минал")
        shot("member-dues-overdue-dark")
    }

    @Test fun duesNightLight() {
        bridge.duesStatus = "paid"
        dues(palette = ThemePalette.NIGHT)
        shot("member-dues-paid-night-light")
    }

    /**
     * „Моето“ само за член на читалището: членската карта с „Докосни за QR кода“ и един ред за вноса
     * (вълна 38 — без повторенията „Членски внос“ и „Членска карта“), без книгите на библиотеката.
     */
    @Test fun hubTile() {
        launch(deepLink = null)
        val my = hasText("Моето") and isSelectable()
        compose.waitUntil(10_000) { compose.onAllNodes(my).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(my).onFirst().performClick()
        waitFor("Докосни за QR кода")
        waitForDescription("Мария Петрова Иванова")
        waitFor("Вносът за 2026 — до 31.12.2026")
        compose.onAllNodes(hasText("виж как да платиш", substring = true)).onFirst().performScrollTo().assertIsDisplayed()
        kotlin.test.assertEquals(0, compose.onAllNodes(hasText("Членски внос")).fetchSemanticsNodes().size)
        kotlin.test.assertEquals(0, compose.onAllNodes(hasText("Сега чета")).fetchSemanticsNodes().size)
        shot("member-hub-tile")
    }

    private companion object {
        const val MEMBERS_MESSAGES = """[
          {"id":"w37-all","title":"Ново работно време","body":"От понеделник","audience":"all","createdAt":"2026-12-10T08:00:00Z"},
          {"id":"w37-members","title":"Общо събрание на членовете","body":"В събота от 11 ч.","audience":"members","createdAt":"2026-12-12T08:00:00Z"}
        ]"""
    }
}
