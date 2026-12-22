package org.chyavorec.app.ui.screens.member

import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.CrossStitchSpec
import org.chyavorec.app.ui.components.LocalNavAnimatedScope
import org.chyavorec.app.ui.components.StitchCharts
import org.chyavorec.app.ui.components.StitchMath
import org.chyavorec.app.ui.components.StitchSpec
import org.chyavorec.app.ui.components.addShevitsaMotif
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.MemberCardColors
import org.chyavorec.app.ui.theme.ShevitsaMotif
import kotlin.math.max
import kotlin.math.min

/*
 * Шевицата, която расте с годините членство: на лицето на членската карта, между лентата и името —
 * по една розетка за всяка пълна година (броят е същият като в „Член от … · N години“). Всяка
 * десета е по-едра и по-светла. Само украса: за TalkBack годините вече са в описанието на картата.
 */

/** Една розетка: средата, страната ѝ и дали е „юбилейна“ (десета, двадесета…). */
internal data class YearRosette(val cx: Float, val cy: Float, val size: Float, val decade: Boolean)

/** Подредбата на розетките — чисти функции (тестват се без рисуване). */
internal object YearRosettes {
    /** Обикновената розетка спрямо клетката си; юбилейната я изпълва. */
    const val YEAR_SHARE = 0.82f

    /** Най-голямата стъпка между розетките (в клетки): малко розетки стоят заедно, не се разпръсват. */
    private const val PITCH = 1.25f
    private const val MAX_ROWS = 4
    private const val DECADE = 10

    /** Делът от движението, в който старите бодове избледняват, преди иглата да тръгне. */
    private const val UNPICK = 0.12f

    private class Grid(val rows: Int, val perRow: Int, val cell: Float)

    /**
     * [years] розетки в [width]×[height], отляво надясно (и на нов ред), с най-едрата клетка, която
     * се събира, но не над [maxCell]. Ако и така са под [minCell] (много години в тясно място), всяко
     * пълно десетилетие става една юбилейна розетка, а годините след него остават по една.
     */
    fun place(years: Int, width: Float, height: Float, maxCell: Float, minCell: Float): List<YearRosette> {
        if (years <= 0 || width <= 0f || height <= 0f) return emptyList()
        val each = grid(years, width, height, maxCell)
        if (each.cell >= minCell || years < DECADE) return lay(years, each, width, height) { (it + 1) % DECADE == 0 }
        val decades = years / DECADE
        val count = decades + years % DECADE
        return lay(count, grid(count, width, height, maxCell), width, height) { it < decades }
    }

    private fun grid(count: Int, width: Float, height: Float, maxCell: Float): Grid =
        (1..MAX_ROWS).map { rows ->
            val perRow = (count + rows - 1) / rows
            Grid(rows, perRow, min(maxCell, min(height / rows, width / perRow)))
        }.maxBy { it.cell } // при равенство — първият, т.е. с по-малко редове

    private fun lay(count: Int, g: Grid, width: Float, height: Float, decade: (Int) -> Boolean): List<YearRosette> {
        val dx = if (g.perRow > 1) min(g.cell * PITCH, (width - g.cell) / (g.perRow - 1)) else 0f
        val dy = if (g.rows > 1) min(g.cell * PITCH, (height - g.cell) / (g.rows - 1)) else 0f
        val top = (height - g.cell - dy * (g.rows - 1)) / 2f
        return List(count) { i ->
            val big = decade(i)
            YearRosette(
                cx = g.cell / 2f + dx * (i % g.perRow),
                cy = top + g.cell / 2f + dy * (i / g.perRow),
                size = if (big) g.cell else g.cell * YEAR_SHARE,
                decade = big,
            )
        }
    }

    /**
     * Колко е избродирана розетката [index] (от [count]) при напредък [progress]: първите [from] вече
     * са готови; останалите за миг избледняват и се бродират една след друга. В двата края (0 и 1) —
     * всички са готови: движението започва и свършва без премигване.
     */
    fun sewn(index: Int, from: Int, count: Int, progress: Float): Float {
        if (index < from || progress <= 0f || progress >= 1f) return 1f
        val fading = 1f - (progress / UNPICK).coerceAtMost(1f)
        val sewing = StitchMath.stitchFraction((progress - UNPICK) / (1f - UNPICK), index - from, count - from)
        return max(fading, sewing)
    }

