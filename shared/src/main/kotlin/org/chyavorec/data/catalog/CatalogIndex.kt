package org.chyavorec.data.catalog

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.chyavorec.core.TextNormalizer
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.CatalogFacets
import org.chyavorec.domain.model.CatalogQuery
import org.chyavorec.domain.model.CatalogSnapshot
import org.chyavorec.domain.model.CatalogSort
import org.chyavorec.domain.model.SearchField

/**
 * Един запис на пълнотекстовия индекс на каталога (таблицата [CatalogIndexColumns.TABLE]):
 * книгата, нормализираните полета за търсене (както ги нормализира [CatalogSearchEngine])
 * и предварително изчислените български азбучни рангове за подреждане.
 */
data class CatalogIndexRow(
    /** Мястото в katalog.json (= rowid в базата) — пази реда на каталога. */
    val ord: Int,
    val book: CatalogBook,
    /** Заглавие + подзаглавие, нормализирани. */
    val title: String,
    val author: String,
    val keywords: String,
    val annotation: String,
    val publisher: String,
    val docType: String,
    /** Сигнатурата с малки букви (без друга нормализация — както в индекса в паметта). */
    val callNumber: String,
    /** Инвентарният номер като текст. */
    val invText: String,
    /** ISBN както е публикуван. */
    val isbn: String,
    val isbnDigits: String,
    val year: Int?,
    val udcSection: Int?,
    val titleRank: Int,
    val authorRank: Int,
) {
    /** „Останалите“ полета, слепени като в [CatalogSearchEngine]. */
    val rest: String get() = restOf(annotation, publisher, docType, callNumber, invText, isbn)

    /** Лекият изглед на записа (за точкуването на резултатите с текст). */
    fun toHit(): CatalogIndexHit = CatalogIndexHit(
        ord = ord, inv = book.inv, title = title, author = author, keywords = keywords, annotation = annotation,
        publisher = publisher, docType = docType, callNumber = callNumber, invText = invText, isbn = isbn,
        isbnDigits = isbnDigits, year = year, registeredOn = book.registeredOn, titleRank = titleRank, authorRank = authorRank,
        available = book.available,
    )

    companion object {
        internal fun restOf(annotation: String, publisher: String, docType: String, callNumber: String, invText: String, isbn: String): String =
            "$annotation $publisher $docType $callNumber $invText $isbn"
    }
}

/**
 * Лекият изглед на запис от индекса — само каквото трябва за точкуването и подреждането
 * на резултатите с текст ([CatalogIndexColumns.HIT]): нормализираните полета, ранговете,
 * годината и датата на постъпване. Самите книги (заглавие, корица, анотация…) се четат
 * само за показаната страница ([CatalogIndexStore.booksAt]) — не за всички кандидати.
 */
data class CatalogIndexHit(
    val ord: Int,
    val inv: Long,
    val title: String,
    val author: String,
    val keywords: String,
    val annotation: String,
    val publisher: String,
    val docType: String,
    val callNumber: String,
    val invText: String,
    val isbn: String,
    val isbnDigits: String,
    val year: Int?,
    val registeredOn: String,
    val titleRank: Int,
    val authorRank: Int,
    /** Наличен ли е екземплярът — за броя на рафта в списъка по заглавия. */
    val available: Boolean = false,
) {
    val rest: String get() = CatalogIndexRow.restOf(annotation, publisher, docType, callNumber, invText, isbn)
}

/** Имената на таблиците и колоните — едни и същи за Room и за SQL заявките. */
object CatalogIndexColumns {
    const val TABLE = "catalog_books"
    const val FTS_TABLE = "catalog_fts"
    const val STATE_TABLE = "catalog_index_state"

    const val TITLE = "n_title"
    const val AUTHOR = "n_author"
    const val KEYWORDS = "n_keywords"
    const val ANNOTATION = "n_annotation"
    const val PUBLISHER = "n_publisher"
    const val DOC_TYPE = "n_doc_type"
    const val CALL_NUMBER = "n_call_number"
    const val INV = "n_inv"
    const val ISBN = "n_isbn"

