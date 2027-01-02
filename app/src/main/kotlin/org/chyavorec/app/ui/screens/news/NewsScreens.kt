package org.chyavorec.app.ui.screens.news

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.BookmarkIcon
import org.chyavorec.app.ui.components.ContentHeading
import org.chyavorec.app.ui.components.rememberAppHaptics
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.sharedBoundsKey
import org.chyavorec.app.ui.components.appFilterChipColors
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import org.chyavorec.app.ui.components.rememberIsTouchExplorationEnabled
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.ExperimentalFoundationApi
import org.chyavorec.app.ui.components.listColumns
import org.chyavorec.app.ui.components.windowHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import org.chyavorec.app.ui.components.LeafRefreshBox
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.AppTopBar
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.BookSkeletonList
import org.chyavorec.app.ui.components.ContentBlocksView
import org.chyavorec.app.ui.components.EmptyView
import org.chyavorec.app.ui.components.ReaderContent
import org.chyavorec.app.ui.components.ReaderModeButton
import org.chyavorec.app.ui.components.ReaderSettingsSheet
import org.chyavorec.app.ui.components.SearchInput
import org.chyavorec.app.ui.components.SiteImage
import org.chyavorec.app.ui.components.SkeletonBox
import org.chyavorec.app.ui.components.SkeletonCards
import org.chyavorec.app.ui.components.StateContent
import org.chyavorec.app.ui.components.StayAtTop
import org.chyavorec.app.ui.components.rememberTabContentReady
import org.chyavorec.app.ui.components.SyncBanner
import org.chyavorec.app.ui.components.TabReselectEffect
import org.chyavorec.app.ui.components.windowWidth
import org.chyavorec.app.ui.components.ReadingMaxWidth
import org.chyavorec.app.ui.components.centredColumn
import org.chyavorec.app.ui.components.animateEntrance
import org.chyavorec.app.ui.components.sharedElementKey
import org.chyavorec.app.ui.components.ConnectedButtonGroup
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.navigation.SEGMENT_KEY
import org.chyavorec.app.ui.navigation.DETAIL_KEY
import org.chyavorec.app.ui.screens.events.EventsActions
import org.chyavorec.app.ui.screens.events.EventsContent
import org.chyavorec.app.ui.screens.events.eventsViewModel
import org.chyavorec.app.ui.components.HideBottomBarOnScroll
import org.chyavorec.app.ui.components.aboveBottomBar
import org.chyavorec.app.ui.components.underBarPadding
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Formatters
import org.chyavorec.app.util.Intents
import org.chyavorec.app.util.rememberDataLabels
import org.chyavorec.domain.model.NewsArticle
import org.chyavorec.app.ui.share.ShareImageRequest
import org.chyavorec.app.ui.share.rememberShareImageState
import org.chyavorec.app.ui.share.ShareCards
import org.chyavorec.app.ui.share.ShareActionButton
import org.chyavorec.app.ui.share.ShareImageHost

