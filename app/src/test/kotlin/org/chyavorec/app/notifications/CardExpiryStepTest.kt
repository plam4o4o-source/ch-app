package org.chyavorec.app.notifications

import android.app.Notification
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.R
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.CardExpiryReminder
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * „Читателската карта изтича“ ([CardExpiryStep]): от запазения профил, без заявка; веднъж за 30 и веднъж
 * за 7 дни; лично на заключен екран; маха се при подновяване и при изход.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class, qualifiers = "bg")
class CardExpiryStepTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val nm get() = app.getSystemService(NotificationManager::class.java)
    private val backend = TestBackend()
    private val api = TestBackend.API
    private val clock = FixedClock(at("2027-03-01"))
    private val c get() = app.container

    private fun at(date: String, time: String = "10:00"): Instant =
        LocalDateTime.parse("${date}T$time").atZone(ZoneId.of("Europe/Sofia")).toInstant()

    private fun moveTo(instant: Instant) = clock.advanceSeconds(instant.epochSecond - clock.now().epochSecond)

    private fun profile(until: String, status: String = "active") = backend.json(
        "$api/v1/me",
        """{"readerId":"R1","cardNumber":"0042","fullName":"Мария","membership":{"memberNumber":"0042","holderName":"Мария","validUntil":"$until","status":"$status"}}""",
    )

    @Before fun setUp() = runBlocking<Unit> {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        profile("2027-03-31")
        app.container = backend.container(app, clock)
        c.settings.clearPersonal()
        signIn()
    }

    @After fun tearDown() = backend.shutdown()

    private suspend fun signIn() {
        assertIs<Outcome.Success<Unit>>(c.authRepository.login("0042", "1234".toCharArray(), remember = false))
        refresh()
    }

    /** Профилът се обновява от екран или от фоновата задача — не от самото напомняне. */
    private suspend fun refresh() {
        assertIs<Outcome.Success<*>>(c.profileRepository.profile(force = true))
    }

    private fun run() = runBlocking { CardExpiryStep.run(app, c) }
    private fun shown() = nm.activeNotifications.singleOrNull { it.id == NotificationIds.READER_CARD }?.notification
    private fun text(n: Notification) = n.extras.getCharSequence(Notification.EXTRA_TEXT).toString()

    @Test fun onceAtThirtyAndOnceAtSevenDaysWithoutARequest() = runBlocking<Unit> {
        val requests = backend.requests.size
        run()
        val n = assertNotNull(shown())
        assertEquals(Channel.READER_CARD.id, n.channelId)
        assertEquals("Читателската карта изтича скоро", n.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("Валидна е до 31.03.2027. Виж как се подновява.", text(n))
        // Лично: общ текст на заключен екран.
        assertEquals(Notification.VISIBILITY_PRIVATE, n.visibility)
        assertEquals(app.getString(R.string.notif_public_reader_card), n.publicVersion.extras.getString(Notification.EXTRA_TITLE))
        assertEquals(DeepLinks.MEMBERSHIP, shadowOf(n.contentIntent).savedIntent.getStringExtra(Notifier.EXTRA_DEEP_LINK))
        assertEquals(requests, backend.requests.size)

        nm.cancelAll()
        moveTo(at("2027-03-10"))
        run()
        assertNull(shown())

        moveTo(at("2027-03-24", "22:00"))
        refresh()
        run()
        assertNull(shown()) // нощем — не
        moveTo(at("2027-03-25"))
        run()
        assertNotNull(shown())
        nm.cancelAll()
        moveTo(at("2027-03-31"))
        run()
        assertNull(shown())
    }

    /** Данни отпреди дни — казва се откога са; отпреди повече от две седмици — нищо. */
    @Test fun oldDataIsSaidOrSkipped() = runBlocking<Unit> {
        moveTo(at("2027-03-05"))
        run()
        val n = assertNotNull(shown())
        assertEquals("Провери срока на читателската карта", n.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("По данни от 01.03.2027 е валидна до 31.03.2027. Виж как се подновява.", text(n))
        nm.cancelAll()
        moveTo(at("2027-03-26"))
        run()
        assertNull(shown())
        assertEquals(30, c.settings.cardExpiryReminded()?.threshold)
    }

    @Test fun renewedCardRemovesTheNoticeAndStartsOver() = runBlocking<Unit> {
        run()
        assertNotNull(shown())
        profile("2027-04-10")
        refresh()
        run()
        assertNull(shown())
        moveTo(at("2027-03-20"))
        refresh()
        run()
        assertEquals("Валидна е до 10.04.2027. Виж как се подновява.", text(assertNotNull(shown())))
        assertEquals(CardExpiryReminder.Sent(LocalDate.of(2027, 4, 10), 30), c.settings.cardExpiryReminded())
    }

    @Test fun suspendedCardOrSignedOutReaderGetsNothing() = runBlocking<Unit> {
        profile("2027-03-20", status = "suspended")
        refresh()
        run()
        assertNull(shown())
        profile("2027-03-20")
        refresh()
        c.authRepository.logout()
        run()
        assertNull(shown())
    }

    @Test fun signOutRemovesTheShownNotice() = runBlocking<Unit> {
        run()
        assertTrue(Notifier.isPersonal(assertNotNull(shown())))
        Notifier.cancelPersonal(app)
        assertNull(shown())
    }
}
