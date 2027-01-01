package org.chyavorec.app.widget

import android.content.Context
import android.util.SizeF
import androidx.annotation.StringRes
import org.chyavorec.app.R

/** Името в заглавката на уиджета: цяло, кратко („Читалище“) или само емблемата (с описание за TalkBack). */
internal enum class WidgetTitle { FULL, SHORT, LOGO }

/** Работното време под името: надписът и големината му (dp; `null` — избраната на телефона). */
internal data class OpenFit(val text: String, val size: Float? = null)

/** Сроковете в уиджета. Размерите са в dp; `null` — избраният на телефона. */
internal data class LoansFit(
    /** До етикета на всеки показан срок (в малкия уиджет — под срока); `null` — само етикетът. */
    val lines: List<String?>,
    /** „5 книги за връщане“. */
    val total: Boolean,
    /** „Следващ срок“ — само в малкия. */
    val label: Boolean = false,
    val lineSize: Float? = null,
    /** Самият срок в малкия. */
    val countdownSize: Float? = null,
)

/** Събитията в уиджета: [first] и [second], или „Няма предстоящи събития“ ([none]); всичко `null` — още не са известни. */
internal data class EventFit(
    val first: TitleFit? = null,
    val second: TitleFit? = null,
    val none: NoteFit? = null,
)

/**
 * Кое се показва в копие с даден размер и колко едро — по измерения текст ([WidgetText]), и при едър системен шрифт.
 *
 * Първо отпада второстепенното (второто събитие, етикетите, броят, работното време, цялото име), после текстът се
 * смалява. Сроковете с датите, събитието и „Сканирай“ остават, а нищо не се реже по средата и не излиза от плочката —
 * само дълго заглавие може да свърши с „…“. Мерките са тези от layout/widget_small, widget_wide и widget_styles.
 */
internal data class WidgetFit(
    val title: WidgetTitle,
    val titleSize: Float? = null,
    /** `null` — редът е скрит. */
    val open: OpenFit? = null,
    /** Бутонът „Каталог“ („Сканирай“ е винаги). */
    val catalog: Boolean = true,
    /** `null` — без заемания. */
    val loans: LoansFit? = null,
    /** `null` — колоната е скрита. */
    val event: EventFit? = null,
    /** Поканата за вход: на колко реда е текстът над бутона (0 — само бутонът); `null` — без покана. */
    val guestLines: Int? = null,
) {
    companion object {
        fun of(context: Context, state: WidgetState, size: SizeF, text: WidgetText = WidgetText(context)): WidgetFit =
            WidgetFitter(context, state, size, text).run { if (size.width < WidgetViews.WIDE_WIDTH) small() else wide() }
    }
}

private class WidgetFitter(private val context: Context, private val state: WidgetState, private val size: SizeF, private val text: WidgetText) {
    private val width = size.width - 2 * PAD_HORIZONTAL
    private val tall = size.height >= WidgetViews.TALL_HEIGHT
    private val labelHeight = text.height(text.size(LABEL_SP))

    /** Етикет („5 книги за връщане“), който се събира цял в [width] и в оставащата височина [left]. */
    private fun label(s: String?, width: Float, left: Float): Boolean =
        s != null && labelHeight <= left && text.width(s, text.size(LABEL_SP)) <= width

