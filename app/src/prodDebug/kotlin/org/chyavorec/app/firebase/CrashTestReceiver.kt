package org.chyavorec.app.firebase

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.core.Diagnostics

/**
 * Проба на отчетите за сривове — само в prodDebug (няма я в нито едно издание) и само от adb:
 *
 *     adb shell am broadcast -n org.chyavorec.app/.firebase.CrashTestReceiver --es kind consent
 *     adb shell am broadcast -n org.chyavorec.app/.firebase.CrashTestReceiver --es kind nonfatal|crash|anr
 *
 * Текстът на пробната грешка носи измислен номер на карта и адрес: в отчета те трябва да липсват.
 */
class CrashTestReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = (context.applicationContext as AppContainerOwner).appContainer
        when (intent.getStringExtra("kind")) {
            "consent" -> runBlocking { c.settings.setShareCrashes(true); c.settings.setSharePerformance(true) }
            "withdraw" -> runBlocking { c.settings.setShareCrashes(false); c.settings.setSharePerformance(false) }
            "nonfatal" -> Diagnostics.record("test.nonfatal", IllegalStateException(TEXT))
            "crash" -> Handler(Looper.getMainLooper()).post { throw IllegalStateException(TEXT) }
            "anr" -> Thread.sleep(ANR_MS) // самото събитие не приключва: системата го отчита след 10 секунди (-f 0x10000000)
        }
    }

    private companion object {
        const val TEXT = "Проба на отчетите: карта 1234567, https://chyavorec.org/api/test?pin=0000"
        const val ANR_MS = 45_000L
    }
}
