package org.chyavorec.app.notifications

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationManager
import android.app.usage.UsageStatsManager
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.work.workDataOf
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.SettingsStore
import org.chyavorec.app.di.AppContainer
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.LoanReminderKind
import org.chyavorec.domain.model.MessagePollPolicy
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.TimeZone
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Срокът на книга и звънчето на проява имат собствена аларма ([ReminderAlarm]): поставена е за най-близкото, при
 * сработване го показва точно веднъж (резервната задача после мълчи) и се мести към следващото. На приложение, което
 * системата пуска само нощем, отложеното излиза сутринта.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class)
class ReminderAlarmTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val nm get() = app.getSystemService(NotificationManager::class.java)
    private val backend = TestBackend()
    private val clock = FixedClock(at("2026-10-15T12:00:00"))
    private val c get() = app.container

    /** Уникално за теста — дневникът на известията (DataStore) се споделя между тестовете. */
    private val loanId = "L-" + UUID.randomUUID()
    /** И проявата — звънналите звънчета се помнят в същия DataStore. */
    private val title = "Вечер " + UUID.randomUUID().toString().take(8)
    private lateinit var eventId: String
    private val zoneBefore: TimeZone = TimeZone.getDefault()

    private fun at(local: String): Instant = LocalDateTime.parse(local).atZone(ZoneId.of("Europe/Sofia")).toInstant()
    private fun clockTo(local: String) = clock.advanceSeconds((at(local).toEpochMilli() - clock.now().toEpochMilli()) / 1000)
    private fun bucket(value: Int) = shadowOf(app.getSystemService(UsageStatsManager::class.java)).setCurrentAppStandbyBucket(value)

    private fun alarms() = shadowOf(app.getSystemService(AlarmManager::class.java)).scheduledAlarms
        .filter { shadowOf(it.operation).savedIntent.action == ReminderAlarm.ACTION }

    /** Най-късният момент, до който системата ще изпълни алармата; `null` — няма такава. */
    private fun alarmAt(): Instant? = alarms().ifEmpty { null }
        // До Android 11 системата буди в началото на прозореца, от Android 12 — в края му.
        ?.maxOf { it.triggerAtMs + if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) 0 else it.windowLengthMs.coerceAtLeast(0) }
        ?.let { Instant.ofEpochMilli(it - DayNoticeWork.MARGIN_MS) }

    private suspend fun await(what: String, condition: suspend () -> Boolean) {
        runCatching { withTimeout(10_000) { while (!condition()) delay(20) } }.onFailure { throw AssertionError("не се случи: $what; аларма ${alarmAt()}") }
    }

    private suspend fun awaitAlarm(local: String) = await("аларма за $local") { alarms().size == 2 && alarmAt() == at(local) }

    /** Както я праща системата: чака се, докато приемникът постави следващата (или махне) алармата. */
    private suspend fun fireAlarm(action: String = ReminderAlarm.ACTION) {
        alarms().forEach { app.getSystemService(AlarmManager::class.java).cancel(it.operation!!) }
        DayNoticeReceiver().onReceive(app, Intent(action))
    }

    /** Като при старт на процеса (ChitalishteApp): контейнерът следи заеманията, изхода и настройките. */
    private fun start(container: AppContainer) {
        app.container = container
        container.watchReader()
    }

    private fun loanNotices() = nm.activeNotifications.filter { it.id == NotificationIds.dueSoon(loanId) }
    private fun eventNotices() = nm.activeNotifications.filter { it.id == NotificationIds.event(eventId) }.map { it.notification }

    @Before fun setUp() = runBlocking<Unit> {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Sofia")) // телефонът е в България
        WorkManagerTestInitHelper.initializeTestWorkManager(app, Configuration.Builder().setExecutor(SynchronousExecutor()).build())
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        start(backend.container(app, clock))
        c.settings.setNotifyLoans(true)
        c.settings.setNotifyEvents(true)
        c.settings.setNotifyNews(false)
        c.settings.setNotifyMessages(false)
        c.settings.setMorningSync(false)
        bucket(UsageStatsManager.STANDBY_BUCKET_ACTIVE)
        ReminderAlarm.plan(app, c)
    }

    @After fun tearDown() = runBlocking<Unit> {
        c.authRepository.signOutLocally()
        // Следите се забравят последни — докрай, иначе остават за следващия тест.
        await("изходът маха напомнянията") { c.settings.loanReminderTimes().orEmpty().isEmpty() && !c.settings.readerTraces() }
        c.database.reminders().all().forEach { c.reminders.cancel(it.eventId) }
        // Настройките са общи за процеса: наблюдателите на този контейнер не бива да пипат плана на следващия тест.
        c.appScope.coroutineContext.job.cancelAndJoin()
        backend.shutdown()
        TimeZone.setDefault(zoneBefore)
    }

    private fun loan(due: String = "2026-10-20") =
        """{"loanId":"$loanId","inv":7,"title":"Под игото","author":"Иван Вазов","dateOut":"2026-09-20","dateDue":"$due","renewPending":false,"canRenew":false}"""

    private suspend fun borrow(due: String = "2026-10-20") {
        backend.loans(loan(due))
        assertIs<Outcome.Success<Unit>>(c.authRepository.login("0042", "1234".toCharArray(), remember = false))
        assertIs<Outcome.Success<*>>(c.libraryRepository.loans(force = true))
    }

    private suspend fun loanTask(kind: LoanReminderKind, due: String = "2026-10-20") = TestListenableWorkerBuilder<LoanReminderWorker>(app)
        .setInputData(workDataOf(LoanReminderScheduler.KEY_LOAN to loanId, LoanReminderScheduler.KEY_DUE to due, LoanReminderScheduler.KEY_KIND to kind.name))
        .build().doWork()

    private suspend fun bell(time: String = "18:30") {
        backend.json(
            "/javora/index.json",
            """{"generated":"2026-10-01","docs":[{"id":"event-0","type":"event","title":"$title","url":"/events","day":"17","monthNum":"10","year":2026,"excerpt":"","time":"$time"}]}""",
        )
        val event = (c.eventsRepository.events(force = true) as Outcome.Success).value.data.first { it.title == title }
        eventId = event.id
        assertTrue(c.reminders.schedule(event))
    }

    private suspend fun bellTask(at: String?) = TestListenableWorkerBuilder<EventReminderWorker>(app)
        .setInputData(workDataOf(ReminderScheduler.KEY_TITLE to title, ReminderScheduler.KEY_ID to eventId, ReminderScheduler.KEY_AT to (at?.let { at(it).toEpochMilli() } ?: 0L)))
        .build().doWork()

    @Test fun loanReminderComesFromItsAlarmExactlyOnce() = runBlocking<Unit> {
        borrow()
        awaitAlarm("2026-10-18T10:00:00")
        assertEquals(2, alarms().size, "една от двете излиза и в Doze")
        assertTrue(alarms().any { it.isAllowWhileIdle })

        // Изпълнена по-рано (заедно с чужда аларма) — нищо, само по-близка аларма.
        clockTo("2026-10-18T09:20:00")
        fireAlarm()
        awaitAlarm("2026-10-18T10:00:00")
        assertTrue(loanNotices().isEmpty())

        clockTo("2026-10-18T10:00:01")
        fireAlarm()
        awaitAlarm("2026-10-20T10:00:00")
        assertEquals(1, loanNotices().size)
        // Резервната задача, дошла след нея, вижда записа.
        nm.cancelAll()
        loanTask(LoanReminderKind.BEFORE)
        ReminderAlarm.run(app, c)
        assertTrue(loanNotices().isEmpty())

        // В деня на срока първа е задачата — алармата мълчи; след последното напомняне няма аларма.
        clockTo("2026-10-20T10:00:01")
        loanTask(LoanReminderKind.DUE_DAY)
        assertEquals("Под игото", loanNotices().single().notification.extras.getCharSequence(Notification.EXTRA_TEXT).toString())
        nm.cancelAll()
        ReminderAlarm.run(app, c)
        assertTrue(loanNotices().isEmpty())
        assertTrue(alarms().isEmpty())
    }

    @Test fun renewalMovesTheAlarmAndSignOutRemovesIt() = runBlocking<Unit> {
        borrow()
        awaitAlarm("2026-10-18T10:00:00")
        backend.loans(loan(due = "2026-11-10"))
        c.libraryRepository.loans(force = true)
        awaitAlarm("2026-11-08T10:00:00")
        c.authRepository.signOutLocally()
        await("без аларма след изход") { alarms().isEmpty() }
        assertEquals(emptySet(), c.settings.loanReminderTimes())
    }

    /**
     * Натоварен телефон: планът вече е на диска, но отговорът за него идва по-късно. Дотогава следващата промяна
     * (изходът чисти и списъка със заеманията) прекъсва стъпката точно преди да е преместила алармата. Останалите записи
     * чакат плана, за да е редът винаги този.
     */
    private class LatePlan(private val real: DataStore<Preferences>) : DataStore<Preferences> by real {
        @Volatile var written = 0
        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
            val before = real.data.first()[PLAN]
            return real.updateData(transform).also {
                if (it[PLAN] != before) {
                    written++
                    delay(1_500)
                } else while (written == 0) delay(10)
            }
        }

        private companion object { val PLAN = stringSetPreferencesKey("loan_reminder_plan") }
    }

    private fun answerLate(): LatePlan {
        val field = SettingsStore::class.java.getDeclaredField("store").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        return LatePlan(field.get(c.settings) as DataStore<Preferences>).also { field.set(c.settings, it) }
    }

    @Test fun signOutRemovesTheAlarmEvenWhenInterrupted() = runBlocking<Unit> {
        borrow()
        awaitAlarm("2026-10-18T10:00:00")
        answerLate()
        c.authRepository.signOutLocally()
        await("без аларма след изход") { alarms().isEmpty() }
    }

    @Test fun aNewDateMovesTheAlarmEvenWhenInterrupted() = runBlocking<Unit> {
        borrow()
        awaitAlarm("2026-10-18T10:00:00")
        val plan = answerLate()
        backend.loans(loan(due = "2026-11-10"))
        c.libraryRepository.loans(force = true)
        await("планът е записан") { plan.written == 1 }
        // Същият срок — в плана няма какво да се промени, но алармата още не е преместена.
        backend.loans(loan(due = "2026-11-10").replace("\"canRenew\":false", "\"canRenew\":true"))
        c.libraryRepository.loans(force = true)
        awaitAlarm("2026-11-08T10:00:00")
    }

    /** Отдавна неотваряно приложение: системата дава една аларма на денонощие — в празник това е утринната. */
    @Test @Config(sdk = [30, 36])
    fun theOnlyAlarmOfTheDayShowsEverythingForToday() = runBlocking<Unit> {
        borrow()
        awaitAlarm("2026-10-18T10:00:00")
        clockTo("2026-10-18T08:00:01")
        fireAlarm(DayNoticeWork.ACTION_ALARM)
        awaitAlarm("2026-10-18T10:00:00")
        assertTrue(loanNotices().isEmpty(), "обикновено — в обявения час")
        bucket(45)
        fireAlarm(DayNoticeWork.ACTION_ALARM)
        await("напомнянето с утринната аларма") { loanNotices().size == 1 }
    }

    @Test @Config(sdk = [30, 36])
    fun theOnlyAlarmOfTheDayBringsTheEveningBellToo() = runBlocking<Unit> {
        bell()
        awaitAlarm("2026-10-16T18:00:00")
        bucket(45)
        // Предния ден алармата на празника не носи утрешното.
        clockTo("2026-10-15T20:30:00")
        fireAlarm(DayNoticeWork.ACTION_ALARM)
        awaitAlarm("2026-10-16T18:00:00")
        assertTrue(eventNotices().isEmpty())
        clockTo("2026-10-16T08:00:01")
        fireAlarm(DayNoticeWork.ACTION_ALARM)
        await("звънчето с утринната аларма") { eventNotices().size == 1 }
        await("без следваща аларма") { alarms().isEmpty() && c.reminders.reminderIds.first().isEmpty() }
        // Резервната задача в обявения час вече няма какво да каже.
        nm.cancelAll()
        clockTo("2026-10-16T18:00:01")
        bellTask("2026-10-16T18:00:00")
        assertTrue(eventNotices().isEmpty())
    }

    /** Излязла по-рано с чужда аларма, собствената също е единствената — не се чака до часа. */
    @Test @Config(sdk = [30, 36])
    fun theOnlyAlarmOfTheDayDoesNotWaitForItsHour() = runBlocking<Unit> {
        borrow()
        awaitAlarm("2026-10-18T10:00:00")
        bucket(45)
        clockTo("2026-10-18T09:10:00")
        fireAlarm()
        await("напомнянето в 9:10") { loanNotices().size == 1 }
        awaitAlarm("2026-10-20T10:00:00")
    }

    /**
     * От Android 12 системата може да изпълни утринната аларма и час по-рано, заедно с чужда. Втора за деня няма — излизат и
     * срокът, и звънчето за вечерта, без звук, защото за тях още е рано.
     */
    @Test @Config(sdk = [30, 36])
    fun theOnlyAlarmOfTheDayBringsEverythingEvenBeforeEight() = runBlocking<Unit> {
        borrow(due = "2026-10-18")
        bell()
        awaitAlarm("2026-10-16T10:00:00")
        clockTo("2026-10-16T07:20:00")
        fireAlarm(DayNoticeWork.ACTION_ALARM)
        awaitAlarm("2026-10-16T10:00:00")
        assertTrue(loanNotices().isEmpty() && eventNotices().isEmpty(), "обикновено — в обявения час")
        bucket(45)
        fireAlarm(DayNoticeWork.ACTION_ALARM)
        await("срокът и звънчето в 7:20") { loanNotices().size == 1 && eventNotices().size == 1 }
        assertTrue(isSilent(loanNotices().single().notification) && isSilent(eventNotices().single()), "в 7:20 — без звук")
        awaitAlarm("2026-10-18T10:00:00")
        // В обявените часове нищо не се повтаря.
        nm.cancelAll()
        clockTo("2026-10-16T18:00:01")
        loanTask(LoanReminderKind.BEFORE, due = "2026-10-18")
        bellTask("2026-10-16T18:00:00")
        ReminderAlarm.run(app, c, early = true)
        assertTrue(loanNotices().isEmpty() && eventNotices().isEmpty())
    }

    /** Ранна екскурзия: звънчето е за 6:00, а единствената аларма за деня е неговата — излязла в 5:10, не го губи. */
    @Test @Config(sdk = [30, 36])
    fun aBellBeforeDawnIsNotLostToItsOwnAlarm() = runBlocking<Unit> {
        clockTo("2026-10-16T20:00:00")
        bell(time = "08:00")
        awaitAlarm("2026-10-17T06:00:00")
        bucket(45)
        clockTo("2026-10-17T04:30:00")
        fireAlarm()
        awaitAlarm("2026-10-17T06:00:00")
        assertTrue(eventNotices().isEmpty(), "посред нощ — само за каквото е алармата")
        clockTo("2026-10-17T05:10:00")
        fireAlarm()
        await("звънчето в 5:10") { eventNotices().size == 1 }
        assertFalse(isSilent(eventNotices().single()), "обещаният час е нощем — звъни")
    }

    /** Напомнено сутринта, а човекът слага звънчето пак: екранът му обещава 18:00 — и то звъни тогава. */
    @Test fun aBellSetAgainAfterItsEarlyReminderRingsAtItsHour() = runBlocking<Unit> {
        bell()
        awaitAlarm("2026-10-16T18:00:00")
        bucket(45)
        clockTo("2026-10-16T09:00:00")
        fireAlarm(DayNoticeWork.ACTION_ALARM)
        await("звънчето с утринната аларма") { eventNotices().size == 1 && c.reminders.reminderIds.first().isEmpty() }
        nm.cancelAll()

        bucket(UsageStatsManager.STANDBY_BUCKET_ACTIVE)
        bell()
        awaitAlarm("2026-10-16T18:00:00")
        clockTo("2026-10-16T18:00:01")
        fireAlarm()
        await("звънчето в обещания час") { eventNotices().size == 1 }
        nm.cancelAll()
        bellTask("2026-10-16T18:00:00")
        assertTrue(eventNotices().isEmpty(), "веднъж")
    }

    @Test fun unreadableSessionIsTriedOnceMore() = runBlocking<Unit> {
        backend.loans(loan())
        val cipher = backend.unreadableSession(app, clock)
        c.watchReader()
        c.settings.setLoanReminderPlan(setOf("$loanId|"), 1, setOf("$loanId|2026-10-20|BEFORE|${at("2026-10-18T10:00:00").toEpochMilli()}"))
        clockTo("2026-10-18T10:00:00")
        ReminderAlarm.run(app, c)
        assertEquals(at("2026-10-18T10:10:00"), alarmAt())
        assertTrue(alarms().all { shadowOf(it.operation).savedIntent.getBooleanExtra(ReminderAlarm.EXTRA_AGAIN, false) })
        // И вторият опит не успява — нататък е работа на задачата, телефонът не се буди повече.
        ReminderAlarm.run(app, c, again = true)
        assertTrue(alarms().isEmpty())
        cipher.broken = false
        start(backend.container(app, clock, cipher))
        c.authRepository.restore()
    }

    @Test fun bellRingsAtItsHourExactlyOnce() = runBlocking<Unit> {
        bell()
        awaitAlarm("2026-10-16T18:00:00")
        clockTo("2026-10-16T18:00:01")
        fireAlarm()
        await("звънчето") { eventNotices().size == 1 }
        await("без следваща аларма") { alarms().isEmpty() && c.reminders.reminderIds.first().isEmpty() }
        nm.cancelAll()
        bellTask("2026-10-16T18:00:00")
        bellTask(null) // задача, поставена от предишна версия
        assertTrue(eventNotices().isEmpty())

        // Сложено пак за 2 часа преди началото — това е друг момент и звъни.
        bell()
        awaitAlarm("2026-10-17T16:30:00")
        clockTo("2026-10-17T16:30:01")
        bellTask("2026-10-17T16:30:00")
        assertEquals(1, eventNotices().size)
        nm.cancelAll()
        ReminderAlarm.run(app, c)
        assertTrue(eventNotices().isEmpty())
    }

    @Test fun removedBellRemovesTheAlarm() = runBlocking<Unit> {
        bell()
        awaitAlarm("2026-10-16T18:00:00")
        c.reminders.cancel(eventId)
        await("без аларма") { alarms().isEmpty() }
    }

    /** Закъсняло (изключен телефон, пестене): нощем — без звук; след началото или на другия ден — нищо, и звънчето се изключва. */
    @Test fun lateBellIsSilentAtNightAndNothingAfterTheStart() = runBlocking<Unit> {
        bell()
        clockTo("2026-10-16T23:10:00")
        bellTask("2026-10-16T18:00:00")
        assertTrue(isSilent(eventNotices().single()), "нощем — без звук")
        for (late in listOf("2026-10-17T18:31:00", "2026-10-18T12:00:00")) {
            nm.cancelAll()
            c.database.reminders().upsert(org.chyavorec.app.data.local.EventReminderEntity(eventId, title, at("2026-10-16T18:00:05").toEpochMilli()))
            clockTo(late)
            ReminderAlarm.run(app, c)
            assertTrue(eventNotices().isEmpty(), late)
            assertTrue(c.reminders.reminderIds.first().isEmpty(), late)
        }
    }

    @Test fun lateBellBeforeTheStartStillRingsWithSound() = runBlocking<Unit> {
        bell()
        clockTo("2026-10-17T09:00:00")
        ReminderAlarm.run(app, c)
        assertTrue(!isSilent(eventNotices().single()))
    }

    /** Ранна екскурзия: часът на самото звънче е нощем и човекът го е видял, когато го е сложил — звъни нормално. */
    @Test fun bellSetForAnEarlyHourRingsWithSound() = runBlocking<Unit> {
        clockTo("2026-10-16T19:30:00")
        bell(time = "08:30")
        awaitAlarm("2026-10-17T06:30:00")
        clockTo("2026-10-17T06:30:01")
        fireAlarm()
        await("звънчето") { eventNotices().size == 1 }
        assertTrue(!isSilent(eventNotices().single()), "обещаното за 6:30 е дошло без звук")
    }

    private fun isSilent(n: Notification) = NotificationCompat.getGroupAlertBehavior(n) == NotificationCompat.GROUP_ALERT_SUMMARY

    @Test fun withoutPermissionThePhoneIsNotWoken() = runBlocking<Unit> {
        bell()
        awaitAlarm("2026-10-16T18:00:00")
        shadowOf(nm).setNotificationsEnabled(false)
        ReminderAlarm.plan(app, c)
        assertTrue(alarms().isEmpty())
        shadowOf(nm).setNotificationsEnabled(true)
        ReminderAlarm.plan(app, c)
        awaitAlarm("2026-10-16T18:00:00")
    }

    private fun morningTasks() = WorkManager.getInstance(app).getWorkInfosForUniqueWork(PeriodicSyncWorker.MORNING_NAME).get()
        .count { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }

    private suspend fun sync() = TestListenableWorkerBuilder<PeriodicSyncWorker>(app).build().doWork()

    /** Просрочена книга: проверката върви само нощем и отлага известието — сутринта то идва от алармата. */
    @Test fun nightlyCheckOfARarelyOpenedAppIsRepeatedInTheMorning() = runBlocking<Unit> {
        borrow(due = "2026-10-15")
        val overdue = { nm.activeNotifications.count { it.id == NotificationIds.overdue(loanId) } }
        // Ползвано приложение: системата го пуска и денем — без отделна аларма.
        clockTo("2026-10-17T02:00:00")
        sync()
        assertEquals(0, overdue())
        assertTrue(alarms().isEmpty())

        bucket(UsageStatsManager.STANDBY_BUCKET_RARE)
        sync()
        assertEquals(0, overdue(), "нощем — не")
        awaitAlarm("2026-10-17T10:00:00")
        clockTo("2026-10-17T10:00:01")
        fireAlarm()
        await("сутрешната проверка") { morningTasks() == 1 }
        sync()
        assertEquals(1, overdue())
        assertTrue(!c.settings.morningSync(), "денем няма какво да чака")
    }

    /** Алармите, които будят телефона — и утринната за празника. */
    private fun wakeAlarms() = shadowOf(app.getSystemService(AlarmManager::class.java)).scheduledAlarms
        .filter { shadowOf(it.operation).savedIntent.action in setOf(ReminderAlarm.ACTION, DayNoticeWork.ACTION_ALARM) }

    /** Системата изпълнява най-близката аларма в най-ранния миг, в който може: от Android 12 — заедно с чужда, до час по-рано. */
    private suspend fun fireAsEarlyAsPossible(among: List<ShadowAlarmManager.ScheduledAlarm> = wakeAlarms()) {
        val first = among.minBy { it.triggerAtMs }
        clock.advanceSeconds((first.triggerAtMs - clock.now().toEpochMilli()) / 1000)
        fireAlarm(shadowOf(first.operation).savedIntent.action!!)
    }

    /** Празник, просрочена книга от нощната проверка и само една аларма за деня — когато и да излезе, носи и двете. */
    @Test @Config(sdk = [30, 36])
    fun theOnlyAlarmOfAHolidayBringsWhatTheNightPutOff() = runBlocking<Unit> {
        c.settings.setNoticeHolidays(true)
        c.settings.setNoticeNameDays(true)
        c.settings.setNoticeOnlyMine(false)
        c.settings.forgetDayNotices()
        borrow(due = "2026-10-25")
        bucket(45)
        clockTo("2026-10-26T02:00:00") // Димитровден
        sync()
        await("и двете аларми") { wakeAlarms().size == 4 }
        fireAsEarlyAsPossible()
        await("празникът") { nm.activeNotifications.any { it.id == NotificationIds.DAY_NOTICE } }
        await("сутрешната проверка") { morningTasks() == 1 }
        sync()
        assertEquals(1, nm.activeNotifications.count { it.id == NotificationIds.overdue(loanId) })
    }

    /** 10:00 в Яворец е 3:00 в Ню Йорк: напомнянето и просрочието идват в деня си, но не будят никого. */
    @Test fun whereItIsNightOnThePhoneNothingRings() = runBlocking<Unit> {
        borrow()
        awaitAlarm("2026-10-18T10:00:00")
        TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
        clockTo("2026-10-18T10:00:01")
        fireAlarm()
        await("напомнянето") { loanNotices().size == 1 }
        assertTrue(isSilent(loanNotices().single().notification), "там е 3:00")
        clockTo("2026-10-20T15:00:01")
        loanTask(LoanReminderKind.DUE_DAY)
        assertFalse(isSilent(loanNotices().single().notification), "там вече е 8:00")
        val overdue = { nm.activeNotifications.single { it.id == NotificationIds.overdue(loanId) }.notification }
        clockTo("2026-10-21T10:00:01")
        sync()
        assertTrue(isSilent(overdue()), "там е 3:00")
    }

    /** Ню Йорк, една аларма на денонощие: срокът е за 3:00 там и носи и вечерното звънче — обещано за 11:00, то не буди. */
    @Test @Config(sdk = [30, 36])
    fun theOnlyAlarmOfTheDayBringsTheBellQuietlyWhereItIsNight() = runBlocking<Unit> {
        borrow(due = "2026-10-18")
        bell()
        awaitAlarm("2026-10-16T10:00:00")
        TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
        bucket(45)
        clockTo("2026-10-16T10:00:01")
        fireAlarm()
        await("срокът и звънчето") { loanNotices().size == 1 && eventNotices().size == 1 }
        assertTrue(isSilent(loanNotices().single().notification) && isSilent(eventNotices().single()), "там е 3:00")
    }

    /** Звънчето в обещания си час звъни — и където той е нощем. */
    @Test fun aBellAtItsPromisedHourRingsEvenWhereItIsNight() = runBlocking<Unit> {
        bell()
        awaitAlarm("2026-10-16T18:00:00")
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"))
        clockTo("2026-10-16T18:00:01")
        fireAlarm()
        await("звънчето") { eventNotices().size == 1 }
        assertFalse(isSilent(eventNotices().single()), "там е полунощ, но часът е избран от човека")
    }

    /**
     * Отдавна неотваряно приложение: след всяка аларма системата мести следващата поне 24 часа по-късно. [last] — кога е
     * излязла предишната (по българско време).
     */
    private suspend fun fireWhenTheSystemAllows(last: String) {
        val first = alarms().minBy { it.triggerAtMs }
        val time = maxOf(first.triggerAtMs, at(last).toEpochMilli() + 24 * 60 * 60 * 1000L)
        clock.advanceSeconds((time - clock.now().toEpochMilli()) / 1000 + 1)
        fireAlarm()
    }

    /**
     * Ню Йорк: алармата за деня е отишла за напомнянето в 3:00, а нощната задача след нея намира просрочена книга.
     * Поставена за 9:00 същия ден, системата би преместила проверката за 3:00 на следващия — пак нощ, и така всеки ден.
     */
    @Test @Config(sdk = [30, 36])
    fun theMorningCheckIsNotLostWhenTheOnlyAlarmComesAtNight() = runBlocking<Unit> {
        borrow()
        awaitAlarm("2026-10-18T10:00:00")
        TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
        bucket(45)
        clockTo("2026-10-18T10:00:01")
        fireAlarm()
        await("напомнянето") { loanNotices().size == 1 }
        clockTo("2026-10-18T11:00:00")
        sync()
        assertTrue(c.settings.morningSync(), "там е 4:00 — чака се денят")
        fireWhenTheSystemAllows(last = "2026-10-18T10:00:01")
        await("проверката денем, а е ${clock.now()}") { morningTasks() == 1 }
    }

    /** В България 24-те часа изтичат в същия утринен час — проверката не се отлага за по-следващия ден. */
    @Test @Config(sdk = [30, 36])
    fun inBulgariaTheMorningCheckComesTheSameMorning() = runBlocking<Unit> {
        borrow()
        awaitAlarm("2026-10-18T10:00:00")
        bucket(45)
        clockTo("2026-10-18T10:00:01")
        fireAlarm()
        await("напомнянето") { loanNotices().size == 1 }
        clockTo("2026-10-19T02:00:00")
        sync()
        fireWhenTheSystemAllows(last = "2026-10-18T10:00:01")
        await("проверката") { morningTasks() == 1 }
        assertTrue(clock.now() < at("2026-10-19T10:05:00"), "същата сутрин, а е ${clock.now()}")
    }

    /** Извън България нощта на телефона и тази на читалището се разминават: отложеното чака да е ден и на двете места. */
    @Test fun outsideBulgariaTheMorningCheckWaitsForTheDayOnThePhone() = runBlocking<Unit> {
        borrow(due = "2026-10-30")
        bucket(UsageStatsManager.STANDBY_BUCKET_RARE)
        for ((zone, night, morning) in listOf(
            Triple("Europe/Berlin", "2026-10-17T08:20:00", "2026-10-17T10:00:00"), // там е 7:20
            Triple("Europe/London", "2026-10-18T09:20:00", "2026-10-18T11:00:00"), // там е 7:20; 10:00 в София е 8:00, а алармата излиза и час по-рано
            Triple("America/New_York", "2026-10-19T09:30:00", "2026-10-19T16:00:00"), // там е 2:30; 10:00 в София е 3:00
            Triple("America/New_York", "2026-10-20T10:30:00", "2026-10-20T16:00:00"), // там е 3:30, а в София вече минава 10
            Triple("America/Los_Angeles", "2026-10-21T17:20:00", "2026-10-21T19:00:00"), // там е 7:20
        )) {
            TimeZone.setDefault(TimeZone.getTimeZone(zone))
            clockTo(night)
            sync()
            awaitAlarm(morning)
            assertEquals(0, morningTasks(), "$zone: там още е нощ")
            fireAsEarlyAsPossible(alarms())
            await("сутрешната проверка, $zone") { morningTasks() == 1 }
            sync()
            assertTrue(!c.settings.morningSync(), zone)
            WorkManager.getInstance(app).cancelUniqueWork(PeriodicSyncWorker.MORNING_NAME).result.get()
        }
    }

    /** Гост, който не е отварял приложението от две седмици: сайтът вече не се пита за него — няма защо да се буди телефонът. */
    @Test fun aGuestWhoLeftLongAgoIsNotWokenInTheMorning() = runBlocking<Unit> {
        bucket(UsageStatsManager.STANDBY_BUCKET_RARE)
        c.settings.markAppOpened(clock.now().toEpochMilli(), MessagePollPolicy.BASE_MILLIS, 0)
        clockTo("2026-10-17T02:00:00")
        sync()
        awaitAlarm("2026-10-17T10:00:00")
        clockTo("2026-10-31T02:00:00")
        sync()
        assertTrue(alarms().isEmpty(), "алармата ${alarmAt()} няма какво да свърши")
    }
}
