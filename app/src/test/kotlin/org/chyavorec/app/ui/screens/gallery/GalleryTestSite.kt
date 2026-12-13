package org.chyavorec.app.ui.screens.gallery

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.network.ConnectivityChecker
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okio.Buffer
import java.io.ByteArrayOutputStream
import java.util.concurrent.ConcurrentHashMap

/**
 * Албумът „Фотодокументална изложба“ за тестовете на галерията: страницата в сайта с [COUNT] снимки
 * (`/g/<n>.png`) и самите снимки — цветни „фотографии“ с номер, хоризонтални и няколко вертикални,
 * за да се вижда пропорцията в прегледа.
 */
internal object GalleryTestSite {
    const val ALBUM = "Фотодокументална изложба"
    const val COUNT = 30
    const val PATH = "/fotodokumentalna-izlozhba"

    private val palette = listOf(
        0xFF5D4A3A, 0xFF7A1424, 0xFF2F5D50, 0xFF8C6A1C, 0xFF3B4A6B, 0xFF6B3B5A,
        0xFF4E6B2F, 0xFF9A4B2A, 0xFF2A4E6B, 0xFF5A5A5A,
    ).map { it.toInt() }

    fun title(n: Int) = "Снимка от изложбата № $n"

    /** Вертикална ли е снимка [n] (всяка четвърта). */
    fun portrait(n: Int) = n % 4 == 3

    fun html(): String {
        val imgs = (1..COUNT).joinToString("\n") { n ->
            val (w, h) = if (portrait(n)) 800 to 1000 else 1200 to 800
            """<figure><img src="/g/$n.png" alt="${title(n)}" width="$w" height="$h"></figure>"""
        }
        return """<html><head><title>$ALBUM</title></head><body><div id="hp" role="main"><div id="hp-inner">
            <h1>$ALBUM</h1><p>Снимки от историята на читалището и селото — от архива и от дарители.</p>
            $imgs
            </div></div></body></html>"""
    }

    private val cache = ConcurrentHashMap<Int, ByteArray>()

    /** Отговорът за адреса [path] (`/g/<n>.png`) или `null` — не е снимка от албума. */
    fun image(path: String): MockResponse? {
        val n = Regex("^/g/(\\d+)\\.png$").find(path)?.groupValues?.get(1)?.toIntOrNull() ?: return null
        val bytes = cache.getOrPut(n) { png(n) }
        return MockResponse().setHeader("Content-Type", "image/png").setBody(Buffer().write(bytes))
    }

    private fun png(n: Int): ByteArray {
        val (w, h) = if (portrait(n)) 400 to 500 else 600 to 400
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val base = palette[(n - 1) % palette.size]
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), Paint().apply {
            shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), base, 0xFFEDE3CC.toInt(), Shader.TileMode.CLAMP)
        })
        // „Хълм“ и „слънце“ — да се вижда, че снимката се отрязва и после разгръща цялата.
        c.drawCircle(w * 0.78f, h * 0.28f, h * 0.12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF2D27A.toInt() })
        c.drawOval(-w * 0.2f, h * 0.62f, w * 0.9f, h * 1.4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2B2118.toInt() })
        c.drawText("$n", w * 0.08f, h * 0.3f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt(); textSize = h * 0.22f; typeface = Typeface.DEFAULT_BOLD
        })
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        return out.toByteArray()
    }

    /** Coil с OkHttp към тестовия сървър (както LookScreenshotTest). */
    @OptIn(DelicateCoilApi::class)
    fun useImageLoader(app: Application) {
        val online = object : ConnectivityChecker {
            override fun isOnline(): Boolean = true
        }
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(app).components {
                add(OkHttpNetworkFetcherFactory(callFactory = { OkHttpClient() }, connectivityChecker = { online }))
            }.build(),
        )
    }

    @OptIn(DelicateCoilApi::class)
    fun resetImageLoader() = SingletonImageLoader.reset()
}
