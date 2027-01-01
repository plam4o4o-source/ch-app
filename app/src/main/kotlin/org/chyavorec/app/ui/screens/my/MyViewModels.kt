package org.chyavorec.app.ui.screens.my

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.core.Synced
import org.chyavorec.data.repository.CapabilitiesStatus
import org.chyavorec.domain.model.ServiceCapabilities

/**
 * Кешът веднага (cache-first), без лента „няма връзка“ и без индикатор: опресняването
 * тече тихо във фон и ако не успее, резултатът ([ScreenState.with]) показва причината.
 */
internal fun <T> Synced<T>.asQuietState(): ScreenState<T> = ScreenState(data = data, loading = false, syncedAt = syncedAt)

/** Само известните възможности (`null` — още се питат или без връзка) за екраните, на които стига „да/не“. */
internal fun StateFlow<CapabilitiesStatus>.knownCaps(scope: CoroutineScope): StateFlow<ServiceCapabilities?> =
    map { (it as? CapabilitiesStatus.Known)?.caps }
        .stateIn(scope, SharingStarted.Eagerly, (value as? CapabilitiesStatus.Known)?.caps)
