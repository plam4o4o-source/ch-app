package org.chyavorec.app.ui.screens.home

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import java.io.ByteArrayOutputStream

/** Снимки за снимките на екрана на вълна 32 „home“ (галерията и корите на събитията). */
internal object W32Images {
    private val skies = listOf(
        0xFFE9B872.toInt() to 0xFF8C3B2E.toInt(), 0xFF9FC3D9.toInt() to 0xFF4C6E8A.toInt(), 0xFFF2D7A6.toInt() to 0xFFB5654A.toInt(),
        0xFFB9D3B0.toInt() to 0xFF54734A.toInt(), 0xFFD8C3E0.toInt() to 0xFF6A4C7A.toInt(), 0xFFF0C987.toInt() to 0xFF7A1F2B.toInt(),
        0xFFA9C8C0.toInt() to 0xFF2F5A57.toInt(), 0xFFE6D3B3.toInt() to 0xFF5C4630.toInt(),
    )

    /** Пейзаж 800 × 533 — небе, слънце и хълмове; различен цвят за всяка снимка ([i]). */
    fun landscape(i: Int): ByteArray {
        val w = 800
        val h = 533
        val (top, bottom) = skies[i % skies.size]
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), Paint().apply { shader = LinearGradient(0f, 0f, 0f, h.toFloat(), top, bottom, Shader.TileMode.CLAMP) })
        c.drawCircle(w * (0.25f + 0.1f * (i % 5)), h * 0.32f, 54f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFF1D0.toInt() })
        val hills = Paint(Paint.ANTI_ALIAS_FLAG)
        listOf(0.62f to 0x99000000.toInt(), 0.74f to 0xCC1E140F.toInt()).forEachIndexed { k, (y, color) ->
            hills.color = color
            val p = Path().apply {
                moveTo(0f, h.toFloat())
                lineTo(0f, h * y)
                var x = 0f
                var up = (i + k) % 2 == 0
                while (x < w) {
                    x += 120f + 40f * ((i + k) % 3)
                    lineTo(x, h * (y + if (up) -0.12f else 0.04f))
                    up = !up
                }
                lineTo(w.toFloat(), h.toFloat())
                close()
            }
            c.drawPath(p, hills)
        }
        return ByteArrayOutputStream().also { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
    }
}
