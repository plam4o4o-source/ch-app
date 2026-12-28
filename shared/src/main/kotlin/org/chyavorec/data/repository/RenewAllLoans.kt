package org.chyavorec.data.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.Loan

/**
 * „Удължи всички“ — заявка за всяка книга, която може да се удължи сега, една след друга (без
 * едновременни заявки) и през същото единично удължаване ([LibraryRepository.renew]).
 *
 * Върви на ниво приложение ([scope]): излизането от „Моите книги“ не прекъсва заявка по средата и
 * не губи останалите, а при връщане се вижда докъде е стигнало ([state]). Всяка книга се опитва най-много
 * веднъж — отказана не се повтаря. При грешка, която ще сполети и следващите (няма връзка, изтекла сесия,
 * твърде много заявки, без онлайн удължаване), спира: останалите са „без заявка“, а не „отказани“.
 */
class RenewAllLoans(
    private val scope: CoroutineScope,
    private val renew: suspend (String) -> Outcome<Loan>,
    /** Заеманията от кеша — междувременно книгата може да е удължена другаде (бутонът в известието). */
    private val cachedLoans: suspend () -> List<Loan>?,
    /** Часовникът — за възрастта на обобщението ([forgetOld]). */
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {
    /** Как е минала заявката за една книга. */
    sealed interface Result {
        /** Заявена — библиотеката ще удължи срока при следващото си обновяване. */
        data object Requested : Result
        /** Удължена веднага: [dueOn] е новият срок от сървъра. */
        data class Renewed(val dueOn: String?) : Result
        /** Отказана (или неуспешна) — с причината. */
        data class Refused(val error: AppError) : Result
        /** Няма (четим) отговор — не се знае дали заявката е стигнала до библиотеката. */
        data object NoAnswer : Result
        /** Без заявка: не е тръгвала или е върната, без да се стигне до книгата (твърде много заявки, изтекла сесия). */
        data object NotSent : Result
    }

    data class Item(val loanId: String, val title: String, val result: Result? = null)

    data class State(
        val items: List<Item>,
        val finished: Boolean = false,
        /** Защо е спряло преди края (`null` — всички са опитани). */
        val stoppedBy: AppError? = null,
    ) {
        val total: Int get() = items.size
        val done: Int get() = items.count { it.result != null }
        /** Книгата, чиято заявка тече в момента. */
        val current: String? get() = if (finished) null else items.firstOrNull { it.result == null }?.loanId
        /** Още чака или тече — единичният бутон на тази книга е неактивен. */
        fun isWaiting(loanId: String): Boolean = !finished && items.any { it.loanId == loanId && it.result == null }

        val requested: Int get() = items.count { it.result == Result.Requested }
        val renewed: Int get() = items.count { it.result is Result.Renewed }
        val refused: List<Item> get() = items.filter { it.result is Result.Refused }
        val noAnswer: List<Item> get() = items.filter { it.result == Result.NoAnswer }
        val notSent: List<Item> get() = items.filter { it.result == Result.NotSent }
    }

    /** Приета заявка: заемането преди нея и както го върна сървърът. */
    data class Update(val before: Loan, val after: Loan)

    private val _state = MutableStateFlow<State?>(null)
    /** Ходът и накрая обобщението; `null` — няма какво да се показва. */
    val state: StateFlow<State?> = _state.asStateFlow()

    private val _updates = MutableSharedFlow<Update>(extraBufferCapacity = 64)
    /** Приетите заявки — отворените списъци сменят книгата на място, без ново теглене. */
    val updates: SharedFlow<Update> = _updates.asSharedFlow()

    private val lock = Any()
    private var job: Job? = null
    private var finishedAt = 0L

    /** Започва с [loans] (само тези, които могат да се удължат). `false` — вече тече или няма какво. */
    fun start(loans: List<Loan>): Boolean {
        val queue = loans.filter { it.canRenew && !it.renewPending }.distinctBy { it.loanId }
        if (queue.isEmpty()) return false
        val started = synchronized(lock) {
            if (job?.isActive == true) return false
            _state.value = State(queue.map { Item(it.loanId, it.title) })
            scope.launch(start = CoroutineStart.LAZY) { run(queue) }.also { job = it }
        }
        started.start()
        return true
    }

    /** Обобщението е прочетено; докато върви, не прави нищо. */
    fun dismiss() = synchronized(lock) {
        if (_state.value?.finished == true) _state.value = null
    }

    /**
     * Непрочетено обобщение, останало от по-рано от [KEEP_MILLIS], се забравя — вика се при показване на
     * „Моите книги“, за да не посрещне читателя след дни.
     */
    fun forgetOld() = synchronized(lock) {
        if (_state.value?.finished == true && nowMillis() - finishedAt !in 0..KEEP_MILLIS) _state.value = null
    }

    /** Изход или друг читател: спира веднага и забравя заглавията. */
    fun clear() = synchronized(lock) {
        job?.cancel()
        job = null
        _state.value = null
    }

    private suspend fun run(queue: List<Loan>) {
        val me = kotlin.coroutines.coroutineContext[Job]
        for (loan in queue) {
            val (result, stop) = one(loan)
            put(me) { it.with(loan.loanId, result) }
            if (stop != null) {
                put(me) { s -> s.copy(items = s.items.map { if (it.result == null) it.copy(result = Result.NotSent) else it }, finished = true, stoppedBy = stop) }
                return
            }
        }
        put(me) { it.copy(finished = true) }
    }

    /** Записът е само на текущото изпълнение — закъснял отговор след [clear] не връща чужди заглавия. */
    private fun put(me: Job?, change: (State) -> State) = synchronized(lock) {
        if (job === me && me?.isActive == true) {
            _state.update { it?.let(change) }
            if (_state.value?.finished == true) finishedAt = nowMillis()
        }
    }

    /** Заявката за [loan]; вторият елемент — причината следващите изобщо да не тръгват. */
    private suspend fun one(loan: Loan): Pair<Result, AppError?> {
        val now = cachedLoans()?.firstOrNull { it.loanId == loan.loanId }
        // Междувременно заявена или удължена другаде — без втора заявка.
        if (now?.renewPending == true) return Result.Requested.also { _updates.tryEmit(Update(loan, now)) } to null
        if (now != null && now.dueOn != loan.dueOn) return Result.Renewed(now.dueOn).also { _updates.tryEmit(Update(loan, now)) } to null
        val r = try {
            renew(loan.loanId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Outcome.Failure(AppError.Unexpected(e.javaClass.simpleName))
        }
        return when (r) {
            is Outcome.Success -> {
                _updates.tryEmit(Update(loan, r.value))
                (if (r.value.renewPending) Result.Requested else Result.Renewed(r.value.dueOn)) to null
            }
            is Outcome.Failure -> when (val e = r.error) {
                AppError.Network -> Result.NoAnswer to e
                is AppError.Parse -> Result.NoAnswer to null
                // Заявката е върната, без да е приета; и следващите ще са така.
                AppError.Unauthorized, AppError.Maintenance, is AppError.RateLimited, is AppError.NotAvailable -> Result.NotSent to e
                else -> Result.Refused(e) to null
            }
        }
    }

    private fun State.with(loanId: String, result: Result) =
        copy(items = items.map { if (it.loanId == loanId) it.copy(result = result) else it })

    companion object {
        /** При една книга стига нейният собствен бутон. */
        const val MIN_BOOKS = 2

        /** Колко се пази непрочетеното обобщение. */
        const val KEEP_MILLIS = 12 * 60 * 60_000L

        /** Книгите, които могат да се удължат сега — същите правила като единичния бутон „Удължи срока“. */
        fun eligible(loans: List<Loan>, serverRenews: Boolean, stale: Boolean, renewing: Set<String> = emptySet()): List<Loan> =
            if (!serverRenews || stale) emptyList() else loans.filter { it.canRenew && !it.renewPending && it.loanId !in renewing }
    }
}
