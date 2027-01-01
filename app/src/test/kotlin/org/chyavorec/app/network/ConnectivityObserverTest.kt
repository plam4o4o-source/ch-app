package org.chyavorec.app.network

import android.app.Application
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.util.concurrent.CopyOnWriteArrayList

/** Лентата „няма връзка“ и опресняването при връщането ѝ: по подаденото от системата, не с ново питане. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class ConnectivityObserverTest {
    private fun caps(vararg capabilities: Int): NetworkCapabilities =
        ShadowNetworkCapabilities.newInstance().also { c -> capabilities.forEach { shadowOf(c).addCapability(it) } }

    private suspend fun until(what: String, done: () -> Boolean) {
        try {
            withTimeout(5_000) { while (!done()) delay(10) }
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            throw AssertionError(what, e)
        }
    }

    @Test fun lossIsNoticedEvenWhileTheSystemStillNamesTheOldNetwork() = runBlocking<Unit> {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val cm = app.getSystemService(ConnectivityManager::class.java)
        val network = cm.activeNetwork!!
        val good = caps(NetworkCapabilities.NET_CAPABILITY_INTERNET, NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(cm).setNetworkCapabilities(network, good)
        val seen = CopyOnWriteArrayList<Boolean>()
        val job = launch(Dispatchers.Default) { ConnectivityObserver(app).online.collect { seen += it } }
        until("в началото има връзка: $seen") { seen.toList() == listOf(true) && shadowOf(cm).networkCallbacks.size == 1 }
        val system = shadowOf(cm).networkCallbacks.single()

        // Мрежата е загубена, а activeNetwork още сочи старата.
        system.onLost(network)
        until("загубата не се вижда: $seen") { seen.toList() == listOf(true, false) }
        // Върнала се е, но без потвърден интернет (страница за вход на Wi-Fi) — и това не е връзка.
        system.onCapabilitiesChanged(network, caps(NetworkCapabilities.NET_CAPABILITY_INTERNET))
        delay(50)
        system.onCapabilitiesChanged(network, good)
        until("връщането не се вижда: $seen") { seen.toList() == listOf(true, false, true) }

        job.cancel()
        until("наблюдателят остава регистриран") { shadowOf(cm).networkCallbacks.isEmpty() }
    }
}
