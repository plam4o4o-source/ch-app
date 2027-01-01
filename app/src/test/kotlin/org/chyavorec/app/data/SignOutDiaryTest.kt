package org.chyavorec.app.data

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import org.chyavorec.app.AppConfig
import org.chyavorec.app.TestBackend
import org.chyavorec.app.TestBackend.Companion.API
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.DiaryBook
import org.chyavorec.app.data.local.KeptDiary
import org.chyavorec.app.data.local.ReadingDiaryStore
import org.chyavorec.app.data.local.SecureSessionStore
import org.chyavorec.app.di.AppContainer
import org.chyavorec.core.FixedClock
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.AuthSession
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Читателският дневник при „Изход“: по подразбиране се трие с останалите следи; ако читателят
 * махне отметката в потвърждението или сесията бъде прекратена не от него (изтекла, отказана) —
 * остава за следващия му вход, а вход на друг читател го трие.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class SignOutDiaryTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val clock = FixedClock(Instant.parse("2026-11-22T10:00:00Z"))
    private val config = AppConfig(
        siteBaseUrl = "https://chyavorec.org", catalogUrls = emptyList(), inflibApiUrl = "",
        environment = "test", useMockData = false, versionName = "test", versionCode = 1,
    )
    private val book = DiaryBook("Под игото", "Иван Вазов", 1L, 2026)

    private val backend = TestBackend()

    @After fun tearDown() { runCatching { backend.shutdown() } }

    /** Нов „процес“ със запазена сесия на [reader]: наблюдателите тръгват, сесията се чете. */
    private suspend fun signedIn(reader: String, config: AppConfig = this.config, client: OkHttpClient = OkHttpClient()): AppContainer {
        SecureSessionStore(File(context.noBackupFilesDir, "secure/session.bin"), XorTestCipher())
            .save(AuthSession("a", "r", clock.now().toEpochMilli() + 3_600_000, reader), persist = true)
        val c = AppContainer(context, config, clock, XorTestCipher(), client)
        c.watchReader()
        c.authRepository.restore()
        assertEquals(AuthState.SignedIn(reader), c.authRepository.state.value)
        // Наблюдателят е видял входа.
        withTimeout(5_000) { while (!c.settings.readerTraces()) delay(20) }
        return c
    }

    private suspend fun AppContainer.diary() = database.readingDiary().all()

    /** Изчистването на следите е минало, когато флагът е свален. */
    private suspend fun AppContainer.awaitTracesCleared() = withTimeout(5_000) { while (settings.readerTraces()) delay(20) }

    private suspend fun rated(c: AppContainer) {
        ReadingDiaryStore(c.database.readingDiary(), clock).rate(book, 5)
        assertEquals(1, c.diary().size)
    }

    @Test fun defaultSignOutDeletesTheDiary(): Unit = runBlocking {
        val c = signedIn("R1")
        rated(c)
        c.signOut(keepDiary = false)
        c.awaitTracesCleared()
        assertTrue(c.diary().isEmpty())
        assertNull(c.settings.keptDiaryOwner())
    }

    @Test fun keptDiaryStaysAndComesBackForTheSameReader(): Unit = runBlocking {
        val c = signedIn("R1")
        rated(c)
        c.signOut(keepDiary = true)
        c.awaitTracesCleared()
        assertEquals(AuthState.SignedOut, c.authRepository.state.value)
        assertEquals(listOf(5), c.diary().map { it.rating }, "дневникът остава на телефона")
        assertEquals(KeptDiary.ownerKey("R1"), c.settings.keptDiaryOwner(), "помни се чий е (отпечатък, не номерът)")
        c.database.close()

        // Следващ вход на същия читател: дневникът е пак там, белегът „оставен“ — свален.
        val again = signedIn("R1")
        withTimeout(5_000) { while (again.settings.keptDiaryOwner() != null) delay(20) }
        assertEquals(listOf(5), again.diary().map { it.rating })
    }

    @Test fun keptDiaryIsDeletedWhenAnotherReaderSignsIn(): Unit = runBlocking {
        val c = signedIn("R1")
        rated(c)
        c.signOut(keepDiary = true)
        c.awaitTracesCleared()
        assertEquals(1, c.diary().size)
        c.database.close()

        val other = signedIn("R2")
        withTimeout(5_000) { while (other.settings.keptDiaryOwner() != null) delay(20) }
        assertTrue(other.diary().isEmpty(), "чуждият дневник не се показва на следващия читател")
    }

    /** Изтекла/отказана сесия, премахнат профил — изходът не е от потвърждението: дневникът се трие. */
    @Test fun forcedSignOutAlwaysDeletesTheDiary(): Unit = runBlocking {
        val c = signedIn("R1")
        rated(c)
        c.authRepository.signOutLocally()
        c.awaitTracesCleared()
        assertTrue(c.diary().isEmpty())
        assertNull(c.settings.keptDiaryOwner())
    }

    /** Сървърът отказва подновяването (изтекла сесия, сменен ПИН): написаното остава за същия читател, целта — също. */
    private suspend fun expiredSession(reader: String): AppContainer {
        backend.start()
        backend.reader(reader)
        backend.json(API + "/v1/me/loans", """{"error":"unauthorized"}""", code = 401)
        backend.json(API + "/v1/auth/refresh", """{"error":"invalid_grant"}""", code = 401)
        val c = signedIn(reader, config.copy(inflibApiUrl = backend.base + API), backend.client)
        rated(c)
        c.readingGoals.set(reader, 2026, 12, clock.today())
        c.libraryRepository.loans(force = true)
        withTimeout(5_000) { while (c.authRepository.state.value != AuthState.SignedOut) delay(20) }
        assertTrue(c.authRepository.sessionExpired.value, "не е изтекла сесия")
        c.awaitTracesCleared()
        return c
    }

    @Test fun expiredSessionKeepsTheDiaryForTheSameReader(): Unit = runBlocking {
        val c = expiredSession("R1")
        assertEquals(listOf(5), c.diary().map { it.rating }, "бележките са изтрити без решение на читателя")
        assertEquals(KeptDiary.ownerKey("R1"), c.settings.keptDiaryOwner())
        assertNull(c.settings.tracesOwner())
        c.database.close()

        val again = signedIn("R1")
        withTimeout(5_000) { while (again.settings.keptDiaryOwner() != null) delay(20) }
        assertEquals(listOf(5), again.diary().map { it.rating })
        assertEquals(mapOf(2026 to 12), again.readingGoals.goals("R1").first())
    }

    @Test fun diaryAfterAnExpiredSessionIsNotForAnotherReader(): Unit = runBlocking {
        val c = expiredSession("R1")
        c.database.close()
        val other = signedIn("R2")
        withTimeout(5_000) { while (other.settings.keptDiaryOwner() != null) delay(20) }
        assertTrue(other.diary().isEmpty(), "чуждият дневник се вижда от следващия читател")
        assertEquals(emptyMap(), other.readingGoals.goals("R1").first())
    }

    /** Файлът на сесията е повреден (прекъснат запис, сменен ключ): изходът не е избран от читателя — писаното остава за него. */
    private suspend fun brokenSessionFile(reader: String): AppContainer {
        val before = signedIn(reader)
        rated(before)
        before.readingGoals.set(reader, 2026, 12, clock.today())
        before.database.close()
        File(context.noBackupFilesDir, "secure/session.bin").writeText("повредено")
        val c = AppContainer(context, config, clock, XorTestCipher(), OkHttpClient())
        c.watchReader()
        // Файлът може да е прочетен и преди възстановяването (кешът на читателя пита чий е) — причината не се губи.
        c.libraryRepository.cachedLoans()
        c.authRepository.restore()
        assertEquals(AuthState.SignedOut, c.authRepository.state.value)
        assertTrue(c.authRepository.sessionExpired.value, "екранът не казва защо трябва нов вход")
        c.awaitTracesCleared()
        return c
    }

    @Test fun brokenSessionFileKeepsTheDiaryForTheSameReader(): Unit = runBlocking {
        val c = brokenSessionFile("R1")
        assertEquals(listOf(5), c.diary().map { it.rating }, "бележките са изтрити без решение на читателя")
        assertEquals(KeptDiary.ownerKey("R1"), c.settings.keptDiaryOwner())
        c.database.close()

        val again = signedIn("R1")
        withTimeout(5_000) { while (again.settings.keptDiaryOwner() != null) delay(20) }
        assertEquals(listOf(5), again.diary().map { it.rating })
        assertEquals(mapOf(2026 to 12), again.readingGoals.goals("R1").first())
    }

    @Test fun diaryAfterABrokenSessionFileIsNotForAnotherReader(): Unit = runBlocking {
        val c = brokenSessionFile("R1")
        c.database.close()
        val other = signedIn("R2")
        withTimeout(5_000) { while (other.settings.keptDiaryOwner() != null) delay(20) }
        assertTrue(other.diary().isEmpty(), "чуждият дневник се вижда от следващия читател")
        assertEquals(emptyMap(), other.readingGoals.goals("R1").first())
    }

    /** Процесът спира, след като сесията е изтрита, но преди наблюдателят да довърши: изборът вече е на диска. */
    @Test fun keptDiarySurvivesAProcessKilledDuringSignOut(): Unit = runBlocking {
        val c = signedIn("R1")
        rated(c)
        c.settings.setKeptDiaryOwner(KeptDiary.ownerKey("R1"))
        SecureSessionStore(File(context.noBackupFilesDir, "secure/session.bin"), XorTestCipher()).clear()
        c.database.close()

        val next = AppContainer(context, config, clock, XorTestCipher(), OkHttpClient())
        next.watchReader()
        next.authRepository.restore()
        next.awaitTracesCleared()
        assertEquals(listOf(5), next.diary().map { it.rating }, "оставеният дневник е изтрит")
        assertEquals(KeptDiary.ownerKey("R1"), next.settings.keptDiaryOwner())
    }

    /** Изборът се записва преди самия изход — а не едва когато наблюдателят го види. */
    @Test fun theChoiceIsOnDiskBeforeTheSessionIsGone(): Unit = runBlocking {
        val c = signedIn("R1")
        rated(c)
        var ownerAtReset: String? = null
        c.authRepository.addReaderResetListener { ownerAtReset = runBlocking { c.settings.keptDiaryOwner() } }
        c.signOut(keepDiary = true)
        assertEquals(KeptDiary.ownerKey("R1"), ownerAtReset)
    }

    /** „Не ме помни“ и спрян процес: нищо не е избрано, сесия няма — следите и дневникът се трият, както досега. */
    @Test fun withoutRememberMeTheDiaryDoesNotOutliveTheProcess(): Unit = runBlocking {
        val c = signedIn("R1")
        rated(c)
        SecureSessionStore(File(context.noBackupFilesDir, "secure/session.bin"), XorTestCipher()).clear()
        c.database.close()
        val next = AppContainer(context, config, clock, XorTestCipher(), OkHttpClient())
        next.watchReader()
        next.authRepository.restore()
        next.awaitTracesCleared()
        assertTrue(next.diary().isEmpty())
        assertNull(next.settings.keptDiaryOwner())
    }
}
