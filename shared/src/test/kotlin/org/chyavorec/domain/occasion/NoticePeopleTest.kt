package org.chyavorec.domain.occasion

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NoticePeopleTest {
    private val from = LocalDate.of(2026, 12, 24)

    @Test fun cleansAndLimits() {
        assertEquals("Стефан", NoticePeople.clean("  сТЕФАН 7!"))
        assertEquals("Анна-Мария", NoticePeople.clean("анна-мария-"))
        assertNull(NoticePeople.clean(" - 12 "))
        assertEquals(listOf("Иван"), NoticePeople.add(listOf("Иван"), "ИВАН"))
        val full = (0 until NoticePeople.MAX).map { "Име" + ('а' + it / 30) + ('а' + it % 30) }
        assertEquals(NoticePeople.MAX, NoticePeople.sanitize(full).size)
        assertEquals(full.size, NoticePeople.add(NoticePeople.sanitize(full), "Стефан").size)
        assertTrue(NoticePeople.clean("а".repeat(99))!!.length <= NoticePeople.MAX_LENGTH)
    }

    /** Същото точно съвпадение като „Честит имен ден, …!“ в „Моето“ — за всяко име от календара. */
    @Test fun matchesExactlyLikeReaderNameDay() {
        val names = NameDays.all.flatMap { it.all }.distinct() + listOf("Христиан", "Ivan", "Анна-Мария", "Стефчо")
        for (d in 0L until 365L step 3) {
            val date = from.plusDays(d)
            val day = NameDays.on(date) ?: continue
            assertEquals(names.filter { ReaderNameDay.match(it, date) != null }, NoticePeople.celebrating(names, day), "$date")
        }
    }

    @Test fun upcomingDates() {
        val stefan = NoticePeople.upcoming("стефан", from).first()
        assertEquals(LocalDate.of(2026, 12, 27), stefan.date)
        assertEquals("Стефановден", stefan.day.feastBg)
        // Днешният ден също е „предстоящ“; отминалият — догодина.
        assertEquals(from, NoticePeople.upcoming("Бистра", from).first().date)
        assertEquals(LocalDate.of(2027, 12, 6), NoticePeople.upcoming("Никола", from).single().date)
        // Подвижен празник: Лазаровден 2027 е на 24 април.
        assertEquals(LocalDate.of(2027, 4, 24), NoticePeople.upcoming("Лазар", from).single().date)
        // Повече от един ден — подредени.
        val bogdan = NoticePeople.upcoming("Богдан", from).map { it.date }
        assertEquals(listOf(LocalDate.of(2027, 1, 6), LocalDate.of(2027, 1, 11)), bogdan)
        assertTrue(NoticePeople.upcoming("Христиан", from).isEmpty())
        // Всяко име от календара има ден и той е в следващите ~13 месеца.
        for (name in NameDays.all.flatMap { it.all }.distinct()) {
            val next = NoticePeople.upcoming(name, from)
            assertTrue(next.isNotEmpty() && next.all { !it.date.isBefore(from) && it.date.isBefore(from.plusDays(DayNoticePlan.HORIZON_DAYS)) }, name)
        }
    }
}
