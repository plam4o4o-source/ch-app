package org.chyavorec.domain.occasion

import org.chyavorec.core.OrthodoxEaster

/**
 * Текстовете на сутрешното известие ([DayNotice]) и на листа „За празника“ — на български и
 * английски. Само сигурни неща: кой празник е и кой има имен ден, без обичаи. Приложението говори
 * на „ти“. Редът ([line]) не казва „днес“ и „утре“ — същият се чете и на следващия ден в листа.
 */
object DayNoticeTexts {
    /** [name] — „Днес е …“; [line] — изречението под заглавието; [title]/[heading] — само ако не се правят от името. */
    private class Holiday(val name: String, val line: String, val title: String? = null, val heading: String? = null)

    private class Both(val bg: Holiday, val en: Holiday)

    private fun both(bg: Pair<String, String>, en: Pair<String, String>) = Both(Holiday(bg.first, bg.second), Holiday(en.first, en.second))

    private const val CHRISTMAS_2 = "christmas_2"
    private const val EASTER_2 = "easter_2"

    private val HOLIDAYS: Map<String, Both> = mapOf(
        "new_year" to both("Нова година" to "Честита Нова година!", "New Year’s Day" to "Happy New Year!"),
        "jordan" to both("Йордановден" to "Честит празник Богоявление!", "Epiphany (Yordanovden)" to "Happy Epiphany!"),
        "babinden" to both(
            "Бабинден" to "Ден на родилната помощ. Честит празник!",
            "Babinden" to "The day of midwives and maternity care. Happy holiday!",
        ),
        "trifon" to both("Трифон Зарезан" to "Празникът на лозарите. Наздраве!", "Trifon Zarezan" to "The winegrowers’ feast. Cheers!"),
        "levski_memorial" to Both(
            Holiday(
                "Васил Левски", "Поклон пред Апостола на свободата, чието име носи нашето читалище.",
                title = "Днес почитаме паметта на Васил Левски", heading = "В памет на Васил Левски",
            ),
            Holiday(
                "Vasil Levski", "We bow to the Apostle of Freedom, whose name our community centre bears.",
                title = "Today we honour the memory of Vasil Levski", heading = "In memory of Vasil Levski",
            ),
        ),
        "baba_marta" to both(
            "Баба Марта" to "Честита Баба Марта! Денят на мартениците.",
            "Baba Marta" to "Happy Baba Marta — the day of the martenitsa!",
        ),
        "liberation" to both(
            "Денят на Освобождението" to "Националният празник на България. Честит 3 март!",
            "Liberation Day" to "Bulgaria’s national holiday. Happy 3 March!",
        ),
        "children_book" to both(
            "Международният ден на детската книга" to "Рожденият ден на Ханс Кристиан Андерсен. Приятно четене!",
            "International Children’s Book Day" to "Hans Christian Andersen’s birthday. Happy reading!",
        ),
        "book_day" to both(
            "Световният ден на книгата" to "Честит празник на всички, които обичат книгите!",
            "World Book Day" to "Happy holiday to everyone who loves books!",
        ),
        "labour" to both(
            "Денят на труда" to "Честит 1 май на всички, които работят!",
            "Labour Day" to "Happy May Day to all working people!",
        ),
        "gergyovden" to both(
            "Гергьовден" to "Ден на храбростта и празник на Българската армия. Честит Гергьовден!",
            "St George’s Day (Gergyovden)" to "The Day of Bravery and of the Bulgarian Army. Happy St George’s Day!",
        ),
        "may24" to both(
            "Денят на светите братя Кирил и Методий" to
                "Празник на българската азбука, просвета и култура и на славянската книжовност. Честит 24 май!",
            "Saints Cyril and Methodius Day" to
                "The day of the Bulgarian alphabet, education and culture, and of Slavonic literature. Happy 24 May!",
        ),
        "children_day" to both("Денят на детето" to "Честит празник на всички деца!", "Children’s Day" to "Happy holiday to all children!"),
        "botev" to both(
            "Денят на Ботев" to
                "Почитаме Христо Ботев и загиналите за свободата и независимостта на България. В 12 ч. — минута мълчание.",
            "Botev Day" to
                "We honour Hristo Botev and those who died for Bulgaria’s freedom and independence. A minute of silence at noon.",
        ),
        "enyovden" to both("Еньовден" to "Честит Еньовден!", "Midsummer Day (Enyovden)" to "Happy Enyovden!"),
        "levski_birth" to both(
            "рожденият ден на Васил Левски" to
                "Апостолът на свободата, чието име носи нашето читалище, е роден в Карлово на 18 юли 1837 г.",
            "Vasil Levski’s birthday" to
                "The Apostle of Freedom, whose name our community centre bears, was born in Karlovo on 18 July 1837.",
        ),
        "ilinden" to both("Илинден" to "Денят на свети пророк Илия. Честит празник!", "St Elijah’s Day (Ilinden)" to "Happy holiday!"),
        "assumption" to both(
            "Голяма Богородица" to "Успение на Пресвета Богородица. Честит празник!",
            "the Dormition of the Mother of God" to "Happy holiday!",
        ),
        "unification" to both(
            "Денят на Съединението" to "През 1885 г. Княжество България и Източна Румелия се обединяват. Честит празник!",
            "Unification Day" to "In 1885 the Principality of Bulgaria and Eastern Rumelia were united. Happy holiday!",
        ),
        "independence" to both(
            "Денят на Независимостта" to "През 1908 г. България е обявена за независима държава. Честит празник!",
            "Independence Day" to "In 1908 Bulgaria was proclaimed an independent state. Happy holiday!",
        ),
        "dimitrovden" to both("Димитровден" to "Денят на свети Димитър. Честит празник!", "St Demetrius’ Day (Dimitrovden)" to "Happy holiday!"),
        "enlighteners" to both(
            "Денят на народните будители" to "Честит празник на всички, които пазят знанието и паметта!",
            "National Enlighteners’ Day" to "Happy holiday to everyone who keeps knowledge and memory alive!",
        ),
        "nikulden" to both("Никулден" to "Денят на свети Николай Чудотворец. Честит празник!", "St Nicholas’ Day (Nikulden)" to "Happy holiday!"),
        "ignazhden" to both("Игнажден" to "Честит Игнажден!", "St Ignatius’ Day (Ignazhden)" to "Happy Ignazhden!"),
        "christmas_eve" to both("Бъдни вечер" to "Светла Бъдни вечер и весели празници!", "Christmas Eve" to "A bright Christmas Eve and happy holidays!"),
        "christmas" to both("Рождество Христово" to "Честита Коледа!", "Christmas Day" to "Merry Christmas!"),
        CHRISTMAS_2 to both("вторият ден на Коледа" to "Честито Рождество Христово!", "the second day of Christmas" to "Merry Christmas!"),
        "forgiveness" to both(
            "Сирни заговезни" to "Прошката — последният ден преди Великия пост.",
            "Forgiveness Sunday (Sirni Zagovezni)" to "The last day before Great Lent.",
        ),
        "lazarovden" to both("Лазаровден" to "Денят преди Цветница. Честит празник!", "Lazarus Saturday (Lazarovden)" to "The day before Palm Sunday. Happy holiday!"),
        "tsvetnitsa" to both("Цветница" to "Неделята преди Великден. Честит празник!", "Palm Sunday (Tsvetnitsa)" to "The Sunday before Easter. Happy holiday!"),
        "good_friday" to both("Разпети петък" to "Ден на тишина и помен.", "Good Friday" to "A day of silence and remembrance."),
        "easter" to both("Великден" to "Христос воскресе! Честито Възкресение Христово!", "Easter" to "Christ is risen! Happy Easter!"),
        EASTER_2 to both("вторият ден на Великден" to "Христос воскресе!", "the second day of Easter" to "Christ is risen!"),
        "ascension" to both("Спасовден" to "Възнесение Господне. Честит празник!", "Ascension Day (Spasovden)" to "Happy holiday!"),
        "spring" to both("пролетното равноденствие" to "Честита пролет!", "the spring equinox" to "Happy spring!"),
        "summer" to both("лятното слънцестоене" to "Най-дългият ден в годината. Хубаво лято!", "the summer solstice" to "The longest day of the year. Have a lovely summer!"),
        "autumn" to both("есенното равноденствие" to "Начало на астрономическата есен. Красива есен!", "the autumn equinox" to "The start of astronomical autumn. Have a beautiful autumn!"),
        "winter" to both("зимното слънцестоене" to "Най-дългата нощ в годината. Светла зима!", "the winter solstice" to "The longest night of the year. Have a bright winter!"),
    )

