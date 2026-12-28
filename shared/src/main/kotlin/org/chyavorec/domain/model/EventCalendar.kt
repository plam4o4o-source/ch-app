package org.chyavorec.domain.model

import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

/**
 * Датите на една проява ([Event]): начало, край, месец, минала ли е. Едно място за всички,
 * които четат календара (списъкът, „Начало“, уиджетът, прегледът, напомнянията).
 */
object EventCalendar {
    /** Най-много толкова дни се отбелязват в месечния календар за една многодневна проява. */
    private const val MAX_SPAN_DAYS = 62L

    private fun parse(iso: String?): LocalDate? = iso?.take(10)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    fun start(e: Event): LocalDate? = parse(e.date)

    /** Последният ден на проява с дата (краят на многодневната, иначе самият ден); без ден — `null`. */
    fun end(e: Event): LocalDate? {
        val s = start(e) ?: return null
        return parse(e.endDate)?.takeIf { it.isAfter(s) } ?: s
    }

    /** Многодневна ли е („18–23 декември“). */
    fun isRange(e: Event): Boolean {
        val s = start(e) ?: return false
        return end(e)!!.isAfter(s)
    }

    /** Месецът на проявата: от [Event.month], иначе от началото. */
    fun yearMonth(e: Event): YearMonth? =
        e.month?.let { runCatching { YearMonth.parse(it.take(7)) }.getOrNull() } ?: start(e)?.let { YearMonth.from(it) }

    /** Проява без обявен ден — показва се под месеца си, без напомняния за конкретен ден. */
    fun isUndated(e: Event): Boolean = start(e) == null && yearMonth(e) != null

    /** До кога проявата е актуална: краят; без ден — последният ден на месеца; без никаква дата — `null`. */
    fun lastDay(e: Event): LocalDate? = end(e) ?: yearMonth(e)?.atEndOfMonth()

    /** Минала ли е към [today]. Без никаква дата — не е проява от календара и не се показва. */
    fun isOver(e: Event, today: LocalDate): Boolean = lastDay(e)?.isBefore(today) ?: true

    /** Многодневна проява, която е започнала, но още не е свършила. */
    fun isOngoing(e: Event, today: LocalDate): Boolean {
        val s = start(e) ?: return false
        return s.isBefore(today) && !end(e)!!.isBefore(today)
    }

    /** Дните, в които проявата се провежда (за месечния календар); без ден — няма. */
    fun days(e: Event): List<LocalDate> {
        val s = start(e) ?: return emptyList()
        val cap = s.plusDays(MAX_SPAN_DAYS - 1)
        val last = end(e)!!.let { if (it.isAfter(cap)) cap else it }
        return generateSequence(s) { it.plusDays(1) }.takeWhile { !it.isAfter(last) }.toList()
    }

    /** Попада ли проявата (или част от нея) в [from]..[to]. Без ден — не. */
    fun overlaps(e: Event, from: LocalDate, to: LocalDate): Boolean {
        val s = start(e) ?: return false
        return !s.isAfter(to) && !end(e)!!.isBefore(from)
    }

    /** Ключът за подредбата: началото; без ден — последният ден на месеца (след датираните в него). */
    fun sortDate(e: Event): LocalDate? = start(e) ?: yearMonth(e)?.atEndOfMonth()

    /** Хронологично; без дата — накрая (без ден — след датираните в месеца); при равна дата — по час (без час — след часовите). */
    val ORDER: Comparator<Event> = compareBy<Event, String?>(nullsLast()) { sortDate(it)?.toString() }
        .thenBy { it.date == null }
        .thenBy(nullsLast()) { it.time?.takeIf { t -> t.isNotBlank() } }

    /** Актуалните към [today] (без миналите), без повторени ключове, подредени ([ORDER]). */
    fun current(events: List<Event>, today: LocalDate): List<Event> =
        events.distinctBy { it.id }.filter { !isOver(it, today) }.sortedWith(ORDER)
}

/**
 * Стабилните ключове на проявите. Сайтът номерира проявите поред („event-01…event-75“) и
 * номерът се сменя при всяка промяна в календара и при новата година — звънче, закачен пряк
 * път или връзка от известие би се „преместил“ върху друга проява. Ключът тук е от годината,
 * датата (или периода, или само месеца) и нормализираното заглавие:
 * `ev:2026-12-20:игнажден`, `ev:2026-12-18~2026-12-23:коледа-дядо-коледа-пристига`,
 * `ev:2026-12:празник-на-пелина`.
 */
object EventKeys {
    const val PREFIX = "ev:"

    /** Заглавието без регистър, кавички, тирета и интервали: „„Празник на пелина““ → `празник-на-пелина`. */
    fun normalizeTitle(title: String): String {
        val out = StringBuilder(title.length)
        var dash = false
        for (ch in title.lowercase(Locale.ROOT)) {
            if (ch.isLetterOrDigit()) {
                if (dash && out.isNotEmpty()) out.append('-')
                out.append(ch)
                dash = false
            } else {
                dash = true
            }
        }
        return out.toString()
    }

    /** Ключът на проява от [month] с начало [start] и край [end] (`null` — без ден). */
    fun stable(start: LocalDate?, end: LocalDate?, month: YearMonth, title: String): String {
        val datePart = when {
            start == null -> month.toString()
            end != null && end.isAfter(start) -> "$start~$end"
            else -> start.toString()
        }
        return PREFIX + datePart + ":" + normalizeTitle(title)
    }

    /** Началният ден от стабилния ключ; `null` — без ден или ключ от по-стара версия. */
    fun dayOf(id: String): LocalDate? =
        if (id.startsWith(PREFIX)) runCatching { LocalDate.parse(id.drop(PREFIX.length).take(10)) }.getOrNull() else null

    /**
     * Ключ от по-стара версия — поредният номер от сайта („event-07“) или резервният ключ на
     * стария разчитач („event-1-6-…“): не сочи надеждно към проява и се преназначава или отпада.
     */
    fun isLegacy(id: String): Boolean = id.startsWith(LEGACY_PREFIX) && id.getOrNull(LEGACY_PREFIX.length)?.isDigit() == true

    private const val LEGACY_PREFIX = "event-"

    /**
     * Проявата със същото заглавие, която започва в един от [days] — само ако е точно една.
     * За преназначаване на стари напомняния: по-добре нищо, отколкото чужда проява.
     */
    fun match(title: String, days: Set<LocalDate>, events: List<Event>): Event? {
        val key = normalizeTitle(title)
        if (key.isEmpty()) return null
        return events.filter { e -> normalizeTitle(e.title) == key && EventCalendar.start(e)?.let { it in days } == true }
            .distinctBy { it.id }.singleOrNull()
    }

    /**
     * Най-ранната актуална проява със същото заглавие на същия ден и месец (в която и да е
     * година) — за закачен пряк път от стара версия, на който е известен само денят и месецът.
     */
    fun matchMonthDay(title: String, month: Int, day: Int, events: List<Event>, today: LocalDate): Event? {
        val key = normalizeTitle(title)
        if (key.isEmpty()) return null
        return EventCalendar.current(events, today).firstOrNull { e ->
            val s = EventCalendar.start(e)
            s != null && s.monthValue == month && s.dayOfMonth == day && normalizeTitle(e.title) == key
        }
    }
}
