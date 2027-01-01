package org.chyavorec.data.yavora

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.chyavorec.core.AppClock
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.SystemClock
import org.chyavorec.data.catalog.CatalogSearcher
import org.chyavorec.data.catalog.CatalogTitle
import org.chyavorec.data.catalog.CatalogTitles
import org.chyavorec.data.site.QuickAnswer
import org.chyavorec.data.site.QuickAnswerMatcher
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.CatalogQuery
import org.chyavorec.domain.model.CatalogSort
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventCalendar
import org.chyavorec.domain.model.EventKeys
import org.chyavorec.domain.model.SearchField
import org.chyavorec.domain.model.SiteSearchDoc
import java.time.LocalDate
import java.time.YearMonth

/**
 * Собствените отговори на ЯВОРА — `composeAnswer` от `javora/javora-chat.js` на сайта, в същия ред:
 * поздрав, готов отговор, доуточнение, „кога е …“, прояви за период, книги по вид, откъс по смисъла,
 * търсене, честно „не открих“. Без мрежа и без изкуствен интелект; въпросът не се записва никъде.
 *
 * Данните идват от кеша на приложението (без връзка ЯВОРА пак отговаря):
 * - [quickAnswers], [siteDocs] — бързите отговори и индексът на сайта;
 * - [events] — целият календар, И С МИНАЛИТЕ прояви (`EventsRepository.cached()`, не `cachedCurrent()`):
 *   „кога беше Лазаровден“ и „какво имаше през май“ питат за тях;
 * - `null` от [siteDocs] или [events] — още нищо не е изтеглено: „нямам данните“, а не „няма такова“;
 * - [catalog] — `null`, докато каталогът не е зареден (тогава отговаря без книги).
 *
 * Подготвеното за търсене се пази, докато данните са същите.
 */
