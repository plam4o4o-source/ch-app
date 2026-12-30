package org.chyavorec.app.push

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.chyavorec.data.yavora.RequestAttestation

/**
 * Firebase App Check за заявките на ЯВОРА: доказва пред сървъра, че ги праща истинското приложение.
 * Доставчикът ([AppCheckProvider]) е Play Integrity, а в debug — официалният Debug Provider (отделен
 * source set, няма го в изданията). Токенът важи 1 час и се пази от библиотеката; иска се само при нужда
 * (фоновото подновяване е изключено в манифеста). Без Google Play, интернет или при грешка — `null`:
 * заявката тръгва без токен, а решава сървърът.
 */
class AppCheckAttestation(private val context: Context) : RequestAttestation {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val check: FirebaseAppCheck? by lazy {
        runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) return@runCatching null
            FirebaseAppCheck.getInstance().apply { installAppCheckProviderFactory(AppCheckProvider.factory(), false) }
        }.getOrNull()
    }

    override suspend fun token(): String? = try {
        withTimeoutOrNull(WAIT_MS) { check?.getAppCheckToken(false)?.value()?.token }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    override fun warm() {
        scope.launch { token() }
    }

    private companion object {
        /** Въпросът не чака повече; изтеглянето продължава и токенът е готов за следващия. */
        const val WAIT_MS = 4_000L
    }
}
