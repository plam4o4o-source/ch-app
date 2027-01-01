package org.chyavorec.app.ui.screens.catalog

import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.AppButton
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.AppOutlinedButton
import org.chyavorec.app.ui.components.AppSnackbarHost
import org.chyavorec.app.ui.components.ButtonIcon
import org.chyavorec.app.ui.components.ContentHeading
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.MessageArea
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.showAnimated
import org.chyavorec.app.ui.rememberAppSettings
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.domain.model.BookStatus
import org.chyavorec.app.ui.theme.LocalExtendedColors
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeOut
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import org.chyavorec.app.util.DataLabels
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.rememberIsTouchExplorationEnabled
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import org.chyavorec.app.ui.components.AppDropdownMenu
import org.chyavorec.app.ui.components.AppBottomSheet
import org.chyavorec.app.ui.components.rememberExpandedSheetState
import org.chyavorec.app.ui.components.AppAlertDialog
import org.chyavorec.app.ui.components.SearchInput
import org.chyavorec.app.ui.components.TabReselectEffect
import org.chyavorec.app.ui.components.SearchShortcutEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import org.chyavorec.app.ui.components.AppTopBar
import org.chyavorec.app.ui.components.windowHeight
import org.chyavorec.app.ui.components.appFilterChipColors
import org.chyavorec.app.ui.components.animateEntrance
import org.chyavorec.app.ui.components.bookCoverShared
import org.chyavorec.app.ui.components.goldSheen
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.RangeSliderState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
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
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.appViewModelWithState
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.HideBottomBarOnScroll
import org.chyavorec.app.ui.components.LocalPaneSelection
import org.chyavorec.app.ui.components.LocalUnderBottomBar
import org.chyavorec.app.ui.components.underBarPadding
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.components.BookSkeletonList
import org.chyavorec.app.ui.components.FirstBook
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.data.catalog.CatalogSearcher
import org.chyavorec.domain.model.Celebrations
import org.chyavorec.app.ui.theme.CoverTintedTheme
import org.chyavorec.app.ui.components.BookStatusPill
import org.chyavorec.app.ui.components.CopyStatus
import org.chyavorec.app.ui.components.EmptyView
import org.chyavorec.app.ui.components.ErrorView
import org.chyavorec.app.ui.components.InfoRow
import org.chyavorec.app.ui.components.PersonalCovers
import org.chyavorec.app.ui.components.SkeletonList
import org.chyavorec.app.ui.components.StateContent
import org.chyavorec.app.ui.components.SyncBanner
import org.chyavorec.app.ui.components.SyncStamp
import org.chyavorec.app.ui.components.errorMessage
import org.chyavorec.app.ui.components.rememberSuccessFeedback
import org.chyavorec.app.ui.navigation.Routes
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import org.chyavorec.app.ui.components.LibraryContactSheet
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.screens.home.BookRow
import org.chyavorec.app.util.Formatters
import org.chyavorec.app.util.Intents
import org.chyavorec.app.util.rememberDataLabels
import org.chyavorec.app.util.UdcLabels
import org.chyavorec.app.util.udcSectionName
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.CatalogQuery
import kotlinx.coroutines.flow.first
import org.chyavorec.domain.model.CatalogSort
import org.chyavorec.domain.model.SearchField
import org.chyavorec.app.ui.share.ShareImageRequest
import org.chyavorec.app.ui.share.ShareCards
import org.chyavorec.app.ui.share.ShareActionButton
import org.chyavorec.app.ui.share.ShareImageHost
import org.chyavorec.app.ui.share.rememberShareImageState
import org.chyavorec.app.ui.components.openLibraryCoverUrl
import org.chyavorec.app.ui.components.LocalOnlineCovers
import org.chyavorec.app.ui.components.LocalEnteringUnseen
import org.chyavorec.app.ui.components.rememberTabContentReady
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.IntState
import androidx.compose.runtime.rememberUpdatedState
import org.chyavorec.data.catalog.CatalogTitle
import org.chyavorec.data.catalog.CatalogTitles
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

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

/** Назад от книга: в първия кадър само редът ѝ, после всеки втори от другите, после всички (виж [CatalogScreen]). */
internal const val RETURN_FIRST = 0
internal const val RETURN_HALF = 1
internal const val RETURN_ALL = 2

/** Колко най-много чака скокът на показалеца дочетените редове да влязат в списъка. */
private const val JUMP_WAIT_MS = 2_000L

/**
 * Списъкът с резултатите в каталога. Прескача се цял, когато страницата е същата (нова заявка със
 * същите резултати — напр. още една буква, преди търсенето да е свършило), а при нова страница —
 * редовете със същата книга: [onOpen] и [standIn] трябва да са едни и същи (запомнени) функции, а
 * ламбдата на реда държи само тях и книгата. [returnStage] — етапът при връщане от книга (RETURN_*):
 * [standIn] дава височината (px) на празното място вместо реда или null. [row] — самият ред (за тестове):
 * вторият аргумент е дали корицата е пълна (виж [ArrivingRows]). [selectedInv] — книгата, отворена
 * отдясно на списъка (таблет): редът ѝ е отбелязан.
 */
