package org.chyavorec.app.ui.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Плъзгане настрани по карта с [androidx.compose.foundation.clickable] не я отваря: без нищо, което се
 * превърта настрани, плъзгането свършва в картата и минава за докосване. Когато картите са две, плъзгането
 * ги разменя (портфейлът в „Моето“) — с една то просто не прави нищо. Поставя се преди `clickable`.
 */
@Composable
fun Modifier.swipeIsNotATap(): Modifier = draggable(rememberDraggableState { }, Orientation.Horizontal)

/**
 * След задържане вдигането на пръста не натиска съдържанието. TooltipBox спира само първото движение след
 * задържането, а истинският пръст (и `input swipe` на място) праща още — тогава вдигането натискаше бутона.
 */
fun Modifier.holdIsNotATap(enabled: Boolean = true): Modifier = if (!enabled) this else pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        try {
            withTimeout(viewConfiguration.longPressTimeoutMillis) { waitForUpOrCancellation(PointerEventPass.Initial) }
        } catch (_: PointerEventTimeoutCancellationException) {
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                event.changes.forEach { it.consume() }
            } while (event.changes.any { it.pressed })
        }
    }
}
