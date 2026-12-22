package org.chyavorec.app.ui.screens.member

import android.content.Context
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.notifications.NotificationIds
import org.chyavorec.app.ui.RefreshOnReconnect
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.app.ui.components.limitedInput
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.data.members.MemberCard
import org.chyavorec.data.members.MemberCardRepository
import org.chyavorec.data.members.MemberDues
import org.chyavorec.data.members.MemberQr
import org.chyavorec.data.members.MemberQrTiming
import org.chyavorec.data.members.OfflinePass

enum class MemberPhase { LOADING, SIGNED_OUT, SIGNED_IN }

/** Грешка на формата за вход, преди изобщо да има заявка. */
enum class MemberInputError { PIN_FORMAT }

/**
 * Състоянието на електронната членска карта. [qr] е валиден до [qrValidUntilMillis] (по часовника на
 * телефона от получаването, виж [MemberQrTiming]) — след това не се показва (без стар код на екрана).
 * Без жив код (няма връзка или е изтекъл) се показва офлайн пропускът [pass], докато е валиден.
 */
data class MemberUi(
    val phase: MemberPhase = MemberPhase.LOADING,
    val card: MemberCard? = null,
    val dues: MemberDues? = null,
    /** Показаните данни не са свежи (от шифрования кеш или от по-ранно зареждане). */
    val fromCache: Boolean = false,
    /** Грешката на последното опресняване. */
    val error: AppError? = null,
    val refreshing: Boolean = false,
    val qr: MemberQr? = null,
    val qrReceivedAtMillis: Long = 0,
    val qrLifetimeMillis: Long = 0,
    /** Запазеният (шифрован) офлайн пропуск — 14 дни. */
    val pass: OfflinePass? = null,
    /** Мостът е отказал подновяването (отписан член, оттеглено съгласие, нов ПИН) — входът наново. */
    val sessionEnded: Boolean = false,
    val submitting: Boolean = false,
    val loginError: AppError? = null,
    val inputError: MemberInputError? = null,
    /** Мостът е спрял опитите за вход (429) до този момент. */
    val lockedUntilMillis: Long = 0,
) {
    val qrValidUntilMillis: Long get() = if (qr == null) 0 else qrReceivedAtMillis + qrLifetimeMillis
    val qrRenewAtMillis: Long get() = if (qr == null) 0 else qrReceivedAtMillis + MemberQrTiming.renewAfterMillis(qrLifetimeMillis)
}

/**
 * Електронната членска карта: входът (членски номер + 6-цифрен ПИН), картата с QR кода и членският
 * внос. ПИН-ът живее само в полето ([pin], в паметта) и се изчиства още при изпращането — не се
 * пази в състоянието на екрана, на диска или в дневника.
 */
