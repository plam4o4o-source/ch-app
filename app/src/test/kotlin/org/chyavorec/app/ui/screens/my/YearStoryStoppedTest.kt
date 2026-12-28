package org.chyavorec.app.ui.screens.my

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.share.ShareFixtures
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** „Моята читателска година“, докато анимациите се изключват и включват от настройките на телефона. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class YearStoryStoppedTest {
    /** Множителят на Compose за времетраенето — системният, който изключването на анимациите прави 0. */
    private class Scale : MotionDurationScale {
        @Volatile override var scaleFactor = 1f
    }

    private val scale = Scale()
    @get:Rule val compose = createComposeRule(ComposeUiTestConfig(effectContext = scale))
    private val year = ShareFixtures.year
    private val total = yearSlides(year).size
    private var reduced by mutableStateOf(false)
    private var finales = 0

    private fun show(initial: Int) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalReducedMotion provides reduced) {
                    YearStory(year, onClose = {}, siteUrl = "https://chyavorec.org", initialSlide = initial, onFinale = { finales++ })
                }
            }
        }
    }

    /** Приложението научава за настройката — веднага, преди часовникът на теста да продължи. */
    private fun reduced(on: Boolean) {
        compose.runOnUiThread { reduced = on }
        compose.waitForIdle()
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
    }

    private fun onSlide(n: Int) =
        compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Слайд $n от $total")).fetchSemanticsNodes().isNotEmpty()

    @Test fun switchingAnimationsOffDoesNotRunToTheEnd() {
        show(initial = total - 2)
        compose.mainClock.advanceTimeBy(2_000)
        scale.scaleFactor = 0f
        compose.mainClock.advanceTimeBy(1_000)
        assertTrue(onSlide(total - 1), "изключените анимации не са минало време")
        // Флагът на приложението идва малко след множителя.
        reduced(true)
        compose.mainClock.advanceTimeBy(1_000)
        assertTrue(onSlide(total - 1))
        assertEquals(0, finales, "конфетито веднъж за годината още го чака")
        // Върнати — слайдът тръгва отначало и историята продължава.
        scale.scaleFactor = 1f
        reduced(false)
        compose.mainClock.advanceTimeBy(4_000)
        assertTrue(onSlide(total - 1))
        compose.mainClock.advanceTimeBy(2_500)
        assertTrue(onSlide(total))
        assertEquals(1, finales)
    }

    /** Отворена с вече изключени анимации, преди флагът да е стигнал до нея. */
    @Test fun startingWithAnimationsOffStaysOnTheSlide() {
        scale.scaleFactor = 0f
        show(initial = 0)
        compose.mainClock.advanceTimeBy(3_000)
        assertTrue(onSlide(1))
    }

    /** Голямата карта в „Моето“ е бутон за екранния четец. */
    @Test fun theLargeCardIsAButton() {
        compose.setContent { ChitalishteTheme(mode = ThemeMode.LIGHT) { YearStoryCard(year, prominent = true, onOpen = {}) } }
        val card = compose.onNode(hasText(year.year.toString()) and hasClickAction()).fetchSemanticsNode()
        assertEquals(Role.Button, card.config.getOrNull(SemanticsProperties.Role))
    }
}
