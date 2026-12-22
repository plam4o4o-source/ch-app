package org.chyavorec.app.ui.screens.member

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import org.chyavorec.app.ui.components.ShaderPool
import org.chyavorec.app.ui.components.ShaderTags
import org.chyavorec.app.ui.theme.ColorMath
import org.chyavorec.app.ui.theme.MemberCardColors
import org.junit.Test
import java.time.LocalDate
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Вълна 38 „card“ — логиката без екран: подредбата на розетките за годините членство (винаги вътре в
 * полето и без застъпване), бродирането им, кои печати се удрят и отблясъкът (униформи и контраст).
 */
class MemberW38LogicTest {
    // Поле като на телефон 411 dp (xhdpi): 343 × 35 dp; и почти без място (360 dp, шрифт 2.0): 292 × 12 dp.
    private val phone = Field(686f, 70f, 54f)
    private val tight = Field(584f, 24f, 54f)
    private val tablet = Field(888f, 190f, 80f)

    private class Field(val w: Float, val h: Float, val maxCell: Float) {
        fun place(years: Int) = YearRosettes.place(years, w, h, maxCell, minCell = 18f)
    }

    @Test fun oneRosettePerYear() {
        val today = LocalDate.of(2026, 12, 18)
        val years = memberSince("2019-02-01", today)!!.years
        assertEquals(7, phone.place(years).size)
        for (n in listOf(1, 2, 7, 10, 12, 25, 49, 50, 60)) assertEquals(n, phone.place(n).size, "$n години")
        assertEquals(emptyList(), phone.place(0))
        assertEquals(emptyList(), YearRosettes.place(5, 0f, 70f, 54f, 18f))
        assertEquals(emptyList(), YearRosettes.place(5, 686f, 0f, 54f, 18f))
    }

    @Test fun everyTenthIsLarger() {
        val r = phone.place(25)
        assertEquals(listOf(9, 19), r.indices.filter { r[it].decade })
        val year = r.first().size
        assertTrue(r.filter { it.decade }.all { it.size > year })
        assertTrue(phone.place(9).none { it.decade })
    }

    /** Много години без свободно място: десетилетията се събират, розетките остават различими. */
    @Test fun tightSpaceGathersTheDecades() {
        val r = tight.place(57)
        assertEquals(5, r.count { it.decade })
        assertEquals(7, r.count { !it.decade })
        assertTrue(r.first().decade)
        assertTrue(r.minOf { it.size } >= 18f * YearRosettes.YEAR_SHARE - 0.01f)
        // 25 години се събират и поотделно.
        assertEquals(25, tight.place(25).size)
    }

    @Test fun alwaysInsideTheFieldAndNeverOverlapping() {
        for ((name, f) in listOf("телефон" to phone, "тясно" to tight, "таблет" to tablet)) {
            for (n in 1..126) {
                val r = f.place(n)
                assertTrue(r.isNotEmpty(), "$name $n")
                for (a in r) {
                    val half = a.size / 2f
                    assertTrue(a.cx - half >= -EPS && a.cx + half <= f.w + EPS, "$name $n: $a излиза встрани")
                    assertTrue(a.cy - half >= -EPS && a.cy + half <= f.h + EPS, "$name $n: $a излиза отгоре/отдолу")
                }
                for (i in r.indices) for (j in i + 1 until r.size) {
                    val touch = (r[i].size + r[j].size) / 2f - EPS
                    assertTrue(abs(r[i].cx - r[j].cx) >= touch || abs(r[i].cy - r[j].cy) >= touch, "$name $n: $i и $j се застъпват")
                }
            }
        }
    }

    @Test fun sewingStartsAndEndsWithEverythingInPlace() {
        for (i in 0 until 7) {
            assertEquals(1f, YearRosettes.sewn(i, 0, 7, 0f))
            assertEquals(1f, YearRosettes.sewn(i, 0, 7, 1f))
        }
        // По средата: първите са готови, последните чакат иглата.
        assertEquals(1f, YearRosettes.sewn(0, 0, 7, 0.5f))
        assertEquals(0f, YearRosettes.sewn(6, 0, 7, 0.5f))
        // Само новата година: старите шест не мърдат.
        for (p in listOf(0.1f, 0.3f, 0.6f, 0.9f)) for (i in 0 until 6) assertEquals(1f, YearRosettes.sewn(i, 6, 7, p))
        assertTrue(YearRosettes.sewn(6, 6, 7, 0.5f) in 0.1f..0.9f)
    }

