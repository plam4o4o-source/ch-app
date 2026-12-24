package org.chyavorec.domain.occasion

import java.time.LocalDate

/** Настройки › Известия › „Празници и имени дни“. */
data class DayNoticePrefs(
    val holidays: Boolean = true,
    val nameDays: Boolean = true,
    /** „Само за моите хора“ — ограничава имените дни (не празниците) до имената в [people]. */
    val onlyMine: Boolean = false,
    val people: List<String> = emptyList(),
) {
    val enabled: Boolean get() = holidays || nameDays
}

/**
 * Сутрешното известие за един ден — най-много едно: празник, имен ден, двете заедно или тих ден
 * (паметен, Разпети петък — без имена и без покана за честитка). Текстовете са в [DayNoticeTexts].
 */
data class DayNotice(
    val date: LocalDate,
    /** Поводът в заглавието — същият, за който е и честитката. */
    val lead: Occasion,
    /** Други празници в същия ден (Независимостта и есенното равноденствие) — „Днес е и …“. */
    val also: List<Occasion> = emptyList(),
    /** Кой има имен ден; `null` — никой, изключено в настройките или (при „моите хора“) никой от списъка. */
    val nameDay: NameDay? = null,
    /** При „Само за моите хора“ — кои от списъка празнуват: лично, на заключен екран не се показва. */
    val mine: List<String>? = null,
) {
    val quiet: Boolean get() = lead.mood == OccasionMood.QUIET

    /** Заглавието е самият имен ден (без по-важен празник). */
    val isNameDay: Boolean get() = lead.id == HolidayCalendar.NAMEDAY_ID

    /** Има ли честитка за повода — тогава известието кани да се изпрати. */
    val canSend: Boolean get() = !quiet && (lead.custom != null || lead.id in GreetingCards.IDS)

    /** Рисунката за деня — на повода, а ако той няма своя — на украсата за датата (сурвачката на 1 януари). */
    val ornament: OccasionOrnament
        get() = lead.ornament.takeIf { it != OccasionOrnament.NONE } ?: HolidayCalendar.decorFor(date).ornament

    /** Текстът издава имена от списъка на читателя. */
    val personal: Boolean get() = !mine.isNullOrEmpty()
}

/** Кое известие се пада на дадена дата — по календара в приложението и местните празници от сайта. */
object DayNotices {
    /**
     * Известието за [date] или `null` — обикновен ден, само период без поздрав (мартеничка, сняг…)
     * или изключено в [prefs]. Местен празник от няколко дни се известява само в първия.
     */
    fun on(date: LocalDate, site: List<SiteOccasion> = emptyList(), prefs: DayNoticePrefs = DayNoticePrefs()): DayNotice? {
        if (!prefs.enabled) return null
        // Продължаващ тих период от сайта остава: спира веселото известие и след първия си ден.
        val today = site.filter { it.startsOn(date) || (it.occasion.mood == OccasionMood.QUIET && it.matches(date)) }
        val all = HolidayCalendar.occasionsOn(date, today).filter { it.greeting }
        val top = all.firstOrNull() ?: return null
        if (top.mood == OccasionMood.QUIET) {
            val continues = today.any { it.occasion.id == top.id && !it.startsOn(date) }
            return if (prefs.holidays && !continues) DayNotice(date, top) else null
        }
        val holidays = if (prefs.holidays) all.filter { it.id != HolidayCalendar.NAMEDAY_ID && it.mood != OccasionMood.QUIET } else emptyList()
        val calendarDay = if (prefs.nameDays) NameDays.on(date) else null
        val mine = if (prefs.onlyMine && calendarDay != null) NoticePeople.celebrating(prefs.people, calendarDay) else null
        val nameDay = calendarDay?.takeIf { mine == null || mine.isNotEmpty() }
        val holiday = holidays.firstOrNull()
        return when {
            // Именният ден отстъпва само на по-важен празник — както поздравът на „Начало“ (сезонът е след него).
            holiday != null && (nameDay == null || holiday.priority > HolidayCalendar.NAMEDAY) ->
                DayNotice(date, holiday, holidays.drop(1), nameDay, mine?.takeIf { nameDay != null })
            nameDay != null -> DayNotice(date, nameDayOccasion(nameDay), holidays, nameDay, mine)
            else -> null
        }
    }

    private fun nameDayOccasion(day: NameDay) =
        Occasion(HolidayCalendar.NAMEDAY_ID, HolidayCalendar.NAMEDAY, ornament = OccasionOrnament.FLOWER_WREATH, nameDay = day)
}
