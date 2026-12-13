package org.chyavorec.core

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BulgarianDaysOffTest {
    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)

    @Test fun year2026() = assertEquals(
        setOf(
            d(2026, 1, 1), d(2026, 3, 3),
            // Великден 12.04: петък – понеделник.
            d(2026, 4, 10), d(2026, 4, 11), d(2026, 4, 12), d(2026, 4, 13),
            d(2026, 5, 1), d(2026, 5, 6),
            // 24 май е неделя → понеделник 25 май.
            d(2026, 5, 24), d(2026, 5, 25),
            // 6 септември е неделя → понеделник 7 септември.
            d(2026, 9, 6), d(2026, 9, 7), d(2026, 9, 22),
            // 26 декември е събота → понеделник 28 декември.
            d(2026, 12, 24), d(2026, 12, 25), d(2026, 12, 26), d(2026, 12, 28),
        ),
        BulgarianDaysOff.daysOff(2026),
    )

    @Test fun year2027() = assertEquals(
        setOf(
            d(2027, 1, 1), d(2027, 3, 3),
            // Великден 2.05: 30.04 – 3.05; 1 май (събота) → първият работен ден след Велики понеделник — 4 май.
            d(2027, 4, 30), d(2027, 5, 1), d(2027, 5, 2), d(2027, 5, 3), d(2027, 5, 4),
            d(2027, 5, 6), d(2027, 5, 24), d(2027, 9, 6), d(2027, 9, 22),
            // 25 и 26 декември са събота и неделя → 27 и 28 декември.
            d(2027, 12, 24), d(2027, 12, 25), d(2027, 12, 26), d(2027, 12, 27), d(2027, 12, 28),
        ),
        BulgarianDaysOff.daysOff(2027),
    )

    @Test fun year2028() = assertEquals(
        setOf(
            // 1 януари е събота → понеделник 3 януари.
            d(2028, 1, 1), d(2028, 1, 3), d(2028, 3, 3),
            // Великден 16.04.
            d(2028, 4, 14), d(2028, 4, 15), d(2028, 4, 16), d(2028, 4, 17),
            // 6 май е събота → понеделник 8 май.
            d(2028, 5, 1), d(2028, 5, 6), d(2028, 5, 8), d(2028, 5, 24),
            d(2028, 9, 6), d(2028, 9, 22),
            // 24 декември е неделя; 25 и 26 са празници → сряда 27 декември.
            d(2028, 12, 24), d(2028, 12, 25), d(2028, 12, 26), d(2028, 12, 27),
        ),
        BulgarianDaysOff.daysOff(2028),
    )

    @Test fun isDayOffMatchesTheSet() {
        assertTrue(BulgarianDaysOff.isDayOff(d(2026, 12, 25)))
        assertTrue(BulgarianDaysOff.isDayOff(d(2026, 3, 3)))
        assertTrue(BulgarianDaysOff.isDayOff(d(2026, 4, 13)))
        assertFalse(BulgarianDaysOff.isDayOff(d(2026, 12, 23)))
        assertFalse(BulgarianDaysOff.isDayOff(d(2026, 12, 27))) // неделя — обикновен почивен, не празник
        assertFalse(BulgarianDaysOff.isDayOff(d(2026, 11, 23)))
    }
}
