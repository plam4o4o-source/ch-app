package org.chyavorec.domain.occasion

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SeasonScenesTest {
    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)

    @Test fun seasonsByMonth() {
        val expected = mapOf(
            1 to YearSeason.WINTER, 2 to YearSeason.WINTER, 3 to YearSeason.SPRING, 4 to YearSeason.SPRING, 5 to YearSeason.SPRING,
            6 to YearSeason.SUMMER, 7 to YearSeason.SUMMER, 8 to YearSeason.SUMMER, 9 to YearSeason.AUTUMN, 10 to YearSeason.AUTUMN,
            11 to YearSeason.AUTUMN, 12 to YearSeason.WINTER,
        )
        for ((m, season) in expected) {
            assertEquals(season, SeasonScenes.seasonOf(d(2026, m, 1)), "$m")
            assertEquals(season, SeasonScenes.seasonOf(d(2026, m, 28)), "$m")
        }
        assertEquals(YearSeason.WINTER, SeasonScenes.seasonOf(d(2028, 2, 29)))
        assertEquals(YearSeason.AUTUMN, SeasonScenes.seasonOf(d(2026, 11, 30)))
        assertEquals(YearSeason.WINTER, SeasonScenes.seasonOf(d(2026, 12, 1)))
    }

    private fun scene(date: LocalDate, enabled: Boolean = true) = SeasonScenes.headerScene(date, HolidayCalendar.decorFor(date), enabled)

    @Test fun headerSceneOnOrdinaryDays() {
        assertEquals(YearSeason.WINTER, scene(d(2026, 12, 18)))
        assertEquals(YearSeason.WINTER, scene(d(2026, 12, 17))) // рожденият ден — без орнамент, сцената остава
        assertEquals(YearSeason.AUTUMN, scene(d(2026, 10, 12)))
        assertEquals(YearSeason.SUMMER, scene(d(2026, 8, 3)))
        assertEquals(YearSeason.SPRING, scene(d(2026, 4, 30)))
    }

    @Test fun holidayOrnamentWinsAndQuietDaysStayQuiet() {
        // Празник с орнамент (и анимация) — без сцена: двете не стоят една до друга.
        for (date in listOf(d(2026, 3, 3), d(2026, 5, 6), d(2026, 6, 24), d(2026, 11, 1), d(2026, 12, 6), d(2026, 12, 25), d(2027, 1, 1))) {
            assertNull(scene(date), "$date")
        }
        // Мартеничката през целия март е орнамент — кокичетата идват след нея.
        assertNull(scene(d(2026, 3, 18)))
        // Паметен ден и Разпети петък — тихи.
        assertNull(scene(d(2026, 2, 19)))
        assertNull(scene(d(2026, 6, 2)))
        assertNull(scene(d(2026, 4, 10)))
        // Изключени украси — нищо.
        assertNull(scene(d(2026, 12, 18), enabled = false))
        assertNull(SeasonScenes.headerScene(d(2026, 12, 18), DayDecor.NONE, enabled = false))
    }

    @Test fun everySeasonShowsUpDuringTheYear() {
        val seen = HashSet<YearSeason>()
        var day = d(2026, 1, 1)
        while (day.year == 2026) {
            scene(day)?.let { seen += it }
            day = day.plusDays(1)
        }
        assertEquals(YearSeason.entries.toSet(), seen)
    }
}
