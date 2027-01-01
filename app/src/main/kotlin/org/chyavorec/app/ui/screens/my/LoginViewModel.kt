package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.data.security.SavedLogin
import org.chyavorec.app.ui.components.limitedInput
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.CapabilitiesStatus
import org.chyavorec.data.repository.CapabilitiesTracker
import org.chyavorec.domain.model.Contacts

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
