package org.chyavorec.app.ui.screens.events

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.TestBackend
import org.chyavorec.app.TestResources
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals

/**
 * Календарът на 13 декември 2026 г. — с реалните файлове от сайта (javora/index.json от 12.12.2026
 * и data/events-2027.json): „Коледа“ 18–23 декември, „Празник на пелина“ без ден (ромб над „ДЕК“),
 * после януари 2027 (Блага Димитрова, Умберто Еко…) — без януарските прояви от 2026.
 * Снимките са за преглед в клона „screenshots“.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h1000dp-xhdpi")
class EventsDecemberScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @After fun tearDown() = backend.shutdown()

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun render(calendar: Boolean): EventsViewModel {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.json("/javora/index.json", TestResources.text("site-index-2026-12.json"))
        backend.json("/data/events-2027.json", TestResources.text("site-events-2027.json"))
        // 13.12.2026, 12:00 в София.
        val container = backend.container(app, FixedClock(Instant.parse("2026-12-13T10:00:00Z")))
        app.container = container
        val vm = EventsViewModel(container.eventsRepository, container.reminders, container.clock)
        if (calendar) vm.setCalendarMode(true)
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        EventsContent(vm, navigate = {})
                    }
                }
            }
        }
        return vm
    }

    @Test fun listOnDecember13() {
        val vm = render(calendar = false)
        waitFor("Блага Димитрова")
        assertEquals(
            listOf("Коледа — Дядо Коледа пристига", "Игнажден", "Нова година", "„Празник на пелина“", "Блага Димитрова", "Умберто Еко"),
            vm.ui.value.visible.take(6).map { it.title },
        )
        waitFor("18–23")
        shot("w29-events-december")
    }

    /** Месечният календар: дните на „Коледа“ (18–23) са отбелязани; под него — и проявата без ден. */
    @Test fun calendarOnDecember13() {
        val vm = render(calendar = true)
        waitFor("Коледа — Дядо Коледа пристига")
        assertEquals(
            listOf("Коледа — Дядо Коледа пристига", "Игнажден", "Нова година", "„Празник на пелина“"),
            vm.ui.value.visible.map { it.title },
        )
        val days = vm.ui.value.daysWithEvents.map { it.toString() }
        assertEquals(true, (18..23).all { "2026-12-$it" in days }, days.toString())
        shot("w29-events-december-calendar")
    }
}
