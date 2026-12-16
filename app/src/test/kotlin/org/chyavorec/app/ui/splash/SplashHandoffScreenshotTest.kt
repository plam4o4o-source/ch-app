package org.chyavorec.app.ui.splash

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.app.AppConfig
import org.chyavorec.app.R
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
import java.io.File
import java.time.Duration
import java.time.Instant
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.assertTrue

/**
 * Полетът на логото от splash екрана към заглавката на истинското „Начало“ (кадри 0, ¼, ½, ¾ и
 * края — w32-splash-flight-*.png) и кацането: летящата емблема в края спрямо истинското лого след
 * смяната (w32-splash-landing-*.png: преди | след | разлика, увеличено) — трябва да съвпадат.
 *
 * Системният splash екран не се рисува в Robolectric — тук е заместен със същото: фонът от темата,
 * бордо кръг от 160 dp и медальонът (ic_launcher_foreground) като 240 dp платно в средата.
 * Истинските кадри (Android 12+ и core-splashscreen под 12) — само на устройство/емулатор.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class SplashHandoffScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val target = SplashLogoTarget()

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

    private fun launch(mode: ThemeMode, fontScale: Float = 1f) {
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
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = fontScale)) {
                ChitalishteTheme(mode = mode) {
                    CompositionLocalProvider(LocalSplashLogoTarget provides target) {
                        ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(null), showIntro = false)
                    }
                }
            }
        }
        compose.waitUntil(15_000) { compose.onAllNodes(hasText("45-ти", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        compose.waitUntil(5_000) { target.bounds != null }
        compose.waitForIdle()
    }

    private fun idle(ms: Long = 50L) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
        compose.waitForIdle()
    }

    /** Заместителят на системния splash: фон от темата, бордо кръг 160 dp и медальонът (240 dp платно). */
    private fun standInSplash(dark: Boolean): Pair<View, View> {
        val activity = compose.activity
        val density = activity.resources.displayMetrics.density
        val decor = activity.window.decorView as ViewGroup
        val splash = FrameLayout(activity).apply {
            setBackgroundColor(ContextCompat.getColor(activity, if (dark) R.color.brand_ink else R.color.brand_cream))
        }
        val viewPx = (160 * density).roundToInt()
        val canvasPx = 240 * density
        val icon = ImageView(activity).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(ContextCompat.getColor(activity, R.color.brand_burgundy))
            }
            val medallion = ContextCompat.getDrawable(activity, R.drawable.ic_launcher_foreground)!!
            setImageDrawable(medallion)
            scaleType = ImageView.ScaleType.MATRIX
            imageMatrix = Matrix().apply {
                val s = canvasPx / medallion.intrinsicWidth
                setScale(s, s)
                postTranslate((viewPx - canvasPx) / 2f, (viewPx - canvasPx) / 2f)
            }
        }
        splash.addView(icon, FrameLayout.LayoutParams(viewPx, viewPx, Gravity.CENTER))
        decor.addView(splash, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        idle()
        return splash to icon
    }

    private fun capture(): Bitmap = compose.onRoot().captureToImage().asAndroidBitmap()

    private fun save(bmp: Bitmap, name: String) =
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }

    /** Кадри от полета едно до друго (наполовина) и кацането; кацането трябва да е незабележимо. */
    private fun flight(name: String, dark: Boolean) {
        val activity = compose.activity
        val decor = activity.window.decorView as ViewGroup
        val (splash, icon) = standInSplash(dark)
        val loc = IntArray(2).also(icon::getLocationInWindow)
        val from = SplashHandoffPlan.iconDisc(
            loc[0].toFloat(), loc[1].toFloat(), icon.width.toFloat(), icon.height.toFloat(), activity.resources.displayMetrics.density,
        )!!
        val to = target.bounds!!
        val flight = SplashFlight.create(decor, splash, icon, from, to)
        target.covering = true
        val frames = listOf(0f, 0.25f, 0.5f, 0.75f, 1f).map { p ->
            flight.show(p)
            idle()
            capture()
        }
        val gap = 12
        val w = frames[0].width / 2
        val h = frames[0].height / 2
        val strip = Bitmap.createBitmap(frames.size * w + (frames.size - 1) * gap, h, Bitmap.Config.ARGB_8888)
        Canvas(strip).apply {
            drawColor(android.graphics.Color.rgb(60, 60, 60))
            val paint = Paint(Paint.FILTER_BITMAP_FLAG)
            frames.forEachIndexed { i, f -> drawBitmap(f, null, Rect(i * (w + gap), 0, i * (w + gap) + w, h), paint) }
        }
        save(strip, "w32-splash-flight-$name")

        // Кацане: летящата емблема (истинската е скрита) спрямо истинското лого без нея.
        val before = frames.last()
        flight.land(target) { (splash.parent as? ViewGroup)?.removeView(splash) }
        idle(100L)
        val after = capture()
        assertTrue(flight.emblem.parent == null, "летящата емблема не е махната")

        // Снимката е на корена на Compose — границите на логото са в прозореца.
        val root = compose.onRoot().fetchSemanticsNode().boundsInWindow
        val margin = 6
        val left = (to.left - root.left).roundToInt() - margin
        val top = (to.top - root.top).roundToInt() - margin
        val size = to.width.roundToInt() + 2 * margin
        var differing = 0
        val zoom = 4
        val cmp = Bitmap.createBitmap(3 * size * zoom + 2 * gap, size * zoom, Bitmap.Config.ARGB_8888)
        Canvas(cmp).drawColor(android.graphics.Color.rgb(60, 60, 60))
        for (y in 0 until size) for (x in 0 until size) {
            val a = before.getPixel(left + x, top + y)
            val b = after.getPixel(left + x, top + y)
            val diff = maxOf(
                abs(android.graphics.Color.red(a) - android.graphics.Color.red(b)),
                abs(android.graphics.Color.green(a) - android.graphics.Color.green(b)),
                abs(android.graphics.Color.blue(a) - android.graphics.Color.blue(b)),
            )
            if (diff > 32) differing++
            val marker = if (diff > 32) android.graphics.Color.RED else android.graphics.Color.argb(255, 255 - diff * 4, 255 - diff * 4, 255 - diff * 4)
            for (dy in 0 until zoom) for (dx in 0 until zoom) {
                cmp.setPixel(x * zoom + dx, y * zoom + dy, a)
                cmp.setPixel(size * zoom + gap + x * zoom + dx, y * zoom + dy, b)
                cmp.setPixel(2 * (size * zoom + gap) + x * zoom + dx, y * zoom + dy, marker)
            }
        }
        save(cmp, "w32-splash-landing-$name")
        val share = differing.toFloat() / (size * size)
        assertTrue(share < 0.02f, "кацането се вижда: ${"%.1f".format(share * 100)}% от пикселите се различават")
    }

    @Test fun lightPhone() {
        launch(ThemeMode.LIGHT)
        flight("light", dark = false)
    }

    @Test fun darkPhone() {
        launch(ThemeMode.DARK)
        flight("dark", dark = true)
    }

    @Test fun largeFontPhone() {
        launch(ThemeMode.LIGHT, fontScale = 1.3f)
        flight("large-font", dark = false)
    }

    @Test @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    fun tablet() {
        launch(ThemeMode.LIGHT)
        flight("tablet", dark = false)
    }
}
