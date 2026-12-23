package org.chyavorec.data.site

import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import org.chyavorec.core.BulgarianDates
import org.chyavorec.core.Urls
import org.chyavorec.domain.model.DocumentKind
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventCalendar
import org.chyavorec.domain.model.EventKeys
import org.chyavorec.domain.model.EventSource
import org.chyavorec.domain.model.NewsArticle
import org.chyavorec.domain.model.SiteDocument
import org.chyavorec.domain.model.SiteSearchDoc
import org.jsoup.Jsoup
import org.jsoup.parser.Parser
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** Календарът на една година от сайта: годината му и проявите (всяка с точната си дата). */
data class SiteCalendar(val year: Int, val events: List<Event>)

private const val MIN_YEAR = 2000
private const val MAX_YEAR = 2200

/**
 * Разчита структурираните данни на chyavorec.org (статичен сайт във Vercel):
 * - `/data/news.json` — новините (заглавие, дата, категория, резюме, HTML тяло, корица, етикети);
 * - `/rss.xml` — публичните адреси на новините (`/news/<slug>`);
 * - `/javora/index.json` — търсещият индекс на сайта: страници, събития от календара,
 *   архивни експонати, исторически публикации и документи;
 * - `/data/files.json` — документите (устав, отчети, декларации).
 * Всички парсери са толерантни към липсващи/допълнителни полета.
 */
