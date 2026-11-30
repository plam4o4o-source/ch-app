package org.chyavorec.app.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import androidx.annotation.DrawableRes
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.openNowText
import org.chyavorec.core.logFailure
import org.chyavorec.domain.model.OpenStatus
import org.chyavorec.domain.model.OpeningHours
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Работното време в уиджета: надписът (както „Отворено сега“ в приложението) и точката пред него. */
internal data class WidgetOpen(val text: String, @DrawableRes val dot: Int)

/**
 * „Отворено до 16:30“ / „Затваря скоро — до 16:30“ / „Затворено · пон. 08:00“ към [now] — правилата
 * на [org.chyavorec.app.ui.components.OpenNowBadge], но затвореното е в кратък вид ([widgetOpenText]):
 * редът е до бутоните и с цялото име. `null`, ако не се знае. [context] е с езика на приложението.
 */
internal fun widgetOpen(context: Context, hours: OpeningHours, now: Instant): WidgetOpen? {
    val zoned = now.atZone(OpeningHours.ZONE)
    val status = hours.status(zoned)
    val text = widgetOpenText(context.resources, status, zoned.toLocalDate()) ?: return null
    val dot = when (status) {
        is OpenStatus.Open -> R.drawable.widget_dot_open
        is OpenStatus.ClosingSoon -> R.drawable.widget_dot_soon
        else -> R.drawable.widget_dot_closed
    }
    return WidgetOpen(text, dot)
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
 * будене. Алармата е RTC без събуждане и с прозорец — заспал телефон не се буди заради нея:
 * изпълнява се при следващото събуждане, т.е. когато началният екран пак се вижда. Всяко
 * опресняване я пренасрочва ([schedule]); без работно време или без копия — няма аларма.
 */
internal object WidgetStatusAlarm {
    const val ACTION = "org.chyavorec.app.widget.OPEN_STATUS"

    /** Колко може да закъснее (системата обединява алармите в прозореца). */
    const val WINDOW_MS = 2 * 60 * 1000L

    /** Запас след самата граница — да не се събуди миг преди нея и да покаже стария надпис. */
    const val MARGIN_MS = 1_000L

    private const val REQUEST_CODE = 901

    /** Кога да се опресни: следващата смяна след [now] (с [MARGIN_MS]); `null` — без работно време. */
    fun nextRefresh(hours: OpeningHours?, now: Instant): Instant? =
        hours?.nextChange(now.atZone(OpeningHours.ZONE))?.plusMillis(MARGIN_MS)

    fun schedule(context: Context, at: Instant?) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        runCatching {
            if (at == null) alarms.cancel(intent(context))
            else alarms.setWindow(AlarmManager.RTC, at.toEpochMilli(), WINDOW_MS, intent(context))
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
