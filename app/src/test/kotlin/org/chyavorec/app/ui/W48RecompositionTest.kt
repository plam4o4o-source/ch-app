package org.chyavorec.app.ui

import androidx.compose.runtime.Composer
import androidx.compose.runtime.CompositionTracer
import androidx.compose.runtime.InternalComposeTracingApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.AppSettings
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Превъртането и плъзгането само местят вече готовото: сглобяват се новите редове, но никоя наша функция — на всеки
 * кадър. Без докосване не се сглобява нищо — иначе екранът харчи батерия, докато го четат. Брои се през белезите, които
 * компилаторът на Compose оставя за системните измервания.
 */
@OptIn(InternalComposeTracingApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W48RecompositionTest : W42NavTestBase() {
    /** Функция → на колко от кадрите е сглобена поне веднъж. */
    private val frames = HashMap<String, Int>()
    private val inFrame = HashSet<String>()

    @After fun stopTracing() = Composer.setTracer(null)

    /** [FRAMES] кадъра; [input] е докосването в началото на всеки. */
    private fun watch(input: () -> Unit = {}): Map<String, Int> {
        frames.clear()
        Composer.setTracer(object : CompositionTracer {
            override fun traceEventStart(key: Int, dirty1: Int, dirty2: Int, info: String) { inFrame += info }
            override fun traceEventEnd() = Unit
            override fun isTraceInProgress() = true
        })
        repeat(FRAMES) {
            inFrame.clear()
            input()
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
            inFrame.forEach { frames.merge(it, 1, Int::plus) }
        }
        Composer.setTracer(null)
        return frames.toMap()
    }

    /** Без докосване и при плъзгане с [step] px на кадър. Връща сглобеното при плъзгането. */
    private fun check(screen: String, step: Offset): Map<String, Int> {
        settle()
        settle()
        compose.mainClock.autoAdvance = false
        watch() // довършва подготвеното предварително — редовете под екрана
        assertEquals(emptyMap(), watch(), "$screen: сглобява се и без докосване")
        val root = compose.onAllNodes(isRoot()).onFirst()
        root.performTouchInput { down(Offset(width * (if (step.x < 0) 0.9f else 0.5f), height * 0.7f)) }
        repeat(4) { root.performTouchInput { moveBy(step * 2f) } }
        val moved = watch { root.performTouchInput { moveBy(step) } }
        root.performTouchInput { up() }
        compose.mainClock.autoAdvance = true
        settle()
        val always = moved.filter { (name, n) -> "org.chyavorec" in name && n >= FRAMES / 2 }
        assertTrue(always.isEmpty(), "$screen: сглобява се наново при почти всеки кадър: $always")
        return moved
    }

    /** Долната лента се скрива при превъртане надолу и се връща при обратното. */
    private fun backToTop() = repeat(3) {
        compose.onAllNodes(isRoot()).onFirst().performTouchInput {
            down(Offset(width * 0.5f, height * 0.35f))
            repeat(12) { moveBy(Offset(0f, 60f)) }
            up()
        }
        settle()
    }

    @Test fun scrollingBuildsOnlyTheNewRows() {
        launch()
        check("Начало", SCROLL)
        backToTop()
        openCatalog()
        // Доказва и че броенето работи: идват нови редове.
        assertTrue(check("Каталог", SCROLL).any { (name, n) -> "org.chyavorec" in name && n in 1..FRAMES / 4 }, "каталогът не се е превъртял")
        backToTop()
        click(tabMatcher("Новини"))
        waitFor("45-ти общински")
        check("Новини", SCROLL)
    }

    @Test fun swipingTheWelcomeMovesReadyPages() {
        launch(settings = AppSettings(onboardingDone = false, introShown = true))
        waitFor("Напред")
        check("Въведение", Offset(-16f, 0f))
    }

    private companion object {
        const val FRAMES = 40
        val SCROLL = Offset(0f, -18f)
    }
}
