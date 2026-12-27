package org.chyavorec.core.book

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** „Жива книга“: времената на вариантите, профилът на листата, прелистването и границите на рисунката. */
class LivingBookTest {
    private val colors = LivingBookPalette(
        cover = 0x7A212E, spine = 0x54141E, gild = 0xD9B45E, endpaper = 0xEFE2C6, page = 0xFFFCF4, ink = 0xB9A98C,
        edge = 0xCDBB97, ribbon = 0xA3283A, ok = 0x1F6A44, stitch = 0xD9B45F, spark = 0xD9B45D, shadow = 0x3C1E14,
    )

    /** Записва какво е нарисувано: граници, цветове на чертите и на запълванията, брой рисувания. */
    private class Recorder : LivingBookSink {
        var minX = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var draws = 0
        var glows = 0
        var pending = 0
        val strokes = mutableMapOf<Int, Float>()
        val fills = mutableSetOf<Int>()

        private fun see(points: FloatArray, count: Int) {
            pending++
            for (i in 0 until count) {
                val x = points[2 * i]
                val y = points[2 * i + 1]
                check(x.isFinite() && y.isFinite()) { "($x, $y)" }
                minX = minOf(minX, x); maxX = maxOf(maxX, x)
                minY = minOf(minY, y); maxY = maxOf(maxY, y)
            }
        }

        private fun draw() {
            check(pending > 0) { "боядисва се празно" }
            pending = 0
            draws++
        }

        override fun polygon(points: FloatArray, count: Int) = see(points, count)
        override fun polyline(points: FloatArray, count: Int) = see(points, count)
        override fun fill(rgb: Int, alpha: Float) { draw(); fills += rgb }
        override fun stroke(rgb: Int, alpha: Float, width: Float, round: Boolean) { draw(); strokes[rgb] = width }
        override fun shade(shade: LivingBookShade, ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float, alpha: Float, veil: Float) {
            check(listOf(ax, ay, bx, by, cx, cy).all { it.isFinite() })
            draw()
        }

        override fun glow(cx: Float, cy: Float, rx: Float, ry: Float, alpha: Float) { glows++ }
    }

    private fun render(frame: LivingBookFrame, w: Float, h: Float, density: Float = 1f): Recorder =
        Recorder().also { LivingBookScene(it).draw(frame, w, h, density, colors); assertEquals(0, it.pending, "небоядисана фигура") }

    @Test fun approvedDurations() {
        assertEquals(
            mapOf("FULL" to 1400, "MINI" to 450, "LOADING" to 1800, "SUCCESS" to 900),
            LivingBookVariant.entries.associate { it.name to it.durationMs },
        )
        assertEquals(listOf(LivingBookVariant.LOADING), LivingBookVariant.entries.filter { it.loops }, "върти се само зареждането")
    }

    @Test fun fullOpensThenTurnsTwoLeavesThenStitches() {
        val f = LivingBookFrame()
        f.at(LivingBookVariant.FULL, 0f)
        assertEquals(0f, f.alpha)
        assertEquals(0f, f.open)
        f.at(LivingBookVariant.FULL, 430f)
        assertEquals(0.5f, f.open, 0.001f)
        assertEquals(0f, f.flip0)
        f.at(LivingBookVariant.FULL, 800f)
        assertEquals(1f, f.open)
        assertEquals(0.5f, f.flip0, 0.001f)
        assertTrue(f.flip1 < f.flip0, "вторият лист е след първия")
        assertEquals(0f, f.accent)
        f.at(LivingBookVariant.FULL, 1400f)
        assertEquals(listOf(1f, 1f, 1f, 1f), listOf(f.open, f.flip0, f.flip1, f.accent))
        assertEquals(1f, f.scale, 0.0001f)
        // След края стои същият кадър.
        f.at(LivingBookVariant.FULL, 9000f)
        assertEquals(1f, f.accent)
    }