    /** Колоните на FTS таблицата (в този ред) — всички текстови полета, в които търси „Всички“. */
    val FTS = listOf(TITLE, AUTHOR, KEYWORDS, ANNOTATION, PUBLISHER, DOC_TYPE, CALL_NUMBER, INV, ISBN)

    /** Колоните, нужни за списък без текст за търсене (показване, филтри, подреждане). */
    val LIST = listOf(
        "ord", "inv", "author", "title", "subtitle", "city", "publisher", "year", "doc_type", "language", "udc",
        "call_number", "department", "cover_url", "available", "registered_on", "isbn", "year_num", "udc_section",
        "title_rank", "author_rank",
    )

    /** Колоните, които списъкът без текст не чете — връщат се празни (анотацията и нормализираните полета са най-обемни). */
    val LIST_BLANK = listOf("keywords", "annotation", "isbn_digits") + FTS

    /** Изборът на колоните за списък от таблицата с псевдоним `b` (нечетените — празни). */
    val LIST_SELECT: String = LIST.joinToString(", ") { "b.$it" } + LIST_BLANK.joinToString("") { ", '' AS $it" }

    /**
     * Колоните за точкуването на резултатите с текст ([CatalogIndexHit]) — без самата книга:
     * при „а*“ в 10 пъти по-голям каталог ≈ 3 пъти по-бързо от `b.*` (11 000 записа).
     */
    val HIT = listOf("ord", "inv", "registered_on", "year_num", "title_rank", "author_rank", "isbn_digits", "available") + FTS

    val HIT_SELECT: String = HIT.joinToString(", ") { "b.$it" }
}

object CatalogIndexRows {
    /** Записите за индекса — в реда на каталога, с рангове за българско азбучно подреждане. */
    fun build(snapshot: CatalogSnapshot): List<CatalogIndexRow> {
        val books = snapshot.books
        val (titleRanks, authorRanks) = CatalogMatcher.ranks(books)
        return books.mapIndexed { i, b ->
            CatalogIndexRow(
                ord = i,
                book = b,
                title = normalizedTitle(b),
                author = TextNormalizer.normalize(b.author),
                keywords = TextNormalizer.normalize(b.keywords),
                annotation = TextNormalizer.normalize(b.annotation),
                publisher = TextNormalizer.normalize(b.publisher),
                docType = TextNormalizer.normalize(b.docType),
                callNumber = b.callNumber.lowercase(),
                invText = b.inv.toString(),
                isbn = b.isbn,
                isbnDigits = TextNormalizer.digits(b.isbn),
                year = b.yearNumber,
                udcSection = b.udcSection,
                titleRank = titleRanks[i],
                authorRank = authorRanks[i],
            )
        }
    }

    internal fun normalizedTitle(b: CatalogBook): String = TextNormalizer.normalize(b.title + " " + b.subtitle)

    /** „Останалите“ полета на книга (за индекса в паметта). */
    internal fun rest(b: CatalogBook): String = CatalogIndexRow.restOf(
        TextNormalizer.normalize(b.annotation),
        TextNormalizer.normalize(b.publisher),
        TextNormalizer.normalize(b.docType),
        b.callNumber.lowercase(), b.inv.toString(), b.isbn,
    )
}

/** Какво съдържа индексът: за кой каталог (хеш) е, датата му и възможните филтри. */
@Serializable
data class CatalogIndexState(
    /** Хешът на каталога (като в метаданните на [org.chyavorec.data.repository.CatalogRepository]). */
    val hash: String,
    val generatedOn: String,
    val count: Int,
    val facets: CatalogFacets,
    /** Наличните книги по раздели на УДК ([ReadingRecommender.availableBySection]); празно — индекс от по-стара версия. */
    val availableBySection: Map<Int, Int> = emptyMap(),
) {
    fun toJson(): String = json.encodeToString(serializer(), this)

    companion object {
        private val json = Json { ignoreUnknownKeys = true }
        fun fromJson(text: String): CatalogIndexState? = runCatching { json.decodeFromString(serializer(), text) }.getOrNull()
    }
}

