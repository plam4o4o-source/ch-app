package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.data.local.KeptDiary
import org.chyavorec.app.data.security.SavedLogin
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.app.ui.components.limitedInput
import org.chyavorec.core.AppError
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.Outcome
import org.chyavorec.core.Synced
import org.chyavorec.core.logFailure
import org.chyavorec.data.repository.AuthState
import org.chyavorec.data.repository.RenewAllLoans
import org.chyavorec.data.repository.CapabilitiesStatus
import org.chyavorec.data.repository.CapabilitiesTracker
import org.chyavorec.data.repository.SelfCardSave
import org.chyavorec.domain.model.Contacts
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.Membership
import org.chyavorec.domain.model.ReaderProfile
import org.chyavorec.domain.model.ReturnStamps
import org.chyavorec.domain.model.SelfDeclaredCard
import org.chyavorec.domain.model.ServiceCapabilities

/**
 * Кешът веднага (cache-first), без лента „няма връзка“ и без индикатор: опресняването
 * тече тихо във фон и ако не успее, резултатът ([ScreenState.with]) показва причината.
 */
internal fun <T> Synced<T>.asQuietState(): ScreenState<T> = ScreenState(data = data, loading = false, syncedAt = syncedAt)

/** Само известните възможности (`null` — още се питат или без връзка) за екраните, на които стига „да/не“. */
private fun StateFlow<CapabilitiesStatus>.knownCaps(scope: CoroutineScope): StateFlow<ServiceCapabilities?> =
    map { (it as? CapabilitiesStatus.Known)?.caps }
        .stateIn(scope, SharingStarted.Eagerly, (value as? CapabilitiesStatus.Known)?.caps)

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

data class LoginUi(
    val remember: Boolean = true,
    val submitting: Boolean = false,
    val error: AppError? = null,
    val success: Boolean = false,
    val resetSent: Boolean = false,
    /** Входът е временно заключен до този момент (епоха, ms); 0 — не е заключен. */
    val lockedUntilMillis: Long = 0,
    /** Колко опита остават до блокиране — след всеки неуспешен (без неуспешни — `null`, без предупреждение). */
    val attemptsLeft: Int? = null,
    /** Първият успешен вход на телефона — картата „се издава“ (CARD_ISSUE), веднъж завинаги. */
    val firstIssue: Boolean = false,
)

class LoginViewModel(private val c: AppContainer) : ViewModel() {
    private val _ui = MutableStateFlow(LoginUi())
    val ui: StateFlow<LoginUi> = _ui.asStateFlow()
    private val capsTracker = CapabilitiesTracker(c.authRepository)
    /** Зарежда се / известни / без връзка — „без връзка“ не е „входът не е включен“. */
    val capabilitiesStatus: StateFlow<CapabilitiesStatus> = capsTracker.status
    val isDemo = c.readerServices.isDemo

    /** Полетата на формата. ПИН-ът е само тук (в паметта) — изчиства се при изпращане и при заключване. */
    val card = TextFieldState()
    val pin = TextFieldState()
    /** Въвеждането от потребителя: ограничена дължина; поправка маха грешката и „от мениджъра“. */
    val cardInput = limitedInput(MAX_CARD, onEdit = ::onUserEdit)
    val pinInput = limitedInput(MAX_PIN, onEdit = ::onUserEdit)

    /** Контактите на библиотеката за „Забравен ПИН?“ (`null` — още не са поискани). */
    private val _contacts = MutableStateFlow<Contacts?>(null)
    val contacts: StateFlow<Contacts?> = _contacts.asStateFlow()

    init {
        viewModelScope.launch { capsTracker.refresh() }
        // Заключване от по-ранен опит (екранът е отворен наново) — броячът продължава.
        _ui.update { it.withThrottle(lockSeconds = c.authRepository.throttle.remainingLockSeconds()) }
        // …и от преди рестарта на приложението: броячите се зареждат от диска (веднъж).
        viewModelScope.launch {
            c.authRepository.restoreThrottle()
            _ui.update { it.withThrottle(lockSeconds = c.authRepository.throttle.remainingLockSeconds()) }
        }
    }

    /**
     * Заключването и предупреждението „остават N опита“ — от LoginThrottle (без да
     * се променя логиката му). [lockSeconds] > 0 — заключено за толкова секунди.
     */
    private fun LoginUi.withThrottle(lockSeconds: Long): LoginUi {
        val t = c.authRepository.throttle
        val until = if (lockSeconds > 0) c.clock.now().toEpochMilli() + lockSeconds * 1000 else lockedUntilMillis
        return copy(
            lockedUntilMillis = until,
            attemptsLeft = t.attemptsLeft().takeIf { t.failedAttempts() >= WARN_AFTER_FAILURES && it > 0 },
        )
    }

