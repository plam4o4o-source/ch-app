package org.chyavorec.app.ui

import android.app.Application
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.FittedBadgeText
import org.chyavorec.app.ui.components.openNowShortText
import org.chyavorec.app.ui.components.openNowText
import org.chyavorec.app.ui.screens.settings.ChoiceDialog
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.util.Formatters
import org.chyavorec.domain.model.OpenStatus
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Дребните поправки от вълна 27: „Отворено сега“ до корицата на книгата — на един ред (или
 * кратко, или пренесено по думи, с точката до първия ред); размерът на документите — „КБ/МБ“;
 * диалозите за избор (тема, език) — без празнина над „Затвори“. Снимките — до тези на ScreenshotTest.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class PolishScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val bg: Resources get() = app.resources
    private val en: Resources get() = app.createConfigurationContext(Configuration(app.resources.configuration).apply { setLocale(Locale.ENGLISH) }).resources

    /** 27.11.2026 е петък. */
    private val friday = LocalDate.of(2026, 11, 27)
    private val statuses = listOf(
        OpenStatus.Open(LocalTime.of(16, 30)),
        OpenStatus.ClosingSoon(LocalTime.of(16, 30)),
        OpenStatus.Closed(friday.atTime(13, 0)),
        OpenStatus.Closed(friday.plusDays(1).atTime(8, 0)),
        OpenStatus.Closed(LocalDateTime.of(2026, 11, 30, 8, 0)),
    )

    /** Колоната до корицата на книгата: 411 − 20 − 124 − 18 − 20 dp (обикновен телефон). */
    private val bookColumn = 229.dp

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Composable
    private fun Scale(scale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = scale), content = content)
    }

    /** Височината (dp) на надписа (точката и надписът са един възел с пълния текст). */
    private fun badgeHeight(text: String): Float {
        val node = compose.onNode(hasText(text)).fetchSemanticsNode()
        return node.boundsInRoot.height / node.layoutInfo.density.density
    }

    @Test fun shortTexts() {
        assertNull(openNowShortText(bg, statuses[0], friday))
        assertEquals("Затваря в 16:30", openNowShortText(bg, statuses[1], friday))
        assertEquals("Отваря в 13:00", openNowShortText(bg, statuses[2], friday))
        assertEquals("Отваря утре в 08:00", openNowShortText(bg, statuses[3], friday))
        assertEquals("Отваря в понеделник в 08:00", openNowShortText(bg, statuses[4], friday))
        assertNull(openNowShortText(bg, OpenStatus.Unknown, friday))
        assertEquals("Closes at 16:30", openNowShortText(en, statuses[1], friday))
        assertEquals("Opens tomorrow at 08:00", openNowShortText(en, statuses[3], friday))
        assertEquals("Opens on Monday at 08:00", openNowShortText(en, statuses[4], friday))
    }

    /** При обикновен шрифт в колоната до корицата — на един ред (пълният или, ако не стига, краткият). */
    @Test fun badgeFitsOnOneLineAtNormalFont() {
        val full = openNowText(bg, statuses[3], friday)!!
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                Box(Modifier.width(bookColumn)) { FittedBadgeText(full, openNowShortText(bg, statuses[3], friday), Color.Gray, Modifier) }
            }
        }
        compose.waitForIdle()
        // labelMedium: ред от 16 sp.
        assertTrue(badgeHeight(full) <= 18f, "на един ред: ${badgeHeight(full)} dp")
    }

    /** Едър шрифт: краткият надпис на един ред; TalkBack чете пълния. */
    @Test fun badgeShortensAtLargeFont() {
        val full = openNowText(bg, statuses[3], friday)!!
        val short = openNowShortText(bg, statuses[3], friday)!!
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                Scale(1.5f) { Box(Modifier.width(bookColumn)) { FittedBadgeText(full, short, Color.Gray, Modifier) } }
            }
        }
        compose.waitForIdle()
        // Пълният при 1.5× е по-широк от колоната; краткият — на един ред (24 dp).
        assertTrue(badgeHeight(full) <= 26f, "на един ред: ${badgeHeight(full)} dp")
        // TalkBack чете пълния надпис, и то веднъж (краткият не е отделен възел).
        assertEquals(listOf(AnnotatedString(full)), compose.onNode(hasText(full)).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text))
        // (В несъединеното дърво двата Text-а остават — TalkBack чете съединеното.)
        assertTrue(compose.onAllNodes(hasText(short)).fetchSemanticsNodes().isEmpty(), "краткият е отделен възел за TalkBack")
    }

    /** Всички състояния × шрифт 1 / 1.3 / 1.5 / 2 × български и английски в колоната до корицата. */
    @Config(qualifiers = "bg-w500dp-h1600dp-xhdpi")
    @Test fun badgeMatrix() {
        val scales = listOf(1f, 1.3f, 1.5f, 2f)
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(4.dp)) {
                    scales.forEach { scale ->
                        Text("× $scale", style = MaterialTheme.typography.labelSmall)
                        // Отляво — български, отдясно — английски; рамката е ширината на колоната до корицата.
                        Row {
                            listOf(bg, en).forEach { res ->
                                Column(Modifier.padding(end = 4.dp).width(bookColumn).border(0.5.dp, Color.LightGray)) {
                                    Scale(scale) {
                                        statuses.forEach { s ->
                                            FittedBadgeText(
                                                openNowText(res, s, friday)!!, openNowShortText(res, s, friday),
                                                if (s is OpenStatus.Open) Color(0xFF2E7D32) else Color.Gray, Modifier.padding(vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }
        shot("w27-open-now-badge-matrix")
    }

    @Test fun fileSizesAreConsistent() {
        assertEquals("988,2 КБ", Formatters.fileSize(app, "988.2 Kb"))
        assertEquals("393,1 КБ", Formatters.fileSize(app, "393.1 KB"))
        assertEquals("4,1 МБ", Formatters.fileSize(app, "4.1 MB"))
        assertEquals("около 1 MB", Formatters.fileSize(app, " около 1 MB "))
        assertNull(Formatters.fileSize(app, " "))
        assertNull(Formatters.fileSize(app, null))
    }

    @Config(qualifiers = "en-w411dp-h891dp-xhdpi")
    @Test fun fileSizesInEnglish() {
        assertEquals("988.2 KB", Formatters.fileSize(app, "988.2 Kb"))
        assertEquals("4.1 MB", Formatters.fileSize(app, "4,1 Mb"))
    }

    private fun themeDialog(scale: Float) {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                Scale(scale) {
                    ChoiceDialog(
                        title = "Тема", options = listOf(0 to "Както системата", 1 to "Светла", 2 to "Тъмна"),
                        selected = 0, onSelect = {}, onDismiss = {},
                    )
                }
            }
        }
        compose.waitUntil(10_000) { compose.onAllNodes(hasText("Тъмна") and isSelectable()).fetchSemanticsNodes().isNotEmpty() }
    }

    /** Под последния ред до „Затвори“ — колкото между заглавието и първия ред, не двойно. */
    private fun assertNoGapAboveClose() {
        val last = compose.onNode(hasText("Тъмна") and isSelectable()).fetchSemanticsNode()
        val close = compose.onNode(hasText("Затвори") and hasClickAction() and hasAnyAncestor(isDialog())).fetchSemanticsNode()
        val d = last.layoutInfo.density.density
        val gap = (close.boundsInRoot.top - last.boundsInRoot.bottom) / d
        assertTrue(gap in 0f..12f, "празнина над „Затвори“: $gap dp")
    }

    @Test fun themeDialogHasNoGap() {
        themeDialog(1f)
        assertNoGapAboveClose()
        shot("w27-theme-dialog")
    }

    @Test fun themeDialogHasNoGapAtLargeFont() {
        themeDialog(1.5f)
        assertNoGapAboveClose()
        shot("w27-theme-dialog-font15")
    }

    @Test fun languageDialog() {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.DARK) {
                Scale(1.5f) {
                    ChoiceDialog(
                        title = "Език", options = listOf("" to "Както системата", "bg" to "Български", "en" to "English"),
                        selected = "bg", onSelect = {}, onDismiss = {},
                    )
                }
            }
        }
        compose.waitUntil(10_000) { compose.onAllNodes(hasText("English") and isSelectable()).fetchSemanticsNodes().isNotEmpty() }
        shot("w27-language-dialog-font15-dark")
    }
}
