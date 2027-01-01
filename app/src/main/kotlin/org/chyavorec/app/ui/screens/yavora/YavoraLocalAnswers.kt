package org.chyavorec.app.ui.screens.yavora

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.AppListItem
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkListPlate
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.catalog.BookListItem
import org.chyavorec.app.ui.screens.catalog.CatalogSearchRequest
import org.chyavorec.app.ui.screens.catalog.CatalogSearchRequests
import org.chyavorec.app.ui.screens.events.EventCard
import org.chyavorec.app.ui.screens.events.EventDates
import org.chyavorec.app.ui.screens.search.pageIcon
import org.chyavorec.data.site.SiteLinkClassifier
import org.chyavorec.data.yavora.YavoraBookFilter
import org.chyavorec.data.yavora.YavoraBookKind
import org.chyavorec.data.yavora.YavoraLocalAnswer
import org.chyavorec.data.yavora.YavoraNear
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventCalendar
import org.chyavorec.domain.model.SearchField
import java.time.LocalDate

/**
 * Примерните въпроси — на български и в английския интерфейс (ЯВОРА разбира въпроси на български),
 * затова са тук, а не в преводите.
 */
internal object YavoraSamples {
    val START = listOf("какво има този уикенд", "детски книги", "работно време", "кога е основано читалището")
    const val HELP = "какво можеш"

    /** Въпрос, за който си струва изкуственият интелект — предлага се само когато е включен. */
    const val AI = "Какви награди има фолклорна група „Явор“?"

    private val NEXT_EVENTS = listOf("следващия месец", "какво има този уикенд")
    private val OTHER_BOOKS = listOf("нови книги", "детски книги")

    /** Подсказките под последното съобщение, както на сайта; докато се отговаря — няма. */
    fun of(ui: YavoraUi): List<String> {
        if (ui.busy) return emptyList()
        val last = ui.messages.lastOrNull() ?: return START + HELP + listOfNotNull(AI.takeIf { ui.ready })
        return when (val answer = (last as? YavoraMessage.Local)?.answer) {
            YavoraLocalAnswer.Greeting, YavoraLocalAnswer.HowAreYou, YavoraLocalAnswer.Help -> START
            YavoraLocalAnswer.Thanks -> START.take(2)
            is YavoraLocalAnswer.Events -> if (answer.events.isEmpty()) NEXT_EVENTS else emptyList()
            is YavoraLocalAnswer.Books -> if (answer.books.isEmpty()) OTHER_BOOKS else emptyList()
            is YavoraLocalAnswer.Nothing -> listOf(HELP)
            else -> emptyList()
        }
    }
}

/**
 * Собственият отговор на ЯВОРА: изречение и под него редовете на приложението — събития, книги,
 * новини и страници, — всеки води към своя екран. [today] — за „беше“ и „след N дни“, [onAsk] — същият въпрос пак.
 */