    /** От коя розетка нататък се бродира, ако [sewnYears] от [years] години вече са показани. */
    fun firstNew(sewnYears: Int, years: Int, drawn: Int): Int = when {
        drawn == years -> sewnYears.coerceIn(0, drawn)
        sewnYears <= 0 -> 0
        else -> (drawn - 1).coerceAtLeast(0) // събрани десетилетия — само последната
    }
}

/** Бродирането на новите розетки: [sewnYears] вече са показани, [progress] — на останалите. */
@Stable
internal class RosetteStitching(val sewnYears: Int) {
    val progress = Animatable(0f)
}

/**
 * Розетките се избродират една по една само веднъж — при първото отваряне на картата, а после само
 * новата, когато измине още една година (колко са показани — [org.chyavorec.app.data.local.MemberMomentsStore]).
 * Иначе и при намалено движение — `null`: розетките просто са там.
 */
@Composable
internal fun rememberRosetteStitching(years: Int?): RosetteStitching? {
    val store = LocalAppContainer.current.memberMoments
    val reduced = rememberReducedMotion()
    val scope = LocalNavAnimatedScope.current
    var stitching by remember { mutableStateOf<RosetteStitching?>(null) }
    LaunchedEffect(years, reduced) {
        stitching = null
        if (years == null || years <= 0) return@LaunchedEffect
        val sewn = store.rosettes()
        if (sewn >= years) return@LaunchedEffect
        if (!reduced) {
            // Първо картата „прелита“ до мястото си.
            val transition = scope?.transition
            if (transition != null) snapshotFlow { transition.currentState == EnterExitState.Visible && !transition.isRunning }.first { it }
        }
        store.setRosettes(years)
        if (reduced) return@LaunchedEffect
        val s = RosetteStitching(sewn)
        stitching = s
        val duration = (AppMotion.StitchMs + (years - sewn) * STITCH_STEP_MS).coerceAtMost(STITCH_MAX_MS)
        s.progress.animateTo(1f, tween(duration, easing = LinearEasing))
        stitching = null
    }
    return stitching
}

/** Рисунката на розетка със страна [size]: основният конец, жилката и как се рисуват. */
private class RosetteArt(val main: Path, val vein: Path?, val style: DrawStyle)

/** Едра розетка ([stitched]) — кръстат бод по схемата на осморъката; дребна — самият мотив (бодовете биха били шум). */
private fun rosetteArt(size: Float, decade: Boolean, stitched: Boolean): RosetteArt {
    if (!stitched) return RosetteArt(motifPath(size), null, Fill)
    val chart = StitchCharts.rosette(if (decade) 5 else 4)
    val cell = size / chart.columns
    val inset = cell * CrossStitchSpec.INSET
    val main = Path()
    val vein = Path()
    for (i in 0 until chart.size) {
        val left = chart.col[i] * cell + inset
        val top = chart.row[i] * cell + inset
        val right = left + cell - 2 * inset
        val bottom = top + cell - 2 * inset
        with(if (chart.thread[i] == StitchCharts.GOLD) main else vein) {
            moveTo(left, bottom)
            lineTo(right, top)
            moveTo(left, top)
            lineTo(right, bottom)
        }
    }
    return RosetteArt(main, vein, Stroke(cell * STITCH_WIDTH, cap = StrokeCap.Round))
}

private fun motifPath(size: Float) = Path().apply {
    fillType = PathFillType.EvenOdd
    addShevitsaMotif(ShevitsaMotif.ROSETTE, 0f, 0f, size)
}

/**
 * Полето с розетките. [years]: `null` (не се знае откога е член) — празно; 0 (първата година) — една
 * само очертана розетка, която тепърва ще се бродира. След последната розетка върви тънък бод — за
 * годините напред. Полето заема свободното място в картата и не я прави по-висока; рисува и малко
 * извън него ([LEAD]/[TAIL] — въздухът около лентата и името), за да не изчезне, когато място няма.
 */
