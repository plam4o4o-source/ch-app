package org.chyavorec.app.data

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import org.chyavorec.app.FailingWriteCipher
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.FilePayloadCache
import org.chyavorec.app.data.local.FileUnreadableSessionCounter
import org.chyavorec.app.data.local.SecureSelfCardStore
import org.chyavorec.app.data.local.SecureSessionStore
import org.chyavorec.app.data.security.KeyLostException
import org.chyavorec.app.data.security.KeystoreBytesCipher
import org.chyavorec.app.data.security.KeystoreCipher
import org.chyavorec.app.data.security.isUnreadableForever
import org.chyavorec.data.repository.UnreadableLaunches
import org.chyavorec.domain.model.AuthSession
import org.chyavorec.domain.model.SelfDeclaredCard
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SecureStorageTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun encryptedCacheNeverWritesPlaintext() = runTest {
        val dir = tmp.newFolder("reader")
        val cache = FilePayloadCache(dir, XorTestCipher())
        cache.write("reader:loans", """[{"title":"Под игото"}]""")
        val raw = dir.listFiles()!!.single().readBytes().toString(Charsets.UTF_8)
        assertFalse(raw.contains("Под игото"), "съдържанието на диска трябва да е шифровано")
        assertEquals("""[{"title":"Под игото"}]""", cache.read("reader:loans")!!.text)
    }

    @Test fun corruptedCacheIsDiscarded() = runTest {
        val dir = tmp.newFolder("c")
        val cache = FilePayloadCache(dir, object : org.chyavorec.app.data.security.BytesCipher {
            override fun encrypt(plain: ByteArray) = plain
            override fun decrypt(data: ByteArray): ByteArray = throw javax.crypto.AEADBadTagException("bad key")
        })
        cache.write("k", "v")
        assertNull(cache.read("k"))
        assertTrue(dir.listFiles()!!.isEmpty())
    }

    /** Keystore-ът не отговаря в момента: картата и заеманията не се изтриват — следващото четене ги връща. */
    @Test fun temporaryReadErrorKeepsTheCachedData() = runTest {
        val dir = tmp.newFolder("member")
        var busy = true
        val xor = XorTestCipher()
        val cache = FilePayloadCache(dir, object : org.chyavorec.app.data.security.BytesCipher {
            override fun encrypt(plain: ByteArray) = xor.encrypt(plain)
            override fun decrypt(data: ByteArray): ByteArray =
                if (busy) throw java.security.ProviderException("keystore busy") else xor.decrypt(data)
        })
        cache.write("members:card", "карта")
        assertNull(cache.read("members:card"))
        busy = false
        assertEquals("карта", cache.read("members:card")?.text, "временна грешка е изтрила офлайн картата")
    }

    /** Два едновременни записа на един ключ: остава един от тях, цял — никога празно място или половин файл. */
    @Test fun concurrentWritesOfOneKeyNeverLoseTheFile() = runTest {
        val dir = tmp.newFolder("race")
        val cache = FilePayloadCache(dir, XorTestCipher())
        val values = List(4) { i -> "$i".repeat(20_000 + i * 7_000) }
        repeat(60) { round ->
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                values.map { v -> async { runCatching { cache.write("k", v) } } }.awaitAll()
            }
            assertTrue(cache.read("k")?.text in values, "кръг $round: записът е загубен или смесен")
        }
        assertEquals(1, dir.list()!!.size, "остатъци: ${dir.list()!!.toList()}")
    }

    /** Пълен диск: старият запис остава цял, а недописаният временен файл не заема мястото. */
    @Test fun failedCacheWriteKeepsTheOldValueAndLeavesNoTempFile() = runTest {
        val dir = tmp.newFolder("full")
        FilePayloadCache(dir, XorTestCipher()).write("k", "старо")
        val name = dir.list()!!.single()
        val child = File(File(dir, "$name.tmp").apply { mkdirs() }, "x").apply { writeText("x") }
        val cache = FilePayloadCache(dir, XorTestCipher())
        assertFailsWith<java.io.IOException> { cache.write("k", "ново") }
        assertEquals("старо", cache.read("k")?.text)
        child.delete(); File(dir, "$name.tmp").delete()
        cache.write("k", "ново")
        assertEquals("ново", cache.read("k")?.text)
        assertEquals(listOf(name), dir.list()!!.toList())
    }

    @Test fun publicCacheRoundTripAndClear() = runTest {
        val cache = FilePayloadCache(tmp.newFolder("p"))
        cache.write("a", "1"); cache.write("b", "2")
        assertEquals("2", cache.read("b")?.text)
        cache.clear()
        assertNull(cache.read("a"))
    }

    @Test fun sessionNotPersistedWhenNotRemembered() = runTest {
        val file = File(tmp.root, "secure/session.bin")
        val store = SecureSessionStore(file, XorTestCipher())
        val s = AuthSession("token-123", "refresh", 99, "R1")
        store.save(s, persist = false)
        assertFalse(file.exists())
        assertFalse(store.isPersisted())
        assertEquals(s, store.load())
        store.save(s, persist = true)
        assertTrue(file.exists())
        assertTrue(store.isPersisted())
        assertFalse(file.readBytes().toString(Charsets.UTF_8).contains("token-123"))
        // Нов процес: четене от диска.
        assertEquals(s, SecureSessionStore(file, XorTestCipher()).load())
        store.clear()
        assertFalse(file.exists())
        assertNull(store.load())
    }

    /**
     * Само грешка, след която файлът никога няма да се прочете, изтрива сесията (изход).
     * UnrecoverableKeyException НЕ е такава: от Android 12 системата я хвърля и за заета или
     * рестартираща се услуга на Keystore (вж. [isUnreadableForever]).
     */
    @Test fun onlyPermanentDecryptErrorsDeleteTheSession() = runTest {
        val s = AuthSession("token-123", "refresh", 99, "R1")
        for ((error, deleted) in listOf<Pair<Exception, Boolean>>(
            javax.crypto.AEADBadTagException("tag") to true,
            KeyLostException() to true,
            java.security.UnrecoverableKeyException("Failed to obtain information about key") to false,
            IllegalArgumentException("corrupt") to true,
            kotlinx.serialization.SerializationException("json") to true,
            java.security.ProviderException("keystore busy") to false,
            java.security.KeyStoreException("keystore") to false,
            IllegalStateException("not ready") to false,
        )) {
            val file = File(tmp.root, "s-${error.javaClass.simpleName}.bin")
            SecureSessionStore(file, XorTestCipher()).save(s, persist = true)
            var attempts = 0
            val failing = SecureSessionStore(file, object : org.chyavorec.app.data.security.BytesCipher {
                override fun encrypt(plain: ByteArray) = plain
                override fun decrypt(data: ByteArray): ByteArray { attempts++; throw error }
            }, retryDelayMs = 0)
            assertNull(failing.load(), "$error")
            assertEquals(!deleted, file.exists(), "$error")
            assertEquals(!deleted, failing.unreadableNow(), "$error")
            // Изтритата сесия се помни и при следващото четене — до нов вход или изход.
            assertNull(failing.load(), "$error")
            assertEquals(deleted, failing.lost(), "$error")
            attempts /= if (deleted) 1 else 2
            // Временна грешка — още един опит веднага; трайна — без повторение.
            assertEquals(if (deleted) 1 else 2, attempts, "$error")
            // Keystore се е възстановил — същата сесия, без нов вход.
            if (!deleted) assertEquals(s, SecureSessionStore(file, XorTestCipher()).load())
        }
    }

    @Test fun transientErrorThenSuccessReadsTheSession() = runTest {
        val file = File(tmp.root, "secure/session.bin")
        val s = AuthSession("token-123", "refresh", 99, "R1")
        SecureSessionStore(file, XorTestCipher()).save(s, persist = true)
        val xor = XorTestCipher()
        var first = true
        val flaky = SecureSessionStore(file, object : org.chyavorec.app.data.security.BytesCipher {
            override fun encrypt(plain: ByteArray) = xor.encrypt(plain)
            override fun decrypt(data: ByteArray): ByteArray {
                if (first) { first = false; throw java.security.ProviderException("busy") }
                return xor.decrypt(data)
            }
        }, retryDelayMs = 0)
        assertEquals(s, flaky.load())
        assertFalse(flaky.unreadableNow())
    }

    /** AndroidKeyStore GCM приема само 12-байтов IV: друга дължина е повреден файл, а не временна грешка. */
    @Test fun gcmIvOtherThan12BytesIsUnreadableForever() = runTest {
        val cipher = KeystoreCipher("test-alias")
        for (ivLen in listOf(0, 11, 13, 16, -1)) {
            val e = assertFailsWith<IllegalArgumentException>("$ivLen") { cipher.decrypt(byteArrayOf(ivLen.toByte()) + ByteArray(48)) }
            assertTrue(isUnreadableForever(e), "$ivLen")
        }
        // 12 байта IV, но шифротекстът е по-къс от tag-а (16 байта).
        assertFailsWith<IllegalArgumentException> { cipher.decrypt(byteArrayOf(12) + ByteArray(12 + 15)) }
        // Сесия с такъв файл се изтрива (изход), не остава „временно нечетима“ завинаги.
        val file = File(tmp.root, "secure/session.bin")
        file.parentFile!!.mkdirs()
        file.writeBytes(byteArrayOf(13) + ByteArray(40))
        val store = SecureSessionStore(file, KeystoreBytesCipher(cipher), retryDelayMs = 0)
        assertNull(store.load())
        assertFalse(file.exists())
        assertFalse(store.unreadableNow())
    }

    private fun session(access: String, reader: String = "R1") = AuthSession(access, "refresh-$access", 99, reader)

    /** Вход при неработещ Keystore: без срив, влязъл в този процес; записът се наваксва при следващо четене. */
    @Test fun failedWriteKeepsTheSessionInMemoryAndIsRetried() = runTest {
        val file = File(tmp.root, "secure/session.bin")
        val cipher = FailingWriteCipher()
        val store = SecureSessionStore(file, cipher, retryDelayMs = 0, rewriteDelayMs = 0)
        val s = session("a")
        store.save(s, persist = true)
        assertEquals(s, store.load())
        assertFalse(file.exists())
        assertTrue(store.isPersisted(), "изборът „запомни ме“ не се губи при следващото подновяване")
        cipher.failing = false
        assertEquals(s, store.load())
        assertEquals(s, SecureSessionStore(file, XorTestCipher()).load(), "следващото пускане е със сесията")
    }

    /** Подновяване с неуспешен запис: на диска остава цялата предишна сесия; после — новата. */
    @Test fun failedRefreshWriteNeverLeavesABrokenFile() = runTest {
        val file = File(tmp.root, "secure/session.bin")
        val cipher = FailingWriteCipher(failing = false)
        val store = SecureSessionStore(file, cipher, retryDelayMs = 0, rewriteDelayMs = 0)
        store.save(session("a"), persist = true)
        cipher.failing = true
        store.save(session("b"), persist = store.isPersisted())
        assertEquals(session("b"), store.load())
        assertEquals(session("a"), SecureSessionStore(file, XorTestCipher()).load())
        cipher.failing = false
        store.load()
        assertEquals(session("b"), SecureSessionStore(file, XorTestCipher()).load())
    }

    /** Докато не е време за нов опит, четенето не удря Keystore; изходът отменя чакащия запис. */
    @Test fun retryIsThrottledAndSignOutCancelsIt() = runTest {
        val file = File(tmp.root, "secure/session.bin")
        val cipher = FailingWriteCipher()
        val throttled = SecureSessionStore(file, cipher, retryDelayMs = 0)
        throttled.save(session("a"), persist = true)
        cipher.failing = false
        assertEquals(session("a"), throttled.load())
        assertFalse(file.exists(), "до следващия опит има още време")
        throttled.clear()
        assertNull(throttled.load())
        assertFalse(throttled.isPersisted())
        assertFalse(file.exists())
    }

    /** Вход на друг читател, чийто запис не успява — старата (чужда) сесия не се връща при следващото пускане. */
    @Test fun failedLoginWriteDropsAnotherReadersFile() = runTest {
        val file = File(tmp.root, "secure/session.bin")
        SecureSessionStore(file, XorTestCipher()).save(session("a", "R1"), persist = true)
        val store = SecureSessionStore(file, FailingWriteCipher(), retryDelayMs = 0)
        assertEquals("R1", store.load()?.readerId)
        store.save(session("b", "R2"), persist = true)
        assertEquals("R2", store.load()?.readerId)
        assertNull(SecureSessionStore(file, XorTestCipher()).load())
    }

    /** Пълен диск: временният файл не може да се запише — предишният остава цял, без следа от опита. */
    @Test fun diskErrorDuringTheWriteKeepsThePreviousFile() = runTest {
        val file = File(tmp.root, "secure/session.bin")
        val store = SecureSessionStore(file, XorTestCipher(), retryDelayMs = 0, rewriteDelayMs = 0)
        store.save(session("a"), persist = true)
        // Непразна папка на мястото на временния файл — записът в него се проваля с IOException.
        val blocker = File(file.parentFile, "session.bin.tmp").apply { mkdirs() }
        val child = File(blocker, "x").apply { writeText("x") }
        store.save(session("b"), persist = true)
        assertEquals(session("b"), store.load())
        assertEquals(session("a"), SecureSessionStore(file, XorTestCipher()).load())
        child.delete()
        blocker.delete()
        store.load()
        assertEquals(session("b"), SecureSessionStore(file, XorTestCipher()).load())
        assertEquals(listOf("session.bin"), file.parentFile!!.list()!!.toList())
    }

    /** Прекъснат запис (спрян процес) оставя само половин временен файл — сесията се чете, следващият запис го замества. */
    @Test fun partialTempFileIsIgnored() = runTest {
        val file = File(tmp.root, "secure/session.bin")
        SecureSessionStore(file, XorTestCipher()).save(session("a"), persist = true)
        val temp = File(file.parentFile, "session.bin.tmp").apply { writeBytes(file.readBytes().copyOf(7)) }
        val store = SecureSessionStore(file, XorTestCipher())
        assertEquals(session("a"), store.load())
        store.save(session("b"), persist = true)
        assertFalse(temp.exists())
        assertEquals(session("b"), SecureSessionStore(file, XorTestCipher()).load())
        temp.writeBytes(byteArrayOf(1))
        store.clear()
        assertFalse(temp.exists() || file.exists())
    }

    @Test fun unreadableSessionCounterPersists() = runTest {
        val file = File(tmp.root, "secure/session.unreadable")
        val counter = FileUnreadableSessionCounter(file)
        assertEquals(UnreadableLaunches(), counter.load())
        counter.save(UnreadableLaunches(3, 1_700_000_000_000))
        assertEquals(UnreadableLaunches(3, 1_700_000_000_000), FileUnreadableSessionCounter(file).load(), "оцелява при рестарт")
        counter.save(UnreadableLaunches())
        assertFalse(file.exists())
        file.writeText("повреден")
        assertEquals(UnreadableLaunches(), counter.load())
        // Запис от по-стара версия — само броят; моментът е неизвестен.
        file.writeText("2")
        assertEquals(UnreadableLaunches(2, 0), counter.load())
    }

    @Test fun selfCardStore() = runTest {
        val store = SecureSelfCardStore(File(tmp.root, "card.bin"), XorTestCipher())
        assertNull(store.load())
        store.save(SelfDeclaredCard("R-42", "Иван"))
        assertEquals("R-42", store.load()?.cardNumber)
        store.clear()
        assertNull(store.load())
    }
}