    @Test fun successEndsWithTheTickAndMiniWithout() {
        val f = LivingBookFrame()
        assertEquals(0f, f.at(LivingBookVariant.SUCCESS, 500f).check)
        assertEquals(1f, f.at(LivingBookVariant.SUCCESS, 900f).check)
        assertEquals(0f, f.at(LivingBookVariant.MINI, 450f).check)
        assertEquals(1f, f.open)
        assertEquals(1f, f.flip0)
    }

    @Test fun loadingCycleHasNoJump() {
        val f = LivingBookFrame()
        fun look(ms: Float): Triple<Float, Float, Float> { f.at(LivingBookVariant.LOADING, ms); return Triple(f.open, f.flip0, f.flip1) }
        assertEquals(look(0f), look(1800f))
        assertEquals(look(1799f), look(0f), "краят и началото са една и съща отворена книга")
        assertEquals(look(300f), look(300f + 5 * 1800f))
        // Все нещо се движи: между двата листа няма пауза по-дълга от покоя в края на цикъла.
        for (ms in 50..1200 step 10) assertTrue(look(ms.toFloat()).let { it.second > 0f || it.third > 0f }, "$ms ms")
    }

    @Test fun restIsTheOpenBook() {
        val f = LivingBookFrame()
        for (v in LivingBookVariant.entries) {
            f.rest(v)
            assertEquals(1f, f.open, "$v")
            assertEquals(1f, f.alpha, "$v")
            for (i in 0 until f.flipCount) assertEquals(1f, f.flip(i), "$v: лист във въздуха")
        }
        assertEquals(1f, f.rest(LivingBookVariant.SUCCESS).check)
        assertEquals(1f, f.rest(LivingBookVariant.LOADING).accent)
    }

    @Test fun pagesSinkIntoTheFoldOnlyWhenOpen() {
        val t = LivingBookScene.THICK
        for (s in listOf(0f, 0.1f, 0.5f, 1f)) assertEquals(t, LivingBookScene.top(s, 0f, t), 0.0001f, "затворена — плоска")
        assertEquals(0f, LivingBookScene.top(0f, 1f, t), 0.0001f)
        val profile = (0..100).map { LivingBookScene.top(it / 100f, 1f, t) }
        assertTrue(profile.max() in t..1.12f * t, "издува се леко: ${profile.max()}")
        assertEquals(t, profile.last(), 0.001f)
        // Нагоре до билото, после плавно надолу — без вълни.
        val peak = profile.indexOf(profile.max())
        assertTrue(profile.take(peak + 1).zipWithNext().all { (a, b) -> b >= a })
        assertTrue(profile.drop(peak).zipWithNext().all { (a, b) -> b <= a })
        assertEquals(LivingBookScene.top(0.3f, 1f, t), LivingBookScene.top(-0.3f, 1f, t), "двете страни са еднакви")
    }

    @Test fun leafGoesFromRightToLeftWithoutStretching() {
        val scene = LivingBookScene(Recorder())
        val n = LivingBookScene.SEGMENTS
        fun ends(t: Float): Pair<Float, Float> { scene.curl(t); return scene.leafX(n) to scene.leafZ(n) }
        assertEquals(1f, ends(0f).first, 0.001f)
        assertEquals(0f, ends(0f).second, 0.001f)
        assertEquals(-1f, ends(1f).first, 0.001f)
        assertEquals(0f, ends(1f).second, 0.001f)
        var last = 2f
        for (i in 0..20) {
            val (x, z) = ends(i / 20f)
            assertTrue(x <= last + 0.001f, "краят не се връща: ${i / 20f}")
            assertTrue(z >= -0.0001f, "не минава под масата")
            last = x
            for (k in 0 until n) {
                assertEquals(1f / n, hypot(scene.leafX(k + 1) - scene.leafX(k), scene.leafZ(k + 1) - scene.leafZ(k)), 0.001f, "листът не се разтяга")
            }
        }
        // Коренът води, краят изостава — листът се огъва, не е дъска.
        scene.curl(0.5f)
        assertTrue(scene.leafX(n / 4) < scene.leafX(n), "${scene.leafX(n / 4)} … ${scene.leafX(n)}")
    }

