package org.chyavorec.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.util.Formatters
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.DueStatus
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.LoanDueCalculator
import java.time.LocalDate

/**
 * Заемания с един и същ срок. Заглавия на книги НЕ се пазят и не се показват —
 * началният екран се вижда от всеки; само брой, дата и колко остава.
 */
internal data class DueGroup(
    /** „утре“, „след 3 дни“, „просрочена“, „без срок“ … */
    val countdown: String,
    /** „15.10 · 2 книги“ (или само броя за заемания без срок) — малкият уиджет. Датата е първа: „…“ реже броя, не нея. */
    val line: String,
    /** До етикета в широкия уиджет: само датата за една книга, иначе [line]. */
    val short: String,
    /** null — без срок. */
    val status: DueStatus?,
    /** Само датата („15.10“) — където и [short] не се събира; null — без срок. */
    val day: String? = null,
)

/** Събитие в уиджета: заглавие и дата (с часа). */
internal data class WidgetEvent(val title: String, val date: String?)

/** Какво показва уиджетът — чете се наново при всяко опресняване ([WidgetUpdater]). */
internal data class WidgetState(
    /** Предстоящите събития, най-близкото първо; null — още не са известни (няма кеш), а не „няма събития“. */
    val events: List<WidgetEvent>?,
    /** „2 книги за връщане“; null — няма вход или няма заемания. */
    val loansTotal: String?,
    /** Сроковете, най-близкият пръв (заеманията без срок — накрая). */
    val groups: List<DueGroup>,
    /** „Цветове от тапета“ са включени (Android 12+) — динамичните цветове на системата вместо фирмените. */
    val dynamic: Boolean = false,
    /** Работното време сега („Отворено до 16:30“ / „Затворено · отваря утре в 08:00“); null — не се знае. */
    val open: WidgetOpen? = null,
    /** Без вход в профила — широкият уиджет кани към входа до събитията (а не стои наполовина празен). */
    val signedOut: Boolean = false,
) {
    val hasLoans: Boolean get() = loansTotal != null && groups.isNotEmpty()

    /**
     * Само събитията — без брой книги и срокове (и без покана за вход): на заключения екран ([WidgetViews.forWidget])
     * и при „Искай отключване за личните екрани“ ([WidgetUpdater]).
     */
    fun withoutLoans() = copy(loansTotal = null, groups = emptyList(), signedOut = false)
}

/** Без вход и без предстоящи събития. */
internal val EmptyWidgetState = WidgetState(emptyList(), null, emptyList())

/** Най-много толкова събития в уиджета (висок, без заемания). */
internal const val MAX_WIDGET_EVENTS = 2

/**
 * Предстоящите събития от кеша на приложението (без мрежа — тя е във фон, [WidgetUpdater]);
 * null — кеш няма.
 */
internal suspend fun loadWidgetEvents(c: AppContainer): List<Event>? =
    c.eventsRepository.cachedCurrent()?.data?.let { c.eventsRepository.upcoming(it) }

/**
 * Заеманията на влезлия читател от кеша. Празен списък — без вход; null — неизвестно:
 * сесията временно не се чете ([AuthState.Unavailable] не е изход) или заеманията още
 * не са зареждани — тогава уиджетът запазва показаното досега.
 */
internal suspend fun loadWidgetLoans(c: AppContainer): List<Loan>? {
    if (c.authRepository.state.value is AuthState.Unknown) c.authRepository.restore()
    return when (c.authRepository.state.value) {
        is AuthState.SignedIn -> c.libraryRepository.cachedLoans()?.data
        AuthState.SignedOut -> emptyList()
        else -> null
    }
}

/**
 * Състоянието от прочетените данни: сроковете (брой книги, дата, „утре“/„след 3 дни“/
 * „просрочена“; без заглавия) и предстоящите събития. [context] е с езика на приложението
 * ([org.chyavorec.app.util.AppLanguage.localized]) — и надписите, и датите са на него.
 */
internal fun widgetState(
    context: Context,
    events: List<Event>?,
    loans: List<Loan>,
    today: LocalDate,
    dynamic: Boolean = false,
    open: WidgetOpen? = null,
    signedOut: Boolean = false,
): WidgetState {
    val shown = events?.take(MAX_WIDGET_EVENTS)?.map { e ->
        // „18–23 декември 2026“; без обявен ден — месецът („декември 2026“).
        WidgetEvent(e.title, org.chyavorec.app.ui.screens.events.EventDates.labelWithTime(context, e, ", "))
    }
    val total = loans.size.takeIf { it > 0 }
        ?.let { context.resources.getQuantityString(R.plurals.widget_books_to_return, it, it) }
    return WidgetState(shown, total, dueGroups(context, loans, today), dynamic, open, signedOut)
}

