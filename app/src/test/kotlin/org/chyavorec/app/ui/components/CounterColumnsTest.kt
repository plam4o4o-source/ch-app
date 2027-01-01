package org.chyavorec.app.ui.components

import android.app.Application
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.R
import org.chyavorec.app.ui.assertNoMidWordBreak
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** „Читалището в числа“: броячите са един до друг, докато думите им се събират, а при едър текст — един под друг. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w360dp-h800dp-xhdpi")
class CounterColumnsTest {
    @get:Rule val rule = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()

    private val labels get() = listOf(
        app.getString(R.string.stat_years),
        app.resources.getQuantityString(R.plurals.stat_books, 6123),
        app.resources.getQuantityString(R.plurals.stat_events, 4),
    )
    private val values = listOf(104, 6123, 4)
    private var scale by mutableStateOf(1f)

    private fun show(content: @Composable () -> Unit) = rule.setContent {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
            ChitalishteTheme(mode = ThemeMode.LIGHT) { CounterColumns(Modifier.fillMaxWidth(), content) }
        }
    }

    /** Местата на първите [count] брояча при [fontScale]. */
    private fun counters(count: Int, fontScale: Float): List<Rect> {
        scale = fontScale
        show { labels.take(count).forEachIndexed { i, label -> AnimatedCounter(values[i], label, animate = false) } }
        rule.waitForIdle()
        return labels.take(count).mapIndexed { i, label ->
            rule.onNodeWithContentDescription("${values[i]} $label").fetchSemanticsNode().boundsInRoot
        }
    }

    @Test fun regularTextStaysInColumns() {
        val at = counters(3, 1f)
        assertEquals(1, at.map { it.top }.toSet().size, "$at")
        assertTrue(at[0].right <= at[1].left && at[1].right <= at[2].left, "$at")
        // С равна ширина — като досега.
        assertEquals(1, at.map { it.width.toInt() }.toSet().size, "$at")
    }

    @Test fun largestTextIsStacked() {
        val at = counters(3, 2f)
        assertEquals(1, at.map { it.left }.toSet().size, "$at")
        assertTrue(at[0].bottom < at[1].top && at[1].bottom < at[2].top, "$at")
    }

    /** Без предстоящи събития броячите са два — и при по-едър текст остават един до друг, щом думите се събират. */
    @Test fun twoCountersStayInColumns() {
        val at = counters(2, 1.5f)
        assertEquals(at[0].top, at[1].top, "$at")
    }

    /** Самите надписи (в брояча текстът им е скрит за теста) — пренасят се само на интервал. */
    @Test fun wordsAreNeverBroken() {
        show { labels.forEach { Text(it, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center) } }
        for (s in listOf(1f, 1.15f, 1.3f, 1.5f, 1.8f, 2f)) {
            scale = s
            for (label in labels) rule.assertNoMidWordBreak(label)
        }
    }
}
