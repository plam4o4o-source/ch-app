package org.chyavorec.app.ui.screens.home

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer
import org.chyavorec.app.AppConfig
import org.chyavorec.app.TestResources
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.ChitalishteRoot
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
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
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * „Начало“ на таблет и телефон с плакат (едри надписи горе и долу, като истинските плакати на
 * читалището): на таблет (изправен и легнал) плакатът във въртележката е цял — върху размития фон
 * от себе си; легнал таблет — две колони (въртележката и до нея събитията и бързите действия);
 * телефонът — както досега. Снимките отиват в app/build/reports/screenshots/ (клон „screenshots“).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class)
class HomeTabletScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val posterRequests = AtomicInteger()

    @OptIn(DelicateCoilApi::class)
    @Before fun start() {
        val poster = poster()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val path = request.path?.substringBefore('?').orEmpty()
                if (path.startsWith("/assets/uploads/")) {
                    posterRequests.incrementAndGet()
                    return MockResponse().setHeader("Content-Type", "image/png").setBody(Buffer().write(poster))
                }
                return when (path) {
                    "/data/news.json" -> MockResponse().setBody(TestResources.text("site-news.json"))
                    "/rss.xml" -> MockResponse().setBody(TestResources.text("site-rss.xml"))
                    "/javora/index.json" -> MockResponse().setBody(TestResources.text("site-index.json"))
                    "/katalog.json" -> MockResponse().setBody(TestResources.text("katalog-sample.json"))
                    "/api/calendar" -> MockResponse().setBody("""{"date":"2026-9-26","line":"Преставяне на св. апостол и евангелист **Йоан Богослов**"}""")
                    "/data/app-messages.json" -> MockResponse().setBody("[]")
                    else -> MockResponse().setResponseCode(404)
                }
            }
        }
        server.start()
        val app = ApplicationProvider.getApplicationContext<Application>()
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(app).components { add(OkHttpNetworkFetcherFactory(callFactory = { OkHttpClient() })) }.build(),
        )
        val cm = app.getSystemService(ConnectivityManager::class.java)
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
    }

    @OptIn(DelicateCoilApi::class)
    @After fun stop() {
        SingletonImageLoader.reset()
        server.shutdown()
    }

    /** Изправен плакат 600 × 800 с надписи до горния и долния ръб — изрязан по картата, би ги загубил. */
    private fun poster(): ByteArray {
        val w = 600
        val h = 800
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val bg = Paint().apply { shader = LinearGradient(0f, 0f, 0f, h.toFloat(), 0xFF7A1F2B.toInt(), 0xFF2A1512.toInt(), Shader.TileMode.CLAMP) }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF3E6C4.toInt(); textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        text.textSize = 96f
        c.drawText("СЪБОР", w / 2f, 110f, text)
        c.drawText("2026", w / 2f, 210f, text)
        val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFC9A44C.toInt(); style = Paint.Style.STROKE; strokeWidth = 10f }
        c.drawCircle(w / 2f, h / 2f + 20f, 150f, gold)
        text.textSize = 46f
        c.drawText("30 АВГУСТ · ЯВОРЕЦ", w / 2f, h - 40f, text)
        return ByteArrayOutputStream().also { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
    }

    private fun launch() {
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
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(null), showIntro = false)
            }
        }
        compose.waitUntil(15_000) { compose.onAllNodes(hasText("45-ти", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        // Плакатът е изтеглен и декодиран (Coil — извън главната нишка).
        compose.waitUntil(15_000) { compose.waitForIdle(); posterRequests.get() > 0 }
        repeat(10) {
            Thread.sleep(100)
            compose.mainClock.advanceTimeBy(200)
            compose.waitForIdle()
        }
    }

    private fun shown(text: String) {
        compose.waitForIdle()
        val nodes = compose.onAllNodes(hasText(text, substring = true))
        val count = nodes.fetchSemanticsNodes().size
        val visible = (0 until count).any { runCatching { nodes[it].assertIsDisplayed() }.isSuccess }
        if (!visible) throw AssertionError("„$text“ не се вижда на екрана ($count съвпадения в дървото)")
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun tabletLandscapeHasTwoColumnsAndWholePoster() {
        launch()
        // До въртележката (на един екран с нея): събитията и бързите действия.
        shown("Предстоящи събития")
        shown("Контакти")
        shot("w26-home-tablet-landscape")
    }

    @Config(qualifiers = "bg-w800dp-h1280dp-port-hdpi")
    @Test fun tabletPortraitShowsTheWholePoster() {
        launch()
        shown("Контакти")
        shot("w26-home-tablet-portrait")
    }

    @Config(qualifiers = "bg-w411dp-h891dp-xhdpi")
    @Test fun phoneStaysAsBefore() {
        launch()
        shot("w26-home-phone")
    }

    @Test fun layoutFollowsTheWindow() {
        // Телефон изправен и хоризонтално — както досега.
        assertEquals(HomeLayout.PHONE, homeLayout(411.dp, 891.dp))
        assertEquals(HomeLayout.PHONE, homeLayout(891.dp, 411.dp))
        assertEquals(HomeLayout.PHONE, homeLayout(360.dp, 640.dp))
        // Таблет изправен, таблет в половин екран — една колона, но цели плакати.
        assertEquals(HomeLayout.TABLET, homeLayout(800.dp, 1280.dp))
        assertEquals(HomeLayout.TABLET, homeLayout(640.dp, 800.dp))
        // Таблет легнал, Chromebook, разгънат сгъваем — две колони (прагът на панелите „списък и детайл“).
        assertEquals(HomeLayout.SPLIT, homeLayout(1200.dp, 800.dp))
        assertEquals(HomeLayout.SPLIT, homeLayout(1920.dp, 1080.dp))
        assertEquals(HomeLayout.SPLIT, homeLayout(841.dp, 701.dp))
    }

    @Test fun splitHeroIsAboutHalfTheWindow() {
        val h = heroSplitHeight(800.dp)
        assertTrue(h in 400.dp..460.dp, "$h")
        assertEquals(300.dp, heroSplitHeight(480.dp))
        assertEquals(560.dp, heroSplitHeight(1400.dp))
    }
}
