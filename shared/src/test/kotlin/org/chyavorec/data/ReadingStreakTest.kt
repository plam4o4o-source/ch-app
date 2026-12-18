package org.chyavorec.data

import org.chyavorec.data.catalog.ReadingStats
import org.chyavorec.data.catalog.ReadingStreak
import org.chyavorec.domain.model.HistoryItem
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReadingStreakTest {
    // Четвъртък.
    private val today = LocalDate.of(2026, 12, 17)

    private var n = 0
    private fun returned(dateIn: String?) = HistoryItem("l${n++}", null, "Книга", dateOut = "2026-01-01", dateIn = dateIn)

    private fun weeks(vararg dateIn: String?) = ReadingStreak.weeks(dateIn.map(::returned), today)

    @Test fun weeksStartOnMonday() {
        assertEquals(DayOfWeek.MONDAY, ReadingStreak.weekOf(today).dayOfWeek)
        assertEquals(LocalDate.of(2026, 12, 14), ReadingStreak.weekOf(today))
        assertEquals(LocalDate.of(2026, 12, 14), ReadingStreak.weekOf(LocalDate.of(2026, 12, 14)))
        // Неделя е краят на седмицата, не началото.
        assertEquals(LocalDate.of(2026, 12, 7), ReadingStreak.weekOf(LocalDate.of(2026, 12, 13)))
    }

    @Test fun noReturnsNoStreak() {
        assertEquals(0, ReadingStreak.weeks(emptyList(), today))
        // Само заети, още не върнати книги.
        assertEquals(0, weeks(null, null))
    }

    @Test fun consecutiveWeeksWithAReturn() {
        // Тази седмица (сряда), миналата (неделя) и по-миналата (понеделник).
        assertEquals(3, weeks("2026-12-16", "2026-12-13", "2026-11-30"))
        // Две книги в една седмица са пак една седмица.
        assertEquals(1, weeks("2026-12-15", "2026-12-16"))
    }

    @Test fun currentWeekWithoutAReturnKeepsTheStreak() {
        // Нищо тази седмица, но миналата и по-миналата — серията е жива (до неделя има време).
        assertEquals(2, weeks("2026-12-11", "2026-12-01"))
    }

    @Test fun aGapEndsTheStreak() {
        // Последното връщане е преди две седмици — серията е прекъсната.
        assertEquals(0, weeks("2026-12-04", "2026-11-27"))
        // Пропусната седмица в средата: броят се само седмиците след нея.
        assertEquals(2, weeks("2026-12-16", "2026-12-10", "2026-11-26"))
    }

    @Test fun futureDatesAreIgnored() {
        assertEquals(0, weeks("2026-12-21"))
    }

    @Test fun sofiaTimeDecidesTheDay() {
        // 22:30 UTC в неделя 13.12 е вече понеделник 14.12 в София (UTC+2) — тази седмица.
        assertEquals(LocalDate.of(2026, 12, 14), ReadingStreak.dayOf("2026-12-13T22:30:00Z"))
        assertEquals(LocalDate.of(2026, 12, 14), ReadingStreak.dayOf("2026-12-14T00:30:00+02:00"))
        assertEquals(1, weeks("2026-12-13T22:30:00Z"))
        // Лятно време (UTC+3): 21:30 UTC в неделя е 00:30 в понеделник.
        assertEquals(LocalDate.of(2026, 7, 6), ReadingStreak.dayOf("2026-07-05T21:30:00Z", ReadingStats.SOFIA))
        assertEquals(LocalDate.of(2026, 7, 5), ReadingStreak.dayOf("2026-07-05T20:30:00Z", ReadingStats.SOFIA))
        assertNull(ReadingStreak.dayOf("2026-12"))
        assertNull(ReadingStreak.dayOf("скоро"))
        assertNull(ReadingStreak.dayOf(null))
    }

    @Test fun longStreakAcrossTheNewYear() {
        val start = LocalDate.of(2027, 1, 6)
        val items = (0 until 10).map { returned(start.minusWeeks(it.toLong()).toString()) }
        assertEquals(10, ReadingStreak.weeks(items, start))
    }

    @Test fun flameStages() {
        assertEquals(listOf(0, 1, 2, 2, 3, 3, 3, 3, 4, 4), (0..9).map(ReadingStreak::stage))
        assertEquals(0, ReadingStreak.stage(-1))
        assertEquals(ReadingStreak.MAX_STAGE, ReadingStreak.stage(52))
    }

    @Test fun summaryCarriesTheStreak() {
        val history = listOf(
            HistoryItem("a", null, "А", dateOut = "2026-12-01", dateIn = "2026-12-16"),
            HistoryItem("b", null, "Б", dateOut = "2026-11-20", dateIn = "2026-12-09"),
        )
        assertEquals(2, ReadingStats.compute(history, emptyMap(), today)!!.weekStreak)
    }
}
