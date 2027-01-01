package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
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
import org.chyavorec.app.data.local.TextScale
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.screens.my.CardData
import org.chyavorec.app.ui.screens.my.LibraryCard
import org.chyavorec.app.ui.screens.my.LibraryCardBack
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.chyavorec.domain.model.MembershipStatus
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Снимки при много едър системен шрифт (2×) — текстът не бива да се реже (значката с
 * датата, бутоните, въведението, плочките и читателската карта), и екраните от вълна 8:
 * „Попитай библиотеката“ при заета книга, търсене по автор, датите на събитията.
 * Записват се до снимките на ScreenshotTest (app/build/reports/screenshots/).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h1100dp-xhdpi")
class LargeFontScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "/data/news.json" -> MockResponse().setBody(TestResources.text("site-news.json"))
                "/rss.xml" -> MockResponse().setBody(TestResources.text("site-rss.xml"))
                "/javora/index.json" -> MockResponse().setBody(TestResources.text("site-index.json"))
                "/katalog.json" -> MockResponse().setBody(TestResources.text("katalog-sample.json"))
                "/api/calendar" -> MockResponse().setBody("""{"date":"2026-9-26","line":"Преставяне на св. апостол и евангелист **Йоан Богослов**"}""")
                "/data/app-messages.json" -> MockResponse().setBody("[]")
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
    }

    @After fun stop() = server.shutdown()

    private val base get() = server.url("/").toString().trimEnd('/')

    /** Мащабът на шрифта, както от системните настройки (Настройки › Дисплей › Размер на шрифта). */
    @Composable
    private fun FontScale(scale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = scale), content = content)
    }

    private fun launch(
        mode: ThemeMode = ThemeMode.LIGHT,
        fontScale: Float = 2f,
        settings: AppSettings = AppSettings(onboardingDone = true, introShown = true),
        deepLink: String? = null,
    ) {
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(
            ApplicationProvider.getApplicationContext(), config,
            FixedClock(Instant.parse("2026-09-26T10:00:00Z")), XorTestCipher(), OkHttpClient(),
        )
        compose.setContent {
            FontScale(fontScale) {
                ChitalishteTheme(mode = mode) {
                    ChitalishteRoot(container, settings, MutableStateFlow(deepLink), showIntro = false)
                }
            }
        }
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun click(text: String) {
        waitFor(text)
        compose.onAllNodes(hasText(text, substring = true) and hasClickAction()).onFirst().performClick()
    }

    private fun tab(label: String) {
        val m = hasText(label) and isSelectable()
        compose.waitUntil(10_000) { compose.onAllNodes(m).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(m).onFirst().performClick()
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        // Разгънатото търсене на „Начало“ е отделен прозорец — снимат се всички прозорци.
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    // --- Едър шрифт (2×) ---

    @Test fun homeLarge() {
        launch()
        waitFor("45-ти")
        shot("50-font2-home")
    }

    @Test fun homeLargeDark() {
        launch(ThemeMode.DARK)
        waitFor("45-ти")
        shot("51-font2-home-dark")
    }

    @Test fun eventsLarge() {
        launch(deepLink = "events")
        waitFor("Световен ден")
        shot("52-font2-events")
    }

    @Test fun eventsLargeDark() {
        launch(ThemeMode.DARK, deepLink = "events")
        waitFor("Световен ден")
        shot("53-font2-events-dark")
    }

    /**
     * „Новини | Календар“ при 2× на тесен телефон, с „Размер на текста“ XL отгоре (общо пак 2×):
     * „Календар“ не се реже („Календ…“), а действията на събитията са на втори ред.
     */
    @Config(qualifiers = "bg-w360dp-h800dp-xhdpi")
    @Test fun newsSegmentsLargeNarrow() {
        launch(settings = AppSettings(onboardingDone = true, introShown = true, textScale = TextScale.XLARGE), deepLink = "events")
        waitFor("Световен ден")
        compose.onAllNodes(hasText("Календар") and isSelectable()).onFirst().assertIsSelected()
        assertNotCut("Календар")
        compose.onAllNodes(hasContentDescription("Абонирай се за календара")).onFirst().assertIsDisplayed()
        shot("57-font2-news-segments-narrow")
    }

    /** Връзката „news“ → сегментът „Новини“ (с общото поле за търсене), при 2× на тесен телефон. */
    @Config(qualifiers = "bg-w360dp-h800dp-xhdpi")
    @Test fun newsSegmentLargeNarrow() {
        launch(deepLink = "news")
        waitFor("45-ти")
        assertNotCut("Календар")
        compose.onAllNodes(hasText("Календар") and isSelectable()).onFirst().assertIsNotSelected()
        shot("58-font2-news-segment-narrow")
    }

    /** Заглавието „Новини и събития“ в горната лента при 2× се смалява, а не се реже („Новини и съби…“). */
    @Test fun newsTitleLarge() {
        launch(deepLink = "news")
        waitFor("45-ти")
        assertNotCut("Новини и събития")
        shot("59-font2-news-title")
    }

    /** Harvest (26 септември): текстът на първата карта при 1.3× е под житните класове, не върху тях. */
    @Test fun homeFont13Harvest() {
        launch(fontScale = 1.3f)
        waitFor("45-ти")
        shot("w22-home-font13-harvest")
    }

    /**
     * Страницата на книгата при 1.0, 1.3 (+ „Много голям“ в настройките) и 2×: „Издателство“,
     * „Искам да прочета“ и заглавието не се режат и не се късат насред дума.
     */
    private fun bookDetails(name: String, fontScale: Float, xl: Boolean = false) {
        val settings = AppSettings(onboardingDone = true, introShown = true, textScale = if (xl) TextScale.XLARGE else TextScale.STANDARD)
        launch(fontScale = fontScale, settings = settings, deepLink = bookOnLoan)
        waitFor("Издателство")
        compose.assertNoMidWordBreak("Издателство", maxLines = 1)
        compose.assertNoMidWordBreak("Искам да прочета", maxLines = if (fontScale >= 1.3f) 2 else 1)
        // Заглавието — и при 2× на тесен телефон: под корицата, без „детствот / о“.
        compose.assertNoMidWordBreak("Белият детството", matcher = hasText("Белият детството") and isHeading())
        shot(name)
    }

    @Test fun bookDetailsFont1() = bookDetails("w22-book-font1", 1f)

    @Test fun bookDetailsFont13Xlarge() = bookDetails("w22-book-font13-xl", 1.3f, xl = true)

    @Test fun bookDetailsFont2() = bookDetails("w22-book-font2", 2f)

    @Config(qualifiers = "bg-w360dp-h1100dp-xhdpi")
    @Test fun bookDetailsFont2Narrow() = bookDetails("w22-book-font2-narrow", 2f)

    /** Листът на събитието и кръглите действия при 2×: нищо не се реже, действията се пренасят. */
    @Test fun eventLeafLarge() {
        launch(deepLink = org.chyavorec.app.ui.navigation.DeepLinks.event(SPIN_KEY))
        waitFor("пл. 9-ти септември 3")
        waitFor("Маршрут")
        shot("w21-font2-event-leaf")
    }

    /** Текстът [label] (етикет на сегмент) е на един ред и без многоточие. */
    private fun assertNotCut(label: String) {
        compose.waitForIdle()
        val nodes = compose.onAllNodes(hasText(label), useUnmergedTree = true).fetchSemanticsNodes()
        val layouts = nodes.mapNotNull { n ->
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.let { get ->
                mutableListOf<TextLayoutResult>().also { get(it) }.firstOrNull()
            }
        }
        if (layouts.isEmpty()) throw AssertionError("няма текст „$label“")
        layouts.forEach { l ->
            if (l.lineCount != 1 || l.isLineEllipsized(0) || l.hasVisualOverflow) throw AssertionError("„$label“ се реже: ${l.lineCount} реда")
        }
    }

    @Test fun onboardingLarge() {
        launch(settings = AppSettings(onboardingDone = false, introShown = true))
        waitFor("Напред")
        // Възможностите на приложението — и при 2× (страницата се превърта, не се реже).
        waitFor("Каталог и „Искам да прочета“")
        shot("54-font2-onboarding")
    }

    /** Втората страница при 2×: размерът на текста и известията (бутоните се пренасят на нов ред). */
    @Test fun onboardingLargeSettings() {
        launch(settings = AppSettings(onboardingDone = false, introShown = true))
        click("Напред")
        compose.mainClock.advanceTimeBy(1_000)
        waitFor("Много голям")
        waitFor("Разреши известията")
        shot("54b-font2-onboarding-settings")
    }

    @Test fun onboardingLargeLastSlide() {
        launch(settings = AppSettings(onboardingDone = false, introShown = true))
        repeat(2) {
            click("Напред")
            compose.mainClock.advanceTimeBy(1_000)
            compose.waitForIdle()
        }
        // Онлайн входът не е включен (без адрес на InvLib) — дигиталната карта вместо вход.
        waitFor("Добави читателска карта")
        shot("55-font2-onboarding-last")
    }

    /**
     * Легнал телефон: лентите отгоре и отдолу оставят поне една трета от екрана за самата страница, а заглавието ѝ се
     * вижда веднага — рисунката е до него, не над него.
     */
    private fun onboardingInLandscape(fontScale: Float, name: String) {
        launch(fontScale = fontScale, settings = AppSettings(onboardingDone = false, introShown = true))
        waitFor("Напред")
        val px = compose.density.density
        for ((i, title) in listOf("Читалище Яворец", "Удобно за теб", "Вход и читателска карта").withIndex()) {
            if (i > 0) {
                click("Напред")
                compose.mainClock.advanceTimeBy(1_500)
            }
            compose.waitForIdle()
            val heading = compose.onAllNodes(hasText(title) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).onFirst().fetchSemanticsNode()
            assertTrue(heading.boundsInRoot.height >= heading.size.height - 1, "„$title“ се вижда само ${heading.boundsInRoot} от ${heading.size}")
            val page = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange) and hasAnyDescendant(hasText(title)))
                .onFirst().fetchSemanticsNode().boundsInRoot
            assertTrue(page.height / px >= 120f, "от страницата „$title“ се виждат ${page.height / px} dp")
            shot("$name-${i + 1}")
        }
        val skip = compose.onAllNodes(hasText("Пропусни") and hasClickAction()).onFirst().fetchSemanticsNode()
        assertTrue(skip.touchBoundsInRoot.height >= 48 * px - 1, "„Пропусни“: ${skip.touchBoundsInRoot}")
    }

    @Config(qualifiers = "bg-w800dp-h360dp-land-xhdpi")
    @Test fun onboardingLandscape() = onboardingInLandscape(1f, "w48-onboarding-landscape")

    @Config(qualifiers = "bg-w800dp-h360dp-land-xhdpi")
    @Test fun onboardingLandscapeLarge() = onboardingInLandscape(1.3f, "w48-onboarding-landscape-font13")

    @Config(qualifiers = "bg-w800dp-h360dp-land-xhdpi")
    @Test fun onboardingLandscapeLargest() = onboardingInLandscape(2f, "w48-onboarding-landscape-font200")

    /**
     * „Контакти“ (вградените данни) при шрифт 2×: кратките бутони не се събират на един ред — един
     * под друг, всеки на цялата ширина (не 2 + 1 и не на „стъпала“); TalkBack чете пълните описания.
     */
    @Test fun contactsLarge() {
        launch(deepLink = "$base/kontakti")
        val labels = listOf("Изпрати имейл на читалището", "Покажи читалището на картата", "Отвори сайта на читалището")
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription(labels[1])).fetchSemanticsNodes().isNotEmpty() }
        compose.waitForIdle()
        val buttons = labels.map { label ->
            compose.onNode(hasContentDescription(label) and hasClickAction()).fetchSemanticsNode().boundsInRoot
        }
        buttons.zipWithNext().forEach { (a, b) ->
            assertTrue(b.top >= a.bottom, "един под друг: $a, $b")
            assertEquals(a.left, b.left, 1f, "на цялата ширина: $a, $b")
            assertEquals(a.right, b.right, 1f, "на цялата ширина: $a, $b")
        }
        shot("59-font2-contacts")
    }

    @Test fun myHubLarge() {
        launch()
        tab("Моето")
        waitFor("Така ще изглежда картата ти")
        shot("56-font2-my")
    }

    private fun cards(name: String) {
        val data = CardData(
            holder = "Мария Иванова Петрова", number = "1024-5678", barcode = "10245678",
            status = MembershipStatus.ACTIVE, verified = true,
        )
        compose.setContent {
            FontScale(2f) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    Column(
                        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).verticalScroll(rememberScrollState()).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        SectionLabel("Читателска карта")
                        LibraryCard(data)
                        LibraryCardBack(data)
                    }
                }
            }
        }
        shot(name)
    }

    @Test fun libraryCardLarge() = cards("57-font2-card")

    // Тесен телефон: при 2× шрифт съдържанието не се събира в пропорциите — картата расте.
    @Config(qualifiers = "bg-w360dp-h1100dp-xhdpi")
    @Test fun libraryCardLargeNarrow() = cards("58-font2-card-narrow")

    // --- Заета книга, търсене по автор, дати на събития (обикновен шрифт) ---

    private val bookOnLoan get() = "$base/elektronen-katalog#zapis=136"

    /** „Попитай“ (видимият надпис е краткият; името за TalkBack — „Попитай библиотеката“). */
    private fun waitForAsk() =
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription("Попитай библиотеката")).fetchSemanticsNodes().isNotEmpty() }

    @Test fun bookOnLoan() {
        launch(fontScale = 1f, deepLink = bookOnLoan)
        waitForAsk()
        shot("60-book-on-loan")
    }

    @Test fun bookOnLoanDark() {
        launch(ThemeMode.DARK, fontScale = 1f, deepLink = bookOnLoan)
        waitForAsk()
        shot("61-book-on-loan-dark")
    }

    @Test fun bookAskLibrarySheet() {
        launch(fontScale = 1f, deepLink = bookOnLoan)
        waitForAsk()
        compose.onAllNodes(hasContentDescription("Попитай библиотеката") and hasClickAction()).onFirst().performClick()
        // Бутоните се появяват, щом контактите се заредят (тук — резервните, сайтът връща 404).
        waitFor("Изпрати имейл")
        shot("62-book-ask-library")
    }

    @Test fun bookAuthorOpensCatalogByAuthor() {
        launch(fontScale = 1f, deepLink = bookOnLoan)
        click("Симеон Колев")
        // Броят на намерените, не само заглавката — иначе снимката може да хване търсенето по средата
        // (а заглавието на книгата е и на страницата, от която се идва).
        waitFor("1 резултат")
        shot("63-catalog-by-author")
    }

    @Test fun searchShowsFormattedEventDates() {
        launch(fontScale = 1f)
        // Полето на „Начало“ се разгръща в търсенето (второ поле — в прозореца над екрана).
        compose.waitUntil(10_000) { compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(hasSetTextAction()).onFirst().performClick()
        compose.waitUntil(10_000) { compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size >= 2 }
        compose.onAllNodes(hasSetTextAction()).onLast().performTextInput("ден")
        waitFor("декември")
        shot("64-search-event-dates")
    }

    @Config(qualifiers = "en-w411dp-h1100dp-xhdpi")
    @Test fun eventsEnglish() {
        launch(fontScale = 1f, deepLink = "events")
        // Вълна 31: списъкът е по месеци — заглавката на първия месец („October 2026“; в значките — денят от седмицата).
        compose.waitUntil(15_000) { compose.onAllNodes(isHeading() and hasText(" 2026", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        shot("65-events-en")
    }
}
