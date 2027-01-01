package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.provider.Settings
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.KeyInjectionScope
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.app.AppConfig
import org.chyavorec.app.TestResources
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.screens.catalog.SurpriseSession
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant

/**
 * „Изненадай ме“ в каталога: бутонът → разбъркване → обърнатата карта с предложението
 * (налична книга), „Към книгата“ отваря книгата; при намалено движение — само поява.
 * Снимките „96-surprise-…“ — до тези на ScreenshotTest.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class SurpriseScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun start() {
        SurpriseSession.recent = emptyList()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "/data/news.json" -> MockResponse().setBody(TestResources.text("site-news.json"))
                "/rss.xml" -> MockResponse().setBody(TestResources.text("site-rss.xml"))
                "/javora/index.json" -> MockResponse().setBody(TestResources.text("site-index.json"))
                "/katalog.json" -> MockResponse().setBody(TestResources.text("katalog-sample.json"))
                "/data/app-messages.json" -> MockResponse().setBody("[]")
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
    }

    @After fun stop() {
        Settings.Global.putFloat(ApplicationProvider.getApplicationContext<Application>().contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        server.shutdown()
    }

    private var inputMode: InputModeManager? = null

    private fun launch(mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        val base = server.url("/").toString().trimEnd('/')
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(
            ApplicationProvider.getApplicationContext(), config, FixedClock(Instant.parse("2026-09-26T10:00:00Z")), XorTestCipher(), OkHttpClient(),
        )
        compose.setContent {
            inputMode = LocalInputModeManager.current
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale)) {
                ChitalishteTheme(mode = mode) {
                    ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(null), showIntro = false)
                }
            }
        }
        val tab = hasText("Каталог") and isSelectable()
        compose.waitUntil(10_000) { compose.onAllNodes(tab).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(tab).onFirst().performClick()
        compose.waitUntil(15_000) { compose.onAllNodes(hasText("резултата", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    private fun shot(name: String) {
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Възелът за TalkBack („Предложение: заглавие — автор“), който се сменя на място. */
    private val announcement = SemanticsMatcher("предложение") { n ->
        n.config.getOrElse(SemanticsProperties.ContentDescription) { emptyList() }.any { it.startsWith("Предложение: ") }
    }

    private fun surprise() {
        compose.onAllNodes(hasContentDescription("Изненадай ме") and hasClickAction()).onFirst().performClick()
    }

    private fun awaitReveal() {
        compose.waitUntil(15_000) {
            compose.onAllNodes(hasText("Към книгата") and hasClickAction()).fetchSemanticsNodes().isNotEmpty() &&
                compose.onAllNodes(announcement).fetchSemanticsNodes().isNotEmpty()
        }
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
    }

    @Test fun buttonShufflesAndRevealsAnAvailableBook() {
        launch()
        surprise()
        // По средата на разбъркването: картите с гръб-шевица, ветрило.
        compose.mainClock.autoAdvance = false
        compose.mainClock.advanceTimeBy(420)
        shot("96-surprise-shuffle")
        compose.mainClock.autoAdvance = true
        awaitReveal()
        shot("96-surprise-reveal-light")
        compose.onAllNodes(hasText("Още една") and hasClickAction()).onFirst().assertExists()
        // „Към книгата“ — страницата на предложената книга (налична).
        compose.onAllNodes(hasText("Към книгата") and hasClickAction()).onFirst().performClick()
        compose.waitUntil(15_000) { compose.onAllNodes(hasText("Сигнатура")).fetchSemanticsNodes().isNotEmpty() }
        check(compose.onAllNodes(hasText("Налична")).fetchSemanticsNodes().isNotEmpty()) { "предложената книга не е налична" }
    }

    @Test fun anotherOneSuggestsADifferentBook() {
        launch(ThemeMode.DARK)
        surprise()
        awaitReveal()
        val first = compose.onAllNodes(announcement).onFirst().fetchSemanticsNode().config[SemanticsProperties.ContentDescription].first()
        shot("97-surprise-reveal-dark")
        compose.onAllNodes(hasText("Още една") and hasClickAction()).onFirst().performClick()
        compose.waitUntil(15_000) {
            compose.onAllNodes(announcement).fetchSemanticsNodes().any { n ->
                n.config[SemanticsProperties.ContentDescription].first().let { it.startsWith("Предложение: ") && it != first }
            }
        }
        // „Затвори“ — обратно в каталога.
        compose.onAllNodes(hasContentDescription("Затвори") and hasClickAction()).onFirst().performClick()
        compose.waitUntil(5_000) { compose.onAllNodes(hasText("Към книгата")).fetchSemanticsNodes().isEmpty() }
    }

    /**
     * Изненадата е центрирана, а не залепена горе: на таблет (хоризонтално) тестето и резултатът са един до
     * друг, на телефон хоризонтално — също; лентата „няма връзка“ е тъмно хапче върху сцената.
     */
    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun tabletLandscapeIsBalanced() {
        launch()
        surprise()
        awaitReveal()
        shot("99-surprise-tablet-landscape")
        assertCentred()
    }

    @Config(qualifiers = "bg-w891dp-h411dp-land-xxhdpi")
    @Test fun phoneLandscapeIsBalanced() {
        launch()
        surprise()
        awaitReveal()
        shot("99-surprise-phone-landscape")
        assertCentred()
    }

    @Config(qualifiers = "bg-w800dp-h1280dp-xhdpi")
    @Test fun tabletPortraitIsBalanced() {
        launch()
        surprise()
        awaitReveal()
        shot("99-surprise-tablet-portrait")
        assertCentred()
    }

    /** Заглавието на предложението не е в горната четвърт и бутоните не са в долната — групата е по средата. */
    private fun assertCentred() {
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val buttons = compose.onAllNodes(hasText("Към книгата") and hasClickAction()).onFirst().fetchSemanticsNode().boundsInRoot
        val centre = (buttons.top + buttons.bottom) / 2
        check(centre > root.height * 0.3f && centre < root.height * 0.85f) { "бутоните са на $centre от ${root.height}" }
    }

    /** Тесен телефон и едър текст: надписите на двата бутона са цели („Още една“), а не до първата дума. */
    private fun buttonsKeepTheirText(fontScale: Float, name: String) {
        launch(fontScale = fontScale)
        surprise()
        awaitReveal()
        compose.assertNoMidWordBreak("Още една", maxLines = 1)
        compose.assertNoMidWordBreak("Към книгата", maxLines = 1)
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        for (text in listOf("Още една", "Към книгата")) {
            val b = compose.onAllNodes(hasText(text) and hasClickAction()).onFirst().fetchSemanticsNode()
            check(b.boundsInRoot.width >= b.size.width - 1 && b.boundsInRoot.right <= root.right) { "„$text“ излиза от екрана: ${b.boundsInRoot}" }
        }
        shot(name)
    }

    @Config(qualifiers = "bg-w360dp-h800dp-xhdpi")
    @Test fun buttonsKeepTheirTextWhenLarge() = buttonsKeepTheirText(1.3f, "w48-surprise-font13")

    @Config(qualifiers = "bg-w360dp-h800dp-xhdpi")
    @Test fun buttonsKeepTheirTextWithTheLargestText() = buttonsKeepTheirText(2f, "w48-surprise-font200")

    /** Надписите на бутоните на фокус в сцената; извън нея (в скрития под нея списък) не бива да има. */
    private fun focusedInStage(step: String): String {
        compose.waitForIdle()
        val outside = compose.onAllNodes(isFocused() and hasClickAction() and !hasAnyAncestor(hasTestTag("surprise"))).fetchSemanticsNodes()
        check(outside.isEmpty()) { "$step: фокусът е под сцената — ${outside.first().config}" }
        val n = compose.onAllNodes(isFocused() and hasClickAction()).fetchSemanticsNodes().singleOrNull() ?: error("$step: нищо не е на фокус")
        return (n.config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { it.text } +
            n.config.getOrElse(SemanticsProperties.ContentDescription) { emptyList() }).joinToString()
    }

    /** Бутон само с икона показва надписа си в свой прозорец — клавишите са за екрана. */
    private fun keys(block: KeyInjectionScope.() -> Unit) = compose.onAllNodes(isRoot()).onFirst().performKeyInput(block)

    /** От клавиатура: фокусът е в сцената и Tab обикаля само нея, и след „Още една“ — не скритите под нея книги. */
    @Test fun keyboardFocusStaysInTheStage() {
        launch()
        compose.runOnIdle { inputMode!!.requestInputMode(InputMode.Keyboard) }
        surprise()
        awaitReveal()
        val round = listOf(focusedInStage("отваряне")) + List(3) { i -> keys { pressKey(Key.Tab) }; focusedInStage("Tab ${i + 1}") }
        check(round == listOf("Затвори", "Още една", "Към книгата", "Затвори")) { "с Tab: $round" }
        val backwards = List(3) { i -> keys { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }; focusedInStage("Shift+Tab ${i + 1}") }
        check(backwards == listOf("Към книгата", "Още една", "Затвори")) { "с Shift+Tab: $backwards" }
        // „Още една“ с Enter: бутоните изчезват, докато картите се разбъркват — фокусът не слиза под сцената.
        keys { pressKey(Key.Tab) }
        check(focusedInStage("пред „Още една“") == "Още една")
        keys { pressKey(Key.Enter) }
        repeat(20) { i ->
            compose.mainClock.advanceTimeBy(100)
            focusedInStage("разбъркване ${i * 100} ms")
        }
        awaitReveal()
        keys { pressKey(Key.Tab) }
        check(focusedInStage("следващата") == "Още една")
    }

    /** Намалено движение: без тесте — резултатът просто се появява. */
    @Test fun reducedMotionJustFadesIn() {
        Settings.Global.putFloat(ApplicationProvider.getApplicationContext<Application>().contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        launch()
        surprise()
        awaitReveal()
        shot("98-surprise-reduced-motion")
    }
}
