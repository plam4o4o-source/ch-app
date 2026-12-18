package org.chyavorec.app.ui.components

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/**
 * Вълна 33 „refresh“: редицата шевица при дърпане за опресняване ([StitchRefreshIndicator]) и
 * прелистващата се книга при първото зареждане ([BookSkeletonList]). Дърпането превърта само
 * бродирането (до маркера „stitched“); при опресняване конецът минава най-много [MAX_ITERATIONS]
 * пъти и после мястото заема осморъката — без безкраен цикъл на Lottie; при намалено движение —
 * готовата редица.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class RefreshLottieTest {
    @get:Rule val compose = createComposeRule()
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Before fun preload() {
        // Като второто показване: композициите са в кеша (иначе се четат в друга нишка).
        assertNotNull(LottieSpec.REFRESH_STITCH.loadSync(context))
        assertNotNull(LottieSpec.PAGE_FLIP.loadSync(context))
    }

    /** Кадър по кадър (с празен ход между тях) — [ms] милисекунди. */
    private fun frames(ms: Long) {
        repeat((ms / 16).toInt()) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
    }

    @Test fun stitchedMarkerSplitsPullFromThread() {
        val composition = assertNotNull(LottieSpec.REFRESH_STITCH.loadSync(context))
        val marker = assertNotNull(composition.getMarker("stitched"), "без маркера „stitched“")
        assertEquals(REFRESH_STITCHED, composition.getProgressForFrame(marker.startFrame), 0.001f)
        assertEquals(REFRESH_ROW_MS.toFloat(), composition.duration, 1f)
    }

    @Test fun pullScrubsOnlyTheStitching() {
        assertEquals(0f, refreshStitchProgress(-0.2f))
        assertEquals(0f, refreshStitchProgress(0f))
        assertEquals(REFRESH_STITCHED / 2, refreshStitchProgress(0.5f), 0.0001f)
        // На прага редицата е избродирана; по-нататъшното дърпане не пуска конеца.
        assertEquals(REFRESH_STITCHED, refreshStitchProgress(1f))
        assertEquals(REFRESH_STITCHED, refreshStitchProgress(1.8f))
    }

    private fun indicator(refreshing: () -> Boolean, reduced: Boolean) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides reduced) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    LeafRefreshBox(refreshing(), onRefresh = {}, modifier = Modifier.size(300.dp)) { Box(Modifier.fillMaxSize()) }
                }
            }
        }
    }

    private fun shows(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).assertExists()
    private fun hides(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).assertDoesNotExist()

    @Test fun longRefreshPlaysTheThreadAtMostTwiceThenTheRosetteTakesOver() {
        var refreshing by mutableStateOf(true)
        indicator({ refreshing }, reduced = false)
        frames(300)
        shows(RefreshMotifTag.ROW)
        hides(RefreshMotifTag.ROSETTE)
        // Двете минавания на конеца: 2 × 750 ms.
        frames(900)
        shows(RefreshMotifTag.ROW)
        hides(RefreshMotifTag.ROSETTE)
        // Опресняването още трае — Lottie не се върти отново, а осморъката с тичащия конец.
        frames(1_400)
        shows(RefreshMotifTag.ROSETTE)
        hides(RefreshMotifTag.ROW)
        // Готово: индикаторът се прибира, а следващото дърпане е пак с редицата.
        refreshing = false
        frames(1_500)
        shows(RefreshMotifTag.ROW)
        hides(RefreshMotifTag.ROSETTE)
    }

    @Test fun reducedMotionHoldsTheFinishedRow() {
        indicator({ true }, reduced = true)
        frames(4_000)
        shows(RefreshMotifTag.ROW)
        hides(RefreshMotifTag.ROSETTE)
    }

    @Test fun bookAboveTheSkeletonIsDecorative() {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                BookSkeletonList("Прелистваме каталога…", stillProgress = 1f)
            }
        }
        // „Зареждане…“ казва skeleton-ът — надписът под книгата не се чете втори път.
        compose.onNodeWithContentDescription("Зареждане…").assertExists()
        compose.onNodeWithText("Прелистваме каталога…").assertDoesNotExist()
        compose.onNodeWithText("Прелистваме каталога…", useUnmergedTree = true).assertDoesNotExist()
    }
}
