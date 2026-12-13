package org.chyavorec.app.ui.screens.events

import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventCalendar
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * Списъкът със събития по месеци (залепените заглавки „Декември 2026 · 2 събития“) и краткото
 * „след N дни“ / „утре“ / „днес“ до предстоящите. Чиста логика — без ресурси (тестват се в JVM).
 */
internal object EventMonths {

    /** Месецът [month] и проявите под него (в реда на списъка); `null` — проява без никаква дата. */
    data class Group(val month: YearMonth?, val events: List<Event>)

    /** До колко дни напред се показва „след N дни“ (по-далечните — само датата). */
    const val HINT_MAX_DAYS = 30

    /**
     * Под кой месец стои проявата: многодневната, започнала преди [today] (още тече) — под днешния
     * (иначе би имало заглавка „Ноември“ с една проява, която тече през декември); иначе — месецът ѝ
     * ([EventCalendar.yearMonth]; без ден — месецът, в който е обявена).
     */
    fun monthOf(e: Event, today: LocalDate): YearMonth? {
        val start = EventCalendar.start(e)
        if (start != null && start.isBefore(today)) return YearMonth.from(today)
        return EventCalendar.yearMonth(e)
    }

    /** Групите по месеци в реда на [events] (вече подредени хронологично — [EventCalendar.ORDER]). */
    fun group(events: List<Event>, today: LocalDate): List<Group> {
        val out = LinkedHashMap<YearMonth?, MutableList<Event>>()
        for (e in events) out.getOrPut(monthOf(e, today)) { mutableListOf() } += e
        return out.map { (month, list) -> Group(month, list) }
    }

    /**
     * След колко дни започва проявата: 0 — днес (или многодневната тече), 1 — утре, до [HINT_MAX_DAYS];
     * `null` — без ден, минала или по-далеч.
     */
    fun daysUntil(e: Event, today: LocalDate): Int? {
        val start = EventCalendar.start(e) ?: return null
        val end = EventCalendar.end(e) ?: start
        if (today.isAfter(end)) return null
        if (!today.isBefore(start)) return 0
        val days = ChronoUnit.DAYS.between(today, start)
        return if (days <= HINT_MAX_DAYS) days.toInt() else null
    }

    /**
     * Дните от седмицата за значката под месечната заглавка (месецът вече е в заглавката): един ден —
     * неговият („ВТ“); период в един месец — първият и последният („ПТ–СР“); период през два месеца
     * или без ден — `null` (значката остава с месеца).
     */
    fun badgeWeekdays(e: Event): Pair<DayOfWeek, DayOfWeek?>? {
        val start = EventCalendar.start(e) ?: return null
        val end = EventCalendar.end(e) ?: start
        if (!end.isAfter(start)) return start.dayOfWeek to null
        return if (YearMonth.from(start) == YearMonth.from(end)) start.dayOfWeek to end.dayOfWeek else null
    }
}
