package org.chyavorec.app.ui.screens.my

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.MainDispatcherRule
import org.chyavorec.app.TestBackend
import org.chyavorec.app.di.AppContainer
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** Разделът на „Моето“ ([HubTabsViewModel]): помни се до края на деня, но не и след изход на читателя. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class HubTabsViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val backend = TestBackend()
    private val clock = FixedClock(Instant.parse("2026-10-17T10:00:00Z"))
    private lateinit var c: AppContainer

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        c = backend.container(app, clock)
        login()
    }

    @After fun tearDown() = backend.shutdown()

    private fun login() = runBlocking<Unit> { assertIs<Outcome.Success<Unit>>(c.authRepository.login("0042", "1234".toCharArray(), remember = false)) }

    @Test fun signingOutStartsTheNextReaderOnToday() {
        val saved = SavedStateHandle()
        val vm = HubTabsViewModel(c, saved)
        vm.tabs.select(HubTab.PROFILE, clock.today())
        // Излязъл от друг екран (и принудително) — „Моето“ не е на екрана.
        runBlocking { c.authRepository.logout() }
        assertEquals(HubTab.TODAY, vm.tabs.tab)
        login()
        assertEquals(HubTab.TODAY, vm.tabs.tab)
        assertEquals(HubTab.TODAY, HubTabsViewModel(c, saved).tabs.tab)
    }

    /** Системата спира процеса във фонов режим — същият ден, същият раздел; на другия ден — „Днес“. */
    @Test fun theTabSurvivesTheProcessForTheDay() {
        val saved = SavedStateHandle()
        HubTabsViewModel(c, saved).tabs.select(HubTab.READING, clock.today())
        assertEquals(HubTab.READING, HubTabsViewModel(c, saved).tabs.tab)
        clock.advanceSeconds(24 * 3600)
        assertEquals(HubTab.TODAY, HubTabsViewModel(c, saved).tabs.tab)
    }
}
