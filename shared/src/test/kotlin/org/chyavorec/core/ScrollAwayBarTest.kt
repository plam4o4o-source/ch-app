package org.chyavorec.core

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ScrollAwayBarTest {
    private val bar = ScrollAwayBar(hideAfter = 40f, showAfter = 6f)

    private fun hide() {
        bar.onScroll(50f, mayHide = true)
        assertTrue(bar.hidden)
    }

    @Test fun hidesOnlyAfterEnoughScrollDown() {
        repeat(3) { assertFalse(bar.onScroll(10f, mayHide = true)) }
        assertTrue(bar.onScroll(10f, mayHide = true))
    }

    /** Трепване на пръста: малките обратни движения нулират пътя надолу. */
    @Test fun tremblingFingerDoesNotHide() {
        repeat(20) {
            assertFalse(bar.onScroll(15f, mayHide = true))
            assertFalse(bar.onScroll(-1f, mayHide = true))
        }
    }

    @Test fun returnsAtOnceOnScrollUp() {
        hide()
        assertTrue(bar.onScroll(-3f, mayHide = true))
        assertFalse(bar.onScroll(-3f, mayHide = true))
        // И когато вече не може да се скрива (напр. близо до началото).
        hide()
        assertFalse(bar.onScroll(-30f, mayHide = false))
    }

    /** Къс списък или близо до края: не се скрива, но и вече скритата не подскача. */
    @Test fun shortListNeverHides() {
        assertFalse(bar.onScroll(500f, mayHide = false))
        // Изминатото дотук не се брои.
        assertFalse(bar.onScroll(10f, mayHide = true))
        assertTrue(bar.onScroll(30f, mayHide = true))
        assertTrue(bar.onScroll(500f, mayHide = false))
    }

    @Test fun showStartsCountingAgain() {
        bar.onScroll(39f, mayHide = true)
        bar.show()
        assertFalse(bar.onScroll(39f, mayHide = true))
        hide()
        bar.show()
        assertFalse(bar.hidden)
    }

    @Test fun noMovementChangesNothing() {
        hide()
        assertTrue(bar.onScroll(0f, mayHide = true))
        assertTrue(bar.onScroll(Float.NaN, mayHide = true))
        assertTrue(bar.onScroll(-3f, mayHide = true))
        // Нула по средата не прекъсва движението нагоре.
        bar.onScroll(0f, mayHide = true)
        assertFalse(bar.onScroll(-3f, mayHide = true))
    }

    @Test fun enoughRowsLeft() {
        assertTrue(ScrollAwayBar.enoughLeft(lastVisible = 9, total = 100))
        assertTrue(ScrollAwayBar.enoughLeft(lastVisible = 5, total = 10))
        assertFalse(ScrollAwayBar.enoughLeft(lastVisible = 6, total = 10))
        assertFalse(ScrollAwayBar.enoughLeft(lastVisible = -1, total = 0))
    }
}