    /** Заглавката в [room] до бутоните, висока до [height] — името и под него работното време. */
    private inner class Header(room: Float, full: Boolean, height: Float) {
        val title: WidgetTitle
        val titleSize: Float?
        val open: OpenFit?

        init {
            fun nameSize(@StringRes name: Int): Float? {
                val s = context.getString(name)
                val chosen = text.size(TITLE_SP)
                return text.oneLine(s, chosen, room, min = WidgetText.SLIGHTLY * chosen).takeIf { text.width(s, it) <= room }
            }
            val fullSize = if (full) nameSize(R.string.widget_label) else null
            val size = fullSize ?: nameSize(R.string.widget_label_short)
            title = if (fullSize != null) WidgetTitle.FULL else if (size != null) WidgetTitle.SHORT else WidgetTitle.LOGO
            titleSize = size?.takeIf { it < text.size(TITLE_SP) }
            open = open(room)?.takeIf { nameHeight + openHeight(it) <= height }
        }

        private val nameHeight get() = if (title == WidgetTitle.LOGO) 0f else text.height(titleSize ?: text.size(TITLE_SP))

        /** Височината на името и работното време (без емблемата и бутоните). */
        val height get() = nameHeight + (open?.let(::openHeight) ?: 0f)

        private fun openHeight(open: OpenFit) = text.height(open.size ?: text.size(LABEL_SP))

        /** „Затворено · утре 08:00“ на един ред в [room] — при нужда малко по-дребно или само „Затворено“. */
        private fun open(room: Float): OpenFit? {
            val open = state.open ?: return null
            val chosen = text.size(LABEL_SP)
            fun fit(s: String?, min: Float): OpenFit? {
                val size = text.oneLine(s ?: return null, chosen, room - OPEN_DOT, min = min)
                return if (text.width(s, size) <= room - OPEN_DOT) OpenFit(s, size.takeIf { it < chosen }) else null
            }
            val readable = maxOf(WidgetText.MIN_SIZE, minOf(text.readable, WidgetText.SLIGHTLY) * chosen)
            return fit(open.text, readable) ?: fit(open.short, readable) ?: fit(open.text, WidgetText.MIN_SIZE) ?: fit(open.short, WidgetText.MIN_SIZE)
        }
    }

    /** Ширината на бутон: надписът и полетата му, но поне 48 dp; височината — по същия начин ([pillHeight]). */
    private fun pill(@StringRes label: Int): Float =
        maxOf(text.width(context.getString(label), text.size(TEXT_SP), bold = true) + 2 * PILL_PAD, PILL)

    private val pillHeight = maxOf(text.height(text.size(TEXT_SP)) + 2 * PILL_PAD, PILL)

    fun wide(): WidgetFit {
        val scan = pill(R.string.shortcut_scan)
        val both = scan + PILL_GAP + pill(R.string.shortcut_catalog)
        val catalog = LOGO + both <= width
        // Името и работното време са до бутоните — редът расте най-много с 4 dp.
        val header = Header(width - LOGO - HEADER_GAP - if (catalog) both else scan, full = true, height = pillHeight + 4)
        // Заглавният ред навлиза в горното поле; под него са 2 dp.
        val height = size.height - maxOf(pillHeight, header.height) - 2 - PAD_VERTICAL
        val half = (width - COLUMN_GAP) / 2
        val fit = WidgetFit(header.title, header.titleSize, header.open, catalog)
        if (state.hasLoans) {
            // До сроковете — и събитието, но само ако в половин ширина и двете са цели и едри; в най-тесния (3×2) —
            // и ако заради него не отпада броят книги.
            val narrow = groups(half, height, smallest = WidgetText.SLIGHTLY, dayOnly = size.width >= WidgetViews.GUEST_WIDTH)
            val event = if (narrow == null || state.events == null) null else half(half, height, max = 1)
            if (event != null) return fit.copy(loans = narrow, event = event)
            val loans = groups(width, height, text.smallest)
                ?: LoansFit(listOf(state.groups.first().let { it.day ?: it.short }), total = false, lineSize = WidgetText.MIN_SIZE)
            return fit.copy(loans = loans)
        }
        val events = if (tall) MAX_WIDGET_EVENTS else 1
        // Без вход — до събитията покана; в най-тесния (3×2) събитията са на цялата ширина.
        val guest = if (state.signedOut && size.width >= WidgetViews.GUEST_WIDTH) guestLines(half, height) else null
        val event = guest?.let { half(half, height, events) }
        return if (event != null) fit.copy(event = event, guestLines = guest)
        else fit.copy(event = event(width, height, events) ?: EventFit(TitleFit.smallest()))
    }

