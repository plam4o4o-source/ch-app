package org.chyavorec.app.ui.components

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.screens.scan.scanFrameState
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Рамката на скенера ([ScanFrameAnimation]): лъчът се повтаря само докато скенерът се отваря,
 * иначе минава веднъж; при намалено движение — само спокойната рамка. И кое състояние кога.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class ActionAnimationsTest {
    @get:Rule val compose = createComposeRule()

    @Before fun preload() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        LottieSpec.entries.forEach { assertNotNull(it.loadSync(context), "$it не се чете") }
    }

    @Test fun frameStateFollowsTheScanner() {
        assertEquals(ScanFrameState.OFF, scanFrameState(unavailable = true, found = false, opening = false))
        assertEquals(ScanFrameState.SUCCESS, scanFrameState(unavailable = false, found = true, opening = false))
        assertEquals(ScanFrameState.WAITING, scanFrameState(unavailable = false, found = false, opening = true))
        assertEquals(ScanFrameState.IDLE, scanFrameState(unavailable = false, found = false, opening = false))
    }

    private fun capture(tag: String): Bitmap = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()

    /** Каква част от пикселите се различава видимо (> 48 в някой канал). */
    private fun differ(a: Bitmap, b: Bitmap): Float {
        assertEquals(a.width, b.width)
        var n = 0
        for (x in 0 until a.width) for (y in 0 until a.height) {
            val p = a.getPixel(x, y)
            val q = b.getPixel(x, y)
            val d = maxOf(
                abs(android.graphics.Color.red(p) - android.graphics.Color.red(q)),
                abs(android.graphics.Color.green(p) - android.graphics.Color.green(q)),
                abs(android.graphics.Color.blue(p) - android.graphics.Color.blue(q)),
            )
            if (d > 48) n++
        }
        return n.toFloat() / (a.width * a.height)
    }

    private fun show(state: ScanFrameState, reduced: Boolean) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides reduced) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    Column {
                        Box(Modifier.testTag("live").background(Color.White)) { ScanFrameAnimation(state, Modifier.size(160.dp, 120.dp)) }
                        Box(Modifier.testTag("rest").background(Color.White)) {
                            ScanFrameAnimation(state, Modifier.size(160.dp, 120.dp), stillProgress = 1f)
                        }
                    }
                }
            }
        }
        awaitDrawn("live")
        awaitDrawn("rest")
    }

    /**
     * Файлът се чете в друга нишка — по истинския часовник, не по тестовия. Без това изчакване на
     * натоварена машина лъчът тръгва чак по средата на броенето и „покоят“ го хваща в движение.
     */
    private fun awaitDrawn(tag: String) {
        val until = System.nanoTime() + 10_000_000_000L
        while (blank(capture(tag))) {
            assertTrue(System.nanoTime() < until, "$tag: рисунката не се появи")
            Thread.sleep(5)
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
    }

    private fun blank(b: Bitmap): Boolean {
        for (x in 0 until b.width) for (y in 0 until b.height) if (b.getPixel(x, y) != android.graphics.Color.WHITE) return false
        return true
    }

    /** До ~0,6 s след началото на второто изиграване на лъча (първото е 1,2 s, следващото — след SCAN_SWEEP_PERIOD_MS). */
    private fun advanceToSecondSweep() {
        val until = SCAN_SWEEP_PERIOD_MS + 600
        var t = 0L
        while (t < until) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
            t += 16
        }
    }

    @Test fun waitingSweepsAgainAndAgain() {
        show(ScanFrameState.WAITING, reduced = false)
        advanceToSecondSweep()
        val d = differ(capture("live"), capture("rest"))
        println("ActionAnimationsTest waiting: ${"%.2f".format(d * 100)} %")
        assertTrue(d > 0.01f, "лъчът не тръгна отново: $d")
    }

    @Test fun idleSweepsOnceThenRests() {
        show(ScanFrameState.IDLE, reduced = false)
        advanceToSecondSweep()
        val d = differ(capture("live"), capture("rest"))
        assertTrue(d < 0.01f, "лъчът се повтаря и в покой: $d")
    }

    @Test fun reducedMotionShowsTheStillFrame() {
        show(ScanFrameState.WAITING, reduced = true)
        repeat(3) {
            compose.mainClock.advanceTimeBy(700)
            val d = differ(capture("live"), capture("rest"))
            assertTrue(d < 0.01f, "кадър ${it + 1}: не е спокойната рамка ($d)")
        }
    }
}
