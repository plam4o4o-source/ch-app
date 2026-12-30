package org.chyavorec.app.network

import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Response
import org.chyavorec.app.diagnostics.AppTelemetry

/**
 * Под какво име се мери една заявка: постоянен шаблон, без номера, търсения и параметри. Мерят се само
 * важните за читателя заявки; за всичко друго (снимки, страници, чужди адреси) — `null`.
 */
object NetworkLabel {
    private val DATA = setOf("news.json", "events.json", "app-messages.json")

    fun of(url: HttpUrl, siteHost: String): String? {
        val path = url.pathSegments
        if (url.host == "raw.githubusercontent.com" || url.host == "cdn.jsdelivr.net") {
            return if (path.lastOrNull() == "katalog.json") "https://${url.host}/katalog.json" else null
        }
        if (url.host != siteHost && url.host != "www.$siteHost") return null
        return when {
            path.size == 2 && path[0] == "data" && path[1] in DATA -> "https://$siteHost/data/${path[1]}"
            path.firstOrNull() == "api" -> API[path.getOrNull(1)]?.let { "https://$siteHost/api/$it" }
            else -> null
        }
    }

    /** Мостът към библиотеката, членските карти и ЯВОРА — само общото име, без частта след него. */
    private val API = listOf("invlib", "members", "javora").associateWith { it }
}

/** Мери заявките, докато отчетите за бързодействие са включени; иначе само ги пропуска. */
class NetworkTimings(private val siteHost: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val telemetry = AppTelemetry.performance ?: return chain.proceed(chain.request())
        val request = chain.request()
        val label = NetworkLabel.of(request.url, siteHost) ?: return chain.proceed(request)
        val metric = runCatching { telemetry.beginRequest(label, request.method) }.getOrNull() ?: return chain.proceed(request)
        // При липса на връзка измерването остава незавършено и не се изпраща.
        return chain.proceed(request).also { r ->
            // Отговор само от кеша не е заявка.
            if (r.networkResponse != null) runCatching { metric.stop(r.networkResponse?.code ?: r.code, r.body.contentLength()) }
        }
    }
}
