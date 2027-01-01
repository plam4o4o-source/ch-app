package org.chyavorec.app.widget

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.text.LineBreaker
import android.os.Build
import android.text.StaticLayout
import android.text.TextPaint
import android.util.TypedValue
import kotlin.math.ceil

/**
 * Колко място заема текстът в уиджетите при размера на шрифта, избран на телефона (всичко е в dp).
 *
 * Мери се със системния шрифт: началният екран рисува RemoteViews в ограничен контекст и не зарежда шрифтовете на
 * приложението, а системният е по-широк от тях — сметнатото с нашите се реже на телефона. Взима се от системната тема,
 * както го взима и самият надпис: производителят може да го е сменил (Pixel, Samsung).
 */
internal class WidgetText(context: Context) {
    private val metrics = context.resources.displayMetrics

    private val family: String? = context.obtainStyledAttributes(android.R.style.TextAppearance_DeviceDefault, intArrayOf(android.R.attr.fontFamily))
        .run { getString(0).also { recycle() } }

    /** „Удебелен текст“ на системата (Android 12+): и обикновените надписи са удебелени — по-широки. */
    private val heavy = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        context.resources.configuration.fontWeightAdjustment.let { it != Configuration.FONT_WEIGHT_ADJUSTMENT_UNDEFINED && it > 0 }

    /** Избраният размер на шрифта спрямо обичайния (от Android 14 — нелинейно). */
    private val relative = px(BODY_SP) / (BODY_SP * metrics.density)

    /** Колко по-едър от обичайния е шрифтът (1 — обичаен или по-дребен). */
    val scale: Float = relative.coerceAtLeast(1f)

    /** Обичайният размер като част от избрания (1 — ако избраният е по-дребен). */
    val regular: Float = (1 / relative).coerceAtMost(1f)

    /**
     * До каква част от избрания размер текстът още е едър: не под обичайния и поне 70 % от избрания. Оттам надолу
     * по-малко текст, но едро, е по-добре от целия, но дребно.
     */
    val readable: Float = maxOf(0.7f, regular)

    /** До каква част от избрания размер се смалява, преди да се реже: малко под обичайния (14 → 11,7, 12 → 10). */
    val smallest: Float = (0.835f / relative).coerceAtMost(1f)

    private fun px(sp: Float): Float = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, metrics)

    /**
     * Големината на надпис с размер [sp] — избраната на телефона, смалена до [share] от нея. Размерите от оформлението
     * (`android:textSize`) са в цели пиксели — затова се мери със закръгления нагоре, за да не се отреже знак.
     */
    fun size(sp: Float, share: Float = 1f): Float = ceil(px(sp)) / metrics.density * share

    private fun paint(size: Float, bold: Boolean) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(family, if (bold || heavy) Typeface.BOLD else Typeface.NORMAL)
        textSize = size * metrics.density
    }

    /** Ширината на [text] на един ред. */
    fun width(text: String, size: Float, bold: Boolean = false): Float = ceil(paint(size, bold).measureText(text)) / metrics.density

    /** Височината на [lines] реда — с полетата, които TextView оставя над първия и под последния. */
    fun height(size: Float, lines: Int = 1): Float {
        if (lines <= 0) return 0f
        val fm = paint(size, bold = false).fontMetricsInt
        return ((fm.bottom - fm.top) + (lines - 1) * (fm.descent - fm.ascent)) / metrics.density
    }

    /** На колко реда се пренася [text] в [width] — както го пренася TextView (с изравняване на редовете, не „докато се събира“). */
    @SuppressLint("InlinedApi") // стойността влиза в кода при компилиране; същата е и в Layout до Android 9
    fun lines(text: String, size: Float, width: Float, bold: Boolean = false): Int =
        StaticLayout.Builder.obtain(text, 0, text.length, paint(size, bold), (width * metrics.density).toInt().coerceAtLeast(1))
            .setBreakStrategy(LineBreaker.BREAK_STRATEGY_HIGH_QUALITY).build().lineCount

    /**
     * Най-голямата големина до [size], при която [text] е на един ред в [width]; не под [min]. Ширината на знаците се
     * закръгля до цели пиксели и не намалява точно колкото големината — затова всяка по-малка се мери пак.
     */
    fun oneLine(text: String, size: Float, width: Float, bold: Boolean = false, min: Float = MIN_SIZE): Float {
        var fit = size
        while (fit > min) {
            val needed = width(text, fit, bold)
            if (needed <= width) return fit
            fit *= minOf(width / needed, 0.99f)
        }
        return min
    }

    /** Най-голямата големина до [size], при която никоя дума на [text] не се разделя в [width]. */
    fun wholeWords(text: String, size: Float, width: Float, bold: Boolean = false): Float =
        text.split(' ').minOf { oneLine(it, size, width, bold) }

    /** Първото, за което [fit] намира място, докато текстът се смалява от избрания размер до [to] (част от него). */
    fun <T : Any> largest(to: Float, fit: (share: Float) -> T?): T? {
        var share = 1f
        while (share > to) {
            fit(share)?.let { return it }
            share -= 0.04f
        }
        return fit(to)
    }

    companion object {
        /** Дълга дума в тясна плочка се смалява дотук, вместо да се раздели или отреже. */
        const val MIN_SIZE = 10f

        /** Малко по-дребно (почти незабележимо), за да остане и второстепенното — етикетът, броят, цялото име. */
        const val SLIGHTLY = 0.9f
        private const val BODY_SP = 14f
    }
}

