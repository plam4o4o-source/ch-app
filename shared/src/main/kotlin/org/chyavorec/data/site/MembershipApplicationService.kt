package org.chyavorec.data.site

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.data.http.HttpReply
import org.chyavorec.domain.model.MembershipApplication
import org.chyavorec.domain.model.MembershipField
import org.chyavorec.domain.model.MembershipInterest
import org.chyavorec.domain.model.MembershipRules

/** Какво стана със заявлението. */
sealed interface MembershipSubmitResult {
    /** Прието — сървърът го изпрати като писмо до читалището. */
    data object Sent : MembershipSubmitResult

    /**
     * 400: поле не мина проверката ([field]) или общо „провери и натисни още веднъж“ (без поле).
     * [message] — обяснението на сървъра (на български).
     */
    data class Invalid(val field: MembershipField?, val message: String?) : MembershipSubmitResult

    /** 429: твърде много заявления от този адрес. */
    data class RateLimited(val message: String?) : MembershipSubmitResult

    /**
     * Автоматичното изпращане не става (503 с `fallback`, отказ, неочакван отговор) — както
     * на сайта, остават другите пътища: писмо от своя имейл или страницата на сайта.
     */
    data class Unavailable(val message: String?) : MembershipSubmitResult

    /** Няма връзка — черновата остава, опитва се пак. */
    data object Offline : MembershipSubmitResult
}

/**
 * „Стани член“: изпраща заявлението до `/api/membership` на сайта — същата Vercel функция,
 * която ползва формулярът на chyavorec.org/chlenstvo (тя го праща като писмо само до
 * читалището; нищо не се записва). Заявката е като на браузъра: JSON, празно поле-капан
 * `website`, `t` — колко време е попълван формулярът, и `id` — ключ, с който повторен опит
 * (след прекъсната връзка) не праща второ писмо. Приложението не праща заглавка Origin:
 * сървърът проверява само Origin, ако го има.
 */
class MembershipApplicationService(
    private val http: HttpFetcher,
    private val baseUrl: String,
) {
    val endpoint: String get() = baseUrl.trimEnd('/') + PATH

    /** Страницата на сайта със заявлението (резервният път). */
    val pageUrl: String get() = baseUrl.trimEnd('/') + PAGE_PATH

    /**
     * [fillMs] — от отварянето на формата до натискането (сървърът отказва под
     * [MIN_FILL_MS] — така пише само робот); [id] — един и същ при повторен опит.
     */
    suspend fun submit(application: MembershipApplication, fillMs: Long, id: String): MembershipSubmitResult {
        // Същите проверки като на сървъра — невалидното изобщо не тръгва.
        MembershipRules.firstError(application)?.let { return MembershipSubmitResult.Invalid(it, null) }
        return when (val r = http.postJson(endpoint, requestJson(application, fillMs, id))) {
            is Outcome.Failure -> if (r.error == AppError.Network) MembershipSubmitResult.Offline else MembershipSubmitResult.Unavailable(null)
            is Outcome.Success -> parseReply(r.value)
        }
    }

    companion object {
        const val PATH = "/api/membership"
        const val PAGE_PATH = "/chlenstvo"

        /** Под толкова милисекунди попълване сървърът връща 400 „натиснете още веднъж“ (MIN_FILL_MS). */
        const val MIN_FILL_MS = 1500L

        private val json = Json { ignoreUnknownKeys = true }
        private val idPattern = Regex("^[\\w-]{8,64}$")

        /** Тялото на заявката — полетата и имената им са като в payload() на страницата на сайта. */
        fun requestJson(application: MembershipApplication, fillMs: Long, id: String): String {
            val a = MembershipRules.normalized(application)
            return buildJsonObject {
                put("name", a.name)
                put("place", a.place)
                put("phone", a.phone)
                put("email", a.email)
                put("kind", a.kind.apiValue)
                put("parent", a.parent)
                put("org", a.org)
                putJsonArray("ints") {
                    MembershipInterest.entries.filter { it in a.interests }.forEach { add(JsonPrimitive(it.apiValue)) }
                }
                put("note", a.note)
                put("agree", a.agree)
                // Полето-капан за роботи: човекът (и приложението) го оставя празно.
                put("website", "")
                put("t", fillMs.coerceAtLeast(0))
                if (idPattern.matches(id)) put("id", id)
            }.toString()
        }

        /** Отговорът на сървъра → резултат (кодовете са описани в api/membership.js). */
        fun parseReply(reply: HttpReply): MembershipSubmitResult {
            val body = runCatching { json.parseToJsonElement(reply.body).jsonObject }.getOrNull() ?: JsonObject(emptyMap())
            val error = (body["error"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
            return when {
                reply.code == 200 && (body["ok"] as? JsonPrimitive)?.booleanOrNull == true -> MembershipSubmitResult.Sent
                reply.code == 400 -> MembershipSubmitResult.Invalid(MembershipField.ofApi((body["field"] as? JsonPrimitive)?.contentOrNull), error)
                reply.code == 429 -> MembershipSubmitResult.RateLimited(error)
                else -> MembershipSubmitResult.Unavailable(error)
            }
        }
    }
}
