package org.chyavorec.domain.occasion

import org.chyavorec.core.BgLatin
import org.chyavorec.core.OrthodoxEaster
import java.time.LocalDate
import java.util.Locale

/**
 * „Моите хора“ — имената, за които читателят иска известие в имен ден („Само за моите хора“).
 * Пазят се само на телефона. Съвпадението е точно, както в [ReaderNameDay]: без значение от
 * главни/малки букви, на кирилица или латиница; двойното име празнува и с всяка от частите си.
 */
object NoticePeople {
    /** Най-много имена в списъка. */
    const val MAX = 50

    /** Най-много знаци в едно име. */
    const val MAX_LENGTH = 30

    private val BG = Locale.forLanguageTag("bg")

    /** Само букви (които шрифтовете рисуват) и тире — едно малко име. */
    fun isAllowed(c: Char): Boolean = c == '-' || (c.isLetter() && GreetingCards.isAllowed(c))

    /** Написаното като име: „ стефан“ → „Стефан“; празно — `null`. */
    fun clean(raw: String): String? =
        raw.filter(::isAllowed).take(MAX_LENGTH).split('-').filter { it.isNotEmpty() }.joinToString("-")
            .takeIf { it.isNotEmpty() }?.let(ReaderNameDay::display)

    /** Списъкът с добавеното име; без промяна при повторение или пълен списък. */
    fun add(people: List<String>, raw: String): List<String> {
        val name = clean(raw) ?: return people
        if (people.size >= MAX || people.any { it.lowercase(BG) == name.lowercase(BG) }) return people
        return people + name
    }

    /** Прочетеното от диска — изчистено, без повторения, най-много [MAX]. */
    fun sanitize(people: List<String>): List<String> = people.fold(emptyList(), ::add)

    /** Кои от [people] празнуват в [day] — в реда на списъка. */
    fun celebrating(people: List<String>, day: NameDay): List<String> {
        if (people.isEmpty()) return emptyList()
        val keys = day.all.flatMapTo(HashSet(), ::calendarKeys)
        return people.filter { person -> readerKeys(person).any { it in keys } }
    }

    /**
     * Следващите имени дни на [name] от [from] нататък (най-близкият пръв; едно име може да
     * празнува повече от веднъж). Празно — името няма ден в календара.
     */
    fun upcoming(name: String, from: LocalDate): List<Upcoming> {
        val keys = readerKeys(clean(name) ?: return emptyList())
        fun matches(day: NameDay) = day.all.any { n -> calendarKeys(n).any { it in keys } }
        val fixed = NameDays.FIXED.filterValues(::matches).map { (md, day) ->
            val thisYear = md.atYear(from.year)
            Upcoming(if (thisYear.isBefore(from)) md.atYear(from.year + 1) else thisYear, day)
        }
        val movable = NameDays.MOVABLE.filterValues(::matches).map { (offset, day) ->
            val date = (from.year - 1..from.year + 1).map { OrthodoxEaster.of(it).plusDays(offset.toLong()) }.first { !it.isBefore(from) }
            Upcoming(date, day)
        }
        return (fixed + movable).sortedBy { it.date }.distinctBy { it.date }
    }

    data class Upcoming(val date: LocalDate, val day: NameDay)

    /** Както [ReaderNameDay.same]: името от календара — на кирилица и на латиница. */
    private fun calendarKeys(name: String): List<String> = listOf(name.lowercase(BG), BgLatin.of(name).lowercase(Locale.ROOT))

    private fun readerKeys(name: String): Set<String> =
        (listOf(name) + name.split('-')).filter { it.isNotEmpty() }.mapTo(HashSet()) { it.lowercase(BG) }
}
