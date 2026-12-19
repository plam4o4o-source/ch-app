package org.chyavorec.app.ui.screens.member

import android.content.Context
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.chyavorec.app.data.scan.BarcodeScanner
import org.chyavorec.app.data.scan.ScanOutcome
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.limitedInput
import org.chyavorec.app.ui.screens.scan.ScannerState
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.data.members.CardCheck
import org.chyavorec.data.members.MemberVerifierRepository
import org.chyavorec.data.members.VerifierSession

enum class VerifierPhase { LOADING, SIGNED_OUT, SIGNED_IN }

/** Грешка на формата за вход, преди изобщо да има заявка. */
enum class VerifierInputError { CODE_FORMAT }

data class VerifierUi(
    val phase: VerifierPhase = VerifierPhase.LOADING,
    val session: VerifierSession? = null,
    /** Мостът е спрял достъпа (401) — входът наново, с обяснение. */
    val sessionEnded: Boolean = false,
    val submitting: Boolean = false,
    val loginError: AppError? = null,
    val inputError: VerifierInputError? = null,
    /** Мостът е спрял опитите за вход (429) до този момент. */
    val lockedUntilMillis: Long = 0,
    val scanner: ScannerState = ScannerState.IDLE,
    val checking: Boolean = false,
    /** Последната проверка (до следващото сканиране или изхода). */
    val result: CardCheck? = null,
)

/**
 * „Проверка на членска карта“ — за служителите на читалището: вход с кода от CHITALIUM, после
 * сканиране на QR кода на члена (скенерът на Google Play услугите — приложението не иска
 * разрешение за камерата и получава само разчетения текст) и голям отговор „Валидна карта“ /
 * „Невалидна“. С връзка — проверка в моста (текущото състояние); без — с ключовете на телефона.
 *
 * Кодът за вход живее само в полето ([code]) и се изчиства при изпращането. Резултатът (името на
 * члена) е само в паметта — не се записва никъде.
 */
class VerifierViewModel(
    private val c: AppContainer,
    private val scanner: BarcodeScanner = c.scanner,
) : ViewModel() {
    private val repo: MemberVerifierRepository = c.memberVerifierRepository
    private val _ui = MutableStateFlow(VerifierUi())
    val ui: StateFlow<VerifierUi> = _ui.asStateFlow()

    val code = TextFieldState()
    /** Латински букви, цифри, тирета и интервали (както е написан в CHITALIUM); главни — сами. */
    val codeInput = limitedInput(MAX_CODE_INPUT, map = Char::uppercaseChar, keep = { it in 'A'..'Z' || it in '0'..'9' || it == '-' || it == ' ' }, onEdit = ::onEdit)

    private var checkJob: Job? = null

    init {
        viewModelScope.launch {
            val s = repo.ensureLoaded()
            if (s == null) {
                _ui.update { it.copy(phase = VerifierPhase.SIGNED_OUT) }
                return@launch
            }
            _ui.update { it.copy(phase = VerifierPhase.SIGNED_IN, session = s) }
            // При всяко отваряне — нови ключове (ако има връзка); 401 — достъпът е спрян.
            if (repo.refreshKeys() == Outcome.Failure(AppError.Unauthorized)) signedOut(ended = true)
        }
        viewModelScope.launch {
            repo.session.collect { s ->
                if (_ui.value.phase != VerifierPhase.SIGNED_IN) return@collect
                if (s == null) signedOut(ended = _ui.value.sessionEnded) else _ui.update { it.copy(session = s) }
            }
        }
    }

    private fun onEdit() {
        if (_ui.value.loginError != null || _ui.value.inputError != null) {
            _ui.update { it.copy(loginError = if (it.loginError is AppError.RateLimited) it.loginError else null, inputError = null) }
        }
    }

    fun locked(): Boolean = _ui.value.lockedUntilMillis > c.clock.now().toEpochMilli()

    fun lockEnded() {
        if (_ui.value.lockedUntilMillis == 0L || locked()) return
        _ui.update { it.copy(lockedUntilMillis = 0, loginError = if (it.loginError is AppError.RateLimited) null else it.loginError) }
    }

    fun submit() {
        val raw = code.text.toString()
        if (_ui.value.submitting || raw.isBlank() || locked()) return
        val normalized = MemberVerifierRepository.normalizeCode(raw)
        if (!MemberVerifierRepository.isCodeComplete(normalized)) {
            // Непълен код — без заявка (мостът брои грешните опити); полето остава за поправка.
            _ui.update { it.copy(inputError = VerifierInputError.CODE_FORMAT, loginError = null) }
            return
        }
        // Самият код — само за тази заявка; полето се изчиства веднага.
        code.clearText()
        _ui.update { it.copy(submitting = true, loginError = null, inputError = null, sessionEnded = false) }
        viewModelScope.launch {
            when (val r = repo.login(normalized)) {
                is Outcome.Success -> _ui.value = VerifierUi(phase = VerifierPhase.SIGNED_IN, session = repo.session.value)
                is Outcome.Failure -> {
                    val until = (r.error as? AppError.RateLimited)?.let { c.clock.now().toEpochMilli() + it.retryAfterSeconds.coerceAtLeast(1) * 1000 } ?: 0L
                    _ui.update { it.copy(submitting = false, loginError = r.error, lockedUntilMillis = until) }
                }
            }
        }
    }

    /** Отваря скенера ([activity] — екранът, над който се показва) и проверява разчетения код. */
    fun scan(activity: Context) {
        val s = _ui.value
        if (s.phase != VerifierPhase.SIGNED_IN || s.scanner == ScannerState.OPEN || s.checking) return
        _ui.update { it.copy(scanner = ScannerState.OPEN) }
        viewModelScope.launch {
            val outcome = try {
                scanner.scan(activity)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ScanOutcome.Unavailable
            }
            _ui.update { it.copy(scanner = if (outcome == ScanOutcome.Unavailable) ScannerState.UNAVAILABLE else ScannerState.IDLE) }
            if (outcome is ScanOutcome.Code) check(outcome.raw)
        }
    }

    /** Проверка на разчетен код (от скенера). */
    fun check(raw: String) {
        if (raw.isBlank() || checkJob?.isActive == true || _ui.value.phase != VerifierPhase.SIGNED_IN) return
        // Старият резултат изчезва веднага — да не се сбърка с този на следващия човек.
        _ui.update { it.copy(checking = true, result = null) }
        checkJob = viewModelScope.launch {
            when (val r = repo.check(raw)) {
                is Outcome.Success -> _ui.update { it.copy(checking = false, result = r.value) }
                is Outcome.Failure -> signedOut(ended = r.error == AppError.Unauthorized)
            }
        }
    }

    /** Махане на резултата (името на члена) от екрана. */
    fun clearResult() = _ui.update { it.copy(result = null) }

    fun signOut() {
        checkJob?.cancel()
        signedOut(ended = false)
        viewModelScope.launch { repo.signOut() }
    }

    private fun signedOut(ended: Boolean) {
        _ui.value = VerifierUi(phase = VerifierPhase.SIGNED_OUT, sessionEnded = ended)
    }

    override fun onCleared() {
        code.clearText()
    }

    companion object {
        /** 16 знака + тирета/интервали между групите. */
        const val MAX_CODE_INPUT = 24
    }
}
