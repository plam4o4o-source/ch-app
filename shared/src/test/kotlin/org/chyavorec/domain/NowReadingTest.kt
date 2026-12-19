package org.chyavorec.domain

import org.chyavorec.domain.model.DueStatus
import org.chyavorec.domain.model.HistoryItem
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.NowReading
import org.chyavorec.domain.model.OneYearAgo
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NowReadingTest {
    private val today = LocalDate.of(2026, 12, 19)

    private fun loan(id: String, due: String?, borrowed: String? = null, title: String = "Книга $id") =
        Loan(id, id.toLongOrNull(), title, "Автор", borrowedOn = borrowed, dueOn = due)

    @Test fun noLoansEmptyShelf() {
        assertTrue(NowReading.shelf(null, today).isEmpty())
        assertTrue(NowReading.shelf(emptyList(), today).isEmpty())
    }

    @Test fun overdueFirstThenByDueThenUndated() {
        val shelf = NowReading.shelf(
            listOf(
                loan("1", null, title = "Без срок"),
                loan("2", "2026-12-30"),
                loan("3", "2026-12-10"),
                loan("4", "2026-12-22", title = "Б"),
                loan("5", "2026-12-22", title = "А"),
            ),
            today,
        )
        assertEquals(listOf("3", "5", "4", "2", "1"), shelf.map { it.loan.loanId })
        assertEquals(DueStatus.OVERDUE, shelf[0].status)
        assertTrue(shelf[0].isOverdue)
        assertEquals(-9L, shelf[0].daysLeft)
        assertEquals(3L, shelf[1].daysLeft)
        assertEquals(DueStatus.DUE_SOON, shelf[1].status)
        assertEquals(DueStatus.PLENTY_OF_TIME, shelf[3].status)
        assertNull(shelf[4].daysLeft)
        assertNull(shelf[4].status)
        assertEquals(0f, shelf[4].ring)
    }

    @Test fun dueTodayIsZeroDaysAndEmptyRing() {
        val b = NowReading.shelf(listOf(loan("1", "2026-12-19", "2026-11-19")), today).single()
        assertEquals(0L, b.daysLeft)
        assertEquals(DueStatus.DUE_SOON, b.status)
        assertEquals(0f, b.ring)
    }

    @Test fun ringFillsByRemainingDays() {
        val borrowed = LocalDate.of(2026, 12, 1)
        val due = LocalDate.of(2026, 12, 31)
        // 30 дни срок, остават 12.
        assertEquals(12f / 30f, NowReading.ringFraction(borrowed, due, today), 1e-6f)
        // Току-що взета — пълен.
        assertEquals(1f, NowReading.ringFraction(borrowed, due, borrowed))
        // Днес е срокът — празен.
        assertEquals(0f, NowReading.ringFraction(borrowed, due, due))
        // Взета днес, връща се днес — срокът е поне ден.
        assertEquals(0f, NowReading.ringFraction(today, today, today))
    }

    @Test fun overdueRingIsFull() {
        assertEquals(1f, NowReading.ringFraction(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 1), today))
        assertEquals(1f, NowReading.ringFraction(null, LocalDate.of(2026, 12, 18), today))
    }

    @Test fun ringWithoutBorrowDateUsesUsualPeriod() {
        val due = today.plusDays(15)
        assertEquals(15f / NowReading.FALLBACK_PERIOD_DAYS, NowReading.ringFraction(null, due, today), 1e-6f)
        // Дата на заемане след срока (грешни данни) — също обичайният срок.
        assertEquals(15f / NowReading.FALLBACK_PERIOD_DAYS, NowReading.ringFraction(due.plusDays(3), due, today), 1e-6f)
        // Повече от обичайния срок напред — не прелива.
        assertEquals(1f, NowReading.ringFraction(null, today.plusDays(90), today))
    }

    @Test fun noDueDateEmptyRing() {
        assertEquals(0f, NowReading.ringFraction(LocalDate.of(2026, 12, 1), null, today))
    }

    @Test fun shelfToleratesDateTimes() {
        val b = NowReading.shelf(listOf(loan("1", "2026-12-24T00:00:00Z", "2026-12-04T10:00:00Z")), today).single()
        assertEquals(5L, b.daysLeft)
        assertEquals(0.25f, b.ring, 1e-6f)
    }
}

class OneYearAgoTest {
    private val today = LocalDate.of(2026, 12, 19)

    private fun item(id: String, out: String?, title: String = "Книга $id", inv: Long? = id.toLongOrNull()) =
        HistoryItem(id, inv, title, "Автор", dateOut = out, dateIn = null)

    @Test fun nothingWithoutHistory() {
        assertNull(OneYearAgo.pick(null, today))
        assertNull(OneYearAgo.pick(emptyList(), today))
    }

    @Test fun nothingOutsideTheWindow() {
        val h = listOf(item("1", "2025-12-03"), item("2", "2026-01-04"), item("3", "2026-12-19"), item("4", null))
        assertNull(OneYearAgo.pick(h, today))
    }

    @Test fun windowEdgesAreIncluded() {
        assertEquals("1", OneYearAgo.pick(listOf(item("1", "2025-12-04")), today)?.item?.loanId)
        assertEquals("2", OneYearAgo.pick(listOf(item("2", "2026-01-03")), today)?.item?.loanId)
    }

    @Test fun closestWinsAndOthersAreCounted() {
        val p = OneYearAgo.pick(
            listOf(item("1", "2025-12-10"), item("2", "2025-12-21"), item("3", "2025-12-30"), item("4", "2024-12-19")),
            today,
        )!!
        assertEquals("2", p.item.loanId)
        assertEquals(LocalDate.of(2025, 12, 21), p.borrowedOn)
        assertEquals(2, p.more)
    }

    @Test fun tieGoesToTheEarlierDate() {
        val p = OneYearAgo.pick(listOf(item("1", "2025-12-22"), item("2", "2025-12-16")), today)!!
        assertEquals("2", p.item.loanId)
        assertEquals(1, p.more)
    }

    @Test fun sameBookBorrowedTwiceCountsOnce() {
        val p = OneYearAgo.pick(listOf(item("a", "2025-12-18", inv = 7), item("b", "2025-12-25", inv = 7)), today)!!
        assertEquals("a", p.item.loanId)
        assertEquals(0, p.more)
        val q = OneYearAgo.pick(listOf(item("x", "2025-12-18", "Под игото", null), item("y", "2025-12-25", "под игото ", null)), today)!!
        assertEquals(0, q.more)
    }

    @Test fun leapDayLooksAtTheLastDayOfFebruary() {
        val p = OneYearAgo.pick(listOf(item("1", "2027-02-28")), LocalDate.of(2028, 2, 29))
        assertEquals("1", p?.item?.loanId)
    }

    @Test fun customWindow() {
        assertNull(OneYearAgo.pick(listOf(item("1", "2025-12-12")), today, windowDays = 5))
        assertEquals("1", OneYearAgo.pick(listOf(item("1", "2025-12-14")), today, windowDays = 5)?.item?.loanId)
    }
}
