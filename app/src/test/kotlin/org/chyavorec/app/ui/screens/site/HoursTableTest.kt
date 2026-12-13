package org.chyavorec.app.ui.screens.site

import org.chyavorec.domain.model.OpenInterval
import org.chyavorec.domain.model.OpeningHours
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Работното време като таблица в „Контакти“ (вълна 31): редовете по дни, днешният и празникът. */
class HoursTableTest {
    private val centre = OpeningHours.parse(listOf("Понеделник – четвъртък: 08:00 – 16:30", "Петък: 08:00 – 16:00", "Събота – неделя: почивен ден"))!!
    private val library = OpeningHours.parse(listOf("Понеделник – петък: 09:00 – 13:00", "Събота и неделя: почивни дни"))!!

    @Test fun sevenRowsWithBothSchedulesAndToday() {
        // Сряда, 16 декември 2026.
        val rows = HoursTable.rows(centre, library, LocalDate.of(2026, 12, 16))
        assertEquals(DayOfWeek.entries, rows.map { it.day })
        assertEquals(listOf(DayOfWeek.WEDNESDAY), rows.filter { it.today }.map { it.day })
        assertFalse(rows.any { it.holiday })
        assertEquals("08:00–16:30", HoursTable.cell(rows[0].centre))
        assertEquals("09:00–13:00", HoursTable.cell(rows[0].library))
        assertEquals("08:00–16:00", HoursTable.cell(rows[4].centre))
        assertTrue(rows[5].centre.isEmpty() && rows[6].library.isEmpty(), "почивните дни")
    }

    /** Бъдни вечер (четвъртък, 24.12.2026) е официален почивен ден — днешният ред е празник. */
    @Test fun todayOnAnOfficialDayOffIsMarked() {
        val rows = HoursTable.rows(centre, library, LocalDate.of(2026, 12, 24))
        val today = rows.single { it.today }
        assertEquals(DayOfWeek.THURSDAY, today.day)
        assertTrue(today.holiday)
        // Седмичният график остава (празникът е само днес).
        assertEquals("08:00–16:30", HoursTable.cell(today.centre))
        assertEquals(1, rows.count { it.holiday })
    }

    @Test fun severalPeriodsAreOnSeparateLines() {
        val split = listOf(OpenInterval(LocalTime.of(8, 0), LocalTime.of(12, 0)), OpenInterval(LocalTime.of(13, 0), LocalTime.MAX))
        assertEquals("08:00–12:00\n13:00–24:00", HoursTable.cell(split))
        assertEquals("", HoursTable.cell(emptyList()))
    }
}
