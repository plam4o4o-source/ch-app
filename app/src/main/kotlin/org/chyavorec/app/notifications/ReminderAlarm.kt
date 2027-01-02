package org.chyavorec.app.notifications

import android.app.PendingIntent
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.chyavorec.app.di.AppContainer
import org.chyavorec.core.Diagnostics
import org.chyavorec.domain.model.LoanReminderPlan
import org.chyavorec.domain.model.LoanReminderTimes
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Обещаният час: срокът на заета книга и звънчето на проява излизат от собствена аларма. Задачите на WorkManager
 * ([LoanReminderWorker], [EventReminderWorker]) остават за резерва — на приложение, което не е отваряно няколко дни,
 * системата ги пуска с часове закъснение или чак нощем, когато напомнянето вече не важи.
 *
 * Поставена е само алармата за най-близкото напомняне, без разрешение за точни аларми ([setWakeAlarm]). Аларма или
 * задача — което стигне първо, показва; другото вижда записа и мълчи ([LoanNotice], [EventBell]).
 *
 * [plan] — след промяна в заеманията или звънчетата; [run] — от самата аларма, след рестарт, сверен часовник или нова
 * версия ([DayNoticeReceiver]), при отваряне на приложението и от [PeriodicSyncWorker].
 */
object ReminderAlarm {
    const val ACTION = "org.chyavorec.app.action.REMINDER"

    /** Вторият (последен) опит, след като сесията временно не се е чела; нататък — задачата. */
    internal const val EXTRA_AGAIN = "again"
    private const val AGAIN_MS = 10 * 60 * 1000L

    /** Отложеното през нощта ([PeriodicSyncWorker]) — в часа на напомнянията за срок. */
    private val MORNING: LocalTime = LocalTime.of(10, 0)

    /** Приемникът на алармата има броени секунди — по-кратко чакане от това на задачите. */
    private const val LOANS_TIMEOUT_MS = 6_000L
    private const val IMAGE_TIMEOUT_MS = 4_000L

    private const val REQUEST_WINDOW = 921
    private const val REQUEST_IDLE = 922

    private val lock = Mutex()

    /**
     * Показва дължимото сега и поставя алармата за следващото. [early] — вика я единствената за деня аларма
     * ([StandbyBucket.oneAlarmADay]), напр. утринната за празник: излиза всичко за днес, преди 8:00 — без звук. По-рано е
     * по-добре от никога. Само отложената от нощта проверка тръгва единствено денем ([isNight]); затова нейната аларма
     * ([morningCheck]) е такава, че и най-ранното ѝ изпълнение да е ден.
     */
    suspend fun run(context: Context, c: AppContainer, again: Boolean = false, early: Boolean = false) = lock.withLock {
        val app = context.applicationContext
        var unreadable = false
        if (Notifier.canNotify(app)) {
            step("loans") { unreadable = !loans(app, c, early) }
            step("bells") { bells(app, c, early) }
            step("morning") {
                if (c.settings.morningSync() && !isNight(c.clock.now())) PeriodicSyncWorker.morning(app)
            }
        }
        setNext(app, c, if (unreadable && !again) AGAIN_MS else null)
    }

    /** Само алармата за следващото — без известия. */
    suspend fun plan(context: Context, c: AppContainer) = lock.withLock { setNext(context.applicationContext, c, null) }

    /** @return false — сесията временно не се чете и нещо за днес още не е показано. */
    private suspend fun loans(context: Context, c: AppContainer, early: Boolean): Boolean {
        val times = c.settings.loanReminderTimes().orEmpty()
        if (times.isEmpty()) return true
        val due = LoanReminderTimes.due(LoanReminderTimes.decode(times), c.settings.loanNotificationLog(), c.clock.now(), early)
        return due.map { LoanNotice.show(context, c, it.loanId, it.dueOn, it.kind, LOANS_TIMEOUT_MS, early) }.all { it }
    }

    private suspend fun bells(context: Context, c: AppContainer, early: Boolean) {
        val now = c.clock.now()
        val until = when {
            !early -> now.toEpochMilli()
            // Посред нощ — само звънчето, за което е алармата: и тя излиза до час по-рано.
            LoanReminderPlan.isQuiet(now, c.clock.zone(), early = true) -> now.toEpochMilli() + DayNoticeWork.IDLE_FUZZ_MS
            else -> endOfDay(c, now)
        }
        for (bell in c.database.reminders().all()) {
            if (bell.remindAtMillis <= until) EventBell.ring(context, c, bell.title, bell.eventId, bell.remindAtMillis, IMAGE_TIMEOUT_MS)
        }
    }

