package org.chyavorec.app.ui.screens.catalog

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.LimitFontScale
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.FolkTokens
import org.chyavorec.app.ui.theme.SofiaSans
import org.chyavorec.data.catalog.CatalogLetter
import org.chyavorec.data.catalog.CatalogTitles
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Ширината на показалеца вдясно (списъкът се отдръпва с толкова). */
internal val ScrubberWidth = 30.dp

/** Буквите, изписани на показалеца: българската азбука без Ъ и Ь (с тях не започват заглавия). */
private const val SCRUBBER_ALPHABET = "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЮЯ"

/** Буквите на показалеца: „#“ (цифри, латиница, кавички), ако има такива заглавия, и азбуката. */
internal fun scrubberLetters(letters: List<CatalogLetter>): List<Char> =
    (if (letters.any { it.letter == CatalogTitles.OTHER }) listOf(CatalogTitles.OTHER) else emptyList()) + SCRUBBER_ALPHABET.toList()

private fun letterRank(c: Char): Int = if (c == CatalogTitles.OTHER) -1 else CatalogTitles.ALPHABET.indexOf(c)

/**
 * Мястото за буква [c] от показалеца: първото заглавие с нея; без такива — първото със следващата
 * налична буква (както в телефонния указател); след последната — последната налична.
 */
internal fun scrubberTarget(letters: List<CatalogLetter>, c: Char): Int? {
    if (letters.isEmpty()) return null
    val rank = letterRank(c)
    return (letters.filter { letterRank(it.letter) >= rank }.minByOrNull { letterRank(it.letter) } ?: letters.maxBy { letterRank(it.letter) }).position
}

/** Буквата на заглавието на място [title] в списъка (последната буква, започнала до него). */
internal fun letterAt(letters: List<CatalogLetter>, title: Int): Char? =
    letters.filter { it.position <= title }.maxByOrNull { it.position }?.letter

/**
 * Азбучният показалец вдясно от списъка (като в телефонния указател): докосване или плъзгане по
 * буквите прескача до първото заглавие с буквата — местата идват от търсачката (за целия списък,
 * не само за прочетените страници; [onJump] дочита до мястото). Докато пръстът е върху него — едра
 * буква в балонче вляво от пръста и лек тик при всяка нова буква; текущата буква (най-горното
 * видимо заглавие) е отбелязана. С намалено движение балончето се появява без избледняване.
 * TalkBack: един елемент „Азбучен показалец“ със стойност текущата буква — плъзгане нагоре/надолу
 * (или клавишите за сила на звука) минава към следващата/предишната буква.
 */
