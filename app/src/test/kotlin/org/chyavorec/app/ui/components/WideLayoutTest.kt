package org.chyavorec.app.ui.components

import androidx.compose.ui.unit.dp
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Праговете за широк прозорец: кога списъкът става мрежа и в колко колони. */
class WideLayoutTest {
    @Test fun phoneKeepsOneColumn() {
        // Телефон вертикално и хоризонтално (по-късата страна под 600 dp) — списъкът както досега.
        assertEquals(1, listColumns(411.dp, 411.dp, 891.dp))
        assertEquals(1, listColumns(771.dp, 891.dp, 411.dp))
        assertFalse(isTabletWindow(891.dp, 411.dp))
    }

    @Test fun tabletPortraitHasTwoColumns() {
        assertTrue(isTabletWindow(800.dp, 1280.dp))
        // Вертикално: 800 dp без страничната лента.
        assertEquals(2, listColumns(720.dp, 800.dp, 1280.dp))
    }

    @Test fun tabletLandscapeHasThreeColumnsWithoutDetail() {
        assertEquals(3, listColumns(1200.dp, 1280.dp, 800.dp))
        // До отворена отдясно статия списъкът е тесен — една колона.
        assertEquals(1, listColumns(500.dp, 1280.dp, 800.dp))
        // „Искам да прочета“ в панела на „Моето“ (~700 dp) — мрежа.
        assertEquals(2, listColumns(699.dp, 1280.dp, 800.dp))
    }

    @Test fun thresholdsMatchTheTwoPaneWindow() {
        assertEquals(600.dp, TabletMinSide)
        assertEquals(840.dp, WideMinWidth)
        assertEquals(480.dp, LowWindowHeight)
        assertEquals(1, listColumns(599.dp, 800.dp, 1280.dp))
        assertEquals(2, listColumns(600.dp, 600.dp, 960.dp))
    }

    @Test fun coverGridInTabletSidePane() {
        // „Искам да прочета“ отдясно на хоризонтален таблет (~580 dp) — пак корици в мрежа.
        assertTrue(coverGridFits(580.dp, 1280.dp, 800.dp))
        assertTrue(coverGridFits(800.dp, 800.dp, 1280.dp))
        // Телефон (и хоризонтално) — списък.
        assertFalse(coverGridFits(411.dp, 411.dp, 891.dp))
        assertFalse(coverGridFits(891.dp, 891.dp, 411.dp))
        assertFalse(coverGridFits(479.dp, 1280.dp, 800.dp))
    }
}