    /** Поводите от календара, за които има текст (без имения ден и местните празници) — за тестовете. */
    internal val ids: Set<String> get() = HOLIDAYS.keys + ChitalishteBirthday.ID

    private fun holiday(o: Occasion, notice: DayNotice, en: Boolean): Holiday? {
        if (o.id == ChitalishteBirthday.ID) {
            val years = o.years ?: return null
            return if (en) Holiday("our community centre’s birthday", "Our community centre turns $years — since 17 December 1922 it has been the “Vasil Levski” Community Centre.")
            else Holiday("рожденият ден на читалището", "Читалището в Яворец навършва $years години — от 17 декември 1922 г. е Народно читалище „Васил Левски“.")
        }
        val date = notice.date
        val key = when {
            o.id == "christmas" && date.dayOfMonth == 26 -> CHRISTMAS_2
            o.id == "easter" && date != OrthodoxEaster.of(date.year) -> EASTER_2
            else -> o.id
        }
        return HOLIDAYS[key]?.let { if (en) it.en else it.bg }
    }

    private fun CustomGreeting.title(en: Boolean) = if (en) titleEn ?: titleBg else titleBg

    /** На английски без превод на заглавието остава българският текст — двата заедно, без смесване. */
    private fun CustomGreeting.text(en: Boolean) = if (en && titleEn != null) textEn.orEmpty() else textBg

