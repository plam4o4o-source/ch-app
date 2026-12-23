package org.chyavorec.app.ui.screens.yavora

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.theme.LocalExtendedColors

/** Кога се появява всяка дума на отговора и колко свети всеки ромб — чиста сметка, отделно от рисуването. */
internal object YavoraReveal {
    /** Дума след дума — през толкова (както на сайта). */
    const val WORD_MS = 34
    /** Толкова трае появата на една дума. */
    const val FADE_MS = 300
    /** Най-много толкова групи: дългият отговор на Claude се появява по няколко думи наведнъж, за да не се чака. */
    const val MAX_PIECES = 80
    /** Източниците и бележката идват след последната дума. */
    const val LATE_WORDS = 4

    /** Цикълът на трите ромба и закъснението на всеки следващ. */
    const val DOTS_MS = 1_200
    private const val DOT_DELAY = 0.16f / 1.2f
    private const val DOT_PEAK = 0.3f

    /** Думите в текста — от първия до последния знак на всяка (без интервалите). */
    fun words(text: String): List<IntRange> {
        val out = ArrayList<IntRange>()
        var start = -1
        text.forEachIndexed { i, c ->
            if (c.isWhitespace()) {
                if (start >= 0) out += start until i
                start = -1
            } else if (start < 0) start = i
        }
        if (start >= 0) out += start..text.lastIndex
        return out
    }

    /** Това, което се появява наведнъж: дума, а в дълъг отговор — няколко поредни. */
    fun pieces(text: String): List<IntRange> {
        val words = words(text)
        val size = (words.size + MAX_PIECES - 1) / MAX_PIECES
        return if (size <= 1) words else words.chunked(size) { it.first().first..it.last().last }
    }

    /** Колко трае всичко за [words] думи (мс). */
    fun durationMs(words: Int): Int = (words + LATE_WORDS) * WORD_MS + FADE_MS

    /** Непрозрачността на думата [index] в момента [ms] (0..1). */
    fun alpha(index: Int, ms: Float): Float = ((ms - index * WORD_MS) / FADE_MS).coerceIn(0f, 1f)

    /** Колко свети ромбът [index] (0..2) при фаза [phase] (0..1): светва и угасва, един след друг. В началото първият вече свети. */
    fun glow(index: Int, phase: Float): Float {
        val p = (phase + DOT_PEAK - index * DOT_DELAY + 1f) % 1f
        return when {
            p < DOT_PEAK -> p / DOT_PEAK
            p < 2 * DOT_PEAK -> 1f - (p - DOT_PEAK) / DOT_PEAK
            else -> 0f
        }
    }
}

/** Времето (мс) от началото на появата; след края — безкрайност, тогава нищо не се маскира. */
internal class YavoraRevealState(private val clock: Animatable<Float, *>?, private val end: Float) {
    val ms: Float get() = clock?.value?.takeIf { it < end } ?: Float.POSITIVE_INFINITY
}

/**
 * Появата на думите за нов отговор — веднъж: [play] е за още непоказан отговор. При намалено движение
 * (и за вече показан) текстът е цял веднага. Времето се чете само при рисуване.
 */
@Composable
internal fun rememberYavoraReveal(text: String, play: Boolean): YavoraRevealState {
    val reduced = rememberReducedMotion()
    val words = remember(text) { YavoraReveal.pieces(text).size }
    val end = YavoraReveal.durationMs(words).toFloat()
    val clock = remember(text) { if (play && !reduced) Animatable(0f) else null }
    LaunchedEffect(clock) { clock?.animateTo(end, tween(end.toInt(), easing = LinearEasing)) }
    return remember(clock, end) { YavoraRevealState(clock, end) }
}

/**
 * Рисува само вече появилите се думи. Текстът е подреден и е цял в семантиката от първия кадър —
 * TalkBack и търсещите в екрана не знаят за появата, а редовете не „скачат“.
 */
internal fun Modifier.revealWords(text: String, state: YavoraRevealState, layout: () -> TextLayoutResult?): Modifier {
    val words = YavoraReveal.pieces(text)
    return drawWithContent {
        val ms = state.ms
        val result = layout()
        if (ms == Float.POSITIVE_INFINITY || result == null || result.layoutInput.text.length != text.length) {
            // Още неподреден текст в първия кадър на появата не се показва наведнъж.
            if (ms == Float.POSITIVE_INFINITY) drawContent()
            return@drawWithContent
        }
        val ready = words.indices.count { YavoraReveal.alpha(it, ms) >= 1f }
        if (ready > 0) clipPath(result.getPathForRange(0, words[ready - 1].last + 1)) { this@drawWithContent.drawContent() }
        for (i in ready until words.size) {
            val alpha = YavoraReveal.alpha(i, ms)
            if (alpha <= 0f) break
            drawFaded(result.getPathForRange(words[i].first, words[i].last + 1), alpha)
        }
    }
}

private fun ContentDrawScope.drawFaded(clip: Path, alpha: Float) = clipPath(clip) {
    drawIntoCanvas { canvas ->
        canvas.saveLayer(Rect(0f, 0f, size.width, size.height), Paint().apply { this.alpha = alpha })
        this@drawFaded.drawContent()
        canvas.restore()
    }
}

/**
 * Докато отговорът се пише: знакът, три ромба, които светват един след друг, и стъпката с думи. Стъпката
 * се казва от TalkBack при всяка смяна. Извън питането не е в композицията — в покой не тече нищо.
 */
@Composable
internal fun YavoraThinking(label: String, dots: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp).clearAndSetSemantics {
            text = AnnotatedString(label)
            liveRegion = LiveRegionMode.Polite
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        YavoraAvatar(32.dp)
        Spacer(Modifier.width(12.dp))
        if (dots) {
            YavoraDots()
            Spacer(Modifier.width(12.dp))
        }
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun YavoraDots() {
    val edge = LocalExtendedColors.current.gold
    val middle = MaterialTheme.colorScheme.secondary
    if (rememberReducedMotion()) {
        Canvas(Modifier.size(DotsWidth, DotsHeight)) { drawDots(edge, middle) { 1f } }
        return
    }
    val phase = rememberInfiniteTransition(label = "yavora-dots")
        .animateFloat(0f, 1f, infiniteRepeatable(tween(YavoraReveal.DOTS_MS, easing = LinearEasing), RepeatMode.Restart), label = "phase")
    Canvas(Modifier.size(DotsWidth, DotsHeight)) { drawDots(edge, middle) { YavoraReveal.glow(it, phase.value) } }
}

/** Трите ромба от знака: незапаленият се вижда бледо. */
private fun DrawScope.drawDots(edge: Color, middle: Color, glow: (Int) -> Float) {
    val r = size.height / 2f
    val path = Path()
    for (i in 0..2) {
        val cx = r + i * (size.width - 2 * r) / 2f
        path.rewind()
        path.moveTo(cx, 0f); path.lineTo(cx + r, r); path.lineTo(cx, 2 * r); path.lineTo(cx - r, r); path.close()
        drawPath(path, if (i == 1) middle else edge, alpha = DIM + (1f - DIM) * glow(i))
    }
}

private val DotsWidth = 48.dp
private val DotsHeight = 13.dp
private const val DIM = 0.3f
