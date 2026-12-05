package org.chyavorec.app.ui.screens.catalog

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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

/**
 * Плъзгачът за годините във филтрите на каталога ([YearRangeSlider], с RangeSliderState) е същият като
 * досегашния (отменения RangeSlider(value = …)): еднакво нарисуван, със същите стойности за екранния
 * четец, следва заявката и новия обхват на фасетите и връща същите години при плъзгане.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class YearRangeSliderTest {
    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule val compose = createComposeRule(ComposeUiTestConfig(effectContext = UnconfinedTestDispatcher()))
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private var min by mutableStateOf(1950)
    private var max by mutableStateOf(2026)
    private var newFrom by mutableStateOf<Int?>(1990)
    private var newTo by mutableStateOf<Int?>(2010)
    private var oldFrom by mutableStateOf<Int?>(1990)
    private var oldTo by mutableStateOf<Int?>(2010)

    private fun show() = compose.setContent {
        ChitalishteTheme(mode = ThemeMode.LIGHT) {
            Column(Modifier.background(MaterialTheme.colorScheme.surface).padding(20.dp)) {
                Box(Modifier.fillMaxWidth().testTag("new")) {
                    YearRangeSlider(min, max, newFrom, newTo) { f, t -> newFrom = f; newTo = t }
                }
                Box(Modifier.fillMaxWidth().testTag("old")) {
                    // Досегашният код на FiltersSheet — само за сравнението.
                    val lo = min
                    val hi = max
                    @Suppress("DEPRECATION")
                    RangeSlider(
                        value = (oldFrom ?: lo).toFloat()..(oldTo ?: hi).toFloat(),
                        valueRange = lo.toFloat()..hi.toFloat(),
                        onValueChange = { r ->
                            oldFrom = r.start.toInt().takeIf { y -> y > lo }
                            oldTo = r.endInclusive.toInt().takeIf { y -> y < hi }
                        },
                    )
                }
            }
        }
    }

    private fun image(tag: String): Bitmap =
        compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, false)

    private fun ranges(tag: String): List<ProgressBarRangeInfo> =
        compose.onAllNodes(hasAnyAncestor(hasTestTag(tag)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo), useUnmergedTree = true)
            .fetchSemanticsNodes().map { it.config[SemanticsProperties.ProgressBarRangeInfo] }

    private fun assertSame(step: String) {
        compose.waitForIdle()
        val a = image("new")
        val b = image("old")
        assertEquals(b.width to b.height, a.width to a.height, step)
        val pa = IntArray(a.width * a.height).also { a.getPixels(it, 0, a.width, 0, 0, a.width, a.height) }
        val pb = IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }
        assertTrue(pa.contentEquals(pb), "$step: различно нарисувани")
        val ra = ranges("new")
        assertEquals(2, ra.size, "$step: два плъзгача за екранния четец")
        assertEquals(ranges("old"), ra, step)
    }

    @Test fun sameAsTheDeprecatedSlider() {
        show()
        assertSame("1990–2010")
        File(outDir, "catalog-year-slider.png").outputStream().use { compose.onNodeWithTag("new").captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }

        // Заявката се сменя отвън (напр. „Изчисти филтрите“) — плъзгачите я следват.
        newFrom = null; newTo = null; oldFrom = null; oldTo = null
        assertSame("целият обхват")
        newFrom = 2000; oldFrom = 2000
        assertSame("от 2000")

        // Нов обхват от фасетите (друг отдел).
        min = 1980; max = 2020
        assertSame("1980–2020")

        // Плъзгане (по-близкият плъзгач) — същите години и в двата.
        for (tag in listOf("new", "old")) {
            compose.onNodeWithTag(tag).performTouchInput {
                swipe(Offset(width * 0.55f, centerY), Offset(width * 0.75f, centerY), 300)
            }
        }
        compose.waitForIdle()
        assertEquals(oldFrom to oldTo, newFrom to newTo)
        assertSame("след плъзгане")
    }
}
