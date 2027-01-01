package org.chyavorec.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.IdRes
import androidx.core.os.BundleCompat
import org.chyavorec.app.MainActivity
import org.chyavorec.app.R
import org.chyavorec.app.ui.navigation.LaunchIntents
import org.chyavorec.domain.model.DueStatus
import kotlin.math.roundToInt

/**
 * RemoteViews на уиджета от оформленията layout/widget_small и layout/widget_wide.
 * Размери: малък 2×2 — един главен ред (следващ срок или събитие); широк 4×2 — срокове +
 * събитие + бутони; високите — до 3 реда срокове, а без заемания — 2 събития. Без вход широкият
 * кани към входа до събитията. Под името — работното време сега. Кое от тях се събира в плочката и колко
 * едро, решава [WidgetFit] по измерения текст — и при едър системен шрифт; тук само се показва.
 * Изгледите са за точните размери на копието ([sizedViews]).
 * Цветове: фирмените (пергамент, злато, бордо; ден/нощ) на всички версии; само при включено
 * „Цветове от тапета“ (Android 12+, [WidgetState.dynamic]) — динамичните на системата (widget_dyn_*).
 * Предпазен клон: ако домакинът въпреки това съобщи keyguard (OPTION_APPWIDGET_HOST_CATEGORY), копието е
 * без данни за заемания. Уиджетът е само за началния екран (widget_info.xml), клонът е вторична защита.
 * Текстовете — от подадения контекст: той е с езика на приложението (WidgetUpdater).
 */
internal object WidgetViews {
    /** От тази ширина нагоре — широкият изглед. */
    const val WIDE_WIDTH = 250f

    /** От тази ширина нагоре — без вход и покана за вход до събитията. */
    const val GUEST_WIDTH = 300f

    /** От тази височина нагоре — до три срока или две събития. */
    const val TALL_HEIGHT = 150f

    // Обичайните размери на надписите (sp) — същите като в layout/widget_* и widget_styles.
    const val TITLE_SP = 17f
    const val LABEL_SP = 11f
    const val TEXT_SP = 12f
    const val COUNTDOWN_SP = 20f
    const val EVENT_SP = 14f
    const val SMALL_EVENT_SP = 15f
    const val NO_EVENTS_SP = 13f

    val SmallSize = SizeF(110f, 100f)
    val SmallTallSize = SizeF(110f, 150f)
    val WideSize = SizeF(WIDE_WIDTH, 100f)
    val WideTallSize = SizeF(WIDE_WIDTH, 150f)

    /** 4 клетки на повечето телефони — с място за цялото име до бутоните. */
    val FullWideSize = SizeF(345f, 100f)
    val FullWideTallSize = SizeF(345f, 150f)

    /** Готовите размери — докато точният не е съобщен или копието се преоразмерява ([sizedViews]). */
    internal val Sizes = listOf(SmallSize.width, 145f, WIDE_WIDTH, GUEST_WIDTH, FullWideSize.width).flatMap { w -> listOf(SizeF(w, 100f), SizeF(w, TALL_HEIGHT)) }

    /** Един и същ код за всички PendingIntent-и на уиджета — различават се по intent-а (адрес/компонент). */
    private const val REQUEST_CODE = 900

    private val GroupRows = listOf(
        Triple(R.id.widget_group1, R.id.widget_group1_chip, R.id.widget_group1_text),
        Triple(R.id.widget_group2, R.id.widget_group2_chip, R.id.widget_group2_text),
        Triple(R.id.widget_group3, R.id.widget_group3_chip, R.id.widget_group3_text),
    )

    /** Изгледът за копие с опции [options] (AppWidgetManager.getAppWidgetOptions). */
    fun forWidget(context: Context, shown: WidgetState, options: Bundle?): RemoteViews {
        // Заключен екран: само следващото събитие — срокове и брой заети книги не бива да се четат без отключване.
        val state = if (isKeyguard(options)) shown.withoutLoans() else shown
        // Без размер (още не е съобщен) — като минималния в widget_info (широкият).
        return sizedViews(sizesOf(options, Sizes, unknown = WideSize)) { build(context, state, it) }
    }

