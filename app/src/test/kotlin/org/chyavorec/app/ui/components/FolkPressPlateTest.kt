package org.chyavorec.app.ui.components

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Плочката на бързото действие: натисната „разцъфва“ от ромб в розетка, пусната се връща; без движение — не се мени. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg")
class FolkPressPlateTest {
    @get:Rule val compose = createComposeRule()
    private val interactions = MutableInteractionSource()
    private val press = PressInteraction.Press(Offset.Zero)

    private fun show(reduced: Boolean) = compose.setContent {
        CompositionLocalProvider(LocalReducedMotion provides reduced) {
            Box(Modifier.background(Color.White)) {
                FolkPressPlate(FolkIcons.Card, interactions, Modifier.testTag("plate"), container = Color.Red, content = Color.Black)
            }
        }
    }

    /** Колко пиксела покрива формата. */
    private fun inked(): Int {
        val p = compose.onNodeWithTag("plate").captureToImage().toPixelMap()
        return (0 until p.height).sumOf { y -> (0 until p.width).count { x -> p[x, y].toArgb() != Color.White.toArgb() } }
    }

    private fun emit(i: PressInteraction) {
        compose.runOnIdle { assertTrue(interactions.tryEmit(i)) }
        compose.waitForIdle()
    }

    @Test fun morphsWhilePressedAndSpringsBack() {
        show(reduced = false)
        val rest = inked()
        emit(press)
        val pressed = inked()
        assertTrue(pressed > rest * 1.2, "розетката е по-широка от ромба: $rest → $pressed")
        emit(PressInteraction.Release(press))
        assertEquals(rest, inked())
        emit(press)
        emit(PressInteraction.Cancel(press))
        assertEquals(rest, inked())
    }

    @Test fun staysStillWithReducedMotion() {
        show(reduced = true)
        val rest = inked()
        emit(press)
        assertEquals(rest, inked())
    }
}
