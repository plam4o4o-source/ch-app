package org.chyavorec.app.ui.screens.events

import org.chyavorec.app.ui.components.AppButton
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.AppOutlinedButton
import org.chyavorec.app.ui.components.ButtonIcon
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.AppBottomSheet
import org.chyavorec.app.ui.components.AppSnackbarHost
import org.chyavorec.app.ui.components.HideBottomBarOnScroll
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.underBarPadding
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.appFilterChipColors
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.outlined.Sell
import org.chyavorec.app.ui.components.animateEntrance
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import org.chyavorec.app.ui.components.LeafRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.DancingFigures
import org.chyavorec.app.ui.components.EmptyView
import org.chyavorec.app.ui.components.ErrorView
import org.chyavorec.app.ui.components.SkeletonCards
import org.chyavorec.app.ui.components.PressableCard
import org.chyavorec.app.ui.components.SiteImage
import org.chyavorec.app.ui.components.showAnimated
import org.chyavorec.app.ui.components.windowWidth
import org.chyavorec.app.ui.components.SkeletonList
import org.chyavorec.app.ui.components.StateContent
import org.chyavorec.app.ui.components.StayAtTop
import org.chyavorec.app.ui.components.SyncBanner
import org.chyavorec.app.ui.components.TabReselectEffect
import org.chyavorec.app.ui.components.rememberSuccessFeedback
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.LocalThemeStyle
import org.chyavorec.app.ui.theme.paletteDateBadge
import org.chyavorec.app.util.Formatters
import org.chyavorec.app.ui.screens.settings.NotificationAccess
import org.chyavorec.app.ui.screens.settings.showNotificationsBlocked
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import org.chyavorec.app.util.Intents
import org.chyavorec.app.util.rememberDataLabels
import org.chyavorec.core.AppError
import org.chyavorec.core.BulgarianDates
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventCalendar
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import org.chyavorec.app.ui.share.ShareImageRequest
import org.chyavorec.app.ui.share.ShareCards
import org.chyavorec.app.ui.share.ShareActionButton
import org.chyavorec.app.ui.share.ShareImageHost
import org.chyavorec.app.ui.share.rememberShareImageState

/**
 * Значката с датата: ден и месец; многодневна проява в един месец — „18–23“ над месеца;
 * без обявен ден — бродиран ромб над месеца (като „◆“ в календара на сайта).
 * [weekday] — под месечна заглавка (месецът е в нея): под числото е денят от седмицата („ВТ“,
 * „ПТ–СР“), а не месецът; период през два месеца и проява без ден остават с месеца.
 */
@Composable
internal fun DateBadge(e: Event, modifier: Modifier = Modifier, weekday: Boolean = false) {
    // Плътна значка (бордо с пергамент, като в уиджета), а не розовият secondaryContainer.
    val (badge, onBadge) = paletteDateBadge(LocalThemeStyle.current.palette, LocalExtendedColors.current.isDark)
    val context = LocalContext.current
    val days = EventDates.badgeDays(e)
    val month = EventDates.badgeMonth(context, e)
    val weekdayNames = stringResource(R.string.calendar_weekdays)
    val below = if (weekday) EventMonths.badgeWeekdays(e)?.let { (from, to) ->
        fun short(d: DayOfWeek) = weekdayNames.split(',').getOrNull(d.value - 1)?.trim()?.uppercase().orEmpty()
        if (to == null) short(from) else short(from) + "–" + short(to)
    } ?: month else month
    // Минимален, а не фиксиран размер: при едър системен шрифт значката расте с текста, вместо да го реже.
    // Значката не „прелита“ към листа (би се разтеглила в него): листът сам „пада“ при отваряне.
    // Под месечна заглавка всички значки са еднакво широки (и „18–23 / ПТ–СР“ при едър шрифт) — текстът
    // на картите започва на една линия.
    val minWidth = if (weekday) rememberListBadgeWidth() else 58.dp
    Column(
        modifier.widthIn(min = minWidth).heightIn(min = 58.dp).clip(MaterialTheme.shapes.small)
            .background(badge).padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when {
            days != null -> {
                // „18–23“ — със същия Cormorant като единичния ден (не с по-дребния безсерифен шрифт),
                // само малко по-ситно, за да остане значката почти толкова тясна; тирето е по-тънко.
                Text(days, style = if (days.length > 2) rangeDaysStyle() else MaterialTheme.typography.headlineSmall, color = onBadge, maxLines = 1)
                below?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = onBadge, maxLines = 1) }
            }
            month != null -> {
                StitchedRhombus(onBadge, Modifier.padding(bottom = 4.dp).size(18.dp))
                Text(month, style = MaterialTheme.typography.labelSmall, color = onBadge, maxLines = 1)
            }
            else -> Icon(Icons.Outlined.Event, contentDescription = null, tint = onBadge)
        }
    }
}