@Composable
internal fun YavoraLocalView(
    message: YavoraMessage.Local,
    today: LocalDate,
    links: YavoraLinks,
    onSeen: () -> Unit,
    modifier: Modifier = Modifier,
    onAsk: (String) -> Unit = {},
) {
    val fresh = remember(message.id) { !message.seen }
    LaunchedEffect(message.id) { onSeen() }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (val a = message.answer) {
            null -> {
                Said(stringResource(R.string.yavora_failed), fresh)
                LinkButton(stringResource(R.string.action_search)) { links.navigate(Routes.search(message.question)) }
            }
            YavoraLocalAnswer.Greeting -> Said(stringResource(R.string.yavora_hello), fresh)
            YavoraLocalAnswer.HowAreYou -> Said(stringResource(R.string.yavora_how_are_you), fresh)
            YavoraLocalAnswer.Thanks -> Said(stringResource(R.string.yavora_thanks), fresh)
            YavoraLocalAnswer.Goodbye -> Said(stringResource(R.string.yavora_goodbye), fresh)
            YavoraLocalAnswer.Help -> HelpAnswer(fresh)
            is YavoraLocalAnswer.Quick -> {
                Said(a.answer.answer, fresh, title = a.answer.title, bulgarian = true)
                LinkButton(stringResource(R.string.search_quick_answer_source, a.answer.sourceLabel)) { links.openLink(a.answer.sourceUrl) }
            }
            is YavoraLocalAnswer.Events -> EventsAnswer(a, today, links, fresh)
            is YavoraLocalAnswer.When -> {
                Said(whenSentence(a.event, today), fresh)
                EventRows(listOf(a.event), today, links)
                CalendarSource(links)
            }
            is YavoraLocalAnswer.Books -> BooksAnswer(a, links, fresh)
            is YavoraLocalAnswer.Near -> {
                Said(stringResource(R.string.yavora_near), fresh)
                AppCard(Modifier.fillMaxWidth()) { PageRows(a.hits, links) }
            }
            is YavoraLocalAnswer.Results -> ResultsAnswer(a, links, fresh)
            is YavoraLocalAnswer.OpenSearch -> {
                Said(stringResource(R.string.yavora_open_search, a.query), fresh)
                LinkButton(stringResource(R.string.yavora_show_all)) { links.navigate(Routes.search(a.query)) }
            }
            is YavoraLocalAnswer.Nothing -> Said(stringResource(R.string.yavora_nothing, a.query), fresh)
            YavoraLocalAnswer.NoData -> {
                Said(stringResource(R.string.yavora_no_data), fresh)
                TextButton(onClick = { onAsk(message.question) }, modifier = Modifier.padding(horizontal = 4.dp).heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.action_retry))
                }
            }
        }
    }
}

/**
 * Изречението на ЯВОРА — до знака ѝ. При много едър шрифт знакът отстъпва мястото си на текста.
 * TalkBack го казва веднъж, при появата ([fresh]).
 */
@Composable
internal fun Said(text: String, fresh: Boolean = false, title: String? = null, bulgarian: Boolean = false) {
    Row(Modifier.fillMaxWidth()) {
        if (LocalDensity.current.fontScale <= AVATAR_MAX_FONT_SCALE) {
            YavoraAvatar(32.dp)
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f).padding(top = 5.dp).testTag(YAVORA_ANSWER_TAG).answerSemantics(fresh)) {
            val titleStyle = MaterialTheme.typography.titleMedium
            val style = MaterialTheme.typography.bodyLarge
            if (title != null) Text(title, style = if (bulgarian) titleStyle.bulgarian() else titleStyle, modifier = Modifier.padding(bottom = 4.dp))
            Text(text, style = if (bulgarian) style.bulgarian() else style)
        }
    }
}

@Composable
private fun HelpAnswer(fresh: Boolean) {
    Said(stringResource(R.string.yavora_help), fresh)
    AppCard(Modifier.fillMaxWidth()) {
        HelpRow(FolkIcons.Pin, FolkMotif.ROSETTE, R.string.yavora_help_quick, R.string.yavora_help_quick_desc)
        HelpRow(FolkIcons.Books, FolkMotif.RHOMBUS, R.string.yavora_help_books, R.string.yavora_help_books_desc)
        HelpRow(FolkIcons.Events, FolkMotif.ROSETTE, R.string.yavora_help_events, R.string.yavora_help_events_desc)
        HelpRow(FolkIcons.Chitalishte, FolkMotif.ROSETTE, R.string.yavora_help_site, R.string.yavora_help_site_desc)
    }
}

@Composable
private fun HelpRow(icon: ImageVector, motif: FolkMotif, title: Int, text: Int) = AppListItem(
    headlineContent = { Text(stringResource(title)) },
    supportingContent = { Text(stringResource(text)) },
    leadingContent = { FolkListPlate(icon, motif) },
    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
)

// ── Събития ───────────────────────────────────────────────────────────────

