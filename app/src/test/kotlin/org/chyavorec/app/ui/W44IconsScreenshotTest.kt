package org.chyavorec.app.ui

import android.appwidget.AppWidgetManager
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.AnimatedBod
import org.chyavorec.app.ui.components.BodMotionState
import org.chyavorec.app.ui.components.ErrorView
import org.chyavorec.app.ui.components.FolkIconPlate
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.HolidayGreeting
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.OfflineBar
import org.chyavorec.app.ui.components.SyncBanner
import org.chyavorec.app.ui.screens.home.HomeSearchBar
import org.chyavorec.app.ui.screens.more.MoreScreen
import org.chyavorec.app.ui.screens.my.LoansScreen
import org.chyavorec.app.ui.screens.my.RenewAllSection
import org.chyavorec.app.ui.screens.my.TodayCard
import org.chyavorec.app.ui.screens.settings.SettingsScreen
import org.chyavorec.app.ui.screens.site.ContactsScreen
import org.chyavorec.app.ui.screens.site.DocumentsViewModel
import org.chyavorec.app.ui.screens.site.PdfAppButton
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.AppError
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.RenewAllLoans
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.ReaderToday
import org.chyavorec.domain.motion.BodMotions.Kind
import org.chyavorec.domain.occasion.HolidayCalendar
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Вълна 44 „icons“, снимки `w44-icons-*.png`: десетте нови икони „Бод“ (листът и местата им в екраните) и
 * трите малки движения — лупата към „Назад“, стрелката към отметка, стрелката в календара.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W44IconsScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val backend = TestBackend()
    private val api = TestBackend.API
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private lateinit var c: AppContainer

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader(messages = false)
        fun loan(id: String, title: String, due: String) =
            """{"loanId":"$id","title":"$title","author":"Иван Вазов","dateOut":"2026-12-01","dateDue":"$due","canRenew":true}"""
        backend.loans(loan("L1", "Под игото", "2026-12-29"), loan("L2", "Чичовци", "2027-01-05"))
        backend.routes["$api/v1/me/loans/L1/renew"] = {
            MockResponse().setResponseCode(202)
                .setBody("""{"loanId":"L1","title":"Под игото","author":"Иван Вазов","dateOut":"2026-12-01","dateDue":"2026-12-29","canRenew":true,"renewPending":true}""")
        }
        c = backend.container(app, FixedClock(Instant.parse("2026-12-21T10:00:00Z")))
        app.container = c
    }

    @After fun tearDown() = backend.shutdown()

    private fun show(
        dark: Boolean = false, palette: ThemePalette = ThemePalette.YAVORETS, fontScale: Float = 1f, reduced: Boolean = true, content: @Composable () -> Unit,
    ) = compose.setContent {
        val d = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(d.density, fontScale), LocalReducedMotion provides reduced, LocalAppContainer provides c,
        ) {
            ChitalishteTheme(mode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT, style = ThemeStyle(palette)) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { Column { content() } }
            }
        }
    }

    private fun shot(name: String) {
        val bmp = compose.captureScreen()
        File(outDir, "w44-icons-$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun count(text: String) = compose.onAllNodes(hasText(text, substring = true), useUnmergedTree = true).fetchSemanticsNodes().size
    private fun waitFor(text: String) = compose.waitUntil(15_000) { count(text) > 0 }

    // ——— Листът ———

    private val icons = listOf(
        Triple("Книга на деня", FolkIcons.BookOfDay, FolkMotif.RHOMBUS), Triple("Моята читателска година", FolkIcons.ReadingYear, FolkMotif.RHOMBUS),
        Triple("Дари спомен", FolkIcons.DonateMemory, FolkMotif.ROSETTE), Triple("Именни дни", FolkIcons.NameDay, FolkMotif.ROSETTE),
        Triple("Празнични картички", FolkIcons.GreetingCard, FolkMotif.ROSETTE), Triple("Удължаване на срок", FolkIcons.Renew, FolkMotif.RHOMBUS),
        Triple("Работно време", FolkIcons.OpeningHours, FolkMotif.ROSETTE), Triple("Търсене", FolkIcons.Search, FolkMotif.RHOMBUS),
        Triple("Настройки", FolkIcons.Settings, FolkMotif.ROSETTE), Triple("Офлайн режим", FolkIcons.Offline, FolkMotif.ROSETTE),
    )

    @Composable
    private fun Sheet() = Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        icons.forEach { (name, icon, motif) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                val ink = MaterialTheme.colorScheme.onBackground
                Icon(icon, null, Modifier.size(20.dp), tint = ink)
                Icon(icon, null, Modifier.size(24.dp), tint = ink)
                FolkIconPlate(icon, motif, size = 52.dp)
                Icon(icon, null, Modifier.size(68.dp), tint = ink)
                Text(name, style = MaterialTheme.typography.bodyMedium, color = ink)
            }
        }
    }

    @Test fun sheetLight() {
        show { Sheet() }
        shot("01-sheet-light")
    }

    @Test fun sheetNight() {
        show(dark = true, palette = ThemePalette.NIGHT) { Sheet() }
        shot("02-sheet-night")
    }

    // ——— Кадрите на движенията ———

    @Composable
    private fun Frames() = Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Kind.entries.forEach { kind ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0..8) AnimatedBod(BodMotionState(kind, i / 8f), null, Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onBackground)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                for (i in 0..8) AnimatedBod(BodMotionState(kind, i / 8f), null, tint = MaterialTheme.colorScheme.onBackground)
            }
        }
    }

    @Test @Config(qualifiers = "bg-w411dp-h320dp-xxhdpi") fun framesLight() {
        show { Frames() }
        shot("03-motion-frames-light")
    }

    @Test @Config(qualifiers = "bg-w411dp-h320dp-xxhdpi") fun framesNight() {
        show(dark = true, palette = ThemePalette.NIGHT) { Frames() }
        shot("04-motion-frames-night")
    }

    // ——— „Още“ и „Настройки“ ———

    private fun more(name: String, dark: Boolean = false, palette: ThemePalette = ThemePalette.YAVORETS, fontScale: Float = 1f) {
        show(dark, palette, fontScale) { MoreScreen(navigate = {}) }
        waitFor("Дари спомен")
        compose.waitForIdle()
        shot(name)
    }

    @Test @Config(qualifiers = "bg-w411dp-h1250dp-xhdpi") fun moreLight() = more("05-more-light")
    @Test @Config(qualifiers = "bg-w411dp-h1250dp-xhdpi") fun moreNight() = more("06-more-night", dark = true, palette = ThemePalette.NIGHT)
    @Test @Config(qualifiers = "bg-w360dp-h2400dp-xhdpi") fun moreFont2() = more("07-more-font2", fontScale = 2f)
    @Test @Config(qualifiers = "bg-w840dp-h1100dp-xhdpi") fun moreTablet() = more("08-more-tablet")

    private fun settings(name: String, dark: Boolean = false, fontScale: Float = 1f) {
        shadowOf(AppWidgetManager.getInstance(app)).setRequestPinAppWidgetSupported(true)
        show(dark, fontScale = fontScale) { SettingsScreen(onBack = {}, navigate = {}) }
        waitFor("Добави „Книга на деня“")
        compose.waitForIdle()
        shot(name)
    }

    @Test @Config(qualifiers = "bg-w411dp-h2300dp-xhdpi") fun settingsLight() = settings("09-settings-light")
    @Test @Config(qualifiers = "bg-w411dp-h2300dp-xhdpi") fun settingsDark() = settings("10-settings-dark", dark = true)

    // ——— Търсенето на „Начало“ ———

    private fun search(dark: Boolean = false, fontScale: Float = 1f) =
        show(dark, fontScale = fontScale, reduced = false) { HomeSearchBar(navigate = {}, openExternal = {}, openLink = {}, modifier = Modifier.padding(16.dp)) }

    /** Лупата → по средата → стрелката „Назад“ → по средата на прибирането → пак лупата. */
    @Test fun searchOpensAndCloses() {
        search()
        compose.waitForIdle()
        shot("11-search-closed")
        compose.mainClock.autoAdvance = false
        compose.onAllNodes(hasSetTextAction()).onFirst().performClick()
        repeat(9) { compose.mainClock.advanceTimeByFrame() }
        shot("12-search-opening")
        compose.mainClock.autoAdvance = true
        compose.waitUntil(10_000) { compose.onAllNodes(hasContentDescription("Назад")).fetchSemanticsNodes().isNotEmpty() }
        compose.mainClock.advanceTimeBy(1_500)
        shot("13-search-open")
        compose.mainClock.autoAdvance = false
        compose.onAllNodes(hasContentDescription("Назад")).onLast().performClick()
        repeat(10) { compose.mainClock.advanceTimeByFrame() }
        shot("14-search-closing")
        compose.mainClock.autoAdvance = true
        compose.waitUntil(10_000) { compose.onAllNodes(hasContentDescription("Назад")).fetchSemanticsNodes().isEmpty() }
        compose.mainClock.advanceTimeBy(1_000)
        shot("15-search-closed-again")
    }

    @Test fun searchOpenDarkFont2() {
        search(dark = true, fontScale = 2f)
        compose.onAllNodes(hasSetTextAction()).onFirst().performClick()
        compose.waitUntil(10_000) { compose.onAllNodes(hasContentDescription("Назад")).fetchSemanticsNodes().isNotEmpty() }
        compose.mainClock.advanceTimeBy(1_500)
        shot("16-search-open-dark-font2")
    }

    // ——— Удължаването ———

    private fun signIn() = runBlocking<Unit> { assertIs<Outcome.Success<Unit>>(c.authRepository.login("0042", "1234".toCharArray(), remember = false)) }

    private fun loans(dark: Boolean = false, fontScale: Float = 1f, reduced: Boolean = true) {
        signIn()
        show(dark, fontScale = fontScale, reduced = reduced) { LoansScreen(onBack = {}, onLogin = {}) }
        waitFor("Удължи срока")
        compose.waitForIdle()
    }

    /** Приета заявка: рамчицата „заявено“ идва със стрелката в движение, снекбарът — само с текста. */
    @Test fun renewRequestMovesTheArrowOnce() {
        loans(reduced = false)
        shot("17-loans-light")
        compose.mainClock.autoAdvance = false
        compose.onAllNodes(hasText("Удължи срока")).onFirst().performClick()
        val until = System.currentTimeMillis() + 15_000
        // Рамчицата идва от общия списък, а стрелката и съобщението — с отговора малко след нея (друга нишка).
        while (count("Заявено удължаване") == 0 || count("Заявката е изпратена") == 0) {
            assertTrue(System.currentTimeMillis() < until, "заявката не се показа")
            compose.mainClock.advanceTimeByFrame()
            Thread.sleep(5)
        }
        repeat(6) { compose.mainClock.advanceTimeByFrame() }
        shot("18-loans-requested-moving")
        compose.mainClock.advanceTimeBy(600)
        shot("19-loans-requested")
        assertTrue(count("Заявката е изпратена") > 0)
        compose.mainClock.autoAdvance = true
    }

    @Test fun loansDarkFont2() {
        loans(dark = true, fontScale = 2f)
        shot("20-loans-dark-font2")
    }

    /** „Днес“ с току-що заявено удължаване и обобщенията на „Удължи всички“. */
    @Composable
    private fun Requested() = Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val today = LocalDate.of(2026, 12, 21)
        val loan = Loan("1", 101, "Под игото", "Иван Вазов", borrowedOn = "2026-12-01", dueOn = "2026-12-23", canRenew = true, renewPending = true)
        TodayCard(ReaderToday.of(listOf(loan), today)!!, renewTarget = null, renewing = false, onRenew = {}, onOpenLoans = {}, closedNote = null)
        fun state(vararg r: RenewAllLoans.Result) =
            RenewAllLoans.State(r.mapIndexed { i, x -> RenewAllLoans.Item("$i", "Под игото", x) }, finished = true)
        val refused = RenewAllLoans.Result.Refused(AppError.Conflict(AppError.Conflict.NOT_ALLOWED))
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            RenewAllSection(null, 2, 2, onStart = {}, onSeen = {})
            RenewAllSection(state(RenewAllLoans.Result.Requested, RenewAllLoans.Result.Requested), 0, 2, onStart = {}, onSeen = {})
            RenewAllSection(state(RenewAllLoans.Result.Requested, refused), 0, 2, onStart = {}, onSeen = {})
            RenewAllSection(state(refused), 0, 1, onStart = {}, onSeen = {})
        }
    }

    @Test @Config(qualifiers = "bg-w411dp-h1100dp-xhdpi") fun requestedLight() {
        show { Requested() }
        shot("21-renew-requested-light")
    }

    @Test @Config(qualifiers = "bg-w360dp-h2000dp-xhdpi") fun requestedNightFont2() {
        show(dark = true, palette = ThemePalette.NIGHT, fontScale = 2f) { Requested() }
        shot("22-renew-requested-night-font2")
    }

    // ——— Изтеглянето ———

    /** Бутонът на документа: стрелка → напредък → отметка; името му не се променя, състоянието казва „Изтеглен“. */
    @Test @Config(qualifiers = "bg-w411dp-h200dp-xxhdpi") fun downloadTurnsIntoACheckMark() {
        var download by mutableStateOf<DocumentsViewModel.PdfDownload?>(null)
        var done by mutableStateOf(false)
        show(reduced = false) {
            Row(Modifier.fillMaxWidth().padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Устав на читалището", color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.width(24.dp))
                PdfAppButton("Устав", download, done, onOpen = {}, onCancel = {})
            }
        }
        val name = hasContentDescription("Отвори с приложение за PDF: Устав")
        compose.onAllNodes(name).onFirst().assertIsDisplayed()
        shot("23-download-idle")
        download = DocumentsViewModel.PdfDownload("u", 0.6f)
        compose.waitForIdle()
        shot("24-download-progress")
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { done = true; download = null; Snapshot.sendApplyNotifications() }
        repeat(14) { compose.mainClock.advanceTimeByFrame() }
        shot("25-download-turning")
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        shot("26-download-done")
        compose.onAllNodes(name).onFirst().assert(hasStateDescription("Изтеглен"))
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription))
    }

    // ——— Без връзка, работно време, имен ден ———

    @Composable
    private fun Offline() = Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OfflineBar(insetNavigation = false)
        SyncBanner(fromCache = true, syncedAt = Instant.parse("2026-12-21T07:00:00Z"), refreshError = AppError.Network)
        InlineNotice(
            FolkIcons.Offline, "Каталогът не се зареди — няма връзка. Ще опитаме отново, щом се свържеш.", Modifier.padding(horizontal = 16.dp),
            actionLabel = "Опитай отново", onAction = {},
        )
        ErrorView(AppError.Network, onRetry = {})
    }

    @Test fun offlineLight() {
        show { Offline() }
        shot("27-offline-light")
    }

    @Test fun offlineDark() {
        show(dark = true) { Offline() }
        shot("28-offline-dark")
    }

    @Test @Config(qualifiers = "bg-w360dp-h1500dp-xhdpi") fun offlineFont2() {
        show(fontScale = 2f) { Offline() }
        shot("29-offline-font2")
    }

    @Test @Config(qualifiers = "bg-w411dp-h1500dp-xhdpi") fun contactsHours() {
        show { ContactsScreen(onBack = {}) }
        waitFor("Работно време")
        compose.waitForIdle()
        shot("30-contacts-light")
    }

    /** Стефановден (само имен ден) — цветето; Никулден (празник) — календарът. */
    @Test fun nameDayGreeting() {
        show {
            for (day in listOf(LocalDate.of(2026, 12, 27), LocalDate.of(2026, 12, 6))) {
                HolidayGreeting(HolidayCalendar.decorFor(day), navigate = {}, dismissed = "", today = day)
            }
        }
        shot("31-name-day")
    }
}
