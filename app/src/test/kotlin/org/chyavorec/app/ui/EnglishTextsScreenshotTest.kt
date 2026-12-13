package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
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
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.chyavorec.domain.model.CatalogBook
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import kotlin.test.assertTrue

/**
 * Вълна 26 „texts“: английският интерфейс без български надписи от данните и едрият шрифт.
 * - Долната лента при шрифт 1.5 и 2.0, на английски и български, на телефон 360 и 320 dp: етикетите
 *   („Catalogue“, „My library“) не се режат и между съседните има въздух (не се допират).
 * - Генерираните корици с български заглавия при английски интерфейс и едър шрифт: авторът не се реже
 *   долу, думите се пренасят по българските правила.
 * - „Начало“ на английски при 1.5 (тъмна тема): витрината „Most requested“, разделите на събитията и
 *   въртележката на английски, категорията във въртележката не се съкращава („БИБЛ…“).
 * Снимките отиват при останалите (app/build/reports/screenshots/); не сравняват пиксели.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "en-w360dp-h800dp-xhdpi")
class EnglishTextsScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private var server: MockWebServer? = null

    @After fun stop() {
        server?.shutdown()
    }

    @Composable
    private fun FontScale(scale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = scale), LocalReducedMotion provides true, content = content)
    }

    private fun shotRoot(name: String) {
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun shotScreen(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Най-широкият възел с текста [label] (във въртележката — голямата карта, не страничните). */
    private fun layoutOf(label: String): Pair<Rect, TextLayoutResult> {
        val node = compose.onAllNodes(hasText(label), useUnmergedTree = true).fetchSemanticsNodes()
            .filter { it.config.getOrNull(SemanticsActions.GetTextLayoutResult) != null }
            .maxByOrNull { it.boundsInRoot.width }
            ?: throw AssertionError("няма текст „$label“")
        val result = mutableListOf<TextLayoutResult>().also { node.config[SemanticsActions.GetTextLayoutResult].action!!(it) }.first()
        return node.boundsInRoot to result
    }

    private fun assertNotCut(label: String) {
        val (bounds, l) = layoutOf(label)
        // Режене: втори ред или многоточие („БИБЛ…“, „Catalog…“) — и двата текста са с Ellipsis.
        if (l.lineCount != 1 || l.isLineEllipsized(0)) {
            val d = compose.density.density
            throw AssertionError(
                "„$label“ се реже: ${l.lineCount} реда, многоточие ${l.isLineEllipsized(0)}, по ширина ${l.didOverflowWidth}, " +
                    "по височина ${l.didOverflowHeight}, ширина ${bounds.width / d} dp, шрифт ${l.layoutInput.style.fontSize}, " +
                    "място ${l.layoutInput.constraints.maxWidth / d}×${l.layoutInput.constraints.maxHeight / d} dp",
            )
        }
    }

    // --- Долната лента ---

    private fun navBar(name: String, fontScale: Float, labels: List<String>, dark: Boolean = true) {
        compose.setContent {
            FontScale(fontScale) {
                ChitalishteTheme(mode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT) {
                    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
                        AppNavigationBar(route = Routes.CATALOG, reduced = true, onTab = { _, _ -> })
                    }
                }
            }
        }
        compose.waitForIdle()
        labels.forEach(::assertNotCut)
        // Между два съседни етикета — поне 12 dp въздух (8 dp на лентата + отстъпите на етикетите).
        val gap = 12f * compose.density.density
        labels.map { layoutOf(it).first }.zipWithNext().forEach { (a, b) ->
            assertTrue(b.left - a.right >= gap - 0.5f, "етикетите се допират: $a, $b (въздух ${(b.left - a.right) / compose.density.density} dp)")
        }
        shotRoot(name)
    }

    private val en = listOf("Home", "Catalogue", "My library", "News", "More")
    private val bg = listOf("Начало", "Каталог", "Моето", "Новини", "Още")

    @Test fun navEnFont15w360() = navBar("w26-nav-en-font15-w360", 1.5f, en)

    @Test fun navEnFont2w360() = navBar("w26-nav-en-font2-w360", 2f, en)

    @Config(qualifiers = "en-w320dp-h640dp-xhdpi")
    @Test fun navEnFont15w320() = navBar("w26-nav-en-font15-w320", 1.5f, en)

    @Config(qualifiers = "en-w320dp-h640dp-xhdpi")
    @Test fun navEnFont2w320() = navBar("w26-nav-en-font2-w320", 2f, en, dark = false)

    @Config(qualifiers = "bg-w360dp-h800dp-xhdpi")
    @Test fun navBgFont15w360() = navBar("w26-nav-bg-font15-w360", 1.5f, bg)

    @Config(qualifiers = "bg-w360dp-h800dp-xhdpi")
    @Test fun navBgFont2w360() = navBar("w26-nav-bg-font2-w360", 2f, bg, dark = false)

    @Config(qualifiers = "bg-w320dp-h640dp-xhdpi")
    @Test fun navBgFont15w320() = navBar("w26-nav-bg-font15-w320", 1.5f, bg)

    @Config(qualifiers = "bg-w320dp-h640dp-xhdpi")
    @Test fun navBgFont2w320() = navBar("w26-nav-bg-font2-w320", 2f, bg)

    // --- Генерираните корици ---

    private val books = listOf(
        CatalogBook(1, "Анета Георгиева", "Забравеният морето — том 3", udc = "821"),
        CatalogBook(2, "Анета Ангелова", "Дъхът на спомените — том 3", udc = "821"),
        CatalogBook(3, "Петър Георгиев", "Гласът на реката", udc = "821"),
        CatalogBook(4, "Ivan Vazov", "Under the Yoke", udc = "821", language = "английски"),
    )

    private fun covers(name: String, fontScale: Float) {
        compose.setContent {
            FontScale(fontScale) {
                ChitalishteTheme(mode = ThemeMode.DARK) {
                    Column(
                        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Като в редовете на „Начало“ (BookRowCoverWidth), в каталога (50 dp) и на страницата на книгата (124 dp).
                        for (w in listOf(50, 72, 96)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                books.forEach { BookCover(it, width = w.dp, decorative = true) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            books.take(2).forEach { BookCover(it, width = 124.dp, decorative = true) }
                        }
                    }
                }
            }
        }
        shotRoot(name)
    }

    @Test fun coversEnFont15() = covers("w26-covers-en-font15", 1.5f)

    @Test fun coversEnFont2() = covers("w26-covers-en-font2", 2f)

    @Config(qualifiers = "bg-w360dp-h800dp-xhdpi")
    @Test fun coversBgFont15() = covers("w26-covers-bg-font15", 1.5f)

    // --- „Начало“ и „Контакти“ на английски ---

    private fun launch(fontScale: Float, mode: ThemeMode = ThemeMode.DARK, deepLink: String? = null): String {
        val s = MockWebServer()
        s.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "/data/news.json" -> MockResponse().setBody(TestResources.text("site-news.json"))
                "/rss.xml" -> MockResponse().setBody(TestResources.text("site-rss.xml"))
                "/javora/index.json" -> MockResponse().setBody(TestResources.text("site-index.json"))
                "/katalog.json" -> MockResponse().setBody(TestResources.text("katalog-sample.json"))
                "/data/app-messages.json" -> MockResponse().setBody("[]")
                else -> MockResponse().setResponseCode(404)
            }
        }
        s.start()
        server = s
        val base = s.url("/").toString().trimEnd('/')
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(
            ApplicationProvider.getApplicationContext(), config,
            FixedClock(Instant.parse("2026-11-29T10:00:00Z")), XorTestCipher(), OkHttpClient(),
        )
        val link = deepLink?.let { if (it.startsWith("/")) base + it else it }
        compose.setContent {
            FontScale(fontScale) {
                ChitalishteTheme(mode = mode) {
                    ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(link), showIntro = false)
                }
            }
        }
        return base
    }

    private fun waitFor(text: String) =
        compose.waitUntil(20_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun assertNoText(text: String) {
        val n = compose.onAllNodes(hasText(text, substring = true), useUnmergedTree = true).fetchSemanticsNodes().size
        assertTrue(n == 0, "„$text“ е на български в английския интерфейс ($n пъти)")
    }

    /** Висок прозорец — витрината, събитията и въртележката са на една снимка. */
    @Config(qualifiers = "en-w360dp-h2200dp-xhdpi")
    @Test fun homeEnglishFont15() {
        launch(1.5f)
        waitFor("Most requested")
        waitFor("Upcoming events")
        listOf("Най търсени", "ЧИТАЛИЩЕ", "БИБЛИОТЕКА", "НАРОДЕН ОБИЧАЙ", "СЪБИТИЕ", "СЪСТАВИ").forEach(::assertNoText)
        // Категорията във въртележката (EVENT, ENSEMBLES…) — цяла и при 1.5.
        listOf("EVENT", "ENSEMBLES", "COMMUNITY CENTRE").forEach { c ->
            if (compose.onAllNodes(hasText(c), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) assertNotCut(c)
        }
        shotScreen("w26-home-en-font15-dark")
    }

    @Config(qualifiers = "en-w360dp-h1400dp-xhdpi")
    @Test fun contactsEnglish() {
        launch(1f, ThemeMode.LIGHT, deepLink = "/kontakti")
        waitFor("Opening hours")
        // Вълна 31: таблица по дни — читалището и библиотеката (само сутрин) една до друга.
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription("community centre: 08:00 to 16:30", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription("Saturday — community centre: closed; library: closed", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        waitFor("COMMUNITY CENTRE")
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription("library: 08:00 to 12:00", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        shotScreen("w26-contacts-en")
    }
}
