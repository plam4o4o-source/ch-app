package org.chyavorec.app.ui.screens.my

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.core.AppError
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.Membership

class MembershipViewModel(private val c: AppContainer) : ViewModel() {
    private val _state = MutableStateFlow(ScreenState<Membership>())
    val state: StateFlow<ScreenState<Membership>> = _state.asStateFlow()
    val isDemo = c.readerServices.isDemo

    init {
        // Следва входа: зарежда при вход (и при нов вход), изчиства при изход.
        viewModelScope.launch {
            if (c.authRepository.state.value is AuthState.Unknown) c.authRepository.restore()
            c.authRepository.state.collect { s ->
                if (s is AuthState.SignedIn) {
                    if (_state.value.data == null) load(force = false)
                } else if (s !is AuthState.Unknown) { // изход или временно нечетима сесия
                    _state.value = ScreenState(loading = false, error = AppError.Unauthorized)
                }
            }
        }
    }

    /** Дръпване за опресняване / „Опитай пак“ — винаги от мрежата. */
    fun refresh() = load(force = true)

    /** Cache-first: кешът веднага, от мрежата — само ако е по-стар от 6 часа (или при [force]). */
    private fun load(force: Boolean) = viewModelScope.launch {
        if (force) {
            _state.update { it.startRefresh() }
        } else if (_state.value.data == null) {
            val cached = c.membershipRepository.cached()
            _state.update { cur ->
                when {
                    cur.data != null -> cur
                    cached != null -> cached.asQuietState()
                    else -> cur.startRefresh()
                }
            }
        }
        val r = c.membershipRepository.membership(force)
        _state.update { it.with(r) }
    }
}
