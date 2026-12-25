package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.ui.screens.my.WALLET_TAG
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
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Вълна 37 „hub“: „Моето“ според това кой е човекът — снимки `w37-hub-*.png` (клонът „screenshots“):
 * гостът (трите врати), читател и член (портфейлът с двете карти — отпред библиотеката или
 * читалището, смяната с превключвателя и с действието за TalkBack), само член (картата, вносът,
 * „Докосни за QR кода“ и поканата към читателската карта, скрита с „×“) и „Сканирай карта“ за
 * проверяващия. Мостовете са фалшиви ([TestBackend], [FakeMemberBridge]) — без истински вход.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h1600dp-xhdpi")
class W37HubScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val bridge = FakeMemberBridge()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    /** Събота, 19.12.2026, 10:00 в София — вносът за 2026 още не е платен (срок 31.12). */
    private val clock = FixedClock(Instant.parse("2026-12-19T08:00:00Z"))
    private lateinit var container: AppContainer

    private fun loan(id: String, title: String, author: String, out: String, due: String) =
        """{"loanId":"$id","inv":${id.hashCode() and 0xffff},"title":"$title","author":"$author","dateOut":"$out","dateDue":"$due","renewPending":false,"canRenew":true}"""

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        bridge.install(backend)
        backend.json(
            "${TestBackend.API}/v1/capabilities",
            """{"apiVersion":1,"login":true,"profile":true,"loans":true,"membership":true,"renew":true,"history":false,"messages":false}""",
        )
        backend.json(
            "${TestBackend.API}/v1/me",
            """{"readerId":"R1","cardNumber":"1024-5678","fullName":"Мария Петрова","membership":{"memberNumber":"1024-5678","holderName":"Мария Петрова","validUntil":"2027-06-30","status":"active","barcode":"10245678"}}""",
        )
        backend.json("${TestBackend.API}/v1/me/messages", """{"items":[]}""")
        backend.loans()
        container = backend.container(app, clock)
        app.container = container
        runBlocking {
            container.memberCardRepository.logout()
            container.memberVerifierRepository.signOut()
        }
    }

    @After fun tearDown() = backend.shutdown()

    private fun signInReader() = runBlocking<Unit> {
        assertIs<Outcome.Success<Unit>>(container.authRepository.login("0042", "1234".toCharArray(), remember = false))
    }

    /** Вход в членската карта (фалшивият мост). [cached] — картата и вносът вече са запазени. */
    private fun signInMember(cached: Boolean = true) = runBlocking<Unit> {
        assertIs<Outcome.Success<Unit>>(container.memberCardRepository.login("7", FakeMemberBridge.PIN))
        if (cached) {
            container.memberCardRepository.card()
            container.memberCardRepository.dues()
        }
    }

    private fun launch(mode: ThemeMode = ThemeMode.LIGHT, palette: ThemePalette = ThemePalette.YAVORETS) {
        val style = ThemeStyle(palette)
        compose.setContent {
            ChitalishteTheme(mode = mode, style = style) {
                ChitalishteRoot(
                    container, AppSettings(onboardingDone = true, introShown = true, themeMode = mode, themeStyle = style),
                    MutableStateFlow(null), showIntro = false,
                )
            }
        }
        val my = hasText("Моето") and isSelectable()
        compose.waitUntil(15_000) { compose.onAllNodes(my).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(my).onFirst().performClick()
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun waitForDescription(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun count(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().size

    private fun shown(text: String) {
        compose.waitForIdle()
        val nodes = compose.onAllNodes(hasText(text, substring = true))
        val n = nodes.fetchSemanticsNodes().size
        if ((0 until n).none { runCatching { nodes[it].assertIsDisplayed() }.isSuccess }) throw AssertionError("„$text“ не се вижда ($n в дървото)")
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Под заоблените долни ъгли на предната (бордо) карта не се подава задната (зелена). */
    private fun assertNoBackCardInTheCorners() {
        val wallet = compose.onAllNodes(hasTestTag(WALLET_TAG)).fetchSemanticsNodes().single().boundsInRoot
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        for (y in wallet.bottom.toInt() - 12 until wallet.bottom.toInt()) for (x in 0 until bmp.width) {
            val c = bmp.getPixel(x, y)
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            assertTrue(g <= r + 12, "зелено от задната карта при ($x, $y)")
        }
    }

    /** Сегментът [label] на превключвателя под портфейла. */
    private fun segment(label: String) = compose.onAllNodes(hasText(label) and isSelectable()).onFirst()

    // ── Гост: трите врати ─────────────────────────────────────────────────

    private fun guestDoors(mode: ThemeMode, palette: ThemePalette, name: String) {
        launch(mode, palette)
        waitFor("Чета в библиотеката")
        shown("Така ще изглежда картата ти")
        shown("Член съм на читалището")
        shown("Искам да стана член")
        // Входът е включен (capabilities) — бутонът „Вход“ във вратата на библиотеката.
        compose.waitUntil(15_000) { compose.onAllNodes(hasText("Вход") and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        // Без вход никъде — нито картите, нито превключвателят, нито поканата за другата карта.
        assertEquals(0, count("Докосни за QR кода"))
        assertEquals(0, count("Член си и на читалището?"))
        shot(name)
    }

    @Test fun guestDoorsLight() = guestDoors(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w37-hub-01-guest-doors-light")

    @Test fun guestDoorsNightDark() = guestDoors(ThemeMode.DARK, ThemePalette.NIGHT, "w37-hub-02-guest-doors-night-dark")

    /** „Член съм на читалището“ води към входа в членската карта (номер и ПИН). */
    @Test fun memberDoorOpensMemberSignIn() {
        launch()
        waitFor("Член съм на читалището")
        compose.waitForIdle()
        compose.onAllNodes(hasText("Член съм на читалището", substring = true) and hasClickAction()).onFirst()
            .performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        waitFor("Членски номер")
    }

    // ── Читател и член: портфейлът ────────────────────────────────────────

    /** Без заети книги отпред е читалището: вносът, „Докосни за QR кода“; книгите — не. */
    @Test fun walletMemberFront() {
        signInReader()
        signInMember()
        launch()
        waitFor("Докосни за QR кода")
        waitForDescription("Мария Петрова Иванова")
        shown("Вносът за 2026 — до 31.12.2026")
        segment("Читалище").assertIsSelected()
        assertEquals(0, count("Валидна до"))
        assertEquals(0, count("Моето членство"))
        // И двете карти са свързани — без покана за другата.
        assertEquals(0, count("Член си и на читалището?"))
        assertEquals(0, count("Четеш и в библиотеката?"))
        shot("w37-hub-03-wallet-member-front")
        segment("Профил").performClick()
        waitFor("Моят профил")
        assertEquals(0, count("Член си и на читалището?"))
        assertEquals(0, count("Четеш и в библиотеката?"))
    }

    /** Със заети книги отпред е библиотеката; превключвателят „Читалище“ сменя картите и съдържанието. */
    @Test fun walletLibraryFrontAndSwitch() {
        backend.loans(loan("L1", "Под игото", "Иван Вазов", "2026-11-23", "2026-12-21"))
        signInReader()
        signInMember()
        launch()
        waitFor("Срокът наближава")
        waitFor("Валидна до 30.06.2027")
        segment("Библиотека").assertIsSelected()
        assertEquals(0, count("Докосни за QR кода"))
        shot("w37-hub-04-wallet-library-front")
        assertNoBackCardInTheCorners()
        segment("Читалище").performClick()
        waitFor("Докосни за QR кода")
        segment("Читалище").assertIsSelected()
        compose.waitUntil(5_000) { count("Срокът наближава") == 0 }
        shot("w37-hub-05-wallet-switched-to-member")
    }

    /** TalkBack: предната карта има действието „Покажи другата карта“ — то разменя картите. */
    @Test fun walletSwapsWithTheAccessibilityAction() {
        signInReader()
        signInMember()
        launch()
        waitFor("Докосни за QR кода")
        val withSwap = SemanticsMatcher("има „Покажи другата карта“") { node ->
            node.config.getOrNull(SemanticsActions.CustomActions).orEmpty().any { it.label == "Покажи другата карта" }
        }
        compose.waitUntil(10_000) { compose.onAllNodes(withSwap).fetchSemanticsNodes().isNotEmpty() }
        val nodes = compose.onAllNodes(withSwap).fetchSemanticsNodes()
        assertEquals(1, nodes.size, "действието е само на предната карта")
        val action = nodes.single().config[SemanticsActions.CustomActions].first { it.label == "Покажи другата карта" }
        compose.runOnIdle { assertTrue(action.action()) }
        waitFor("Валидна до 30.06.2027")
        segment("Библиотека").assertIsSelected()
        // Смяната се обявява („Отпред: Библиотека“).
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasContentDescription("Отпред: Библиотека")).fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)).fetchSemanticsNodes().isNotEmpty())
    }

    @Test fun walletNightDark() {
        signInReader()
        signInMember()
        launch(ThemeMode.DARK, ThemePalette.NIGHT)
        waitFor("Докосни за QR кода")
        waitForDescription("Мария Петрова Иванова")
        shot("w37-hub-06-wallet-night-dark")
    }

    @Config(qualifiers = "bg-w800dp-h1280dp-xhdpi")
    @Test fun walletTablet() {
        backend.loans(loan("L1", "Под игото", "Иван Вазов", "2026-11-23", "2026-12-21"))
        signInReader()
        signInMember()
        launch()
        waitFor("Срокът наближава")
        shown("Библиотека")
        shown("Читалище")
        // На широк екран членската карта (с пропорциите на карта) е по-висока от ниската и широка
        // читателска — отзад тя се подава само с тясна ивица, не надвисва над предната.
        val front = SemanticsMatcher("има „Покажи другата карта“") { node ->
            node.config.getOrNull(SemanticsActions.CustomActions).orEmpty().any { it.label == "Покажи другата карта" }
        }
        compose.waitForIdle()
        val wallet = compose.onAllNodes(hasTestTag(WALLET_TAG)).fetchSemanticsNodes().single().boundsInRoot
        val card = compose.onAllNodes(front).fetchSemanticsNodes().single().boundsInRoot
        val density = compose.onRoot().fetchSemanticsNode().layoutInfo.density.density
        val peekDp = (card.top - wallet.top) / density
        assertTrue(peekDp in 10f..30f, "задната карта се подава с $peekDp dp")
        assertTrue(kotlin.math.abs(wallet.bottom - card.bottom) / density < 2f, "портфейлът свършва с предната карта")
        shot("w37-hub-07-wallet-tablet")
    }

    // ── Само член ─────────────────────────────────────────────────────────

    /** Без запазена карта — „Моето“ я взима веднъж от моста (дотогава — заместител със същия размер). */
    @Test fun memberOnly() {
        signInMember(cached = false)
        launch()
        waitFor("Докосни за QR кода")
        waitForDescription("Мария Петрова Иванова")
        waitFor("Вносът за 2026 — до 31.12.2026")
        // Без книгите на библиотеката и без превключвател; „Искам да прочета“ е ред по-долу.
        assertEquals(0, count("Сега чета"))
        assertEquals(0, count("Срокът"))
        assertEquals(0, compose.onAllNodes(hasText("Библиотека") and isSelectable()).fetchSemanticsNodes().size)
        assertTrue(count("Искам да прочета") > 0)
        compose.onAllNodes(hasText("Четеш и в библиотеката?", substring = true)).onFirst().performScrollTo()
        shown("Четеш и в библиотеката? Влез с читателската си карта")
        shown("Добави карта")
        shot("w37-hub-08-member-only")
        // „×“ скрива поканата — и тя не се връща.
        compose.onAllNodes(hasContentDescription("Скрий поканата")).onFirst().performClick()
        compose.waitUntil(5_000) { count("Четеш и в библиотеката?") == 0 }
        assertTrue("reader" in runBlocking { container.settings.otherCardHintsDismissed.first() })
    }

    @Test fun memberOnlyPaidDark() {
        bridge.duesStatus = "paid"
        signInMember()
        launch(ThemeMode.DARK)
        waitFor("Вносът за 2026 е платен")
        shot("w37-hub-09-member-only-paid-dark")
    }

    // ── Само читател: поканата за членската карта ─────────────────────────

    @Test fun readerOnlyHintOpensMemberSignIn() {
        signInReader()
        launch()
        waitFor("Валидна до 30.06.2027")
        // Поканата е в раздела „Профил“ (вълна 42).
        segment("Профил").performClick()
        waitFor("Член си и на читалището?")
        compose.onAllNodes(hasText("Член си и на читалището?", substring = true) and hasClickAction()).onFirst()
            .performScrollTo().performClick()
        waitFor("Членски номер")
    }

    // ── Проверяващ ────────────────────────────────────────────────────────

    @Test fun verifierSeesScanAtTheTop() {
        signInReader()
        signInMember()
        runBlocking { assertIs<Outcome.Success<Unit>>(container.memberVerifierRepository.login(FakeMemberBridge.VERIFIER_CODE)) }
        launch()
        waitFor("Сканирай карта")
        waitFor("Докосни за QR кода")
        // Бутонът е над картите.
        val scan = compose.onAllNodes(hasText("Сканирай карта", substring = true) and hasClickAction()).onFirst().fetchSemanticsNode().boundsInRoot
        val switch = segment("Читалище").fetchSemanticsNode().boundsInRoot
        assertTrue(scan.bottom <= switch.top, "„Сканирай карта“ е над портфейла: $scan, $switch")
        assertEquals(0, compose.onAllNodes(hasText("Проверка на членска карта")).fetchSemanticsNodes().size)
        shot("w37-hub-10-verifier")
    }
}
