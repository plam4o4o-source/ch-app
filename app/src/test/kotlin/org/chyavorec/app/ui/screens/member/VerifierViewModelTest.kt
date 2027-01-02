package org.chyavorec.app.ui.screens.member

import android.app.Application
import android.content.Context
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.chyavorec.app.FakeBarcodeScanner
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.MainDispatcherRule
import org.chyavorec.app.TestBackend
import org.chyavorec.app.data.scan.BarcodeScanner
import org.chyavorec.app.data.scan.ScanOutcome
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.screens.scan.ScannerState
import org.chyavorec.core.AppError
import org.chyavorec.core.FixedClock
import org.chyavorec.data.members.CardCheck
import org.chyavorec.data.members.CheckSource
import org.chyavorec.data.members.InvalidReason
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
 * „Проверка на членска карта“ ([VerifierViewModel]) срещу фалшивия мост: вход с кода (регистър,
 * тирета, интервали; непълен код — без заявка; 401, 429, 503), ключовете при всяко отваряне
 * (401 — изход), сканиране и проверка онлайн, без мост — с ключовете на телефона, и изходът.
 * Кодът за вход не остава в полето, в състоянието или на диска.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg")
class VerifierViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val backend = TestBackend()
    private val bridge = FakeMemberBridge()
    private val clock = FixedClock(Instant.parse("2026-12-19T10:00:00Z"))
    private lateinit var c: AppContainer
    private val members = FakeMemberBridge.MEMBERS
    private val sessionFile get() = File(app.noBackupFilesDir, "secure/verifier-session.bin")

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        bridge.install(backend)
        c = backend.container(app, clock)
        runBlocking { c.memberVerifierRepository.signOut() }
        backend.requests.clear()
    }

    @After fun tearDown() {
        runCatching { backend.shutdown() }
    }

    private fun until(done: () -> Boolean) = runBlocking<Unit> {
        withTimeout(10_000) { while (!done()) { yield(); Thread.sleep(10) } }
    }

    private fun signedOutVm(scanner: BarcodeScanner = FakeBarcodeScanner()): VerifierViewModel {
        val vm = VerifierViewModel(c, scanner)
        until { vm.ui.value.phase == VerifierPhase.SIGNED_OUT }
        return vm
    }

    private fun signedInVm(scanner: BarcodeScanner = FakeBarcodeScanner()): VerifierViewModel {
        val vm = signedOutVm(scanner)
        vm.code.setTextAndPlaceCursorAtEnd("7k3m-q9tx 2rwd-hb4p")
        vm.submit()
        until { vm.ui.value.phase == VerifierPhase.SIGNED_IN && !vm.ui.value.submitting }
        return vm
    }

    @Test fun signInWithTheCode() {
        val vm = signedInVm()
        val s = assertNotNull(vm.ui.value.session)
        assertEquals("Секретар", s.verifier.name)
        assertTrue(s.keysUsable(clock.now().toEpochMilli()))
        assertTrue(vm.code.text.isEmpty(), "кодът не остава в полето")
        val login = backend.requests.single { it.path == "$members/v1/verifier/login" }
        assertEquals("""{"code":"7K3MQ9TX2RWDHB4P"}""", login.body.clone().readUtf8())
        assertTrue(sessionFile.exists())
        // Кодът не е на диска — нито открит, нито в шифрования файл (тестовото шифроване е XOR 0x5A).
        val code = "7K3MQ9TX2RWDHB4P".toByteArray()
        val xored = ByteArray(code.size) { (code[it].toInt() xor 0x5A).toByte() }
        val hits = app.filesDir.parentFile!!.walkTopDown().filter { it.isFile }.filter { f ->
            val bytes = runCatching { f.readBytes() }.getOrDefault(ByteArray(0))
            bytes.containsSlice(code) || bytes.containsSlice(xored)
        }.toList()
        assertTrue(hits.isEmpty(), "кодът е намерен в $hits")
    }

    @Test fun incompleteCode_noRequest() {
        val vm = signedOutVm()
        vm.code.setTextAndPlaceCursorAtEnd("7K3M-Q9TX")
        vm.submit()
        assertEquals(VerifierInputError.CODE_FORMAT, vm.ui.value.inputError)
        assertTrue(backend.requests.isEmpty())
        assertEquals("7K3M-Q9TX", vm.code.text.toString(), "непълният код остава за поправка")
    }

    @Test fun wrongCode_rateLimit_andNotSwitchedOn() {
        val vm = signedOutVm()
        vm.code.setTextAndPlaceCursorAtEnd("ZZZZ-ZZZZ-ZZZZ-ZZZZ")
        vm.submit()
        until { !vm.ui.value.submitting && vm.ui.value.loginError != null }
        assertEquals(AppError.Unauthorized, vm.ui.value.loginError)
        assertTrue(vm.code.text.isEmpty())

        vm.code.setTextAndPlaceCursorAtEnd("5035-0350-3503-5035")
        vm.submit()
        until { !vm.ui.value.submitting && vm.ui.value.loginError == AppError.Server(503) }

        vm.code.setTextAndPlaceCursorAtEnd("AAAA-BBBB-CCCC-DDDD")
        vm.submit()
        until { !vm.ui.value.submitting && vm.ui.value.loginError is AppError.RateLimited }
        assertEquals(AppError.RateLimited(900), vm.ui.value.loginError)
        assertTrue(vm.locked())
        val sent = backend.count("$members/v1/verifier/login")
        vm.code.setTextAndPlaceCursorAtEnd(FakeMemberBridge.VERIFIER_CODE)
        vm.submit()
        assertEquals(sent, backend.count("$members/v1/verifier/login"), "заключено — без нова заявка")
        clock.advanceSeconds(901)
        vm.lockEnded()
        assertNull(vm.ui.value.loginError)
        assertEquals(VerifierPhase.SIGNED_OUT, vm.ui.value.phase)
    }

    @Test fun keysAreRefreshedOnEveryOpening() {
        signedInVm()
        backend.requests.clear()
        bridge.keysValidUntil = "2027-01-19T10:00:00Z"
        val vm = VerifierViewModel(c, FakeBarcodeScanner())
        until { backend.count("$members/v1/verifier/keys") == 1 && vm.ui.value.session?.keysValidUntil == "2027-01-19T10:00:00Z" }
        assertEquals(VerifierPhase.SIGNED_IN, vm.ui.value.phase)
    }

    @Test fun removedVerifier_isSignedOutOnOpening() {
        signedInVm()
        bridge.verifierRemoved = true
        val vm = VerifierViewModel(c, FakeBarcodeScanner())
        until { vm.ui.value.phase == VerifierPhase.SIGNED_OUT }
        assertTrue(vm.ui.value.sessionEnded)
        assertNull(c.memberVerifierRepository.session.value)
        assertFalse(sessionFile.exists(), "токенът и ключовете са изтрити")
    }

    @Test fun scanAndCheckOnline() {
        val scanner = FakeBarcodeScanner(ScanOutcome.Code(FakeMemberBridge.PASS_QR))
        val vm = signedInVm(scanner)
        vm.scan(app)
        until { vm.ui.value.result != null }
        val r = assertIs<CardCheck.Valid>(vm.ui.value.result)
        assertEquals(CheckSource.ONLINE, r.source)
        assertEquals("Мария Петрова Иванова", r.member.fullName)
        assertFalse(r.member.duesPaid, "текущото състояние от моста")
        assertEquals(1, scanner.calls)
        assertEquals(ScannerState.IDLE, vm.ui.value.scanner)
        // Друг QR — „Невалидна“ без заявка до моста.
        val before = backend.count("$members/v1/verifier/check")
        vm.check("https://chyavorec.org/")
        until { !vm.ui.value.checking && vm.ui.value.result != null }
        assertEquals(CardCheck.Invalid(InvalidReason.NOT_A_CARD, CheckSource.OFFLINE), vm.ui.value.result)
        assertEquals(before, backend.count("$members/v1/verifier/check"))
    }

    @Test fun withoutBridge_checksWithTheKeysOnThePhone() {
        val vm = signedInVm()
        bridge.checkDown = true
        vm.check(FakeMemberBridge.PASS_QR)
        until { !vm.ui.value.checking && vm.ui.value.result != null }
        val r = assertIs<CardCheck.Valid>(vm.ui.value.result)
        assertEquals(CheckSource.OFFLINE, r.source)
        assertEquals("Мария Петрова", r.member.fullName, "данните от самия код (към издаването му)")
        assertTrue(r.member.duesPaid)
        assertFalse(r.live)

        vm.check(FakeMemberBridge.LIVE_QR) // подправеният вектор
        until { !vm.ui.value.checking && vm.ui.value.result != null }
        assertEquals(CardCheck.Invalid(InvalidReason.NOT_A_CARD, CheckSource.OFFLINE), vm.ui.value.result)

        // Ключовете са изтекли (30 дни без връзка) — проверката без интернет спира.
        clock.advanceSeconds(31L * 24 * 3600)
        vm.check(FakeMemberBridge.PASS_QR)
        until { !vm.ui.value.checking && vm.ui.value.result != null }
        assertEquals(CardCheck.KeysExpired, vm.ui.value.result)
    }

    @Test fun removedVerifier_isSignedOutOnCheck() {
        val vm = signedInVm()
        bridge.verifierRemoved = true
        vm.check(FakeMemberBridge.PASS_QR)
        until { vm.ui.value.phase == VerifierPhase.SIGNED_OUT }
        assertTrue(vm.ui.value.sessionEnded)
        assertNull(vm.ui.value.result, "данните на члена не остават на екрана")
        assertFalse(sessionFile.exists())
    }

    @Test fun scannerUnavailable() {
        val vm = signedInVm(FakeBarcodeScanner(ScanOutcome.Unavailable))
        vm.scan(app)
        until { vm.ui.value.scanner == ScannerState.UNAVAILABLE }
        assertNull(vm.ui.value.result)
    }

    /** „Изход“ и веднага „Назад“: ключовете за проверка не остават на телефона. */
    /** Android 8–10: връщане през картата на приложението, без отговор от скенера — следващата карта се сканира. */
    @Test fun aScannerLeftBehindDoesNotBlockTheButton() {
        val scanner = object : BarcodeScanner {
            @Volatile var calls = 0
            override suspend fun scan(activity: Context): ScanOutcome =
                if (++calls == 1) awaitCancellation() else ScanOutcome.Code(FakeMemberBridge.PASS_QR)
        }
        val vm = signedInVm(scanner)
        vm.launcher.onShown()
        vm.scan(app)
        until { scanner.calls == 1 }
        vm.scan(app)
        assertEquals(ScannerState.OPEN, vm.ui.value.scanner)
        vm.launcher.onHidden()
        vm.launcher.onShown()
        assertEquals(ScannerState.IDLE, vm.ui.value.scanner)
        vm.scan(app)
        until { vm.ui.value.result != null }
        assertIs<CardCheck.Valid>(vm.ui.value.result)
        assertEquals(2, scanner.calls)
    }

    @Test fun signOutFinishesEvenIfTheScreenIsClosedAtOnce() {
        val vm = signedInVm()
        assertTrue(sessionFile.exists())
        vm.signOut()
        vm.viewModelScope.cancel()
        until { c.memberVerifierRepository.session.value == null && !sessionFile.exists() }
    }

    @Test fun signOutForgetsEverything() {
        val vm = signedInVm()
        vm.check(FakeMemberBridge.PASS_QR)
        until { vm.ui.value.result != null }
        vm.signOut()
        assertEquals(VerifierPhase.SIGNED_OUT, vm.ui.value.phase)
        assertNull(vm.ui.value.result)
        assertFalse(vm.ui.value.sessionEnded)
        until { c.memberVerifierRepository.session.value == null && !sessionFile.exists() }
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
