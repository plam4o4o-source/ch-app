package org.chyavorec.app.ui.screens.timeline

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieDynamicProperties
import com.airbnb.lottie.compose.rememberLottieComposition
import org.chyavorec.app.ui.components.LottieColors
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.START_VISIBLE_FRACTION
import org.chyavorec.app.ui.components.rememberLottieThemeProperties
import org.chyavorec.app.ui.components.visibleFraction

/*
 * Вълна 34 „screens“ · лентата на времето: перо изписва годината в медалията, когато тя се покаже
 * (поне [START_VISIBLE_FRACTION] от нея — като при всяка анимация), веднъж за посещение на екрана.
 * Композицията е една за целия списък ([rememberTimelineQuill]); перото се рисува само докато пише
 * (0,8 s), после в медалията остава обикновеният текст. При намалено движение и в неподвижните
 * снимки — направо написаната година.
 */

/** Перото: една разчетена композиция и цветовете на темата — общи за всички медалии. */
@Stable
internal class TimelineQuill(private val result: State<LottieComposition?>, val properties: LottieDynamicProperties) {
    val composition: LottieComposition? get() = result.value
}

/** Перото за списъка или `null` (намалено движение, неподвижен кадър) — тогава годините са написани. */
@Composable
internal fun rememberTimelineQuill(enabled: Boolean): TimelineQuill? {
    if (!enabled) return null
    val spec = LottieSpec.TIMELINE_QUILL
    val result = rememberLottieComposition(LottieCompositionSpec.RawRes(spec.res), cacheKey = spec.cacheKey)
    val properties = rememberLottieThemeProperties(LottieColors.theme())
    return remember(result, properties) { TimelineQuill(result, properties) }
}

/** Темпото на перото — същото като в tools/lottie/generate_lottie.py (timeline_quill). */
internal object QuillTiming {
    /** Цялата анимация: 48 кадъра при 60 fps. */
    const val FRAMES = 48
    const val DURATION_MS = FRAMES * 1000 / 60

    /** Между тези кадри върхът минава от x = 16 до 48 (ширината на годината в медалията 64 dp). */
    const val WRITE_FROM = 6
    const val WRITE_TO = 38

    /** Колко от годината е написано (0–1) при напредък [progress] на анимацията. */
    fun written(progress: Float): Float =
        ((progress * FRAMES - WRITE_FROM) / (WRITE_TO - WRITE_FROM)).coerceIn(0f, 1f)
}

/** Платното на перото: 80 × 64 dp от горния ляв ъгъл на медалията (перото стърчи малко вдясно). */
private val QuillWidth = 80.dp
private val QuillHeight = 64.dp

/** Едно изписване: напредъкът и дали медалията вече се вижда достатъчно, за да започне. */
@Stable
internal class QuillStroke {
    val progress = Animatable(0f)
    var ready by mutableStateOf(false)
}

/**
 * Изписването на годината на реда [rowKey] или `null`, ако вече е написана (или няма перо).
 * Веднъж започнало, довършва се и ако медалията излезе от екрана (трае 0,8 s).
 */
@Composable
internal fun rememberQuillStroke(rowKey: String, quill: TimelineQuill?): QuillStroke? {
    var written by rememberSaveable(rowKey) { mutableStateOf(false) }
    if (quill == null || written) return null
    val stroke = remember { QuillStroke() }
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val go = stroke.ready && lifecycle.isAtLeast(Lifecycle.State.STARTED)
    LaunchedEffect(go) {
        if (!go) return@LaunchedEffect
        stroke.progress.animateTo(1f, tween(QuillTiming.DURATION_MS, easing = LinearEasing))
        written = true
    }
    return stroke
}

/** На медалията: отбелязва кога поне [START_VISIBLE_FRACTION] от нея се вижда (само докато чака). */
internal fun Modifier.quillWatch(stroke: QuillStroke?): Modifier =
    if (stroke == null) this
    else onGloballyPositioned { c -> if (!stroke.ready && visibleFraction(c) >= START_VISIBLE_FRACTION) stroke.ready = true }

/** На текста на годината: показва написаното досега (отляво надясно) — чете напредъка при рисуване. */
internal fun Modifier.inkReveal(stroke: QuillStroke?): Modifier =
    if (stroke == null) this
    else drawWithContent {
        val shown = QuillTiming.written(stroke.progress.value)
        if (shown >= 1f) drawContent() else if (shown > 0f) clipRect(right = size.width * shown) { this@drawWithContent.drawContent() }
    }

/** Перото над медалията, само докато пише. Украса — без семантика (медалията е такава). */
@Composable
internal fun QuillOverlay(stroke: QuillStroke, quill: TimelineQuill) {
    val composition = quill.composition ?: return
    // Само прагът (започнало/свършило) — не всеки кадър на напредъка.
    val writing by remember(stroke) { derivedStateOf { stroke.progress.value.let { it > 0f && it < 1f } } }
    if (!writing) return
    LottieAnimation(
        composition, progress = { stroke.progress.value }, dynamicProperties = quill.properties,
        modifier = Modifier.layout { m, c ->
            val w = QuillWidth.roundToPx()
            val h = QuillHeight.roundToPx()
            val placeable = m.measure(Constraints.fixed(w, h))
            layout(c.maxWidth, c.maxHeight) { placeable.place(0, 0) }
        },
    )
}
