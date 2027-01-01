package org.chyavorec.domain.occasion

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Планирането: 8:00 местно време, само следващият ден с повод, наваксване до 20:00, без повторение. */
class DayNoticePlanTest {
    private val sofia = ZoneId.of("Europe/Sofia")
    private val has: (LocalDate) -> Boolean = { DayNotices.on(it) != null }
    private fun d(s: String) = LocalDate.parse(s)
    private fun at(s: String, zone: ZoneId = sofia): Instant = LocalDateTime.parse(s).atZone(zone).toInstant()
    private fun next(s: String, zone: ZoneId = sofia, shown: Set<LocalDate> = emptySet()) = DayNoticePlan.next(at(s, zone), zone, shown, has)
    private fun due(s: String, planned: String?, shown: Set<LocalDate> = emptySet(), early: Boolean = false) =
        DayNoticePlan.due(at(s), sofia, planned?.let(::d), shown, has, early)

    @Test fun nextIsTheFirstDayWithANotice() {
        assertEquals(d("2026-12-25"), next("2026-12-25T07:59:59"))
        assertEquals(d("2026-12-26"), next("2026-12-25T08:00:00"))
        // Празни дни се прескачат: 28–31 декември нямат повод.
        assertEquals(d("2027-01-01"), next("2026-12-27T08:00:01"))
        assertEquals(d("2026-12-26"), next("2026-12-25T07:00:00", shown = setOf(d("2026-12-25"))))
        assertNull(DayNoticePlan.next(at("2026-12-25T07:00:00"), sofia, emptySet()) { false })
    }

    @Test fun alwaysEightLocalTimeAcrossDst() {
        // Лятното време 2027: 28 март; зимното — 31 октомври.
        for (s in listOf("2027-03-27", "2027-03-28", "2027-03-29", "2027-10-30", "2027-10-31", "2027-11-01")) {
            assertEquals(LocalTime.of(8, 0), DayNoticePlan.instantOf(d(s), sofia).atZone(sofia).toLocalTime(), s)
        }
        assertEquals(at("2026-12-25T08:00:00", ZoneId.of("America/Chicago")), DayNoticePlan.instantOf(d("2026-12-25"), ZoneId.of("America/Chicago")))
        assertEquals(Instant.parse("2026-12-25T06:00:00Z"), DayNoticePlan.instantOf(d("2026-12-25"), sofia))
        assertEquals(Instant.parse("2027-06-24T05:00:00Z"), DayNoticePlan.instantOf(d("2027-06-24"), sofia))
    }

    @Test fun catchesUpTheSameDayUntilEight() {
        assertNull(due("2026-12-25T07:59:00", "2026-12-25"))
        assertEquals(d("2026-12-25"), due("2026-12-25T08:00:00", "2026-12-25"))
        assertEquals(d("2026-12-25"), due("2026-12-25T19:59:00", "2026-12-25"))
        assertNull(due("2026-12-25T20:00:00", "2026-12-25"))
        // Телефонът е бил изключен цял ден: вчерашното не излиза, днешното — да.
        assertEquals(d("2026-12-26"), due("2026-12-26T09:00:00", "2026-12-25"))
        assertNull(due("2026-12-28T09:00:00", "2026-12-27"))
        // Вече показано; още непланирано (току-що включени известия).
        assertNull(due("2026-12-25T09:00:00", "2026-12-25", setOf(d("2026-12-25"))))
        assertNull(due("2026-12-25T15:00:00", null))
        assertNull(due("2026-12-25T15:00:00", "2026-12-26"))
    }

    /** Единствената аларма за деня може да излезе до час по-рано; друго не се мени. */
    @Test fun theOnlyAlarmOfTheDayMayComeAnHourEarlier() {
        assertNull(due("2026-12-25T06:59:59", "2026-12-25", early = true))
        assertEquals(d("2026-12-25"), due("2026-12-25T07:00:00", "2026-12-25", early = true))
        assertNull(due("2026-12-25T20:00:00", "2026-12-25", early = true))
        assertNull(due("2026-12-25T07:30:00", "2026-12-25", setOf(d("2026-12-25")), early = true))
        assertNull(due("2026-12-25T07:30:00", null, early = true))
    }

    /** Година напред, с рестарти по всяко време: всяка дата с повод — точно веднъж. */
    @Test fun eachDayExactlyOnceThroughRestarts() {
        var shown = emptySet<LocalDate>()
        var planned: LocalDate? = null
        val log = ArrayList<LocalDate>()
        var now = at("2026-12-24T12:00:00")
        val end = at("2027-12-31T12:00:00")
        while (now.isBefore(end)) {
            // Пускане на всеки 5 ч. 17 мин. — рестарти, отваряне на приложението, фоновата задача.
            DayNoticePlan.due(now, sofia, planned, shown, has)?.let { log += it; shown = DayNoticePlan.remember(shown, it) }
            planned = DayNoticePlan.next(now, sofia, shown, has)
            now = now.plusSeconds(5 * 3600L + 17 * 60)
        }
        assertEquals(log.distinct(), log)
        val expected = generateSequence(d("2026-12-25")) { it.plusDays(1) }.takeWhile { it < d("2027-12-31") }.filter(has).toList()
        assertEquals(expected, log)
    }

    @Test fun clockBackDoesNotRepeat() {
        var shown = DayNoticePlan.remember(emptySet(), d("2026-12-25"))
        shown = DayNoticePlan.remember(shown, d("2026-12-26"))
        // Часовникът се връща на 25-и — вече е известен.
        assertNull(due("2026-12-25T10:00:00", "2026-12-25", shown))
        repeat(30) { shown = DayNoticePlan.remember(shown, d("2030-01-01").plusDays(it.toLong())) }
        assertEquals(DayNoticePlan.MAX_SHOWN, shown.size)
        assertTrue(d("2027-01-01") in DayNoticePlan.remember(shown, d("2027-01-01")))
    }

    @Test fun staysUntilMidnight() {
        assertEquals(16 * 3600_000L, DayNoticePlan.millisLeft(at("2026-12-25T08:00:00"), sofia))
        // В деня на лятното време денят е с час по-къс, но след 8:00 — пак 16 ч.
        assertEquals(16 * 3600_000L, DayNoticePlan.millisLeft(at("2027-03-28T08:00:00"), sofia))
    }
}
