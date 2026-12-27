package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AnimatedSnackbar
import org.chyavorec.app.ui.components.AnimatedSnackbarVisuals
import org.chyavorec.app.ui.components.BookSkeletonList
import org.chyavorec.app.ui.components.LivingBook
import org.chyavorec.app.ui.components.LivingBookState
import org.chyavorec.app.ui.components.LivingBookSuccess
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.SearchInput
import org.chyavorec.app.ui.components.appFilterChipColors
import org.chyavorec.app.ui.screens.my.YearStory
import org.chyavorec.app.ui.share.ShareFixtures
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.book.LivingBookScene
import org.chyavorec.core.book.LivingBookVariant
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Вълна 44 „Жива книга“: кадрите от одобрената мостра (пълната, кратката, зареждането, успеха и
 * спокойният), четирите палитри, снекбарът, първото и следващите зареждания на каталога и първият
 * слайд на „Моята читателска година“. За сравнение с мострата — не сравнява пиксели.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W44BookScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private fun shot(name: String) {
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun screen(
        mode: ThemeMode = ThemeMode.LIGHT, palette: ThemePalette = ThemePalette.YAVORETS, fontScale: Float = 1f, content: @Composable () -> Unit,
    ) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale), LocalReducedMotion provides false) {
                ChitalishteTheme(mode = mode, style = ThemeStyle(palette)) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
                }
            }
        }
        settle(400)
    }

    private fun settle(ms: Long) {
        repeat((ms / 16).toInt()) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
    }

    @Composable
    private fun Still(variant: LivingBookVariant, ms: Int, width: Dp, label: String? = null) = Column(horizontalAlignment = Alignment.CenterHorizontally) {
        LivingBook(variant, Modifier.size(width, width / LivingBookScene.ASPECT), stillProgress = ms.toFloat() / variant.durationMs)
        if (label != null) Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
    }

    @Composable
    private fun Sheet(items: List<Triple<LivingBookVariant, Int, String>>) = Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        for (row in items.chunked(4)) Row { for ((v, ms, label) in row) Still(v, ms, 270.dp, label) }
    }

    /** Същите моменти като в мострата (snimki-vizia/5-kniga-kadri.png). */
    @Config(qualifiers = "bg-w1080dp-h800dp-xhdpi")
    @Test fun approvedFrames() {
        screen {
            Sheet(
                listOf(230, 350, 500, 640, 800, 870, 950, 1400).map { Triple(LivingBookVariant.FULL, it, "$it ms") } + listOf(
                    Triple(LivingBookVariant.MINI, 300, "Кратка"), Triple(LivingBookVariant.LOADING, 430, "Зареждане"),
                    Triple(LivingBookVariant.SUCCESS, 900, "Успех"), Triple(LivingBookVariant.FULL, 1400, "Без движение"),
                ),
            )
        }
        shot("w44-book-01-kadri")
    }

    /** Палитрите: светла и тъмна, пет момента. */
    @Config(qualifiers = "bg-w1000dp-h1400dp-xhdpi")
    @Test fun palettes() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                Column {
                    for (p in ThemePalette.entries) for (mode in listOf(ThemeMode.LIGHT, ThemeMode.DARK)) {
                        ChitalishteTheme(mode = mode, style = ThemeStyle(p)) {
                            Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
                                for (ms in listOf(240, 350, 500, 870, 1400)) Still(LivingBookVariant.FULL, ms, 200.dp)
                            }
                        }
                    }
                }
            }
        }
        settle(100)
        shot("w44-book-02-palitri")
    }

    /** Снекбарът: значката от затворена до отметката, във всички палитри (пълна ширина — както на телефона). */
    @Composable
    private fun Snackbars() = Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (p in listOf(0f, 0.25f, 0.45f, 0.7f, 1f)) {
            AnimatedSnackbar(AnimatedSnackbarVisuals(stringResource(R.string.want_added), LivingBookSuccess), {}, p)
        }
    }

    @Test fun snackbarLight() { screen { Snackbars() }; shot("w44-book-10-snekbar-light") }

    @Test fun snackbarDark() { screen(ThemeMode.DARK) { Snackbars() }; shot("w44-book-11-snekbar-dark") }

    @Test fun snackbarNight() { screen(ThemeMode.DARK, ThemePalette.NIGHT) { Snackbars() }; shot("w44-book-12-snekbar-night") }

    @Test fun snackbarLevski() { screen(palette = ThemePalette.LEVSKI) { Snackbars() }; shot("w44-book-13-snekbar-levski") }

    @Test fun snackbarShevitsa() { screen(palette = ThemePalette.SHEVITSA) { Snackbars() }; shot("w44-book-14-snekbar-shevitsa") }

    @Test fun snackbarFont200() { screen(fontScale = 2f) { Snackbars() }; shot("w44-book-15-snekbar-font200") }

    @Composable
    private fun Catalog(first: Boolean, still: Float?) = Column(Modifier.fillMaxSize()) {
        SearchInput("", {}, "Търси книга или автор", Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(true, {}, label = { Text("Всички") }, colors = appFilterChipColors())
            FilterChip(false, {}, label = { Text("На рафта") }, colors = appFilterChipColors())
        }
        BookSkeletonList(stringResource(R.string.loading_pages_catalog), first = if (first) remember { LivingBookState() } else null, stillProgress = still)
    }

    @Test fun firstCatalogueLight() {
        screen { Catalog(first = true, 870f / 1400) }
        shot("w44-book-20-katalog-parvo-light")
    }

    /** Истинското изиграване до края — остава отворена. */
    @Test fun firstCatalogueNightPlayed() {
        screen(ThemeMode.DARK, ThemePalette.NIGHT) { Catalog(first = true, null) }
        settle(1_600)
        shot("w44-book-21-katalog-parvo-night")
    }

    @Test fun firstCatalogueFont200() {
        screen(fontScale = 2f) { Catalog(first = true, 1f) }
        shot("w44-book-22-katalog-parvo-font200")
    }

    @Config(qualifiers = "bg-w800dp-h1280dp-hdpi")
    @Test fun firstCatalogueTablet() {
        screen { Catalog(first = true, 350f / 1400) }
        shot("w44-book-23-katalog-parvo-tablet")
    }

    @Config(qualifiers = "bg-w891dp-h411dp-land-xhdpi")
    @Test fun firstCatalogueLandscape() {
        screen { Catalog(first = true, 1f) }
        shot("w44-book-24-katalog-parvo-legnal")
    }

    @Test fun laterLoadingLight() {
        screen { Catalog(first = false, 430f / 1800) }
        shot("w44-book-25-katalog-zarezhdane-light")
    }

    @Test fun laterLoadingDark() {
        screen(ThemeMode.DARK) { Catalog(first = false, 900f / 1800) }
        shot("w44-book-26-katalog-zarezhdane-dark")
    }

    private fun year(ms: Long, name: String, fontScale: Float = 1f) {
        screen(fontScale = fontScale) { YearStory(ShareFixtures.year, onClose = {}, siteUrl = "https://chyavorec.org") }
        settle(ms - 400)
        shot(name)
    }

    @Test fun yearOpening() = year(480, "w44-book-30-godina-otvaryane")

    @Test fun yearOpened() = year(2_400, "w44-book-31-godina")

    @Test fun yearFont200() = year(2_400, "w44-book-32-godina-font200", fontScale = 2f)

    @Config(qualifiers = "bg-w891dp-h411dp-land-xhdpi")
    @Test fun yearLandscape() = year(2_400, "w44-book-33-godina-legnal")

    @Config(qualifiers = "bg-w800dp-h1280dp-hdpi")
    @Test fun yearTablet() = year(2_400, "w44-book-34-godina-tablet")
}
