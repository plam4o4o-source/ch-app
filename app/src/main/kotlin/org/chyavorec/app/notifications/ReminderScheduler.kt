package org.chyavorec.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.chyavorec.app.R
import org.chyavorec.app.data.local.EventReminderEntity
import org.chyavorec.app.data.local.RemindersDao
import org.chyavorec.app.data.local.dbWrite
import org.chyavorec.app.data.local.orOnDbError
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.core.AppClock
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventBells
import org.chyavorec.domain.model.EventKeys
import org.chyavorec.domain.model.LoanReminderPlan
import org.chyavorec.domain.model.TomorrowReminder
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Локални напомняния за събития (без сървър): известие ден преди събитието в
 * 18:00, или 2 часа преди началото, ако събитието е днес/утре и часът е известен. Навреме
 * го показва алармата ([ReminderAlarm]); задачата е резервата ѝ.
 * На Android 16+ — и живо известие от 30 минути преди началото ([EventLiveUpdates]).
 * Ключът е стабилният ключ на проявата ([EventKeys]); проява без обявен ден няма напомняне
 * ([remindAt] = null). Известие идва само с включени „Събития“ в Настройки › Известия.
 *
 * Записът (звънчето) отпада, щом напомнянето звънне. При всеки свеж календар от сайта звънчетата се
 * сверяват с него ([reconcile]): преместена проява — напомнянето отива на новата дата, отпаднала — отменя се.
 */
