package org.chyavorec.data.catalog

import org.chyavorec.core.Isbn
import org.chyavorec.core.TextNormalizer
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.CatalogFacets
import org.chyavorec.domain.model.CatalogHomeShelf
import org.chyavorec.domain.model.CatalogHomeSummary
import org.chyavorec.domain.model.CatalogQuery
import org.chyavorec.domain.model.CatalogSnapshot

/**
 * Търсене в каталога в паметта. Индексът (нормализираните полета) се изгражда
 * веднъж на снимка; при 15 000 записа едно търсене отнема няколко милисекунди.
 *
 * Памет: всяко поле се пази нормализирано само веднъж (заглавие, автор, ключови думи
 * и „останалото“ — без повторение в общ низ), а българското азбучно подреждане е
 * предварително изчислено като цели числа (ранг) вместо CollationKey на запис.
 */
class CatalogSearchEngine(val snapshot: CatalogSnapshot) {

    private class Indexed(
        val book: CatalogBook,
        val title: String,
        val author: String,
        val keywords: String,
        /** Анотация, издател, вид, сигнатура, инв. №, ISBN — нормализирани, без горните три. */
        val rest: String,
        val isbnDigits: String,
        /** Годината, разчетена веднъж. */
        val year: Int?,
        /** Място в азбучния ред (български) — равни заглавия/автори имат равен ранг. */
        val titleRank: Int,
        val authorRank: Int,
    )

    private val index: List<Indexed> = run {
        val books = snapshot.books
        val (titleRanks, authorRanks) = CatalogMatcher.ranks(books)
        books.mapIndexed { i, b ->
            Indexed(
                book = b,
                title = CatalogIndexRows.normalizedTitle(b),
                author = TextNormalizer.normalize(b.author),
                keywords = TextNormalizer.normalize(b.keywords),
                rest = CatalogIndexRows.rest(b),
                isbnDigits = TextNormalizer.digits(b.isbn),
                year = b.yearNumber,
                titleRank = titleRanks[i],
                authorRank = authorRanks[i],
            )
        }
    }

    private val byInv: Map<Long, CatalogBook> = snapshot.books.associateBy { it.inv }

    fun book(inv: Long): CatalogBook? = byInv[inv]

    /** Екземпляр по инвентарен номер (етикетът/баркодът на библиотеката). */
    fun findByInv(inv: Long): CatalogBook? = byInv[inv]

    /**
     * Книга по ISBN: нормализира тирета/интервали и търси и двете форми
     * (ISBN-10 ↔ ISBN-13). Наличните екземпляри са с предимство.
     */
    fun findByIsbn(raw: String?): CatalogBook? = preferAvailable(allByIsbn(raw))

    /** Всички екземпляри с този ISBN (за броя налични в резултата от сканиране). */
    fun allByIsbn(raw: String?): List<CatalogBook> {
        val wanted = isbnKeys(raw)
        if (wanted.isEmpty()) return emptyList()
        return index.filter { it.isbnDigits.isNotEmpty() && it.isbnDigits in wanted }.map { it.book }
    }

    /** Книгите с тези инвентарни номера (липсващите се пропускат). */
    fun books(invs: Collection<Long>): Map<Long, CatalogBook> = invs.mapNotNull { inv -> byInv[inv]?.let { inv to it } }.toMap()

    val facets: CatalogFacets by lazy { facetsOf(snapshot) }

    /**
     * Различните автори (в реда на каталога) с нормализирания им вид — за глобалното
     * търсене; изчислява се веднъж, при първа нужда.
     */
    val authorIndex: List<Pair<String, String>> by lazy {
        val seen = HashSet<String>()
        index.mapNotNull { item ->
            val a = item.book.author
            if (a.isBlank() || !seen.add(a)) null else a to item.author
        }
    }

    /** Различните автори, които съдържат всички [tokens], в реда на каталога. */
    fun authors(tokens: List<String>, limit: Int = 8): List<String> = matchingAuthors(authorIndex, tokens, limit)

    /** [check] се вика на всеки [CHECK_EVERY] записа — за прекъсване на остаряло търсене (нова заявка). */
    fun search(query: CatalogQuery, check: () -> Unit = {}): List<CatalogBook> = hits(query, check).map { index[it.ord].book }

