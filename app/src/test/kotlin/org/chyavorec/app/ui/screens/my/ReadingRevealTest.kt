package org.chyavorec.app.ui.screens.my

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.data.catalog.ReadingStats
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.YearMonth
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Вълна 35 „stats“: броенето и бродирането в „Моето четене“ — чистите изчисления, веднъж за
 * сесията, намаленото движение и че крайният кадър е същият като неподвижния изглед.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w1260dp-h1100dp-xhdpi")
class ReadingRevealTest {
    @get:Rule val compose = createComposeRule()

    @Before fun freshSession() = ReadingRevealSession.resetAll()

    // ───────────── чисти функции ─────────────

    @Test fun countGoesUpToTheTargetOnlyAtTheEnd() {
        assertEquals(0, ReadingReveal.countAt(30, 0f))
        assertEquals(30, ReadingReveal.countAt(30, 1f))
        assertEquals(30, ReadingReveal.countAt(30, 1.3f))
        assertEquals(0, ReadingReveal.countAt(30, -0.2f))
        // Преди края — никога крайното (то е само в неподвижния кадър) и никога повече от него.
        assertTrue((1..99).all { ReadingReveal.countAt(30, it / 100f) < 30 })
        val steps = (0..100).map { ReadingReveal.countAt(30, it / 100f) }
        assertTrue(steps.zipWithNext().all { (a, b) -> b >= a }, "само нагоре: $steps")
        assertEquals(15, ReadingReveal.countAt(30, 0.5f))
        // Нула и отрицателно — 0 през цялото време.
        assertTrue((0..10).all { ReadingReveal.countAt(0, it / 10f) == 0 })
        assertTrue((0..10).all { ReadingReveal.countAt(-4, it / 10f) == 0 })
    }

    @Test fun staggeredItemsStartInTurnAndAllFinishTogether() {
        val stagger = 0.2f
        // В началото — нищо; в края — всичко.
        for (i in 0..2) {
            assertEquals(0f, ReadingReveal.staggered(0f, i, 3, stagger))
            assertEquals(1f, ReadingReveal.staggered(1f, i, 3, stagger))
        }
        // Вторият тръгва след първия, третият — след втория.
        assertTrue(ReadingReveal.staggered(0.1f, 0, 3, stagger) > 0f)
        assertEquals(0f, ReadingReveal.staggered(0.1f, 1, 3, stagger))
        assertEquals(0f, ReadingReveal.staggered(0.3f, 2, 3, stagger))
        assertTrue(ReadingReveal.staggered(0.5f, 0, 3, stagger) > ReadingReveal.staggered(0.5f, 1, 3, stagger))
        // Първият свършва преди края, последният — точно в края.
        assertEquals(1f, ReadingReveal.staggered(0.6f, 0, 3, stagger))
        assertTrue(ReadingReveal.staggered(0.99f, 2, 3, stagger) < 1f)
        // Един елемент — без отместване; прекалено голямо отместване не излиза извън 0–1.
        assertEquals(0.5f, ReadingReveal.staggered(0.5f, 0, 1, stagger), 1e-6f)
        assertTrue((0..20).all { ReadingReveal.staggered(it / 20f, 1, 2, 3f) in 0f..1f })
    }

    @Test fun stitchingTimeGrowsWithStitchesWithinBounds() {
        assertEquals(AppMotion.StitchMs, ReadingReveal.stitchMs(0))
        assertEquals(AppMotion.StitchMs, ReadingReveal.stitchMs(3))
        assertEquals(31 * ReadingReveal.PER_STITCH_MS, ReadingReveal.stitchMs(31))
        assertEquals(2 * AppMotion.StitchMs, ReadingReveal.stitchMs(500))
        assertTrue(ReadingReveal.stitchMs(25) <= ReadingReveal.stitchMs(30))
        assertEquals(ReadingReveal.COUNT_MS, ReadingReveal.numbersMs(1))
        assertEquals(ReadingReveal.COUNT_MS + ReadingReveal.NUMBER_STAGGER_MS, ReadingReveal.numbersMs(2))
    }

    @Test fun revealIsClaimedOncePerSession() {
        val once = RevealOnce()
        assertFalse(once.played)
        assertTrue(once.claim())
        assertTrue(once.played)
        assertFalse(once.claim())
        once.reset()
        assertTrue(once.claim())
    }

    // ───────────── в картата ─────────────

