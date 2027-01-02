package org.chyavorec.app.ui.screens.scan

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.chyavorec.app.data.scan.BarcodeScanner
import org.chyavorec.app.data.scan.ScanOutcome

/** Скенерът на Google: затворен, отворен (над приложението) или недостъпен (без Play услуги/модул). */
enum class ScannerState { IDLE, OPEN, UNAVAILABLE }

/**
 * Отварянето на скенера — общо за книгите ([ScanViewModel]) и за проверката на карти. Едно докосване отваря един скенер.
 * Човекът обаче може да остави скенера без отговор: отива в друго приложение и се връща през нашата карта или икона
 * (на Android 8–10 скенерът е отделна задача). Тогава бутонът пак работи ([onShown]), а новият скенер замества стария.
 * Само от главната нишка.
 */
internal class ScannerLauncher(
    private val scanner: BarcodeScanner,
    private val scope: CoroutineScope,
    private val onState: (ScannerState) -> Unit,
    private val onCode: (String) -> Unit,
) {
    private var job: Job? = null
    private var open = false
    /** Екранът е бил скрит, откакто скенерът се отваря. */
    private var covered = false

    /** Отваря скенера над [activity]; докато се отваря — нищо. */
    fun open(activity: Context) {
        if (open) return
        job?.cancel()
        set(ScannerState.OPEN)
        job = scope.launch {
            val outcome = try {
                scanner.scan(activity)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ScanOutcome.Unavailable
            }
            set(if (outcome == ScanOutcome.Unavailable) ScannerState.UNAVAILABLE else ScannerState.IDLE)
            if (outcome is ScanOutcome.Code) onCode(outcome.raw)
        }
    }

    fun onHidden() {
        covered = open
    }

    /** Екранът пак се вижда. При обикновено затваряне отговорът идва в същия миг и важи ([job] не се отменя). */
    fun onShown() {
        if (covered && open) set(ScannerState.IDLE)
        covered = false
    }

    private fun set(state: ScannerState) {
        open = state == ScannerState.OPEN
        onState(state)
    }
}

/**
 * Казва на [launcher] кога екранът се скрива и кога се вижда отново. Докато тече преходът към него, екранът още не е
 * RESUMED: закрит тогава (скенерът се отваря сам с влизането), той не получава ON_PAUSE, а само ON_STOP.
 */
@Composable
internal fun ScannerLifecycle(launcher: ScannerLauncher) {
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { launcher.onHidden() }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { launcher.onHidden() }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { launcher.onShown() }
}