    /**
     * Като [search], но по заглавия: екземплярите с еднакво заглавие + автор (равни рангове) са
     * едно заглавие на мястото на първия си екземпляр ([TitleGroups]).
     */
    fun searchTitles(query: CatalogQuery, check: () -> Unit = {}): List<CatalogTitle> {
        val hits = hits(query, check)
        val g = TitleGroups.group(hits.size, { TitleGroups.key(hits[it].titleRank, hits[it].authorRank) }, { hits[it].ord }, { hits[it].available })
        return List(g.size) { CatalogTitle(index[hits[g.pick[it]].ord].book, g.copies[it], g.onShelf[it]) }
    }

    private fun hits(query: CatalogQuery, check: () -> Unit): List<CatalogMatcher.Hit> {
        val tokens = TextNormalizer.tokens(query.text)
        val digits = TextNormalizer.digits(query.text)
        val hits = ArrayList<CatalogMatcher.Hit>()
        for ((i, item) in index.withIndex()) {
            if (i % CHECK_EVERY == 0) check()
            if (!CatalogMatcher.passesFilters(item.book, item.year, query)) continue
            val score = if (tokens.isEmpty()) 0
            else CatalogMatcher.score(item.title, item.author, item.keywords, item.rest, item.isbnDigits, item.book.inv, query.field, tokens, digits) ?: continue
            hits += CatalogMatcher.Hit(i, score, item.titleRank, item.authorRank, item.year, item.book.registeredOn, item.book.inv, item.book.available)
        }
        check()
        CatalogMatcher.sort(hits, query.sort, hasText = tokens.isNotEmpty())
        return hits
    }

    /** Предложения за автоматично допълване: заглавия и автори. */
    fun suggestions(prefix: String, limit: Int = 8): List<String> {
        val tokens = TextNormalizer.tokens(prefix)
        if (tokens.isEmpty()) return emptyList()
        val out = LinkedHashSet<String>()
        for (item in index) if (!addSuggestions(out, item.book, item.title, item.author, tokens, limit)) break
        return out.toList()
    }

    /** Нови постъпления — по дата на постъпване (ключ `d`). */
    fun newest(limit: Int): List<CatalogBook> = newest(snapshot.books, limit)

    fun shelfBooks(): List<Pair<String, List<CatalogBook>>> = shelfBooks(snapshot, byInv)

    fun byAuthor(author: String, excludeInv: Long, limit: Int = 10): List<CatalogBook> {
        if (author.isBlank()) return emptyList()
        return sameAuthor(snapshot.books.filter { it.author == author }, excludeInv, limit)
    }

    /** Другите екземпляри от същото заглавие (еднакво заглавие + автор). */
    fun copiesOf(book: CatalogBook): List<CatalogBook> =
        snapshot.books.filter { it.title == book.title && it.author == book.author && it.inv != book.inv }

