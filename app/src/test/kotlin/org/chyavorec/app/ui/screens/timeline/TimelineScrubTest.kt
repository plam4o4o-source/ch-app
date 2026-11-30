package org.chyavorec.app.ui.screens.timeline

import org.chyavorec.domain.quiz.QuizDefaults
import org.chyavorec.domain.timeline.TimelineEntry
import org.junit.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Плъзгачът „Десетилетие“ на лентата на времето: години, десетилетия и положения. */
class TimelineScrubTest {
    @Test fun yearsCarryForwardAndTodayIsThisYear() {
        val entries = listOf(
            TimelineEntry("Начало", "Без година"),
            TimelineEntry("1909", "a", year = 1909),
            TimelineEntry("1912–1918", "b", year = 1912, endYear = 1918),
            TimelineEntry("След войната", "c"),
            TimelineEntry("Днес", "d"),
        )
        assertContentEquals(intArrayOf(1900, 1909, 1912, 1912, 2026), TimelineScrub.years(entries, 2026))
    }

    /** Бродирането по конеца: до линията на четене (4/5 от списъка), веднъж избродираното остава. */
    @Test fun threadIsStitchedDownToTheReadingLine() {
        assertEquals(800f, ThreadStitches.readingLine(0, 1000))
        // Конецът е изцяло над линията, пресича я по средата, изцяло под нея.
        assertEquals(1f, ThreadStitches.stitchedFraction(800f, 100f, 700f))
        assertEquals(0.5f, ThreadStitches.stitchedFraction(800f, 600f, 1000f))
        assertEquals(0f, ThreadStitches.stitchedFraction(800f, 900f, 1200f))
        // Празен конец — според това дали е над линията.
        assertEquals(1f, ThreadStitches.stitchedFraction(800f, 500f, 500f))
        assertEquals(0f, ThreadStitches.stitchedFraction(800f, 900f, 900f))
    }

    @Test fun theBuiltInTimelineRunsFrom1900ToToday() {
        val years = TimelineScrub.years(QuizDefaults.timeline, 2026)
        assertEquals(QuizDefaults.timeline.size, years.size)
        assertTrue(years.first() >= TimelineScrub.START)
        assertTrue(years.toList().zipWithNext().all { (a, b) -> a <= b }, "годините не вървят назад: ${years.toList()}")
        assertTrue(years.size >= TimelineScrub.MIN_ENTRIES)
    }

    @Test fun decadesAndPositions() {
        assertEquals(1920, TimelineScrub.decade(1922))
        assertEquals(1900, TimelineScrub.decade(1900))
        assertEquals(2020, TimelineScrub.decade(2026))
        assertEquals(0, TimelineScrub.indexAt(0f, 20))
        assertEquals(19, TimelineScrub.indexAt(1f, 20))
        assertEquals(10, TimelineScrub.indexAt(0.5f, 21))
        assertEquals(19, TimelineScrub.indexAt(7f, 20))
        assertEquals(0, TimelineScrub.indexAt(0.5f, 0))
    }

    @Test fun fractionIsExactAtTheEndsAndRoundTripsInBetween() {
        assertEquals(0f, TimelineScrub.fraction(3, 10, 20, 100f, 800, canBack = false, canForward = true))
        assertEquals(1f, TimelineScrub.fraction(3, 10, 20, 100f, 800, canBack = true, canForward = false))
        // 20 реда по 100 px, екран 800 px → обхват 1200 px; 600 px превъртяни = 0.5.
        assertEquals(0.5f, TimelineScrub.fraction(6, 0, 20, 100f, 800, canBack = true, canForward = true), 1e-4f)
        assertEquals(6 to 0, TimelineScrub.target(0.5f, 20, 100f, 800))
        assertEquals(3 to 30, TimelineScrub.target(0.275f, 20, 100f, 800))
        assertEquals(0 to 0, TimelineScrub.target(0f, 20, 100f, 800))
        assertEquals(0 to 0, TimelineScrub.target(0.4f, 0, 100f, 800))
    }

    @Test fun medallionShowsOnlyTheYear() {
        val byLabel = QuizDefaults.timeline.associate { it.label to TimelineScrub.medallionText(it) }
        assertEquals("1958", byLabel["17 март 1958"])
        assertEquals("1922", byLabel["17 дек. 1922"])
        assertEquals("1912", byLabel["1912–1918"])
        assertEquals("1989", byLabel["След 1989"])
        assertEquals("Днес", byLabel["Днес"])
        // В медалията — най-много 4 знака от вградената хронология (едрият надпис се събира в пръстена).
        assertTrue(byLabel.values.all { it.length <= 4 }, "$byLabel")
    }

    @Test fun readingEntryFollowsTheListAndPinsTheEnds() {
        // Редове 0 и 1 са заглавието и лентата за синхронизация.
        assertEquals(0, TimelineScrub.readingEntry(1, 15, canBack = true, canForward = true))
        assertEquals(3, TimelineScrub.readingEntry(5, 15, canBack = true, canForward = true))
        assertEquals(0, TimelineScrub.readingEntry(9, 15, canBack = false, canForward = true))
        assertEquals(14, TimelineScrub.readingEntry(9, 15, canBack = true, canForward = false))
        assertEquals(14, TimelineScrub.readingEntry(40, 15, canBack = true, canForward = true))
        assertEquals(0, TimelineScrub.readingEntry(3, 0, canBack = true, canForward = true))
    }
}
