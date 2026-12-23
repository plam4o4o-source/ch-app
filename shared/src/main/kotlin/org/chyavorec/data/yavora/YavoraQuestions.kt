package org.chyavorec.data.yavora

import org.chyavorec.core.BulgarianDates
import org.chyavorec.data.site.QuickAnswerMatcher
import java.time.LocalDate
import java.util.Locale

/** Филтърът за книги от въпроса, преди да стане заявка към каталога; [rest] — останалите думи („танци“). */
internal data class YavoraBookQuery(val filter: YavoraBookFilter, val rest: String)

/** Изразът за време от въпроса; [words] — думите за времето, както са в нормализирания въпрос. */
internal data class YavoraWhen(val period: YavoraPeriod, val words: String) {
    val oneDay: Boolean get() = period.from == period.to

    /** Цял месец ли е — тогава влизат и проявите без обявен ден. */
    val wholeMonth: Boolean get() = period.from.dayOfMonth == 1 && period.to.dayOfMonth == period.to.lengthOfMonth()
}

/**
 * Разпознаването на въпроса по правила — изразите от `javora/javora-chat.js` и `javora/javora-search.js`
 * на сайта. Въпросът идва изчистен ([YavoraText.question]): само обикновени единични интервали, затова
 * `\s` значи едно и също на JVM и на Android.
 */
internal object YavoraQuestions {
    private fun rx(pattern: String) = Regex(pattern, RegexOption.IGNORE_CASE)

    val GREETING = rx("^(здравей(те)?|здрасти|здрасте|добър ден|добро утро|добър вечер|добре дошл\\S*|привет|хей|ало|zdravei|zdrasti|hello|hi)([\\s,!.?]+|$)")
    val HOW_ARE_YOU = rx("^(как си|как сте|как е|какво правиш|как върви)[\\s?!.]*$")
    val THANKS = rx("^(благодаря|благодарим|мерси|благодаря ти|благодаря ви|супер|чудесно|страхотно|thanks|thank you|ок|окей|добре)[\\s,!.]*(много|ти|ви|за помощта)?[\\s!.]*$")
    val HELP = rx("(какво (можеш|умееш|правиш|знаеш)|кой си|коя си|какво си|какво представляваш|как работиш|как да те ползвам|помощ$|^помощ|^help$|^\\?$)")
    val GOODBYE = rx("^(довиждане|чао|лека нощ|до скоро|bye)[\\s!.]*$")
    private val WHEN_IS = rx("^кога\\s+(е|са|ще е|ще бъде|ще са|се провежда|се провеждат|започва|започват|има)\\s+(.+?)[\\s?]*$")

    /** „а само наличните?“ — група 3 е добавката; „покажи всички“ — група 4. */
    val FOLLOW_UP = rx("^(а|ами|и)\\s+(само|от\\s*тях|за)\\s*(.*)$|^(покажи\\s+(още|повече|всички|всичко))")

    /** „имате ли…“, „търся…“ — учтивата обвивка не е част от търсеното. */
    private val POLITE = rx("^(а\\s+)?(имате ли|има ли (го|я|ги)?|търся|искам|бих искал[аи]?|къде мога да намеря|къде да намеря|покажи ми|дай ми|интересува ме|можете ли да ми кажете|кажи ми|кажете ми)\\s+")
    val QUESTION = rx("^(кой|коя|кое|кои|кого|къде|кога|какво|какъв|каква|какви|как|колко|защо|откъде|докога|на кого|с кого|от кого|има ли|имате ли|може ли|мога ли|разкажи)(\\s|$)")

    /** „кой/къде … през октомври“ пита за случилото се, не за календара. */
    val WHO = rx("^(кой|коя|кои|кого|къде|защо|как|с кого|на кого)(\\s|$)")

    /** „кога е роден/написан/построен…“ не е въпрос за календара. */
    private val PAST = rx("(^|\\s)(роден|родена|родени|починал|починала|умрял|убит|обесен|написан|издаден|основан|построен|създаден|открит|освободен)\\S*")

    /** „кога е осветена църквата“ — причастие и нещо след него: минало, не празник. */
    private val PARTICIPLE = rx("^[а-я]{4,}(ен|ена|ено|ени|ан|ана|ано|ани)\\s+\\S")

