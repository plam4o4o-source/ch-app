package org.chyavorec.app.ui

import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.screens.catalog.holdIsFresh
import org.chyavorec.app.ui.screens.my.renewSnackbarAnimation
import org.junit.Test
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Вълна 34 „books“: коя анимация потвърждава заявката и удължаването — само чисти функции, без
 * мрежа (нищо не се заявява и не се удължава).
 */
class W34BooksFeedbackTest {
    private val now = Instant.parse("2026-12-18T10:00:00Z")

    /** Лентичката пада само за току-що заявена книга (от този екран), не за заявена вчера. */
    @Test fun holdIsFreshOnlyRightAfterPlacing() {
        assertTrue(holdIsFresh(now, now))
        assertTrue(holdIsFresh(now.minusSeconds(5), now))
        assertFalse(holdIsFresh(now.minusSeconds(120), now))
        assertFalse(holdIsFresh(now.minusSeconds(86_400), now))
        // Часовникът на телефона е върнат назад — не „току-що“.
        assertFalse(holdIsFresh(now.plusSeconds(60), now))
    }

    /** Удължено — часовникът и календарът; само заявка (датата още е старата) — отметката. */
    @Test fun renewAnimationFollowsTheOutcome() {
        assertEquals(LottieSpec.RENEW_CLOCK, renewSnackbarAnimation(pending = false))
        assertEquals(LottieSpec.SUCCESS_CHECK, renewSnackbarAnimation(pending = true))
    }
}
