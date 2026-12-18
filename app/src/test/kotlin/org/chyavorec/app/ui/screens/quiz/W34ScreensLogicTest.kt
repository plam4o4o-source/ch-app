package org.chyavorec.app.ui.screens.quiz

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.screens.timeline.QuillTiming
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Вълна 34 „screens“: къде спира венецът на резултата (листа по верните, злато при пълен резултат),
 * че кадрите в приложението са същите като в генерирания JSON (маркерите), и темпото на перото.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class W34ScreensLogicTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()

    @Test fun wreathGrowsALeafPairPerRightAnswerAndGildsAFullScore() {
        assertEquals(QuizWreathFrames.BRANCH, QuizWreathFrames.endFrame(0, 5), "0 от 5 — само клонките")
        assertEquals(QuizWreathFrames.BRANCH + 3 * QuizWreathFrames.PAIR, QuizWreathFrames.endFrame(3, 5))
        assertEquals(QuizWreathFrames.FULL - QuizWreathFrames.PAIR, QuizWreathFrames.endFrame(4, 5), "4 от 5 — четири двойки, без злато")
        assertFalse(QuizWreathFrames.gold(4, 5))
        assertTrue(QuizWreathFrames.gold(5, 5))
        assertEquals(QuizWreathFrames.END, QuizWreathFrames.endFrame(5, 5), "пълен резултат — до края (златото)")
        assertEquals(1f, QuizWreathFrames.endProgress(5, 5))
        // Друг брой въпроси — пропорционално; без въпроси — клонките.
        assertEquals(QuizWreathFrames.PAIRS, QuizWreathFrames.pairs(10, 10))
        assertEquals(3, QuizWreathFrames.pairs(6, 10))
        assertEquals(QuizWreathFrames.BRANCH, QuizWreathFrames.endFrame(0, 0))
        // Повече листа за повече верни — никога по-малко.
        for (s in 0 until 5) assertTrue(QuizWreathFrames.endFrame(s + 1, 5) > QuizWreathFrames.endFrame(s, 5), "$s → ${s + 1}")
    }

    @Test fun wreathFramesMatchTheJsonMarkers() {
        val c = assertNotNull(LottieSpec.QUIZ_WREATH.loadSync(context))
        // Lottie смята последния кадър с 0,01 по-рано — затова с допуск.
        assertEquals(QuizWreathFrames.END.toFloat(), c.durationFrames, 0.05f)
        assertEquals(QuizWreathFrames.BRANCH.toFloat(), assertNotNull(c.getMarker("branch")).startFrame, 0.05f)
        assertEquals(QuizWreathFrames.FULL.toFloat(), assertNotNull(c.getMarker("full")).startFrame, 0.05f)
    }

    @Test fun quillWritesBetweenItsFramesAndMatchesTheJson() {
        val c = assertNotNull(LottieSpec.TIMELINE_QUILL.loadSync(context))
        assertEquals(QuillTiming.FRAMES.toFloat(), c.durationFrames, 0.05f)
        assertEquals(0f, QuillTiming.written(0f))
        assertEquals(0f, QuillTiming.written(QuillTiming.WRITE_FROM / QuillTiming.FRAMES.toFloat()), 0.001f)
        assertEquals(1f, QuillTiming.written(QuillTiming.WRITE_TO / QuillTiming.FRAMES.toFloat()), 0.001f)
        assertEquals(1f, QuillTiming.written(1f))
        var last = 0f
        for (i in 0..100) {
            val w = QuillTiming.written(i / 100f)
            assertTrue(w >= last, "написаното не намалява")
            last = w
        }
    }

    @Test fun answerAnimationsAreQuick() {
        // Не бавят викторината: кавалът и стомната — до 1,2 s.
        for (spec in listOf(LottieSpec.QUIZ_KAVAL, LottieSpec.QUIZ_JUG)) {
            val c = assertNotNull(spec.loadSync(context))
            assertTrue(c.duration <= 1200f, "$spec: ${c.duration} ms")
        }
    }
}