    fun withoutPoliteness(q: String): String {
        val m = POLITE.find(q) ?: return q
        return if (q.length > m.value.length + 1) q.substring(m.value.length) else q
    }

    /** За какво пита „кога е …“ (`null` — въпросът не е такъв). */
    fun whenSubject(q: String): String? = WHEN_IS.find(q)?.groupValues?.get(2)

    fun isAboutThePast(subject: String): Boolean = PAST.containsMatchIn(subject) || PARTICIPLE.containsMatchIn(subject)

    // ── Нормализиране и думи (javora-search.js) ──

    private val STOP_WORDS = (
        "на за и в с от до по при към над под през без или а но да не се си е са ли ми ти му ни ви им то та те той тя аз ние " +
            "кой коя кое кои какъв каква какво какви кога къде как защо има имам имате ще би бе бил този тази това тези онзи всеки най много малко ето също"
        ).split(' ').toSet()

    fun normalize(text: String?): String = QuickAnswerMatcher.normalize(text)

    fun tokens(normalized: String): List<String> = normalized.split(' ', '-').filter { it.isNotEmpty() }

    /** Думите, които носят смисъл; ако са само служебни — всички. */
    fun significant(tokens: List<String>): List<String> = tokens.filter { it !in STOP_WORDS && it.length > 1 }.ifEmpty { tokens }

    /** Въпрос, който назовава цял раздел („новини“, „документи“) — ключът е видът в индекса, `book` — каталогът. */
    private val CATEGORY_WORDS: Map<String, Set<String>> = mapOf(
        "event" to setOf("събитие", "събития", "прояви", "проява", "програма", "календар", "празници", "празник"),
        "news" to setOf("новини", "новина", "съобщения", "съобщение"),
        "document" to setOf("документи", "документ", "бланки", "формуляри"),
        "publication" to setOf("публикации", "публикация", "вестник", "вестници", "статии"),
        "archive" to setOf("архив", "снимки", "фотоархив", "фотографии", "изложба"),
        "history" to setOf("история", "минало", "краезнание", "летопис"),
        BOOK to setOf("книги", "книга", "каталог", "фонд", "литература"),
    )
    const val BOOK = "book"

    fun category(normalized: String): String? {
        val words = significant(tokens(normalized))
        if (words.isEmpty() || words.size > 2) return null
        return CATEGORY_WORDS.entries.firstOrNull { (_, known) -> words.all { it in known } }?.key
    }

    /** Думите за каталога: без служебните и без „книга“, „роман“… — те са във всеки запис или в никой. */
    fun catalogWords(normalized: String): List<String> {
        val words = significant(tokens(normalized))
        return words.filterNot { it in CATEGORY_WORDS.getValue(BOOK) }.ifEmpty { words }
    }

    // ── Книги ──

    private val BOOK_WORD = Regex("(^| )(книг[аи]?|книжк[аи]|роман[и]?|литература|четиво|четива|заглавия|томове)( |$)")
    private val CHILDREN = Regex("(^| )(детски(те)?|детска|за деца|за децата|за малки(те)?|приказки за деца)(?= |$)")
    private val LOCAL_HISTORY = Regex("(^| )(краеведски(те)?|краеведска|за краезнание|по краезнание)(?= |$)")
    private val REFERENCE = Regex("(^| )(справочни(те)?|справочници(те)?|енциклопедии|речници)(?= |$)")
    private val NEWEST = Regex("(^| )(нови(те)?|най-нови(те)?|последни(те)?|новопостъпили(те)?|скоро постъпили)(?= |$)")
    private val AVAILABLE = Regex("(^| )(налични(те)?|свободни(те)?|на разположение)(?= |$)")
    private val AUTHOR = Regex("(^| )(от|на) ([^ ]+( [^ ]+)?)$")
    private val BOOK_FILLER = Regex("(^| )(имате ли|има ли|искам|търся|покажи|дай|ми|всички|какви|кои|в библиотеката|библиотеката)(?= |$)")

