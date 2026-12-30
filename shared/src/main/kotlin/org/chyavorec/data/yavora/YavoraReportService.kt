package org.chyavorec.data.yavora

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.OkHttpClient
import org.chyavorec.data.yavora.YavoraHttp.Companion.flag
import java.io.IOException
import java.util.Locale

/**
 * Доклад за лош отговор на BgGPT — [YavoraReports] описва договора (`api/javora/report.js` на сайта).
 * Всичко освен `{"ok": true}` е [YavoraReportResult.UNAVAILABLE] — тогава се предлага писмо.
 */
class YavoraReportService(
    client: OkHttpClient,
    userAgent: String,
    baseUrl: String,
    io: CoroutineDispatcher = Dispatchers.IO,
    attestation: RequestAttestation = RequestAttestation.None,
) : YavoraReports {
    private val http = YavoraHttp(client, userAgent, io, TIMEOUT_SECONDS, attestation)
    private val endpoint = baseUrl.trimEnd('/') + PATH

    override suspend fun send(report: YavoraReport): YavoraReportResult {
        val question = YavoraText.question(report.question)
        val body = buildJsonObject {
            put("reason", report.reason.name.lowercase(Locale.ROOT))
            // Лични данни не напускат телефона и с доклада.
            put("q", if (YavoraRules.isPersonal(question)) "" else question.take(YavoraRules.MAX_QUESTION_CLAUDE))
            put("answer", YavoraText.question(report.answer).take(MAX_ANSWER))
            put("from", report.origin.name.lowercase(Locale.ROOT))
            put("engine", report.engine.name.lowercase(Locale.ROOT))
        }
        return try {
            val accepted = http.post(endpoint, body, "application/json") { r ->
                r.code == 200 && YavoraHttp.parse(YavoraHttp.bounded(r, MAX_REPLY_BYTES).readUtf8())?.flag("ok") == true
            }
            if (accepted) YavoraReportResult.SENT else YavoraReportResult.UNAVAILABLE
        } catch (_: YavoraHttp.TooLargeException) {
            YavoraReportResult.UNAVAILABLE
        } catch (_: IOException) {
            YavoraReportResult.OFFLINE
        }
    }

    companion object {
        const val PATH = "/api/javora/report"
        private const val TIMEOUT_SECONDS = 20L
        private const val MAX_REPLY_BYTES = 4L * 1024
        private const val MAX_ANSWER = 4000
    }
}
