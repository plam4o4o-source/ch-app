package org.chyavorec.app.push

import android.app.Notification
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.messages.MessagePollWorker
import org.chyavorec.app.messages.MessageWorker
import org.chyavorec.app.notifications.Channel
import org.chyavorec.app.notifications.NewsCheck
import org.chyavorec.app.notifications.NotificationIds
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.core.FixedClock
import org.chyavorec.domain.model.PushMessage
import org.chyavorec.domain.model.PushTopic
import org.chyavorec.domain.model.RemoteFlags
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.IOException
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Известията през Firebase: показване, едно на публикация, тихи часове и темите според настройките. */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class)
class PushTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val nm get() = app.getSystemService(NotificationManager::class.java)
    private val wm get() = WorkManager.getInstance(app)
    private val backend = TestBackend()
    private val firebase = FakePush()
    private val id = "p-" + UUID.randomUUID()
    /** Пладне по часа на машината — тихите часове са по часа на телефона. */
    private val noon = LocalDateTime.of(2026, 10, 17, 12, 0).atZone(ZoneId.systemDefault()).toInstant()
    private lateinit var c: AppContainer

    private class FakePush : PushTransport {
        val calls = mutableListOf<String>()
        var offline = false
        override var available = true
        /** Стъпката [name] стига до Google, но отговорът ѝ чака. */
        var waiting: String? = null
        val reached = CompletableDeferred<Unit>()
        val answer = CompletableDeferred<Unit>()
        private suspend fun call(name: String) {
            if (offline) throw IOException("offline")
            calls += name
            if (name == waiting) { reached.complete(Unit); answer.await() }
        }
        override suspend fun register() = call("register")
        override suspend fun subscribe(topic: PushTopic) = call("+" + topic.id)
        override suspend fun unsubscribe(topic: PushTopic) = call("-" + topic.id)
        override suspend fun unregister() = call("unregister")
    }

    private fun containerAt(now: Instant) {
        c = backend.container(app, FixedClock(now), push = firebase)
        app.container = c
    }

    @Before fun setUp() = runBlocking<Unit> {
        WorkManagerTestInitHelper.initializeTestWorkManager(app, Configuration.Builder().setExecutor(SynchronousExecutor()).build())
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        containerAt(noon)
        with(c.settings) {
            setNotifyNews(true); setNotifyEvents(true); setNotifyMessages(true)
            setPushTest(false); setPushTopics(null, 0); setSeenNewsIds(listOf("old"))
            setMessagesInitialized()
        }
    }

    @After fun tearDown() = runBlocking<Unit> {
        with(c.settings) { setNotifyNews(true); setNotifyEvents(true); setNotifyMessages(true); setPushTest(false); setPushTopics(null, 0); setRemote("{}", 0) }
        backend.shutdown()
    }

    private fun push(type: String, sendId: String = "s-$id", vararg more: Pair<String, String>) = PushMessage.parse(
        mapOf("v" to "1", "type" to type, "id" to id, "title" to "Коледен концерт", "body" to "20 декември, 18:00", "sendId" to sendId, "sentAt" to noon.toString()) + more,
    )!!

    private fun receive(m: PushMessage) = runBlocking { PushInbox.receive(app, c, m) }
    private fun shown() = nm.activeNotifications.toList()
    private fun link(n: Notification) = shadowOf(n.contentIntent).savedIntent.getStringExtra(Notifier.EXTRA_DEEP_LINK)
    private fun text(n: Notification) = n.extras.getCharSequence(Notification.EXTRA_TEXT).toString()

    @Test fun emergencySwitchStopsFirebaseAndKeepsThePolling() = runBlocking<Unit> {
        assertTrue(PushTopicSync.sync(app, c))
        assertTrue("register" in firebase.calls)
        c.settings.setRemote(RemoteFlags.encode(mapOf(RemoteFlags.PUSH to "false")), 1)
        assertTrue(PushTopicSync.sync(app, c))
        assertEquals("unregister", firebase.calls.last())
        assertEquals(PushInbox.Result.IGNORED, receive(push("news")))
        assertTrue(shown().isEmpty())
        MessagePollWorker.schedule(app, c)
        assertTrue(wm.getWorkInfosForUniqueWork(MessagePollWorker.NAME).get().any { !it.state.isFinished })
        // Включено отново — абонира се пак.
        c.settings.setRemote("{}", 2)
        assertTrue(PushTopicSync.sync(app, c))
        assertTrue("+news" in firebase.calls.takeLastWhile { it != "unregister" })
    }

    @Test fun everyKindGoesToItsChannelAndOpensThePublication() {
        for ((type, channel, link) in listOf(
            Triple("news", Channel.NEWS, DeepLinks.article(id)), Triple("event", Channel.EVENTS, DeepLinks.event(id)), Triple("message", Channel.MESSAGES, DeepLinks.message(id)),
        )) {
            nm.cancelAll()
            assertEquals(PushInbox.Result.SHOWN, receive(push(type, "s-$type-$id")))
            val n = shown().single().notification
            assertEquals(channel.id, n.channelId)
            assertEquals(link, link(n))
            assertTrue(text(n).isNotBlank())
        }
        nm.cancelAll()
        receive(push("message", "s-high-$id", "id" to "$id-h", "priority" to "high"))
        assertEquals(Channel.MESSAGES_IMPORTANT.id, shown().single().notification.channelId)
    }

    @Test fun oneSendingIsShownOnceEvenWhenDeliveredConcurrently() = runBlocking<Unit> {
        val results = List(4) { async(Dispatchers.Default) { PushInbox.receive(app, c, push("event")) } }.awaitAll()
        assertEquals(1, results.count { it == PushInbox.Result.SHOWN })
        nm.cancelAll()
        assertEquals(PushInbox.Result.IGNORED, receive(push("event")))
        assertTrue(shown().isEmpty())
    }

    @Test fun newsAlreadyFoundByTheCheckIsNotRepeated() = runBlocking<Unit> {
        c.settings.setSeenNewsIds(listOf(id, "old"))
        assertEquals(PushInbox.Result.IGNORED, receive(push("news")))
        // Изрично повторена от администратора — да.
        assertEquals(PushInbox.Result.SHOWN, receive(push("news", "s2-$id", "resend" to "1")))
    }

    @Test fun theCheckDoesNotRepeatAPushedNews() = runBlocking<Unit> {
        backend.json("/data/news.json", """[{"id":"$id","title":"Коледен концерт","date":"2026-10-17","category":"Новини","excerpt":"","content":"<p>x</p>"},
            {"id":"old","title":"Стара","date":"2026-10-01","category":"Новини","excerpt":"","content":"<p>x</p>"}]""")
        receive(push("news"))
        assertEquals(1, shown().size)
        nm.cancelAll()
        assertTrue(NewsCheck.run(app, c) { _, _ -> true })
        assertTrue(shown().isEmpty())
        assertTrue(id in c.settings.seenNewsIds().orEmpty())
    }

    @Test fun messagesShareTheSeenListWithTheCheck() = runBlocking<Unit> {
        backend.json("/data/app-messages.json", """[{"id":"$id","title":"Събрание","body":"Утре","audience":"all","createdAt":"$noon"}]""")
        receive(push("message"))
        nm.cancelAll()
        MessageWorker.refreshAndNotify(app, c, includePersonal = false)
        assertTrue(shown().isEmpty())
        // И обратното: вече прочетено в приложението — без известие.
        c.settings.addReadMessages(listOf("$id-r"))
        assertEquals(PushInbox.Result.IGNORED, receive(push("message", "s3-$id", "id" to "$id-r")))
    }

    @Test fun membersOnlyMessageRunsTheUsualCheckInsteadOfShowing() {
        assertEquals(PushInbox.Result.SYNC, receive(push("message", "s-m-$id", "members" to "1", "title" to "", "body" to "")))
        assertTrue(shown().isEmpty())
        assertEquals(1, wm.getWorkInfosForUniqueWork(PushWorker.SYNC_NAME).get().size)
    }

    @Test fun nightWaitsUntilMorningThenShowsOnce() = runBlocking<Unit> {
        val night = LocalDateTime.of(2026, 10, 17, 23, 0).atZone(ZoneId.systemDefault()).toInstant()
        containerAt(night)
        val m = push("news")
        assertEquals(PushInbox.Result.DEFERRED, receive(m))
        assertEquals(PushInbox.Result.DEFERRED, receive(m))
        assertTrue(shown().isEmpty())
        val work = wm.getWorkInfosForUniqueWork("push-show-" + m.sendId).get().single()
        assertEquals(WorkInfo.State.ENQUEUED, work.state)
        // Със секунда запас — да не тръгне миг преди края на тихите часове.
        assertEquals(9 * 60 * 60 * 1000L + 1_000, work.initialDelayMillis)
        // Изрично спешното — веднага.
        assertEquals(PushInbox.Result.SHOWN, receive(push("message", "s-u-$id", "urgent" to "1", "id" to "$id-u")))
        nm.cancelAll()
        // Сутринта задачата го показва; второ пускане — не.
        containerAt(night.plusSeconds(9 * 60 * 60))
        repeat(2) { TestListenableWorkerBuilder<PushWorker>(app).setInputData(PushWorker.data(PushWorker.MODE_SHOW, m)).build().doWork() }
        assertEquals(DeepLinks.article(id), link(shown().single().notification))
    }

    /** Тръгнала още в тихите часове (часовникът на телефона е сверен назад), задачата се отлага пак, а не се губи. */
    @Test fun taskStartedTooEarlyIsPutOffAgain() = runBlocking<Unit> {
        val night = LocalDateTime.of(2026, 10, 17, 23, 0).atZone(ZoneId.systemDefault()).toInstant()
        containerAt(night)
        val m = push("news")
        receive(m)
        val name = "push-show-" + m.sendId
        containerAt(night.plusSeconds(8 * 60 * 60 + 59 * 60)) // 7:59
        WorkManagerTestInitHelper.getTestDriver(app)!!.setInitialDelayMet(wm.getWorkInfosForUniqueWork(name).get().single().id)
        await { wm.getWorkInfosForUniqueWork(name).get().let { l -> l.size == 2 && l.count { it.state.isFinished } == 1 } }
        assertTrue(shown().isEmpty())
        val again = wm.getWorkInfosForUniqueWork(name).get().single { !it.state.isFinished }
        assertEquals(61_000L, again.initialDelayMillis)
        containerAt(night.plusSeconds(9 * 60 * 60 + 1))
        WorkManagerTestInitHelper.getTestDriver(app)!!.setInitialDelayMet(again.id)
        await { shown().size == 1 }
    }

    private suspend fun await(condition: () -> Boolean) = withTimeout(10_000) { while (!condition()) delay(20) }

    /** Бавна проверка на сайта държи реда, а услугата на FCM има секунди: известието се поема от задачата и излиза веднъж. */
    @Test fun noticeDuringASlowCheckIsNotLost() = runBlocking<Unit> {
        val asked = CountDownLatch(1)
        val release = CountDownLatch(1)
        backend.routes["/data/news.json"] = {
            asked.countDown()
            release.await(8, TimeUnit.SECONDS)
            MockResponse().setBody("""[{"id":"old","title":"Стара","date":"2026-10-01","category":"Новини","excerpt":"","content":"<p>x</p>"}]""")
        }
        val check = launch(Dispatchers.Default) { NewsCheck.run(app, c) { _, _ -> true } }
        withContext(Dispatchers.IO) { asked.await(5, TimeUnit.SECONDS) }
        val m = push("news")
        assertEquals(PushInbox.Result.DEFERRED, PushInbox.deliver(app, c, m, 200))
        assertTrue(shown().isEmpty())
        release.countDown()
        check.join()
        await { shown().size == 1 }
        nm.cancelAll()
        assertEquals(PushInbox.Result.IGNORED, receive(m))
        assertTrue(NewsCheck.run(app, c) { _, _ -> true })
        assertTrue(shown().isEmpty())
    }

    /** Спрян процес/изтекло време между „отбелязано“ и „показано“ — известието пак излиза. */
    @Test fun claimedNoticeIsAlwaysShown() = runBlocking<Unit> {
        for (announce in listOf(NewsCheck::announcePush, MessageWorker::announcePush)) {
            val claimed = CompletableDeferred<Unit>()
            val go = CompletableDeferred<Unit>()
            var shown = 0
            val job = launch(Dispatchers.Default) { announce(c, "$id-c", false, { claimed.complete(Unit); go.await(); true }) { shown++ } }
            claimed.await()
            job.cancel()
            go.complete(Unit)
            job.join()
            assertEquals(1, shown)
        }
    }

    /** Извикано от Firebase през нощта: обикновеното се проверява сутринта, изрично спешното — веднага. */
    @Test fun nightSyncShowsOnlyTheUrgent() = runBlocking<Unit> {
        containerAt(LocalDateTime.of(2026, 10, 17, 23, 0).atZone(ZoneId.systemDefault()).toInstant())
        backend.json("/data/app-messages.json", """[{"id":"$id","title":"Събрание","body":"Утре","audience":"all","createdAt":"$noon"}]""")
        suspend fun sync(urgent: Boolean) = TestListenableWorkerBuilder<PushWorker>(app)
            .setInputData(workDataOf("mode" to PushWorker.MODE_SYNC, "urgentSync" to urgent)).build().doWork()
        sync(urgent = false)
        assertEquals(0, backend.count("/data/app-messages.json"))
        assertTrue(shown().isEmpty())
        val morning = wm.getWorkInfosForUniqueWork(PushWorker.SYNC_NAME).get().single()
        assertEquals(Duration.ofHours(9).toMillis() + PushInbox.MARGIN_MS, morning.initialDelayMillis, "отложената проверка не е насрочена за 8:00")
        sync(urgent = true)
        assertEquals(NotificationIds.message(id), shown().single().id)
        // Спешното за членове носи знака до задачата.
        receive(push("message", "s-mu-$id", "members" to "1", "urgent" to "1", "title" to "", "body" to ""))
        assertEquals(1, wm.getWorkInfosForUniqueWork(PushWorker.SYNC_NAME + "-urgent").get().size)
        assertEquals(listOf(morning.id), wm.getWorkInfosForUniqueWork(PushWorker.SYNC_NAME).get().map { it.id })
    }

    @Test fun switchedOffKindPermissionAndStaleAreIgnored() = runBlocking<Unit> {
        c.settings.setNotifyEvents(false)
        assertEquals(PushInbox.Result.IGNORED, receive(push("event")))
        assertEquals(PushInbox.Result.IGNORED, receive(push("news", "s-old-$id", "sentAt" to noon.minusSeconds(4 * 86_400).toString())))
        shadowOf(nm).setNotificationsEnabled(false)
        assertEquals(PushInbox.Result.IGNORED, receive(push("news", "s-p-$id")))
        assertTrue(shown().isEmpty())
    }

    @Test fun testNoticeOnlyOnATestDeviceAndLeavesTheRealOneAlone() = runBlocking<Unit> {
        val t = push("news", "t-$id", "test" to "1")
        assertEquals(PushInbox.Result.IGNORED, receive(t))
        c.settings.setPushTest(true)
        assertEquals(PushInbox.Result.SHOWN, receive(t))
        assertEquals(NotificationIds.PUSH_TEST, shown().single().id)
        assertFalse(id in c.settings.seenNewsIds().orEmpty())
        assertEquals(PushInbox.Result.SHOWN, receive(push("news")))
    }

    @Test fun enrichingUpdatesSilentlyAndNeverRevivesADismissedNotice() = runBlocking<Unit> {
        backend.json("/data/news.json", """[{"id":"$id","title":"Коледен концерт","date":"2026-10-17","category":"Новини","excerpt":"","content":"<p>x</p>"}]""")
        val m = push("news")
        receive(m)
        PushInbox.enrich(app, c, m)
        assertTrue(shown().single().notification.actions.orEmpty().isNotEmpty())
        nm.cancelAll()
        PushInbox.enrich(app, c, m)
        assertTrue(shown().isEmpty())
    }

    @Test fun topicsFollowTheSettings() = runBlocking<Unit> {
        assertTrue(PushTopicSync.sync(app, c))
        assertEquals(listOf("register", "+news", "+events", "+announcements"), firebase.calls)
        firebase.calls.clear()
        assertTrue(PushTopicSync.sync(app, c))
        assertEquals(emptyList(), firebase.calls)
        c.settings.setNotifyNews(false)
        PushTopicSync.sync(app, c)
        assertEquals(listOf("register", "-news"), firebase.calls)
        // Всичко изключено — и регистрацията се маха, веднъж.
        firebase.calls.clear()
        c.settings.setNotifyEvents(false); c.settings.setNotifyMessages(false)
        repeat(2) { PushTopicSync.sync(app, c) }
        assertEquals(listOf("unregister"), firebase.calls)
    }

    @Test fun nothingIsRegisteredWithoutPermission() = runBlocking<Unit> {
        shadowOf(nm).setNotificationsEnabled(false)
        assertTrue(PushTopicSync.sync(app, c))
        assertEquals(emptyList(), firebase.calls)
    }

    @Test fun offlineIsFinishedLater() = runBlocking<Unit> {
        firebase.offline = true
        PushTopicSync.syncOrSchedule(app, c)
        assertNull(c.settings.pushTopics())
        assertEquals(1, wm.getWorkInfosForUniqueWork(PushTopicWorker.NAME).get().count { !it.state.isFinished })
        firebase.offline = false
        TestListenableWorkerBuilder<PushTopicWorker>(app).build().doWork()
        assertEquals(setOf(PushTopic.NEWS, PushTopic.EVENTS, PushTopic.ANNOUNCEMENTS), c.settings.pushTopics()?.topics)
    }

    /** Затворен екран (или спрян процес) по средата: регистрацията е стигнала до Google — при изключване пак се маха. */
    @Test fun interruptedRegistrationIsRemembered() = runBlocking<Unit> {
        firebase.waiting = "register"
        val job = launch(Dispatchers.Default) { PushTopicSync.sync(app, c) }
        firebase.reached.await()
        job.cancelAndJoin()
        firebase.waiting = null
        with(c.settings) { setNotifyNews(false); setNotifyEvents(false); setNotifyMessages(false) }
        assertTrue(PushTopicSync.sync(app, c))
        assertEquals(listOf("register", "unregister"), firebase.calls)
    }

    /** „Напред“ във въведението секунда след разрешението: започнатото продължава в приложението. */
    @Test fun leavingTheScreenDoesNotStopTheSubscription() = runBlocking<Unit> {
        firebase.waiting = "register"
        val screen = CoroutineScope(Job() + Dispatchers.Default)
        val started = CompletableDeferred<Job>()
        screen.launch { started.complete(PushTopicSync.request(app, c)) }
        firebase.reached.await()
        screen.cancel()
        firebase.answer.complete(Unit)
        started.await().join()
        assertEquals(setOf(PushTopic.NEWS, PushTopic.EVENTS, PushTopic.ANNOUNCEMENTS), c.settings.pushTopics()?.topics)
    }

    /** Спрян в системните настройки канал — без темата му: известието само би събудило телефона. */
    @Test fun channelBlockedInTheSystemHasNoTopic() = runBlocking<Unit> {
        fun block(channel: Channel) = nm.createNotificationChannel(android.app.NotificationChannel(channel.id, "x", NotificationManager.IMPORTANCE_NONE))
        block(Channel.EVENTS)
        block(Channel.MESSAGES)
        assertEquals(setOf(PushTopic.NEWS, PushTopic.ANNOUNCEMENTS), PushTopicSync.wanted(app, c))
        block(Channel.MESSAGES_IMPORTANT)
        assertEquals(setOf(PushTopic.NEWS), PushTopicSync.wanted(app, c))
    }

    @Test fun onlyAChangedRegistrationSubscribesAgain() = runBlocking<Unit> {
        c.settings.setPushRegistration("start")
        PushTopicSync.onNewRegistration(app, c, "one-$id")
        PushTopicSync.sync(app, c)
        firebase.calls.clear()
        // Google потвърждава същата регистрация (и след всяко наше register) — без нов кръг.
        repeat(3) { PushTopicSync.onNewRegistration(app, c, "one-$id") }
        PushTopicSync.sync(app, c)
        assertEquals(emptyList(), firebase.calls)
        PushTopicSync.onNewRegistration(app, c, "two-$id")
        assertEquals(1, wm.getWorkInfosForUniqueWork(PushTopicWorker.NAME).get().count { !it.state.isFinished })
        TestListenableWorkerBuilder<PushTopicWorker>(app).build().doWork()
        assertEquals(listOf("register", "+news", "+events", "+announcements"), firebase.calls)
        // Сменена и веднага изключена — и новата регистрация се маха.
        firebase.calls.clear()
        PushTopicSync.onNewRegistration(app, c, "three-$id")
        with(c.settings) { setNotifyNews(false); setNotifyEvents(false); setNotifyMessages(false) }
        PushTopicSync.sync(app, c)
        assertEquals(listOf("unregister"), firebase.calls)
    }

    @Test fun withoutFirebaseNothingHappens() = runBlocking<Unit> {
        firebase.available = false
        PushTopicSync.syncOrSchedule(app, c)
        assertEquals(emptyList(), firebase.calls)
        assertTrue(wm.getWorkInfosForUniqueWork(PushTopicWorker.NAME).get().isEmpty())
    }
}
