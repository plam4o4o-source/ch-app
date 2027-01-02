package org.chyavorec.app.notifications

import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.work.workDataOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.EventReminderEntity
import org.chyavorec.app.data.local.RemindersDao
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.Event
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Звънчето следва календара на сайта (вълна 45): преместена проява — напомнянето е за новата дата,
 * отпаднала — няма напомняне; при грешка и при липсваща година нищо не се пипа. След като звънне,
 * звънчето се изключва, без „Утре: …“ да повтори същата проява.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class)
class EventReminderReconcileTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val nm get() = app.getSystemService(NotificationManager::class.java)
    private val backend = TestBackend()
    private val clock = FixedClock(Instant.parse("2026-11-02T08:00:00Z"))
    private val reminders get() = app.container.reminders

    private val title = "Вечер на поезията"
    private val old = "ev:2026-11-20:вечер-на-поезията"
    private val new = "ev:2026-11-27:вечер-на-поезията"

    @Before fun setUp() = runBlocking<Unit> {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        app.container = backend.container(app, clock)
        app.container.settings.setNotifyEvents(true)
        WorkManagerTestInitHelper.initializeTestWorkManager(app, Configuration.Builder().setExecutor(SynchronousExecutor()).build())
    }

    @After fun tearDown() = backend.shutdown()

    /** Проявите в индекса на сайта: „ден.месец“ и заглавие (час 18:30). */
    private fun site(vararg events: Pair<String, String>, year: Int = 2026) = backend.json(
        "/javora/index.json",
        """{"generated":"$year-11-01","docs":[""" + events.mapIndexed { i, (day, t) ->
            val (d, m) = day.split('.')
            """{"id":"event-$i","type":"event","title":"$t","url":"/events","day":"$d","monthNum":"$m","year":$year,"excerpt":"","time":"18:30"}"""
        }.joinToString(",") + "]}",
    )

    /** Индексът на сайта се помни в паметта 5 минути — времето минава, за да се тегли наистина. */
    private suspend fun refresh(): List<Event> {
        clock.advanceSeconds(6 * 60)
        return (app.container.eventsRepository.events(force = true) as Outcome.Success).value.data
    }

    private suspend fun bells() = reminders.reminderIds.first()

    private fun pending(id: String) =
        WorkManager.getInstance(app).getWorkInfosByTag(reminders.tag(id)).get().count { it.state == WorkInfo.State.ENQUEUED }

    private fun millis(local: String) = LocalDateTime.parse(local).atZone(ZoneId.of("Europe/Sofia")).toInstant().toEpochMilli()

    private suspend fun fire(id: String) {
        TestListenableWorkerBuilder<EventReminderWorker>(app)
            .setInputData(workDataOf(ReminderScheduler.KEY_TITLE to title, ReminderScheduler.KEY_ID to id))
            .build().doWork()
    }

    private suspend fun bellOn20th() {
        site("20.11" to title, "20.12" to "Игнажден")
        assertTrue(reminders.schedule(refresh().first { it.id == old }))
        assertEquals(listOf(old), bells())
        assertTrue(pending(old) > 0)
    }

    @Test fun movedEventMovesTheReminder() = runBlocking<Unit> {
        bellOn20th()
        site("27.11" to title, "20.12" to "Игнажден")
        refresh()
        assertEquals(listOf(new), bells())
        assertEquals(0, pending(old), "без известие преди старата дата")
        assertTrue(pending(new) > 0)
        assertEquals(millis("2026-11-26T18:00"), app.container.database.reminders().all().single().remindAtMillis)
        assertTrue(nm.activeNotifications.isEmpty(), "без ново известие за преместването")
    }

    /** Мрежата пада или екранът се затваря точно докато звънчето се мести: старото вече е изтрито, новото не бива да липсва. */
    @Test fun anInterruptedMoveKeepsTheBell() = runBlocking<Unit> {
        bellOn20th()
        val dao = app.container.database.reminders()
        val deleted = CompletableDeferred<Unit>()
        val busy = object : RemindersDao by dao {
            override suspend fun delete(id: String) {
                dao.delete(id)
                deleted.complete(Unit)
                delay(300)
            }
        }
        val moved = Event(id = new, title = title, date = "2026-11-27", time = "18:30", sourceUrl = "https://chyavorec.org/events")
        val check = launch(Dispatchers.Default) { ReminderScheduler(app, busy, clock).reconcile(listOf(moved), null) }
        deleted.await()
        check.cancelAndJoin()
        assertEquals(listOf(new), bells())
        assertTrue(pending(new) > 0)
    }

    @Test fun removedEventCancelsTheReminder() = runBlocking<Unit> {
        bellOn20th()
        site("20.12" to "Игнажден")
        refresh()
        assertTrue(bells().isEmpty())
        assertEquals(0, pending(old))
    }

    @Test fun failureOrMissingYearLeavesTheReminder() = runBlocking<Unit> {
        bellOn20th()
        backend.routes.remove("/javora/index.json")
        refresh() // кешът, с грешката
        assertEquals(listOf(old), bells())
        // Звънче за януари от календара за 2027, който временно го няма (404).
        val january = "ev:2027-01-21:бабинден"
        backend.json("/data/events-2027.json", """{"year":2027,"months":{"1":[{"day":"21","title":"Бабинден","desc":"","badge":""}]}}""")
        site("20.11" to title, "20.12" to "Игнажден")
        assertTrue(reminders.schedule(refresh().first { it.id == january }))
        backend.routes.remove("/data/events-2027.json")
        assertTrue(refresh().none { it.id == january })
        assertEquals(setOf(old, january), bells().toSet())
        assertTrue(pending(january) > 0)
    }

    @Test fun oldFiredBellsAreClearedOnRefresh() = runBlocking<Unit> {
        // Звънче от по-стара версия, която не триеше записа: напомнянето е звъннало преди дни.
        app.container.database.reminders().upsert(EventReminderEntity(old, title, millis("2026-10-30T18:00")))
        site("20.11" to title)
        refresh()
        assertTrue(bells().isEmpty())
    }

    @Test fun firedReminderTurnsTheBellOff() = runBlocking<Unit> {
        bellOn20th()
        clock.advanceSeconds((millis("2026-11-19T18:00") - clock.now().toEpochMilli()) / 1000)
        fire(old)
        assertEquals(1, nm.activeNotifications.count { it.id == NotificationIds.event(old) })
        assertTrue(bells().isEmpty())
        // Задачата за живото известие (Android 16+) не зависи от записа.
        assertEquals(1, WorkManager.getInstance(app).getWorkInfosForUniqueWork(EventLiveUpdates.uniqueName(old)).get().count { it.state == WorkInfo.State.ENQUEUED })
        // „Утре: …“ не повтаря проявата, за която току-що е имало напомняне.
        app.container.settings.setTomorrowReminder(true)
        WeeklyDigestStep.runTomorrow(app, app.container)
        assertEquals(1, nm.activeNotifications.size)
    }

    /** Сверяването не е минало, но кешът вече знае новата дата — задачата сама се отказва и мести звънчето. */
    @Test fun workerChecksTheCalendarBeforePosting() = runBlocking<Unit> {
        site("27.11" to title, "20.12" to "Игнажден")
        refresh()
        app.container.database.reminders().upsert(EventReminderEntity(old, title, millis("2026-11-19T18:00")))
        fire(old)
        assertTrue(nm.activeNotifications.isEmpty())
        assertEquals(listOf(new), bells())
        assertTrue(pending(new) > 0)
        // Отпаднала проява — нищо.
        site("20.12" to "Игнажден")
        refresh()
        app.container.database.reminders().upsert(EventReminderEntity(old, title, millis("2026-11-19T18:00")))
        fire(old)
        assertTrue(nm.activeNotifications.isEmpty())
        assertTrue(bells().isEmpty())
    }
}
