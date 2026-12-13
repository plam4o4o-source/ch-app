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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.chyavorec.app.TestBackend
import org.chyavorec.app.TestResources
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.EventReminderEntity
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.navigation.LaunchIntents
import org.chyavorec.app.ui.navigation.PinnedShortcuts
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.Event
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Стабилните ключове на събитията и превключвателят „Събития“ (вълна 29):
 * - звънче от по-стара версия („event-72“) се преназначава към същата проява или отпада;
 * - закачен пряк път към „event-NN“ — към същата проява или изключен (не към чужда);
 * - задача за напомняне със стар ключ показва известие само за истинската проява;
 * - с изключени „Събития“ напомнянето (звънчето) не идва — като живото известие.
 * Данните са реалните файлове от сайта (javora/index.json от 12.12.2026 и data/events-2027.json).
 */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class)
class EventKeysMigrationTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val nm get() = app.getSystemService(NotificationManager::class.java)
    private val backend = TestBackend()
    private val sofia = ZoneId.of("Europe/Sofia")

    private val ignazhden = "ev:2026-12-20:игнажден"

    private fun start(at: String): FixedClock {
        val clock = FixedClock(Instant.parse(at))
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.json("/javora/index.json", TestResources.text("site-index-2026-12.json"))
        backend.json("/data/events-2027.json", TestResources.text("site-events-2027.json"))
        app.container = backend.container(app, clock)
        WorkManagerTestInitHelper.initializeTestWorkManager(app, Configuration.Builder().setExecutor(SynchronousExecutor()).build())
        app.getSharedPreferences("event-keys", android.content.Context.MODE_PRIVATE).edit().clear().commit()
        runBlocking { app.container.settings.setNotifyEvents(true) }
        return clock
    }

    @After fun tearDown() = backend.shutdown()

    private fun millis(local: String) = LocalDateTime.parse(local).atZone(sofia).toInstant().toEpochMilli()

    private fun work(tag: String): List<WorkInfo> = WorkManager.getInstance(app).getWorkInfosByTag(tag).get()

    private suspend fun runReminder(id: String, title: String) {
        TestListenableWorkerBuilder<EventReminderWorker>(app)
            .setInputData(workDataOf(ReminderScheduler.KEY_TITLE to title, ReminderScheduler.KEY_ID to id))
            .build()
            .doWork()
    }

    // ------------------------------------------------------------------ L4: превключвателят

    @Test fun eventsSwitchOffSilencesTheBellReminder() = runBlocking<Unit> {
        start("2026-12-19T16:00:00Z")
        assertIs<Outcome.Success<*>>(app.container.eventsRepository.events(force = true))
        app.container.database.reminders().upsert(EventReminderEntity(ignazhden, "Игнажден", millis("2026-12-19T18:00")))
        app.container.settings.setNotifyEvents(false)
        runReminder(ignazhden, "Игнажден")
        assertTrue(nm.activeNotifications.none { it.notification.channelId == Channel.EVENTS.id }, "изключени „Събития“ — без напомняне")
        // Часът мина без напомняне — звънчето не остава „включено“ напразно.
        assertTrue(ignazhden !in app.container.reminders.reminderIds.first(), "потиснатото напомняне изключва звънчето")
        // „Събития“ е включено отново — следващото напомняне идва.
        app.container.settings.setNotifyEvents(true)
        runReminder(ignazhden, "Игнажден")
        assertEquals(1, nm.activeNotifications.count { it.id == NotificationIds.event(ignazhden) })
    }

    // ------------------------------------------------------------------ L3: стари ключове

    @Test fun legacyReminderTaskOnlyNotifiesForTheRealEvent() = runBlocking<Unit> {
        start("2026-12-19T16:00:00Z")
        assertIs<Outcome.Success<*>>(app.container.eventsRepository.events(force = true))
        // „event-72“ (Игнажден) в 18:00 на 19.12 — проявата е утре: известие с новия ключ.
        runReminder("event-72", "Игнажден")
        assertEquals(1, nm.activeNotifications.count { it.id == NotificationIds.event(ignazhden) })
        assertTrue(nm.activeNotifications.none { it.id == NotificationIds.event("event-72") })
        // „event-03“ (Джек Лондон, „превъртен“ в 2027) — такава проява няма: нищо.
        nm.cancelAll()
        runReminder("event-03", "Джек Лондон")
        assertTrue(nm.activeNotifications.isEmpty())
    }

    @Test fun legacyRemindersAreMovedOrDropped() = runBlocking<Unit> {
        start("2026-12-13T10:00:00Z")
        val dao = app.container.database.reminders()
        val reminders = app.container.reminders
        // Звънчетата от по-старата версия — с поредния номер от сайта; и задачите им.
        dao.upsert(EventReminderEntity("event-72", "Игнажден", millis("2026-12-19T18:00")))
        dao.upsert(EventReminderEntity("event-03", "Джек Лондон", millis("2027-01-11T18:00")))
        dao.upsert(EventReminderEntity("event-25", "Лазаровден", millis("2027-04-03T18:00")))
        reminders.schedule(Event("event-72", "Игнажден", "2026-12-20", sourceUrl = "https://chyavorec.org/events"))
        assertEquals(1, work(reminders.tag("event-72")).count { it.state == WorkInfo.State.ENQUEUED })

        EventKeyMigration.runOnce(app, app.container)

        // Игнажден → ключът на 20.12.2026; Джек Лондон (няма го в 2027) и Лазаровден на грешна дата — махнати.
        assertEquals(listOf(ignazhden), reminders.reminderIds.first())
        assertTrue(work(reminders.tag("event-72")).none { it.state == WorkInfo.State.ENQUEUED })
        assertEquals(1, work(reminders.tag(ignazhden)).count { it.state == WorkInfo.State.ENQUEUED })
        assertTrue(work(reminders.tag("event-03")).none { it.state == WorkInfo.State.ENQUEUED })
        // Веднъж: второто извикване не пипа нищо.
        dao.upsert(EventReminderEntity("event-99", "Друго", millis("2026-12-19T18:00")))
        EventKeyMigration.runOnce(app, app.container)
        assertTrue("event-99" in reminders.reminderIds.first())
    }

    @Test fun migrationWaitsForEventsWhenOffline() = runBlocking<Unit> {
        start("2026-12-13T10:00:00Z")
        backend.routes.remove("/javora/index.json")
        val dao = app.container.database.reminders()
        dao.upsert(EventReminderEntity("event-72", "Игнажден", millis("2026-12-19T18:00")))
        EventKeyMigration.runOnce(app, app.container)
        // Без събития нищо не се маха — опитва се при следващото стартиране.
        assertEquals(listOf("event-72"), app.container.reminders.reminderIds.first())
        backend.json("/javora/index.json", TestResources.text("site-index-2026-12.json"))
        EventKeyMigration.runOnce(app, app.container)
        assertEquals(listOf(ignazhden), app.container.reminders.reminderIds.first())
    }

    @Test fun legacyPinnedShortcutsPointToTheSameEventOrAreDisabled() = runBlocking<Unit> {
        start("2026-12-13T10:00:00Z")
        val events = (app.container.eventsRepository.events(force = true) as Outcome.Success).value.data
        // Старият кеш на събитията (дати „превъртени“), по който са закачени преките пътища.
        val old = listOf(
            Event("event-72", "Игнажден", "2026-12-20", sourceUrl = "https://chyavorec.org/events"),
            Event("event-03", "Джек Лондон", "2027-01-12", sourceUrl = "https://chyavorec.org/events"),
        )
        val links = listOf(
            "pin-event-a" to DeepLinks.event("event-72"),
            "pin-event-b" to DeepLinks.event("event-03"),
            // Непознат стар номер (липсва в стария кеш) — изключва се.
            "pin-event-c" to DeepLinks.event("event-50"),
            // Вече със стабилен ключ и към други екрани — не се пипат.
            "pin-event-d" to DeepLinks.event(ignazhden),
            "pin-events" to DeepLinks.EVENTS,
        )
        val plan = PinnedShortcuts.planLegacyEvents(links, old, events, java.time.LocalDate.of(2026, 12, 13))
        assertEquals(setOf("pin-event-a", "pin-event-b", "pin-event-c"), plan.keys)
        assertEquals(ignazhden, plan["pin-event-a"]?.id)
        assertNull(plan["pin-event-b"], "Джек Лондон няма в календара — не към чужда проява")
        assertNull(plan["pin-event-c"])
        // Новият пряк път (същият id) води до новия ключ.
        val moved = PinnedShortcuts.event(app, plan["pin-event-a"]!!, shortcutId = "pin-event-a")!!
        assertEquals("pin-event-a", moved.id)
        assertEquals(DeepLinks.event(ignazhden), LaunchIntents.linkOf(moved.intent, backend.base))
    }

    @Test fun migrationDropsTheLegacyCache() = runBlocking<Unit> {
        start("2026-12-13T10:00:00Z")
        val old = listOf(Event("event-72", "Игнажден", "2026-12-20", sourceUrl = "https://chyavorec.org/events"))
        app.container.publicCache.write("events:list", Json.encodeToString(ListSerializer(Event.serializer()), old))
        assertEquals(listOf("event-72"), app.container.eventsRepository.legacyCached()?.map { it.id })
        EventKeyMigration.runOnce(app, app.container)
        assertNull(app.container.eventsRepository.legacyCached())
    }
}
