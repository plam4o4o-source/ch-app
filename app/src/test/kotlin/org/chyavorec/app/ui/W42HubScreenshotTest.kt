package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.data.local.WantToReadEntity
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.screens.my.DueWave
import org.chyavorec.app.ui.screens.my.HUB_CONTENT_TAG
import org.chyavorec.app.ui.screens.my.MINI_CARD_TAG
import org.chyavorec.app.ui.screens.my.NowReadingShelfContent
import org.chyavorec.app.ui.screens.my.WAVE_RUN_MS
import org.chyavorec.app.ui.screens.my.WantToReadShelfContent
import org.chyavorec.app.ui.screens.my.rememberWaveMoving
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.NowReading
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
 * Вълна 42 „hub“, снимки `w42-hub-*.png`: трите раздела на „Моето“ („Днес“, „Четене“, „Профил“) за
 * влязъл читател — светла и тъмна тема, „Нощ“, шрифт 2.0 и таблет; редът с разделите, останал под
 * малката карта; въртележката с корици (една, две, три и шест книги) и вълнистата лента на срока.
 * Проверява и че нищо не липсва и не се повтаря, че разделът се помни и че до всяка корица се стига
 * с екранен четец. Мостовете са фалшиви.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h1700dp-xhdpi")
class W42HubScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val bridge = FakeMemberBridge()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    /** Събота, 19.12.2026, 10:00 в София — „Моята читателска година“ е голяма. */
    private val clock = FixedClock(Instant.parse("2026-12-19T08:00:00Z"))
    private lateinit var container: AppContainer

    private fun loan(id: String, title: String, author: String, out: String, due: String) =
        """{"loanId":"$id","inv":${id.hashCode() and 0xffff},"title":"$title","author":"$author","dateOut":"$out","dateDue":"$due","renewPending":false,"canRenew":true}"""

    private fun read(id: String, title: String, author: String, out: String, back: String) =
        """{"loanId":"$id","inv":null,"title":"$title","author":"$author","dateOut":"$out","dateIn":"$back"}"""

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
            """{"readerId":"R1","cardNumber":"1024-5678","fullName":"Мария Петрова","membership":{"memberNumber":"1024-5678","holderName":"Мария Петрова","validUntil":"2027-06-30","status":"active","barcode":"10245678"}}""",
        )
        backend.json("${TestBackend.API}/v1/me/messages", """{"items":[]}""")
        backend.loans(
            loan("L1", "Под игото", "Иван Вазов", "2026-11-23", "2026-12-21"),
            loan("L2", "Тютюн", "Димитър Димов", "2026-12-10", "2027-01-08"),
            loan("L3", "Железният светилник", "Димитър Талев", "2026-12-12", "2027-01-11"),
            loan("L4", "Време разделно", "Антон Дончев", "2026-12-15", "2027-01-14"),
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
        container = backend.container(app, clock)
        app.container = container
        runBlocking {
            container.memberCardRepository.logout()
            container.memberVerifierRepository.signOut()
            wanted.forEach { container.database.wantToRead().upsert(it) }
        }
    }

    @After fun tearDown() = backend.shutdown()

    private val wanted = listOf(
        WantToReadEntity(136, "Белият дома", "Симеон Колев", 5_000, notifyWhenAvailable = false, lastKnownAvailable = false),
        WantToReadEntity(399581, "Ако останеш", "Коул, Кортни", 4_000, notifyWhenAvailable = false, lastKnownAvailable = true),
        WantToReadEntity(399600, "Анатомът", "Андахази, Федерико", 3_000, notifyWhenAvailable = false, lastKnownAvailable = true),
        WantToReadEntity(399570, "66 градуса северна ширина", "Ридпат, Майкъл", 2_000, notifyWhenAvailable = false, lastKnownAvailable = true),
        WantToReadEntity(399687, "Алтъна", "Никова, Ивелина", 1_000, notifyWhenAvailable = false, lastKnownAvailable = true),
    )

    private fun signInReader() = runBlocking<Unit> {
        assertIs<Outcome.Success<Unit>>(container.authRepository.login("0042", "1234".toCharArray(), remember = false))
    }

    private fun signInMember() = runBlocking<Unit> {
        assertIs<Outcome.Success<Unit>>(container.memberCardRepository.login("7", FakeMemberBridge.PIN))
        container.memberCardRepository.card()
        container.memberCardRepository.dues()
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
        compose.waitUntil(15_000) { compose.onAllNodes(hasText("Моето") and isSelectable()).fetchSemanticsNodes().isNotEmpty() }
        tab("Моето")
    }

    /** Раздел на приложението или на „Моето“. */
    private fun tab(label: String) = compose.onAllNodes(hasText(label) and isSelectable()).onFirst().performClick()

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun count(text: String) = compose.onAllNodes(hasText(text, substring = true, ignoreCase = true)).fetchSemanticsNodes().size

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    // ── Трите раздела ─────────────────────────────────────────────────────

    /** Заглавията, които трябва да ги има точно веднъж в „Моето“ — и в кой раздел. */
    private val today = listOf("Срокът наближава", "Валидна до 30.06.2027", "Сега чета", "Моята читателска година")
    private val reading = listOf("Искам да прочета", "Прочетени книги", "Моето четене", "Цел за 20")
    private val profile = listOf("Моят профил", "Известия", "Членство в библиотеката", "Член си и на читалището?", "Изход")

    private fun assertOnly(shown: List<String>, vararg hidden: List<String>) {
        // Профилът, заеманията и историята идват поотделно.
        shown.forEach { text -> compose.waitUntil(15_000) { count(text) > 0 } }
        compose.waitForIdle()
        shown.forEach { assertEquals(1, count(it), "„$it“ — точно веднъж") }
        hidden.forEach { list -> list.forEach { assertEquals(0, count(it), "„$it“ е в друг раздел") } }
    }

    private fun threeTabs(mode: ThemeMode, palette: ThemePalette, name: String, fontScale: Float = 1f) {
        signInReader()
        launch(mode, palette, fontScale)
        waitFor("Срокът наближава")
        waitFor("Моята читателска година")
        assertOnly(today, reading, profile)
        shot("$name-1-today")
        tab("Четене")
        waitFor("Прочетени книги")
        waitFor("Цел за 20")
        assertOnly(reading, today, profile)
        shot("$name-2-reading")
        tab("Профил")
        waitFor("Моят профил")
        waitFor("Член си и на читалището?")
        assertOnly(profile, today, reading)
        shot("$name-3-profile")
    }

    @Test fun tabsLight() = threeTabs(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w42-hub-01-light")

    @Test fun tabsNightDark() = threeTabs(ThemeMode.DARK, ThemePalette.NIGHT, "w42-hub-02-night-dark")

    @Config(qualifiers = "bg-w360dp-h2400dp-xhdpi")
    @Test fun tabsLargeFontNarrow() = threeTabs(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w42-hub-03-font2", fontScale = 2f)

    @Config(qualifiers = "bg-w800dp-h1280dp-xhdpi")
    @Test fun tabsTablet() = threeTabs(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w42-hub-04-tablet")

    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun tabsTabletLandscape() = threeTabs(ThemeMode.DARK, ThemePalette.YAVORETS, "w42-hub-05-tablet-landscape-dark")

    /** Двете карти: „Четене“ и „Профил“ са едни и същи, която и да е отпред; „Днес“ е на предната. */
    @Test fun bothCards() {
        signInReader()
        signInMember()
        launch()
        waitFor("Срокът наближава")
        shot("w42-hub-06-both-library-front")
        tab("Читалище")
        waitFor("Докосни за QR кода")
        compose.waitUntil(5_000) { count("Срокът наближава") == 0 }
        assertEquals(1, count("Вносът за 2026"))
        waitFor("Моята читателска година")
        shot("w42-hub-07-both-centre-front")
        tab("Четене")
        waitFor("Прочетени книги")
        assertEquals(0, count("Докосни за QR кода"))
        compose.onAllNodes(hasText("Читалище") and isSelectable()).onFirst().assertIsSelected()
        tab("Профил")
        waitFor("Членски внос")
        // И двете карти ги има — без покана за другата.
        assertEquals(0, count("Член си и на читалището?"))
        assertEquals(1, count("Вносът за 2026"))
        shot("w42-hub-08-both-profile")
        compose.onAllNodes(hasText("Членски внос") and hasClickAction()).onFirst().performClick()
        waitFor("КАК ДА ПЛАТЯ")
    }

    /** Само член — без раздели. */
    @Test fun memberOnlyHasNoTabs() {
        signInMember()
        launch()
        waitFor("Докосни за QR кода")
        assertEquals(0, compose.onAllNodes(hasText("Четене") and isSelectable()).fetchSemanticsNodes().size)
    }

    /** Разделът се помни при връщане от друг раздел на приложението и от екран, отворен от него. */
    @Test fun tabIsRememberedWhenComingBack() {
        signInReader()
        launch()
        waitFor("Срокът наближава")
        tab("Четене")
        waitFor("Прочетени книги")
        tab("Каталог")
        compose.waitUntil(10_000) { count("Прочетени книги") == 0 }
        tab("Моето")
        waitFor("Прочетени книги")
        compose.onAllNodes(hasText("Четене") and isSelectable()).onFirst().assertIsSelected()
    }

    /** Превъртяно: редът с разделите стои под малката карта; нов раздел започва от началото си, без скок. */
    @Config(qualifiers = "bg-w411dp-h891dp-xhdpi")
    @Test fun tabsStayUnderTheMiniCard() {
        signInReader()
        launch()
        waitFor("Срокът наближава")
        waitFor("Моята читателска година")
        compose.waitForIdle()
        val density = compose.onRoot().fetchSemanticsNode().layoutInfo.density.density
        fun row() = compose.onAllNodes(hasText("Четене") and isSelectable()).onFirst()
        fun rowTop() = row().fetchSemanticsNode().boundsInRoot.top
        val rest = rowTop()
        compose.onNodeWithTag(HUB_CONTENT_TAG).performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 700f * density) }
        compose.waitForIdle()
        val mini = compose.onNodeWithTag(MINI_CARD_TAG).fetchSemanticsNode().boundsInRoot
        row().assertIsDisplayed()
        val pinned = rowTop()
        assertTrue(pinned < rest && pinned >= mini.bottom && pinned - mini.bottom < 24f * density, "разделите са под малката карта: $pinned, $mini")
        shot("w42-hub-09-pinned")
        // Кратък раздел: редът не слиза обратно надолу, съдържанието започва точно под него.
        tab("Профил")
        waitFor("Моят профил")
        compose.waitForIdle()
        val content = compose.onNodeWithTag(HUB_CONTENT_TAG).fetchSemanticsNode().boundsInRoot
        assertTrue(rowTop() <= pinned + 6f * density && rowTop() >= content.top, "редът остава горе: ${rowTop()}")
        val first = compose.onAllNodes(hasText("Моят профил") and hasClickAction()).onFirst()
        first.assertIsDisplayed()
        assertTrue(first.fetchSemanticsNode().boundsInRoot.top >= row().fetchSemanticsNode().boundsInRoot.bottom - 1f, "съдържанието е под разделите")
        shot("w42-hub-10-pinned-profile")
        // Докосва се и отгоре.
        tab("Днес")
        waitFor("Срокът наближава")
    }

    // ── Кориците ──────────────────────────────────────────────────────────

    private val day = LocalDate.of(2026, 12, 19)

    private fun l(id: String, title: String, author: String, borrowed: String?, due: String?) =
        Loan(id, id.toLong(), title, author, borrowedOn = borrowed, dueOn = due)

    private val books = listOf(
        l("1", "Под игото", "Иван Вазов", "2026-11-10", "2026-12-10"),
        l("2", "Тютюн", "Димитър Димов", "2026-11-19", "2026-12-19"),
        l("3", "Железният светилник", "Димитър Талев", "2026-11-22", "2026-12-22"),
        l("4", "Време разделно", "Антон Дончев", "2026-12-11", "2027-01-10"),
        l("5", "Пипи Дългото чорапче", "Астрид Линдгрен", "2026-12-12", "2027-01-11"),
        l("6", "Бай Ганьо", "Алеко Константинов", null, null),
    )

    @Composable
    private fun Look(mode: ThemeMode, palette: ThemePalette, fontScale: Float = 1f, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalReducedMotion provides true, LocalAppContainer provides container, LocalDensity provides Density(d.density, fontScale)) {
            ChitalishteTheme(mode = mode, style = ThemeStyle(palette)) {
                Column(
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) { content() }
            }
        }
    }

    private fun covers(mode: ThemeMode, palette: ThemePalette, name: String, fontScale: Float = 1f) {
        compose.setContent {
            Look(mode, palette, fontScale) {
                listOf(1, 2, 3, 6).forEach { n -> NowReadingShelfContent(NowReading.shelf(books.take(n), day), emptyMap(), onOpen = {}, onAll = {}) }
                WantToReadShelfContent(wanted, emptyMap(), onOpen = {}, onAll = {})
            }
        }
        assertEquals(1, compose.onAllNodes(hasContentDescription("Всички, 5 книги в списъка")).fetchSemanticsNodes().size)
        shot(name)
    }

    @Config(qualifiers = "bg-w411dp-h2300dp-xhdpi")
    @Test fun coversLight() = covers(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w42-hub-11-covers-light")

    @Config(qualifiers = "bg-w411dp-h2300dp-xhdpi")
    @Test fun coversNightDark() = covers(ThemeMode.DARK, ThemePalette.NIGHT, "w42-hub-12-covers-night-dark")

    @Config(qualifiers = "bg-w360dp-h2700dp-xhdpi")
    @Test fun coversLargeFont() = covers(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w42-hub-13-covers-font2", fontScale = 2f)

    /** До всяка корица се стига с „Следваща книга“; всяка е бутон с името си и отваря своята книга. */
    @Test fun everyCoverIsReachableAndNamed() {
        val opened = mutableListOf<Long>()
        compose.setContent {
            Look(ThemeMode.LIGHT, ThemePalette.YAVORETS) { WantToReadShelfContent(wanted, emptyMap(), onOpen = { opened += it.inv }, onAll = {}) }
        }
        wanted.forEachIndexed { i, b ->
            compose.waitForIdle()
            val node = compose.onAllNodes(hasText(b.title) and hasClickAction()).onFirst()
            node.assertIsDisplayed()
            val config = node.fetchSemanticsNode().config
            assertEquals(Role.Button, config[SemanticsProperties.Role])
            assertEquals("Отвори книгата в каталога", config[SemanticsActions.OnClick].label)
            node.performSemanticsAction(SemanticsActions.OnClick)
            val actions = config.getOrNull(SemanticsActions.CustomActions).orEmpty()
            assertEquals(
                listOfNotNull("Следваща книга".takeIf { i < wanted.lastIndex }, "Предишна книга".takeIf { i > 0 }), actions.map { it.label },
                b.title,
            )
            if (i < wanted.lastIndex) compose.runOnIdle { assertTrue(actions.first().action()) }
        }
        assertEquals(wanted.map { it.inv }, opened)
        shot("w42-hub-14-covers-end")
    }

    // ── Вълнистата лента ──────────────────────────────────────────────────

    @Test fun waveStates() {
        compose.setContent {
            Look(ThemeMode.LIGHT, ThemePalette.YAVORETS) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val ext = LocalExtendedColors.current
                    listOf(
                        Triple("взета днес", "2026-12-19" to "2027-01-18", ext.ok), Triple("остават 20 дни", "2026-12-09" to "2027-01-08", ext.ok),
                        Triple("остават 2 дни", "2026-11-23" to "2026-12-21", ext.warn), Triple("просрочена", "2026-11-10" to "2026-12-10", ext.bad),
                    ).forEach { (text, dates, color) ->
                        Text(text)
                        DueWave(LocalDate.parse(dates.first), LocalDate.parse(dates.second), day, color)
                    }
                }
            }
        }
        // Лентата е само рисунка: без „проценти“ за екранния четец.
        assertEquals(0, compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).fetchSemanticsNodes().size)
        shot("w42-hub-15-waves")
    }

    /** Вълната тече само в началото; при намалено движение — изобщо не. */
    @Test fun waveStopsWhenIdle() {
        compose.mainClock.autoAdvance = false
        var moving = false
        var reduced = true
        compose.setContent {
            moving = rememberWaveMoving(enabled = true)
            reduced = rememberWaveMoving(enabled = false)
        }
        compose.mainClock.advanceTimeByFrame()
        assertTrue(moving && !reduced)
        compose.mainClock.advanceTimeBy(WAVE_RUN_MS + 200)
        assertTrue(!moving && !reduced, "в покой нищо не се движи")
    }
}