/**
 * Съдържанието на индекса е изгубено (напр. повредената база е създадена наново — празна)
 * и още не е попълнено отново. Справките не връщат празен резултат като верен: хвърлят това,
 * за да мине търсенето през индекса в паметта, а хранилището на каталога — да попълни индекса.
 */
class CatalogIndexLostException(cause: Throwable? = null) :
    RuntimeException("Индексът на каталога е изгубен и се попълва отново", cause)

/**
 * Пълнотекстовият индекс на каталога (в приложението — Room с FTS4). Заявките идват
 * готови ([CatalogIndexQuery.sql]/[CatalogIndexQuery.args]); точното съвпадение и
 * точкуването се правят след това в Kotlin ([FtsCatalogSearcher]).
 *
 * Ако хранилището само изхвърли съдържанието си (повредена база, създадена наново),
 * [state] е `null`, а справките (всичко освен [state], [replace] и [clear]) хвърлят
 * [CatalogIndexLostException], докато индексът не се попълни ([replace]) или изчисти ([clear]).
 */
interface CatalogIndexStore {
    /** Състоянието на индекса или `null`, ако е празен. */
    suspend fun state(): CatalogIndexState?

    /**
     * Заменя цялото съдържание с [rows] — в една транзакция (или изобщо не): през това
     * време четящите виждат стария индекс, след нея — новия, никога празен или наполовина.
     */
    suspend fun replace(state: CatalogIndexState, rows: List<CatalogIndexRow>)

    /** Изпразва индекса („Изчисти кеша“) — после [state] е `null`, докато не се попълни наново. */
    suspend fun clear()

    /** Записите по заявката, в реда на каталога (или по [CatalogIndexQuery.sort]). */
    suspend fun rows(query: CatalogIndexQuery): List<CatalogIndexRow>

    /**
     * Лекият изглед на записите по заявката ([CatalogIndexQuery.hitSql]) — за точкуването на
     * резултатите с текст, без да се четат всички книги.
     */
    suspend fun hits(query: CatalogIndexQuery): List<CatalogIndexHit>

    /** Книгите на тези места в каталога ([CatalogIndexRow.ord]) — в подадения ред (липсващите се пропускат). */
    suspend fun booksAt(ords: List<Int>): List<CatalogBook>

    /** Колко записа отговарят на заявката (без [CatalogIndexQuery.limit]/[CatalogIndexQuery.offset]). */
    suspend fun count(query: CatalogIndexQuery): Int

    /** Страница заглавия по заявката ([CatalogIndexQuery.titleSql]) — екземплярите на едно заглавие са един ред. */
    suspend fun titles(query: CatalogIndexQuery): List<CatalogTitle>

    /** Броят на заглавията и на екземплярите в тях ([CatalogIndexQuery.titleCountSql]): `titles to copies`. */
    suspend fun titleCount(query: CatalogIndexQuery): Pair<Int, Int>

    /** Началото на заглавието (или автора) на всяко заглавие, подредени ([CatalogIndexQuery.headSql]). */
    suspend fun heads(query: CatalogIndexQuery, byAuthor: Boolean): List<String>

    // Справки за отделни книги (по индексирани колони) — всички в реда на каталога.

    /** Книгата с инвентарния номер (при повторение — последната, като в индекса в паметта). */
    suspend fun book(inv: Long): CatalogBook?

    /** Книгите с тези инвентарни номера. */
    suspend fun books(invs: Collection<Long>): List<CatalogBook>

    /** Книгите с точно това заглавие и автор (екземплярите на едно заглавие). */
    suspend fun byTitleAndAuthor(title: String, author: String): List<CatalogBook>

    /** Книгите с точно този автор. */
    suspend fun byAuthor(author: String): List<CatalogBook>

    /** Книгите, чийто ISBN (само цифрите) е някой от [isbnDigits]. */
    suspend fun byIsbn(isbnDigits: Collection<String>): List<CatalogBook>

