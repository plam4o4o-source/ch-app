package org.chyavorec.app

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Несрочната работа при старт (планирането в WorkManager, почистването на сваленото, уиджетът)
 * чака, докато първият кадър на интерфейса е нарисуван: при студен старт процесорът е зает
 * докрай (класове, първата композиция, рисуването), а тази работа не е нужна за първия екран.
 *
 * - Стартира ли интерфейс ([uiStarting], от MainActivity) до [uiStartWaitMs] — чака се
 *   първият кадър ([firstFrameShown]), но най-много [firstFrameWaitMs].
 * - Не стартира ли (фонова задача, приемник) — работата тръгва след [uiStartWaitMs].
 * - След първия кадър (и при всяко следващо отваряне в същия процес) — веднага.
 */
class StartupGate(
    private val uiStartWaitMs: Long = UI_START_WAIT_MS,
    private val firstFrameWaitMs: Long = FIRST_FRAME_WAIT_MS,
) {
    private val ui = CompletableDeferred<Unit>()
    private val shown = CompletableDeferred<Unit>()

    /** Стартира интерфейс (MainActivity.onCreate). */
    fun uiStarting() {
        ui.complete(Unit)
    }

    /** Първият кадър със съдържание е нарисуван. */
    fun firstFrameShown() {
        ui.complete(Unit)
        shown.complete(Unit)
    }

    val isOpen: Boolean get() = shown.isCompleted

    /** Изчаква началото (виж класа); не хвърля, освен при отмяна. */
    suspend fun await() {
        if (shown.isCompleted) return
        withTimeoutOrNull(uiStartWaitMs) { ui.await() } ?: return
        withTimeoutOrNull(firstFrameWaitMs) { shown.await() }
    }

    companion object {
        /** Колко се чака MainActivity след Application.onCreate (стартът на интерфейс е до ~0,5 s). */
        const val UI_START_WAIT_MS = 1_500L
        /** Горна граница за първия кадър (на бавен телефон и емулатор студеният старт е 2–3 s). */
        const val FIRST_FRAME_WAIT_MS = 6_000L
    }
}
