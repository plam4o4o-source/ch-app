package org.chyavorec.data

import org.chyavorec.data.catalog.NextBookPicks
import org.chyavorec.data.catalog.ReaderBadges
import org.chyavorec.data.catalog.ReaderBadges.Kind
import org.chyavorec.data.catalog.ReadingStats
import org.chyavorec.data.catalog.ReadingStreak
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.HistoryItem
import org.chyavorec.domain.model.Loan
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReaderBadgesTest {
    // Четвъртък.
    private val today = LocalDate.of(2026, 12, 17)

    private var n = 0
    private fun returned(dateIn: String?, title: String = "Книга ${n}") =
        HistoryItem("l${n++}", null, title, author = "Автор", dateOut = "2026-01-01", dateIn = dateIn)

    @Test fun nothingYet() {
        val b = ReaderBadges.badges(ReaderBadges.counts(emptyList(), 0, today))
        assertEquals(Kind.entries, b.map { it.kind })
        assertTrue(b.none { it.earned })
        assertEquals(listOf(1, 10, 4, 5), b.map { it.remaining })
    }

    @Test fun booksCountReturnedTitlesOnce() {
        // Две върнати различни книги, една препрочетена, една още у читателя.
        val history = listOf(returned("2026-02-01", "А"), returned("2026-03-01", "Б"), returned("2026-04-01", "А"), returned(null, "В"))
        val b = ReaderBadges.badges(ReaderBadges.counts(history, 0, today)).associateBy { it.kind }
        assertTrue(b.getValue(Kind.FIRST_BOOK).earned)
        assertEquals(1, b.getValue(Kind.FIRST_BOOK).progress, "прогресът не надминава целта")
        assertFalse(b.getValue(Kind.TEN_BOOKS).earned)
        assertEquals(2, b.getValue(Kind.TEN_BOOKS).progress)
        assertEquals(8, b.getValue(Kind.TEN_BOOKS).remaining)

        val ten = (1..10).map { returned("2026-05-%02d".format(it), "Т$it") }
        assertTrue(ReaderBadges.badges(ReaderBadges.counts(ten, 0, today)).first { it.kind == Kind.TEN_BOOKS }.earned)
    }

    @Test fun longestWeeksSurvivesABrokenStreak() {
        // Четири поредни седмици през март (понеделник–неделя), после пауза; сега — една седмица.
        val history = listOf(
            returned("2026-03-02"), returned("2026-03-15"), returned("2026-03-16"), returned("2026-03-29"),
            returned("2026-04-13"),
            returned("2026-12-16"),
        )
        assertEquals(4, ReaderBadges.longestWeeks(history, today))
        assertEquals(1, ReadingStreak.weeks(history, today), "текущата серия е друга")
        assertTrue(ReaderBadges.badges(ReaderBadges.counts(history, 0, today)).first { it.kind == Kind.FOUR_WEEKS }.earned)
        // Неделя и следващият понеделник са две седмици; две книги в една седмица — една.
        assertEquals(2, ReaderBadges.longestWeeks(listOf(returned("2026-03-01"), returned("2026-03-02"), returned("2026-03-03")), today))
        // Бъдеща дата (грешка в данните) и незавършени заемания не се броят.
        assertEquals(0, ReaderBadges.longestWeeks(listOf(returned("2027-01-05"), returned(null)), today))
        assertEquals(0, ReaderBadges.longestWeeks(emptyList(), today))
    }

    @Test fun sectionsCountOnlyKnownOnes() {
        val sections = listOf(
            ReadingStats.SectionCount(8, 5), ReadingStats.SectionCount(9, 2), ReadingStats.SectionCount(3, 1),
            ReadingStats.SectionCount(5, 1), ReadingStats.SectionCount(null, 7),
        )
        assertEquals(4, ReaderBadges.knownSections(sections))
        val four = ReaderBadges.badges(ReaderBadges.Counts(0, 0, 4)).first { it.kind == Kind.FIVE_SECTIONS }
        assertFalse(four.earned)
        assertEquals(1, four.remaining)
        assertTrue(ReaderBadges.badges(ReaderBadges.Counts(0, 0, 7)).first { it.kind == Kind.FIVE_SECTIONS }.earned)
    }

    @Test fun nextBooksSkipReadAndBorrowed() {
        fun b(inv: Long, title: String, available: Boolean = true) = CatalogBook(inv, "Автор", title, available = available)
        val recs = listOf(b(1, "Прочетена"), b(2, "Заета"), b(3, "Друг екземпляр на заетата"), b(4, "Неналична", available = false), b(5, "Нова"), b(6, "Втора"), b(7, "Трета"))
        val history = listOf(HistoryItem("h", 1, "Прочетена", "Автор", "2026-01-01", "2026-01-20"))
        val loans = listOf(Loan("x", 2, "Заета", "Автор"), Loan("y", 99, "Друг екземпляр на заетата", "Автор"))
        // Наличните първи, по три.
        assertEquals(listOf(5L, 6L, 7L), NextBookPicks.pick(recs, history, loans).map { it.inv })
        assertEquals(listOf(5L, 4L), NextBookPicks.pick(recs.take(5), history, loans).map { it.inv })
        assertTrue(NextBookPicks.pick(emptyList(), history, loans).isEmpty())
        assertTrue(NextBookPicks.pick(recs.take(3), history, loans).isEmpty())
    }
}
