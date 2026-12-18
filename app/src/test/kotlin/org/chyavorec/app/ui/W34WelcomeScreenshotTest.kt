package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.screens.embroidery.CompletionKnot
import org.chyavorec.app.ui.screens.embroidery.EmbroideryEditor
import org.chyavorec.app.ui.screens.embroidery.EmbroideryScaffold
import org.chyavorec.app.ui.screens.membership.JoinContent
import org.chyavorec.app.ui.screens.membership.JoinFormState
import org.chyavorec.app.ui.screens.membership.JoinStatus
import org.chyavorec.app.ui.screens.onboarding.OnboardingLottieColors
import org.chyavorec.app.ui.screens.onboarding.OnboardingScene
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.domain.embroidery.EmbroideryTemplates
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Вълна 34 „welcome“: сцените на въведението (вратата на читалището, книгата от рафта, хорото),
 * ръкостискането, което става сърце от шевица („Стани член“ — попълнено и изпратено), и иглата,
 * която прави последния бод и връзва възел (довършената шевица). Ключовите кадри
 * (`w34-welcome-<име>-frames`) и местата (`w34-welcome-int-*`). Нищо не се изпраща: заявлението е
 * само състояние във формата, а „Изпрати“ брои натисканията (и не се натиска).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W34WelcomeScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private var sends = 0

    private val scenes = listOf(LottieSpec.ONBOARDING_DOOR, LottieSpec.ONBOARDING_BOOK, LottieSpec.ONBOARDING_HORO)

    @Before fun preload() {
        // Композициите в кеша — както при второ показване (иначе се четат в друга нишка).
        (scenes + LottieSpec.JOIN_HEART + LottieSpec.EMBROIDERY_KNOT + LottieSpec.ENVELOPE_SEAL)
            .forEach { checkNotNull(it.loadSync(app)) { "$it" } }
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private val onboardingBackground = Brush.verticalGradient(listOf(Brand.Ink, Brand.InkSoft, Brand.Burgundy))

    /** Кадрите на сцените: начало, среда и спокойният край — върху тъмния фон на въведението (не зависи от палитрата). */
    @Config(qualifiers = "bg-w700dp-h760dp-xhdpi")
    @Test fun onboardingKeyFrames() {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                Column(Modifier.fillMaxSize().background(onboardingBackground).padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (spec in scenes) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (p in listOf(0f, 0.25f, 0.45f, 0.7f, 1f)) {
                                val m = if (spec == LottieSpec.ONBOARDING_HORO) Modifier.size(128.dp, 77.dp) else Modifier.size(128.dp)
                                AppLottie(spec, m, colors = OnboardingLottieColors, stillProgress = p)
                            }
                        }
                    }
                }
            }
        }
        shot("w34-welcome-onboarding-frames")
    }

    private data class Look(val label: String, val mode: ThemeMode, val palette: ThemePalette)

    private val looks = listOf(
        Look("Яворец · светла", ThemeMode.LIGHT, ThemePalette.YAVORETS),
        Look("Яворец · тъмна", ThemeMode.DARK, ThemePalette.YAVORETS),
        Look("Шевица · светла", ThemeMode.LIGHT, ThemePalette.SHEVITSA),
        Look("Нощ · тъмна", ThemeMode.DARK, ThemePalette.NIGHT),
    )

    /** Сърцето и възелът — в четирите вида (палитра и тема). */
    @Config(qualifiers = "bg-w700dp-h620dp-xhdpi")
    @Test fun keyFrames() {
        var current by mutableStateOf(LottieSpec.JOIN_HEART)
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
                            for (p in listOf(0.15f, 0.35f, 0.55f, 0.75f, 1f)) AppLottie(spec, Modifier.padding(4.dp).size(104.dp), stillProgress = p)
                        }
                    }
                }
            }
        }
        for (spec in listOf(LottieSpec.JOIN_HEART, LottieSpec.EMBROIDERY_KNOT)) {
            current = spec
            shot("w34-welcome-${spec.name.lowercase()}-frames")
        }
    }

    /** Трите сцени в покой, с размерите от въведението. */
    @Test fun onboardingScenesAtRest() {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.DARK) {
                Column(
                    Modifier.fillMaxSize().background(onboardingBackground).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    OnboardingScene(LottieSpec.ONBOARDING_DOOR, current = false, Modifier.size(200.dp), stillProgress = 1f)
                    OnboardingScene(LottieSpec.ONBOARDING_BOOK, current = false, Modifier.size(136.dp), stillProgress = 1f)
                    OnboardingScene(LottieSpec.ONBOARDING_HORO, current = false, Modifier.size(180.dp, 108.dp), stillProgress = 1f)
                }
            }
        }
        shot("w34-welcome-int-onboarding-scenes")
    }

    private fun capture(tag: String): Bitmap = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()

    private fun differs(a: Bitmap, b: Bitmap): Boolean {
        var diff = 0
        for (y in 0 until a.height step 2) for (x in 0 until a.width step 2) if (a.getPixel(x, y) != b.getPixel(x, y)) diff++
        return diff > 40
    }

    /**
     * Страницата, която не е текуща, чака на първия кадър (затворената врата); щом стане текуща —
     * изиграва се веднъж и остава на последния; след връщане — пак последният (не започва отново).
     */
    @Test fun sceneWaitsForItsPageThenRests() {
        compose.mainClock.autoAdvance = false
        var current by mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                ChitalishteTheme(mode = ThemeMode.DARK) {
                    Column(Modifier.background(Brand.Ink)) {
                        OnboardingScene(LottieSpec.ONBOARDING_DOOR, current, Modifier.size(160.dp).testTag("scene"))
                        OnboardingScene(LottieSpec.ONBOARDING_DOOR, false, Modifier.size(160.dp).testTag("first"), stillProgress = 0f)
                        OnboardingScene(LottieSpec.ONBOARDING_DOOR, false, Modifier.size(160.dp).testTag("last"), stillProgress = 1f)
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        assertFalse(differs(capture("scene"), capture("first")), "не текуща → затворената врата")
        current = true
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        assertTrue(differs(capture("scene"), capture("first")), "тръгва, щом страницата стане текуща")
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        assertFalse(differs(capture("scene"), capture("last")), "свършва в отворената врата")
        current = false
        compose.mainClock.advanceTimeBy(500)
        current = true
        compose.mainClock.advanceTimeBy(300)
        compose.waitForIdle()
        assertFalse(differs(capture("scene"), capture("last")), "при връщане — не започва отново")
    }

    /** Намалено движение: направо последният кадър (и на страница, която още не е текуща). */
    @Test fun reducedMotionShowsTheFinalScene() {
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) {
                ChitalishteTheme(mode = ThemeMode.DARK) {
                    Column(Modifier.background(Brand.Ink)) {
                        OnboardingScene(LottieSpec.ONBOARDING_BOOK, current = false, Modifier.size(160.dp).testTag("scene"))
                        OnboardingScene(LottieSpec.ONBOARDING_BOOK, false, Modifier.size(160.dp).testTag("last"), stillProgress = 1f)
                    }
                }
            }
        }
        compose.waitForIdle()
        assertFalse(differs(capture("scene"), capture("last")))
    }

    private var mode by mutableStateOf(ThemeMode.LIGHT)
    private var palette by mutableStateOf(ThemePalette.YAVORETS)
    private var reduced by mutableStateOf(false)
    private var body by mutableStateOf<(@Composable () -> Unit)?>(null)
    private var shown = false

    private fun screen(mode: ThemeMode = ThemeMode.LIGHT, palette: ThemePalette = ThemePalette.YAVORETS, reduced: Boolean = false, content: @Composable () -> Unit) {
        this.mode = mode
        this.palette = palette
        this.reduced = reduced
        body = content
        if (shown) return
        shown = true
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides this.reduced) {
                ChitalishteTheme(mode = this.mode, style = ThemeStyle(this.palette)) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { body?.invoke() }
                }
            }
        }
    }

    private fun filled(agree: Boolean = true) = JoinFormState().apply {
        name = "Мария Петрова Иванова"
        place = "с. Яворец"
        phone = "0888 123 456"
        email = "maria@example.com"
        this.agree = agree
    }

    @Composable
    private fun Join(state: JoinFormState) = JoinContent(
        state, onBack = {}, onSend = { sends++ }, onOpenPrivacy = {}, onOpenContacts = {}, onEmail = {}, onOpenSite = {},
    )

    /** Попълнено и вярно — над бутона сърцето и „остава само да натиснеш…“; непълно — нищо. Нищо не се изпраща. */
    @Config(qualifiers = "bg-w411dp-h2200dp-xhdpi")
    @Test fun joinReadyHeart() {
        screen(reduced = true) { Join(filled(agree = false)) }
        compose.onNodeWithText("Всичко е попълнено", substring = true).assertDoesNotExist()
        screen(reduced = true) { Join(filled()) }
        compose.onNodeWithText("Всичко е попълнено", substring = true).assertExists()
        shot("w34-welcome-int-join-ready-light")
        screen(ThemeMode.DARK, reduced = true) { Join(filled()) }
        shot("w34-welcome-int-join-ready-dark")
        screen(ThemeMode.DARK, ThemePalette.NIGHT, reduced = true) { Join(filled()) }
        shot("w34-welcome-int-join-ready-night")
        assertEquals(0, sends, "тестът не изпраща нищо")
    }

    /** Сърцето се появява в мига, в който формата стане вярна (отметката за съгласие), и се изиграва. */
    @Config(qualifiers = "bg-w411dp-h2200dp-xhdpi")
    @Test fun joinHeartPlaysWhenTheFormBecomesValid() {
        val state = filled(agree = false)
        compose.mainClock.autoAdvance = false
        screen { Join(state) }
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText("Всичко е попълнено", substring = true).assertDoesNotExist()
        state.agree = true
        compose.mainClock.advanceTimeBy(700)
        compose.waitForIdle()
        compose.onNodeWithText("Всичко е попълнено", substring = true).assertExists()
        shot("w34-welcome-int-join-ready-mid")
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        shot("w34-welcome-int-join-ready-end")
        assertEquals(0, sends, "тестът не изпраща нищо")
    }

    private fun sent() = JoinFormState().apply { status = JoinStatus.Sent("Мария", "maria@example.com") }

    /** Изпратено: пликът отлита, после на мястото му — сърцето от шевица. */
    @Test fun joinSentEnvelopeThenHeart() {
        compose.mainClock.autoAdvance = false
        screen { Join(sent()) }
        compose.onNodeWithText("Заявлението е изпратено").assertExists()
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        shot("w34-welcome-int-join-sent-envelope")
        compose.mainClock.advanceTimeBy(1_400)
        compose.waitForIdle()
        shot("w34-welcome-int-join-sent-heart-mid")
        compose.mainClock.advanceTimeBy(2_500)
        compose.waitForIdle()
        shot("w34-welcome-int-join-sent-heart-light")
        assertEquals(0, sends)
    }

    @Test fun joinSentReducedMotion() {
        screen(ThemeMode.DARK, ThemePalette.NIGHT, reduced = true) { Join(sent()) }
        compose.onNodeWithText("Заявлението е изпратено").assertExists()
        shot("w34-welcome-int-join-sent-heart-night-reduced")
        screen(ThemeMode.DARK, reduced = true) { Join(sent()) }
        shot("w34-welcome-int-join-sent-heart-dark-reduced")
        assertEquals(0, sends)
    }

    private fun tree() = EmbroideryEditor().apply { load(EmbroideryTemplates.treeOfLife()) }

    /** „Запази“ успя → иглата прави последния бод в ъгъла на платното, после значката изчезва. */
    @Test fun embroideryCompletionKnot() {
        compose.mainClock.autoAdvance = false
        var completed by mutableIntStateOf(0)
        val editor = tree()
        screen {
            EmbroideryScaffold(editor, remember { SnackbarHostState() }, onBack = {}, onSave = {}, onOpenMine = {}, onShare = {}, completed = completed)
        }
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        completed = 1
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        shot("w34-welcome-int-embroidery-knot-mid")
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        shot("w34-welcome-int-embroidery-knot-end")
        // След задържането значката си отива — платното е свободно.
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        shot("w34-welcome-int-embroidery-knot-gone")
    }

    @Test fun embroideryKnotLooks() {
        for ((m, p) in listOf(ThemeMode.LIGHT to ThemePalette.YAVORETS, ThemeMode.DARK to ThemePalette.YAVORETS, ThemeMode.DARK to ThemePalette.NIGHT)) {
            screen(m, p) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    for (f in listOf(0.3f, 0.6f, 1f)) CompletionKnot(1, Modifier.size(120.dp), stillProgress = f)
                }
            }
            shot("w34-welcome-int-embroidery-knot-${m.name.lowercase()}-${p.name.lowercase()}")
        }
    }
}
