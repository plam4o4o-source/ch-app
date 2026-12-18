package org.chyavorec.app.ui.components

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay
import org.chyavorec.app.ui.theme.LocalExtendedColors

/*
 * Вълна 33 „actions“: анимациите на действията — рамката на скенера (лъчът и „щракването“ при
 * разчетен код) и цветовете за успех. Книгата на рафта, пликът и снимката в проявителя са
 * обикновени [AppLottie] на местата си (снекбарът, изпратеното заявление, „Дари спомен“, галерията).
 */

/** Цветовете на темата, но акцентът е зеленото „успех“ (рамката на скенера при разчетен код). */
@Composable
fun successLottieColors(): LottieColors = LottieColors.theme().copy(accent = LocalExtendedColors.current.ok)

/** Какво показва рамката на скенера ([ScanFrameAnimation]). */
enum class ScanFrameState {
    /** Екранът под скенера: лъчът минава веднъж при показването, после рамката е спокойна. */
    IDLE,

    /** Скенерът се отваря (или модулът му се изтегля): лъчът минава отново и отново. */
    WAITING,

    /** Кодът е разчетен и книгата е намерена: рамката „щраква“ и светва в цвета на успеха. */
    SUCCESS,

    /** Скенерът не е достъпен: само спокойната рамка. */
    OFF,
}

/** През колко време тръгва нов лъч, докато скенерът се отваря (анимацията е 1,2 s + кратка пауза). */
internal const val SCAN_SWEEP_PERIOD_MS = 1_400L

/**
 * Рамката на скенера с баркода (Lottie). Лъчът е единственото повтарящо се движение в
 * приложението — само докато скенерът се отваря ([ScanFrameState.WAITING]); при намалено
 * движение — спокойната рамка. Повторенията вървят по кадрите за безкрайни анимации
 * (withInfiniteAnimationFrameNanos): спират, когато прозорецът не се рисува, а в тестовете не
 * държат часовника буден. Декоративна — какво става, казва текстът до нея.
 */
@Composable
fun ScanFrameAnimation(
    state: ScanFrameState,
    modifier: Modifier = Modifier,
    stillProgress: Float? = null,
    fallback: @Composable () -> Unit = {},
) {
    if (state == ScanFrameState.SUCCESS) {
        AppLottie(LottieSpec.BARCODE_SUCCESS, modifier, colors = successLottieColors(), stillProgress = stillProgress, fallback = fallback)
        return
    }
    val reduced = rememberReducedMotion()
    var sweep by remember { mutableIntStateOf(0) }
    if (state == ScanFrameState.WAITING && !reduced && stillProgress == null) {
        LaunchedEffect(Unit) {
            while (true) {
                delay(SCAN_SWEEP_PERIOD_MS)
                withInfiniteAnimationFrameNanos { }
                sweep++
            }
        }
    }
    AppLottie(
        LottieSpec.BARCODE_SWEEP, modifier, play = if (state == ScanFrameState.OFF) null else sweep,
        stillProgress = stillProgress, fallback = fallback,
    )
}
