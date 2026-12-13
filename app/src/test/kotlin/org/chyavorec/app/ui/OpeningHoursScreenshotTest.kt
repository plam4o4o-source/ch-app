package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.R
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.ui.components.CentreOpenNowBadge
import org.chyavorec.app.ui.components.OpenNowBadge
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.chyavorec.domain.model.OpeningHours
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import java.time.LocalTime
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/**
 * Работното време на читалището и на библиотеката (вълна 27): на „Начало“ — „Читалище · …“ с кратко
 * за библиотеката; в „Контакти“ — два блока, библиотечният от страницата „Библиотека“ на сайта.
 * Снимките са за визуален преглед (клонът „screenshots“).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w360dp-h640dp-xhdpi")
class OpeningHoursScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @After fun tearDown() = backend.shutdown()

    private fun start(clock: FixedClock) = backend.start().let {
        TestBackend.allowNotificationsAndNetwork(app)
        backend.container(app, clock).also { app.container = it }
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Под „Библиотека · Нови книги“ на „Начало“ (вграденото работно време на двете) към [at]. */
    private fun homeBadge(at: String, name: String, expected: String) {
        val container = start(FixedClock(Instant.parse(at)))
        val centre = OpeningHours.parse(app.getString(R.string.contacts_fallback_hours).lines())
        val library = OpeningHours.parse(app.getString(R.string.library_fallback_hours).lines())
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(vertical = 16.dp)) {
                        SectionLabel("Библиотека · Нови книги", Modifier.padding(start = 16.dp, bottom = 8.dp))
                        CentreOpenNowBadge(centre, library, Modifier.padding(horizontal = 16.dp))
                        SectionLabel("Книгата: „Отворено“ (библиотеката)", Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp))
                        OpenNowBadge(library, Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
        waitFor(expected)
        shot(name)
    }

    /** Петък 10:00 — и двете отворени; библиотеката затваря в 12:00. */
    @Test fun homeBadgeMorning() = homeBadge(
        "2026-11-27T08:00:00Z", "w27-hours-01-home-morning", "Читалище · Отворено до 16:00 · библиотеката до 12:00",
    )

    /** Петък 13:00 — читалището работи, библиотеката не (до понеделник); „Отворено“ на книгата — затворено. */
    @Test fun homeBadgeAfternoon() = homeBadge(
        "2026-11-27T11:00:00Z", "w27-hours-02-home-afternoon", "Читалище · Отворено до 16:00 · библиотеката е затворена",
    ).also { waitFor("Затворено · отваря в понеделник в 08:00") }

    /**
     * „Контакти“: два блока — „Читалище“ (вграденото — без страницата „Контакти“) и „Библиотека“ от
     * страницата „Библиотека“ на сайта (тук — с други часове, за да се види, че са от сайта); после
     * сроковете/напомнянията ползват запазеното работно време на библиотеката.
     */
    @Config(qualifiers = "bg-w360dp-h1400dp-xhdpi")
    @Test fun contactsShowBothBlocksAndLibraryHoursComeFromTheSite() {
        val container = start(FixedClock(Instant.parse("2026-11-26T08:00:00Z")))
        val page = """<html><body><div id="hp" role="main"><div id="hp-inner">
            <h1>Библиотека</h1>
            <div class="lib-info-head">⏰ Работно Време</div>
            <table class="lib-hours-table">
            <tr><td>Понеделник</td><td>09:00 – 13:00</td></tr>
            <tr><td>Вторник</td><td>09:00 – 13:00</td></tr>
            <tr><td>Сряда</td><td>09:00 – 13:00</td></tr>
            <tr><td>Четвъртък</td><td>09:00 – 13:00</td></tr>
            <tr><td>Петък</td><td>09:00 – 13:00</td></tr>
            <tr class="off"><td>Събота</td><td>Почивен ден</td></tr>
            <tr class="off"><td>Неделя</td><td>Почивен ден</td></tr>
            </table>
            <div class="lib-info-head">📋 Правила за ползване</div>
            </div></div></body></html>"""
        backend.routes["/library"] = { MockResponse().setBody(page).setHeader("Content-Type", "text/html; charset=utf-8") }
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow("${backend.base}/kontakti"), showIntro = false)
            }
        }
        // Вълна 31: таблица по дни — двата графика един до друг (библиотеката — от сайта).
        // Редът на деня е едно цяло за TalkBack („… читалище: от 08:00 до 16:30; библиотека: от 09:00 до 13:00“).
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription("от 09:00 до 13:00", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription("от 08:00 до 16:30", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        waitFor("ЧИТАЛИЩЕ")
        // Четвъртък 10:00 — и двете отворени, всяко до своя час.
        waitFor("Отворено до 13:00")
        waitFor("Отворено до 16:30")
        shot("w27-hours-03-contacts")
        val saved = runBlocking { container.libraryHours() }
        assertEquals(LocalTime.of(13, 0), assertNotNull(saved).intervalsOn(java.time.DayOfWeek.FRIDAY).single().until)
    }
}
