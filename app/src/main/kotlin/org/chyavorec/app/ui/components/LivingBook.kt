package org.chyavorec.app.ui.components

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.LocalThemeStyle
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.paletteAccent
import org.chyavorec.app.ui.theme.paletteScheme
import org.chyavorec.core.book.LivingBookFrame
import org.chyavorec.core.book.LivingBookPalette
import org.chyavorec.core.book.LivingBookScene
import org.chyavorec.core.book.LivingBookShade
import org.chyavorec.core.book.LivingBookShades
import org.chyavorec.core.book.LivingBookSink
import org.chyavorec.core.book.LivingBookVariant
import kotlin.math.abs

/** Цветовете на [LivingBook] по палитрата. */
object LivingBookColors {
    /** За текущата палитра и тема. */
    @Composable
    fun theme(): LivingBookPalette = remembered(LocalExtendedColors.current.isDark)

    /** Върху обърнатата повърхност (снекбарът): в светла тема тя е тъмна и обратно. */
    @Composable
    fun onInverse(): LivingBookPalette = remembered(!LocalExtendedColors.current.isDark)

    @Composable
    private fun remembered(dark: Boolean): LivingBookPalette {
        val palette = LocalThemeStyle.current.palette
        return remember(palette, dark) { of(palette, dark) }
    }

    /**
     * „Яворец“ — бордо и злато, „Нощ“ — виолетово и злато (одобрените мостри). „Левски“ и „Шевица“ —
     * от ролите на палитрата: зелена корица със сребро; червена със слонова кост и черен ръб.
     */
    fun of(palette: ThemePalette, dark: Boolean): LivingBookPalette = when (palette) {
        ThemePalette.YAVORETS -> if (dark) {
            LivingBookPalette(
                cover = 0x7E2432, spine = 0x54141E, gild = 0xE3C06C, endpaper = 0xD6C7A8, page = 0xF0E7D4, ink = 0xA8977A,
                edge = 0xB5A27E, ribbon = 0xC24A5C, ok = 0x1F6A44, stitch = 0xE3C06C, spark = 0xE3C06C, shadow = 0x000000,
            )
        } else {
            LivingBookPalette(
                cover = 0x7A212E, spine = 0x54141E, gild = 0xD9B45E, endpaper = 0xEFE2C6, page = 0xFFFCF4, ink = 0xB9A98C,
                edge = 0xCDBB97, ribbon = 0xA3283A, ok = 0x1F6A44, stitch = 0xD9B45E, spark = 0xD9B45E, shadow = 0x3C1E14,
            )
        }
        ThemePalette.NIGHT -> if (dark) {
            LivingBookPalette(
                cover = 0x48308C, spine = 0x2E1E62, gild = 0xE8C878, endpaper = 0xCDCDE2, page = 0xECECF8, ink = 0x9C9CBC,
                edge = 0xA9A9C8, ribbon = 0x8F6BF0, ok = 0x1F7A5C, stitch = 0xE8C878, spark = 0xE8C878, shadow = 0x000000,
            )
        } else {
            LivingBookPalette(
                cover = 0x5636A8, spine = 0x35207A, gild = 0xE8C878, endpaper = 0xDCDCEC, page = 0xFDFDFF, ink = 0xAAAAC6,
                edge = 0xB9B9D2, ribbon = 0x8F6BF0, ok = 0x1F7A5C, stitch = 0xD9B45E, spark = 0xD9B45E, shadow = 0x141432,
            )
        }
        ThemePalette.LEVSKI -> {
            val green = paletteScheme(palette, false).primary.rgb()
            val cover = if (dark) LivingBookScene.tone(green, 1.12f) else green
            LivingBookPalette(
                cover = cover, spine = LivingBookScene.tone(green, 0.64f), gild = paletteAccent(palette, true).rgb(),
                endpaper = if (dark) 0xC3CEC6 else 0xDDE5DF, page = if (dark) 0xE6EBE6 else 0xFCFDFA,
                ink = if (dark) 0x97A39B else 0xA9B3AC, edge = if (dark) 0xA3B0A8 else 0xB9C4BD,
                ribbon = if (dark) 0x9AA6B0 else 0x7E8B96, ok = 0x1F6A44, stitch = cover, spark = paletteAccent(palette, dark).rgb(),
                shadow = if (dark) 0x000000 else 0x14281C,
            )
        }
        ThemePalette.SHEVITSA -> {
            val red = paletteScheme(palette, false).primary.rgb()
            // Черното е почти колкото тъмния фон — там ръбът и лентичката са малко по-светли.
            val black = paletteScheme(palette, false).secondary.rgb().let { if (dark) LivingBookScene.tone(it, 1.5f) else it }
            LivingBookPalette(
                cover = red, spine = black, gild = 0xF6E9D2,
                endpaper = if (dark) 0xD8C9B8 else 0xEDE0CE, page = if (dark) 0xF0E6DA else 0xFFFCF6,
                ink = if (dark) 0xAB998D else 0xBBA99C, edge = if (dark) 0xB8A597 else 0xCDBBAA,
                ribbon = black, ok = 0x1F6A44, stitch = red, spark = paletteAccent(palette, dark).rgb(),
                shadow = if (dark) 0x000000 else 0x3C1E14,
            )
        }
    }

