package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.screens.my.LoansScreen
import org.chyavorec.app.ui.screens.my.RenewAllSection
import org.chyavorec.app.ui.screens.settings.NotificationSettingsScreen
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.AppError
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.RenewAllLoans
import org.chyavorec.data.repository.RenewAllLoans.Item
import org.chyavorec.data.repository.RenewAllLoans.Result
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertIs

/**
 * Вълна 42 „loans“, снимки `w42-loans-*.png`: „Моите книги“ с „Удължи всички“ (бутон, потвърждение, ход,
 * обобщение) и „Добави срока в календара“; „Читателска карта“ в Настройки › Известия. Истинският екран с
 * моста на [TestBackend] — и проверка на самия път, не само на вида.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W42LoansScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val backend = TestBackend()
    private val api = TestBackend.API
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private lateinit var c: AppContainer

    private val titles = mapOf("L1" to "Под игото", "L2" to "Тютюн", "L3" to "Железният светилник", "L4" to "Бай Ганьо")

    @Before fun setUp() = runBlocking<Unit> {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader(messages = false)
        fun loan(id: String, author: String, due: String, canRenew: Boolean = true) =
            """{"loanId":"$id","title":"${titles[id]}","author":"$author","dateOut":"2026-12-01","dateDue":"$due","canRenew":$canRenew}"""
        backend.loans(
            loan("L1", "Иван Вазов", "2026-12-29"), loan("L2", "Димитър Димов", "2027-01-05"),
            loan("L3", "Димитър Талев", "2027-01-08"), loan("L4", "Алеко Константинов", "2027-01-12", canRenew = false),
        )
        for (id in titles.keys) backend.routes["$api/v1/me/loans/$id/renew"] = { accepted(id) }
        c = backend.container(app, FixedClock(Instant.parse("2026-12-21T10:00:00Z")))
        app.container = c
        assertIs<Outcome.Success<Unit>>(c.authRepository.login("0042", "1234".toCharArray(), remember = false))
    }

    @After fun tearDown() = backend.shutdown()

    private fun accepted(id: String) = MockResponse().setResponseCode(202)
        .setBody("""{"loanId":"$id","title":"${titles[id]}","author":"","dateOut":"2026-12-01","dateDue":"2027-01-05","canRenew":true,"renewPending":true}""")

    @Composable
    private fun Themed(dark: Boolean, palette: ThemePalette, fontScale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(d.density, fontScale), LocalReducedMotion provides true, LocalAppContainer provides c,
        ) {
            ChitalishteTheme(mode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT, style = ThemeStyle(palette)) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
            }
        }
    }

    private fun shot(name: String) {
        val bmp = compose.captureScreen()
        File(outDir, "w42-loans-$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }

    private fun loans(dark: Boolean = false, palette: ThemePalette = ThemePalette.YAVORETS, fontScale: Float = 1f) {
        compose.setContent { Themed(dark, palette, fontScale) { LoansScreen(onBack = {}, onLogin = {}) } }
        waitFor("Удължи всички")
        compose.waitForIdle()
    }

    /** Целият път: бутон → потвърждение с броя → ход → отказана книга с причината → „Добре“. */
    @Test fun renewAllFromTheButtonToTheSummary() {
        val gate = CountDownLatch(1)
        backend.routes["$api/v1/me/loans/L2/renew"] = {
            gate.await(20, TimeUnit.SECONDS)
            MockResponse().setResponseCode(409).setBody("""{"error":"not_allowed"}""")
        }
        loans()
        compose.onNodeWithText("Удължи всички").assertIsDisplayed()
        shot("01-list-light")

        compose.onNodeWithText("Удължи всички").performClick()
        compose.onNodeWithText("Удължаване на 3 книги").assertIsDisplayed()
        compose.onNodeWithText("Останалите ти книги не могат да се удължат сега.").assertIsDisplayed()
        shot("02-confirm-light")
        assertEquals(0, backend.requests.count { it.path.orEmpty().endsWith("/renew") })

        compose.onNodeWithText("Удължи").performClick()
        waitFor("Изпращаме заявки за удължаване: 2 от 3")
        // L2 тече, L3 чака — бутоните им не пращат втора заявка.
        compose.onAllNodesWithText("Удължи срока").onFirst().assertIsNotEnabled()
        shot("03-progress-light")

        gate.countDown()
        waitFor("Не всички заявки са приети")
        compose.onNodeWithText("Заявено е удължаване на 2 книги.", substring = true).assertIsDisplayed()
        compose.onNodeWithText("„Тютюн“: Тази книга не може да се удължи онлайн.", substring = true).assertIsDisplayed()
        shot("04-summary-light")
        assertEquals(listOf("L1", "L2", "L3"), backend.requests.map { it.path.orEmpty() }.filter { it.endsWith("/renew") }.map { it.split('/').let { p -> p[p.size - 2] } })

        compose.onNodeWithText("Добре").performClick()
        compose.waitForIdle()
        assertEquals(0, compose.onAllNodesWithText("Не всички заявки са приети", substring = true).fetchSemanticsNodes().size)
        // Остава само една, която може да се удължи — без „Удължи всички“.
        assertEquals(0, compose.onAllNodesWithText("Удължи всички").fetchSemanticsNodes().size)
    }

    @Test fun listNight() {
        loans(dark = true, palette = ThemePalette.NIGHT)
        shot("05-list-night")
    }

    @Test fun listLargeFont() {
        loans(fontScale = 2f)
        shot("06-list-font2")
        compose.onNodeWithText("Удължи всички").performClick()
        shot("07-confirm-font2")
        compose.onNodeWithText("Отказ").performClick()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasContentDescription("Добави срока в календара"))
        shot("08-calendar-font2")
    }

    @Config(qualifiers = "bg-w840dp-h1100dp-xhdpi")
    @Test fun listTablet() {
        loans()
        shot("09-list-tablet")
    }

    private val refused = AppError.Conflict(AppError.Conflict.NOT_ALLOWED)

    /** Обобщенията едно под друго: всички приети; прекъсната връзка; твърде много заявки. */
    @Composable
    private fun Summaries() = Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
        fun state(stop: AppError?, vararg r: Result) =
            RenewAllLoans.State(r.mapIndexed { i, x -> Item("$i", titles.values.elementAt(i), x) }, finished = true, stoppedBy = stop)
        for (s in listOf(
            state(null, Result.Requested, Result.Requested, Result.Renewed("2027-01-20")),
            state(AppError.Network, Result.Requested, Result.NoAnswer, Result.NotSent, Result.NotSent),
            state(AppError.RateLimited(120), Result.NotSent, Result.NotSent),
            state(null, Result.Refused(refused), Result.Refused(AppError.Server(500))),
        )) RenewAllSection(s, 0, 4, onStart = {}, onSeen = {})
    }

    @Test fun summariesLight() {
        compose.setContent { Themed(false, ThemePalette.YAVORETS, 1f) { Summaries() } }
        shot("10-summaries-light")
    }

    @Test fun summariesNight() {
        compose.setContent { Themed(true, ThemePalette.NIGHT, 1f) { Summaries() } }
        shot("11-summaries-night")
    }

    @Test fun summariesLargeFont() {
        compose.setContent { Themed(false, ThemePalette.SHEVITSA, 2f) { Summaries() } }
        shot("12-summaries-font2")
    }

    @Config(qualifiers = "en-w411dp-h891dp-xhdpi")
    @Test fun summariesEnglish() {
        compose.setContent { Themed(false, ThemePalette.YAVORETS, 1f) { Summaries() } }
        shot("13-summaries-en")
    }

    /** „Читателска карта“ — собствен превключвател под „Срокове за връщане“. */
    @Test fun settingsSwitch() {
        compose.setContent { Themed(false, ThemePalette.YAVORETS, 1f) { NotificationSettingsScreen(onBack = {}) } }
        waitFor("Напомняне 30 и 7 дни преди читателската карта да изтече")
        shot("14-settings-light")
        compose.onNodeWithText("Напомняне 30 и 7 дни", substring = true).performClick()
        compose.waitUntil(10_000) { compose.waitForIdle(); runBlocking { !c.settings.current().notifyReaderCard } }
        runBlocking { c.settings.setNotifyReaderCard(true) }
    }
}