    /** Различните автори (по първата им поява в каталога) с нормализирания им вид. */
    suspend fun authors(): List<Pair<String, String>>

    /**
     * Наличните книги, които могат да получат точки при препоръките: от разделите на УДК
     * [udcSections] или с някоя от думите [authorWords] в нормализирания автор
     * (`null` — всички налични). Само колоните за списъка ([CatalogIndexColumns.LIST_SELECT]):
     * анотацията и ключовите думи не трябват за точкуването и полицата „За теб“.
     */
    suspend fun recommendationCandidates(udcSections: Set<Int>, authorWords: Set<String>?): List<CatalogBook>
}

/**
 * Заявка към индекса: FTS съвпадение ([matchTokens] — всяка дума като префикс, по
 * желание само в една колона), подниз ([contains] — за резервното търсене на части от
 * думи), ISBN/инвентарен номер и филтрите на [CatalogQuery]. Резултатът е в реда на
 * каталога — нужно за същото (стабилно) подреждане като в [CatalogSearchEngine].
 */
data class CatalogIndexQuery(
    val matchTokens: List<String> = emptyList(),
    /** FTS колона ([CatalogIndexColumns]) или `null` — във всички колони. */
    val matchColumn: String? = null,
    val contains: List<String> = emptyList(),
    /** Колоните, в които се търси всеки подниз от [contains] (слепени с интервал). */
    val containsColumns: List<String> = emptyList(),
    val isbnDigits: String? = null,
    val invDigits: String? = null,
    val docType: String? = null,
    val department: String? = null,
    val language: String? = null,
    val udcSection: Int? = null,
    val yearFrom: Int? = null,
    val yearTo: Int? = null,
    val onlyAvailable: Boolean = false,
    /**
     * Подреждането в самата база — само без текст за търсене (тогава няма точки и редът
     * зависи само от ранговете/годината/датата, както в [CatalogMatcher.sort]); `null` —
     * в реда на каталога. Позволява страница с LIMIT/OFFSET вместо целия резултат.
     */
    val sort: CatalogSort? = null,
    val limit: Int? = null,
    val offset: Int = 0,
) {
    /**
     * Без текст за търсене (само филтри): точките не се смятат, затова се четат само
     * колоните за списъка ([CatalogIndexColumns.LIST]), а останалите идват празни.
     * Екранът „Каталог“ без текст чете на страници ([sort] + [limit]/[offset], броят — с [countSql]).
     */
    val textless: Boolean get() = matchTokens.isEmpty() && contains.isEmpty() && isbnDigits == null && invDigits == null

    /** FTS4 MATCH изразът: всяка дума е фраза в кавички с `*` (префикс) — операторите са неактивни. */
    val match: String? get() = if (matchTokens.isEmpty()) null else matchTokens.joinToString(" ") { "\"$it*\"" }

    val sql: String
        get() = buildString {
            val c = CatalogIndexColumns
            append("SELECT ")
            append(if (textless) c.LIST_SELECT else "b.*")
            appendFromWhere()
            append(" ORDER BY ").append(orderBy)
            if (limit != null) append(" LIMIT ").append(limit).append(" OFFSET ").append(offset)
        }

    /** Като [sql], но само колоните за точкуването ([CatalogIndexColumns.HIT_SELECT]). */
    val hitSql: String
        get() = buildString {
            append("SELECT ").append(CatalogIndexColumns.HIT_SELECT)
            appendFromWhere()
            append(" ORDER BY ").append(orderBy)
            if (limit != null) append(" LIMIT ").append(limit).append(" OFFSET ").append(offset)
        }

    /** Броят на записите по заявката (със същите [args]). */
    val countSql: String
        get() = buildString {
            append("SELECT COUNT(*)")
            appendFromWhere()
        }

    /**
     * Страница от списъка по заглавия ([CatalogTitle]): екземплярите с еднакво заглавие + автор
     * (равни рангове) са една група, подредена по най-добре подредения си екземпляр — точно на
     * мястото, където би бил първият ѝ екземпляр в [sql] ([titleKeys]). Показва се наличният
     * екземпляр с най-малко [CatalogIndexRow.ord], иначе изобщо с най-малко (`pick`). Колоните на
     * книгата — само за списъка ([CatalogIndexColumns.LIST_SELECT]), плюс `copies` и `on_shelf`.
     * Една заявка (едно четене): групите и книгите са от едно и също съдържание на индекса.
     */
    val titleSql: String
        get() = buildString {
            val keys = titleKeys
            append("SELECT ").append(CatalogIndexColumns.LIST_SELECT).append(", g.copies AS copies, g.on_shelf AS on_shelf FROM (")
            append("SELECT MIN((1 - b.available) * ").append(ORD_SPAN).append(" + b.ord) % ").append(ORD_SPAN).append(" AS pick")
            append(", COUNT(*) AS copies, SUM(b.available) AS on_shelf")
            keys.forEachIndexed { i, (expr, _) -> append(", ").append(expr).append(" AS k").append(i) }
            appendFromWhere()
            append(TITLE_GROUP)
            append(" ORDER BY ").append(keyOrder(keys, ""))
            if (limit != null) append(" LIMIT ").append(limit).append(" OFFSET ").append(offset)
            append(") AS g JOIN ").append(CatalogIndexColumns.TABLE).append(" AS b ON b.ord = g.pick")
            append(" ORDER BY ").append(keyOrder(keys, "g."))
        }

    /** Броят на заглавията (`titles`) и на екземплярите в тях (`copies`) по заявката (без [limit]/[offset]). */
    val titleCountSql: String
        get() = buildString {
            append("SELECT COUNT(*) AS titles, COALESCE(SUM(n), 0) AS copies FROM (SELECT COUNT(*) AS n")
            appendFromWhere()
            append(TITLE_GROUP).append(")")
        }

    /**
     * Началото (до 2 знака, без водещите интервали) на заглавието — или на автора при [byAuthor] —
     * на всяко заглавие, в реда на [titleSql] (без [limit]): от него — буквите на азбучния показалец.
     */
    fun headSql(byAuthor: Boolean): String = buildString {
        val keys = titleKeys
        append("SELECT substr(ltrim(MIN(b.").append(if (byAuthor) "author" else "title").append(")), 1, 2) AS head")
        keys.forEachIndexed { i, (expr, _) -> append(", ").append(expr).append(" AS k").append(i) }
        appendFromWhere()
        append(TITLE_GROUP)
        append(" ORDER BY ").append(keyOrder(keys, ""))
    }

    /**
     * Ключовете на групата за реда на [titleSql]: всеки — агрегат, който дава мястото на най-добре
     * подредения екземпляр като в [orderBy] (с [CatalogIndexRow.ord] при равенство), и дали е низходящ.
     * Годините и „Най-нови“ — един съставен ключ (стойност, после мястото в каталога), иначе
     * MIN(ord) на цялата група би дал друг ред при равни години от различни екземпляри.
     */
    private val titleKeys: List<Pair<String, Boolean>>
        get() = when (sort) {
            null -> listOf("MIN(b.ord)" to false)
            CatalogSort.RELEVANCE, CatalogSort.TITLE -> listOf("MIN(b.title_rank)" to false, "MIN(b.ord)" to false)
            CatalogSort.AUTHOR -> listOf("MIN(b.author_rank)" to false, "MIN(b.title_rank)" to false, "MIN(b.ord)" to false)
            // Без година — накрая (0 при низходящ ред); при равни — по-малкото място в каталога.
            CatalogSort.YEAR_DESC -> listOf("MAX((COALESCE(b.year_num, -$YEAR_SHIFT) + $YEAR_SHIFT) * $ORD_SPAN + ${ORD_SPAN - 1} - b.ord)" to true)
            CatalogSort.YEAR_ASC -> listOf("MIN((COALESCE(b.year_num, $YEAR_SHIFT) + $YEAR_SHIFT) * $ORD_SPAN + b.ord)" to false)
            // Датата, после инв. № (низходящо), после мястото; char(1) — по-кратката дата е „по-стара“, както при сравнение на низове.
            CatalogSort.NEWEST ->
                listOf("MAX(b.registered_on || char(1) || printf('%020d', b.inv) || printf('%010d', ${ORD_SPAN - 1} - b.ord))" to true)
        }

    private fun keyOrder(keys: List<Pair<String, Boolean>>, prefix: String): String =
        keys.indices.joinToString(", ") { i -> prefix + "k" + i + if (keys[i].second) " DESC" else "" }

    /**
     * Редът като в [CatalogMatcher.sort] без текст (стабилно — при равенство редът в
     * каталога): RELEVANCE/TITLE — по заглавие; AUTHOR — автор, заглавие; годините — без
     * година накрая; NEWEST — дата на постъпване, после инвентарен номер (низходящо).
     */
    private val orderBy: String
        get() = when (sort) {
            null -> "b.ord"
            CatalogSort.RELEVANCE, CatalogSort.TITLE -> "b.title_rank, b.ord"
            CatalogSort.AUTHOR -> "b.author_rank, b.title_rank, b.ord"
            CatalogSort.YEAR_DESC -> "b.year_num IS NULL, b.year_num DESC, b.ord"
            CatalogSort.YEAR_ASC -> "b.year_num IS NULL, b.year_num, b.ord"
            CatalogSort.NEWEST -> "b.registered_on DESC, b.inv DESC, b.ord"
        }

    private fun StringBuilder.appendFromWhere() {
        val c = CatalogIndexColumns
        append(" FROM ").append(c.TABLE).append(" AS b")
        if (match != null) append(" JOIN ").append(c.FTS_TABLE).append(" ON ").append(c.FTS_TABLE).append(".rowid = b.ord")
        append(" WHERE 1")
        if (match != null) {
            append(" AND ").append(c.FTS_TABLE)
            if (matchColumn != null) append('.').append(matchColumn)
            append(" MATCH ?")
        }
        if (contains.isNotEmpty()) {
            val haystack = containsColumns.joinToString(" || ' ' || ") { "b.$it" }
            repeat(contains.size) { append(" AND instr(").append(haystack).append(", ?) > 0") }
        }
        if (isbnDigits != null) append(" AND instr(b.isbn_digits, ?) > 0")
        if (invDigits != null) append(" AND (b.").append(c.INV).append(" = ? OR substr(b.").append(c.INV).append(", 1, ?) = ?)")
        if (onlyAvailable) append(" AND b.available = 1")
        if (docType != null) append(" AND b.doc_type = ?")
        if (department != null) append(" AND b.department = ?")
        if (language != null) append(" AND b.language = ?")
        if (udcSection != null) append(" AND b.udc_section = ?")
        if (yearFrom != null) append(" AND b.year_num >= ?")
        if (yearTo != null) append(" AND b.year_num <= ?")
    }

    /** Стойностите за `?` в [sql] (в същия ред). */
    val args: List<Any>
        get() = buildList {
            match?.let { add(it) }
            addAll(contains)
            isbnDigits?.let { add(it) }
            invDigits?.let { add(it.trimStart('0')); add(it.length); add(it) }
            docType?.let { add(it) }
            department?.let { add(it) }
            language?.let { add(it) }
            udcSection?.let { add(it) }
            yearFrom?.let { add(it) }
            yearTo?.let { add(it) }
        }

    private companion object {
        /** Екземплярите на едно заглавие: равни рангове на заглавието и автора ([TitleGroups.key]). */
        const val TITLE_GROUP = " GROUP BY b.title_rank, b.author_rank"
        /** Над всяко [CatalogIndexRow.ord] (2^31) — за съставните ключове в [titleKeys] и `pick`. */
        const val ORD_SPAN = 2147483648L
        /** Отместването на годината в съставния ключ (годината е 0–9999; без година — най-малко/най-много). */
        const val YEAR_SHIFT = 1000000
    }
}

