package org.chyavorec.app.ui.screens.site

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToKeyAction
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.annotation.ExperimentalCoilApi
import coil3.network.ConnectivityChecker
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import okhttp3.mockwebserver.MockResponse
import okio.Buffer
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.captureScreen
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.chyavorec.domain.about.StoryPage
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Предложение 8 (вълна 32): „За читалището“ като един разказ — от РЕАЛНИТЕ страници на сайта
 * (копията в тестовете на `shared`, `story-*.html`), със снимки (тестови „фотографии“ на адресите
 * от страниците). Целият разказ на висок прозорец (за преглед), началото на телефон, тъмна тема,
 * едър шрифт, таблет; без връзка и без кеш — обичайната грешка; спрян сайт — „в ремонт“.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class AboutStoryScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val navigated = mutableListOf<String>()

    private val pages = mapOf(
        StoryPage.ABOUT to "story-about.html",
        StoryPage.HISTORY to "story-history.html",
        StoryPage.EXHIBITION to "story-izlozhba.html",
        StoryPage.FOLKLORE to "story-folklorna-grupa.html",
        StoryPage.ENSEMBLE to "story-yavorski-hlapeta.html",
        StoryPage.DANCE to "story-tancov-klub.html",
        StoryPage.CLUBS to "story-klubove.html",
        StoryPage.PROJECTS to "story-proekti.html",
    )

    /** Копията на страниците са в ресурсите на тестовете на `shared` (един източник за двата модула). */
    private fun html(name: String): String =
        listOf(File("../shared/src/test/resources", name), File("shared/src/test/resources", name)).first { it.isFile }.readText()

    @OptIn(DelicateCoilApi::class)
    @After fun tearDown() {
        SingletonImageLoader.reset()
        runCatching { backend.shutdown() }
    }

    private enum class Site { ONLINE, OFFLINE, STOPPED }

    private fun render(mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f, site: Site = Site.ONLINE) {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        val images = HashSet<String>()
        for ((p, file) in pages) {
            val text = html(file)
            backend.routes[p.path] = {
                MockResponse().setHeader("Content-Type", "text/html; charset=utf-8").setBody(text)
            }
            Regex("""src="(/(?:assets|pictures)/[^"]+)"""").findAll(text).forEach { images += it.groupValues[1] }
        }
        images.forEach { path -> backend.routes[path] = { photo(path) } }
        if (site == Site.STOPPED) backend.json("/data/maintenance.json", """{"siteOff": true, "pagesOff": []}""")
        useImageLoader()
        val container = backend.container(app, FixedClock(Instant.parse("2026-12-16T08:00:00Z")))
        app.container = container
        // Без връзка: сървърът го няма (връзката се отказва веднага — „Няма връзка“, не грешка на сайта).
        if (site == Site.OFFLINE) backend.shutdown()
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalAppContainer provides container, LocalDensity provides Density(d.density, fontScale)) {
                ChitalishteTheme(mode = mode) {
                    AboutChitalishteScreen(onBack = {}, navigate = { navigated += it }, openLink = {})
                }
            }
        }
    }

    /** Coil през клиента на тестовия сървър (той има доверие на сертификата му). */
    @OptIn(DelicateCoilApi::class, ExperimentalCoilApi::class)
    private fun useImageLoader() {
        val online = object : ConnectivityChecker {
            override fun isOnline(): Boolean = true
        }
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(app).components {
                add(OkHttpNetworkFetcherFactory(callFactory = { backend.client }, connectivityChecker = { online }))
            }.build(),
        )
    }

    private val tones = listOf(0xFF5D4A3A, 0xFF7A1424, 0xFF2F5D50, 0xFF8C6A1C, 0xFF3B4A6B, 0xFF6B3B5A, 0xFF4E6B2F, 0xFF9A4B2A).map { it.toInt() }

    /** Тестова „фотография“ за адреса [path]: топъл градиент, „слънце“ и „хълм“ — различна за всеки адрес. */
    private fun photo(path: String): MockResponse {
        val n = Math.floorMod(path.hashCode(), tones.size)
        val (w, h) = 640 to 420
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), Paint().apply {
            shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), tones[n], 0xFFEDE3CC.toInt(), Shader.TileMode.CLAMP)
        })
        c.drawCircle(w * (0.55f + n * 0.04f), h * 0.3f, h * 0.11f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF2D27A.toInt() })
        c.drawOval(-w * 0.2f, h * 0.6f, w * 0.95f, h * 1.4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2B2118.toInt() })
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        return MockResponse().setHeader("Content-Type", "image/png").setBody(Buffer().write(out.toByteArray()))
    }

    private fun waitFor(text: String) =
        compose.waitUntil(20_000) { compose.onAllNodes(hasText(text, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        // Снимките идват от тестовия сървър в реално време.
        Thread.sleep(1_500)
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun headings(): List<String> =
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading), useUnmergedTree = true)
            .fetchSemanticsNodes().map { n -> n.config.getOrElse(SemanticsProperties.Text) { emptyList() }.joinToString(" ") }

    private fun described(text: String) = compose.onAllNodes(
        SemanticsMatcher("contentDescription = $text") { n -> n.config.getOrElse(SemanticsProperties.ContentDescription) { emptyList() }.contains(text) },
        useUnmergedTree = true,
    ).fetchSemanticsNodes().isNotEmpty()

    private fun list() = compose.onAllNodes(hasScrollToKeyAction()).onFirst()

    /** Раздел [key] от разказа (LazyColumn — съставя само видимото): превъртане до него. */
    private fun scrollTo(key: String) {
        list().performScrollToKey(key)
        compose.waitForIdle()
    }

    /** Всички раздели са там (превъртане до всеки), после — обратно в началото. */
    private fun allSections() {
        waitFor("пазител на образованието")
        for (key in listOf("history", "archive", "groups", "clubs", "achievements", "projects", "join")) scrollTo(key)
        list().performScrollToIndex(0)
        compose.waitForIdle()
    }

    /** Висок прозорец (mdpi — по-малка снимка): целият разказ на една снимка; заглавките и описанията на снимките. */
    @Config(qualifiers = "bg-w411dp-h9000dp-mdpi")
    @Test fun wholeStoryLight() {
        render()
        allSections()
        waitFor("Стани част от нашата общност")
        val h = headings()
        for (t in listOf("За читалището", "Пътят ни през годините", "Групи и състави", "Клубове и кръжоци", "С какво се гордеем", "Реализирани проекти")) {
            assertTrue(h.any { it == t }, "заглавка „$t“: $h")
        }
        assertTrue(h.any { it.contains("Фолклорна група „Явор“") }, h.toString())
        // Описанията на снимките — от alt в сайта.
        assertTrue(described("Историческа снимка на читалището"))
        assertTrue(described("Фолклорна група Явор — групова снимка"))
        assertTrue(described("Дигитален клуб"))
        shot("w32-about-story-light")
    }

    @Config(qualifiers = "bg-w411dp-h9000dp-mdpi")
    @Test fun wholeStoryDark() {
        render(ThemeMode.DARK)
        allSections()
        shot("w32-about-story-dark")
    }

    /** Началото, както се отваря на телефон: голямото заглавие, сградата с името, уводът. */
    @Test fun phoneTop() {
        render()
        waitFor("пазител на образованието")
        shot("w32-about-phone-light")
    }

    @Test fun phoneTopDark() {
        render(ThemeMode.DARK)
        waitFor("пазител на образованието")
        shot("w32-about-phone-dark")
    }

    /** На телефон, превъртяно до групите: картите със снимка, завеса и заглавие. */
    @Test fun phoneGroups() {
        render()
        allSections()
        scrollTo("groups")
        shot("w32-about-phone-groups")
    }

    /** Едър шрифт (1.5): малката лента, текстът над снимката расте с шрифта. */
    @Config(qualifiers = "bg-w411dp-h13000dp-mdpi")
    @Test fun largeFont() {
        render(fontScale = 1.5f)
        allSections()
        shot("w32-about-story-font15")
    }

    @Test fun phoneFont2() {
        render(fontScale = 2f)
        waitFor("пазител на образованието")
        shot("w32-about-phone-font2")
    }

    /** Таблет: картите по две, текстът — в колона за четене. */
    @Config(qualifiers = "bg-w840dp-h6000dp-mdpi")
    @Test fun tablet() {
        render()
        allSections()
        shot("w32-about-story-tablet")
    }

    /** Докосване на група — страницата ѝ от сайта (същият кеш); „Цялата лента на времето“ — екранът на лентата. */
    @Test fun cardsOpenTheirPages() {
        render()
        waitFor("пазител на образованието")
        scrollTo("groups")
        compose.onAllNodes(hasText("Фолклорна група „Явор“", substring = true) and hasClickAction()).onFirst().performClick()
        scrollTo("history")
        compose.onAllNodes(hasText("Цялата лента на времето") and hasClickAction()).onFirst().performScrollTo().performClick()
        scrollTo("join")
        compose.onAllNodes(hasText("Стани член") and hasClickAction()).onFirst().performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(Routes.page(StoryPage.FOLKLORE.url(backend.base), "Фолклорна група „Явор“"), navigated[0])
        assertEquals(listOf(Routes.TIMELINE, Routes.JOIN), navigated.drop(1))
    }

    /** Без връзка и без кеш — обичайната грешка „Няма връзка“ (с „Опитай отново“). */
    @Test fun offlineWithoutCache() {
        render(site = Site.OFFLINE)
        waitFor("Няма връзка")
        shot("w32-about-offline")
    }

    /** Спрян сайт (админ панелът) — „в ремонт“, без старото съдържание. */
    @Test fun stoppedSite() {
        render(site = Site.STOPPED)
        waitFor("В ремонт")
        shot("w32-about-maintenance")
    }
}
