package org.chyavorec.app.ui.screens.catalog

import android.os.Build
import androidx.activity.compose.LocalActivity
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.MessageArea
import org.chyavorec.app.ui.rememberAppSettings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeOut
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.rememberIsTouchExplorationEnabled
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import org.chyavorec.app.ui.components.SearchInput
import org.chyavorec.app.ui.components.TabReselectEffect
import org.chyavorec.app.ui.components.SearchShortcutEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import org.chyavorec.app.ui.components.AppTopBar
import org.chyavorec.app.ui.components.windowHeight
import org.chyavorec.app.ui.components.appFilterChipColors
import org.chyavorec.app.ui.components.animateEntrance
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.input.nestedscroll.nestedScroll
import org.chyavorec.app.ui.components.LeafRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModelWithState
import org.chyavorec.app.ui.components.HideBottomBarOnScroll
import org.chyavorec.app.ui.components.LocalPaneSelection
import org.chyavorec.app.ui.components.LocalUnderBottomBar
import org.chyavorec.app.ui.components.BookSkeletonList
import org.chyavorec.app.ui.components.FirstBook
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.data.catalog.CatalogSearcher
import org.chyavorec.domain.model.Celebrations
import org.chyavorec.app.ui.components.EmptyView
import org.chyavorec.app.ui.components.SkeletonList
import org.chyavorec.app.ui.components.StateContent
import org.chyavorec.app.ui.components.SyncBanner
import org.chyavorec.app.ui.navigation.Routes
import androidx.compose.foundation.layout.offset
import org.chyavorec.app.util.Formatters
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.CatalogQuery
import kotlinx.coroutines.flow.first
import org.chyavorec.domain.model.CatalogSort
import org.chyavorec.domain.model.SearchField
import org.chyavorec.app.ui.components.LocalEnteringUnseen
import org.chyavorec.app.ui.components.rememberTabContentReady
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.runtime.rememberUpdatedState
import org.chyavorec.data.catalog.CatalogTitles
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.focus.onFocusChanged

@Composable
fun fieldLabel(f: SearchField): String = stringResource(
    when (f) {
        SearchField.ALL -> R.string.field_all
        SearchField.TITLE -> R.string.field_title
        SearchField.AUTHOR -> R.string.field_author
        SearchField.ISBN -> R.string.field_isbn
        SearchField.KEYWORD -> R.string.field_keyword
        SearchField.INVENTORY -> R.string.field_inventory
    },
)

/** Подсказката в полето за търсене — цял израз за всяко поле („Търси навсякъде“, „… по ISBN“). */
@Composable
private fun searchHint(f: SearchField): String = stringResource(
    when (f) {
        SearchField.ALL -> R.string.catalog_hint_all
        SearchField.TITLE -> R.string.catalog_hint_title
        SearchField.AUTHOR -> R.string.catalog_hint_author
        SearchField.ISBN -> R.string.catalog_hint_isbn
        SearchField.KEYWORD -> R.string.catalog_hint_keyword
        SearchField.INVENTORY -> R.string.catalog_hint_inventory
    },
)