/**
 * Разделът „Новини и събития“: сегменти „Новини | Календар“ под заглавието. В долната
 * лента остава краткото „Новини“ (по-дългото име се реже при едър шрифт). Връзките към
 * събитията (`/events`, известие за събитие) отварят раздела на „Календар“ — искането
 * идва през [segmentState] на раздела (виж requestSegment).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsListScreen(navigate: (String) -> Unit, segmentState: SavedStateHandle? = null) {
    val vm = appViewModel { NewsListViewModel(it.newsRepository, it.database.favorites(), it.clock) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { vm.onReturn() }
    val scroll = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val listState = rememberLazyListState()
    // Мрежата с карти на таблет (виж NewsGrid) — със същите записи; мястото се пренася (KeepNewsPlace).
    val gridState = rememberLazyGridState()
    // Над сегментите: новината може да дойде и докато е избран „Календар“, а списъкът помни мястото си.
    StayAtTop(ui.visible.firstOrNull()?.id, listState, gridState)
    // Смяна на раздел: в първия кадър — лентата, сегментите, търсенето и филтрите, новините — в следващия
    // (виж rememberTabContentReady; списъкът помни мястото си — състоянието му е тук, над отлагането).
    val listReady = rememberTabContentReady()
    val haptic = LocalHapticFeedback.current
    val tick = { haptic.performHapticFeedback(HapticFeedbackType.SegmentTick) }
    var selectedCalendar by rememberSaveable { mutableStateOf(segmentState?.get<String>(SEGMENT_KEY) == Routes.SEGMENT_CALENDAR) }
    val requested = segmentState?.getStateFlow<String?>(SEGMENT_KEY, null)?.collectAsStateWithLifecycle()?.value
    // Сегментът, поискан от връзка („Календар“ или „Новини“), важи още в първия кадър — без
    // да мигне запазеният; после става избран и искането се изчиства.
    val calendar = requested?.let { it == Routes.SEGMENT_CALENDAR } ?: selectedCalendar
    LaunchedEffect(requested) {
        if (requested != null) {
            selectedCalendar = requested == Routes.SEGMENT_CALENDAR
            segmentState.set(SEGMENT_KEY, null)
        }
    }
    // Таблет: „Календар“ сам е на две колони — без статия отдясно (виж ListDetailPane).
    LaunchedEffect(calendar) { if (calendar) segmentState?.set(DETAIL_KEY, null) }
    // Повторно докосване на раздела — към началото на видимия сегмент („Календар“ превърта своя
    // списък сам). Списъкът на новините не е в композицията, докато е избран „Календар“.
    // Превъртането не минава през nestedScroll — лентата със заглавието се показва отново изрично.
    TabReselectEffect(Routes.NEWS) {
        scroll.state.heightOffset = 0f
        scroll.state.contentOffset = 0f
        if (!calendar) {
            listState.animateScrollToItem(0)
            gridState.animateScrollToItem(0)
        }
    }
    val segments: @Composable () -> Unit = { NewsSegments(calendar, onSelect = { tick(); selectedCalendar = it }) }
    val keyboard = LocalSoftwareKeyboardController.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val removedMsg = stringResource(R.string.news_unsaved)
    val undoLabel = stringResource(R.string.action_undo)
    // Премахването от запазените е с „Отмени“ — грешно докосване на звездата не губи новината.
    val toggleFavorite: (NewsArticle, Boolean) -> Unit = { a, saved ->
        vm.toggleFavorite(a, saved)
        if (saved) scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            if (snackbar.showSnackbar(removedMsg, actionLabel = undoLabel, duration = SnackbarDuration.Short) == SnackbarResult.ActionPerformed) {
                vm.undoRemove(a)
            }
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        snackbarHost = { SnackbarHost(snackbar, Modifier.aboveBottomBar()) },
        topBar = {
            AppTopBar(stringResource(R.string.news_events_title), onSearch = { navigate(Routes.SEARCH) }, scrollBehavior = scroll)
        },
    ) { padding ->
        if (calendar) {
            EventsContent(eventsViewModel(), navigate, Modifier.padding(padding), reselectTab = Routes.NEWS) { segments() }
            return@Scaffold
        }
        LeafRefreshBox(ui.state.refreshing, onRefresh = { vm.refresh() }, modifier = Modifier.padding(padding).fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                segments()
                // Същото поле като в каталога и търсенето (без златен контур); „Търси“ скрива клавиатурата.
                SearchInput(
                    value = ui.filter.query,
                    onValueChange = vm::setQuery,
                    placeholder = stringResource(R.string.news_search_hint),
                    keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                )
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(ui.filter.category == null && !ui.filter.favoritesOnly, onClick = { tick(); vm.setCategory(null); vm.setFavoritesOnly(false) },
                            label = { Text(stringResource(R.string.filter_all)) }, colors = appFilterChipColors())
                    }
                    item {
                        FilterChip(ui.filter.favoritesOnly, onClick = { tick(); vm.setFavoritesOnly(!ui.filter.favoritesOnly) },
                            label = { Text(stringResource(R.string.news_saved)) },
                            leadingIcon = { Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            colors = appFilterChipColors())
                    }
                    items(ui.categories) { c ->
                        FilterChip(ui.filter.category == c, onClick = { tick(); vm.setCategory(if (ui.filter.category == c) null else c) }, label = { Text(rememberDataLabels().category(c)) }, colors = appFilterChipColors())
                    }
                }
                SyncBanner(ui.state.fromCache, ui.state.syncedAt, ui.state.refreshError)
                StateContent(
                    state = ui.state.map { ui.visible },
                    onRetry = { vm.refresh() },
                    isEmpty = { it.isEmpty() },
                    skeleton = { BookSkeletonList(stringResource(R.string.loading_pages_news), loading = ui.state.showSkeleton) },
                    empty = {
                        EmptyView(
                            if (ui.filter.favoritesOnly) stringResource(R.string.news_no_saved) else stringResource(R.string.news_empty),
                            icon = if (ui.filter.favoritesOnly) Icons.Outlined.BookmarkBorder else Icons.Outlined.Newspaper,
                        )
                    },
                    errorSubject = stringResource(R.string.subject_news),
                ) { all ->
                    if (!listReady) return@StateContent
                    val list = remember(all) { all.distinctBy { it.id } }
                    // Редовете четат само своите стойности (не цялото състояние `ui`): писането в
                    // търсенето или опресняването не прекомпозира видимите редове наново.
                    val featured = ui.filter.query.isBlank() && !ui.filter.favoritesOnly
                    val favoriteIds = ui.favoriteIds
                    // Таблет: карти в две-три колони (по ширината на самия списък — до отворена статия
                    // отдясно той е тесен и пак е в една). Телефонът (и хоризонтално) — списъкът както досега.
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val columns = listColumns(maxWidth, windowWidth(), windowHeight())
                        KeepNewsPlace(columns > 1, listState, gridState)
                        if (columns > 1) {
                            NewsGrid(
                                list, featured, favoriteIds, columns, maxWidth, gridState,
                                onOpen = { a -> navigate(Routes.article(a.id)) },
                                onToggleFavorite = toggleFavorite,
                            )
                            return@BoxWithConstraints
                        }
                        HideBottomBarOnScroll(listState)
                        LazyColumn(state = listState, contentPadding = underBarPadding(bottom = 24.dp)) {
                            itemsIndexed(
                                list, key = { _, a -> a.id },
                                contentType = { index, _ -> if (index == 0 && featured) "featured" else "row" },
                            ) { index, a ->
                                if (index == 0 && featured) {
                                    FeaturedNews(a, onClick = { navigate(Routes.article(a.id)) })
                                } else {
                                    val saved = a.id in favoriteIds
                                    NewsRow(
                                        a,
                                        onClick = { navigate(Routes.article(a.id)) },
                                        isFavorite = saved,
                                        onToggleFavorite = { toggleFavorite(a, saved) },
                                        modifier = Modifier.animateItem().animateEntrance(index),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Смяна между списъка и мрежата (отворена или затворена статия отдясно, завъртане): новата
 * подредба започва от същата новина — преди първото си измерване, без скок в следващия кадър.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KeepNewsPlace(grid: Boolean, list: LazyListState, gridState: LazyGridState) {
    val shown = remember { booleanArrayOf(grid) }
    SideEffect {
        if (shown[0] == grid) return@SideEffect
        shown[0] = grid
        if (grid) gridState.requestScrollToItem(list.firstVisibleItemIndex)
        else list.requestScrollToItem(gridState.firstVisibleItemIndex)
    }
}

/** От този мащаб на шрифта действията на събитията слизат на втори ред под сегментите. */
private const val SEGMENTS_STACK_FONT_SCALE = 1.5f

