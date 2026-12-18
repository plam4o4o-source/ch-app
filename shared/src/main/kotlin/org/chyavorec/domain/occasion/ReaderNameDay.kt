package org.chyavorec.domain.occasion

import org.chyavorec.core.BgLatin
import org.chyavorec.domain.model.Celebrations
import java.time.LocalDate
import java.util.Locale

/**
 * Именният ден на влезлия читател — „Честит имен ден, <Име>!“ в „Моето“. Данните са същите като
 * за реда „Имен ден: …“ на „Начало“ ([NameDays.on]); съвпадението е само точно (без значение от
 * главни/малки букви, на кирилица или на латиница по [BgLatin]) — с някое от ВСИЧКИ имена за деня
 * ([NameDay.all]), т.е. вариантите са тези, които календарът дава (на Коледа — и Христо, и
 * Христина, и Ицо). Без догадки отвъд това: „Христиан“ не е „Христо“.
 */
object ReaderNameDay {
    private val BG = Locale.forLanguageTag("bg")

    /**
     * Малкото име от пълното име в профила: първата дума; при „Фамилия, Име“ — първата дума след
     * запетаята. `null` — няма име.
     */
    fun firstName(fullName: String?): String? {
        val s = fullName?.trim().orEmpty()
        if (s.isEmpty()) return null
        val given = if (',' in s) s.substringAfter(',').trim() else s
        return given.split(Regex("\\s+")).firstOrNull()?.trim(',', '.', ';')?.takeIf { it.isNotEmpty() }
    }

    /**
     * Името за поздрава, ако читателят с [fullName] има имен ден на [date]; иначе `null`.
     * Двойното име („Анна-Мария“) празнува и с всяка от частите си.
     */
    fun match(fullName: String?, date: LocalDate): String? {
        val first = firstName(fullName) ?: return null
        val day = NameDays.on(date) ?: return null
        val parts = (listOf(first) + first.split('-')).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val hit = day.all.any { name -> parts.any { same(name, it) } }
        return if (hit) display(first) else null
    }

    /** Името от календара ([calendar], на кирилица) и написаното от читателя — едно и също ли са. */
    internal fun same(calendar: String, reader: String): Boolean {
        val r = reader.lowercase(BG)
        return calendar.lowercase(BG) == r || BgLatin.of(calendar).lowercase(Locale.ROOT) == r
    }

    /** „ИВАН“, „иван“ → „Иван“; „анна-мария“ → „Анна-Мария“. */
    internal fun display(name: String): String = name.split('-').joinToString("-") { part ->
        part.lowercase(BG).replaceFirstChar { it.titlecase(BG) }
    }

    /** Ключът в отпразнуваните ([Celebrations]): именният ден на тази дата — веднъж. */
    fun key(date: LocalDate): String = "nameday:$date"

    /** Букетът се разтваря веднъж за именния ден (в тази година); после поздравът стои спокоен. */
    fun claim(date: LocalDate, celebrated: Set<String>): Celebrations.Claim =
        if (key(date) in celebrated) Celebrations.Claim(null, emptySet()) else Celebrations.Claim(date.year, setOf(key(date)))
}
