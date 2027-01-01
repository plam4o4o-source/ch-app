package org.chyavorec.app

import android.app.Application
import android.content.ComponentName
import android.content.pm.ActivityInfo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Какво чете самата система от манифеста. Под Android 11 чуждо приложение може да настани екран в задачата ни, затова тя е
 * без общо име; без име обаче всяко отваряне от известие или връзка оставя нова карта в „Скорошни“ — там картата отпада с
 * „Назад“, а от Android 11 нататък името си е обичайното и картата е една.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class RecentsCardTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private fun activity(name: String): ActivityInfo = app.packageManager.getActivityInfo(ComponentName(app, name), 0)
    private fun ActivityInfo.has(flag: Int) = flags and flag != 0

    @Test @Config(sdk = [26]) fun beforeAndroid11NoOtherAppJoinsOurTask() {
        val main = activity(MainActivity::class.java.name)
        assertNull(main.taskAffinity)
        assertEquals(true, main.has(ActivityInfo.FLAG_AUTO_REMOVE_FROM_RECENTS))
    }

    @Test @Config(sdk = [30, 36]) fun fromAndroid11ThereIsOneCard() {
        val main = activity(MainActivity::class.java.name)
        assertEquals(app.packageName, main.taskAffinity)
        assertEquals(ActivityInfo.LAUNCH_SINGLE_TASK, main.launchMode)
        assertEquals(false, main.has(ActivityInfo.FLAG_AUTO_REMOVE_FROM_RECENTS))
    }

    /** Прозорчето-посредник на скенера само предава резултата — отворено от „Скорошни“, не води доникъде. */
    @Test @Config(sdk = [26, 36]) fun theScannerHasNoCardOfItsOwn() {
        val scanner = activity("com.google.mlkit.vision.codescanner.internal.GmsBarcodeScanningDelegateActivity")
        assertEquals(true, scanner.has(ActivityInfo.FLAG_EXCLUDE_FROM_RECENTS))
    }
}
