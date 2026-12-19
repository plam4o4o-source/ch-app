package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.screens.my.ReadingRevealSession
import org.chyavorec.app.ui.screens.my.ReadingStatsCard
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.data.catalog.ReadingStats
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.YearMonth

/**
 * Вълна 35 „stats“, снимки `w35s-*.png`: „Моето четене“ с трите числа в един ред най-отгоре —
 * с богати данни (с пръстена по раздели) и с бедни (почти всичко „Без раздел“ — без пръстена),
 * в светла, тъмна и „Нощ“; и кадри от първата поява (броенето и бродирането бод по бод).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W35StatsScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun setUp() {
        ReadingRevealSession.resetAll()
        checkNotNull(LottieSpec.READING_KANDILO.loadSync(ApplicationProvider.getApplicationContext<Application>()))
    }

    private fun shot(name: String) {
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private data class Look(val label: String, val mode: ThemeMode, val palette: ThemePalette)

    private val light = Look("Яворец · светла", ThemeMode.LIGHT, ThemePalette.YAVORETS)
    private val dark = Look("Яворец · тъмна", ThemeMode.DARK, ThemePalette.YAVORETS)
    private val night = Look("Нощ · тъмна", ThemeMode.DARK, ThemePalette.NIGHT)

    private fun months(vararg n: Int) = n.mapIndexed { i, c -> ReadingStats.MonthCount(YearMonth.of(2026, 1).plusMonths(i.toLong()), c) }

    /** Богати данни: раздели от каталога, серия от 6 седмици. */
    private val rich = ReadingStats.Summary(
        months = months(1, 2, 0, 3, 4, 2, 1, 0, 2, 3, 5, 2),
        sections = listOf(8 to 14, 9 to 5, 3 to 3, 1 to 2, null to 2).map { (s, n) -> ReadingStats.SectionCount(s, n) },
        thisYear = 25, favouriteAuthor = "Вазов, Иван", favouriteAuthorCount = 5, longestStreak = 11, total = 26, weekStreak = 6,
    )

    /** Бедни данни — като на снимката от 1.2.54: 2 книги с раздел, 29 без. */
    private val poor = ReadingStats.Summary(
        months = months(0, 1, 2, 3, 2, 1, 3, 3, 3, 5, 4, 3),
        sections = listOf(8 to 2, null to 29).map { (s, n) -> ReadingStats.SectionCount(s, n) },
        thisYear = 30, favouriteAuthor = "Вазов, Иван", favouriteAuthorCount = 6, longestStreak = 11, total = 31, weekStreak = 6,
    )

    @Composable
    private fun Card(look: Look, stats: ReadingStats.Summary) {
        ChitalishteTheme(mode = look.mode, style = ThemeStyle(look.palette)) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 16.dp)) {
                    Text(
                        look.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                    ReadingStatsCard(stats, onOpenHistory = {})
                }
            }
        }
    }

    /** Неподвижният изглед (= крайният кадър на появата). */
    private fun still(look: Look, stats: ReadingStats.Summary, name: String) {
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) { Card(look, stats) }
        }
        compose.waitForIdle()
        shot(name)
    }

    @Test fun richLight() = still(light, rich, "w35s-reading-rich-light")

    @Test fun richDark() = still(dark, rich, "w35s-reading-rich-dark")

    @Test fun richNight() = still(night, rich, "w35s-reading-rich-night")

    @Test fun poorLight() = still(light, poor, "w35s-reading-poor-light")

    @Test fun poorDark() = still(dark, poor, "w35s-reading-poor-dark")

    @Test fun poorNight() = still(night, poor, "w35s-reading-poor-night")

    /** Без любим автор: две колони. */
    @Test fun noAuthorLight() = still(light, poor.copy(favouriteAuthor = null, favouriteAuthorCount = 0), "w35s-reading-no-author-light")

    /** Първата поява: кадри от броенето и бродирането (бод по бод) до крайния. */
    @Test fun revealFrames() {
        compose.mainClock.autoAdvance = false
        compose.setContent { Card(light, poor) }
        for ((i, ms) in listOf(250L, 500L, 500L, 4_000L).withIndex()) {
            compose.mainClock.advanceTimeBy(ms)
            shot("w35s-reveal-${i + 1}")
        }
    }
}
