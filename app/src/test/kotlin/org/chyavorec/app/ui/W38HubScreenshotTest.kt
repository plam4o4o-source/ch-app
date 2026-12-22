package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.screens.my.MINI_CARD_TAG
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
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * Вълна 38 „hub“, снимки `w38-hub-*.png`: „Моето“ без повторения за члена (една карта, „Докосни за QR
 * кода“ и един ред за вноса — платен, неплатен, просрочен, неизвестен), етикетът за валидността на
 * читателската карта (валидна, изтича след 9 дни, изтекла, спряна) и малката карта под лентата, когато
 * голямата е превъртяна — светла и тъмна тема, „Нощ“, шрифт 2.0 и таблет. Мостовете са фалшиви.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W38HubScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val bridge = FakeMemberBridge()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    /** Събота, 19.12.2026, 10:00 в София. */
    private val clock = FixedClock(Instant.parse("2026-12-19T08:00:00Z"))
    private lateinit var container: AppContainer

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        bridge.install(backend)
        backend.json(
            "${TestBackend.API}/v1/capabilities",
            """{"apiVersion":1,"login":true,"profile":true,"loans":true,"membership":true,"renew":true,"history":false,"messages":false}""",
        )
        libraryCard("2027-06-30")
        backend.json("${TestBackend.API}/v1/me/messages", """{"items":[]}""")
        backend.loans(
            """{"loanId":"L1","inv":7,"title":"Под игото","author":"Иван Вазов","dateOut":"2026-11-23","dateDue":"2026-12-21","renewPending":false,"canRenew":true}""",
        )
        container = backend.container(app, clock)
        app.container = container
        runBlocking {
            container.memberCardRepository.logout()
            container.memberVerifierRepository.signOut()
        }
    }

    @After fun tearDown() = backend.shutdown()

    /** Читателската карта от сървъра: валидна до [validUntil], със [status]. */
    private fun libraryCard(validUntil: String, status: String = "active") {
        val membership = """{"memberNumber":"1024-5678","holderName":"Мария Петрова","validUntil":"$validUntil","status":"$status","barcode":"10245678"}"""
        backend.json("${TestBackend.API}/v1/me", """{"readerId":"R1","cardNumber":"1024-5678","fullName":"Мария Петрова","membership":$membership}""")
        backend.json("${TestBackend.API}/v1/me/membership", membership)
    }

    private fun signInReader() = runBlocking<Unit> {
        assertIs<Outcome.Success<Unit>>(container.authRepository.login("0042", "1234".toCharArray(), remember = false))
    }

    private fun signInMember(cached: Boolean = true) = runBlocking<Unit> {
        assertIs<Outcome.Success<Unit>>(container.memberCardRepository.login("7", FakeMemberBridge.PIN))
        if (cached) {
            container.memberCardRepository.card()
            container.memberCardRepository.dues()
        }
    }

    private fun launch(mode: ThemeMode = ThemeMode.LIGHT, palette: ThemePalette = ThemePalette.YAVORETS, fontScale: Float = 1f) {
        val style = ThemeStyle(palette)
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = fontScale)) {
                ChitalishteTheme(mode = mode, style = style) {
                    ChitalishteRoot(
                        container, AppSettings(onboardingDone = true, introShown = true, themeMode = mode, themeStyle = style),
                        MutableStateFlow(null), showIntro = false,
                    )
                }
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

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Превъртаната колона на „Моето“ (на таблет и страничната лента се превърта). */
    private fun content() = compose.onAllNodes(
        SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange) and hasAnyDescendant(hasText("Известия", substring = true)),
    ).onFirst()

    /** Превърта съдържанието на „Моето“ с [dp] (отрицателно — нагоре). */
    private fun scrollBy(dp: Float) {
        compose.waitForIdle()
        val density = compose.onRoot().fetchSemanticsNode().layoutInfo.density.density
        content().performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, dp * density) }
        compose.waitForIdle()
    }

    private fun scrolled() = content().fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].let { "${it.value()} от ${it.maxValue()}" }

    private fun miniCount() = compose.onAllNodes(hasTestTag(MINI_CARD_TAG)).fetchSemanticsNodes().size

    private fun click(text: String) =
        compose.onAllNodes(hasText(text, substring = true) and hasClickAction()).onFirst().performScrollTo().performClick()

    // ── Членът: без повторения ────────────────────────────────────────────

    @Test fun memberOnly() {
        signInMember()
        launch()
        waitFor("Докосни за QR кода")
        waitForDescription("Мария Петрова Иванова")
        waitFor("Вносът за 2026 — до 31 декември 2026 г.")
        assertEquals(1, count("Вносът за 2026"), "вносът — само веднъж")
        assertEquals(1, count("виж как да платиш"))
        // Повторенията ги няма: редовете „Членски внос“ и „Членска карта“ и големият бутон.
        assertEquals(0, compose.onAllNodes(hasText("Членски внос")).fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodes(hasText("Членска карта")).fetchSemanticsNodes().size)
        assertEquals(0, count("Покажи QR кода"))
        // Подсказката е под картата и достатъчно голяма за докосване.
        val hint = compose.onAllNodes(hasText("Докосни за QR кода") and hasClickAction()).onFirst().fetchSemanticsNode()
        assertTrue(hint.touchBoundsInRoot.height / hint.layoutInfo.density.density >= 47.5f, "${hint.touchBoundsInRoot}")
        shot("w38-hub-01-member-only")
        // И води при картата с QR кода.
        click("Докосни за QR кода")
        waitFor("Покажи QR кода")
    }

    /** Картата се докосва — води на същото място; изходът от членската карта е там. */
    @Test fun memberCardTapOpensTheCard() {
        signInMember()
        launch()
        waitForDescription("Мария Петрова Иванова")
        compose.onAllNodes(hasContentDescription("Мария Петрова Иванова", substring = true)).onFirst().performClick()
        waitFor("Покажи QR кода")
        compose.waitUntil(5_000) { compose.onAllNodes(hasText("Изход", substring = true) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun memberOverdueNightDark() {
        bridge.duesStatus = "overdue"
        signInMember()
        launch(ThemeMode.DARK, ThemePalette.NIGHT)
        waitFor("Неплатени минали години: 2024")
        shot("w38-hub-02-member-overdue-night-dark")
        click("Неплатени минали години: 2024")
        // Заглавията на разделите са с главни букви.
        waitFor("КАК ДА ПЛАТЯ")
    }

    /** Мостът не е отговорил — за вноса още не се знае нищо, но екранът му пак се отваря оттук. */
    @Test fun duesScreenIsReachableBeforeTheDuesAreKnown() {
        listOf("card", "dues").forEach { backend.routes["${FakeMemberBridge.MEMBERS}/v1/me/$it"] = { MockResponse().setResponseCode(503) } }
        signInMember(cached = false)
        launch()
        waitFor("Сума, срок и как да платиш")
        assertEquals(0, count("Вносът за"))
        shot("w38-hub-03-member-dues-unknown")
        click("Сума, срок и как да платиш")
        compose.waitUntil(10_000) { count("Сума, срок и как да платиш") == 0 && count("Членски внос") > 0 }
    }

    // ── Валидността на читателската карта ─────────────────────────────────

    @Test fun bothCardsLibraryFront() {
        signInReader()
        signInMember()
        launch()
        waitFor("Валидна до 30.06.2027")
        waitForDescription("Валидна до 30 юни 2027 г.")
        assertEquals(0, count("Активно"), "едно съобщение вместо две")
        shot("w38-hub-04-both-library-front")
        val centre = hasText("Читалище") and isSelectable()
        compose.onAllNodes(centre).onFirst().performClick()
        waitFor("Докосни за QR кода")
        compose.onAllNodes(centre).onFirst().assertIsSelected()
        assertEquals(0, count("Валидна до"))
        shot("w38-hub-05-both-member-front")
    }

    @Test fun expiresInNineDays() {
        libraryCard("2026-12-28")
        signInReader()
        launch()
        waitFor("Изтича след 9 дни")
        assertTrue(count("Валидна до 28.12.2026") > 0, "датата остава на екрана")
        shot("w38-hub-06-expires-in-9-days")
        click("Как се подновява")
        waitFor("Читателската карта се подновява в библиотеката")
        shot("w38-hub-07-how-to-renew")
        click("Попитай библиотеката")
        waitFor("Изпрати имейл")
    }

    private fun validity(until: String, text: String) {
        libraryCard(until)
        signInReader()
        launch()
        waitFor(text)
    }

    /** „утре“ и „днес“ — с думи, а не „след 1 ден“ и „след 0 дни“. */
    @Test fun expiresTomorrow() = validity("2026-12-20", "Изтича утре")

    @Test fun expiresToday() = validity("2026-12-19", "Изтича днес")

    /** 31 дни преди края — още спокойно зелено. */
    @Test fun calmUntilThirtyDays() {
        validity("2027-01-19", "Валидна до 19.01.2027")
        assertEquals(0, count("Изтича"))
    }

    /** Старите данни още казват „active“, но датата е минала — червено „Изтекла на …“, без „Активно“. */
    @Test fun expiredWinsOverStaleActive() {
        libraryCard("2026-12-18")
        signInReader()
        launch(ThemeMode.DARK)
        waitFor("Изтекла на 18.12.2026")
        assertEquals(0, count("Активно"))
        assertEquals(0, count("Валидна"))
        shot("w38-hub-08-expired-dark")
    }

    @Test fun suspendedWinsOverTheDate() {
        libraryCard("2027-06-30", status = "suspended")
        signInReader()
        launch()
        waitFor("Спряна от библиотеката")
        assertEquals(0, count("Валидна до"))
        assertEquals(0, count("Как се подновява"))
        shot("w38-hub-09-suspended")
    }

    // ── Малката карта под лентата ─────────────────────────────────────────

    private fun miniOnScreen(texts: List<String>) {
        compose.waitForIdle()
        assertEquals(1, miniCount(), "малката карта; превъртяно ${scrolled()}")
        val mini = compose.onNodeWithTag(MINI_CARD_TAG)
        mini.assertIsDisplayed()
        val shown = mini.fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }
        assertEquals(texts, shown, "само заглавие и име — без номер")
    }

    @Test fun miniLibraryCardAppearsAndOpensTheBarcode() {
        signInReader()
        launch()
        waitFor("Валидна до 30.06.2027")
        waitFor("Срокът наближава")
        assertEquals(0, miniCount(), "голямата карта е на екрана")
        scrollBy(420f)
        miniOnScreen(listOf("ЧИТАТЕЛСКА КАРТА", "Мария Петрова"))
        shot("w38-hub-10-mini-library")
        // Обратно нагоре — изчезва; с пръст надолу — пак я има.
        scrollBy(-420f)
        assertEquals(0, miniCount(), "превъртяно ${scrolled()}")
        content().performTouchInput { swipeUp(durationMillis = 400) }
        miniOnScreen(listOf("ЧИТАТЕЛСКА КАРТА", "Мария Петрова"))
        // Плъзгане по самата малка карта превърта съдържанието, без да отваря нищо.
        val before = scrolled()
        compose.onNodeWithTag(MINI_CARD_TAG).performTouchInput { swipeDown(startY = centerY, endY = centerY + 300f, durationMillis = 300) }
        compose.waitForIdle()
        assertNotEquals(before, scrolled())
        assertEquals(0, count("Покажи картата"))
        content().performTouchInput { swipeUp(durationMillis = 400) }
        miniOnScreen(listOf("ЧИТАТЕЛСКА КАРТА", "Мария Петрова"))
        compose.onNodeWithTag(MINI_CARD_TAG).performClick()
        waitFor("Покажи картата")
    }

    /** По-нисък екран — съдържанието на члена е кратко, а картата трябва да може да излезе от екрана. */
    @Config(qualifiers = "bg-w411dp-h500dp-xhdpi")
    @Test fun miniMemberCardOpensTheQrCode() {
        bridge.duesStatus = "overdue"
        signInMember()
        launch(ThemeMode.DARK, ThemePalette.NIGHT, fontScale = 1.3f)
        waitFor("Неплатени минали години: 2024")
        waitFor("Четеш и в библиотеката?")
        waitForDescription("Мария Петрова Иванова")
        scrollBy(2000f)
        miniOnScreen(listOf("ЧЛЕНСКА КАРТА", "Мария Петрова Иванова"))
        shot("w38-hub-11-mini-member-night-dark")
        compose.onNodeWithTag(MINI_CARD_TAG).performClick()
        waitFor("Покажи QR кода")
    }

    /** Гост: няма карта — няма и малка, колкото и да се превърта. */
    @Config(qualifiers = "bg-w411dp-h540dp-xhdpi")
    @Test fun guestHasNoMiniCard() {
        launch()
        waitFor("Чета в библиотеката")
        scrollBy(2000f)
        assertEquals(0, miniCount())
    }

    /** Кратко съдържание на висок екран: картата не може да излезе, малка няма. */
    @Config(qualifiers = "bg-w411dp-h1400dp-xhdpi")
    @Test fun shortContentHasNoMiniCard() {
        signInMember()
        launch()
        waitFor("Докосни за QR кода")
        scrollBy(2000f)
        assertEquals(0, miniCount())
    }

    // ── Шрифт 2.0 и таблет ────────────────────────────────────────────────

    @Test fun largeFontBothCards() {
        libraryCard("2026-12-28")
        signInReader()
        signInMember()
        launch(fontScale = 2f)
        waitFor("Изтича след 9 дни")
        shot("w38-hub-12-font2-both")
        scrollBy(700f)
        miniOnScreen(listOf("ЧИТАТЕЛСКА КАРТА", "Мария Петрова"))
        shot("w38-hub-13-font2-mini")
    }

    @Test fun largeFontMemberOnly() {
        signInMember()
        launch(fontScale = 2f)
        waitFor("Докосни за QR кода")
        waitForDescription("Мария Петрова Иванова")
        shot("w38-hub-14-font2-member")
    }

    @Config(qualifiers = "bg-w800dp-h1280dp-xhdpi")
    @Test fun tablet() {
        libraryCard("2026-12-28")
        signInReader()
        signInMember()
        launch()
        waitFor("Изтича след 9 дни")
        waitFor("Срокът наближава")
        shot("w38-hub-15-tablet")
    }

    @Config(qualifiers = "bg-w1280dp-h720dp-land-hdpi")
    @Test fun tabletLandscapeMini() {
        signInReader()
        launch(ThemeMode.DARK)
        waitFor("Валидна до 30.06.2027")
        waitFor("Срокът наближава")
        scrollBy(420f)
        miniOnScreen(listOf("ЧИТАТЕЛСКА КАРТА", "Мария Петрова"))
        shot("w38-hub-16-tablet-landscape-mini-dark")
    }
}