    private fun Color.rgb(): Int = toArgb() and 0xFFFFFF
}

/**
 * Докъде е стигнала една [LivingBook]. Общо състояние за две места (книгата над skeleton-а и същата в
 * началото на готовия списък) — второто продължава от кадъра на първото.
 */
@Stable
class LivingBookState {
    /** Времето (ms) — чете се само в рисуването и в слоя. */
    internal val time = mutableFloatStateOf(0f)

    /** Тръгнала ли е; [done] — изиграна докрай. */
    var begun by mutableStateOf(false)
        internal set
    var done by mutableStateOf(false)
        internal set
}

/**
 * „Жива книга“: истинска книга, нарисувана от геометрията си ([LivingBookScene]) — отваря се,
 * листата се прелистват, позлатата се избродира. Без файлове и картинки; цветовете са от палитрата.
 *
 * - Напредъкът се чете само при рисуването: нито един кадър не е рекомпозиция, а пътищата, четките
 *   и буферите се преизползват.
 * - Първият кадър на екрана е без книгата; тръгва след него, щом се вижда достатъчно (както
 *   [AppLottie]), а извън екрана или под STARTED спира и после продължава.
 * - [LivingBookVariant.LOADING] е единственият цикъл: върти се, докато [playing] е вярно (докато се
 *   зарежда) — после спира на място.
 * - Намалено движение — само спокойната отворена книга; [onFinished] идва веднага.
 * - [stillProgress] — точно този кадър (0–1 от времетраенето), без изиграване: за снимките и когато
 *   друго движение вече го е изместило.
 * - Декоративна — TalkBack я подминава.
 *
 * Дай ѝ размер в [modifier]; рисува се вписана в него (отношение [LivingBookScene.ASPECT]).
 */
@Composable
fun LivingBook(
    variant: LivingBookVariant,
    modifier: Modifier = Modifier,
    colors: LivingBookPalette = LivingBookColors.theme(),
    playing: Boolean = true,
    onFinished: (() -> Unit)? = null,
    stillProgress: Float? = null,
    state: LivingBookState = remember(variant) { LivingBookState() },
) {
    val reduced = rememberReducedMotion()
    val still = stillProgress != null || reduced
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    var inView by remember { mutableStateOf(InView.NONE) }
    val time = state.time
    // Рисува се от втория кадър (първият е за самия екран); започналата другаде — веднага.
    var ready by remember { mutableStateOf(state.begun) }
    val finished by rememberUpdatedState(onFinished)
    val visible = if (state.begun) inView != InView.NONE else inView == InView.MOSTLY
    val canPlay = !still && playing && !state.done && visible && lifecycle.isAtLeast(Lifecycle.State.STARTED)

    LaunchedEffect(Unit) {
        withFrameNanos { }
        ready = true
    }
    LaunchedEffect(state, canPlay) {
        if (!canPlay) return@LaunchedEffect
        state.begun = true
        val from = time.floatValue
        if (variant.loops) {
            var start = -1L
            while (true) {
                withInfiniteAnimationFrameNanos { now ->
                    if (start < 0) start = now
                    time.floatValue = (from + (now - start) / 1_000_000f) % variant.durationMs
                }
            }
        } else {
            val end = variant.durationMs.toFloat()
            animate(from, end, animationSpec = tween((end - from).toInt(), easing = LinearEasing)) { v, _ -> time.floatValue = v }
            state.done = true
            finished?.invoke()
        }
    }
    // Няма да се изиграе — никой не чака.
    LaunchedEffect(variant, reduced) {
        if (reduced && stillProgress == null) finished?.invoke()
    }

    val painter = remember(colors) { LivingBookPainter(colors) }
    fun LivingBookFrame.now(): LivingBookFrame = when {
        stillProgress != null -> at(variant, stillProgress.coerceIn(0f, 1f) * variant.durationMs)
        reduced -> rest(variant)
        else -> at(variant, time.floatValue)
    }
    Spacer(
        modifier
            .clearAndSetSemantics { }
            .onGloballyPositioned { c ->
                val now = InView.of(visibleFraction(c))
                if (now != inView) inView = now
            }
            // Появата е на цялата книга — слой, а не всяка фигура поотделно (само пълната избледнява).
            .then(if (variant == LivingBookVariant.FULL) Modifier.graphicsLayer { alpha = painter.layerFrame.now().alpha } else Modifier)
            .drawBehind {
                if (!ready && !still) return@drawBehind
                val frame = painter.frame.now()
                drawIntoCanvas { painter.draw(it.nativeCanvas, frame, size.width, size.height, density) }
            },
    )
}

