package org.chyavorec.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import kotlinx.coroutines.flow.first
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.tile.CardTile
import org.chyavorec.app.tile.MemberCardTile
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.AppClock
import org.chyavorec.core.BulgarianDates
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.DueStatus
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.LoanDueCalculator
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Надписите на една карта в уиджета „Моята карта“ — от най-пълния към най-краткия; кой се
 * показва, решава мястото ([MyCardWidgetViews]). Само състояние и дата: началният екран се вижда
 * от всеки, затова тук няма код, номер, име, заглавие или брой книги.
 */
internal data class CardLine(
    /** „Връщане до 28 декември“. */
    val headline: String,
    /** „остават 6 дни“ — до [headline] или в етикет; null — няма какво да се добави. */
    val detail: String? = null,
    /** „До 28 декември · остават 6 дни“ — в тясна карта. */
    val compact: String = headline,
    /** „до 28.12 · 6 дни“ — в ниската и тясна карта. */
    val short: String = compact,
    /** „до 28.12“ — под знака в най-тясната; null — само името на кода. */
    val tiny: String? = null,
    /** Цветът на срока; null — няма срок. */
    val status: DueStatus? = null,
) {
    /** „Връщане до 28 декември · остават 6 дни“. */
    val full: String get() = if (detail == null) headline else "$headline · $detail"
}

/** Какво показва уиджетът „Моята карта“ — чете се наново при всяко опресняване ([WidgetUpdater.updateCards]). */
internal data class CardWidgetState(
    /** Читателската карта (вход в библиотеката или запазена карта); null — няма. */
    val library: CardLine? = null,
    /** Има вход с членска карта на читалището. */
    val member: Boolean = false,
    /** „Цветове от тапета“ са включени (Android 12+) — за поканата; картите са с цветовете си, както в приложението. */
    val dynamic: Boolean = false,
)

/** Читателската карта на този телефон — откъде е и какво се знае за сроковете. */
internal sealed interface LibraryCard {
    /** Няма вход и няма запазена карта. */
    data object None : LibraryCard

    /** Карта, въведена на ръка (без вход) — има баркод, но не и заемания. */
    data object Saved : LibraryCard

    /** Вход има, но сроковете още не са теглени (или сесията временно не се чете). */
    data object Unknown : LibraryCard

    /** Включено е „Искай отключване за личните екрани“ — сроковете не се показват извън приложението. */
    data object Locked : LibraryCard

    data class Loans(val loans: List<Loan>) : LibraryCard
}

/**
 * Читателската карта от запазеното на телефона (без мрежа). `null` — сесията временно не се чете
 * ([AuthState.Unavailable] не е изход): уиджетът запазва показаното.
 */
internal suspend fun loadLibraryCard(context: Context, c: AppContainer): LibraryCard? {
    if (c.authRepository.state.value is AuthState.Unknown) c.authRepository.restore()
    return when (c.authRepository.state.value) {
        is AuthState.SignedIn ->
            if (c.settings.settings.first().requireUnlock) LibraryCard.Locked
            else c.libraryRepository.cachedLoans()?.data?.let { LibraryCard.Loans(it) } ?: LibraryCard.Unknown
        AuthState.SignedOut -> if (hasSavedCard(context)) LibraryCard.Saved else LibraryCard.None
        else -> null
    }
}

/** Има ли карта, въведена на ръка — само дали файлът съществува (без Keystore, номерът не трябва). */
private fun hasSavedCard(context: Context): Boolean = File(context.noBackupFilesDir, CardTile.CARD_FILE).exists()

/** Има ли вход с членска карта; временно нечетима сесия (файлът ѝ е на диска) не е изход — както при прекия път. */
internal suspend fun loadMemberCard(context: Context, c: AppContainer): Boolean =
    c.memberCardRepository.ensureLoaded() != null || MemberCardTile.active(context)

/** Надписите за читателската карта към [today]; null — няма карта. [context] е с езика на приложението. */
internal fun libraryLine(context: Context, card: LibraryCard, today: LocalDate): CardLine? = when (card) {
    LibraryCard.None -> null
    LibraryCard.Saved -> CardLine(context.getString(R.string.mycard_widget_saved), compact = context.getString(R.string.tile_card_label))
    LibraryCard.Unknown -> CardLine(context.getString(R.string.mycard_widget_unknown))
    LibraryCard.Locked -> lockedLine(context)
    is LibraryCard.Loans -> loansLine(context, card.loans, today)
}

/** Сроковете не се показват извън приложението („Искай отключване…“, заключен екран). */
internal fun lockedLine(context: Context) =
    CardLine(context.getString(R.string.mycard_widget_locked), compact = context.getString(R.string.mycard_widget_locked_short))

