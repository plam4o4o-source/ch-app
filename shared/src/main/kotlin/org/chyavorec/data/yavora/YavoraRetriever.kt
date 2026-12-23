package org.chyavorec.data.yavora

import org.chyavorec.core.BulgarianDates
import org.chyavorec.data.site.QuickAnswer
import org.chyavorec.domain.model.SiteSearchDoc
import java.time.LocalDate
import java.util.Locale
import kotlin.math.ln

/**
 * Търсене по смисъла на въпроса — `javora/javora-retrieve.js` на сайта, пренесен едно към едно
 * (`build`, `find`, `snippet`, `period`, `stem`, `terms`, `human`, `sentences`): BM25 върху парчета от
 * ~900 знака, проста основа на думите („групата“ = „група“), дати с думи и предимство за посочения
 * период. Равенството с оригинала е в YavoraRetrieverTest — при промяна на сайта се променя и тук.
 *
 * Подготвя се веднъж ([build]) за дадените данни, не при всеки въпрос. Неизменяем — може от всяка нишка.
 */
class YavoraRetriever private constructor(private val docs: List<Doc>, private val chunks: List<Chunk>) {

    /** Намерен откъс; [score] е `null` при добавените предстоящи събития (те не се оценяват). */
    data class Hit(val score: Double?, val title: String, val url: String, val kind: String, val date: String, val text: String)

    internal class Doc(val title: String, val url: String, val type: String, val iso: String, val text: String, val extra: String = "")

    /** [tf] пази реда на добавяне — първата дума със същото начало печели, както в JavaScript. */
    internal class Chunk(val doc: Int, val text: String, val tf: LinkedHashMap<String, Double>, val length: Double)

    private val df: Map<String, Int> = HashMap<String, Int>().also { m ->
        for (c in chunks) for (k in c.tf.keys) m[k] = (m[k] ?: 0) + 1
    }
    private val average: Double = chunks.sumOf { it.length } / chunks.size.coerceAtLeast(1)

    private class Scored(val score: Double, val chunk: Chunk, val doc: Doc)

    /** Най-близките откъси към [question]; [perDoc] — най-много толкова от един документ. */
    fun find(question: String, today: LocalDate, perDoc: Int = PER_DOC): List<Hit> {
        val want = wanted(question)
        val period = period(question, today)
        val scored = chunks.mapNotNull { c ->
            val d = docs[c.doc]
            score(c, d, want, period).takeIf { it != 0.0 }?.let { Scored(it, c, d) }
        }.sortedByDescending { it.score }

        val used = HashMap<Int, Int>()
        val out = ArrayList<Hit>()
        var chars = 0
        for (x in scored) {
            if (out.size >= TOP || x.score < scored[0].score * 0.22) break
            val k = used[x.chunk.doc] ?: 0
            if (k >= perDoc || chars + x.chunk.text.length > MAX_CHARS) continue
            used[x.chunk.doc] = k + 1
            chars += x.chunk.text.length
            out += Hit(x.score, x.doc.title, x.doc.url, KIND[x.doc.type].orEmpty(), human(x.doc.iso), x.chunk.text)
        }
        if (UPCOMING.containsMatchIn(question)) {
            val from = today.toString()
            docs.filter { it.type == "event" && it.iso >= from }.sortedBy { it.iso }.take(UPCOMING_COUNT)
                .filter { d -> out.none { it.title == d.title } }
                .forEach { d -> out += Hit(null, d.title, d.url, "предстоящо събитие", human(d.iso), d.text) }
        }
        return out
    }

    /** Думите от въпроса с тежест 1 и сродните им с 0.45. */
    private fun wanted(question: String): Map<String, Double> {
        val want = LinkedHashMap<String, Double>()
        terms(question).forEach { want[it] = 1.0 }
        for (t in want.keys.toList()) for ((k, similar) in SYNONYMS) {
            if (t.startsWith(k) || (k.startsWith(t) && t.length > 3)) for (s in similar) if (s !in want) want[s] = 0.45
        }
        return want
    }