    /** Заглавието: „Днес е Рождество Христово“, „Днес е Стефановден“; местният празник — със своето. */
    fun title(notice: DayNotice, english: Boolean): String {
        val o = notice.lead
        o.custom?.let { return it.title(english) }
        val today = if (english) "Today is " else "Днес е "
        if (notice.isNameDay) return today + feastPhrase(notice.nameDay ?: return "", english)
        val h = holiday(o, notice, english) ?: return ""
        return h.title ?: (today + h.name)
    }

    /** Заглавието на листа — без „днес“: „Рождество Христово“, „Стефановден“. */
    fun heading(notice: DayNotice, english: Boolean): String {
        val o = notice.lead
        o.custom?.let { return it.title(english) }
        if (notice.isNameDay) return notice.nameDay?.feast(english).orEmpty()
        val h = holiday(o, notice, english) ?: return ""
        return h.heading ?: h.name.replaceFirstChar { it.uppercaseChar() }
    }

    /** Изречението за самия празник („Честита Коледа!“); при чист имен ден — празно. */
    fun line(notice: DayNotice, english: Boolean): String {
        val o = notice.lead
        o.custom?.let { return it.text(english) }
        return if (notice.isNameDay) "" else holiday(o, notice, english)?.line.orEmpty()
    }

    /** Другите празници в същия ден — по име („зимното слънцестоене“); празно — няма. */
    fun alsoNames(notice: DayNotice, english: Boolean): List<String> =
        notice.also.mapNotNull { o -> o.custom?.title(english) ?: holiday(o, notice, english)?.name }

