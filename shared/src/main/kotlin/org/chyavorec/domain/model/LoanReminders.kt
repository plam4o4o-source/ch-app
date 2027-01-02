package org.chyavorec.domain.model

import org.chyavorec.core.Hashing
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/** Вид напомняне за срок на заета книга. */
enum class LoanReminderKind {
    /** [LoanReminderPlan.DAYS_BEFORE] дни преди срока. */
    BEFORE,
    /** В деня на срока. */
    DUE_DAY,
}

data class LoanReminder(val kind: LoanReminderKind, val at: Instant)

/**
 * Кога да се напомни за срок на заемане — чисти изчисления, без Android.
 *
 * - [DAYS_BEFORE] дни преди срока и в деня на срока, в [REMIND_AT] българско време;
 * - минал момент се пропуска; ако обаче денят на напомнянето е днес и вече е след
 *   [REMIND_AT], но преди [CATCH_UP_UNTIL] — известие [SOON] след сега;
 * - никога в тихите часове ([QUIET_FROM]–[QUIET_UNTIL]); само единствената за деня аларма го показва и до час преди
 *   края им — без звук ([isQuiet]);
 * - при известно работно време ([OpeningHours]) — докато библиотеката е отворена или
 *   сутринта преди да отвори ([remindTime]); без него — както досега.
 */
object LoanReminderPlan {
    /** Сроковете в библиотеката се водят по българско време. */
    val ZONE: ZoneId = ZoneId.of("Europe/Sofia")
    const val DAYS_BEFORE = 2L
    val REMIND_AT: LocalTime = LocalTime.of(10, 0)
    val CATCH_UP_UNTIL: LocalTime = LocalTime.of(20, 0)
    val QUIET_FROM: LocalTime = LocalTime.of(21, 0)
    val QUIET_UNTIL: LocalTime = LocalTime.of(8, 0)

    /** Единствената за деня аларма може да излезе до час по-рано ([isQuiet]). */
    private val EARLY_UNTIL: LocalTime = QUIET_UNTIL.minusHours(1)
    val SOON: Duration = Duration.ofMinutes(1)

    /** Денят, в който се показва напомнянето от вида [kind]. */
    fun dayOf(kind: LoanReminderKind, dueOn: LocalDate): LocalDate = when (kind) {
        LoanReminderKind.BEFORE -> dueOn.minusDays(DAYS_BEFORE)
        LoanReminderKind.DUE_DAY -> dueOn
    }

    /** Всички напомняния, които още имат смисъл към [now] (най-много по едно от вид). */
    fun plan(dueOn: LocalDate, now: Instant, zone: ZoneId = ZONE, hours: OpeningHours? = null): List<LoanReminder> =
        LoanReminderKind.entries.mapNotNull { kind -> at(kind, dueOn, now, zone, hours)?.let { LoanReminder(kind, it) } }

    /**
     * Часът на напомнянето в [day]: [REMIND_AT], ако библиотеката тогава е отворена или
     * тепърва ще отвори този ден (сутринта преди отваряне); ако вече е затворила за деня —
     * при отварянето (не по-рано от [QUIET_UNTIL]). В почивен ден и без работно време — [REMIND_AT].
     */
    fun remindTime(day: DayOfWeek, hours: OpeningHours?): LocalTime = remindTime(hours?.intervalsOn(day).orEmpty())

    /** Същото за конкретна дата: в официален празник библиотеката не работи — [REMIND_AT]. */
    fun remindTime(date: LocalDate, hours: OpeningHours?): LocalTime = remindTime(hours?.intervalsOn(date).orEmpty())

    private fun remindTime(intervals: List<OpenInterval>): LocalTime {
        if (intervals.isEmpty() || intervals.any { REMIND_AT < it.until }) return REMIND_AT
        return maxOf(intervals.first().from, QUIET_UNTIL)
    }