/** Числата на период („18–23“) в значката: Cormorant като на единичния ден, по-ситно и със стегнати знаци. */
@Composable
private fun rangeDaysStyle(): TextStyle = MaterialTheme.typography.headlineSmall.let {
    it.copy(fontSize = it.fontSize * RANGE_DAYS_SCALE, letterSpacing = (-0.02).em)
}

/** Ширината на значка в списъка по месеци: колкото най-широкият период („28–30“, „ПН–СР“), поне 58 dp. */
@Composable
private fun rememberListBadgeWidth(): Dp {
    val measurer = rememberTextMeasurer()
    val range = rangeDaysStyle()
    val label = MaterialTheme.typography.labelSmall
    val density = LocalDensity.current
    return remember(range, label, density) {
        val widest = maxOf(
            measurer.measure("28–30", range).size.width,
            listOf("ПН–СР", "MO–WE").maxOf { measurer.measure(it, label).size.width },
        )
        with(density) { widest.toDp() } + 12.dp
    }.coerceAtLeast(58.dp)
}

/** Колко по-ситни са числата на период от единичния ден (23 → 19 sp): „18–23“ се събира в значката. */
private const val RANGE_DAYS_SCALE = 0.83f

/**
 * Карта на проява. [today] — показва се кратко „след N дни“ / „утре“ / „днес“ до раздела (до
 * [EventMonths.HINT_MAX_DAYS] дни напред); [underMonth] — картата е под месечна заглавка (значката
 * показва деня от седмицата вместо месеца).
 */
