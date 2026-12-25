package org.chyavorec.app.ui.screens.gallery

import android.app.Application
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import coil3.EventListener
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.annotation.ExperimentalCoilApi
import coil3.network.ConnectivityChecker
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okhttp3.mockwebserver.SocketPolicy
import org.chyavorec.app.R
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.concurrent.atomic.AtomicInteger

/** ВРЕМЕННО (debug/w42-photo): offlineThumbnailRetriesOnTap много пъти в една JVM. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class)
class BrokenPhotoLoopTest(private val n: Int) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun runs(): List<Array<Any>> = (1..(System.getenv("LOOPS") ?: "20").toInt()).map { arrayOf<Any>(it) }
    }

    @get:Rule val compose = createComposeRule()
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val server = MockWebServer()
    private val requests = AtomicInteger()
    @Volatile private var online = false
    @Volatile private var firstError = "няма грешка от Coil"

    @OptIn(DelicateCoilApi::class, ExperimentalCoilApi::class)
    @Before fun start() {
        // Едно ядро за целия процес: главната нишка често бива изместена от нишката на заявката.
        if (System.getenv("PIN") == "1" && n == 1) {
            ProcessBuilder("taskset", "-acp", "0", ProcessHandle.current().pid().toString()).inheritIO().start().waitFor()
        }
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                if (!online) return MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START)
                requests.incrementAndGet()
                return MockResponse().setResponseCode(404)
            }
        }
        server.start()
        val connectivity = object : ConnectivityChecker { override fun isOnline(): Boolean = online }
        val listener = object : EventListener() {
            override fun onError(request: ImageRequest, result: ErrorResult) {
                if (!firstError.startsWith("няма")) return
                val inline = Throwable().stackTrace.any { it.methodName.contains("setConstraints") }
                firstError = (if (inline) "INLINE (в измерването)" else "през опашката") + " " + Thread.currentThread().name + " " + result.throwable
            }
        }
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(app)
                .components { add(OkHttpNetworkFetcherFactory(callFactory = { OkHttpClient() }, connectivityChecker = { connectivity })) }
                .eventListener(listener)
                .diskCache { null }
                .build(),
        )
    }

    @OptIn(DelicateCoilApi::class)
    @After fun stop() {
        PhotoMisses.clear()
        SingletonImageLoader.reset()
        server.shutdown()
    }

    private fun hasDescription(text: String) = compose.onAllNodesWithContentDescription(text).fetchSemanticsNodes().isNotEmpty()

    @Test fun offlineThumbnailRetriesOnTap() {
        val url = server.url("/pictures/izlozhba/4.jpg").toString()
        compose.setContent {
            if (n == 1) println("INTERCEPTOR " + androidx.compose.runtime.rememberCoroutineScope().coroutineContext[kotlin.coroutines.ContinuationInterceptor]?.let { it.javaClass.name + " dispatcher=" + (it is kotlinx.coroutines.CoroutineDispatcher) })
            ChitalishteTheme { PhotoTile(url, 110.dp, "Снимка 4", Modifier.size(110.dp)) }
        }
        val retry = app.getString(R.string.action_retry)
        val shown = runCatching { compose.waitUntil(5_000) { hasDescription(retry) } }
        println("LOOP $n ${if (shown.isSuccess) "ok" else "STUCK"} първа грешка: $firstError")
        shown.getOrThrow()
        online = true
        compose.onNodeWithContentDescription(retry).performClick()
        compose.waitUntil(10_000) { hasDescription(app.getString(R.string.photo_unavailable_named, "Снимка 4")) && requests.get() >= 1 }
    }
}
