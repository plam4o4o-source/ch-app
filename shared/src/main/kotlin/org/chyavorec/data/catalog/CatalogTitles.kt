package org.chyavorec.data.catalog

import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.CatalogQuery
import org.chyavorec.domain.model.CatalogSort

/**
 * Едно заглавие в списъка на каталога: всеки екземпляр е отделен запис в katalog.json, а
 * еднакво заглавие + автор е една книга (както в [CatalogSearcher.copiesOf]). [book] е
 * показаният екземпляр — първият наличен (по реда в каталога), иначе първият изобщо;
 * [copies] — колко екземпляра отговарят на заявката, [onShelf] — колко от тях са на рафта.
 */
data class CatalogTitle(
    val book: CatalogBook,
    val copies: Int = 1,
    val onShelf: Int = if (book.available) 1 else 0,
)

/**
 * Началото на заглавията по заявка: [titles] е префикс на всички (поне `min(limit, total)`),
 * [total] — броят на заглавията, [copies] — броят на всички екземпляри в тях.
 */
data class CatalogTitleResults(val titles: List<CatalogTitle>, val total: Int, val copies: Int)

/** Буква от азбучния показалец: първото заглавие с нея е на място [position] в списъка. */
data class CatalogLetter(val letter: Char, val position: Int)

object CatalogTitles {
    /** Буквите на показалеца в азбучен ред; [OTHER] — цифри, латиница, кавички и др. */
    const val ALPHABET = "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЬЮЯ"
    const val OTHER = '#'

    /**
     * Показалецът има смисъл само без текст за търсене и при азбучна подредба (по заглавие —
     * и „Най-подходящи“ без текст, която е същата — или по автор).
     */
    fun lettersApply(q: CatalogQuery): Boolean =
        q.text.isBlank() && (q.sort == CatalogSort.RELEVANCE || q.sort == CatalogSort.TITLE || q.sort == CatalogSort.AUTHOR)

    /** По автор ли се подреждат буквите на показалеца. */
    fun lettersByAuthor(q: CatalogQuery): Boolean = q.sort == CatalogSort.AUTHOR

    /** Буквата на заглавие/автор: първият знак (без интервалите) — буква от [ALPHABET], иначе [OTHER]; празно — `null`. */
    fun letterOf(head: String): Char? {
        val c = head.firstOrNull { !it.isWhitespace() } ?: return null
        val u = c.uppercaseChar()
        return if (u in ALPHABET) u else OTHER
    }

    /** Първото място на всяка буква в подредените [heads] (началото на заглавието или автора). */
    fun letters(heads: List<String>): List<CatalogLetter> {
        val out = ArrayList<CatalogLetter>()
        val seen = HashSet<Char>()
        heads.forEachIndexed { i, h -> letterOf(h)?.let { if (seen.add(it)) out += CatalogLetter(it, i) } }
        return out
    }

    /** Началото, по което се взима буквата на заглавието (и в SQL заявката — [CatalogIndexQuery.headSql]). */
    fun head(b: CatalogBook, byAuthor: Boolean): String = (if (byAuthor) b.author else b.title).trimStart()

    /**
     * Групира подредените книги по заглавие + автор (точно съвпадение — както [CatalogSearcher.copiesOf]):
     * мястото на заглавието е първата поява на екземпляр от него. За търсачки без рангове.
     */
    fun ofBooks(books: List<CatalogBook>): List<CatalogTitle> {
        val keys = HashMap<Pair<String, String>, Int>()
        val ids = LongArray(books.size) { i -> keys.getOrPut(books[i].title to books[i].author) { keys.size }.toLong() }
        val g = TitleGroups.group(books.size, { ids[it] }, { it }, { books[it].available })
        return List(g.size) { CatalogTitle(books[g.pick[it]], g.copies[it], g.onShelf[it]) }
    }
}

/**
 * Групите екземпляри в подредени резултати: [pick] — мястото на показания екземпляр във
 * входа, [copies] и [onShelf] — колко екземпляра и колко от тях на рафта. Групите са в реда
 * на първата си поява (най-добре подреденият екземпляр).
 */
internal class TitleGroups(val pick: IntArray, val copies: IntArray, val onShelf: IntArray) {
    val size: Int get() = pick.size

    companion object {
        /** Еднакво заглавие + автор: равни азбучни рангове (както групира и SQL заявката). */
        fun key(titleRank: Int, authorRank: Int): Long = (titleRank.toLong() shl 32) or (authorRank.toLong() and 0xFFFFFFFFL)

        /**
         * [n] подредени записа → групи по [key]. Показаният екземпляр е наличният с най-малко
         * място в каталога ([ord]), иначе изобщо с най-малко — същото правило като в SQL.
         */
        inline fun group(n: Int, key: (Int) -> Long, ord: (Int) -> Int, available: (Int) -> Boolean): TitleGroups {
            val index = HashMap<Long, Int>()
            val pick = IntArray(n)
            val copies = IntArray(n)
            val onShelf = IntArray(n)
            var size = 0
            for (i in 0 until n) {
                val g = index.getOrPut(key(i)) { size++ }
                val a = available(i)
                if (copies[g] == 0) {
                    pick[g] = i
                } else {
                    val p = pick[g]
                    val pa = available(p)
                    if ((a && !pa) || (a == pa && ord(i) < ord(p))) pick[g] = i
                }
                copies[g]++
                if (a) onShelf[g]++
            }
            return TitleGroups(pick.copyOf(size), copies.copyOf(size), onShelf.copyOf(size))
        }
    }
}
