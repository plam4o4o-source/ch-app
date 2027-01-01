package org.chyavorec.domain.occasion

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Кога излиза сутрешното известие ([DayNotice]): в 8:00 по часовника на телефона, само в ден с
 * повод. Планира се единствено следващият такъв ден. Изпуснато (изключен телефон, спряно
 * приложение) се наваксва същия ден до 20:00; вчерашно — не. За един ден — никога два пъти.
 */
object DayNoticePlan {
    val AT: LocalTime = LocalTime.of(8, 0)

    /** Най-рано: алармата може да излезе до час преди [AT], заедно с чужда. */
    private val EARLIEST: LocalTime = AT.minusHours(1)
    val CATCH_UP_UNTIL: LocalTime = LocalTime.of(20, 0)

    /** Колко напред се търси ден с повод — над година (подвижните празници се местят). */
    const val HORIZON_DAYS = 400L

    /** Колко от показаните дати се помнят — стига и при връщане на часовника назад. */
    const val MAX_SHOWN = 10

    fun instantOf(date: LocalDate, zone: ZoneId): Instant = date.atTime(AT).atZone(zone).toInstant()

    /** Следващият ден с повод, чиито 8:00 още предстоят; [shown] — вече известените дати. */
    fun next(now: Instant, zone: ZoneId, shown: Set<LocalDate>, has: (LocalDate) -> Boolean): LocalDate? {
        val today = now.atZone(zone).toLocalDate()
        val first = if (now.isBefore(instantOf(today, zone))) today else today.plusDays(1)
        return (0 until HORIZON_DAYS).asSequence().map(first::plusDays).firstOrNull { it !in shown && has(it) }
    }

    /**
     * Дължи ли се известие в момента: между 8:00 и 20:00 в ден с повод, още непоказано, и само ако
     * вече е било планирано ([planned]). Така току-що включените известия (нова инсталация,
     * разрешение следобед) не изскачат веднага за отминалата сутрин. [early] — и в последния час преди 8:00:
     * втора аларма за деня няма да има.
     */
    fun due(
        now: Instant, zone: ZoneId, planned: LocalDate?, shown: Set<LocalDate>, has: (LocalDate) -> Boolean, early: Boolean = false,
    ): LocalDate? {
        val local = now.atZone(zone)
        val today = local.toLocalDate()
        if (planned == null || planned.isAfter(today) || today in shown) return null
        if (local.toLocalTime().isBefore(if (early) EARLIEST else AT) || !local.toLocalTime().isBefore(CATCH_UP_UNTIL)) return null
        return today.takeIf(has)
    }

    /** Колко (ms) остава до края на деня — толкова стои известието. */
    fun millisLeft(now: Instant, zone: ZoneId): Long {
        val midnight = now.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant()
        return Duration.between(now, midnight).toMillis().coerceAtLeast(1L)
    }

    /** Датата в запомнените — последна по ред; най-отдавна показаните отпадат. */
    fun remember(shown: Set<LocalDate>, date: LocalDate): Set<LocalDate> = (shown - date + date).toList().takeLast(MAX_SHOWN).toSet()
}
