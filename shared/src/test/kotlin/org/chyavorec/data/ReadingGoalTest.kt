package org.chyavorec.data

import org.chyavorec.data.catalog.ReadingGoal
import org.chyavorec.data.catalog.ReadingStats
import org.chyavorec.domain.model.HistoryItem
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReadingGoalTest {
    private var n = 0
    private fun h(dateOut: String?, dateIn: String? = null, id: String = "l${n++}") = HistoryItem(id, null, "Книга $id", dateOut = dateOut, dateIn = dateIn)

    @Test fun booksThisYearCountLikeReadingStats() {
        val today = LocalDate.of(2026, 6, 15)
        val history = listOf(
            h("2026-01-10", "2026-01-30"),
            h("2026-06-01"),
            // Без дата на заемане — по връщането.
            h(null, "2026-03-03"),
            // Друга година; бъдещ месец (грешна дата) не се брои.
            h("2025-12-31"), h("2026-07-01"),
            // Същото заемане два пъти — веднъж.
            h("2026-02-02", id = "dup"), h("2026-02-02", id = "dup"),
            // 31 декември 22:30 UTC е вече 1 януари в София.
            h("2025-12-31T22:30:00Z"),
        )
        val stats = ReadingStats.compute(history, emptyMap(), today)!!
        assertEquals(stats.thisYear, ReadingGoal.booksIn(history, 2026, today))
        assertEquals(5, ReadingGoal.booksIn(history, 2026, today))
        assertEquals(0, ReadingGoal.booksIn(emptyList(), 2026, today))
    }

    @Test fun viewPicksCurrentYearOrNextInDecember() {
        val june = LocalDate.of(2026, 6, 15)
        assertEquals(ReadingGoal.View(2026, null, 4), ReadingGoal.view(emptyMap(), 4, june))
        assertEquals(ReadingGoal.View(2026, 12, 4), ReadingGoal.view(mapOf(2026 to 12), 4, june))
        // Целта за следващата година не се показва посред годината.
        assertEquals(ReadingGoal.View(2026, null, 4), ReadingGoal.view(mapOf(2027 to 12), 4, june))

        val december = LocalDate.of(2026, 12, 19)
        // Има цел за годината — тя остава до края.
        assertEquals(ReadingGoal.View(2026, 12, 9), ReadingGoal.view(mapOf(2026 to 12, 2027 to 20), 9, december))
        // Няма — предлага се следващата, с напредък от нула.
        val next = ReadingGoal.view(emptyMap(), 9, december)
        assertEquals(ReadingGoal.View(2027, null, 0, upcoming = true), next)
        val set = ReadingGoal.view(mapOf(2027 to 20), 9, december)
        assertEquals(2027, set.year)
        assertEquals(20, set.goal)
        assertFalse(set.reached)
        assertNull(ReadingGoal.perMonthNeeded(set, december))
        assertFalse(ReadingGoal.onTrack(set, december))

        // 1 януари — новата година, без цел.
        assertEquals(ReadingGoal.View(2027, 20, 0), ReadingGoal.view(mapOf(2027 to 20), 0, LocalDate.of(2027, 1, 1)))
    }

    @Test fun progressAndPace() {
        val v = ReadingGoal.View(2026, 12, 5)
        assertEquals(7, v.remaining)
        assertEquals(5f / 12, v.fraction)
        assertFalse(v.reached)
        // Юни: 7 книги за 7 месеца (юни–декември) — по една.
        val june = LocalDate.of(2026, 6, 15)
        assertEquals(1, ReadingGoal.perMonthNeeded(v, june))
        // Ноември: 7 за 2 месеца — по 4 (закръглено нагоре).
        assertEquals(4, ReadingGoal.perMonthNeeded(v, LocalDate.of(2026, 11, 2)))
        // Към средата на юни се очакват 5 от 12 — 5 е по план; 4 — не.
        assertTrue(ReadingGoal.onTrack(v, june))
        assertFalse(ReadingGoal.onTrack(v.copy(done = 4), june))
        // 1 януари — още нищо не се очаква.
        assertTrue(ReadingGoal.onTrack(v.copy(done = 0), LocalDate.of(2026, 1, 1)))

        val reached = v.copy(done = 13)
        assertTrue(reached.reached)
        assertEquals(0, reached.remaining)
        assertEquals(1f, reached.fraction)
        assertNull(ReadingGoal.perMonthNeeded(reached, june))
        assertTrue(ReadingGoal.onTrack(reached, june))

        val none = ReadingGoal.View(2026, null, 3)
        assertEquals(0f, none.fraction)
        assertFalse(none.reached)
        assertNull(ReadingGoal.perMonthNeeded(none, june))
    }

    @Test fun celebratesOncePerYear() {
        val reached = ReadingGoal.View(2026, 10, 10)
        val first = ReadingGoal.celebrate(reached, emptySet())
        assertEquals(2026, first.value)
        assertEquals(setOf("goal:2026"), first.keys)
        // Вече отпразнувано — и след по-висока, пак постигната цел.
        assertNull(ReadingGoal.celebrate(reached.copy(goal = 12, done = 12), first.keys).value)
        // Непостигната, без цел и за следващата година — нищо.
        assertNull(ReadingGoal.celebrate(reached.copy(done = 9), emptySet()).value)
        assertNull(ReadingGoal.celebrate(ReadingGoal.View(2026, null, 40), emptySet()).value)
        assertNull(ReadingGoal.celebrate(ReadingGoal.View(2027, 1, 5, upcoming = true), emptySet()).value)
        // Новата година — ново празнуване.
        assertEquals(2027, ReadingGoal.celebrate(ReadingGoal.View(2027, 5, 5), first.keys).value)
    }

    @Test fun storageRoundTripAndPruning() {
        val goals = mapOf(2026 to 12, 2027 to 52)
        assertEquals(goals, ReadingGoal.decode(ReadingGoal.encode(goals)))
        assertEquals(setOf("2026=100", "2027=1"), ReadingGoal.encode(mapOf(2026 to 400, 2027 to 0)))
        assertEquals(mapOf(2026 to 7), ReadingGoal.decode(setOf("2026=7", "x=3", "2027=0", "2028=101", "2029", "")))
        val today = LocalDate.of(2027, 1, 5)
        assertEquals(mapOf(2026 to 1, 2027 to 2, 2028 to 3), ReadingGoal.prune(mapOf(2025 to 9, 2026 to 1, 2027 to 2, 2028 to 3, 2030 to 4), today))
    }

    @Test fun clampAndPresets() {
        assertEquals(1, ReadingGoal.clamp(-3))
        assertEquals(100, ReadingGoal.clamp(1000))
        assertTrue(ReadingGoal.DEFAULT in ReadingGoal.PRESETS)
        assertTrue(ReadingGoal.PRESETS.all { it in ReadingGoal.MIN..ReadingGoal.MAX })
    }
}
