package org.chyavorec.data.yavora

import org.chyavorec.core.BulgarianDates
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventCalendar
import org.chyavorec.domain.model.SiteSearchDoc
import java.time.LocalDate
import kotlin.math.ln

/**
 * Обикновеното търсене на ЯВОРА в съдържанието на сайта — `searchContent` от `javora/javora-search.js`:
 * точно заглавие, начало, част от заглавието, текстът, ключови думи (редките тежат повече) и накрая
 * приблизително. [org.chyavorec.data.SearchAggregator] иска всички думи и не подрежда по близост —
 * за списък с филтри е добре, но разговорът показва само първите няколко.
 *
 * Проявите са от календара ([Event], с точните дати), а не от индекса на сайта. Подготвя се веднъж.
 */
internal class YavoraSiteSearch(siteDocs: List<SiteSearchDoc>, events: List<Event>) {

    class Item(val type: String, val title: String, val text: String, val event: Event?, val source: YavoraSource) {
        val titleKey = YavoraQuestions.normalize(title)
        val textKey = YavoraQuestions.normalize(text)
        val allKey = "$titleKey $textKey"
        val titleWords: Set<String> = YavoraQuestions.tokens(titleKey).toSet()
        val words: Set<String> = YavoraQuestions.tokens(allKey).toSet()
    }

    class Found(val item: Item, val score: Double)

    val events: List<Item> = events.map(::eventItem)
    private val items: List<Item> = this.events + siteDocs.filter { it.type != EVENT }.map(::docItem)
    private val documentCount: Map<String, Int> = HashMap<String, Int>().also { m ->
        for (i in items) for (w in i.words) m[w] = (m[w] ?: 0) + 1
    }

    private fun docItem(d: SiteSearchDoc) = Item(
        d.type, d.title, d.text, null,
        YavoraSource(d.title, d.fileUrl ?: d.url, YavoraRetriever.kindOf(d.type), YavoraRetriever.human(d.date.orEmpty())),
    )

    private fun eventItem(e: Event) = Item(
        EVENT, e.title,
        listOfNotNull(e.title, e.description, e.category, EventCalendar.yearMonth(e)?.let { BulgarianDates.monthName(it.monthValue) }).joinToString(" "),
        e, YavoraSource(e.title, e.sourceUrl, YavoraRetriever.kindOf(EVENT), dateOf(e)),
    )

    /** „18–23 декември 2026 г.“; без обявен ден — само месецът. */
    private fun dateOf(e: Event): String {
        val start = EventCalendar.start(e)
            ?: return EventCalendar.yearMonth(e)?.let { "${BulgarianDates.monthName(it.monthValue)} ${it.year} г." }.orEmpty()
        val end = EventCalendar.end(e) ?: start
        return when {
            end == start -> YavoraRetriever.human(start.toString())
            end.month == start.month -> "${start.dayOfMonth}–${YavoraRetriever.human(end.toString())}"
            else -> "${start.dayOfMonth} ${BulgarianDates.monthName(start.monthValue)} – ${YavoraRetriever.human(end.toString())}"
        }
    }

    /** Най-близките [limit]; при въпрос за цял раздел („новини“) — и останалото от него. */
    fun find(question: String, limit: Int): List<Found> {
        val q = YavoraQuestions.normalize(question)
        if (q.isEmpty()) return emptyList()
        val words = YavoraQuestions.significant(YavoraQuestions.tokens(q))
        val hits = items.mapNotNull { i -> score(i, q, words).takeIf { it > 0 }?.let { Found(i, it) } }
            .sortedByDescending { it.score }.take(limit)
        val category = YavoraQuestions.category(q)?.takeIf { it != YavoraQuestions.BOOK } ?: return byType(hits)
        val have = hits.mapTo(HashSet()) { it.item }
        return byType(hits + items.filter { it.type == category && it !in have }.map { Found(it, FROM_CATEGORY) })
    }

    /** При равен резултат видовете са в реда на сайта: история, публикации, новини, събития… */
    private fun byType(hits: List<Found>): List<Found> =
        hits.sortedWith(compareByDescending<Found> { it.score }.thenBy { TYPES.indexOf(it.item.type).let { i -> if (i < 0) TYPES.size else i } })

    private fun score(i: Item, q: String, words: List<String>): Double {
        when {
            i.titleKey == q -> return 1000.0
            i.titleKey.startsWith(q) -> return 850.0
            q in i.titleKey -> return 800.0
            i.titleKey.length >= 3 && i.titleKey in q -> return 900.0
            q in i.textKey -> return 650.0
        }
        if (words.isEmpty()) return 0.0
        // Не се броят думите, а теглото им: „устав“ сам стига, „читалището“ — не.
        val coverage = coverage(words) { it in i.allKey }
        if (coverage >= COVERAGE_MIN) {
            return (if (coverage >= 0.999) 400.0 else 220 + 180 * coverage) + 45 * words.count { it in i.titleKey }
        }
        val near = words.filter { w -> w in i.allKey || i.words.any { YavoraQuestions.fuzzyEqual(it, w) } }
        val share = near.size.toDouble() / words.size
        if (share < COVERAGE_MIN) return 0.0
        return 150 * share + 40 * near.count { w -> w in i.titleKey || i.titleWords.any { YavoraQuestions.fuzzyEqual(it, w) } }
    }

    private inline fun coverage(words: List<String>, has: (String) -> Boolean): Double {
        var total = 0.0
        var got = 0.0
        for (w in words) {
            val weight = ln(items.size.toDouble() / (1 + (documentCount[w] ?: 0))) + 0.2
            total += weight
            if (has(w)) got += weight
        }
        return if (total > 0) got / total else 0.0
    }

    /** Проявите в [from]..[to] по дата; без обявен ден — накрая и само за цял месец. */
    fun between(from: LocalDate, to: LocalDate, wholeMonth: Boolean): List<Item> {
        val dated = events.filter { EventCalendar.overlaps(it.event!!, from, to) }.sortedBy { EventCalendar.start(it.event!!) }
        if (!wholeMonth) return dated
        return dated + events.filter { i ->
            EventCalendar.isUndated(i.event!!) && EventCalendar.yearMonth(i.event).let { it?.year == from.year && it.monthValue == from.monthValue }
        }
    }

    companion object {
        const val EVENT = "event"
        private const val COVERAGE_MIN = 0.55
        private const val FROM_CATEGORY = 10.0
        private val TYPES = listOf("history", "publication", "news", EVENT, "archive", "document", "page")
    }
}