class YavoraLocalBrain(
    private val quickAnswers: suspend () -> List<QuickAnswer>,
    private val siteDocs: suspend () -> List<SiteSearchDoc>?,
    private val events: suspend () -> List<Event>?,
    private val catalog: suspend () -> CatalogSearcher?,
    private val clock: AppClock = SystemClock,
    private val work: CoroutineDispatcher = Dispatchers.Default,
) : YavoraBrain {

    private class Prepared(val answers: List<QuickAnswer>, val docs: List<SiteSearchDoc>?, val events: List<Event>?) {
        val quick = QuickAnswerMatcher.prepare(answers)
        val search by lazy { YavoraSiteSearch(docs.orEmpty(), events.orEmpty()) }
        val retriever by lazy { YavoraRetriever.build(docs.orEmpty(), answers) }
    }

    /** Паметта на разговора: последният въпрос с резултат. „Нов разговор“ я сменя, така че закъснял отговор не я пълни. */
    private class Memory(@Volatile var lastQuery: String = "")

    @Volatile private var memory = Memory()
    @Volatile private var prepared: Prepared? = null
    private val preparing = Mutex()

    override fun forget() {
        memory = Memory()
    }

    override suspend fun answer(question: String): YavoraLocalAnswer {
        val memory = memory
        return withContext(work) { compose(YavoraText.question(question).take(MAX_LENGTH), memory) }
    }

    private suspend fun prepare(): Prepared = preparing.withLock {
        val answers = quickAnswers()
        val docs = siteDocs()
        val calendar = events()
        prepared?.takeIf { it.answers == answers && it.docs == docs && it.events == calendar }
            ?: Prepared(answers, docs, calendar).also { prepared = it }
    }

    private suspend fun compose(asked: String, memory: Memory): YavoraLocalAnswer {
        if (asked.isEmpty()) return YavoraLocalAnswer.Nothing("")

        // 0. Разговорни реплики
        if (YavoraQuestions.HELP.containsMatchIn(asked)) {
            memory.lastQuery = ""
            return YavoraLocalAnswer.Help
        }
        if (YavoraQuestions.THANKS.containsMatchIn(asked)) return YavoraLocalAnswer.Thanks
        if (YavoraQuestions.GOODBYE.containsMatchIn(asked)) return YavoraLocalAnswer.Goodbye
        var q = asked
        YavoraQuestions.GREETING.find(asked)?.let { m ->
            q = asked.substring(m.value.length).trim() // „здравей, имате ли…“ → самият въпрос
            if (q.isEmpty()) return YavoraLocalAnswer.Greeting
        }
        if (YavoraQuestions.HOW_ARE_YOU.containsMatchIn(q)) return YavoraLocalAnswer.HowAreYou

        val data = prepare()
        val today = clock.today()
        // И след точен отговор въпросът може да е бил друг — но само ако е цяло изречение.
        val offer = if (YavoraText.wordCount(asked) > 3) YavoraAiOffer.SMALL else YavoraAiOffer.NONE

        // 1. Готов отговор — най-сигурният път
        quick(q, data, today)?.let {
            memory.lastQuery = q
            return YavoraLocalAnswer.Quick(it, offer)
        }

        // 2. Доуточнение върху предишния въпрос
        val follow = YavoraQuestions.FOLLOW_UP.find(q)
        if (follow != null && memory.lastQuery.isNotEmpty()) {
            if (follow.groups[4] != null) return YavoraLocalAnswer.OpenSearch(memory.lastQuery) // „покажи всички“
            q = YavoraText.collapse(memory.lastQuery + " " + follow.groupValues[3]) // „а само наличните?“
        }
        q = YavoraQuestions.withoutPoliteness(q)

        val time = YavoraQuestions.time(q, today) { calendarYear(data.events.orEmpty(), it, today) }

        // 3. „Кога е Коледа?“ → датата от културния календар
        val subject = YavoraQuestions.whenSubject(q)
        if (subject != null && time == null) {
            whenIs(subject, data.search, today)?.let {
                memory.lastQuery = subject
                return YavoraLocalAnswer.When(it, offer)
            }
        }
        return search(q, time, data, today, offer, memory)
    }

    /**
     * „Къде пя групата през август“, „какво предстои през януари“ — общият готов отговор не казва нищо за
     * питаното време; само работното време остава.
     */
    private fun quick(q: String, data: Prepared, today: LocalDate): QuickAnswer? {
        val a = QuickAnswerMatcher.match(q, data.quick) ?: return null
        val aboutPeriod = "hours" !in a.id && YavoraQuestions.QUESTION.containsMatchIn(q) && YavoraRetriever.period(q, today) != null
        return a.takeUnless { aboutPeriod }
    }

    /** 4. Търсене в данните: проявите за периода, книгите по вид, откъсът по смисъла, обикновеното търсене. */
    private suspend fun search(
        q: String, time: YavoraWhen?, data: Prepared, today: LocalDate, offer: YavoraAiOffer, memory: Memory,
    ): YavoraLocalAnswer {
        if (time != null) {
            // „кой/къде … през октомври“ пита за случилото се, не за календара
            if (YavoraQuestions.WHO.containsMatchIn(q)) near(q, data, today)?.let {
                memory.lastQuery = q
                return it
            }
            val rest = YavoraQuestions.withoutTime(q, time)
            val found = inPeriod(time, rest, data.search)
            if (found.isNotEmpty()) {
                memory.lastQuery = q
                return YavoraLocalAnswer.Events(time.period, found.take(SHOWN_EVENTS), found.size, emptyList(), offer)
            }
            if (rest.isEmpty() && !time.oneDay) {
                memory.lastQuery = ""
                return noEvents(time, data, today, offer)
            }
        }

        val found = catalogOrNull()
        val books = if (found == null) null else YavoraQuestions.books(q)
        if (found != null && books != null) {
            val answer = guarded { booksBy(found, books, offer) } ?: YavoraLocalAnswer.Books(books.filter, emptyList(), 0, 0, 0, offer)
            memory.lastQuery = if (answer.titles > 0) q else ""
            return answer
        }

        val pages = data.search.find(q, LIMIT)
        val hits = found?.let { c -> guarded { booksMatching(c, q) } } ?: BookHits(emptyList(), 0)
        val empty = pages.isEmpty() && hits.total == 0
        memory.lastQuery = if (empty) "" else q
        if (empty && time != null) return noEvents(time, data, today, offer)
        if (YavoraQuestions.QUESTION.containsMatchIn(q)) near(q, data, today)?.let { return it }
        if (empty) return if (data.docs == null) YavoraLocalAnswer.NoData else YavoraLocalAnswer.Nothing(q)
        return results(q, pages, hits)
    }

    // ── Календарът ──

    /**
     * За коя година е „през януари“: тази на днешния календар, но ако месецът е минал, а календарът за
     * следващата година вече е публикуван — следващата.
     */
    private fun calendarYear(events: List<Event>, month: Int, today: LocalDate): Int {
        val months = events.mapNotNull { EventCalendar.yearMonth(it) }.toSet()
        val years = months.map { it.year }
        val year = if (years.isEmpty() || today.year in years) today.year else years.max()
        return if (YearMonth.of(year, month) < YearMonth.from(today) && YearMonth.of(year + 1, month) in months) year + 1 else year
    }

    private fun inPeriod(time: YavoraWhen, rest: String, search: YavoraSiteSearch): List<Event> {
        val words = if (rest.isEmpty()) emptyList() else YavoraQuestions.significant(YavoraQuestions.tokens(rest))
        return search.between(time.period.from, time.period.to, time.wholeMonth)
            .filter { i -> words.all { it in i.textKey } }.mapNotNull { it.event }
    }

    private fun noEvents(time: YavoraWhen, data: Prepared, today: LocalDate, offer: YavoraAiOffer): YavoraLocalAnswer {
        // „Няма обявени прояви“ се казва само от истински календар.
        if (data.events == null) return YavoraLocalAnswer.NoData
        val upcoming = data.search.between(today, today.plusDays(UPCOMING_DAYS), wholeMonth = false).take(SHOWN_UPCOMING).mapNotNull { it.event }
        return YavoraLocalAnswer.Events(time.period, emptyList(), 0, upcoming, offer)
    }

    private fun whenIs(subject: String, search: YavoraSiteSearch, today: LocalDate): Event? {
        if (YavoraQuestions.isAboutThePast(subject)) return null
        val item = search.find(subject, WHEN_LIMIT).firstOrNull { it.item.event != null }?.item ?: return null
        // Поне една дума от питаното трябва да я има в събитието — иначе приликата е далечна и празникът — друг.
        val hay = "${item.title} ${item.text}".lowercase()
        if (YavoraRetriever.words(subject).none { it.length > 3 && it.take(5) in hay }) return null
        // Същият празник в календара и на следващата година: следващият, а не миналият.
        val key = EventKeys.normalizeTitle(item.title)
        val same = search.events.mapNotNull { it.event }.filter { EventKeys.normalizeTitle(it.title) == key }.sortedWith(EventCalendar.ORDER)
        return same.firstOrNull { !EventCalendar.isOver(it, today) } ?: same.lastOrNull()
    }

    // ── По смисъла ──

    private fun near(q: String, data: Prepared, today: LocalDate): YavoraLocalAnswer.Near? {
        val hits = data.retriever.find(q, today)
        val top = hits.firstOrNull()?.score ?: return null
        if (top <= NEAR_MIN) return null
        val rows = hits.filter { it.score == null || it.score >= top * NEAR_SHARE }.distinctBy { it.title }.take(SHOWN_NEAR)
        return YavoraLocalAnswer.Near(rows.map { YavoraNear(YavoraSource(it.title, it.url, it.kind, it.date), YavoraRetriever.snippet(it.text, q, title = it.title)) })
    }

    // ── Книгите ──

    private class BookHits(val books: List<CatalogBook>, val total: Int)

    private suspend fun catalogOrNull(): CatalogSearcher? = guarded { catalog() }

    /** Каталогът може да се сменя или базата да не отговаря — ЯВОРА отговаря без книги. В дневника е само видът на грешката. */
    private suspend fun <T : Any> guarded(block: suspend () -> T?): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Diagnostics.note("yavora.catalog", e.javaClass.simpleName)
        null
    }

    private suspend fun booksBy(catalog: CatalogSearcher, query: YavoraBookQuery, offer: YavoraAiOffer): YavoraLocalAnswer.Books {
        val f = query.filter
        val departments: List<String?> = when (f.kind) {
            YavoraBookKind.CHILDREN -> departments(catalog, "деца", "детск")
            YavoraBookKind.LOCAL_HISTORY -> departments(catalog, "краевед")
            YavoraBookKind.REFERENCE -> departments(catalog, "справоч")
            YavoraBookKind.ALL, YavoraBookKind.NEWEST -> listOf(null)
        }
        val author = YavoraQuestions.normalize(f.author)
        val words = (YavoraQuestions.tokens(author) + if (query.rest.isEmpty()) emptyList() else YavoraQuestions.catalogWords(query.rest)).joinToString(" ")
        val base = CatalogQuery(
            text = words,
            field = if (author.isNotEmpty() && query.rest.isEmpty()) SearchField.AUTHOR else SearchField.ALL,
            onlyAvailable = f.onlyAvailable,
            sort = when {
                f.newest -> CatalogSort.NEWEST
                words.isEmpty() -> CatalogSort.YEAR_DESC
                else -> CatalogSort.RELEVANCE
            },
        )
        val queries = departments.map { base.copy(department = it) }

        if (words.isEmpty() && !f.newest) {
            // Цял вид книги може да е половината каталог — четат се само броят и първите заглавия.
            val pages = queries.map { catalog.searchTitlesFirst(it, SHOWN_BOOKS) }
            val onShelf = if (f.onlyAvailable) pages else queries.map { catalog.searchTitlesFirst(it.copy(onlyAvailable = true), SHOWN_BOOKS) }
            val shown = (onShelf + pages).flatMap { it.titles.take(SHOWN_BOOKS) }.map { it.book }.distinctBy { it.title to it.author }
            return YavoraLocalAnswer.Books(f, shown.take(SHOWN_BOOKS), pages.sumOf { it.total }, pages.sumOf { it.copies }, onShelf.sumOf { it.copies }, offer)
        }
        val found = queries.flatMap { if (words.isEmpty()) catalog.searchFirst(it, LIMIT).books.take(LIMIT) else catalog.search(it) }
            .filter { author.isEmpty() || YavoraQuestions.normalize(it.author).contains(author.substringBefore(' ').take(5)) }
        val books = when {
            !f.newest -> found.sortedByDescending { it.available }
            // „Нови книги“ без друго условие са последните няколко, а не целият каталог.
            words.isEmpty() -> found.sortedByDescending { it.registeredOn }.take(LIMIT)
            else -> found.sortedByDescending { it.registeredOn }
        }
        val titles = CatalogTitles.ofBooks(books)
        return YavoraLocalAnswer.Books(f, titles.take(SHOWN_BOOKS).map(CatalogTitle::book), titles.size, books.size, books.count { it.available }, offer)
    }

    private fun departments(catalog: CatalogSearcher, vararg parts: String): List<String> =
        catalog.facets.departments.filter { d -> YavoraQuestions.normalize(d).let { n -> parts.any { it in n } } }

    /** Книгите в обикновеното търсене; „книги“ — целият каталог, „vazov“ — и на кирилица. */
    private suspend fun booksMatching(catalog: CatalogSearcher, q: String): BookHits {
        val n = YavoraQuestions.normalize(q)
        if (YavoraQuestions.category(n) == YavoraQuestions.BOOK) return bookPage(catalog, "")
        val hits = bookPage(catalog, YavoraQuestions.catalogWords(n).joinToString(" "))
        if (hits.total > 0) return hits
        val cyrillic = YavoraQuestions.fromLatin(q)?.let(YavoraQuestions::normalize) ?: return hits
        return bookPage(catalog, YavoraQuestions.catalogWords(cyrillic).joinToString(" "))
    }

    private suspend fun bookPage(catalog: CatalogSearcher, text: String): BookHits =
        catalog.searchTitlesFirst(CatalogQuery(text = text), LIMIT).let { r -> BookHits(r.titles.take(LIMIT).map { it.book }, r.total) }

    // ── Обикновеното търсене ──

    /** Първите няколко най-близки — книги и страници заедно, както на сайта. */
    private fun results(q: String, pages: List<YavoraSiteSearch.Found>, hits: BookHits): YavoraLocalAnswer.Results {
        val key = YavoraQuestions.normalize(q)
        val top = (hits.books.map { it to bookScore(it, key) } + pages.map { it to it.score })
            .sortedByDescending { it.second }.take(SHOWN_RESULTS).map { it.first }
        return YavoraLocalAnswer.Results(
            query = q,
            books = top.filterIsInstance<CatalogBook>(),
            bookCount = hits.total,
            pages = top.filterIsInstance<YavoraSiteSearch.Found>().map { it.item }.map { i ->
                YavoraNear(i.source, YavoraRetriever.snippet(i.event?.description ?: i.text, q, RESULT_SNIPPET, i.title))
            },
            pageCount = pages.size,
        )
    }

    /** Точките на книга в мащаба на [YavoraSiteSearch] (`scoreEntry` на сайта) — за общото подреждане. */
    private fun bookScore(b: CatalogBook, q: String): Double {
        val title = YavoraQuestions.normalize(b.title)
        val author = YavoraQuestions.normalize(b.author)
        val base = when {
            title == q -> 1000
            author == q -> 950
            title.startsWith(q) -> 850
            q in title -> 800
            author.startsWith(q) -> 750
            q in author -> 700
            else -> 400
        }
        return base + (if (b.available) 4.0 else 0.0) + ((b.yearNumber ?: 0) - 1900).coerceIn(0, 200) / 100.0
    }

    private companion object {
        /** По-дългото не е въпрос (BgGPT приема до [YavoraRules.MAX_QUESTION] знака). */
        const val MAX_LENGTH = 500
        const val LIMIT = 30
        const val WHEN_LIMIT = 10
        const val SHOWN_EVENTS = 5
        const val SHOWN_UPCOMING = 3
        const val SHOWN_NEAR = 3
        const val SHOWN_BOOKS = 4
        const val SHOWN_RESULTS = 4
        const val RESULT_SNIPPET = 120
        const val UPCOMING_DAYS = 400L
        const val NEAR_MIN = 5.0
        const val NEAR_SHARE = 0.45
    }
}
