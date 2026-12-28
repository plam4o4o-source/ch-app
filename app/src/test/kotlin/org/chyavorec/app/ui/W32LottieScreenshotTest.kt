package org.chyavorec.app.ui

import android.graphics.Bitmap
import android.os.Looper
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.SearchOff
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.AnimatedSnackbar
import org.chyavorec.app.ui.components.AnimatedSnackbarVisuals
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.EmptyView
import org.chyavorec.app.ui.components.ErrorView
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LivingBookSuccess
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.screens.membership.JoinContent
import org.chyavorec.app.ui.screens.membership.JoinFormState
import org.chyavorec.app.ui.screens.membership.JoinStatus
import org.chyavorec.app.ui.screens.settings.NotificationSettingsScreen
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.AppError
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import kotlin.test.assertTrue

/**
 * Вълна 32 „lottie“: Lottie анимациите — ключовите кадри (начало, среда, край) на всяка в
 * „Яворец“ светла и тъмна, „Шевица“ светла и „Левски“ тъмна (`w32-lottie-<име>-frames`), и
 * местата, където се показват (`w32-lottie-int-*`): празната галерия, грешката, търсенето без
 * резултати, снекбарите за успех, изпратеното заявление за членство и звънчето в известията.
 * За визуален преглед (клонът „screenshots“) — не сравнява пиксели.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W32LottieScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private var backend: TestBackend? = null

    @Before fun preload() {
        // Композициите в кеша — както при второ показване (иначе се четат в друга нишка).
        LottieSpec.entries.forEach { checkNotNull(it.loadSync(app)) { "$it" } }
    }

    @After fun tearDown() {
        backend?.shutdown()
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
        Look("Левски · тъмна", ThemeMode.DARK, ThemePalette.LEVSKI),
    )

    /** Началото (вече се вижда движението), средата и спокойният край. */
    private val frames = listOf(0.25f, 0.55f, 1f)

    @Config(qualifiers = "bg-w600dp-h560dp-xhdpi")
    @Test fun keyFrames() {
        var current by mutableStateOf(LottieSpec.entries.first())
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
                                AppLottie(spec, Modifier.padding(4.dp).size(156.dp, 117.dp), stillProgress = p)
                            }
                        }
                    }
                }
            }
        }
        for (spec in LottieSpec.entries) {
            current = spec
            shot("w32-lottie-${spec.name.lowercase()}-frames")
        }
    }

    private var mode by mutableStateOf(ThemeMode.LIGHT)
    private var fontScale by mutableFloatStateOf(1f)
    private var palette by mutableStateOf(ThemePalette.YAVORETS)
    private var body by mutableStateOf<(@Composable () -> Unit)?>(null)
    private var shown = false

    /** Екранът в темата [mode]/[palette] (setContent — само първия път, после се сменя съдържанието). */
    private fun screen(mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f, palette: ThemePalette = ThemePalette.YAVORETS, content: @Composable () -> Unit) {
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

    @Test fun emptyGallery() {
        screen { EmptyView("В галерията още няма албуми.", icon = Icons.Outlined.PhotoLibrary) }
        shot("w32-lottie-int-empty-gallery-light")
        screen(ThemeMode.DARK) { EmptyView("В галерията още няма албуми.", icon = Icons.Outlined.PhotoLibrary) }
        shot("w32-lottie-int-empty-gallery-dark")
    }

    @Test fun errorState() {
        screen { ErrorView(AppError.Server(500), onRetry = {}) }
        shot("w32-lottie-int-error-light")
        screen(ThemeMode.DARK, palette = ThemePalette.SHEVITSA) { ErrorView(AppError.Server(500), onRetry = {}) }
        shot("w32-lottie-int-error-shevitsa-dark")
    }

    @Test fun searchWithoutResults() {
        val title = "Не открихме нищо"
        val hint = "Опитай с друга дума или по-кратко търсене."
        screen { EmptyView(title, hint, icon = Icons.Outlined.SearchOff, lottie = LottieSpec.EMPTY_SEARCH) }
        shot("w32-lottie-int-search-empty-light")
        screen(ThemeMode.DARK, fontScale = 1.5f) { EmptyView(title, hint, icon = Icons.Outlined.SearchOff, lottie = LottieSpec.EMPTY_SEARCH) }
        shot("w32-lottie-int-search-empty-dark-font15")
    }

    @Composable
    private fun Snackbars(still: Float?) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AnimatedSnackbar(AnimatedSnackbarVisuals("Заявката е изпратена. Библиотеката ще отдели книгата за теб.", LottieSpec.HOLD_PLACED), {}, still)
            AnimatedSnackbar(AnimatedSnackbarVisuals("Удължено до 05.01.2027.", LottieSpec.RENEW_CLOCK), {}, still)
            AnimatedSnackbar(AnimatedSnackbarVisuals("Добавена в „Искам да прочета“", LivingBookSuccess), {}, still)
            AnimatedSnackbar(AnimatedSnackbarVisuals("Ще ти напомним на 19 декември 2026 г., 17:00.", LottieSpec.CALENDAR_EVENT), {}, still)
            AnimatedSnackbar(AnimatedSnackbarVisuals("Ще получиш известие, когато книгата е на рафта.", LottieSpec.NOTIFICATION_BELL), {}, still)
        }
    }

    @Test fun snackbars() {
        screen { Snackbars(still = null) }
        shot("w32-lottie-int-snackbars-light")
        screen(ThemeMode.DARK) { Snackbars(still = null) }
        shot("w32-lottie-int-snackbars-dark")
        screen(palette = ThemePalette.LEVSKI) { Snackbars(still = 0.5f) }
        shot("w32-lottie-int-snackbars-levski-mid")
    }

    private fun join(mode: ThemeMode, fontScale: Float = 1f) = screen(mode, fontScale) {
        JoinContent(
            JoinFormState().apply { status = JoinStatus.Sent("Мария", "maria@example.com") },
            onBack = {}, onSend = {}, onOpenPrivacy = {}, onOpenContacts = {}, onEmail = {}, onOpenSite = {},
        )
    }

    @Test fun joinSent() {
        join(ThemeMode.LIGHT)
        compose.onNodeWithText("Заявлението е изпратено").assertExists()
        shot("w32-lottie-int-join-sent-light")
        join(ThemeMode.DARK, fontScale = 1.3f)
        shot("w32-lottie-int-join-sent-dark-font13")
    }

    @Test fun joinSentMidway() {
        compose.mainClock.autoAdvance = false
        join(ThemeMode.LIGHT)
        // ~0,4 s: кадър по кадър (с празен ход между тях), за да тръгне анимацията още в първия кадър.
        repeat(24) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        shot("w32-lottie-int-join-sent-light-mid")
    }

    private fun notifications(mode: ThemeMode): AppContainer {
        val b = TestBackend().start().also { backend = it }
        TestBackend.allowNotificationsAndNetwork(app)
        val container = b.container(app, FixedClock(Instant.parse("2026-12-16T08:00:00Z")))
        app.container = container
        runBlocking { container.settings.setNotifyNews(false) }
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container, LocalReducedMotion provides false) {
                ChitalishteTheme(mode = mode) { NotificationSettingsScreen(onBack = {}) }
            }
        }
        compose.waitUntil(10_000) { compose.onAllNodes(hasText("Новини")).fetchSemanticsNodes().isNotEmpty() }
        return container
    }

    @Test fun notificationBellRingsWhenTurnedOn() {
        val container = notifications(ThemeMode.LIGHT)
        shot("w32-lottie-int-notifications-light")
        compose.onNode(hasText("Новини") and hasClickAction(), useUnmergedTree = false).performClick()
        compose.mainClock.autoAdvance = false
        // Записът е в DataStore (друга нишка) — чака се в реално време, кадър по кадър.
        val deadline = System.currentTimeMillis() + 15_000
        while (!runBlocking { container.settings.current().notifyNews } && System.currentTimeMillis() < deadline) {
            Thread.sleep(20)
            shadowOf(Looper.getMainLooper()).idle()
            compose.mainClock.advanceTimeByFrame()
        }
        // Звънчето удря (около върха на първия удар): кадър по кадър, с празен ход между тях.
        repeat(9) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        shot("w32-lottie-int-notifications-ring-light")
        compose.mainClock.autoAdvance = true
        assertTrue(runBlocking { container.settings.current().notifyNews })
    }

    @Test fun notificationsDark() {
        notifications(ThemeMode.DARK)
        shot("w32-lottie-int-notifications-dark")
    }
}
