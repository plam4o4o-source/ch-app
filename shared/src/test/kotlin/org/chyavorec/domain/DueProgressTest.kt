package org.chyavorec.domain

import org.chyavorec.domain.model.DueProgress
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Вълнистата лента на срока ([DueProgress]): каква част от него е минала. */
class DueProgressTest {
    private fun d(s: String) = LocalDate.parse(s)
    private fun elapsed(borrowed: String?, due: String?, today: String) = DueProgress.elapsed(borrowed?.let(::d), due?.let(::d), d(today))

    /** 28 дни, минали 21 — остават 7. */
    @Test fun partOfTheTerm() = assertEquals(0.75f, elapsed("2026-09-23", "2026-10-21", "2026-10-14"))

    @Test fun firstDayIsEmpty() = assertEquals(0f, elapsed("2026-10-17", "2026-11-14", "2026-10-17"))

    @Test fun dueTodayAndOverdueAreFull() {
        assertEquals(1f, elapsed("2026-09-19", "2026-10-17", "2026-10-17"))
        assertEquals(1f, elapsed("2026-09-01", "2026-10-12", "2026-10-17"))
        assertEquals(1f, elapsed("2026-01-01", "2026-01-29", "2026-10-17"))
    }

    /** Половин година — без таван на дните. */
    @Test fun longLoan() = assertEquals(91f / 183f, elapsed("2026-04-01", "2026-10-01", "2026-07-01")!!, 1e-5f)

    @Test fun sameDayLoanIsOneDay() = assertEquals(1f, elapsed("2026-10-17", "2026-10-17", "2026-10-17"))

    /** Датата на заемане е „утре“ (друга часова зона, сменен часовник) — още нищо не е минало. */
    @Test fun notYetBorrowedCountsNothing() = assertEquals(0f, elapsed("2026-10-20", "2026-11-17", "2026-10-17"))

    @Test fun missingOrBrokenDates() {
        assertNull(elapsed(null, "2026-10-21", "2026-10-17"))
        assertNull(elapsed("2026-10-21", null, "2026-10-17"))
        assertNull(elapsed("2026-10-21", "2026-10-01", "2026-10-17"))
    }
}
