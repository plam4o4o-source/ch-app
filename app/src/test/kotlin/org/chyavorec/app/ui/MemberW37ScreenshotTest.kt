package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.TestBackend
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.member.DuesStampsGrid
import org.chyavorec.app.ui.screens.member.DuesSummaryCard
import org.chyavorec.app.ui.screens.member.InviteFriendCard
import org.chyavorec.app.ui.screens.member.MemberCardFace
import org.chyavorec.app.ui.screens.member.MemberCardFlip
import org.chyavorec.app.ui.screens.member.MemberPhase
import org.chyavorec.app.ui.screens.member.MemberUi
import org.chyavorec.app.ui.screens.member.MembersCorner
import org.chyavorec.app.ui.screens.member.MembersCornerUi
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.FixedClock
import org.chyavorec.data.members.DuesPayment
import org.chyavorec.data.members.DuesYear
import org.chyavorec.data.members.MemberCard
import org.chyavorec.data.members.MemberDues
import org.chyavorec.data.members.MemberQr
import org.chyavorec.data.members.OfflinePass
import org.chyavorec.domain.model.AppMessage
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.MessageAudience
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
import kotlin.test.assertTrue

/**
 * Вълна 37 „member“, снимки `w37-member-*.png`: новото лице на членската карта (светла и „Нощ“
 * тъмна, тясна и с шрифт 2.0), обръщането към QR кода (с движение и при намалено движение — с
 * офлайн пропуска), печатите на вноса (платен, текущ, просрочен), „За членове“ и „Покани приятел“.
 * Само фалшиви данни — без мрежа и без истинския мост.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h1400dp-xhdpi")
class MemberW37ScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val backend = TestBackend()
    private val clock = FixedClock(Instant.parse("2026-12-18T10:00:00Z"))
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private lateinit var container: AppContainer

    private val card = MemberCard(
        organization = "НЧ „Васил Левски – 1922“", memberNumber = "7", fullName = "Мария Петрова Иванова",
        kind = "regular", kindText = "Действителен член", since = "2019-02-01", status = "active", statusText = "Активно членство",
        duesYear = 2026, duesStatus = "unpaid",
    )
    private val now = clock.now().toEpochMilli()
    private val liveUi = MemberUi(
        phase = MemberPhase.SIGNED_IN, card = card, qr = MemberQr(FakeMemberBridge.LIVE_QR, "2026-12-18T10:05:00Z"),
        qrReceivedAtMillis = now, qrLifetimeMillis = 300_000,
    )
    private val passUi = MemberUi(
        phase = MemberPhase.SIGNED_IN, card = card,
        pass = OfflinePass(FakeMemberBridge.PASS_QR, expiresAtMillis = now + 14L * 86_400_000, savedAtMillis = now - 3_600_000),
    )
    private val dues = MemberDues(
        year = 2026, amount = 10.0, deadline = "2026-12-31", status = "overdue", overdueYears = listOf(2023),
        years = listOf(
            DuesYear(2026, "unpaid", 10.0), DuesYear(2025, "paid", 10.0, "2025-02-14"),
            DuesYear(2024, "paid", 8.0, "2024-05-20"), DuesYear(2023, "overdue", 8.0),
        ),
        payment = DuesPayment("BG80BNBG96611020345678", "НЧ „Васил Левски – 1922“", "Банка ДСК", "Членски внос 2026 – № 7"),
    )

    @Before fun setUp() {
        backend.start()
        container = backend.container(app, clock)
    }

    @After fun tearDown() {
        runCatching { backend.shutdown() }
    }

    private fun show(mode: ThemeMode = ThemeMode.LIGHT, palette: ThemePalette = ThemePalette.YAVORETS, reduced: Boolean? = null, content: @Composable () -> Unit) {
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container, LocalReducedMotion provides reduced) {
                ChitalishteTheme(mode = mode, style = ThemeStyle(palette)) {
                    Column(
                        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) { content() }
                }
            }
        }
    }

    private fun waitFor(text: String) =
        compose.waitUntil(10_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun waitForDescription(text: String) =
        compose.waitUntil(10_000) { compose.onAllNodes(hasContentDescription(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun count(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().size

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    // ── Лицето на картата ─────────────────────────────────────────────────

    @Composable
    private fun Faces() {
        MemberCardFace(card)
        // Тясно (като във „портфейла“ на „Моето“) и с шрифт 2.0 — расте, не реже.
        MemberCardFace(card, Modifier.width(220.dp))
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
            MemberCardFace(card.copy(since = ""))
        }
    }

    private fun checkFace() {
        waitForDescription("Мария Петрова Иванова")
        // „Член от“ с годините по часовника на приложението; без дата — без реда.
        assertEquals(2, compose.onAllNodes(hasContentDescription("Член от 2019 г. · 7 години", substring = true)).fetchSemanticsNodes().size)
        assertEquals(3, compose.onAllNodes(hasContentDescription("Член № 7", substring = true)).fetchSemanticsNodes().size)
        assertEquals(3, compose.onAllNodes(hasContentDescription("Действителен член. ", substring = true)).fetchSemanticsNodes().size)
        assertEquals(3, compose.onAllNodes(hasContentDescription("Активно членство", substring = true)).fetchSemanticsNodes().size)
    }

    @Test fun faceLight() {
        show { Faces() }
        checkFace()
        shot("w37-member-01-face-light")
    }

    @Test fun faceNightDark() {
        show(ThemeMode.DARK, ThemePalette.NIGHT) { Faces() }
        checkFace()
        shot("w37-member-02-face-night-dark")
    }

    @Test fun faceDark() {
        show(ThemeMode.DARK) { MemberCardFace(card) }
        waitForDescription("Мария Петрова Иванова")
        shot("w37-member-03-face-dark")
    }

    // ── Обръщането към QR кода ────────────────────────────────────────────

    @Test fun flipsToTheQrAndBack() {
        var fullscreen = 0
        show {
            var back by remember { mutableStateOf(false) }
            MemberCardFlip(card, liveUi, qrShown = true, passShown = false, showBack = back, onToggle = { back = !back }, onFullscreen = { fullscreen++ })
        }
        waitForDescription("Мария Петрова Иванова")
        assertEquals(0, compose.onAllNodes(hasContentDescription("QR код на членската карта № 7", substring = true)).fetchSemanticsNodes().size)
        // Като TalkBack/докосване по картата (в средата на гърба е QR кодът — той отваря цял екран).
        compose.onAllNodes(hasContentDescription("Мария Петрова Иванова", substring = true) and hasClickAction()).onFirst()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitForDescription("QR код на членската карта № 7")
        waitFor("Кодът се подновява сам")
        shot("w37-member-04-qr-side-light")
        compose.onAllNodes(hasText("Покажи на цял екран") and hasClickAction()).onFirst().performClick()
        assertEquals(1, fullscreen)
        // Обратно към лицето — докосване на картата.
        compose.onAllNodes(hasText("QR КОД ЗА ПРОВЕРКА", substring = true) and hasClickAction()).onFirst()
            .performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        waitForDescription("Мария Петрова Иванова")
        assertEquals(0, count("Кодът се подновява сам"))
    }

    /** Намалено движение: без 3D завъртане — преливане; офлайн пропускът с „данни към …“. */
    @Test fun reducedMotionCrossfadesToThePass() {
        show(ThemeMode.DARK, ThemePalette.NIGHT, reduced = true) {
            var back by remember { mutableStateOf(false) }
            MemberCardFlip(card, passUi, qrShown = false, passShown = true, showBack = back, onToggle = { back = !back }, onFullscreen = {})
        }
        // Като TalkBack/докосване по картата (в средата на гърба е QR кодът — той отваря цял екран).
        compose.onAllNodes(hasContentDescription("Мария Петрова Иванова", substring = true) and hasClickAction()).onFirst()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitFor("Офлайн пропуск, данни към")
        waitForDescription("QR код на членската карта № 7")
        shot("w37-member-05-pass-side-night-dark")
    }

    // ── Печатите на вноса ─────────────────────────────────────────────────

    private fun stamps(mode: ThemeMode, palette: ThemePalette, name: String) {
        var pay = 0
        show(mode, palette) {
            DuesStampsGrid(dues, onPay = { pay++ })
            DuesSummaryCard(card, dues, onOpen = {})
        }
        waitForDescription("2025: платено на 14 февруари 2025")
        waitForDescription("2024: платено на 20 май 2024")
        waitForDescription("2026: още не е платено, срокът е до 31 декември 2026")
        waitForDescription("2023: неплатено, срокът е минал")
        waitFor("до 31 декември")
        shot(name)
        // Платен печат — датата на плащане отдолу; текущият неплатен — към данните за плащане.
        compose.onAllNodes(hasContentDescription("2025: платено на", substring = true) and hasClickAction()).onFirst().performClick()
        waitFor("2025: платено на 14 февруари 2025")
        compose.onAllNodes(hasContentDescription("2026: още не е платено", substring = true) and hasClickAction()).onFirst().performClick()
        assertEquals(1, pay)
    }

    @Test fun stampsLight() = stamps(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w37-member-06-stamps-light")

    @Test fun stampsNightDark() = stamps(ThemeMode.DARK, ThemePalette.NIGHT, "w37-member-07-stamps-night-dark")

    @Test fun stampsAllPaidPressTheNewest() {
        val paid = dues.copy(status = "paid", overdueYears = emptyList(), years = listOf(DuesYear(2026, "paid", 10.0, "2026-03-02"), DuesYear(2025, "paid", 10.0, "2025-02-14")))
        show { DuesStampsGrid(paid, onPay = {}) }
        waitForDescription("2026: платено на 2 март 2026")
        shot("w37-member-08-stamps-paid-light")
    }

    // ── „За членове“ и „Покани приятел“ ───────────────────────────────────

    private val corner = MembersCornerUi(
        messages = listOf(
            AppMessage("m1", "Общо събрание на членовете", "В събота от 11 ч.", audience = MessageAudience.MEMBERS, createdAt = "2026-12-10T08:00:00Z"),
            AppMessage("m2", "Нов каталог на библиотеката", "…", audience = MessageAudience.MEMBERS, createdAt = "2026-11-20T08:00:00Z"),
        ),
        events = listOf(
            Event("e1", "Коледен концерт", "2026-12-20", time = "18:00", place = "Салона на читалището", sourceUrl = "https://example.org/e1"),
            Event("e2", "Сурвакари", "2027-01-01", sourceUrl = "https://example.org/e2"),
            Event("e3", "Йордановден", "2027-01-06", time = "10:30", sourceUrl = "https://example.org/e3"),
        ),
    )

    private fun cornerAndInvite(mode: ThemeMode, palette: ThemePalette, name: String) {
        val routes = mutableListOf<String>()
        var invites = 0
        show(mode, palette) {
            MembersCorner(corner, onNavigate = { routes += it })
            InviteFriendCard(onInvite = { invites++ }, onFillHere = { routes += Routes.JOIN })
            // Без съобщения и събития — нищо (и без заглавието).
            MembersCorner(MembersCornerUi(), onNavigate = {})
        }
        waitFor("Общо събрание на членовете")
        assertEquals(1, count("ЗА ЧЛЕНОВЕ"))
        waitFor("Коледен концерт")
        waitFor("Йордановден")
        shot(name)
        compose.onAllNodes(hasText("Общо събрание на членовете", substring = true) and hasClickAction()).onFirst().performClick()
        compose.onAllNodes(hasText("Коледен концерт", substring = true) and hasClickAction()).onFirst().performScrollTo().performClick()
        compose.onAllNodes(hasText("Всички съобщения") and hasClickAction()).onFirst().performScrollTo().performClick()
        compose.onAllNodes(hasText("Покани приятел") and hasClickAction()).onFirst().performScrollTo().performClick()
        compose.onAllNodes(hasText("Попълни заявление тук") and hasClickAction()).onFirst().performScrollTo().performClick()
        assertEquals(listOf(Routes.message("m1"), Routes.event("e1"), Routes.MESSAGES, Routes.JOIN), routes)
        assertEquals(1, invites)
    }

    @Test fun cornerAndInviteLight() = cornerAndInvite(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w37-member-09-corner-invite-light")

    @Test fun cornerAndInviteNightDark() = cornerAndInvite(ThemeMode.DARK, ThemePalette.NIGHT, "w37-member-10-corner-invite-night-dark")

    @Test fun cornerOnlyEvents() {
        show { MembersCorner(corner.copy(messages = emptyList()), onNavigate = {}) }
        waitFor("Предстоящи събития")
        assertEquals(0, count("Съобщения за членове"))
        assertTrue(count("Сурвакари") > 0)
    }
}