    /** Копието е на заключения екран (предпазно: уиджетът е само `home_screen`; домакин може да съобщи keyguard, напр. таблет със скрийнсейвър). */
    internal fun isKeyguard(options: Bundle?): Boolean =
        options?.getInt(AppWidgetManager.OPTION_APPWIDGET_HOST_CATEGORY, -1) == AppWidgetProviderInfo.WIDGET_CATEGORY_KEYGUARD

    /** Изгледът за размер [size]. */
    fun build(context: Context, state: WidgetState, size: SizeF): RemoteViews {
        val fit = WidgetFit.of(context, state, size)
        return if (size.width < WIDE_WIDTH) small(context, state, fit) else wide(context, state, fit)
    }

    /** Малкият вариант (2×2): следващият срок, а без заемания — следващото събитие (високият — две). */
    private fun small(context: Context, state: WidgetState, fit: WidgetFit): RemoteViews {
        val v = RemoteViews(context.packageName, R.layout.widget_small)
        labels(context, v, fit)
        openStatus(v, state.open, fit.open)
        v.setOnClickPendingIntent(android.R.id.background, openApp(context))
        val loans = fit.loans
        v.show(R.id.widget_loans, loans != null)
        v.show(R.id.widget_event_column, fit.event != null)
        if (loans != null) {
            val nearest = state.groups.first()
            v.show(R.id.widget_next_due_label, loans.label)
            v.setTextViewText(R.id.widget_next_due_label, context.getString(R.string.widget_next_due))
            v.setTextViewText(R.id.widget_countdown, nearest.countdown)
            v.labelled(R.id.widget_countdown, nearest.countdown, context.getString(R.string.widget_next_due), shown = loans.label)
            v.textSize(R.id.widget_countdown, COUNTDOWN_SP, loans.countdownSize)
            v.textColor(context, R.id.widget_countdown, chipText(nearest.status, state.dynamic))
            v.due(R.id.widget_due_line, loans.lines.first(), nearest, loans.lineSize)
            v.show(R.id.widget_loans_total, loans.total)
            v.setTextViewText(R.id.widget_loans_total, state.loansTotal)
            v.setOnClickPendingIntent(R.id.widget_loans, link(context, "my/loans"))
        }
        fit.event?.let { events(context, v, state, it, SMALL_EVENT_SP) }
        skin(context, v, state.dynamic, small = true)
        return v
    }

