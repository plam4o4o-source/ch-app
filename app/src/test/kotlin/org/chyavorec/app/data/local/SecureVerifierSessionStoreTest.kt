package org.chyavorec.app.data.local

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.FailingWriteCipher
import org.chyavorec.app.FlakyKeystoreCipher
import org.chyavorec.app.XorTestCipher
import org.chyavorec.data.members.VerifierInfo
import org.chyavorec.data.members.VerifierKeys
import org.chyavorec.data.members.VerifierSession
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Сесията на проверяващия: токенът и ключовете — шифровани, в свой файл (отделно от членската сесия). */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class SecureVerifierSessionStoreTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val file get() = File(app.noBackupFilesDir, "secure/verifier-session.bin")
    private val session = VerifierSession(
        accessToken = "verifier-token-1",
        verifier = VerifierInfo("v1", "Секретар"),
        organization = "НЧ",
        keys = VerifierKeys("884e24b8", "enc-key-value", "public-key-value"),
        keysValidUntil = "2027-01-18T00:00:00Z",
    )

    @Test fun roundTripIsEncryptedAndSeparate() = runBlocking<Unit> {
        SecureVerifierSessionStore(file, XorTestCipher()).save(session)
        assertTrue(file.exists())
        val raw = String(file.readBytes())
        assertFalse(raw.contains("verifier-token-1") || raw.contains("enc-key-value"), "токенът и ключът не са открити на диска")
        assertFalse(File(app.noBackupFilesDir, "secure/member-session.bin").exists(), "членската сесия не се пипа")
        assertEquals(session, SecureVerifierSessionStore(file, XorTestCipher()).load())
        SecureVerifierSessionStore(file, XorTestCipher()).clear()
        assertFalse(file.exists())
        assertNull(SecureVerifierSessionStore(file, XorTestCipher()).load())
    }

    @Test fun corruptFileIsDropped() = runBlocking<Unit> {
        file.parentFile?.mkdirs()
        file.writeBytes(byteArrayOf(1, 2, 3))
        assertNull(SecureVerifierSessionStore(file, XorTestCipher()).load())
        assertFalse(file.exists())
    }

    @Test fun keystoreHiccupKeepsTheFile() = runBlocking<Unit> {
        val cipher = FlakyKeystoreCipher(broken = false)
        SecureVerifierSessionStore(file, cipher).save(session)
        cipher.broken = true
        assertNull(SecureVerifierSessionStore(file, cipher).load())
        assertTrue(file.exists(), "временна грешка — без изход")
        cipher.broken = false
        assertEquals(session, SecureVerifierSessionStore(file, cipher).load())
    }

    /** Неуспешен запис: без срив; при нови ключове за същия вход старият файл остава, при нов вход — не. */
    @Test fun failedWriteDoesNotCrash() = runBlocking<Unit> {
        SecureVerifierSessionStore(file, XorTestCipher()).save(session)
        val store = SecureVerifierSessionStore(file, FailingWriteCipher())
        assertEquals(session, store.load())
        val newKeys = session.copy(keysValidUntil = "2027-02-18T00:00:00Z")
        store.save(newKeys)
        assertEquals(newKeys, store.load())
        assertEquals(session, SecureVerifierSessionStore(file, XorTestCipher()).load())
        val another = session.copy(accessToken = "verifier-token-2")
        store.save(another)
        assertEquals(another, store.load())
        assertNull(SecureVerifierSessionStore(file, XorTestCipher()).load())
    }

    /** Заетият Keystore не е „няма вход“ — следващото четене връща сесията. */
    @Test fun temporaryErrorIsReported() = runBlocking<Unit> {
        SecureVerifierSessionStore(file, XorTestCipher()).save(session)
        val cipher = FlakyKeystoreCipher(broken = true)
        val store = SecureVerifierSessionStore(file, cipher, retryDelayMs = 0)
        assertNull(store.load())
        assertTrue(store.unreadableNow())
        cipher.broken = false
        assertEquals(session, store.load())
        assertFalse(store.unreadableNow())
    }
}