@Composable
internal fun CatalogResultList(
    page: List<CatalogTitle>,
    canLoadMore: Boolean,
    listState: LazyListState,
    header: @Composable () -> Unit,
    staggered: Int,
    returnStage: IntState,
    standIn: (CatalogBook) -> Int?,
    onOpen: (CatalogBook) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    selectedInv: Long? = null,
    row: @Composable (CatalogTitle, Boolean, () -> Unit, Modifier) -> Unit = { t, filled, onClick, m ->
        BookListItem(t.book, onClick, m, coverFilled = filled, copies = t.copies, onShelf = t.onShelf, isSelected = t.book.inv == selectedInv)
    },
) {
    val density = LocalDensity.current
    // Нови резултати в показания списък: новите редове в кадъра на смяната са с празна корица (виж ArrivingRows).
    val arriving = remember { ArrivingRows() }
    androidx.compose.runtime.SideEffect { arriving.show(page) }
    LaunchedEffect(page) { withFrameNanos { arriving.settle(page) } }
    LazyColumn(modifier, state = listState, contentPadding = underBarPadding(bottom = 24.dp)) {
        item(contentType = "header") { header() }
        // Ред на заглавие (екземплярите му са един ред); ключът — показаният екземпляр, който отваря книгата.
        itemsIndexed(page, key = { _, t -> t.book.inv }, contentType = { _, _ -> "book" }) { i, t ->
            val b = t.book
            // Махнатите редове (ново търсене при писане, подредба) изчезват веднага, без избледняване:
            // иначе остават в композицията, докато избледнеят, и новите редове не могат да заемат
            // местата им наново (строят се изцяло) — кадърът със сменените резултати е по-дълъг.
            val animation = Modifier.animateItem(fadeOutSpec = null)
            val stage = returnStage.intValue
            val standInPx = if (stage == RETURN_FIRST || (stage == RETURN_HALF && i % 2 == 1)) standIn(b) else null
            if (standInPx != null) {
                Spacer(animation.fillMaxWidth().height(with(density) { standInPx.toDp() }))
            } else {
                var filled by remember { mutableStateOf(!arriving.isArriving(page)) }
                if (!filled) LaunchedEffect(Unit) { withFrameNanos { filled = true } }
                row(t, filled, { onOpen(b) }, animation.animateEntrance(i, maxStaggered = staggered))
            }
        }
        if (canLoadMore) {
            item(contentType = "more") {
                AppOutlinedButton(onClick = onLoadMore, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(stringResource(R.string.action_load_more))
                }
            }
        }
    }
}

/**
 * Нови резултати в показания списък (буква в търсенето, филтър, подредба): редовете, построени в
 * кадъра, в който страницата се сменя (до ~7 видими), са с празна корица — само основата ѝ (същият
 * размер, цвят и рамка); заглавието, авторът и лентата върху нея, както и истинската корица, идват в
 * следващия кадър. Иначе всички нови редове с кориците се строят в един кадър от 20–35 ms (на
 * емулатор). Височината на реда не се променя (корицата е с твърд размер), а новите редове и без това
 * се появяват с избледняване (animateItem) — разликата не се вижда; за екранния четец корицата е
 * украса (текстът е до нея). Първата показана страница (влизане в раздела, връщане от книга) и
 * редовете при превъртане — веднага цели.
 */
internal class ArrivingRows {
    private var shown: List<*>? = null
    private var arriving: List<*>? = null

    /** След всяка композиция на списъка: друга страница от показаната — новите ѝ редове закъсняват. */
    fun show(page: List<*>) {
        val before = shown
        if (before != null && before != page) arriving = page
        shown = page
    }

    /** В началото на следващия кадър: редовете, построени оттук нататък, са веднага цели. */
    fun settle(page: List<*>) {
        if (arriving === page) arriving = null
    }

    /** Дали ред, построен сега за [page], да вземе корицата в следващия кадър. */
    fun isArriving(page: List<*>): Boolean = arriving === page
}

/**
 * Ред в каталога (~80 dp). Наличността е тиха: при налична книга — точка и „налична“
 * в реда с данните; цветен етикет има само книга, която не е на рафта (жълт/червен).
 * Статусът е и текст, затова цветната лента под корицата тук не е нужна.
 * [copies] > 1 — заглавие с няколко екземпляра (един ред в списъка): „3 екземпляра · 2 на рафта“
 * вместо „налична“; етикет има само ако никой от тях не е на рафта ([onShelf] = 0).
 * [isSelected] — книгата е отворена отдясно (таблет): отбелязана като разделите в „Още“.
 */
