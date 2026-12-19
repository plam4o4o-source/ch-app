package org.chyavorec.app.data.local

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * Целта за годината с истинския DataStore: вижда я само читателят, който я е поставил; при изход
 * се трие, освен ако е оставен дневникът му; вход на друг я трие. DataStore е общ за процеса —
 * тестът сам поставя началното си състояние.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class ReadingGoalStoreTest {
    private val context get() = ApplicationProvider.getApplicationContext<Application>()
    private val today = LocalDate.of(2026, 12, 19)

    @Test fun goalBelongsToItsReaderAndFollowsTheDiary() = runBlocking {
        val store = ReadingGoalStore(context)
        store.signOut(keptFor = null)
        assertEquals(emptyMap(), store.goals("A").first())

        store.set("A", 2027, 12, today)
        store.set("A", 2026, 300, today)
        assertEquals(mapOf(2027 to 12, 2026 to 100), store.goals("A").first(), "до 100")
        assertEquals(emptyMap(), store.goals("B").first(), "друг читател не я вижда")
        // „Рестарт“ — нов обект, същият файл.
        assertEquals(mapOf(2027 to 12, 2026 to 100), ReadingGoalStore(context).goals("A").first())

        store.remove("A", 2026)
        assertEquals(mapOf(2027 to 12), store.goals("A").first())

        // Изход с оставен дневник — целта остава за същия читател; вход отново — пак е там.
        store.signOut(keptFor = "A")
        store.signIn("A")
        assertEquals(mapOf(2027 to 12), store.goals("A").first())

        // Вход на друг читател — трие се.
        store.signOut(keptFor = "A")
        store.signIn("B")
        assertEquals(emptyMap(), store.goals("A").first())

        // Обикновен изход — трие се; оставен дневник на друг — също.
        store.set("B", 2027, 5, today)
        store.signOut(keptFor = "A")
        assertEquals(emptyMap(), store.goals("B").first())
        store.set("B", 2027, 5, today)
        store.signOut(keptFor = null)
        assertEquals(emptyMap(), store.goals("B").first())

        // Цел от друг читател замества (не смесва) старите.
        store.set("A", 2027, 9, today)
        store.set("B", 2026, 3, today)
        assertEquals(emptyMap(), store.goals("A").first())
        assertEquals(mapOf(2026 to 3), store.goals("B").first())
        // Премахване на чужда цел — нищо; на последната — празно.
        store.remove("A", 2026)
        assertEquals(mapOf(2026 to 3), store.goals("B").first())
        store.remove("B", 2026)
        assertEquals(emptyMap(), store.goals("B").first())

        // Старите години отпадат при запис (минала, текуща и следваща остават).
        store.set("A", 2023, 4, today)
        assertEquals(emptyMap(), store.goals("A").first())
        store.set("A", 2025, 4, today)
        store.set("A", 2026, 6, today)
        assertEquals(mapOf(2025 to 4, 2026 to 6), store.goals("A").first())
        store.signOut(keptFor = null)
    }

    @Test fun readerNumberIsNotStored() {
        val owner = ReadingGoalStore.ownerOf("1922")
        assertEquals(64, owner.length)
        assertNotEquals(owner, ReadingGoalStore.ownerOf("1923"))
        assertNotEquals(KeptDiary.ownerKey("1922"), owner, "различен отпечатък от този на дневника")
    }
}
