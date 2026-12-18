package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.AnimatedSnackbar
import org.chyavorec.app.ui.components.AnimatedSnackbarVisuals
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.BookwormSectionHeader
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.SectionHeader
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.screens.catalog.HeldNotice
import org.chyavorec.app.ui.screens.catalog.SurpriseMotion
import org.chyavorec.app.ui.screens.catalog.SurpriseOverlay
import org.chyavorec.app.ui.screens.catalog.SurpriseUi
import org.chyavorec.app.ui.screens.home.BookRow
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.domain.model.CatalogBook
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.test.assertEquals

/**
 * Вълна 34 „books“: червейчето книгояд (BOOKWORM), заявената книга (HOLD_PLACED) и удълженият
 * срок (RENEW_CLOCK) — ключовите кадри във „Яворец“ светла и тъмна, „Шевица“ светла и „Нощ“
 * тъмна (`w34-books-<име>-frames`), и местата им (`w34-books-int-*`): средата и краят. Всичко е с
 * демонстрационни данни — нищо не заявява и не удължава. За визуален преглед (клонът
 * „screenshots“) — не сравнява пиксели; проверява само, че червейчето не прави заглавката по-висока.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W34BooksScreenshotTest {
    // С активност: „Изненадай ме“ слуша жеста „назад“.
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private val mine = listOf(LottieSpec.BOOKWORM, LottieSpec.HOLD_PLACED, LottieSpec.RENEW_CLOCK)

    @Before fun preload() {
        // Композициите в кеша — както при второ показване (иначе се четат в друга нишка).
        mine.forEach { checkNotNull(it.loadSync(compose.activity)) { "$it" } }
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** [n] кадъра по виртуалния часовник, с празен ход между тях (за да тръгне анимацията). */
    private fun frames(n: Int) = repeat(n) {
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
    }

    private data class Look(val label: String, val slug: String, val mode: ThemeMode, val palette: ThemePalette)

    private val looks = listOf(
        Look("Яворец · светла", "light", ThemeMode.LIGHT, ThemePalette.YAVORETS),
        Look("Яворец · тъмна", "dark", ThemeMode.DARK, ThemePalette.YAVORETS),
        Look("Шевица · светла", "shevitsa", ThemeMode.LIGHT, ThemePalette.SHEVITSA),
        Look("Нощ · тъмна", "night", ThemeMode.DARK, ThemePalette.NIGHT),
    )

    /** Началото, средата и спокойният край. */
    private val keyFrames = listOf(0.2f, 0.5f, 1f)

    @Config(qualifiers = "bg-w600dp-h560dp-xhdpi")
    @Test fun keyFrames() {
        var current by mutableStateOf(mine.first())
        compose.setContent {
            val spec = current
            Column {
                for (look in looks) {
                    ChitalishteTheme(mode = look.mode, style = ThemeStyle(look.palette)) {
                        Row(
                            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(look.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.width(96.dp))
                            for (p in keyFrames) AppLottie(spec, Modifier.padding(4.dp).size(156.dp, 117.dp), stillProgress = p)
                        }
                    }
                }
            }
        }
        for (spec in mine) {
            current = spec
            shot("w34-books-${spec.name.lowercase()}-frames")
        }
    }

    private var look by mutableStateOf(looks.first())

    /** [content] във вида [look]; всяка смяна на вида — нова композиция (анимациите тръгват отначало). */
    private fun show(content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val l = look
            key(l) {
                CompositionLocalProvider(LocalReducedMotion provides false) {
                    ChitalishteTheme(mode = l.mode, style = ThemeStyle(l.palette)) {
                        // Surface — с цвета на текста на темата (заглавките без свой цвят, напр. в „Нощ“).
                        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { Box { content() } }
                    }
                }
            }
        }
    }

    /** За всеки от [these] видове: снимка в средата на анимацията ([midFrames]) и в покой. */
    private fun midAndEnd(name: String, midFrames: Int, these: List<Look> = looks.filter { it.slug != "shevitsa" }) {
        for (l in these) {
            look = l
            frames(midFrames)
            shot("w34-books-int-$name-${l.slug}-mid")
            frames(140)
            shot("w34-books-int-$name-${l.slug}-end")
        }
    }

    private val books = listOf(
        CatalogBook(1, "Вазов, Иван", "Под игото", available = true),
        CatalogBook(2, "Талев, Димитър", "Железният светилник", available = true),
        CatalogBook(3, "Димов, Димитър", "Тютюн", available = true),
        CatalogBook(4, "Елин Пелин", "Гераците", available = true),
    )

    /** „Начало“: „За теб“ и витрината „Книга на седмицата“ — червейчето вдясно от заглавието, редът корици под него. */
    @Test fun bookwormNextToRecommendations() {
        show {
            Column(Modifier.padding(vertical = 8.dp)) {
                BookwormSectionHeader("За теб", Modifier.padding(top = 24.dp, bottom = 8.dp), label = "По твоето четене")
                BookRow(books) {}
                BookwormSectionHeader("Книга на седмицата", Modifier.padding(top = 24.dp, bottom = 8.dp), label = "Витрина")
                BookRow(books.take(1)) {}
            }
        }
        // След първия кадър + 0,3 s червейчето се появява; средата — когато се оглежда.
        midAndEnd("bookworm", midFrames = 64, these = looks)
    }

    /** Червейчето е над реда — заглавката е висока колкото обикновената (съдържанието не слиза надолу). */
    @Test fun bookwormDoesNotPushContentDown() {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                Column {
                    SectionHeader("За теб", Modifier.testTag("plain").padding(top = 24.dp, bottom = 8.dp), label = "По твоето четене")
                    BookwormSectionHeader("За теб", Modifier.testTag("worm").padding(top = 24.dp, bottom = 8.dp), label = "По твоето четене", stillProgress = 1f)
                }
            }
        }
        val plain = compose.onNodeWithTag("plain").getBoundsInRoot()
        val worm = compose.onNodeWithTag("worm").getBoundsInRoot()
        assertEquals(plain.bottom - plain.top, worm.bottom - worm.top)
    }

    /** „Изненадай ме“ (каталогът): червейчето наднича вляво от „Предложение“ — сцената е винаги тъмна. */
    @Test fun bookwormInSurprise() {
        val pick = CatalogBook(7, "Иван Вазов", "Под игото", available = true, year = "1894")
        show {
            SurpriseOverlay(SurpriseUi(open = true, round = 1, pick = pick, revealed = true), SurpriseMotion.STILL, onOpen = {}, onAgain = {}, onClose = {})
        }
        midAndEnd("surprise", midFrames = 64, these = looks.take(1))
    }

    /** Книгата току-що е заявена: „Заявена“ с лентичката, която пада и се завързва, и снекбарът. */
    @Test fun holdPlaced() {
        show {
            Column(Modifier.padding(vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                HeldNotice("18.12.2026", Modifier.fillMaxWidth().padding(horizontal = 20.dp), play = true)
                Box(Modifier.padding(horizontal = 12.dp)) {
                    AnimatedSnackbar(AnimatedSnackbarVisuals("Заявката е изпратена. Библиотеката ще отдели книгата за теб.", LottieSpec.HOLD_PLACED), {})
                }
            }
        }
        midAndEnd("hold", midFrames = 32)
    }

    /** Удължаването: снекбарът с часовника и календара (новата дата е в текста), три кадъра един под друг. */
    @Test fun renewSnackbar() {
        show {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                for (p in keyFrames) AnimatedSnackbar(AnimatedSnackbarVisuals("Удължено до 15.01.2027.", LottieSpec.RENEW_CLOCK), {}, stillProgress = p)
                AnimatedSnackbar(AnimatedSnackbarVisuals("Удължено до 15.01.2027.", LottieSpec.RENEW_CLOCK), {})
            }
        }
        midAndEnd("renew", midFrames = 40)
    }
}
