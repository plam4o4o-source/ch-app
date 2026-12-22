package org.chyavorec.app.ui.components

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.LottieDrawable
import com.airbnb.lottie.model.KeyPath
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.app.ui.theme.paletteAccent
import org.json.JSONObject
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Lottie анимациите (res/raw/lottie_*.json) и [AppLottie]: всеки файл се чете от
 * LottieCompositionFactory, кратък е и без цикъл, слоевете му са цветовите роли; компонентът
 * при намалено движение показва само кадъра в покой, при непрочетен файл — резервната рисунка,
 * оцветява ролите с цветовете на темата и не върви на пауза.
 * (Че JSON-ите съвпадат с генератора, проверява CI: tools/lottie/generate_lottie.py --check.)
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class LottieTest {
    @get:Rule val compose = createComposeRule()
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Before fun preload() {
        // Като второто показване в приложението: композицията е в кеша (иначе се чете в друга нишка).
        LottieSpec.entries.forEach { assertNotNull(it.loadSync(context), "$it не се чете") }
    }

    private fun json(spec: LottieSpec): JSONObject =
        JSONObject(context.resources.openRawResource(spec.res).use { it.readBytes().toString(Charsets.UTF_8) })

    @Test fun everyAnimationParsesAndIsShortSmallAndFinite() {
        for (spec in LottieSpec.entries) {
            val result = LottieCompositionFactory.fromRawResSync(context, spec.res, null)
            val composition = assertNotNull(result.value, "$spec: ${result.exception}")
            assertTrue(composition.duration in 600f..1500f, "$spec: ${composition.duration} ms")
            assertTrue(composition.frameRate in 30f..60f, "$spec: ${composition.frameRate} fps")
            val bytes = context.resources.openRawResource(spec.res).use { it.readBytes().size }
            assertTrue(bytes < 15 * 1024, "$spec: $bytes B")
            // Без картинки и шрифтове — само векторни форми.
            assertEquals(0, json(spec).getJSONArray("assets").length(), "$spec: assets")
        }
    }

    @Test fun layersAreColourRolesAndEveryRoleResolves() {
        for (spec in LottieSpec.entries) {
            val layers = json(spec).getJSONArray("layers")
            val names = (0 until layers.length()).map { layers.getJSONObject(it).getString("nm") }.toSet()
            assertTrue((names - LottieRoles.ALL.toSet() - LottieRoles.FESTIVE.toSet() - "rig").isEmpty(), "$spec: непознати слоеве $names")
            assertTrue(LottieRoles.ACCENT in names, "$spec: без златото")
            val drawable = LottieDrawable().apply { setComposition(LottieCompositionFactory.fromRawResSync(context, spec.res, null).value) }
            for (role in names - "rig") {
                assertTrue(drawable.resolveKeyPath(KeyPath(role, "**")).isNotEmpty(), "$spec: $role не се оцветява")
            }
        }
    }

    @Test fun inkIsTheThreadThatDiffersFromTheAccent() {
        // „Яворец“: златото е основният цвят → конецът е бордото (вторичният).
        assertEquals(Brand.Burgundy, inkFor(Brand.GoldText, Brand.GoldText, Brand.Burgundy))
        // „Левски“: вторичният е сребърният акцент → конецът е зеленото (основният).
        val green = Color(0xFF1E5B3A)
        assertEquals(green, inkFor(Color(0xFF56616B), green, Color(0xFF56616B)))
    }

    @Test fun themeColoursFollowThePaletteAndMode() {
        val seen = mutableMapOf<String, LottieColors>()
        val cases = listOf(
            Triple("yavorets-light", ThemeMode.LIGHT, ThemePalette.YAVORETS),
            Triple("yavorets-dark", ThemeMode.DARK, ThemePalette.YAVORETS),
            Triple("levski-light", ThemeMode.LIGHT, ThemePalette.LEVSKI),
            Triple("shevitsa-dark", ThemeMode.DARK, ThemePalette.SHEVITSA),
        )
        compose.setContent {
            Row {
                for ((name, mode, palette) in cases) {
                    ChitalishteTheme(mode = mode, style = ThemeStyle(palette)) {
                        val colors = LottieColors.theme()
                        assertEquals(LocalExtendedColors.current.gold, colors.accent)
                        SideEffect { seen[name] = colors }
                    }
                }
            }
        }
        compose.waitForIdle()
        assertEquals(paletteAccent(ThemePalette.YAVORETS, dark = false), seen.getValue("yavorets-light").accent)
        assertEquals(Brand.Burgundy, seen.getValue("yavorets-light").ink)
        assertNotEquals(seen.getValue("yavorets-light"), seen.getValue("yavorets-dark"))
        for ((name, c) in seen) assertNotEquals(c.accent, c.ink, "$name: двата конеца се сливат")
        assertEquals(paletteAccent(ThemePalette.LEVSKI, dark = false), seen.getValue("levski-light").accent)
    }

    private fun capture(tag: String): Bitmap = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()

    /** Чака (истинско време) рисунката в [tag] да се появи върху белия фон. */
    private fun awaitDrawn(tag: String) {
        repeat(250) {
            val bmp = capture(tag)
            for (x in 0 until bmp.width) for (y in 0 until bmp.height) {
                if (bmp.getPixel(x, y) != android.graphics.Color.WHITE) return
            }
            Thread.sleep(20)
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        throw AssertionError("рисунката „$tag“ не се появи")
    }

    /**
     * Дали двете снимки са един и същ кадър: под 1 % от пикселите се различават видимо (> 48 в
     * някой канал — ръбовете може да се изгладят малко различно). Описанието на разликата е в лога.
     */
    private fun same(a: Bitmap, b: Bitmap, name: String): Boolean {
        if (a.width != b.width || a.height != b.height) return false
        var differ = 0
        var maxDiff = 0
        for (x in 0 until a.width) for (y in 0 until a.height) {
            val p = a.getPixel(x, y)
            val q = b.getPixel(x, y)
            val d = maxOf(
                abs(android.graphics.Color.red(p) - android.graphics.Color.red(q)),
                abs(android.graphics.Color.green(p) - android.graphics.Color.green(q)),
                abs(android.graphics.Color.blue(p) - android.graphics.Color.blue(q)),
            )
            maxDiff = maxOf(maxDiff, d)
            if (d > 48) differ++
        }
        val fraction = differ.toFloat() / (a.width * a.height)
        println("LottieTest $name: ${a.width}x${a.height}, видимо различни $differ px (${"%.2f".format(fraction * 100)} %), най-голяма разлика $maxDiff")
        return fraction < 0.01f
    }

    @Test fun reducedMotionShowsTheRestFrameAndNeverPlays() {
        var completed = 0
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    Row {
                        Box(Modifier.testTag("live").background(Color.White)) {
                            AppLottie(LottieSpec.SUCCESS_CHECK, Modifier.size(96.dp), onComplete = { completed++ })
                        }
                        Box(Modifier.testTag("rest").background(Color.White)) {
                            AppLottie(LottieSpec.SUCCESS_CHECK, Modifier.size(96.dp), stillProgress = 1f)
                        }
                    }
                }
            }
        }
        repeat(4) {
            compose.mainClock.advanceTimeBy(200)
            assertTrue(same(capture("live"), capture("rest"), "reduced-$it"), "кадър ${it + 1}: не е кадърът в покой")
        }
        assertEquals(1, completed, "onComplete — веднага, анимацията няма да тръгне")
    }

    @Test fun playsOnceThenRestsAndPausedStaysPut() {
        var completed = 0
        var paused by mutableStateOf(true)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    Row {
                        Box(Modifier.testTag("live").background(Color.White)) {
                            AppLottie(LottieSpec.CALENDAR_EVENT, Modifier.size(96.dp), paused = paused, onComplete = { completed++ })
                        }
                        Box(Modifier.testTag("rest").background(Color.White)) {
                            AppLottie(LottieSpec.CALENDAR_EVENT, Modifier.size(96.dp), stillProgress = 1f)
                        }
                    }
                }
            }
        }
        // Рисунката се чете извън часовника на теста — преди да е готова, двете места са празни и еднакви.
        awaitDrawn("rest")
        repeat(10) {
            Thread.sleep(20)
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        compose.mainClock.advanceTimeBy(2_000)
        assertEquals(0, completed, "на пауза не върви")
        val atPause = capture("live")
        assertTrue(!same(atPause, capture("rest"), "paused"), "на пауза не бива да е стигнала края")
        paused = false
        // Кадър по кадър (с празен ход между тях), за да тръгне ефектът със старта още в първия кадър.
        repeat(36) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        val middle = capture("live")
        assertTrue(!same(middle, atPause, "moved"), "след паузата анимацията тръгва")
        assertTrue(!same(middle, capture("rest"), "middle"), "по средата — не е кадърът в покой")
        compose.mainClock.advanceTimeBy(1_500)
        assertEquals(1, completed)
        assertTrue(same(capture("live"), capture("rest"), "end"), "след края — кадърът в покой")
        compose.mainClock.advanceTimeBy(2_000)
        assertEquals(1, completed, "веднъж — без цикъл")
    }

    /** Кадър по кадър (с празен ход между тях) — [ms] милисекунди. */
    private fun frames(ms: Long) {
        repeat((ms / 16).toInt()) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
    }

    /**
     * Превъртащ се изглед 300 dp: анимацията (100 dp) е наполовина под долния ръб — не тръгва;
     * превъртяна изцяло в изгледа — изиграва се веднъж. (Хорото в „За читалището“ свършваше,
     * докато е наполовина под ръба.)
     */
    @Test fun startsOnlyWhenMostlyInsideTheScrollingViewport() {
        var completed = 0
        val scroll = ScrollState(0)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    Box(Modifier.size(200.dp, 300.dp)) {
                        Column(Modifier.verticalScroll(scroll)) {
                            Spacer(Modifier.height(250.dp))
                            AppLottie(LottieSpec.FOLK_MUSIC, Modifier.size(128.dp, 100.dp), onComplete = { completed++ })
                            Spacer(Modifier.height(600.dp))
                        }
                    }
                }
            }
        }
        frames(3_000)
        assertEquals(0, completed, "наполовина под ръба (50 %) — не тръгва")
        // 70 % вътре — тръгва и продължава, докато се вижда.
        compose.runOnIdle { scroll.dispatchRawDelta(with(compose.density) { 20.dp.toPx() }) }
        frames(300)
        assertEquals(0, completed, "още върви")
        compose.runOnIdle { scroll.dispatchRawDelta(with(compose.density) { 80.dp.toPx() }) }
        frames(2_500)
        assertEquals(1, completed, "изцяло в изгледа — изиграна")
        frames(2_000)
        assertEquals(1, completed, "веднъж")
    }

    /** И в прозореца: 40 % над долния ръб на екрана — не тръгва; изцяло на екрана — тръгва. */
    @Test fun startsOnlyWhenMostlyInsideTheWindow() {
        var completed = 0
        var lift by mutableStateOf(40.dp)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    // Цялата височина на прозореца (коренът на теста е на цял екран).
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        AppLottie(
                            LottieSpec.CALENDAR_EVENT, Modifier.offset(y = maxHeight - lift).size(100.dp), onComplete = { completed++ },
                        )
                    }
                }
            }
        }
        frames(3_000)
        assertEquals(0, completed, "40 % на екрана — не тръгва")
        lift = 120.dp
        frames(2_500)
        assertEquals(1, completed, "изцяло на екрана — изиграна")
    }

    @Test fun visibleShareThresholds() {
        assertEquals(InView.NONE, InView.of(0f))
        assertEquals(InView.PARTLY, InView.of(0.5f))
        assertEquals(InView.MOSTLY, InView.of(START_VISIBLE_FRACTION))
        assertEquals(InView.MOSTLY, InView.of(1f))
    }

    @Test fun unreadableFileShowsTheFallback() {
        var fallback = false
        var completed = 0
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    // Ресурс, който не е Lottie JSON (векторна рисунка) — четенето пада.
                    LottieView(
                        org.chyavorec.app.R.drawable.ill_open_book, cacheKey = null, restProgress = 1f, modifier = Modifier.size(96.dp),
                        onComplete = { completed++ }, fallback = { SideEffect { fallback = true } },
                    )
                }
            }
        }
        // Четенето е в нишката на Lottie, а резултатът идва през главния Looper — чака се в реално
        // време (waitUntil би изтекъл по часовника на теста, преди нишката да е свършила).
        val deadline = System.currentTimeMillis() + 10_000
        while (!(fallback && completed == 1) && System.currentTimeMillis() < deadline) {
            Thread.sleep(20)
            shadowOf(Looper.getMainLooper()).idle()
            compose.waitForIdle()
        }
        assertTrue(fallback, "резервната рисунка не се показа")
        // onComplete идва веднага щом е ясно, че няма да тръгне (грешка), а не след изиграване.
        assertEquals(1, completed)
    }

    @Test fun themeColoursAreAppliedToTheRoles() {
        val roles = LottieColors(accent = Color(0xFFFF0000), ink = Color(0xFF00FF00), paper = Color(0xFF0000FF), muted = Color(0xFFFF00FF))
        // Кешът на Lottie пази последните 20 композиции — след preload() на всички тази може да е изместена.
        assertNotNull(LottieSpec.CALENDAR_EVENT.loadSync(context))
        compose.setContent {
            Box(Modifier.testTag("anim").background(Color.White)) {
                AppLottie(LottieSpec.CALENDAR_EVENT, Modifier.size(192.dp), colors = roles, stillProgress = 1f)
            }
        }
        compose.waitForIdle()
        val bmp = capture("anim")
        fun count(c: Color, tolerance: Int = 24): Int {
            val r = (c.red * 255).toInt(); val g = (c.green * 255).toInt(); val b = (c.blue * 255).toInt()
            var n = 0
            for (x in 0 until bmp.width) for (y in 0 until bmp.height) {
                val p = bmp.getPixel(x, y)
                if (abs(android.graphics.Color.red(p) - r) < tolerance && abs(android.graphics.Color.green(p) - g) < tolerance &&
                    abs(android.graphics.Color.blue(p) - b) < tolerance
                ) n++
            }
            return n
        }
        println("LottieTest colours: " + LottieRoles.ALL.joinToString { "$it=${count(roles.of(it))}" } +
            ", бордо=${count(Brand.Burgundy, 4)}, злато=${count(Brand.GoldText, 4)}")
        for (role in LottieRoles.ALL) assertTrue(count(roles.of(role)) > 40, "$role: ${count(roles.of(role))} px")
        // Цветовете по подразбиране от JSON-а (светла „Яворец“) не остават (най-много случаен пиксел по ръба).
        assertTrue(count(Brand.Burgundy, tolerance = 4) < 3, "бордото от файла")
        assertTrue(count(Brand.GoldText, tolerance = 4) < 3, "златото от файла")
    }

    @Test fun decorativeUnlessDescribed() {
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                Row {
                    AppLottie(LottieSpec.FOLK_MUSIC, Modifier.size(96.dp), stillProgress = 1f)
                    AppLottie(LottieSpec.OPEN_BOOK, Modifier.size(96.dp), stillProgress = 1f, contentDescription = "Отворена книга")
                }
            }
        }
        compose.onNodeWithContentDescription("Отворена книга").assertExists()
        assertEquals(1, compose.onAllNodesWithContentDescription("", substring = true).fetchSemanticsNodes().size)
    }

    @Test fun lottieOnlyWhereItAddsMeaning() {
        assertEquals(LottieSpec.EMPTY_GALLERY, lottieFor(Icons.Outlined.PhotoLibrary))
        assertEquals(LottieSpec.ERROR_STATE, lottieFor(Icons.Outlined.ErrorOutline))
        // Офлайн и търсенето в каталога пазят своите Canvas анимации; останалите — илюстрацията.
        assertEquals(null, lottieFor(Icons.Outlined.CloudOff))
        assertEquals(null, lottieFor(Icons.Outlined.SearchOff))
        assertEquals(null, lottieFor(Icons.Outlined.Info))
    }

    /** Една ясна точка: до Lottie рисунката и до облака без сигнал — без втора икона в медальон. */
    @Test fun noDuplicateBadgeBesideTheIllustration() {
        for (spec in listOf(LottieSpec.EMPTY_SEARCH, LottieSpec.EMPTY_GALLERY, LottieSpec.ERROR_STATE)) {
            assertEquals(false, medallionBeside(hasAnimation = false, lottie = spec, motion = null), "$spec")
            assertEquals(false, medallionBeside(hasAnimation = false, lottie = spec, motion = EmptyMotion.PAGES), "$spec + motion")
        }
        assertEquals(false, medallionBeside(hasAnimation = false, lottie = null, motion = EmptyMotion.OFFLINE))
        // Значката добавя смисъл: лупата до разлистваната книга, рупорът до плика; общата илюстрация.
        assertEquals(true, medallionBeside(hasAnimation = false, lottie = null, motion = EmptyMotion.PAGES))
        assertEquals(true, medallionBeside(hasAnimation = false, lottie = null, motion = EmptyMotion.ENVELOPE))
        assertEquals(true, medallionBeside(hasAnimation = false, lottie = null, motion = null))
        assertEquals(true, medallionBeside(hasAnimation = true, lottie = null, motion = null))
    }
}
