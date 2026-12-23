package org.chyavorec.app.ui.screens.yavora

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Появата на думите и светването на трите ромба — сметката, без рисуване. */
class YavoraRevealTest {
    @Test fun wordsAreFoundWithTheirPunctuation() {
        val text = "Да, на  6 декември."
        assertEquals(listOf("Да,", "на", "6", "декември."), YavoraReveal.words(text).map { text.substring(it) })
        assertTrue(YavoraReveal.words("  ").isEmpty())
    }

    @Test fun wordsAppearOneAfterAnotherAndAllByTheEnd() {
        assertEquals(0f, YavoraReveal.alpha(1, YavoraReveal.WORD_MS.toFloat()))
        assertTrue(YavoraReveal.alpha(0, 100f) > YavoraReveal.alpha(1, 100f))
        val end = YavoraReveal.durationMs(20).toFloat()
        (0 until 20).forEach { assertEquals(1f, YavoraReveal.alpha(it, end)) }
    }

    /** Дългият отговор на Claude (до 3500 знака) не кара човека да чака: групи от думи, но всички са вътре. */
    @Test fun longAnswersAppearInGroups() {
        val text = List(500) { "дума$it" }.joinToString(" ")
        val pieces = YavoraReveal.pieces(text)
        assertTrue(pieces.size <= YavoraReveal.MAX_PIECES)
        assertEquals(text, pieces.joinToString(" ") { text.substring(it) })
        assertTrue(YavoraReveal.durationMs(pieces.size) <= 3_500)
        assertEquals(YavoraReveal.words("Да, на 6 декември."), YavoraReveal.pieces("Да, на 6 декември."))
    }

    @Test fun diamondsLightUpInTurn() {
        fun brightest(phase: Float) = (0..2).maxBy { YavoraReveal.glow(it, phase) }
        assertEquals(listOf(0, 1, 2), listOf(0f, 0.16f / 1.2f, 0.32f / 1.2f).map(::brightest))
        (0..100).forEach { p -> (0..2).forEach { assertTrue(YavoraReveal.glow(it, p / 100f) in 0f..1f) } }
    }
}
