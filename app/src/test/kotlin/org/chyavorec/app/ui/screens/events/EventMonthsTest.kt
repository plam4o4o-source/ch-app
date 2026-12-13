package org.chyavorec.app.ui.screens.events

import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventCalendar
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Събитията по месеци (залепените заглавки) и „след N дни“ до предстоящите (вълна 31). */
class EventMonthsTest {
    private val today = LocalDate.of(2026, 12, 13)

    private fun ev(id: String, date: String?, end: String? = null, month: String? = null) =
        Event(id = id, title = id, date = date, sourceUrl = "", endDate = end, month = month)

    @Test fun groupsByMonthInListOrderWithCounts() {
        val list = EventCalendar.current(
            listOf(
                ev("bogoyavlenie", "2027-01-06"),
                ev("koleda", "2026-12-18", end = "2026-12-23"),
                ev("pelin", null, month = "2026-12"),
                ev("ignazhden", "2026-12-20"),
                ev("eco", "2027-01-05"),
            ),
            today,
        )
        val groups = EventMonths.group(list, today)
        assertEquals(listOf(YearMonth.of(2026, 12), YearMonth.of(2027, 1)), groups.map { it.month })
        // Без ден — под месеца си, след датираните в него.
        assertEquals(listOf("koleda", "ignazhden", "pelin"), groups[0].events.map { it.id })
        assertEquals(listOf("eco", "bogoyavlenie"), groups[1].events.map { it.id })
    }

    /** Многодневна проява от ноември, която още тече — под днешния месец, а не под „Ноември“ с една проява. */
    @Test fun ongoingRangeFromLastMonthIsUnderTheCurrentMonth() {
        val now = LocalDate.of(2026, 12, 1)
        val list = EventCalendar.current(listOf(ev("expo", "2026-11-28", end = "2026-12-05"), ev("spin", "2026-12-01")), now)
        val groups = EventMonths.group(list, now)
        assertEquals(listOf(YearMonth.of(2026, 12)), groups.map { it.month })
        assertEquals(2, groups.single().events.size)
    }

    @Test fun daysUntilStart() {
        assertEquals(0, EventMonths.daysUntil(ev("a", "2026-12-13"), today), "днес")
        assertEquals(1, EventMonths.daysUntil(ev("a", "2026-12-14"), today), "утре")
        assertEquals(5, EventMonths.daysUntil(ev("a", "2026-12-18", end = "2026-12-23"), today))
        // Тече (започнала преди днес) — „днес“.
        assertEquals(0, EventMonths.daysUntil(ev("a", "2026-12-10", end = "2026-12-15"), today))
        assertEquals(EventMonths.HINT_MAX_DAYS, EventMonths.daysUntil(ev("a", today.plusDays(EventMonths.HINT_MAX_DAYS.toLong()).toString()), today))
        assertNull(EventMonths.daysUntil(ev("a", today.plusDays(EventMonths.HINT_MAX_DAYS + 1L).toString()), today), "далеч — само датата")
        assertNull(EventMonths.daysUntil(ev("a", "2026-12-12"), today), "минала")
        assertNull(EventMonths.daysUntil(ev("a", null, month = "2026-12"), today), "без ден")
    }

    @Test fun badgeWeekdaysUnderTheMonthHeader() {
        assertEquals(DayOfWeek.TUESDAY to null, EventMonths.badgeWeekdays(ev("a", "2026-12-01")))
        assertEquals(DayOfWeek.FRIDAY to DayOfWeek.WEDNESDAY, EventMonths.badgeWeekdays(ev("a", "2026-12-18", end = "2026-12-23")))
        // През два месеца и без ден — значката остава с месеца.
        assertNull(EventMonths.badgeWeekdays(ev("a", "2026-12-30", end = "2027-01-02")))
        assertNull(EventMonths.badgeWeekdays(ev("a", null, month = "2026-12")))
    }
}