    /** Броячът на екрана е стигнал нулата — бутонът се отключва, съобщението изчезва. */
    fun lockEnded() = _ui.update {
        if (it.lockedUntilMillis == 0L) it
        else it.copy(lockedUntilMillis = 0, error = if (it.error is AppError.RateLimited) null else it.error)
    }

    /**
     * За „Забравен ПИН?“: контактите от сайта (кеша), иначе вградените резервни — и когато
     * страницата на сайта е без телефон и имейл.
     */
    fun loadContacts() {
        if (_contacts.value != null) return
        viewModelScope.launch {
            val fromSite = (c.siteRepository.contacts(false) as? Outcome.Success)?.value?.data
            _contacts.value = fromSite?.takeIf { it.phones.isNotEmpty() || it.emails.isNotEmpty() } ?: c.fallbackContacts
        }
    }

    /**
     * Повторен опит, ако сървърът не е отговорил („Опитай отново“, връщане на връзката) или
     * входът още не е включен. Тече ли вече питане — нищо не прави.
     */
    fun refreshCapabilities() {
        viewModelScope.launch { capsTracker.refresh() }
    }

    private fun onUserEdit() {
        fromPasswordManager = false
        if (_ui.value.error != null) _ui.update { it.copy(error = null) }
    }

    /** Като въведено от потребителя (тестовете). */
    fun setCard(v: String) {
        card.setTextAndPlaceCursorAtEnd(v.take(MAX_CARD))
        onUserEdit()
    }
    fun setPassword(v: String) {
        pin.setTextAndPlaceCursorAtEnd(v.take(MAX_PIN))
        onUserEdit()
    }
    fun setRemember(v: Boolean) = _ui.update { it.copy(remember = v) }

    /** Попълнено от мениджъра на пароли — тогава след входа не се предлага запазване отново. */
    private var fromPasswordManager = false
    /** Входът за запазване в мениджъра на пароли — само до показването на предложението, само в паметта. */
    private var saveOffer: SavedLogin? = null

    /** Входът е временно заключен (броячът на екрана или LoginThrottle). */
    private fun locked() =
        _ui.value.lockedUntilMillis > c.clock.now().toEpochMilli() || c.authRepository.throttle.remainingLockSeconds() > 0

    /**
     * Вход с едно докосване: запазеният вход попълва полетата и се изпраща през [submit] —
     * със същото заключване след грешни опити и със „Запомни ме“ както е избрано. При
     * заключване ПИН-ът изобщо не влиза в полето (иначе „окото“ би го показало).
     */
    fun signInWithSaved(login: SavedLogin) {
        if (_ui.value.submitting || login.cardNumber.isBlank() || login.pin.isEmpty() || locked()) return
        card.setTextAndPlaceCursorAtEnd(login.cardNumber.take(MAX_CARD))
        pin.setTextAndPlaceCursorAtEnd(login.pin.take(MAX_PIN))
        _ui.update { it.copy(error = null) }
        fromPasswordManager = true
        submit()
    }

    /**
     * При отваряне на формата: запазеният вход от мениджъра на пароли ([ask]) — само ако от
     * приложението вече е запазван вход (иначе системата се пита напразно, а под Android 14
     * това е невидима activity при всяко отваряне), извън заключването и до 5 s.
     */
    suspend fun askSavedLogin(ask: suspend () -> SavedLogin?) {
        if (isDemo || !c.settings.passwordManagerUsed()) return
        c.authRepository.restoreThrottle()
        if (locked() || card.text.isNotBlank() || _ui.value.submitting) return
        withTimeoutOrNull(SAVED_LOGIN_TIMEOUT_MS) { ask() }?.let(::signInWithSaved)
    }

    /**
     * След успешен вход: „Запази в мениджъра на пароли?“ ([save] — `true`, ако е запазено).
     * Чака се отговорът на системния прозорец, но най-много [SAVE_TIMEOUT_MS] — после
     * екранът продължава. Запазеното се отбелязва (без данните) за [askSavedLogin].
     */
    suspend fun offerSave(save: suspend (SavedLogin) -> Boolean) {
        val offer = takeSaveOffer() ?: return
        if (withTimeoutOrNull(SAVE_TIMEOUT_MS) { save(offer) } == true) c.settings.setPasswordManagerUsed(true)
    }

