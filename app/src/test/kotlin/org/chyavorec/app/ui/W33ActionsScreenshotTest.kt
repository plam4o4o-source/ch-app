package org.chyavorec.app.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.components.AnimatedSnackbar
import org.chyavorec.app.ui.components.AnimatedSnackbarVisuals
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.ScanFrameAnimation
import org.chyavorec.app.ui.components.ScanFrameState
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.components.successLottieColors
import org.chyavorec.app.ui.screens.donate.DonateFormState
import org.chyavorec.app.ui.screens.donate.DonateMemoryContent
import org.chyavorec.app.ui.screens.donate.DonatePhoto
import org.chyavorec.app.ui.screens.gallery.GallerySkeleton
import org.chyavorec.app.ui.screens.membership.JoinContent
import org.chyavorec.app.ui.screens.membership.JoinFormState
import org.chyavorec.app.ui.screens.membership.JoinStatus
import org.chyavorec.app.ui.screens.scan.HitSheet
import org.chyavorec.app.ui.screens.scan.ScanCatalogStatus
import org.chyavorec.app.ui.screens.scan.ScanIntro
import org.chyavorec.app.ui.screens.scan.ScanResult
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.ScanTarget
import org.chyavorec.domain.model.CatalogBook
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Вълна 33 „actions“: книгата, която застава на рафта (снекбарът за „Искам да прочета“), лъчът и
 * „щракването“ на рамката в скенера, пликът, който се запечатва и отлита (изпратеното заявление и
 * „Дари спомен“), и старата снимка, която се проявява (галерията, докато се зарежда, и уводът на
 * „Дари спомен“). Ключовите кадри (`w33-actions-<име>-frames`: начало, среда, край в „Яворец“
 * светла и тъмна, „Шевица“ светла и „Нощ“) и местата (`w33-actions-int-*`). Нищо не се изпраща:
 * заявлението и писмото са само състояние във формата, а „Изпрати“ е празна функция.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W33ActionsScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun preload() {
        // Композициите в кеша — както при второ показване (иначе се четат в друга нишка).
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
        Look("Шевица · светла", ThemeMode.LIGHT, ThemePalette.SHEVITSA),
        Look("Нощ · тъмна", ThemeMode.DARK, ThemePalette.NIGHT),
    )

    private val specs = listOf(LottieSpec.BOOK_SHELF, LottieSpec.BARCODE_SWEEP, LottieSpec.BARCODE_SUCCESS, LottieSpec.ENVELOPE_SEAL, LottieSpec.PHOTO_DEVELOP)

    /** Началото, средата и спокойният край. */
    private val frames = listOf(0.2f, 0.5f, 1f)

    @Config(qualifiers = "bg-w600dp-h560dp-xhdpi")
    @Test fun keyFrames() {
        var current by mutableStateOf(specs.first())
        compose.setContent {
            val spec = current
            Column {
                for (look in looks) {
                    ChitalishteTheme(mode = look.mode, style = ThemeStyle(look.palette)) {
                        Row(
                            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                look.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.width(96.dp),
                            )
                            for (p in frames) {
                                val m = Modifier.padding(4.dp).size(156.dp, 117.dp)
                                // Успехът на скенера — в зеленото на темата (както в приложението).
                                if (spec == LottieSpec.BARCODE_SUCCESS) AppLottie(spec, m, colors = successLottieColors(), stillProgress = p)
                                else AppLottie(spec, m, stillProgress = p)
                            }
                        }
                    }
                }
            }
        }
        for (spec in specs) {
            current = spec
            shot("w33-actions-${spec.name.lowercase()}-frames")
        }
    }

    private var mode by mutableStateOf(ThemeMode.LIGHT)
    private var fontScale by mutableFloatStateOf(1f)
    private var palette by mutableStateOf(ThemePalette.YAVORETS)
    private var body by mutableStateOf<(@Composable () -> Unit)?>(null)
    private var shown = false

    /** Екранът в темата [mode]/[palette] (setContent — само първия път, после се сменя съдържанието). */
    private fun screen(mode: ThemeMode = ThemeMode.LIGHT, palette: ThemePalette = ThemePalette.YAVORETS, fontScale: Float = 1f, content: @Composable () -> Unit) {
        this.mode = mode
        this.fontScale = fontScale
        this.palette = palette
        body = content
        if (shown) return
        shown = true
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, this.fontScale), LocalReducedMotion provides false) {
                ChitalishteTheme(mode = this.mode, style = ThemeStyle(this.palette)) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        Box(contentAlignment = Alignment.Center) { body?.invoke() }
                    }
                }
            }
        }
    }

    @Composable
    private fun ShelfSnackbars() {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (p in listOf(0.25f, 0.45f, 0.6f, 1f)) {
                AnimatedSnackbar(AnimatedSnackbarVisuals("Добавена в „Искам да прочета“", LottieSpec.BOOK_SHELF), {}, p)
            }
        }
    }

    @Test fun bookShelfSnackbar() {
        screen { ShelfSnackbars() }
        shot("w33-actions-int-shelf-snackbar-light")
        screen(ThemeMode.DARK) { ShelfSnackbars() }
        shot("w33-actions-int-shelf-snackbar-dark")
        screen(ThemeMode.DARK, ThemePalette.NIGHT) { ShelfSnackbars() }
        shot("w33-actions-int-shelf-snackbar-night")
    }

    @Composable
    private fun Intro(opening: Boolean = false, found: Boolean = false) = ScanIntro(
        unavailable = false, opening = opening, found = found, catalogStatus = ScanCatalogStatus.READY, waiting = null,
        onScan = {}, onManual = {}, onRetryCatalog = {},
    )

    /** Рамката на скенера във всичките ѝ състояния — по един кадър (лъчът в средата). */
    @Composable
    private fun Frames() {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (p in listOf(0.2f, 0.5f, 0.8f)) ScanFrameAnimation(ScanFrameState.WAITING, Modifier.size(112.dp, 84.dp), stillProgress = p)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (p in listOf(0.15f, 0.4f, 1f)) ScanFrameAnimation(ScanFrameState.SUCCESS, Modifier.size(112.dp, 84.dp), stillProgress = p)
            }
        }
    }

    @Test fun scanner() {
        screen { Intro(opening = true) }
        compose.onNodeWithText("Сканирай баркод", substring = true).assertExists()
        shot("w33-actions-int-scan-waiting-light")
        screen { Intro(found = true) }
        shot("w33-actions-int-scan-found-light")
        screen(ThemeMode.DARK, ThemePalette.NIGHT) { Intro(found = true) }
        shot("w33-actions-int-scan-found-night")
        screen { Frames() }
        shot("w33-actions-int-scan-frames-light")
        screen(ThemeMode.DARK) { Frames() }
        shot("w33-actions-int-scan-frames-dark")
        screen(ThemeMode.DARK, ThemePalette.NIGHT) { Frames() }
        shot("w33-actions-int-scan-frames-night")
    }

    private val hit = CatalogBook(inv = 399666, author = "Елин Пелин", title = "Под манастирската лоза", publisher = "Захарий Стоянов", year = "2019", available = true)
        .let { ScanResult.Hit(it, listOf(it), ScanTarget.Isbn("9789540912345")) }

    @Test fun scanHitSheet() {
        screen { HitSheet(hit, onOpen = {}, onClose = {}) }
        compose.onNodeWithText("Под манастирската лоза").assertExists()
        shot("w33-actions-int-scan-hit-light")
        screen(ThemeMode.DARK, ThemePalette.NIGHT) { HitSheet(hit, onOpen = {}, onClose = {}) }
        shot("w33-actions-int-scan-hit-night")
    }

    private var sends = 0

    /** Изпратеното заявление — само състояние във формата; „Изпрати“ не прави нищо (и не се натиска). */
    private fun join(mode: ThemeMode, palette: ThemePalette = ThemePalette.YAVORETS) = screen(mode, palette) {
        JoinContent(
            JoinFormState().apply { status = JoinStatus.Sent("Мария", "maria@example.com") },
            onBack = {}, onSend = { sends++ }, onOpenPrivacy = {}, onOpenContacts = {}, onEmail = {}, onOpenSite = {},
        )
    }

    @Test fun joinSentEnvelope() {
        join(ThemeMode.LIGHT)
        compose.onNodeWithText("Заявлението е изпратено").assertExists()
        shot("w33-actions-int-join-sent-light")
        join(ThemeMode.DARK, ThemePalette.NIGHT)
        shot("w33-actions-int-join-sent-night")
        assertEquals(0, sends)
    }

    @Test fun joinSentEnvelopeMidway() {
        compose.mainClock.autoAdvance = false
        join(ThemeMode.LIGHT)
        // Кадър по кадър (с празен ход между тях): ~0,6 s — капакът е затворен и печатът пада.
        repeat(40) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        shot("w33-actions-int-join-sent-light-mid")
        // ~1,1 s — пликът отлита.
        repeat(30) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        shot("w33-actions-int-join-sent-light-flight")
        assertEquals(0, sends)
    }

    /** „Стара снимка“: сепия с тъмен кръг (лице) — различна за всяка. */
    private fun oldPhoto(seed: Int): DonatePhoto {
        val bmp = Bitmap.createBitmap(240, 180, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(android.graphics.Color.rgb(214 - seed * 8, 190 - seed * 6, 150 - seed * 5))
        c.drawCircle(70f + seed * 30f, 80f, 40f, Paint().apply { color = android.graphics.Color.rgb(80, 60, 40) })
        return DonatePhoto(File("spomen-$seed.jpg"), bmp.asImageBitmap())
    }

    private fun handedOff() = DonateFormState().apply {
        repeat(3) { photos += oldPhoto(it) }
        who = "Баба Мара и дядо Иван на сбора"
        time = "около 1960 г."
        consent = true
        handedOff = true
    }

    /** „Дари спомен“ след „Изпрати“ — писмото е подадено на (въображаемото) приложение за имейл. */
    private fun donate(state: DonateFormState, mode: ThemeMode, palette: ThemePalette = ThemePalette.YAVORETS) = screen(mode, palette) {
        DonateMemoryContent(state, onBack = {}, onPick = {}, onRemove = {}, onSend = { sends++ })
    }

    @Config(qualifiers = "bg-w411dp-h1500dp-xhdpi")
    @Test fun donateHandedOff() {
        donate(DonateFormState().apply { photos += oldPhoto(0); consent = true }, ThemeMode.LIGHT)
        // Преди „Изпрати“ — без плика и благодарността.
        assertTrue(compose.onAllNodes(hasText("Писмото е готово")).fetchSemanticsNodes().isEmpty())
        shot("w33-actions-int-donate-intro-light")
        donate(handedOff(), ThemeMode.LIGHT)
        compose.onNodeWithText("Писмото е готово").assertExists()
        compose.onNode(hasText("Изпрати") and hasClickAction()).assertExists()
        shot("w33-actions-int-donate-handed-light")
        donate(handedOff(), ThemeMode.DARK)
        shot("w33-actions-int-donate-handed-dark")
        donate(handedOff(), ThemeMode.DARK, ThemePalette.NIGHT)
        shot("w33-actions-int-donate-handed-night")
        assertEquals(0, sends, "тестът не изпраща нищо")
    }

    @Composable
    private fun Skeletons() {
        Row(Modifier.fillMaxSize()) {
            for (p in listOf(0.3f, 0.6f, 1f)) GallerySkeleton(Modifier.weight(1f), stillProgress = p)
        }
    }

    @Test fun gallerySkeleton() {
        screen { GallerySkeleton() }
        compose.onNode(androidx.compose.ui.test.hasContentDescription("Зареждане", substring = true)).assertExists()
        shot("w33-actions-int-gallery-loading-light")
        screen(ThemeMode.DARK, ThemePalette.NIGHT) { GallerySkeleton() }
        shot("w33-actions-int-gallery-loading-night")
        screen { Skeletons() }
        shot("w33-actions-int-gallery-develop-light")
        screen(ThemeMode.DARK) { Skeletons() }
        shot("w33-actions-int-gallery-develop-dark")
        screen(ThemeMode.DARK, ThemePalette.NIGHT) { Skeletons() }
        shot("w33-actions-int-gallery-develop-night")
    }
}
