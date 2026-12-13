package org.chyavorec.app.ui.screens.site

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.TestBackend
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
 * Предложение 08 (вълна 31): „Работно време“ в „Контакти“ като таблица — дните по редове, читалището и
 * библиотеката една до друга, днешният ред оцветен с „ДНЕС“; в официален празник — бележка. При едър
 * шрифт — всеки ден е блок. Вградените графици (сайтът не отговаря): читалище пн–чт 08:00–16:30,
 * пт 08:00–16:00; библиотека пн–пт 08:00–12:00.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w360dp-h1500dp-xhdpi")
class HoursTableScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @After fun tearDown() = backend.shutdown()

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }

    /** Редовете на таблицата са едно цяло за TalkBack — търсят се по описанието. */
    private fun waitForSpoken(part: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription(part, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** „Контакти“ към [at] (UTC). */
    private fun render(at: String, mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        val container = backend.container(app, FixedClock(Instant.parse(at)))
        app.container = container
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalAppContainer provides container, LocalDensity provides Density(d.density, fontScale)) {
                ChitalishteTheme(mode = mode) { ContactsScreen(onBack = {}) }
            }
        }
        waitFor("Работно време")
    }

    private fun descriptions(): List<String> =
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription))
            .fetchSemanticsNodes().flatMap { it.config[SemanticsProperties.ContentDescription] }

    /** Сряда, 16 декември 2026, 10:00 — и двете отворени. */
    private val wednesday = "2026-12-16T08:00:00Z"

    @Test fun tableLight() {
        render(wednesday)
        waitForSpoken("от 08:00 до 16:30")
        // TalkBack чете деня като едно цяло, с „от … до …“.
        val spoken = descriptions()
        assertTrue(spoken.any { it == "Сряда, днес — читалище: от 08:00 до 16:30; библиотека: от 08:00 до 12:00" }, spoken.toString())
        assertTrue(spoken.any { it == "Събота — читалище: почивен ден; библиотека: почивен ден" }, spoken.toString())
        shot("w31-hours-table-light")
    }

    /** По-широк телефон (411 dp): пълните имена на дните. */
    @Config(qualifiers = "bg-w411dp-h1500dp-xhdpi")
    @Test fun tableWidePhone() {
        render(wednesday)
        waitForSpoken("от 08:00 до 16:30")
        waitFor("Понеделник")
        shot("w31-hours-table-411")
    }

    @Test fun tableDark() {
        render(wednesday, ThemeMode.DARK)
        waitForSpoken("от 08:00 до 16:30")
        shot("w31-hours-table-dark")
    }

    /** Едър шрифт: трите колони не се събират — всеки ден е блок („Читалище: 08:00–16:30“). */
    @Test fun tableLargeFont() {
        render(wednesday, fontScale = 1.6f)
        waitForSpoken("от 08:00 до 16:30")
        shot("w31-hours-table-font16")
    }

    /** Бъдни вечер (четвъртък, 24.12.2026) — официален почивен ден: „празник“ в днешния ред и бележка. */
    @Test fun holiday() {
        render("2026-12-24T08:00:00Z")
        waitFor("Днес е официален празник")
        waitForSpoken("Четвъртък, днес — читалище: празник; библиотека: празник")
        shot("w31-hours-table-holiday")
    }

    @Config(qualifiers = "bg-w840dp-h1100dp-xhdpi")
    @Test fun tableTablet() {
        render(wednesday)
        waitForSpoken("от 08:00 до 16:30")
        shot("w31-hours-table-tablet")
    }
}
