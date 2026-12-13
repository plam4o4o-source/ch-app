package org.chyavorec.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import org.chyavorec.core.TrustedLinks

/**
 * Режимът „поддръжка“ на сайта (`/data/maintenance.json`, таб „Поддръжка“ в админ панела):
 * [siteOff] — целият сайт е спрян; [pagesOff] — пътищата на спрените страници („/history“,
 * „/load“…), без наклонена черта накрая. На сайта такава страница пренасочва към
 * „/under-construction“; в приложението — съобщение „в ремонт“ вместо старото съдържание.
 */
@Serializable
data class SiteMaintenance(val siteOff: Boolean = false, val pagesOff: Set<String> = emptySet()) {

    /** Дали страницата на пътя [path] е спряна (или целият сайт). */
    fun isOff(path: String): Boolean = siteOff || normalize(path) in pagesOff

    /** Като [isOff], по пълния адрес на страница от сайта; неразчетен адрес — не е спрян (освен при [siteOff]). */
    fun isOffUrl(url: String): Boolean = siteOff || TrustedLinks.parse(url)?.let { normalize(it.path) in pagesOff } == true

    companion object {
        val NONE = SiteMaintenance()

        /** Пътищата на сайта: без наклонена черта накрая, празният — „/“ (както guard скриптът на сайта). */
        fun normalize(path: String): String = path.trim().trimEnd('/').ifEmpty { "/" }

        private val json = Json { ignoreUnknownKeys = true; isLenient = true }

        /** Разчита файла; неразчетен (не е JSON обект) — `null`. Непознатите полета се пропускат. */
        fun parse(text: String): SiteMaintenance? {
            val o = runCatching { json.parseToJsonElement(text) }.getOrNull() as? JsonObject ?: return null
            val siteOff = (o["siteOff"] as? JsonPrimitive)?.booleanOrNull ?: false
            val pages = (o["pagesOff"] as? JsonArray).orEmpty()
                .mapNotNull { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content?.takeIf { p -> p.isNotBlank() } }
                .map { normalize(it) }
                .toSet()
            return SiteMaintenance(siteOff, pages)
        }
    }
}
