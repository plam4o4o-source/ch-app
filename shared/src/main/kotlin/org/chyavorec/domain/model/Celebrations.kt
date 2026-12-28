package org.chyavorec.domain.model

import java.time.LocalDate

/**
 * Постиженията, които се празнуват с конфети — ВСЯКО ВЕДНЪЖ (ключовете на отпразнуваните се пазят
 * на телефона): кръглите числа прочетени книги, първата книга в „Искам да прочета“ и краят на
 * „Моята читателска година“ за всяка година. Оттук е и голямата книга в каталога — тя е веднъж на ден
 * ([dailyCatalogue]).
 */
object Celebrations {
    /** Кръглите числа прочетени (върнати) книги. */
    val READ_MILESTONES = listOf(10, 25, 50, 100, 250, 500)

    const val FIRST_WANT = "want:first"

    /** Старият ключ на голямата книга (1.2.64: веднъж на инсталация) — вече не решава и се маха при следващия запис. */
    const val FIRST_CATALOGUE = "catalogue:first"

    /** Денят, в който голямата книга в каталога вече е показана — пази се само последният. */
    private const val CATALOGUE_DAY = "catalogue:day:"

    fun catalogueDayKey(day: LocalDate): String = CATALOGUE_DAY + day

    /** На телефона, не на читателя: остават и след изход (списъкът „Искам да прочета“ и книгата за деня). */
    fun isDeviceKey(key: String): Boolean = key == FIRST_WANT || key.startsWith(CATALOGUE_DAY)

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

    /** Показана ли е вече голямата книга в каталога на [day]. */
    fun catalogueSeen(day: LocalDate, celebrated: Set<String>): Boolean = catalogueDayKey(day) in celebrated

    /**
     * Голямата книга в каталога — веднъж на ден: при първото обикновено отваряне за [day]. Предишният
     * ден (и старият ключ) се махат със същия запис — на телефона стои само една дата.
     */
    fun dailyCatalogue(day: LocalDate, celebrated: Set<String>): Claim =
        if (catalogueSeen(day, celebrated)) {
            Claim(null, emptySet())
        } else {
            Claim(1, setOf(catalogueDayKey(day)), drop = celebrated.filterTo(HashSet()) { it == FIRST_CATALOGUE || it.startsWith(CATALOGUE_DAY) })
        }

    /** Краят на „Моята година“ за [year] — веднъж за година. */
    fun yearEnd(year: Int, celebrated: Set<String>): Claim =
        if (yearKey(year) in celebrated) Claim(null, emptySet()) else Claim(year, setOf(yearKey(year)))

    /**
     * Резултатът: [value] — какво се празнува (`null` — нищо), [keys] — новите ключове за запис,
     * [drop] — записаните, които вече не трябват.
     */
    data class Claim(val value: Int?, val keys: Set<String>, val drop: Set<String> = emptySet()) {
        val celebrate: Boolean get() = value != null
    }
}
