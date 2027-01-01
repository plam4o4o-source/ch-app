package org.chyavorec.app.ui.screens.catalog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.chyavorec.app.ui.RefreshOnReconnect
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.app.ui.components.toState
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.core.Synced
import org.chyavorec.data.catalog.CatalogLetter
import org.chyavorec.data.catalog.CatalogTitle
import org.chyavorec.data.catalog.CatalogTitleResults
import org.chyavorec.data.catalog.CatalogTitles
import org.chyavorec.data.catalog.CatalogSearcher
import org.chyavorec.data.repository.CatalogRepository
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.CatalogFacets
import org.chyavorec.domain.model.CatalogQuery
import org.chyavorec.domain.model.CatalogSort
import org.chyavorec.domain.model.Contacts
import org.chyavorec.domain.model.SearchField

data class CatalogUiState(
    /** Търсачката (пълнотекстовият индекс в базата или индексът в паметта) и състоянието ѝ. */
    val engine: ScreenState<CatalogSearcher> = ScreenState(),
    val query: CatalogQuery = CatalogQuery(),
    /**
     * Прочетените заглавия (екземплярите на едно заглавие са един ред): с текст — всички; без
     * текст (през индекса в базата) — само страниците дотук, останалите се четат при „Още“
     * ([totalResults] е броят на всички заглавия, [totalCopies] — на екземплярите в тях).
     */
    val results: List<CatalogTitle> = emptyList(),
    val totalResults: Int = 0,
    val totalCopies: Int = 0,
    /**
     * Азбучният показалец (първото място на всяка буква) — само без текст и при азбучна подредба;
     * важи за заявката [lettersQuery] (при друга — подредба, филтър — не се показва до новото търсене).
     */
    val letters: List<CatalogLetter> = emptyList(),
    val lettersQuery: CatalogQuery? = null,
    val shown: Int = PAGE,
    val facets: CatalogFacets? = null,
    val suggestions: List<String> = emptyList(),
    val searching: Boolean = false,
    /**
     * Брояч на търсенията с нова заявка (текст, поле, филтър, подредба) — само при него
     * списъкът се връща в началото; опресненият индекс със същата заявка не го сменя.
     */
    val searchId: Int = 0,
) {
    /**
     * Изчислява се веднъж за състояние (не при всяка рекомпозиция). Без повторени инв. №
     * (ключовете на списъка) — дори ако страница от сменен индекс повтори вече показана книга.
     */
    val page: List<CatalogTitle> = results.take(shown).distinctBy { it.book.inv }
    /** Показаните книги (по една на заглавие) — за изгледа „Рафт“. */
    val pageBooks: List<CatalogBook> = page.map { it.book }
    val canLoadMore: Boolean get() = shown < totalResults

    /**
     * Състоянието с резултатите за [q]. Ново търсене ([searchId]) е само ако показаните досега са за
     * друга заявка: при отваряне началната се търси и от зареждането, и от полето (по едно и също
     * време на по-бавен телефон) — второто не е търсене на читателя.
     */
    fun withResults(q: CatalogQuery, found: CatalogTitleResults, letters: List<CatalogLetter>, suggestions: List<String>, limit: Int): CatalogUiState = copy(
        results = found.titles, totalResults = found.total, totalCopies = found.copies, letters = letters, lettersQuery = q,
        shown = limit, suggestions = suggestions, searching = false,
        searchId = if (lettersQuery == q) searchId else searchId + 1,
    )

    /** Още няма резултати от нито едно търсене — празният списък не значи „не открихме“. */
    val awaitingFirst: Boolean get() = results.isEmpty() && lettersQuery == null

    /**
     * Състоянието след „Още“ до [next]: [reread] — списъкът е прочетен наново (индексът е
     * сменен); иначе [more] се дописва без вече показаните книги (същият инв. №).
     */
    fun withMore(next: Int, more: List<CatalogTitle>?, reread: CatalogTitleResults? = null): CatalogUiState = when {
        reread != null -> copy(results = reread.titles, totalResults = reread.total, totalCopies = reread.copies, shown = next)
        // Празна страница (данните са се сменили) — списъкът свършва тук.
        more.isNullOrEmpty() -> copy(totalResults = results.size)
        else -> copy(results = (results + more).distinctBy { it.book.inv }, shown = next)
    }

    companion object {
        const val PAGE = 40
        /** Показалецът — само за списъци с поне толкова заглавия (в по-късите се стига и с превъртане). */
        const val LETTERS_MIN_TITLES = 60
    }
}

