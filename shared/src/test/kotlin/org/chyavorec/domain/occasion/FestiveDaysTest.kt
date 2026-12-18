package org.chyavorec.domain.occasion

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FestiveDaysTest {
    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)

    @Test fun fixedHolidaysOnlyOnTheDayItself() {
        for (y in listOf(2025, 2026, 2027, 2030)) {
            assertEquals(FestiveDay.SURVACHKA, FestiveDays.of(d(y, 1, 1)))
            assertEquals(FestiveDay.MARTENITSA, FestiveDays.of(d(y, 3, 1)))
            assertEquals(FestiveDay.LETTERS, FestiveDays.of(d(y, 5, 24)))
            assertEquals(FestiveDay.CHRISTMAS_STAR, FestiveDays.of(d(y, 12, 25)))
            // Денят преди и след — нищо (мартеницата като орнамент е целия март, анимацията — не).
            assertNull(FestiveDays.of(d(y, 1, 2)))
            assertNull(FestiveDays.of(d(y - 1, 12, 31)))
            assertNull(FestiveDays.of(d(y, 2, 28)))
            assertNull(FestiveDays.of(d(y, 3, 2)))
            assertNull(FestiveDays.of(d(y, 5, 23)))
            assertNull(FestiveDays.of(d(y, 5, 25)))
            assertNull(FestiveDays.of(d(y, 12, 24)))
            assertNull(FestiveDays.of(d(y, 12, 26)))
        }
    }

    @Test fun orthodoxEasterSundayOnly() {
        // Православен Великден (григориански дати).
        val easter = mapOf(
            2024 to d(2024, 5, 5),
            2025 to d(2025, 4, 20),
            2026 to d(2026, 4, 12),
            2027 to d(2027, 5, 2),
            2028 to d(2028, 4, 16),
            2029 to d(2029, 4, 8),
            2030 to d(2030, 4, 28),
        )
        for ((_, day) in easter) {
            assertEquals(FestiveDay.EASTER_EGG, FestiveDays.of(day), "$day")
            assertNull(FestiveDays.of(day.minusDays(1)), "Велика събота $day")
            assertNull(FestiveDays.of(day.plusDays(1)), "Велики понеделник $day")
        }
        // Западният Великден 2026 (5 април) не е празник тук.
        assertNull(FestiveDays.of(d(2026, 4, 5)))
    }

    @Test fun ordinaryDays() {
        assertNull(FestiveDays.of(d(2026, 12, 18)))
        assertNull(FestiveDays.of(d(2026, 3, 3)))
        assertNull(FestiveDays.of(d(2026, 11, 1)))
    }
}