    /** Широкият вариант (4×2): бутони, сроковете и следващото събитие (без заемания и висок — две). */
    private fun wide(context: Context, state: WidgetState, fit: WidgetFit): RemoteViews {
        val v = RemoteViews(context.packageName, R.layout.widget_wide)
        labels(context, v, fit)
        openStatus(v, state.open, fit.open)
        v.setTextViewText(R.id.widget_scan, context.getString(R.string.shortcut_scan))
        v.setTextViewText(R.id.widget_catalog, context.getString(R.string.shortcut_catalog))
        v.show(R.id.widget_catalog, fit.catalog)
        v.setOnClickPendingIntent(android.R.id.background, openApp(context))
        v.setOnClickPendingIntent(R.id.widget_scan, link(context, "scan"))
        v.setOnClickPendingIntent(R.id.widget_catalog, link(context, "catalog"))
        val loans = fit.loans
        val guest = fit.guestLines
        v.show(R.id.widget_loans, loans != null)
        v.show(R.id.widget_event_column, fit.event != null)
        v.show(R.id.widget_guest, guest != null)
        // Половината от отстъпа между колоните (другата е в съседната колона).
        val half = (6 * context.resources.displayMetrics.density).roundToInt()
        val gap = if (loans != null && fit.event != null) half else 0
        v.setViewPadding(R.id.widget_event_column, gap, 0, if (guest != null) half else 0, 0)
        v.setViewPadding(R.id.widget_loans, 0, 0, gap, 0)
        v.setViewPadding(R.id.widget_guest, if (guest != null) half else 0, 0, 0, 0)
        if (guest != null) {
            val hint = context.getString(R.string.widget_sign_in_hint)
            val signIn = context.getString(R.string.login_title)
            v.show(R.id.widget_guest_text, guest > 0)
            v.setTextViewText(R.id.widget_guest_text, hint)
            v.setInt(R.id.widget_guest_text, "setMaxLines", guest.coerceAtLeast(1))
            v.setTextViewText(R.id.widget_sign_in, signIn)
            // Остане ли само бутонът, екранният четец пак казва защо е.
            v.setContentDescription(R.id.widget_sign_in, if (guest == 0) "$signIn. $hint" else null)
            // Цялата колона (поне 48 dp с бутона) — към входа в „Моето“.
            v.setOnClickPendingIntent(R.id.widget_guest, link(context, "login"))
        }
        if (loans != null) {
            v.show(R.id.widget_loans_total, loans.total)
            v.setTextViewText(R.id.widget_loans_total, state.loansTotal)
            GroupRows.forEachIndexed { i, (row, chip, text) ->
                v.show(row, i < loans.lines.size)
                if (i >= loans.lines.size) return@forEachIndexed
                val g = state.groups[i]
                v.setTextViewText(chip, g.countdown)
                v.textSize(chip, TEXT_SP, loans.lineSize)
                v.setInt(chip, "setBackgroundResource", chipBackground(g.status, state.dynamic))
                v.textColor(context, chip, chipText(g.status, state.dynamic))
                v.due(text, loans.lines[i], g, loans.lineSize)
            }
            v.setOnClickPendingIntent(R.id.widget_loans, link(context, "my/loans"))
        }
        fit.event?.let { events(context, v, state, it, EVENT_SP) }
        skin(context, v, state.dynamic, small = false)
        return v
    }

    private fun RemoteViews.show(@IdRes id: Int, visible: Boolean) = setViewVisibility(id, if (visible) View.VISIBLE else View.GONE)

    /** Големината на надпис: [dp], ако е смален за плочката, иначе обичайната [sp] — по размера на шрифта на телефона. */
    internal fun RemoteViews.textSize(@IdRes id: Int, sp: Float, dp: Float?) =
        setTextViewTextSize(id, if (dp == null) TypedValue.COMPLEX_UNIT_SP else TypedValue.COMPLEX_UNIT_DIP, dp ?: sp)

    /** Етикет, за който няма място на екрана, екранният четец казва пред надписа: „Следващо събитие: …“. */
    internal fun RemoteViews.labelled(@IdRes id: Int, text: String, label: String, shown: Boolean) =
        setContentDescription(id, if (shown) null else "$label: $text")

    /** Датата (и броят) на срок; остане ли само датата, екранният четец пак казва и броя. */
    private fun RemoteViews.due(@IdRes id: Int, line: String?, group: DueGroup, size: Float?) {
        show(id, line != null)
        setTextViewText(id, line.orEmpty())
        setContentDescription(id, group.line.takeIf { line == group.day })
        textSize(id, TEXT_SP, size)
    }

    /**
     * Постоянните надписи — от кода, на езика на приложението: от `@string` в оформлението
     * ги разчита началният екран със своя (системния) език, а данните са на езика на приложението.
     */
    private fun labels(context: Context, v: RemoteViews, fit: WidgetFit) {
        val name = context.getString(R.string.widget_label)
        v.show(R.id.widget_title, fit.title != WidgetTitle.LOGO)
        v.setTextViewText(R.id.widget_title, if (fit.title == WidgetTitle.FULL) name else context.getString(R.string.widget_label_short))
        v.textSize(R.id.widget_title, TITLE_SP, fit.titleSize)
        // Само емблемата — тя носи името за TalkBack; иначе името е в текста до нея.
        v.setContentDescription(R.id.widget_logo, if (fit.title == WidgetTitle.LOGO) name else null)
        v.setTextViewText(R.id.widget_no_events, context.getString(R.string.widget_no_events))
    }

