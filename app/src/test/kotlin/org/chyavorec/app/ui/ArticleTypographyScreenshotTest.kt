package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.ContentBlocksView
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.screens.news.ArticleReading
import org.chyavorec.app.ui.screens.news.ArticleToolbar
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.domain.model.ContentBlock
import org.chyavorec.domain.model.TextRun
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Типографията на статията: абзаците от сайта (разделени с `<br>`) с въздух помежду им,
 * буквицата в първия абзац (светла/тъмна тема, шрифт 1.3, английски интерфейс) и краят на
 * статията — последният ред над плаващата лента. Снимки за преглед (клонът „screenshots“).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class ArticleTypographyScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.onNodeWithTag("root").captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Новина от сайта: абзаци с един `<br>` (като в news.json), списък и цитат. */
    private val bgBlocks = listOf(
        ContentBlock.Paragraph(listOf(TextRun(
            "Групата за народни танци при НЧ „Васил Левски – 1922“ с. Яворец с ръководител Ради Мирчев, достойно участие във фолклорния фестивал „Врабево в ритми“ 2026\n" +
                "С много настроение, талант и любов към българския фолклор Групата за народни танци при НЧ „Васил Левски – 1922“ – с. Яворец взе участие в Третия фолклорен фестивал „Врабево в ритми“ 2026, организиран в с. Врабево, община Троян.\n" +
                "Нашите танцьори представиха достойно читалището и село Яворец, като получиха диплом за участие и признание за приноса си към съхраняването и популяризирането на българските народни традиции.",
        ))),
        ContentBlock.Paragraph(listOf(TextRun("Благодарим на организаторите за поканата и прекрасната възможност да бъдем част от празника! "), TextRun("Пожелаваме им още много успешни издания.", bold = true))),
        ContentBlock.BulletList(listOf(listOf(TextRun("Диплом за участие")), listOf(TextRun("Грамота от кмета на общината")))),
        ContentBlock.Quote("Народното творчество има своето достойно място и в съвременния свят."),
        ContentBlock.Paragraph(listOf(TextRun("НЧ „Васил Левски – 1922“\nс. Яворец\nобщина Троян"))),
    )

    private val enBlocks = listOf(
        ContentBlock.Paragraph(listOf(TextRun(
            "With plenty of spirit, talent and love for Bulgarian folklore, the folk dance group of the Vasil Levski 1922 community centre took part in the third Vrabevo in Rhythms folklore festival.\n" +
                "Our dancers represented the community centre and the village of Yavorets with dignity and received a diploma for their contribution to keeping the traditions alive.",
        ))),
        ContentBlock.Paragraph(listOf(TextRun("We thank the organisers for the invitation and wish them many more successful festivals."))),
    )

    @Composable
    private fun Article(dark: Boolean, fontScale: Float, title: String, blocks: List<ContentBlock>, scroll: ScrollState) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale), LocalReducedMotion provides true) {
            ChitalishteTheme(mode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT) {
                // Surface — цветът на текста по подразбиране (заглавието, списъкът), както в Scaffold.
                Surface(Modifier.fillMaxSize().testTag("root"), color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(bottom = ArticleReading.END_PADDING)) {
                        Spacer(Modifier.height(24.dp))
                        Column(Modifier.padding(horizontal = 20.dp)) {
                            Text("СЪБИТИЕ · 25 ЮЛИ 2026", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.height(6.dp))
                            Text(title, style = MaterialTheme.typography.headlineLarge)
                            Spacer(Modifier.height(16.dp))
                            ContentBlocksView(blocks, onLink = {}, onImage = {}, skipImages = true, dropCap = true)
                        }
                    }
                    ArticleToolbar(visible = true, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)) {
                        IconButton(onClick = {}) { Text("Аа", fontSize = 17.sp) }
                        IconButton(onClick = {}) { Icon(Icons.Outlined.BookmarkBorder, null) }
                        IconButton(onClick = {}) { Icon(Icons.Outlined.Share, null) }
                        IconButton(onClick = {}) { Icon(Icons.AutoMirrored.Outlined.OpenInNew, null) }
                    }
                } }
            }
        }
    }

    private val bgTitle = "Групата за народни танци при читалището, ФФ „Врабево в ритми“ 2026"

    @Test fun articleLight() {
        compose.setContent { Article(dark = false, fontScale = 1f, bgTitle, bgBlocks, rememberScrollState()) }
        shot("w26-article-01-light")
    }

    @Test fun articleDark() {
        compose.setContent { Article(dark = true, fontScale = 1f, bgTitle, bgBlocks, rememberScrollState()) }
        shot("w26-article-02-dark")
    }

    @Test fun articleLargeFont() {
        compose.setContent { Article(dark = false, fontScale = 1.3f, bgTitle, bgBlocks, rememberScrollState()) }
        shot("w26-article-03-font13")
    }

    @Test fun articleLargestFont() {
        compose.setContent { Article(dark = false, fontScale = 2f, bgTitle, bgBlocks, rememberScrollState()) }
        shot("w26-article-04-font20")
    }

    @Test
    @Config(qualifiers = "en-w411dp-h891dp-xhdpi")
    fun articleEnglish() {
        compose.setContent { Article(dark = false, fontScale = 1f, "Folk dance group at the Vrabevo in Rhythms festival 2026", enBlocks, rememberScrollState()) }
        shot("w26-article-05-en")
    }

    /** Краят на статията: последният ред е над лентата (отстъпът е по-голям от нея). */
    @Test fun articleEndClearsTheToolbar() {
        // Начало „отвъд края“ — превъртането се спира на най-долното място.
        compose.setContent { Article(dark = false, fontScale = 1.3f, bgTitle, bgBlocks, rememberScrollState(Int.MAX_VALUE)) }
        shot("w26-article-06-end")
    }
}
