package org.chyavorec.app.ui.screens.my

import androidx.compose.ui.unit.dp
import org.junit.Test
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Разделите на „Моето“: кой се помни, кога пак е „Днес“ и къде стои редът им; ширината на кориците. */
class HubTabsTest {
    private val friday = LocalDate.of(2026, 12, 18)
    private val saturday = friday.plusDays(1)

    @Test fun chosenTabIsKeptThroughTheDay() {
        val state = HubTabState(HubTab.TODAY, friday)
        state.select(HubTab.READING, friday)
        assertEquals(HubTab.READING, HubTabState.restore(HubTabState.save(state), friday).tab)
        state.onDay(friday)
        assertEquals(HubTab.READING, state.tab)
    }

    @Test fun newDayOpensOnToday() {
        val state = HubTabState(HubTab.TODAY, friday)
        state.select(HubTab.PROFILE, friday)
        assertEquals(HubTab.TODAY, HubTabState.restore(HubTabState.save(state), saturday).tab)
        state.onDay(saturday)
        assertEquals(HubTab.TODAY, state.tab)
        // Избраното в новия ден се помни до следващия.
        state.select(HubTab.READING, saturday)
        state.onDay(saturday)
        assertEquals(HubTab.READING, state.tab)
    }

    @Test fun unreadableStateIsToday() {
        assertEquals(HubTab.TODAY, HubTabState.restore(emptyList(), friday).tab)
        assertEquals(HubTab.TODAY, HubTabState.restore(listOf("OLD", "?"), friday).tab)
    }

    /** Редът върви със съдържанието, докато стигне мястото си — под лентата или под малката карта. */
    @Test fun tabRowIsPinnedUnderTheMiniCard() {
        assertEquals(0f, pinnedShift(scroll = 0, top = 500, covered = 0))
        assertEquals(0f, pinnedShift(scroll = 500, top = 500, covered = 0))
        assertEquals(120f, pinnedShift(scroll = 620, top = 500, covered = 0))
        assertEquals(190f, pinnedShift(scroll = 620, top = 500, covered = 70))
    }

    /** Нов раздел започва отгоре с цялата малка карта или без нея — не с половинка. */
    @Test fun newTabNeverStopsWithHalfAMiniCard() {
        assertEquals(510, tabStartScroll(pinned = 510, cardsEnd = 500, range = 56f))
        assertEquals(444, tabStartScroll(pinned = 470, cardsEnd = 500, range = 56f))
        assertEquals(430, tabStartScroll(pinned = 430, cardsEnd = 500, range = 56f))
    }

    // ── Кориците ──────────────────────────────────────────────────────────

    @Test fun coversThatFitStandInARow() {
        // Две — винаги една до друга; три на телефон — въртележка, на широка колона — в ред.
        assertEquals(185.5f, coverRowWidth(411.dp, 2)!!.value)
        assertEquals(132f, coverRowWidth(320.dp, 2)!!.value)
        assertNull(coverRowWidth(411.dp, 3))
        assertEquals(200f, coverRowWidth(720.dp, 3)!!.value)
        assertNull(coverRowWidth(720.dp, 4))
    }

    @Test fun halfHiddenCoverHasNoText() {
        assertEquals(1f, focalShare(200f, 200f))
        assertEquals(0f, focalShare(140f, 200f))
        assertEquals(0f, focalShare(56f, 200f))
        assertEquals(0.5f, focalShare(175f, 200f), 1e-5f)
        // Преди първото подреждане.
        assertEquals(1f, focalShare(0f, 0f))
    }
}