    companion object {
        /** През колко записа търсенето проверява дали е отменено. */
        internal const val CHECK_EVERY = 512

        /** Брой нови постъпления на началния екран. */
        const val HOME_NEWEST = 12

        /** Формите на ISBN, по които се търси (само пълни — поне 10 знака). */
        internal fun isbnKeys(raw: String?): Set<String> = Isbn.candidates(raw).filterTo(LinkedHashSet()) { it.length >= 10 }

        /** Първият наличен екземпляр, иначе първият изобщо. */
        internal fun preferAvailable(hits: List<CatalogBook>): CatalogBook? = hits.firstOrNull { it.available } ?: hits.firstOrNull()

        /** От книгите на един автор (в реда на каталога): по едно заглавие, без [excludeInv]. */
        internal fun sameAuthor(books: List<CatalogBook>, excludeInv: Long, limit: Int): List<CatalogBook> =
            books.filter { it.inv != excludeInv }.distinctBy { it.title }.take(limit)

        /** Авторите (автор → нормализиран вид), чийто нормализиран вид съдържа всички [tokens]. */
        internal fun matchingAuthors(authors: List<Pair<String, String>>, tokens: List<String>, limit: Int): List<String> =
            authors.asSequence().filter { (_, normalized) -> tokens.all { normalized.contains(it) } }.map { it.first }.take(limit).toList()

        /**
         * Добавя автора и заглавието на книгата към предложенията, ако съдържат всички думи.
         * `false` — предложенията са вече [limit].
         */
        internal fun addSuggestions(out: LinkedHashSet<String>, book: CatalogBook, title: String, author: String, tokens: List<String>, limit: Int): Boolean {
            if (out.size >= limit) return false
            if (CatalogMatcher.matchAll(author, tokens) != null && book.author.isNotBlank()) out += book.author
            if (out.size >= limit) return false
            if (CatalogMatcher.matchAll(title, tokens) != null) out += book.title
            return out.size < limit
        }

        /** Възможните стойности за филтрите — от реалните данни. */
        fun facetsOf(snapshot: CatalogSnapshot): CatalogFacets {
            val years = snapshot.books.mapNotNull { it.yearNumber }.filter { it in 1500..2100 }
            return CatalogFacets(
                docTypes = snapshot.books.map { it.docType }.countedDistinct(),
                departments = snapshot.books.map { it.department }.countedDistinct(),
                languages = snapshot.books.map { it.language }.countedDistinct(),
                udcSections = snapshot.books.mapNotNull { it.udcSection }.distinct().sorted(),
                minYear = years.minOrNull(),
                maxYear = years.maxOrNull(),
            )
        }

        /** Най-често срещаните стойности първо. */
        private fun List<String>.countedDistinct(): List<String> =
            filter { it.isNotBlank() }.groupingBy { it }.eachCount().entries
                .sortedByDescending { it.value }.map { it.key }

        /**
         * Най-новите [limit] заглавия — по един (най-новия) екземпляр: всеки екземпляр е отделен
         * запис, а еднакво заглавие + автор е една книга (както в [copiesOf]).
         */
        fun newest(books: List<CatalogBook>, limit: Int): List<CatalogBook> =
            books.asSequence().filter { it.registeredOn.isNotBlank() }
                .sortedWith(compareByDescending<CatalogBook> { it.registeredOn }.thenByDescending { it.inv })
                .distinctBy { ReadingRecommender.titleKey(it.title, it.author) }
                .take(limit)
                .toList()

        fun shelfBooks(snapshot: CatalogSnapshot, byInv: Map<Long, CatalogBook> = snapshot.books.associateBy { it.inv }): List<Pair<String, List<CatalogBook>>> =
            snapshot.shelves.map { shelf -> shelf.name to shelf.invNumbers.mapNotNull { byInv[it] } }
                .filter { it.second.isNotEmpty() }

        /**
         * Обобщението за началния екран — без да се строи индексът за търсене. Книгите в него
         * са без анотацията и ключовите думи ([forShelf]): редовете показват само корица,
         * заглавие и автор, а книгата се отваря от каталога — обобщението се чете при всеки
         * старт, затова е колкото може по-малко.
         */
        fun homeSummary(snapshot: CatalogSnapshot): CatalogHomeSummary {
            val newest = newest(snapshot.books, HOME_NEWEST)
            // „За теб“ — без заглавията от „Нови книги“ (и без другите им екземпляри).
            val newestTitles = newest.mapTo(HashSet()) { ReadingRecommender.titleKey(it.title, it.author) }
            val onNewestRow = snapshot.books.filter { ReadingRecommender.titleKey(it.title, it.author) in newestTitles }.mapTo(HashSet()) { it.inv }
            return CatalogHomeSummary(
                count = snapshot.books.size,
                generatedOn = snapshot.generatedOn,
                newest = newest.map(::forShelf),
                shelves = shelfBooks(snapshot).map { (name, books) -> CatalogHomeShelf(name, books.map(::forShelf)) },
                // Подборът за „За теб“ — веднъж за каталога, не при всяко показване на началния екран.
                picks = ForYouPicks.popularAndNew(snapshot.books, skip = onNewestRow).map(::forShelf),
            )
        }

        /** Книгата за ред на началния екран: без най-обемните полета, които редът не показва. */
        internal fun forShelf(b: CatalogBook): CatalogBook =
            if (b.annotation.isEmpty() && b.keywords.isEmpty()) b else b.copy(annotation = "", keywords = "")
    }
}
