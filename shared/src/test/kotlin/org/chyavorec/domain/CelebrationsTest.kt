package org.chyavorec.domain

import org.chyavorec.domain.model.Celebrations
import org.chyavorec.domain.model.HistoryItem
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CelebrationsTest {
    private fun returned(i: Int, title: String = "Книга $i") = HistoryItem("l$i", inv = i.toLong(), title = title, author = "Автор", dateOut = "2026-01-01", dateIn = "2026-01-20")

    @Test fun readBooksCountsReturnedDistinctBooks() {
        val history = (1..9).map { returned(it) } +
            // Препрочетена (същото заглавие и автор, друг екземпляр) — една книга.
            HistoryItem("again", inv = 99, title = "Книга 1", author = "Автор", dateOut = "2026-02-01", dateIn = "2026-02-10") +
            // Още у читателя — не е прочетена (не е върната).
            HistoryItem("open", inv = 50, title = "Нова", author = "Х", dateOut = "2026-03-01")
        assertEquals(9, Celebrations.readBooks(history))
        assertEquals(10, Celebrations.readBooks(history + returned(10)))
    }

    @Test fun tenthBookCelebratesOnceOnly() {
        assertFalse(Celebrations.readMilestone(9, emptySet()).celebrate)
        assertTrue(Celebrations.readMilestone(9, emptySet()).keys.isEmpty())
        val first = Celebrations.readMilestone(10, emptySet())
        assertEquals(10, first.value)
        assertEquals(setOf("read:10"), first.keys)
        // Записано — при следващото отваряне (и при 11, 12 …) нищо.
        val stored = first.keys
        assertNull(Celebrations.readMilestone(10, stored).value)
        assertNull(Celebrations.readMilestone(24, stored).value)
        assertTrue(Celebrations.readMilestone(24, stored).keys.isEmpty())
        // 25 — новото кръгло число, веднъж.
        val next = Celebrations.readMilestone(25, stored)
        assertEquals(25, next.value)
        assertNull(Celebrations.readMilestone(25, stored + next.keys).value)
    }

    @Test fun manyBooksAtOnceCelebrateOnlyTheHighestAndMarkTheRest() {
        val c = Celebrations.readMilestone(70, emptySet())
        assertEquals(50, c.value)
        assertEquals(setOf("read:10", "read:25", "read:50"), c.keys)
        // По-малките никога не изскачат после.
        assertNull(Celebrations.readMilestone(70, c.keys).value)
        assertEquals(100, Celebrations.readMilestone(100, c.keys).value)
    }

    @Test fun catalogueBookOnceADay() {
        val monday = LocalDate.of(2026, 12, 28)
        val first = Celebrations.dailyCatalogue(monday, emptySet())
        assertTrue(first.celebrate)
        assertTrue(first.keys.all(Celebrations::isDeviceKey), "не е на читателя — остава и след изход")
        // Същия ден — не пак.
        assertFalse(Celebrations.dailyCatalogue(monday, first.keys).celebrate)
        assertTrue(Celebrations.catalogueSeen(monday, first.keys))
        // На другия ден — пак, а вчерашната дата се маха: пази се само една.
        val next = Celebrations.dailyCatalogue(monday.plusDays(1), first.keys + "read:10")
        assertTrue(next.celebrate)
        assertEquals(first.keys, next.drop)
        assertEquals(setOf(Celebrations.catalogueDayKey(monday.plusDays(1))), next.keys)
        // Върнат назад часовник: денят не е отбелязан — показва се, без да трупа дати.
        val back = Celebrations.dailyCatalogue(monday, next.keys)
        assertTrue(back.celebrate)
        assertEquals(next.keys, back.drop)
    }

    @Test fun catalogueBookAfterTheOldOncePerInstallKey() {
        // 1.2.64 я показваше веднъж на инсталация: след обновяването идва още същия ден, а старият ключ се маха.
        val old = setOf(Celebrations.FIRST_CATALOGUE, Celebrations.FIRST_WANT)
        val today = LocalDate.of(2026, 12, 28)
        assertFalse(Celebrations.catalogueSeen(today, old))
        val claim = Celebrations.dailyCatalogue(today, old)
        assertTrue(claim.celebrate)
        assertEquals(setOf(Celebrations.FIRST_CATALOGUE), claim.drop)
        assertFalse(Celebrations.isDeviceKey(Celebrations.FIRST_CATALOGUE))
        assertFalse(Celebrations.isDeviceKey(Celebrations.readKey(10)))
        assertFalse(Celebrations.isDeviceKey(Celebrations.yearKey(2026)))
    }

    @Test fun firstWantToReadOnceEvenAfterEmptyingTheList() {
        val first = Celebrations.firstWant(1, emptySet())
        assertTrue(first.celebrate)
        assertNull(Celebrations.firstWant(1, first.keys).value, "изпразнен и напълнен наново — не пак")
        // Който вече има книги в списъка, не празнува „първата“ — но ключът се записва.
        val existing = Celebrations.firstWant(4, emptySet())
        assertFalse(existing.celebrate)
        assertEquals(setOf(Celebrations.FIRST_WANT), existing.keys)
        assertNull(Celebrations.firstWant(1, existing.keys).value)
        assertFalse(Celebrations.firstWant(0, emptySet()).celebrate)
    }

    @Test fun yearEndOncePerYear() {
        val y = Celebrations.yearEnd(2026, emptySet())
        assertEquals(2026, y.value)
        assertNull(Celebrations.yearEnd(2026, y.keys).value)
        assertEquals(2025, Celebrations.yearEnd(2025, y.keys).value)
    }
}
