package org.chyavorec.domain.occasion

import org.chyavorec.core.OrthodoxEaster
import java.time.LocalDate
import java.time.Month

/**
 * Малката празнична анимация до поздрава на „Начало“ — САМО в самия ден (не в периода на
 * украсата: мартеницата като орнамент стои през целия март, а анимацията — само на 1 март).
 */
enum class FestiveDay {
    /** 1 януари — сурвачка. */
    SURVACHKA,

    /** 1 март — мартеница (Баба Марта). */
    MARTENITSA,

    /** Великден (православен, [OrthodoxEaster]) — червено яйце. */
    EASTER_EGG,

    /** 24 май — книга и буквите. */
    LETTERS,

    /** 25 декември — коледна звезда. */
    CHRISTMAS_STAR,
}

object FestiveDays {
    /** Анимацията за [date] или `null` в обикновен ден (вкл. Велики понеделник и 26 декември). */
    fun of(date: LocalDate): FestiveDay? = when {
        date.month == Month.JANUARY && date.dayOfMonth == 1 -> FestiveDay.SURVACHKA
        date.month == Month.MARCH && date.dayOfMonth == 1 -> FestiveDay.MARTENITSA
        date.month == Month.MAY && date.dayOfMonth == 24 -> FestiveDay.LETTERS
        date.month == Month.DECEMBER && date.dayOfMonth == 25 -> FestiveDay.CHRISTMAS_STAR
        date == OrthodoxEaster.of(date.year) -> FestiveDay.EASTER_EGG
        else -> null
    }
}