@Composable
fun sortLabel(s: CatalogSort): String = stringResource(
    when (s) {
        CatalogSort.RELEVANCE -> R.string.sort_relevance
        CatalogSort.TITLE -> R.string.sort_title
        CatalogSort.AUTHOR -> R.string.sort_author
        CatalogSort.YEAR_DESC -> R.string.sort_year_desc
        CatalogSort.YEAR_ASC -> R.string.sort_year_asc
        CatalogSort.NEWEST -> R.string.sort_newest
    },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(navigate: (String) -> Unit) {
    val vm = appViewModelWithState { c, saved -> CatalogViewModel(c.catalogRepository, savedState = saved) }
    val state by vm.state.collectAsStateWithLifecycle()
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val shelfState = rememberLazyListState()
    val q = state.query
    // Таблет: книгата, отворена отдясно, е отбелязана в списъка (и на полицата).
    val selectedInv = LocalPaneSelection.current?.let(Routes::bookInv)
    // Поява с анимация само при първото показване на резултатите — не при всяко ново търсене
    // (вече започналата анимация на първите редове не се прекъсва, виж animateEntrance).
    var rowsIntroduced by rememberSaveable { mutableStateOf(false) }
    val hasResults = state.results.isNotEmpty()
    LaunchedEffect(hasResults) { if (hasResults) rowsIntroduced = true }
    val staggered = if (rowsIntroduced) 0 else 10
    // Смяна на раздел: в първия кадър — лентата, търсенето и полетата, редовете — в следващия.
    // Иначе целият екран (с ~8 реда и корици, мерени двукратно заради споделените преходи) се
    // строи в един кадър от 40–60 ms. Входящият раздел е невидим в началото на прехода (fadeIn със
    // закъснение), затова отлагането не се вижда (виж rememberTabContentReady).
    val rowsReady = rememberTabContentReady()
    // Назад от книга (с бутон): в първия кадър — само редът на книгата, към който „прелита“ корицата ѝ;
    // другите видими редове са празни места със същата височина (виж ListReturnRows), истинските — в
    // следващите два кадъра (през ред). Иначе и тук целият екран се строи в един кадър от 35–45 ms.
    // Екранът почти не се вижда в началото на прехода (fadeIn от 0: под 3 % в третия кадър), затова не
    // се забелязва; при жеста „назад“ (вижда се веднага) — без отлагане.
    val density = LocalDensity.current
    val layoutKey = ListLayoutKey(LocalWindowInfo.current.containerSize.width, density.density, density.fontScale)
    val entering = LocalEnteringUnseen.current
    val returnStage = remember { mutableIntStateOf(if (entering && rowsReady && vm.returnRows.opened != null) RETURN_FIRST else RETURN_ALL) }
    if (returnStage.intValue != RETURN_ALL) LaunchedEffect(Unit) {
        // Смяната е в самия кадър (преди композицията му) — редовете са в него, не в следващия.
        withFrameNanos { returnStage.intValue = RETURN_HALF }
        withFrameNanos { returnStage.intValue = RETURN_ALL }
    }
    // Отварянето на книга от списъка и празните места при връщане — запомнени функции (най-новите
    // стойности са в State): ламбдата на реда държи само тях и книгата. Иначе (ламбда с текущото
    // състояние и подреждането) всяко ново състояние — две на всяка буква в търсенето — строи наново
    // всички видими редове, вместо да ги прескочи (виж CatalogResultList).
    val currentLayoutKey = rememberUpdatedState(layoutKey)
    val currentPage = rememberUpdatedState(state.page)
    val currentNavigate = rememberUpdatedState(navigate)
    val openFromList = remember(vm, listState) {
        { b: CatalogBook ->
            // Видимите редове сега — за първия кадър при връщане от книгата.
            val page = currentPage.value
            val visible = listState.layoutInfo.visibleItemsInfo.mapNotNull { item ->
                (item.key as? Long)?.let { inv -> page.firstOrNull { it.book.inv == inv }?.book }?.let { it to item.size }
            }
            vm.returnRows.onOpen(b.inv, currentLayoutKey.value, visible)
            currentNavigate.value(Routes.book(b.inv))
        }
    }
    val standInOf = remember(vm) { { b: CatalogBook -> vm.returnRows.standIn(b, currentLayoutKey.value) } }
    val loadMore = remember(vm) { { vm.loadMore() } }
    // Отворен ли е заради търсене от друг екран — преди ефекта долу да го поеме.
    val requested = remember { CatalogSearchRequests.waiting }
    // Заявка от друг екран (скенера): „Търси в каталога“ с предварително попълнен ISBN/заглавие.
    LaunchedEffect(Unit) {
        CatalogSearchRequests.pending.collect { r ->
            if (r != null) {
                CatalogSearchRequests.pending.value = null
                val department = r.departmentHint?.let { hint ->
                    // Отделите идват с данните на каталога — при студен старт ги чакаме малко.
                    val facets = vm.state.value.facets
                        ?: kotlinx.coroutines.withTimeoutOrNull(3_000) { vm.state.first { it.facets != null }.facets }
                    facets?.departments?.firstOrNull { it.contains(hint, ignoreCase = true) }
                }
                // Без такъв отдел (или още без данни) — търсене по самата подсказка.
                val text = if (r.departmentHint != null && department == null) r.departmentHint else r.text
                vm.update { CatalogQuery(text = text, field = r.field, department = department, onlyAvailable = r.onlyAvailable, sort = if (r.newest) CatalogSort.NEWEST else it.sort) }
                listState.scrollToItem(0)
            }
        }
    }
    // Изглед „списък“/„полица“ — пази се в настройките.
    val container = LocalAppContainer.current
    val settings = rememberAppSettings()
    val shelf = settings?.catalogShelf ?: false
    val scope = rememberCoroutineScope()
    val reduced = rememberReducedMotion()
    TabReselectEffect(Routes.CATALOG) { (if (shelf) shelfState else listState).animateScrollToItem(0) }
    // Ctrl+F или „/“ от клавиатурата — фокус в полето за търсене.
    val searchFocus = remember { FocusRequester() }
    var searchFocused by remember { mutableStateOf(false) }
    SearchShortcutEffect(Routes.CATALOG) {
        runCatching { searchFocus.requestFocus() }
        keyboard?.show()
    }
    // В началото — само при резултати за нова заявка или филтър. Опресненият във фонов режим
    // индекс (същата заявка) пази мястото в списъка; връщането от книга — също (помни се).
    // Ниска височина (телефон хоризонтално, разделен екран): горната лента се скрива при
    // превъртане и се връща при обратно превъртане — иначе за резултатите остава малко място.
    val compactHeight = windowHeight() < 480.dp
    // Голямата книга при първото отваряне за деня (виж FirstCatalogueBook) — над skeleton-а, после в началото на списъка.
    val firstBook = remember { FirstCatalogueBook() }
    val firstVisible = firstBook.update(
        seen = rememberFirstBookSeen(container), shelf = settings?.catalogShelf,
        direct = !requested && selectedInv == null, plain = q == CatalogQuery(), fits = !compactHeight,
        // Мястото в списъка се помни между посещенията; чете се без абонамент — превъртането не прекомпозира екрана.
        atTop = Snapshot.withoutReadObservation { listState.firstVisibleItemIndex == 0 },
        hasResults = state.results.isNotEmpty(), searchId = state.searchId,
    )
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    // Тръгва (и се брои за показана), щом екранът застане — не по време на прехода към него.
    val settledHere = lifecycle.isAtLeast(Lifecycle.State.RESUMED)
    var listHadBook by rememberSaveable { mutableStateOf(false) }
    // Връщане в списък, оставен с книгата в началото: нея я няма — без отместването от нейната височина.
    DisposableEffect(Unit) {
        if (listHadBook && listState.firstVisibleItemIndex == 0) listState.requestScrollToItem(0)
        listHadBook = false
        onDispose { }
    }
    LaunchedEffect(firstVisible == true, settledHere) {
        if (firstVisible != true) return@LaunchedEffect
        listHadBook = true
        if (settledHere) container.appScope.launch { container.celebrations.claim { Celebrations.dailyCatalogue(container.clock.today(), it) } }
    }
    // Докато се решава и докато първото търсене върви, остава skeleton-ът: без мигване на празен списък.
    val awaiting = firstVisible == null || (firstVisible && state.awaitingFirst)
    val shownEngine = if (awaiting && state.engine.data != null) ScreenState<CatalogSearcher>(loading = true) else state.engine
    val barScroll = TopAppBarDefaults.enterAlwaysScrollBehavior()
    var scrolledFor by rememberSaveable { mutableIntStateOf(state.searchId) }
    LaunchedEffect(state.searchId) {
        if (state.searchId == scrolledFor) return@LaunchedEffect
        scrolledFor = state.searchId
        listState.scrollToItem(0)
        shelfState.scrollToItem(0)
        // Списъкът е в началото — лентата също се показва отново.
        barScroll.state.heightOffset = 0f
    }
    // „Изненадай ме“: бутонът в лентата или разклащане (само докато каталогът е отпред).
    val surprise = appViewModelWithState { c, saved -> SurpriseViewModel({ searcher -> surpriseTastes(c, searcher) }, saved = saved) }
    val surpriseUi by surprise.ui.collectAsStateWithLifecycle()
    val screenReader = rememberIsTouchExplorationEnabled()
    val roll = { surprise.roll(vm.state.value.engine.data) }
    // След спиране на процеса — същото предложение, щом каталогът е зареден.
    val searcher = state.engine.data
    LaunchedEffect(searcher) { surprise.restore(searcher) }
    // Към друг раздел — изненадата се затваря, не чака отворена (при завъртане остава).
    val activity = LocalActivity.current
    DisposableEffect(surprise) { onDispose { if (activity?.isChangingConfigurations != true) surprise.close() } }
    // Разклащане: по подразбиране вкл., освен ако при първото ползване е включен TalkBack; с TalkBack — никога.
    val shakeSetting = settings?.shakeSurprise
    LaunchedEffect(settings != null, shakeSetting) {
        if (settings != null && shakeSetting == null) container.settings.initShakeSurprise(shakeToSurpriseDefault(screenReader))
    }
    ShakeEffect(enabled = settings != null && !surpriseUi.open && shakeToSurpriseEnabled(shakeSetting, screenReader)) {
        haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
        roll()
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            modifier = if (compactHeight) Modifier.nestedScroll(barScroll.nestedScrollConnection) else Modifier,
            topBar = {
                // Като останалите основни раздели: емблемата + „Каталог“. Източникът (InvLib) е в реда
                // с броя резултати, а логата на каталога и InvLib — в „За приложението“.
                AppTopBar(
                    stringResource(R.string.tab_catalog),
                    scrollBehavior = if (compactHeight) barScroll else null,
                    expandedHeight = if (compactHeight) 56.dp else TopAppBarDefaults.TopAppBarExpandedHeight,
                    // Подредбата, филтрите и изгледът са бутони с думи под търсенето ([CatalogControls]);
                    // в лентата остава само „Изненадай ме“ (с надпис, ако се събира).
                    actions = { SurpriseButton(onClick = roll, labelled = !compactHeight) },
                )
            },
        ) { padding ->
            LeafRefreshBox(state.engine.refreshing, onRefresh = { vm.refresh() }, modifier = Modifier.padding(padding).fillMaxSize()) {
                Column(Modifier.fillMaxSize()) {
                    val searchField: @Composable (Modifier) -> Unit = { m ->
                        SearchInput(
                            value = q.text,
                            onValueChange = vm::setText,
                            placeholder = searchHint(q.field),
                            trailingIcon = {
                                // Празно поле → скенер на баркодове (както в търсачката на началния екран);
                                // с текст → „Изчисти“. Така горната лента не реже заглавието.
                                if (q.text.isNotEmpty()) AppIconButton(Icons.Outlined.Clear, stringResource(R.string.action_clear), onClick = { vm.setText("") })
                                else AppIconButton(FolkIcons.Scan, stringResource(R.string.scan_action), onClick = { navigate(Routes.SCAN) })
                            },
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Search,
                                keyboardType = if (q.field == SearchField.INVENTORY || q.field == SearchField.ISBN) KeyboardType.Number else KeyboardType.Text,
                            ),
                            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                            modifier = m.focusRequester(searchFocus).onFocusChanged { searchFocused = it.isFocused },
                        )
                    }
                    // Полетата държат само избраното поле, не цялата заявка: при всяка буква не се строят наново.
                    val field = q.field
                    val sort = q.sort
                    val filterCount = activeFilterCount(q)
                    val controls: @Composable (Modifier) -> Unit = { m ->
                        CatalogControls(
                            sort = sort,
                            filterCount = filterCount,
                            shelf = shelf,
                            onSort = vm::setSort,
                            onFilters = { showFilters = true },
                            onShelf = { on ->
                                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                scope.launch { container.settings.setCatalogShelf(on) }
                            },
                            modifier = m,
                        )
                    }
                    // Полетата за търсене (Всички / Заглавие / Автор / ISBN…) — само докато се пише (или
                    // е избрано друго поле освен „Всички“): без текст са излишен ред над резултатите.
                    val fieldChipsShown = q.text.isNotEmpty() || field != SearchField.ALL || searchFocused
                    val fieldChips: @Composable (Modifier) -> Unit = { m ->
                        LazyRow(m, contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SearchField.entries) { f ->
                                FilterChip(
                                    field == f,
                                    onClick = {
                                        if (field != f) haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                        vm.setField(f)
                                    },
                                    label = { Text(fieldLabel(f)) },
                                    colors = appFilterChipColors(),
                                )
                            }
                        }
                    }
                    val chipsEnter = if (reduced) EnterTransition.None else fadeIn() + expandVertically()
                    val chipsExit = if (reduced) ExitTransition.None else fadeOut() + shrinkVertically()
                    if (compactHeight) {
                        // Ниско (хоризонтално): търсенето и бутоните — на един ред, за да остане място за резултатите.
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            searchField(Modifier.weight(1f).padding(start = 16.dp))
                            controls(Modifier.weight(1f))
                        }
                        AnimatedVisibility(fieldChipsShown, enter = chipsEnter, exit = chipsExit) { fieldChips(Modifier) }
                    } else {
                        searchField(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp))
                        controls(Modifier.padding(top = 2.dp))
                        AnimatedVisibility(fieldChipsShown, enter = chipsEnter, exit = chipsExit) { fieldChips(Modifier.padding(top = 4.dp)) }
                    }
                    AnimatedVisibility(
                        state.suggestions.isNotEmpty() && q.text.length >= 2,
                        enter = if (reduced) EnterTransition.None else fadeIn() + expandVertically(),
                        // Изчезва веднага (напр. „×“): иначе свиването мести списъка няколко кадъра наред, докато
                        // в него идват новите резултати — всеки кадър го премерва наново.
                        exit = ExitTransition.None,
                    ) {
                        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.suggestions) { s ->
                                SuggestionChip(onClick = { vm.setText(s) }, label = { Text(s, maxLines = 1, overflow = TextOverflow.Ellipsis) })
                            }
                        }
                    }
                    SyncBanner(state.engine.fromCache, state.engine.syncedAt, state.engine.refreshError)
                    StateContent(
                        state = shownEngine,
                        instant = firstVisible == true,
                        onRetry = { vm.refresh() },
                        isEmpty = { false },
                        skeleton = {
                            BookSkeletonList(
                                stringResource(R.string.loading_pages_catalog),
                                first = if (firstVisible == true) firstBook.book else null,
                                loading = shownEngine.showSkeleton && (firstVisible != true || settledHere),
                            )
                        },
                        empty = {},
                        errorSubject = stringResource(R.string.subject_catalog),
                    ) { engine ->
                        val header: @Composable () -> Unit = {
                            Text(
                                // Докато новото търсене тече, резултатите са изчистени — не „0 резултата“, а „Търся…“.
                                (if (state.searching && state.results.isEmpty()) stringResource(R.string.catalog_searching)
                                else catalogCountText(state.totalResults, state.totalCopies)) + "  ·  " +
                                    stringResource(R.string.catalog_data_as_of, Formatters.shortDate(LocalContext.current, engine.generatedOn) ?: "—"),
                                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                // Броят се сменя при писане — TalkBack го казва, без да се мести фокусът.
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                        if (!rowsReady) {
                            Box(Modifier.fillMaxSize())
                        } else if (state.awaitingFirst) {
                            // Каталогът е тук, но първото търсене още върви — не „Не открихме книги“.
                            SkeletonList()
                        } else if (state.results.isEmpty() && !state.searching) {
                            MessageArea(Alignment.TopCenter, Modifier.padding(LocalUnderBottomBar.current)) {
                                EmptyView(
                                    stringResource(R.string.catalog_no_results), stringResource(R.string.catalog_no_results_hint),
                                    icon = Icons.Outlined.SearchOff,
                                )
                            }
                        } else if (shelf) {
                            HideBottomBarOnScroll(shelfState)
                            CatalogShelfView(
                                books = state.pageBooks,
                                listState = shelfState,
                                header = header,
                                canLoadMore = state.canLoadMore,
                                onLoadMore = vm::loadMore,
                                onOpen = { navigate(Routes.book(it.inv)) },
                                staggered = staggered,
                                selectedInv = selectedInv,
                            )
                        } else {
                            // Азбучният показалец — само при дълъг азбучен списък без текст (буквите идват от търсачката).
                            val letters = if (state.lettersQuery == q && CatalogTitles.lettersApply(q)) state.letters else emptyList()
                            HideBottomBarOnScroll(listState)
                            Box(Modifier.fillMaxSize()) {
                                // Книгата е в самия първи елемент (с броя резултати): местата на редовете остават същите.
                                val withBook: @Composable () -> Unit = {
                                    Column {
                                        // Списъкът е по-тесен с показалеца — книгата остава в средата на екрана, както над skeleton-а.
                                        FirstBook(
                                            firstBook.book, playing = settledHere,
                                            modifier = Modifier.offset(x = if (letters.isNotEmpty()) ScrubberWidth / 2 else 0.dp),
                                        )
                                        header()
                                    }
                                }
                                CatalogResultList(
                                    page = state.page,
                                    canLoadMore = state.canLoadMore,
                                    listState = listState,
                                    header = if (firstVisible == true) withBook else header,
                                    staggered = staggered,
                                    returnStage = returnStage,
                                    standIn = standInOf,
                                    onOpen = openFromList,
                                    onLoadMore = loadMore,
                                    selectedInv = selectedInv,
                                    modifier = if (letters.isNotEmpty()) Modifier.padding(end = ScrubberWidth) else Modifier,
                                )
                                if (letters.isNotEmpty()) {
                                    // Буквата може да е далеч напред в списъка на страници: първо се дочита до нея.
                                    // Само последната буква (при плъзгане — новата изпреварва старата).
                                    val jumps = remember { Channel<Int>(Channel.CONFLATED) }
                                    LaunchedEffect(jumps, listState) {
                                        jumps.receiveAsFlow().collectLatest { position ->
                                            if (!vm.showThrough(position)) return@collectLatest
                                            // Дочетените редове влизат в списъка със следващата композиция — превърта се
                                            // едва когато са в него (иначе скокът спира в края на старата страница).
                                            kotlinx.coroutines.withTimeoutOrNull(JUMP_WAIT_MS) {
                                                androidx.compose.runtime.snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > position + 1 }
                                            }
                                            listState.scrollToItem(position + 1)
                                        }
                                    }
                                    AlphabetScrubber(
                                        letters = letters,
                                        listState = listState,
                                        onJump = { jumps.trySend(it) },
                                        modifier = Modifier.align(Alignment.CenterEnd)
                                            // Над долната лента; отдръпне ли се тя, буквите остават на местата си под пръста.
                                            .padding(LocalUnderBottomBar.current)
                                            .padding(vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (surpriseUi.open) {
            SurpriseOverlay(
                surpriseUi,
                // До Android 11 — разбъркване без 3D и без сенки на слоя (вж. SurpriseMotion).
                motion = surpriseMotion(Build.VERSION.SDK_INT, reducedMotion = reduced, screenReader = screenReader),
                onOpen = { b ->
                    surprise.close()
                    navigate(Routes.book(b.inv))
                },
                onAgain = roll,
                onClose = surprise::close,
                onRevealed = surprise::markRevealed,
            )
        }
    }

    if (showFilters) {
        FiltersSheet(state, onDismiss = { showFilters = false }, onChange = vm::update, onClear = vm::clearFilters)
    }
}

/** Колко най-много чака скокът на показалеца дочетените редове да влязат в списъка. */
private const val JUMP_WAIT_MS = 2_000L