    /** „Отворено до 16:30“ под името (с цветна точка); [fit] `null` — редът е скрит. */
    private fun openStatus(v: RemoteViews, open: WidgetOpen?, fit: OpenFit?) {
        v.show(R.id.widget_open, open != null && fit != null)
        if (open == null || fit == null) return
        v.setTextViewText(R.id.widget_open_text, fit.text)
        v.textSize(R.id.widget_open_text, LABEL_SP, fit.size)
        // TalkBack: пълният надпис с името („Читалище · …“) — видимият е съкратен.
        v.setContentDescription(R.id.widget_open_text, open.description)
        v.setImageViewResource(R.id.widget_open_dot, open.dot)
    }

    /**
     * Предстоящите събития (докосване — към „Събития“) или „Няма предстоящи събития“;
     * още неизвестни (без кеш, теглят се във фон) — нищо.
     */
    private fun events(context: Context, v: RemoteViews, state: WidgetState, fit: EventFit, titleSp: Float) {
        val first = state.events?.firstOrNull()
        // Докосването е на цялата колона, не на всеки ред: вторият ред сам е ~36 dp (под 48 dp), а и
        // двата водят към „Събития“; TalkBack чете събитията заедно. Без събития — като фона (приложението);
        // задава се винаги, защото началният екран може да приложи новия изглед върху стария.
        v.setOnClickPendingIntent(R.id.widget_event_column, if (first != null) link(context, "events") else openApp(context))
        v.show(R.id.widget_event, first != null)
        v.show(R.id.widget_no_events, state.events?.isEmpty() == true)
        v.textSize(R.id.widget_no_events, NO_EVENTS_SP, fit.none?.size)
        v.setInt(R.id.widget_no_events, "setMaxLines", fit.none?.lines ?: 1)
        val second = state.events?.getOrNull(1)?.takeIf { fit.second != null }
        v.show(R.id.widget_event2, second != null)
        if (first == null || fit.first == null) return
        val label = context.getString(if (second != null) R.string.widget_upcoming_events else R.string.widget_next_event)
        v.show(R.id.widget_next_event_label, fit.first.label)
        v.setTextViewText(R.id.widget_next_event_label, label)
        v.textSize(R.id.widget_next_event_label, LABEL_SP, fit.first.labelSize)
        v.event(R.id.widget_event_title, R.id.widget_event_date, first, fit.first, titleSp)
        v.labelled(R.id.widget_event_title, first.title, label, shown = fit.first.label)
        if (second != null && fit.second != null) v.event(R.id.widget_event2_title, R.id.widget_event2_date, second, fit.second, EVENT_SP)
    }

    private fun RemoteViews.event(@IdRes title: Int, @IdRes date: Int, event: WidgetEvent, fit: TitleFit, titleSp: Float) {
        setTextViewText(title, event.title)
        textSize(title, titleSp, fit.titleSize)
        setInt(title, "setMaxLines", fit.titleLines)
        show(date, event.date != null)
        setTextViewText(date, event.date.orEmpty())
        textSize(date, TEXT_SP, fit.lineSize)
        setInt(date, "setMaxLines", fit.lineLines.coerceAtLeast(1))
    }

    @DrawableRes
    private fun chipBackground(status: DueStatus?, dynamic: Boolean): Int = when (status) {
        DueStatus.OVERDUE -> if (dynamic) R.drawable.widget_dyn_chip_overdue else R.drawable.widget_chip_overdue
        DueStatus.DUE_SOON -> if (dynamic) R.drawable.widget_dyn_chip_soon else R.drawable.widget_chip_soon
        else -> if (dynamic) R.drawable.widget_dyn_chip_ok else R.drawable.widget_chip_ok
    }

