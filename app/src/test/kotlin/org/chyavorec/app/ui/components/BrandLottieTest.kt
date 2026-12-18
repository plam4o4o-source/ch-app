package org.chyavorec.app.ui.components

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.screens.site.isVillagePage
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Вълна 33 · марката: яворовото листо (без Lottie до първия кадър + закъснението), гайдата и
 * тъпанът до хорото (ред от три, всяка до 128 × 96 dp), совата в празните състояния (без втора
 * значка до нея) и страницата „Яворец“.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg-w360dp-h740dp-xhdpi")
class BrandLottieTest {
    @get:Rule val compose = createComposeRule()

    @Before fun preload() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        for (spec in listOf(LottieSpec.MAPLE_LEAF, LottieSpec.BAGPIPE, LottieSpec.DRUM, LottieSpec.LIBRARY_OWL, LottieSpec.FOLK_MUSIC)) {
            assertNotNull(spec.loadSync(context), "$spec не се чете")
        }
    }

    @Test fun newAnimationsAreAtTheEndOfTheSpec() {
        // Другите анимации пазят реда си (новите — накрая).
        val names = LottieSpec.entries.map { it.name }
        assertTrue(names.indexOf("FOLK_MUSIC") < names.indexOf("MAPLE_LEAF"))
        assertEquals(listOf("MAPLE_LEAF", "BAGPIPE", "DRUM", "LIBRARY_OWL"), names.subList(names.indexOf("MAPLE_LEAF"), names.indexOf("MAPLE_LEAF") + 4))
    }

    @Test fun loadingLeafWaitsForTheFirstFrameAndTheDelay() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            ChitalishteTheme {
                CompositionLocalProvider(LocalReducedMotion provides false) {
                    Box { LoadingMapleLeaf(Modifier.size(72.dp).testTag("leaf")) }
                }
            }
        }
        // Първият кадър и половината от закъснението — без Lottie.
        compose.mainClock.advanceTimeBy(LOADING_LEAF_DELAY_MS / 2)
        compose.onNodeWithTag("leaf").assertDoesNotExist()
        compose.mainClock.advanceTimeBy(LOADING_LEAF_DELAY_MS)
        compose.onNodeWithTag("leaf").assertExists()
    }

    @Test fun ensembleRowFitsANarrowPhoneInFourToThree() {
        compose.setContent {
            ChitalishteTheme {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    Box(Modifier.width(328.dp)) { FolkEnsembleRow(Modifier.testTag("row")) }
                }
            }
        }
        val row = compose.onNodeWithTag("row").fetchSemanticsNode().boundsInRoot
        val density = compose.density.density
        // Три по-малки от 128 dp в 328 dp; височината — 3/4 от ширината на една.
        val cell = (row.width - 8 * density) / 3
        assertTrue(cell <= 128 * density + 1, "клетка $cell px")
        assertEquals(cell * 3 / 4, row.height, 2f)
        // Декоративни: TalkBack не чете нищо от реда.
        assertEquals(0, compose.onAllNodesWithContentDescription("", substring = true).fetchSemanticsNodes().size)
    }

    @Config(qualifiers = "bg-w720dp-h740dp-xhdpi")
    @Test fun ensembleRowKeepsTheHoroSizeOnAWideScreen() {
        compose.setContent {
            ChitalishteTheme {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    Box(Modifier.width(600.dp)) { FolkEnsembleRow(Modifier.testTag("row")) }
                }
            }
        }
        val row = compose.onNodeWithTag("row").fetchSemanticsNode().boundsInRoot
        assertEquals(96 * compose.density.density, row.height, 2f)
    }

    @Test fun owlStandsAloneInTheEmptyState() {
        assertEquals(false, medallionBeside(hasAnimation = false, lottie = LottieSpec.LIBRARY_OWL, motion = EmptyMotion.STACK))
        assertEquals(false, medallionBeside(hasAnimation = false, lottie = LottieSpec.LIBRARY_OWL, motion = EmptyMotion.ENVELOPE))
    }

    @Test fun villagePageIsRecognisedByItsAddress() {
        assertTrue(isVillagePage("https://chyavorec.org/selo-yavorec"))
        assertTrue(isVillagePage("https://chyavorec.org/selo-yavorec/"))
        assertTrue(isVillagePage("https://chyavorec.org/selo-yavorec?x=1"))
        assertEquals(false, isVillagePage("https://chyavorec.org/nature"))
        assertEquals(false, isVillagePage("https://chyavorec.org/news/selo-yavorec"))
    }
}