@Composable
fun BookListItem(
    b: CatalogBook,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    coverFilled: Boolean = true,
    copies: Int = 1,
    onShelf: Int = if (b.available) 1 else 0,
    isSelected: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val available = if (copies > 1) onShelf > 0 else b.status == BookStatus.AVAILABLE
    Row(
        modifier.fillMaxWidth()
            // Отбелязаният ред е със същия размер — съдържанието му не се мести.
            .then(
                if (isSelected) Modifier.padding(horizontal = SelectedRowInset).clip(shape).background(cs.secondaryContainer).border(1.5.dp, cs.primary, shape)
                else Modifier,
            )
            .clickable(onClick = onClick)
            // „Избрана“ и за TalkBack — само отворената (другите — без „не е избрана“ на всеки ред).
            .then(if (isSelected) Modifier.semantics { selected = true } else Modifier)
            .padding(horizontal = if (isSelected) 16.dp - SelectedRowInset else 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BookCover(b, width = 50.dp, showStatusDot = false, modifier = Modifier.bookCoverShared(b.inv), decorative = true, filled = coverFilled)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            val muted = if (isSelected) cs.onSecondaryContainer else cs.onSurfaceVariant
            Text(
                b.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis,
                color = if (isSelected) cs.onSecondaryContainer else Color.Unspecified,
            )
            if (b.author.isNotBlank()) {
                Text(b.author, style = MaterialTheme.typography.bodyMedium, color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            val labels = rememberDataLabels()
            val meta = listOf(b.year, labels.docType(b.docType), labels.department(b.department)).filter { it.isNotBlank() }.joinToString(" · ")
            val ok = if (isSelected) cs.onSecondaryContainer else LocalExtendedColors.current.ok
            val copiesText = if (copies > 1) pluralStringResource(R.plurals.book_copies, copies, copies) else null
            val shelfText = when {
                copies > 1 && onShelf > 0 -> pluralStringResource(R.plurals.catalog_copies_on_shelf, onShelf, onShelf)
                available -> stringResource(R.string.status_available).lowercase()
                else -> null
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (available) {
                    Spacer(Modifier.size(6.dp).background(ok, CircleShape))
                    Spacer(Modifier.width(5.dp))
                }
                // Един ред: броят екземпляри и колко са на рафта първи, данните след тях (те се съкращават).
                val line = remember(copiesText, shelfText, meta, ok, muted) {
                    buildAnnotatedString {
                        if (copiesText != null) withStyle(SpanStyle(color = muted)) { append(copiesText) }
                        if (shelfText != null) {
                            if (copiesText != null) withStyle(SpanStyle(color = muted)) { append(" · ") }
                            withStyle(SpanStyle(color = ok)) { append(shelfText) }
                        }
                        if (meta.isNotEmpty()) withStyle(SpanStyle(color = muted)) {
                            if (copiesText != null || shelfText != null) append("  ·  ")
                            append(meta)
                        }
                    }
                }
                Text(line, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            // Полупрозрачен върху червеникавия контейнер на отбелязания ред, етикетът е под 4.5:1.
            if (!available) BookStatusPill(b.status, Modifier.padding(top = 4.dp), onTinted = isSelected)
        }
    }
}

/** Отстъпът на отбелязания ред от ръбовете на списъка. */
private val SelectedRowInset = 6.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FiltersSheet(state: CatalogUiState, onDismiss: () -> Unit, onChange: ((CatalogQuery) -> CatalogQuery) -> Unit, onClear: () -> Unit) {
    val facets = state.facets ?: return
    val q = state.query
    AppBottomSheet(onDismissRequest = onDismiss, sheetState = rememberExpandedSheetState()) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.Sheet).padding(bottom = 32.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.catalog_filters), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f).semantics { heading() })
                TextButton(onClick = onClear, enabled = q.hasFilters) { Text(stringResource(R.string.action_clear_filters)) }
            }
            OnlyAvailableRow(q.onlyAvailable) { v -> onChange { it.copy(onlyAvailable = v) } }
            // Стойностите са от каталога (на български) — на английски се показват преведени познатите.
            val labels = rememberDataLabels()
            FacetGroup(stringResource(R.string.filter_doc_type), facets.docTypes, q.docType, label = labels::docType) { v -> onChange { it.copy(docType = v) } }
            val res = LocalResources.current
            FacetGroup(stringResource(R.string.filter_genre), facets.udcSections.map { it.toString() }, q.udcSection?.toString(),
                label = { res.getString(UdcLabels.res(it.toInt())) }) { v -> onChange { it.copy(udcSection = v?.toInt()) } }
            FacetGroup(stringResource(R.string.filter_department), facets.departments, q.department, label = labels::department) { v -> onChange { it.copy(department = v) } }
            FacetGroup(stringResource(R.string.filter_language), facets.languages, q.language, label = labels::language) { v -> onChange { it.copy(language = v) } }
            val min = facets.minYear
            val max = facets.maxYear
            if (min != null && max != null && max > min) {
                Text(stringResource(R.string.filter_year), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
                val from = (q.yearFrom ?: min).toFloat()
                val to = (q.yearTo ?: max).toFloat()
                Text("${from.toInt()} – ${to.toInt()}", style = MaterialTheme.typography.bodyMedium)
                YearRangeSlider(min, max, q.yearFrom, q.yearTo) { yearFrom, yearTo -> onChange { it.copy(yearFrom = yearFrom, yearTo = yearTo) } }
            }
            Spacer(Modifier.height(12.dp))
            AppButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), prominent = true) {
                Text(pluralStringResource(R.plurals.catalog_show_results, state.totalResults, state.totalResults))
            }
        }
    }
}

