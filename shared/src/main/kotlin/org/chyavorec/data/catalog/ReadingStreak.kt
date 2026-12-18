package org.chyavorec.data.catalog

import org.chyavorec.domain.model.HistoryItem
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

/**
 * Серията на четене: колко поредни седмици (от понеделник до неделя, по българско време) читателят
 * е върнал поне по една книга. Текущата седмица без върната книга още не прекъсва серията — тя
 * свършва с миналата седмица (читателят има време до неделя). Прекъсната серия е просто 0 —
 * приложението тогава не показва нищо (без „тъжни“ състояния).
 */
object ReadingStreak {
    /** Понеделникът на седмицата на [date]. */
    fun weekOf(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    /** Поредните седмици с върната книга към [today] (0 — няма жива серия). */
    fun weeks(history: List<HistoryItem>, today: LocalDate, zone: ZoneId = ReadingStats.SOFIA): Int {
        val weeks = history.asSequence()
            .mapNotNull { dayOf(it.dateIn, zone) }
            .filter { it <= today }
            .map(::weekOf)
            .toHashSet()
        val current = weekOf(today)
        var week = if (current in weeks) current else current.minusWeeks(1)
        var n = 0
        while (week in weeks) {
            n++
            week = week.minusWeeks(1)
        }
        return n
    }

    /**
     * Големината на пламъка в кандилото: 0 — няма серия; 1 — една седмица; 2 — 2–3; 3 — 4–7; 4 — от 8.
     */
    fun stage(weeks: Int): Int = when {
        weeks <= 0 -> 0
        weeks == 1 -> 1
        weeks <= 3 -> 2
        weeks <= 7 -> 3
        else -> 4
    }

    /** Най-голямата степен на [stage]. */
    const val MAX_STAGE = 4

    /**
     * Денят на ISO дата или момент (по [zone]): „2026-03-29“ е неделя; „2026-03-29T22:30:00Z“ е
     * вече понеделник в София. Неразчетена дата — `null`.
     */
    fun dayOf(iso: String?, zone: ZoneId = ReadingStats.SOFIA): LocalDate? {
        val s = iso?.trim().orEmpty()
        if (s.length < 10) return null
        return runCatching { LocalDate.parse(s) }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(s).atZoneSameInstant(zone).toLocalDate() }.getOrNull()
            ?: runCatching { Instant.parse(s).atZone(zone).toLocalDate() }.getOrNull()
            ?: runCatching { LocalDateTime.parse(s).toLocalDate() }.getOrNull()
            ?: runCatching { LocalDate.parse(s.take(10)) }.getOrNull()
    }
}
