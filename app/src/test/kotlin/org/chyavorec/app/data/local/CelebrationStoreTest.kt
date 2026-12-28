package org.chyavorec.app.data.local

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.chyavorec.domain.model.Celebrations
import org.junit.Test
import java.time.LocalDate
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Отпразнуваните постижения с истинския DataStore: всяко конфети веднъж — и при две едновременни
 * проверки (кешираната и свежата история една след друга), и след „рестарт“ (нов обект).
 * DataStore е общ за процеса — тестът сам поставя началното си състояние.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class CelebrationStoreTest {
    private val context get() = ApplicationProvider.getApplicationContext<Application>()

    @Test fun eachMilestoneOnceAndReaderKeysClearedOnSignOut() = runBlocking {
        val store = CelebrationStore(context)
        store.clearReader()
        // 10-ата книга: две проверки наведнъж — празнува само едната.
        val both = List(2) { async { store.claim { Celebrations.readMilestone(12, it) } } }.awaitAll()
        assertEquals(listOf(10), both.filterNotNull(), "веднъж: $both")
        // „Рестарт“ — нов обект, същият файл: вече отпразнувано.
        val again = CelebrationStore(context)
        assertNull(again.claim { Celebrations.readMilestone(12, it) })
        assertEquals(25, again.claim { Celebrations.readMilestone(30, it) })
        assertNull(again.claim { Celebrations.readMilestone(30, it) })
        // Краят на годината — веднъж за година.
        assertEquals(2026, again.claim { Celebrations.yearEnd(2026, it) })
        assertNull(again.claim { Celebrations.yearEnd(2026, it) })
        // Първата желана книга (ако предишен процес още не я е отбелязал).
        if (Celebrations.FIRST_WANT !in again.celebrated()) assertEquals(1, again.claim { Celebrations.firstWant(1, it) })
        assertNull(again.claim { Celebrations.firstWant(1, it) })
        // Изход: прочетеното и годините са на читателя — следващият празнува своите; списъкът остава.
        // Голямата книга в каталога — веднъж на ден на телефона, не на читател; пази се само последният ден.
        val day = LocalDate.of(2026, 12, 28)
        again.claim { Celebrations.dailyCatalogue(day.minusDays(1), it) }
        assertEquals(1, again.claim { Celebrations.dailyCatalogue(day, it) })
        assertNull(again.claim { Celebrations.dailyCatalogue(day, it) })
        again.clearReader()
        assertEquals(setOf(Celebrations.FIRST_WANT, Celebrations.catalogueDayKey(day)), again.celebrated())
        assertEquals(again.celebrated(), again.known)
        assertEquals(10, again.claim { Celebrations.readMilestone(10, it) })
        assertTrue(Celebrations.readKey(10) in again.celebrated())
    }
}
