package org.chyavorec.app.ui.screens.timeline

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Stable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.roundToInt
import org.chyavorec.app.ui.components.DashStitch
import org.chyavorec.app.ui.components.FolkShapes
import org.chyavorec.app.ui.components.StitchMath
import org.chyavorec.app.ui.components.StitchSpec
import org.chyavorec.app.ui.components.crossStitch
import org.chyavorec.app.ui.components.scaledPath

/*
 * Рисуването на лентата — евтино при превъртане: осморъката на медалията се рисува веднъж за
 * размера в картинка (пътят ѝ с пунктирния пръстен струваше ~50 ms/кадър на софтуерен GPU), а
 * конецът е поредица от къси заоблени черти вместо пунктирен ефект.
 */

/**
 * Готовите плочки-осморъки (същата форма и градиент като [org.chyavorec.app.ui.components.FolkIconPlate],
 * с пръстен от тичащ бод) — по една картинка за размер, обща за всички медалии и дръжката на плъзгача.
 */
internal class RosettePlates(private val container: Color, private val ring: Color, private val density: Float) {
    private val keys = LongArray(SLOTS) { -1L }
    private val images = arrayOfNulls<ImageBitmap>(SLOTS)
    private var next = 0

    fun plate(width: Int, height: Int): ImageBitmap {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        val key = (w.toLong() shl 32) or h.toLong()
        for (i in 0 until SLOTS) if (keys[i] == key) return images[i]!!
        val image = ImageBitmap(w, h)
        CanvasDrawScope().draw(Density(density), LayoutDirection.Ltr, Canvas(image), Size(w.toFloat(), h.toFloat())) {
            val r = size.minDimension / 2f
            val outer = FolkShapes.rosette.scaledPath(r * 0.98f, size.width / 2f, size.height / 2f)
            drawPath(outer, Brush.linearGradient(listOf(container, container.copy(alpha = container.alpha * 0.55f))))
            drawCircle(ring, radius = r * 0.74f, style = StitchSpec.Running.stroke(density))
        }
        keys[next] = key
        images[next] = image
        next = (next + 1) % SLOTS
        return image
    }

    private companion object {
        /** Медалията и дръжката (и един резервен размер). */
        const val SLOTS = 3
    }
}

/** Плочките за текущата тема и плътност. */
@Composable
internal fun rememberRosettePlates(): RosettePlates {
    val container = MaterialTheme.colorScheme.primaryContainer
    val ring = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f)
    val density = LocalDensity.current.density
    return remember(container, ring, density) { RosettePlates(container, ring, density) }
}

/** Фонът-осморъка: готовата картинка от [plates] (без пътища при рисуване). */
internal fun Modifier.rosettePlate(plates: RosettePlates): Modifier = drawWithCache {
    val image = plates.plate(size.width.roundToInt(), size.height.roundToInt())
    onDrawBehind { drawImage(image) }
}

/**
 * Отвесен конец от [top] до [bottom] в бода [spec] — същите черти и празнини като пунктирния му
 * ефект, но като отделни заоблени правоъгълници (бърз примитив; без алокации).
 */
internal fun DrawScope.drawStitchRun(spec: DashStitch, color: Color, x: Float, top: Float, bottom: Float) {
    val w = spec.widthDp * density
    val dash = spec.dashDp * density
    val period = (spec.dashDp + spec.gapDp) * density
    val corner = CornerRadius(w / 2f)
    var y = top
    while (y < bottom) {
        val len = minOf(dash, bottom - y)
        if (len >= w) drawRoundRect(color, Offset(x - w / 2f, y), Size(w, len), corner)
        y += period
    }
}

/**
 * „Избродираният“ конец на лентата: докато читателят превърта, по тропосания конец една след
 * друга се появяват кръстати бодчета — бродерията стига до „линията на четене“ ([READING_LINE] от
 * височината на списъка) и остава (веднъж избродираното не се разплита при връщане нагоре). При
 * намалено движение ([all]) — целият конец е избродиран, неподвижен.
 *
 * Евтино: превъртането се чете само при рисуване ([fraction] чете `layoutInfo` в drawBehind — без
 * прекомпозиция на кадър), напредъкът на всяка веха е в обикновен масив (без алокации), а веха с
 * готов конец изобщо не чете превъртането (и не се преначертава заради него).
 */
@Stable
internal class ThreadStitches(private val list: LazyListState, count: Int) {
    /** Всичко е избродирано (намалено движение). */
    var all = false

    private val done = FloatArray(count)

    /**
     * Колко (0..1) от конеца на вехата [entry] (редът [listIndex] в списъка) е избродирано: конецът
     * е от [threadTop] до [threadBottom] px от горния ръб на реда.
     */
    fun fraction(entry: Int, listIndex: Int, threadTop: Float, threadBottom: Float): Float {
        if (all || entry !in done.indices) return 1f
        val kept = done[entry]
        if (kept >= 1f) return 1f
        val info = list.layoutInfo
        val items = info.visibleItemsInfo
        for (i in items.indices) {
            val item = items[i]
            if (item.index != listIndex) continue
            // В края на списъка (няма накъде да се превърта) — всичко видимо е прочетено.
            val reading = if (list.canScrollForward) readingLine(info.viewportStartOffset, info.viewportEndOffset) else Float.MAX_VALUE
            val f = maxOf(kept, stitchedFraction(reading, item.offset + threadTop, item.offset + threadBottom))
            done[entry] = f
            return f
        }
        return kept
    }

    companion object {
        /** Линията на четене — от горния край на списъка (на четири пети от височината му). */
        const val READING_LINE = 0.8f

        fun readingLine(viewportStart: Int, viewportEnd: Int): Float = viewportStart + (viewportEnd - viewportStart) * READING_LINE

        /** Делът от конеца [top]..[bottom] (в координатите на списъка) над линията на четене [reading]. */
        fun stitchedFraction(reading: Float, top: Float, bottom: Float): Float =
            if (bottom <= top) (if (reading >= top) 1f else 0f) else ((reading - top) / (bottom - top)).coerceIn(0f, 1f)
    }
}

/** Разстоянието между бодчетата по конеца (на всяка втора празнина на тропосването) и клетката на едно. */
internal const val THREAD_CROSS_EVERY = 2
internal const val THREAD_CROSS_CELL_DP = 7f

/**
 * Кръстатите бодчета по отвесния конец в [x] (тропосване [spec], от [top]): в празнините между
 * чертите, през една; рисуват се до [stitchedTo] (px), а бодът на ръба — наполовина („/“, после „\“),
 * както се бродира. Не по-надолу от [bottom] (докъдето е прокаран конецът). Без алокации.
 */
internal fun DrawScope.drawThreadCrosses(spec: DashStitch, color: Color, x: Float, top: Float, bottom: Float, stitchedTo: Float) {
    val period = (spec.dashDp + spec.gapDp) * density
    val cell = THREAD_CROSS_CELL_DP * density
    val half = cell / 2f - cell * StitchSpec.Cross.INSET
    // Средата на първата празнина след черта.
    var cy = top + spec.dashDp * density + spec.gapDp * density / 2f
    val step = period * THREAD_CROSS_EVERY
    val limit = minOf(bottom - half, stitchedTo + half)
    while (cy <= limit) {
        val f = ((stitchedTo - (cy - half)) / (2f * half)).coerceIn(0f, 1f)
        if (f <= 0f) break
        crossStitch(x - half, cy - half, x + half, cy + half, color, cell, StitchMath.firstLeg(f), StitchMath.secondLeg(f))
        cy += step
    }
}
