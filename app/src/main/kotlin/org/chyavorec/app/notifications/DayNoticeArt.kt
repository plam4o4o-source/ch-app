package org.chyavorec.app.notifications

import android.content.Context
import android.graphics.Bitmap
import org.chyavorec.app.ui.share.GreetingArtRenderer
import org.chyavorec.app.ui.share.GreetingKind
import org.chyavorec.app.ui.share.GreetingTexts
import org.chyavorec.domain.occasion.DayNotice

/**
 * Картинката в известието за празник или имен ден — изрезка от рисунката на честитката за същия ден
 * (с буквата и датата или годината, без имена и други текстове).
 */
internal object DayNoticeArt {
    /** 2:1 — колкото разгънатото известие показва, без да реже. */
    const val WIDTH = 1024
    const val HEIGHT = 512

    /** [context] — с езика на приложението (датата в рисунката); `null` — тих ден или няма картичка. */
    suspend fun bitmap(context: Context, notice: DayNotice): Bitmap? {
        if (notice.quiet) return null
        val kind = if (notice.isNameDay) GreetingKind.NAME_DAY else GreetingKind.HOLIDAY
        val card = GreetingTexts.card(context, notice.lead, notice.date, url = "", kind = kind) ?: return null
        return GreetingArtRenderer.crop(context, card, top(card.art), WIDTH, HEIGHT)
    }

    /** Откъде започва изрезката (px от макета 540×960): така, че главното в рисунката да се вижда цяло. */
    internal fun top(art: String): Float = TOPS[art] ?: 130f

    private val TOPS = mapOf(
        "birthday" to 78f, "petrovden" to 85f, "spring" to 90f, "arhangelovden" to 95f, "vyara_nadezhda_lyubov" to 95f,
        "atanasovden" to 100f, "winter" to 100f, "may24" to 100f, "andreevden" to 110f, "dimitrovden" to 110f, "summer" to 110f,
        "antonovden" to 115f, "konstantin_elena" to 115f, "trifon" to 115f, "liberation" to 120f, "book_day" to 120f, "labour" to 120f,
        "christmas" to 124f, "nikulden" to 125f, "baba_marta" to 140f, "blagoveshtenie" to 140f, "ivanovden" to 145f, "forgiveness" to 145f,
        "petkovden" to 145f, "children_book" to 150f, "enlighteners" to 150f, "autumn" to 160f, "todorovden" to 160f, "krastovden" to 165f,
    )
}
