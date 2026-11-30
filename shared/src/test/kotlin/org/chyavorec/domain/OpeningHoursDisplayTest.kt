package org.chyavorec.domain

import org.chyavorec.domain.model.OpeningHours
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/**
 * Работното време от сайта (на български), показано на езика на интерфейса от разчетената седмица
 * ([OpeningHours.displayLines]).
 */
class OpeningHoursDisplayTest {
    private val english = "Monday,Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday".split(',')

    private fun lines(site: List<String>) = assertNotNull(OpeningHours.parse(site)).displayLines(english, "closed")

    @Test fun siteTextDayByDayIsGroupedInEnglish() {
        // Както е на chyavorec.org/kontakti (10.2026).
        val site = listOf(
            "Понеделник: 08:00 – 16:30",
            "Вторник: 08:00 – 16:30",
            "Сряда: 08:00 – 16:30",
            "Четвъртък: 08:00 – 16:30",
            "Петък: 08:00 – 16:00",
            "Събота: Почивен ден",
            "Неделя: Почивен ден",
        )
        assertEquals(
            listOf("Monday – Thursday: 08:00 – 16:30", "Friday: 08:00 – 16:00", "Saturday – Sunday: closed"),
            lines(site),
        )
    }

    @Test fun rangesLunchBreakAndMissingDays() {
        // Без ред за събота и неделя — почивни; два периода в деня — със запетая.
        val site = listOf("Пон.–Пет.: 8:00-12:00 и 13:00-17:00")
        assertEquals(listOf("Monday – Friday: 08:00 – 12:00, 13:00 – 17:00", "Saturday – Sunday: closed"), lines(site))
    }

    @Test fun singleOpenDayInTheMiddle() {
        val site = listOf("Сряда: 10:00 – 24:00")
        assertEquals(
            listOf("Monday – Tuesday: closed", "Wednesday: 10:00 – 24:00", "Thursday – Sunday: closed"),
            lines(site),
        )
    }

    @Test fun bulgarianDayNamesWork() {
        val bg = "понеделник,вторник,сряда,четвъртък,петък,събота,неделя".split(',')
        val hours = assertNotNull(OpeningHours.parse(listOf("Делнични дни: 09:00 – 17:00")))
        assertEquals(listOf("понеделник – петък: 09:00 – 17:00", "събота – неделя: почивен ден"), hours.displayLines(bg, "почивен ден"))
    }
}