    /** Бедни данни (като на снимката от 1.2.54) — пръстенът „По раздели“ го няма; богати — има. */
    @Test fun sectionsRingOnlyWithRichData() {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    Row {
                        Box(Modifier.width(411.dp).testTag("rich")) { ReadingStatsCard(stats(rich = true), onOpenHistory = {}) }
                        Box(Modifier.width(411.dp).testTag("poor")) { ReadingStatsCard(stats(rich = false), onOpenHistory = {}) }
                    }
                }
            }
        }
        compose.onAllNodesWithText("По раздели").assertCountEquals(1)
        // Трите числа са и в двата случая.
        compose.onAllNodesWithText("любим автор").assertCountEquals(2)
        compose.onAllNodesWithText("книги тази година").assertCountEquals(2)
    }

    /** Броящият се текст: за четеца — само крайният, и докато броенето е в началото. */
    @Test fun countingTextSpeaksOnlyTheFinalValue() {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                CountingText(27, { 0.3f }, MaterialTheme.typography.headlineMedium) { "$it книги" }
            }
        }
        compose.onNodeWithText("27 книги").assertExists()
        compose.onAllNodesWithText("книги", substring = true).assertCountEquals(1)
    }

    /**
     * Броенето и бродирането: в началото картата не е като неподвижната, а в края — пиксел по
     * пиксел същата (намаленото движение е неподвижният изглед). После, при нова поява в същата
     * сесия — веднага крайното, без нова анимация.
     */
    @Test fun finalFrameEqualsStaticLayoutAndPlaysOncePerSession() {
        compose.mainClock.autoAdvance = false
        var shown by mutableStateOf(true)
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                Row {
                    CompositionLocalProvider(LocalReducedMotion provides true) {
                        Box(Modifier.width(411.dp).testTag("static")) { ReadingStatsCard(stats(rich = true), onOpenHistory = {}) }
                    }
                    CompositionLocalProvider(LocalReducedMotion provides false) {
                        Box(Modifier.width(411.dp).testTag("animated")) {
                            if (shown) ReadingStatsCard(stats(rich = true), onOpenHistory = {})
                        }
                    }
                    // Контрола: същият неподвижен изглед на друго място — колко е шумът от изглаждането.
                    CompositionLocalProvider(LocalReducedMotion provides true) {
                        Box(Modifier.width(411.dp).testTag("control")) { ReadingStatsCard(stats(rich = true), onOpenHistory = {}) }
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(AppMotion.ShortMs.toLong())
        assertFalse(same(capture("static"), capture("animated")), "в началото — още се брои и бродира")
        assertTrue(ReadingRevealSession.bars.played && ReadingRevealSession.numbers.played)

        compose.mainClock.advanceTimeBy(5_000)
        assertTrue(ReadingRevealSession.ring.played, "поясът по раздели също се е появил")
        assertTrue(same(capture("static"), capture("animated")), "крайният кадър = неподвижният изглед: ${describeDiff(capture("static"), capture("animated"))}; контрола: ${describeDiff(capture("static"), capture("control"))}")

        // Излиза и се връща (напр. превъртане/връщане в „Моето“) — веднага крайното.
        shown = false
        compose.mainClock.advanceTimeBy(100)
        shown = true
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        assertTrue(same(capture("static"), capture("animated")), "втората поява — без анимация")
    }

    /** Намалено движение — крайното още в първия кадър, и появата не се „изразходва“. */
    @Test fun reducedMotionShowsTheFinalStateImmediately() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    Box(Modifier.width(411.dp)) { ReadingStatsCard(stats(rich = true), onOpenHistory = {}) }
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText("книги тази година").assertExists()
        assertFalse(ReadingRevealSession.bars.played)
        assertFalse(ReadingRevealSession.numbers.played)
    }

    private fun stats(rich: Boolean) = ReadingStats.Summary(
        months = listOf(1, 2, 0, 3, 4, 2, 1, 0, 2, 3, 5, 2).mapIndexed { i, n -> ReadingStats.MonthCount(YearMonth.of(2025, 11).plusMonths(i.toLong()), n) },
        sections = if (rich) {
            listOf(8 to 14, 9 to 5, 3 to 3, null to 2).map { (s, n) -> ReadingStats.SectionCount(s, n) }
        } else {
            listOf(8 to 2, null to 29).map { (s, n) -> ReadingStats.SectionCount(s, n) }
        },
        thisYear = 25, favouriteAuthor = "Вазов, Иван", favouriteAuthorCount = 5, longestStreak = 11, total = if (rich) 24 else 31,
    )

    private fun capture(tag: String): Bitmap = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()

    /** Най-голямата разлика по канал между два пиксела. */
    private fun delta(p: Int, q: Int): Int = maxOf(
        abs((p shr 16 and 0xFF) - (q shr 16 and 0xFF)),
        abs((p shr 8 and 0xFF) - (q shr 8 and 0xFF)),
        abs((p and 0xFF) - (q and 0xFF)),
    )

    /** За съобщението при разлика: колко пиксела (и над прага), в кой правоъгълник, най-голямата разлика. */
    private fun describeDiff(a: Bitmap, b: Bitmap): String {
        if (a.width != b.width || a.height != b.height) return "размер ${a.width}×${a.height} ≠ ${b.width}×${b.height}"
        var n = 0; var over = 0; var max = 0; var x0 = Int.MAX_VALUE; var y0 = Int.MAX_VALUE; var x1 = -1; var y1 = -1
        for (y in 0 until a.height) for (x in 0 until a.width) {
            val d = delta(a.getPixel(x, y), b.getPixel(x, y))
            if (d == 0) continue
            n++; max = maxOf(max, d)
            if (d > NOISE) { over++; x0 = minOf(x0, x); y0 = minOf(y0, y); x1 = maxOf(x1, x); y1 = maxOf(y1, y) }
        }
        return "$n px различни, $over над $NOISE в ($x0,$y0)–($x1,$y1), най-много $max, от ${a.width}×${a.height}"
    }

    /**
     * Еднакви ли са двете картинки — до шума от изглаждането (Robolectric рисува ръбовете на
     * бодовете и дъгите на различно място в прозореца с разлики от няколко стойности на канал).
     */
    private fun same(a: Bitmap, b: Bitmap): Boolean {
        if (a.width != b.width || a.height != b.height) return false
        var diff = 0
        for (y in 0 until a.height) for (x in 0 until a.width) if (delta(a.getPixel(x, y), b.getPixel(x, y)) > NOISE) diff++
        return diff <= a.width * a.height / 2000
    }

    private companion object {
        /** Разлика по канал, под която пикселите са „еднакви“ (изглаждане). */
        const val NOISE = 24
    }
}
