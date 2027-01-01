package org.chyavorec.app.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.os.Build
import androidx.annotation.DrawableRes
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.openNowText
import org.chyavorec.core.logFailure
import org.chyavorec.domain.model.OpenStatus
import org.chyavorec.domain.model.OpeningHours
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Работното време в уиджета: надписът (както „Отворено сега“ в приложението) и точката пред него;
 * [description] — за TalkBack: пълният надпис с името („Читалище · Затворено · отваря в понеделник
 * в 08:00“), понеже видимият е съкратен и името може да е скрито (най-тесният уиджет); [short] — само
 * „Отворено“ или „Затворено“, където и [text] не се събира.
 */
internal data class WidgetOpen(val text: String, @DrawableRes val dot: Int, val description: String? = null, val short: String? = null)

/**
 * „Отворено до 16:30“ / „Затваря скоро — до 16:30“ / „Затворено · пон. 08:00“ към [now] — правилата
 * на [org.chyavorec.app.ui.components.OpenNowBadge], но затвореното е в кратък вид ([widgetOpenText]):
 * редът е до бутоните и с цялото име. `null`, ако не се знае. [context] е с езика на приложението.
 * [hours] — на ЧИТАЛИЩЕТО (редът е под името му); библиотеката е с други часове (само сутрин).
 */
internal fun widgetOpen(context: Context, hours: OpeningHours, now: Instant): WidgetOpen? {
    val zoned = now.atZone(OpeningHours.ZONE)
    val status = hours.status(zoned)
    val today = zoned.toLocalDate()
    val text = widgetOpenText(context.resources, status, today) ?: return null
    val dot = when (status) {
        is OpenStatus.Open -> R.drawable.widget_dot_open
        is OpenStatus.ClosingSoon -> R.drawable.widget_dot_soon
        else -> R.drawable.widget_dot_closed
    }
    val full = openNowText(context.resources, status, today) ?: text
    val short = context.getString(if (status is OpenStatus.Closed) R.string.widget_closed_short else R.string.widget_open_short)
    return WidgetOpen(text, dot, context.getString(R.string.open_now_centre, full), short)
}

private val HOUR_MINUTE: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/**
 * Надписът в уиджета — кратък, за да се събере до бутоните на 4×2 с цялото име (до
 * [WIDGET_OPEN_MAX_CHARS] знака): „Отворено до 16:30“ (както в приложението, [openNowText]),
 * „Затваря в 16:30“, „Затворено · днес 13:00“ / „· утре 08:00“ / „· пон. 08:00“. В приложението
 * надписите са пълните. `null` при [OpenStatus.Unknown].
 */
internal fun widgetOpenText(res: Resources, status: OpenStatus, today: LocalDate): String? {
    if (status is OpenStatus.ClosingSoon) return res.getString(R.string.widget_closing_at, status.until.format(HOUR_MINUTE))
    if (status !is OpenStatus.Closed) return openNowText(res, status, today)
    val day = status.nextOpen.toLocalDate()
    val time = status.nextOpen.toLocalTime().format(HOUR_MINUTE)
    return when (day) {
        today -> res.getString(R.string.widget_closed_opens_today, time)
        today.plusDays(1) -> res.getString(R.string.widget_closed_opens_tomorrow, time)
        else -> {
            val short = res.getString(R.string.widget_days_short).split(',').getOrElse(day.dayOfWeek.value - 1) { "" }
            res.getString(R.string.widget_closed_opens_on, short, time)
        }
    }
}

/** Най-дългият надпис за работното време, който се събира до бутоните на 4×2 с цялото име. */
internal const val WIDGET_OPEN_MAX_CHARS = 23

