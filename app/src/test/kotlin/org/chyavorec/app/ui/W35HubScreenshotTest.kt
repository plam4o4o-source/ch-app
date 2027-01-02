package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.screens.my.HUB_ENTRANCE_TOTAL_MS
import org.chyavorec.app.ui.screens.my.TodayCard
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.ReaderToday
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Вълна 35 „hub“: новото „Моето“, снимки `w35-hub-*.png` (клонът „screenshots“, за визуален преглед):
 * влязъл читател в трите раздела (вълна 42: „Днес“, „Четене“, „Профил“; светла, тъмна и „Нощ“; декември — голямата година, октомври — тясната лента със
 * „Сподели“), гостът (трите врати: примерната карта и „Вход“, членът, заявлението), таблет, и картата „Днес“ във всичките ѝ
 * състояния. Проверява и че бързото действие „Книги“ води към „Моите книги“, а „Удължи“ на „Днес“
 * праща същата заявка като там (към примерния сървър).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h2600dp-xhdpi")
class W35HubScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    /** Събота, 19.12.2026, 10:00 в София. */
    private val december = FixedClock(Instant.parse("2026-12-19T08:00:00Z"))
    private val october = FixedClock(Instant.parse("2026-10-15T08:00:00Z"))
    private lateinit var container: AppContainer

    private fun loan(id: String, title: String, author: String, out: String, due: String, canRenew: Boolean = true) =
        """{"loanId":"$id","inv":${id.hashCode() and 0xffff},"title":"$title","author":"$author","dateOut":"$out","dateDue":"$due","renewPending":false,"canRenew":$canRenew}"""

    private fun read(id: String, title: String, author: String, out: String, back: String) =
        """{"loanId":"$id","inv":null,"title":"$title","author":"$author","dateOut":"$out","dateIn":"$back"}"""

    @Before fun setUp() {
        listOf(LottieSpec.HOURGLASS_RUNNING, LottieSpec.HOURGLASS_OVERDUE).forEach { checkNotNull(it.loadSync(app)) { "$it" } }
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        backend.json(
            "${TestBackend.API}/v1/capabilities",
            """{"apiVersion":1,"login":true,"profile":true,"loans":true,"membership":true,"renew":true,"history":true,"messages":false}""",
        )
        backend.json(
            "${TestBackend.API}/v1/me",
            """{"readerId":"R1","cardNumber":"1024-5678","fullName":"Мария Петрова","membership":{"memberNumber":"1024-5678","holderName":"Мария Петрова","validUntil":"2027-06-30","status":"active","barcode":"10245678"}}""",
        )
        backend.json("${TestBackend.API}/v1/me/messages", """{"items":[]}""")
        backend.loans(
            loan("L1", "Под игото", "Иван Вазов", "2026-11-23", "2026-12-21"),
            loan("L2", "Тютюн", "Димитър Димов", "2026-12-10", "2027-01-08"),
        )
        backend.json(
            "${TestBackend.API}/v1/me/history",
            """{"items":[${listOf(
                read("H1", "Немили-недраги", "Вазов, Иван", "2026-11-02", "2026-11-25"),
                read("H2", "Чичовци", "Вазов, Иван", "2026-10-28", "2026-11-12"),
                read("H3", "Железният светилник", "Талев, Димитър", "2026-09-20", "2026-10-14"),
                read("H4", "Бай Ганьо", "Константинов, Алеко", "2026-08-10", "2026-09-02"),
                read("H5", "Старопланински легенди", "Йовков, Йордан", "2026-05-01", "2026-05-28"),
                read("H6", "Гераците", "Елин Пелин", "2026-03-01", "2026-03-20"),
            ).joinToString(",")}],"generated":"2026-12-19T07:00:00Z"}""",
        )
        useClock(december)
    }

    @After fun tearDown() = backend.shutdown()

    private fun useClock(clock: FixedClock) {
        container = backend.container(app, clock)
        app.container = container
    }

    private fun signIn() = runBlocking<Unit> {
        assertIs<Outcome.Success<Unit>>(container.authRepository.login("0042", "1234".toCharArray(), remember = false))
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

    // ── Влязъл читател ────────────────────────────────────────────────────

    /** Раздел на „Моето“ (вълна 42): „Днес“, „Четене“ или „Профил“. */
    private fun hubTab(label: String) = compose.onAllNodes(hasText(label) and isSelectable()).onFirst().performScrollTo().performClick()

    private fun signedInHub(mode: ThemeMode, palette: ThemePalette, name: String) {
        signIn()
        launch(mode, palette)
        waitFor("Мария Петрова")
        waitFor("Срокът наближава")
        // Заглавката (картата) и под разделите — „Днес“: срокът, валидността и бързите действия.
        shown("Читателски № 1024-5678")
        shown("Върни до 21.12: Под игото")
        compose.onAllNodes(hasText("Книги") and hasClickAction()).onFirst().assertIsDisplayed()
        // Валидността — етикет под картата (вълна 38) вместо „Активно“ и отделния ред; без групата „Членство“.
        shown("Валидна до 30.06.2027")
        assertEquals(0, count("Активно"))
        assertEquals(0, count("Моето членство"))
        shot(name)
        // „Четене“: списъкът и прочетеното.
        hubTab("Четене")
        waitFor("Прочетени книги")
        shown("Искам да прочета")
        shown("Прочетени книги")
        assertEquals(0, count("Срокът наближава"))
        // „Профил“: данните, известията и — само с читателската карта — поканата за членската на читалището.
        hubTab("Профил")
        waitFor("Моят профил")
        shown("Моят профил")
        shown("Известия")
        shown("Член си и на читалището?")
        shown("Изход")
        assertEquals(0, count("Прочетени книги"))
    }

    @Test fun signedInLight() = signedInHub(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w35-hub-01-signed-in-light")

    @Test fun signedInDark() = signedInHub(ThemeMode.DARK, ThemePalette.YAVORETS, "w35-hub-02-signed-in-dark")

    @Test fun signedInNightDark() = signedInHub(ThemeMode.DARK, ThemePalette.NIGHT, "w35-hub-03-signed-in-night-dark")

    @Test fun signedInNightLight() = signedInHub(ThemeMode.LIGHT, ThemePalette.NIGHT, "w35-hub-04-signed-in-night-light")

    /** Октомври: годината е тясна лента в „Моето четене“, със „Сподели годината“. */
    @Test fun signedInOctoberYearBand() {
        useClock(october)
        signIn()
        launch()
        waitFor("Мария Петрова")
        waitFor("Валидна до")
        // На „Днес“ през октомври я няма — тясната лента е в „Четене“.
        assertEquals(0, count("Моята читателска година"))
        hubTab("Четене")
        waitFor("Моята читателска година 2026")
        compose.onAllNodes(hasText("Моята читателска година 2026")).onFirst().performScrollTo()
        shown("Моята читателска година 2026")
        assertTrue(compose.onAllNodes(androidx.compose.ui.test.hasContentDescription("Сподели годината")).fetchSemanticsNodes().isNotEmpty())
        shot("w35-hub-05-october-year-band")
    }

    /** Бързото действие „Книги“ води към „Моите книги“ (плочката с това име я няма вече). */
    @Test fun booksQuickActionOpensLoans() {
        signIn()
        launch()
        waitFor("Срокът наближава")
        compose.onAllNodes(hasText("Книги") and hasClickAction()).onFirst().performClick()
        // Кориците на „Сега чета“ също имат заглавията — „Моето“ вече не е на екрана.
        compose.waitUntil(15_000) { count("Срокът наближава") == 0 }
        waitFor("Тютюн")
        shown("Моите книги")
    }

    /** „Удължи“ на „Днес“ — същата заявка като в „Моите книги“ (един път), после съобщението. */
    @Test fun renewFromToday() {
        backend.routes["${TestBackend.API}/v1/me/loans/L1/renew"] = {
            MockResponse().setResponseCode(202).setBody(loan("L1", "Под игото", "Иван Вазов", "2026-11-23", "2026-12-21").replace("\"renewPending\":false", "\"renewPending\":true"))
        }
        signIn()
        launch()
        waitFor("Срокът наближава")
        compose.onAllNodes(hasText("Удължи") and hasClickAction()).onFirst().performClick()
        waitFor("Заявката е изпратена")
        assertEquals(1, backend.count("${TestBackend.API}/v1/me/loans/L1/renew"))
        // Заявеното удължаване — вместо бутона.
        waitFor("Заявено удължаване")
        assertEquals(0, compose.onAllNodes(hasText("Удължи") and hasClickAction()).fetchSemanticsNodes().size)
        shot("w35-hub-06-renew-requested")
    }

    /** Дърпането надолу (шевицата вместо кръга) опреснява заетите книги и профила — наново от сървъра. */
    @Test fun pullToRefreshReloads() {
        signIn()
        launch()
        waitFor("Срокът наближава")
        compose.waitForIdle()
        val loans = "${TestBackend.API}/v1/me/loans"
        val profile = "${TestBackend.API}/v1/me"
        val before = backend.count(loans) to backend.count(profile)
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).onFirst()
            .performTouchInput { swipeDown(startY = top + 10f, endY = bottom, durationMillis = 600) }
        compose.waitUntil(15_000) { compose.waitForIdle(); backend.count(loans) > before.first && backend.count(profile) > before.second }
    }

    // ── Гост ──────────────────────────────────────────────────────────────

    private fun guestHub(mode: ThemeMode, name: String) {
        launch(mode)
        waitFor("Така ще изглежда картата ти")
        // Трите врати (вълна 37).
        waitFor("Чета в библиотеката")
        shown("Член съм на читалището")
        shown("Искам да стана член")
        // Входът е включен (capabilities идват след миг) — бутонът „Вход“ във вратата на библиотеката.
        compose.waitUntil(15_000) { compose.onAllNodes(hasText("Вход") and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        shown("Вход")
        shown("Искам да прочета")
        // Плочки „… · след вход“ и ред за проверката на карти вече няма.
        assertEquals(0, count("след вход"))
        assertEquals(0, compose.onAllNodes(hasText("Проверка на членска карта")).fetchSemanticsNodes().size)
        shot(name)
    }

    @Test fun guestLight() = guestHub(ThemeMode.LIGHT, "w35-hub-07-guest-light")

    @Test fun guestDark() = guestHub(ThemeMode.DARK, "w35-hub-08-guest-dark")

    // ── Таблет ────────────────────────────────────────────────────────────

    @Config(qualifiers = "bg-w800dp-h1280dp-xhdpi")
    @Test fun tabletPortrait() = signedInHub(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w35-hub-09-tablet-portrait")

    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun tabletLandscape() {
        signIn()
        launch(ThemeMode.DARK)
        waitFor("Мария Петрова")
        waitFor("Срокът наближава")
        shot("w35-hub-10-tablet-landscape-dark")
    }

    // ── „Днес“: всички състояния ──────────────────────────────────────────

    private val today = LocalDate.of(2026, 12, 19)
    private fun l(id: String, title: String, due: String, canRenew: Boolean = true) =
        Loan(id, id.hashCode().toLong(), title, "Автор", borrowedOn = "2026-11-20", dueOn = due, canRenew = canRenew)

    private fun todayStates(mode: ThemeMode, palette: ThemePalette, name: String) {
        val calm = l("1", "Тютюн", "2027-01-08")
        val soon = l("2", "Под игото", "2026-12-21")
        val dueToday = l("3", "Железният светилник", "2026-12-19")
        val late = l("4", "Бай Ганьо", "2026-12-12")
        val lateFixed = l("5", "Гераците", "2026-12-10", canRenew = false)
        val states = listOf(
            "Нищо не чака — няма заети книги" to ReaderToday.of(emptyList(), today)!!,
            "Нищо не чака — срокът е далеч" to ReaderToday.of(listOf(calm, l("6", "Чичовци", "2027-01-15")), today)!!,
            "Наближава (с „Удължи“)" to ReaderToday.of(listOf(soon, calm), today)!!,
            "Срокът е днес (удължава се)" to ReaderToday.of(listOf(dueToday), today)!!,
            "Просрочена — една" to ReaderToday.of(listOf(late, calm), today)!!,
            "Просрочени — няколко (без удължаване онлайн)" to ReaderToday.of(listOf(lateFixed, late.copy(canRenew = false), calm), today)!!,
        )
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                ChitalishteTheme(mode = mode, style = ThemeStyle(palette)) {
                    Column(
                        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        states.forEachIndexed { i, (caption, state) ->
                            Text(
                                caption, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            )
                            TodayCard(
                                state,
                                renewTarget = ReaderToday.renewTarget(state, serverRenews = true, stale = false),
                                renewing = i == 3,
                                onRenew = {}, onOpenLoans = {}, closedNote = null,
                            )
                        }
                    }
                }
            }
        }
        waitFor("Всичко е наред")
        assertEquals(2, count("Всичко е наред"))
        shown("Срокът наближава")
        shown("Срокът е днес")
        shown("1 книга е просрочена")
        shown("2 книги са просрочени")
        shot(name)
    }

    @Test fun todayStatesLight() = todayStates(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w35-hub-11-today-states-light")

    @Test fun todayStatesDark() = todayStates(ThemeMode.DARK, ThemePalette.YAVORETS, "w35-hub-12-today-states-dark")

    @Test fun todayStatesNight() = todayStates(ThemeMode.DARK, ThemePalette.NIGHT, "w35-hub-13-today-states-night")

    /** Появяването на картите е под половин секунда (предложение 9). */
    @Test fun entranceIsUnderHalfASecond() {
        assertTrue(HUB_ENTRANCE_TOTAL_MS < 500, "$HUB_ENTRANCE_TOTAL_MS ms")
    }
}
