package org.chyavorec.app.ui.screens.my

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.MainDispatcherRule
import org.chyavorec.app.TestBackend
import org.chyavorec.app.data.local.KeptDiary
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.AuthState
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File
import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs

/** „Изход“ и веднага затворен екран, а мостът още не отговаря: изходът пак стига докрай. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class LogoutTest {
    @get:Rule val main = MainDispatcherRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val backend = TestBackend()
    private val bridge = CountDownLatch(1)

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        backend.routes[LOGOUT] = { bridge.await(8, TimeUnit.SECONDS); MockResponse().setBody("{}") }
    }

    @After fun tearDown() { bridge.countDown(); backend.shutdown() }

    @Test fun signOutCompletesWhenTheScreenIsClosed(): Unit = runBlocking {
        val c = backend.container(app, FixedClock(Instant.parse("2026-12-18T10:00:00Z")))
        c.settings.setKeptDiaryOwner(null)
        c.watchReader()
        assertIs<Outcome.Success<Unit>>(c.authRepository.login("0042", "1234".toCharArray(), remember = true))
        withTimeout(5_000) { while (!c.settings.readerTraces()) delay(20) }
        c.settings.forgetCardIssue()
        val session = File(app.noBackupFilesDir, "secure/session.bin")
        assertEquals(true, session.exists())

        val screens = ViewModelStore()
        val vm = AccountViewModel(c)
        screens.put("my", vm)
        val job = vm.logout(keepDiary = true)
        screens.clear()
        withTimeout(5_000) { job.join() }

        assertEquals(1L, bridge.count, "мостът още не е отговорил")
        assertEquals(AuthState.SignedOut, c.authRepository.state.value)
        assertFalse(session.exists())
        assertFalse(c.settings.claimCardIssue(), "и стъпките след изхода са минали")
        // Изборът за дневника е стигнал до наблюдателя, макар екранът да е затворен.
        withTimeout(5_000) { while (c.settings.readerTraces()) delay(20) }
        assertEquals(KeptDiary.ownerKey("R1"), c.settings.keptDiaryOwner())

        bridge.countDown()
        withTimeout(5_000) { while (backend.count(LOGOUT) == 0) delay(20) }
        c.settings.setKeptDiaryOwner(null)
    }

    private companion object {
        const val LOGOUT = TestBackend.API + "/v1/auth/logout"
    }
}
