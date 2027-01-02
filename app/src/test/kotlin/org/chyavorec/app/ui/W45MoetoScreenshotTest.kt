package org.chyavorec.app.ui

import android.graphics.Bitmap
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.InspectableValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.async
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.data.local.WantToReadEntity
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.PersonalCovers
import org.chyavorec.app.ui.screens.my.NowReadingShelfContent
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.CatalogBook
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
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Вълна 45 „moeto“, снимки `w45-moeto-*.png`: „Днес“ и „Моите книги“ показват едно и също (и един до друг на
 * таблет), обобщението на „Удължи всички“ остава, когато двата панела станат един, нов вход започва от „Днес“,
 * сменен раздел е готов от първия си кадър, а запазените корици изглеждат като рисуваните. Мостът е фалшив —
 * истинска заявка за удължаване не тръгва.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h1700dp-xhdpi")
class W45MoetoScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val bridge = FakeMemberBridge()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val clock = FixedClock(Instant.parse("2026-10-17T08:00:00Z"))
    private val api = TestBackend.API
    private lateinit var container: AppContainer

    /** Прозорецът на приложението (dp); `null` — целият екран на теста. Завъртането го сменя. */
    private var window by mutableStateOf<DpSize?>(null)

    private val titles = mapOf("L1" to "Под игото", "L2" to "Тютюн", "L3" to "Железният светилник")

    private fun loan(id: String, due: String, pending: Boolean = false) =
        """{"loanId":"$id","inv":${100 + id.drop(1).toInt()},"title":"${titles[id]}","author":"","dateOut":"2026-10-01","dateDue":"$due","renewPending":$pending,"canRenew":true}"""

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader(messages = false)
        bridge.install(backend)
        backend.json(
            "$api/v1/capabilities",
            """{"apiVersion":1,"login":true,"profile":true,"loans":true,"membership":false,"renew":true,"history":true,"messages":false}""",
        )
        backend.json(
            "$api/v1/me/history",
            """{"items":[{"loanId":"H1","inv":null,"title":"Чичовци","author":"Вазов, Иван","dateOut":"2026-08-01","dateIn":"2026-08-20"}],"generated":"2026-10-17T07:00:00Z"}""",
        )
        backend.json("$api/v1/me", """{"readerId":"R1","cardNumber":"1024-5678","fullName":"Мария Петрова"}""")
        // „Под игото“ е с най-близкия срок, но е втора в списъка на библиотеката.
        backend.loans(loan("L2", "2026-11-08"), loan("L1", "2026-10-19"), loan("L3", "2026-11-11"))
        titles.keys.forEach { accept(it) }
        container = backend.container(app, clock)
        app.container = container
        runBlocking {
            container.memberCardRepository.logout()
            container.memberVerifierRepository.signOut()
            container.database.wantToRead().upsert(WantToReadEntity(136, "Белият дома", "Симеон Колев", 5_000, notifyWhenAvailable = false, lastKnownAvailable = false))
            container.database.wantToRead().upsert(WantToReadEntity(399581, "Ако останеш", "Коул, Кортни", 4_000, notifyWhenAvailable = false, lastKnownAvailable = true))
        }
    }

    @After fun tearDown() {
        backend.shutdown()
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }

    /** Библиотеката приема заявката за [id]; [gate] — отговорът чака. */
    private fun accept(id: String, gate: CountDownLatch? = null) {
        val due = mapOf("L1" to "2026-10-19", "L2" to "2026-11-08", "L3" to "2026-11-11").getValue(id)
        backend.routes["$api/v1/me/loans/$id/renew"] = {
            gate?.await(20, TimeUnit.SECONDS)
            MockResponse().setResponseCode(202).setBody(loan(id, due, pending = true))
        }
    }

    private fun signIn() = runBlocking<Unit> {
        assertIs<Outcome.Success<Unit>>(container.authRepository.login("0042", "1234".toCharArray(), remember = false))
    }

    private fun launch(mode: ThemeMode = ThemeMode.LIGHT, palette: ThemePalette = ThemePalette.YAVORETS, fontScale: Float = 1f) {
        val style = ThemeStyle(palette)
        compose.setContent {
            val d = LocalDensity.current
            val real = LocalWindowInfo.current
            val size = window
            val info = if (size == null) real else object : WindowInfo by real {
                override val containerSize = with(d) { IntSize(size.width.roundToPx(), size.height.roundToPx()) }
            }
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale), LocalWindowInfo provides info) {
                Box(if (size == null) Modifier else Modifier.requiredSize(size), contentAlignment = Alignment.TopStart) {
                    ChitalishteTheme(mode = mode, style = style) {
                        ChitalishteRoot(
                            container, AppSettings(onboardingDone = true, introShown = true, themeMode = mode, themeStyle = style),
                            MutableStateFlow(null), showIntro = false,
                        )
                    }
                }
            }
        }
        waitUntil { nodes(hasText("Моето") and isSelectable()) > 0 }
        tab("Моето")
    }

    private fun waitUntil(done: () -> Boolean) = compose.waitUntil(15_000, done)
    private fun nodes(m: SemanticsMatcher) = compose.onAllNodes(m).fetchSemanticsNodes().size
    private fun waitFor(text: String) = waitUntil { nodes(hasText(text, substring = true)) > 0 }
    private fun tab(label: String) = compose.onAllNodes(hasText(label) and isSelectable()).onFirst().performClick()
    private fun click(m: SemanticsMatcher) = compose.onAllNodes(m and hasClickAction()).onFirst().performSemanticsAction(SemanticsActions.OnClick)
    private fun renewals(id: String) = backend.count("$api/v1/me/loans/$id/renew")

    /** „Удължи“ на картата „Днес“ за „Под игото“. */
    private val renewInToday = hasContentDescription("Удължи срока на „Под игото“")
    private val renewInBooks = hasText("Удължи срока")
    private val pending = hasText("Заявено удължаване", substring = true)
    private val summary = "Всички заявки са приети"

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun openBooks() {
        click(hasText("Моите книги"))
        waitUntil { nodes(hasContentDescription("Назад")) > 0 && (nodes(renewInBooks) > 0 || nodes(pending) > 0) }
    }

    private fun startRenewAll() {
        waitUntil { nodes(hasText("Удължи всички") and hasClickAction()) > 0 }
        click(hasText("Удължи всички"))
        waitUntil { nodes(hasText("Удължи") and hasAnyAncestor(isDialog())) > 0 }
        click(hasText("Удължи") and hasAnyAncestor(isDialog()))
    }

    // ── 6. „Днес“ и „Моите книги“ ─────────────────────────────────────────

    private fun renewedInBooksThenBack(name: String, mode: ThemeMode, palette: ThemePalette, fontScale: Float = 1f) {
        signIn()
        launch(mode, palette, fontScale)
        waitUntil { nodes(renewInToday) > 0 }
        openBooks()
        click(renewInBooks)
        waitUntil { nodes(pending) > 0 }
        click(hasContentDescription("Назад"))
        waitFor("Срокът наближава")
        compose.waitForIdle()
        assertEquals(0, nodes(renewInToday), "вече е заявено — „Удължи“ го няма")
        assertEquals(1, nodes(pending))
        assertEquals(1, renewals("L1"))
        assertEquals(1, backend.count("$api/v1/me/loans"), "без ново теглене")
        shot(name)
    }

    @Test fun renewedBookIsRenewedInTodayLight() = renewedInBooksThenBack("w45-moeto-01-today-light", ThemeMode.LIGHT, ThemePalette.YAVORETS)

    @Test fun renewedBookIsRenewedInTodayNight() = renewedInBooksThenBack("w45-moeto-02-today-night-dark", ThemeMode.DARK, ThemePalette.NIGHT)

    @Config(qualifiers = "bg-w360dp-h2400dp-xhdpi")
    @Test fun renewedBookIsRenewedInTodayFont200() = renewedInBooksThenBack("w45-moeto-03-today-font200", ThemeMode.LIGHT, ThemePalette.YAVORETS, fontScale = 2f)

    /** Таблет: удължена отляво, книгата веднага е „заявена“ и отдясно. */
    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun bothPanesChangeTogether() {
        signIn()
        launch()
        waitUntil { nodes(renewInToday) > 0 }
        openBooks()
        val before = nodes(renewInBooks)
        click(renewInToday)
        waitUntil { nodes(pending) == 2 }
        assertEquals(before - 1, nodes(renewInBooks))
        assertEquals(1, renewals("L1"))
        assertEquals(1, backend.count("$api/v1/me/loans"))
        shot("w45-moeto-04-tablet-both-panes")
    }

    /** Докато „Удължи всички“ върви, „Удължи“ в „Днес“ е неактивно — не изглежда натискаемо, без да прави нищо. */
    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun todayWaitsForRenewAll() {
        val gate = CountDownLatch(1)
        accept("L2", gate)
        signIn()
        launch()
        waitUntil { nodes(renewInToday) > 0 }
        openBooks()
        startRenewAll()
        waitFor("Изпращаме заявки за удължаване: 1 от 3")
        compose.onAllNodes(renewInToday).onFirst().assertIsNotEnabled()
        shot("w45-moeto-05-tablet-renew-all-running")
        gate.countDown()
        waitFor(summary)
        waitUntil { nodes(renewInToday) == 0 }
        assertEquals(1, renewals("L1"))
    }

    // ── 9. Обобщението при завъртане ──────────────────────────────────────

    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun summaryStaysWhenTwoPanesBecomeOne() {
        window = DpSize(1280.dp, 800.dp)
        signIn()
        launch()
        waitUntil { nodes(renewInToday) > 0 }
        openBooks()
        startRenewAll()
        waitFor(summary)
        shot("w45-moeto-06-tablet-summary")
        window = DpSize(600.dp, 800.dp)
        compose.waitForIdle()
        waitUntil { nodes(hasContentDescription("Назад")) > 0 }
        compose.waitForIdle()
        assertEquals(1, nodes(hasText(summary)), "обобщението продължава на цял екран")
        shot("w45-moeto-07-summary-after-rotation")
        // Излизане по желание — следващото отваряне е без него.
        click(hasContentDescription("Назад"))
        waitFor("Срокът наближава")
        openBooks()
        compose.waitForIdle()
        assertEquals(0, nodes(hasText(summary)))
        titles.keys.forEach { assertEquals(1, renewals(it)) }
    }

    // ── 8. Изход и нов вход ───────────────────────────────────────────────

    private fun signOutAndIn(member: Boolean) {
        signIn()
        if (member) runBlocking {
            assertIs<Outcome.Success<Unit>>(container.memberCardRepository.login("7", FakeMemberBridge.PIN))
            container.memberCardRepository.card()
        }
        launch()
        waitUntil { nodes(hasText("Профил") and isSelectable()) > 0 }
        tab("Профил")
        waitUntil { nodes(hasText("Изход") and hasClickAction()) > 0 }
        click(hasText("Изход"))
        waitUntil { nodes(hasText("Изход") and hasClickAction() and hasAnyAncestor(isDialog())) > 0 }
        click(hasText("Изход") and hasAnyAncestor(isDialog()))
        waitUntil { nodes(hasText("Профил") and isSelectable()) == 0 }
        // С членската карта „Моето“ остава пълно, но без раздели: за тях „изход“ е само читателският.
        if (member) waitFor("Докосни за QR кода")
        // Извън главната нишка: изходът още може да довършва на нея, а двата чакат една и съща сесия. Чакането я движи —
        // само с „isCompleted“ тя стои, държи сесията и входът никога не свършва.
        val login = CoroutineScope(Dispatchers.IO).async { container.authRepository.login("0042", "1234".toCharArray(), remember = false) }
        waitUntil { compose.waitForIdle(); login.isCompleted }
        assertIs<Outcome.Success<Unit>>(runBlocking { login.await() })
        waitUntil { nodes(hasText("Профил") and isSelectable()) > 0 }
        compose.onAllNodes(hasText("Днес") and isSelectable()).onFirst().assertIsSelected()
    }

    @Test fun newSignInOpensOnToday() = signOutAndIn(member = false)

    @Test fun newSignInOpensOnTodayWithTheMemberCardToo() = signOutAndIn(member = true)

    // ── 13. Смяна на раздела ──────────────────────────────────────────────

    private fun switchTo(label: String) {
        compose.onAllNodes(hasText(label) and isSelectable()).onFirst().performSemanticsAction(SemanticsActions.OnClick)
        compose.mainClock.advanceTimeByFrame()
    }

    /** „Четене“, отворен повторно: списъкът и редовете са там в първия кадър, а останалото — веднага след него. */
    @Test fun readingTabIsReadyInItsFirstFrame() {
        signIn()
        launch()
        waitUntil { nodes(renewInToday) > 0 }
        tab("Четене")
        waitFor("Белият дома")
        waitFor("Цел за 20")
        tab("Профил")
        waitUntil { nodes(hasText("Белият дома")) == 0 }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        switchTo("Четене")
        assertEquals(1, nodes(hasText("Белият дома")), "кориците — в първия кадър")
        assertEquals(1, nodes(hasText("Прочетени книги")))
        assertEquals(0, nodes(hasText("Цел за 20", substring = true)), "по-тежкото — в следващия")
        repeat(4) { compose.mainClock.advanceTimeByFrame() }
        assertEquals(1, nodes(hasText("Цел за 20", substring = true)))
    }

    /** Без анимации новият раздел се вижда веднага — значи е цял от първия кадър. */
    @Test fun withoutAnimationsTheTabIsWholeAtOnce() {
        signIn()
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        launch()
        waitUntil { nodes(renewInToday) > 0 }
        tab("Четене")
        waitFor("Белият дома")
        waitFor("Цел за 20")
        tab("Профил")
        waitUntil { nodes(hasText("Белият дома")) == 0 }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        switchTo("Четене")
        assertEquals(1, nodes(hasText("Белият дома")))
        assertEquals(1, nodes(hasText("Цел за 20", substring = true)))
    }

    // ── 14. Големите корици ───────────────────────────────────────────────

    private val day = LocalDate.of(2026, 10, 17)
    private val books = listOf(
        Loan("1", 1, "Под игото", "Иван Вазов", borrowedOn = "2026-10-01", dueOn = "2026-10-19"),
        Loan("2", 2, "Железният светилник", "Димитър Талев", borrowedOn = "2026-10-05", dueOn = "2026-11-04"),
        Loan("3", 3, "Време разделно", "Антон Дончев", borrowedOn = "2026-10-10", dueOn = "2026-11-10"),
    )

    /** Слоевете, пазени като картинка (Offscreen), в показаното съдържание. */
    private fun cachedLayers(): Int =
        compose.onAllNodes(SemanticsMatcher("всички") { true }, useUnmergedTree = true).fetchSemanticsNodes().sumOf { node ->
            node.layoutInfo.getModifierInfo().count { info ->
                (info.modifier as? InspectableValue)?.inspectableElements?.any { it.name == "compositingStrategy" && it.value == CompositingStrategy.Offscreen } == true
            }
        }

    private fun coversShown(count: Int, mode: ThemeMode = ThemeMode.LIGHT, palette: ThemePalette = ThemePalette.YAVORETS) = compose.setContent {
        CompositionLocalProvider(LocalReducedMotion provides true, LocalAppContainer provides container) {
            ChitalishteTheme(mode = mode, style = ThemeStyle(palette)) {
                Column(Modifier.background(MaterialTheme.colorScheme.background).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NowReadingShelfContent(NowReading.shelf(books.take(count), day), emptyMap(), onOpen = {}, onAll = {})
                }
            }
        }
    }

    @Test fun oneBookKeepsItsCover() {
        coversShown(1)
        assertEquals(1, cachedLayers())
        shot("w45-moeto-08-one-cover")
    }

    @Test fun twoBooksKeepTheirCovers() {
        coversShown(2, ThemeMode.DARK, ThemePalette.NIGHT)
        assertEquals(2, cachedLayers())
        shot("w45-moeto-09-two-covers-night-dark")
    }

    /** Запазената корица изглежда като рисуваната направо — и сянката ѝ. */
    @Test fun keptCoverLooksTheSame() {
        val book = CatalogBook(inv = 1, author = "Димитър Талев", title = "Железният светилник")
        // На едно и също място: сянката на Android зависи от мястото на екрана.
        var cached by mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true, LocalAppContainer provides container) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    PersonalCovers {
                        Box(Modifier.testTag("cover").background(MaterialTheme.colorScheme.background).padding(20.dp)) {
                            BookCover(book, width = 140.dp, showStatusDot = false, decorative = true, cached = cached)
                        }
                    }
                }
            }
        }
        fun picture(name: String): PixelMap {
            compose.waitForIdle()
            val image = compose.onNodeWithTag("cover").captureToImage()
            File(outDir, "$name.png").outputStream().use { image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
            return image.toPixelMap()
        }
        assertEquals(0, cachedLayers())
        val drawn = picture("w45-moeto-10-cover-drawn")
        compose.runOnUiThread { cached = true }
        compose.waitForIdle()
        assertEquals(1, cachedLayers())
        val kept = picture("w45-moeto-11-cover-kept")
        assertEquals(drawn.width to drawn.height, kept.width to kept.height)
        var worst = 0f
        val different = mutableListOf<Pair<Int, Int>>()
        for (x in 0 until drawn.width) for (y in 0 until drawn.height) {
            val a = drawn[x, y]
            val b = kept[x, y]
            val d = maxOf(abs(a.red - b.red), abs(a.green - b.green), abs(a.blue - b.blue))
            if (d > 3f / 255f) different += x to y
            worst = maxOf(worst, d)
        }
        // Не е еднаква до точка: изглаждането по ръба на буквите, шарката и ъглите се закръгля с нюанс повече или
        // по-малко (измерено: 73 точки от 172 080, най-много с 0,11). Повече от това вече е друга картинка.
        val share = different.size.toFloat() / (drawn.width * drawn.height)
        assertTrue(share < 0.001f && worst < 0.15f, "различни точки: ${different.size} (напр. ${different.take(5)}) от ${drawn.width}x${drawn.height}, най-много с $worst")
    }
}
