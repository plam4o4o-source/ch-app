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
import org.chyavorec.app.MainActivity
import org.chyavorec.app.R
import org.chyavorec.app.ui.navigation.LaunchIntents
import org.chyavorec.domain.model.DueStatus
import kotlin.math.roundToInt

/**
 * RemoteViews на уиджета от оформленията layout/widget_small и layout/widget_wide.
 * Размери: малък 2×2 — един главен ред (следващ срок или събитие); широк 4×2 — срокове +
 * събитие + бутони; високите — до 3 реда срокове, а без заемания — 2 събития. Без вход широкият
 * кани към входа до събитията. Под името — работното време сега (в малкия — само във високия). Името в
 * заглавката — цяло само където се побира до бутоните; иначе кратко или само емблемата
 * (най-тесният, 3×2, показва при заемания само сроковете — датите не се събират в половин ширина).
 * От Android 12 — карта „размер → изглед“ (системата избира най-големия, който се побира);
 * по-рано — по размера от опциите на копието, отделно за хоризонтален и вертикален екран.
 * Цветове: фирмените (пергамент, злато, бордо; ден/нощ) на всички версии; само при включено
 * „Цветове от тапета“ (Android 12+, [WidgetState.dynamic]) — динамичните на системата (widget_dyn_*).
 * Предпазен клон: ако домакинът въпреки това съобщи keyguard (OPTION_APPWIDGET_HOST_CATEGORY), копието е
 * без данни за заемания. Уиджетът е само за началния екран (widget_info.xml), клонът е вторична защита.
 * Текстовете — от подадения контекст: той е с езика на приложението (WidgetUpdater).
 */
internal object WidgetViews {
    val SmallSize = SizeF(110f, 100f)
    val SmallTallSize = SizeF(110f, 150f)
    val WideSize = SizeF(250f, 100f)
    val WideTallSize = SizeF(250f, 150f)

    /** Широк с място за краткото име до бутоните (по-тесният — само емблемата). */
    private const val SHORT_TITLE_WIDTH = 300f

    /** Широк с място за цялото име до бутоните (с полетата им) — 4 клетки на повечето телефони. */
    private const val FULL_TITLE_WIDTH = 345f
    val FullWideSize = SizeF(FULL_TITLE_WIDTH, 100f)
    val FullWideTallSize = SizeF(FULL_TITLE_WIDTH, 150f)

    private const val TALL_HEIGHT = 150f