    private fun score(c: Chunk, d: Doc, want: Map<String, Double>, period: Pair<String, String>?): Double {
        var s = 0.0
        for ((t, w) in want) {
            var f = c.tf[t] ?: 0.0
            var key = t
            if (f == 0.0 && t.length > 4) for ((k, v) in c.tf) {
                if (k.startsWith(t) || (k.length > 4 && t.startsWith(k))) {
                    f = v * 0.7
                    key = k
                    break
                }
            }
            if (f == 0.0) continue
            val n = df[key] ?: 1
            val idf = ln(1 + (chunks.size - n + 0.5) / (n + 0.5))
            s += w * idf * (f * 2.2) / (f + 1.2 * (0.25 + 0.75 * c.length / average))
        }
        if (s == 0.0) return s
        if (d.type == "archive") s *= 0.7 // кратки надписи под снимки
        if (d.type == QUICK) s *= 1.15
        if (period != null) {
            s *= if (d.iso.isNotEmpty()) (if (d.iso >= period.first && d.iso <= period.second) 2.2 else 0.45) else 0.8
        } else if (d.iso.isNotEmpty() && d.type == "news") {
            s *= 1.05
        }
        return s
    }

    companion object {
        private const val CHUNK = 900
        private const val TOP = 8
        private const val PER_DOC = 2
        private const val MAX_CHARS = 9000
        private const val UPCOMING_COUNT = 5
        private const val SNIPPET = 190
        private const val QUICK = "quick"

        private val KIND = mapOf(
            "news" to "новина", "page" to "страница", "event" to "събитие", "publication" to "публикация", "archive" to "архив",
            "document" to "документ", "history" to "история", QUICK to "справка", "wiki" to "Уикипедия",
        )

        /** Видът на документ от индекса с думи („новина“, „страница“…). */
        internal fun kindOf(type: String): String = KIND[type].orEmpty()

        private val STOP: Set<String> = (
            "а ако ала бе без беше би бил била били бих във в ви вие все всички всичко г где да дали до докато е едва един една едно " +
                "за защо и из или им има имаше искам как каква какво какъв какви като кога кое кои кой коя колко която което които който къде ли ме между ми мога може можеш можете " +
                "му на най нас не него нея ни ние но няма о от още по под поради после преди през при са се си ските след сме съм със с сте сте съм също така такова там те тези ти то това този той " +
                "тя тук у че ще я моля кажи кажете разкажи накратко искате бъде били"
            ).split(' ').toSet()

        private val SUFFIX = listOf(
            "ището", "ищата", "овете", "евете", "ините", "ията", "ието", "ките", "ците", "ския", "ските", "ската", "ското",
            "ата", "ята", "ите", "ето", "ото", "ове", "еве", "ния", "ът", "ят", "ия", "ий", "ка", "ки", "та", "то", "те", "ва", "ха", "ше", "ли", "ла", "ло",
            "а", "я", "о", "е", "и", "у", "ю", "ъ", "й",
        )

        /** Думи, които хората казват различно от новините (вече сведени до основа); тежат наполовина. */
        private val SYNONYMS: List<Pair<String, List<String>>> = listOf(
            "гостув" to "участ фестивал събор изяв", "ходи" to "участ фестивал", "пел" to "песн участ фестивал", "пея" to "песн груп певческ",
            "танцув" to "танц хор участ", "играл" to "танц участ", "самодейц" to "груп участ клуб", "награ" to "отличи медал диплом мяст",
            "казва" to "имет наименован нарич преименуван", "построе" to "строеж сград построяв откри", "обучава" to "обучени ръководител",
            "води" to "ръководител", "ръковод" to "ръководител председател секретар",
            "спечел" to "наград отличи медал", "концерт" to "изяв програм фестивал", "запиш" to "членств записван участи контакт", "свърж" to "контакт телефон имейл",
            "телефон" to "контакт", "работ" to "врем час", "отвор" to "работ врем", "книг" to "библиотек читател", "детет" to "дец детск", "дете" to "дец детск",
            "шеф" to "председател", "празник" to "събити тържеств",
        ).map { (k, v) -> k to v.split(' ').map(::stem) }

        private val UPCOMING = Regex("предсто|събити|програм|скоро|днес|утре|седмиц|очаква|следващ", RegexOption.IGNORE_CASE)
        private val DECLARATIONS = Regex("^Декларации", RegexOption.IGNORE_CASE)
        private val ISO = Regex("^\\d{4}-\\d{2}-\\d{2}$")
        private val MONTH_DAY = Regex("^--(\\d{1,2})-(\\d{1,2})")
        private val SENTENCE = Regex("[^.!?]+[.!?]*\\s*")

        /** Подготвя данните: документите от индекса и бързите отговори, нарязани на парчета с преброени думи. */
        fun build(siteDocs: List<SiteSearchDoc>, quickAnswers: List<QuickAnswer>): YavoraRetriever {
            // Стар кеш без годината на календара: тя е тази на последната новина.
            val fallbackYear = siteDocs.mapNotNull { d -> d.date?.takeIf(ISO::matches)?.take(4) }.maxOrNull()
            val docs = siteDocs
                // Декларациите са публични, но съдържат данни за хора — не се предлагат като отговор.
                .filter { !DECLARATIONS.containsMatchIn(it.title) }
                .map { Doc(it.title, it.fileUrl ?: it.url, it.type, isoOf(it, fallbackYear), it.text) } +
                quickAnswers.map { Doc(it.title, it.sourceUrl, QUICK, "", it.answer, it.match.joinToString(" ")) }
            return YavoraRetriever(docs, docs.flatMapIndexed { i, d -> split(d.text).map { chunk(i, d, it) } })
        }

        private fun chunk(index: Int, d: Doc, text: String): Chunk {
            val tf = LinkedHashMap<String, Double>()
            var length = 0.0
            fun add(s: String, weight: Double) = terms(s).forEach {
                tf[it] = (tf[it] ?: 0.0) + weight
                length += weight
            }
            add(text, 1.0)
            add(d.title, 2.5)
            add(human(d.iso), 1.5)
            add(d.extra, 1.5)
            return Chunk(index, text, tf, length)
        }

        /** Точната дата (yyyy-MM-dd) или празно; проява от календара е „--12-06“ / „--12-18 –23“ с отделна година. */
        private fun isoOf(d: SiteSearchDoc, fallbackYear: String?): String {
            val date = d.date.orEmpty()
            if (ISO.matches(date)) return date
            if (d.type != "event") return ""
            val year = d.year?.toString() ?: fallbackYear ?: return ""
            val (month, day) = MONTH_DAY.find(date)?.destructured ?: return ""
            return "$year-${month.padStart(2, '0')}-${day.padStart(2, '0')}"
        }

        private fun split(text: String): List<String> {
            val t = YavoraText.collapse(text)
            if (t.length <= CHUNK * 1.3) return if (t.isEmpty()) emptyList() else listOf(t)
            val out = ArrayList<String>()
            var cur = ""
            for (s in SENTENCE.findAll(t).map { it.value }.ifEmpty { sequenceOf(t) }) {
                if (cur.isNotEmpty() && cur.length + s.length > CHUNK) {
                    out += cur.trim()
                    // Малко припокриване — от първата цяла дума.
                    cur = cur.takeLast(120).let { it.substringAfter(' ', it) }
                }
                cur += s
                while (cur.length > CHUNK * 1.6) {
                    out += cur.take(CHUNK).trim()
                    cur = cur.drop(CHUNK - 100)
                }
            }
            if (cur.isNotBlank()) out += cur.trim()
            return out
        }

        /** Думите: само a-z, а-я и цифри, с малки букви и без ударение. */
        internal fun words(text: String): List<String> {
            val s = text.lowercase(Locale.ROOT)
            val out = ArrayList<String>()
            val word = StringBuilder()
            for (c in s) when (c) {
                in 'а'..'я', in 'a'..'z', in '0'..'9' -> word.append(c)
                '\u0301' -> Unit
                else -> if (word.isNotEmpty()) {
                    out += word.toString()
                    word.clear()
                }
            }
            if (word.isNotEmpty()) out += word.toString()
            return out
        }

        /** Основите на думите, които носят смисъл. */
        fun terms(text: String): List<String> =
            words(text).filter { it !in STOP && (it.length > 1 || it[0] in '0'..'9') }.map(::stem)

        fun stem(word: String): String {
            if (word.all { it in '0'..'9' }) return word
            val suffix = SUFFIX.firstOrNull { word.length - it.length >= 4 && word.endsWith(it) } ?: return word
            return word.dropLast(suffix.length)
        }

        /** „2026-12-06“ → „6 декември 2026 г.“; празно — празно. */
        fun human(iso: String): String {
            val date = runCatching { LocalDate.parse(iso) }.getOrNull()
            if (date != null) return "${date.dayOfMonth} ${BulgarianDates.monthName(date.monthValue)} ${date.year} г."
            if (!ISO.matches(iso)) return ""
            // „31“ в по-къс месец (грешка в данните) — сайтът го показва, както е написано.
            val month = iso.substring(5, 7).toInt().takeIf { it in 1..12 } ?: return ""
            return "${iso.substring(8).toInt()} ${BulgarianDates.monthName(month)} ${iso.take(4)} г."
        }

        private val YEAR = Regex(" (20\\d\\d) ")
        private val PREVIOUS_YEAR = Regex(" (миналата|предишната) година ")
        private val FUTURE = Regex(" (ще|предстои|предстоящ[^ ]*) ")
        private val LAST = Regex(" минал[^ ]+ ")
        private val THIS_YEAR = Regex(" (тази|тая) година | годината ")

        /** „през септември“, „тази година“, „миналата есен“ → (от, до) като текст „2026-09-01“ … „2026-09-31“, или `null`. */
        fun period(question: String, today: LocalDate): Pair<String, String>? {
            val y = today.year
            val m = today.monthValue
            val s = " " + words(question).joinToString(" ") + " "
            fun pad(n: Int) = n.toString().padStart(2, '0')
            fun range(year: Int, from: Int, to: Int) = "$year-${pad(from)}-01" to "$year-${pad(to)}-31"
            val said = YEAR.find(s)?.groupValues?.get(1)?.toInt() ?: if (PREVIOUS_YEAR.containsMatchIn(s)) y - 1 else null

            val month = (1..12).firstOrNull { " ${BulgarianDates.monthName(it)} " in s }
            if (month != null) return range(said ?: if (month > m && !FUTURE.containsMatchIn(s)) y - 1 else y, month, month)
            val last = LAST.containsMatchIn(s)
            fun season(first: Int) = range(said ?: if (m < first || last) y - 1 else y, first, first + 2)
            return when {
                " есен " in s || " есента " in s -> season(9)
                " лято " in s || " лятото " in s -> season(6)
                " пролет " in s || " пролетта " in s -> season(3)
                " този месец " in s || " тоя месец " in s -> range(y, m, m)
                " миналия месец " in s -> if (m == 1) range(y - 1, 12, 12) else range(y, m - 1, m - 1)
                said != null || THIS_YEAR.containsMatchIn(s) -> range(said ?: y, 1, 12)
                else -> null
            }
        }

        private val SENTENCE_END = Regex("[.!?…][\"“”»)]*$")
        private val SENTENCE_START = Regex("^[„\"«(]?[А-ЯA-Z0-9✦]")
        private val ABBREVIATION = Regex("(^|[\\s(„])(г|с|гр|ул|пл|обл|общ|чл|ал|ст|д-р|проф|инж|св|др|т|стр|[А-Я])\\.$")

        /** Изреченията; точката след „г.“, „с.“, „д-р.“ и под. не е край. */
        fun sentences(text: String): List<String> {
            val out = ArrayList<String>()
            var cur = ""
            for (w in YavoraText.collapse(text).split(' ')) {
                if (cur.isNotEmpty() && SENTENCE_END.containsMatchIn(cur) && SENTENCE_START.containsMatchIn(w) && !ABBREVIATION.containsMatchIn(cur)) {
                    out += cur
                    cur = w
                } else {
                    cur = if (cur.isEmpty()) w else "$cur $w"
                }
            }
            if (cur.isNotEmpty()) out += cur
            return out
        }

        /** Изречението от [text], което най-добре отговаря на въпроса — до [max] знака. [title] в началото се изпуска. */
        fun snippet(text: String, question: String, max: Int = SNIPPET, title: String? = null): String {
            var body = YavoraText.collapse(text)
            if (!title.isNullOrEmpty() && body.startsWith(title) && body.length > title.length + 25) body = YavoraText.collapse(body.drop(title.length))
            val want = terms(question).toMutableSet()
            for ((k, similar) in SYNONYMS) if (want.any { it.startsWith(k) }) want += similar
            var best = ""
            var score = -1
            for (s in sentences(body)) {
                if (s.length < 25) continue
                val n = terms(s).filter { x -> x in want || want.any { it.length > 4 && x.startsWith(it) } }.toSet().size
                if (n > score) {
                    score = n
                    best = s
                }
            }
            if (best.isEmpty()) best = body
            return if (best.length > max) best.take(max).substringBeforeLast(' ') + "…" else best
        }
    }
}
