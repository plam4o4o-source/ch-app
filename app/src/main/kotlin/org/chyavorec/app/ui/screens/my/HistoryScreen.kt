package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.bookCoverShared
import org.chyavorec.app.ui.components.appFilterChipColors
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import org.chyavorec.app.ui.components.LeafRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.platform.LocalResources
import org.chyavorec.app.ui.components.LocalConfetti
import org.chyavorec.domain.model.Celebrations
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.chyavorec.app.R
import org.chyavorec.app.data.local.ReadingDiaryEntity
import org.chyavorec.app.data.local.ReadingDiaryStore
import org.chyavorec.app.data.local.toEntry
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.share.ShareImageHost
import org.chyavorec.app.ui.share.rememberShareImageState
import org.chyavorec.domain.model.ReadingDiary
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.components.bookStatusText
import org.chyavorec.app.ui.components.DemoBanner
import org.chyavorec.app.ui.components.EmptyView
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.app.ui.components.PersonalCovers
import org.chyavorec.app.ui.components.SecureScreen
import org.chyavorec.app.ui.components.BookwormSectionHeader
import org.chyavorec.app.ui.components.SkeletonList
import org.chyavorec.app.ui.components.StateContent
import org.chyavorec.app.ui.components.SyncBanner
import org.chyavorec.app.ui.components.SyncStamp
import org.chyavorec.app.ui.components.animateEntrance
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.home.BookRow
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.data.catalog.CatalogSearcher
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.DiaryIndex
import org.chyavorec.domain.model.HistoryItem

/**
 * „Какво съм чел“: историята идва от библиотечния сървър (само за съгласили се
 * читатели); „Подобни книги“ се изчисляват изцяло на телефона от каталога.
 */
class HistoryViewModel(private val c: AppContainer) : ViewModel() {
    private val _state = MutableStateFlow(ScreenState<List<HistoryItem>>())
    val state: StateFlow<ScreenState<List<HistoryItem>>> = _state.asStateFlow()
    private val _recommendations = MutableStateFlow<List<CatalogBook>>(emptyList())
    val recommendations: StateFlow<List<CatalogBook>> = _recommendations.asStateFlow()
    /** Каталожният запис по инвентарен номер — за истинската корица в списъка. */
    private val _catalog = MutableStateFlow<Map<Long, CatalogBook>>(emptyMap())
    val catalog: StateFlow<Map<Long, CatalogBook>> = _catalog.asStateFlow()
    val selectedYear = MutableStateFlow<Int?>(null)
    val isDemo = c.readerServices.isDemo

    /** „Читателски дневник“: оценките и бележките (само на телефона). */
    val diary = ReadingDiaryStore(c.database.readingDiary(), c.clock)
    val diaryEntries: StateFlow<List<ReadingDiaryEntity>> =
        diary.entries.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @Volatile private var searcher: CatalogSearcher? = null
    @Volatile private var lastHistory: List<HistoryItem>? = null

    init {
        // Нова оценка променя „Подобни книги“ (харесаното тежи повече).
        viewModelScope.launch {
            diary.entries.map { ReadingDiary.ratings(it.map(ReadingDiaryEntity::toEntry)) }.distinctUntilChanged().drop(1)
                .collect { lastHistory?.let { h -> recommend(h) } }
        }
        viewModelScope.launch {
            if (c.authRepository.state.value is AuthState.Unknown) c.authRepository.restore()
            c.authRepository.state.collect { s ->
                if (s is AuthState.SignedIn) {
                    if (_state.value.data == null) load(force = false)
                } else if (s !is AuthState.Unknown) { // изход или временно нечетима сесия
                    _state.value = ScreenState(loading = false, error = AppError.Unauthorized)
                    _recommendations.value = emptyList()
                }
            }
        }
    }

    fun refresh() = load(force = true)

    /** Cache-first: кешираната история веднага, от мрежата — само ако е по-стара от 10 минути (или при [force]). */
    private fun load(force: Boolean) = viewModelScope.launch {
        if (force || _state.value.data != null) {
            _state.update { it.startRefresh() }
        } else {
            val cached = c.libraryRepository.cachedHistory()
            _state.update { cur ->
                when {
                    cur.data != null -> cur
                    cached != null -> cached.asQuietState()
                    else -> cur.startRefresh()
                }
            }
        }
        val r = c.libraryRepository.history(force)
        _state.update { it.with(r) }
        (r as? Outcome.Success)?.value?.data?.let { recommend(it) }
    }

    private suspend fun recommend(history: List<HistoryItem>) {
        // През индекса в базата: само прочетените книги и кандидатите за препоръки, не целият каталог.
        val cat = searcher ?: c.catalogRepository.lookupSearcher()?.data?.also { searcher = it } ?: return
        lastHistory = history
        val ratings = diary.ratings(history)
        val (books, recs) = withContext(Dispatchers.Default) {
            cat.books(history.mapNotNull { it.inv }.distinct()) to cat.recommend(history, 12, ratings)
        }
        _catalog.value = books
        _recommendations.value = recs
    }
}