    private val Sizes = listOf(SmallSize, SmallTallSize) +
        listOf(WideSize.width, SHORT_TITLE_WIDTH, FULL_TITLE_WIDTH).flatMap { w -> listOf(SizeF(w, 100f), SizeF(w, TALL_HEIGHT)) }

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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return RemoteViews(Sizes.associateWith { build(context, state, it) })
        }
        val minW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) ?: 0
        val minH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT) ?: 0
        val maxW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH) ?: 0
        val maxH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT) ?: 0
        // Без размер (още не е съобщен) — като минималния в widget_info (широкият).
        if (minW <= 0 || minH <= 0) return build(context, state, WideSize)
        val landscape = pick(SizeF(maxW.toFloat(), minH.toFloat()))
        val portrait = pick(SizeF(minW.toFloat(), maxH.toFloat()))
        return if (landscape == portrait) build(context, state, landscape)
        else RemoteViews(build(context, state, landscape), build(context, state, portrait))
    }

    /** Копието е на заключения екран (предпазно: уиджетът е само `home_screen`; домакин може да съобщи keyguard, напр. таблет със скрийнсейвър). */
    internal fun isKeyguard(options: Bundle?): Boolean =
        options?.getInt(AppWidgetManager.OPTION_APPWIDGET_HOST_CATEGORY, -1) == AppWidgetProviderInfo.WIDGET_CATEGORY_KEYGUARD

    /** Най-големият от размерите, който се побира в [available]; ако никой — най-малкият. */
    internal fun pick(available: SizeF): SizeF =
        Sizes.filter { it.width <= available.width && it.height <= available.height }.maxByOrNull { it.width * it.height }
            ?: Sizes.minBy { it.width * it.height }

    /** Изгледът за размер [size] (един от [Sizes] или по-голям). */
    fun build(context: Context, state: WidgetState, size: SizeF): RemoteViews {
        val tall = size.height >= TALL_HEIGHT
        if (size.width < WideSize.width) return small(context, state, tall)
        val title = when {
            size.width >= FULL_TITLE_WIDTH -> Title.FULL
            size.width >= SHORT_TITLE_WIDTH -> Title.SHORT
            else -> Title.LOGO
        }
        return wide(context, state, maxGroups = if (tall) 3 else 2, tall = tall, title = title)
    }

    /** Името в заглавката: цяло, кратко („Читалище“) или само емблемата (с описание за TalkBack). */
    private enum class Title { FULL, SHORT, LOGO }

    /** Малкият вариант (2×2): следващият срок, а без заемания — следващото събитие (високият — две). */
    private fun small(context: Context, state: WidgetState, tall: Boolean): RemoteViews {
        val v = RemoteViews(context.packageName, R.layout.widget_small)
        labels(context, v, Title.SHORT)
        // Работното време — в по-високия (в ниския няма място под краткото име и срока).
        openStatus(v, state.open.takeIf { tall })
        v.setTextViewText(R.id.widget_next_due_label, context.getString(R.string.widget_next_due))
        v.setOnClickPendingIntent(android.R.id.background, openApp(context))
        val nearest = state.groups.firstOrNull()
        if (state.loansTotal != null && nearest != null) {
            v.setViewVisibility(R.id.widget_loans, View.VISIBLE)
            v.setViewVisibility(R.id.widget_event_column, View.GONE)
            v.setTextViewText(R.id.widget_countdown, nearest.countdown)
            v.textColor(context, R.id.widget_countdown, chipText(nearest.status, state.dynamic))
            v.setTextViewText(R.id.widget_due_line, nearest.line)
            v.setViewVisibility(R.id.widget_loans_total, if (state.groups.size > 1) View.VISIBLE else View.GONE)
            v.setTextViewText(R.id.widget_loans_total, state.loansTotal)
            v.setOnClickPendingIntent(R.id.widget_loans, link(context, "my/loans"))
        } else {
            v.setViewVisibility(R.id.widget_loans, View.GONE)
            v.setViewVisibility(R.id.widget_event_column, View.VISIBLE)
            events(context, v, state, titleSp = 15f, max = if (tall) MAX_WIDGET_EVENTS else 1)
        }
        skin(context, v, state.dynamic, small = true)
        return v
    }

    /** Широкият вариант (4×2): бутони, до [maxGroups] срока и следващото събитие (без заемания и висок — две). */
    private fun wide(context: Context, state: WidgetState, maxGroups: Int, tall: Boolean, title: Title): RemoteViews {
        val v = RemoteViews(context.packageName, R.layout.widget_wide)
        labels(context, v, title)
        openStatus(v, state.open)
        v.setTextViewText(R.id.widget_scan, context.getString(R.string.shortcut_scan))
        v.setTextViewText(R.id.widget_catalog, context.getString(R.string.shortcut_catalog))
        v.setOnClickPendingIntent(android.R.id.background, openApp(context))
        v.setOnClickPendingIntent(R.id.widget_scan, link(context, "scan"))
        v.setOnClickPendingIntent(R.id.widget_catalog, link(context, "catalog"))
        val loans = state.hasLoans
        v.setViewVisibility(R.id.widget_loans, if (loans) View.VISIBLE else View.GONE)
        // Най-тесният (3×2) със заемания — само сроковете: в половин ширина датите не се събират до етикетите.
        val event = !loans || title != Title.LOGO
        v.setViewVisibility(R.id.widget_event_column, if (event) View.VISIBLE else View.GONE)
        // Без вход — до събитията покана за вход (в най-тесния събитията са на цялата ширина).
        val guest = state.signedOut && !loans && title != Title.LOGO
        v.setViewVisibility(R.id.widget_guest, if (guest) View.VISIBLE else View.GONE)
        // Половината от отстъпа между колоните (другата е в съседната колона).
        val half = (6 * context.resources.displayMetrics.density).roundToInt()
        val gap = if (loans && event) half else 0
        v.setViewPadding(R.id.widget_event_column, gap, 0, if (guest) half else 0, 0)
        v.setViewPadding(R.id.widget_loans, 0, 0, gap, 0)
        v.setViewPadding(R.id.widget_guest, if (guest) half else 0, 0, 0, 0)
        if (guest) {
            v.setTextViewText(R.id.widget_guest_text, context.getString(R.string.widget_sign_in_hint))
            v.setTextViewText(R.id.widget_sign_in, context.getString(R.string.login_title))
            // Цялата колона (поне 48 dp с бутона) — към входа в „Моето“.
            v.setOnClickPendingIntent(R.id.widget_guest, link(context, "login"))
        }
        if (loans) {
            v.setTextViewText(R.id.widget_loans_total, state.loansTotal)
            val shown = state.groups.take(maxGroups)
            GroupRows.forEachIndexed { i, (row, chip, text) ->
                val g = shown.getOrNull(i)
                v.setViewVisibility(row, if (g != null) View.VISIBLE else View.GONE)
                if (g != null) {
                    v.setTextViewText(chip, g.countdown)
                    v.setInt(chip, "setBackgroundResource", chipBackground(g.status, state.dynamic))
                    v.textColor(context, chip, chipText(g.status, state.dynamic))
                    v.setTextViewText(text, g.short)
                }
            }
            v.setOnClickPendingIntent(R.id.widget_loans, link(context, "my/loans"))
        }
        if (event) events(context, v, state, titleSp = 14f, max = if (tall && !loans) MAX_WIDGET_EVENTS else 1)
        skin(context, v, state.dynamic, small = false)
        return v
    }

    /**
     * Постоянните надписи — от кода, на езика на приложението: от `@string` в оформлението
     * ги разчита началният екран със своя (системния) език, а данните са на езика на приложението.
     */
    private fun labels(context: Context, v: RemoteViews, title: Title) {
        val name = context.getString(R.string.widget_label)
        v.setViewVisibility(R.id.widget_title, if (title == Title.LOGO) View.GONE else View.VISIBLE)
        v.setTextViewText(R.id.widget_title, if (title == Title.FULL) name else context.getString(R.string.widget_label_short))
        // Само емблемата — тя носи името за TalkBack; иначе името е в текста до нея.
        v.setContentDescription(R.id.widget_logo, if (title == Title.LOGO) name else null)
        v.setTextViewText(R.id.widget_no_events, context.getString(R.string.widget_no_events))
    }

    /** „Отворено до 16:30“ под името (с цветна точка); [open] `null` — редът е скрит. */
    private fun openStatus(v: RemoteViews, open: WidgetOpen?) {
        v.setViewVisibility(R.id.widget_open, if (open != null) View.VISIBLE else View.GONE)
        if (open == null) return
        v.setTextViewText(R.id.widget_open_text, open.text)
        // TalkBack: пълният надпис с името („Читалище · …“) — видимият е съкратен.
        v.setContentDescription(R.id.widget_open_text, open.description)
        v.setImageViewResource(R.id.widget_open_dot, open.dot)
    }

    /**
     * До [max] предстоящи събития (докосване — към „Събития“) или „Няма предстоящи събития“;
     * още неизвестни (без кеш, теглят се във фон) — нищо.
     */
    private fun events(context: Context, v: RemoteViews, state: WidgetState, titleSp: Float, max: Int) {
        val shown = state.events?.take(max).orEmpty()
        val first = shown.firstOrNull()
        // Докосването е на цялата колона, не на всеки ред: вторият ред сам е ~36 dp (под 48 dp), а и
        // двата водят към „Събития“; TalkBack чете събитията заедно. Без събития — като фона (приложението);
        // задава се винаги, защото началният екран може да приложи новия изглед върху стария.
        v.setOnClickPendingIntent(R.id.widget_event_column, if (first != null) link(context, "events") else openApp(context))
        v.setViewVisibility(R.id.widget_event, if (first != null) View.VISIBLE else View.GONE)
        v.setViewVisibility(R.id.widget_no_events, if (state.events?.isEmpty() == true) View.VISIBLE else View.GONE)
        val second = shown.getOrNull(1)
        v.setViewVisibility(R.id.widget_event2, if (second != null) View.VISIBLE else View.GONE)
        if (first == null) return
        val label = if (second != null) R.string.widget_upcoming_events else R.string.widget_next_event
        v.setTextViewText(R.id.widget_next_event_label, context.getString(label))
        v.setTextViewText(R.id.widget_event_title, first.title)
        v.setTextViewTextSize(R.id.widget_event_title, TypedValue.COMPLEX_UNIT_SP, titleSp)
        v.date(R.id.widget_event_date, first.date)
        if (second == null) return
        v.setTextViewText(R.id.widget_event2_title, second.title)
        v.date(R.id.widget_event2_date, second.date)
    }

    private fun RemoteViews.date(@IdRes id: Int, date: String?) {
        setViewVisibility(id, if (date != null) View.VISIBLE else View.GONE)
        setTextViewText(id, date.orEmpty())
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
