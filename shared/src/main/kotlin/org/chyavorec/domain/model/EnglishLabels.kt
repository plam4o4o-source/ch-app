package org.chyavorec.domain.model

import java.util.Locale

/**
 * Английските имена на стойностите от данните (каталога и сайта), които идват на български и
 * се показват като надписи: вид документ, отдел, език, витрини, раздели на новини/събития/документи,
 * длъжности в „Контакти“. Превеждат се само познатите затворени речници; всичко друго (свободен
 * текст — ключови думи, издател, нова категория в сайта) остава както е.
 *
 * Регистърът следва оригинала: „ЧИТАЛИЩЕ“ → „COMMUNITY CENTRE“, „Библиотека“ → „Library“,
 * „за деца“ → „for children“ (имената на езици — винаги с главна: „Bulgarian“).
 */
object EnglishLabels {

    /** Вид документ (ключ `v` в katalog.json). */
    fun docType(value: String): String = translate(value, docTypes)

    /** Отдел (ключ `o`). */
    fun department(value: String): String = translate(value, departments)

    /** Език на документа (ключ `l`). */
    fun language(value: String): String = translate(value, languages)

    /** Името на витрина от каталога („Най търсени“). */
    fun shelf(value: String): String = translate(value, shelves)

    /**
     * Раздел/етикет от сайта — на новина, събитие, документ или историческа публикация. Съставните
     * („Статия 01 · Спомени“) се превеждат по части, но само ако всички части са познати.
     */
    fun category(value: String): String {
        val parts = value.split('·')
        if (parts.size > 1) {
            val out = parts.map { p -> translateOrNull(p.trim(), categories) ?: article(p.trim()) ?: return value }
            return out.joinToString(" · ")
        }
        return translateOrNull(value, categories) ?: article(value) ?: value
    }

    /** Длъжност от „Контакти“ („Председател“). */
    fun role(value: String): String = translate(value, roles)

    /** „Статия 04“ → „Article 04“. */
    private fun article(part: String): String? {
        val m = ARTICLE.matchEntire(key(part)) ?: return null
        return withCaseOf(part, "Article " + m.groupValues[1])
    }

    private val ARTICLE = Regex("статия\\s*(\\d+)")

    private fun translate(value: String, map: Map<String, String>): String = translateOrNull(value, map) ?: value

    private fun translateOrNull(value: String, map: Map<String, String>): String? {
        val english = map[key(value)] ?: return null
        return withCaseOf(value.trim(), english)
    }

    /** Ключът за търсене: малки букви, без тирета и излишни интервали, без точка накрая. */
    internal fun key(value: String): String = value.trim().lowercase(Locale.ROOT)
        .replace(SEPARATORS, " ")
        .trimEnd('.', ':', ' ')

    private val SEPARATORS = Regex("[\\s\\-\u2010-\u2015]+")

    /** Регистърът на [original] върху [english]. */
    private fun withCaseOf(original: String, english: String): String {
        val letters = original.filter { it.isLetter() }
        return when {
            letters.length > 1 && letters.all { it.isUpperCase() } -> english.uppercase(Locale.ROOT)
            letters.firstOrNull()?.isUpperCase() == true -> english.replaceFirstChar { it.uppercaseChar() }
            else -> english
        }
    }

    private val docTypes = mapOf(
        "книга" to "book",
        "книги" to "books",
        "видеодокумент" to "video recording",
        "аудиодокумент" to "audio recording",
        "звукозапис" to "sound recording",
        "картографско издание" to "map",
        "графично издание" to "graphic material",
        "електронен документ" to "electronic resource",
        "електронно издание" to "electronic resource",
        "продължаващо издание" to "serial",
        "периодично издание" to "periodical",
        "патент/стандарт" to "patent/standard",
        "патент" to "patent",
        "стандарт" to "standard",
        "нотно издание" to "sheet music",
        "ноти" to "sheet music",
        "брошура" to "brochure",
        "списание" to "magazine",
        "вестник" to "newspaper",
        "ръкопис" to "manuscript",
        "дисертация" to "dissertation",
        "диск" to "disc",
        "друго" to "other",
        "други" to "other",
    )

    private val departments = mapOf(
        "за възрастни" to "for adults",
        "възрастни" to "adults",
        "за деца" to "for children",
        "деца" to "children",
        "детски" to "children’s",
        "детски отдел" to "children’s",
        "за юноши" to "for young people",
        "юношески" to "young people",
        "справочен" to "reference",
        "справочен отдел" to "reference",
        "краеведски" to "local history",
        "краеведски отдел" to "local history",
        "краезнание" to "local history",
        "заемна" to "lending",
        "абонамент" to "lending",
        "читалня" to "reading room",
        "периодика" to "periodicals",
        "изкуство" to "arts",
        "друго" to "other",
    )