/**
 * Плъзгачът за годините във филтрите (от [min] до [max], без стъпки). Плъзгачите следват заявката
 * ([yearFrom]/[yearTo]; null — краят на обхвата), а [onChange] получава новите граници (краят на
 * обхвата — като null). Както отмененият RangeSlider(value = …): състоянието е за обхвата (ново при
 * други фасети), а стойностите му се нагласят при всяка композиция.
 */
@Composable
internal fun YearRangeSlider(min: Int, max: Int, yearFrom: Int?, yearTo: Int?, modifier: Modifier = Modifier, onChange: (Int?, Int?) -> Unit) {
    val years = min.toFloat()..max.toFloat()
    val state = remember(years) { RangeSliderState((yearFrom ?: min).toFloat(), (yearTo ?: max).toFloat(), steps = 0, trackRange = years) }
    state.startValue = (yearFrom ?: min).toFloat()
    state.endValue = (yearTo ?: max).toFloat()
    RangeSlider(
        state = state,
        onValueChange = { r -> onChange(r.start.toInt().takeIf { y -> y > min }, r.endInclusive.toInt().takeIf { y -> y < max }) },
        modifier = modifier,
    )
}

/**
 * „Само налични“: целият ред е един превключвател (TalkBack: „Само налични, превключвател,
 * изключен“), докосване и на текста превключва; поне 48 dp висок.
 */
@Composable
internal fun OnlyAvailableRow(checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.filter_only_available), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Switch(checked, onCheckedChange = null)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FacetGroup(title: String, values: List<String>, selected: String?, label: (String) -> String = { it }, onSelect: (String?) -> Unit) {
    if (values.isEmpty()) return
    val haptic = LocalHapticFeedback.current
    Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp, bottom = 6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        values.take(24).forEach { v ->
            FilterChip(
                selected == v,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onSelect(if (selected == v) null else v)
                },
                label = { Text(label(v)) },
                colors = appFilterChipColors(),
            )
        }
    }
}

/** Ширината до колоната със заглавието: отстъпите (2 × 20), корицата (124) и празното между тях (18). */
private val BookHeaderBeside = 172.dp

/** Под толкова „широчини на шрифта“ колоната до корицата не побира дълга дума от заглавието. */
private const val BookTitleMinEms = 6f

/**
 * Детайли за книга. Цветовете на екрана следват истинската корица (ако е заредена) —
 * виж [CoverTintedTheme]; без корица остават цветовете на приложението.
 * [personal] — отворена от личен списък (история, заемания, „За теб“): корицата остава
 * генерираната ([PersonalCovers]), иначе голямата корица по ISBN би издала избора на читателя;
 * същото важи и за книгите на автора, отворени оттук.
 * Отпред — наличността, отделът и лентата с фактите (година · сигнатура · раздел · език), едно
 * главно действие ([bookActionPlan]) и под него свързаните второстепенни; таблицата е свита.
 */
@Composable
fun BookScreen(inv: Long, onBack: () -> Unit, navigate: (String) -> Unit, personal: Boolean = false) {
    if (personal) {
        PersonalCovers { CoverTintedTheme(inv) { BookScreenContent(inv, onBack, navigate, personal = true) } }
    } else {
        CoverTintedTheme(inv) { BookScreenContent(inv, onBack, navigate, personal = false) }
    }
}

