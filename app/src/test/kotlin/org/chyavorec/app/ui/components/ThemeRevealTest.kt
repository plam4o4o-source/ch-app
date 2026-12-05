package org.chyavorec.app.ui.components

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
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
import kotlin.test.assertFalse
import kotlin.test.assertNull

/**
 * Смяната на темата с кръгово разкриване ([ThemeReveal]): темата се сменя, снимката на стария
 * екран се маха след кръга, а цветовете под нея не се анимират цвят по цвят; при намалено
 * движение — веднага, без снимка. Снимката по средата на кръга — за преглед (клон „screenshots“).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class ThemeRevealTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private var mode by mutableStateOf(ThemeMode.LIGHT)
    private var style by mutableStateOf(ThemeStyle())
    private var go by mutableStateOf(0)
    private var reveal: ThemeReveal? = null

    private fun setUp(reduced: Boolean, change: () -> Unit) {
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides reduced) {
                ThemeRevealHost(themeKey = mode to style) {
                    val r = LocalThemeReveal.current
                    reveal = r
                    ChitalishteTheme(mode = mode, style = style) {
                        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
                            Text("Настройки", style = MaterialTheme.typography.headlineMedium)
                            repeat(5) {
                                Box(Modifier.fillMaxWidth().padding(vertical = 8.dp).height(72.dp).background(MaterialTheme.colorScheme.primaryContainer))
                            }
                        }
                    }
                    LaunchedEffect(go) { if (go > 0) r?.change(Offset(300f, 400f)) { change() } }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun shot(name: String) {
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun darkThemeIsRevealedInACircleAndTheSnapshotIsReleased() {
        setUp(reduced = false) { mode = ThemeMode.DARK }
        compose.mainClock.autoAdvance = false
        go++
        // Записът на кадъра, снимката, новата тема и половината от кръга.
        repeat(4) { compose.mainClock.advanceTimeByFrame() }
        compose.mainClock.advanceTimeBy(ThemeReveal.REVEAL_MS / 2L)
        shot("w26-theme-reveal-mid")
        compose.mainClock.advanceTimeBy(ThemeReveal.THEME_WAIT_MS + ThemeReveal.REVEAL_MS)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(ThemeMode.DARK, mode)
        val r = reveal!!
        assertNull(r.snapshot)
        assertFalse(r.instant)
        assertFalse(r.capturing)
        shot("w26-theme-reveal-end")
    }

    @Test fun paletteChangeIsRevealedToo() {
        setUp(reduced = false) { style = ThemeStyle(palette = ThemePalette.LEVSKI) }
        go++
        compose.mainClock.advanceTimeBy(ThemeReveal.THEME_WAIT_MS + ThemeReveal.REVEAL_MS + 500L)
        compose.waitForIdle()
        assertEquals(ThemePalette.LEVSKI, style.palette)
        assertNull(reveal!!.snapshot)
    }

    @Test fun reducedMotionSwitchesAtOnceWithoutASnapshot() {
        setUp(reduced = true) { mode = ThemeMode.DARK }
        go++
        compose.waitForIdle()
        assertEquals(ThemeMode.DARK, mode)
        assertNull(reveal!!.snapshot)
        assertFalse(reveal!!.capturing)
    }

    @Test fun circleGrowsToTheFarthestCorner() {
        val size = Size(400f, 800f)
        // От горния ляв ъгъл — до долния десен.
        assertEquals(Math.hypot(400.0, 800.0).toFloat(), ThemeReveal.coverRadius(Offset.Zero, size), 0.01f)
        // От средата — половината диагонал; без място — също от средата.
        assertEquals(Math.hypot(200.0, 400.0).toFloat(), ThemeReveal.coverRadius(Offset(200f, 400f), size), 0.01f)
        assertEquals(Math.hypot(200.0, 400.0).toFloat(), ThemeReveal.coverRadius(Offset.Unspecified, size), 0.01f)
    }
}