/**
 * Опресняването на уиджета, когато надписът за работното време се смени ([OpeningHours.nextChange]):
 * една аларма за следващия момент (отваряне, „затваря скоро“, затваряне, полунощ), не периодично
 * будене. Алармата е RTC без събуждане — заспал телефон не се буди заради нея: изпълнява се при
 * следващото събуждане, т.е. когато началният екран пак се вижда (и тогава надписът се смята
 * към момента — верен е). Всяко опресняване я пренасрочва ([schedule]); без работно време или без
 * копия — няма аларма.
 *
 * Точна аларма (setExact…) иска разрешението SCHEDULE_EXACT_ALARM/USE_EXACT_ALARM — не го ползваме.
 * Неточната се изпълнява до няколко секунди след границата така ([plan]):
 * - до Android 12 системата спазва малкия прозорец — [LEGACY_WINDOW_MS] след границата;
 * - от Android 12 прозорец под 10 мин. се разширява до min(10 мин., 75 % от времето до началото му),
 *   а алармите без събуждане идват в КРАЯ на прозореца (ако друга аларма не ги изпрати по-рано).
 *   Затова началото е изтеглено напред, а прозорецът свършва точно на границата (+[MARGIN_MS]) —
 *   системата няма какво да разшири. Изпратена по-рано (с чужда аларма) — надписът е верен
 *   (още преди границата) и алармата се пренасрочва с по-малко време до границата; под
 *   [UNFUZZED_MS] до нея неточната аларма изобщо не се отлага (без прозорец).
 */
internal object WidgetStatusAlarm {
    const val ACTION = "org.chyavorec.app.widget.OPEN_STATUS"

    /** Запас след самата граница — да не се изпълни миг преди нея и да покаже стария надпис. */
    const val MARGIN_MS = 1_000L

    /** До Android 12: прозорецът след границата (системата го спазва — без разширяване). */
    const val LEGACY_WINDOW_MS = 5_000L

    /** Android 12+: най-малкият прозорец, който системата приема без разширяване (AlarmManager: min_window). */
    const val MIN_WINDOW_MS = 10 * 60 * 1000L

    /**
     * Под толкова до момента неточната аларма (set) се изпълнява без отлагане: системата не размива
     * аларми по-близо от 10 s (MIN_FUZZABLE_INTERVAL) — с малко запас.
     */
    const val UNFUZZED_MS = 9_000L

    /** Делът от времето до началото, с който системата разширява прозореца (75 %): начало = 1 / 1,75 от пътя. */
    private const val STRETCH = 1.75

    private const val REQUEST_CODE = 901

    /**
     * Как да се постави алармата: [start] — началото (RTC, ms); [window] — дължината на прозореца
     * (`null` — неточна аларма без прозорец, set). Краят ([end]) е най-късното изпълнение.
     */
    data class Plan(val start: Long, val window: Long?) {
        val end: Long get() = start + (window ?: 0L)
    }

    /** Кога да се опресни: следващата смяна след [now] (с [MARGIN_MS]); `null` — без работно време. */
    fun nextRefresh(hours: OpeningHours?, now: Instant): Instant? =
        hours?.nextChange(now.atZone(OpeningHours.ZONE))?.plusMillis(MARGIN_MS)

    /** Алармата за момента [at] към [now] (ms) на Android [sdk] — виж описанието на [WidgetStatusAlarm]. */
    fun plan(at: Long, now: Long, sdk: Int): Plan {
        if (sdk < Build.VERSION_CODES.S) return Plan(at, LEGACY_WINDOW_MS)
        val left = at - now
        if (left < UNFUZZED_MS) return Plan(at, null)
        // Прозорецът [начало, at] трябва да е поне min(10 мин., 75 % от времето до началото) — точно толкова.
        val lead = maxOf(left - MIN_WINDOW_MS, (left / STRETCH).toLong())
        return Plan(now + lead, left - lead)
    }

    /** [now] — сегашният момент по часовника на приложението (в работа — системният). */
    fun schedule(context: Context, at: Instant?, now: Instant = Instant.now()) = set(context, intent(context), at, now)

    /** Алармата [target] за момента [at] ([plan]); `null` — отменя се. Ползва я и [CardDateAlarm]. */
    internal fun set(context: Context, target: PendingIntent, at: Instant?, now: Instant = Instant.now()) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        runCatching {
            if (at == null) {
                alarms.cancel(target)
            } else {
                val p = plan(at.toEpochMilli(), now.toEpochMilli(), Build.VERSION.SDK_INT)
                if (p.window == null) alarms.set(AlarmManager.RTC, p.start, target)
                else alarms.setWindow(AlarmManager.RTC, p.start, p.window, target)
            }
        }.logFailure("widget.open-alarm")
    }

    fun cancel(context: Context) = schedule(context, null)

    private fun intent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, ChitalishteWidgetReceiver::class.java).setAction(ACTION),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
