package org.chyavorec.app.ui.screens.my

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.domain.model.DueProgress
import java.time.LocalDate

/*
 * Вълна 42 „hub“: вълнистата лента на Material 3 — за срока на заета книга (картата „Днес“ и редовете в
 * „Моите книги“) и за целта за годината. Лентата само рисува това, което е казано с думи до нея.
 */

/**
 * Вълниста лента, запълнена до [fraction] (0..1) в [color]. При първото показване се запълва и вълната
 * тече [WAVE_RUN_MS] ms, после застава — в покой нищо не се движи и не се преначертава. При намалено
 * движение — направо на мястото си. Пълната лента е права. [still] — за снимките: каква част от
 * запълването е минала (без движение).
 */
@Composable
internal fun WaveProgress(fraction: Float, color: Color, modifier: Modifier = Modifier, still: Float? = null) {
    val target = fraction.coerceIn(0f, 1f)
    val calm = rememberReducedMotion() || still != null
    var played by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (calm || played) target else 0f) }
    val moving = rememberWaveMoving(enabled = !calm && !played)
    LaunchedEffect(target, calm) {
        if (calm) progress.snapTo(target) else progress.animateTo(target, tween(AppMotion.StitchMs, easing = AppMotion.StandardEasing))
        played = true
    }
    val drawn = remember(still) { { progress.value * (still ?: 1f) } }
    LinearWavyProgressIndicator(
        progress = drawn,
        modifier = modifier.fillMaxWidth(),
        color = color,
        trackColor = color.copy(alpha = TRACK_ALPHA),
        amplitude = WaveAmplitude,
        waveSpeed = if (moving) WavyProgressIndicatorDefaults.LinearDeterminateWavelength else 0.dp,
    )
}

/** Тече ли вълната: `true` само първите [WAVE_RUN_MS] ms от показването (и никога при ![enabled]). */
@Composable
internal fun rememberWaveMoving(enabled: Boolean): Boolean {
    var moving by remember { mutableStateOf(enabled) }
    LaunchedEffect(Unit) {
        if (moving) {
            delay(WAVE_RUN_MS)
            moving = false
        }
    }
    return moving && enabled
}

/** Цяло число дължини на вълната (по една в секунда) — спира там, откъдето е тръгнала, без скок. */
internal const val WAVE_RUN_MS = 2_000L

/** Бледата следа под вълната — същият цвят, за да е ясно, че е една лента (в края ѝ има плътна точка). */
private const val TRACK_ALPHA = 0.28f

/** Вълна през целия път; съвсем кратката и пълната лента са прави. */
private val WaveAmplitude: (Float) -> Float = { p -> if (p <= 0.02f || p >= 1f) 0f else 1f }

/**
 * Срокът на заета книга: колко от дните между [borrowedOn] и [dueOn] са минали, в цвета на състоянието
 * ([color]). В деня на срока и при просрочие — пълна и права. Без дата на заемане — нищо. Само рисунка:
 * дните („остават 4 дни“, „просрочена с 5 дни“) и датите са с думи до нея.
 */
@Composable
internal fun DueWave(borrowedOn: LocalDate?, dueOn: LocalDate?, today: LocalDate, color: Color, modifier: Modifier = Modifier) {
    val elapsed = remember(borrowedOn, dueOn, today) { DueProgress.elapsed(borrowedOn, dueOn, today) } ?: return
    Box(modifier.fillMaxWidth().clearAndSetSemantics { }) { WaveProgress(elapsed, color) }
}
