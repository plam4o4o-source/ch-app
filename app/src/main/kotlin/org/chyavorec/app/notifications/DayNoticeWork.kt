package org.chyavorec.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.navigation.LaunchIntents
import org.chyavorec.app.util.AppLanguage
import org.chyavorec.app.util.Formatters
import org.chyavorec.app.widget.WidgetStatusAlarm
import org.chyavorec.app.widget.inWidgetScope
import org.chyavorec.core.logFailure
import org.chyavorec.domain.occasion.DayNotice
import org.chyavorec.domain.occasion.DayNoticePlan
import org.chyavorec.domain.occasion.DayNoticeTexts
import org.chyavorec.domain.occasion.DayNotices
import org.chyavorec.domain.occasion.SiteOccasion
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * „Днес е Стефановден“ — едно известие сутринта в 8:00 (по часовника на телефона) в ден с празник
 * или имен ден. Всичко се прави на телефона: календарът е в приложението, местните празници — от
 * кеша, без мрежа. Кое известие и кога — чистата логика е в [DayNotices] и [DayNoticePlan].
 *
 * Поставена е само алармата за следващия ден с повод — в останалите телефонът не се буди. [run] я
 * поставя наново (и наваксва изпуснатата същия ден до 20:00) от самата аларма, след рестарт, сверен
 * часовник, нова часова зона или версия ([DayNoticeReceiver]), при отваряне на приложението, при
 * промяна в настройките и от [PeriodicSyncWorker].
 */
object DayNoticeWork {
    const val ACTION_ALARM = "org.chyavorec.app.action.DAY_NOTICE"

    /** Android 12+: неточната аларма се отлага с 75 % от времето до началото, но най-много с час. */
    internal const val IDLE_FUZZ_MS = 60 * 60 * 1000L

    /** Секунда запас след 8:00 — изпълнена миг по-рано, алармата не би показала нищо. */
    internal const val MARGIN_MS = 1_000L

    private const val REQUEST_WINDOW = 911
    private const val REQUEST_IDLE = 912

    /** Едно по едно: алармата буди процеса, а той и сам преглежда плана. */
    private val lock = Mutex()

    /** [early] — вика я единствената за деня аларма ([StandbyBucket.oneAlarmADay]): излязла преди 8:00, показва без звук. */
    suspend fun run(context: Context, c: AppContainer, zone: ZoneId = ZoneId.systemDefault(), early: Boolean = false) = lock.withLock {
        val app = context.applicationContext
        val prefs = c.settings.current().dayNotice
        if (!prefs.enabled || !allowed(app)) {
            // Изключено или без разрешение — без аларми. Без план няма и наваксване при включване по-късно днес.
            schedule(app, null)
            if (c.settings.dayNoticePlanned() != null) c.settings.setDayNoticePlanned(null)
            return@withLock
        }
        val site = cachedSite(c)
        val now = c.clock.now()
        val has: (LocalDate) -> Boolean = { DayNotices.on(it, site, prefs) != null }
        val due = DayNoticePlan.due(now, zone, c.settings.dayNoticePlanned(), c.settings.dayNoticeShown(), has, early)
        // Първо записът, после известието — прекъсване не го повтаря.
        if (due != null && c.settings.claimDayNotice(due)) {
            DayNotices.on(due, site, prefs)?.let {
                show(app, it, DayNoticePlan.millisLeft(now, zone), silent = now < DayNoticePlan.instantOf(due, zone))
            }
        }
        val next = DayNoticePlan.next(now, zone, c.settings.dayNoticeShown(), has)
        schedule(app, next?.let { alarmFor(app, c, it, zone, now).plusMillis(MARGIN_MS) }, now)
        if (next != c.settings.dayNoticePlanned()) c.settings.setDayNoticePlanned(next)
    }