@Composable
private fun EventsAnswer(a: YavoraLocalAnswer.Events, today: LocalDate, links: YavoraLinks, fresh: Boolean) {
    val label = a.period.label
    if (a.events.isEmpty()) {
        val none = stringResource(R.string.yavora_events_none, label)
        Said(if (a.upcoming.isEmpty()) none else none + " " + stringResource(R.string.yavora_events_upcoming), fresh)
        EventRows(a.upcoming, today, links)
    } else {
        Said(
            if (a.period.to.isBefore(today)) stringResource(R.string.yavora_events_past, label, a.period.from.year)
            else pluralStringResource(R.plurals.yavora_events_found, a.total, a.total, label.replaceFirstChar { it.uppercase() }),
            fresh,
        )
        EventRows(a.events, today, links)
    }
    // Всички прояви за периода са в календара — търсенето на приложението не търси по дата.
    CalendarSource(links)
}

@Composable
private fun EventRows(events: List<Event>, today: LocalDate, links: YavoraLinks) = events.forEach { e ->
    EventCard(e, onClick = { links.navigate(Routes.event(e.id)) }, modifier = Modifier.fillMaxWidth(), today = today)
}

@Composable
private fun CalendarSource(links: YavoraLinks) =
    LinkButton(stringResource(R.string.search_quick_answer_source, stringResource(R.string.yavora_events_calendar))) { links.navigate(Routes.EVENTS) }

/** „Никулден — 6 декември 2026 г.“ / „… беше на …“ / „… без точна дата.“ */
@Composable
private fun whenSentence(e: Event, today: LocalDate): String {
    val start = EventCalendar.start(e) ?: return stringResource(R.string.yavora_when_undated, e.title)
    val date = EventDates.label(LocalContext.current, e).orEmpty()
    val past = (EventCalendar.end(e) ?: start).isBefore(today)
    val sentence = stringResource(if (past) R.string.yavora_when_was else R.string.yavora_when_is, e.title, date)
    return if (sentence.endsWith('.')) sentence else "$sentence."
}

// ── Книги ─────────────────────────────────────────────────────────────────

@Composable
private fun BooksAnswer(a: YavoraLocalAnswer.Books, links: YavoraLinks, fresh: Boolean) {
    val kind = booksLabel(a.filter)
    if (a.books.isEmpty()) {
        Said(stringResource(R.string.yavora_books_none, kind), fresh)
    } else {
        val titles = pluralStringResource(R.plurals.yavora_titles, a.titles, a.titles)
        val copies = pluralStringResource(R.plurals.book_copies, a.copies, a.copies)
        Said(
            // „Само наличните“ — „400 екземпляра, от тях 400 налични“ не казва нищо повече.
            if (a.filter.onlyAvailable && a.available == a.copies) stringResource(R.string.yavora_books_found_only, kind, titles, copies)
            else stringResource(R.string.yavora_books_found, kind, titles, copies, pluralStringResource(R.plurals.yavora_available, a.available, a.available)),
            fresh,
        )
        BookRows(a.books, links)
    }
    if (a.titles > a.books.size) {
        // Търсенето на приложението не знае „детски“ и „налични“ — всички книги са в каталога със същите филтри.
        LinkButton(stringResource(R.string.search_show_all, a.titles)) {
            CatalogSearchRequests.pending.value = catalogRequest(a.filter)
            links.navigate(Routes.CATALOG)
        }
    }
    LinkButton(stringResource(R.string.search_quick_answer_source, stringResource(R.string.yavora_books_catalog))) { links.navigate(Routes.CATALOG) }
}

/** Каталогът със същите филтри: отделът се намира по част от името му („за деца“, „краеведски“). */
internal fun catalogRequest(f: YavoraBookFilter) = CatalogSearchRequest(
    text = f.author.orEmpty(),
    field = if (f.author != null) SearchField.AUTHOR else SearchField.ALL,
    departmentHint = when (f.kind) {
        YavoraBookKind.CHILDREN -> "деца"
        YavoraBookKind.LOCAL_HISTORY -> "краевед"
        YavoraBookKind.REFERENCE -> "справоч"
        YavoraBookKind.ALL, YavoraBookKind.NEWEST -> null
    },
    newest = f.newest,
    onlyAvailable = f.onlyAvailable,
)

