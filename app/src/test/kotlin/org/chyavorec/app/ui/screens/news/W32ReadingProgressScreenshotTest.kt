package org.chyavorec.app.ui.screens.news

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer
import org.chyavorec.app.AppConfig
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.ChitalishteRoot
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.screens.site.SitePageScreen
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals

/**
 * Предложение 2 (вълна 32): „конецът“ на прочетеното под лентата със заглавието — в началото,
 * по средата и в края на статията (светла и тъмна тема, OLED, шрифт 1.3), кратка статия без него,
 * статията отдясно на списъка на таблет и страница от сайта в четеца. Снимки — клонът „screenshots“.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W32ReadingProgressScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private fun paragraphs(n: Int) = (1..n).joinToString("") { i ->
        "<p>Абзац $i. Читалището в Яворец събира хората от селото около книгите, песента и хорото. " +
            "Тази вечер библиотеката отвори врати за всички, които искат да чуят старите истории за селото и да научат нещо ново.</p>"
    }

    private val title = "Вечер на шевицата в читалището"

    /** Дълга статия със заглавна снимка и две снимки след текста (галерията — не се брои). */
    private val news = """[{"id":"n-long","title":"$title","date":"2026-09-20","category":"Събитие",
        "excerpt":"Вечер на народното изкуство.","content":"${paragraphs(14)}<p><img src=\"/g1.png\" alt=\"Хорото\"><img src=\"/g2.png\" alt=\"Песента\"></p>","cover":"/cover.png"},
        {"id":"n-short","title":"Кратко съобщение","date":"2026-09-19","category":"Библиотека",
        "excerpt":"Кратко.","content":"${paragraphs(2)}","cover":"/cover.png"}]"""

    /** Страница от сайта: история в много абзаци. */
    private val page = """<html><head><title>История на читалището</title></head><body><main>
        <h1>История на читалището</h1>${paragraphs(16)}</main></body></html>"""

    private fun png(from: Int, to: Int): Buffer {
        val bmp = Bitmap.createBitmap(640, 400, Bitmap.Config.ARGB_8888)
        val paint = Paint().apply { shader = LinearGradient(0f, 0f, 640f, 400f, from, to, Shader.TileMode.CLAMP) }
        Canvas(bmp).drawRect(0f, 0f, 640f, 400f, paint)
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        return Buffer().write(out.toByteArray())
    }

    private val images: Map<String, Buffer> by lazy {
        mapOf(
            "/cover.png" to png(0xFF6B1F2A.toInt(), 0xFFC9A84C.toInt()),
            "/g1.png" to png(0xFF2F5D50.toInt(), 0xFFEDE3CC.toInt()),
            "/g2.png" to png(0xFF3B4A6B.toInt(), 0xFFEDE3CC.toInt()),
        )
    }

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val path = request.path?.substringBefore('?')
                images[path]?.let { return MockResponse().setHeader("Content-Type", "image/png").setBody(it.clone()) }
                return when (path) {
                    "/data/news.json" -> MockResponse().setBody(news)
                    "/data/app-messages.json" -> MockResponse().setBody("[]")
                    "/istoriya" -> MockResponse().setHeader("Content-Type", "text/html; charset=utf-8").setBody(page)
                    else -> MockResponse().setResponseCode(404)
                }
            }
        }
        server.start()
    }

    @After fun stop() = server.shutdown()

    private fun container(): AppContainer {
        // С връзка — без лентата „Няма интернет връзка“ и със снимките.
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
        return AppContainer(
            ApplicationProvider.getApplicationContext(), config,
            FixedClock(Instant.parse("2026-09-26T10:00:00Z")), XorTestCipher(), OkHttpClient(),
        )
    }

    @Composable
    private fun Themed(mode: ThemeMode, style: ThemeStyle, fontScale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale)) {
            ChitalishteTheme(mode = mode, style = style, content = content)
        }
    }

    private fun launch(
        id: String? = "n-long",
        mode: ThemeMode = ThemeMode.LIGHT,
        style: ThemeStyle = ThemeStyle(),
        fontScale: Float = 1f,
        waitText: String = "Абзац 14",
    ) {
        val c = container()
        compose.setContent {
            Themed(mode, style, fontScale) {
                ChitalishteRoot(c, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(id?.let(DeepLinks::article)), showIntro = false)
            }
        }
        if (waitText.isNotEmpty()) waitFor(waitText)
        compose.waitForIdle()
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    /** Превъртаният текст (вертикално, с абзаците) — не списъкът до него на таблет. */
    private fun article(): SemanticsNodeInteraction =
        compose.onAllNodes(
            hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange) and
                hasAnyDescendant(hasText("Абзац 1.", substring = true)),
        ).onFirst()

    /** Превърта текста до [part] от цялото превъртане (0 — начало, 1 — край). */
    private fun scrollTo(part: Float) {
        val range = article().fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        val target = range.maxValue() * part
        article().performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, target - range.value()) }
        compose.waitForIdle()
    }

    private fun shot(name: String) {
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Конецът е декоративен: TalkBack не го вижда (няма лента за напредък, не се обявява). */
    private fun assertThreadIsSilent() {
        assertEquals(0, compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).fetchSemanticsNodes().count { node ->
            node.config[SemanticsProperties.ProgressBarRangeInfo] != ProgressBarRangeInfo.Indeterminate
        })
    }

    @Test fun articleTopLight() {
        launch()
        assertThreadIsSilent()
        shot("w32-article-progress-01-top-light")
    }

    @Test fun articleMidLight() {
        launch()
        scrollTo(0.5f)
        assertThreadIsSilent()
        shot("w32-article-progress-02-mid-light")
    }

    @Test fun articleEndLight() {
        launch()
        scrollTo(1f)
        shot("w32-article-progress-03-end-light")
    }

    @Test fun articleTopDark() {
        launch(mode = ThemeMode.DARK)
        shot("w32-article-progress-04-top-dark")
    }

    @Test fun articleMidDark() {
        launch(mode = ThemeMode.DARK)
        scrollTo(0.5f)
        shot("w32-article-progress-05-mid-dark")
    }

    @Test fun articleEndDark() {
        launch(mode = ThemeMode.DARK)
        scrollTo(1f)
        shot("w32-article-progress-06-end-dark")
    }

    @Test fun articleMidOled() {
        launch(mode = ThemeMode.DARK, style = ThemeStyle(oledBlack = true))
        scrollTo(0.5f)
        shot("w32-article-progress-07-mid-oled")
    }

    @Test fun articleMidLargeFont() {
        launch(fontScale = 1.3f)
        scrollTo(0.5f)
        shot("w32-article-progress-08-mid-font13")
    }

    /** Кратка статия (под ~1.5 екрана) — без конеца. */
    @Test fun shortArticleHasNoThread() {
        launch(id = "n-short", waitText = "Абзац 2")
        shot("w32-article-progress-09-short")
    }

    /** Таблет: статията отдясно на списъка — конецът е горе в нейния панел. */
    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun tabletPane() {
        launch(id = null, waitText = "")
        val newsTab = hasText("Новини") and isSelectable()
        compose.waitUntil(15_000) { compose.onAllNodes(newsTab).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(newsTab).onFirst().performClick()
        val card = hasText(title) and hasClickAction()
        compose.waitUntil(15_000) { compose.onAllNodes(card).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(card).onFirst().performClick()
        waitFor("Абзац 14")
        compose.waitForIdle()
        scrollTo(0.4f)
        shot("w32-article-progress-10-tablet")
    }

    private fun sitePage(mode: ThemeMode) {
        val c = container()
        val url = server.url("/istoriya").toString()
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides c) {
                Themed(mode, ThemeStyle(), 1f) {
                    SitePageScreen(url, "История на читалището", onBack = {}, navigate = {}, openLink = {})
                }
            }
        }
        waitFor("Абзац 16")
        compose.waitForIdle()
    }

    /** Страница от сайта в четеца (списък) — същият конец по текста ѝ. */
    @Test fun sitePageMidLight() {
        sitePage(ThemeMode.LIGHT)
        compose.onAllNodes(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).onFirst()
            .performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 1800f) }
        compose.waitForIdle()
        shot("w32-article-progress-11-page-light")
    }

    @Test fun sitePageMidDark() {
        sitePage(ThemeMode.DARK)
        compose.onAllNodes(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).onFirst()
            .performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 3600f) }
        compose.waitForIdle()
        shot("w32-article-progress-12-page-dark")
    }
}
