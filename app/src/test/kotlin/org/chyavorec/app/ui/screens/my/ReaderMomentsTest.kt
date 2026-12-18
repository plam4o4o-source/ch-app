package org.chyavorec.app.ui.screens.my

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.data.catalog.ReadingStreak
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Вълна 34 „reader“: маркерите на кандилото и дръвчето, степените, поздравът и серията. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class ReaderMomentsTest {
    @get:Rule val compose = createComposeRule()
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test fun kandiloMarkersAreTheFlameStages() {
        val c = assertNotNull(LottieSpec.READING_KANDILO.loadSync(context))
        // Lottie свършва 0,01 кадъра преди края (op − 0,01).
        assertEquals(KANDILO_FRAMES, c.endFrame - c.startFrame, 0.05f)
        for (stage in 1..ReadingStreak.MAX_STAGE) {
            val marker = assertNotNull(c.getMarker("flame_$stage"), "flame_$stage")
            assertEquals(c.getProgressForFrame(marker.startFrame), kandiloProgress(stage), 0.001f)
        }
        // Всяка следваща степен — по-нататък в анимацията.
        assertEquals((1..4).map(::kandiloProgress).sorted(), (1..4).map(::kandiloProgress))
    }

    @Test fun oneLeafPerBookUpToTheWholeTree() {
        val c = assertNotNull(LottieSpec.READING_TREE.loadSync(context))
        val steps = (1..TREE_LEAVES).map { treeProgress(c, it) }
        assertTrue(steps.zipWithNext().all { (a, b) -> b > a }, "всяка книга — по-нататък: $steps")
        assertEquals(c.getProgressForFrame(c.getMarker("leaf_first")!!.startFrame), steps.first(), 0.001f)
        assertEquals(c.getProgressForFrame(c.getMarker("leaf_last")!!.startFrame), steps.last(), 0.001f)
        // Над 24 книги — цялото дърво; без книги — само земята.
        assertEquals(steps.last(), treeProgress(c, 40))
        assertEquals(0f, treeProgress(c, 0))
        assertTrue(steps.last() <= 1f)
    }

    @Test fun greetingSaysTheName() {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                NameDayGreeting("Христина", play = false, today = LocalDate.of(2026, 12, 25), stillProgress = 1f)
            }
        }
        compose.onNodeWithText("Честит имен ден, Христина!").assertExists()
    }

    @Test fun streakLabelOnlyWithAStreak() {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    Column {
                        ReadingFlame(0)
                        ReadingFlame(3)
                        ReadingFlame(1)
                    }
                }
            }
        }
        compose.onNodeWithText("3 седмици поред").assertExists()
        compose.onNodeWithText("1 седмица поред").assertExists()
        compose.onAllNodesWithText("0 седмици поред").assertCountEquals(0)
    }

    /** Намалено движение: кандилото стои на пламъка на степента си ([AppLottie] endProgress), не на края. */
    @Test fun reducedMotionRestsOnTheStage() {
        assertNotNull(LottieSpec.READING_KANDILO.loadSync(context))
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                Column {
                    CompositionLocalProvider(LocalReducedMotion provides true) {
                        AppLottie(LottieSpec.READING_KANDILO, Modifier.size(96.dp).testTag("reduced"), endProgress = kandiloProgress(1))
                    }
                    AppLottie(LottieSpec.READING_KANDILO, Modifier.size(96.dp).testTag("stage"), stillProgress = kandiloProgress(1))
                    AppLottie(LottieSpec.READING_KANDILO, Modifier.size(96.dp).testTag("end"), stillProgress = 1f)
                }
            }
        }
        compose.waitForIdle()
        val reduced = capture("reduced")
        assertTrue(same(reduced, capture("stage")), "намалено движение — степента")
        assertTrue(!same(reduced, capture("end")), "не целият пламък")
    }

    private fun capture(tag: String): Bitmap = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()

    private fun same(a: Bitmap, b: Bitmap): Boolean {
        if (a.width != b.width || a.height != b.height) return false
        var diff = 0
        for (y in 0 until a.height) for (x in 0 until a.width) {
            val p = a.getPixel(x, y)
            val q = b.getPixel(x, y)
            if (abs((p shr 16 and 0xFF) - (q shr 16 and 0xFF)) + abs((p shr 8 and 0xFF) - (q shr 8 and 0xFF)) + abs((p and 0xFF) - (q and 0xFF)) > 24) diff++
        }
        return diff <= a.width * a.height / 200
    }
}