    /**
     * 8:00 в деня [date]. Когато системата дава една аларма за деня ([StandbyBucket.oneAlarmADay]), а от нощта чака отложена
     * проверка, празникът я изчаква: неговата аларма би била единствената, а в 8:00 (и до час по-рано) проверката не може
     * да тръгне. Известието се наваксва до [DayNoticePlan.CATCH_UP_UNTIL] — по-късно не се отлага.
     */
    private suspend fun alarmFor(context: Context, c: AppContainer, date: LocalDate, zone: ZoneId, now: Instant): Instant {
        val at = DayNoticePlan.instantOf(date, zone)
        if (!StandbyBucket.oneAlarmADay(context) || !c.settings.morningSync()) return at
        val together = ReminderAlarm.morningCheck(context, c, now)
        return if (together > at && together < date.atTime(DayNoticePlan.CATCH_UP_UNTIL).atZone(zone).toInstant()) together else at
    }

    /** Известието е избрано (бутон или докосване) — маха се. */
    fun dismiss(context: Context) {
        runCatching { NotificationManagerCompat.from(context).cancel(NotificationIds.DAY_NOTICE) }
    }

    /** Местните празници само от кеша; без него — само календарът в приложението. */
    private suspend fun cachedSite(c: AppContainer): List<SiteOccasion> = try {
        c.siteRepository.cachedOccasions().orEmpty()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        emptyList()
    }

    /** Разрешени известия и неизключен в системата канал (липсващ канал — ще се създаде). */
    private fun allowed(context: Context): Boolean = Notifier.canNotify(context) &&
        NotificationManagerCompat.from(context).getNotificationChannelCompat(Channel.HOLIDAYS.id)?.importance != NotificationManagerCompat.IMPORTANCE_NONE

    private fun schedule(context: Context, at: Instant?, now: Instant = Instant.now()) =
        setWakeAlarm(context, pending(context, REQUEST_WINDOW), pending(context, REQUEST_IDLE), at, now, "day-notice.alarm")

    /**
     * Началото на алармата за Doze, така че най-късното ѝ изпълнение да е [at]: час по-рано, а когато
     * остава по-малко — толкова, че 75-те процента да свършат в [at]. До Android 11 — самият момент
     * (там системата буди в началото на прозореца).
     */
    internal fun idleStart(at: Long, now: Long, sdk: Int): Long {
        val left = at - now
        if (sdk < Build.VERSION_CODES.S || left < WidgetStatusAlarm.UNFUZZED_MS) return at
        return now + maxOf(left - IDLE_FUZZ_MS, (left / 1.75).toLong())
    }

