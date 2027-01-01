package org.chyavorec.app.ui.screens.home

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.captureScreen
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.chyavorec.domain.model.RemoteFlags
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals

/** Съобщенията от дистанционните настройки на „Начало“: вид, връзка само към сайта и скриване с „×“. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h400dp-xhdpi")
class RemoteNoticesScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val opened = mutableListOf<String>()

    private fun show(name: String, mode: ThemeMode, fontScale: Float = 1f, url: String? = null) {
        backend.start()
        val c = backend.container(app, FixedClock(Instant.parse("2026-12-30T10:00:00Z")))
        val site = url ?: (c.config.siteBaseUrl.trimEnd('/') + "/novini")
        runBlocking {
            c.settings.setRemote(
                RemoteFlags.encode(
                    mapOf(
                        RemoteFlags.MAINTENANCE to """{"bg":"Сайтът се обновява. Каталогът и новините може да не са достъпни до 18:00 ч.","until":"2026-12-30T18:00:00+02:00"}""",
                        RemoteFlags.BANNER to """{"id":"shot-$name","bg":"Библиотеката е затворена на 31 декември и 1 януари.","url":"$site"}""",
                    ),
                ),
                1,
            )
        }
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalAppContainer provides c, LocalDensity provides Density(d.density, fontScale)) {
                ChitalishteTheme(mode = mode) {
                    Column(Modifier.background(MaterialTheme.colorScheme.background).padding(vertical = 12.dp)) {
                        RemoteNoticeList(rememberRemoteNotices(), openLink = { opened += it })
                    }
                }
            }
        }
        compose.waitUntil(10_000) { count("Библиотеката е затворена") == 1 }
        compose.waitForIdle()
        val dir = File("build/reports/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { compose.captureScreen().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun count(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().size

    @After fun tearDown() = runBlocking<Unit> {
        backend.container(app, FixedClock(Instant.EPOCH)).settings.setRemote("{}", 0)
        backend.shutdown()
    }

    @Test fun bannerOpensTheSiteAndCanBeHidden() {
        show("w46-notices", ThemeMode.LIGHT)
        compose.onNode(hasText("Научи повече")).performClick()
        assertEquals(1, opened.size)
        // Профилактиката няма „×“ — само банерът.
        compose.onNode(hasContentDescription("Скрий", substring = true)).performClick()
        compose.waitUntil(10_000) { count("Библиотеката е затворена") == 0 }
        assertEquals(1, count("Сайтът се обновява"))
    }

    @Test fun foreignAddressIsNeverOffered() {
        show("w46-notices-dark", ThemeMode.DARK, url = "https://example.com/novini")
        assertEquals(0, count("Научи повече"))
    }

    @Test fun largeFont() = show("w46-notices-font16", ThemeMode.LIGHT, fontScale = 1.6f)

    /** Екран, чието „на преден план“ се управлява от теста. */
    private class Screen : LifecycleOwner {
        override val lifecycle = LifecycleRegistry.createUnsafe(this).apply { currentState = Lifecycle.State.RESUMED }
    }

    /** Телефонът е спал, докато срокът е минал: при връщане „до 18:00 ч.“ вече не стои. */
    @Test fun aNoticeThatExpiredWhileAwayIsGoneOnReturn() {
        backend.start()
        val clock = FixedClock(Instant.parse("2026-12-30T10:00:00Z"))
        val c = backend.container(app, clock)
        runBlocking { c.settings.setRemote(RemoteFlags.encode(mapOf(RemoteFlags.MAINTENANCE to """{"bg":"Сайтът се обновява до 18:00 ч.","until":"2026-12-30T18:00:00+02:00"}""")), 1) }
        val screen = Screen()
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides c, LocalLifecycleOwner provides screen) {
                ChitalishteTheme { RemoteNoticeList(rememberRemoteNotices(), openLink = {}) }
            }
        }
        compose.waitUntil(10_000) { count("Сайтът се обновява") == 1 }
        compose.runOnUiThread { screen.lifecycle.currentState = Lifecycle.State.CREATED }
        clock.advanceSeconds(24 * 3600L)
        compose.runOnUiThread { screen.lifecycle.currentState = Lifecycle.State.RESUMED }
        compose.waitUntil(10_000) { count("Сайтът се обновява") == 0 }
    }
}
