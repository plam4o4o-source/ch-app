package org.chyavorec.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.chyavorec.TestUtil
import org.chyavorec.data.catalog.CatalogIndexQueries
import org.chyavorec.data.catalog.CatalogIndexRows
import org.chyavorec.data.catalog.CatalogIndexState
import org.chyavorec.data.catalog.CatalogLetter
import org.chyavorec.data.catalog.CatalogSearchEngine
import org.chyavorec.data.catalog.CatalogSearcher
import org.chyavorec.data.catalog.CatalogTitles
import org.chyavorec.data.catalog.EngineCatalogSearcher
import org.chyavorec.data.catalog.FtsCatalogSearcher
import org.chyavorec.data.catalog.KatalogParser
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.CatalogQuery
import org.chyavorec.domain.model.CatalogSnapshot
import org.chyavorec.domain.model.CatalogSort
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Списъкът на „Каталог“ по заглавия: екземплярите с еднакво заглавие + автор са един ред на
 * мястото на първия си екземпляр — еднакво в паметта, през индекса и на страници; азбучният
 * показалец дава първото място на всяка буква.
 */
class CatalogTitlesTest {
    private fun copy(inv: Long, title: String, author: String, year: String, available: Boolean, registeredOn: String = "") =
        CatalogBook(inv, author, title, year = year, docType = "книга", language = "български", udc = "886.7", available = available, registeredOn = registeredOn)

    private val extra = listOf(
        copy(9001, "Козият рог", "Хайтов, Николай", "1985", available = false, registeredOn = "2001-01-01"),
        copy(9002, "Кладенецът", "Вазов, Иван", "1998", available = true),
        copy(9003, "Козият рог", "Хайтов, Николай", "2005", available = true, registeredOn = "2020-02-02"),
        copy(9004, "Козият рог", "Хайтов, Николай", "1985", available = true, registeredOn = "2001-01-01"),
        copy(9005, "Козият рог", "Друг, Автор", "1990", available = true),
        copy(9006, "Крали Марко", "", "1967", available = false),
        copy(9007, "Крали Марко", "", "1967", available = false),
        copy(9008, "  Ябълка", "Ябълков, Я.", "", available = true),
        copy(9009, "„Ох…“", "Джиан, Филип", "2016", available = true),
    )
    private val sample = KatalogParser.parse(TestUtil.resource("katalog-sample.json"))
    private val snapshot = CatalogSnapshot("Б", "Яворец", "2026-09-19", extra + sample.books, emptyList())
    private val engine = CatalogSearchEngine(snapshot)
    private val memory = EngineCatalogSearcher(engine)
    private val store = FakeFtsIndexStore().apply {
        rows = CatalogIndexRows.build(snapshot)
        state = CatalogIndexState("h", snapshot.generatedOn, snapshot.books.size, CatalogSearchEngine.facetsOf(snapshot))
    }
    private val fts = FtsCatalogSearcher(store, store.state!!, fallback = { engine }, work = Dispatchers.Unconfined)

    private val queries = buildList {
        for (sort in CatalogSort.entries) for (text in listOf("", "рог", "козият", "марко", "вазов")) {
            add(CatalogQuery(text, sort = sort))
            add(CatalogQuery(text, sort = sort, onlyAvailable = true))
        }
    }

    /**
     * Очакваното: книгите от търсенето на същата търсачка (FTS намира думите като начало на дума —
     * може да е по-малко от търсенето в паметта), групирани по първата поява на (заглавие, автор).
     */
    private suspend fun expectedTitles(searcher: CatalogSearcher, q: CatalogQuery): List<Triple<Long, Int, Int>> {
        val books = searcher.search(q)
        val groups = LinkedHashMap<Pair<String, String>, MutableList<CatalogBook>>()
        books.forEach { groups.getOrPut(it.title to it.author) { mutableListOf() } += it }
        return groups.values.map { copies ->
            val pick = copies.filter { it.available }.ifEmpty { copies }.minBy { c -> snapshot.books.indexOfFirst { it.inv == c.inv } }
            Triple(pick.inv, copies.size, copies.count { it.available })
        }
    }

    @Test fun copiesOfOneTitleAreOneRowWithCounts() = runTest {
        val q = CatalogQuery(text = "козият", sort = CatalogSort.TITLE)
        val titles = fts.searchTitlesFirst(q, 40)
        // Две заглавия „Козият рог“ (различни автори); три екземпляра на Хайтов, два — на рафта.
        assertEquals(2, titles.total)
        assertEquals(4, titles.copies)
        val haitov = titles.titles.single { it.book.author == "Хайтов, Николай" }
        assertEquals(3, haitov.copies)
        assertEquals(2, haitov.onShelf)
        // Показаният екземпляр — първият наличен по реда в каталога (не 9001, който не е на рафта).
        assertEquals(9003L, haitov.book.inv)
        val krali = fts.searchTitlesFirst(CatalogQuery(text = "марко"), 40).titles.single { it.book.title == "Крали Марко" }
        assertEquals(2, krali.copies)
        assertEquals(0, krali.onShelf)
        assertEquals(9006L, krali.book.inv)
    }