    @Test fun onlyTheNewYearsAreSewn() {
        assertEquals(0, YearRosettes.firstNew(sewnYears = 0, years = 7, drawn = 7))
        assertEquals(6, YearRosettes.firstNew(sewnYears = 6, years = 7, drawn = 7))
        // Събрани десетилетия (57 години → 12 розетки): първия път всички, после последната.
        assertEquals(0, YearRosettes.firstNew(sewnYears = 0, years = 57, drawn = 12))
        assertEquals(11, YearRosettes.firstNew(sewnYears = 56, years = 57, drawn = 12))
    }

    @Test fun onlyNewlyPaidYearsAreStruck() {
        assertEquals(emptyList(), freshStamps(listOf(2024, 2025), setOf(2024, 2025)))
        assertEquals(listOf(2026), freshStamps(listOf(2024, 2025, 2026), setOf(2024, 2025)))
        // Първата платена година на нов член (дотук е записан празен списък).
        assertEquals(listOf(2026), freshStamps(listOf(2026), emptySet()))
        // Няколко наведнъж — от старата към новата, най-много две.
        assertEquals(listOf(2025, 2026), freshStamps(listOf(2023, 2024, 2025, 2026), setOf(2022)))
        val strikes = StampStrikes()
        assertEquals(emptyList(), strikes.fresh(listOf(2026), reduced = false), "непрочетено — нищо не се удря")
        strikes.seen = emptySet()
        assertEquals(listOf(2026), strikes.fresh(listOf(2026), reduced = false))
        assertEquals(emptyList(), strikes.fresh(listOf(2026), reduced = true), "намалено движение — просто е там")
    }

    // ── Отблясъкът ────────────────────────────────────────────────────────

    @Test fun sheenUniformsMatchTheSource() {
        val declared = Regex("""uniform\s+(?:layout\(color\)\s+)?\S+\s+(\w+);""").findAll(MemberSheen.SOURCE).map { it.groupValues[1] }.toList()
        assertEquals(MemberSheen.UNIFORMS.sorted(), declared.sorted())
        assertEquals(MemberSheenShader.TAG, ShaderPool.MEMBER)
        assertSame(MemberSheen.SOURCE, ShaderTags.source(ShaderTags.MEMBER))
    }

    private fun gradient(colors: List<Color>, t: Float) = if (t < 0.5f) lerp(colors[0], colors[1], t * 2f) else lerp(colors[1], colors[2], t * 2f - 1f)

    /** Screen с най-силния отблясък. */
    private fun lit(c: Color): Color {
        val g = MemberCardColors.GoldLight
        fun ch(x: Float, y: Float) = x + y * MemberSheen.STRENGTH - x * y * MemberSheen.STRENGTH
        return Color(ch(c.red, g.red), ch(c.green, g.green), ch(c.blue, g.blue))
    }

    private fun ratio(text: Color, background: Color) = ColorMath.contrast(text.toArgb(), background.toArgb())

    /** Текстът стои над 4.5:1 и когато ивицата е точно под него: златните редове, името и етикетите. */
    @Test fun textStaysReadableUnderTheBrightestSheen() {
        for (colors in listOf(MemberCardColors.Forest, MemberCardColors.ForestDark)) {
            assertTrue(ratio(MemberCardColors.GoldLight, lit(gradient(colors, 0.55f))) >= 4.5)
            // Името може да стигне до бледата розетка вдясно.
            val watermark = MemberCardColors.GoldLight.copy(alpha = 0.08f).compositeOver(gradient(colors, 0.8f))
            assertTrue(ratio(MemberCardColors.Parchment, lit(watermark)) >= 4.5)
            // Етикетите („Активно членство“) — върху своя светъл фон.
            val chip = MemberCardColors.GoldLight.copy(alpha = 0.16f).compositeOver(lit(gradient(colors, 0.55f)))
            assertTrue(ratio(MemberCardColors.Parchment, chip) >= 4.5)
        }
    }

    private companion object {
        const val EPS = 0.05f
    }
}