@Composable
private fun BookScreenContent(inv: Long, onBack: () -> Unit, navigate: (String) -> Unit, personal: Boolean) {
    val container = LocalAppContainer.current
    val vm = appViewModel(key = "book-$inv") { BookViewModel(inv, it) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    val hold by vm.holdResult.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val b = ui.book
    // Пряк път „последната книга“ — само от публичния каталог и търсенето, не от личен списък.
    if (!personal) org.chyavorec.app.ui.navigation.PublicBookShortcutEffect(b)
    var askLibrary by rememberSaveable { mutableStateOf(false) }
    // „Искам да прочета“ / „Кажи ми“ — потвърждение и „Отмени“.
    val snackbar = remember { androidx.compose.material3.SnackbarHostState() }

    // Споделянето като картинка — на нивото на екрана (бутонът в лентата може да изчезне, докато се рисува).
    val share = rememberShareImageState()
    ShareImageHost(share)
    Scaffold(snackbarHost = { AppSnackbarHost(snackbar) }, topBar = {
        BackTopBar("", onBack, paneLabel = b?.title.orEmpty(), actions = {
            if (b != null) {
                // Връзката води до самата книга — в сайта или (App Link) в приложението.
                val bookUrl = DeepLinks.bookUrl(container.config.siteBaseUrl, b.inv)
                val text = listOf(b.title, b.author, resources.getString(R.string.share_book_footer, bookUrl)).filter { it.isNotBlank() }.joinToString("\n")
                // Истинската корица — само ако корици от интернет са позволени (не от личен списък).
                val onlineCovers = LocalOnlineCovers.current
                ShareActionButton(
                    onShareLink = { Intents.share(context, b.title, text) },
                    image = {
                        val cover = if (onlineCovers) b.coverUrl.ifBlank { null } ?: openLibraryCoverUrl(b.isbn, large = true) else null
                        ShareImageRequest(ShareCards.book(b, bookUrl, cover), b.title, text)
                    },
                    state = share,
                )
                // Закачен пряк път към книгата — не от личен списък (заглавието би издало избора).
                if (!personal) org.chyavorec.app.ui.components.PinShortcutMenu({ org.chyavorec.app.ui.navigation.PinnedShortcuts.book(context, b) }, snackbar)
            }
        })
    }) { padding ->
        if (b == null) {
            val error = ui.error
            when {
                // „Няма я“ — само когато каталогът е прочетен (и опреснен) и книгата наистина
                // липсва в него; „Опитай отново“ опреснява каталога пак.
                ui.loaded -> ErrorView(AppError.NotFound, onRetry = { vm.retry() }, modifier = Modifier.padding(padding))
                // Каталогът не е наличен (без връзка, още незареден) — с „Опитай отново“;
                // при връщане на връзката се опитва сам (RefreshOnReconnect).
                error != null -> ErrorView(error, onRetry = { vm.retry() }, modifier = Modifier.padding(padding), subject = stringResource(R.string.subject_catalog))
                else -> SkeletonList(rows = 1, modifier = Modifier.padding(padding))
            }
            return@Scaffold
        }
        // Заявка — според живата наличност, ако я има (каталогът може да е от вчера).
        val onShelf = ui.liveStatus?.let { it == org.chyavorec.domain.model.BookStatus.AVAILABLE } ?: b.available
        // Другите екземпляри на рафта (по каталога) — само когато този не е.
        val othersOnShelf = if (onShelf) 0 else ui.copies.count { it.available }
        val plan = bookActionPlan(ui.canHold, held = ui.heldAt != null, onShelf = onShelf, othersOnShelf = othersOnShelf)
        BoxWithConstraints(Modifier.padding(padding).consumeWindowInsets(padding)) {
            // Едър шрифт (от 1.5×) на телефон: до корицата заглавието би се късало насред дума
            // („детством / о“) — тогава е под корицата, на цялата ширина.
            val titleStyle = MaterialTheme.typography.headlineMedium
            val density = LocalDensity.current
            val titleBelow = density.fontScale >= 1.5f &&
                maxWidth - BookHeaderBeside < with(density) { titleStyle.fontSize.toDp() } * BookTitleMinEms
            val labels = rememberDataLabels()
            // imePadding: докато се пише бележка в дневника, полето се довежда над клавиатурата.
            Column(Modifier.imePadding().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
                // Лентата — само при неуспешно опресняване: кешът от диска сам по себе си не е „без интернет“.
                SyncBanner(ui.fromCache && ui.refreshError != null, ui.syncedAt, ui.refreshError)
                val header: @Composable (Modifier) -> Unit = { m ->
                    Column(m) {
                        // Заглавието „хваща светлина“ веднъж, щом корицата се разгърне на мястото си (goldSheen).
                        Text(b.title, style = titleStyle, modifier = Modifier.semantics { heading() }.goldSheen(b.inv))
                        if (b.subtitle.isNotBlank()) Text(b.subtitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (b.author.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            AuthorLink(b.author, style = MaterialTheme.typography.titleMedium) { CatalogSearchRequests.byAuthor(it, navigate) }
                        }
                        Spacer(Modifier.height(12.dp))
                        // Този екземпляр не е на рафта, но други от заглавието са — това е важното, не „няма я“.
                        CopyStatus(ui.liveStatus ?: b.status, othersOnShelf)
                        // Живата наличност (от библиотечния сървър) е „в момента“; иначе — към датата на каталога.
                        Text(
                            if (ui.liveStatus != null) stringResource(R.string.book_status_now)
                            else stringResource(R.string.book_status_as_of, Formatters.shortDate(LocalContext.current, ui.generatedOn) ?: "—"),
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                        // Къде е: отделът на библиотеката (сигнатурата — в лентата отдолу).
                        if (b.department.isNotBlank()) {
                            Text(
                                stringResource(R.string.book_department) + ": " + labels.department(b.department),
                                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        // До наличността — дали библиотеката е отворена сега (нейното работно време, не на читалището).
                        org.chyavorec.app.ui.components.OpenNowBadge(
                            org.chyavorec.app.ui.components.rememberLibraryHours(), Modifier.padding(top = 4.dp),
                        )
                    }
                }
                // Заглавката — върху лек преход от тона на корицата към фона (CoverTintedTheme).
                val hero = Modifier.background(
                    Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.background)),
                )
                // Отворена от уиджета „Книга на деня“ — надписът и малката книга над заглавката.
                BookOfTheDayLabel(
                    b.inv,
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(start = ScreenGutter, end = ScreenGutter, top = 8.dp),
                )
                if (titleBelow) {
                    Column(hero.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 12.dp, bottom = 16.dp)) {
                        BookCover(b, width = 124.dp, modifier = Modifier.bookCoverShared(b.inv), decorative = true)
                        Spacer(Modifier.height(16.dp))
                        header(Modifier.fillMaxWidth())
                    }
                } else {
                    Row(hero.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 12.dp, bottom = 16.dp), verticalAlignment = Alignment.Top) {
                        // Заглавието и наличността са текст до корицата — четат се оттам.
                        BookCover(b, width = 124.dp, modifier = Modifier.bookCoverShared(b.inv), decorative = true)
                        Spacer(Modifier.width(AppSpacing.Large))
                        header(Modifier.weight(1f))
                    }
                }
                // Година · сигнатура · раздел · език — с един поглед, без таблицата.
                BookFactStrip(b, Modifier.padding(horizontal = ScreenGutter))
                // Едно главно действие според състоянието; второстепенните — под него, свързани.
                val primaryModifier = Modifier.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 16.dp)
                when (plan.primary) {
                    // Вече заявена от този телефон — не втори път; обяснение какво следва.
                    BookPrimaryAction.HELD -> {
                        // Току-що заявена (от този екран) — лентичката пада и се завързва; иначе — завързаната панделка.
                        val fresh = rememberSaveable(b.inv) { ui.heldAt?.let { holdIsFresh(it, container.clock.now()) } ?: false }
                        HeldNotice(ui.heldAt?.let { Formatters.millisDate(context, it.toEpochMilli()) } ?: "—", primaryModifier, play = fresh)
                    }
                    BookPrimaryAction.HOLD -> AppButton(onClick = { vm.placeHold() }, modifier = primaryModifier, enabled = !ui.holding, prominent = true) {
                        ButtonIcon(Icons.Outlined.BookmarkAdd); Text(stringResource(R.string.book_hold))
                    }
                    BookPrimaryAction.WANT_TO_READ -> BookWantToReadButton(b, snackbar, primaryModifier)
                }
                val secondary = Modifier.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 8.dp)
                // Главното е заявката — „Искам да прочета“ остава под нея.
                if (plan.wantSecondary) BookWantToReadButton(b, snackbar, secondary, prominent = false)
                // Не е на рафта — не задънена улица: обаждане или имейл до библиотеката и известие,
                // когато е на рафта (мостът няма заявки за наличност — известието идва от каталога).
                if (plan.askAndNotify) {
                    ConnectedActions(listOf(stringResource(R.string.book_ask_short), stringResource(R.string.book_notify_short)), secondary) { i, slot, m ->
                        if (i == 0) BookAskButton({ vm.loadContacts(); askLibrary = true }, m, slot)
                        else BookNotifyButton(b, snackbar, m, slot = slot)
                    }
                } else if (plan.notifyWhileOn) {
                    // Друг екземпляр е на рафта, но включеното известие за този да може да се изключи и оттук.
                    BookNotifyButton(b, snackbar, secondary, onlyWhileOn = true)
                }
                // „Читателски дневник“ — само за книга, която влезлият читател е прочел (върната).
                org.chyavorec.app.ui.screens.my.BookDiarySection(b, share, Modifier.padding(top = 8.dp))
                if (b.annotation.isNotBlank()) {
                    ContentHeading(stringResource(R.string.book_description), Modifier.padding(start = ScreenGutter, end = ScreenGutter, top = 16.dp))
                    Text(b.annotation, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = ScreenGutter, vertical = 8.dp))
                }
                BookDetailsTable(b, labels, navigate, Modifier.padding(start = ScreenGutter, end = ScreenGutter, top = 12.dp, bottom = 8.dp))
                Column(Modifier.padding(horizontal = ScreenGutter)) {
                    HorizontalDivider(Modifier.padding(bottom = 8.dp))
                    Text(stringResource(R.string.book_availability_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    SyncStamp(ui.syncedAt, Modifier.padding(top = 4.dp), horizontalPadding = 0.dp)
                }
                if (ui.copies.isNotEmpty()) {
                    Text(
                        pluralStringResource(R.plurals.book_copies, ui.copies.size + 1, ui.copies.size + 1) + ": " +
                            pluralStringResource(R.plurals.book_available_copies, (ui.copies + b).count { it.available }, (ui.copies + b).count { it.available }),
                        style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = ScreenGutter, vertical = 8.dp),
                    )
                }
                if (ui.sameAuthor.isNotEmpty()) {
                    Row(Modifier.padding(start = ScreenGutter, end = 8.dp, top = 16.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Outlined.LibraryBooks, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        ContentHeading(stringResource(R.string.book_same_author), Modifier.weight(1f))
                        // Всички книги на автора — търсене в каталога по автор.
                        val allBooks = stringResource(R.string.all_author_books_cd)
                        TextButton(onClick = { CatalogSearchRequests.byAuthor(b.author, navigate) }) {
                            Text(stringResource(R.string.action_all), Modifier.clearAndSetSemantics { contentDescription = allBooks })
                        }
                    }
                    BookRow(ui.sameAuthor) { navigate(Routes.book(it.inv, personal)) }
                }
            }
        }
    }

    if (askLibrary && b != null) {
        val contacts by vm.contacts.collectAsStateWithLifecycle()
        val dash = "—"
        LibraryContactSheet(
            title = stringResource(R.string.book_ask_library),
            text = stringResource(R.string.book_ask_text),
            contacts = contacts,
            onDismiss = { askLibrary = false },
            emailSubject = stringResource(R.string.book_ask_subject, b.title),
            emailBody = stringResource(
                R.string.book_ask_body,
                b.title, b.author.ifBlank { dash }, b.callNumber.ifBlank { dash }, b.inv.toString(),
            ),
        )
    }

    // Изпратената заявка — успех: снекбар с избродираната отметка (Lottie), вибрация и шевичено
    // конфети (като удължаването); отказът се чете спокойно — в диалог.
    val success = rememberSuccessFeedback()
    val scope = rememberCoroutineScope()
    LaunchedEffect(hold) {
        if (hold !is Outcome.Success) return@LaunchedEffect
        vm.holdResult.value = null
        success()
        // Снекбарът — извън ефекта: изчистеният резултат го рестартира (и би затворил съобщението).
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            // Лентичката пада в книгата и се завързва на панделка (вместо общата отметка).
            snackbar.showAnimated(resources.getString(R.string.hold_ok), LottieSpec.HOLD_PLACED)
        }
    }
    (hold as? Outcome.Failure)?.let { result ->
        AppAlertDialog(
            onDismissRequest = { vm.holdResult.value = null },
            confirmButton = { TextButton(onClick = { vm.holdResult.value = null }) { Text(stringResource(R.string.action_ok)) } },
            title = { Text(stringResource(R.string.hold_error_title)) },
            text = {
                Text(if (result.error == AppError.Unauthorized) stringResource(R.string.hold_login_needed) else errorMessage(result.error))
            },
        )
    }
}

