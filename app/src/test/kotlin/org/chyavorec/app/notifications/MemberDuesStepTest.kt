package org.chyavorec.app.notifications

import android.app.Notification
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.R
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Напомнянето за членския внос ([MemberDuesStep] във [PeriodicSyncWorker]): през декември, само за
 * член с вход и неплатен внос за годината — първото от 1-ви, второто от 20-и, не повече; не нощем;
 * с изключена настройка или без вход — без заявки към моста.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class, qualifiers = "bg")
class MemberDuesStepTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val nm get() = app.getSystemService(NotificationManager::class.java)
    private val backend = TestBackend()
    private val bridge = FakeMemberBridge()
    private val zone = ZoneId.of("Europe/Sofia")
    private val members = FakeMemberBridge.MEMBERS
    private lateinit var clock: FixedClock

    private fun at(date: String, time: String = "10:00"): Instant = LocalDateTime.parse("${date}T$time").atZone(zone).toInstant()

    private fun container(now: Instant) {
        clock = FixedClock(now)
        app.container = backend.container(app, clock)
    }

    @Before fun setUp() = runBlocking<Unit> {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        bridge.install(backend)
        backend.json("/data/app-messages.json", "[]")
        container(at("2026-12-05"))
        val s = app.container.settings
        s.setNotifyMessages(false)
        s.setNotifyNews(false)
        s.setNotifyLoans(false)
        s.setNotifyLibrary(false)
        s.setTomorrowReminder(false)
        s.setWeeklyDigest(false, 0, 0)
        s.setNotifyMemberDues(true)
        for (member in listOf("7", "8")) s.setMemberDuesReminded(2026, member, 0)
        app.container.memberCardRepository.logout()
    }

    @After fun tearDown() = backend.shutdown()

    private fun signIn() = runBlocking {
        assertIs<Outcome.Success<Unit>>(app.container.memberCardRepository.login(bridge.memberNumber, FakeMemberBridge.PIN))
    }

    private fun run(): ListenableWorker.Result = runBlocking { TestListenableWorkerBuilder<PeriodicSyncWorker>(app).build().doWork() }

    private fun shown() = nm.activeNotifications.filter { it.id == NotificationIds.MEMBER_DUES }

    @Test fun oneReminderFromTheFirstAndOneMoreFromTheTwentieth() = runBlocking<Unit> {
        signIn()
        assertIs<ListenableWorker.Result.Success>(run())
        val n = shown().single().notification
        assertEquals(Channel.MEMBER_DUES.id, n.channelId)
        assertEquals("Членски внос за 2026", n.extras.getString(Notification.EXTRA_TITLE))
        assertEquals(app.getString(R.string.notif_member_dues_text), n.extras.getCharSequence(Notification.EXTRA_TEXT).toString())
        // Членството е лично — на заключен екран общ текст.
        assertEquals(Notification.VISIBILITY_PRIVATE, n.visibility)
        assertEquals(app.getString(R.string.notif_public_member), n.publicVersion.extras.getString(Notification.EXTRA_TITLE))
        assertEquals(1, app.container.settings.memberDuesReminded(2026, "7"))

        // Същия ден и до 19-и — не повече (и без заявки към моста).
        nm.cancelAll()
        val asked = backend.count("$members/v1/me/dues")
        container(at("2026-12-19"))
        run()
        assertTrue(shown().isEmpty())
        assertEquals(asked, backend.count("$members/v1/me/dues"))

        // От 20-и — второто, по-настойчивото; после — нищо до края на годината.
        container(at("2026-12-21"))
        run()
        assertEquals(app.getString(R.string.notif_member_dues_text_last), shown().single().notification.extras.getCharSequence(Notification.EXTRA_TEXT).toString())
        nm.cancelAll()
        container(at("2026-12-28"))
        run()
        assertTrue(shown().isEmpty())
        assertEquals(2, app.container.settings.memberDuesReminded(2026, "7"))
    }

    /** Общ телефон: напомнянето до единия член не мести напомнянето до другия — и не се повтаря, когато първият се върне. */
    @Test fun everyMemberOfTheSamePhoneIsReminded() = runBlocking<Unit> {
        signIn()
        run()
        assertEquals(1, shown().size)
        app.container.memberCardRepository.logout()
        nm.cancelAll()

        bridge.memberNumber = "8"
        signIn()
        run()
        assertEquals(1, shown().size, "вторият член също дължи внос")
        app.container.memberCardRepository.logout()
        nm.cancelAll()

        bridge.memberNumber = "7"
        signIn()
        run()
        assertTrue(shown().isEmpty(), "първият вече е видял своето")
    }

    @Test fun paidDuesNoReminder() = runBlocking<Unit> {
        bridge.duesStatus = "paid"
        signIn()
        run()
        assertTrue(shown().isEmpty())
        assertEquals(1, backend.count("$members/v1/me/dues"))

        // Платеното за годината се помни: следващите пускания до края ѝ не питат моста (и след рестарт).
        run()
        container(at("2026-12-21"))
        run()
        assertEquals(1, backend.count("$members/v1/me/dues"))
        // Следващият декември — отново.
        container(at("2027-12-05"))
        run()
        assertEquals(2, backend.count("$members/v1/me/dues"))
    }

    /** След изход платеното не се помни — друг член на телефона получава своето напомняне. */
    @Test fun paidIsForgottenOnSignOut() = runBlocking<Unit> {
        bridge.duesStatus = "paid"
        signIn()
        run()
        app.container.memberCardRepository.logout()
        bridge.duesStatus = "unpaid"
        signIn()
        run()
        assertEquals(1, shown().size)
    }

    @Test fun notSignedInOrSwitchedOffOrOutsideDecemberNoRequests() = runBlocking<Unit> {
        run()
        assertTrue(shown().isEmpty())
        assertEquals(0, backend.count("$members/v1/me/dues"))

        signIn()
        app.container.settings.setNotifyMemberDues(false)
        run()
        assertTrue(shown().isEmpty())
        app.container.settings.setNotifyMemberDues(true)

        container(at("2026-11-30"))
        run()
        assertTrue(shown().isEmpty())
        assertEquals(0, backend.count("$members/v1/me/dues"))
    }

    @Test fun notAtNight() = runBlocking<Unit> {
        signIn()
        container(at("2026-12-05", "22:30"))
        run()
        assertTrue(shown().isEmpty())
        assertEquals(0, app.container.settings.memberDuesReminded(2026, "7"))
        container(at("2026-12-06", "09:00"))
        run()
        assertEquals(1, shown().size)
    }
}
