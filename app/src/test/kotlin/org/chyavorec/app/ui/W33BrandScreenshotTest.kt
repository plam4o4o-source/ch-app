package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CollectionsBookmark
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.EmptyView
import org.chyavorec.app.ui.components.FolkEnsembleRow
import org.chyavorec.app.ui.components.LOADING_LEAF_DELAY_MS
import org.chyavorec.app.ui.components.LoadingMapleLeaf
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.MapleLeafMark
import org.chyavorec.app.ui.components.SectionHeader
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
 * Вълна 33 · марката, снимки `w33-brand-*.png` (за визуален преглед в клона „screenshots“ — не
 * сравнява пиксели):
 * 1. ключовите кадри на яворовото листо, гайдата, тъпана и совата в пет вида (светла/тъмна „Яворец“,
 *    „Нощ“, „Шевица“, „Левски“);
 * 2. совата в празните „Нямаш заети книги“ и „Няма съобщения“ — средата и краят, без значка до нея;
 * 3. гайда, хоро и тъпан в реда на „За читалището“ (телефон);
 * 4. „Начало“ при първо зареждане: мястото на въртележката, после листото пада в него;
 * 5. листото над страницата „Яворец“.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W33BrandScreenshotTest {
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

    private fun frames(ms: Long) {
        repeat((ms / 16).toInt()) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
    }

    private data class Look(val label: String, val mode: ThemeMode, val palette: ThemePalette)

    private val looks = listOf(
        Look("Яворец · светла", ThemeMode.LIGHT, ThemePalette.YAVORETS),
        Look("Яворец · тъмна", ThemeMode.DARK, ThemePalette.YAVORETS),
        Look("Нощ · тъмна", ThemeMode.DARK, ThemePalette.NIGHT),
    )

    private val allLooks = looks + listOf(
        Look("Шевица · светла", ThemeMode.LIGHT, ThemePalette.SHEVITSA),
        Look("Левски · тъмна", ThemeMode.DARK, ThemePalette.LEVSKI),
    )

    private fun slug(look: Look) = when (look.palette) {
        ThemePalette.NIGHT -> "night"
        else -> look.palette.name.lowercase()
    } + "-" + look.mode.name.lowercase()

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

    /** Началото, две междинни и спокойният край. */
    private val keyFrames = listOf(0.15f, 0.35f, 0.6f, 1f)

    @Config(qualifiers = "bg-w760dp-h720dp-xhdpi")
    @Test fun keyFrames() {
        var current by mutableStateOf(LottieSpec.MAPLE_LEAF)
        compose.setContent {
            val spec = current
            Column {
                for (look in allLooks) {
                    Themed(look) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(look.label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(96.dp))
                            for (p in keyFrames) AppLottie(spec, Modifier.padding(4.dp).size(152.dp, 114.dp), stillProgress = p)
                        }
                    }
                }
            }
        }
        for (spec in listOf(LottieSpec.MAPLE_LEAF, LottieSpec.BAGPIPE, LottieSpec.DRUM, LottieSpec.LIBRARY_OWL)) {
            current = spec
            shot("w33-brand-${spec.name.lowercase()}-frames")
        }
    }

    /** Совата в двете празни състояния, един до друг — средата на анимацията и краят. */
    @Config(qualifiers = "bg-w720dp-h640dp-xhdpi")
    @Test fun owlEmptyStates() {
        var current by mutableStateOf(looks.first())
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                key(current) {
                    Themed(current, Modifier.fillMaxSize()) {
                        Row {
                            Box(Modifier.weight(1f)) {
                                EmptyView(
                                    "Нямаш заети книги", "Разгледай каталога — може би нещо ще те заинтригува.",
                                    icon = Icons.Outlined.CollectionsBookmark, lottie = LottieSpec.LIBRARY_OWL, compact = false,
                                )
                            }
                            Box(Modifier.weight(1f)) {
                                EmptyView(
                                    "Няма съобщения от читалището", icon = Icons.Outlined.Campaign, lottie = LottieSpec.LIBRARY_OWL,
                                    compact = false,
                                )
                            }
                        }
                    }
                }
            }
        }
        for (look in looks) {
            current = look
            frames(620)
            shot("w33-brand-owl-empty-${slug(look)}-mid")
            frames(1_600)
            shot("w33-brand-owl-empty-${slug(look)}-end")
        }
    }

    /** „За читалището“, „Състави и групи“: гайда, хоро и тъпан — средата и краят, три вида един под друг. */
    @Test fun ensembleRow() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                Column(Modifier.fillMaxSize()) {
                    for (look in looks) {
                        Themed(look, Modifier.weight(1f).fillMaxWidth()) {
                            Column {
                                Caption(look.label)
                                SectionHeader("Състави и групи", label = "Фолклор")
                                FolkEnsembleRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))
                            }
                        }
                    }
                }
            }
        }
        frames(500)
        shot("w33-brand-ensemble-row-mid")
        frames(2_000)
        shot("w33-brand-ensemble-row-end")
    }

    /** „Начало“ при първо зареждане: мястото на въртележката; листото — след първия кадър и закъснението. */
    @Test fun homeFirstLoadLeaf() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                Column(Modifier.fillMaxSize()) {
                    for (look in looks) {
                        Themed(look, Modifier.weight(1f).fillMaxWidth()) {
                            Column {
                                Caption(look.label)
                                Box(Modifier.padding(16.dp).fillMaxWidth().height(200.dp)) {
                                    Box(
                                        Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                    )
                                    LoadingMapleLeaf(Modifier.align(Alignment.Center).size(72.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        frames(300)
        shot("w33-brand-home-leaf-1-before")
        frames(LOADING_LEAF_DELAY_MS + 400)
        shot("w33-brand-home-leaf-2-falling")
        frames(1_500)
        shot("w33-brand-home-leaf-3-rest")
    }

    /** Страницата „Яворец“: листото над текста (краят), три вида. */
    @Test fun villagePageLeaf() {
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) {
                Column(Modifier.fillMaxSize()) {
                    for (look in looks) {
                        Themed(look, Modifier.weight(1f).fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Caption(look.label)
                                MapleLeafMark(Modifier.fillMaxWidth().padding(top = 12.dp).height(64.dp))
                                Text(
                                    "Село Яворец се намира в подножието на Балкана, на около 10 km от Габрово.",
                                    style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        shot("w33-brand-village-leaf")
    }
}