class MemberCardViewModel(
    private val c: AppContainer,
    /** false — екранът „Членски внос“: само вносът (без нов QR код, който там не се показва). */
    private val withCard: Boolean = true,
) : ViewModel(), RefreshOnReconnect {
    private val repo: MemberCardRepository = c.memberCardRepository
    private val _ui = MutableStateFlow(initialUi())
    val ui: StateFlow<MemberUi> = _ui.asStateFlow()

    val number = TextFieldState()
    val pin = TextFieldState()
    val numberInput = limitedInput(MAX_NUMBER, keep = Char::isDigit, onEdit = ::onEdit)
    val pinInput = limitedInput(PIN_LENGTH, keep = Char::isDigit, onEdit = ::onEdit)

    private var refreshJob: Job? = null

    init {
        viewModelScope.launch {
            if (repo.ensureLoaded() == null) {
                _ui.update { it.copy(phase = MemberPhase.SIGNED_OUT) }
                return@launch
            }
            // Първо запазеното (веднага и без връзка), после свежото от моста.
            val cached = repo.cached()
            val pass = cached?.pass ?: repo.offlinePass()
            _ui.update { it.copy(phase = MemberPhase.SIGNED_IN, card = cached?.card, dues = cached?.dues, fromCache = cached != null, pass = pass) }
            refresh()
        }
        // Изход от друг екран (или от фоновата задача при отказана сесия) — и тук.
        viewModelScope.launch {
            repo.session.collect { s ->
                if (s == null && _ui.value.phase == MemberPhase.SIGNED_IN && !_ui.value.refreshing) signedOut(ended = false)
            }
        }
    }

    /**
     * Влезлият член, чиято карта вече е била на екрана (напр. в „Моето“): тя е тук още в първия кадър
     * — има в какво да „прелети“ предната карта. Иначе — зареждане; [init] чете запазеното наново.
     */
    private fun initialUi(): MemberUi {
        val recent = repo.recent() ?: return MemberUi()
        val card = recent.card ?: return MemberUi()
        return MemberUi(phase = MemberPhase.SIGNED_IN, card = card, dues = recent.dues, fromCache = true, pass = recent.pass)
    }

    override val reconnectState: ScreenState<*>
        get() = _ui.value.let { u ->
            ScreenState(
                data = u.card, loading = u.phase != MemberPhase.SIGNED_IN, refreshing = u.refreshing,
                fromCache = u.fromCache || (withCard && u.card != null && u.qr == null), refreshError = u.error,
            )
        }

    override fun refreshOnReconnect() = refresh()

    private fun onEdit() {
        if (_ui.value.loginError != null || _ui.value.inputError != null) {
            _ui.update { it.copy(loginError = if (it.loginError is AppError.RateLimited) it.loginError else null, inputError = null) }
        }
    }

    fun locked(): Boolean = _ui.value.lockedUntilMillis > c.clock.now().toEpochMilli()

    /** Времето на моста е изтекло — бутонът за вход отново е активен. */
    fun lockEnded() {
        if (_ui.value.lockedUntilMillis == 0L || locked()) return
        _ui.update { it.copy(lockedUntilMillis = 0, loginError = if (it.loginError is AppError.RateLimited) null else it.loginError) }
    }

    fun submit() {
        val s = _ui.value
        val memberNumber = number.text.toString().filter(Char::isDigit)
        // Самият ПИН — само за тази заявка; полето се изчиства веднага (и при грешка).
        val code = pin.text.toString()
        pin.clearText()
        if (s.submitting || memberNumber.isEmpty() || code.isEmpty() || locked()) return
        if (code.length != PIN_LENGTH || !code.all(Char::isDigit)) {
            _ui.update { it.copy(inputError = MemberInputError.PIN_FORMAT, loginError = null) }
            return
        }
        _ui.update { it.copy(submitting = true, loginError = null, inputError = null, sessionEnded = false) }
        viewModelScope.launch {
            when (val r = repo.login(memberNumber, code)) {
                is Outcome.Success -> {
                    number.clearText()
                    _ui.value = MemberUi(phase = MemberPhase.SIGNED_IN, refreshing = true)
                    refresh()
                }
                is Outcome.Failure -> {
                    val until = (r.error as? AppError.RateLimited)?.let { c.clock.now().toEpochMilli() + it.retryAfterSeconds.coerceAtLeast(1) * 1000 } ?: 0L
                    _ui.update { it.copy(submitting = false, loginError = r.error, lockedUntilMillis = until) }
                }
            }
        }
    }

    /** Картата (с нов QR код) и вносът — заедно. Тече ли вече — нищо. */
    fun refresh() {
        if (refreshJob?.isActive == true || _ui.value.phase != MemberPhase.SIGNED_IN) return
        _ui.update { it.copy(refreshing = true) }
        refreshJob = viewModelScope.launch {
            val (cardR, duesR) = coroutineScope {
                val card = if (withCard) async { repo.card() } else null
                val dues = async { repo.dues() }
                card?.await() to dues.await()
            }
            val failures = listOfNotNull((cardR as? Outcome.Failure)?.error, (duesR as? Outcome.Failure)?.error)
            if (AppError.Unauthorized in failures && repo.session.value == null) {
                signedOut(ended = true)
                return@launch
            }
            val now = c.clock.now().toEpochMilli()
            // Свежата карта носи и нов пропуск (вече е запазен шифрован).
            val pass = if (cardR is Outcome.Success) repo.offlinePass() else null
            _ui.update { u ->
                val card = (cardR as? Outcome.Success)?.value
                val dues = (duesR as? Outcome.Success)?.value
                u.copy(
                    card = card ?: u.card,
                    dues = dues ?: u.dues,
                    fromCache = (withCard && card == null) || dues == null,
                    error = failures.firstOrNull(),
                    refreshing = false,
                    // Нов код — само от свежата карта; при неуспех старият остава до изтичането си.
                    qr = card?.qr ?: u.qr,
                    qrReceivedAtMillis = if (card?.qr != null) now else u.qrReceivedAtMillis,
                    qrLifetimeMillis = card?.qr?.let { MemberQrTiming.lifetimeMillis(it.expiresAt, now) } ?: u.qrLifetimeMillis,
                    pass = pass ?: u.pass,
                )
            }
        }
    }

    /** Изход: сесията, кешът и показаното напомняне се махат; мостът се уведомява (ако има връзка). */
    fun logout(context: Context) {
        refreshJob?.cancel()
        signedOut(ended = false)
        runCatching { NotificationManagerCompat.from(context).cancel(NotificationIds.MEMBER_DUES) }
        viewModelScope.launch { repo.logout() }
    }

    private fun signedOut(ended: Boolean) {
        pin.clearText()
        _ui.value = MemberUi(phase = MemberPhase.SIGNED_OUT, sessionEnded = ended)
    }

    override fun onCleared() {
        pin.clearText()
    }

    companion object {
        const val PIN_LENGTH = 6
        /** Членският номер — само цифри (мостът маха всичко останало). */
        const val MAX_NUMBER = 10
    }
}