    /**
     * След успешен вход: картата и ПИН-ът за предложението „Запази в мениджъра на пароли“
     * (взимат се веднъж). Без „Запомни ме“ или от самия мениджър — `null`.
     */
    fun takeSaveOffer(): SavedLogin? = saveOffer.also { saveOffer = null }

    override fun onCleared() {
        saveOffer = null
        pin.clearText()
    }

    fun submit() {
        val s = _ui.value
        val cardNumber = card.text.toString()
        val password = pin.text.toString()
        if (cardNumber.isBlank() || password.isEmpty() || s.submitting) return
        // Заключено: опитът не тръгва, а ПИН-ът не остава в полето.
        if (s.lockedUntilMillis > c.clock.now().toEpochMilli()) {
            pin.clearText()
            return
        }
        // Паролата се предава като CharArray и се зачиства веднага след заявката.
        val pwd = password.toCharArray()
        // Предложение за запазване — само при „Запомни ме“ (на споделен телефон без него няма какво да остава)
        // и ако входът не е дошъл от мениджъра. Не се записва никъде от приложението.
        val offer = if (s.remember && !fromPasswordManager && !isDemo) SavedLogin(cardNumber.trim(), password) else null
        pin.clearText()
        _ui.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            when (val r = c.authRepository.login(cardNumber, pwd, s.remember)) {
                is Outcome.Success -> {
                    saveOffer = offer
                    val first = runCatching { c.settings.claimCardIssue() }.getOrDefault(false)
                    _ui.update { it.copy(submitting = false, success = true, attemptsLeft = null, firstIssue = first) }
                }
                is Outcome.Failure -> _ui.update {
                    // Запазеният ПИН не е минал (напр. сменен): новият, въведен на ръка, може да го замени.
                    fromPasswordManager = false
                    // Петият грешен ПИН заключва веднага (LoginThrottle) — броячът тръгва още сега.
                    val lock = (r.error as? AppError.RateLimited)?.retryAfterSeconds
                        ?: c.authRepository.throttle.remainingLockSeconds()
                    it.copy(submitting = false, error = r.error).withThrottle(lockSeconds = lock)
                }
            }
        }
    }

    fun forgotPassword() = viewModelScope.launch {
        val number = card.text.toString()
        if (number.isBlank()) return@launch
        when (val r = c.authRepository.requestPasswordReset(number)) {
            is Outcome.Success -> _ui.update { it.copy(resetSent = true) }
            is Outcome.Failure -> _ui.update { it.copy(error = r.error) }
        }
    }

    private companion object {
        /** От първия грешен опит се показва „остават N опита“ — ясно и навреме. */
        const val WARN_AFTER_FAILURES = 1
        const val MAX_CARD = 32
        const val MAX_PIN = 128
        /** Мениджърът на пароли при отваряне — не повече (иначе формата е ръчна). */
        const val SAVED_LOGIN_TIMEOUT_MS = 5_000L
        /** Време за отговор на „Запази паролата?“ — после екранът продължава. */
        const val SAVE_TIMEOUT_MS = 60_000L
    }
}

/**
 * Заетите книги и удължаването. [celebrateStamps] — печатът „Върната“ ([celebrateReturns]) се решава само
 * в „Моите книги“, където се и показва; картата „Днес“ в „Моето“ ползва същия модел без него, за да
 * не „изяде“ празника, без да го покаже.
 *
 * Списъкът следва кеша ([syncFromCache]): удължаване или опресняване от друг екран се вижда и тук, без нова заявка.
 * [movedToFullScreen] — двата панела са станали един и „Моите книги“ продължават на цял екран: читателят
 * не ги е затворил ([onCleared]).
 */
