package org.chyavorec.domain.occasion

import java.time.LocalDate

/**
 * Рожденият ден на читалището: веднъж в годината, в деня на основаването, „Начало“ показва
 * поздрав (с броя на годините) и анимацията „1922“ с перо и свещ.
 *
 * Датата е от историята на читалището (сайтът, „Лента на времето“, „За приложението“):
 * възстановено и официално учредено на 17 декември 1922 г. `null` би изключило поздрава.
 */
object ChitalishteBirthday {
    /** Денят на основаването. */
    val FOUNDED: LocalDate? = LocalDate.of(1922, 12, 17)

    /** Ключът на повода (`occ_chitalishte_birthday_*` в приложението). */
    const val ID = "chitalishte_birthday"

    /** Колко години навършва читалището на [date] — само в самия ден (иначе `null`). */
    fun yearsOn(date: LocalDate): Int? {
        val founded = FOUNDED ?: return null
        if (date.monthValue != founded.monthValue || date.dayOfMonth != founded.dayOfMonth) return null
        return (date.year - founded.year).takeIf { it > 0 }
    }
}
