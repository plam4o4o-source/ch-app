package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.notifications.DayNoticeArt
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.day.DaySheetBody
import org.chyavorec.app.ui.screens.settings.DayNoticeRows
import org.chyavorec.app.ui.share.GREETING_ART
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.chyavorec.domain.occasion.DayNoticePrefs
import org.chyavorec.domain.occasion.DayNotices
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Вълна 40, снимки `w40n-*.png`: „Празници и имени дни“ в Настройки › Известия (светла, тъмна,
 * 200 % шрифт, английски), листът „За празника“ и картинките на известието. Плюс списъкът „Моите хора“.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W40NoticeScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val backend = TestBackend()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val today = LocalDate.of(2026, 12, 24)

    @Before fun setUp() {
        backend.start()
        app.container = backend.container(app, FixedClock(Instant.parse("2026-12-24T10:00:00Z")))
    }

    @After fun tearDown() = backend.shutdown()

    private fun save(name: String, bmp: Bitmap) =
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }

    private fun shot(name: String) {
        compose.waitForIdle()
        save(name, compose.onRoot().captureToImage().asAndroidBitmap())
    }

    @Composable
    private fun Themed(dark: Boolean = false, fontScale: Float = 1f, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(d.density, fontScale), LocalReducedMotion provides true, LocalAppContainer provides app.container,
        ) {
            ChitalishteTheme(mode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
            }
        }
    }

    @Composable
    private fun Rows(prefs: DayNoticePrefs, onPeople: (List<String>) -> Unit = {}) =
        Column(Modifier.verticalScroll(rememberScrollState())) { DayNoticeRows(prefs, today, {}, {}, {}, onPeople) }

    private val people = DayNoticePrefs(onlyMine = true, people = listOf("Стефан", "Лазар", "Богдан"))

    @Test fun settingsLight() {
        compose.setContent { Themed { Rows(DayNoticePrefs()) } }
        shot("w40n-01-settings-light")
    }

    @Test fun settingsPeopleLight() {
        compose.setContent { Themed { Rows(people) } }
        shot("w40n-02-people-light")
    }

    @Test fun settingsPeopleDark() {
        compose.setContent { Themed(dark = true) { Rows(people) } }
        shot("w40n-03-people-dark")
    }

    @Test fun settingsPeopleLargeFont() {
        compose.setContent { Themed(fontScale = 2f) { Rows(people.copy(people = listOf("Стефан"))) } }
        shot("w40n-04-people-font2")
    }

    @Config(qualifiers = "en-w411dp-h891dp-xhdpi")
    @Test fun settingsEnglish() {
        compose.setContent { Themed { Rows(people.copy(people = listOf("Stefan"))) } }
        shot("w40n-05-people-en")
    }

    /** Само име, което има ден в календара; без повторение; премахване и изчистване с потвърждение. */
    @Test fun peopleAreCheckedAgainstTheCalendar() {
        var prefs by mutableStateOf(DayNoticePrefs(onlyMine = true))
        compose.setContent { Themed { Rows(prefs) { prefs = prefs.copy(people = it) } } }
        val field = compose.onNode(hasSetTextAction())
        val add = compose.onNodeWithText("Добави")
        add.assertIsNotEnabled()
        field.performTextInput("христиан")
        compose.onNodeWithText("„Христиан“ няма имен ден в календара на приложението.", useUnmergedTree = true).assertExists()
        add.assertIsNotEnabled()
        field.performTextReplacement("стефан")
        compose.onNodeWithText("Имен ден: 27 декември · Стефановден", useUnmergedTree = true).assertExists()
        add.performClick()
        assertEquals(listOf("Стефан"), prefs.people)
        field.performTextReplacement("Стефан")
        compose.onNodeWithText("„Стефан“ вече е в списъка.", useUnmergedTree = true).assertExists()
        compose.onNodeWithContentDescription("Премахни Стефан").performClick()
        assertEquals(emptyList(), prefs.people)
        prefs = prefs.copy(people = listOf("Лазар", "Богдан"))
        compose.onNodeWithText("Изчисти списъка").performClick()
        compose.onNodeWithText("Изчисти").performClick()
        compose.runOnIdle { assertEquals(emptyList(), prefs.people) }
    }

    @Composable
    private fun Sheet(date: String) {
        val notice = assertNotNull(DayNotices.on(LocalDate.parse(date)))
        DaySheetBody(notice, onSend = if (notice.canSend) ({}) else null, modifier = Modifier.padding(top = 24.dp))
    }

    @Test fun sheetNameDay() {
        compose.setContent { Themed { Sheet("2026-12-27") } }
        compose.onNodeWithText("Стефановден").assertIsDisplayed()
        compose.onNodeWithText("Станимир", substring = true).assertExists()
        compose.onNodeWithText("Изпрати честитка").assertIsDisplayed()
        shot("w40n-06-sheet-nameday-light")
    }

    @Test fun sheetHolidayDark() {
        compose.setContent { Themed(dark = true) { Sheet("2026-12-25") } }
        compose.onNodeWithText("Рождество Христово").assertIsDisplayed()
        shot("w40n-07-sheet-christmas-dark")
    }

    @Test fun sheetQuiet() {
        compose.setContent { Themed { Sheet("2027-02-19") } }
        compose.onNodeWithText("В памет на Васил Левски").assertIsDisplayed()
        compose.onNodeWithText("Изпрати честитка").assertDoesNotExist()
        shot("w40n-08-sheet-quiet-light")
    }

    @Test fun sheetLargeFont() {
        compose.setContent { Themed(fontScale = 2f) { Sheet("2027-05-06") } }
        shot("w40n-09-sheet-font2")
    }

    @Config(qualifiers = "en-w411dp-h891dp-xhdpi")
    @Test fun sheetEnglish() {
        compose.setContent { Themed { Sheet("2026-12-17") } }
        shot("w40n-10-sheet-birthday-en")
    }

    /** Картинката на известието: във всеки ден с честитка — и никога в тих. */
    @Test fun notificationArt() = runBlocking {
        for ((name, date) in listOf(
            "christmas" to "2026-12-25", "nameday" to "2026-12-27", "easter" to "2027-05-02", "liberation" to "2027-03-03", "assumption" to "2027-08-15",
            "newyear" to "2027-01-01", "birthday" to "2026-12-17", "petrovden" to "2027-06-29", "todorovden" to "2027-03-20",
        )) {
            val bmp = assertNotNull(DayNoticeArt.bitmap(ApplicationProvider.getApplicationContext(), assertNotNull(DayNotices.on(LocalDate.parse(date)))), date)
            assertEquals(DayNoticeArt.WIDTH to DayNoticeArt.HEIGHT, bmp.width to bmp.height)
            save("w40n-11-art-$name", bmp)
        }
        assertNull(DayNoticeArt.bitmap(ApplicationProvider.getApplicationContext(), assertNotNull(DayNotices.on(LocalDate.of(2027, 6, 2)))))
        // Изрезката е в горната част на макета — над текста — за всяка рисунка.
        for ((id, art) in GREETING_ART) assertTrue(DayNoticeArt.top(id) + 270f <= art.top + 10f, id)
    }
}
