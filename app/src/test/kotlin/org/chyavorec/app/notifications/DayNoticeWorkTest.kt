package org.chyavorec.app.notifications

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationManager
import android.app.usage.UsageStatsManager
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.testing.TestListenableWorkerBuilder
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.R
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.navigation.LaunchIntents
import org.chyavorec.core.FixedClock
import org.chyavorec.domain.occasion.DayNoticePrefs
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.TimeZone
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * „Празници и имени дни“ в 8:00 ([DayNoticeWork]): само следващата аларма, едно известие на ден,
 * наваксване до 20:00, бутоните и какво се вижда на заключен екран; без нито една заявка.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg")
class DayNoticeWorkTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val nm get() = app.getSystemService(NotificationManager::class.java)
    private val alarms get() = shadowOf(app.getSystemService(AlarmManager::class.java))
    private val backend = TestBackend()
    private val sofia = ZoneId.of("Europe/Sofia")
    private val zoneBefore = TimeZone.getDefault()

    private fun at(s: String, zone: ZoneId = sofia): Instant = LocalDateTime.parse(s).atZone(zone).toInstant()
    private fun clock(s: String, zone: ZoneId = sofia) { app.container = backend.container(app, FixedClock(at(s, zone))) }
    private fun run(zone: ZoneId = sofia) = runBlocking { DayNoticeWork.run(app, app.container, zone) }
    private fun shown() = nm.activeNotifications.filter { it.id == NotificationIds.DAY_NOTICE }.map { it.notification }
    private fun title(n: Notification) = n.extras.getCharSequence(Notification.EXTRA_TITLE).toString()
    private fun text(n: Notification) = n.extras.getCharSequence(Notification.EXTRA_TEXT).toString()
    private fun hasPicture(n: Notification) =
        n.extras.containsKey(Notification.EXTRA_PICTURE) || n.extras.containsKey(Notification.EXTRA_PICTURE_ICON)
    private fun switches(on: Boolean) = runBlocking {
        app.container.settings.setNoticeHolidays(on)
        app.container.settings.setNoticeNameDays(on)
    }
    private fun planned() = runBlocking { app.container.settings.dayNoticePlanned() }
    private fun link(i: android.app.PendingIntent) = shadowOf(i).savedIntent.getStringExtra(Notifier.EXTRA_DEEP_LINK)

    @Before fun setUp() = runBlocking<Unit> {
        TimeZone.setDefault(TimeZone.getTimeZone(sofia))
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        clock("2026-12-24T12:00:00")
        val s = app.container.settings
        s.setNoticeHolidays(true)
        s.setNoticeNameDays(true)
        s.setNoticeOnlyMine(false)
        s.setNoticePeople(emptyList())
        s.forgetDayNotices()
    }

    @After fun tearDown() {
        TimeZone.setDefault(zoneBefore)
        backend.shutdown()
    }

    /** Най-късното изпълнение на поставените аларми (край на прозореца). */
    private fun assertAlarmsFor(s: String, zone: ZoneId = sofia) {
        val millis = at(s, zone).toEpochMilli() + DayNoticeWork.MARGIN_MS
        val set = alarms.scheduledAlarms
        assertEquals(2, set.size)
        assertTrue(set.all { it.getType() == AlarmManager.RTC_WAKEUP && it.triggerAtMs <= millis }, s)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            assertTrue(set.any { it.windowLengthMs > 0 && it.triggerAtMs + it.windowLengthMs == millis }, s)
        }
        assertTrue(set.all { millis - it.triggerAtMs <= 60 * 60 * 1000L + 1 }, s)
    }

    @Test fun plansOnlyTheNextDayAndShowsItOnce() {
        run()
        assertAlarmsFor("2026-12-25T08:00:00")
        assertTrue(shown().isEmpty())
        // Изпълнена по-рано (заедно с чужда аларма) — нищо, само по-близка аларма.
        clock("2026-12-25T07:30:00")
        run()
        assertTrue(shown().isEmpty())
        assertAlarmsFor("2026-12-25T08:00:00")

        clock("2026-12-25T08:00:01")
        run()
        val n = shown().single()
        assertEquals("Днес е Рождество Христово", title(n))
        assertTrue(text(n).startsWith("Честита Коледа! Изпрати на близките си честитка от Яворец."))
        assertEquals(Channel.HOLIDAYS.id, n.channelId)
        assertEquals(Notification.VISIBILITY_PUBLIC, n.visibility)
        assertNull(n.publicVersion)
        assertTrue(hasPicture(n), "без картинка")
        // Валидно до полунощ; докосването го маха, но не е „лепкаво“.
        assertEquals(16 * 3600_000L - 1000, n.timeoutAfter)
        assertAlarmsFor("2026-12-26T08:00:00")

        // Още пускания същия ден (рестарт, отваряне на приложението) — без повторение.
        nm.cancelAll()
        for (t in listOf("08:05:00", "11:00:00", "19:00:00")) { clock("2026-12-25T$t"); run() }
        assertTrue(shown().isEmpty())
        // Часовникът е върнат — също без повторение.
        clock("2026-12-25T07:00:00")
        run()
        assertAlarmsFor("2026-12-26T08:00:00")
        assertEquals(0, backend.requests.size)
    }

    @Test fun actionsOpenTheCardAndTheDay() {
        run()
        clock("2026-12-27T08:00:01")
        run()
        val n = shown().single()
        assertEquals("Днес е Стефановден", title(n))
        assertEquals(listOf("Изпрати честитка", "Всички имена"), n.actions.map { it.title.toString() })
        val date = LocalDate.of(2026, 12, 27)
        assertEquals(DeepLinks.dayGreeting(date), link(n.actions[0].actionIntent))
        assertEquals(DeepLinks.day(date), link(n.actions[1].actionIntent))
        assertEquals(DeepLinks.day(date), link(n.contentIntent))
        // Само през собствения вход — LaunchIntents ги приема.
        assertEquals(DeepLinks.dayGreeting(date), LaunchIntents.linkOf(shadowOf(n.actions[0].actionIntent).savedIntent, "https://chyavorec.org"))
        DayNoticeWork.dismiss(app)
        assertTrue(shown().isEmpty())
    }

    @Test fun quietDayHasNoInvitation() {
        clock("2027-02-18T12:00:00")
        run()
        clock("2027-02-19T08:00:01")
        run()
        val n = shown().single()
        assertEquals("Днес почитаме паметта на Васил Левски", title(n))
        assertEquals(listOf("За деня"), n.actions.map { it.title.toString() })
        assertFalse(hasPicture(n))
    }

    @Test fun missedAlarmIsCaughtUpUntilEveningOnly() {
        run()
        clock("2026-12-25T20:00:00")
        run()
        assertTrue(shown().isEmpty())
        // Следващия ден телефонът е включен в 14:30 — неговото известие, не вчерашното.
        clock("2026-12-26T14:30:00")
        run()
        assertEquals("Днес е вторият ден на Коледа", title(shown().single()))
    }

    /** Нова инсталация или разрешение следобед: нищо не изскача веднага, първото е утре. */
    @Test fun nothingPopsUpRightAfterEnabling() {
        clock("2026-12-25T15:00:00")
        run()
        assertTrue(shown().isEmpty())
        assertEquals(LocalDate.of(2026, 12, 26), planned())
    }

    @Test fun switchedOffOrBlockedMeansNoAlarm() = runBlocking<Unit> {
        run()
        switches(false)
        run()
        assertTrue(alarms.scheduledAlarms.isEmpty())
        assertNull(planned())
        app.container.settings.setNoticeNameDays(true)
        run()
        assertEquals(2, alarms.scheduledAlarms.size)
        // Каналът е изключен от системните настройки — телефонът не се буди напразно.
        nm.createNotificationChannel(android.app.NotificationChannel(Channel.HOLIDAYS.id, "x", NotificationManager.IMPORTANCE_NONE))
        run()
        assertTrue(alarms.scheduledAlarms.isEmpty())
    }

    @Test fun onlyMyPeopleIsHiddenOnTheLockScreen() = runBlocking<Unit> {
        app.container.settings.setNoticeOnlyMine(true)
        app.container.settings.setNoticePeople(listOf("Стефан"))
        run()
        // 25 и 26 декември са празници — остават; на 27-и празнува Стефан.
        clock("2026-12-27T08:00:01")
        run()
        val n = shown().single()
        assertEquals("Имен ден има Стефан от твоя списък. Изпрати честитка от Яворец.", text(n))
        assertEquals(Notification.VISIBILITY_PRIVATE, n.visibility)
        val public = assertNotNull(n.publicVersion)
        assertEquals("Днес има имен ден", title(public))
        assertFalse("Стефан" in public.extras.toString())
        // Не е на читателя: изходът от профила не го маха и не трие списъка.
        Notifier.cancelPersonal(app)
        app.container.settings.clearPersonal()
        assertEquals(1, shown().size)
        assertEquals(DayNoticePrefs(onlyMine = true, people = listOf("Стефан")), app.container.settings.current().dayNotice)
    }

    @Test fun eightInTheZoneOfThePhone() {
        val chicago = ZoneId.of("America/Chicago")
        run(chicago)
        // Там още е 4 сутринта на Бъдни вечер.
        assertAlarmsFor("2026-12-24T08:00:00", chicago)
        // Върнал се е в България: алармата е по новата зона.
        run(sofia)
        assertAlarmsFor("2026-12-25T08:00:00")
    }

    /** Рестартът забравя алармите — приемникът ги поставя пак; чужди действия не правят нищо. */
    @Test fun receiverRestoresTheAlarm() {
        DayNoticeReceiver().onReceive(app, Intent("org.example.OTHER"))
        assertTrue(alarms.scheduledAlarms.isEmpty())
        for (action in listOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_MY_PACKAGE_REPLACED)) {
            switches(false)
            run()
            switches(true)
            assertTrue(alarms.scheduledAlarms.isEmpty(), action)
            DayNoticeReceiver().onReceive(app, Intent(action))
            val until = System.currentTimeMillis() + 10_000
            while (alarms.scheduledAlarms.size < 2 && System.currentTimeMillis() < until) Thread.sleep(20)
            assertAlarmsFor("2026-12-25T08:00:00")
        }
        // В манифеста: регистриран и неизнесен.
        val info = app.packageManager.getReceiverInfo(android.content.ComponentName(app, DayNoticeReceiver::class.java), 0)
        assertFalse(info.exported)
    }

    /**
     * Отдавна неотваряно приложение получава една аларма на денонощие. Излязла в 7:20 (заедно с чужда), тя показва
     * известието — без звук, защото е рано; обикновено се чака 8:00.
     */
    @Test @Config(sdk = [30, 36])
    fun theOnlyAlarmOfTheDayDoesNotWaitForEight() {
        fun receive(action: String, bucket: Int) {
            shadowOf(app.getSystemService(UsageStatsManager::class.java)).setCurrentAppStandbyBucket(bucket)
            app.getSystemService(AlarmManager::class.java).let { m -> alarms.scheduledAlarms.toList().forEach { m.cancel(it.operation!!) } }
            DayNoticeReceiver().onReceive(app, Intent(action))
            val until = System.currentTimeMillis() + 10_000
            while (alarms.scheduledAlarms.size < 2 && System.currentTimeMillis() < until) Thread.sleep(20)
        }
        run()
        clock("2026-12-25T07:20:00")
        receive(DayNoticeWork.ACTION_ALARM, UsageStatsManager.STANDBY_BUCKET_RARE)
        assertTrue(shown().isEmpty())
        assertAlarmsFor("2026-12-25T08:00:00")
        receive(DayNoticeWork.ACTION_ALARM, 45)
        val n = shown().single()
        assertEquals("Днес е Рождество Христово", title(n))
        assertEquals(NotificationCompat.GROUP_ALERT_SUMMARY, NotificationCompat.getGroupAlertBehavior(n), "в 7:20 — без звук")
        assertAlarmsFor("2026-12-26T08:00:00")

        // И когато единствената аларма е на напомнянията.
        nm.cancelAll()
        clock("2026-12-26T09:00:00")
        receive(ReminderAlarm.ACTION, 45)
        assertEquals("Днес е вторият ден на Коледа", title(shown().single()))
        assertEquals(NotificationCompat.GROUP_ALERT_ALL, NotificationCompat.getGroupAlertBehavior(shown().single()))
    }

    @Test fun periodicSyncCatchesUp() {
        run()
        clock("2026-12-25T13:00:00")
        runBlocking { TestListenableWorkerBuilder<PeriodicSyncWorker>(app).build().doWork() }
        assertEquals("Днес е Рождество Христово", title(shown().single()))
    }

    @Config(qualifiers = "en")
    @Test fun englishInterface() {
        run()
        clock("2026-12-27T08:00:01")
        run()
        assertEquals("Today is St Stephen’s Day", title(shown().single()))
        assertEquals(app.getString(R.string.notif_day_names), shown().single().actions[1].title.toString())
    }

    /**
     * Правилото на Android 12+: неточната аларма се изпълнява най-късно след 75 % от времето до
     * началото (до час), а под 10 s — точно. Краят никога не е след 8:00, а при ранно изпълнение
     * пренасрочването стига момента за малко стъпки.
     */
    @Test fun idleAlarmEndsAtEight() {
        val at = 100_000_000L
        for (left in listOf(30L * 24 * 3600_000, 24L * 3600_000, 3 * 3600_000L, 2 * 3600_000L, 3600_000L, 600_000L, 20_000L, 9_500L, 3_000L)) {
            val now = at - left
            val start = DayNoticeWork.idleStart(at, now, 35)
            val futurity = start - now
            val window = if (futurity < 10_000) 0 else minOf((futurity * 0.75).toLong(), 3600_000L)
            assertTrue(start + window <= at + 1, "$left: ${start + window - at}")
            assertEquals(at, DayNoticeWork.idleStart(at, now, 30))
        }
        var now = at - 3600_000L
        var steps = 0
        while (now < at) { now = DayNoticeWork.idleStart(at, now, 35); steps++ }
        assertTrue(steps <= 15, "$steps")
    }
}
