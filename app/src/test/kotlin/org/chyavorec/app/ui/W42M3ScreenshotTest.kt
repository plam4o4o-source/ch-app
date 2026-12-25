package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.screens.catalog.BookListItem
import org.chyavorec.app.ui.screens.news.NewsRow
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.NewsArticle
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Вълна 42 „m3“, снимки `w42-m3-1*.png`: датата в реда на новина не се къса (и „г.“ не остава сама) на
 * тесен телефон и при шрифт 200 %; етикетът „Не е на рафта“ върху отбелязания ред в каталога.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w360dp-h640dp-xhdpi")
class W42M3ScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private val news = listOf(
        NewsArticle("1", "Участие в Деветия празник на народното творчество", "https://chyavorec.org/news/1", Instant.parse("2026-08-25T09:00:00Z").toEpochMilli(), category = "Събитие"),
        NewsArticle("2", "Нова книга за историята на селото", "https://chyavorec.org/news/2", Instant.parse("2026-09-28T09:00:00Z").toEpochMilli(), category = "Библиотека"),
    )

    private fun show(mode: ThemeMode, palette: ThemePalette, fontScale: Float, content: @androidx.compose.runtime.Composable () -> Unit) = compose.setContent {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalReducedMotion provides true, LocalDensity provides Density(d.density, fontScale)) {
            ChitalishteTheme(mode = mode, style = ThemeStyle(palette)) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { Column { content() } }
            }
        }
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** [part] във всеки текст, който го съдържа, е на един ред и не е отрязан. */
    private fun assertOnOneLine(part: String) {
        val nodes = compose.onAllNodes(hasText(part, substring = true), useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue(nodes.isNotEmpty(), part)
        for (node in nodes) {
            val layout = mutableListOf<TextLayoutResult>().also { node.config[SemanticsActions.GetTextLayoutResult].action!!(it) }.first()
            val from = layout.layoutInput.text.text.indexOf(part)
            assertEquals(layout.getLineForOffset(from), layout.getLineForOffset(from + part.length - 1), part)
            assertEquals(false, layout.hasVisualOverflow, part)
        }
    }

    private fun rows(mode: ThemeMode, palette: ThemePalette, fontScale: Float, name: String, whole: Boolean = true) {
        show(mode, palette, fontScale) { news.forEach { NewsRow(it, onClick = {}, isFavorite = false, onToggleFavorite = {}) } }
        // При 200 % датата е по-широка от реда: пренася се между думите, но „г.“ остава до годината.
        val parts = if (whole) listOf("25\u00A0август\u00A02026\u00A0г.", "28\u00A0септември\u00A02026\u00A0г.") else listOf("2026\u00A0г.", "август", "септември")
        parts.forEach { assertOnOneLine(it) }
        shot(name)
    }

    @Test fun newsRowsNarrow() = rows(ThemeMode.LIGHT, ThemePalette.YAVORETS, 1f, "w42-m3-10-news-narrow")

    @Test fun newsRowsNightDark() = rows(ThemeMode.DARK, ThemePalette.NIGHT, 1f, "w42-m3-11-news-narrow-night-dark")

    @Test fun newsRowsLargeFont() = rows(ThemeMode.LIGHT, ThemePalette.YAVORETS, 2f, "w42-m3-12-news-narrow-font2", whole = false)

    private fun books(mode: ThemeMode, palette: ThemePalette, name: String) {
        val b = CatalogBook(136, "Колев, Симеон", "Белият дома", year = "2010", available = false)
        show(mode, palette, 1f) {
            BookListItem(b, onClick = {})
            BookListItem(b, onClick = {}, isSelected = true)
        }
        shot(name)
    }

    @Test fun selectedBookLight() = books(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w42-m3-13-selected-book-light")

    @Test fun selectedBookDark() = books(ThemeMode.DARK, ThemePalette.YAVORETS, "w42-m3-14-selected-book-dark")
}
