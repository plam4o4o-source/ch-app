package org.chyavorec.app.ui.screens.my

import org.junit.Test
import kotlin.test.assertEquals

/** Кога и колко се показва малката карта в „Моето“ — само по превъртането ([miniCardFraction]). */
class HubMiniCardTest {
    private fun fraction(scroll: Int, max: Int = 2_000, cards: Int = 400, snap: Boolean = false) = miniCardFraction(scroll, max, cards, 100f, snap)

    @Test fun slidesInWithTheLastStripOfTheBigCard() {
        assertEquals(0f, fraction(0))
        assertEquals(0f, fraction(300))
        assertEquals(0.5f, fraction(350), 1e-5f)
        assertEquals(1f, fraction(400))
        assertEquals(1f, fraction(2_000))
    }

    /** Намалено движение и TalkBack: само скрита или цяла. */
    @Test fun snapsWithoutInBetween() {
        assertEquals(0f, fraction(399, snap = true))
        assertEquals(1f, fraction(400, snap = true))
    }

    /** Без карти (гост) или с кратко съдържание — никога, и не остава наполовина в края. */
    @Test fun neverWithoutCardsOrWithShortContent() {
        assertEquals(0f, fraction(500, cards = 0))
        assertEquals(0f, fraction(399, max = 399))
        assertEquals(0f, fraction(399, max = 399, snap = true))
        assertEquals(1f, fraction(400, max = 400))
    }

    /** Преди първото подреждане на съдържанието (най-голямото превъртане още не е известно). */
    @Test fun hiddenBeforeLayout() = assertEquals(0f, fraction(0, max = Int.MAX_VALUE, cards = 0))
}
