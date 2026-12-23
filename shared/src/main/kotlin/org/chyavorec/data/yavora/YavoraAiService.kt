package org.chyavorec.data.yavora

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient

/** BgGPT през `<сайта>/api/javora` (в процес на писане; дотогава — изключен). */
class YavoraAiService(
    private val client: OkHttpClient,
    private val userAgent: String,
    private val baseUrl: String,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : YavoraAi {
    override suspend fun ready(): Boolean = false

    override suspend fun ask(question: String, previous: List<String>, onStep: (YavoraStep) -> Unit): YavoraAiReply =
        YavoraAiReply.Failed(YavoraAiReply.Reason.SERVER, null)
}
