package org.chyavorec.data.catalog

import org.chyavorec.domain.model.Celebrations
import org.chyavorec.domain.model.HistoryItem
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.ZoneId

/**
 * Целта за годината в „Моето“: „12 книги през 2027“. Читателят сам избира числото (1–100); целта
 * се пази само на телефона (в приложението — `ReadingGoalStore`), нищо не се изпраща. Напредъкът
 * се брои като в „Моето четене“ ([ReadingStats.Summary.thisYear]): книгите, взети през годината.
 *
 * През декември, ако за текущата година няма цел, се предлага целта за следващата — тя започва
 * на 1 януари (в равносметката на годината е естествено да се мисли за новата).
 */
object ReadingGoal {
    const val MIN = 1
    const val MAX = 100
    const val DEFAULT = 12

    /** Готовите избори: по книга на два месеца, на месец, две на месец, по книга на седмица. */
    val PRESETS = listOf(6, 12, 24, 52)

    fun clamp(n: Int): Int = n.coerceIn(MIN, MAX)

    /**
     * Книгите за [year] към [today] — както „Моето четене“ ([ReadingStats.compute]): всяко
     * заемане веднъж, по месеца на заемане (без дата на заемане — на връщане), по българско време.
     */
    fun booksIn(history: List<HistoryItem>, year: Int, today: LocalDate, zone: ZoneId = ReadingStats.SOFIA): Int {
        val current = YearMonth.from(today)
        return history.distinctBy { it.loanId }.count { h ->
            val m = ReadingStats.monthOf(h.dateOut ?: h.dateIn, zone)
            m != null && m.year == year && m <= current
        }
    }

    /**
     * Какво показва картата: годината, целта (`null` — още няма), прочетеното до момента.
     * [upcoming] — целта е за следващата година (декември): напредъкът започва от 1 януари.
     */
    data class View(val year: Int, val goal: Int?, val done: Int, val upcoming: Boolean = false) {
        val reached: Boolean get() = goal != null && !upcoming && done >= goal
        val remaining: Int get() = if (goal == null) 0 else (goal - done).coerceAtLeast(0)

        /** Дял от целта (0–1); без цел — 0. */
        val fraction: Float get() = if (goal == null || goal <= 0) 0f else (done.toFloat() / goal).coerceIn(0f, 1f)
    }

    /** Картата за [today]: целта на текущата година; през декември без нея — тази за следващата. */
    fun view(goals: Map<Int, Int>, doneThisYear: Int, today: LocalDate): View {
        val year = today.year
        goals[year]?.let { return View(year, it, doneThisYear) }
        if (today.month == Month.DECEMBER) return View(year + 1, goals[year + 1], 0, upcoming = true)
        return View(year, null, doneThisYear)
    }

    /**
     * По колко книги на месец остават до целта (с текущия месец, закръглено нагоре); `null` —
     * целта е постигната, няма цел или тепърва започва.
     */
    fun perMonthNeeded(v: View, today: LocalDate): Int? {
        if (v.goal == null || v.upcoming || v.reached) return null
        val monthsLeft = 12 - today.monthValue + 1
        return (v.remaining + monthsLeft - 1) / monthsLeft
    }

    /**
     * Върви ли по план: прочетеното е поне колкото подсказва изминалата част от годината (до
     * вчера включително — денят още не е свършил). Без цел или за следващата година — `false`.
     */
    fun onTrack(v: View, today: LocalDate): Boolean {
        val goal = v.goal ?: return false
        if (v.upcoming) return false
        if (v.reached) return true
        val elapsed = (today.dayOfYear - 1).toFloat() / today.lengthOfYear()
        return v.done >= kotlin.math.floor(goal * elapsed).toInt()
    }

    /** Ключът на постигнатата цел сред отпразнуваните ([Celebrations]) — веднъж за година. */
    fun celebrationKey(year: Int): String = "goal:$year"

    /** Постигната цел за [v] — конфетито веднъж за годината (и след смяна на целта). */
    fun celebrate(v: View, celebrated: Set<String>): Celebrations.Claim {
        if (!v.reached) return Celebrations.Claim(null, emptySet())
        val key = celebrationKey(v.year)
        return if (key in celebrated) Celebrations.Claim(null, emptySet()) else Celebrations.Claim(v.year, setOf(key))
    }

    /** Записът на телефона: „2027=12“ за всяка година. */
    fun encode(goals: Map<Int, Int>): Set<String> = goals.map { (y, n) -> "$y=${clamp(n)}" }.toSet()

    /** Обратно от [encode]; неразчетени записи се пропускат. */
    fun decode(stored: Set<String>): Map<Int, Int> = stored.mapNotNull { s ->
        val (y, n) = s.split('=').takeIf { it.size == 2 } ?: return@mapNotNull null
        val year = y.toIntOrNull() ?: return@mapNotNull null
        val count = n.toIntOrNull()?.takeIf { it in MIN..MAX } ?: return@mapNotNull null
        year to count
    }.toMap()

    /** Само целите, които още имат смисъл: миналата година (за януари), текущата и следващата. */
    fun prune(goals: Map<Int, Int>, today: LocalDate): Map<Int, Int> = goals.filterKeys { it in (today.year - 1)..(today.year + 1) }
}
