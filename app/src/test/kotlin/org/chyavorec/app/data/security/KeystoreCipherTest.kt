package org.chyavorec.app.data.security

import kotlinx.coroutines.test.runTest
import org.chyavorec.app.data.local.SecureMemberSessionStore
import org.chyavorec.app.data.local.SecureSelfCardStore
import org.chyavorec.app.data.local.SecureSessionStore
import org.chyavorec.data.members.MemberSession
import org.chyavorec.domain.model.AuthSession
import org.chyavorec.domain.model.SelfDeclaredCard
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.UnrecoverableKeyException
import java.util.concurrent.Callable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Кога ключът се подменя: истинското шифроване (AES-GCM) с ключове в паметта вместо Android Keystore.
 * Грешките са като на AOSP — UnrecoverableKeyException и за заета услуга, и за мъртъв ключ.
 */
class KeystoreCipherTest {
    @get:Rule val tmp = TemporaryFolder()

    private class FakeKeys : KeySource {
        val keys = HashMap<String, SecretKey>()
        /** Имената, които не се четат. */
        val broken = HashSet<String>()
        /** Цялата услуга не отговаря — и нов ключ не може да се създаде. */
        var down = false
        var created = 0
        override fun find(alias: String): SecretKey? {
            if (down || alias in broken) throw UnrecoverableKeyException("Failed to obtain information about key")
            return keys[alias]
        }
        override fun create(alias: String): SecretKey {
            if (down) throw java.security.ProviderException("keystore down")
            created++
            broken -= alias
            return KeyGenerator.getInstance("AES").apply { init(256) }.generateKey().also { keys[alias] = it }
        }
    }

    private val keys = FakeKeys()
    /** Нов процес: нищо запомнено, същите ключове. */
    private fun cipher() = KeystoreCipher(MAIN, keys)
    private fun store(file: File) = SecureSessionStore(file, KeystoreBytesCipher(cipher()), retryDelayMs = 0)
    private val plain = "данни".toByteArray()

    @Test fun roundTripUsesOneKey() {
        val data = cipher().encrypt(plain)
        assertEquals(12, data[0].toInt(), "форматът на вече записаните файлове не се променя")
        assertContentEquals(plain, cipher().decrypt(data))
        cipher().encrypt(plain)
        assertEquals(1, keys.created)
    }

    /** Два записа едновременно при негодни ключове: резервният се подменя веднъж и двата записа се четат. */
    @Test fun twoWritesReplaceTheBrokenSpareKeyOnce() {
        val bothFailed = CountDownLatch(2)
        val created = AtomicInteger()
        val replaced = ConcurrentHashMap<String, SecretKey>()
        val source = object : KeySource {
            /** И основният, и резервният са мъртви; резервният става, щом бъде подменен. */
            override fun find(alias: String): SecretKey? = replaced[alias] ?: run {
                if (alias != MAIN) bothFailed.countDown()
                throw UnrecoverableKeyException("dead")
            }
            override fun create(alias: String): SecretKey {
                // Кратко изчакване — за да е намерил и другият запис ключа негоден, преди този да го подмени.
                bothFailed.await(1, TimeUnit.SECONDS)
                created.incrementAndGet()
                return KeyGenerator.getInstance("AES").apply { init(256) }.generateKey().also { replaced[alias] = it }
            }
        }
        val cipher = KeystoreCipher(MAIN, source)
        val pool = Executors.newFixedThreadPool(2)
        val written = (1..2).map { pool.submit(Callable { cipher.encrypt("данни $it".toByteArray()) }) }.map { it.get() }
        pool.shutdown()
        assertEquals(1, created.get())
        val next = KeystoreCipher(MAIN, source)
        assertEquals(listOf("данни 1", "данни 2"), written.map { String(next.decrypt(it)) })
    }

    /** Заета услуга при четене: файлът и ключът остават; щом отговори — същата сесия. */
    @Test fun busyKeystoreKeepsTheSession() = runTest {
        val file = File(tmp.root, "session.bin")
        val s = AuthSession("a", "r", 99, "R1")
        store(file).save(s, persist = true)
        keys.down = true
        val next = store(file)
        assertNull(next.load())
        assertTrue(next.unreadableNow(), "временно нечетима — не е изход")
        assertTrue(file.exists())
        keys.down = false
        assertEquals(s, next.load())
        assertEquals(1, keys.created)
    }

    /** Липсващият ключ е ясно доказателство: файлът е изгубен, а четенето не създава нов ключ. */
    @Test fun missingKeyIsPermanent() = runTest {
        val file = File(tmp.root, "session.bin")
        store(file).save(AuthSession("a", "r", 99, "R1"), persist = true)
        keys.keys.clear()
        val next = store(file)
        assertNull(next.load())
        assertFalse(next.unreadableNow())
        assertFalse(file.exists())
        assertEquals(1, keys.created)
    }

    /** Мъртъв ключ: новият вход презаписва нечетимия файл и се чете и при следващото пускане — без брояч. */
    @Test fun newLoginOverwritesFilesOfADeadKey() = runTest {
        val session = File(tmp.root, "session.bin"); val member = File(tmp.root, "member.bin"); val card = File(tmp.root, "card.bin")
        fun members() = SecureMemberSessionStore(member, KeystoreBytesCipher(cipher()))
        fun cards() = SecureSelfCardStore(card, KeystoreBytesCipher(cipher()))
        store(session).save(AuthSession("old", "r", 99, "R1"), persist = true)
        members().save(MemberSession("old", "r", 99, "7"))
        cards().save(SelfDeclaredCard("R-1", "Иван"))
        keys.broken += MAIN
        assertNull(store(session).load()); assertNull(members().load()); assertNull(cards().load())
        assertTrue(session.exists() && member.exists() && card.exists())

        store(session).save(AuthSession("new", "r", 99, "R1"), persist = true)
        members().save(MemberSession("new", "r", 99, "7"))
        cards().save(SelfDeclaredCard("R-2", "Иван"))
        assertEquals("new", store(session).load()?.accessToken)
        assertEquals("new", members().load()?.accessToken)
        assertEquals("R-2", cards().load()?.cardNumber)
    }

    /** Основният ключ само временно не е ставал: и старите файлове (с него), и новият (с резервния) се четат. */
    @Test fun writeDuringAHiccupDoesNotDestroyOtherFiles() {
        val old = cipher().encrypt(plain)
        keys.broken += MAIN
        val fresh = cipher().encrypt("ново".toByteArray())
        keys.broken -= MAIN
        assertContentEquals(plain, cipher().decrypt(old))
        assertContentEquals("ново".toByteArray(), cipher().decrypt(fresh))
    }

    @Test fun deadSpareKeyIsReplacedAndBrokenServiceIsReported() {
        cipher().encrypt(plain)
        keys.broken += MAIN
        cipher().encrypt(plain)
        keys.broken += MAIN + "_spare"
        assertContentEquals(plain, cipher().decrypt(cipher().encrypt(plain)))
        keys.down = true
        assertFailsWith<UnrecoverableKeyException> { cipher().encrypt(plain) }
    }

    private companion object {
        const val MAIN = "test-key"
    }
}
