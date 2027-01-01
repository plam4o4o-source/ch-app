package org.chyavorec.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/**
 * Какво става със звънчето на проява, когато календарът на сайта се промени. Ключът на проявата
 * съдържа датата ([EventKeys.stable]), затова преместена проява е с нов ключ, а старото напомняне
 * би звъннало преди първоначалната дата. Предпазливо: по-добре без звънче, отколкото звънче на
 * чужда проява; а каквото календарът не казва (неизтеглена година), не се пипа.
 */
object EventBells {
    /**
     * Толкова дни около датата на звънчето се търси същата проява. Стига за обичайно отлагане и е
     * достатъчно широко, за да се познае повтаряща се (всяка седмица, всеки месец) — тя не се мести.
     * Ежегодната („Коледа“ и през следващата година) остава извън него.
     */
    const val WINDOW_DAYS = 60L

    sealed interface Fate {
        /** Проявата си е в календара (или календарът не казва нищо за годината ѝ) — без промяна. */
        data object Keep : Fate

        /** Проявата я няма вече (или е минала) — напомнянето отпада. */
        data object Drop : Fate

        /** Същата проява на друга дата — напомнянето се мести към нея. */
        data class Move(val event: Event) : Fate
    }

    /**
     * Съдбата на звънчето [id] („[title]“) според целия календар [fresh] (и с миналите прояви).
     * [previous] — календарът преди опресняването (`null` — неизвестен): заглавие, което и тогава
     * се е повтаряло около датата, е на поредица, не на преместена проява.
     */
    fun decide(id: String, title: String, fresh: List<Event>, previous: List<Event>?, today: LocalDate): Fate {
        // Стар ключ (event-07) или без ден — не е звънче, за което може да се съди по датата.
        val day = EventKeys.dayOf(id) ?: return Fate.Keep
        // Първо денят: миналите прояви остават в календара, а напомняне за тях вече няма смисъл.
        if (day.isBefore(today)) return Fate.Drop
        if (fresh.any { it.id == id }) return Fate.Keep
        // Годината на проявата я няма в изтегленото (още непубликувана, временно липсващ файл) — нищо не се знае.
        if (fresh.none { EventCalendar.yearMonth(it)?.year == day.year }) return Fate.Keep

        val match = sameTitleAround(title, day, fresh).singleOrNull() ?: return Fate.Drop
        if (EventCalendar.start(match)!!.isBefore(today)) return Fate.Drop
        val before = previous?.takeIf { list -> list.any { it.id == id } }
        if (before != null && sameTitleAround(title, day, before).size != 1) return Fate.Drop
        return Fate.Move(match)
    }

    private fun sameTitleAround(title: String, day: LocalDate, events: List<Event>): List<Event> {
        val key = EventKeys.normalizeTitle(title)
        if (key.isEmpty()) return emptyList()
        return events.filter { e ->
            val start = EventCalendar.start(e)
            start != null && abs(ChronoUnit.DAYS.between(day, start)) <= WINDOW_DAYS && EventKeys.normalizeTitle(e.title) == key
        }.distinctBy { it.id }
    }
}