/**
 * „Новини | Календар“. На сегмента „Календар“ вдясно са и действията на събитията
 * (абонамент, изглед календар/списък) — в заглавната лента не биха оставили място за името.
 * При едър шрифт (от [SEGMENTS_STACK_FONT_SCALE]) или тесен екран действията са на втори ред,
 * а сегментите — на цялата ширина; етикетът се смалява, вместо да се реже („Календ…“).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewsSegments(calendar: Boolean, onSelect: (Boolean) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stacked = LocalDensity.current.fontScale >= SEGMENTS_STACK_FONT_SCALE || maxWidth < 320.dp
        Column {
            // Поне 48 dp — колкото бутоните вдясно, за да не „подскача“ съдържанието при смяна на сегмента.
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 16.dp, end = if (stacked) 16.dp else 8.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // На таблет сегментите не се разтягат през целия екран.
                val width = if (stacked) Modifier.weight(1f) else Modifier.weight(1f).wrapContentWidth(Alignment.Start)
                // Свързана група (Material 3 Expressive): избраният сегмент е плътно „хапче“.
                ConnectedButtonGroup(listOf(false, true), calendar, onSelect, width.widthIn(max = 480.dp)) { isCalendar, _ ->
                    SegmentLabel(stringResource(if (isCalendar) R.string.news_segment_calendar else R.string.news_segment_news))
                }
                if (!stacked) {
                    if (calendar) EventsActions(eventsViewModel()) else Spacer(Modifier.width(8.dp))
                }
            }
            if (stacked && calendar) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.End) {
                    EventsActions(eventsViewModel())
                }
            }
        }
    }
}

/** Етикетът на сегмента — на един ред: при недостиг на място се смалява (до 60%), не се реже. */
@Composable
private fun SegmentLabel(text: String) {
    val style = LocalTextStyle.current
    val max = if (style.fontSize.isSpecified) style.fontSize else 14.sp
    BasicText(
        text,
        style = style.copy(color = LocalContentColor.current),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        autoSize = TextAutoSize.StepBased(minFontSize = max * 0.6f, maxFontSize = max, stepSize = 0.25.sp),
    )
}

