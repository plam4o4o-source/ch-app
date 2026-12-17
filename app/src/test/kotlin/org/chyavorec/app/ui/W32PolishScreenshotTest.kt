package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.components.EmptyView
import org.chyavorec.app.ui.components.ErrorView
import org.chyavorec.app.ui.components.FolkEnsembleAnimation
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.screens.events.EventLeaf
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.app.ui.theme.paletteLeafTones
import org.chyavorec.core.AppError
import org.chyavorec.domain.model.Event
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import kotlin.test.assertEquals

/**
 * Вълна 32 „polish“ (след проверката на 1.2.51 на емулатор), снимки `w32p-*.png`:
 * 1. хорото (Lottie) тръгва чак когато поне 60 % от него е в изгледа — наполовина под ръба, после
 *    превъртяно навътре (средата и краят);
 * 2. празните състояния и грешките с Lottie (и облакът без връзка) — една рисунка, без втора
 *    значка до нея;
 * 3. листът на събитие в „Нощ“ — виолетова заглавка; „Яворец“, „Левски“ и „Шевица“ — бордо, както преди
 *    (проверено и по пиксел).
 * Всяко в „Яворец“ светла и тъмна и в „Нощ“.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W32PolishScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun preload() {
        // Композициите в кеша — както при второ показване (иначе се четат в друга нишка).
        val app = ApplicationProvider.getApplicationContext<WorkerTestApp>()
        LottieSpec.entries.forEach { checkNotNull(it.loadSync(app)) { "$it" } }
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.captureScreen()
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
            Surface(modifier, color = MaterialTheme.colorScheme.background) { content() }
        }
    }

    @Composable
    private fun Caption(text: String) = Text(
        text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
    )

    private fun frames(ms: Long) {
        repeat((ms / 16).toInt()) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
    }

    /**
     * Хорото в превъртащ се изглед (рамката е ръбът на екрана), трите вида един до друг: наполовина
     * под ръба (не тръгва — 3 s по-късно е в първия кадър), превъртяно навътре (средата), краят.
     */
    @Config(qualifiers = "bg-w720dp-h520dp-xhdpi")
    @Test fun horoStartsWhenMostlyInView() {
        val scrolls = looks.map { ScrollState(0) }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                Row(Modifier.fillMaxSize()) {
                    looks.forEachIndexed { i, look ->
                        Themed(look, Modifier.weight(1f).fillMaxHeight()) {
                            Column {
                                Caption(look.label)
                                Box(
                                    Modifier.padding(8.dp).fillMaxWidth().height(300.dp)
                                        .border(1.dp, MaterialTheme.colorScheme.outline),
                                ) {
                                    Column(Modifier.verticalScroll(scrolls[i]).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Spacer(Modifier.height(140.dp))
                                        Text("Състави и групи", style = MaterialTheme.typography.headlineSmall)
                                        Spacer(Modifier.height(80.dp))
                                        // 300 − 140 − 32 (заглавието) − 80 = 48 от 96 dp: долната половина е под ръба.
                                        FolkEnsembleAnimation(Modifier.size(width = 128.dp, height = 96.dp).testTag("horo-$i"))
                                        Spacer(Modifier.height(400.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        frames(3_000)
        shot("w32p-horo-1-half-below-edge")
        compose.runOnIdle { scrolls.forEach { it.dispatchRawDelta(with(compose.density) { 120.dp.toPx() }) } }
        frames(600)
        shot("w32p-horo-2-scrolled-in-mid")
        frames(2_000)
        shot("w32p-horo-3-scrolled-in-end")
    }

    /** Празно търсене, грешка, празна галерия, без връзка — една рисунка, без значка до нея. */
    @Composable
    private fun States() {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.weight(1f)) {
                Box(Modifier.weight(1f)) {
                    EmptyView(
                        "Нищо не открихме", "Опитай с друга дума.", icon = Icons.Outlined.SearchOff, lottie = LottieSpec.EMPTY_SEARCH,
                        compact = false,
                    )
                }
                Box(Modifier.weight(1f)) { ErrorView(AppError.Server(500), onRetry = {}) }
            }
            Row(Modifier.weight(1f)) {
                Box(Modifier.weight(1f)) { EmptyView("Още няма албуми", icon = Icons.Outlined.PhotoLibrary, compact = false) }
                Box(Modifier.weight(1f)) { ErrorView(AppError.Network, onRetry = {}) }
            }
        }
    }

    @Config(qualifiers = "bg-w600dp-h1000dp-xhdpi")
    @Test fun emptyAndErrorStatesHaveOneFocalPoint() {
        var current by mutableStateOf(looks.first())
        compose.setContent {
            // Намалено движение — направо спокойният кадър на анимациите (така ги вижда и снимката).
            CompositionLocalProvider(LocalReducedMotion provides true) {
                key(current) { Themed(current, Modifier.fillMaxSize()) { States() } }
            }
        }
        for (look in looks) {
            current = look
            shot("w32p-states-" + slug(look))
        }
    }

    private fun slug(look: Look) = when (look.palette) {
        ThemePalette.NIGHT -> "night"
        else -> look.palette.name.lowercase()
    } + "-" + look.mode.name.lowercase()

    private val today = LocalDate.of(2026, 12, 16)
    private val christmas = Event(
        "e1", "Коледа — Дядо Коледа пристига", "2026-12-18", place = "НЧ „Васил Левски – 1922“", category = "Коледно",
        sourceUrl = "https://chyavorec.org/events",
    )

    /** Листът в „Нощ“ (светла и тъмна) и в другите палитри — за сравнение с досегашния бордо. */
    @Config(qualifiers = "bg-w1100dp-h700dp-xhdpi")
    @Test fun eventLeafFollowsThePalette() {
        val all = listOf(
            Look("Нощ · светла", ThemeMode.LIGHT, ThemePalette.NIGHT),
            Look("Нощ · тъмна", ThemeMode.DARK, ThemePalette.NIGHT),
            Look("Яворец · светла", ThemeMode.LIGHT, ThemePalette.YAVORETS),
            Look("Яворец · тъмна", ThemeMode.DARK, ThemePalette.YAVORETS),
            Look("Левски · тъмна", ThemeMode.DARK, ThemePalette.LEVSKI),
            Look("Шевица · светла", ThemeMode.LIGHT, ThemePalette.SHEVITSA),
        )
        compose.setContent {
            Column {
                for (rowLooks in all.chunked(3)) {
                    Row(Modifier.weight(1f)) {
                        for (look in rowLooks) {
                            Themed(look, Modifier.weight(1f).fillMaxHeight()) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Caption(look.label)
                                    Box(Modifier.testTag("leaf-${look.palette}-${look.mode}")) {
                                        EventLeaf(christmas, LocalDate.parse("2026-12-18"), today)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        shot("w32p-leaf-palettes")
        // Заглавката по пиксел (в полето над месеца, вдясно — без текст и шевица).
        for (look in all) {
            val bmp = compose.onNodeWithTag("leaf-${look.palette}-${look.mode}").captureToImage().asAndroidBitmap()
            val y = with(compose.density) { (6.dp + 20.dp + 2.dp).toPx() }.toInt()
            val pixel = bmp.getPixel(bmp.width - with(compose.density) { 4.dp.toPx() }.toInt(), y)
            val expected = paletteLeafTones(look.palette, look.mode == ThemeMode.DARK).field
            assertEquals(expected.toArgb(), pixel, "${look.label}: заглавката")
            if (look.palette != ThemePalette.NIGHT) assertEquals(Brand.Burgundy.toArgb(), pixel, "${look.label}: бордо, както преди")
        }
        assertEquals(Color(0xFF4A2E94), paletteLeafTones(ThemePalette.NIGHT, true).field)
    }

    /** Отделно — „Нощ“ на целия екран на телефон (както на емулатора: events-02-leaf). */
    @Test fun nightLeafPhone() {
        var dark by mutableStateOf(false)
        compose.setContent {
            Themed(Look("", if (dark) ThemeMode.DARK else ThemeMode.LIGHT, ThemePalette.NIGHT), Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.TopCenter) {
                    EventLeaf(christmas, LocalDate.parse("2026-12-18"), today)
                }
            }
        }
        for (d in listOf(false, true)) {
            dark = d
            shot("w32p-leaf-night-" + if (d) "dark" else "light")
        }
    }
}
