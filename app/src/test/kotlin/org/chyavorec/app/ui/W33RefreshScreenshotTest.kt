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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AppListItem
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.BookSkeletonList
import org.chyavorec.app.ui.components.LeafRefreshBox
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.SearchInput
import org.chyavorec.app.ui.components.StitchRefreshIndicator
import org.chyavorec.app.ui.components.appFilterChipColors
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Вълна 33 „refresh“: редицата шевица в диска на „дръпни за опресняване“ (дърпане 30/60/100 %
 * и кадри от минаването на конеца) и прелистващата се книга над skeleton-а при първото
 * зареждане на каталога и новините — в „Яворец“ светла и тъмна, „Шевица“, „Левски“ и „Нощ“.
 * За визуален преглед (клонът „screenshots“) — не сравнява пиксели.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W33RefreshScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun preload() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        checkNotNull(LottieSpec.REFRESH_STITCH.loadSync(context))
        checkNotNull(LottieSpec.PAGE_FLIP.loadSync(context))
    }

    /** Кадър по кадър (с празен ход между тях) — анимацията се чете и ефектите тръгват още в първия. */
    private fun settle(ms: Long) {
        repeat((ms / 16).toInt()) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
    }

    private fun shot(name: String) {
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private data class Look(val label: String, val mode: ThemeMode, val palette: ThemePalette)

    private val looks = listOf(
        Look("Яворец · светла", ThemeMode.LIGHT, ThemePalette.YAVORETS),
        Look("Яворец · тъмна", ThemeMode.DARK, ThemePalette.YAVORETS),
        Look("Шевица · светла", ThemeMode.LIGHT, ThemePalette.SHEVITSA),
        Look("Левски · тъмна", ThemeMode.DARK, ThemePalette.LEVSKI),
        Look("Нощ · тъмна", ThemeMode.DARK, ThemePalette.NIGHT),
        Look("Нощ · светла", ThemeMode.LIGHT, ThemePalette.NIGHT),
    )

    @Composable
    private fun Label(text: String) = Text(text, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

    /** Индикаторът, дръпнат до [fraction]; [still] — точно този кадър (минаването на конеца). */
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun Pulled(fraction: Float, refreshing: Boolean = false, still: Float? = null, label: String) {
        val state = rememberPullToRefreshState()
        LaunchedEffect(Unit) { state.snapTo(fraction) }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(58.dp, 92.dp)) { StitchRefreshIndicator(state, refreshing, Modifier.align(Alignment.TopCenter), stillProgress = still) }
            Label(label)
        }
    }

    /** Дърпане 30/60/100 % (кадърът следва пръста) и три кадъра от минаването на конеца. */
    @Config(qualifiers = "bg-w480dp-h900dp-xhdpi")
    @Test fun indicatorFrames() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                Column {
                    for (look in looks) {
                        ChitalishteTheme(mode = look.mode, style = ThemeStyle(look.palette)) {
                            Row(
                                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    look.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.width(72.dp),
                                )
                                Pulled(0.3f, label = "30 %")
                                Pulled(0.6f, label = "60 %")
                                Pulled(1f, label = "100 %")
                                Pulled(1f, refreshing = true, still = 0.6f, label = "конец 1")
                                Pulled(1f, refreshing = true, still = 0.75f, label = "конец 2")
                                Pulled(1f, refreshing = true, still = 1f, label = "край")
                            }
                        }
                    }
                }
            }
        }
        settle(400)
        shot("w33-refresh-indicator-frames")
    }

    /** Горната част на „Новини“ и списъкът под индикатора, дръпнат до 70 % — в „Нощ“ и „Яворец“. */
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun NewsPulled(fraction: Float) {
        val state = rememberPullToRefreshState()
        LaunchedEffect(Unit) { state.snapTo(fraction) }
        LeafRefreshBox(false, onRefresh = {}, state = state, modifier = Modifier.fillMaxWidth().height(300.dp).background(MaterialTheme.colorScheme.background)) {
            Column(Modifier.fillMaxSize()) {
                SearchInput("", {}, "Търси в новините", Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp))
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(true, {}, label = { Text("Всички") }, colors = appFilterChipColors())
                    FilterChip(false, {}, label = { Text("Запазени") }, colors = appFilterChipColors())
                }
                LazyColumn(Modifier.fillMaxSize()) {
                    items((1..5).toList()) { i -> AppListItem(headlineContent = { Text("Новина номер $i") }) }
                }
            }
        }
    }

    @Test fun pullOverNews() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                Column {
                    ChitalishteTheme(mode = ThemeMode.LIGHT) { NewsPulled(0.7f) }
                    ChitalishteTheme(mode = ThemeMode.DARK, style = ThemeStyle(ThemePalette.NIGHT)) { NewsPulled(1f) }
                    ChitalishteTheme(mode = ThemeMode.DARK) { NewsPulled(0.45f) }
                }
            }
        }
        settle(400)
        shot("w33-refresh-news-pull")
    }

    /** Книгата: кадри от прелистването (страниците една по една) и спокойният край. */
    @Config(qualifiers = "bg-w480dp-h900dp-xhdpi")
    @Test fun bookFrames() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Column {
                for (look in looks) {
                    ChitalishteTheme(mode = look.mode, style = ThemeStyle(look.palette)) {
                        Row(
                            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                look.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.width(64.dp),
                            )
                            for (p in listOf(0.2f, 0.32f, 0.5f, 0.68f, 1f)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    AppLottie(LottieSpec.PAGE_FLIP, Modifier.size(76.dp, 57.dp), stillProgress = p)
                                    Label("p=$p")
                                }
                            }
                        }
                    }
                }
            }
        }
        settle(400)
        shot("w33-refresh-book-frames")
    }

    /** Първото зареждане на каталога (търсачка и чипове отгоре) с книгата над skeleton-а. */
    @Composable
    private fun CatalogLoading(still: Float?) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            SearchInput("", {}, "Търси книга или автор", Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(true, {}, label = { Text("Всички") }, colors = appFilterChipColors())
                FilterChip(false, {}, label = { Text("На рафта") }, colors = appFilterChipColors())
            }
            BookSkeletonList(stringResource(R.string.loading_pages_catalog), stillProgress = still)
        }
    }

    @Test fun catalogLoadingLight() = loading(ThemeMode.LIGHT, ThemePalette.YAVORETS, still = null, name = "w33-refresh-catalog-loading-light")

    @Test fun catalogLoadingMidFlip() = loading(ThemeMode.LIGHT, ThemePalette.SHEVITSA, still = 0.4f, name = "w33-refresh-catalog-loading-shevitsa-mid")

    @Test fun catalogLoadingNight() = loading(ThemeMode.DARK, ThemePalette.NIGHT, still = null, name = "w33-refresh-catalog-loading-night-dark")

    @Config(qualifiers = "en-w411dp-h891dp-xhdpi")
    @Test fun catalogLoadingEnglishDark() = loading(ThemeMode.DARK, ThemePalette.YAVORETS, still = null, name = "w33-refresh-catalog-loading-en-dark")

    private fun loading(mode: ThemeMode, palette: ThemePalette, still: Float?, name: String) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                ChitalishteTheme(mode = mode, style = ThemeStyle(palette)) { CatalogLoading(still) }
            }
        }
        // Изиграна веднъж (1,4 s) — после остава отворена.
        settle(1_800)
        shot(name)
    }

    /** Новините: надписът под книгата и skeleton-ът на списъка (намалено движение — направо отворената). */
    @Test fun newsLoadingReducedMotion() {
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) {
                ChitalishteTheme(mode = ThemeMode.LIGHT, style = ThemeStyle(ThemePalette.LEVSKI)) {
                    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        BookSkeletonList(stringResource(R.string.loading_pages_news))
                    }
                }
            }
        }
        shot("w33-refresh-news-loading-reduced")
    }
}