/**
 * Рисува фигурите на [LivingBookScene] в Canvas на Android. Един път, една четка и три преливки за
 * всички кадри: преливката само се разполага наново с матрица. Направо в android.graphics — там
 * матрицата на шейдъра и пътят се сменят, без да се създават нови обекти.
 */
internal class LivingBookPainter(private val colors: LivingBookPalette) : LivingBookSink {
    val frame = LivingBookFrame()
    val layerFrame = LivingBookFrame()
    private val scene = LivingBookScene(this)
    private val path = Path()
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
    }
    private val shaded = Paint(Paint.ANTI_ALIAS_FLAG)
    private val cover = gradient(LivingBookShades.coverStops, LivingBookShades.coverLight) {
        opaque(LivingBookScene.tone(colors.cover, it * LivingBookShades.COVER_LIGHT))
    }
    private val page = gradient(LivingBookShades.pageStops, LivingBookShades.pageLight) { opaque(LivingBookScene.tone(colors.page, it)) }
    private val crease = gradient(LivingBookShades.creaseStops, LivingBookShades.creaseAlpha) { withAlpha(LivingBookShades.CREASE_COLOR, it) }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            0f, 0f, 1f, IntArray(LivingBookShades.glowAlpha.size) { withAlpha(colors.shadow, LivingBookShades.glowAlpha[it]) },
            LivingBookShades.glowStops, Shader.TileMode.CLAMP,
        )
    }
    private val matrix = Matrix()
    private val values = FloatArray(9).also { it[8] = 1f }
    private var canvas: Canvas? = null

    fun draw(target: Canvas, frame: LivingBookFrame, width: Float, height: Float, density: Float) {
        canvas = target
        path.rewind()
        scene.draw(frame, width, height, density, colors)
        canvas = null
    }

    /** Всички многоъгълници — в една посока: припокритите в един път не се „изяждат“. */
    override fun polygon(points: FloatArray, count: Int) {
        var area = 0f
        for (i in 0 until count) {
            val j = if (i + 1 == count) 0 else i + 1
            area += points[2 * i] * points[2 * j + 1] - points[2 * j] * points[2 * i + 1]
        }
        for (q in 0 until count) {
            val i = if (area >= 0) q else count - 1 - q
            if (q == 0) path.moveTo(points[2 * i], points[2 * i + 1]) else path.lineTo(points[2 * i], points[2 * i + 1])
        }
        path.close()
    }

    override fun polyline(points: FloatArray, count: Int) {
        for (i in 0 until count) {
            if (i == 0) path.moveTo(points[0], points[1]) else path.lineTo(points[2 * i], points[2 * i + 1])
        }
    }

    override fun fill(rgb: Int, alpha: Float) {
        fill.color = withAlpha(rgb, alpha)
        canvas?.drawPath(path, fill)
        path.rewind()
    }

    override fun stroke(rgb: Int, alpha: Float, width: Float, round: Boolean) {
        line.color = withAlpha(rgb, alpha)
        line.strokeWidth = width
        line.strokeCap = if (round) Paint.Cap.ROUND else Paint.Cap.BUTT
        canvas?.drawPath(path, line)
        path.rewind()
    }

    override fun shade(shade: LivingBookShade, ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float, alpha: Float, veil: Float) {
        val shader = when (shade) {
            LivingBookShade.COVER -> cover
            LivingBookShade.PAGE -> page
            LivingBookShade.CREASE -> crease
        }
        values[0] = bx - ax; values[1] = cx - ax; values[2] = ax
        values[3] = by - ay; values[4] = cy - ay; values[5] = ay
        // Плоскост, гледана точно отстрани, няма площ — и няма какво да се рисува.
        if (abs(values[0] * values[4] - values[1] * values[3]) > 0.5f) {
            matrix.setValues(values)
            shader.setLocalMatrix(matrix)
            shaded.shader = shader
            shaded.alpha = (alpha.coerceIn(0f, 1f) * 255).toInt()
            canvas?.drawPath(path, shaded)
        }
        if (veil > 0f) fill(0, veil) else path.rewind()
    }

    override fun glow(cx: Float, cy: Float, rx: Float, ry: Float, alpha: Float) {
        val c = canvas ?: return
        glow.alpha = (alpha * 255).toInt()
        val saved = c.save()
        c.translate(cx, cy)
        c.scale(rx, ry)
        c.drawCircle(0f, 0f, 1f, glow)
        c.restoreToCount(saved)
    }

    private inline fun gradient(stops: FloatArray, values: FloatArray, color: (Float) -> Int) =
        LinearGradient(0f, 0f, 1f, 0f, IntArray(values.size) { color(values[it]) }, stops, Shader.TileMode.CLAMP)
}

private fun opaque(rgb: Int): Int = rgb or (0xFF shl 24)

private fun withAlpha(rgb: Int, alpha: Float): Int = (rgb and 0xFFFFFF) or ((alpha.coerceIn(0f, 1f) * 255).toInt() shl 24)