@Composable
internal fun MemberYearsEmbroidery(years: Int?, modifier: Modifier = Modifier, stitching: RosetteStitching? = null) {
    if (years == null || years < 0) {
        Spacer(modifier)
        return
    }
    val draw = remember(years, stitching) {
        Modifier.drawWithCache {
            val lead = LEAD.toPx()
            val height = size.height + lead + TAIL.toPx()
            val cell = (height * CELL_SHARE).coerceIn(CELL_MIN_MAX.toPx(), CELL_MAX.toPx())
            // На широка карта мястото е повече — и въздухът около многото розетки.
            val air = ((height - AIR_FROM.toPx()) * AIR_SHARE).coerceAtLeast(0f)
            val rosettes = YearRosettes.place(max(years, 1), size.width, height - 2 * air, cell, CELL_LEGIBLE.toPx())
            val first = years == 0
            // Всички са в един вид — бродирани или мотиви.
            val stitched = (rosettes.minOfOrNull { it.size } ?: 0f) >= STITCHED_FROM.toPx()
            val art = rosettes.firstOrNull { !it.decade }?.let { rosetteArt(it.size, decade = false, stitched) }
            val decadeArt = rosettes.firstOrNull { it.decade }?.let { rosetteArt(it.size, decade = true, stitched) }
            val outline = if (first) rosettes.firstOrNull()?.let { motifPath(it.size) } else null
            val outlineStroke = Stroke(1.dp.toPx())
            val last = rosettes.lastOrNull()
            val threadFrom = last?.let { it.cx + it.size / 2f + THREAD_GAP.toPx() } ?: size.width
            val thread = StitchSpec.Running.stroke(density)
            val from = stitching?.let { YearRosettes.firstNew(it.sewnYears, years, rosettes.size) } ?: rosettes.size
            onDrawBehind {
                translate(top = air - lead) {
                    if (last != null && threadFrom < size.width) {
                        drawLine(
                            MemberCardColors.Gold, Offset(threadFrom, last.cy), Offset(size.width, last.cy), alpha = THREAD_ALPHA,
                            strokeWidth = thread.width, cap = thread.cap, pathEffect = thread.pathEffect,
                        )
                    }
                    val progress = stitching?.progress?.value ?: 1f
                    rosettes.forEachIndexed { i, r ->
                        translate(r.cx - r.size / 2f, r.cy - r.size / 2f) {
                            if (outline != null) {
                                drawPath(outline, MemberCardColors.GoldLight, alpha = 0.8f, style = outlineStroke)
                                return@translate
                            }
                            val a = (if (r.decade) decadeArt else art) ?: return@translate
                            val sewn = YearRosettes.sewn(i, from, rosettes.size, progress)
                            // Докато чака иглата, розетката е само бледа рисунка върху плата.
                            val alpha = UNSEWN_ALPHA + (1f - UNSEWN_ALPHA) * sewn
                            scale(0.8f + 0.2f * sewn, pivot = Offset(r.size / 2f, r.size / 2f)) {
                                drawPath(a.main, if (r.decade) MemberCardColors.GoldLight else MemberCardColors.Gold, alpha = alpha, style = a.style)
                                a.vein?.let {
                                    drawPath(it, if (r.decade) MemberCardColors.Gold else MemberCardColors.GoldLight, alpha = alpha, style = a.style)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    Spacer(modifier.clearAndSetSemantics { }.then(draw))
}

/** Въздухът над полето (под лентата с шевица) и под него (над буквите на името), в който се рисува. */
private val LEAD = 8.dp
private val TAIL = 1.dp

/** Над тази височина на полето част от него остава празна отгоре и отдолу. */
private val AIR_FROM = 44.dp
private const val AIR_SHARE = 0.14f

/** Клетката на розетка: дял от височината, но между тези две граници. */
private const val CELL_SHARE = 0.62f
private val CELL_MIN_MAX = 27.dp
private val CELL_MAX = 40.dp

/** Под тази клетка отделните години не се различават — десетилетията се събират в по една розетка. */
private val CELL_LEGIBLE = 8.dp

/** От този размер розетката е с кръстат бод. */
private val STITCHED_FROM = 15.dp

/** Конецът спрямо клетката — по-плътен от обичайния ([CrossStitchSpec.STROKE]): розетките са дребни. */
private const val STITCH_WIDTH = 0.4f
private val THREAD_GAP = 8.dp
private const val THREAD_ALPHA = 0.4f
private const val UNSEWN_ALPHA = 0.2f
private const val STITCH_STEP_MS = 160
private const val STITCH_MAX_MS = 3_000
