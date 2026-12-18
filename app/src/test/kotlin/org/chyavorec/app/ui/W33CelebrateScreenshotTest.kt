package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.components.ConfettiHost
import org.chyavorec.app.ui.components.ConfettiState
import org.chyavorec.app.ui.components.FestiveOrnament
import org.chyavorec.app.ui.components.HolidayOrnament
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieColors
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.MilestoneConfetti
import org.chyavorec.app.ui.components.festiveSpec
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.screens.settings.ThemeLamp
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.domain.occasion.FestiveDay
import org.chyavorec.domain.occasion.FestiveDays
import org.chyavorec.domain.occasion.HolidayCalendar
import org.chyavorec.domain.occasion.OccasionOrnament
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Вълна 33 „celebrate“, снимки `w33c-*.png`:
 * 1. празничните анимации до поздрава на „Начало“ (сурвачка, мартеница, яйце, буквите, звездата) —
 *    началото, средата и краят, в „Яворец“ светла и тъмна, „Нощ“ и „Левски“; и в заглавката;
 * 2. конфетито за постижение — кадри от избухването, вкл. в тъмната „Моята година“;
 * 3. лампата за четене на реда „Тема“ — светва (тъмна тема) и угасва (светла).
 * Плюс поведението: конфетито за постижение тръгва веднъж, при намалено движение — не.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W33CelebrateScreenshotTest {
    @get:Rule val compose = androidx.compose.ui.test.junit4.v2.createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun preload() {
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
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )

    private val days = mapOf(
        FestiveDay.SURVACHKA to LocalDate.of(2027, 1, 1),
        FestiveDay.MARTENITSA to LocalDate.of(2027, 3, 1),
        FestiveDay.EASTER_EGG to LocalDate.of(2027, 5, 2),
        FestiveDay.LETTERS to LocalDate.of(2027, 5, 24),
        FestiveDay.CHRISTMAS_STAR to LocalDate.of(2026, 12, 25),
        // Вълна 34: още празници (снимките им са и в W34SeasonsScreenshotTest).
        FestiveDay.LIBERATION to LocalDate.of(2027, 3, 3),
        FestiveDay.GERGYOVDEN to LocalDate.of(2027, 5, 6),
        FestiveDay.ENYOVDEN to LocalDate.of(2027, 6, 24),
        FestiveDay.ENLIGHTENERS to LocalDate.of(2026, 11, 1),
        FestiveDay.NIKULDEN to LocalDate.of(2026, 12, 6),
    )

    @Test fun festiveDayIsOnlyTheDayItselfAndHasItsOwnAnimation() {
        for ((day, date) in days) assertEquals(day, FestiveDays.of(date), "$date")
        assertEquals(FestiveDay.entries.size, FestiveDay.entries.map(::festiveSpec).toSet().size)
        // В тези дни украсата има орнамент (иначе — украсите са изключени — няма и анимация).
        for ((_, date) in days) assertTrue(HolidayCalendar.decorFor(date).ornament != OccasionOrnament.NONE, "$date")
    }

    /** Всеки празник: редове — видовете, колони — началото, средата, краят (голямо) и в заглавката (44 dp). */
    @Config(qualifiers = "bg-w720dp-h900dp-xhdpi")
    @Test fun festiveAnimations() {
        var current by mutableStateOf(FestiveDay.SURVACHKA)
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) {
                key(current) {
                    val day = current
                    val date = days.getValue(day)
                    val ornament = HolidayCalendar.decorFor(date).ornament
                    Column(Modifier.fillMaxSize()) {
                        for (look in looks) {
                            Themed(look, Modifier.weight(1f).fillMaxWidth()) {
                                Column {
                                    Caption("${look.label} · $date")
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.padding(horizontal = 8.dp)) {
                                        for (p in listOf(0.2f, 0.45f, 1f)) {
                                            org.chyavorec.app.ui.components.AppLottie(festiveSpec(day), Modifier.size(120.dp), stillProgress = p)
                                        }
                                        // Заглавката на „Начало“: името и празничната анимация на мястото на орнамента.
                                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text("НЧ „Васил Левски – 1922“", fontSize = 17.sp, fontWeight = FontWeight.Medium)
                                                Text("Добро утро, Мария", fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                            }
                                            FestiveOrnament(day, date, ornament, stillProgress = 1f)
                                            Spacer(Modifier.width(4.dp))
                                            HolidayOrnament(ornament)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        for (day in FestiveDay.entries) {
            current = day
            shot("w33c-holiday-" + day.name.lowercase().replace('_', '-'))
        }
    }

    /** Конфетито за постижение: кадри от избухването в четирите вида и в тъмната „Моята година“. */
    @Config(qualifiers = "bg-w900dp-h700dp-xhdpi")
    @Test fun milestoneConfettiFrames() {
        val frames = listOf(0.12f, 0.3f, 0.6f, 0.85f)
        compose.setContent {
            Column(Modifier.fillMaxSize()) {
                for (look in looks.take(3)) {
                    Themed(look, Modifier.weight(1f).fillMaxWidth()) {
                        Row(Modifier.fillMaxSize()) {
                            for (p in frames) {
                                Box(Modifier.weight(1f).fillMaxHeight()) {
                                    Caption("${look.label} · ${(p * 100).toInt()} %")
                                    MilestoneConfetti(Offset.Unspecified, LottieColors.theme(), Modifier.fillMaxSize(), stillProgress = p)
                                }
                            }
                        }
                    }
                }
                // „Моята година“ — винаги тъмна, със своите цветове (злато, пергамент, червено).
                Row(Modifier.weight(1f).fillMaxWidth().background(Brand.Ink)) {
                    val story = LottieColors(accent = Brand.Gold, ink = Brand.Parchment, paper = Brand.Ink, muted = Brand.GoldLight).festive(dark = true)
                    for (p in frames) {
                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            Text("Моята година · ${(p * 100).toInt()} %", color = Brand.Parchment, modifier = Modifier.padding(8.dp))
                            MilestoneConfetti(Offset.Unspecified, story, Modifier.fillMaxSize(), stillProgress = p)
                        }
                    }
                }
            }
        }
        shot("w33c-confetti-frames")
    }

    /** Цял телефон: избухването от бутона „Искам да прочета“ (долу) — средата му. */
    @Test fun milestoneConfettiFromATapOnPhone() {
        compose.setContent {
            Themed(looks[0], Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize()) {
                    Text("Искам да прочета", Modifier.align(Alignment.BottomCenter).padding(bottom = 180.dp), fontSize = 18.sp)
                    MilestoneConfetti(Offset(540f, 1500f), LottieColors.theme(), Modifier.fillMaxSize(), stillProgress = 0.35f)
                }
            }
        }
        shot("w33c-confetti-phone-tap")
    }

    /** Лампата на реда „Тема“: угасена (светла) и светнала (тъмна) — и кадри от светването/угасването. */
    @Config(qualifiers = "bg-w720dp-h640dp-xhdpi")
    @Test fun readingLamp() {
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) {
                Column(Modifier.fillMaxSize()) {
                    for (look in looks) {
                        Themed(look, Modifier.weight(1f).fillMaxWidth()) {
                            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                // Редът, както е в „Настройки“ (24 dp място, рисунката излиза малко встрани).
                                Row(Modifier.width(200.dp).padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ThemeLamp(dark = LocalExtendedColors.current.isDark)
                                    Spacer(Modifier.width(16.dp))
                                    Column {
                                        Text("Тема", fontSize = 16.sp)
                                        Text(look.label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                val dark = LocalExtendedColors.current.isDark
                                val spec = if (dark) LottieSpec.READING_LAMP_ON else LottieSpec.READING_LAMP_OFF
                                for (p in listOf(0f, 0.3f, 0.6f, 1f)) {
                                    org.chyavorec.app.ui.components.AppLottie(spec, Modifier.size(96.dp), stillProgress = p)
                                }
                            }
                        }
                    }
                }
            }
        }
        shot("w33c-reading-lamp")
    }

    @Test fun celebrationPlaysOnceAndNotWithReducedMotion() {
        val state = ConfettiState(seed = 1)
        var reduced by mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides reduced) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    ConfettiHost(Modifier.size(400.dp), state = state) { Text("Какво съм чел") }
                }
            }
        }
        compose.runOnIdle { state.celebrate() }
        compose.waitForIdle()
        assertEquals(1, state.celebrations)
        assertEquals(1, state.celebrated, "постижението не се показа")
        reduced = true
        compose.waitForIdle()
        compose.runOnIdle { state.celebrate() }
        compose.waitForIdle()
        assertEquals(2, state.celebrations)
        assertEquals(1, state.celebrated, "при намалено движение — без конфети")
    }
}
