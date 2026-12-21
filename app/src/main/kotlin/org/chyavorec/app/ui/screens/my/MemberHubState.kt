package org.chyavorec.app.ui.screens.my

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.data.members.MemberCard
import org.chyavorec.data.members.MemberCardData
import org.chyavorec.data.members.MemberDues

/*
 * Какво знае „Моето“ за читалището (вълна 37): дали има вход в членската карта, запазената карта и
 * вносът (от шифрования кеш на хранилището — само четене) и дали на телефона има проверяващ.
 * Членската карта и вносът се теглят от екрана на картата; тук — само веднъж, ако още ги няма в
 * кеша (входът е бил без връзка), колкото да не стои празното място вместо картата.
 */

/** Състоянието на читалището в „Моето“. [ready] — сесиите са прочетени (до тогава нищо не се решава). */
@Immutable
data class MemberHubUi(
    val ready: Boolean = false,
    /** Влязъл член на читалището (отделен вход от читателския). */
    val signedIn: Boolean = false,
    /** Запазената карта (`null` — още не е заредена: на мястото ѝ е заместител със същия размер). */
    val card: MemberCard? = null,
    val dues: MemberDues? = null,
    /** Служител с достъп до „Проверка на членска карта“. */
    val verifier: Boolean = false,
) {
    /** Вносът за текущата година (по данните на моста) още не е платен. */
    val duesUnpaid: Boolean get() = signedIn && (dues?.let { !it.currentYearPaid } ?: card?.let { !it.duesPaid } ?: false)
}

class MemberHubViewModel(c: AppContainer) : ViewModel() {
    private val members = c.memberCardRepository
    private val verifiers = c.memberVerifierRepository
    private val ready = MutableStateFlow(false)
    private val data = MutableStateFlow<MemberCardData?>(null)
    /** Картата е поискана веднъж от моста (когато я няма в кеша) — не при всяко връщане в „Моето“. */
    private var fetched = false

    val ui: StateFlow<MemberHubUi> = combine(ready, members.session, verifiers.session, data) { r, member, verifier, d ->
        MemberHubUi(
            ready = r,
            signedIn = member != null,
            card = d?.card.takeIf { member != null },
            dues = d?.dues.takeIf { member != null },
            verifier = verifier != null,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MemberHubUi())

    init {
        viewModelScope.launch {
            runCatching { members.ensureLoaded() }
            runCatching { verifiers.ensureLoaded() }
            ready.value = true
            // Вход или изход (и от друг екран) — запазените данни наново.
            members.session.collect { load() }
        }
    }

    /** При връщане в „Моето“ — картата и вносът може да са опреснени от екрана на картата. */
    fun reload() {
        if (!ready.value) return
        viewModelScope.launch { load() }
    }

    private suspend fun load() {
        if (members.session.value == null) {
            data.value = null
            return
        }
        val cached = runCatching { members.cached() }.getOrNull()
        data.value = cached
        if (cached?.card == null && !fetched) {
            fetched = true
            runCatching {
                members.card()
                members.dues()
            }
            if (members.session.value != null) data.value = runCatching { members.cached() }.getOrNull()
        }
    }
}

/** Състоянието на читалището за „Моето“ — опреснява се при всяко връщане към екрана. */
@Composable
internal fun rememberMemberHub(): MemberHubUi {
    val vm = appViewModel(key = "member-hub") { MemberHubViewModel(it) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.reload() }
    val ui by vm.ui.collectAsStateWithLifecycle()
    return ui
}
