package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.FakeDeviceUnlock
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.TestBackend
import org.chyavorec.app.TestResources
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowSystemClock
import java.io.File
import java.time.Duration
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * „Искай отключване за личните екрани“ (одит 31.12.2026, SEC-01), снимки `w48-lock-*.png`: докато личната зона е
 * заключена, „Начало“, „Моето“, „Моят профил“ и „Членство“ не показват име, номер, баркод, книга или срок; отказът
 * не води до тях, а отключването ги връща. Мостовете са фалшиви.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h1700dp-xhdpi")
class W48PersonalLockScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val bridge = FakeMemberBridge()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    /** Събота, 19.12.2026, 10:00 в София. */
    private val clock = FixedClock(Instant.parse("2026-12-19T08:00:00Z"))
    private val unlock = FakeDeviceUnlock(available = true)
    private lateinit var container: AppContainer

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        bridge.install(backend)
        backend.json(
            "${TestBackend.API}/v1/capabilities",
            """{"apiVersion":1,"login":true,"profile":true,"loans":true,"membership":true,"renew":true,"history":true,"messages":false}""",
        )
        backend.json(
            "${TestBackend.API}/v1/me",
            """{"readerId":"R1","cardNumber":"1024-5678","fullName":"Мария Петрова","email":"maria@example.bg","membership":$MEMBERSHIP}""",
        )
        backend.json("${TestBackend.API}/v1/me/membership", MEMBERSHIP)
        backend.json("${TestBackend.API}/v1/me/messages", """{"items":[]}""")
        backend.loans(
            """{"loanId":"L1","inv":11,"title":"Под игото","author":"Иван Вазов","dateOut":"2026-11-23","dateDue":"2026-12-21","renewPending":false,"canRenew":true}""",
        )
        backend.json(
            "${TestBackend.API}/v1/me/history",
            """{"items":[{"loanId":"H1","inv":399685,"title":"Аз обичам Ню Йорк","author":"Келк, Линдзи","dateOut":"2026-11-02","dateIn":"2026-11-25"}],"generated":"2026-12-19T07:00:00Z"}""",
        )
        backend.json("/katalog.json", TestResources.text("katalog-sample.json"))
        container = backend.container(app, clock, unlock = unlock)
        app.container = container
    }

    @After fun tearDown() = backend.shutdown()

    private fun signIn(reader: Boolean = true, member: Boolean = false) = runBlocking<Unit> {
        if (reader) {
            assertIs<Outcome.Success<Unit>>(container.authRepository.login("0042", "1234".toCharArray(), remember = false))
            assertIs<Outcome.Success<*>>(container.libraryRepository.loans(force = true))
            assertIs<Outcome.Success<*>>(container.libraryRepository.history(force = true))
        }
        if (member) {
            assertIs<Outcome.Success<Unit>>(container.memberCardRepository.login("7", FakeMemberBridge.PIN))
            container.memberCardRepository.card()
        }
    }

    private fun launch(route: String? = null, mode: ThemeMode = ThemeMode.LIGHT) {
        compose.setContent {
            ChitalishteTheme(mode = mode) {
                ChitalishteRoot(
                    container, AppSettings(onboardingDone = true, introShown = true, themeMode = mode, requireUnlock = true),
                    MutableStateFlow(route), showIntro = false,
                )
            }
        }
    }

    private fun openMy() {
        val my = hasText("Моето") and isSelectable()
        compose.waitUntil(15_000) { compose.onAllNodes(my).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(my).onFirst().performClick()
    }

    /** Всичко, което човек вижда или чува с екранен четец. */
    private fun everything(): String {
        compose.waitForIdle()
        return compose.onAllNodes(SemanticsMatcher("всички") { true }, useUnmergedTree = true).fetchSemanticsNodes().flatMap { n ->
            listOf(SemanticsProperties.ContentDescription, SemanticsProperties.StateDescription)
                .mapNotNull { key -> n.config.getOrElseNullable(key) { null }?.toString() } +
                n.config.getOrElseNullable(SemanticsProperties.Text) { null }.orEmpty().map { it.text }
        }.joinToString("\n")
    }

    private fun assertNothingPersonal(where: String, public: Set<String> = emptySet()) {
        val all = everything()
        for (secret in listOf("Мария", "Петрова", "1024", "maria@", "Под игото", "21.12", "21 декември", "Член № 7", "Неплатен", "Удължи", "Аз обичам") - public) {
            assertTrue(secret !in all, "$where: вижда се „$secret“\n$all")
        }
    }

    /** Без значение от главните букви — етикетът над раздел е изписан с главни. */
    private fun has(text: String) = compose.onAllNodes(hasText(text, substring = true, ignoreCase = true)).fetchSemanticsNodes().isNotEmpty()
    private fun waitFor(text: String) = try {
        compose.waitUntil(15_000) { has(text) }
    } catch (e: androidx.compose.ui.test.ComposeTimeoutException) {
        throw AssertionError("„$text“ не се появи:\n${everything()}", e)
    }

    /** Членската карта е едно цяло за екранния четец — с описание вместо отделни текстове. */
    private fun spoken(text: String) = compose.onAllNodes(hasContentDescription(text, substring = true)).fetchSemanticsNodes().isNotEmpty()

    private fun tap(text: String) = compose.onAllNodes(hasText(text) and hasClickAction()).onFirst().performScrollTo().performClick()

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Над минута на заден план — личната зона се заключва. */
    private fun leaveForAMinute() = compose.runOnIdle {
        container.personalUnlock.onBackground()
        ShadowSystemClock.advanceBy(Duration.ofSeconds(61))
        container.personalUnlock.onForeground()
    }

    private fun lockedHub(mode: ThemeMode, name: String, reader: Boolean = true, member: Boolean = false) {
        signIn(reader, member)
        launch(mode = mode)
        openMy()
        waitFor("Личните екрани са заключени")
        waitFor("Личните данни са скрити".takeIf { reader } ?: "Личните екрани са заключени")
        assertEquals(0, unlock.calls, "проверката не излиза сама — само с „Отключи“")
        assertNothingPersonal("„Моето“")
        assertTrue(has("Искам да прочета") && has("Известия"), "отвореното и досега остава")
        shot(name)
    }

    @Test fun hubHidesThePersonalDetailsUntilUnlocked() {
        lockedHub(ThemeMode.LIGHT, "w48-lock-01-hub-light")
        tap("Отключи")
        waitFor("Мария Петрова")
        waitFor("Срокът наближава")
        assertEquals(1, unlock.calls)
        assertTrue(!has("Личните екрани са заключени"))
        // Над минута извън приложението — пак без лични данни.
        leaveForAMinute()
        waitFor("Личните екрани са заключени")
        assertNothingPersonal("„Моето“ след минута")
    }

    @Test fun bothCardsAreHiddenInTheWallet() {
        lockedHub(ThemeMode.DARK, "w48-lock-02-wallet-dark", member = true)
        // И другата карта отпред е без данни.
        val member = hasText("Читалище") and isSelectable()
        compose.onAllNodes(member).onFirst().performClick()
        compose.waitUntil(15_000) { spoken("Личните данни са скрити") }
        assertNothingPersonal("членската карта отпред")
        tap("Отключи")
        compose.waitUntil(15_000) { spoken("Мария Петрова Иванова") }
        compose.onAllNodes(hasText("Библиотека") and isSelectable()).onFirst().performClick()
        waitFor("Мария Петрова")
        waitFor("Срокът наближава")
    }

    @Test fun theMembershipCardAloneIsHidden() {
        lockedHub(ThemeMode.LIGHT, "w48-lock-03-member-light", reader = false, member = true)
        assertTrue(spoken("Личните данни са скрити"))
        tap("Отключи")
        compose.waitUntil(15_000) { spoken("Мария Петрова Иванова") }
    }

    /** Отказът на отпечатъка връща към „Моето“ — и там няма нищо лично. */
    @Test fun refusalLeadsToTheLockedHub() {
        val refusing = FakeDeviceUnlock(true, false)
        container = backend.container(app, clock, unlock = refusing)
        app.container = container
        signIn()
        launch(route = "my/membership")
        compose.waitUntil(15_000) { compose.waitForIdle(); refusing.calls == 1 }
        waitFor("Личните екрани са заключени")
        assertNothingPersonal("след отказ")
    }

    /** „Моят профил“ и „Членство“ се отварят зад същата проверка, а след минута отвън пак са заключени. */
    @Test fun profileAndMembershipAreBehindTheLock() {
        signIn()
        launch(route = "my/membership")
        waitFor("Мария Петрова")
        assertEquals(1, unlock.calls, "проверка преди „Членство“")
        compose.onAllNodes(hasContentDescription("Назад")).onFirst().performClick()
        openMy()
        waitFor("Днес")
        compose.onAllNodes(hasText("Профил") and isSelectable()).onFirst().performScrollTo().performClick()
        waitFor("Моят профил")
        tap("Моят профил")
        waitFor("maria@example.bg")
        assertEquals(1, unlock.calls, "отключеното важи и тук")
        leaveForAMinute()
        // Екранът пита сам — като картата; до отговора (тук — веднага „да“) данните ги няма.
        compose.waitUntil(15_000) { compose.waitForIdle(); unlock.calls == 2 }
        waitFor("maria@example.bg")
    }

    private fun scrollHome(text: String) {
        val list = hasScrollToNodeAction() and SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Начало")
        compose.waitUntil(20_000) { runCatching { compose.onAllNodes(list).onFirst().performScrollToNode(hasText(text, substring = true)) }.isSuccess }
    }

    /** „Начало“: без книгата и срока, а „За теб“ не издава прочетеното. */
    @Config(qualifiers = "bg-w411dp-h891dp-xhdpi")
    @Test fun homeHidesTheLoanAndTheReadingHistory() {
        signIn()
        launch()
        waitFor("Сроковете се виждат след отключване")
        assertNothingPersonal("„Начало“")
        compose.onAllNodes(hasText("Сроковете се виждат след отключване", substring = true)).onFirst().assertIsDisplayed()
        shot("w48-lock-04-home-light")
        scrollHome("За теб")
        assertTrue(!has("По твоето четене"), "препоръките по историята")
        assertTrue(has("Най-четени и нови"))
        // Прочетената книга е и сред „Нови постъпления“ на пробния каталог — там тя е на всички.
        assertNothingPersonal("„За теб“", public = setOf("Аз обичам"))
        // Отключено — както досега.
        container.personalUnlock.unlock()
        waitFor("По твоето четене")
        scrollHome("Под игото")
        assertTrue(!has("Сроковете се виждат след отключване"))
    }

    private companion object {
        const val MEMBERSHIP =
            """{"memberNumber":"1024-5678","holderName":"Мария Петрова","validUntil":"2027-06-30","status":"active","barcode":"10245678"}"""
    }
}