    /** „детски книги“, „нови книги“, „налични от Вазов“ → филтър; „танци за деца“, „последни новини“ — `null`. */
    fun books(question: String): YavoraBookQuery? {
        var rest = normalize(question)
        if (rest.isEmpty()) return null
        val hasBookWord = BOOK_WORD.containsMatchIn(rest)
        fun cut(re: Regex): Boolean {
            val m = re.find(rest) ?: return false
            rest = YavoraText.collapse(rest.replaceRange(m.range, " "))
            return true
        }
        val audience = when {
            cut(CHILDREN) -> YavoraBookKind.CHILDREN
            cut(LOCAL_HISTORY) -> YavoraBookKind.LOCAL_HISTORY
            cut(REFERENCE) -> YavoraBookKind.REFERENCE
            else -> null
        }
        val newest = cut(NEWEST)
        val available = cut(AVAILABLE)
        var author: String? = null
        val by = AUTHOR.find(rest)
        if (by != null && (hasBookWord || audience != null || newest || available)) {
            author = by.groupValues[3]
            rest = rest.substring(0, by.range.first).trim()
        }
        rest = YavoraText.collapse(BOOK_FILLER.replace(rest.replaceFirst(BOOK_WORD, " "), " "))
        if (audience == null && !newest && !available && !(author != null && hasBookWord)) return null
        if (!hasBookWord && rest.isNotEmpty()) return null
        val kind = audience ?: if (newest) YavoraBookKind.NEWEST else YavoraBookKind.ALL
        return YavoraBookQuery(YavoraBookFilter(kind, available, author?.let { asWritten(question, it) }, newest), rest)
    }

    /** Авторът с буквите от въпроса („Вазов“, не „вазов“), ако се открива дословно. */
    private fun asWritten(question: String, normalized: String): String {
        val at = question.indexOf(normalized, ignoreCase = true)
        return if (at >= 0) question.substring(at, at + normalized.length) else normalized
    }

    // ── Дати: „утре“, „тази седмица“, „през декември“ ──

    private val TODAY = Regex("(^| )днес( |$)")
    private val AFTER_TOMORROW = Regex("(^| )вдругиден( |$)")
    private val TOMORROW = Regex("(^| )утре( |$)")
    private val NEXT_WEEK = Regex("(следващата|другата) седмица")
    private val THIS_WEEK = Regex("(тази|настоящата|през седмицата|до края на седмицата)( седмица)?")
    private val WEEKEND = Regex("(този|тоя|в края на|до края на) уикенд(а)?|(^| )уикенда?( |$)")
    private val NEXT_MONTH = Regex("(следващия|другия) месец")
    private val THIS_MONTH = Regex("(този|тоя|текущия) месец")
    private val MONTHS: List<Pair<Regex, Regex>> = (1..12).map { BulgarianDates.monthName(it) }.map { name ->
        // „декемврийски прояви“ (на сайта изразът е „декемврйски“ и не хваща нищо).
        Regex("(^| )((през|в|за|на|по) )?($name|${name}йски(те)?)( |$)") to
            Regex("(^| )(\\d{1,2})(-?(ти|ви|ри|ми))? ($name)( |$)")
    }

    /** Думи, които във въпрос за време не носят смисъл сами по себе си. */
    private val WHEN_FILLER = Regex(
        "(^| )(какво|какви|има|ли|ще|се|събития|събитие|прояви|проява|програма|програмата|календар|календара|предстои|предстоят|предстоящи|" +
            "празници|празник|интересно|става|правите|в|през|за|на|по|кога|е|тази|този|тоя|седмица|месец|читалището|яворец)(?= |$)",
    )

