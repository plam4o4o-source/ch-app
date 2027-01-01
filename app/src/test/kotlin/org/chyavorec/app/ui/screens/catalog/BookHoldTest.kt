package org.chyavorec.app.ui.screens.catalog

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.MainDispatcherRule
import org.chyavorec.app.TestBackend
import org.chyavorec.app.TestBackend.Companion.API
import org.chyavorec.app.TestResources
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** „Заяви книгата“ (когато библиотеката включи заявките): две докосвания са една заявка. */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class)
class BookHoldTest {
    @get:Rule val main = MainDispatcherRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val answer = CountDownLatch(1)

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        backend.json("$API/v1/capabilities", """{"apiVersion":1,"login":true,"profile":true,"loans":true,"holds":true}""")
        backend.json("/katalog.json", TestResources.text("katalog-sample.json"))
        var asked = 0
        // Втората заявка би била отказана — „вече е заявена“.
        backend.routes["$API/v1/me/holds"] = {
            answer.await(8, TimeUnit.SECONDS)
            if (++asked == 1) MockResponse().setResponseCode(201).setBody("{}") else MockResponse().setResponseCode(409).setBody("""{"error":"already_held"}""")
        }
    }

    @After fun tearDown() { answer.countDown(); backend.shutdown() }

    @Test fun aSecondTapDoesNotSendASecondRequest() = runBlocking<Unit> {
        val c = backend.container(app, FixedClock(Instant.parse("2026-09-26T10:00:00Z")))
        assertIs<Outcome.Success<Unit>>(c.authRepository.login("0042", "1234".toCharArray(), remember = false))
        assertIs<Outcome.Success<*>>(c.catalogRepository.searcher())
        val vm = BookViewModel(399666L, c)
        withTimeout(10_000) { while (!vm.ui.value.canHold) delay(10) }

        vm.placeHold()
        assertTrue(vm.ui.value.holding, "бутонът е изключен, докато се чака отговор")
        vm.placeHold()
        answer.countDown()
        withTimeout(10_000) { while (vm.ui.value.holding || vm.holdResult.value == null) delay(10) }
        delay(300)

        assertEquals(1, backend.count("$API/v1/me/holds"))
        assertIs<Outcome.Success<Unit>>(vm.holdResult.value)
        assertNotNull(vm.ui.value.heldAt)
        vm.placeHold()
        assertFalse(vm.ui.value.holding, "вече заявената не се заявява пак")
        c.authRepository.signOutLocally()
    }
}