/** Примерните данни на прегледа в избора на уиджети — като layout/widget_preview. */
internal fun previewWidgetState(context: Context): WidgetState {
    val date = context.getString(R.string.widget_preview_date)
    return WidgetState(
        events = listOf(WidgetEvent(context.getString(R.string.widget_preview_event), context.getString(R.string.widget_preview_event_date))),
        loansTotal = context.getString(R.string.widget_preview_books),
        groups = listOf(DueGroup(context.getString(R.string.widget_preview_due), date, date, DueStatus.DUE_SOON, date)),
    )
}

/** Групира заеманията по срок (най-близкият пръв); без заглавия — само брой и дата. */
internal fun dueGroups(context: Context, loans: List<Loan>, today: LocalDate): List<DueGroup> {
    if (loans.isEmpty()) return emptyList()
    val calc = LoanDueCalculator()
    val byDate = loans.mapNotNull { LoanDueCalculator.parse(it.dueOn) }.groupingBy { it }.eachCount().toSortedMap()
    val dated = byDate.map { (date, books) ->
        val day = dayMonth(context, date)
        val line = day + " · " + books(context, books)
        DueGroup(countdown(context, calc.daysLeft(date, today), books), line, if (books > 1) line else day, calc.status(date, today), day)
    }
    val undated = loans.size - byDate.values.sum()
    if (undated == 0) return dated
    val line = books(context, undated)
    return dated + DueGroup(context.getString(R.string.widget_no_due_date), line, line, null)
}

/** „днес“, „утре“, „след N дни“, „просрочена/просрочени“ (по броя книги). */
private fun countdown(context: Context, days: Long, books: Int): String = when {
    days < 0 -> context.resources.getQuantityString(R.plurals.widget_due_overdue, books)
    days == 0L -> context.getString(R.string.widget_due_today)
    days == 1L -> context.getString(R.string.widget_due_tomorrow)
    else -> context.resources.getQuantityString(R.plurals.widget_due_in_days, days.toInt(), days.toInt())
}

/** Кратка дата без година — мястото в уиджета е малко: „15.10“ / „15 Oct“ (както в „Моите книги“). */
private fun dayMonth(context: Context, d: LocalDate): String = Formatters.dayMonth(context, d)

private fun books(context: Context, n: Int): String =
    context.resources.getQuantityString(R.plurals.widget_books_count, n, n)

/**
 * Уиджет „Читалище Яворец“ за началния екран — обикновен AppWidgetProvider с RemoteViews
 * (оформленията layout/widget_*, [WidgetViews]). Името на класа е същото като на предишния
 * (Glance) приемник — вече добавените на началния екран копия продължават да работят.
 */
class ChitalishteWidgetReceiver : AppWidgetProvider() {

    /** Ново копие, обновяване на приложението, рестарт — данните се четат и се показват. */
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        inBackground { WidgetUpdater.update(context, appWidgetIds, fallback = true) }
    }

    /**
     * Сменен език — на телефона или (Android 13+) само на приложението от системните му
     * настройки: системата буди приемника и при затворено приложение, а процесът вече е с
     * новия език. Останалите действия — както в AppWidgetProvider.
     */
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_LOCALE_CHANGED -> inBackground { WidgetUpdater.refreshForLanguage(context) }
            // Сменя се надписът за работното време (отваря, затваря скоро, затваря, полунощ) — WidgetStatusAlarm.
            // Сверен часовник или нова часова зона — надписът и алармата се смятат наново, вместо
            // да се чака аларма, насрочена по стария час.
            WidgetStatusAlarm.ACTION, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED ->
                inBackground { WidgetUpdater.refreshMain(context) }
            else -> super.onReceive(context, intent)
        }
    }

    /** Последното копие е махнато — и алармата за работното време. */
    override fun onDisabled(context: Context) {
        WidgetStatusAlarm.cancel(context)
    }

    /**
     * Нов размер на копието — изгледът се прави точно за него ([sizedViews]); копие, преместено на заключения екран,
     * получава изглед без заемания. От Android 12 дотогава стои най-близкият готов размер — не се чете ли нещо в
     * момента, той остава.
     */
    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        val must = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || WidgetViews.isKeyguard(newOptions)
        inBackground { WidgetUpdater.update(context, intArrayOf(appWidgetId), fallback = must) }
    }

    /** Извън главната нишка; приемникът живее, докато [block] свърши (goAsync — до ~10 с). */
    private fun inBackground(block: suspend () -> Unit) = inWidgetScope(block)
}