    private suspend fun setNext(context: Context, c: AppContainer, againAfter: Long?) {
        val now = c.clock.now()
        val at = if (!Notifier.canNotify(context)) null else listOfNotNull(
            againAfter?.let { now.toEpochMilli() + it },
            LoanReminderTimes.next(LoanReminderTimes.decode(c.settings.loanReminderTimes().orEmpty()), c.settings.loanNotificationLog(), now),
            orNull("bells") { c.database.reminders().all().map { it.remindAtMillis }.filter { it > now.toEpochMilli() }.minOrNull() },
            if (c.settings.morningSync()) morningCheck(context, c, now).toEpochMilli() else null,
        ).minOrNull()
        setWakeAlarm(
            context, pending(context, REQUEST_WINDOW, againAfter != null), pending(context, REQUEST_IDLE, againAfter != null),
            at?.let { Instant.ofEpochMilli(it + DayNoticeWork.MARGIN_MS) }, now, "reminder.alarm",
        )
    }

    /**
     * Нощ — в Яворец или там, където е телефонът. В България съвпадат. За читател в чужбина отложеното от нощта чака да е
     * ден и на двете места, а личното известие, дошло в часа си по българско време, докато там е нощ, е без звук.
     */
    internal fun isNight(now: Instant): Boolean = LoanReminderPlan.isQuiet(now) || LoanReminderPlan.isQuiet(now, ZoneId.systemDefault())

    /**
     * Кога тръгва отложената от нощта проверка: на следващата сутрин. Отдавна неотварявано, приложението получава една аларма
     * на 24 часа ([StandbyBucket.oneAlarmADay]) — поставена за по-рано, системата сама я мести на 24-тия час след последната.
     * В чужбина той може да е нощем (срокът е за 10:00 в Яворец, 3:00 в Ню Йорк) и проверката не би тръгнала никога;
     * затова тогава е за първата сутрин след него.
     */
    internal suspend fun morningCheck(context: Context, c: AppContainer, now: Instant): Instant {
        val morning = nextMorning(now)
        if (!StandbyBucket.oneAlarmADay(context)) return morning
        // По-късна от сега — часовникът е върнат назад: не се знае кога е била.
        val last = c.settings.lastWakeAlarm()?.let(Instant::ofEpochMilli)?.takeIf { it <= now } ?: return morning
        val allowed = last.plus(24, ChronoUnit.HOURS)
        return when {
            allowed <= morning -> morning
            isNight(allowed) -> nextMorning(allowed)
            else -> allowed
        }
    }

    /** Първата сутрин след [now]. В Америка тя идва, когато в Яворец вече минава обед — затова се гледа и вчерашната дата. */
    internal fun nextMorning(now: Instant): Instant {
        val today = now.atZone(LoanReminderPlan.ZONE).toLocalDate()
        return (-1L..1L).map { morningOf(today.plusDays(it)) }.first { it > now }
    }

    /**
     * 10:00 в Яворец; където тогава е още нощ — първият ден час. Алармата може да излезе и час по-рано
     * ([DayNoticeWork.IDLE_FUZZ_MS]) — и тогава трябва да е ден: единствената за деня не идва втори път.
     */
    private fun morningOf(day: LocalDate): Instant {
        val morning = day.atTime(MORNING).atZone(LoanReminderPlan.ZONE).toInstant()
        val hours = (0L..23L).map { morning.plus(it, ChronoUnit.HOURS) }.filterNot { isNight(it) }
        return hours.firstOrNull { !isNight(it.minusMillis(DayNoticeWork.IDLE_FUZZ_MS)) } ?: hours.firstOrNull() ?: morning
    }

    private fun endOfDay(c: AppContainer, now: Instant): Long {
        val zone = c.clock.zone()
        return now.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
    }

    private fun pending(context: Context, requestCode: Int, again: Boolean): PendingIntent = PendingIntent.getBroadcast(
        context, requestCode, Intent(context, DayNoticeReceiver::class.java).setAction(ACTION).putExtra(EXTRA_AGAIN, again),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private suspend fun step(name: String, block: suspend () -> Unit) { orNull(name) { block() } }

    /** Грешка в едната част не оставя другата без известие или без аларма. */
    private suspend fun <T> orNull(name: String, block: suspend () -> T?): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Diagnostics.record("reminder.$name", e)
        null
    }
}

/** Групата, в която системата е поставила приложението според ползването му (Android 9+) — от нея зависи колко пъти на ден го пуска. */
internal object StandbyBucket {
    /** Не е отваряно от поне два дни: няколко задачи на ден, понякога само нощем. */
    fun isRare(context: Context): Boolean = of(context) >= RARE

    /**
     * Не е отваряно от поне осем дни (Android 11+): системата дава една аларма на 24 часа. Важи и за тези, които излизат
     * в Doze — неточните ([setWakeAlarm]) не са изключение в нито една версия (вижда се в emulator-check.yml, bell.py).
     */
    fun oneAlarmADay(context: Context): Boolean = of(context) >= RESTRICTED

    private const val RARE = 40
    private const val RESTRICTED = 45

    private fun of(context: Context): Int =
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) 0 else context.getSystemService(UsageStatsManager::class.java)?.appStandbyBucket ?: 0
}
