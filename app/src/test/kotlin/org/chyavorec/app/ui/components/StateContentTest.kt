package org.chyavorec.app.ui.components

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.AppError
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.robolectric.annotation.GraphicsMode

/**
 * Грешката и празното състояние в ниско място (легнал телефон, разделен екран, едър текст): до „Опитай отново“
 * се стига с превъртане, а не остава под ръба. Където има място — съобщението е по средата, както досега.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w800dp-h900dp-mdpi")
class StateContentTest {
    @get:Rule val compose = createComposeRule()
    private var retries = 0

    private fun show(size: DpSize, fontScale: Float = 1f, state: ScreenState<String>, wrap: @Composable (@Composable () -> Unit) -> Unit = { it() }) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale), LocalReducedMotion provides true) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    Box(Modifier.requiredSize(size).testTag("място")) {
                        wrap {
                            StateContent(
                                state = state, onRetry = { retries++ }, isEmpty = { it.isEmpty() }, skeleton = {},
                                empty = { EmptyView("Няма новини", "Когато читалището публикува нещо, ще го видиш тук.") },
                            ) { Text(it) }
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private val failed = ScreenState<String>(loading = false, error = AppError.Network)
    private val nothing = ScreenState(data = "", loading = false)

    private fun retryIsReachable(size: DpSize, fontScale: Float) {
        show(size, fontScale, failed)
        val area = compose.onNodeWithTag("място").fetchSemanticsNode().boundsInRoot
        val button = compose.onNode(hasText("Опитай отново") and hasClickAction())
        button.performScrollTo().assertIsDisplayed()
        val b = button.fetchSemanticsNode()
        // Целият бутон е вътре в мястото — не само ръбчето му.
        assertTrue(b.boundsInRoot.height >= b.size.height - 1 && b.boundsInRoot.bottom <= area.bottom + 1, "${b.boundsInRoot} в $area")
        button.performClick()
        compose.waitForIdle()
        assertEquals(1, retries)
    }

    @Test fun retryIsReachableOnALowScreen() = retryIsReachable(DpSize(360.dp, 200.dp), 1f)

    @Test fun retryIsReachableWithTheLargestText() = retryIsReachable(DpSize(360.dp, 310.dp), 2f)

    @Test fun theEndOfAnEmptyMessageIsReachable() {
        show(DpSize(360.dp, 200.dp), 2f, nothing)
        compose.onNodeWithText("Когато читалището публикува нещо, ще го видиш тук.").performScrollTo().assertIsDisplayed()
    }

    /** Където има място, съобщението стои по средата (грешката) — превъртането не го лепва горе. */
    @Test fun errorStaysCentredWhereThereIsRoom() {
        show(DpSize(400.dp, 800.dp), 1f, failed)
        val area = compose.onNodeWithTag("място").fetchSemanticsNode().boundsInRoot
        val title = compose.onNodeWithText("Няма връзка").fetchSemanticsNode().boundsInRoot
        val button = compose.onNode(hasText("Опитай отново") and hasClickAction()).fetchSemanticsNode().boundsInRoot
        assertTrue(title.top > area.height * 0.3f && button.bottom < area.height * 0.8f, "заглавие $title, бутон $button в $area")
    }

    /** „Членство“: състоянието е в колона, която вече се превърта — без второ превъртане и без срив. */
    @Test fun insideAScrollingColumnThereIsNoSecondScroll() {
        show(DpSize(360.dp, 300.dp), 2f, failed) { content -> Column(Modifier.verticalScroll(rememberScrollState())) { content() } }
        compose.onNode(hasText("Опитай отново") and hasClickAction()).performScrollTo().assertIsDisplayed().performClick()
        compose.waitForIdle()
        assertEquals(1, retries)
    }
}
