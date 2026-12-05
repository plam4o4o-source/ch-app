package org.chyavorec.data.site

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.chyavorec.core.TrustedLinks
import java.util.Locale

/**
 * Бърз отговор от `/javora/quick-answers.json` на сайта („ЯВОРА“, раздел 19): готов текст,
 * взет дословно от официална страница. Без източник ([sourceLabel] + [sourceUrl]) запис
 * не се приема — приложението никога не показва отговор, който не може да посочи откъде е.
 */
@Serializable
data class QuickAnswer(
    val id: String,
    /** Фразите, по които се разпознава въпросът (както ги е написал сайтът). */
    val match: List<String>,
    val title: String,
    val answer: String,
    val sourceLabel: String,
    /** Пълният адрес на страницата-източник в сайта (относителният път е допълнен с базовия адрес). */
    val sourceUrl: String,
)

/**
 * Разчита `/javora/quick-answers.json` — масив от записи; първият (`id: "_doc"`) е бележка
 * за редакторите и се пропуска. Невалидните записи се пропускат, не провалят файла.
 */
object QuickAnswersParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /** [siteBaseUrl] — за относителните източници (`/library`); `null` — файлът не е масив. */
    fun parse(text: String, siteBaseUrl: String): List<QuickAnswer>? {
        val root = runCatching { json.parseToJsonElement(text) }.getOrNull() as? JsonArray ?: return null
        return root.mapNotNull { (it as? JsonObject)?.let { o -> item(o, siteBaseUrl) } }.distinctBy { it.id }
    }

    private fun item(o: JsonObject, siteBaseUrl: String): QuickAnswer? {
        fun str(key: String, max: Int) =
            (o[key] as? JsonPrimitive)?.takeIf { it.isString }?.content?.trim()?.takeIf { it.isNotEmpty() }?.take(max)
        val id = str("id", 60) ?: return null
        if (id.startsWith("_")) return null
        val match = (o["match"] as? JsonArray).orEmpty()
            .mapNotNull { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content?.trim()?.takeIf { s -> s.isNotEmpty() }?.take(120) }
        if (match.isEmpty()) return null
        return QuickAnswer(
            id = id,
            match = match,
            title = str("title", 120) ?: return null,
            answer = str("answer", 800) ?: return null,
            sourceLabel = str("sourceLabel", 80) ?: return null,
            sourceUrl = source(str("sourceUrl", 300) ?: return null, siteBaseUrl) ?: return null,
        )
    }

    /** Път в сайта (`/kontakti`) или пълен адрес от сайта; всичко друго — без източник. */
    internal fun source(url: String, siteBaseUrl: String): String? {
        val full = if (url.startsWith("/") && !url.startsWith("//")) siteBaseUrl.trimEnd('/') + url else url
        return full.takeIf { TrustedLinks.isSiteUrl(it, siteBaseUrl) }
    }
}

/**
 * Разпознаване на бърз отговор — точно като `Javora.quickAnswer` на сайта
 * (`javora/javora-search.js`): заявката и фразите се нормализират еднакво, фразата трябва
 * да се съдържа в заявката, а печели НАЙ-ДЪЛГАТА съвпаднала фраза („работно време на
 * библиотеката“ съвпада и с общото „работно време“, но получава часовете на библиотеката).
 *
 * Без приблизително сравнение и без смъкване към основата на думата — сайтът ги ползва за
 * търсенето в индекса, не за готовите отговори: „почти съвпадение“ би показало официален
 * отговор на въпрос, който не е зададен. Окончанията все пак минават, защото фразата е
 * подниз („кой е председателят“ съдържа „кой е председател“).
 */
object QuickAnswerMatcher {
    /** Латински букви, които изглеждат като кирилски (преди смъкването към малки букви). */
    private val homoglyphsUpper = mapOf(
        'A' to 'А', 'B' to 'В', 'C' to 'С', 'E' to 'Е', 'H' to 'Н', 'I' to 'І', 'K' to 'К',
        'M' to 'М', 'O' to 'О', 'P' to 'Р', 'T' to 'Т', 'X' to 'Х', 'Y' to 'У',
    )
    private val homoglyphsLower = mapOf('a' to 'а', 'c' to 'с', 'e' to 'е', 'o' to 'о', 'p' to 'р', 'x' to 'х', 'y' to 'у')

    // Същите знаци като PUNCT на сайта; тирето вътре в дума се пази.
    private val punctuation = Regex("[.,;:!?'\"„“”«»()\\[\\]{}…•·|/\\\\_+*=<>@#$%^&~`]")
    private val dashes = Regex("[-–—]+")
    // Интервалите като \\s в JavaScript. Без флага (?U): Android го отхвърля.
    private val spaces = Regex("[\\s\\u00a0\\u1680\\u2000-\\u200a\\u2028\\u2029\\u202f\\u205f\\u3000\\ufeff]+")

    /** `normalize` от сайта: двойниците → кирилица, малки букви, без ударение и пунктуация. */
    fun normalize(s: String?): String {
        if (s == null) return ""
        val fixed = buildString(s.length) { for (ch in s) append(homoglyphsUpper[ch] ?: homoglyphsLower[ch] ?: ch) }
        return fixed.lowercase(Locale.ROOT)
            .replace("́", "")
            .replace(punctuation, " ")
            .replace(dashes, "-")
            .replace(spaces, " ")
            .trim()
    }

    /** Предварително нормализирани фрази — за да не се нормализират при всеки клавиш. */
    class Prepared internal constructor(val answers: List<QuickAnswer>, internal val keys: List<Pair<String, QuickAnswer>>)

    fun prepare(answers: List<QuickAnswer>): Prepared =
        Prepared(answers, answers.flatMap { a -> a.match.map { normalize(it) to a } }.filter { it.first.isNotEmpty() })

    fun match(query: String?, answers: List<QuickAnswer>): QuickAnswer? = match(query, prepare(answers))

    fun match(query: String?, prepared: Prepared): QuickAnswer? {
        val n = normalize(query)
        if (n.isEmpty()) return null
        val q = " $n "
        var best: QuickAnswer? = null
        var bestLen = 0
        // При равна дължина печели първият във файла (както на сайта).
        for ((key, answer) in prepared.keys) {
            if (key.length > bestLen && q.contains(key)) {
                best = answer
                bestLen = key.length
            }
        }
        return best
    }
}