@Composable
fun HistoryScreen(onBack: () -> Unit, navigate: (String) -> Unit, onLogin: () -> Unit) {
    val vm = appViewModel(key = "history") { HistoryViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    val recs by vm.recommendations.collectAsStateWithLifecycle()
    val catalog by vm.catalog.collectAsStateWithLifecycle()
    val year by vm.selectedYear.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val c = LocalAppContainer.current
    val context = LocalContext.current
    val diaryEntries by vm.diaryEntries.collectAsStateWithLifecycle()
    val entryByKey = remember(diaryEntries) { diaryEntries.associateBy { it.bookKey } }
    val diaryIndex = remember(diaryEntries) { DiaryIndex(diaryEntries.map(ReadingDiaryEntity::toEntry)) }
    // Въпросът „Хареса ли ти?“ — един наведнъж, само сред последните три върнати книги (ReadingDiary.promptLoanIds).
    val prompts = remember(state.data, diaryEntries) {
        state.data?.let { ReadingDiary.promptLoanIds(it, diaryEntries.map(ReadingDiaryEntity::toEntry), c.clock.today()) }.orEmpty()
    }
    // „Препоръчай“ — картата се рисува извън екрана и се подава на системното „Сподели“.
    val share = rememberShareImageState()
    ShareImageHost(share)
    var recommend by remember { mutableStateOf<ReadingDiaryEntity?>(null) }
    // Прочетените книги са лични — не в „Скорошни“ и в снимки на екрана.
    SecureScreen()
    val guest = rememberIsGuest()
    // 10-ата (25-ата, 50-ата …) прочетена книга: конфети и ред в снекбара — веднъж за всяко число.
    val snackbar = remember { SnackbarHostState() }
    ReadMilestone(state.data, snackbar)

    // Личен екран: корици само генерирани — заявки до Open Library по ISBN биха издали прочетеното.
    PersonalCovers {
        Scaffold(topBar = { BackTopBar(stringResource(R.string.history_title), onBack) }, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
            // imePadding: полето за бележка в дневника се довежда над клавиатурата.
            LeafRefreshBox(
                state.refreshing, onRefresh = { vm.refresh() },
                modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding().fillMaxSize(),
            ) {
                Column {
                    DemoBanner(vm.isDemo)
                    val err = state.error
                    if (state.data == null && err != null && (err == AppError.Unauthorized || err is AppError.NotAvailable)) {
                        // Гост — покана за вход (с дневника в нея); изтекла сесия — „влез отново“ и бележка за дневника.
                        if (guest && err == AppError.Unauthorized) {
                            Column(Modifier.verticalScroll(rememberScrollState())) { GuestInvitation(GuestHistory, onLogin) }
                            return@Column
                        }
                        NeedsLogin(err, onLogin)
                        if (err == AppError.Unauthorized) {
                            Text(
                                stringResource(R.string.diary_signin), style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 8.dp),
                            )
                        }
                        return@Column
                    }
                    SyncBanner(state.fromCache, state.syncedAt, state.refreshError)
                    StateContent(
                        state = state,
                        onRetry = { vm.refresh() },
                        isEmpty = { it.isEmpty() },
                        skeleton = { SkeletonList() },
                        empty = { EmptyView(stringResource(R.string.history_empty), stringResource(R.string.history_empty_hint), icon = Icons.Outlined.AutoStories) },
                        errorSubject = stringResource(R.string.subject_history),
                    ) { items ->
                        // Групиране по година на заемане (най-новите първо); без дата — най-отдолу.
                        // Пресмята се наново само при нови данни или друга избрана година (не при всяка рекомпозиция).
                        val byYear = remember(items) { items.groupBy { it.year }.toSortedMap(compareByDescending<Int?> { it ?: Int.MIN_VALUE }) }
                        val years = remember(byYear) { byYear.keys.toList() }
                        val shown = remember(byYear, year) { if (year == null) byYear else byYear.filterKeys { it == year } }
                        LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
                            if (years.size > 1) {
                                item("years") {
                                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        item {
                                            FilterChip(year == null, onClick = { vm.selectedYear.value = null }, label = { Text(stringResource(R.string.history_year_all)) }, colors = appFilterChipColors())
                                        }
                                        items(years) { y ->
                                            FilterChip(
                                                year == y,
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                                    vm.selectedYear.value = if (year == y) null else y
                                                },
                                                label = { Text(y?.toString() ?: "—") },
                                                colors = appFilterChipColors(),
                                            )
                                        }
                                    }
                                }
                            }
                            shown.forEach { (y, list) ->
                                item("year-$y") {
                                    Row(Modifier.fillMaxWidth().padding(horizontal = ScreenGutter, vertical = 10.dp), verticalAlignment = Alignment.Bottom) {
                                        Text(y?.toString() ?: "—", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f).semantics { heading() })
                                        Text(
                                            pluralStringResource(R.plurals.history_year_count, list.size, list.size),
                                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                itemsIndexedKeyed(list) { i, item ->
                                    Column(Modifier.animateEntrance(i)) {
                                        HistoryRow(item, catalog[item.inv], onOpen = { inv -> navigate(Routes.book(inv, personal = true)) })
                                        HistoryDiary(
                                            item, diaryIndex.of(item)?.let { entryByKey[it.bookKey] }, item.loanId in prompts,
                                            vm.diary, onRecommend = { recommend = it },
                                        )
                                    }
                                }
                            }
                            item("source") {
                                if (!state.fromCache) SyncStamp(state.syncedAt)
                                Text(
                                    stringResource(R.string.history_source_note),
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = ScreenGutter, vertical = 6.dp),
                                )
                            }
                            if (recs.isNotEmpty()) {
                                item("similar-h") {
                                    // Подбраните книги — с червейчето книгояд вдясно.
                                    BookwormSectionHeader(
                                        stringResource(R.string.history_similar), label = stringResource(R.string.label_library),
                                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                                    )
                                }
                                item("similar") { BookRow(recs) { navigate(Routes.book(it.inv, personal = true)) } }
                                item("similar-note") {
                                    Row(Modifier.padding(horizontal = ScreenGutter, vertical = 10.dp), verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Outlined.Info, null, modifier = Modifier.size(16.dp).padding(top = 1.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(Modifier.width(8.dp))
                                        Text(stringResource(R.string.history_similar_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        recommend?.let { e ->
            RecommendSheet(e, onDismiss = { recommend = null }) { include ->
                recommend = null
                share.share(recommendRequest(context, c.config.siteBaseUrl, e, include))
            }
        }
    }
}

/**
 * Кръглото число прочетени книги ([Celebrations.readMilestone]): когато историята го достигне за
 * пръв път — конфетито за постижение и ред в снекбара (TalkBack го чете; конфетито е украса).
 * Решението и записът са в една транзакция — веднъж, колкото и пъти да се отвори екранът.
 */
@Composable
private fun ReadMilestone(history: List<HistoryItem>?, snackbar: SnackbarHostState) {
    val c = LocalAppContainer.current
    val confetti = LocalConfetti.current
    val resources = LocalResources.current
    // В обхвата на екрана, не на ефекта: свежата история веднага след кешираната не бива да прекъсне
    // вече решеното празнуване (записът е направен — второ няма да има).
    val scope = rememberCoroutineScope()
    LaunchedEffect(history) {
        val items = history ?: return@LaunchedEffect
        val count = Celebrations.readBooks(items)
        if (count < Celebrations.READ_MILESTONES.first()) return@LaunchedEffect
        scope.launch {
            val milestone = c.celebrations.claim { Celebrations.readMilestone(count, it) } ?: return@launch
            confetti?.celebrate()
            snackbar.showSnackbar(resources.getQuantityString(R.plurals.milestone_read_books, milestone, milestone))
        }
    }
}

/** Елементи с ключ по loanId (стабилни при филтриране по година). */
private fun androidx.compose.foundation.lazy.LazyListScope.itemsIndexedKeyed(list: List<HistoryItem>, content: @Composable (Int, HistoryItem) -> Unit) {
    list.forEachIndexed { i, item -> item(key = "h-" + item.loanId, contentType = "history") { content(i, item) } }
}

@Composable
private fun HistoryRow(item: HistoryItem, book: CatalogBook?, onOpen: (Long) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    // Корица: от каталога, ако екземплярът е в него; иначе „издателска“ корица само със заглавието.
    val cover = book ?: CatalogBook(inv = item.inv ?: 0L, author = item.author, title = item.title)
    val inv = book?.inv
    // Заглавието е текст в реда — корицата не се чете; наличността (лентата под нея) — от реда.
    val status = book?.let { bookStatusText(it.status) }
    Row(
        modifier.fillMaxWidth()
            .then(if (inv != null) Modifier.clickable { onOpen(inv) } else Modifier)
            .then(if (status != null) Modifier.semantics { stateDescription = status } else Modifier)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BookCover(cover, width = 48.dp, showStatusDot = book != null, modifier = if (inv != null) Modifier.bookCoverShared(inv) else Modifier, decorative = true)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (item.author.isNotBlank()) {
                Text(item.author, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            val out = Formatters.shortDate(context, item.dateOut) ?: "—"
            val back = Formatters.shortDate(context, item.dateIn)
            Text(
                if (back != null) stringResource(R.string.history_range, out, back)
                else stringResource(R.string.history_range_open, out),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Spacer(Modifier.height(2.dp))
}
