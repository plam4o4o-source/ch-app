package org.chyavorec.app.ui.screens.embroidery

import android.app.Application
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.MainDispatcherRule
import org.chyavorec.data.embroidery.EmbroideryStore
import org.chyavorec.domain.embroidery.StitchPattern
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** „Шевицата е запазена“ се казва само когато наистина е записана; неуспешното изтриване — също се казва. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class EmbroideryViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    @get:Rule val tmp = TemporaryFolder()

    private val pattern = assertNotNull(StitchPattern.decode("15:" + "1".padEnd(225, '0')))

    @Test fun failedWriteIsNotReportedAsSaved() = runBlocking<Unit> {
        val dir = tmp.newFolder("shevitsa")
        val vm = EmbroideryViewModel(EmbroideryStore(dir))
        vm.editor.load(pattern)
        assertEquals(EmbroideryViewModel.SaveResult.SAVED, vm.save())
        val id = vm.saved.single().id
        // Пълен диск: временният файл не може да се създаде.
        val blocked = File(dir, "patterns.txt.tmp").apply { mkdirs() }
        File(blocked, "x").writeText("x")
        assertEquals(EmbroideryViewModel.SaveResult.FAILED, vm.save())
        assertFalse(vm.delete(id))
        assertEquals(listOf(id), EmbroideryStore(dir).list().map { it.id }, "запазените досега остават")
        blocked.deleteRecursively()
        assertTrue(vm.delete(id))
        assertTrue(vm.saved.isEmpty())
    }
}
