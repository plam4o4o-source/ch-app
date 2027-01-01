package org.chyavorec.app.ui.screens.my

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.core.AppError
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.AuthState
import org.chyavorec.data.repository.RenewAllLoans
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.ReturnStamps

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