class SiteJsonParser(private val baseUrl: String) {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true; coerceInputValues = true }
    private val extractor = HtmlContentExtractor(baseUrl)

    @Serializable
    private data class NewsDto(
        val id: String = "",
        val title: String = "",
        val date: String = "",
        val category: String? = null,
        val excerpt: String = "",
        val content: String = "",
        val cover: String? = null,
        val tags: List<String> = emptyList(),
        val author: String? = null,
    )

    @Serializable
    private data class IndexDto(val generated: String = "", val docs: List<DocDto> = emptyList())

    @Serializable
    private data class DocDto(
        val id: String = "",
        val type: String = "",
        val title: String = "",
        val url: String = "",
        val excerpt: String = "",
        val text: String = "",
        val date: String? = null,
        val category: String? = null,
        val fileUrl: String? = null,
        val day: String? = null,
        val month: String? = null,
        val monthNum: String? = null,
        val badge: String? = null,
        val cover: String? = null,
        val size: String? = null,
        /** Мястото на събитието (адресът на читалището, както LOCATION в events.ics). */
        val place: String? = null,
        /** Началният час на събитието („18:30“), ако е зададен в календара на сайта. */
        val time: String? = null,
        /** Годината на календара, от който е проявата (2026 — „event-07“ е от календара за 2026). */
        val year: JsonElement? = null,
    )

    @Serializable
    private data class FileDto(
        val id: String = "",
        val title: String = "",
        val date: String? = null,
        val category: String? = null,
        val size: String? = null,
        val url: String = "",
        val description: String = "",
    )

    private fun abs(url: String?): String? = Urls.absolutize(url, baseUrl)

    /** Заглавие → публичен адрес на новината (от rss.xml). */
    fun parseRssLinks(xml: String): Map<String, String> =
        Jsoup.parse(xml, baseUrl, Parser.xmlParser()).select("item").mapNotNull { item ->
            val title = item.selectFirst("title")?.text()?.trim().orEmpty()
            val link = item.selectFirst("link")?.text()?.trim().orEmpty()
            if (title.isEmpty() || link.isEmpty()) null else normalizeTitle(title) to (abs(link) ?: link)
        }.toMap()

    /** Публичният адрес на новината [title] според разчетения rss.xml ([parseRssLinks]). */
    fun rssLinkFor(links: Map<String, String>, title: String): String? = links[normalizeTitle(title)]

    private val whitespace = Regex("\\s+")

    private fun normalizeTitle(t: String) = t.replace(whitespace, " ").trim()

    fun parseNews(text: String, links: Map<String, String>): List<NewsArticle> =
        json.decodeFromString(ListSerializer(NewsDto.serializer()), text)
            .filter { it.title.isNotBlank() }
            .map { n ->
                val body = Jsoup.parseBodyFragment(n.content, baseUrl).body()
                NewsArticle(
                    id = n.id.ifBlank { n.title },
                    title = n.title.trim(),
                    url = links[normalizeTitle(n.title)] ?: (baseUrl.trimEnd('/') + "/news"),
                    publishedAtMillis = parseDate(n.date),
                    summary = n.excerpt.trim().ifBlank { body.text().take(300) },
                    imageUrl = abs(n.cover),
                    category = n.category?.trim()?.ifBlank { null },
                    author = n.author?.ifBlank { null },
                    contentBlocks = extractor.extract(body),
                )
            }
            // Един ключ = един запис (ключовете в списъците са уникални, иначе Compose хвърля) — първият остава.
            .distinctBy { it.id }
            .sortedByDescending { it.publishedAtMillis ?: 0 }

    private fun parseDate(iso: String): Long? = runCatching {
        LocalDate.parse(iso.take(10)).atStartOfDay(ZoneId.of("Europe/Sofia")).toInstant().toEpochMilli()
    }.getOrNull()

    fun parseIndex(text: String): List<SiteSearchDoc> =
        json.decodeFromString(IndexDto.serializer(), text).docs.filter { it.title.isNotBlank() }.map { d ->
            SiteSearchDoc(
                id = d.id.ifBlank { d.url.ifBlank { d.title.trim() } }, type = d.type, title = d.title.trim(),
                url = abs(d.url) ?: d.url, excerpt = d.excerpt, text = d.text,
                date = d.date ?: d.monthNum?.let { m -> d.day?.let { "--$m-$it" } },
                category = d.category ?: d.badge, fileUrl = abs(d.fileUrl),
                year = d.year.text()?.toIntOrNull()?.takeIf { it in MIN_YEAR..MAX_YEAR },
            )
        }.distinctBy { it.id }

    @Serializable
    private data class YearCalendarDto(val year: JsonElement? = null, val months: Map<String, List<YearEventDto>> = emptyMap())

    /** Проява от `/data/events-<година>.json`: ден („02“, празен или null — без ден), „to“ — краят на периода. */
    @Serializable
    private data class YearEventDto(
        val day: JsonElement? = null,
        val to: JsonElement? = null,
        val title: String = "",
        val desc: String = "",
        val badge: String? = null,
        val time: String? = null,
        val place: String? = null,
    )

    private fun JsonElement?.text(): String? = (this as? JsonPrimitive)?.takeIf { it !is JsonNull }?.content?.trim()

    /**
     * Събитията от календара в търсещия индекс (`type = "event"`): всяко с годината си
     * (поле `year`; без него — годината на `generated`, иначе [fallbackYear]), точния ден или
     * период („18 –23“) или само месеца (празен ден — „◆“ на сайта). Нищо не се „превърта“:
     * миналите отпадат чак при показването ([EventCalendar.isOver]).
     */
    fun parseIndexCalendar(text: String, fallbackYear: Int): SiteCalendar {
        val index = json.decodeFromString(IndexDto.serializer(), text)
        val generatedYear = index.generated.take(4).toIntOrNull()?.takeIf { it in MIN_YEAR..MAX_YEAR }
        val events = index.docs.filter { it.type == "event" }.mapNotNull { d ->
            val year = d.year.text()?.toIntOrNull()?.takeIf { it in MIN_YEAR..MAX_YEAR } ?: generatedYear ?: fallbackYear
            val month = d.monthNum?.trim()?.toIntOrNull() ?: d.month?.let { BulgarianDates.monthIndex(it) } ?: return@mapNotNull null
            calendarEvent(year, month, d.day, null, d.title, d.excerpt, d.badge, d.time, d.place, d.cover, d.url)
        }.distinctBy { it.id }.sortedWith(EventCalendar.ORDER)
        val year = events.mapNotNull { EventCalendar.yearMonth(it)?.year }.maxOrNull() ?: generatedYear ?: fallbackYear
        return SiteCalendar(year, events)
    }

    /**
     * Календарът на една година от `/data/events-<година>.json` (`{year, months: {"1": [{day, to?,
     * title, desc, badge, time?}]}}` — както го чете сайтът). [place] — мястото по подразбиране
     * (файлът го няма; в индекса е адресът на читалището). `null` — файлът е без година.
     */
    fun parseYearCalendar(text: String, place: String?): SiteCalendar? {
        val dto = json.decodeFromString(YearCalendarDto.serializer(), text)
        val year = dto.year.text()?.toIntOrNull()?.takeIf { it in MIN_YEAR..MAX_YEAR } ?: return null
        val events = dto.months.entries.flatMap { (m, items) ->
            val month = m.trim().toIntOrNull() ?: return@flatMap emptyList()
            items.mapNotNull { e ->
                calendarEvent(year, month, e.day.text(), e.to.text(), e.title, e.desc, e.badge, e.time, e.place ?: place, null, "/events")
            }
        }.distinctBy { it.id }.sortedWith(EventCalendar.ORDER)
        return SiteCalendar(year, events)
    }

    private fun calendarEvent(
        year: Int, month: Int, day: String?, to: String?, title: String, desc: String, badge: String?,
        time: String?, place: String?, cover: String?, url: String?,
    ): Event? {
        val name = title.trim()
        if (name.isEmpty()) return null
        val ym = runCatching { YearMonth.of(year, month) }.getOrNull() ?: return null
        val days = parseDays(day, to)
        // Без ден, неразчетен или невъзможен ден („31“ през февруари) — под месеца, без ден.
        val start = days?.let { runCatching { ym.atDay(it.first) }.getOrNull() }
        val end = if (start != null) days?.second?.let { d ->
            // „30–2“: краят е в следващия месец.
            runCatching { if (d >= start.dayOfMonth) ym.atDay(d) else ym.plusMonths(1).atDay(d) }.getOrNull()
        }?.takeIf { it.isAfter(start) } else null
        return Event(
            id = EventKeys.stable(start, end, ym, name),
            title = name,
            date = start?.toString(),
            // Винаги HH:mm („18.30“ → „18:30“); празно или невалидно — без час. Без ден — и без час.
            time = if (start != null) BulgarianDates.parseClock(time?.trim())?.toString() else null,
            place = place?.trim()?.ifBlank { null },
            description = desc.trim(),
            imageUrl = abs(cover),
            sourceUrl = abs(url?.ifBlank { null }) ?: (baseUrl.trimEnd('/') + "/events"),
            category = badge?.trim()?.ifBlank { null },
            dateIsExplicit = start != null,
            source = EventSource.CALENDAR,
            endDate = end?.toString(),
            month = ym.toString(),
        )
    }

    /** Тиретата (-, ‐, ‑, ‒, –, —, ―, −) и интервалите (обикновен, неделим, тесни) в „18 –23“. */
    private val dayRange = Regex("^(\\d{1,2})[\\s\u00A0\u2007\u2009\u202F]*[-\u2010\u2011\u2012\u2013\u2014\u2015\u2212][\\s\u00A0\u2007\u2009\u202F]*(\\d{1,2})$")
    private val singleDay = Regex("^\\d{1,2}$")

    /**
     * Денят на проява: „06“ → (6, null); „18 –23“, „18–23“, „18 - 23“ → (18, 23); с отделно
     * поле [to] („21“ + „23“) → (21, 23). Празен или неразчетен ден — `null` (проява без ден).
     */
    internal fun parseDays(day: String?, to: String?): Pair<Int, Int?>? {
        val d = day?.trim()?.trim('\u00A0')?.trim().orEmpty()
        if (d.isEmpty()) return null
        if (singleDay.matches(d)) return d.toInt() to to?.trim()?.toIntOrNull()
        val m = dayRange.matchEntire(d) ?: return null
        return m.groupValues[1].toInt() to m.groupValues[2].toInt()
    }

    fun parseFiles(text: String): List<SiteDocument> =
        json.decodeFromString(ListSerializer(FileDto.serializer()), text).filter { it.url.isNotBlank() }.map { f ->
            SiteDocument(
                id = f.id.trim().ifBlank { f.url.trim() }, title = f.title.trim(), url = abs(f.url) ?: f.url, date = f.date,
                category = f.category, size = f.size, description = f.description.trim(), kind = DocumentKind.DOCUMENT,
            )
        }.distinctBy { it.id }

    /** Историческите публикации (PDF статии от юбилейния вестник) от индекса. */
    fun publications(docs: List<SiteSearchDoc>): List<SiteDocument> =
        docs.filter { it.type == "publication" && it.fileUrl != null }.map { d ->
            SiteDocument(
                id = d.id, title = d.title, url = d.fileUrl!!, category = d.category,
                description = d.excerpt, kind = DocumentKind.PUBLICATION,
            )
        }.distinctBy { it.id }
}
