package org.chyavorec.app.di

import android.content.Context
import org.chyavorec.app.AppConfig
import org.chyavorec.app.diagnostics.Telemetry
import org.chyavorec.app.firebase.FirebaseConfigSource
import org.chyavorec.app.firebase.FirebaseTelemetry
import org.chyavorec.app.push.AppCheckAttestation
import org.chyavorec.app.push.FirebasePush
import org.chyavorec.app.push.PushTransport
import org.chyavorec.app.remote.RemoteConfigSource
import org.chyavorec.core.AppClock
import org.chyavorec.data.yavora.RequestAttestation

/**
 * Production вариант: демо данни НЕ съществуват. Дори при грешно зададен
 * USE_MOCK_DATA тук няма какво да бъде върнато — изборът е компилационен.
 */
object FlavorServices {
    @Suppress("UNUSED_PARAMETER")
    fun demoReaderServices(config: AppConfig, clock: AppClock): ReaderServices? = null

    /** Известията от читалището — Firebase Cloud Messaging. */
    fun push(context: Context): PushTransport = FirebasePush(context)

    /** App Check за заявките на ЯВОРА. */
    fun attestation(context: Context): RequestAttestation = AppCheckAttestation(context)

    /** Дистанционните настройки — Firebase Remote Config. */
    fun remoteConfig(context: Context): RemoteConfigSource = FirebaseConfigSource(context)

    /** Сривове и бързодействие — Crashlytics и Performance Monitoring, изключени до избора на читателя. */
    fun telemetry(context: Context): Telemetry = FirebaseTelemetry(context)
}
