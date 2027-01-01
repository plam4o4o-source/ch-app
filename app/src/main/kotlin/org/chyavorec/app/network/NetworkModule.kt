package org.chyavorec.app.network

import android.content.Context
import java.io.IOException
import okhttp3.Cache
import okhttp3.ConnectionSpec
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.TimeUnit

object NetworkModule {
    /**
     * Един споделен клиент: само съвременен TLS, разумни timeouts, HTTP кеш за
     * изображения и статично съдържание. Никакво логване на тела/заглавки
     * (токените и личните данни не попадат в logcat). Читателският API ползва производен
     * клиент БЕЗ този кеш (AppContainer) — личните отговори не се пишат нешифровани на диска.
     *
     * [userAgent] (име и версия на приложението) се слага на всяка заявка — и на
     * производните клиенти (изображения, изтегляне на обновления), — освен ако
     * заявката сама не е задала свой.
     */
    fun okHttp(context: Context, userAgent: String, siteHost: String = ""): OkHttpClient = OkHttpClient.Builder()
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS, ConnectionSpec.RESTRICTED_TLS))
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .callTimeout(45, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .cache(Cache(File(context.cacheDir, "http"), 30L * 1024 * 1024))
        // Последен от собствените: мери цялата заявка, а не отделните пренасочвания (само при съгласие).
        .addInterceptor(NetworkTimings(siteHost))
        .addNetworkInterceptor(userAgentInterceptor(userAgent))
        .build()

    /**
     * Мрежов interceptor: тук OkHttp вече е сложил своя „okhttp/x.y“, ако заявката
     * няма User-Agent — той се заменя с [userAgent]; изрично зададеният се запазва.
     */
    private fun userAgentInterceptor(userAgent: String) = Interceptor { chain ->
        val request = chain.request()
        val current = request.header(USER_AGENT)
        if (current == null || current.startsWith("okhttp/")) {
            chain.proceed(request.newBuilder().header(USER_AGENT, userAgent).build())
        } else {
            chain.proceed(request)
        }
    }

    /**
     * За личните заявки (номер и ПИН, токени): стигат само до сървърите от [baseUrls] (и с „www.“, и без него). Пренасочване
     * към друг адрес спира тук, преди нещо да е изпратено: при 307/308 OkHttp би пратил и тялото там.
     */
    fun OkHttpClient.Builder.onlyTo(vararg baseUrls: String): OkHttpClient.Builder {
        val own = baseUrls.mapNotNull { it.toHttpUrlOrNull() }.map { it.scheme to it.host.removePrefix(WWW) }.toSet()
        return addNetworkInterceptor { chain ->
            val url = chain.request().url
            if ((url.scheme to url.host.removePrefix(WWW)) !in own) throw IOException("redirect to a foreign host")
            chain.proceed(chain.request())
        }
    }

    private const val USER_AGENT = "User-Agent"
    private const val WWW = "www."
}