    /**
     * Отпечатък на правилата за часа спрямо работното време: дните, в които той се
     * различава от [REMIND_AT] (празно — както без работно време). При промяна
     * напомнянията се пренасрочват ([LoanReminderSync]).
     */
    fun hoursKey(hours: OpeningHours?): String = DayOfWeek.entries.mapNotNull { d ->
        val t = remindTime(d, hours)
        if (t == REMIND_AT) null else "${d.value}=$t"
    }.joinToString(",")

    /** Обявеният момент на напомнянето от вида [kind] — и ако вече е минал. */
    fun plannedAt(kind: LoanReminderKind, dueOn: LocalDate, zone: ZoneId = ZONE, hours: OpeningHours? = null): Instant {
        val day = dayOf(kind, dueOn)
        return day.atTime(remindTime(day, hours)).atZone(zone).toInstant()
    }

    /** Моментът за [kind] или `null`, ако вече е късно (или би паднал в тихите часове). */
    fun at(kind: LoanReminderKind, dueOn: LocalDate, now: Instant, zone: ZoneId = ZONE, hours: OpeningHours? = null): Instant? {
        val day = dayOf(kind, dueOn)
        val planned = plannedAt(kind, dueOn, zone, hours)
        val local = now.atZone(zone)
        val result = when {
            planned.isAfter(now) -> planned
            // Наваксване в същия ден (напр. книгата е заета/удължена след 10:00).
            local.toLocalDate() == day && local.toLocalTime() < CATCH_UP_UNTIL -> now.plus(SOON)
            else -> null
        }
        return result?.takeUnless { isQuiet(it, zone) }
    }

    /**
     * 21:00–08:00 местно време — без известия. [early] — телефонът няма да даде друга възможност днес: до 7:00, а
     * показаното между 7:00 и 8:00 е без звук.
     */
    fun isQuiet(instant: Instant, zone: ZoneId = ZONE, early: Boolean = false): Boolean {
        val t = instant.atZone(zone).toLocalTime()
        return t >= QUIET_FROM || t < (if (early) EARLY_UNTIL else QUIET_UNTIL)
    }

    /**
     * Проверка в момента на показване: WorkManager може да закъснее (Doze, рестарт),
     * затова известие само в деня на напомнянето и извън тихите часове ([early] — вж. [isQuiet]).
     */
    fun deliverable(kind: LoanReminderKind, dueOn: LocalDate, now: Instant, zone: ZoneId = ZONE, early: Boolean = false): Boolean =
        !isQuiet(now, zone, early) && now.atZone(zone).toLocalDate() == dayOf(kind, dueOn)

    /**
     * Срокът е в почивен ден на библиотеката: [dueDay] — денят на срока; [returnBy] — последното
     * затваряне преди него (напр. четвъртък 16:30), ако още не е минало към [now];
     * [returnByToday] — това затваряне е днес („върни книгата до днес 16:00“).
     */
    data class ClosedDue(val dueDay: DayOfWeek, val returnBy: LocalDateTime?, val returnByToday: Boolean = false)

    /** Бележка за известието (и списъка „Моите книги“), ако [dueOn] е почивен ден (иначе и без работно време — `null`). */
    fun closedDue(dueOn: LocalDate, now: Instant, hours: OpeningHours?, zone: ZoneId = ZONE): ClosedDue? {
        if (hours == null || hours.isOpenOn(dueOn)) return null
        val local = now.atZone(zone).toLocalDateTime()
        val by = hours.lastClosingBefore(dueOn)?.takeIf { it.isAfter(local) }
        return ClosedDue(dueOn.dayOfWeek, by, returnByToday = by?.toLocalDate() == local.toLocalDate())
    }

    /**
     * Същата бележка за списъка със заети книги: само за срок, който още не е минал към [now]
     * (просрочената книга няма „върни до …“).
     */
    fun closedDueAhead(dueOn: LocalDate, now: Instant, hours: OpeningHours?, zone: ZoneId = ZONE): ClosedDue? =
        if (dueOn.isBefore(now.atZone(zone).toLocalDate())) null else closedDue(dueOn, now, hours, zone)
}

/**
 * Часовете на предстоящите напомняния за срок — за алармата, която ги показва навреме и когато приложението не е отваряно
 * с дни. Пазят се като записи „loanId|срок|вид|момент“, без заглавия, затова при сработване не трябва четене на заеманията.
 */