    @ColorRes
    internal fun chipText(status: DueStatus?, dynamic: Boolean = false): Int = when (status) {
        DueStatus.OVERDUE -> if (dynamic) R.color.widget_dyn_overdue_text else R.color.widget_overdue_text
        DueStatus.DUE_SOON -> if (dynamic) R.color.widget_dyn_soon_text else R.color.widget_soon_text
        else -> if (dynamic) R.color.widget_dyn_ok_text else R.color.widget_ok_text
    }

    /** Ролите на цветовете: фирмен ресурс и динамичен (при „Цветове от тапета“) на една и съща роля. */
    internal enum class Tone(@ColorRes val brand: Int, @ColorRes val dyn: Int) {
        TITLE(R.color.widget_title, R.color.widget_dyn_title),
        TEXT(R.color.widget_text, R.color.widget_dyn_text),
        MUTED(R.color.widget_muted, R.color.widget_dyn_muted),
        EVENT_DATE(R.color.widget_event_date, R.color.widget_dyn_event_date),
        BUTTON_TEXT(R.color.widget_button_text, R.color.widget_dyn_button_text),
        TONAL_TEXT(R.color.widget_tonal_text, R.color.widget_dyn_tonal_text),
    }

    /**
     * Цветът на роля върху изглед — задава се ВИНАГИ, и за фирмения: началният екран може да приложи
     * новия изглед върху стария (reapply) и останалите динамични цветове иначе биха се запазили.
     */
    internal fun RemoteViews.tone(context: Context, @IdRes id: Int, tone: Tone, dynamic: Boolean) =
        textColor(context, id, if (dynamic) tone.dyn else tone.brand)

    /** Общият фон и надписите на оформлението — във фирмени или динамични цветове. */
    private fun skin(context: Context, v: RemoteViews, dynamic: Boolean, small: Boolean) {
        v.setInt(android.R.id.background, "setBackgroundResource", if (dynamic) R.drawable.widget_dyn_background else R.drawable.widget_background)
        v.tone(context, R.id.widget_title, Tone.TITLE, dynamic)
        v.tone(context, R.id.widget_next_event_label, Tone.MUTED, dynamic)
        v.tone(context, R.id.widget_event_title, Tone.TEXT, dynamic)
        v.tone(context, R.id.widget_event_date, Tone.EVENT_DATE, dynamic)
        v.tone(context, R.id.widget_event2_title, Tone.TEXT, dynamic)
        v.tone(context, R.id.widget_event2_date, Tone.EVENT_DATE, dynamic)
        v.tone(context, R.id.widget_no_events, Tone.MUTED, dynamic)
        v.tone(context, R.id.widget_loans_total, Tone.MUTED, dynamic)
        v.tone(context, R.id.widget_open_text, Tone.MUTED, dynamic)
        if (small) {
            v.tone(context, R.id.widget_next_due_label, Tone.MUTED, dynamic)
            v.tone(context, R.id.widget_due_line, Tone.TEXT, dynamic)
            return
        }
        GroupRows.forEach { (_, _, text) -> v.tone(context, text, Tone.TEXT, dynamic) }
        v.setInt(R.id.widget_scan, "setBackgroundResource", if (dynamic) R.drawable.widget_dyn_button_bg else R.drawable.widget_button_bg)
        v.setInt(R.id.widget_catalog, "setBackgroundResource", if (dynamic) R.drawable.widget_dyn_tonal_bg else R.drawable.widget_tonal_bg)
        v.setInt(R.id.widget_sign_in, "setBackgroundResource", if (dynamic) R.drawable.widget_dyn_tonal_bg else R.drawable.widget_tonal_bg)
        v.tone(context, R.id.widget_scan, Tone.BUTTON_TEXT, dynamic)
        v.tone(context, R.id.widget_catalog, Tone.TONAL_TEXT, dynamic)
        v.tone(context, R.id.widget_sign_in, Tone.TONAL_TEXT, dynamic)
        v.tone(context, R.id.widget_guest_text, Tone.TEXT, dynamic)
        // Смяната на фона (drawable с отстъп) нулира вътрешния отстъп на бутона — затова отстъпът СЛЕД фона:
        // 10 dp от всички страни (отгоре и отдолу е отстъпът на фона = видимото хапче 28 dp в поле 48 dp).
        val pad = (10 * context.resources.displayMetrics.density).roundToInt()
        v.setViewPadding(R.id.widget_scan, pad, pad, pad, pad)
        v.setViewPadding(R.id.widget_catalog, pad, pad, pad, pad)
        v.setViewPadding(R.id.widget_sign_in, pad, pad, pad, pad)
    }

