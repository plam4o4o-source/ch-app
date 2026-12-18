package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.screens.my.NameDayGreeting
import org.chyavorec.app.ui.screens.my.ReadingFlame
import org.chyavorec.app.ui.screens.my.ReadingStatsCard
import org.chyavorec.app.ui.screens.my.SlideBody
import org.chyavorec.app.ui.screens.my.YearSlideKind
import org.chyavorec.app.ui.screens.my.YearStory
import org.chyavorec.app.ui.screens.my.kandiloProgress
import org.chyavorec.app.ui.screens.my.lookOf
import org.chyavorec.app.ui.screens.my.yearSlides
import org.chyavorec.app.ui.share.ShareCard
import org.chyavorec.app.ui.share.ShareCardContent
import org.chyavorec.app.ui.share.ShareFixtures
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.data.catalog.ReadingStats
import org.chyavorec.data.catalog.ReadingYear
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

/**
 * Вълна 34 „reader“, снимки `w34r-*.png`:
 * 1. именният ден на читателя — китката здравец до поздрава (началото, средата, краят) в четирите вида;
 * 2. серията на четене — кандилото на четирите степени (и пламването), в картата „Моето четене“;
 * 3. читателското дръвче — слайдът в „Моята година“ за различен брой книги, кадри от растежа,
 *    цялата история (изправено и хоризонтално) и картата за споделяне.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W34ReaderScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun preload() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        listOf(LottieSpec.NAME_DAY_GERANIUM, LottieSpec.READING_KANDILO, LottieSpec.READING_TREE).forEach { checkNotNull(it.loadSync(app)) { "$it" } }
    }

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
        Look("Левски · светла", ThemeMode.LIGHT, ThemePalette.LEVSKI),
    )

    @Composable
    private fun Themed(look: Look, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
        ChitalishteTheme(mode = look.mode, style = ThemeStyle(look.palette)) {
            Surface(modifier, color = MaterialTheme.colorScheme.background) { content() }
        }
    }

    @Composable
    private fun Caption(text: String) = Text(
        text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    )

    // ───────────── именният ден ─────────────

    /** Поздравът: редове — видовете, колони — кадри от разтварянето на китката. */
    @Config(qualifiers = "bg-w960dp-h760dp-xhdpi")
    @Test fun nameDayFrames() {
        val day = LocalDate.of(2026, 12, 25)
        compose.setContent {
            Column(Modifier.fillMaxSize()) {
                for (look in looks) {
                    Themed(look, Modifier.weight(1f).fillMaxWidth()) {
                        Column {
                            Caption(look.label)
                            Row(Modifier.fillMaxWidth()) {
                                for ((i, p) in listOf(0.25f, 0.45f, 0.65f, 1f).withIndex()) {
                                    NameDayGreeting(if (i % 2 == 0) "Христо" else "Христина", play = false, today = day, modifier = Modifier.weight(1f), stillProgress = p)
                                }
                            }
                        }
                    }
                }
            }
        }
        shot("w34r-nameday-frames")
    }

    /** В „Моето“: под картата с името, в покой — светла, тъмна и „Нощ“. */
    @Test fun nameDayOnPhone() {
        val day = LocalDate.of(2027, 1, 7)
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) {
                Column(Modifier.fillMaxSize()) {
                    for (look in looks.take(3)) {
                        Themed(look, Modifier.weight(1f).fillMaxWidth()) {
                            Column {
                                Caption(look.label)
                                Surface(color = Brand.Ink, contentColor = Brand.Parchment, shape = MaterialTheme.shapes.large,
                                    modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                    Column(Modifier.padding(20.dp)) {
                                        Text("Иван Петров", style = MaterialTheme.typography.headlineSmall)
                                        Text("Читател № 1922", color = Brand.GoldLight)
                                    }
                                }
                                NameDayGreeting("Иван", play = false, today = day)
                            }
                        }
                    }
                }
            }
        }
        shot("w34r-nameday-phone")
    }

    // ───────────── серията на четене ─────────────

    /** Кандилото: пламването и четирите степени (1, 3, 6, 9 седмици) в четирите вида. */
    @Config(qualifiers = "bg-w960dp-h640dp-xhdpi")
    @Test fun flameStages() {
        compose.setContent {
            Column(Modifier.fillMaxSize()) {
                for (look in looks) {
                    Themed(look, Modifier.weight(1f).fillMaxWidth()) {
                        Column {
                            Caption(look.label)
                            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ReadingFlame(9, Modifier.weight(1f), stillProgress = 0.1f)
                                for ((weeks, stage) in listOf(1 to 1, 3 to 2, 6 to 3, 9 to 4)) {
                                    ReadingFlame(weeks, Modifier.weight(1f), stillProgress = kandiloProgress(stage))
                                }
                            }
                        }
                    }
                }
            }
        }
        shot("w34r-flame-stages")
    }

    private fun stats(weeks: Int) = ReadingStats.Summary(
        months = listOf(1, 2, 0, 3, 4, 2, 1, 0, 5, 3, 2, 5).mapIndexed { i, n -> ReadingStats.MonthCount(YearMonth.of(2026, 1).plusMonths(i.toLong()), n) },
        sections = listOf(ReadingStats.SectionCount(8, 14), ReadingStats.SectionCount(9, 5), ReadingStats.SectionCount(null, 2)),
        thisYear = 28, favouriteAuthor = "Вазов, Иван", favouriteAuthorCount = 6, longestStreak = 11, total = 28, weekStreak = weeks,
    )

    /** Картата „Моето четене“ с кандилото над трите числа. */
    private fun flameCard(look: Look, name: String, weeks: Int) {
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) {
                Themed(look, Modifier.fillMaxSize()) {
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 16.dp)) {
                        Caption(look.label)
                        ReadingStatsCard(stats(weeks), onOpenHistory = {})
                    }
                }
            }
        }
        shot(name)
    }

    @Test fun flameCardLight() = flameCard(looks[0], "w34r-flame-card-light", 3)

    @Test fun flameCardDark() = flameCard(looks[1], "w34r-flame-card-dark", 6)

    @Test fun flameCardNight() = flameCard(looks[2], "w34r-flame-card-night", 12)

    // ───────────── читателското дръвче ─────────────

    private fun year(books: Int): ReadingYear.Summary = ShareFixtures.year.copy(books = books)

    @Composable
    private fun TreeCell(s: ReadingYear.Summary, appear: Float, label: String, modifier: Modifier) {
        Box(modifier.background(lookOf(YearSlideKind.TREE, s).brush)) {
            Text(label, color = Brand.GoldLight, fontSize = 12.sp, modifier = Modifier.padding(8.dp))
            SlideBody(s, YearSlideKind.TREE, appear = { appear }, modifier = Modifier.fillMaxSize().padding(16.dp))
        }
    }

    /** Слайдът за 1, 4, 10, 18, 24 и 40 книги (в покой). */
    @Config(qualifiers = "bg-w1020dp-h1200dp-xhdpi")
    @Test fun treeByBooks() {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.DARK) {
                Column(Modifier.fillMaxSize()) {
                    for (row in listOf(listOf(1, 4, 10), listOf(18, 24, 40))) {
                        Row(Modifier.weight(1f).fillMaxWidth()) {
                            for (n in row) TreeCell(year(n), 1f, "$n книги", Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                }
            }
        }
        shot("w34r-tree-by-books")
    }

    /** Растежът на цялото дърво (24 книги): кадри от влизането на слайда. */
    @Config(qualifiers = "bg-w1020dp-h640dp-xhdpi")
    @Test fun treeGrowing() {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.DARK) {
                Row(Modifier.fillMaxSize()) {
                    for (p in listOf(0.2f, 0.4f, 0.6f, 0.8f)) TreeCell(year(24), p, "${(p * 100).toInt()} %", Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
        shot("w34r-tree-growing")
    }

    private fun story(name: String) {
        val s = ShareFixtures.year
        compose.mainClock.autoAdvance = false
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalReducedMotion provides false) {
                    YearStory(s, onClose = {}, siteUrl = "https://chyavorec.org", initialSlide = yearSlides(s).indexOf(YearSlideKind.TREE))
                }
            }
        }
        compose.mainClock.advanceTimeBy(2_600)
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasText("дръвче", substring = true) or hasContentDescription("дръвче", substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
        shot(name)
    }

    @Test fun treeStory() = story("w34r-tree-story")

    @Config(qualifiers = "bg-w891dp-h411dp-xhdpi")
    @Test fun treeStoryLandscape() = story("w34r-tree-story-landscape")

    /** Картата за споделяне (1080 × 1920): дървото е в първия кадър (композицията се чете веднага). */
    @Config(qualifiers = "bg-w360dp-h640dp-xxhdpi")
    @Test fun treeShare() {
        val card = ShareCard.Year(ShareFixtures.year, YearSlideKind.TREE, "https://chyavorec.org")
        compose.setContent {
            Box(Modifier.requiredSize(card.format.widthDp, card.format.heightDp).testTag("card")) { ShareCardContent(card, null) }
        }
        compose.waitForIdle()
        val bmp = compose.onNodeWithTag("card").captureToImage().asAndroidBitmap()
        File(outDir, "w34r-tree-share.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
