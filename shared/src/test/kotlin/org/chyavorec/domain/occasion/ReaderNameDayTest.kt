package org.chyavorec.domain.occasion

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReaderNameDayTest {
    private val christmas = LocalDate.of(2026, 12, 25)
    private val ivanovden = LocalDate.of(2027, 1, 7)

    @Test fun firstNameFromTheProfile() {
        assertEquals("Иван", ReaderNameDay.firstName("Иван Петров Иванов"))
        assertEquals("Иван", ReaderNameDay.firstName("  Иван   Петров "))
        assertEquals("Мария", ReaderNameDay.firstName("Петрова, Мария"))
        assertNull(ReaderNameDay.firstName(""))
        assertNull(ReaderNameDay.firstName("   "))
        assertNull(ReaderNameDay.firstName(null))
    }

    @Test fun matchesAnyNameOfTheDayIgnoringCase() {
        assertEquals("Христо", ReaderNameDay.match("Христо Стоянов", christmas))
        assertEquals("Христина", ReaderNameDay.match("христина петрова", christmas))
        // Вариантите са само тези от календара: Ицо е в него, Христиан — не.
        assertEquals("Ицо", ReaderNameDay.match("ИЦО Иванов", christmas))
        assertNull(ReaderNameDay.match("Христиан Колев", christmas))
        assertNull(ReaderNameDay.match("Христо Стоянов", ivanovden))
        // Без имен ден на датата.
        assertNull(ReaderNameDay.match("Христо Стоянов", LocalDate.of(2026, 12, 10)))
        // Име в средата на календарния ред (не от главните) и „Фамилия, Име“.
        assertEquals("Иво", ReaderNameDay.match("Иванов, Иво", ivanovden))
    }

    @Test fun noFuzzyGuessing() {
        // Част от име или общо начало не стига.
        assertNull(ReaderNameDay.match("Ива Петрова", christmas))
        assertNull(ReaderNameDay.match("Хрис Петров", christmas))
        assertNull(ReaderNameDay.match("Иванчо Маринов", ivanovden))
    }

    @Test fun latinAndDoubleNames() {
        assertEquals("Hristo", ReaderNameDay.match("Hristo Stoyanov", christmas))
        assertEquals("Анна-Мария", ReaderNameDay.match("анна-мария Петрова", LocalDate.of(2026, 12, 9)))
    }

    @Test fun onceForTheNameDayOfTheYear() {
        val first = ReaderNameDay.claim(christmas, emptySet())
        assertTrue(first.celebrate)
        assertEquals(setOf("nameday:2026-12-25"), first.keys)
        assertFalse(ReaderNameDay.claim(christmas, first.keys).celebrate)
        // Догодина — пак.
        assertTrue(ReaderNameDay.claim(christmas.plusYears(1), first.keys).celebrate)
    }
}