/**
 * Търсене, поискано от друг екран (скенера, празничния поздрав) — каталогът го поема
 * при показване. [departmentHint] избира отдела, чието име го съдържа (напр. детския);
 * [newest] подрежда най-новите книги първи; [onlyAvailable] — само наличните (от разговора с ЯВОРА).
 */
data class CatalogSearchRequest(
    val text: String,
    val field: SearchField = SearchField.ALL,
    val departmentHint: String? = null,
    val newest: Boolean = false,
    val onlyAvailable: Boolean = false,
)

object CatalogSearchRequests {
    val pending = MutableStateFlow<CatalogSearchRequest?>(null)

    /** Каталогът се отваря заради търсене от друг екран (още непоето). */
    val waiting: Boolean get() = pending.value != null

    /** Книгите на автора — каталогът с избран филтър „Автор“ (от книга, от глобалното търсене). */
    fun byAuthor(author: String, navigate: (String) -> Unit) {
        pending.value = CatalogSearchRequest(author.trim(), SearchField.AUTHOR)
        navigate(Routes.CATALOG)
    }
}

@OptIn(FlowPreview::class)
class CatalogViewModel(
    private val repo: CatalogRepository,
    /** Търсенето и debounce-ът вървят извън главната нишка (тестовете подават свой диспечер). */
    private val searchDispatcher: CoroutineDispatcher = Dispatchers.Default,
    /**
     * Търсенето (текст, поле, филтри, подредба) се пази тук: след спиране на процеса във
     * фонов режим каталогът се връща със същата заявка и я търси наново, не с празно поле.
     */
    private val savedState: SavedStateHandle = SavedStateHandle(),
) : ViewModel(), RefreshOnReconnect {

    private val restored: CatalogQuery = savedState.get<String>(QUERY_KEY)
        ?.let { runCatching { Json.decodeFromString(CatalogQuery.serializer(), it) }.getOrNull() }
        ?: CatalogQuery()
    private val _state = MutableStateFlow(CatalogUiState(query = restored))
    val state: StateFlow<CatalogUiState> = _state.asStateFlow()
    private val queryFlow = MutableStateFlow(restored)
    /** Височините на видимите редове при отваряне на книга — за първия кадър при връщане (само за екрана). */
    internal val returnRows = ListReturnRows()
    /** Последното изпълнено търсене: същата търсачка със същата заявка не се търси повторно. */
    @Volatile private var lastSearch: Pair<CatalogSearcher, CatalogQuery>? = null

    init {
        viewModelScope.launch {
            repo.cachedSearcher()?.let { c -> _state.update { it.copy(engine = c.toState().copy(loading = true), facets = c.data.facets) }; runSearch() }
            refresh(force = false)
        }
        // Нова търсачка без опресняване от екрана (напр. индексът в базата е попълнен във
        // фонов режим, докато се е търсило в стария) — поема се и търсенето се повтаря.
        viewModelScope.launch {
            repo.searcherUpdates.collect { s ->
                val shown = _state.value.engine
                if (shown.data == null || shown.data === s.data) return@collect
                _state.update {
                    it.copy(
                        engine = it.engine.copy(data = s.data, syncedAt = s.syncedAt, fromCache = s.fromCache, refreshError = s.refreshError),
                        facets = s.data.facets,
                    )
                }
                runSearch()
            }
        }
        // „Изчисти кеша“: старата търсачка (изпразненият индекс) и резултатите ѝ се забравят,
        // каталогът се зарежда наново — както при първо отваряне, със същата заявка.
        viewModelScope.launch {
            repo.cleared.collect {
                more?.cancel()
                lastSearch = null
                _state.update { CatalogUiState(query = it.query, searching = true, searchId = it.searchId) }
                refresh(force = false)
            }
        }
        // Instant search: търсим 200 ms след последния натиснат клавиш. Началната заявка,
        // вече изпълнена при зареждането, не се търси повторно (вж. [lastSearch]). Нова заявка
        // отменя още незавършеното търсене на старата (collectLatest — точкуването спира).
        viewModelScope.launch(searchDispatcher) { queryFlow.debounce(200).collectLatest { runSearch() } }
    }

    fun refresh(force: Boolean = true) = viewModelScope.launch {
        _state.update { it.copy(engine = it.engine.startRefresh()) }
        val searched = repo.searcher(force)
        // Ако междувременно е публикувана по-нова търсачка (фоново попълване) — тя, не по-старата.
        val r = if (searched is Outcome.Success) repo.publishedSearcher()?.let { Outcome.Success(it) } ?: searched else searched
        _state.update { s -> s.copy(engine = s.engine.with(r), facets = (r as? Outcome.Success)?.value?.data?.facets ?: s.facets) }
        runSearch()
    }

    override val reconnectState: ScreenState<*> get() = _state.value.engine
    override fun refreshOnReconnect() { refresh(false) }

    fun update(transform: (CatalogQuery) -> CatalogQuery) {
        val q = transform(_state.value.query)
        // Същата заявка (пак избраната подредба, „Изчисти“ без филтри): queryFlow не я подава
        // наново и търсене няма — „Търся…“ не бива да се включва.
        if (q == _state.value.query) return
        _state.update { it.copy(query = q, searching = true) }
        queryFlow.value = q
        savedState[QUERY_KEY] = Json.encodeToString(CatalogQuery.serializer(), q)
    }

    fun setText(text: String) = update { it.copy(text = text) }
    fun setField(field: SearchField) = update { it.copy(field = field) }
    fun setSort(sort: CatalogSort) = update { it.copy(sort = sort) }
    fun clearFilters() = update { CatalogQuery(text = it.text, field = it.field, sort = it.sort) }
    /** Четенето на следващата страница от базата (само едно наведнъж). */
    private var more: Job? = null

    fun loadMore() {
        val s = _state.value
        val next = s.shown + CatalogUiState.PAGE
        // Вече прочетено (търсене с текст или прочетена страница) — само се показва.
        if (s.results.size >= minOf(next, s.totalResults)) {
            _state.update { it.copy(shown = it.shown + CatalogUiState.PAGE) }
            return
        }
        if (more?.isActive == true) return
        val engine = s.engine.data ?: return
        more = viewModelScope.launch { readThrough(engine, s.query, s.results.size, next) }
    }

    /**
     * Чете заглавията от [offset] до [next] и ги показва; `false` — междувременно нова заявка,
     * търсачка или друго четене (страницата е за стария списък и не се прилага).
     */
    private suspend fun readThrough(engine: CatalogSearcher, q: CatalogQuery, offset: Int, next: Int): Boolean {
        val page = withContext(searchDispatcher) { engine.searchTitlesMore(q, offset, next - offset) }
        // Индексът е сменен след първата страница (старата и новата търсачка ползват една
        // база) — списъкът се чете наново до същото място, вместо да се допише от друг ред.
        val again = if (page == null) withContext(searchDispatcher) { engine.searchTitlesFirst(q, next) } else null
        var applied = false
        _state.update {
            if (it.query != q || it.engine.data !== engine || it.results.size != offset) it
            else it.withMore(next, page, again).also { applied = true }
        }
        return applied
    }

    /**
     * Азбучният показалец: заглавието на място [position] (и още една страница след него) да е
     * прочетено и показано — списъкът е на страници, а буквата може да е далеч напред.
     * `false` — мястото е извън списъка или четенето е изпреварено (нова заявка) — без превъртане.
     */
    suspend fun showThrough(position: Int): Boolean {
        // Търсачката може да се смени междувременно (попълнен индекс) — тогава още веднъж с новата.
        repeat(SHOW_ATTEMPTS) {
            val s = _state.value
            if (position < 0 || position >= s.totalResults) return false
            val next = (position / CatalogUiState.PAGE + 2) * CatalogUiState.PAGE
            if (s.shown > position && s.results.size > position) return true
            if (s.results.size >= minOf(next, s.totalResults)) {
                _state.update { it.copy(shown = maxOf(it.shown, next)) }
                return true
            }
            val engine = s.engine.data ?: return false
            // „Още“ в ход — изчаква се, после се дочита до буквата.
            more?.join()
            val now = _state.value
            if (now.query != s.query) return false
            if (now.engine.data !== engine) return@repeat
            if (now.results.size >= minOf(next, now.totalResults)) {
                _state.update { it.copy(shown = maxOf(it.shown, next)) }
                return true
            }
            if (readThrough(engine, now.query, now.results.size, next)) return true
        }
        return false
    }

    private suspend fun runSearch() {
        val engine = _state.value.engine.data ?: return
        val q = _state.value.query
        val last = lastSearch
        val sameQuery = last?.second == q
        if (sameQuery && last.first === engine) {
            // Напр. опресняване без нови данни — резултатите (и страницирането) остават.
            _state.update { if (it.query == q) it.copy(searching = false) else it }
            return
        }
        // Същата заявка в нова търсачка (опреснен индекс/katalog.json) — толкова страници,
        // колкото вече са показани, за да не скочи списъкът в началото; нова заявка — първата.
        val limit = if (sameQuery) maxOf(_state.value.shown, CatalogUiState.PAGE) else CatalogUiState.PAGE
        // Без текст — само първата страница и броят (индексът в базата не чете целия каталог).
        val (found, suggestions) = withContext(searchDispatcher) {
            engine.searchTitlesFirst(q, limit) to (if (q.text.length >= 2 && q.field != SearchField.INVENTORY && q.field != SearchField.ISBN) engine.suggestions(q.text, 6) else emptyList())
        }
        // Показалецът — само за дълъг азбучен списък без текст (буквите — от търсачката, не от прочетените страници).
        val letters = if (found.total >= CatalogUiState.LETTERS_MIN_TITLES && CatalogTitles.lettersApply(q)) {
            withContext(searchDispatcher) { engine.titleLetters(q) }
        } else emptyList()
        var applied = false
        _state.update {
            if (it.query != q) it // по-нова заявка вече е в ход
            else {
                applied = true
                it.withResults(q, found, letters, suggestions, limit)
            }
        }
        if (applied) lastSearch = engine to q
    }

    private companion object {
        const val QUERY_KEY = "catalog.query"
        /** Колко пъти показалецът опитва да дочете до буквата при смяна на търсачката. */
        const val SHOW_ATTEMPTS = 3
    }
}