    fun small(): WidgetFit {
        fun fit(open: Boolean): WidgetFit {
            val header = Header(width - LOGO, full = false, height = if (open) Float.MAX_VALUE else 0f)
            val fit = WidgetFit(header.title, header.titleSize, header.open)
            val height = size.height - 2 * PAD_VERTICAL - BODY_GAP - maxOf(header.height, LOGO_SIZE)
            return if (state.hasLoans) fit.copy(loans = countdown(height))
            else fit.copy(event = event(width, height, if (tall) MAX_WIDGET_EVENTS else 1, SMALL_EVENT_SP) ?: EventFit(TitleFit.smallest()))
        }
        // Работното време се показва, само ако заради реда му срокът или събитието не е по-дребно, отрязано или без етикета.
        val without = fit(open = false)
        return fit(open = true).takeIf { it.main == without.main } ?: without
    }

    /** Главното в малкия — срокът с датата или първото събитие (без броя книги и второто събитие). */
    private val WidgetFit.main: List<Any?>
        get() = listOf(
            loans?.lines, loans?.lineSize, loans?.countdownSize, loans?.label,
            event?.none?.size, event?.first?.let { listOf(it.titleSize, it.lineSize, it.whole, it.label) },
        )

    /**
     * Сроковете в широкия: колкото реда се събират, най-близкият пръв. До етикета — датата и броят (малко по-дребно, ако
     * трябва), а ако не се събират — само датата ([dayOnly]). `null` — и така не се събират при [smallest] от избрания
     * размер.
     */
    private fun groups(width: Float, height: Float, smallest: Float, dayOnly: Boolean = true): LoansFit? {
        fun rows(share: Float, count: Boolean): LoansFit? {
            val size = text.size(TEXT_SP, share)
            val row = text.height(size) + 2 * CHIP_PAD_VERTICAL + ROW_GAP
            val shown = state.groups.take(minOf(if (tall) 3 else 2, (height / row).toInt()).coerceAtLeast(0))
            if (shown.isEmpty()) return null
            val lines = shown.map { g ->
                val room = width - text.width(g.countdown, size, bold = true) - 2 * CHIP_PAD_HORIZONTAL - CHIP_GAP
                val line = (if (count) listOf(g.short) else listOfNotNull(g.short, g.day)).firstOrNull { text.width(it, size) <= room }
                if (line == null && (count || g.day != null)) return null
                line
            }
            val total = label(state.loansTotal, width, height - shown.size * row)
            return LoansFit(lines, total, lineSize = size.takeIf { it < text.size(TEXT_SP) })
        }
        return text.largest(WidgetText.SLIGHTLY) { rows(it, count = true) }
            ?: if (dayOnly) text.largest(smallest) { rows(it, count = false) } else null
    }

    /** Срокът в малкия — възможно най-едро на един ред, под него датата, после етикетът и броят. */
    private fun countdown(height: Float): LoansFit {
        val nearest = state.groups.first()
        fun fit(share: Float, count: Boolean): LoansFit? {
            val countdown = text.oneLine(nearest.countdown, text.size(COUNTDOWN_SP, share), width, bold = true)
            val size = text.size(TEXT_SP, share)
            val line = (if (count) listOf(nearest.line) else listOfNotNull(nearest.line, nearest.day)).firstOrNull { text.width(it, size) <= width } ?: return null
            var used = text.height(countdown) + text.height(size)
            if (used > height) return null
            val label = label(context.getString(R.string.widget_next_due), width, height - used)
            if (label) used += labelHeight
            val total = state.groups.size > 1 && label(state.loansTotal, width, height - used)
            return LoansFit(
                listOf(line), total, label, lineSize = size.takeIf { it < text.size(TEXT_SP) },
                countdownSize = countdown.takeIf { it < text.size(COUNTDOWN_SP) },
            )
        }
        return text.largest(WidgetText.SLIGHTLY) { fit(it, count = true) } ?: text.largest(text.smallest) { fit(it, count = false) } ?: LoansFit(
            listOf(nearest.day ?: nearest.line), total = false, lineSize = WidgetText.MIN_SIZE,
            countdownSize = text.oneLine(nearest.countdown, text.size(TEXT_SP, text.smallest), width, bold = true),
        )
    }