/** Най-близкият срок (най-отдавна просроченият е пръв), „Няма заети книги“ или заети без срок. */
private fun loansLine(context: Context, loans: List<Loan>, today: LocalDate): CardLine {
    if (loans.isEmpty()) return CardLine(context.getString(R.string.mycard_widget_none))
    val due = loans.mapNotNull { LoanDueCalculator.parse(it.dueOn) }.minOrNull()
        ?: return CardLine(context.getString(R.string.mycard_widget_undated), tiny = context.getString(R.string.widget_no_due_date))
    val res = context.resources
    val calc = LoanDueCalculator()
    val left = calc.daysLeft(due, today).toInt()
    val day = longDay(context, due)
    val status = calc.status(due, today)
    return when {
        left < 0 -> CardLine(
            headline = context.getString(R.string.mycard_widget_overdue, day),
            detail = res.getQuantityString(R.plurals.mycard_widget_days_ago, -left, -left),
            compact = context.getString(R.string.mycard_widget_overdue_compact, res.getQuantityString(R.plurals.mycard_widget_days, -left, -left)),
            tiny = context.getString(R.string.mycard_widget_overdue_tiny),
            status = status,
        )
        left == 0 -> CardLine(
            headline = context.getString(R.string.mycard_widget_today),
            detail = day,
            compact = context.getString(R.string.due_today),
            tiny = context.getString(R.string.widget_due_today),
            status = status,
        )
        else -> {
            val daysLeft = res.getQuantityString(R.plurals.due_days_left, left, left)
            val shortDay = Formatters.dayMonth(context, due)
            CardLine(
                headline = context.getString(R.string.mycard_widget_due, day),
                detail = daysLeft,
                compact = context.getString(R.string.mycard_widget_due_compact, day, daysLeft),
                short = context.getString(R.string.mycard_widget_due_short, shortDay, res.getQuantityString(R.plurals.mycard_widget_days, left, left)),
                tiny = context.getString(R.string.mycard_widget_due_tiny, shortDay),
                status = status,
            )
        }
    }
}

private val DAY_MONTH_LONG_EN: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)

/** „28 декември“ / „28 December“ — без година: срокът е близо. */
private fun longDay(context: Context, d: LocalDate): String =
    if (Formatters.isBulgarian(context)) "${d.dayOfMonth} ${BulgarianDates.monthName(d.monthValue)}" else d.format(DAY_MONTH_LONG_EN)

/** Двете карти с примерен срок — за генерирания преглед в избора на уиджети. */
internal fun previewCardState(context: Context): CardWidgetState {
    val sample = Loan(loanId = "preview", inv = null, title = "", author = "", dueOn = "2026-10-15")
    return CardWidgetState(libraryLine(context, LibraryCard.Loans(listOf(sample)), LocalDate.of(2026, 10, 12)), member = true)
}

/**
 * „Остават 6 дни“ се сменя в полунощ (българско време): една аларма без събуждане и без особено
 * разрешение, поставена като тази за работното време ([WidgetStatusAlarm]). Всяко опресняване я
 * пренасрочва; без читателска карта или без копия — няма аларма.
 */
internal object CardDateAlarm {
    const val ACTION = "org.chyavorec.app.widget.CARD_DATE"
    private const val REQUEST_CODE = 906

    fun nextMidnight(clock: AppClock): Instant =
        clock.today().plusDays(1).atStartOfDay(clock.zone()).toInstant().plusMillis(WidgetStatusAlarm.MARGIN_MS)

    fun schedule(context: Context, clock: AppClock) = WidgetStatusAlarm.set(context, intent(context), nextMidnight(clock), clock.now())

    fun cancel(context: Context) = WidgetStatusAlarm.set(context, intent(context), null)

    private fun intent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, MyCardWidgetReceiver::class.java).setAction(ACTION),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}

/**
 * Уиджет „Моята карта“: най-близкият срок и с едно докосване — баркодът на читателската карта или
 * QR кодът на членската (отварят се в приложението, зад отключването на личните екрани, ако е включено).
 * Опреснява се от [WidgetUpdater] при промяна на заеманията, вход/изход, език и тема, и в полунощ.
 */
class MyCardWidgetReceiver : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        inWidgetScope { WidgetUpdater.updateCards(context, appWidgetIds, fallback = true) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            // Нов ден, сверен часовник или нова часова зона — „остават N дни“ наново.
            CardDateAlarm.ACTION, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED ->
                inWidgetScope { WidgetUpdater.refreshCards(context) }
            else -> super.onReceive(context, intent)
        }
    }

    /** Последното копие е махнато. */
    override fun onDisabled(context: Context) = WidgetUpdater.cardsRemoved(context)

    /** Под Android 12 изгледът се избира по новия размер (от 12 — системата, от картата с размери). */
    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || WidgetViews.isKeyguard(newOptions)) {
            inWidgetScope { WidgetUpdater.updateCards(context, intArrayOf(appWidgetId), fallback = true) }
        }
    }
}
