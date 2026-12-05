package org.chyavorec.app.ui.screens.site

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.app.AppConfig
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.captureScreen
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import kotlin.test.assertTrue

/**
 * „Документи“: размерът от сайта („393.1 KB“, „988.2 Kb“, „4.1 MB“) се изписва еднакво —
 * „393,1 КБ“, „988,2 КБ“, „4,1 МБ“ (на английски „KB/MB“). Снимките — до тези на ScreenshotTest.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class DocumentsSizeScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val docs = listOf("Отчет за дейност 2025" to "393.1 KB", "Декларация за частни интереси" to "4.1 MB", "Устав" to "988.2 Kb")

    @Before fun start() {
        val files = docs.mapIndexed { i, (t, size) ->
            """{"id":"d$i","title":"$t","date":"2026-0${i + 4}-30","category":"Документи","size":"$size","url":"https://chyavorec.org/files/doc-$i.pdf"}"""
        }.joinToString(",", "[", "]")
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "/data/files.json" -> MockResponse().setBody(files)
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
    }

    @After fun stop() = server.shutdown()

    private fun launch(): AppContainer {
        val base = server.url("/").toString().trimEnd('/')
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = emptyList(), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(
            ApplicationProvider.getApplicationContext(), config,
            FixedClock(Instant.parse("2026-09-26T10:00:00Z")), XorTestCipher(), OkHttpClient(),
        )
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalAppContainer provides container) { DocumentsScreen(onBack = {}, openLink = {}) }
            }
        }
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(docs[0].first)).fetchSemanticsNodes().isNotEmpty() }
        return container
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun assertShown(part: String) =
        assertTrue(compose.onAllNodes(hasText(part, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(), "няма „$part“")

    private fun assertNotShown(part: String) =
        assertTrue(compose.onAllNodes(hasText(part, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isEmpty(), "има „$part“")

    @Test fun sizesInBulgarian() {
        launch()
        assertShown("393,1 КБ")
        assertShown("4,1 МБ")
        assertShown("988,2 КБ")
        assertNotShown("Kb")
        assertNotShown("KB")
        shot("w27-documents-sizes")
    }

    @Config(qualifiers = "en-w411dp-h891dp-xhdpi")
    @Test fun sizesInEnglish() {
        launch()
        assertShown("393.1 KB")
        assertShown("4.1 MB")
        assertShown("988.2 KB")
        assertNotShown("Kb")
        shot("w27-documents-sizes-en")
    }
}
