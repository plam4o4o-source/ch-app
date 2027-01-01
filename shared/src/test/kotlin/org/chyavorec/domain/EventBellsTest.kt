package org.chyavorec.domain

import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventBells
import org.chyavorec.domain.model.EventBells.Fate
import org.chyavorec.domain.model.EventKeys
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Звънчето и промените в календара: мести се само при сигурност, отменя се при отпаднала проява. */
class EventBellsTest {
    private val today = LocalDate.of(2026, 11, 1)

    private fun ev(title: String, date: String, end: String? = null): Event {
        val d = LocalDate.parse(date)
        return Event(
            EventKeys.stable(d, end?.let(LocalDate::parse), YearMonth.from(d), title), title, date,
            sourceUrl = "https://example.org/events", endDate = end, month = date.take(7),
        )
    }

    private fun undated(title: String, month: String) =
        Event(EventKeys.stable(null, null, YearMonth.parse(month), title), title, null, sourceUrl = "https://example.org/events", month = month)

    private val poetry = ev("Вечер на поезията", "2026-11-20")
    private val other = ev("Игнажден", "2026-12-20")

    private fun fate(bell: Event, fresh: List<Event>, previous: List<Event>? = null, on: LocalDate = today) =
        EventBells.decide(bell.id, bell.title, fresh, previous, on)

    @Test fun unchangedEventKeepsItsBell() {
        assertEquals(Fate.Keep, fate(poetry, listOf(poetry, other), listOf(poetry)))
    }

    @Test fun movedEventTakesTheBellWithIt() {
        val moved = ev("„Вечер на поезията“", "2026-11-27")
        assertEquals(Fate.Move(moved), fate(poetry, listOf(moved, other), listOf(poetry, other)))
        // И без известен предишен календар (прекъснато опресняване).
        assertEquals(Fate.Move(moved), fate(poetry, listOf(moved, other)))
        // Удължена многодневна проява — друг ключ, същото начало.
        val fair = ev("Панаир", "2026-11-18", "2026-11-23")
        val longer = ev("Панаир", "2026-11-18", "2026-11-24")
        assertEquals(Fate.Move(longer), fate(fair, listOf(longer), listOf(fair)))
    }

    @Test fun removedEventLosesTheBell() {
        assertEquals(Fate.Drop, fate(poetry, listOf(other), listOf(poetry, other)))
        // Останала е без обявен ден — няма ден, преди който да се напомни.
        assertEquals(Fate.Drop, fate(poetry, listOf(other, undated("Вечер на поезията", "2026-11")), listOf(poetry)))
        // Преместена на вече минал ден.
        assertEquals(Fate.Drop, fate(poetry, listOf(other, ev("Вечер на поезията", "2026-10-30")), listOf(poetry)))
    }

    /** Миналите прояви остават в календара — звънче за тях вече няма за какво да напомня. */
    @Test fun pastEventStillInTheCalendarLosesTheBell() {
        val day = LocalDate.of(2026, 11, 20)
        assertEquals(Fate.Keep, fate(poetry, listOf(poetry, other), on = day), "в самия ден — остава")
        assertEquals(Fate.Drop, fate(poetry, listOf(poetry, other), on = day.plusDays(1)))
        assertEquals(Fate.Drop, fate(poetry, emptyList(), on = day.plusDays(1)), "и без календар")
        assertEquals(Fate.Keep, fate(poetry, emptyList(), on = day))
        // Многодневна: звънчето е преди началния ден.
        val fair = ev("Панаир", "2026-11-18", "2026-11-23")
        assertEquals(Fate.Keep, fate(fair, listOf(fair), on = LocalDate.of(2026, 11, 18)))
    }

    @Test fun recurringEventsAreNotMixedUp() {
        val a = ev("Репетиция", "2026-11-06")
        val b = ev("Репетиция", "2026-11-13")
        val c = ev("Репетиция", "2026-11-20")
        // Отпаднала е една от поредицата — звънчето не отива на друга.
        assertEquals(Fate.Drop, fate(b, listOf(a, c), listOf(a, b, c)))
        // Остава една, но и преди е имало повече от една — не е преместена.
        assertEquals(Fate.Drop, fate(b, listOf(c), listOf(b, c)))
        // Другите от поредицата са минали: предишният календар не е известен, но се вижда, че се повтаря.
        assertEquals(Fate.Drop, fate(b, listOf(a, c), null, LocalDate.of(2026, 11, 8)))
    }

    @Test fun nextYearsHolidayIsAnotherEvent() {
        val thisYear = ev("Коледен концерт", "2026-12-22")
        val nextYear = ev("Коледен концерт", "2027-12-22")
        assertEquals(Fate.Drop, fate(thisYear, listOf(other, nextYear), listOf(thisYear, nextYear)))
        val moved = ev("Коледен концерт", "2026-12-23")
        assertEquals(Fate.Move(moved), fate(thisYear, listOf(moved, nextYear), listOf(thisYear, nextYear)))
    }

    @Test fun missingYearSaysNothing() {
        // Календарът за 2027 временно го няма — звънчето за януари остава.
        val january = ev("Бабинден", "2027-01-21")
        assertEquals(Fate.Keep, fate(january, listOf(poetry, other), listOf(poetry, other, january)))
        assertEquals(Fate.Keep, fate(january, emptyList()))
        assertEquals(Fate.Drop, fate(january, listOf(other, ev("Трифон Зарезан", "2027-02-14"))))
    }

    @Test fun pastAndLegacyKeys() {
        assertEquals(Fate.Drop, fate(ev("Стара", "2025-10-01"), listOf(other)))
        assertEquals(Fate.Keep, EventBells.decide("event-07", "Игнажден", listOf(poetry), null, today))
        assertEquals(LocalDate.of(2026, 12, 18), EventKeys.dayOf("ev:2026-12-18~2026-12-23:коледа"))
        assertNull(EventKeys.dayOf("ev:2026-12:празник"))
        assertNull(EventKeys.dayOf("event-07"))
    }
}
