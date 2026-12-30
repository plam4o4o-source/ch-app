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
import org.chyavorec.core.AppError
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.Loan
import okhttp3.mockwebserver.MockResponse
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
import kotlin.test.assertTrue

/**
 * „Моите книги“ ([LoansViewModel]): удължаване — една заявка при двойно натискане, заемането
 * се сменя на място (без ново теглене на списъка), отказите се показват и не пипат списъка.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class LoansViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val backend = TestBackend()
    private val clock = FixedClock(Instant.parse("2026-10-17T10:00:00Z"))
    private lateinit var c: AppContainer
    private val api = TestBackend.API

    @Before fun setUp() = runBlocking<Unit> {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        backend.loans(
            """{"loanId":"L1","inv":1,"title":"Под игото","dateDue":"2026-10-20","canRenew":true}""",
            """{"loanId":"L2","inv":2,"title":"Тютюн","dateDue":"2026-10-25","canRenew":true}""",
        )
        c = backend.container(app, clock)
        assertIs<Outcome.Success<Unit>>(c.authRepository.login("0042", "1234".toCharArray(), remember = false))
    }

    @After fun tearDown() = backend.shutdown()

    /** Изчаква [done] (заявките вървят в мрежовите нишки). */
    private fun until(done: () -> Boolean) = runBlocking<Unit> {
        withTimeout(10_000) { while (!done()) { yield(); Thread.sleep(10) } }
    }

    private fun loaded(): LoansViewModel {
        val vm = LoansViewModel(c)
        until { vm.state.value.data?.size == 2 && vm.canRenew.value }
        return vm
    }

    @Test fun renewReplacesOnlyThatLoanAndIgnoresDoubleTap() {
        // Отговорът чака второто натискане: иначе бърз отговор между двете прави от тях две отделни заявки.
        val tapped = CountDownLatch(1)
        backend.routes["$api/v1/me/loans/L1/renew"] = {
            tapped.await(10, TimeUnit.SECONDS)
            MockResponse().setResponseCode(202).setBody("""{"loanId":"L1","inv":1,"title":"Под игото","dateDue":"2026-10-20","canRenew":true,"renewPending":true}""")
        }
        val vm = loaded()
        val loan = vm.state.value.data!!.first { it.loanId == "L1" }
        vm.renew(loan)
        vm.renew(loan)
        tapped.countDown()
        until { vm.renewResult.value != null && vm.renewing.value.isEmpty() }
        assertEquals(1, backend.count("$api/v1/me/loans/L1/renew"))
        val list: List<Loan> = vm.state.value.data!!
        assertEquals(listOf(true, false), list.map { it.renewPending })
        assertIs<Outcome.Success<Loan>>(vm.renewResult.value)
        // Без ново теглене на целия списък.
        assertEquals(1, backend.count("$api/v1/me/loans"))
    }

    @Test fun refusalIsShownAndListStaysTheSame() {
        backend.json("$api/v1/me/loans/L2/renew", """{"error":"not_allowed"}""", code = 409)
        val vm = loaded()
        val before = vm.state.value.data
        vm.renew(before!!.first { it.loanId == "L2" })
        until { vm.renewResult.value != null && vm.renewing.value.isEmpty() }
        assertEquals(AppError.Conflict(AppError.Conflict.NOT_ALLOWED), (vm.renewResult.value as Outcome.Failure).error)
        assertEquals(before, vm.state.value.data)
        assertFalse(vm.state.value.data!!.any { it.renewPending })
        // Отказът не изхвърля читателя.
        assertTrue(c.authRepository.state.value is org.chyavorec.data.repository.AuthState.SignedIn)
    }

    // ── „Удължи всички“ ──────────────────────────────────────────────────

    private fun accept(id: String, title: String) {
        backend.routes["$api/v1/me/loans/$id/renew"] = {
            MockResponse().setResponseCode(202).setBody("""{"loanId":"$id","title":"$title","dateDue":"2026-10-20","canRenew":true,"renewPending":true}""")
        }
    }

    private fun renewAllDone(vm: LoansViewModel) = until { vm.renewAllState.value?.finished == true }

    /** Частичен успех: приетата се сменя на място, отказаната остава с причината; по една заявка за книга. */
    @Test fun renewAllAsksOncePerBookAndSumsUp() {
        accept("L1", "Под игото")
        backend.json("$api/v1/me/loans/L2/renew", """{"error":"not_allowed"}""", code = 409)
        val vm = loaded()
        vm.renewAll()
        vm.renewAll()
        renewAllDone(vm)
        until { vm.state.value.data!!.first { it.loanId == "L1" }.renewPending }
        val s = vm.renewAllState.value!!
        assertEquals(1, s.requested)
        assertEquals(listOf("Тютюн"), s.refused.map { it.title })
        assertEquals(1, backend.count("$api/v1/me/loans/L1/renew"))
        assertEquals(1, backend.count("$api/v1/me/loans/L2/renew"))
        assertFalse(vm.state.value.data!!.first { it.loanId == "L2" }.renewPending)
        // Единичният диалог/снекбар мълчат — казва го обобщението.
        assertEquals(null, vm.renewResult.value)
        vm.renewAllSeen()
        assertEquals(null, vm.renewAllState.value)
    }

    /** Излизане от екрана по средата: заявките продължават, новият екран показва докъде са и обобщението. */
    @Test fun leavingTheScreenKeepsTheRequestsGoing() {
        val gate = java.util.concurrent.CountDownLatch(1)
        backend.routes["$api/v1/me/loans/L1/renew"] = {
            gate.await(10, java.util.concurrent.TimeUnit.SECONDS)
            MockResponse().setResponseCode(202).setBody("""{"loanId":"L1","title":"Под игото","dateDue":"2026-10-20","canRenew":true,"renewPending":true}""")
        }
        accept("L2", "Тютюн")
        val store = androidx.lifecycle.ViewModelStore()
        val first = loaded()
        store.put("loans", first)
        first.renewAll()
        until { backend.count("$api/v1/me/loans/L1/renew") == 1 }
        // Единичният бутон на чакаща книга не праща втора заявка.
        first.renew(first.state.value.data!!.first { it.loanId == "L2" })
        store.clear()
        val second = LoansViewModel(c)
        assertEquals("L1", second.renewAllState.value?.current)
        gate.countDown()
        renewAllDone(second)
        assertEquals(2, second.renewAllState.value!!.requested)
        assertEquals(1, backend.count("$api/v1/me/loans/L1/renew"))
        assertEquals(1, backend.count("$api/v1/me/loans/L2/renew"))
        until { second.state.value.data?.all { it.renewPending } == true }
    }

    // ── „Днес“ и „Моите книги“ вървят заедно ─────────────────────────────

    /** Моделът на „Днес“ в „Моето“. */
    private fun hub(): LoansViewModel {
        val vm = LoansViewModel(c, celebrateStamps = false)
        until { vm.state.value.data?.size == 2 }
        return vm
    }

    private fun LoansViewModel.loan(id: String) = state.value.data!!.first { it.loanId == id }

    @Test fun renewalInOneListIsSeenInTheOtherWithoutARequest() {
        accept("L1", "Под игото")
        val books = loaded()
        val hub = hub()
        books.renew(books.loan("L1"))
        until { hub.loan("L1").renewPending }
        assertFalse(hub.state.value.refreshing || hub.state.value.fromCache, "без индикатор и без лентата за стари данни")
        // Съобщението е само там, където е натиснато.
        until { books.renewResult.value != null }
        assertEquals(null, hub.renewResult.value)
        assertEquals(1, backend.count("$api/v1/me/loans"))
        // И обратно: от „Днес“ към отворения списък.
        backend.routes["$api/v1/me/loans/L2/renew"] = {
            MockResponse().setBody("""{"loanId":"L2","inv":2,"title":"Тютюн","dateDue":"2026-11-25","canRenew":true}""")
        }
        hub.renew(hub.loan("L2"))
        until { books.loan("L2").dueOn == "2026-11-25" }
        assertEquals("2026-11-25", books.leaves.value["L2"]?.newDue, "листът се обръща и в другия панел")
        assertEquals(1, backend.count("$api/v1/me/loans"))
    }

    /** Докато заявката тече, другият панел не праща втора за същата книга. */
    @Test fun runningRenewalBlocksTheOtherListToo() {
        val gate = java.util.concurrent.CountDownLatch(1)
        backend.routes["$api/v1/me/loans/L1/renew"] = {
            gate.await(10, java.util.concurrent.TimeUnit.SECONDS)
            MockResponse().setResponseCode(202).setBody("""{"loanId":"L1","title":"Под игото","dateDue":"2026-10-20","canRenew":true,"renewPending":true}""")
        }
        val books = loaded()
        val hub = hub()
        books.renew(books.loan("L1"))
        assertEquals(setOf("L1"), hub.renewing.value)
        hub.renew(hub.loan("L1"))
        gate.countDown()
        until { hub.loan("L1").renewPending && hub.renewing.value.isEmpty() }
        assertEquals(1, backend.count("$api/v1/me/loans/L1/renew"))
    }

    /** Опресняване в „Моите книги“ (върната книга) — „Днес“ показва същия списък, без своя заявка. */
    @Test fun refreshInOneListIsSeenInTheOther() {
        val books = loaded()
        val hub = hub()
        backend.loans("""{"loanId":"L2","inv":2,"title":"Тютюн","dateDue":"2026-10-25","canRenew":true}""")
        clock.advanceSeconds(60)
        books.refresh()
        until { hub.state.value.data?.map { it.loanId } == listOf("L2") }
        assertEquals(clock.now(), hub.state.value.syncedAt)
        assertEquals(2, backend.count("$api/v1/me/loans"))
    }

    /** Двата панела стават един: обобщението продължава на цял екран; затворен оттам екран го забравя. */
    @Test fun summaryStaysWhenThePaneBecomesFullScreen() {
        accept("L1", "Под игото")
        accept("L2", "Тютюн")
        val pane = LoansViewModel(c, movedToFullScreen = { true })
        until { pane.state.value.data?.size == 2 && pane.canRenew.value }
        pane.renewAll()
        renewAllDone(pane)
        androidx.lifecycle.ViewModelStore().apply { put("loans", pane) }.clear()
        val full = LoansViewModel(c)
        assertEquals(2, full.renewAllState.value?.requested)
        androidx.lifecycle.ViewModelStore().apply { put("loans", full) }.clear()
        assertEquals(null, c.renewAll.state.value)
    }

    /** Останало непрочетено, обобщението не посреща читателя след дни. */
    @Test fun oldSummaryIsForgottenOnTheNextOpening() {
        accept("L1", "Под игото")
        accept("L2", "Тютюн")
        val vm = loaded()
        vm.renewAll()
        renewAllDone(vm)
        assertEquals(2, LoansViewModel(c).renewAllState.value?.requested)
        clock.advanceSeconds(2 * 24 * 3600)
        assertEquals(null, LoansViewModel(c).renewAllState.value)
    }

    @Test fun signOutForgetsTheSummary() {
        accept("L1", "Под игото")
        accept("L2", "Тютюн")
        val vm = loaded()
        vm.renewAll()
        renewAllDone(vm)
        runBlocking { c.authRepository.logout() }
        assertEquals(null, vm.renewAllState.value)
    }
}