    @Test fun everyFrameStaysInsideItsBox() {
        val f = LivingBookFrame()
        val h = 240f / LivingBookScene.ASPECT
        for (v in LivingBookVariant.entries) for (ms in 0..v.durationMs step 10) {
            f.at(v, ms.toFloat())
            if (f.alpha <= 0f) continue
            val r = render(f, 240f, h)
            assertTrue(r.minX >= -1f && r.maxX <= 241f && r.minY >= -1f && r.maxY <= h + 1f, "$v $ms: ${r.minX}..${r.maxX}, ${r.minY}..${r.maxY}")
            assertTrue(r.draws <= 60, "$v $ms: ${r.draws} рисувания на кадър")
        }
        // Значката в снекбара (36 dp, плътност 3): изправената корица може да се подаде с до 2 dp — лентата има повече поле.
        for (ms in 0..900 step 10) {
            val r = render(f.at(LivingBookVariant.SUCCESS, ms.toFloat()), 108f, 108f, 3f)
            assertTrue(r.minX >= -1f && r.maxX <= 109f && r.minY >= -6f && r.maxY <= 109f, "значка $ms: ${r.minX}..${r.maxX}, ${r.minY}..${r.maxY}")
        }
    }

    @Test fun smallBookIsABadgeWithoutTextButWithAThickTick() {
        val f = LivingBookFrame().at(LivingBookVariant.SUCCESS, 900f)
        val big = render(f, 240f, 185f)
        val small = render(f, 36f, 36f)
        assertTrue(colors.ink in big.strokes)
        assertFalse(colors.ink in small.strokes, "редовете биха се слели")
        assertEquals(0, small.glows)
        assertTrue(small.strokes.getValue(colors.ok) >= 2.5f, "отметката: ${small.strokes[colors.ok]} dp")
        assertTrue(small.strokes.getValue(colors.cover) >= 1f, "контурът: ${small.strokes[colors.cover]} dp")
        // Същият размер в dp на по-гъст екран — същата рисунка.
        val dense = render(f, 108f, 108f, 3f)
        assertEquals(small.strokes.getValue(colors.ok) * 3, dense.strokes.getValue(colors.ok), 0.01f)
        assertEquals(small.draws, dense.draws)
    }

    @Test fun goldAppearsOnlyAtTheEnd() {
        val f = LivingBookFrame()
        assertFalse(colors.spark in render(f.at(LivingBookVariant.FULL, 900f), 240f, 185f).fills)
        val end = render(f.at(LivingBookVariant.FULL, 1400f), 240f, 185f)
        assertTrue(colors.spark in end.fills && colors.stitch in end.fills && colors.ribbon in end.fills)
    }

    @Test fun nothingIsDrawnBeforeItAppearsOrWithoutSize() {
        assertEquals(0, render(LivingBookFrame().at(LivingBookVariant.FULL, 0f), 240f, 185f).draws)
        assertEquals(0, render(LivingBookFrame().at(LivingBookVariant.MINI, 0f), 0f, 0f).draws)
    }

    @Test fun tones() {
        assertEquals(0x400000, LivingBookScene.tone(0x800000, 0.5f))
        assertEquals(0xFFFFFF, LivingBookScene.tone(0xF0F0F0, 1.3f))
        assertEquals(0f, LivingBookScene.coverVeil(LivingBookShades.COVER_LIGHT), 0.0001f)
        assertTrue(abs(LivingBookScene.coverVeil(0.54f) - 0.5f) < 0.001f)
        for ((stops, values) in listOf(
            LivingBookShades.coverStops to LivingBookShades.coverLight, LivingBookShades.pageStops to LivingBookShades.pageLight,
            LivingBookShades.creaseStops to LivingBookShades.creaseAlpha, LivingBookShades.glowStops to LivingBookShades.glowAlpha,
        )) {
            assertEquals(stops.size, values.size)
            assertEquals(0f, stops.first())
            assertEquals(1f, stops.last())
            assertTrue(stops.toList().zipWithNext().all { (a, b) -> b >= a })
        }
    }
}
