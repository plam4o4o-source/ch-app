package org.chyavorec.app.widget

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.util.SizeF
import android.view.View
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.theme.ThemePalette
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.roundToInt
import kotlin.test.assertNotEquals

/**
 * Вълна 32 „palette“: уиджетът „Книга на деня“ с палитра „Нощ“ — генерираната корица е от
 * тоновете на палитрата (тъмносиньо, виолетово…), рамката на уиджета остава фирмената.
 * До него за сравнение — същата книга в „Яворец“. Светла и тъмна (+night) тема.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w360dp-h640dp-xxhdpi", sdk = [30])
class W32NightWidgetScreenshotTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val density get() = app.resources.displayMetrics.density
    private val book = BookPick(1, "Под игото", "Иван Вазов", udcSection = 8)

    private fun dp(v: Int) = (v * density).roundToInt()

    private fun draw(canvas: Canvas, views: RemoteViews, xDp: Int, yDp: Int, wDp: Int, hDp: Int) {
        val v = views.apply(app, FrameLayout(app))
        v.measure(View.MeasureSpec.makeMeasureSpec(dp(wDp), View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(dp(hDp), View.MeasureSpec.EXACTLY))
        v.layout(0, 0, dp(wDp), dp(hDp))
        canvas.save()
        canvas.translate(dp(xDp).toFloat(), dp(yDp).toFloat())
        v.draw(canvas)
        canvas.restore()
    }

    private fun render(name: String, wallpaper: Int) {
        val bmp = Bitmap.createBitmap(dp(360), dp(380), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(wallpaper)
        val size = SizeF(250f, 150f)
        draw(canvas, BookWidgetViews.build(app, BookWidgetState(book, palette = ThemePalette.NIGHT), size), 16, 16, 250, 150)
        draw(canvas, BookWidgetViews.build(app, BookWidgetState(book, palette = ThemePalette.YAVORETS), size), 16, 190, 250, 150)
        val out = File("build/reports/screenshots").apply { mkdirs() }
        File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun bookWidgetNightLight() {
        render("w32-night-widget-light", Color.rgb(0x5B, 0x6E, 0x9A))
        // Корицата в „Нощ“ е от нейните тонове — различна от „Яворец“.
        val night = BookWidgetCover.render(app, book, 186, ThemePalette.NIGHT, dark = false)
        val yavorets = BookWidgetCover.render(app, book, 186, ThemePalette.YAVORETS, dark = false)
        assertNotEquals(yavorets.getPixel(150, 6), night.getPixel(150, 6))
    }

    @Config(qualifiers = "+night")
    @Test fun bookWidgetNightDark() {
        render("w32-night-widget-dark", Color.rgb(0x1F, 0x2A, 0x44))
    }
}
