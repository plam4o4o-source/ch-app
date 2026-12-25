package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.View
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
import org.chyavorec.app.ui.theme.ChitalishteTheme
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
import java.io.File
import java.time.Instant
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.assertTrue

/**
 * Отстъпите на прозореца (системните ленти, изрязването за камерата, клавиатурата) — подадени на
 * Compose както от системата: списъкът на всеки раздел стига до долната лента (без празна ивица
 * с височината на системната навигация), страничната лента и заглавките не са под изрязването, а
 * „Търсене“ свършва над клавиатурата. Снимките — до тези на останалите тестове (build/reports/screenshots).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class InsetsScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private lateinit var view: View

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "/data/news.json" -> MockResponse().setBody(TestResources.text("site-news.json"))
                "/rss.xml" -> MockResponse().setBody(TestResources.text("site-rss.xml"))
                "/javora/index.json" -> MockResponse().setBody(TestResources.text("site-index.json"))
                "/katalog.json" -> MockResponse().setBody(TestResources.text("katalog-sample.json"))
                "/data/app-messages.json" -> MockResponse().setBody("[]")
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
    }

    @After fun stop() = server.shutdown()

    private fun launch() {
        // С потвърден интернет: иначе над долната лента е и лентата „Няма интернет връзка“.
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
            view = LocalView.current
            ChitalishteTheme {
                ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(null), showIntro = false)
            }
        }
    }

    private val density get() = view.resources.displayMetrics.density
    private fun px(dp: Int): Int = (dp * density).roundToInt()

    /** Отстъпите (в dp), както ги праща системата на изгледа на Compose. */
    private fun insets(
        status: Int = 24, navBottom: Int = 0, navLeft: Int = 0, navRight: Int = 0,
        cutoutLeft: Int = 0, cutoutRight: Int = 0, ime: Int = 0,
    ) {
        val value = WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, px(status), 0, 0))
            .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(px(navLeft), 0, px(navRight), px(navBottom)))
            .setInsets(WindowInsetsCompat.Type.displayCutout(), Insets.of(px(cutoutLeft), 0, px(cutoutRight), 0))
            .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, px(ime)))
            .setVisible(WindowInsetsCompat.Type.ime(), ime > 0)
            .build()
        compose.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(view, value) }
        settle()
    }

    private fun settle() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun tabNode(label: String) = compose.onAllNodes(hasText(label) and isSelectable())

    private fun tab(label: String) {
        compose.waitUntil(10_000) { tabNode(label).fetchSemanticsNodes().isNotEmpty() }
        tabNode(label).onFirst().performClick()
        settle()
    }

    private fun bounds(nodes: androidx.compose.ui.test.SemanticsNodeInteractionCollection): Rect =
        nodes.fetchSemanticsNodes().first().boundsInRoot

    /** Долният ръб на превъртащия се списък на екрана (най-долният, ако са няколко). */
    private fun listBottom(): Float {
        val matcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)
        compose.waitUntil(15_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
        // Без списъците извън екрана (напр. съседна страница на сегментите, изнесена под него).
        val height = rootHeight
        return compose.onAllNodes(matcher).fetchSemanticsNodes().map { it.boundsInRoot }
            .filter { it.bottom <= height + 1f && it.height > 0f }
            .maxOf { it.bottom }
    }

    private val rootHeight: Float get() = compose.onRoot().fetchSemanticsNode().size.height.toFloat()

    private fun shot(name: String) {
        settle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /**
     * Горният ръб на долната лента (редът с разделите — selectableGroup). Най-долният: сегментите
     * „Новини | Календар“ горе също са група с „Новини“.
     */
    private fun barTop(label: String): Float =
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup) and hasAnyDescendant(hasText(label) and isSelectable()))
            .fetchSemanticsNodes().maxOf { it.boundsInRoot.top }

    /** Празното между долния ръб на списъка на раздела [label] и долната лента (px). */
    private fun measureGap(label: String): Float {
        tab(label)
        val gap = barTop(label) - listBottom()
        println("insets: „$label“ gap=${gap.roundToInt()} px (${(gap / density).roundToInt()} dp)")
        if (gap > px(SLACK_DP)) {
            // Какво има в празното (за диагностика при неуспех).
            val bottom = listBottom()
            val top = barTop(label)
            compose.onAllNodes(SemanticsMatcher("всички") { true }, useUnmergedTree = true).fetchSemanticsNodes()
                .filter { it.boundsInRoot.bottom > bottom + 1 && it.boundsInRoot.top < top - 1 }
                .forEach { println("insets:   между: ${it.boundsInRoot} ${it.config}") }
        }
        return gap
    }

    /**
     * Списъкът на раздела [label] стига до горния ръб на долната лента. Допуск [SLACK_DP] — за
     * собствени дребни отстъпи на екраните; двойният отстъп на навигацията е поне 20 dp.
     */
    private fun assertListReachesBar(label: String) {
        if (label in underBar) return assertListPassesUnderBar(label)
        val gap = measureGap(label)
        assertTrue(gap >= -1f && gap <= px(SLACK_DP), "„$label“: между списъка и долната лента остават ${gap.roundToInt()} px (${(gap / density).roundToInt()} dp)")
    }

    /**
     * Каталогът и новините минават под скриващата се лента (виж BottomBarAutoHide) — до долния край на
     * прозореца, без празна ивица; последният им ред отстъпва от нея (W42BottomBarScreenshotTest).
     */
    private fun assertListPassesUnderBar(label: String) {
        tab(label)
        val gap = rootHeight - listBottom()
        assertTrue(gap >= -1f && gap <= px(SLACK_DP), "„$label“: списъкът свършва ${(gap / density).roundToInt()} dp над края на прозореца")
    }

    private companion object {
        val underBar = setOf("Каталог", "Новини")
        const val SLACK_DP = 8
    }

    private val tabs = listOf("Каталог", "Моето", "Новини", "Още")

    /** Началото и каталогът — заредени (списъкът на каталога е самият той, не скелетът му). */
    private fun ready() {
        waitFor("45-ти")
        tab("Каталог")
        waitFor("Ох...")
        tab("Начало")
    }

    // --- Телефон, изправен: системна навигация с три бутона (48 dp) и с жестове (~20 dp) ---

    @Test fun phoneThreeButtonListsReachBottomBar() {
        launch()
        ready()
        insets(navBottom = 48)
        // „Начало“ е без Scaffold — и досега стигаше до лентата; да остане така.
        assertListReachesBar("Начало")
        shot("w30-insets-3button-home")
        assertListReachesBar("Каталог")
        shot("w30-insets-3button-catalog")
        assertListReachesBar("Моето")
        shot("w30-insets-3button-my")
        assertListReachesBar("Новини")
        shot("w30-insets-3button-news")
        assertListReachesBar("Още")
        shot("w30-insets-3button-more")
    }

    @Test fun phoneGestureListsReachBottomBar() {
        launch()
        ready()
        insets(navBottom = 20)
        (listOf("Начало") + tabs).forEach(::assertListReachesBar)
        shot("w30-insets-gesture-more")
    }

    // --- Таблет: странична лента (без долна) — списъкът свършва над системната навигация ---

    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun tabletRailListsEndAboveNavigation() {
        launch()
        ready()
        insets(navBottom = 48)
        tabs.forEach { label ->
            tab(label)
            val gap = rootHeight - px(48) - listBottom()
            assertTrue(gap >= -1f && gap <= px(SLACK_DP), "„$label“ (таблет): списъкът свършва ${gap.roundToInt()} px над системната навигация")
        }
        tab("Каталог")
        shot("w30-insets-tablet-catalog")
    }

    // --- Телефон, легнал: изрязването за камерата отляво, навигацията (3 бутона) отдясно ---

    @Config(qualifiers = "bg-w891dp-h411dp-land-xxhdpi")
    @Test fun landscapeCutoutRailAndHeaders() {
        launch()
        waitFor("45-ти")
        tab("Още")
        val heading = { compose.onAllNodes(isHeading() and hasText("Още")) }
        insets(navRight = 48)
        val plainLeft = bounds(heading()).left
        insets(navRight = 48, cutoutLeft = 32)
        // Страничната лента отстъпва от изрязването (иконите ѝ не са под камерата)…
        val railItem = bounds(tabNode("Още"))
        assertTrue(railItem.left >= px(32) - 1, "разделът в страничната лента е под изрязването: left=${railItem.left}")
        // …а заглавката до нея не прибавя същия отстъп втори път.
        val shift = bounds(heading()).left - plainLeft
        assertTrue(abs(shift - px(32)) <= 1f, "заглавието на раздела се измести с ${(shift / density).roundToInt()} dp (очаквани 32)")
        shot("w30-insets-landscape-cutout-more")
        // „Търсене“ (без страничната лента): „Назад“ в заглавката — встрани от изрязването.
        compose.onAllNodes(hasContentDescription("Търсене") and hasClickAction()).onFirst().performClick()
        settle()
        insets(navRight = 48, cutoutLeft = 32)
        val back = bounds(compose.onAllNodes(hasContentDescription("Назад") and hasClickAction()))
        assertTrue(back.left >= px(32) - 1, "„Назад“ в „Търсене“ е под изрязването: left=${back.left}")
        shot("w30-insets-landscape-cutout-search")
    }

    // --- „Търсене“ с отворена клавиатура: списъкът свършва над нея ---

    @Test fun searchEndsAboveKeyboard() {
        launch()
        waitFor("45-ти")
        tab("Още")
        compose.onAllNodes(hasContentDescription("Търсене") and hasClickAction()).onFirst().performClick()
        settle()
        insets(navBottom = 48, ime = 320)
        val gap = rootHeight - px(320) - listBottom()
        assertTrue(gap >= -1f && gap <= px(SLACK_DP), "„Търсене“: списъкът свършва ${gap.roundToInt()} px от горния ръб на клавиатурата (отрицателно — под нея)")
        shot("w30-insets-search-keyboard")
    }
}
