package org.chyavorec.app.di

import android.content.Context
import org.chyavorec.app.AppConfig
import org.chyavorec.app.diagnostics.Telemetry
import org.chyavorec.app.push.PushTransport
import org.chyavorec.app.remote.RemoteConfigSource
import org.chyavorec.core.AppClock
import org.chyavorec.data.yavora.RequestAttestation

/** Dev вариант: при USE_MOCK_DATA=true читателските екрани ползват демо услуги. */
object FlavorServices {
    fun demoReaderServices(config: AppConfig, clock: AppClock): ReaderServices? {
        if (!config.useMockData || config.isProduction) return null
        val demo = DemoInvLibServices(clock)
        return ReaderServices(demo, demo, demo, isDemo = true)
    }

    /** Dev (org.chyavorec.app.dev) няма Firebase — работят само проверките на сайта. */
    @Suppress("UNUSED_PARAMETER")
    fun push(context: Context): PushTransport = PushTransport.None

    @Suppress("UNUSED_PARAMETER")
    fun attestation(context: Context): RequestAttestation = RequestAttestation.None

    @Suppress("UNUSED_PARAMETER")
    fun remoteConfig(context: Context): RemoteConfigSource = RemoteConfigSource.None

    @Suppress("UNUSED_PARAMETER")
    fun telemetry(context: Context): Telemetry = Telemetry.None
}
