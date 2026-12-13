package org.chyavorec.domain

import org.chyavorec.domain.model.DueStitches
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** „Шевът на срока“ ([DueStitches]): по бод на ден, изминалите — запълнени, закъснението — след срока. */
class DueStitchesTest {
    private fun d(s: String) = LocalDate.parse(s)

    @Test fun oneStitchPerDay() {
        // 28 дни, минали 24 — остават 4.
        val s = DueStitches.of(d("2026-09-23"), d("2026-10-21"), d("2026-10-17"))!!
        assertEquals(DueStitches(total = 28, done = 24, overdue = 0, daysPerStitch = 1), s)
        assertFalse(s.isOverdue)
    }

    @Test fun firstDayNothingFilled() {
        val s = DueStitches.of(d("2026-10-17"), d("2026-11-14"), d("2026-10-17"))!!
        assertEquals(0, s.done)
        assertEquals(28, s.total)
    }

    @Test fun dueTodayIsTheWholeRow() {
        val s = DueStitches.of(d("2026-09-19"), d("2026-10-17"), d("2026-10-17"))!!
        assertEquals(s.total, s.done)
        assertEquals(0, s.overdue)
    }

    @Test fun overdueAddsStitchesAfterTheTerm() {
        // Срокът изтече преди 5 дни: всичко за срока е запълнено, 5 бода след него.
        val s = DueStitches.of(d("2026-09-01"), d("2026-10-12"), d("2026-10-17"))!!
        assertTrue(s.isOverdue)
        assertEquals(s.total, s.done)
        assertEquals(5, s.overdue)
        assertEquals(1, s.daysPerStitch)
        assertEquals(41, s.total)
    }

    @Test fun overdueOnANarrowRowGroupsDays() {
        // 41 дни и 5 закъснение в 30 бода: по два дни на бод — и закъснението (3 бода).
        val s = DueStitches.of(d("2026-09-01"), d("2026-10-12"), d("2026-10-17"), maxStitches = 30)!!
        assertEquals(2, s.daysPerStitch)
        assertEquals(21, s.total)
        assertEquals(3, s.overdue)
        assertTrue(s.total + s.overdue <= 30)
    }

    @Test fun longOverdueTakesAtMostAQuarter() {
        val s = DueStitches.of(d("2026-01-01"), d("2026-01-29"), d("2026-10-17"))!!
        assertEquals(12, s.overdue)
        assertEquals(28, s.total)
        assertTrue(s.total + s.overdue <= DueStitches.MAX)
    }

    @Test fun longLoanIsCapped() {
        // Половин година: бодовете не стават по-ситни от MAX на реда — бод е няколко дни.
        val s = DueStitches.of(d("2026-04-01"), d("2026-10-01"), d("2026-07-01"))!!
        assertTrue(s.total <= DueStitches.MAX)
        assertEquals(4, s.daysPerStitch)
        assertEquals(46, s.total)
        assertEquals(22, s.done)
    }

    @Test fun narrowRowFitsTheWidth() {
        val s = DueStitches.of(d("2026-09-23"), d("2026-10-21"), d("2026-10-17"), maxStitches = 20)!!
        assertTrue(s.total <= 20)
        assertEquals(2, s.daysPerStitch)
        assertEquals(14, s.total)
        assertEquals(12, s.done)
    }

    @Test fun sameDayLoanIsOneDay() {
        val s = DueStitches.of(d("2026-10-17"), d("2026-10-17"), d("2026-10-17"))!!
        assertEquals(DueStitches(1, 1, 0, 1), s)
    }

    @Test fun notYetBorrowedCountsNothing() {
        assertEquals(0, DueStitches.of(d("2026-10-20"), d("2026-11-17"), d("2026-10-17"))!!.done)
    }

    @Test fun missingOrBrokenDates() {
        assertNull(DueStitches.of(null, d("2026-10-21"), d("2026-10-17")))
        assertNull(DueStitches.of(d("2026-10-21"), null, d("2026-10-17")))
        assertNull(DueStitches.of(d("2026-10-21"), d("2026-10-01"), d("2026-10-17")))
    }
}