class ReminderScheduler(
    private val context: Context,
    private val dao: RemindersDao,
    private val clock: AppClock,
    /** Звънчето на тази проява се поставя (и пак) — каквото е звъняло за нея досега, вече не важи. */
    private val onSet: suspend (eventId: String) -> Unit = {},
    /** Звънчетата са се променили — алармата ([ReminderAlarm]) се мести към най-близкото. */
    private val onChanged: () -> Unit = {},
) {
    val reminderIds: Flow<List<String>> = dao.observeIds().orOnDbError(emptyList())

    fun remindAt(event: Event): Long? {
        val date = event.date?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return null
        val time = event.time?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        val zone = clock.zone()
        val candidates = buildList {
            add(date.minusDays(1).atTime(18, 0).atZone(zone).toInstant().toEpochMilli())
            if (time != null) add(date.atTime(time).minusHours(2).atZone(zone).toInstant().toEpochMilli())
        }
        val now = clock.now().toEpochMilli()
        return candidates.filter { it > now }.minOrNull()
    }

    /** @return false, ако събитието вече е минало и напомняне е невъзможно. */
    suspend fun schedule(event: Event): Boolean {
        val at = remindAt(event) ?: return false
        onSet(event.id)
        val delay = at - clock.now().toEpochMilli()
        val request = OneTimeWorkRequestBuilder<EventReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KEY_TITLE to event.title, KEY_ID to event.id, KEY_AT to at))
            .addTag(tag(event.id))
            .build()
        // Едно име — бързо двойно докосване на звънчето не поставя две задачи.
        WorkManager.getInstance(context).enqueueUniqueWork(tag(event.id), ExistingWorkPolicy.REPLACE, request)
        // Android 16+: и живо известие 30 минути преди началото (ако часът е известен).
        EventLiveUpdates.schedule(context, event, clock.zone(), clock.now().toEpochMilli(), tag(event.id))
        // Известието е планирано и без записа — той само отбелязва звънчето на събитието.
        dbWrite { dao.upsert(EventReminderEntity(event.id, event.title, at)) }
        onChanged()
        return true
    }

    /** Само записът (звънчето) — задачата вече е изпълнена. */
    internal suspend fun forget(eventId: String) = dao.delete(eventId)

    suspend fun cancel(eventId: String) {
        WorkManager.getInstance(context).cancelAllWorkByTag(tag(eventId))
        EventLiveUpdates.cancel(context, eventId)
        dbWrite { dao.delete(eventId) }
        onChanged()
    }

    /**
     * Сверява звънчетата със свежия календар [fresh] (целия, и с миналите; [previous] — предишния,
     * ако е известен): решава [EventBells]. Без ново известие за преместената проява. Записите
     * на отдавна звъннали напомняния (от версии, които не ги триеха) също отпадат — само записът,
     * за да остане живото известие преди началото.
     */
    suspend fun reconcile(fresh: List<Event>, previous: List<Event>?) {
        val rows = try {
            dao.all()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return
        }
        val now = clock.now().toEpochMilli()
        val bells = rows.mapTo(mutableSetOf()) { it.eventId }
        for (r in rows) {
            // Старите ключове са работа на [migrateLegacy].
            if (EventKeys.isLegacy(r.eventId)) continue
            if (r.remindAtMillis < now - FIRED_GRACE_MS) {
                dbWrite { forget(r.eventId) }
                continue
            }
            when (val fate = EventBells.decide(r.eventId, r.title, fresh, previous, clock.today())) {
                EventBells.Fate.Keep -> Unit
                EventBells.Fate.Drop -> cancel(r.eventId)
                is EventBells.Fate.Move -> whole {
                    cancel(r.eventId)
                    if (fate.event.id !in bells && schedule(fate.event)) bells += fate.event.id
                }
            }
        }
    }

    /**
     * Последна проверка в часа на напомнянето, само по кеша [cached]: `false` — проявата вече не е
     * на тази дата и известие не бива да идва (напомнянето се мести или отпада). Без отмяна на
     * задачите — вика се от самата задача.
     */
    internal suspend fun stillOn(id: String, title: String, cached: List<Event>): Boolean {
        val fate = EventBells.decide(id, title, cached, null, clock.today())
        if (fate == EventBells.Fate.Keep) return true
        whole {
            dbWrite { forget(id) }
            if (fate is EventBells.Fate.Move) {
                val known = runCatching { dao.all().any { it.eventId == fate.event.id } }.getOrDefault(false)
                if (!known) schedule(fate.event)
            }
        }
        return false
    }

    /**
     * Звънчето се мести наведнъж: проверката спира, щом мрежата падне или екранът се затвори, а между „махни старото“ и
     * „сложи новото“ то би изчезнало завинаги.
     */
    private suspend fun whole(move: suspend () -> Unit) = withContext(NonCancellable) { move() }

    internal fun tag(id: String) = "event-reminder:" + id.hashCode()

    /**
     * Напомнянията (звънчетата) от по-стара версия са по поредния номер от сайта („event-07“),
     * който се мени при всяка промяна на календара. Всяко се преназначава към проявата със
     * същото заглавие, която започва в деня на напомнянето или на следващия (напомнянето е в
     * 18:00 предния ден или 2 ч. преди началото), — само ако тя е една. Иначе напомнянето се
     * премахва: по-добре без звънче, отколкото звънче на чужда проява.
     * @return колко са преназначени.
     */
    suspend fun migrateLegacy(events: List<Event>): Int {
        val all = try {
            dao.all()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return 0
        }
        // Звънче, вече поставено и на новия ключ, не се планира втори път.
        val current = all.map { it.eventId }.filterNot { EventKeys.isLegacy(it) }.toMutableSet()
        var moved = 0
        for (r in all.filter { EventKeys.isLegacy(it.eventId) }) {
            val day = Instant.ofEpochMilli(r.remindAtMillis).atZone(clock.zone()).toLocalDate()
            val match = EventKeys.match(r.title, setOf(day, day.plusDays(1)), events)
            whole {
                cancel(r.eventId)
                if (match != null && match.id !in current && schedule(match)) {
                    current += match.id
                    moved++
                }
            }
        }
        return moved
    }

    companion object {
        const val KEY_TITLE = "title"
        const val KEY_ID = "id"
        const val KEY_AT = "at"
        /** Напомняне с толкова минал час вече е звъннало (задачите може да закъснеят с часове, не с ден). */
        private const val FIRED_GRACE_MS = 24 * 60 * 60 * 1000L
    }
}

/**
 * Звънчето звъни. Вика се от алармата ([ReminderAlarm]) и от резервната задача ([EventReminderWorker]), под едно
 * заключване и веднъж за момент ([org.chyavorec.app.data.local.SettingsStore.eventBellRung]).
 */
internal object EventBell {
    private val lock = Mutex()

