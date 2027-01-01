package org.chyavorec.app.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn

/** Наблюдава дали устройството има интернет (за офлайн лентата). */
class ConnectivityObserver(context: Context) {
    private val cm = context.getSystemService(ConnectivityManager::class.java)

    fun isOnline(): Boolean = cm?.getNetworkCapabilities(cm.activeNetwork)?.let(::validated) ?: false

    private fun validated(caps: NetworkCapabilities): Boolean =
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

    /**
     * Дали изобщо има мрежа с интернет — и непотвърдена (блокирана проверка на системата,
     * VPN, частен DNS, първите секунди след свързване), на която заявките често минават.
     * За „без мрежа — не чакай заявката“; [isOnline] е по-строгото „потвърден интернет“.
     */
    fun hasNetwork(): Boolean =
        cm?.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

    /**
     * Следи мрежата по подразбиране и решава по подаденото от системата. Ново питане (activeNetwork) вътре в обратното
     * извикване може още да връща старото: след загуба на мрежата оставаше „има връзка“, а при връщането ѝ нямаше
     * промяна и екраните с грешка не се опресняваха сами. При смяна Wi-Fi ↔ мобилни данни onLost не идва.
     */
    val online: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) { trySend(validated(caps)) }
            override fun onLost(network: Network) { trySend(false) }
        }
        trySend(isOnline())
        runCatching { cm?.registerDefaultNetworkCallback(callback) }
        awaitClose { runCatching { cm?.unregisterNetworkCallback(callback) } }
        // Регистрацията и първото четене (IPC към системата) не са на главната нишка, откъдето се събира.
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    /** Дали активната мрежа е с отчитане на трафика (мобилни данни, точка за достъп). */
    fun isMetered(): Boolean {
        val caps = cm?.getNetworkCapabilities(cm.activeNetwork) ?: return cm?.isActiveNetworkMetered ?: false
        return meteredOf(caps)
    }

    /** [isMetered], опреснявано при всяка смяна на мрежата по подразбиране (Wi-Fi ↔ мобилни данни). */
    val metered: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) { trySend(meteredOf(caps)) }
            override fun onLost(network: Network) { trySend(isMetered()) }
        }
        trySend(isMetered())
        runCatching { cm?.registerDefaultNetworkCallback(callback) }
        awaitClose { runCatching { cm?.unregisterNetworkCallback(callback) } }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    private fun meteredOf(caps: NetworkCapabilities): Boolean = CoverNetworkPolicy.metered(
        notMetered = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED),
        temporarilyNotMetered = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_TEMPORARILY_NOT_METERED),
    )
}

/**
 * Кога кориците (от Open Library и сканираните на библиотеката) може да се теглят от
 * мрежата. Иначе се показват само вече кешираните (паметта/диска на Coil) — без нито
 * една заявка — а останалите книги остават с генерираната корица.
 */
object CoverNetworkPolicy {
    /** Мрежата се отчита, освен ако е без ограничение (и временно — напр. 5G с неограничен план, Android 11+). */
    fun metered(notMetered: Boolean, temporarilyNotMetered: Boolean): Boolean = !notMetered && !temporarilyNotMetered

    /** „Корици само по Wi-Fi“ спира тегленето само по мрежа с отчитане на трафика. */
    fun networkAllowed(wifiOnly: Boolean, metered: Boolean): Boolean = !(wifiOnly && metered)
}
