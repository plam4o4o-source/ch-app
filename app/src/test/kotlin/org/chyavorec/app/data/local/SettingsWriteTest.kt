package org.chyavorec.app.data.local

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

/** Записите в настройките не чакат главната нишка и остават в реда, в който са поискани. */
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
}
