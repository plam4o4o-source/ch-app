package org.chyavorec.domain.motion

import org.chyavorec.domain.motion.BodMotions.Kind
import java.io.File
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Кадрите на малките движения „Бод“: началото и краят са точните икони, пътят е без скокове. */
class BodMotionsTest {
    private class Line(val points: List<Float>, val closed: Boolean, val clipped: Boolean)

    private class Frame : BodSink {
        val lines = mutableListOf<Line>()
        val diamonds = mutableListOf<Float>()
        var clipped = false

        override fun line(points: FloatArray, count: Int, closed: Boolean) {
            lines += Line(points.take(count), closed, clipped)
        }

        override fun diamond(x: Float, y: Float, r: Float) {
            diamonds += r
        }

        override fun clip(left: Float, top: Float, right: Float, bottom: Float) {
            clipped = true
        }

        override fun unclip() {
            clipped = false
        }
    }

    private val motions = BodMotions()
    private fun frame(kind: Kind, k: Float) = Frame().also { motions.frame(kind, k, it) }
    private fun same(expected: FloatArray, actual: Line) =
        expected.forEachIndexed { i, v -> assertEquals(v, actual.points[i], 0.001f, "точка $i") }

    @Test fun timesAreThoseOfTheSample() = assertContentEquals(intArrayOf(300, 350, 350), Kind.entries.map { it.millis }.toIntArray())

    @Test fun searchStartsAsTheLensAndEndsAsTheBackArrow() {
        val start = frame(Kind.SEARCH_BACK, 0f)
        same(BodMotions.Lens, start.lines[0])
        same(BodMotions.LensHandle, start.lines[1])
        assertEquals(listOf(2.3f), start.diamonds)
        val end = frame(Kind.SEARCH_BACK, 1f)
        same(BodMotions.ArrowHead, end.lines[0])
        same(BodMotions.ArrowShaft, end.lines[1])
        assertTrue(end.diamonds.isEmpty())
        // Ромбът се е прибрал още по средата.
        assertTrue(frame(Kind.SEARCH_BACK, 0.5f).diamonds.isEmpty())
    }

    @Test fun downloadEndsAsACheckMarkOverTheSameTray() {
        val start = frame(Kind.DOWNLOAD_DONE, 0f)
        val end = frame(Kind.DOWNLOAD_DONE, 1f)
        same(BodMotions.Tray, start.lines[0])
        same(BodMotions.Tray, end.lines[0])
        same(BodMotions.DownShaft, start.lines[1])
        same(BodMotions.DownHead, start.lines[2])
        same(BodMotions.CheckLong, end.lines[1])
        same(BodMotions.CheckShort, end.lines[2])
    }

    @Test fun renewReturnsToTheSameCalendar() {
        val start = frame(Kind.RENEW, 0f)
        val end = frame(Kind.RENEW, 1f)
        assertEquals(start.lines.size, end.lines.size)
        start.lines.zip(end.lines).forEach { (a, b) -> same(a.points.toFloatArray(), b) }
        // Само стрелката се изрязва до листа; на смяната тя е извън него — скокът не се вижда.
        assertEquals(listOf(false, false, false, true, true), start.lines.map { it.clipped })
        assertTrue(frame(Kind.RENEW, 0.4999f).lines[3].points[0] - 0.85f > 18f)
        assertTrue(frame(Kind.RENEW, 0.5f).lines[4].points[2] + 1.21f < 5.3f)
    }

    /** Между два съседни кадъра (1/60 s) нищо не прескача — освен скритата смяна на стрелката в календара. */
    @Test fun nothingJumpsBetweenFrames() {
        for (kind in listOf(Kind.SEARCH_BACK, Kind.DOWNLOAD_DONE)) {
            val steps = kind.millis * 60 / 1000
            var before = frame(kind, 0f)
            for (i in 1..steps) {
                val now = frame(kind, i / steps.toFloat())
                before.lines.zip(now.lines).forEach { (a, b) ->
                    a.points.zip(b.points).forEach { (x, y) -> assertTrue(abs(x - y) < 3.5f, "$kind, кадър $i: $x → $y") }
                }
                before = now
            }
        }
    }

    @Test fun progressOutsideTheRangeIsClamped() {
        for (kind in Kind.entries) {
            same(frame(kind, 0f).lines[1].points.toFloatArray(), frame(kind, -1f).lines[1])
            same(frame(kind, 1f).lines[1].points.toFloatArray(), frame(kind, 2f).lines[1])
        }
    }

    /** SVG лента с кадрите за преглед с очи: BOD_FRAMES=<файл>. */
    @Test fun writesTheFramesForReview() {
        val out = System.getenv("BOD_FRAMES") ?: return
        val svg = StringBuilder("<svg xmlns='http://www.w3.org/2000/svg' width='1100' height='420' viewBox='0 0 264 100'><rect width='264' height='100' fill='#fff'/>")
        Kind.entries.forEachIndexed { row, kind ->
            for (i in 0..8) {
                svg.append("<g transform='translate(${i * 29 + 2},${row * 32 + 4})'><clipPath id='c'><rect x='4.4' y='6.4' width='15.2' height='13.2'/></clipPath>")
                val f = frame(kind, i / 8f)
                f.lines.forEach { l ->
                    svg.append("<g ${if (l.clipped) "clip-path='url(#c)'" else ""}><path fill='none' stroke='#000' stroke-width='1.7' stroke-linecap='square' stroke-miterlimit='4' d='M${l.points.joinToString(" ")}${if (l.closed) "Z" else ""}'/></g>")
                }
                f.diamonds.forEach { r -> svg.append("<path d='M10 ${10 - r}L${10 + r} 10L10 ${10 + r}L${10 - r} 10Z'/>") }
                svg.append("</g>")
            }
        }
        File(out).writeText("$svg</svg>")
    }
}
