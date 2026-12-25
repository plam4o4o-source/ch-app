package org.chyavorec.app.ui.components

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.captureScreen
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Бутоните само с икона ([AppIconButton]): подсказка при задържане, име — веднъж, мястото и размерът — същите. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h300dp-xhdpi")
class AppIconButtonTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private var clicks = 0

    @Composable
    private fun Screen(mode: ThemeMode, palette: ThemePalette, fontScale: Float) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale), LocalReducedMotion provides true) {
            ChitalishteTheme(mode = mode, style = ThemeStyle(palette)) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    Column {
                        BackTopBar("Статия", onBack = {}, actions = {
                            AppIconButton(Icons.Outlined.Share, "Сподели", onClick = { clicks++ })
                        })
                        Box(Modifier.size(200.dp)) {
                            AppIconButton(Icons.Outlined.Share, "В ъгъла", onClick = {}, modifier = Modifier.align(Alignment.BottomEnd))
                        }
                    }
                }
            }
        }
    }

    private fun shown(text: String) = compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()

    private fun holdAndCapture(name: String, mode: ThemeMode = ThemeMode.LIGHT, palette: ThemePalette = ThemePalette.YAVORETS, fontScale: Float = 1f) {
        compose.setContent { Screen(mode, palette, fontScale) }
        val button = compose.onNodeWithContentDescription("Сподели")
        compose.mainClock.autoAdvance = false
        button.performTouchInput { down(center) }
        // На стъпки: задържането, прозорецът на подсказката, появяването ѝ.
        repeat(8) { compose.mainClock.advanceTimeBy(200); compose.waitForIdle() }
        assertTrue(shown("Сподели"), "подсказката се вижда, докато пръстът е върху бутона")
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        button.performTouchInput { up() }
        repeat(8) { compose.mainClock.advanceTimeBy(400); compose.waitForIdle() }
        assertEquals(0, clicks, "задържането не натиска бутона")
        assertTrue(!shown("Сподели"), "подсказката се скрива сама")
        compose.mainClock.autoAdvance = true
        button.performClick()
        compose.waitForIdle()
        assertEquals(1, clicks)
    }

    @Test fun holdShowsTheNameLight() = holdAndCapture("w42-m3-01-tooltip-light")

    @Test fun holdShowsTheNameNightDark() = holdAndCapture("w42-m3-02-tooltip-night-dark", ThemeMode.DARK, ThemePalette.NIGHT)

    /** Подсказката е отделен прозорец, но текстът ѝ е с мащаба на приложението. */
    @Test fun holdShowsTheNameLargeFont() = holdAndCapture("w42-m3-03-tooltip-font2", fontScale = 2f)

    /** Истинският пръст леко мърда, докато задържа — вдигането пак не натиска бутона, а кратко докосване — да. */
    @Test fun aTremblingHoldDoesNotPress() {
        compose.setContent { Screen(ThemeMode.LIGHT, ThemePalette.YAVORETS, 1f) }
        val button = compose.onNodeWithContentDescription("Сподели")
        button.performTouchInput {
            down(center)
            repeat(30) { moveBy(Offset(if (it % 2 == 0) 1f else -1f, 0f), delayMillis = 40) }
            up()
        }
        compose.waitForIdle()
        assertEquals(0, clicks, "задържане с леко движение не натиска бутона")
        button.performTouchInput {
            down(center)
            repeat(3) { moveBy(Offset(1f, 0f), delayMillis = 20) }
            up()
        }
        compose.waitForIdle()
        assertEquals(1, clicks, "краткото докосване натиска")
    }

    @Test fun keepsPlaceSizeAndRole() {
        compose.setContent { Screen(ThemeMode.LIGHT, ThemePalette.YAVORETS, 1f) }
        val corner = compose.onNodeWithContentDescription("В ъгъла")
        corner.assertWidthIsAtLeast(40.dp).assertHeightIsAtLeast(40.dp)
        val node = corner.fetchSemanticsNode()
        assertEquals(Role.Button, node.config[SemanticsProperties.Role])
        // Полето за докосване (48 dp) опира в ъгъла на кутията 200 × 200 — подравняването от модификатора важи.
        val density = node.layoutInfo.density.density
        assertEquals(200f * density, node.touchBoundsInRoot.right, 1f)
    }

    /** С екранен четец няма подсказка (името вече е прочетено) — нито действие „задръж“. */
    @Test fun noTooltipWithAScreenReader() {
        compose.setContent {
            CompositionLocalProvider(LocalTouchExploration provides true) { Screen(ThemeMode.LIGHT, ThemePalette.YAVORETS, 1f) }
        }
        val node = compose.onNodeWithContentDescription("Сподели").fetchSemanticsNode()
        assertEquals(listOf("Сподели"), node.config[SemanticsProperties.ContentDescription])
        assertNull(node.config.getOrNull(SemanticsActions.OnLongClick))
    }
}