    /** [at] — моментът на напомнянето; `null` — задача, поставена от версия, която не го е пазила. */
    suspend fun ring(context: Context, c: AppContainer, title: String, eventId: String, at: Long?, imageTimeoutMs: Long) = lock.withLock {
        // Настройки › Известия › „Събития“ (напомнянията за събития) е изключено — нищо, както и
        // живото известие ([EventLiveUpdateWorker]). Часът на напомнянето мина и задачата приключва,
        // затова и звънчето се изключва: иначе изглеждаше включено, без да може да звънне.
        if (safely { c.settings.current().notifyEvents } == false) {
            forget(c, eventId)
            return@withLock
        }
        if (safely { c.settings.eventBellRung(eventId, at) } == true) return@withLock
        var id = eventId
        // Напомняне от по-стара версия (поредният номер от сайта): само ако днес или утре наистина
        // има проява с това заглавие — иначе нищо (не и известие към чужда проява).
        var legacyMatch: Event? = null
        if (EventKeys.isLegacy(eventId)) {
            val today = c.clock.today()
            legacyMatch = safely { c.eventsRepository.cachedCurrent()?.data ?: (c.eventsRepository.events(false) as? Outcome.Success)?.value?.data }
                ?.let { EventKeys.match(title, setOf(today, today.plusDays(1)), it) }
            forget(c, eventId)
            id = legacyMatch?.id ?: return@withLock
        } else if (id.isNotBlank()) {
            // Календарът се е променил след поставянето на звънчето (или денят вече е минал — и без календар).
            val cached = safely { c.eventsRepository.cached()?.data }.orEmpty()
            if (!c.reminders.stillOn(id, title, cached)) return@withLock
        }
        val notificationId = NotificationIds.event(id)
        // Събитието от кеша (без мрежа) — за снимката и бутоните; без него — само текст.
        val event = if (id.isNotBlank() && Notifier.canNotify(context)) legacyMatch ?: safely { c.eventsRepository.find(id) } else null
        val now = c.clock.now()
        val zone = c.clock.zone()
        val start = event?.let { EventLiveWindow.startMillis(it, zone) }
        // Закъсняло до след началото (телефонът е бил изключен) — вече няма за какво да напомня.
        if (start != null && start <= now.toEpochMilli()) {
            forget(c, eventId)
            return@withLock
        }
        val image = event?.let { withTimeoutOrNull(imageTimeoutMs) { RichNotifications.image(context, c, it.imageUrl) } }
        // Оттук нататък — докрай: записано като звъннало, но непоказано напомняне би се изгубило.
        withContext(NonCancellable) {
            safely { c.settings.addEventBellRung(eventId, at ?: now.toEpochMilli(), now.toEpochMilli()) }
            // Звънчето изчезва след напомнянето — „Утре: …“ да не повтори същата проява тази вечер.
            event?.date?.let { date -> safely { c.settings.addTomorrowReminded(listOf(TomorrowReminder.key(event, date.take(10)))) } }
            // Докосването отваря самото събитие (под него — списъкът със събития).
            Notifier.show(
                context, Channel.EVENTS, notificationId,
                context.getString(R.string.notif_event_reminder), title,
                if (id.isNotBlank()) DeepLinks.event(id) else DeepLinks.EVENTS,
                actions = event?.let { RichNotifications.eventActions(context, it, zone, notificationId) }.orEmpty(),
                image = image,
                // Закъсняло до нощта — без звук; сутринта е в лентата. Но ако самият обещан час е нощем (ранна екскурзия) — звъни.
                silent = LoanReminderPlan.isQuiet(now, zone) && (at == null || !LoanReminderPlan.isQuiet(Instant.ofEpochMilli(at), zone)),
            )
            // Напомнянето звънна — звънчето се изключва (живото известие преди началото не зависи от записа).
            if (legacyMatch == null) forget(c, eventId)
        }
    }

    private suspend fun forget(c: AppContainer, id: String) {
        if (id.isNotBlank()) dbWrite { c.reminders.forget(id) }
    }

    private suspend fun <T> safely(block: suspend () -> T?): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}

/** Резервата на алармата: звъни, ако тя не го е направила вече ([EventBell]). */
class EventReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val title = inputData.getString(ReminderScheduler.KEY_TITLE) ?: return Result.success()
        val c = (applicationContext as? AppContainerOwner)?.appContainer ?: return Result.success()
        EventBell.ring(
            applicationContext, c, title, inputData.getString(ReminderScheduler.KEY_ID).orEmpty(),
            inputData.getLong(ReminderScheduler.KEY_AT, 0L).takeIf { it > 0 }, RichNotifications.IMAGE_TIMEOUT_MS,
        )
        return Result.success()
    }
}