object LoanReminderTimes {
    private const val SEP = '|'

    data class Entry(val loanId: String, val dueOn: LocalDate, val kind: LoanReminderKind, val at: Long)

    /** Напомнянията за [loans], чийто ден още не е минал към [now]. */
    fun of(loans: List<Loan>, now: Instant, hours: OpeningHours? = null, zone: ZoneId = LoanReminderPlan.ZONE): Set<String> {
        val today = now.atZone(zone).toLocalDate()
        return loans.distinctBy { it.loanId }.flatMapTo(linkedSetOf()) { loan ->
            val dueOn = LoanDueCalculator.parse(loan.dueOn)
            if (dueOn == null || loan.renewPending) emptyList()
            else LoanReminderKind.entries.filter { LoanReminderPlan.dayOf(it, dueOn) >= today }
                .map { encode(Entry(loan.loanId, dueOn, it, LoanReminderPlan.plannedAt(it, dueOn, zone, hours).toEpochMilli())) }
        }
    }

    fun encode(e: Entry): String = listOf(e.loanId, e.dueOn, e.kind.name, e.at).joinToString(SEP.toString())

    /** loanId може да съдържа разделителя — останалите полета се четат отзад напред; повреденото се пропуска. */
    fun decode(records: Set<String>): List<Entry> = records.mapNotNull { s ->
        val parts = s.split(SEP)
        val n = parts.size
        if (n < 4) return@mapNotNull null
        val at = parts[n - 1].toLongOrNull() ?: return@mapNotNull null
        val kind = LoanReminderKind.entries.firstOrNull { it.name == parts[n - 2] } ?: return@mapNotNull null
        val dueOn = LoanDueCalculator.parse(parts[n - 3]) ?: return@mapNotNull null
        Entry(parts.subList(0, n - 3).joinToString(SEP.toString()), dueOn, kind, at)
    }

    /**
     * Дължимите сега: часът им е минал, денят им е днес, не е нощ и още не са показани ([log] — [LoanNotificationLog]).
     * [early] — без да се чака часът (телефонът може да не даде друга възможност днес).
     */
    fun due(entries: List<Entry>, log: Set<String>, now: Instant, early: Boolean = false): List<Entry> = entries.filter {
        (early || it.at <= now.toEpochMilli()) && LoanReminderPlan.deliverable(it.kind, it.dueOn, now, early = early) &&
            !LoanNotificationLog.wasSent(log, it.loanId, it.dueOn, it.kind.name)
    }

    /** Най-близкият следващ момент или `null`; вече показаното ([log]) — напр. по-рано същия ден — не се чака. */
    fun next(entries: List<Entry>, log: Set<String>, now: Instant): Long? = entries.filter {
        it.at > now.toEpochMilli() && !LoanNotificationLog.wasSent(log, it.loanId, it.dueOn, it.kind.name)
    }.minOfOrNull { it.at }
}

/**
 * Дневник на показаните известия за заемания — записи „loanId|срок|вид|ден на показване“.
 * Пази от повторно известие (напр. наваксването след рестарт) и от две известия
 * за една книга в един ден (напомняне + просрочие от фоновата синхронизация).
 */
object LoanNotificationLog {
    const val OVERDUE = "OVERDUE"
    private const val SEP = '|'
    /** По-стари записи се изтриват. */
    private const val KEEP_DAYS = 60L

    private data class Entry(val loanId: String, val dueOn: String, val kind: String, val sentOn: LocalDate)

    fun entry(loanId: String, dueOn: LocalDate, kind: String, sentOn: LocalDate): String =
        listOf(loanId, dueOn.toString(), kind, sentOn.toString()).joinToString(SEP.toString())

    /** loanId може да съдържа разделителя — останалите полета се четат отзад напред. */
    private fun parse(s: String): Entry? {
        val parts = s.split(SEP)
        if (parts.size < 4) return null
        val sentOn = runCatching { LocalDate.parse(parts.last()) }.getOrNull() ?: return null
        val n = parts.size
        return Entry(parts.subList(0, n - 3).joinToString(SEP.toString()), parts[n - 3], parts[n - 2], sentOn)
    }

