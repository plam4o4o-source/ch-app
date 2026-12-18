package org.chyavorec.app.ui.screens.my

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.chyavorec.app.MainDispatcherRule
import org.chyavorec.app.TestBackend
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Вълна 33 „loans“: „картата се издава“ — само при първия успешен вход на телефона (никога при
 * следващ, и след изход), а читател от по-стара версия (влязъл или с следа от вход) не я вижда;
 * пясъчният часовник до срока — кога тече и кога се обръща.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class CardIssueTest {
    @get:Rule val main = MainDispatcherRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val backend = TestBackend()
    private lateinit var c: AppContainer

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        c = backend.container(app, FixedClock(Instant.parse("2026-12-18T10:00:00Z")))
        // DataStore е един за процеса — всеки тест започва като нов телефон.
        runBlocking {
            c.settings.forgetCardIssue()
            c.settings.setPasswordManagerUsed(false)
            c.settings.setKeptDiaryOwner(null)
        }
    }

    @After fun tearDown() = backend.shutdown()

    private fun until(done: () -> Boolean) = runBlocking<Unit> {
        withTimeout(10_000) { while (!done()) { yield(); Thread.sleep(10) } }
    }

    private fun login(): LoginUi {
        val vm = LoginViewModel(c)
        until { vm.capabilitiesStatus.value is org.chyavorec.data.repository.CapabilitiesStatus.Known }
        vm.setCard("0042")
        vm.setPassword("1234")
        vm.submit()
        until { vm.ui.value.success }
        return vm.ui.value
    }

    @Test fun onlyTheFirstClaimCounts() = runBlocking<Unit> {
        assertTrue(c.settings.claimCardIssue())
        assertFalse(c.settings.claimCardIssue())
        assertFalse(c.settings.claimCardIssue())
    }

    @Test fun firstLoginIssuesTheCardLaterLoginsDoNot() {
        assertTrue(login().firstIssue, "първият вход")
        runBlocking { c.authRepository.logout() }
        assertFalse(login().firstIssue, "вход след изход")
    }

    @Test fun signedInReaderFromAnOlderVersionNeverSeesIt() = runBlocking<Unit> {
        // Стартът след надграждането: сесията е прочетена → отбелязано като видяно.
        c.settings.markCardIssueSeenIfReturning(signedIn = true)
        assertFalse(c.settings.claimCardIssue())
    }

    @Test fun signedOutReaderWithTracesOfAnEarlierLoginNeverSeesIt() = runBlocking<Unit> {
        c.settings.setPasswordManagerUsed(true)
        c.settings.markCardIssueSeenIfReturning(signedIn = false)
        assertFalse(c.settings.claimCardIssue())
        c.settings.setPasswordManagerUsed(false)
    }

    @Test fun keptDiaryIsATraceToo() = runBlocking<Unit> {
        c.settings.setKeptDiaryOwner("owner")
        c.settings.markCardIssueSeenIfReturning(signedIn = false)
        assertFalse(c.settings.claimCardIssue())
        c.settings.setKeptDiaryOwner(null)
    }

    @Test fun newPhoneWithoutTracesStillGetsItOnTheFirstLogin() = runBlocking<Unit> {
        // Стартът без сесия и без следи не отбелязва нищо — първият вход тепърва предстои.
        c.settings.markCardIssueSeenIfReturning(signedIn = false)
        assertTrue(c.settings.claimCardIssue())
    }

    @Test fun startupAfterTheFirstLoginChangesNothing() = runBlocking<Unit> {
        assertTrue(c.settings.claimCardIssue())
        c.settings.markCardIssueSeenIfReturning(signedIn = true)
        assertFalse(c.settings.claimCardIssue())
    }

    @Test fun hourglassRunsInTheLastThreeDaysAndFlipsWhenOverdue() {
        assertNull(hourglassFor(null))
        assertNull(hourglassFor(10))
        assertNull(hourglassFor(HOURGLASS_DAYS + 1))
        assertEquals(LottieSpec.HOURGLASS_RUNNING, hourglassFor(3))
        assertEquals(LottieSpec.HOURGLASS_RUNNING, hourglassFor(1))
        assertEquals(LottieSpec.HOURGLASS_RUNNING, hourglassFor(0))
        assertEquals(LottieSpec.HOURGLASS_OVERDUE, hourglassFor(-1))
        assertEquals(LottieSpec.HOURGLASS_OVERDUE, hourglassFor(-30))
    }
}
