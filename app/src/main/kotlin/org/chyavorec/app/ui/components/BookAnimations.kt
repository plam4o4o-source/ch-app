package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/*
 * Вълна 34 · книгите: червейчето книгояд — второто талисманче на библиотеката до совата
 * (LIBRARY_OWL). Наднича от книга до препоръките („За теб“ и витрините с препоръка на „Начало“,
 * „Подобни книги“ в историята, „Предложение“ в „Изненадай ме“). Декоративно (TalkBack чете
 * заглавието до него), веднъж при появата, при намалено движение — направо спокойният кадър.
 * Заявената книга (HOLD_PLACED) и удълженият срок (RENEW_CLOCK) са в снекбарите на екраните си.
 */

/** Колко след първия кадър на екрана чака червейчето — без Lottie в първия кадър и при прехода. */
const val BOOKWORM_DELAY_MS = 300L

/** Размерът на червейчето до заглавие на раздел (рисунката е 80 : 72). */
val BookwormSize = 56.dp
private val BookwormHeight = 50.dp

/**
 * Червейчето книгояд. Нищо не се чете до първия кадър + [BOOKWORM_DELAY_MS] (като
 * [LoadingMapleLeaf]); после — [AppLottie] (тръгва, когато поне 60 % се вижда). [stillProgress] —
 * един кадър веднага (снимките в тестовете).
 */
@Composable
fun BookwormMascot(modifier: Modifier = Modifier, colors: LottieColors = LottieColors.theme(), stillProgress: Float? = null) {
    var show by remember { mutableStateOf(stillProgress != null) }
    if (!show) {
        LaunchedEffect(Unit) {
            withFrameNanos { }
            delay(BOOKWORM_DELAY_MS)
            show = true
        }
    }
    Box(modifier) {
        if (show) AppLottie(LottieSpec.BOOKWORM, Modifier.matchParentSize(), colors = colors, stillProgress = stillProgress)
    }
}

/**
 * Заглавка на раздел с препоръки ([SectionHeader]) и червейчето вдясно — на мястото на бутона:
 * върху реда, без да го прави по-висок (заглавието се пренася преди него, не под него).
 * [modifier] — отстъпите на заглавката (както при [SectionHeader]).
 */
@Composable
fun BookwormSectionHeader(title: String, modifier: Modifier = Modifier, label: String? = null, stillProgress: Float? = null) {
    Box(modifier) {
        SectionHeader(title, Modifier.padding(end = BookwormSize + 8.dp), label = label)
        BookwormMascot(
            Modifier.align(Alignment.BottomEnd).padding(end = ScreenGutter - 4.dp).riseAbove().size(BookwormSize, BookwormHeight),
            stillProgress = stillProgress,
        )
    }
}

/**
 * Рисува съдържанието с естествения му размер, но за подредбата е с височина 0 — излиза нагоре от
 * мястото си (долният му ръб е там, където е поставено), без да прави реда по-висок.
 */
internal fun Modifier.riseAbove(): Modifier = layout { measurable, constraints ->
    val p = measurable.measure(Constraints(maxWidth = constraints.maxWidth))
    layout(p.width, 0) { p.place(0, -p.height) }
}