    /** До [max] събития в колона [width]×[height]; `null` — и едно не се събира. */
    private fun event(width: Float, height: Float, max: Int, titleSp: Float = EVENT_SP): EventFit? {
        val events = state.events ?: return EventFit()
        val first = events.firstOrNull() ?: return noEvents(width, height)
        val second = events.getOrNull(1)
        if (max > 1 && second != null) two(first, second, width, height, titleSp)?.let { return it }
        return text.fitTitle(first.title, first.date, titleSp, TEXT_SP, width, height, context.getString(R.string.widget_next_event), LABEL_SP)
            ?.let { EventFit(it) }
    }

    /** Две събития: първото — цяло и с етикета, второто — едро (дългото му заглавие може да свърши с „…“). */
    private fun two(first: WidgetEvent, second: WidgetEvent, width: Float, height: Float, titleSp: Float): EventFit? {
        val least = ROW_GAP + text.height(text.size(EVENT_SP)) + if (second.date != null) text.height(text.size(TEXT_SP)) else 0f
        val one = text.fitTitle(
            first.title, first.date, titleSp, TEXT_SP, width, height - least, context.getString(R.string.widget_upcoming_events), LABEL_SP, maxLines = 2,
        )
        if (one == null || !one.label || !one.whole || !one.large) return null
        val two = text.fitTitle(second.title, second.date, EVENT_SP, TEXT_SP, width, height - one.height - ROW_GAP, maxLines = 2)
        return if (two == null || !two.large) null else EventFit(one, two)
    }

    private fun noEvents(width: Float, height: Float): EventFit? =
        text.fitNote(context.getString(R.string.widget_no_events), NO_EVENTS_SP, width, height)?.let { EventFit(none = it) }

    /** Събитията в половината ширина; `null` — първото не е цяло или е твърде дребно. */
    private fun half(width: Float, height: Float, max: Int): EventFit? =
        event(width, height, max)?.takeIf { it.first == null || it.first.whole && it.first.large }

    /** Поканата за вход над бутона: целият текст или само бутонът; `null` — и той не се събира. */
    private fun guestLines(width: Float, height: Float): Int? {
        // Бутонът „Вход“ се качва 4 dp към поканата над него.
        val button = pillHeight - 4
        if (height < button || pill(R.string.login_title) > width) return null
        val size = text.size(TEXT_SP)
        val hint = context.getString(R.string.widget_sign_in_hint)
        if (text.wholeWords(hint, size, width) < size) return 0
        return text.lines(hint, size, width).takeIf { text.height(size, it) + button <= height } ?: 0
    }

    private companion object {
        const val PAD_HORIZONTAL = 14f
        const val PAD_VERTICAL = 10f
        const val LOGO_SIZE = 18f

        /** Емблемата с отстъпа до името. */
        const val LOGO = LOGO_SIZE + 6f

        /** Точката пред работното време с отстъпа ѝ. */
        const val OPEN_DOT = 11f

        /** Бутоните са поне 48×48 dp за докосване; надписът е с поле 10 dp от всички страни. */
        const val PILL = 48f
        const val PILL_PAD = 10f
        const val PILL_GAP = 8f

        /** Поне толкова остава между името и бутоните, за да не се допират. */
        const val HEADER_GAP = 6f
        const val COLUMN_GAP = 12f
        const val BODY_GAP = 6f
        const val CHIP_PAD_HORIZONTAL = 8f
        const val CHIP_PAD_VERTICAL = 2f
        const val CHIP_GAP = 6f
        const val ROW_GAP = 4f

        const val TITLE_SP = WidgetViews.TITLE_SP
        const val LABEL_SP = WidgetViews.LABEL_SP
        const val TEXT_SP = WidgetViews.TEXT_SP
        const val COUNTDOWN_SP = WidgetViews.COUNTDOWN_SP
        const val EVENT_SP = WidgetViews.EVENT_SP
        const val SMALL_EVENT_SP = WidgetViews.SMALL_EVENT_SP
        const val NO_EVENTS_SP = WidgetViews.NO_EVENTS_SP
    }
}