    /** Изразът за време или `null`. [yearOf] — за коя година е календарът на посочения месец (1–12). */
    fun time(question: String, today: LocalDate, yearOf: (Int) -> Int): YavoraWhen? {
        val q = normalize(question)
        if (q.isEmpty()) return null
        fun on(words: String, label: String, from: LocalDate, to: LocalDate = from) = YavoraWhen(YavoraPeriod(label, from, to), words)
        val weekday = today.dayOfWeek.value - 1L // понеделник = 0
        if (TODAY.containsMatchIn(q)) return on("днес", "днес", today)
        if (AFTER_TOMORROW.containsMatchIn(q)) return on("вдругиден", "вдругиден", today.plusDays(2))
        if (TOMORROW.containsMatchIn(q)) return on("утре", "утре", today.plusDays(1))
        NEXT_WEEK.find(q)?.let { m ->
            val monday = today.plusDays(7 - weekday)
            return on(m.value, "следващата седмица", monday, monday.plusDays(6))
        }
        if ("седмиц" in q) THIS_WEEK.find(q)?.let { return on(it.value, "тази седмица", today, today.plusDays(6 - weekday)) }
        WEEKEND.find(q)?.let { m ->
            val saturday = today.plusDays((5 - weekday).coerceAtLeast(0))
            val period = if (weekday == 6L) today to today else saturday to saturday.plusDays(1)
            return on(m.value.trim(), "този уикенд", period.first, period.second)
        }
        NEXT_MONTH.find(q)?.let { m ->
            val first = today.withDayOfMonth(1).plusMonths(1)
            return on(m.value, "през ${BulgarianDates.monthName(first.monthValue)}", first, first.withDayOfMonth(first.lengthOfMonth()))
        }
        THIS_MONTH.find(q)?.let { m ->
            return on(m.value, "до края на ${BulgarianDates.monthName(today.monthValue)}", today, today.withDayOfMonth(today.lengthOfMonth()))
        }
        for ((i, patterns) in MONTHS.withIndex()) {
            val said = patterns.first.find(q) ?: continue
            val first = LocalDate.of(yearOf(i + 1), i + 1, 1)
            val name = BulgarianDates.monthName(i + 1)
            val day = patterns.second.find(q)
            val number = day?.groupValues?.get(2)?.toInt()
            if (day != null && number != null && number in 1..first.lengthOfMonth()) {
                return on(day.value.trim(), "на $number $name", first.withDayOfMonth(number))
            }
            return on(said.value.trim(), "през $name", first, first.withDayOfMonth(first.lengthOfMonth()))
        }
        return null
    }

    /** Останалото от въпроса без времето („концерт“ в „концерт през декември“); празно — пита се само за времето. */
    fun withoutTime(question: String, time: YavoraWhen): String =
        YavoraText.collapse(WHEN_FILLER.replace(normalize(question).replaceFirst(time.words, " "), " "))

    // ── Приблизително сравнение и шльокавица ──

    /** Разстояние на Левенщайн с ранно прекъсване: над [max] връща `max + 1`. */
    fun editDistance(a: String, b: String, max: Int): Int {
        if (a == b) return 0
        if (kotlin.math.abs(a.length - b.length) > max) return max + 1
        var previous = IntArray(b.length + 1) { it }
        var current = IntArray(b.length + 1)
        for (i in 1..a.length) {
            current[0] = i
            var best = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(current[j - 1] + 1, previous[j] + 1, previous[j - 1] + cost)
                if (current[j] < best) best = current[j]
            }
            if (best > max) return max + 1
            previous = current.also { current = previous }
        }
        return previous[b.length]
    }

    /** Къси думи търпят една грешка, дълги — две, най-късите — нито една. */
    fun fuzzyEqual(a: String, b: String): Boolean {
        val longest = maxOf(a.length, b.length)
        val tolerance = if (longest <= 3) 0 else if (longest <= 6) 1 else 2
        return if (tolerance == 0) a == b else editDistance(a, b, tolerance) <= tolerance
    }

    private val LATIN = listOf(
        "sht" to "щ", "sh" to "ш", "ch" to "ч", "zh" to "ж", "ts" to "ц", "ya" to "я", "yu" to "ю", "yo" to "ьо", "j" to "ж", "q" to "я",
        "w" to "в", "x" to "х", "y" to "й", "a" to "а", "b" to "б", "v" to "в", "g" to "г", "d" to "д", "e" to "е", "z" to "з", "i" to "и",
        "k" to "к", "l" to "л", "m" to "м", "n" to "н", "o" to "о", "p" to "п", "r" to "р", "s" to "с", "t" to "т", "u" to "у", "f" to "ф",
        "h" to "х", "c" to "ц",
    )

    /** „vazov“ → „вазов“; `null` — текстът не е само на латиница. */
    fun fromLatin(text: String): String? {
        if (text.isBlank() || text.any { it > '\u007F' }) return null
        val t = text.lowercase(Locale.ROOT)
        val out = StringBuilder(t.length)
        var i = 0
        while (i < t.length) {
            val pair = LATIN.firstOrNull { t.startsWith(it.first, i) }
            out.append(pair?.second ?: t[i].toString())
            i += pair?.first?.length ?: 1
        }
        return out.toString()
    }
}