    private val languages = mapOf(
        "български" to "Bulgarian",
        "английски" to "English",
        "немски" to "German",
        "руски" to "Russian",
        "френски" to "French",
        "испански" to "Spanish",
        "италиански" to "Italian",
        "португалски" to "Portuguese",
        "гръцки" to "Greek",
        "турски" to "Turkish",
        "сръбски" to "Serbian",
        "хърватски" to "Croatian",
        "македонски" to "Macedonian",
        "словенски" to "Slovenian",
        "полски" to "Polish",
        "чешки" to "Czech",
        "словашки" to "Slovak",
        "украински" to "Ukrainian",
        "беларуски" to "Belarusian",
        "румънски" to "Romanian",
        "унгарски" to "Hungarian",
        "латински" to "Latin",
        "старобългарски" to "Old Bulgarian",
        "църковнославянски" to "Church Slavonic",
        "арабски" to "Arabic",
        "японски" to "Japanese",
        "китайски" to "Chinese",
        "есперанто" to "Esperanto",
        "многоезичен" to "multilingual",
        "многоезично" to "multilingual",
        "друг" to "other",
        "друго" to "other",
    )

    private val shelves = mapOf(
        "най търсени" to "most requested",
        "най търсените" to "most requested",
        "най четени" to "most read",
        "най четените" to "most read",
        "нови книги" to "new books",
        "нови постъпления" to "new arrivals",
        "новости" to "new arrivals",
        "препоръчани" to "recommended",
        "препоръчваме" to "we recommend",
        "препоръки" to "recommendations",
        "книга на седмицата" to "book of the week",
        "книгата на седмицата" to "book of the week",
        "любими" to "favourites",
        "бестселъри" to "bestsellers",
        "класика" to "classics",
        "детски книги" to "children’s books",
        "за деца" to "for children",
        "лятно четене" to "summer reading",
        "местни автори" to "local authors",
        "краезнание" to "local history",
    )

    private val categories = mapOf(
        // Събития и новини
        "събитие" to "event",
        "събития" to "events",
        "новина" to "news",
        "новини" to "news",
        "читалище" to "community centre",
        "читалището" to "community centre",
        "библиотека" to "library",
        "библиотеката" to "library",
        "народен обичай" to "folk custom",
        "народни обичаи" to "folk customs",
        "обичай" to "custom",
        "обичаи" to "customs",
        "празник" to "holiday",
        "празници" to "holidays",
        "национален празник" to "national holiday",
        "официален празник" to "public holiday",
        "църковен празник" to "church feast",
        "религиозен празник" to "religious holiday",
        "православен празник" to "Orthodox feast",
        "международен ден" to "international day",
        "световен ден" to "world day",
        "възпоменание" to "commemoration",
        "годишнина" to "anniversary",
        "юбилей" to "jubilee",
        "състав" to "ensemble",
        "състави" to "ensembles",
        "самодейност" to "amateur arts",
        "култура" to "culture",
        "концерт" to "concert",
        "концерти" to "concerts",
        "изложба" to "exhibition",
        "изложби" to "exhibitions",
        "фолклор" to "folklore",
        "танци" to "dance",
        "народни танци" to "folk dance",
        "музика" to "music",
        "театър" to "theatre",
        "литература" to "literature",
        "четене" to "reading",
        "клуб" to "club",
        "клубове" to "clubs",
        "клубове и кръжоци" to "clubs and circles",
        "проект" to "project",
        "проекти" to "projects",
        "обучение" to "training",
        "обучения" to "training",
        "образование" to "education",
        "деца" to "children",
        "за деца" to "for children",
        "младежи" to "young people",
        "общност" to "community",
        "дарения" to "donations",
        "благотворителност" to "charity",
        "конкурс" to "competition",
        "фестивал" to "festival",
        "събор" to "village fair",
        "спорт" to "sport",
        "здраве" to "health",
        "природа" to "nature",
        "екология" to "ecology",
        "история" to "history",
        "спомени" to "memories",
        "архив" to "archive",
        "покана" to "invitation",
        "съобщение" to "announcement",
        "обява" to "notice",
        // Документи
        "документи" to "documents",
        "годишни отчети" to "annual reports",
        "отчет" to "report",
        "отчети" to "reports",
        "учредителни документи" to "founding documents",
        "устав" to "statute",
        "декларации" to "declarations",
        "протоколи" to "minutes",
        "планове" to "plans",
        "програми" to "programmes",
        "програма" to "programme",
        "решения" to "decisions",
        "публикации" to "publications",
    )

    private val roles = mapOf(
        "председател" to "chair",
        "заместник председател" to "deputy chair",
        "секретар" to "secretary",
        "читалищен секретар" to "secretary",
        "библиотекар" to "librarian",
        "библиотекар информатор" to "librarian",
        "касиер" to "treasurer",
        "счетоводител" to "accountant",
        "член" to "member",
        "членове" to "members",
        "председател на проверителната комисия" to "chair of the audit committee",
        "художествен ръководител" to "artistic director",
        "хореограф" to "choreographer",
    )
}