    /**
     * Цвят на текста от ресурс: от Android 12 се чете при показването (ден/нощ и динамичните
     * цветове на началния екран); по-рано — сега, по темата на системата.
     */
    internal fun RemoteViews.textColor(context: Context, @IdRes id: Int, @ColorRes color: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) setColorStateList(id, "setTextColor", color)
        else setTextColor(id, context.getColor(color))
    }

    /** Отваря приложението на дадена връзка — през собствения (неекспортиран) вход, като известията. */
    internal fun link(context: Context, link: String, requestCode: Int = REQUEST_CODE): PendingIntent =
        activity(context, LaunchIntents.openLink(context, link), requestCode)

    internal fun openApp(context: Context): PendingIntent =
        activity(context, Intent(context, MainActivity::class.java).setAction(Intent.ACTION_MAIN))

    /** Изричен intent, неизменим PendingIntent. */
    private fun activity(context: Context, intent: Intent, requestCode: Int = REQUEST_CODE): PendingIntent = PendingIntent.getActivity(
        context,
        requestCode,
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}

/** RemoteViews приема до 16 размера. */
private const val MAX_SIZES = 16

/**
 * За кои размери да е изгледът на копие с опции [options]: точните, в които го показва началният екран — от Android 12
 * всичките (изправен, легнал, разгънат), по-рано и при по-стар начален екран — за легнал и за изправен телефон. От
 * Android 12 след тях са и готовите [ready]: докато точните не са съобщени и докато копието се преоразмерява, системата
 * взима най-близкия, който се побира. [unknown] — по-рано, докато размерът не е съобщен.
 */
internal fun sizesOf(options: Bundle?, ready: List<SizeF>, unknown: SizeF): List<SizeF> {
    fun dp(key: String): Float = (options?.getInt(key) ?: 0).toFloat()
    fun SizeF.known() = width > 0 && height > 0
    val landscape = SizeF(dp(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH), dp(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT))
    val portrait = SizeF(dp(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH), dp(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT))
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return listOf(landscape, portrait).map { if (it.known()) it else unknown }.distinct()
    val sizes = options?.let { BundleCompat.getParcelableArrayList(it, AppWidgetManager.OPTION_APPWIDGET_SIZES, SizeF::class.java) }.orEmpty()
    val exact = sizes.filter { it.known() }.ifEmpty { listOf(landscape, portrait).filter { it.known() } }
    return (exact + ready).distinct().take(MAX_SIZES)
}

/** Изгледите за [sizes] (от [sizesOf]) — един RemoteViews, от който системата избира. */
internal fun sizedViews(sizes: List<SizeF>, build: (SizeF) -> RemoteViews): RemoteViews = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> RemoteViews(sizes.associateWith(build))
    sizes.size == 1 -> build(sizes.single())
    else -> RemoteViews(build(sizes[0]), build(sizes[1]))
}