    /** Целият текст на известието: празникът, поканата за честитка и кой има имен ден. */
    fun text(notice: DayNotice, english: Boolean): String {
        val parts = ArrayList<String>()
        parts += line(notice, english)
        if (notice.canSend && !notice.isNameDay) parts += invite(english)
        parts += names(notice, english)
        val also = alsoNames(notice, english)
        if (also.isNotEmpty() && !notice.quiet) {
            parts += (if (english) "It is also " else "Днес е и ") + NameDays.join(also, if (english) "and" else "и").trimEnd('.', '!') + "."
        }
        return parts.filter { it.isNotBlank() }.joinToString(" ")
    }

    private fun invite(en: Boolean) = if (en) "Send your loved ones a greeting card from Yavorets." else "Изпрати на близките си честитка от Яворец."

    /** „Имен ден имат Стефан, Стефка … и други. Честити им с картичка.“ */
    private fun names(notice: DayNotice, en: Boolean): String {
        val day = notice.nameDay ?: return ""
        val and = if (en) "and" else "и"
        val send = if (!notice.isNameDay) "" else if (en) " Send them a greeting card." else " Честити им с картичка."
        val mine = notice.mine
        if (mine != null) {
            // Само имената от списъка на читателя — както ги е написал.
            val who = NameDays.join(mine, and)
            if (mine.size == 1) {
                val one = if (!notice.isNameDay) "" else if (en) " Send a greeting card from Yavorets." else " Изпрати честитка от Яворец."
                return (if (en) "Name day: $who from your list." else "Имен ден има $who от твоя списък.") + one
            }
            return (if (en) "Name day: $who from your list." else "Имен ден имат $who от твоя списък.") + send
        }
        val names = day.names(en)
        if (names.size == 1 && !day.hasMore) {
            return (if (en) "Everyone named ${names[0]} has a name day." else "Имен ден имат всички с името ${names[0]}.") + send
        }
        val who = if (day.hasMore) names.joinToString(", ") + " $and " + (if (en) "others" else "други") else NameDays.join(names, and)
        return (if (en) "Name day: $who." else "Имен ден имат $who.") + send
    }

    /** На заключен екран вместо личните имена: празникът или само „Днес има имен ден“. */
    fun lockScreenTitle(notice: DayNotice, english: Boolean): String =
        if (!notice.isNameDay) title(notice, english) else if (english) "There is a name day today" else "Днес има имен ден"

    // --- „Днес е …“ за празниците от календара на именните дни ---

    private val QUOTED = setOf("Веригите на св. апостол Петър", "Поясът на Богородица")
    private val PLAIN_EN = Regex(".*(Day|Sunday|Saturday|Eve|Easter|Christmas|Epiphany|Annunciation|Candlemas)$")
    private val OF_EN = Regex("(Synaxis|Dormition|Repose|Sunday) of .*")

    /** „Стефановден“, „денят на св. Нина“, „денят на св. св. Кирил и Методий и Спасовден“. */
    internal fun feastPhrase(day: NameDay, english: Boolean): String =
        day.feast(english).split(" · ").joinToString(if (english) " and " else " и ") { if (english) phraseEn(it) else phraseBg(it) }

    private fun phraseBg(feast: String): String = when {
        feast.startsWith("Ден на ") -> "денят на " + feast.removePrefix("Ден на ")
        feast.startsWith("Св. ") -> "денят на с" + feast.drop(1)
        feast == "Вяра, Надежда и Любов" -> "денят на $feast"
        feast in QUOTED -> "празникът „$feast“"
        else -> feast
    }

    private fun phraseEn(feast: String): String = when {
        PLAIN_EN.matches(feast) -> feast
        OF_EN.matches(feast) -> "the $feast"
        feast.startsWith("St ") || feast.startsWith("Sts ") -> "the feast of $feast"
        else -> "the feast of the " + feast.removePrefix("The ")
    }
}