/**
 * Заглавие (удебелено) и ред под него — събитие с датата или книга с автора: на колко реда и колко едро се събират
 * в дадено място, и има ли място за етикета над тях. Размерите са в dp; `null` — избраният на телефона.
 */
internal data class TitleFit(
    val titleSize: Float?,
    val titleLines: Int,
    val lineSize: Float?,
    val lineLines: Int,
    val label: Boolean,
    val labelSize: Float?,
    /** Заглавието и редът под него са цели, без „…“. */
    val whole: Boolean,
    /** И двете са едри — най-много с една пета под избрания размер, а при едър шрифт — поне [WidgetText.readable]. */
    val large: Boolean,
    /** Колко от височината е заета (dp). */
    val height: Float,
) {
    companion object {
        /** Плочка под най-малкия размер: на по един ред, дребно. */
        fun smallest(titleLines: Int = 1) = TitleFit(
            WidgetText.MIN_SIZE, titleLines, WidgetText.MIN_SIZE, 1, label = false, labelSize = null, whole = false, large = false, height = 0f,
        )
    }
}

/**
 * Мястото за [title] и [line] в [width]×[height] dp. По ред: цели и с етикета [label] над тях (малко по-дребно, ако
 * трябва); цели, без етикета; кратко заглавие — цяло и с обичайния размер, а дълго — едро, с „…“ в края, на колкото реда
 * се събират, поне два; цели, но дребно; на един ред. Датата на събитие винаги е цяла, а авторът ([cutLine]) може да
 * свърши с „…“, за да има място за заглавието. `null` — и така не се събират.
 */
internal fun WidgetText.fitTitle(
    title: String,
    line: String?,
    titleSp: Float,
    lineSp: Float,
    width: Float,
    height: Float,
    label: String? = null,
    labelSp: Float = titleSp,
    maxLines: Int = 3,
    cutLine: Boolean = false,
): TitleFit? {
    val labelSize = label?.let { oneLine(it, size(labelSp), width) }?.takeIf { width(label, it) <= width }

    /** Заглавието на до [lines] реда и редът под него на до [under]; [whole] — само ако са цели. */
    fun block(share: Float, lines: Int, under: Int = MAX_LINE_LINES, whole: Boolean = false, labelled: Boolean = false): TitleFit? {
        if (labelled && labelSize == null) return null
        val titleSize = wholeWords(title, size(titleSp, share), width, bold = true)
        val lineSize = if (line == null) size(lineSp, share) else wholeWords(line, size(lineSp, share), width)
        val titleNeeds = lines(title, titleSize, width, bold = true)
        val lineNeeds = if (line == null) 0 else lines(line, lineSize, width)
        if (whole && titleNeeds > lines || lineNeeds > under && (whole || !cutLine)) return null
        val used = height(titleSize, minOf(titleNeeds, lines)) + height(lineSize, minOf(lineNeeds, under)) +
            if (labelled && labelSize != null) height(labelSize) else 0f
        if (used > height) return null
        return TitleFit(
            titleSize.takeIf { it < size(titleSp) }, minOf(titleNeeds, lines),
            lineSize.takeIf { it < size(lineSp) }, minOf(lineNeeds, under),
            labelled, labelSize?.takeIf { it < size(labelSp) },
            whole = titleNeeds <= lines && lineNeeds <= under,
            large = minOf(titleSize / size(titleSp), lineSize / size(lineSp)) >= minOf(readable, 0.8f),
            height = used,
        )
    }

    fun cut(share: Float): TitleFit? = (maxLines downTo 2).firstNotNullOfOrNull { lines ->
        (if (cutLine) MAX_LINE_LINES downTo 1 else listOf(MAX_LINE_LINES)).firstNotNullOfOrNull { under ->
            block(share, lines, under, labelled = true) ?: block(share, lines, under)
        }
    }
    val brief = lines(title, size(titleSp, regular), width, bold = true) <= 2
    return largest(WidgetText.SLIGHTLY) { block(it, maxLines, whole = true, labelled = true) }
        ?: largest(if (brief) regular else readable) { block(it, maxLines, whole = true) }
        ?: largest(readable, ::cut)
        ?: largest(smallest) { block(it, maxLines, whole = true) }
        ?: largest(smallest) { block(it, lines = 1) }
        ?: if (cutLine) largest(smallest) { block(it, lines = 1, under = 1) } else null
}

/** Датата или авторът в тясна колона — до толкова реда. */
private const val MAX_LINE_LINES = 3

/** Бележка на няколко реда: колко са и колко едро (dp; `null` — избраният на телефона размер). */
internal data class NoteFit(val size: Float?, val lines: Int, val height: Float)

/** Най-едрото, при което цялата [note] (обичаен размер [sp]) се събира в [width]×[height] dp; `null` — и при [to] от избрания размер не. */
internal fun WidgetText.fitNote(note: String, sp: Float, width: Float, height: Float, to: Float = smallest): NoteFit? = largest(to) { share ->
    val size = wholeWords(note, size(sp, share), width)
    val lines = lines(note, size, width)
    NoteFit(size.takeIf { it < size(sp) }, lines, height(size, lines)).takeIf { it.height <= height }
}
