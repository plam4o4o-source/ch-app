package org.chyavorec.app.data.local

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.FailingWriteCipher
import org.chyavorec.app.FlakyKeystoreCipher
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.security.BytesCipher
import org.chyavorec.data.members.MemberSession
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Сесията на члена: шифрована в свой файл; нечетим завинаги — изтрива се, временна грешка — остава. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class SecureMemberSessionStoreTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val file get() = File(app.noBackupFilesDir, "secure/member-session.bin")
    private val session = MemberSession("access-token-1", "refresh-token-1", 1_797_000_000_000, "7")

    @Test fun roundTripIsEncryptedAndSeparateFromTheReaderSession() = runBlocking<Unit> {
        SecureMemberSessionStore(file, XorTestCipher()).save(session)
        assertTrue(file.exists())
        assertFalse(String(file.readBytes()).contains("access-token-1"), "токенът не е открит на диска")
        assertFalse(File(app.noBackupFilesDir, "secure/session.bin").exists(), "читателската сесия не се пипа")
        // Нов процес — чете се от файла.
        assertEquals(session, SecureMemberSessionStore(file, XorTestCipher()).load())
        SecureMemberSessionStore(file, XorTestCipher()).clear()
        assertFalse(file.exists())
        assertNull(SecureMemberSessionStore(file, XorTestCipher()).load())
    }

    @Test fun corruptFileIsDropped() = runBlocking<Unit> {
        file.parentFile?.mkdirs()
        file.writeBytes(byteArrayOf(1, 2, 3))
        assertNull(SecureMemberSessionStore(file, XorTestCipher()).load())
        assertFalse(file.exists())
    }

    @Test fun keystoreHiccupKeepsTheFile() = runBlocking<Unit> {
        val cipher = FlakyKeystoreCipher(broken = false)
        SecureMemberSessionStore(file, cipher).save(session)
        cipher.broken = true
        assertNull(SecureMemberSessionStore(file, cipher).load())
        assertTrue(file.exists(), "временна грешка — без изход")
        cipher.broken = false
        assertEquals(session, SecureMemberSessionStore(file, cipher).load())
    }

    /** Заетият Keystore не е „няма вход“: хранилището го казва и веднага опитва още веднъж. */
    @Test fun temporaryErrorIsReportedAndRetriedOnce() = runBlocking<Unit> {
        SecureMemberSessionStore(file, XorTestCipher()).save(session)
        val cipher = FlakyKeystoreCipher(broken = true)
        val store = SecureMemberSessionStore(file, cipher, retryDelayMs = 0)
        assertNull(store.load())
        assertTrue(store.unreadableNow())
        cipher.broken = false
        assertEquals(session, store.load())
        assertFalse(store.unreadableNow())
        // Една грешка и успешен втори опит — човекът изобщо не разбира.
        var failures = 1
        val once = object : BytesCipher {
            private val xor = XorTestCipher()
            override fun encrypt(plain: ByteArray) = xor.encrypt(plain)
            override fun decrypt(data: ByteArray): ByteArray = if (failures-- > 0) throw java.security.ProviderException("busy") else xor.decrypt(data)
        }
        assertEquals(session, SecureMemberSessionStore(file, once, retryDelayMs = 0).load())
        // Без файл (излязъл) — не е „нечетима“.
        store.clear()
        assertNull(store.load())
        assertFalse(store.unreadableNow())
    }

    /** Вход при неуспешен запис: без срив, картата е до края на процеса; старата сесия не се връща. */
    @Test fun failedWriteDoesNotCrashTheLogin() = runBlocking<Unit> {
        SecureMemberSessionStore(file, XorTestCipher()).save(session.copy(accessToken = "old", memberNumber = "8"))
        val store = SecureMemberSessionStore(file, FailingWriteCipher())
        store.save(session)
        assertEquals(session, store.load())
        assertNull(SecureMemberSessionStore(file, XorTestCipher()).load())
    }
}
