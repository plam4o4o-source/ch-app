package org.chyavorec.app

import androidx.activity.FullyDrawnReporter
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Изчакването на първия екран за работата при старт, която не му трябва (ChitalishteApp.onUiStart).
 * [await] свършва:
 * - [SETTLE_MS] след пълното показване (reportFullyDrawn) — първите кадри и останалото съдържание на
 *   „Начало“ са минали;
 * - веднага, щом приложението се скрие — и бързото затваряне не оставя работата за „следващия път“;
 * - най-късно [MAX_WAIT_MS] + [SETTLE_MS] след старта: екран, отворен от известие или връзка, не съобщава за
 *   пълно показване, а „Начало“ без връзка може да го забави.
 */
internal class FirstScreenGate {
    private val drawn = CompletableDeferred<Unit>()
    private val hidden = CompletableDeferred<Unit>()

    /** От главната нишка: [reporter] — на активността, [app] — на процеса (ON_STOP: скрито). */
    fun watch(reporter: FullyDrawnReporter, app: Lifecycle) {
        reporter.addOnReportDrawnListener { drawn.complete(Unit) }
        app.addObserver(object : DefaultLifecycleObserver {
            override fun onStop(owner: LifecycleOwner) {
                hidden.complete(Unit)
                drawn.complete(Unit)
                owner.lifecycle.removeObserver(this)
            }
        })
    }

    suspend fun await() {
        withTimeoutOrNull(MAX_WAIT_MS) { drawn.await() }
        withTimeoutOrNull(SETTLE_MS) { hidden.await() }
    }

    companion object {
        const val MAX_WAIT_MS = 5_000L
        const val SETTLE_MS = 1_000L
    }
}
