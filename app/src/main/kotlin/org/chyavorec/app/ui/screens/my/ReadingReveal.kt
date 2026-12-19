package org.chyavorec.app.ui.screens.my

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.flow.first
import org.chyavorec.app.ui.components.START_VISIBLE_FRACTION
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.visibleFraction
import org.chyavorec.app.ui.theme.AppMotion

/*
 * Вълна 35 „stats“: появата на „Моето четене“ — числата се броят нагоре, колоните по месеци се
 * „бродират“ бод по бод. Само при първата поява за сесията (процеса): после — направо крайното
 * състояние, и при връщане, и при превъртане обратно. При намалено движение — веднага крайното.
 * Крайният кадър е същият като неподвижния изглед (същото разположение, същият текст).
 */

/** Изиграна ли е вече една поява в тази сесия. Не е състояние — четенето не прекомпозира. */
internal class RevealOnce {
    @Volatile var played: Boolean = false
        private set

    /** Отбелязва появата като изиграна; `true` — само първия път. */
    fun claim(): Boolean {
        if (played) return false
        played = true
        return true
    }

    /** Само за тестовете: наново „неизиграна“. */
    internal fun reset() {
        played = false
    }
}

/** Появите в „Моето четене“ — по веднъж на процес. */
internal object ReadingRevealSession {
    /** Трите числа (книги тази година, най-дълга поредица). */
    val numbers = RevealOnce()

    /** Колоните от кръстат бод по месеци. */
    val bars = RevealOnce()

    /** Поясът по раздели. */
    val ring = RevealOnce()

    /** Серията на четене (кандилото и броят седмици). */
    val streak = RevealOnce()

    /** Само за тестовете. */
    internal fun resetAll() {
        numbers.reset(); bars.reset(); ring.reset(); streak.reset()
    }
}

/** Времената и изчисленията на появата — чисти функции (тестват се без рисуване). */
internal object ReadingReveal {
    /** Време за един кръстат бод — колкото да се види, че се бродира бод по бод. */
    const val PER_STITCH_MS = 50

    /** Отместването между поредните числа в реда. */
    const val NUMBER_STAGGER_MS = AppMotion.StaggerMs * 3

    /** Броенето на едно число. */
    const val COUNT_MS = AppMotion.StitchMs

    /**
     * Бродирането на [stitches] бода: по [PER_STITCH_MS] на бод, но не по-кратко от
     * [AppMotion.StitchMs] и не по-дълго от два пъти по толкова (много книги — по-бързи бодове).
     */
    fun stitchMs(stitches: Int): Int =
        (stitches.coerceAtLeast(0) * PER_STITCH_MS).coerceIn(AppMotion.StitchMs, 2 * AppMotion.StitchMs)

    /** Цялото време на [count] числа, всяко по [COUNT_MS], с отместване [NUMBER_STAGGER_MS]. */
    fun numbersMs(count: Int): Int = COUNT_MS + NUMBER_STAGGER_MS * (count - 1).coerceAtLeast(0)

    /**
     * Ходът (0–1) на елемент [index] от [count] при общ ход [progress]: всеки започва
     * [stagger] (част от общото време) след предишния и свършва навреме — при 1 всички са 1.
     */
    fun staggered(progress: Float, index: Int, count: Int, stagger: Float): Float {
        if (progress >= 1f) return 1f
        if (progress <= 0f) return 0f
        val steps = (count - 1).coerceAtLeast(0)
        val step = stagger.coerceIn(0f, if (steps == 0) 0f else 1f / steps)
        val span = 1f - step * steps
        if (span <= 0f) return 1f
        return ((progress - index.coerceIn(0, steps) * step) / span).coerceIn(0f, 1f)
    }

    /**
     * Числото, което се вижда при ход [progress] на броенето до [target]: от 0 нагоре, без да
     * прескача крайното — то е само при 1 (тогава текстът е като в неподвижния изглед).
     */
    fun countAt(target: Int, progress: Float): Int {
        val t = target.coerceAtLeast(0)
        return when {
            progress >= 1f -> t
            progress <= 0f -> 0
            else -> (t * progress).toInt().coerceIn(0, t)
        }
    }
}

/**
 * Една поява: ходът ѝ (0–1) и дали елементът вече се вижда. Започва, щом се види
 * ([revealWhenVisible]); при изиграна вече поява или намалено движение е 1 от самото начало.
 */
@Stable
internal class Reveal(initial: Float) {
    internal val anim = Animatable(initial)

    /** Крайното състояние беше още при създаването (изиграна поява или намалено движение). */
    val startedDone: Boolean = initial >= 1f

    internal var inView by mutableStateOf(false)

    /** Ходът — за четене в кадъра или в малък обхват (не прекомпозира целия изглед). */
    val progress: () -> Float = { anim.value }
}

/**
 * Появата [once] с продължителност [durationMs]; тръгва, когато поне [START_VISIBLE_FRACTION]
 * от елемента с [revealWhenVisible] се вижда. Отбелязва се като изиграна още при тръгването —
 * прекъсната (напр. излизане от екрана) не се повтаря.
 */
@Composable
internal fun rememberReveal(once: RevealOnce, durationMs: Int, easing: Easing = LinearEasing): Reveal {
    val reduced = rememberReducedMotion()
    val reveal = remember(once) { Reveal(if (reduced || once.played) 1f else 0f) }
    LaunchedEffect(reveal, reduced) {
        if (reduced) {
            reveal.anim.snapTo(1f)
            return@LaunchedEffect
        }
        if (reveal.anim.value >= 1f) return@LaunchedEffect
        snapshotFlow { reveal.inView }.first { it }
        once.claim()
        reveal.anim.animateTo(1f, tween(durationMillis = durationMs, easing = easing))
    }
    return reveal
}

/** Пуска [reveal], когато елементът се види (превъртян до него, не само композиран). */
internal fun Modifier.revealWhenVisible(reveal: Reveal): Modifier = onGloballyPositioned { c ->
    if (!reveal.inView && visibleFraction(c) >= START_VISIBLE_FRACTION) reveal.inView = true
}

/**
 * Число (или текст с число), което се брои нагоре до [target] при ход [progress]. Мястото и
 * текстът за четеца на екрана са на крайния текст (невидим отдолу) — нищо не подскача, докато
 * цифрите се сменят, и TalkBack чете само крайното. При ход 1 изглежда като обикновен [Text].
 */
@Composable
internal fun CountingText(
    target: Int,
    progress: () -> Float,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    easing: Easing = FastOutSlowInEasing,
    format: @Composable (Int) -> String,
) {
    Box(modifier) {
        Text(format(target), style = style, color = Color.Transparent, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
        val p = progress().coerceIn(0f, 1f)
        val shown = ReadingReveal.countAt(target, if (p >= 1f) 1f else easing.transform(p))
        Text(format(shown), style = style, maxLines = maxLines, overflow = TextOverflow.Ellipsis, modifier = Modifier.clearAndSetSemantics { })
    }
}
