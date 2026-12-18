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

    /** 1 март — мартеница с Пижо и Пенда (Баба Марта). */
    MARTENITSA,

    /** Великден (православен, [OrthodoxEaster]) — червено яйце. */
    EASTER_EGG,

    /** 24 май — книга и буквите. */
    LETTERS,

    /** 25 декември — коледна звезда. */
    CHRISTMAS_STAR,

    /** 3 март — развят трикольор. */
    LIBERATION,

    /** 6 май, Гергьовден — зелен венец и люлка. */
    GERGYOVDEN,

    /** 24 юни, Еньовден — китка билки. */
    ENYOVDEN,

    /** 1 ноември, Ден на народните будители — свещ и перо. */
    ENLIGHTENERS,

    /** 6 декември, Никулден — рибка. */
    NIKULDEN,
}

object FestiveDays {
    /**
     * Анимацията за [date] или `null` в обикновен ден (вкл. Велики понеделник и 26 декември).
     * Великден е пръв: може да се падне на 6 май — тогава поздравът и орнаментът са великденските.
     */
    fun of(date: LocalDate): FestiveDay? {
        if (date == OrthodoxEaster.of(date.year)) return FestiveDay.EASTER_EGG
        val d = date.dayOfMonth
        return when (date.month) {
            Month.JANUARY -> FestiveDay.SURVACHKA.takeIf { d == 1 }
            Month.MARCH -> when (d) {
                1 -> FestiveDay.MARTENITSA
                3 -> FestiveDay.LIBERATION
                else -> null
            }
            Month.MAY -> when (d) {
                6 -> FestiveDay.GERGYOVDEN
                24 -> FestiveDay.LETTERS
                else -> null
            }
            Month.JUNE -> FestiveDay.ENYOVDEN.takeIf { d == 24 }
            Month.NOVEMBER -> FestiveDay.ENLIGHTENERS.takeIf { d == 1 }
            Month.DECEMBER -> when (d) {
                6 -> FestiveDay.NIKULDEN
                25 -> FestiveDay.CHRISTMAS_STAR
                else -> null
            }
            else -> null
        }
    }
}