@Composable
private fun booksLabel(f: YavoraBookFilter): String {
    val kind = stringResource(
        when (f.kind) {
            YavoraBookKind.ALL -> R.string.yavora_books_all
            YavoraBookKind.CHILDREN -> R.string.yavora_books_children
            YavoraBookKind.LOCAL_HISTORY -> R.string.yavora_books_local
            YavoraBookKind.REFERENCE -> R.string.yavora_books_reference
            YavoraBookKind.NEWEST -> R.string.yavora_books_newest
        },
    )
    val available = if (f.onlyAvailable) stringResource(R.string.yavora_books_only_available) else null
    val author = f.author?.let { stringResource(R.string.yavora_books_author, it) }
    return listOfNotNull(kind, available, author).joinToString(", ")
}

@Composable
private fun BookRows(books: List<CatalogBook>, links: YavoraLinks) = AppCard(Modifier.fillMaxWidth()) {
    Column(Modifier.padding(vertical = 6.dp)) {
        books.forEach { b -> BookListItem(b, onClick = { links.navigate(Routes.book(b.inv)) }) }
    }
}

// ── Новини, страници и обикновено търсене ─────────────────────────────────

@Composable
private fun ResultsAnswer(a: YavoraLocalAnswer.Results, links: YavoraLinks, fresh: Boolean) {
    val books = if (a.bookCount > 0) pluralStringResource(R.plurals.yavora_found_books, a.bookCount, a.bookCount) else null
    val pages = if (a.pageCount > 0) pluralStringResource(R.plurals.yavora_found_pages, a.pageCount, a.pageCount) else null
    val found = if (books != null && pages != null) stringResource(R.string.yavora_results_both, books, pages) else books ?: pages.orEmpty()
    Said(stringResource(R.string.yavora_results, found, a.query), fresh)
    if (a.pages.isNotEmpty()) AppCard(Modifier.fillMaxWidth()) { PageRows(a.pages, links) }
    if (a.books.isNotEmpty()) BookRows(a.books, links)
    val total = a.bookCount + a.pageCount
    if (total > a.books.size + a.pages.size) LinkButton(stringResource(R.string.search_show_all, total)) { links.navigate(Routes.search(a.query)) }
}

/** Новина или страница: заглавието, видът и датата, и самото изречение, което отговаря на въпроса. */
@Composable
private fun PageRows(hits: List<YavoraNear>, links: YavoraLinks) = hits.forEach { hit ->
    val source = hit.source
    val icon = remember(source) { pageIcon(SiteLinkClassifier.link(source.title, source.url, "").kind) }
    val details = listOf(source.kind, source.date).filter { it.isNotBlank() }.joinToString(" · ")
    AppListItem(
        headlineContent = { Text(source.title, style = MaterialTheme.typography.titleMedium.bulgarian(), maxLines = 3, overflow = TextOverflow.Ellipsis) },
        supportingContent = {
            Column {
                if (details.isNotEmpty()) Text(details, style = MaterialTheme.typography.bodySmall.bulgarian())
                if (hit.snippet.isNotBlank()) Text(hit.snippet, style = MaterialTheme.typography.bodyMedium.bulgarian(), modifier = Modifier.padding(top = 2.dp))
            }
        },
        leadingContent = { FolkListPlate(icon, FolkMotif.ROSETTE) },
        modifier = Modifier.clickable { links.openLink(source.url) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

/** Над този мащаб на шрифта знакът на ЯВОРА не стои до текста — мястото е за думите. */
internal const val AVATAR_MAX_FONT_SCALE = 1.5f
