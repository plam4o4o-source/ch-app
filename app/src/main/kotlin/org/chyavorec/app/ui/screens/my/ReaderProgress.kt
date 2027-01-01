package org.chyavorec.app.ui.screens.my

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.chyavorec.app.data.local.ReadingDiaryStore
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.core.Outcome
import org.chyavorec.data.catalog.ForYouPicks
import org.chyavorec.data.catalog.NextBookPicks
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.HistoryItem

/*
 * Вълна 35 „goals“: данните за целта за годината, значките и „Следваща книга за теб“ в „Моето“ —
 * само от кеша на телефона (историята, заеманията, каталога в базата), без собствени заявки.
 */

/** Историята на влезлия читател, щом е известна (и празна — нов читател). */
@Immutable
data class ReaderHistory(val readerId: String, val history: List<HistoryItem>)

/**
 * Историята за целта и значките: при вход/изход и при всяка нова история в кеша (от „Какво съм
 * чел“, `/v1/me/all`, „Моето четене“). Без кеш — веднъж от сървъра (споделената заявка на
 * хранилището, както в „Моето четене“). Целите на читателя — от [org.chyavorec.app.data.local.ReadingGoalStore].
 */
class ReaderProgressViewModel(private val c: AppContainer) : ViewModel() {
    private val _history = MutableStateFlow<ReaderHistory?>(null)
    /** `null` — не е влязъл или историята още не е известна (тогава картите не се показват). */
    val history: StateFlow<ReaderHistory?> = _history.asStateFlow()

    /** Целите на влезлия читател по години; `null` — още се четат (картата чака, без да мигне поканата). */
    @OptIn(ExperimentalCoroutinesApi::class)
    val goals: StateFlow<Map<Int, Int>?> = _history.map { it?.readerId }.distinctUntilChanged()
        .flatMapLatest { id ->
            if (id == null) {
                flowOf<Map<Int, Int>?>(emptyMap())
            } else {
                flow<Map<Int, Int>?> {
                    emit(null)
                    emitAll(c.readingGoals.goals(id))
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private var fetched = false

    init {
        viewModelScope.launch {
            if (c.authRepository.state.value is AuthState.Unknown) c.authRepository.restore()
            combine(c.authRepository.state, c.libraryRepository.historyVersion) { a, _ -> a }.collectLatest { a ->
                if (a !is AuthState.SignedIn) {
                    _history.value = null
                    fetched = false
                    return@collectLatest
                }
                val items = runCatching { c.libraryRepository.cachedHistory()?.data }.getOrNull() ?: loadOnce()
                _history.value = items?.let { ReaderHistory(a.readerId, it) }
            }
        }
    }

    private suspend fun loadOnce(): List<HistoryItem>? {
        if (fetched) return null
        fetched = true
        return (c.libraryRepository.history(force = false) as? Outcome.Success)?.value?.data
    }

    fun setGoal(year: Int, count: Int) {
        val id = _history.value?.readerId ?: return
        viewModelScope.launch { runCatching { c.readingGoals.set(id, year, count, c.clock.today()) } }
    }

    fun removeGoal(year: Int) {
        val id = _history.value?.readerId ?: return
        viewModelScope.launch { runCatching { c.readingGoals.remove(id, year) } }
    }
}

@Composable
internal fun readerProgressViewModel(): ReaderProgressViewModel = appViewModel(key = "reader-progress") { ReaderProgressViewModel(it) }

/** Същият екземпляр като в „Моето четене“ (същият ключ) — разделите по УДК не се смятат втори път. */
@Composable
internal fun sharedReadingStatsViewModel(): ReadingStatsViewModel = appViewModel(key = "reading-stats") { ReadingStatsViewModel(it) }

/**
 * „Следваща книга за теб“: личните препоръки на „За теб“ (търсачката и оценките от дневника,
 * както на „Начало“), първите три без прочетеното и заетото ([NextBookPicks]). Празно — няма
 * вход, история, каталог в базата или препоръки (тогава редът не се показва).
 */
class NextBookViewModel(private val c: AppContainer) : ViewModel() {
    private val _books = MutableStateFlow<List<CatalogBook>>(emptyList())
    val books: StateFlow<List<CatalogBook>> = _books.asStateFlow()

    init {
        viewModelScope.launch {
            if (c.authRepository.state.value is AuthState.Unknown) c.authRepository.restore()
            // Наново при вход/изход, нова история и нова търсачка (попълнен индекс) — като „За теб“.
            combine(c.authRepository.state, c.libraryRepository.historyVersion, c.catalogRepository.searcherUpdates.map { }.onStart { emit(Unit) }) { a, _, _ -> a }
                .collectLatest { a -> _books.value = if (a is AuthState.SignedIn) picks() else emptyList() }
        }
    }

    private suspend fun picks(): List<CatalogBook> = try {
        val history = c.libraryRepository.cachedHistory()?.data.orEmpty()
        val searcher = if (history.isEmpty()) null else c.catalogRepository.publishedSearcher()?.data ?: c.catalogRepository.lookupSearcher(network = false)?.data
        if (searcher == null) {
            emptyList()
        } else {
            val loans = c.libraryRepository.cachedLoans()?.data.orEmpty()
            val ratings = ReadingDiaryStore(c.database.readingDiary(), c.clock).ratings(history)
            withContext(Dispatchers.Default) {
                NextBookPicks.pick(searcher.recommend(history, ForYouPicks.LIMIT * 2, ratings), history, loans)
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        emptyList()
    }
}

@Composable
internal fun nextBookViewModel(): NextBookViewModel = appViewModel(key = "next-book") { NextBookViewModel(it) }
