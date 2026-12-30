package org.chyavorec.app.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import org.chyavorec.app.push.await
import org.chyavorec.app.push.value
import org.chyavorec.app.remote.RemoteConfigSource
import org.chyavorec.app.remote.RemoteSettings
import org.chyavorec.domain.model.RemoteFlags

/** Firebase Remote Config (безплатният план): обикновено изтегляне, без постоянна връзка в реално време. */
class FirebaseConfigSource(private val context: Context) : RemoteConfigSource {
    override val available: Boolean by lazy { runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false) }

    override suspend fun fetch(): Map<String, String> {
        val config = FirebaseRemoteConfig.getInstance()
        config.setConfigSettingsAsync(
            FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(RemoteSettings.MIN_INTERVAL_MS / 1000)
                .setFetchTimeoutInSeconds(FETCH_TIMEOUT_SECONDS)
                .build(),
        ).await()
        config.fetchAndActivate().value()
        return config.all.filter { (key, v) -> key in RemoteFlags.KEYS && v.source == FirebaseRemoteConfig.VALUE_SOURCE_REMOTE }
            .mapValues { it.value.asString() }
    }

    private companion object {
        const val FETCH_TIMEOUT_SECONDS = 20L
    }
}
