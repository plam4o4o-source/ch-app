package org.chyavorec.core

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.util.concurrent.ConcurrentHashMap

/**
 * Официалните неработни дни в България (чл. 154 от Кодекса на труда), в които читалището и
 * библиотеката са затворени независимо от седмичния график:
 * - 1 януари, 3 март, 1 май, 6 май, 24 май, 6 септември, 22 септември, 24–26 декември;
 * - Велики петък, Велика събота, Великден и Велики понеделник (православен, [OrthodoxEaster]);
 * - когато празник (без Великденските) се падне в събота или неделя, почивен е първият работен
 *   ден след него (при два такива празника — първите два), като се прескачат и другите празници
 *   (напр. 2027: 1 май е събота, 3 май е Велики понеделник — почивен е 4 май).
 *
 * Еднократните размествания на работни дни с решение на Министерския съвет (напр. „мост“ между
 * празник и събота с отработване в друга събота) не могат да се знаят предварително — тук ги
 * няма: в такъв ден приложението може да покаже „Отворено“, макар читалището да почива.
 */
object BulgarianDaysOff {

    /** Дали [date] е официален неработен ден (празник или прехвърлен почивен ден). */
    fun isDayOff(date: LocalDate): Boolean = date in daysOff(date.year)

    /** Всички неработни дни в [year] (без обикновените събота и неделя). */
    fun daysOff(year: Int): Set<LocalDate> = cache.getOrPut(year) { compute(year) }

    private val cache = ConcurrentHashMap<Int, Set<LocalDate>>()

    private fun fixed(year: Int): List<LocalDate> = listOf(
        LocalDate.of(year, Month.JANUARY, 1),
        LocalDate.of(year, Month.MARCH, 3),
        LocalDate.of(year, Month.MAY, 1),
        LocalDate.of(year, Month.MAY, 6),
        LocalDate.of(year, Month.MAY, 24),
        LocalDate.of(year, Month.SEPTEMBER, 6),
        LocalDate.of(year, Month.SEPTEMBER, 22),
        LocalDate.of(year, Month.DECEMBER, 24),
        LocalDate.of(year, Month.DECEMBER, 25),
        LocalDate.of(year, Month.DECEMBER, 26),
    )

    private fun isWeekend(d: LocalDate) = d.dayOfWeek == DayOfWeek.SATURDAY || d.dayOfWeek == DayOfWeek.SUNDAY

    private fun compute(year: Int): Set<LocalDate> {
        val easter = OrthodoxEaster.of(year)
        val fixed = fixed(year)
        val out = sortedSetOf<LocalDate>()
        out += fixed
        // Велики петък – Велики понеделник: не се прехвърлят (чл. 154, ал. 2 — „с изключение на Великден“).
        for (d in -2L..1L) out += easter.plusDays(d)
        // Прехвърлянето: по ред на датите, всеки празник в събота/неделя „дължи“ един работен ден —
        // първият следващ делник, който сам не е празник. Последният празник (26.12) най-много до
        // 28–29.12 — не минава в следващата година.
        var owed = 0
        var day = LocalDate.of(year, Month.JANUARY, 1)
        val end = LocalDate.of(year, Month.DECEMBER, 31)
        while (!day.isAfter(end)) {
            when {
                day in fixed && isWeekend(day) -> owed++
                owed > 0 && !isWeekend(day) && day !in out -> { out += day; owed-- }
            }
            day = day.plusDays(1)
        }
        return out
    }
}
