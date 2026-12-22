package org.chyavorec.app.data.local

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * „Вече показаното“ на членската карта с истинския DataStore (общ за процеса — тестът сам поставя
 * началното си състояние): печатите, розетките и изчистването при изход.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class MemberMomentsStoreTest {
    private val context get() = ApplicationProvider.getApplicationContext<Application>()

    @Test fun remembersStampsAndRosettesUntilSignOut() = runBlocking {
        val store = MemberMomentsStore(context)
        store.clear()
        assertNull(store.stamps(), "първо отваряне — още нищо не е записано")
        assertEquals(0, store.rosettes())
        // Нов член без платена година: записан е празен списък — следващата платена вече е нова.
        store.addStamps(emptyList())
        assertEquals(emptySet(), store.stamps())
        store.addStamps(listOf(2024, 2025))
        store.addStamps(listOf(2026))
        store.setRosettes(7)
        // „Рестарт“ — нов обект, същият файл.
        val again = MemberMomentsStore(context)
        assertEquals(setOf(2024, 2025, 2026), again.stamps())
        assertEquals(7, again.rosettes())
        again.clear()
        assertNull(again.stamps())
        assertEquals(0, again.rosettes())
    }
}