/** Превежда [CatalogQuery] в заявки към индекса. */
object CatalogIndexQueries {

    /**
     * Думата като безопасна FTS фраза: без кавички (така операторите AND/OR/NOT/NEAR,
     * `-`, `^`, `:` нямат действие). `null` — думата няма букви/цифри (празна фраза в
     * FTS4 не съвпада с нищо; такава дума се проверява само като подниз).
     */
    fun ftsToken(token: String): String? {
        val clean = token.replace("\"", "")
        return if (clean.any { it.isLetterOrDigit() }) clean else null
    }

    private fun filtered(q: CatalogQuery) = CatalogIndexQuery(
        docType = q.docType,
        department = q.department,
        language = q.language,
        udcSection = q.udcSection,
        yearFrom = q.yearFrom,
        yearTo = q.yearTo,
        onlyAvailable = q.onlyAvailable,
    )

    private fun ftsColumn(field: SearchField): String? = when (field) {
        SearchField.TITLE -> CatalogIndexColumns.TITLE
        SearchField.AUTHOR -> CatalogIndexColumns.AUTHOR
        SearchField.KEYWORD -> CatalogIndexColumns.KEYWORDS
        else -> null
    }

    /**
     * Основната заявка: кандидатите от FTS (думите като начало на дума). `null` — няма
     * как да има резултати (напр. ISBN с по-малко от 3 цифри).
     */
    fun search(q: CatalogQuery, tokens: List<String>, digits: String): CatalogIndexQuery? {
        val base = filtered(q)
        if (tokens.isEmpty()) return base
        return when (q.field) {
            SearchField.ISBN -> if (digits.length >= 3) base.copy(isbnDigits = digits) else null
            SearchField.INVENTORY -> if (digits.isNotEmpty()) base.copy(invDigits = digits) else null
            else -> {
                val fts = tokens.mapNotNull(::ftsToken)
                if (fts.isEmpty()) scan(q, tokens) else base.copy(matchTokens = fts, matchColumn = ftsColumn(q.field))
            }
        }
    }

