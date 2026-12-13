package org.chyavorec.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import org.chyavorec.app.R
import org.chyavorec.app.data.local.EventReminderEntity
import org.chyavorec.app.data.local.RemindersDao
import org.chyavorec.app.data.local.dbWrite
import org.chyavorec.app.data.local.orOnDbError
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.core.AppClock
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventKeys
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Локални напомняния за събития (без сървър): известие ден преди събитието в
 * 18:00, или 2 часа преди началото, ако събитието е днес/утре и часът е известен.
 * На Android 16+ — и живо известие от 30 минути преди началото ([EventLiveUpdates]).
 * Ключът е стабилният ключ на проявата ([EventKeys]); проява без обявен ден няма напомняне
 * ([remindAt] = null). Известие идва само с включени „Събития“ в Настройки › Известия.
 */
class ReminderScheduler(
    private val context: Context,
    private val dao: RemindersDao,
    private val clock: AppClock,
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
        val delay = at - clock.now().toEpochMilli()
        val request = OneTimeWorkRequestBuilder<EventReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KEY_TITLE to event.title, KEY_ID to event.id))
            .addTag(tag(event.id))
            .build()
        WorkManager.getInstance(context).enqueue(request)
        // Android 16+: и живо известие 30 минути преди началото (ако часът е известен).
        EventLiveUpdates.schedule(context, event, clock.zone(), clock.now().toEpochMilli(), tag(event.id))
        // Известието е планирано и без записа — той само отбелязва звънчето на събитието.
        dbWrite { dao.upsert(EventReminderEntity(event.id, event.title, at)) }
        return true
    }

    /** Само записът (звънчето) — задачата вече е изпълнена. */
    internal suspend fun forget(eventId: String) = dao.delete(eventId)

    suspend fun cancel(eventId: String) {
        WorkManager.getInstance(context).cancelAllWorkByTag(tag(eventId))
        EventLiveUpdates.cancel(context, eventId)
        dbWrite { dao.delete(eventId) }
    }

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
            cancel(r.eventId)
            if (match != null && match.id !in current && schedule(match)) {
                current += match.id
                moved++
            }
        }
        return moved
    }

    companion object {
        const val KEY_TITLE = "title"
        const val KEY_ID = "id"
    }
}

class EventReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val title = inputData.getString(ReminderScheduler.KEY_TITLE) ?: return Result.success()
        var id = inputData.getString(ReminderScheduler.KEY_ID).orEmpty()
        val c = (applicationContext as? AppContainerOwner)?.appContainer
        // Настройки › Известия › „Събития“ (напомнянията за събития) е изключено — нищо, както и
        // живото известие ([EventLiveUpdateWorker]). Часът на напомнянето мина и задачата приключва,
        // затова и звънчето се изключва: иначе изглеждаше включено, без да може да звънне.
        if (c != null && !eventsEnabled(c)) {
            if (id.isNotBlank()) dbWrite { c.reminders.forget(id) }
            return Result.success()
        }
        // Напомняне от по-стара версия (поредният номер от сайта): само ако днес или утре наистина
        // има проява с това заглавие — иначе нищо (не и известие към чужда проява).
        var legacyMatch: Event? = null
        if (EventKeys.isLegacy(id)) {
            val today = c?.clock?.today()
            legacyMatch = if (c != null && today != null) {
                safely { c.eventsRepository.cachedCurrent()?.data ?: (c.eventsRepository.events(false) as? Outcome.Success)?.value?.data }
                    ?.let { EventKeys.match(title, setOf(today, today.plusDays(1)), it) }
            } else null
            if (c != null) dbWrite { c.reminders.forget(id) }
            id = legacyMatch?.id ?: return Result.success()
        }
        val notificationId = NotificationIds.event(id)
        // Събитието от кеша (без мрежа) — за снимката и бутоните; без него — само текст.
        val event = if (c != null && id.isNotBlank() && Notifier.canNotify(applicationContext)) {
            legacyMatch ?: safely { c.eventsRepository.find(id) }
        } else null
        // Докосването отваря самото събитие (под него — списъкът със събития).
        Notifier.show(
            applicationContext, Channel.EVENTS, notificationId,
            applicationContext.getString(R.string.notif_event_reminder), title,
            if (id.isNotBlank()) DeepLinks.event(id) else DeepLinks.EVENTS,
            actions = if (c != null && event != null) RichNotifications.eventActions(applicationContext, event, c.clock.zone(), notificationId) else emptyList(),
            image = if (c != null && event != null) RichNotifications.image(applicationContext, c, event.imageUrl) else null,
        )
        return Result.success()
    }

    private suspend fun eventsEnabled(c: org.chyavorec.app.di.AppContainer): Boolean = safely { c.settings.current().notifyEvents } ?: true

    private suspend fun <T> safely(block: suspend () -> T?): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}