class LoansViewModel(
    private val c: AppContainer,
    private val celebrateStamps: Boolean = true,
    private val movedToFullScreen: () -> Boolean = { false },
) : ViewModel() {
    private val _state = MutableStateFlow(ScreenState<List<Loan>>())
    val state: StateFlow<ScreenState<List<Loan>>> = _state.asStateFlow()
    val renewResult = MutableStateFlow<Outcome<Loan>?>(null)
    val canRenew = MutableStateFlow(false)
    val isDemo = c.readerServices.isDemo

    private val _renewing = c.renewingLoans
    /** Заемания, за които заявката за удължаване още тече (бутонът е с индикатор и неактивен). */
    val renewing: StateFlow<Set<String>> = _renewing.asStateFlow()

    private val _inCatalog = MutableStateFlow<Set<Long>>(emptySet())
    /** Инвентарните номера на заетите книги, които ги има в каталога (само те водят към страницата на книгата). */
    val inCatalog: StateFlow<Set<Long>> = _inCatalog.asStateFlow()

    private val _stamps = MutableStateFlow<StampShow?>(null)
    /** Върнатите книги, които се празнуват при това отваряне (печат „Върната“); `null` — няма какво. */
    val stamps: StateFlow<StampShow?> = _stamps.asStateFlow()

    /** Печатът на тази книга е изигран докрай — махa се от опашката (при връщане не се играе пак). */
    fun stampShown(loanId: String) {
        _stamps.update { it?.afterShown(loanId) }
    }

    /** Печатите са показани. */
    fun stampsDone() {
        _stamps.value = null
    }

    private val _leaves = MutableStateFlow<Map<String, DueLeaf>>(emptyMap())
    /** „Нов лист“: удължените в този екран заемания (по `loanId`) — старият и новият срок. */
    val leaves: StateFlow<Map<String, DueLeaf>> = _leaves.asStateFlow()

    /** Листът на [loanId] е обърнат — при завъртане и връщане остава на новата дата, без да се повтаря. */
    fun leafPlayed(loanId: String) {
        _leaves.update { m -> m[loanId]?.let { m + (loanId to it.copy(played = true)) } ?: m }
    }

    /** „Удължи всички“ — ходът и обобщението; на ниво приложение, за да не спира с излизането от екрана. */
    val renewAllState: StateFlow<RenewAllLoans.State?> = c.renewAll.state

    init {
        forgetOldSummary()
        viewModelScope.launch { canRenew.value = c.authRepository.capabilities().renew }
        viewModelScope.launch { c.renewAll.updates.collect { showRenewed(it.before, it.after) } }
        viewModelScope.launch {
            // Удължена от другия панел (или от известието) — листът се обръща и тук.
            c.libraryRepository.renewals.collect { now -> _state.value.data?.firstOrNull { it.loanId == now.loanId }?.let { showRenewed(it, now) } }
        }
        viewModelScope.launch { c.libraryRepository.loansVersion.drop(1).collect { syncFromCache() } }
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

    /**
     * Cache-first: кешираните заемания се показват веднага, а от мрежата се теглят само
     * ако са по-стари от 3 минути (или при [force]).
     */
    private fun load(force: Boolean) = viewModelScope.launch {
        if (!canRenew.value) canRenew.value = c.authRepository.capabilities().renew
        if (force) {
            _state.update { it.startRefresh() }
        } else if (_state.value.data == null) {
            val cached = c.libraryRepository.cachedLoans()
            _state.update { cur ->
                when {
                    cur.data != null -> cur
                    cached != null -> cached.asQuietState()
                    else -> cur.startRefresh()
                }
            }
        }
        val before = _state.value.data
        val r = c.libraryRepository.loans(force)
        _state.update { it.with(r) }
        _state.value.data?.let { resolveCatalog(it) }
        // Пресен успешен списък → кои книги са върнати от последното отваряне (печатът „Върната“).
        if (celebrateStamps && r is Outcome.Success && !r.value.fromCache && r.value.refreshError == null) {
            try {
                celebrateReturns(r.value.data)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Diagnostics.record("loans.stamps", e)
            }
        }
        // Уиджетът показва броя и най-близкия срок — да не остава със стари данни.
        if (r is Outcome.Success && r.value.data != before) runCatching { c.refreshWidget() }
    }

    /**
     * Заеманията в кеша са сменени (тук или от друг екран): показаният списък ги прочита, без мрежа и без
     * индикатор. Първото зареждане и изходът са на [load] и на наблюдателя на входа.
     */
    private suspend fun syncFromCache() {
        val cached = c.libraryRepository.cachedLoans() ?: return
        if (c.authRepository.state.value !is AuthState.SignedIn) return
        _state.update { cur ->
            val at = cur.syncedAt
            when {
                cur.data == null && (cur.loading || cur.error == AppError.Unauthorized) -> cur
                at == null || cached.syncedAt > at -> cached.asQuietState().copy(refreshing = cur.refreshing)
                else -> cur.copy(data = cached.data)
            }
        }
        resolveCatalog(cached.data)
    }

    /**
     * Заявка за удължаване. Отговорът (202) вече съдържа заемането с `renewPending` —
     * то се сменя на място (и в кеша, от репозиторито), без ново теглене на целия списък.
     */
    fun renew(loan: Loan) {
        // Чака реда си в „Удължи всички“ — заявката и без това тръгва.
        if (c.renewAll.state.value?.isWaiting(loan.loanId) == true) return
        // Двойно натискане (или второ, докато първата заявка тече) не праща втора заявка.
        var started = false
        _renewing.update { cur ->
            started = loan.loanId !in cur
            if (started) cur + loan.loanId else cur
        }
        if (!started) return
        viewModelScope.launch {
            try {
                val r = c.libraryRepository.renew(loan.loanId)
                renewResult.value = r
                if (r is Outcome.Success) showRenewed(loan, r.value)
            } finally {
                _renewing.update { it - loan.loanId }
            }
        }
    }

    /** Приета заявка: [loan] се сменя на място с върнатото от сървъра [updated]. */
    private fun showRenewed(loan: Loan, updated: Loan) {
        noteLeaf(loan, updated)
        _state.update { s -> s.copy(data = s.data?.map { if (it.loanId == loan.loanId) updated else it }) }
    }

    /** Удължено веднага (не заявка) и с нов срок — листът се обръща от стария на новия (веднъж за новия срок). */
    private fun noteLeaf(loan: Loan, updated: Loan) {
        val newDue = updated.dueOn
        if (updated.renewPending || newDue == null || newDue == loan.dueOn) return
        _leaves.update { m -> if (m[loan.loanId]?.newDue == newDue) m else m + (loan.loanId to DueLeaf(loan.dueOn, newDue)) }
    }

    /** „Удължи всички“, потвърдено: по една заявка за всяка книга, която може да се удължи в момента. */
    fun renewAll() {
        val s = _state.value
        c.renewAll.start(RenewAllLoans.eligible(s.data.orEmpty(), canRenew.value, stale = s.fromCache, renewing = _renewing.value))
    }

    /** Обобщението е прочетено („Добре“). */
    fun renewAllSeen() = c.renewAll.dismiss()

    /** При показване: обобщение, останало отдавна непрочетено, не посреща читателя след дни. */
    fun forgetOldSummary() = c.renewAll.forgetOld()

    override fun onCleared() {
        // Показано в „Моите книги“ и екранът е затворен — при следващото отваряне не се повтаря.
        // Още вървящото остава: обобщението му чака връщането. Остава и когато панелът само става цял екран.
        if (celebrateStamps && !movedToFullScreen()) c.renewAll.dismiss()
    }

    /**
     * Печатът „Върната“ ([ReturnStamps]): само за влязъл читател, от пресен списък и с потвърждение
     * от историята (при изчезнало заемане тя се тегли наново). Неуспешно теглене на историята не
     * празнува нищо — книгата чака следващото отваряне. Отпразнуваните се записват веднага
     * (най-много веднъж, дори процесът да умре по средата на анимацията).
     */
    private suspend fun celebrateReturns(loans: List<Loan>) {
        if (isDemo || c.authRepository.state.value !is AuthState.SignedIn) return
        val today = c.clock.today()
        val before = c.settings.returnStamps()
        val gone = before.known.orEmpty().any { id -> loans.none { it.loanId == id } } || before.pending.isNotEmpty()
        val history = if (gone) (c.libraryRepository.history(force = true) as? Outcome.Success)?.value?.data else null
        val celebrate = c.settings.updateReturnStamps { st ->
            ReturnStamps.step(st, loans, history, today).let { it.state to it.celebrate }
        }
        if (celebrate.isEmpty() || history == null) return
        val year = today.year
        val total = ReturnStamps.returnedInYear(history, year)
        val inYear = celebrate.count { it.dateIn?.take(4)?.toIntOrNull() == year }
        val show = StampShow(celebrate, year, (total - inYear).coerceAtLeast(0))
        _stamps.update { old -> if (old == null) show else old.copy(books = old.books + show.books) }
    }

    /**
     * Кои от заетите книги ги има в каталога — през индекса в базата/кеша, без мрежа.
     * Без каталог (първо пускане без връзка) картите просто не водят към книгата.
     */
    private suspend fun resolveCatalog(loans: List<Loan>) {
        val invs = loans.mapNotNull { it.inv }.toSet()
        if (invs.isEmpty() || invs.all { it in _inCatalog.value }) return
        val searcher = runCatching { c.catalogRepository.lookupSearcher(network = false)?.data }.getOrNull() ?: return
        val found = runCatching { searcher.books(invs).keys }.getOrNull().orEmpty()
        _inCatalog.update { it + found }
    }
}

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