    /** Това напомняне (за този срок) вече е показано. */
    fun wasSent(log: Set<String>, loanId: String, dueOn: LocalDate, kind: String): Boolean =
        log.any { s -> parse(s)?.let { it.loanId == loanId && it.dueOn == dueOn.toString() && it.kind == kind } == true }

    /** За тази книга днес вече има известие (от какъвто и да е вид). */
    fun sentOn(log: Set<String>, loanId: String, day: LocalDate): Boolean =
        log.any { s -> parse(s)?.let { it.loanId == loanId && it.sentOn == day } == true }

    /** [log] + [entry] без остарелите и повредените записи. */
    fun add(log: Set<String>, entry: String, today: LocalDate): Set<String> {
        val oldest = today.minusDays(KEEP_DAYS)
        return log.filterTo(mutableSetOf()) { s -> parse(s)?.sentOn?.isBefore(oldest) == false } + entry
    }
}

/**
 * Кога напомнянията за срок наистина трябва да се пренасрочат — чисти изчисления.
 *
 * Планът се помни като отпечатък по заемане: „loanId|хеш(срок, чакащо удължаване)“.
 * Пренасрочват се само новите и променените заемания, а изчезналите (върнати) се
 * отменят; при непроменен списък — нищо (без REPLACE, който би прекъснал вече
 * вървящо напомняне, и без работа при всеки старт на процеса).
 *
 * Запомненият план е:
 * - `null` — неизвестен (първо пускане на тази логика) → всички се планират отново;
 * - празен — нищо не е планирано (изход или изключени известия за срокове);
 *   при включване всички се планират отново.
 */
object LoanReminderSync {
    /** Сменя се при промяна на правилата за планиране ([LoanReminderPlan]) — тогава всичко се пренасрочва. */
    private const val FORMAT = 1
    private const val SEP = '|'

    /** Какво да се направи: да се (пре)планират [schedule] и да се отменят [cancel] (loanId). */
    data class Changes(val schedule: List<Loan>, val cancel: Set<String>) {
        val isEmpty: Boolean get() = schedule.isEmpty() && cancel.isEmpty()
    }

    /**
     * Отпечатъкът на едно заемане — от него зависят моментите на напомнянията. [hoursKey]
     * ([LoanReminderPlan.hoursKey]) — празен, когато работното време не мени часа (същият
     * отпечатък като преди, без излишно пренасрочване).
     */
    fun entry(loan: Loan, hoursKey: String = ""): String {
        val plan = "$FORMAT$SEP${loan.dueOn.orEmpty()}$SEP${loan.renewPending}" + if (hoursKey.isEmpty()) "" else "$SEP$hoursKey"
        return loan.loanId + SEP + Hashing.hex(Hashing.sha256(plan.toByteArray()), 6)
    }

    /** Отпечатъкът на целия план (записва се след успешно планиране). */
    fun entries(loans: List<Loan>, hoursKey: String = ""): Set<String> =
        loans.distinctBy { it.loanId }.mapTo(linkedSetOf()) { entry(it, hoursKey) }

    /** loanId от запис (loanId може да съдържа разделителя — хешът е след последния). */
    private fun loanIdOf(entry: String): String? = entry.lastIndexOf(SEP).takeIf { it > 0 }?.let { entry.substring(0, it) }

    /** Разликата между запомнения план [previous] и текущите заемания [loans]. */
    fun diff(previous: Set<String>?, loans: List<Loan>, hoursKey: String = ""): Changes {
        val unique = loans.distinctBy { it.loanId }
        if (previous == null) return Changes(unique, emptySet())
        val schedule = unique.filter { entry(it, hoursKey) !in previous }
        val current = unique.mapTo(hashSetOf()) { it.loanId }
        val cancel = previous.mapNotNullTo(linkedSetOf()) { loanIdOf(it) }.filterTo(linkedSetOf()) { it !in current }
        return Changes(schedule, cancel)
    }
}
