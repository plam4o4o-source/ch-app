package org.chyavorec.app.ui.components

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.domain.motion.BodMotions.Kind
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Малките движения „Бод“: веднъж, в точното време, без рекомпозиция на кадър и без движение, когато е намалено. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class AnimatedBodTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var state: BodMotionState
    private var compositions = 0

    /** Часовникът е спрян — промяната се съобщава сама, иначе никой не я вижда. */
    private fun change(block: () -> Unit) = compose.runOnUiThread { block(); Snapshot.sendApplyNotifications() }

    private fun toggle(initial: Boolean, reduced: Boolean = false, startOn: Boolean = initial): (Boolean) -> Unit {
        var on by mutableStateOf(initial)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides reduced) {
                state = rememberBodToggle(Kind.SEARCH_BACK, on, startOn)
                AnimatedBod(state, contentDescription = null)
                SideEffect { compositions++ }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        return { value -> change { on = value } }
    }

    @Test fun firstShownAtOnceInItsState() {
        toggle(initial = true)
        assertEquals(1f, state.progress.value)
        compose.mainClock.advanceTimeBy(100)
        assertEquals(1f, state.progress.value)
    }

    @Test fun turnsAndReturnsInTimeWithoutRecomposingEveryFrame() {
        val set = toggle(initial = false)
        val before = compositions
        set(true)
        compose.mainClock.advanceTimeBy(170)
        assertTrue(state.progress.value in 0.25f..0.75f, "по средата: ${state.progress.value}")
        compose.mainClock.advanceTimeBy(200)
        assertEquals(1f, state.progress.value)
        assertTrue(compositions - before <= 1, "рекомпозиции: ${compositions - before}")
        set(false)
        compose.mainClock.advanceTimeBy(370)
        assertEquals(0f, state.progress.value)
        assertTrue(!state.progress.isRunning)
    }

    /** Влиза на екрана по средата на смяната (разгънатото поле за търсене) — тръгва от началния вид. */
    @Test fun canStartFromTheOtherState() {
        toggle(initial = true, startOn = false)
        assertTrue(state.progress.value < 0.2f, "${state.progress.value}")
        compose.mainClock.advanceTimeBy(400)
        assertEquals(1f, state.progress.value)
    }

    @Test fun reducedMotionGoesStraightToTheEnd() {
        val set = toggle(initial = false, reduced = true)
        set(true)
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
        assertEquals(1f, state.progress.value)
    }

    private fun play(reduced: Boolean): () -> Int {
        var play by mutableStateOf(false)
        var played = 0
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides reduced) {
                state = rememberBodPlay(Kind.RENEW, play) { played++; play = false }
                AnimatedBod(state, contentDescription = null)
            }
        }
        compose.mainClock.advanceTimeBy(200)
        assertEquals(0f, state.progress.value)
        assertEquals(0, played)
        change { play = true }
        return { played }
    }

    @Test fun playsOnceAndRests() {
        val played = play(reduced = false)
        compose.mainClock.advanceTimeBy(190)
        assertTrue(state.progress.value in 0.25f..0.75f, "по средата: ${state.progress.value}")
        compose.mainClock.advanceTimeBy(1_000)
        assertEquals(1, played())
        assertEquals(0f, state.progress.value)
        assertTrue(!state.progress.isRunning)
    }

    @Test fun reducedMotionDoesNotPlayButReportsIt() {
        val played = play(reduced = true)
        repeat(3) {
            compose.mainClock.advanceTimeByFrame()
            assertEquals(0f, state.progress.value)
        }
        assertEquals(1, played())
    }

    private fun capture(tag: String): Bitmap = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()

    /** В покой движещата се икона е същата като обикновената — смяната им не се вижда. */
    @Test fun atRestItIsTheOrdinaryIcon() {
        val pairs = listOf(Kind.SEARCH_BACK to FolkIcons.Search, Kind.RENEW to FolkIcons.Renew)
        compose.setContent {
            Row {
                pairs.forEach { (kind, icon) ->
                    Box(Modifier.testTag("$kind-moving").background(Color.White)) {
                        AnimatedBod(rememberBodToggle(kind, on = false), null, Modifier.size(48.dp), tint = Color.Black)
                    }
                    Box(Modifier.testTag("$kind-icon").background(Color.White)) { Icon(icon, null, Modifier.size(48.dp), tint = Color.Black) }
                }
            }
        }
        for ((kind, _) in pairs) {
            val a = capture("$kind-moving")
            val b = capture("$kind-icon")
            assertEquals(b.width to b.height, a.width to a.height)
            var diff = 0L
            for (y in 0 until a.height) for (x in 0 until a.width) diff += abs(AndroidColor.red(a.getPixel(x, y)) - AndroidColor.red(b.getPixel(x, y)))
            val mean = diff / 255.0 / (a.width * a.height)
            assertTrue(mean < 0.01, "$kind: разлика ${"%.4f".format(mean)}")
        }
    }
}
