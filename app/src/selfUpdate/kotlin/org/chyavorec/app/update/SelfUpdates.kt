package org.chyavorec.app.update

import android.content.Context
import okhttp3.OkHttpClient
import org.chyavorec.app.AppConfig
import org.chyavorec.app.BuildConfig
import org.chyavorec.app.data.local.SettingsStore
import org.chyavorec.core.AppClock
import org.chyavorec.data.http.HttpFetcher

/**
 * Build-овете извън Google Play (src/selfUpdate): самообновяване от GitHub Releases ([AppUpdater]).
 * Google Play build-ът има на това място празна реализация (src/noSelfUpdate) — виж [SelfUpdate].
 */
internal object SelfUpdates {
    /** update.json на последното GitHub Release (само HTTPS; празно — без самообновяване). */
    val manifestUrl: String
        get() = BuildConfig.UPDATE_MANIFEST_URL.trim().takeIf { it.startsWith("https://") }.orEmpty()

    fun create(
        context: Context,
        okHttp: OkHttpClient,
        http: HttpFetcher,
        config: AppConfig,
        settings: SettingsStore,
        clock: AppClock,
    ): SelfUpdate = AppUpdater(context, okHttp, http, config, settings, clock)
}