    private fun pending(context: Context, requestCode: Int): PendingIntent = PendingIntent.getBroadcast(
        context, requestCode, Intent(context, DayNoticeReceiver::class.java).setAction(ACTION_ALARM),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /** Докосването и „За празника“ отварят листа за деня, „Изпрати честитка“ — редактора ѝ; и двете — с датата. */
    internal suspend fun show(context: Context, notice: DayNotice, millisLeft: Long, silent: Boolean = false) {
        val text = AppLanguage.localized(context)
        val english = !Formatters.isBulgarian(text)
        val about = when {
            notice.isNameDay -> R.string.notif_day_names
            notice.quiet -> R.string.notif_day_about_quiet
            else -> R.string.notif_day_about
        }
        Notifier.show(
            context, Channel.HOLIDAYS, NotificationIds.DAY_NOTICE,
            DayNoticeTexts.title(notice, english), DayNoticeTexts.text(notice, english), DeepLinks.day(notice.date),
            // Общо известие; само имената от „моите хора“ са лични — на заключен екран стои общият текст.
            sensitive = notice.personal,
            // Списъкът е на телефона, не на влезлия читател — изходът не маха известието.
            readerData = false,
            lockScreenTitle = if (notice.personal) DayNoticeTexts.lockScreenTitle(notice, english) else null,
            actions = listOfNotNull(
                if (notice.canSend) action(context, text.getString(R.string.notif_day_send), DeepLinks.dayGreeting(notice.date)) else null,
                action(context, text.getString(about), DeepLinks.day(notice.date)),
            ),
            art = runCatching { DayNoticeArt.bitmap(text, notice) }.logFailure("day-notice.art").getOrNull(),
            timeoutAfter = millisLeft,
            silent = silent,
        )
    }

    private fun action(context: Context, label: String, link: String): NotificationCompat.Action {
        val intent = LaunchIntents.openLink(context, link).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pending = PendingIntent.getActivity(
            context, NotificationIds.DAY_NOTICE, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Action.Builder(R.drawable.ic_notification, label, pending).build()
    }
}

/**
 * Аларма, която буди телефона в [at] (`null` — отменя се), без разрешение за точни аларми: две аларми за един и същ
 * момент, първата печели (след нея и двете се преместват за следващия). setWindow ([window]) е точна, докато телефонът
 * се ползва, но чака края на Doze; setAndAllowWhileIdle ([idle]) излиза и в Doze — телефонът е лежал цяла нощ.
 *
 * От Android 12 системата буди в КРАЯ на прозореца, затова и двата прозореца свършват в [at]
 * ([WidgetStatusAlarm.plan], [DayNoticeWork.idleStart]), а не започват тогава. Изпълнена по-рано (заедно с чужда
 * аларма), никоя не показва нищо — само се пренасрочва по-близо; освен единствената за деня ([StandbyBucket.oneAlarmADay]),
 * след която близка няма да има: тя показва дължимото още тогава.
 */
internal fun setWakeAlarm(context: Context, window: PendingIntent, idle: PendingIntent, at: Instant?, now: Instant, tag: String) {
    val alarms = context.getSystemService(AlarmManager::class.java) ?: return
    runCatching {
        if (at == null) {
            alarms.cancel(window)
            alarms.cancel(idle)
        } else {
            val plan = WidgetStatusAlarm.plan(at.toEpochMilli(), now.toEpochMilli(), Build.VERSION.SDK_INT)
            if (plan.window == null) alarms.set(AlarmManager.RTC_WAKEUP, plan.start, window)
            else alarms.setWindow(AlarmManager.RTC_WAKEUP, plan.start, plan.window, window)
            alarms.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, DayNoticeWork.idleStart(at.toEpochMilli(), now.toEpochMilli(), Build.VERSION.SDK_INT), idle,
            )
        }
    }.logFailure(tag)
}

/**
 * Приемникът и на двете будещи аларми — утринната ([DayNoticeWork]) и на напомнянията ([ReminderAlarm]) — и на всичко,
 * след което те трябват наново: рестарт (системата забравя алармите), сверен часовник или сменена дата, нова часова
 * зона, нова версия. Не е изнесен — само системата и собственият PendingIntent стигат до него.
 */
class DayNoticeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in ACTIONS) return
        val app = context.applicationContext
        val c = (app as? AppContainerOwner)?.appContainer ?: return
        val alarm = intent.action in ALARMS
        // Единствената аларма за деня носи всичко за него, която и от двете да е.
        val only = alarm && StandbyBucket.oneAlarmADay(app)
        inWidgetScope {
            if (alarm) runCatching { c.settings.setLastWakeAlarm(c.clock.now().toEpochMilli()) }.logFailure("reminder.alarm")
            if (only || intent.action != ReminderAlarm.ACTION) runCatching { DayNoticeWork.run(app, c, early = only) }.logFailure("day-notice")
            runCatching { ReminderAlarm.run(app, c, intent.getBooleanExtra(ReminderAlarm.EXTRA_AGAIN, false), early = only) }.logFailure("reminder")
        }
    }

    private companion object {
        val ALARMS = setOf(DayNoticeWork.ACTION_ALARM, ReminderAlarm.ACTION)
        val ACTIONS = ALARMS + setOf(
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_MY_PACKAGE_REPLACED,
        )
    }
}
