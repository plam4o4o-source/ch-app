package org.chyavorec.app.ui.components

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Рамката на фокуса: вижда се само при клавиатура и само около избрания елемент; при докосване — нищо. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w360dp-h640dp-xhdpi")
class FocusFrameTest {
    @get:Rule val rule = createComposeRule()

    private class Mode(override val inputMode: InputMode) : InputModeManager {
        override fun requestInputMode(inputMode: InputMode) = inputMode == this.inputMode
    }

    private var primary = Color.Unspecified
    private var surface = Color.Unspecified

    private fun show(mode: InputMode) = rule.setContent {
        ChitalishteTheme(mode = ThemeMode.LIGHT) {
            primary = MaterialTheme.colorScheme.primary
            surface = MaterialTheme.colorScheme.surface
            CompositionLocalProvider(LocalInputModeManager provides Mode(mode)) {
                Row {
                    for (tag in listOf("едно", "две")) {
                        val interaction = remember { MutableInteractionSource() }
                        Box(
                            Modifier.testTag(tag).size(60.dp).clickable(interaction, indication = null) {}
                                .focusFrame(interaction, RectangleShape).background(Color.Red),
                        )
                    }
                }
            }
        }
    }

    /** Цветовете от ръба навътре: на 1 dp, на 4 dp и в средата. */
    private fun colors(tag: String): List<Color> {
        rule.waitForIdle()
        val map = rule.onNodeWithTag(tag).captureToImage().toPixelMap()
        val dp = map.width / 60
        return listOf(dp, 4 * dp, map.width / 2).map { map[it, map.height / 2] }
    }

    @Test fun keyboardFocusIsFramed() {
        show(InputMode.Keyboard)
        assertEquals(listOf(Color.Red, Color.Red, Color.Red), colors("едно"))
        rule.onNodeWithTag("едно").requestFocus()
        assertEquals(listOf(primary, surface, Color.Red), colors("едно"))
        assertEquals(listOf(Color.Red, Color.Red, Color.Red), colors("две"))
        // Фокусът се мести — и рамката с него.
        rule.onNodeWithTag("две").requestFocus()
        assertEquals(listOf(Color.Red, Color.Red, Color.Red), colors("едно"))
        assertEquals(listOf(primary, surface, Color.Red), colors("две"))
    }

    @Test fun touchLeavesNoFrame() {
        show(InputMode.Touch)
        rule.onNodeWithTag("едно").performClick()
        assertEquals(listOf(Color.Red, Color.Red, Color.Red), colors("едно"))
    }

    /** Без ефект при докосване (`indication = null`) фокусът не личи — всяко такова място си има рамка. */
    @Test fun everyClickableWithoutIndicationHasAFrame() {
        // Тъмното около камерата затваря листа; до него се стига и с „Затвори“.
        val exempt = setOf("ScanScreen.kt")
        val missing = File("src/main/kotlin").walkTopDown().filter { it.extension == "kt" && it.name !in exempt }.filter { file ->
            val text = file.readText()
            "indication = null" in text && "focusFrame(" !in text
        }.map { it.name }.toList()
        assertTrue(missing.isEmpty(), "без рамка при фокус: $missing")
    }
}
