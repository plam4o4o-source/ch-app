package org.chyavorec.app.ui.screens.events

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.TestBackend
import org.chyavorec.app.TestResources
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.captureScreen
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
import kotlin.test.assertTrue

/**
 * Предложение 07 (вълна 31): събитията по месеци — залепена заглавка „Декември 2026 · N събития“ с
 * пунктир, под нея картите със значка „ден + ден от седмицата“ и „след N дни“ / „утре“ / „днес“.
 * Реалните файлове от сайта към 13 декември 2026 г. (както EventsDecemberScreenshotTest).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class EventsMonthsScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @After fun tearDown() = backend.shutdown()

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun render(mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.json("/javora/index.json", TestResources.text("site-index-2026-12.json"))
        backend.json("/data/events-2027.json", TestResources.text("site-events-2027.json"))
        // 13.12.2026, 12:00 в София.
        val container = backend.container(app, FixedClock(Instant.parse("2026-12-13T10:00:00Z")))
        app.container = container
        val vm = EventsViewModel(container.eventsRepository, container.reminders, container.clock)
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalAppContainer provides container, LocalDensity provides Density(d.density, fontScale)) {
                ChitalishteTheme(mode = mode) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        EventsContent(vm, navigate = {})
                    }
                }
            }
        }
        waitFor("Коледа")
    }

    private fun headings(): List<String> =
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            .fetchSemanticsNodes().map { n -> n.config.getOrElse(SemanticsProperties.Text) { emptyList() }.joinToString(" ") }

    @Test fun monthsLight() {
        render()
        waitFor("Декември 2026")
        // Заглавката: месецът и броят — един ред-заглавие за TalkBack.
        assertTrue(headings().any { it.contains("Декември 2026") && it.contains("събития") }, headings().toString())
        // „Коледа“ 18–23 декември — след 5 дни; значката е с дните от седмицата.
        waitFor("след 5 дни")
        waitFor("ПТ–СР")
        shot("w31-events-months-light")
    }

    @Test fun monthsDark() {
        render(ThemeMode.DARK)
        waitFor("Декември 2026")
        shot("w31-events-months-dark")
    }

    /** Превъртяно: заглавката на текущия месец стои залепена горе. */
    @Test fun stickyHeaderWhileScrolling() {
        render()
        waitFor("Декември 2026")
        // Последният превъртащ се възел е списъкът (първият — редът с филтрите).
        compose.onAllNodes(hasScrollAction()).onLast().performTouchInput { swipeUp(startY = bottom * 0.85f, endY = bottom * 0.4f) }
        compose.waitForIdle()
        shot("w31-events-months-sticky")
    }

    @Test fun monthsLargeFont() {
        render(fontScale = 1.3f)
        waitFor("Декември 2026")
        shot("w31-events-months-font13")
    }

    @Config(qualifiers = "bg-w840dp-h900dp-xhdpi")
    @Test fun monthsTablet() {
        render()
        waitFor("Януари 2027")
        shot("w31-events-months-tablet")
    }
}
