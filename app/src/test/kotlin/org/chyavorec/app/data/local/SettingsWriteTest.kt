package org.chyavorec.app.data.local

import android.app.Application
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.chyavorec.app.ui.theme.ThemeMode
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.IOException
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

/** Записите в настройките не чакат главната нишка, остават в реда, в който са поискани, и не сриват приложението при пълна памет. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class SettingsWriteTest {
    private val store = SettingsStore(ApplicationProvider.getApplicationContext())

    @Test fun writeFromTheBusyMainThreadDoesNotHoldTheNextOnes() {
        val main = CoroutineScope(Dispatchers.Main.immediate)
        repeat(20) { i -> main.launch { store.setPasswordManagerUsed(i % 2 == 0) } }
        // Главната нишка е заета тук: нищо от опашката ѝ не се изпълнява.
        val last = runBlocking { withTimeout(10_000) { store.setNotifyNews(false); store.passwordManagerUsed() } }
        assertEquals(false, last)
    }

    /** Пълна памет: хранилището чете, но не може да пише. */
    private class FullDisk : DataStore<Preferences> {
        override val data: Flow<Preferences> = flowOf(preferencesOf(booleanPreferencesKey("catalog_shelf") to true))
        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
            transform(data.first())
            throw IOException("write failed: ENOSPC (No space left on device)")
        }
    }

    @Test fun fullDiskDoesNotCrashWhenTheUserChangesASetting() = runBlocking<Unit> {
        val full = SettingsStore(ApplicationProvider.getApplicationContext(), FullDisk())
        var told = 0
        val watcher = launch(Dispatchers.Unconfined) { full.writeFailures.collect { told++ } }
        assertEquals(false, full.setCatalogShelf(false))
        assertEquals(true, full.current().catalogShelf, "старата стойност остава")
        assertEquals(1, told, "човекът не научава, че промяната не е запазена")
        full.setTheme(ThemeMode.DARK)
        full.setShareCrashes(true)
        full.clearRecentSearches()
        assertEquals(4, told)
        // Записите, които приложението прави само (при пускане, при търсене), не показват нищо.
        full.setNotificationPermissionAsked()
        full.initShakeSurprise(true)
        full.addRecentSearch("Под игото")
        full.markAppOpened(1, 1, 0)
        // Отварянето на „Съобщения“ отбелязва показаните като прочетени.
        full.addReadMessages(listOf("m1"))
        full.addPendingPersonalReads(listOf("p1"))
        full.removePendingPersonalReads(listOf("p1"))
        full.snoozeUpdate(999, 1)
        assertEquals(4, told)
        watcher.cancel()
    }

    /** Където „записано“ решава нещо, грешката стига до извикалия: иначе известието би идвало отново и отново. */
    @Test fun fullDiskIsNotHiddenFromTheOnesThatDependOnTheWrite() = runBlocking<Unit> {
        val full = SettingsStore(ApplicationProvider.getApplicationContext(), FullDisk())
        assertFailsWith<IOException> { full.claimPush("s1") }
        assertFailsWith<IOException> { full.claimDayNotice(LocalDate.of(2027, 1, 1)) }
        assertFailsWith<IOException> { full.claimCardIssue() }
        assertFailsWith<IOException> { full.setNotifiedMessages(setOf("m1")) }
        assertFailsWith<IOException> { full.setKeptDiaryOwner("x") }
    }

    /** Съгласието за ЯВОРА: незаписано не минава за прието, а човекът вижда, че не е запазено. */
    @Test fun fullDiskDoesNotPassForAConsent() = runBlocking<Unit> {
        val full = SettingsStore(ApplicationProvider.getApplicationContext(), FullDisk())
        var told = 0
        val watcher = launch(Dispatchers.Unconfined) { full.writeFailures.collect { told++ } }
        assertFalse(full.acceptYavoraTerms("2026-12-a"))
        assertFalse(full.withdrawYavoraTerms())
        assertEquals(2, told)
        watcher.cancel()
    }
}