    @Test fun indexAndMemoryGiveTheSameTitlesOnEveryPage() = runTest {
        for (q in queries) for (searcher in listOf(fts, memory)) {
            val expected = expectedTitles(searcher, q)
            for (page in listOf(1, 3, 40)) {
                val first = searcher.searchTitlesFirst(q, page)
                assertEquals(expected.size, first.total, "брой $q")
                assertEquals(expected.sumOf { it.second }, first.copies, "екземпляри $q")
                val all = first.titles.toMutableList()
                while (all.size < first.total) {
                    val more = searcher.searchTitlesMore(q, all.size, page)!!
                    assertTrue(more.isNotEmpty() && more.size <= page, "$q")
                    all += more
                }
                assertEquals(expected, all.map { Triple(it.book.inv, it.copies, it.onShelf) }, "$searcher $q / $page")
            }
        }
    }

    @Test fun textlessTitlesAreReadAsPagesFromTheIndex() = runTest {
        val q = CatalogQuery(sort = CatalogSort.AUTHOR)
        store.queries.clear()
        store.lookups.clear()
        fts.searchTitlesFirst(q, 5)
        fts.searchTitlesMore(q, 5, 5)
        // Само страници с LIMIT и един брой — без справки за отделни книги и без целия каталог.
        assertTrue(store.lookups.isEmpty(), "${store.lookups}")
        assertEquals(listOf(null, 5, 5), store.queries.map { it.limit })
    }

    @Test fun lettersGiveTheFirstPositionOfEachLetter() = runTest {
        for (sort in listOf(CatalogSort.RELEVANCE, CatalogSort.TITLE, CatalogSort.AUTHOR)) for (filter in listOf(false, true)) {
            val q = CatalogQuery(sort = sort, onlyAvailable = filter)
            val titles = memory.searchTitlesFirst(q, Int.MAX_VALUE).titles
            val byAuthor = sort == CatalogSort.AUTHOR
            val letters = fts.titleLetters(q)
            assertEquals(memory.titleLetters(q), letters, "$q")
            assertTrue(letters.isNotEmpty())
            for (l in letters) {
                assertEquals(l.letter, CatalogTitles.letterOf(CatalogTitles.head(titles[l.position].book, byAuthor)), "$q $l")
                assertTrue(titles.take(l.position).none { CatalogTitles.letterOf(CatalogTitles.head(it.book, byAuthor)) == l.letter }, "$q $l")
            }
            assertEquals(letters.map { it.letter }.distinct(), letters.map { it.letter })
        }
        // Без азбучна подредба или с текст — без показалец.
        assertTrue(fts.titleLetters(CatalogQuery(sort = CatalogSort.YEAR_DESC)).isEmpty())
        assertTrue(fts.titleLetters(CatalogQuery(text = "рог")).isEmpty())
    }

    @Test fun letterOfSkipsSpacesAndBucketsTheRest() {
        assertEquals('К', CatalogTitles.letterOf("козият рог"))
        assertEquals('Я', CatalogTitles.letterOf("  Ябълка"))
        assertEquals(CatalogTitles.OTHER, CatalogTitles.letterOf("„Ох…“"))
        assertEquals(CatalogTitles.OTHER, CatalogTitles.letterOf("12-те"))
        assertEquals(CatalogTitles.OTHER, CatalogTitles.letterOf("Sanktus"))
        assertNull(CatalogTitles.letterOf("   "))
        assertEquals(listOf(CatalogLetter('#', 0), CatalogLetter('А', 2), CatalogLetter('Б', 3)), CatalogTitles.letters(listOf("1", "", "Ал", "Бо", "Аз")))
    }

    @Test fun titleSqlHasOneArgumentPerPlaceholder() {
        for (sort in CatalogSort.entries) {
            val plan = CatalogIndexQueries.page(CatalogQuery(sort = sort, docType = "книга", yearFrom = 1900, onlyAvailable = true), 40, 40)
            for (sql in listOf(plan.titleSql, plan.titleCountSql, plan.headSql(false), plan.headSql(true)))
                assertEquals(sql.count { it == '?' }, plan.args.size, sql)
            assertTrue(plan.titleSql.contains("GROUP BY b.title_rank, b.author_rank") && plan.titleSql.contains("LIMIT 40 OFFSET 40"), plan.titleSql)
        }
    }
}
