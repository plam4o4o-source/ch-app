package org.chyavorec.app

import org.chyavorec.app.update.SelfUpdates

/**
 * Конфигурация от BuildConfig (виж .env.example и app/build.gradle.kts).
 * Тук няма тайни — само публични адреси.
 */
data class AppConfig(
    val siteBaseUrl: String,
    val catalogUrls: List<String>,
    /** Старото място на каталога (клон `main`) — само ако основното липсва (404). */
    val catalogLegacyUrls: List<String> = emptyList(),
    /** Празно = InvLib няма онлайн API → читателските функции са „недостъпни“. */
    val inflibApiUrl: String,
    val environment: String,
    val useMockData: Boolean,
    val versionName: String,
    val versionCode: Int,
    /** update.json на последното GitHub Release (празно = без самообновяване; винаги празно в Play). */
    val updateManifestUrl: String = "",
    /** true само в prodRelease (APK извън Google Play); false в Play и debug build-овете. */
    val selfUpdate: Boolean = false,
    /** debug | release | play */
    val buildType: String = "debug",
) {
    /** Приема се само HTTPS адрес — HTTP би изложил токените. */
    val inflibConfigured: Boolean get() = inflibApiUrl.startsWith("https://")
    val isProduction: Boolean get() = environment == "production"

    companion object {
        fun fromBuildConfig() = AppConfig(
            siteBaseUrl = BuildConfig.SITE_BASE_URL.trimEnd('/'),
            catalogUrls = BuildConfig.CATALOG_URLS.split('|').map { it.trim() }.filter { it.startsWith("https://") },
            catalogLegacyUrls = BuildConfig.CATALOG_LEGACY_URLS.split('|').map { it.trim() }.filter { it.startsWith("https://") },
            inflibApiUrl = BuildConfig.INFLIB_API_URL.trim(),
            environment = BuildConfig.APP_ENV,
            useMockData = BuildConfig.USE_MOCK_DATA,
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
            // Само извън Google Play (src/selfUpdate); в Play build-а адресът не съществува.
            updateManifestUrl = SelfUpdates.manifestUrl,
            selfUpdate = BuildConfig.SELF_UPDATE,
            buildType = BuildConfig.BUILD_TYPE,
        )
    }
}
