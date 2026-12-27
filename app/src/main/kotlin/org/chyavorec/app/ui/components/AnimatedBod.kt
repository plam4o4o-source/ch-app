package org.chyavorec.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.chyavorec.domain.motion.BodMotions
import org.chyavorec.domain.motion.BodSink
import kotlin.math.abs
import kotlin.math.roundToInt

/** Докъде е стигнало едно движение „Бод“ — [rememberBodToggle] или [rememberBodPlay]; рисува го [AnimatedBod]. */
@Stable
class BodMotionState internal constructor(internal val kind: BodMotions.Kind, start: Float) {
    /** 0 — началният чертеж, 1 — крайният. Чете се само при рисуване. */
    internal val progress: Animatable<Float, AnimationVector1D> = Animatable(start)

    /** Към [target]; прекъснато по средата — само остатъкът от пътя, със същата скорост. */
    internal suspend fun moveTo(target: Float, reduced: Boolean) {
        val left = abs(target - progress.value)
        if (left == 0f && !progress.isRunning) return
        if (reduced) progress.snapTo(target)
        else progress.animateTo(target, tween((kind.millis * left).roundToInt(), easing = LinearEasing))
    }
}

/**
 * Икона с два вида: [on] я превръща от първия във втория (и обратно). Първото показване е веднага в
 * сегашния вид, без движение; [startOn] — друго начало, от което да тръгне. При намалено движение —
 * направо крайният вид.
 */
@Composable
fun rememberBodToggle(kind: BodMotions.Kind, on: Boolean, startOn: Boolean = on): BodMotionState {
    val reduced = rememberReducedMotion()
    val state = remember(kind) { BodMotionState(kind, if (if (reduced) on else startOn) 1f else 0f) }
    LaunchedEffect(state, on, reduced) { state.moveTo(if (on) 1f else 0f, reduced) }
    return state
}

/**
 * Икона, чието движение свършва там, откъдето е тръгнало: минава веднъж, щом [play] стане истина, и
 * после вика [onPlayed] (извикващият сваля [play] — за да не се повтори при връщане на екрана). При
 * намалено движение стои неподвижна.
 */
@Composable
fun rememberBodPlay(kind: BodMotions.Kind, play: Boolean, onPlayed: () -> Unit): BodMotionState {
    val reduced = rememberReducedMotion()
    val state = remember(kind) { BodMotionState(kind, 0f) }
    val played by rememberUpdatedState(onPlayed)
    LaunchedEffect(state, play) {
        if (!play) return@LaunchedEffect
        state.progress.snapTo(0f)
        if (!reduced) state.moveTo(1f, reduced = false)
        state.progress.snapTo(0f)
        played()
    }
    return state
}

/**
 * Движещата се икона „Бод“ ([BodMotions]) — на мястото на `Icon`: същият размер (24 dp без друг в
 * [modifier]), цвят и име за екранния четец. Ходът се чете само при рисуване — без рекомпозиция на
 * кадър; в покой не прави нищо.
 */
@Composable
fun AnimatedBod(
    state: BodMotionState,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    val painter = remember { BodPainter() }
    val named = if (contentDescription == null) Modifier else Modifier.semantics {
        this.contentDescription = contentDescription
        role = Role.Image
    }
    Spacer(modifier.then(named).size(24.dp).drawBehind { painter.draw(this, state.kind, state.progress.value, tint) })
}

/** Рисува кадъра с бодовете на [FolkIcons]; пътят и чертата са едни и същи за всички кадри. */
private class BodPainter : BodSink {
    private val motions = BodMotions()
    private val path = Path()
    private val stroke = Stroke(width = FolkIcons.STITCH, miter = 4f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
    private var scope: DrawScope? = null
    private var color = Color.Unspecified

    fun draw(target: DrawScope, kind: BodMotions.Kind, progress: Float, tint: Color) {
        color = tint
        target.scale(target.size.width / GRID, target.size.height / GRID, pivot = Offset.Zero) {
            scope = this
            motions.frame(kind, progress, this@BodPainter)
            scope = null
        }
    }

    override fun line(points: FloatArray, count: Int, closed: Boolean) {
        path.rewind()
        path.moveTo(points[0], points[1])
        var i = 2
        while (i < count) {
            path.lineTo(points[i], points[i + 1])
            i += 2
        }
        if (closed) path.close()
        scope?.drawPath(path, color, style = stroke)
    }

    override fun diamond(x: Float, y: Float, r: Float) {
        path.rewind()
        path.moveTo(x, y - r)
        path.lineTo(x + r, y)
        path.lineTo(x, y + r)
        path.lineTo(x - r, y)
        path.close()
        scope?.drawPath(path, color)
    }

    override fun clip(left: Float, top: Float, right: Float, bottom: Float) {
        val canvas = scope?.drawContext?.canvas ?: return
        canvas.save()
        canvas.clipRect(left, top, right, bottom)
    }

    override fun unclip() {
        scope?.drawContext?.canvas?.restore()
    }

    private companion object {
        /** Решетката на иконите. */
        const val GRID = 24f
    }
}
