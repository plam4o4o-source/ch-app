package org.chyavorec.app.notifications

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.chyavorec.app.ui.components.addShevitsaMotif
import org.chyavorec.app.ui.components.drawHolidayOrnament
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.ShevitsaCalendar
import org.chyavorec.domain.occasion.DayNotice
import org.chyavorec.domain.occasion.OccasionOrnament

/**
 * Картинката в известието за празник или имен ден. Единственото място, което я прави: новата
 * рисунка от честитката ще дойде тук, вместо орнамента. Само рисунка — без текст и без имена.
 */
internal object DayNoticeArt {
    /** 2:1 — колкото разгънатото известие показва, без да реже. */
    const val WIDTH = 1024
    const val HEIGHT = 512
    private const val ART = 300f

    /** Бордо фон, златно сияние и орнаментът на деня (без орнамент — шевицата за датата); `null` в тих ден. */
    fun bitmap(notice: DayNotice): Bitmap? {
        if (notice.quiet) return null
        val image = ImageBitmap(WIDTH, HEIGHT)
        val size = Size(WIDTH.toFloat(), HEIGHT.toFloat())
        // Орнаментите са в мрежа с височина 28 — плътността е за дебелините на линиите им.
        CanvasDrawScope().draw(Density(ART / 28f), LayoutDirection.Ltr, Canvas(image), size) { drawArt(notice) }
        return image.asAndroidBitmap()
    }

    private fun DrawScope.drawArt(notice: DayNotice) {
        val middle = Offset(size.width / 2f, size.height / 2f)
        drawRect(Brush.verticalGradient(listOf(Color(0xFF7D2A37), Brand.Burgundy, Color(0xFF3B1219))))
        val glow = size.height * 0.62f
        drawCircle(Brush.radialGradient(listOf(Brand.Gold.copy(alpha = 0.38f), Color.Transparent), middle, glow), glow, middle)
        val frame = 18f
        drawRect(
            Brand.Gold.copy(alpha = 0.55f), Offset(frame, frame), Size(size.width - 2 * frame, size.height - 2 * frame), style = Stroke(3f),
        )
        inset((size.width - ART * 1.5f) / 2f, (size.height - ART) / 2f) {
            if (notice.ornament != OccasionOrnament.NONE) {
                drawHolidayOrnament(notice.ornament)
            } else {
                val path = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addShevitsaMotif(ShevitsaCalendar.motifFor(notice.date), (this@inset.size.width - ART) / 2f, 0f, ART)
                }
                drawPath(path, Brand.Gold)
            }
        }
    }
}