@Composable
fun EventCard(
    e: Event,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleMaxLines: Int = 2,
    today: LocalDate? = null,
    underMonth: Boolean = false,
    /** Най-малката височина (редът на „Начало“ със снимки — картите са еднакво високи, съдържанието е по средата). */
    minHeight: Dp = Dp.Unspecified,
    /** Мястото, ако не е обичайното (адресът на читалището) — ред с карфица под описанието. */
    place: String? = null,
) {
    PressableCard(onClick = onClick, modifier = modifier) {
        Row(Modifier.heightIn(min = minHeight).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            DateBadge(e, weekday = underMonth)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(e.title, style = MaterialTheme.typography.titleMedium, maxLines = titleMaxLines, overflow = TextOverflow.Ellipsis)
                // Мястото е почти винаги читалището — в картата е описанието, а мястото — в подробностите.
                val meta = listOfNotNull(e.time, e.description.ifBlank { e.place.orEmpty() }.ifBlank { null }).joinToString(" · ")
                if (meta.isNotBlank()) {
                    Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                if (place != null) EventPlaceLine(place, MaterialTheme.colorScheme.onSurfaceVariant, Modifier.padding(top = 2.dp))
                val hint = today?.let { EventMonths.daysUntil(e, it) }?.let { daysHint(it) }
                if (e.category != null || hint != null) {
                    Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        // Разделът е от сайта (на български) — на английски познатите се превеждат.
                        Text(
                            e.category?.let { rememberDataLabels().category(it).uppercase() }.orEmpty(),
                            style = MaterialTheme.typography.labelSmall, color = LocalExtendedColors.current.gold, modifier = Modifier.weight(1f),
                        )
                        if (hint != null) {
                            // В цвета на значката с датата (бордо) — различно от златния раздел до него.
                            val dark = LocalExtendedColors.current.isDark
                            val hintColor = if (dark) MaterialTheme.colorScheme.onSurface else paletteDateBadge(LocalThemeStyle.current.palette, false).first
                            Text(hint, style = MaterialTheme.typography.labelMedium, color = hintColor, maxLines = 1, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            }
        }
    }
}

/** Мястото на проявата: карфица и един ред (TalkBack чете само текста). */
@Composable
internal fun EventPlaceLine(place: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(FolkIcons.Pin, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(place, style = MaterialTheme.typography.bodySmall, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** „днес“ / „утре“ / „след 5 дни“. */
@Composable
private fun daysHint(days: Int): String = when (days) {
    0 -> stringResource(R.string.event_hint_today)
    1 -> stringResource(R.string.event_hint_tomorrow)
    else -> pluralStringResource(R.plurals.event_hint_in_days, days, days)
}

/**
 * Залепената заглавка на месеца в списъка: „Декември 2026“ (Cormorant) и броят събития вдясно, под тях —
 * пунктир в злато. Фонът е плътен (списъкът минава под нея). TalkBack: един ред-заглавие „Декември 2026,
 * 2 събития“.
 */
@Composable
private fun MonthHeader(month: YearMonth, count: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val title = EventDates.monthYear(context, month).replaceFirstChar { it.uppercase() }
    val gold = LocalExtendedColors.current.gold
    Column(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).semantics(mergeDescendants = true) { heading() }) {
        Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 6.dp, start = 4.dp, end = 4.dp)) {
            Text(
                title, style = MaterialTheme.typography.headlineMedium, color = LocalExtendedColors.current.heading,
                modifier = Modifier.weight(1f).alignByBaseline(),
            )
            Text(
                pluralStringResource(R.plurals.events_month_count, count, count), style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 8.dp).alignByBaseline(),
            )
        }
        DottedRule(gold.copy(alpha = 0.7f), Modifier.fillMaxWidth().padding(horizontal = 4.dp).height(2.dp))
    }
}

/** Пунктир (кръгли точки през 4 dp) — тихата черта под месечната заглавка. */
@Composable
private fun DottedRule(color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val r = size.height / 2f
        val step = 4.dp.toPx()
        var x = r
        while (x < size.width) {
            drawCircle(color, radius = r * 0.6f, center = androidx.compose.ui.geometry.Offset(x, r))
            x += step
        }
    }
}

/** ViewModel на събитията — същият за сегмента „Календар“ и за стария самостоятелен екран. */
@Composable
fun eventsViewModel(): EventsViewModel = appViewModel { EventsViewModel(it.eventsRepository, it.reminders, it.clock) }

/** Действията над събитията: абонамент за календара и изглед календар/списък. */
@Composable
fun EventsActions(vm: EventsViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var subscribe by rememberSaveable { mutableStateOf(false) }
    AppIconButton(Icons.Outlined.EventRepeat, stringResource(R.string.ics_subscribe), onClick = { subscribe = true })
    AppIconButton(
        if (ui.calendarMode) Icons.AutoMirrored.Outlined.ViewList else Icons.Outlined.CalendarMonth,
        stringResource(if (ui.calendarMode) R.string.events_list_view else R.string.events_calendar_view),
        onClick = { vm.setCalendarMode(!ui.calendarMode) },
    )
    if (subscribe) CalendarSubscribeSheet(onDismiss = { subscribe = false })
}

/**
 * Абонамент за календара на сайта (/events.ics): `webcal://` го отваря в приложението за
 * календар, което поддържа абонаменти. Google Календар на Android не може да се абонира
 * сам — затова „Копирай връзката“ и кратко обяснение как се добавя от уеб версията.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarSubscribeSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val url = Intents.eventsFeedUrl(LocalAppContainer.current.config.siteBaseUrl)
    val linkLabel = stringResource(R.string.ics_link_label)
    AppBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.ics_subscribe), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Text(stringResource(R.string.ics_sheet_text), style = MaterialTheme.typography.bodyMedium)
            AppButton(onClick = { Intents.subscribeCalendar(context, url); onDismiss() }, modifier = Modifier.fillMaxWidth(), prominent = true) {
                ButtonIcon(Icons.Outlined.EventRepeat); Text(stringResource(R.string.ics_subscribe_action))
            }
            Text(stringResource(R.string.ics_google_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            AppOutlinedButton(onClick = { Intents.copy(context, linkLabel, url) }, modifier = Modifier.fillMaxWidth()) {
                ButtonIcon(Icons.Outlined.ContentCopy); Text(stringResource(R.string.ics_copy_link))
            }
            Text(
                url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * Старият самостоятелен екран „Събития“ — само за запазени стекове от по-стари версии;
 * събитията вече са сегментът „Календар“ на раздела „Новини и събития“.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(onBack: () -> Unit, navigate: (String) -> Unit) {
    val vm = eventsViewModel()
    Scaffold(topBar = {
        BackTopBar(stringResource(R.string.events_title), onBack, actions = { EventsActions(vm) })
    }) { padding ->
        EventsContent(vm, navigate, Modifier.padding(padding))
    }
}

/**
 * Събитията — списък или месечен календар; [header] стои над тях (сегментите на раздела).
 * [reselectTab] — разделът, чието повторно докосване превърта видимия изглед до началото.
 */
@Composable
fun EventsContent(
    vm: EventsViewModel,
    navigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    reselectTab: String? = null,
    header: @Composable () -> Unit = {},
) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val calendarState = rememberLazyListState()
    val monthScroll = rememberScrollState()
    if (reselectTab != null) TabReselectEffect(reselectTab) {
        if (ui.calendarMode) {
            monthScroll.animateScrollTo(0)
            calendarState.animateScrollToItem(0)
        } else listState.animateScrollToItem(0)
    }
    LeafRefreshBox(ui.state.refreshing, onRefresh = { vm.refresh() }, modifier = modifier.fillMaxSize()) {
        Column {
            header()
            SyncBanner(ui.state.fromCache, ui.state.syncedAt, ui.state.refreshError)
            AnimatedContent(ui.calendarMode, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "mode") { calendar ->
                if (calendar) {
                    CalendarLayout(ui, vm, navigate, calendarState, monthScroll)
                } else {
                    Column {
                        val labels = rememberDataLabels()
                        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(ui.category == null, onClick = { haptic.performHapticFeedback(HapticFeedbackType.SegmentTick); vm.setCategory(null) }, label = { Text(stringResource(R.string.filter_all)) }, colors = appFilterChipColors())
                            }
                            items(ui.categories) { c ->
                                FilterChip(ui.category == c, onClick = { haptic.performHapticFeedback(HapticFeedbackType.SegmentTick); vm.setCategory(c) }, label = { Text(labels.category(c)) }, colors = appFilterChipColors())
                            }
                        }
                        EventsState(ui, vm) { list ->
                            // По месеци: заглавката на месеца стои залепена горе, докато се превърта през него.
                            val groups = remember(list, ui.today) { EventMonths.group(list, ui.today) }
                            StayAtTop(groups.firstOrNull()?.let { it.month ?: it.events.first().id }, listState)
                            // На таблет списъкът не се разтяга по цялата ширина (до 720 dp, в средата).
                            HideBottomBarOnScroll(listState)
                            LazyColumn(
                                state = listState, contentPadding = underBarPadding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                var first = 0
                                for (g in groups) {
                                    val base = first
                                    g.month?.let { m ->
                                        stickyHeader(key = "month-$m", contentType = "month") { MonthHeader(m, g.events.size, Modifier.widthIn(max = ListMaxWidth)) }
                                    }
                                    itemsIndexed(g.events, key = { _, e -> e.id }, contentType = { _, _ -> "event" }) { i, e ->
                                        EventCard(
                                            e, onClick = { navigate(Routes.event(e.id)) }, today = ui.today, underMonth = g.month != null,
                                            modifier = Modifier.widthIn(max = ListMaxWidth).fillMaxWidth().animateItem().animateEntrance(base + i),
                                        )
                                    }
                                    first += g.events.size
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Зареждане, грешка и празен списък; [emptyIsContent] — празният месец е съдържание (календарът остава). */
@Composable
private fun EventsState(ui: EventsUiState, vm: EventsViewModel, emptyIsContent: Boolean = false, content: @Composable (List<Event>) -> Unit) =
    StateContent(
        state = ui.state.map { ui.visible },
        onRetry = { vm.refresh() },
        isEmpty = { !emptyIsContent && it.isEmpty() },
        skeleton = { SkeletonList(withImage = false) },
        empty = {
            EmptyView(
                stringResource(R.string.events_empty), stringResource(R.string.events_empty_hint),
                icon = Icons.Outlined.EventAvailable, animation = { DancingFigures(Modifier.fillMaxSize()) },
            )
        },
        errorSubject = stringResource(R.string.subject_events),
        // Ключовете в списъците са уникални, дори кешът да носи повторен id.
        content = { list -> content(remember(list) { list.distinctBy { it.id } }) },
    )

/** Най-широкият списък със събития (таблет): картите не се разтягат по целия екран. */
private val ListMaxWidth = 720.dp

/** Най-широкият месечен календар — по-широк дава клетки, които не се събират на височина. */
private val CalendarMaxWidth = 480.dp

/**
 * Месечният календар и проявите под него. Преди календарът стоеше в непревъртаща се колона
 * с квадратни клетки по цялата ширина — хоризонтално шестте реда бяха ~660 dp, последните
 * седмици се рязаха, а списъкът за деня оставаше с нулева височина. Сега:
 * - телефон: календарът (до [CalendarMaxWidth]) и списъкът са в една превъртаща се колона;
 * - широк прозорец (от 840 dp): календарът отляво, списъкът отдясно — всеки се превърта сам.
 */
@Composable
private fun CalendarLayout(
    ui: EventsUiState,
    vm: EventsViewModel,
    navigate: (String) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    monthScroll: ScrollState = rememberScrollState(),
) {
    val onPrev = { vm.shiftMonth(-1) }
    val onNext = { vm.shiftMonth(1) }
    if (windowWidth() >= 840.dp) {
        Row(Modifier.fillMaxSize()) {
            Column(Modifier.width(400.dp).fillMaxHeight().verticalScroll(monthScroll).padding(bottom = 16.dp)) {
                MonthCalendar(ui, onPrev, onNext, vm::select)
            }
            Box(Modifier.weight(1f).fillMaxHeight()) {
                EventsState(ui, vm, emptyIsContent = true) { list ->
                    LazyColumn(state = listState, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (list.isEmpty()) item("empty") { MonthEmpty() }
                        itemsIndexed(list, key = { _, e -> e.id }) { i, e ->
                            EventCard(e, onClick = { navigate(Routes.event(e.id)) }, today = ui.today, modifier = Modifier.fillMaxWidth().animateItem().animateEntrance(i))
                        }
                    }
                }
            }
        }
    } else {
        EventsState(ui, vm, emptyIsContent = true) { list ->
            HideBottomBarOnScroll(listState)
            LazyColumn(
                state = listState,
                contentPadding = underBarPadding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item("calendar") {
                    MonthCalendar(ui, onPrev, onNext, vm::select, Modifier.widthIn(max = CalendarMaxWidth).fillMaxWidth())
                }
                if (list.isEmpty()) item("empty") { MonthEmpty() }
                itemsIndexed(list, key = { _, e -> e.id }) { i, e ->
                    EventCard(
                        e, onClick = { navigate(Routes.event(e.id)) }, today = ui.today,
                        modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 720.dp).fillMaxWidth().animateItem().animateEntrance(i),
                    )
                }
            }
        }
    }
}

/** Месецът е без прояви — кратък ред под календара (той остава, за да се смени месецът). */
@Composable
private fun MonthEmpty() {
    Text(
        stringResource(R.string.calendar_month_empty), style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun MonthCalendar(ui: EventsUiState, onPrev: () -> Unit, onNext: () -> Unit, onSelect: (LocalDate) -> Unit, modifier: Modifier = Modifier) {
    val month = ui.month
    val context = LocalContext.current
    val monthTitle = if (Formatters.isBulgarian(context)) BulgarianDates.monthName(month.monthValue)
    else month.month.getDisplayName(java.time.format.TextStyle.FULL_STANDALONE, java.util.Locale.ENGLISH)
    BoxWithConstraints(modifier.padding(horizontal = 12.dp)) {
        // Клетката е поне 48 dp (зоната за докосване), но не по-висока от 56 dp: на широк екран
        // редовете не растат с ширината. Кръгът е по-малкото от двете измерения.
        val cellHeight = (maxWidth / 7).coerceIn(48.dp, 56.dp)
        val circle = minOf(maxWidth / 7, cellHeight) - 4.dp
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIconButton(Icons.Outlined.ChevronLeft, stringResource(R.string.calendar_prev), onClick = onPrev)
                Text(
                    monthTitle.replaceFirstChar { it.uppercase() } + " " + month.year,
                    style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.weight(1f).semantics { heading() },
                )
                AppIconButton(Icons.Outlined.ChevronRight, stringResource(R.string.calendar_next), onClick = onNext)
            }
            val dayNames = stringResource(R.string.calendar_weekdays).split(',')
            Row(Modifier.fillMaxWidth()) {
                dayNames.forEach { d ->
                    Text(d, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }
            val first = month.atDay(1)
            val offset = (first.dayOfWeek.value - DayOfWeek.MONDAY.value)
            val cells = offset + month.lengthOfMonth()
            val rows = (cells + 6) / 7
            val eventLabel = stringResource(R.string.calendar_has_events)
            val todayLabel = stringResource(R.string.calendar_today)
            val selectLabel = stringResource(R.string.calendar_show_day)
            for (r in 0 until rows) {
                Row(Modifier.fillMaxWidth()) {
                    for (c in 0 until 7) {
                        val dayNum = r * 7 + c - offset + 1
                        val inMonth = dayNum in 1..month.lengthOfMonth()
                        val date = if (inMonth) month.atDay(dayNum) else null
                        val has = date != null && date in ui.daysWithEvents
                        val isSel = date != null && date == ui.selectedDate
                        val isToday = date != null && date == ui.today
                        // Клетката (цялата колона, поне 48dp висока) е зоната за докосване;
                        // кръгът вътре е само визуален.
                        val cellModifier = if (date != null) {
                            Modifier.clip(CircleShape)
                                .clickable(enabled = has, onClickLabel = selectLabel) { onSelect(date) }
                                .semantics {
                                    selected = isSel
                                    contentDescription = listOfNotNull(
                                        Formatters.date(context, date),
                                        todayLabel.takeIf { isToday },
                                        eventLabel.takeIf { has },
                                    ).joinToString(", ")
                                }
                        } else Modifier
                        Box(Modifier.weight(1f).height(cellHeight).then(cellModifier), contentAlignment = Alignment.Center) {
                            if (date != null) {
                                Box(
                                    Modifier.size(circle).clip(CircleShape)
                                        .background(if (isSel) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent)
                                        .then(if (isToday && !isSel) Modifier.border(1.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        dayNum.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (has) {
                                        // Бродиран ромб вместо точка: проява в този ден.
                                        StitchedRhombus(
                                            if (isSel) MaterialTheme.colorScheme.onPrimary else LocalExtendedColors.current.gold,
                                            Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp).size(12.dp),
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
}

@Composable
fun EventDetailScreen(id: String, onBack: () -> Unit, openLink: (String) -> Unit) {
    val vm = appViewModel(key = "event-$id") { EventDetailViewModel(id, it.eventsRepository, it.reminders) }
    val event by vm.event.collectAsStateWithLifecycle()
    val loaded by vm.loaded.collectAsStateWithLifecycle()
    val loadError by vm.error.collectAsStateWithLifecycle()
    val hasReminder by vm.hasReminder.collectAsStateWithLifecycle()
    val result by vm.reminderResult.collectAsStateWithLifecycle()
    // Върнали сме се от календара — отрязъкът на листа се откъсва (веднъж; дали е запазено там, не се знае).
    val torn by vm.torn.collectAsStateWithLifecycle()
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) { vm.resumed() }
    val context = LocalContext.current
    val zone = LocalAppContainer.current.clock.zone()
    val snackbar = remember { SnackbarHostState() }
    val msgOn = stringResource(R.string.reminder_set)
    val msgOff = stringResource(R.string.reminder_removed)
    val msgPast = stringResource(R.string.reminder_past)
    val msgBlocked = stringResource(R.string.reminder_blocked)
    val msgSwitchOff = stringResource(R.string.reminder_events_switch_off)
    val msgSwitchOn = stringResource(R.string.reminder_events_switch_on)
    val container = LocalAppContainer.current
    val settings = container.settings
    val scope = rememberCoroutineScope()
    val resources = androidx.compose.ui.platform.LocalResources.current
    val success = rememberSuccessFeedback()
    LaunchedEffect(result) {
        // Зададеното напомняне — успех: вибрация и шевичено конфети (при намалено движение — само снекбарът).
        if (result == true) success()
        when (result) {
            // Кога точно ще дойде напомнянето.
            // Денят в календара се отбелязва с бод (Lottie, веднъж) пред текста.
            true -> snackbar.showAnimated(
                vm.event.value?.let { vm.remindAt(it) }
                    ?.let { resources.getString(R.string.reminder_set_at, Formatters.dateTime(context, java.time.Instant.ofEpochMilli(it))) }
                    ?: msgOn,
                LottieSpec.CALENDAR_EVENT,
            )
            false -> snackbar.showSnackbar(if (vm.event.value?.let { vm.canRemind(it) } == false) msgPast else msgOff)
            null -> Unit
        }
        vm.reminderResult.value = null
    }
    val permission = org.chyavorec.app.ui.screens.settings.rememberNotificationPermission()

    // Споделянето като картинка — на нивото на екрана (бутонът в лентата може да изчезне, докато се рисува).
    val share = rememberShareImageState()
    ShareImageHost(share)
    Scaffold(
        topBar = {
            BackTopBar("", onBack, paneLabel = event?.title.orEmpty(), actions = {
                event?.let { e ->
                    val text = listOfNotNull(e.title, EventDates.label(context, e), e.time, e.place, e.sourceUrl).joinToString("\n")
                    // Връзката (текст) или карта-картинка с QR код към събитието.
                    ShareActionButton(
                        onShareLink = { Intents.share(context, e.title, text) },
                        image = { ShareImageRequest(ShareCards.event(context, e), e.title, text) },
                        state = share,
                    )
                    org.chyavorec.app.ui.components.PinShortcutMenu({ org.chyavorec.app.ui.navigation.PinnedShortcuts.event(context, e) }, snackbar)
                }
            })
        },
        snackbarHost = { AppSnackbarHost(snackbar) },
    ) { padding ->
        val e = event
        if (e == null) {
            val error = loadError
            when {
                // „Няма го“ — само когато списъкът е зареден и събитието наистина липсва.
                loaded -> ErrorView(AppError.NotFound, onRetry = null, modifier = Modifier.padding(padding))
                // Без данни (без връзка, празен кеш) — „Опитай отново“; при връзка се опитва сам.
                error != null -> ErrorView(error, onRetry = { vm.retry() }, modifier = Modifier.padding(padding), subject = stringResource(R.string.subject_events))
                else -> SkeletonCards(Modifier.padding(padding))
            }
            return@Scaffold
        }
        val date = e.date?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val today = LocalAppContainer.current.clock.today()
        val place = e.place?.takeIf { it.isNotBlank() }
        // Напомнянето: без разрешение (или с изключени известия за събития) то не би се показало —
        // не се задава, а се казва защо (с бутон към настройките).
        val onReminder: () -> Unit = {
            if (hasReminder) vm.toggleReminder()
            else permission.requestWithResult { access ->
                val events = org.chyavorec.app.notifications.Channel.EVENTS
                val status = org.chyavorec.app.ui.screens.settings.notificationStatus(context, listOf(events))
                if (access == NotificationAccess.GRANTED && status.allows(events)) scope.launch {
                    // Изключени „Събития“ в Настройки › Известия: напомнянето не би дошло — казваме
                    // го и предлагаме да се включат (едно докосване), вместо звънче, което мълчи.
                    if (settings.current().notifyEvents) vm.toggleReminder()
                    else if (snackbar.showSnackbar(msgSwitchOff, actionLabel = msgSwitchOn, withDismissAction = true) == SnackbarResult.ActionPerformed) {
                        settings.setNotifyEvents(true)
                        org.chyavorec.app.push.PushTopicSync.request(context, container)
                        vm.toggleReminder()
                    }
                }
                else scope.launch {
                    snackbar.showNotificationsBlocked(
                        context,
                        if (access == NotificationAccess.GRANTED) NotificationAccess.BLOCKED else access,
                        msgBlocked,
                        events.takeIf { !status.appBlocked },
                    )
                }
            }
        }
        // Публикация има само проява с отделна страница. Адресът на самия календар (списъка, от който се идва) не е
        // публикация — отваря се сайтът, а проявата остава под него.
        val ownPost = DeepLinks.forUrl(e.sourceUrl, container.config.siteBaseUrl)?.stack?.isEmpty() != true
        val actions: @Composable (Modifier) -> Unit = { m ->
            EventActions(
                showCalendar = e.date != null, onCalendar = { if (Intents.addToCalendar(context, e, zone)) vm.calendarOpened() },
                showReminder = vm.canRemind(e) || hasReminder, hasReminder = hasReminder, onReminder = onReminder,
                showRoute = place != null, onRoute = { place?.let { Intents.map(context, Intents.placeQuery(it)) } },
                ownPost = ownPost, onSource = { if (ownPost) openLink(e.sourceUrl) else Intents.openUrl(context, e.sourceUrl) }, modifier = m,
            )
        }
        val photo: @Composable (Modifier) -> Unit = { m ->
            e.imageUrl?.let {
                SiteImage(it, width = windowWidth() - 32.dp, contentDescription = null, modifier = m.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.large))
            }
        }
        val details: @Composable () -> Unit = {
            Text(e.title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
            // Датата и часът са на листа; без ден — месецът („декември 2026 — без точен ден“), без дата — старият ред.
            if (date == null) {
                DetailLine(Icons.Outlined.Event, EventDates.undatedLine(context, e) ?: stringResource(R.string.event_no_date))
                e.time?.let { DetailLine(Icons.Outlined.AccessTime, it) }
                e.category?.let { DetailLine(Icons.Outlined.Sell, rememberDataLabels().category(it)) }
            } else if (EventCalendar.isRange(e)) {
                // Многодневна: листът е за началото, а целият период — тук („18–23 декември 2026“).
                EventDates.label(context, e)?.let { DetailLine(Icons.Outlined.Event, it) }
            }
            // Мястото отваря картата (в селото — „<място>, с. Яворец“).
            place?.let {
                DetailLine(
                    Icons.Outlined.Place, it,
                    onClickLabel = stringResource(R.string.event_open_map),
                    trailing = Icons.Outlined.Map,
                ) { Intents.map(context, Intents.placeQuery(it)) }
            }
            e.organizer?.let { DetailLine(Icons.Outlined.Groups, it) }
            if (e.description.isNotBlank()) {
                Text(e.description, style = MaterialTheme.typography.bodyLarge)
            }
        }
        val scroll = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(bottom = 32.dp)
        // От 720 dp (таблет, телефон хоризонтално) листът и действията са отляво, текстът — отдясно.
        if (date != null && windowWidth() >= 720.dp) {
            Row(scroll.padding(ScreenGutter), horizontalArrangement = Arrangement.spacedBy(AppSpacing.Section)) {
                Column(Modifier.width(340.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    EventLeaf(e, date, today, torn = torn)
                    actions(Modifier)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    photo(Modifier)
                    details()
                }
            }
        } else {
            Column(scroll.padding(horizontal = ScreenGutter, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (date != null) EventLeaf(e, date, today, Modifier.align(Alignment.CenterHorizontally), torn = torn)
                photo(Modifier)
                details()
                Spacer(Modifier.height(4.dp))
                actions(Modifier)
            }
        }
    }
}

/** Ред с икона; с [onClick] — докосваем (поне 48 dp), с [trailing] икона и етикет за екранния четец. */
@Composable
private fun DetailLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClickLabel: String? = null,
    trailing: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: (() -> Unit)? = null,
) {
    val clickable = if (onClick != null) {
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(MaterialTheme.shapes.small)
            .clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick)
    } else Modifier
    Row(clickable, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = LocalExtendedColors.current.gold, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text, style = MaterialTheme.typography.titleMedium,
            color = if (onClick != null) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Unspecified,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            Icon(trailing, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
    }
}
