package org.chyavorec.domain.occasion

import java.time.LocalDate
import java.time.Month

/** Годишният сезон по месеци (метеорологичен: пролетта е март–май и т.н.). */
enum class YearSeason {
    /** Март–май — кокичета. */
    SPRING,

    /** Юни–август — слънчогледи. */
    SUMMER,

    /** Септември–ноември — яворови листа. */
    AUTUMN,

    /** Декември–февруари — снежинки. */
    WINTER,
}

/**
 * Сезонната сцена до името в заглавката на „Начало“ (вълна 34): малка рисунка, която се сменя
 * със сезона. Празничният орнамент ([DayDecor.ornament], вкл. анимацията в самия празник,
 * [FestiveDays]) е по-важен — в такъв ден сцена няма (двете не стоят една до друга), а в тих ден
 * (паметен, Разпети петък) — също не.
 */
object SeasonScenes {
    fun seasonOf(date: LocalDate): YearSeason = when (date.month) {
        Month.MARCH, Month.APRIL, Month.MAY -> YearSeason.SPRING
        Month.JUNE, Month.JULY, Month.AUGUST -> YearSeason.SUMMER
        Month.SEPTEMBER, Month.OCTOBER, Month.NOVEMBER -> YearSeason.AUTUMN
        else -> YearSeason.WINTER
    }

    /**
     * Сцената за заглавката: сезонът на [date] — или `null`, ако украсите са изключени
     * ([enabled]), денят е тих или има празничен орнамент.
     */
    fun headerScene(date: LocalDate, decor: DayDecor, enabled: Boolean): YearSeason? = when {
        !enabled || decor.quiet || decor.ornament != OccasionOrnament.NONE -> null
        else -> seasonOf(date)
    }
}
