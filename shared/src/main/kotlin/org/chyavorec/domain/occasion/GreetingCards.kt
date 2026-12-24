package org.chyavorec.domain.occasion

/**
 * „Честитка от Яворец“: за кои поводи има картичка и какво може да е личният ред върху нея.
 * Текстовете са в [CardTexts]; тук е чистата логика.
 */
object GreetingCards {
    /** Най-много знаци в личния ред („За баба Мария“). */
    const val MAX_LINE = 60

    /**
     * Поводите с готови текстове за картичка ([CardTexts], а докато няма запис — `greeting_*` в
     * приложението; за имен ден — `nameday_*` с имената). Паметните дни (Левски, Ботев) и Разпети петък нямат: честитка в
     * такъв ден е неуместна.
     */
    val IDS: Set<String> = setOf(
        "spring", "summer", "autumn", "winter", "new_year", "liberation", "labour", "gergyovden", "may24",
        "unification", "independence", "easter", "christmas_eve", "christmas", "levski_birth", "enlighteners",
        "children_book", "book_day", "children_day", "jordan", "babinden", "trifon", "baba_marta", "lazarovden",
        "tsvetnitsa", "forgiveness", "ascension", "enyovden", "ilinden", "assumption", "dimitrovden", "nikulden",
        "ignazhden", HolidayCalendar.NAMEDAY_ID, ChitalishteBirthday.ID,
    )

    /** Има ли за днешната украса [decor] картичка (весел повод с текст; празниците от сайта — с техния текст). */
    fun available(decor: DayDecor): Boolean {
        val o = decor.greeting ?: return false
        if (decor.quiet || o.mood == OccasionMood.QUIET) return false
        return o.custom != null || o.id in IDS
    }

    /**
     * Знаците, които шрифтовете на приложението (Cormorant, Raleway) и картата рисуват сигурно:
     * латиница (основна, Latin-1, Latin Extended-A), основната кирилица, Ґ ґ и няколко знака
     * за препинание („ “ ” ‘ ’ ‚ – — …). Емоджита, символи и невидимите знаци за посока са вън.
     */
    fun isAllowed(c: Char): Boolean = when (c.code) {
        in 0x20..0x7E -> true
        in 0xA1..0x17F -> c.code != 0xAD
        in 0x400..0x45F -> true
        0x490, 0x491 -> true
        0x2013, 0x2014, 0x2018, 0x2019, 0x201A, 0x201C, 0x201D, 0x201E, 0x2026, 0x2116 -> true
        else -> false
    }

    /**
     * Личният ред за картата: празните знаци (нов ред, табулация) стават интервал, непозволените
     * отпадат, поредните интервали се свиват, краищата се изрязват, най-много [MAX_LINE] знака.
     */
    fun sanitizeLine(raw: String): String {
        val out = StringBuilder()
        for (ch in raw) {
            val c = if (ch.isWhitespace() || ch == ' ') ' ' else ch
            if (!isAllowed(c)) continue
            if (c == ' ' && (out.isEmpty() || out.last() == ' ')) continue
            if (out.length >= MAX_LINE) break
            out.append(c)
        }
        return out.toString().trimEnd()
    }

    /**
     * Може ли денят да се честити и като имен ден: веселият повод [o] носи имена. Чистият имен ден
     * ([HolidayCalendar.NAMEDAY_ID]) — само така; празник с имен ден — по избор.
     */
    fun nameDay(o: Occasion): NameDay? = o.nameDay?.takeIf { o.mood != OccasionMood.QUIET }

    /** Най-много знаци на заглавие в един ред на картичката (Cormorant 50 px на 456 px). */
    private const val ONE_LINE = 17
    private const val TWO_LINES = 26

    /**
     * Заглавието, разделено на редове: краткото — на един; иначе на два — след запетаята („Сурва, /
     * весела година!“) или възможно най-равни („Честито Рождество / Христово!“), без предлог в края
     * на реда. Даденият нов ред се пази, а много дългото (празник от сайта) се пренася само.
     */
    fun titleLines(title: String): String {
        if ('\n' in title || title.length <= ONE_LINE) return title
        val comma = title.indexOf(", ")
        if (comma > 0 && comma < TWO_LINES && title.length - comma - 2 <= TWO_LINES) return title.replaceRange(comma + 1, comma + 2, "\n")
        val words = title.split(' ')
        val best = (1 until words.size).minByOrNull { i ->
            val first = words.take(i)
            val short = first.last().length <= 2 && first.last().all { it.isLetter() }
            maxOf(first.joinToString(" ").length, words.drop(i).joinToString(" ").length) + if (short) 5 else 0
        } ?: return title
        val lines = listOf(words.take(best).joinToString(" "), words.drop(best).joinToString(" "))
        return if (lines.all { it.length <= TWO_LINES }) lines.joinToString("\n") else title
    }

    /** Буквата в картичката на имен ден: първата на името („Йордан“ → „Й“). */
    fun initial(name: String): String = name.firstOrNull { it.isLetter() }?.uppercase().orEmpty()
}