class BookViewModel(private val inv: Long, private val container: org.chyavorec.app.di.AppContainer) : ViewModel(), RefreshOnReconnect {
    data class BookUi(
        val book: CatalogBook? = null,
        /** Каталогът е прочетен и книгата е потърсена в него (`book == null` — наистина я няма). */
        val loaded: Boolean = false,
        /** Каталогът не е наличен (първо пускане без връзка, уиджет/връзка преди зареждане). */
        val error: AppError? = null,
        val copies: List<CatalogBook> = emptyList(),
        val sameAuthor: List<CatalogBook> = emptyList(),
        val generatedOn: String? = null,
        val syncedAt: java.time.Instant? = null,
        val fromCache: Boolean = false,
        /** Защо последното опресняване на каталога не е успяло (за лентата — без лъжливо „няма интернет“). */
        val refreshError: AppError? = null,
        val canHold: Boolean = false,
        val liveStatus: org.chyavorec.domain.model.BookStatus? = null,
        /** Кога читателят е заявил книгата от телефона (вж. [org.chyavorec.data.repository.LibraryRepository.heldAt]). */
        val heldAt: java.time.Instant? = null,
        /** Заявката за книгата е на път. */
        val holding: Boolean = false,
    ) {
        val loading: Boolean get() = !loaded && error == null
    }

