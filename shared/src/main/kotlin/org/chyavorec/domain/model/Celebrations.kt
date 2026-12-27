package org.chyavorec.domain.model

/**
 * Постиженията, които се празнуват с конфети — ВСЯКО ВЕДНЪЖ (ключовете на отпразнуваните се пазят
 * на телефона): кръглите числа прочетени книги, първата книга в „Искам да прочета“ и краят на
 * „Моята читателска година“ за всяка година. По същия начин веднъж се отваря и голямата книга в каталога.
 */
object Celebrations {
    /** Кръглите числа прочетени (върнати) книги. */
    val READ_MILESTONES = listOf(10, 25, 50, 100, 250, 500)

    const val FIRST_WANT = "want:first"

    /** Голямата „Жива книга“ при първото отваряне на каталога. */
    const val FIRST_CATALOGUE = "catalogue:first"

    /** На телефона, не на читателя: остават и след изход. */
    val DEVICE_KEYS = setOf(FIRST_WANT, FIRST_CATALOGUE)

    fun readKey(milestone: Int): String = "read:$milestone"

    fun yearKey(year: Int): String = "year:$year"

    /**
     * Прочетените книги в историята: върнатите заемания, всяка книга веднъж (препрочетената —
     * пак една; ключът е като в „Читателския дневник“ — заглавие и автор).
     */
    fun readBooks(history: List<HistoryItem>): Int =
        history.asSequence().filter { it.dateIn != null }.map { ReadingDiary.bookKey(it.title, it.author) }.distinct().count()

    /**
     * Какво да се отпразнува при [count] прочетени книги, когато вече са отпразнувани [celebrated]:
     * най-голямото достигнато кръгло число, ако още не е — и всички по-малки се отбелязват заедно с
     * него (читател със 70 книги вижда „50“ веднъж, после — чак „100“). [Claim.keys] — какво да се
     * запише (и когато няма нищо за празнуване, за да не изскочи по-малко число по-късно).
     */
    fun readMilestone(count: Int, celebrated: Set<String>): Claim {
        val reached = READ_MILESTONES.filter { it <= count }
        val top = reached.lastOrNull() ?: return Claim(null, emptySet())
        val keys = reached.map(::readKey).toSet()
        return Claim(top.takeIf { readKey(it) !in celebrated }, keys - celebrated)
    }

    /**
     * Първата книга в „Искам да прочета“: само ако след добавянето списъкът има точно една книга и
     * това още не е отпразнувано. Добавена втора (или по-нататъшна) книга също отбелязва ключа —
     * изпразнен и напълнен наново списък не празнува пак.
     */
    fun firstWant(countAfterAdd: Int, celebrated: Set<String>): Claim = when {
        countAfterAdd <= 0 || FIRST_WANT in celebrated -> Claim(null, emptySet())
        countAfterAdd == 1 -> Claim(1, setOf(FIRST_WANT))
        else -> Claim(null, setOf(FIRST_WANT))
    }

    /** Първото отваряне на каталога — веднъж на инсталация. */
    fun firstCatalogue(celebrated: Set<String>): Claim =
        if (FIRST_CATALOGUE in celebrated) Claim(null, emptySet()) else Claim(1, setOf(FIRST_CATALOGUE))

    /** Краят на „Моята година“ за [year] — веднъж за година. */
    fun yearEnd(year: Int, celebrated: Set<String>): Claim =
        if (yearKey(year) in celebrated) Claim(null, emptySet()) else Claim(year, setOf(yearKey(year)))

    /** Резултатът: [value] — какво се празнува (`null` — нищо), [keys] — новите ключове за запис. */
    data class Claim(val value: Int?, val keys: Set<String>) {
        val celebrate: Boolean get() = value != null
    }
}
