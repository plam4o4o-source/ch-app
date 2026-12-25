package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.screens.my.BadgeSheetContent
import org.chyavorec.app.ui.screens.my.NextBookForYouContent
import org.chyavorec.app.ui.screens.my.ReaderBadgesContent
import org.chyavorec.app.ui.screens.my.ReadingGoalContent
import org.chyavorec.app.ui.screens.my.ReadingGoalSheetContent
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.data.catalog.ReaderBadges
import org.chyavorec.data.catalog.ReadingGoal
import org.chyavorec.domain.model.CatalogBook
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import kotlin.test.assertEquals

/**
 * Вълна 35 „goals“, снимки `w35g-*.png` (примерни данни):
 * 1. целта за годината — покана, напредък (по план и изоставане), последна книга, постигната,
 *    целта за следващата година (декември) — светла, тъмна и „Нощ“; листът за избор;
 * 2. значките с шевици — нищо, част и всички спечелени; обяснението; едър шрифт;
 * 3. „Следваща книга за теб“ — три корици; без препоръки — нищо.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W35GoalsScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private data class Look(val label: String, val mode: ThemeMode, val palette: ThemePalette)

    private val looks = listOf(
        Look("Яворец · светла", ThemeMode.LIGHT, ThemePalette.YAVORETS),
        Look("Яворец · тъмна", ThemeMode.DARK, ThemePalette.YAVORETS),
        Look("Нощ · тъмна", ThemeMode.DARK, ThemePalette.NIGHT),
    )

    @Composable
    private fun Themed(look: Look, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
        ChitalishteTheme(mode = look.mode, style = ThemeStyle(look.palette)) {
            Surface(modifier, color = MaterialTheme.colorScheme.background) {
                CompositionLocalProvider(LocalReducedMotion provides true) { content() }
            }
        }
    }

    @Composable
    private fun Caption(text: String) = Text(
        text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    )

    /** Трите вида една до друга, всеки със [content]. */
    private fun threeLooks(name: String, content: @Composable () -> Unit) {
        compose.setContent {
            Row(Modifier.fillMaxSize()) {
                for (look in looks) {
                    Themed(look, Modifier.weight(1f).fillMaxHeight()) {
                        Column {
                            Caption(look.label)
                            content()
                        }
                    }
                }
            }
        }
        shot(name)
    }

    // ───────────── целта за годината ─────────────

    private val june = LocalDate.of(2026, 6, 15)
    private val december = LocalDate.of(2026, 12, 19)

    @Composable
    private fun GoalStates() {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Без цел посред годината.
            ReadingGoalContent(ReadingGoal.view(emptyMap(), 4, june), june, onEdit = {}, stillProgress = 1f)
            // По план (6 от 12 към средата на юни) и изоставане (3 от 12).
            ReadingGoalContent(ReadingGoal.view(mapOf(2026 to 12), 6, june), june, onEdit = {}, stillProgress = 1f)
            ReadingGoalContent(ReadingGoal.view(mapOf(2026 to 24), 3, june), june, onEdit = {}, stillProgress = 1f)
            // Последната книга; постигната (и надмината).
            ReadingGoalContent(ReadingGoal.view(mapOf(2026 to 12), 11, december), december, onEdit = {}, stillProgress = 1f)
            ReadingGoalContent(ReadingGoal.view(mapOf(2026 to 12), 15, december), december, onEdit = {}, stillProgress = 1f)
        }
    }

    @Config(qualifiers = "bg-w1240dp-h1100dp-xhdpi")
    @Test fun goalStates() = threeLooks("w35g-goal-states") { GoalStates() }

    /** Декември без цел за годината: поканата и поставената цел за следващата; голяма цел (52). */
    @Config(qualifiers = "bg-w1240dp-h760dp-xhdpi")
    @Test fun goalDecemberAndLarge() = threeLooks("w35g-goal-december") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ReadingGoalContent(ReadingGoal.view(emptyMap(), 9, december), december, onEdit = {}, stillProgress = 1f)
            ReadingGoalContent(ReadingGoal.view(mapOf(2027 to 12), 9, december), december, onEdit = {}, stillProgress = 1f)
            ReadingGoalContent(ReadingGoal.view(mapOf(2026 to 52), 20, june), june, onEdit = {}, stillProgress = 1f)
        }
    }

    /** Лентата в средата на запълването (кадър от анимацията). */
    @Test fun goalStitching() {
        compose.setContent {
            Themed(looks[0], Modifier.fillMaxSize()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Caption("Запълване: 30 % и 70 %")
                    ReadingGoalContent(ReadingGoal.view(mapOf(2026 to 12), 8, june), june, onEdit = {}, stillProgress = 0.3f)
                    ReadingGoalContent(ReadingGoal.view(mapOf(2026 to 12), 8, june), june, onEdit = {}, stillProgress = 0.7f)
                }
            }
        }
        shot("w35g-goal-stitching")
    }

    @Config(qualifiers = "bg-w1240dp-h900dp-xhdpi")
    @Test fun goalSheet() = threeLooks("w35g-goal-sheet") {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = MaterialTheme.shapes.large, modifier = Modifier.padding(8.dp)) {
            ReadingGoalSheetContent(2027, 12, onValue = {}, hasGoal = true, onSave = {}, onRemove = {}, modifier = Modifier.padding(top = 16.dp))
        }
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = MaterialTheme.shapes.large, modifier = Modifier.padding(8.dp)) {
            ReadingGoalSheetContent(2027, 37, onValue = {}, hasGoal = false, onSave = {}, onRemove = {}, modifier = Modifier.padding(top = 16.dp))
        }
    }

    /** „По-малко/повече“ и готовите избори сменят числото (1–100); „Запази“ подава избраното. */
    @Test fun goalSheetPicksTheNumber() {
        var saved = -1
        compose.setContent {
            Themed(looks[0], Modifier.fillMaxSize()) {
                var value by remember { mutableIntStateOf(ReadingGoal.DEFAULT) }
                ReadingGoalSheetContent(2027, value, onValue = { value = ReadingGoal.clamp(it) }, hasGoal = false, onSave = { saved = value }, onRemove = {})
            }
        }
        compose.onNodeWithContentDescription("Повече").performClick()
        compose.onNodeWithText("13").assertExists()
        compose.onNodeWithText("по една на седмица").performClick()
        compose.onNodeWithText("52").assertExists()
        compose.onNodeWithContentDescription("По-малко").performClick()
        compose.onNodeWithText("Запази целта").performClick()
        compose.waitForIdle()
        assertEquals(51, saved)
        compose.onNodeWithText("Премахни целта").assertDoesNotExist()
    }

    /** Лентата казва напредъка в книги (не в проценти); надмината цел — пълна, без цел — няма лента. */
    @Test fun progressIsCountedInBooks() {
        compose.setContent {
            Themed(looks[0], Modifier.fillMaxSize()) {
                Column {
                    listOf(ReadingGoal.View(2026, 12, 5), ReadingGoal.View(2026, 52, 26), ReadingGoal.View(2026, 52, 60), ReadingGoal.View(2026, null, 3))
                        .forEach { ReadingGoalContent(it, june, onEdit = {}) }
                }
            }
        }
        val bars = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).fetchSemanticsNodes()
            .map { it.config[SemanticsProperties.ProgressBarRangeInfo] }.map { it.current to it.range }
        assertEquals(listOf(5f to 0f..12f, 26f to 0f..52f, 52f to 0f..52f), bars)
    }

    // ───────────── значките ─────────────

    private fun badges(readBooks: Int, weeks: Int, sections: Int) = ReaderBadges.badges(ReaderBadges.Counts(readBooks, weeks, sections))

    @Config(qualifiers = "bg-w1240dp-h700dp-xhdpi")
    @Test fun badgeStates() = threeLooks("w35g-badges") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ReaderBadgesContent(badges(0, 0, 1))
            ReaderBadgesContent(badges(4, 4, 3))
            ReaderBadgesContent(badges(27, 9, 7))
        }
    }

    @Config(qualifiers = "bg-w1240dp-h1000dp-xhdpi")
    @Test fun badgeSheets() = threeLooks("w35g-badge-sheet") {
        val all = badges(7, 2, 5)
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = MaterialTheme.shapes.large, modifier = Modifier.padding(8.dp)) {
            BadgeSheetContent(all.first { it.kind == ReaderBadges.Kind.FIVE_SECTIONS }, onClose = {}, modifier = Modifier.padding(top = 16.dp))
        }
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = MaterialTheme.shapes.large, modifier = Modifier.padding(8.dp)) {
            BadgeSheetContent(all.first { it.kind == ReaderBadges.Kind.TEN_BOOKS }, onClose = {}, modifier = Modifier.padding(top = 16.dp))
        }
    }

    /** Едър шрифт (×1,5) на телефон: етикетите и подсказките се пренасят, без да се режат значките. */
    @Test fun badgesLargeFont() {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 1.5f)) {
                Themed(looks[0], Modifier.fillMaxSize()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Caption("Шрифт ×1,5")
                        ReaderBadgesContent(badges(4, 4, 3))
                        ReadingGoalContent(ReadingGoal.view(mapOf(2026 to 12), 3, june), june, onEdit = {}, stillProgress = 1f)
                    }
                }
            }
        }
        shot("w35g-badges-large-font")
    }

    // ───────────── „Следваща книга за теб“ ─────────────

    private val books = listOf(
        CatalogBook(9101, "Вазов, Иван", "Под игото", udc = "821.163.2-31", available = true),
        CatalogBook(9102, "Йовков, Йордан", "Старопланински легенди", udc = "821.163.2-32", available = true),
        CatalogBook(9103, "Талев, Димитър", "Железният светилник", udc = "821.163.2-31", available = false),
    )

    @Config(qualifiers = "bg-w1240dp-h480dp-xhdpi")
    @Test fun nextBooks() = threeLooks("w35g-next-books") { NextBookForYouContent(books, onOpen = {}) }

    @Test fun nextBooksOpenTheBookAndHideWhenEmpty() {
        var opened: Long? = null
        var list by mutableListState(books)
        compose.setContent { Themed(looks[0], Modifier.fillMaxWidth()) { NextBookForYouContent(list, onOpen = { opened = it.inv }) } }
        compose.onNodeWithText("Следваща книга за теб").assertExists()
        compose.onNodeWithContentDescription("Под игото", substring = true).performClick()
        assertEquals(9101L, opened)
        list = emptyList()
        compose.waitForIdle()
        compose.onNodeWithText("Следваща книга за теб").assertDoesNotExist()
    }

    private fun mutableListState(initial: List<CatalogBook>) = androidx.compose.runtime.mutableStateOf(initial)
}
