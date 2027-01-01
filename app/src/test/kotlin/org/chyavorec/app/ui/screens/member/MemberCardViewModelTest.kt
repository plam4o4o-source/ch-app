package org.chyavorec.app.ui.screens.member

import android.app.Application
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.MainDispatcherRule
import org.chyavorec.app.TestBackend
import org.chyavorec.app.di.AppContainer
import org.chyavorec.core.AppError
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Електронната членска карта ([MemberCardViewModel]) срещу фалшивия мост: вход (грешен ПИН, 429 с
 * изчакване, 503 „още не е включена“), картата с QR кода, без връзка — запазената карта без код,
 * прекратена сесия и изход. ПИН-ът не остава в полето, в състоянието или на диска.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg")
class MemberCardViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val backend = TestBackend()
    private val bridge = FakeMemberBridge()
    private val clock = FixedClock(Instant.parse("2026-12-18T10:00:00Z"))
    private lateinit var c: AppContainer
    private val members = FakeMemberBridge.MEMBERS

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        bridge.install(backend)
        c = backend.container(app, clock)
        runBlocking { c.memberCardRepository.logout() }
        backend.requests.clear()
    }

    @After fun tearDown() {
        runCatching { backend.shutdown() }
    }

    private fun until(done: () -> Boolean) = runBlocking<Unit> {
        withTimeout(10_000) { while (!done()) { yield(); Thread.sleep(10) } }
    }

    private fun signedOutVm(): MemberCardViewModel {
        val vm = MemberCardViewModel(c)
        until { vm.ui.value.phase == MemberPhase.SIGNED_OUT }
        return vm
    }

    private fun MemberCardViewModel.type(number: String, code: String) {
        this.number.setTextAndPlaceCursorAtEnd(number)
        pin.setTextAndPlaceCursorAtEnd(code)
    }

    private fun signedInVm(): MemberCardViewModel {
        val vm = signedOutVm()
        vm.type("7", FakeMemberBridge.PIN)
        vm.submit()
        until { vm.ui.value.phase == MemberPhase.SIGNED_IN && !vm.ui.value.refreshing && vm.ui.value.card != null }
        return vm
    }

    @Test fun signInShowsTheCardWithQrAndDues() {
        val vm = signedInVm()
        val ui = vm.ui.value
        assertEquals("Мария Петрова Иванова", ui.card?.fullName)
        assertEquals(FakeMemberBridge.LIVE_QR, ui.qr?.payload)
        assertEquals(FakeMemberBridge.PASS_QR, ui.pass?.payload, "офлайн пропускът идва с картата и се пази")
        assertEquals(300_000, ui.qrLifetimeMillis)
        assertEquals(clock.now().toEpochMilli() + 300_000, ui.qrValidUntilMillis)
        assertEquals(clock.now().toEpochMilli() + 255_000, ui.qrRenewAtMillis)
        assertEquals("unpaid", ui.dues?.status)
        assertFalse(ui.fromCache)
        assertNull(ui.error)
        // Полетата са празни, а ПИН-ът е заминал само в тялото на заявката за вход.
        assertTrue(vm.pin.text.isEmpty())
        assertTrue(vm.number.text.isEmpty())
        val login = backend.requests.single { it.path == "$members/v1/auth/login" }
        assertFalse(login.path.orEmpty().contains(FakeMemberBridge.PIN))
        assertEquals("Bearer a1", backend.requests.last { it.path == "$members/v1/me/card" }.getHeader("Authorization"))
    }

    @Test fun wrongPinAndShortPin() {
        val vm = signedOutVm()
        vm.type("7", "12345")
        vm.submit()
        assertEquals(MemberInputError.PIN_FORMAT, vm.ui.value.inputError)
        assertTrue(backend.requests.isEmpty(), "непълен ПИН — без заявка")
        assertTrue(vm.pin.text.isEmpty())

        vm.type("7", "000000")
        vm.submit()
        until { !vm.ui.value.submitting && vm.ui.value.loginError != null }
        assertEquals(AppError.Unauthorized, vm.ui.value.loginError)
        assertEquals(MemberPhase.SIGNED_OUT, vm.ui.value.phase)
        assertTrue(vm.pin.text.isEmpty(), "ПИН-ът не остава в полето и след грешка")
        assertEquals("7", vm.number.text.toString())
    }

    @Test fun rateLimitedLocksForRetryAfter() {
        val vm = signedOutVm()
        vm.type("7", "111111")
        vm.submit()
        until { !vm.ui.value.submitting && vm.ui.value.loginError != null }
        assertEquals(AppError.RateLimited(840), vm.ui.value.loginError)
        assertEquals(clock.now().toEpochMilli() + 840_000, vm.ui.value.lockedUntilMillis)
        assertTrue(vm.locked())
        val sent = backend.count("$members/v1/auth/login")
        vm.type("7", FakeMemberBridge.PIN)
        vm.submit()
        assertEquals(sent, backend.count("$members/v1/auth/login"), "заключено — без нова заявка")
        assertTrue(vm.pin.text.isEmpty())
        // Времето изтича — бутонът се отключва, съобщението изчезва.
        clock.advanceSeconds(841)
        vm.lockEnded()
        assertEquals(0, vm.ui.value.lockedUntilMillis)
        assertNull(vm.ui.value.loginError)
    }

    @Test fun bridgeNotConfiguredIs503() {
        val vm = signedOutVm()
        vm.type("503", FakeMemberBridge.PIN)
        vm.submit()
        until { !vm.ui.value.submitting && vm.ui.value.loginError != null }
        assertEquals(AppError.Server(503), vm.ui.value.loginError)
    }

    /** Без връзка: живият код го няма, но запазеният (шифрован) офлайн пропуск — да, докато важи. */
    @Test fun offlineShowsThePass() {
        signedInVm()
        backend.shutdown()
        val vm = MemberCardViewModel(c)
        until { vm.ui.value.phase == MemberPhase.SIGNED_IN && !vm.ui.value.refreshing && vm.ui.value.error != null }
        val ui = vm.ui.value
        assertNull(ui.qr)
        val pass = assertNotNull(ui.pass)
        assertEquals(FakeMemberBridge.PASS_QR, pass.payload)
        assertTrue(pass.validAt(clock.now().toEpochMilli()))
        assertEquals(FakeMemberBridge.PASS_QR, shownQrPayload(ui, qrShown = false, passShown = true))
        assertNull(shownQrPayload(ui, qrShown = false, passShown = false), "изтекъл пропуск — без код")
        // Пропускът е шифрован на диска: суровият текст не се вижда.
        val root = app.noBackupFilesDir
        val raw = FakeMemberBridge.PASS_QR.toByteArray()
        assertTrue(root.walkTopDown().filter { it.isFile }.none { f -> f.readBytes().containsSlice(raw) })
    }

    @Test fun expiredPassIsNotOffered() {
        bridge.passExpiresAt = "2026-12-18T09:00:00Z"
        signedInVm()
        backend.shutdown()
        val vm = MemberCardViewModel(c)
        until { vm.ui.value.phase == MemberPhase.SIGNED_IN && !vm.ui.value.refreshing && vm.ui.value.error != null }
        assertFalse(assertNotNull(vm.ui.value.pass).validAt(clock.now().toEpochMilli()))
    }

    @Test fun offlineShowsTheSavedCardWithoutQr() {
        signedInVm()
        backend.shutdown()
        val vm = MemberCardViewModel(c)
        until { vm.ui.value.phase == MemberPhase.SIGNED_IN && !vm.ui.value.refreshing && vm.ui.value.error != null }
        val ui = vm.ui.value
        assertEquals(AppError.Network, ui.error)
        assertTrue(ui.fromCache)
        assertEquals("Мария Петрова Иванова", ui.card?.fullName)
        assertNull(ui.card?.qr, "в кеша няма QR код")
        assertNull(ui.qr, "без връзка — без код")
        assertEquals("unpaid", ui.dues?.status)
        assertTrue(vm.reconnectState.fromCache, "при връщане на връзката — опресняване")
    }

    @Test fun revokedSessionGoesBackToSignIn() {
        val vm = signedInVm()
        bridge.validAccess = "друг"
        bridge.refreshAllowed = false
        vm.refresh()
        until { vm.ui.value.phase == MemberPhase.SIGNED_OUT }
        assertTrue(vm.ui.value.sessionEnded)
        assertNull(vm.ui.value.card)
        assertNull(runBlocking { c.memberCardRepository.cached() })
        assertFalse(File(app.noBackupFilesDir, "secure/member-session.bin").exists())
    }

    @Test fun bridgeErrorKeepsTheOldQrUntilItExpires() {
        val vm = signedInVm()
        val qr = vm.ui.value.qr
        backend.routes["$members/v1/me/card"] = { MockResponse().setResponseCode(500) }
        vm.refresh()
        until { !vm.ui.value.refreshing && vm.ui.value.error != null }
        assertEquals(AppError.Server(500), vm.ui.value.error)
        assertEquals(qr, vm.ui.value.qr, "старият код важи до изтичането си")
    }

    @Test fun logoutClearsSessionCacheAndTellsTheBridge() {
        val vm = signedInVm()
        vm.logout(app)
        assertEquals(MemberPhase.SIGNED_OUT, vm.ui.value.phase)
        assertFalse(vm.ui.value.sessionEnded)
        until { backend.count("$members/v1/auth/logout") == 1 }
        assertNull(c.memberCardRepository.session.value)
        assertNull(runBlocking { c.memberCardRepository.cached() })
        assertNull(runBlocking { c.memberCardRepository.offlinePass() })
        assertFalse(File(app.noBackupFilesDir, "secure/member-session.bin").exists())
    }

    /** „Изход“ и веднага „Назад“ (екранът го няма, обхватът му е отменен): картата се изтрива и сървърът научава. */
    @Test fun logoutFinishesEvenIfTheScreenIsClosedAtOnce() {
        val vm = signedInVm()
        val file = File(app.noBackupFilesDir, "secure/member-session.bin")
        assertTrue(file.exists())
        vm.logout(app)
        vm.viewModelScope.cancel()
        until { c.memberCardRepository.session.value == null && !file.exists() }
        until { backend.count("$members/v1/auth/logout") == 1 }
        assertNull(runBlocking { c.memberCardRepository.cached() })
    }

    @Test fun duesScreenDoesNotFetchANewQr() {
        signedInVm()
        backend.requests.clear()
        val vm = MemberCardViewModel(c, withCard = false)
        until { vm.ui.value.phase == MemberPhase.SIGNED_IN && !vm.ui.value.refreshing && vm.ui.value.dues != null && !vm.ui.value.fromCache }
        assertEquals(0, backend.count("$members/v1/me/card"))
        assertEquals(1, backend.count("$members/v1/me/dues"))
    }

    /** ПИН-ът не е никъде на диска — нито открит, нито в шифрованите файлове (тестовото шифроване е XOR). */
    @Test fun pinIsNeverStored() {
        signedInVm()
        val pin = FakeMemberBridge.PIN.toByteArray()
        val xored = ByteArray(pin.size) { (pin[it].toInt() xor 0x5A).toByte() }
        val root = app.filesDir.parentFile!!
        val hits = root.walkTopDown().filter { it.isFile }.filter { f ->
            val bytes = runCatching { f.readBytes() }.getOrDefault(ByteArray(0))
            bytes.containsSlice(pin) || bytes.containsSlice(xored)
        }.toList()
        assertTrue(hits.isEmpty(), "ПИН-ът е намерен в $hits")
        assertNotNull(c.memberCardRepository.session.value)
    }

    @Test fun amounts() {
        assertEquals("10\u00A0€", formatAmount(10.0, "EUR", bulgarian = true))
        assertEquals("12,50\u00A0€", formatAmount(12.5, "EUR", bulgarian = true))
        assertEquals("€12.50", formatAmount(12.5, "EUR", bulgarian = false))
        assertEquals("20\u00A0BGN", formatAmount(20.0, "bgn", bulgarian = true))
    }

    @Test fun signInResultIsASuccessForTheRepository() = runBlocking<Unit> {
        assertIs<Outcome.Success<Unit>>(c.memberCardRepository.login("7", FakeMemberBridge.PIN))
    }
}

private fun ByteArray.containsSlice(needle: ByteArray): Boolean {
    if (needle.isEmpty() || needle.size > size) return false
    outer@ for (i in 0..size - needle.size) {
        for (j in needle.indices) if (this[i + j] != needle[j]) continue@outer
        return true
    }
    return false
}
