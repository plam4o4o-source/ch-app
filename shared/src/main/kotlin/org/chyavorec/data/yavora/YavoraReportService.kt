package org.chyavorec.data.yavora

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient

/** Доклад за лош отговор през `<сайта>/api/javora/report` (в процес на писане; дотогава — недостъпен). */
class YavoraReportService(
    private val client: OkHttpClient,
    private val userAgent: String,
    private val baseUrl: String,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : YavoraReports {
    override suspend fun send(report: YavoraReport): YavoraReportResult = YavoraReportResult.UNAVAILABLE
}
