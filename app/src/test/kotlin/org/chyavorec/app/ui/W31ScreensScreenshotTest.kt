package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.app.AppConfig
import org.chyavorec.app.TestResources
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.SectionHeader
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.screens.home.BookRow
import org.chyavorec.app.ui.screens.home.RankedShelf
import org.chyavorec.app.ui.screens.my.LoanCard
import org.chyavorec.app.ui.screens.my.LoanDueCard
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.LoanDueCalculator
import org.chyavorec.domain.model.LoanSummary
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
import java.time.LocalDate
import kotlin.test.assertTrue

/**
 * Вълна 31 „screens“ — три предложения от прегледа на дизайна:
 * „Заети книги: лентата на срока“ (вълниста, голямо число, тонален „Удължи срока“), „Най-търсени“ на
 * „Начало“ като класация с големи цифри и „Още“ като четири бързи бутона и стегнат списък по групи.
 * Снимките (w31-*.png) са до тези на ScreenshotTest; тестът проверява и основното съдържание.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W31ScreensScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "/data/news.json" -> MockResponse().setBody(TestResources.text("site-news.json"))
                "/rss.xml" -> MockResponse().setBody(TestResources.text("site-rss.xml"))
                "/javora/index.json" -> MockResponse().setBody(TestResources.text("site-index.json"))
                "/katalog.json" -> MockResponse().setBody(TestResources.text("katalog-sample.json"))
                "/api/calendar" -> MockResponse().setBody("""{"date":"2026-9-26","line":"Преставяне на св. апостол и евангелист **Йоан Богослов**"}""")
                "/data/app-messages.json" -> MockResponse().setBody("[]")
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
    }

    @After fun stop() = server.shutdown()

    private fun launch(mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        // С връзка — без лентата „Няма интернет връзка“.
        val cm = ApplicationProvider.getApplicationContext<Application>().getSystemService(ConnectivityManager::class.java)
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
        val base = server.url("/").toString().trimEnd('/')
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(
            ApplicationProvider.getApplicationContext(), config,
            FixedClock(Instant.parse("2026-09-26T10:00:00Z")), XorTestCipher(), OkHttpClient(),
        )
        compose.setContent {
            Scaled(fontScale) {
                ChitalishteTheme(mode = mode) {
                    ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(null), showIntro = false)
                }
            }
        }
    }

    @Composable
    private fun Scaled(fontScale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = fontScale), LocalReducedMotion provides true, content = content)
    }

    private fun waitFor(text: String, substring: Boolean = true) {
        try {
            compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = substring)).fetchSemanticsNodes().isNotEmpty() }
        } catch (e: androidx.compose.ui.test.ComposeTimeoutException) {
            throw AssertionError("„$text“ не се появи", e)
        }
    }

    private fun shown(text: String, substring: Boolean = false) {
        compose.waitForIdle()
        val nodes = compose.onAllNodes(hasText(text, substring = substring))
        val count = nodes.fetchSemanticsNodes().size
        val visible = (0 until count).any { runCatching { nodes[it].assertIsDisplayed() }.isSuccess }
        if (!visible) throw AssertionError("„$text“ не се вижда на екрана ($count съвпадения в дървото)")
    }

    private fun tab(label: String) {
        val m = hasText(label) and isSelectable()
        compose.waitUntil(10_000) { compose.onAllNodes(m).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(m).onFirst().performClick()
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    // ——— 03 · Заети книги: лентата на срока ———

    private val today = LocalDate.of(2026, 10, 17)

    /** Трите книги от макета: остават 4 дни (удължавана), просрочена с 5 дни (без онлайн удължаване), 21 дни (срок в събота). */
    private val mockLoans = listOf(
        Loan("1", 101, "Под игото", "Иван Вазов", borrowedOn = "2026-09-23", dueOn = "2026-10-21", renewals = 1, canRenew = true),
        Loan("2", 102, "Тютюн", "Димитър Димов", borrowedOn = "2026-09-01", dueOn = "2026-10-12", renewals = 2, canRenew = false),
        Loan("3", 103, "Бай Ганьо", "Алеко Константинов", borrowedOn = "2026-10-10", dueOn = "2026-11-07", canRenew = true),
    )

    /** Крайните случаи: срокът е днес, дълъг срок, отдавна просрочена, без дата на заемане, чакащо удължаване, без онлайн удължаване. */
    private val edgeLoans = listOf(
        Loan("4", 104, "Железният светилник", "Димитър Талев", borrowedOn = "2026-09-19", dueOn = "2026-10-17", canRenew = true),
        Loan("5", 105, "Време разделно", "Антон Дончев", borrowedOn = "2026-06-01", dueOn = "2026-12-01", canRenew = true),
        Loan("6", 106, "Майстори", "Рачо Стоянов", borrowedOn = "2026-06-01", dueOn = "2026-07-01", canRenew = false),
        Loan("7", 107, "Хайдушки песни", "Христо Ботев", dueOn = "2026-10-25", canRenew = true),
        Loan("8", 108, "Записки по българските въстания", "Захари Стоянов", borrowedOn = "2026-09-21", dueOn = "2026-10-19", renewPending = true),
        Loan("9", 109, "Гераците", "Елин Пелин", borrowedOn = "2026-10-03", dueOn = "2026-10-31", canRenew = false),
    )

    private fun loans(list: List<Loan>, name: String, mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f, summary: Boolean = true, renewingIndex: Int = -1) {
        val calc = LoanDueCalculator()
        compose.setContent {
            Scaled(fontScale) {
                ChitalishteTheme(mode = mode) {
                    Column(
                        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (summary) {
                            SectionLabel("Начало", Modifier.padding(start = 20.dp))
                            LoanDueCard(LoanSummary.of(list.filter { it.loanId != "2" }, today)!!, onClick = {}, modifier = Modifier.padding(horizontal = 16.dp), closedNote = null)
                            LoanDueCard(LoanSummary.of(list, today)!!, onClick = {}, modifier = Modifier.padding(horizontal = 16.dp), closedNote = null)
                            SectionLabel("Моите книги", Modifier.padding(start = 20.dp, top = 8.dp))
                        }
                        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            list.forEachIndexed { i, loan ->
                                LoanCard(
                                    loan, calc, today, stale = false, serverRenews = true,
                                    renewing = i == renewingIndex, onRenew = {}, onOpen = {},
                                    closedNote = if (loan.loanId == "3") "В събота библиотеката не работи — върни книгата до петък 12:00" else null,
                                )
                            }
                        }
                    }
                }
            }
        }
        list.forEach { shown(it.title) }
        shot(name)
    }

    @Test fun loansLight() {
        loans(mockLoans, "w31-loans-light")
        // Думите остават: колко остава, просрочие, срокът и „Удължи срока“ (бутон).
        shown("остават 4 дни")
        shown("просрочена с 5 дни")
        shown("Срокът изтече на", substring = true)
        shown("Не може да се удължи онлайн", substring = true)
        assertTrue(compose.onAllNodes(hasText("Удължи срока") and hasClickAction()).fetchSemanticsNodes().size == 2)
        // Голямото число е само рисунка — не се чете втори път.
        assertTrue(compose.onAllNodes(hasText("+5")).fetchSemanticsNodes().isEmpty())
    }

    @Test fun loansDark() = loans(mockLoans, "w31-loans-dark", mode = ThemeMode.DARK)

    @Config(qualifiers = "bg-w411dp-h1500dp-xhdpi")
    @Test fun loansEdgeCases() {
        loans(edgeLoans, "w31-loans-edge-light", summary = false, renewingIndex = 1)
        shown("Срокът е днес")
        shown("Заявено удължаване", substring = true)
        shown("просрочена с 108 дни")
    }

    @Config(qualifiers = "bg-w411dp-h1500dp-xhdpi")
    @Test fun loansEdgeCasesDark() = loans(edgeLoans, "w31-loans-edge-dark", mode = ThemeMode.DARK, summary = false)

    @Config(qualifiers = "bg-w411dp-h2400dp-xhdpi")
    @Test fun loansFont2() = loans(mockLoans, "w31-loans-font2", fontScale = 2f)

    // ——— 06 · „Най-търсени“ като класация ———

    private val ranked = listOf(
        CatalogBook(1, "Джиан, Филип", "\"Ох...\"", available = true),
        CatalogBook(2, "Гарфилд, Джудит и др.", "12-те вятъра", available = true),
        CatalogBook(3, "Ридпат, Майкъл", "66 градуса север", available = true),
        CatalogBook(4, "Вазов, Иван", "Под игото", available = true),
        CatalogBook(5, "Талев, Димитър", "Железният светилник", available = true),
        CatalogBook(6, "Йовков, Йордан", "Старопланински легенди", available = true),
        CatalogBook(7, "Димов, Димитър", "Тютюн", available = true),
        CatalogBook(8, "Елин Пелин", "Гераците", available = true),
        CatalogBook(9, "Дончев, Антон", "Време разделно", available = true),
        CatalogBook(10, "Ботев, Христо", "Стихотворения", available = true),
    )

    private fun ranking(name: String, mode: ThemeMode) {
        compose.setContent {
            Scaled(1f) {
                ChitalishteTheme(mode = mode) {
                    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).padding(vertical = 16.dp)) {
                        SectionHeader("За теб", label = "Най-четени и нови", modifier = Modifier.padding(bottom = 8.dp))
                        BookRow(ranked.drop(3).take(4)) {}
                        SectionHeader("Най-търсени", label = "Витрина", modifier = Modifier.padding(top = 24.dp, bottom = 8.dp))
                        RankedShelf(ranked) {}
                    }
                }
            }
        }
        // Мястото е за TalkBack заедно със заглавието; самата цифра не е текст.
        compose.onAllNodes(hasContentDescription("Място 1")).fetchSemanticsNodes().let { assertTrue(it.isNotEmpty(), "няма „Място 1“") }
        shot(name)
    }

    @Test fun rankingLight() = ranking("w31-ranking-light", ThemeMode.LIGHT)

    @Test fun rankingDark() = ranking("w31-ranking-dark", ThemeMode.DARK)

    /** Истинското „Начало“ с витрината от каталога („най търсени“ — показва се „Най-търсени“). */
    private fun homeRanking(name: String, mode: ThemeMode, fontScale: Float = 1f) {
        launch(mode, fontScale)
        waitFor("45-ти")
        // Витрината е долу в списъка (LazyColumn) — превърта се до нея, щом каталогът е зареден.
        val list = compose.onAllNodes(hasScrollToNodeAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).onFirst()
        compose.waitUntil(30_000) { runCatching { list.performScrollToNode(hasText("Най-търсени")) }.isSuccess }
        // …и малко по-надолу — цялата класация над долната лента (броячите са под нея).
        runCatching { list.performScrollToNode(hasText("години история", substring = true)) }
        compose.waitForIdle()
        compose.onAllNodes(hasText("Най-търсени")).onFirst().assertIsDisplayed()
        assertTrue(compose.onAllNodes(hasText("Най търсени", substring = true), useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
        shot(name)
    }

    @Test fun homeRankingLight() = homeRanking("w31-ranking-home-light", ThemeMode.LIGHT)

    @Test fun homeRankingDark() = homeRanking("w31-ranking-home-dark", ThemeMode.DARK)

    @Test fun homeRankingFont15() = homeRanking("w31-ranking-home-font15", ThemeMode.LIGHT, fontScale = 1.5f)

    // ——— 11 · „Още“: бързи бутони и стегнат списък ———

    private fun more(name: String, mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        launch(mode, fontScale)
        tab("Още")
        waitFor("Познай Яворец")
        listOf("Съобщения", "Събития", "Дейности", "Контакти", "ЧИТАЛИЩЕТО").forEach { shown(it) }
        shot(name)
    }

    @Test fun moreLight() {
        more("w31-more-light")
        // На първия екран — и заниманията (дванадесетте плочки бяха на два екрана).
        shown("ЗАНИМАНИЯ")
        shown("Познай Яворец")
        // Всички входове са там (превъртане до последните).
        listOf(
            "За читалището", "Стани член", "Галерия", "Дари спомен", "Документи и архив",
            "Извези шевица", "Старият вестник", "Лента на времето", "Настройки", "Политика за поверителност", "За приложението",
        ).forEach { t ->
            compose.onAllNodes(hasText(t) and hasClickAction()).onFirst().performScrollTo().assertIsDisplayed()
        }
        // Нищо не е „избрано“ на телефона (няма панел отдясно).
        listOf("Съобщения", "Контакти", "За читалището", "Настройки").forEach { t ->
            assertTrue(compose.onAllNodes(hasText(t) and isSelected()).fetchSemanticsNodes().isEmpty(), "„$t“ е отбелязан на телефона")
        }
    }

    @Test fun moreDark() = more("w31-more-dark", ThemeMode.DARK)

    @Test fun moreFont15() = more("w31-more-font15", fontScale = 1.5f)

    @Config(qualifiers = "bg-w411dp-h1600dp-xhdpi")
    @Test fun moreFont2() = more("w31-more-font2", fontScale = 2f)

    /** „Стани член“ — от списъка, на цял екран (заявлението). */
    @Test fun moreJoinRowOpensTheForm() {
        launch()
        tab("Още")
        waitFor("Стани член")
        compose.onAllNodes(hasText("Стани член") and hasClickAction()).onFirst().performScrollTo().performClick()
        waitFor("Изпрати заявлението")
    }
}