/**
 * „Заявена“: изключеният бутон (на мястото на „Заяви книгата“ — втора заявка няма) и под него
 * кога е заявена и какво следва — до книгата с лентичка и панделка (HOLD_PLACED). [play] — току-що
 * заявена: лентичката пада и се завързва (веднъж); иначе — само завързаната панделка.
 */
@Composable
internal fun HeldNotice(date: String, modifier: Modifier = Modifier, play: Boolean = false, stillProgress: Float? = null) {
    val note = stringResource(R.string.book_held_note, date)
    Column(modifier) {
        AppOutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
            ButtonIcon(Icons.Outlined.BookmarkAdded); Text(stringResource(R.string.book_held))
        }
        Row(Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            AppLottie(LottieSpec.HOLD_PLACED, Modifier.size(HeldRibbonSize), play = if (play) Unit else null, stillProgress = stillProgress)
            Spacer(Modifier.width(8.dp))
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private val HeldRibbonSize = 40.dp

/** Колко след заявката книгата още се смята за „току-що заявена“ (лентичката пада при показването). */
private val HoldFreshFor: java.time.Duration = java.time.Duration.ofSeconds(30)

/** Заявката е от последните [HoldFreshFor] — т.е. от този екран, не от по-рано. */
internal fun holdIsFresh(heldAt: java.time.Instant, now: java.time.Instant): Boolean =
    !heldAt.isAfter(now.plusSeconds(1)) && java.time.Duration.between(heldAt, now) < HoldFreshFor

/**
 * „Библиографски данни“: свити — до три най-полезни реда ([bookSummaryFields]) и другите автори;
 * „Всички“ разгъва цялата таблица (и годината, сигнатурата, раздела и езика от лентата отгоре —
 * записът е цял на едно място). Разгънатото се помни при завъртане; при намалено движение — без анимация.
 */
@Composable
private fun BookDetailsTable(b: CatalogBook, labels: DataLabels, navigate: (String) -> Unit, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable(b.inv) { mutableStateOf(false) }
    val reduced = rememberReducedMotion()
    val summary = remember(b) { bookSummaryFields(b) }
    // При едър шрифт (от 1.5×) „Всички“ е под заглавката — до нея „Библиографски“ би се късало насред думата.
    val stacked = LocalDensity.current.fontScale >= 1.5f
    val toggle: @Composable () -> Unit = {
        val what = stringResource(if (expanded) R.string.book_details_less_cd else R.string.book_details_all_cd)
        TextButton(onClick = { expanded = !expanded }) {
            Text(
                stringResource(if (expanded) R.string.book_details_less else R.string.action_all),
                Modifier.clearAndSetSemantics { contentDescription = what },
            )
            Spacer(Modifier.width(4.dp))
            val turn by androidx.compose.animation.core.animateFloatAsState(
                if (expanded) 180f else 0f,
                if (reduced) androidx.compose.animation.core.snap() else org.chyavorec.app.ui.theme.AppMotion.defaultSpatial(),
                label = "details-chevron",
            )
            Icon(Icons.Outlined.ExpandMore, null, Modifier.size(18.dp).graphicsLayer { rotationZ = turn })
        }
    }
    Column(modifier) {
        val title: @Composable (Modifier) -> Unit = { m ->
            ContentHeading(stringResource(R.string.book_details), m.padding(vertical = 8.dp))
        }
        if (stacked) {
            title(Modifier)
            toggle()
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                title(Modifier.weight(1f))
                toggle()
            }
        }
        val authors = b.authors
        if (authors.size > 1) OtherAuthorsRow(authors.drop(1)) { CatalogSearchRequests.byAuthor(it, navigate) }
        BookField.entries.filter { it.present(b) }.forEach { f ->
            if (f in summary) {
                BookFieldRow(b, f, labels)
            } else {
                AnimatedVisibility(
                    expanded,
                    enter = if (reduced) EnterTransition.None else expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                    exit = if (reduced) ExitTransition.None else shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut(),
                ) { BookFieldRow(b, f, labels) }
            }
        }
    }
}

/** Един ред от таблицата; дълго натискане копира сигнатурата / инвентарния номер (за имейл, бележка, гишето). */
@Composable
private fun BookFieldRow(b: CatalogBook, field: BookField, labels: DataLabels) {
    when (field) {
        BookField.PUBLISHER -> InfoRow(stringResource(R.string.book_publisher), listOf(b.publisher, b.city).filter { it.isNotBlank() }.joinToString(", "))
        BookField.YEAR -> InfoRow(stringResource(R.string.book_year), b.year)
        BookField.ISBN -> InfoRow(stringResource(R.string.book_isbn), b.isbn)
        BookField.LANGUAGE -> InfoRow(stringResource(R.string.book_language), labels.language(b.language))
        BookField.DOC_TYPE -> InfoRow(stringResource(R.string.book_doc_type), labels.docType(b.docType))
        BookField.GENRE -> InfoRow(stringResource(R.string.book_genre), b.udcSection?.let { stringResource(R.string.book_genre_udc, udcSectionName(it), b.udc) })
        BookField.KEYWORDS -> InfoRow(stringResource(R.string.book_keywords), b.keywords)
        BookField.CALL_NUMBER -> InfoRow(stringResource(R.string.book_call_number), b.callNumber, copyable = true)
        BookField.INVENTORY -> InfoRow(stringResource(R.string.book_inventory), b.inv.toString(), copyable = true)
        BookField.DEPARTMENT -> InfoRow(stringResource(R.string.book_department), labels.department(b.department))
        BookField.LIBRARY -> InfoRow(stringResource(R.string.book_library), stringResource(R.string.org_library_name))
    }
}

/**
 * Името на автора като връзка: търсене в каталога с филтър „Автор“. Поне 48 dp висока
 * зона за докосване; цветът (златото на връзките, както навсякъде) и иконата с лупа показват, че е действие.
 */
@Composable
private fun AuthorLink(author: String, style: TextStyle, onClick: (String) -> Unit) {
    val label = stringResource(R.string.book_search_author)
    Row(
        Modifier
            .clip(MaterialTheme.shapes.small)
            .clickable(onClickLabel = label, role = Role.Button) { onClick(author) }
            .heightIn(min = 48.dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(author, style = style, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f, fill = false))
        Spacer(Modifier.width(6.dp))
        Icon(FolkIcons.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
    }
}

/** „Други автори“ — всеки е връзка към книгите си в каталога (като [AuthorLink]). */
@Composable
private fun OtherAuthorsRow(authors: List<String>, onClick: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            stringResource(R.string.book_other_authors), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.42f).padding(top = 4.dp),
        )
        Column(Modifier.weight(0.58f)) {
            authors.forEach { AuthorLink(it, style = MaterialTheme.typography.bodyMedium, onClick = onClick) }
        }
    }
}