    val ui = MutableStateFlow(BookUi())
    val holdResult = MutableStateFlow<Outcome<Unit>?>(null)
    /** За „Попитай библиотеката“: контактите от сайта (кеша), иначе вградените резервни. */
    val contacts = MutableStateFlow<Contacts?>(null)

    init { load() }

    /**
     * „Опитай отново“ и връщане на връзката — ако каталогът не е бил наличен или книгата
     * я няма в него (тогава каталогът се опреснява наново, без ограничението за честота).
     */
    fun retry() {
        val u = ui.value
        if (u.loading || (u.loaded && u.book != null)) return
        load(retrying = u.loaded)
    }

    override val reconnectState: ScreenState<*>
        get() = ui.value.let { ScreenState(data = it.book, loading = it.loading, error = it.error) }

    override fun refreshOnReconnect() = retry()

    private fun load(retrying: Boolean = false) {
        ui.update { it.copy(error = null, loaded = false) }
        viewModelScope.launch {
            // През индекса в базата (без мрежа и без да се разчита целият каталог). Без
            // никакъв кеш — каталогът от мрежата; неуспехът е „няма данни“, а не „няма книга“.
            var synced = container.catalogRepository.lookupSearcher(network = false)
            if (synced == null) {
                when (val r = container.catalogRepository.catalog(false)) {
                    is Outcome.Failure -> {
                        ui.update { it.copy(error = r.error) }
                        return@launch
                    }
                    is Outcome.Success -> synced = container.catalogRepository.lookupSearcher(network = false)
                }
            }
            var found: Synced<CatalogSearcher> = synced ?: run {
                ui.update { it.copy(error = AppError.Parse("katalog.json")) }
                return@launch
            }
            var book = found.data.book(inv)
            // Споделена връзка към книга, добавена след последното сваляне на каталога: той се
            // опреснява веднъж (условна заявка) и книгата се търси пак — едва тогава „няма я“.
            if (book == null) {
                val fresh = container.catalogRepository.refreshForMissing(always = retrying)
                if (fresh != null) {
                    found = fresh
                    book = fresh.data.book(inv)
                }
            }
            val catalog = found.data
            ui.value = BookUi(
                book = book,
                loaded = true,
                copies = book?.let { catalog.copiesOf(it) }.orEmpty(),
                sameAuthor = book?.let { catalog.byAuthor(it.author, it.inv) }.orEmpty(),
                generatedOn = catalog.generatedOn,
                syncedAt = found.syncedAt,
                fromCache = found.fromCache,
                refreshError = found.refreshError,
            )
            if (book == null) return@launch
            val caps = container.authRepository.capabilities()
            // „Заяви книгата“ се показва САМО ако библиотечният сървър го поддържа.
            ui.update { it.copy(canHold = caps.holds) }
            if (caps.holds) container.libraryRepository.heldAt(inv)?.let { at -> ui.update { it.copy(heldAt = at) } }
            if (caps.availability) {
                (container.readerServices.reader.availability(inv) as? Outcome.Success)?.value?.let { s -> ui.update { it.copy(liveStatus = s) } }
            }
        }
    }

    /** Второ докосване, докато заявката тече, не праща втора: отказът ѝ би покрил успеха на първата. */
    fun placeHold() {
        var started = false
        ui.update { u ->
            started = u.heldAt == null && !u.holding
            if (started) u.copy(holding = true) else u
        }
        if (!started) return
        viewModelScope.launch {
            try {
                val r = container.libraryRepository.placeHold(inv)
                // Успех — бутонът става „Заявена“ (и остава такъв при следващо отваряне).
                if (r is Outcome.Success) {
                    val at = container.libraryRepository.heldAt(inv) ?: container.clock.now()
                    ui.update { it.copy(heldAt = at) }
                }
                holdResult.value = r
            } finally {
                ui.update { it.copy(holding = false) }
            }
        }
    }

    fun loadContacts() {
        if (contacts.value != null) return
        viewModelScope.launch {
            val fromSite = (container.siteRepository.contacts(false) as? Outcome.Success)?.value?.data
            contacts.value = fromSite ?: container.fallbackContacts
        }
    }
}
