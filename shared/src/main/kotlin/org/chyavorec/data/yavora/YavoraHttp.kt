package org.chyavorec.data.yavora

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import okhttp3.Call
import okhttp3.Callback
import okhttp3.ConnectionPool
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import okio.Buffer
import okio.BufferedSink
import okio.BufferedSource
import okio.ForwardingSource
import okio.buffer
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Заявките на ЯВОРА към сървъра на читалището. Отделен от общия клиент: без HTTP кеш (въпросите и
 * отговорите не остават на диска), без пренасочване и без повторно изпращане на POST. Нищо не се
 * записва в дневника — нито въпрос, нито отговор, нито текстът на грешката.
 */
internal class YavoraHttp(
    client: OkHttpClient,
    private val userAgent: String,
    private val io: CoroutineDispatcher,
    timeoutSeconds: Long,
    private val attestation: RequestAttestation = RequestAttestation.None,
) {
    private val http = client.newBuilder()
        .cache(null)
        .callTimeout(timeoutSeconds, TimeUnit.SECONDS)
        // Между две стъпки сървърът може да мълчи дълго — границата е общото време.
        .readTimeout(timeoutSeconds, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        // Без чакащи връзки: прекъсната стара връзка би провалила въпроса, а той не се праща втори път.
        .connectionPool(ConnectionPool(0, 1, TimeUnit.SECONDS))
        // „503 + Retry-After: 0“ кара OkHttp сам да повтори заявката — без заглавката не го прави.
        .addNetworkInterceptor { chain -> chain.proceed(chain.request()).newBuilder().removeHeader("Retry-After").build() }
        .build()

    /** GET; [read] се вика в нишката на мрежата. Хвърля [IOException] без връзка. */
    suspend fun <T> get(url: String, read: (Response) -> T): T =
        exchange(Request.Builder().url(url).header("User-Agent", userAgent).header("Accept", "application/json").build(), read)

    /** POST с JSON; [accept] — какъв отговор се чака. */
    suspend fun <T> post(url: String, json: JsonObject, accept: String, read: (Response) -> T): T = exchange(
        Request.Builder().url(url)
            .header("User-Agent", userAgent)
            .header("Accept", accept)
            // Без компресиране: редовете на потока идват веднага, а размерът на прочетеното е истинският.
            .header("Accept-Encoding", "identity")
            .header("X-Yavora-App", "1")
            // Допълнителна защита: без токен (стара система, без Google Play, без връзка) заявката тръгва както преди.
            .apply { attestation.token()?.let { header(APP_CHECK_HEADER, it) } }
            .post(OneShotJson(json.toString().toByteArray(Charsets.UTF_8)))
            .build(),
        read,
    )

    private suspend fun <T> exchange(request: Request, read: (Response) -> T): T = withContext(io) {
        val call = http.newCall(request)
        suspendCancellableCoroutine { cont ->
            // Отказът прекъсва и вече започнало четене на потока.
            cont.invokeOnCancellation { runCatching { call.cancel() } }
            call.enqueue(object : Callback {
                override fun onResponse(call: Call, response: Response) =
                    cont.resumeWith(runCatching { response.use(read) })

                override fun onFailure(call: Call, e: IOException) = cont.resumeWith(Result.failure(e))
            })
        }
    }

    /** Тялото се изпраща най-много веднъж — OkHttp не повтаря започната заявка с такова тяло. */
    private class OneShotJson(private val bytes: ByteArray) : RequestBody() {
        override fun contentType(): MediaType = JSON
        override fun contentLength(): Long = bytes.size.toLong()
        override fun isOneShot(): Boolean = true
        override fun writeTo(sink: BufferedSink) {
            sink.write(bytes)
        }
    }

    /** Отговорът е неочаквано голям — не се чете докрай. */
    class TooLargeException : IOException("reply too large")

    companion object {
        /** Официалната заглавка на Firebase App Check. */
        const val APP_CHECK_HEADER = "X-Firebase-AppCheck"
        private val JSON = "application/json".toMediaType()
        private val json = Json { ignoreUnknownKeys = true }

        /** Тялото, но най-много [maxBytes] — повече е [TooLargeException]. */
        fun bounded(response: Response, maxBytes: Long): BufferedSource =
            object : ForwardingSource(response.body.source()) {
                private var left = maxBytes
                override fun read(sink: Buffer, byteCount: Long): Long {
                    val n = super.read(sink, byteCount)
                    if (n > 0) left -= n
                    if (left < 0) throw TooLargeException()
                    return n
                }
            }.buffer()

        /** JSON обект от [text] или `null` (не е JSON, не е обект, прекъснат ред). */
        fun parse(text: String): JsonObject? = runCatching { json.parseToJsonElement(text) }.getOrNull() as? JsonObject

        fun JsonObject.text(key: String): String? = (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content
        fun JsonObject.flag(key: String): Boolean? = (this[key] as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull
        fun JsonObject.number(key: String): Int? = (this[key] as? JsonPrimitive)?.intOrNull
    }
}
