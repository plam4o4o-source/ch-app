package org.chyavorec.app.update

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import okhttp3.OkHttpClient
import org.chyavorec.app.AppConfig
import org.chyavorec.app.data.local.SettingsStore
import org.chyavorec.core.AppClock
import org.chyavorec.data.http.HttpFetcher

/**
 * Google Play build (prodPlay и производните му): обновява само Google Play. Тук няма код за
 * изтегляне и инсталиране (PackageInstaller), адрес на update.json, настройки или диалог за
 * обновяване — само празна реализация на [SelfUpdate]. Истинската е в src/selfUpdate.
 * CI проверява, че AAB-ът за Play не съдържа PackageInstaller$Session и адреса на update.json.
 */
internal object SelfUpdates {
    /** Няма адрес на update.json в Google Play build-а. */
    val manifestUrl: String get() = ""

    @Suppress("UNUSED_PARAMETER")
    fun create(
        context: Context,
        okHttp: OkHttpClient,
        http: HttpFetcher,
        config: AppConfig,
        settings: SettingsStore,
        clock: AppClock,
    ): SelfUpdate = NoSelfUpdate
}

/** Без самообновяване: нищо не проверява, не показва и не инсталира. */
private object NoSelfUpdate : SelfUpdate {
    override val enabled: Boolean get() = false
    override fun checkOnLaunch() = Unit
    override fun showPrompt() = Unit
    override fun checkNow() = Unit
    override suspend fun checkInBackground() = Unit

    @Composable
    override fun Dialog() = Unit

    @Composable
    override fun ReadyCard(modifier: Modifier) = Unit

    @Composable
    override fun statusText(): String = ""
}