    /**
     * Страница от списъка без текст за търсене (само филтрите), подредена в базата като
     * [CatalogMatcher.sort]. Броят на всички — със същата заявка ([CatalogIndexQuery.countSql]).
     */
    fun page(q: CatalogQuery, offset: Int, limit: Int): CatalogIndexQuery =
        filtered(q).copy(sort = q.sort, limit = limit, offset = offset)

    /** Целият списък без текст (само филтрите), подреден в базата — за броя и показалеца на заглавията. */
    fun all(q: CatalogQuery): CatalogIndexQuery = filtered(q).copy(sort = q.sort)

    /**
     * Най-малко знаци в поне една дума, за да се търси като подниз: пълното обхождане
     * на 9 колони струва 70–220 ms при 10 пъти по-голям каталог, а една буква по средата
     * на дума съвпада почти с всичко.
     */
    const val MIN_SCAN_TOKEN = 2

    /**
     * Резервната заявка — думите като подниз навсякъде в полето (както индекса в паметта);
     * ползва се, когато FTS не намери нищо (напр. търсене по средата на дума).
     * `null` — няма смисъл (ISBN/инв. № вече търсят подниз) или всички думи са по-къси от [MIN_SCAN_TOKEN].
     */
    fun scan(q: CatalogQuery, tokens: List<String>): CatalogIndexQuery? {
        if (tokens.none { it.length >= MIN_SCAN_TOKEN }) return null
        val columns = when (q.field) {
            SearchField.ISBN, SearchField.INVENTORY -> return null
            SearchField.ALL -> CatalogIndexColumns.FTS
            else -> listOf(ftsColumn(q.field)!!)
        }
        return filtered(q).copy(contains = tokens, containsColumns = columns)
    }

    /** Кандидатите за предложения (заглавия/автори), на страници. */
    fun suggestions(tokens: List<String>, offset: Int, limit: Int): CatalogIndexQuery? {
        val fts = tokens.mapNotNull(::ftsToken)
        if (fts.isEmpty()) return null
        return CatalogIndexQuery(matchTokens = fts, limit = limit, offset = offset)
    }
}
