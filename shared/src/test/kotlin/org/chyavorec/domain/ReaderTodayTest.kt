package org.chyavorec.domain

import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.ReaderToday
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class ReaderTodayTest {
    private val today = LocalDate.of(2026, 12, 19)
    private fun loan(id: String, due: String?, title: String = "Книга $id", canRenew: Boolean = true, pending: Boolean = false) =
        Loan(id, null, title, "Автор", dueOn = due, canRenew = canRenew, renewPending = pending)

    @Test fun unknownLoansShowNothing() {
        assertNull(ReaderToday.of(null, today))
    }

    @Test fun noLoansIsCalm() {
        assertEquals(ReaderToday.NoLoans, ReaderToday.of(emptyList(), today))
    }

    @Test fun farDueDateIsCalmWithTheNextBook() {
        val t = assertIs<ReaderToday.Calm>(ReaderToday.of(listOf(loan("1", "2027-01-12", "Под игото"), loan("2", null)), today))
        assertEquals("Под игото", t.next?.loan?.title)
        assertEquals(2, t.total)
        assertNull(t.urgent)
    }

    @Test fun withoutDueDatesOnlyTheCount() {
        val t = assertIs<ReaderToday.Calm>(ReaderToday.of(listOf(loan("1", null), loan("2", null)), today))
        assertNull(t.next)
        assertEquals(2, t.total)
    }

    @Test fun threeDaysAndTodayAreDueSoon() {
        assertIs<ReaderToday.DueSoon>(ReaderToday.of(listOf(loan("1", "2026-12-22")), today))
        val t = assertIs<ReaderToday.DueSoon>(ReaderToday.of(listOf(loan("1", "2026-12-19", "Днешна")), today))
        assertEquals(0, t.next.daysLeft)
        assertEquals("Днешна", t.urgent?.title)
        assertIs<ReaderToday.Calm>(ReaderToday.of(listOf(loan("1", "2026-12-23")), today))
    }

    @Test fun overdueWinsAndPointsAtTheOldest() {
        val t = assertIs<ReaderToday.Overdue>(
            ReaderToday.of(listOf(loan("1", "2026-12-20"), loan("2", "2026-12-10", "Най-старата"), loan("3", "2026-12-15")), today),
        )
        assertEquals(2, t.summary.count)
        assertEquals("Най-старата", t.urgent?.title)
    }

    @Test fun renewOnlyTheUrgentRenewableBookWithFreshData() {
        val soon = ReaderToday.of(listOf(loan("1", "2026-12-21", "Скоро")), today)
        assertEquals("Скоро", ReaderToday.renewTarget(soon, serverRenews = true, stale = false)?.title)
        // Сървърът не удължава, данните са от кеша (може вече да е върната) — без бутон.
        assertNull(ReaderToday.renewTarget(soon, serverRenews = false, stale = false))
        assertNull(ReaderToday.renewTarget(soon, serverRenews = true, stale = true))
        // Книгата не се удължава онлайн или удължаването вече чака библиотеката.
        assertNull(ReaderToday.renewTarget(ReaderToday.of(listOf(loan("1", "2026-12-21", canRenew = false)), today), true, false))
        assertNull(ReaderToday.renewTarget(ReaderToday.of(listOf(loan("1", "2026-12-21", pending = true)), today), true, false))
        // Нищо спешно — нищо за удължаване.
        assertNull(ReaderToday.renewTarget(ReaderToday.of(listOf(loan("1", "2027-02-01")), today), true, false))
        assertNull(ReaderToday.renewTarget(null, true, false))
    }
}