@Composable
internal fun AlphabetScrubber(
    letters: List<CatalogLetter>,
    listState: LazyListState,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val display = remember(letters) { scrubberLetters(letters) }
    val present = remember(letters) { letters.mapTo(HashSet()) { it.letter } }
    val currentLetters by rememberUpdatedState(letters)
    val currentJump by rememberUpdatedState(onJump)
    val reduced = rememberReducedMotion()
    val haptic = LocalHapticFeedback.current
    /** Буквата под пръста (място в [display]) — докато е натиснат. */
    var touched by remember { mutableStateOf<Int?>(null) }
    var touchY by remember { mutableFloatStateOf(0f) }
    // Заглавието най-горе (редът 0 е броят резултати).
    val current by remember(letters, listState) {
        derivedStateOf { letterAt(letters, (listState.firstVisibleItemIndex - 1).coerceAtLeast(0)) }
    }
    val highlighted = touched?.let { display.getOrNull(it) } ?: current
    val other = stringResource(R.string.catalog_letters_other)
    val description = stringResource(R.string.catalog_letters)
    fun label(c: Char?): String = when (c) {
        null -> ""
        CatalogTitles.OTHER -> other
        else -> c.toString()
    }
    fun jump(i: Int) {
        scrubberTarget(currentLetters, display[i])?.let { currentJump(it) }
    }
    val bubbleAlpha by animateFloatAsState(
        if (touched != null) 1f else 0f, if (reduced) snap() else tween(AppMotion.QuickMs), label = "scrub-bubble",
    )
    val n = display.size
    val selectedIndex = highlighted?.let { display.indexOf(it) } ?: -1
    val c = MaterialTheme.colorScheme
    BoxWithConstraints(
        modifier.fillMaxHeight().width(ScrubberWidth)
            .clearAndSetSemantics {
                contentDescription = description
                stateDescription = label(current)
                progressBarRangeInfo = ProgressBarRangeInfo(selectedIndex.coerceAtLeast(0).toFloat(), 0f..(n - 1).toFloat(), steps = (n - 2).coerceAtLeast(0))
                setProgress { v ->
                    jump(v.roundToInt().coerceIn(0, n - 1))
                    true
                }
            },
    ) {
        val d = LocalDensity.current
        val padPx = with(d) { 6.dp.toPx() }
        val trackPx = (constraints.maxHeight - 2 * padPx).coerceAtLeast(1f)
        // Буквите не растат над 1.3× (иначе не се събират); при ниска височина — всяка k-та (останалите се стигат с плъзгане).
        val fontScale = d.fontScale.coerceAtMost(LETTER_MAX_FONT_SCALE)
        val linePx = maxOf(LETTER_SIZE.value * fontScale * 1.25f, LETTER_MIN_SLOT) * d.density
        val every = ceil(n * linePx / trackPx).toInt().coerceAtLeast(1)
        Box(
            Modifier.fillMaxSize()
                .padding(horizontal = 3.dp)
                .background(c.surfaceContainerHigh.copy(alpha = 0.92f), CircleShape)
                .systemGestureExclusion()
                .pointerInput(display, trackPx) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        fun at(y: Float) {
                            val i = ((y - padPx) / trackPx * n).toInt().coerceIn(0, n - 1)
                            touchY = y
                            if (i != touched) {
                                touched = i
                                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                jump(i)
                            }
                        }
                        // И при прекъснат жест (нови резултати или друга височина под пръста) буквата не остава да виси.
                        try {
                            at(down.position.y)
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                change.consume()
                                at(change.position.y)
                            }
                        } finally {
                            touched = null
                        }
                    }
                },
        ) {
            LimitFontScale(LETTER_MAX_FONT_SCALE) {
                Layout(
                    content = {
                        display.forEachIndexed { i, letter ->
                            if (i % every != 0 && i != selectedIndex) return@forEachIndexed
                            val selected = i == selectedIndex && highlighted != null
                            Box(
                                Modifier.size(18.dp).then(if (selected) Modifier.background(c.primary, CircleShape) else Modifier),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    letter.toString(),
                                    style = TextStyle(fontFamily = SofiaSans, fontWeight = FontWeight.SemiBold, fontSize = LETTER_SIZE),
                                    color = when {
                                        selected -> c.onPrimary
                                        letter in present -> c.onSurface
                                        else -> c.onSurfaceVariant.copy(alpha = 0.45f)
                                    },
                                    maxLines = 1,
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                ) { measurables, constraints ->
                    val shown = display.indices.filter { it % every == 0 || it == selectedIndex }
                    val placeables = measurables.map { it.measure(Constraints()) }
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeables.forEachIndexed { k, p ->
                            val i = shown[k]
                            // Всяка буква — в средата на своя дял от пътеката (там, където я хваща и пръстът).
                            val y = padPx + (i + 0.5f) * trackPx / n - p.height / 2f
                            p.place((constraints.maxWidth - p.width) / 2, y.roundToInt())
                        }
                    }
                }
            }
        }
        // Балончето с буквата — вляво от показалеца, срещу пръста (над редовете на списъка).
        if (bubbleAlpha > 0f) {
            val letter = touched?.let { display[it] }
            val bubble = with(d) { BUBBLE.roundToPx() }
            val gap = with(d) { 10.dp.roundToPx() }
            Box(
                Modifier
                    .layout { measurable, _ ->
                        val p = measurable.measure(Constraints.fixed(bubble, bubble))
                        layout(0, 0) {
                            val y = (touchY - bubble / 2f).roundToInt().coerceIn(0, (constraints.maxHeight - bubble).coerceAtLeast(0))
                            p.place(-bubble - gap, y)
                        }
                    }
                    .graphicsLayer { alpha = bubbleAlpha }
                    .shadow(6.dp, FolkTokens.SmallShape)
                    .background(c.primary, FolkTokens.SmallShape)
                    .border(FolkTokens.goldBorder(), FolkTokens.SmallShape),
                contentAlignment = Alignment.Center,
            ) {
                if (letter != null) {
                    LimitFontScale(1f) {
                        Text(
                            letter.toString(),
                            style = TextStyle(fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 40.sp),
                            color = c.onPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private val LETTER_SIZE = 11.sp
private const val LETTER_MAX_FONT_SCALE = 1.3f
/** Най-малко място за една буква (dp) — по-плътно не се изписват всички. */
private const val LETTER_MIN_SLOT = 15f
private val BUBBLE = 64.dp
