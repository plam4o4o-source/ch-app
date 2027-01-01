package org.chyavorec.app.ui.screens.my

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.data.local.KeptDiary
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.core.Synced
import org.chyavorec.core.logFailure
import org.chyavorec.data.repository.AuthState
import org.chyavorec.data.repository.CapabilitiesStatus
import org.chyavorec.data.repository.CapabilitiesTracker
import org.chyavorec.data.repository.SelfCardSave
import org.chyavorec.domain.model.ReaderProfile
import org.chyavorec.domain.model.SelfDeclaredCard
import org.chyavorec.domain.model.ServiceCapabilities

/**
 * Общо състояние на „Моето“: вход, възможности на сървъра, ръчна карта, профил.
 *
 * Самият профил е общ за приложението ([org.chyavorec.data.repository.ProfileRepository.state]) —
 * „Моето“, картата (и на цял екран) и „Профил“ го споделят, вместо всеки екран да го тегли;
 * тук е само състоянието на зареждането за този екран.
 */
class AccountViewModel(private val c: AppContainer) : ViewModel() {
    val authState: StateFlow<AuthState> = c.authRepository.state
    val selfCard: StateFlow<SelfDeclaredCard?> = c.selfCardRepository.card
    val isDemo: Boolean = c.readerServices.isDemo

    private val capsTracker = CapabilitiesTracker(c.authRepository)
    /** Известно ли е дали входът е включен — или връзката/сървърът не са отговорили (тогава „Опитай отново“). */
    val capabilitiesStatus: StateFlow<CapabilitiesStatus> = capsTracker.status
    /** Известните възможности; `null` — още се питат или питането не е успяло ([capabilitiesStatus]). */
    val capabilities: StateFlow<ServiceCapabilities?> = capsTracker.status.knownCaps(viewModelScope)

    /** С каква грешка е приключил последният опит за профила на този екран (`null` = без грешка/тече). */
    private val _loadError = MutableStateFlow<AppError?>(null)

    val profile: StateFlow<ScreenState<ReaderProfile>> =
        combine(c.profileRepository.state, _loadError, authState) { p, e, a -> profileState(p, e, a) }
            .stateIn(
                viewModelScope, SharingStarted.Eagerly,
                // Вече зареден (от друг екран) профил се вижда веднага, без „Зареждане…“.
                profileState(c.profileRepository.state.value, null, authState.value),
            )

    init {
        // Възможностите идват от мрежата — отделно, за да не чака профилът бавната връзка.
        viewModelScope.launch { capsTracker.refresh() }
        viewModelScope.launch {
            c.authRepository.restore()
            c.selfCardRepository.load()
            // Профилът следва входа: зарежда се и при нов вход (не само при старт).
            // Cache-first: от паметта/кеша веднага, от мрежата — само ако е по-стар от 12 часа.
            authState.collect { s ->
                if (s is AuthState.SignedIn) {
                    loadProfile()
                } else {
                    _loadError.value = null
                }
            }
        }
    }

    /**
     * Повторно питане за възможностите: след неуспех (без връзка — „Опитай отново“, връщане
     * на връзката, ново показване на „Моето“) или ако входът още не е включен. Ако питане
     * вече тече или входът е известен като включен — нищо не прави.
     */
    fun refreshCapabilities() {
        viewModelScope.launch { capsTracker.refresh() }
    }

    /** [force] = true — от мрежата независимо от свежестта на кеша. */
    fun loadProfile(force: Boolean = false) = viewModelScope.launch {
        refreshCapabilities()
        _loadError.value = null
        // Кешираният профил (може и остарял) се показва веднага, докато тече опресняването.
        c.profileRepository.cachedProfile()
        val r = c.profileRepository.profile(force)
        _loadError.value = (r as? Outcome.Failure)?.error
    }

    /**
     * „Изход“ от потвърждението. [keepDiary] — читателят е махнал отметката „Изтрий и бележките
     * от читателския дневник“: дневникът остава на телефона (AppContainer.signOut). Започнат, изходът
     * стига докрай, дори екранът да бъде затворен веднага след натискането.
     */
    fun logout(keepDiary: Boolean = false) = viewModelScope.launch {
        withContext(NonCancellable) {
            c.signOut(keepDiary)
            runCatching { c.settings.clearPersonal() }.logFailure("signout.settings")
            // Изход — значи е имало вход: „картата се издава“ няма да се покаже при следващия.
            runCatching { c.settings.markCardIssueSeenIfReturning(signedIn = true) }
            _loadError.value = null
        }
    }

    /** Има ли в читателския дневник оценка или бележка — тогава изходът пита дали да ги изтрие. */
    suspend fun diaryHasEntries(): Boolean =
        runCatching { KeptDiary.hasEntries(c.database.readingDiary().all()) }.getOrDefault(false)

    fun saveSelfCard(number: String, name: String, onResult: (SelfCardSave) -> Unit) = viewModelScope.launch {
        onResult(c.selfCardRepository.save(number, name))
    }

    fun removeSelfCard() = viewModelScope.launch { c.selfCardRepository.clear() }

    val deletion = MutableStateFlow<Outcome<Unit>?>(null)
    fun requestDeletion() = viewModelScope.launch { deletion.value = c.profileRepository.requestAccountDeletion() }

    private companion object {
        fun profileState(p: Synced<ReaderProfile>?, error: AppError?, a: AuthState): ScreenState<ReaderProfile> = when {
            a !is AuthState.SignedIn -> ScreenState(loading = false)
            // Още няма профил: зарежда се (и преди първия опит), освен ако опитът е завършил с грешка.
            p == null -> if (error != null) ScreenState(loading = false, error = error) else ScreenState(loading = true)
            else -> ScreenState(
                data = p.data,
                loading = false,
                syncedAt = p.syncedAt,
                fromCache = p.fromCache && (p.refreshError != null || error != null),
                refreshError = p.refreshError ?: error,
            )
        }
    }
}