@Composable
private fun FeaturedNews(a: NewsArticle, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp)) {
        if (a.imageUrl != null) {
            SiteImage(a.imageUrl, width = windowWidth() - 32.dp, contentDescription = null, thumbnail = true, modifier = Modifier.sharedElementKey("news-${a.id}").fillMaxWidth().aspectRatio(16f / 10f).clip(MaterialTheme.shapes.large))
            Spacer(Modifier.height(12.dp))
        }
        MetaLine(a.category, a.publishedAtMillis)
        Text(a.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 4.dp).sharedBoundsKey("news-title-${a.id}"))
        if (a.summary.isNotBlank()) {
            Text(a.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

/**
 * Категория · дата. Датата не се къса — ако не се събира до категорията, минава цяла на втория ред — и
 * е без разредката на главните букви (стига за един ред на телефон). Текстът се запомня за новината —
 * не се форматира наново при всяко превъртане.
 */
@Composable
internal fun MetaLine(category: String?, publishedAtMillis: Long?) {
    val context = LocalContext.current
    // Разделът е от сайта — на английски познатите се превеждат.
    val labels = rememberDataLabels()
    val whole = LocalDensity.current.fontScale <= WHOLE_DATE_MAX_FONT_SCALE
    val text = remember(category, publishedAtMillis, context, labels, whole) {
        // При едър шрифт цялата дата може да е по-широка от реда — тогава се пренася между думите (без „г.“).
        val date = Formatters.millisDate(context, publishedAtMillis)?.let { if (whole) it.replace(' ', NBSP) else it }
        buildAnnotatedString {
            category?.let(labels::category)?.let { append(it.uppercase()) }
            if (date != null) withStyle(DateSpan) {
                if (length > 0) append(" · ")
                append(date)
            }
        }
    }
    if (text.isEmpty()) return
    Text(text, style = MaterialTheme.typography.labelSmall, color = LocalExtendedColors.current.gold)
}

/** Датата в [MetaLine] — с обикновена разредка: тази на labelSmall е за главни букви. */
private val DateSpan = SpanStyle(letterSpacing = 0.02.em)
private const val NBSP = '\u00A0'

/** До този мащаб на шрифта датата се събира цяла на реда и на тесен телефон. */
private const val WHOLE_DATE_MAX_FONT_SCALE = 1.3f

@Composable
fun NewsRow(
    a: NewsArticle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean? = null,
    onToggleFavorite: (() -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SiteImage(a.imageUrl, width = 84.dp, contentDescription = null, thumbnail = true, modifier = Modifier.sharedElementKey("news-${a.id}").size(84.dp).clip(MaterialTheme.shapes.small))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            MetaLine(a.category, a.publishedAtMillis)
            Text(a.title, style = MaterialTheme.typography.titleMedium, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.sharedBoundsKey("news-title-${a.id}"))
        }
        if (isFavorite != null && onToggleFavorite != null) {
            val haptics = rememberAppHaptics()
            // С заглавието — в списъка TalkBack иначе чете само „Запази“ при всяка новина.
            val save = stringResource(if (isFavorite) R.string.action_unsave_named else R.string.action_save_named, a.title)
            AppIconButton(save, onClick = { haptics.save(!isFavorite); onToggleFavorite() }) {
                BookmarkIcon(
                    isFavorite,
                    contentDescription = save,
                    tint = if (isFavorite) LocalExtendedColors.current.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Плаващата лента с действията на статията — на толкова от долния ръб. */
private val TOOLBAR_OFFSET = 16.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleScreen(id: String, onBack: () -> Unit, navigate: (String) -> Unit, openLink: (String) -> Unit) {
    val vm = appViewModel(key = "article-$id") { ArticleViewModel(id, it.newsRepository, it.database.favorites(), it.clock) }
    val state by vm.state.collectAsStateWithLifecycle()
    val fav by vm.isFavorite.collectAsStateWithLifecycle()
    val haptics = rememberAppHaptics()
    val context = LocalContext.current
    val scroll = TopAppBarDefaults.pinnedScrollBehavior()
    var readerSheet by rememberSaveable { mutableStateOf(false) }
    val reduced = rememberReducedMotion()
    // С екранен четец лентата с действията не се крие (фокусът не бива да „изчезва“).
    val screenReader = rememberIsTouchExplorationEnabled()
    val reading = rememberScrollState()
    val density = LocalDensity.current
    // Лентата се скрива след ~ред четене надолу (изминатото, не отделната стъпка) и се връща нагоре.
    val travel = with(density) { ArticleReading.TOOLBAR_TRAVEL.toPx() }
    val toolbarScroll = remember(travel) { ToolbarScrollConnection(travel) }
    // Измерената лента: отстъпът под последния ред е по-голям от нея — нищо не остава отдолу.
    var toolbarHeight by remember { mutableIntStateOf(0) }
    val endPadding = with(density) {
        ArticleReading.endPadding(toolbarHeight, TOOLBAR_OFFSET.toPx(), ArticleReading.END_GAP.toPx(), ArticleReading.END_PADDING.toPx()).toDp()
    }
    // В края на статията лентата се връща (там е „Сподели“ / „Отвори в сайта“).
    val atEnd by remember { derivedStateOf { reading.maxValue in 1 until Int.MAX_VALUE && reading.value >= reading.maxValue } }
    // Заглавието в лентата се показва, щом заглавието в текста мине под нея.
    var headlineGone by remember { mutableStateOf(false) }
    val viewport = remember { arrayOfNulls<LayoutCoordinates>(1) }
    // „Конецът“ на прочетеното — само по текста (без снимката отгоре и галерията отдолу).
    val textSpan = remember { TextSpan() }
    val read = rememberReadingProgress(reading, textSpan)

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            BackTopBar(
                title = state.data?.article?.title.orEmpty(),
                onBack = onBack,
                paneLabel = state.data?.article?.title.orEmpty(),
                scrollBehavior = scroll,
                titleShown = headlineGone,
            )
        },
    ) { padding ->
        StateContent(
            state = state,
            onRetry = { vm.load() },
            isEmpty = { false },
            skeleton = { SkeletonCards() },
            empty = {},
            modifier = Modifier.padding(padding),
            errorSubject = stringResource(R.string.subject_article),
        ) { detail ->
            val a = detail.article
            val gallery = detail.gallery
            // Прегледът на цял екран: с описанията на снимките, а споделянето — със статията.
            val alts = detail.galleryAltList
            fun viewer(index: Int) = Routes.viewerUrls(gallery, index, alts, a.url, a.title)
            // Споделянето като картинка — на нивото на екрана, не в лентата: тя се скрива при
            // превъртане, а с нея би изчезнало и започнатото рисуване (докато се зарежда снимката).
            val share = rememberShareImageState()
            Box(Modifier.fillMaxSize()) {
                Column(
                    Modifier.fillMaxSize().onPlaced { viewport[0] = it }.nestedScroll(toolbarScroll).verticalScroll(reading)
                        // Място за плаващата лента под последния ред.
                        .padding(bottom = endPadding),
                ) {
                    SyncBanner(state.fromCache, state.syncedAt, state.refreshError)
                    a.imageUrl?.let { hero ->
                        // Един запис в кеша с картата в „Новини“ и на началния екран (същият адрес) — също
                        // RGB_565; в пълно качество е в прегледа на цял екран (докосване). Паралаксът е след
                        // изрязването — снимката се движи в рамката си; при намалено движение — без него.
                        // На широк екран — в колоната на текста (в средата), не 16:10 през целия таблет.
                        SiteImage(
                            hero, width = minOf(windowWidth(), ReadingMaxWidth) - 32.dp, contentDescription = a.title, thumbnail = true,
                            modifier = Modifier.centredColumn(ReadingMaxWidth).padding(horizontal = 16.dp).sharedElementKey("news-${a.id}").fillMaxWidth().aspectRatio(16f / 10f).clip(MaterialTheme.shapes.large)
                                .clickable(onClickLabel = stringResource(R.string.a11y_open_photo), role = Role.Image) { navigate(viewer(gallery.indexOf(hero))) }
                                .then(if (reduced) Modifier else Modifier.heroParallax(reading)),
                        )
                    }
                    // Текстът — в колона до ~680 dp в средата на широкия екран (на телефон — цялата ширина).
                    Column(Modifier.centredColumn(ReadingMaxWidth).readingText(textSpan).padding(horizontal = AppSpacing.Reading, vertical = 16.dp)) {
                        MetaLine(a.category, a.publishedAtMillis)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            a.title, style = MaterialTheme.typography.headlineLarge,
                            modifier = Modifier.sharedBoundsKey("news-title-${a.id}").semantics { heading() }
                                .onGloballyPositioned { c ->
                                    val vp = viewport[0]?.takeIf { it.isAttached } ?: return@onGloballyPositioned
                                    val gone = vp.localPositionOf(c, Offset(0f, c.size.height.toFloat())).y <= 0f
                                    if (gone != headlineGone) headlineGone = gone
                                },
                        )
                        Spacer(Modifier.height(16.dp))
                        // Режим за четене: размерът на шрифта и ширината на колоната са от настройките.
                        ReaderContent {
                            if (state.loading && detail.blocks.isEmpty()) {
                                Column {
                                    Text(a.summary, style = MaterialTheme.typography.bodyLarge)
                                    Spacer(Modifier.height(12.dp))
                                    SkeletonBox(height = 14.dp); Spacer(Modifier.height(8.dp)); SkeletonBox(height = 14.dp)
                                }
                            } else if (detail.blocks.isEmpty()) {
                                Text(a.summary, style = MaterialTheme.typography.bodyLarge)
                            } else {
                                ContentBlocksView(
                                    detail.blocks.filterNot { it is org.chyavorec.domain.model.ContentBlock.Image && it.url == a.imageUrl },
                                    onLink = openLink,
                                    onImage = { url -> navigate(gallery.indexOf(url).takeIf { it >= 0 }?.let(::viewer) ?: Routes.viewerUrls(listOf(url), 0, listOf(detail.galleryAlts[url].orEmpty()), a.url, a.title)) },
                                    // Без „разтягане“ на текста при намалено движение.
                                    modifier = if (reduced) Modifier else Modifier.animateContentSize(),
                                    skipImages = true,
                                    // Буквица в първия абзац (само за обикновен текст — не списък/цитат/кратък абзац).
                                    dropCap = true,
                                )
                            }
                        }
                    }
                    val extra = gallery.filter { it != a.imageUrl }
                    if (extra.isNotEmpty()) {
                        ContentHeading(stringResource(R.string.article_gallery), Modifier.centredColumn(ReadingMaxWidth).padding(horizontal = AppSpacing.Reading, vertical = 8.dp))
                        LazyRow(Modifier.centredColumn(ReadingMaxWidth), contentPadding = PaddingValues(horizontal = AppSpacing.Reading), horizontalArrangement = Arrangement.spacedBy(AppSpacing.Small)) {
                            itemsIndexed(extra) { i, url ->
                                SiteImage(url, width = 150.dp, contentDescription = detail.galleryAlts[url] ?: stringResource(R.string.photo_n, i + 1), thumbnail = true,
                                    modifier = Modifier.size(150.dp, 112.dp).clip(MaterialTheme.shapes.small).clickable { navigate(viewer(gallery.indexOf(url))) })
                            }
                        }
                    }
                }
                // Прочетеното — бродиран „конец“ под лентата със заглавието (декоративен); на таблет —
                // горе в панела на статията. Само за текст поне ~1.5 екрана.
                if (read.long.value) {
                    ReadingThread(
                        progress = { read.fraction.value },
                        modifier = Modifier.align(Alignment.TopStart).fillMaxWidth().height(ArticleReading.THREAD_HEIGHT),
                    )
                }
                // Действията — в плаваща лента долу (горе остава само „Назад“).
                ArticleToolbar(
                    // Докато картинката се рисува — видима (индикаторът е в бутона).
                    visible = toolbarScroll.visible || atEnd || screenReader || share.busy,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = TOOLBAR_OFFSET),
                    onHeight = { h -> if (h > 0 && h != toolbarHeight) toolbarHeight = h },
                ) {
                    ReaderModeButton(onClick = { readerSheet = true })
                    val save = stringResource(if (fav) R.string.action_unsave else R.string.action_save)
                    AppIconButton(save, onClick = { haptics.save(!fav); vm.toggleFavorite() }) {
                        BookmarkIcon(
                            fav,
                            contentDescription = save,
                            tint = if (fav) LocalExtendedColors.current.gold else LocalContentColor.current,
                        )
                    }
                    // Връзката (текст) или карта-картинка с QR код към новината.
                    ShareActionButton(
                        onShareLink = { Intents.share(context, a.title, a.title + "\n" + a.url) },
                        image = {
                            ShareImageRequest(ShareCards.news(context, a, a.imageUrl ?: gallery.firstOrNull()), a.title, a.title + "\n" + a.url)
                        },
                        state = share,
                    )
                    AppIconButton(
                        Icons.AutoMirrored.Outlined.OpenInNew, stringResource(R.string.action_open_site),
                        onClick = { Intents.openUrl(context, a.url) },
                    )
                }
                ShareImageHost(share)
            }
        }
    }
    if (readerSheet) ReaderSettingsSheet(onDismiss = { readerSheet = false })
}
