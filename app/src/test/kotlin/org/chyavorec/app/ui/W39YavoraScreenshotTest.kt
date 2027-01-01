package org.chyavorec.app.ui

import android.content.Intent
import android.graphics.Bitmap
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.Density
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.AppConfig
import org.chyavorec.app.R
import org.chyavorec.app.TestBackend
import org.chyavorec.app.TestResources
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.di.YavoraParts
import org.chyavorec.app.ui.screens.yavora.FakeYavoraAi
import org.chyavorec.app.ui.screens.yavora.FakeYavoraBrain
import org.chyavorec.app.ui.screens.yavora.FakeYavoraReports
import org.chyavorec.app.ui.screens.yavora.YAVORA_ANSWER_TAG
import org.chyavorec.app.ui.screens.yavora.YAVORA_LIST_TAG
import org.chyavorec.app.ui.screens.yavora.YavoraMessage
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.FixedClock
import org.chyavorec.data.site.QuickAnswer
import org.chyavorec.data.yavora.YavoraAiOffer
import org.chyavorec.data.yavora.YavoraAiReply
import org.chyavorec.data.yavora.YavoraBookFilter
import org.chyavorec.data.yavora.YavoraBookKind
import org.chyavorec.data.yavora.YavoraEngine
import org.chyavorec.data.yavora.YavoraLocalAnswer
import org.chyavorec.data.yavora.YavoraNear
import org.chyavorec.data.yavora.YavoraOrigin
import org.chyavorec.data.yavora.YavoraPeriod
import org.chyavorec.data.yavora.YavoraReport
import org.chyavorec.data.yavora.YavoraReportReason
import org.chyavorec.data.yavora.YavoraReportResult
import org.chyavorec.data.yavora.YavoraRules
import org.chyavorec.data.yavora.YavoraSource
import org.chyavorec.data.yavora.YavoraStep
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.Event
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
import java.time.LocalDate
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Вълна 39, снимки `w39-yavora-*.png`: разговорът с ЯВОРА — поздрав, съгласие, стъпки, отговори от сайта и
 * от Уикипедия, „не открих“, грешка, лични данни, докладване, собствените отговори и входовете към него.
 * BgGPT, търсенето и докладите са фалшиви ([YavoraParts]); до мрежата не стига нищо.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W39YavoraScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private lateinit var container: AppContainer
    private lateinit var view: View

    /** Сряда, 23.12.2026, 10:00 в София. */
    private val clock = FixedClock(Instant.parse("2026-12-23T08:00:00Z"))

    private val ai = FakeYavoraAi(on = true)
    private val reports = FakeYavoraReports()

    private fun event(id: String, title: String, date: String, text: String, category: String = "Празник") =
        Event(id = id, title = title, date = date, description = text, sourceUrl = "https://chyavorec.org/events", category = category)

    private val christmas = event("koleda", "Коледа", "2026-12-25", "Коледен концерт на фолклорна група „Явор“.")
    private val party = event("party", "Коледно тържество на децата", "2026-12-26", "Празник за децата от селото в салона на читалището.")
    private val books = listOf(
        CatalogBook(7, "Вазов, Иван", "Приказки за деца", year = "2016", docType = "книга", department = "за деца", available = true),
        CatalogBook(8, "Елин Пелин", "Ян Бибиян", year = "2009", docType = "книга", department = "за деца", available = true),
        CatalogBook(9, "Каралийчев, Ангел", "Майчина сълза", year = "1998", docType = "книга", department = "за деца"),
    )
    private val hours = QuickAnswer(
        "library-hours", listOf("работно време на библиотеката"), "Работно време на библиотеката",
        "Понеделник – петък: 08:00 – 12:00 ч. Събота и неделя са почивни дни.", "Библиотека", "https://chyavorec.org/library",
    )
    private val brain = FakeYavoraBrain(
        mapOf(
            "какво има този уикенд" to YavoraLocalAnswer.Events(
                YavoraPeriod("този уикенд", LocalDate.of(2026, 12, 25), LocalDate.of(2026, 12, 27)), listOf(christmas, party), 2, emptyList(), YavoraAiOffer.SMALL,
            ),
            "какво има през февруари" to YavoraLocalAnswer.Events(
                YavoraPeriod("през февруари", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 28)), emptyList(), 0, listOf(christmas), YavoraAiOffer.SMALL,
            ),
            "детски книги" to YavoraLocalAnswer.Books(YavoraBookFilter(YavoraBookKind.CHILDREN), books, 214, 260, 231, YavoraAiOffer.NONE),
            "само наличните детски книги" to
                YavoraLocalAnswer.Books(YavoraBookFilter(YavoraBookKind.CHILDREN, onlyAvailable = true), books.take(2), 95, 400, 400, YavoraAiOffer.NONE),
            "Кой ръководи клуба за народни танци?" to YavoraLocalAnswer.Near(
                listOf(
                    YavoraNear(
                        YavoraSource("Клуб за народни танци", "https://chyavorec.org/tancov-klub", "страница"),
                        "Клубът се събира всяка сряда в салона на читалището под ръководството на хореографа.",
                    ),
                    YavoraNear(
                        YavoraSource("Танцьорите от Яворец с грамота от Габрово", "https://chyavorec.org/news/tancyori", "новина", "18 май 2026"),
                        "Ръководителят на клуба получи грамота за принос към българския фолклор.",
                    ),
                ),
            ),
            "Кога работи библиотеката днес?" to YavoraLocalAnswer.Quick(hours, YavoraAiOffer.SMALL),
            "яворец" to YavoraLocalAnswer.Results(
                "яворец", books.take(1), 12, listOf(YavoraNear(YavoraSource("Село Яворец", "https://chyavorec.org/selo-yavorec", "страница"), "Яворец е село в община Габрово.")), 34,
            ),
            "какво можеш" to YavoraLocalAnswer.Help,
            "кога е Коледа" to YavoraLocalAnswer.When(christmas, YavoraAiOffer.NONE),
            "има ли устав" to YavoraLocalAnswer.NoData,
            "покажи всички" to YavoraLocalAnswer.OpenSearch("Под игото"),
        ),
    )

    private val question = "Какви награди има фолклорната група?"
    private val site = YavoraAiReply.Found(
        "Фолклорна група „Явор“ има златен медал от фестивала „Балкан фолк“ и първо място на прегледа в Габрово през май 2026 г. Групата е носител и на грамота за принос към местните традиции.",
        YavoraOrigin.SITE,
        listOf(
            YavoraSource("Златен медал за група „Явор“", "https://chyavorec.org/news/zlaten-medal", "новина", "18 май 2026"),
            YavoraSource("Фолклорна група", "https://chyavorec.org/folklorna-grupa", "страница"),
        ),
    )
    private val wiki = YavoraAiReply.Found(
        "Никулден се отбелязва на 6 декември. Празникът е в чест на свети Николай Мирликийски, покровител на моряците и рибарите.",
        YavoraOrigin.WIKI, listOf(YavoraSource("Никулден", "https://bg.wikipedia.org/wiki/%D0%9D%D0%B8%D0%BA%D1%83%D0%BB%D0%B4%D0%B5%D0%BD", "Уикипедия")),
    )

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.json("/data/news.json", TestResources.text("site-news.json"))
        backend.json("/javora/index.json", TestResources.text("site-index.json"))
        backend.json("/katalog.json", TestResources.text("katalog-sample.json"))
        backend.json("/data/app-messages.json", "[]")
        newProcess()
        // DataStore е един за процеса — всеки тест започва без съгласие.
        runBlocking {
            container.settings.withdrawYavoraTerms()
            container.settings.setYavoraAuto(true)
        }
    }

    /** Нов контейнер — както след спрян от Android процес: разговорът го няма, записаното остава. */
    private fun newProcess() {
        val config = AppConfig(
            siteBaseUrl = backend.base, catalogUrls = listOf("${backend.base}/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        container = AppContainer(app, config, clock, XorTestCipher(), backend.client, yavoraOverride = YavoraParts(ai, brain, reports))
        app.container = container
    }

    @After fun tearDown() {
        assertTrue(backend.requests.none { "/api/javora" in it.path.orEmpty() }, "нищо не стига до сървъра на ЯВОРА")
        backend.shutdown()
    }

    private fun agree() = runBlocking { container.settings.acceptYavoraTerms(YavoraRules.TERMS) }
    private fun consent() = runBlocking { container.settings.yavoraConsent.first() }

    // ── Помощни ───────────────────────────────────────────────────────────

    @Composable
    private fun Screen(mode: ThemeMode, palette: ThemePalette, fontScale: Float) {
        view = LocalView.current
        val style = ThemeStyle(palette)
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = fontScale)) {
            ChitalishteTheme(mode = mode, style = style) {
                ChitalishteRoot(
                    container, AppSettings(onboardingDone = true, introShown = true, themeMode = mode, themeStyle = style),
                    MutableStateFlow(null), showIntro = false,
                )
            }
        }
    }

    private fun home(mode: ThemeMode = ThemeMode.LIGHT, palette: ThemePalette = ThemePalette.YAVORETS, fontScale: Float = 1f) {
        compose.setContent { Screen(mode, palette, fontScale) }
        waitForDescription(text(R.string.yavora_entry))
    }

    /** От иконата в полето на „Начало“ към разговора. */
    private fun open(mode: ThemeMode = ThemeMode.LIGHT, palette: ThemePalette = ThemePalette.YAVORETS, fontScale: Float = 1f) {
        home(mode, palette, fontScale)
        enter()
    }

    private fun enter() {
        compose.onAllNodes(hasContentDescription(text(R.string.yavora_entry)) and hasClickAction()).onFirst().performClick()
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag(YAVORA_LIST_TAG)).fetchSemanticsNodes().isNotEmpty() }
        compose.waitUntil(10_000) { compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size == 1 }
        // Проверката дали BgGPT е включен е минала (и при „не е“).
        until { ai.checks > 0 }
        compose.waitForIdle()
    }

    private fun text(id: Int, vararg args: Any): String = app.getString(id, *args)

    private fun type(q: String) = compose.onNode(hasSetTextAction()).performTextInput(q)

    private fun ask(q: String) {
        type(q)
        compose.onNode(hasContentDescription(text(R.string.action_send)) and hasClickAction()).performClick()
        // При едър шрифт въпросът може вече да е превъртян извън екрана — гледа се самият разговор.
        until { container.yavora.ui.value.let { ui -> !ui.searching && ui.messages.any { it is YavoraMessage.Question && it.text == q } } }
        compose.waitForIdle()
    }

    /** Чака нещо извън дървото (настройките, BgGPT): без waitForIdle главната нишка не би продължила корутините. */
    private fun until(condition: () -> Boolean) = compose.waitUntil(10_000) { compose.waitForIdle(); condition() }

    private fun shown(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()

    private fun waitFor(text: String) = compose.waitUntil(15_000) { shown(text) }

    private fun waitForDescription(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    /** Превърта разговора до [text] и го докосва. */
    private fun tap(text: String) {
        val button = hasText(text, substring = true) and hasClickAction()
        compose.waitUntil(10_000) {
            runCatching { compose.onNode(hasTestTag(YAVORA_LIST_TAG)).performScrollToNode(button) }.isSuccess
        }
        compose.onAllNodes(button).onLast().performClick()
        compose.waitForIdle()
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    // ── Поздрав ───────────────────────────────────────────────────────────

    @Test fun greeting() {
        open()
        waitFor("Попитай BgGPT")
        waitFor("Какви награди има фолклорна група")
        shot("w39-yavora-01-greeting")
        compose.onNode(hasContentDescription(text(R.string.action_send))).assertIsNotEnabled()
    }

    @Test fun greetingDark() {
        open(ThemeMode.DARK)
        waitFor("Попитай BgGPT")
        shot("w39-yavora-02-greeting-dark")
    }

    /** Изключен BgGPT: никъде не се споменава, а останалото работи. */
    @Test fun notReadyPromisesNothing() {
        ai.on = false
        agree()
        open()
        assertFalse(shown("BgGPT"))
        assertFalse(shown("Какви награди има"))
        shot("w39-yavora-03-greeting-without-bggpt")
        ask(question)
        waitFor("Не открих нищо за")
        assertFalse(shown("BgGPT"))
        assertTrue(ai.sent.isEmpty())
        // Щом се включи — предложението излиза под последния отговор, без да се пита само.
        ai.on = true
        compose.runOnUiThread { container.yavora.checkReady() }
        waitFor(text(R.string.yavora_offer_title))
        assertTrue(ai.sent.isEmpty())
    }

    // ── Съгласие ──────────────────────────────────────────────────────────

    @Test fun offerAndConsent() {
        ai.reply = site
        open()
        ask(question)
        waitFor(text(R.string.yavora_offer_title))
        shot("w39-yavora-04-offer")
        tap(text(R.string.yavora_ask_ai, "BgGPT"))
        waitFor("Ще отговори изкуствен интелект — BgGPT 4 на INSAIT, създаден върху модела Gemma на Google.")
        listOf(R.string.yavora_consent_1, R.string.yavora_consent_2, R.string.yavora_consent_3, R.string.yavora_consent_4).forEach { assertTrue(shown(text(it, "BgGPT"))) }
        val box = compose.onNode(isToggleable() and hasText("На поне 14 години съм", substring = true))
        box.assertIsOff()
        shot("w39-yavora-05-consent")
        tap(text(R.string.yavora_consent_accept))
        waitFor("Отбележете, че приемате условията.")
        assertTrue(ai.sent.isEmpty())
        assertNull(consent().terms)
        shot("w39-yavora-06-consent-missing")
        tap("На поне 14 години съм")
        box.assertIsOn()
        assertFalse(shown("Отбележете, че приемате условията."))
        tap(text(R.string.yavora_consent_accept))
        waitFor("златен медал")
        assertEquals(YavoraRules.TERMS, consent().terms)
        assertEquals(1, ai.sent.size)
    }

    /**
     * Android спира процеса, докато човекът чете условията: след връщането разговорът го няма, но екранът е
     * възстановен — отметката за новото съгласие пак трябва да е празна.
     */
    @Test fun consentStartsUncheckedAfterAKilledProcess() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { Screen(ThemeMode.LIGHT, ThemePalette.YAVORETS, 1f) }
        waitForDescription(text(R.string.yavora_entry))
        enter()
        val box = isToggleable() and hasText("На поне 14 години съм", substring = true)
        ask(question)
        tap(text(R.string.yavora_ask_ai, "BgGPT"))
        tap("На поне 14 години съм")
        compose.onNode(box).assertIsOn()
        // Завъртане: същият разговор, отметката остава.
        restoration.emulateSavedInstanceStateRestore()
        waitFor("На поне 14 години съм")
        compose.onNode(box).assertIsOn()
        newProcess()
        restoration.emulateSavedInstanceStateRestore()
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag(YAVORA_LIST_TAG)).fetchSemanticsNodes().isNotEmpty() }
        until { container.yavora.ui.value.ready }
        assertTrue(container.yavora.ui.value.messages.isEmpty())
        ask(question)
        tap(text(R.string.yavora_ask_ai, "BgGPT"))
        compose.onNode(hasTestTag(YAVORA_LIST_TAG)).performScrollToNode(box)
        compose.onNode(box).assertIsOff()
        assertTrue(ai.sent.isEmpty())
    }

    @Test fun consentDarkAndDecline() {
        open(ThemeMode.DARK)
        ask(question)
        tap(text(R.string.yavora_ask_ai, "BgGPT"))
        waitFor("Ще отговори изкуствен интелект")
        shot("w39-yavora-07-consent-dark")
        tap(text(R.string.yavora_consent_terms))
        assertEquals(YavoraRules.TERMS_URL, assertNotNull(shadowOf(app).nextStartedActivity).dataString)
        tap(text(R.string.yavora_consent_decline))
        compose.waitUntil(5_000) { !shown("Ще отговори изкуствен интелект") }
        assertNull(consent().terms)
        assertTrue(ai.sent.isEmpty())
    }

    // ── Claude ────────────────────────────────────────────────────────────

    private val claudeSite = YavoraAiReply.Found(
        "Фолклорна група „Явор“ е създадена през 2021 г. и за пет години се превърна в едно от лицата на селото.\n\n" +
            "В началото групата участва главно в местни прояви. През 2026 г. тя вече пее на национални фестивали — във Водица и на „Песни в полите на Балкана“, откъдето се връща с медал.\n\n" +
            "Репертоарът ѝ остава верен на Габровския край, но включва и песни от другите фолклорни области.",
        YavoraOrigin.SITE,
        listOf(
            YavoraSource("Фолклорна група", "https://chyavorec.org/folklorna-grupa", "страница"),
            YavoraSource("С хоро и песен във Водица", "https://chyavorec.org/news/s-horo-i-pesen-vav-voditsa", "новина", "26 септември 2026 г."),
        ),
        YavoraEngine.CLAUDE,
    )
    private val claudeWeb = YavoraAiReply.Found(
        "Автобусите от Габрово за Яворец тръгват от централната автогара. Разписанието се сменя по празници.",
        YavoraOrigin.WEB, listOf(YavoraSource("Разписание на автобусите", "https://gabrovo.example/avtobusi", "gabrovo.example")), YavoraEngine.CLAUDE,
    )

    private fun claude(reply: YavoraAiReply, expected: String, name: String, mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        ai.claude = true
        runBlocking { container.settings.acceptYavoraTerms(YavoraRules.TERMS_CLAUDE) }
        ai.reply = reply
        open(mode, fontScale = fontScale)
        ask(question)
        waitFor(expected)
        shot(name)
        until { ai.sent.size == 1 }
        assertEquals(YavoraEngine.CLAUDE, ai.sent.single().engine)
    }

    private fun claudeConsent(name: String, mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        ai.claude = true
        ai.reply = claudeSite
        open(mode, fontScale = fontScale)
        ask(question)
        tap(text(R.string.yavora_ask_ai, "Claude"))
        waitFor("Ще отговори изкуствен интелект — Claude на Anthropic (САЩ).")
        shot(name)
    }

    @Test fun claudeGreetingAndOffer() {
        ai.claude = true
        open()
        waitFor("Попитай Claude")
        shot("w39-claude-01-greeting")
        ask(question)
        waitFor("Claude ще прочете новините и страниците на сайта, а ако отговорът не е там — Уикипедия и интернет.")
        shot("w39-claude-02-offer")
    }

    @Test fun claudeConsentAccepted() {
        claudeConsent("w39-claude-03-consent")
        listOf(R.string.yavora_consent_1_claude, R.string.yavora_consent_kept_claude, R.string.yavora_consent_2, R.string.yavora_consent_only_bggpt)
            .forEach { assertTrue(shown(text(it))) }
        tap(text(R.string.yavora_consent_accept))
        waitFor("Отбележете, че приемате условията.")
        assertTrue(ai.sent.isEmpty())
        tap("На поне 18 години съм")
        tap(text(R.string.yavora_consent_accept))
        waitFor("Фолклорна група „Явор“ е създадена")
        assertEquals(YavoraRules.TERMS_CLAUDE, consent().terms)
        assertFalse(consent().onlyBgGpt)
        assertEquals(YavoraEngine.CLAUDE, ai.sent.single().engine)
    }

    @Test fun claudeConsentDark() = claudeConsent("w39-claude-04-consent-dark", ThemeMode.DARK)

    @Test fun claudeConsentLargeFont() {
        claudeConsent("w39-claude-05-consent-font2", fontScale = 2f)
        tap(text(R.string.yavora_consent_only_bggpt))
        waitFor("На поне 14 години съм")
    }

    @Test fun onlyBgGptInsteadOfClaude() {
        claudeConsent("w39-claude-06-consent-again")
        ai.reply = site
        tap(text(R.string.yavora_consent_only_bggpt))
        waitFor("На поне 14 години съм")
        assertFalse(shown(text(R.string.yavora_consent_only_bggpt)))
        assertNull(consent().terms)
        shot("w39-claude-07-only-bggpt")
        tap("На поне 14 години съм")
        tap(text(R.string.yavora_consent_accept))
        waitFor("златен медал")
        assertEquals(YavoraRules.TERMS, consent().terms)
        assertTrue(consent().onlyBgGpt)
        assertEquals(YavoraEngine.BGGPT, ai.sent.single().engine)
        waitFor("BgGPT се включва сам")
    }

    @Test fun claudeAnswer() {
        claude(claudeSite, "Фолклорна група „Явор“ е създадена", "w39-claude-08-site")
        listOf("Изкуствен интелект · Claude", "Създадено от Claude на Anthropic по текстове от сайта. Може да съдържа грешки.", "Claude се включва сам").forEach { assertTrue(shown(it), it) }
        assertFalse(shown("BgGPT 4"))
    }

    @Test fun claudeAnswerDark() = claude(claudeSite, "Фолклорна група „Явор“ е създадена", "w39-claude-09-site-dark", ThemeMode.DARK)

    @Test fun claudeAnswerFromTheInternet() {
        claude(claudeWeb, "Автобусите от Габрово", "w39-claude-10-web")
        listOf(
            "На нашия сайт няма отговор. Това е намерено в интернет — проверете източника:",
            "Създадено от Claude на Anthropic по текстове от посочените страници. Може да съдържа грешки.",
        ).forEach { assertTrue(shown(it), it) }
        tap("Разписание на автобусите · gabrovo.example")
        assertEquals("https://gabrovo.example/avtobusi", assertNotNull(shadowOf(app).nextStartedActivity).dataString)
    }

    @Test fun claudeAnswerFromTheInternetDark() = claude(claudeWeb, "Автобусите от Габрово", "w39-claude-11-web-dark", ThemeMode.DARK)

    @Test fun claudeAnswerLargeFont() = claude(claudeWeb, "Автобусите от Габрово", "w39-claude-12-web-font2", fontScale = 2f)

    /** Claude не е достъпен: отговаря резервата и надписът го казва. */
    @Test fun theReserveIsNamed() {
        claude(site, "златен медал", "w39-claude-13-reserve")
        assertTrue(shown("Изкуствен интелект · BgGPT 4"))
    }

    @Test fun claudeSteps() {
        ai.claude = true
        runBlocking { container.settings.acceptYavoraTerms(YavoraRules.TERMS_CLAUDE) }
        ai.hold = true
        ai.reply = claudeSite
        open()
        ask(question)
        waitFor("Claude чете сайта…")
        compose.runOnUiThread { ai.step!!(YavoraStep.DEEP) }
        waitFor("Обмислям по-задълбочено…")
        shot("w39-claude-14-step-deep")
        compose.runOnUiThread { ai.step!!(YavoraStep.WEB) }
        waitFor("Търся в интернет…")
        ai.release()
        waitFor("Фолклорна група „Явор“ е създадена")
    }

    @Test fun claudeSettings() {
        ai.claude = true
        runBlocking { container.settings.acceptYavoraTerms(YavoraRules.TERMS_CLAUDE) }
        home()
        tab(R.string.tab_more)
        compose.onAllNodes(hasText(text(R.string.settings_title)) and hasClickAction()).onFirst().performScrollTo().performClick()
        waitFor(text(R.string.settings_yavora_withdraw_both))
        val withdraw = compose.onNode(hasText(text(R.string.settings_yavora_withdraw_both)) and hasClickAction())
        withdraw.performScrollTo()
        assertTrue(shown("Claude се включва сам"))
        shot("w39-claude-15-settings")
        withdraw.performClick()
        until { consent().terms == null }
    }

    // ── Стъпки ────────────────────────────────────────────────────────────

    private fun thinking(mode: ThemeMode, vararg names: Pair<YavoraStep, String>) {
        agree()
        ai.hold = true
        ai.reply = wiki
        open(mode)
        ask(question)
        val labels = mapOf(
            YavoraStep.SITE to "BgGPT чете сайта…", YavoraStep.WIKI to "Търся в Уикипедия…", YavoraStep.WRITE to "Пиша отговора…",
        )
        waitFor(labels.getValue(YavoraStep.SITE))
        names.forEach { (step, name) ->
            compose.runOnUiThread { ai.step!!(step) }
            val label = labels.getValue(step)
            waitFor(label)
            assertEquals(LiveRegionMode.Polite, compose.onNode(hasText(label)).fetchSemanticsNode().config.getOrNull(SemanticsProperties.LiveRegion))
            shot(name)
        }
        // Докато се отговаря, на мястото на „Изпрати“ е „Спри“.
        compose.onNode(hasContentDescription(text(R.string.action_send))).assertDoesNotExist()
        compose.onNode(hasContentDescription(text(R.string.yavora_stop))).assertIsEnabled()
        ai.release()
        waitFor("Никулден се отбелязва")
        assertFalse(shown("Пиша отговора…"))
        compose.onNode(hasContentDescription(text(R.string.yavora_stop))).assertDoesNotExist()
        compose.onNode(hasContentDescription(text(R.string.action_send))).assertIsNotEnabled()
    }

    /** „Спри“: питането се прекъсва, разговорът и недописаното остават, а въпросът може да се зададе пак. */
    @Test fun stopKeepsTheConversation() {
        agree()
        ai.hold = true
        ai.reply = site
        open()
        ask(question)
        waitFor("BgGPT чете сайта…")
        type("недописан въпрос")
        compose.onNode(hasContentDescription(text(R.string.yavora_stop))).performClick()
        until { !container.yavora.ui.value.busy }
        waitFor(text(R.string.yavora_offer_small))
        waitForDescription(text(R.string.yavora_you, question))
        assertFalse(shown("BgGPT чете сайта…"))
        assertTrue(shown("недописан въпрос"))
        ai.release()
        tap(text(R.string.yavora_ask_ai, "BgGPT"))
        waitFor("златен медал")
        assertEquals(2, ai.sent.size)
    }

    @Test fun thinkingSteps() = thinking(ThemeMode.LIGHT, YavoraStep.SITE to "w39-yavora-08-step-site", YavoraStep.WRITE to "w39-yavora-09-step-write")

    @Test fun thinkingStepsDark() = thinking(ThemeMode.DARK, YavoraStep.WIKI to "w39-yavora-10-step-wiki-dark")

    // ── Отговорите на BgGPT ───────────────────────────────────────────────

    private fun answered(reply: YavoraAiReply, expected: String, name: String, mode: ThemeMode = ThemeMode.LIGHT, palette: ThemePalette = ThemePalette.YAVORETS, fontScale: Float = 1f) {
        agree()
        ai.reply = reply
        open(mode, palette, fontScale)
        ask(question)
        waitFor(expected)
        shot(name)
    }

    @Test fun siteAnswer() {
        answered(site, "златен медал", "w39-yavora-11-site")
        listOf(
            "Изкуствен интелект · BgGPT 4", "Откъде е отговорът", "Създадено от BgGPT на INSAIT по текстове от сайта. Може да съдържа грешки.",
            "Златен медал за група „Явор“ · новина, 18 май 2026",
        ).forEach { assertTrue(shown(it), it) }
        assertFalse(shown("Уикипедия:"))
        // Превключвателят е под полето и се помни.
        val auto = compose.onNode(isToggleable() and hasText(text(R.string.yavora_auto, "BgGPT")))
        auto.assertIsOn()
        auto.performClick()
        until { !consent().auto }
        auto.assertIsOff()
    }

    @Test fun siteAnswerDark() = answered(site, "златен медал", "w39-yavora-12-site-dark", ThemeMode.DARK)

    @Test fun siteAnswerNightDark() = answered(site, "златен медал", "w39-yavora-13-site-night-dark", ThemeMode.DARK, ThemePalette.NIGHT)

    @Test fun siteAnswerLargeFont() {
        answered(site, "златен медал", "w39-yavora-14-site-font2", fontScale = 2f)
        tap("Златен медал за група")
    }

    @Test fun wikiAnswer() {
        answered(wiki, "Никулден се отбелязва", "w39-yavora-15-wiki")
        listOf(
            "Изкуствен интелект · BgGPT 4", "На нашия сайт няма отговор. Това е от Уикипедия:", "Откъде е отговорът",
            "Създадено от BgGPT на INSAIT по текстове от Уикипедия (CC BY-SA). Може да съдържа грешки.",
        ).forEach { assertTrue(shown(it), it) }
        tap("Никулден · Уикипедия")
        assertEquals("https://bg.wikipedia.org/wiki/%D0%9D%D0%B8%D0%BA%D1%83%D0%BB%D0%B4%D0%B5%D0%BD", assertNotNull(shadowOf(app).nextStartedActivity).dataString)
    }

    @Test fun wikiAnswerDark() = answered(wiki, "Никулден се отбелязва", "w39-yavora-16-wiki-dark", ThemeMode.DARK)

    @Test fun notFoundWithArticle() {
        answered(YavoraAiReply.NotFound("Васил Левски"), "Може да потърсите темата в Уикипедия:", "w39-yavora-17-not-found-article")
        tap("Васил Левски")
        assertEquals(
            "https://bg.wikipedia.org/w/index.php?search=%D0%92%D0%B0%D1%81%D0%B8%D0%BB%20%D0%9B%D0%B5%D0%B2%D1%81%D0%BA%D0%B8",
            assertNotNull(shadowOf(app).nextStartedActivity).dataString,
        )
    }

    @Test fun notFoundLeadsToTheContacts() {
        answered(YavoraAiReply.NotFound(null), "Най-добре попитайте читалището.", "w39-yavora-18-not-found-dark", ThemeMode.DARK)
        assertFalse(shown(text(R.string.yavora_report)), "няма нищо от модела за докладване")
        tap("Контакти и телефони")
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag(YAVORA_LIST_TAG)).fetchSemanticsNodes().isEmpty() }
    }

    @Test fun notFoundWithTheNearestPage() {
        val page = YavoraSource("С хоро и песен във Водица", "https://chyavorec.org/news/s-horo-i-pesen-vav-voditsa", "новина", "26 септември 2026 г.")
        answered(YavoraAiReply.NotFound("Водица", page), "Най-вероятно той е тук:", "w39-yavora-18b-not-found-near")
        assertTrue(shown("С хоро и песен във Водица · новина, 26 септември 2026 г."))
        assertFalse(shown("Контакти и телефони"))
        tap("Потърсете и в Уикипедия: Водица")
        assertEquals(
            "https://bg.wikipedia.org/w/index.php?search=%D0%92%D0%BE%D0%B4%D0%B8%D1%86%D0%B0",
            assertNotNull(shadowOf(app).nextStartedActivity).dataString,
        )
    }

    @Test fun serverErrorWithRetry() {
        answered(
            YavoraAiReply.Failed(YavoraAiReply.Reason.BUSY, "Твърде много въпроси наведнъж. Опитайте пак след минута."),
            "Твърде много въпроси наведнъж.", "w39-yavora-19-error",
        )
        // Без текст от сървъра — собственият за причината.
        ai.reply = YavoraAiReply.Failed(YavoraAiReply.Reason.SERVER, null)
        tap("Опитай пак")
        waitFor("Изкуственият интелект не отговаря в момента.")
        ai.reply = site
        tap("Опитай пак")
        waitFor("златен медал")
        assertFalse(shown("Твърде много въпроси"))
    }

    @Test fun offlineErrorDark() = answered(
        YavoraAiReply.Failed(YavoraAiReply.Reason.OFFLINE, null), "Няма връзка с изкуствения интелект. Опитайте пак след малко.", "w39-yavora-20-offline-dark", ThemeMode.DARK,
    )

    @Test fun personalDataIsStopped() {
        agree()
        open()
        ask("Телефонът ми е 0888 123 456, кога е репетицията?")
        tap(text(R.string.yavora_ask_ai, "BgGPT"))
        waitFor("Във въпроса има лични данни")
        assertFalse(shown("Опитай пак"))
        assertTrue(ai.sent.isEmpty())
        shot("w39-yavora-21-personal")
    }

    // ── TalkBack и появата ────────────────────────────────────────────────

    private fun answerRegion() = compose.onAllNodes(hasTestTag(YAVORA_ANSWER_TAG)).fetchSemanticsNodes().last().config

    /** Целият отговор е един възел с пълния текст още докато думите се появяват, и се обявява веднъж. */
    @Test fun answerIsAnnouncedOnceAndWhole() {
        agree()
        ai.hold = true
        ai.reply = wiki
        open()
        ask(question)
        waitFor("BgGPT чете сайта…")
        compose.mainClock.autoAdvance = false
        ai.release()
        compose.waitUntil(5_000) { compose.mainClock.advanceTimeByFrame(); shown("Никулден се отбелязва") }
        val texts = answerRegion()[SemanticsProperties.Text].map { it.text }
        assertEquals(listOf("Изкуствен интелект · BgGPT 4", "На нашия сайт няма отговор. Това е от Уикипедия:", wiki.answer), texts)
        assertEquals(LiveRegionMode.Polite, answerRegion().getOrNull(SemanticsProperties.LiveRegion))
        compose.mainClock.advanceTimeBy(500)
        val bmp = compose.captureScreen()
        File(outDir, "w39-yavora-22-words-appearing.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertTrue(container.yavora.ui.value.messages.last().let { (it as YavoraMessage.Ai).seen })
    }

    /** Завъртане и излизане: разговорът, недописаното и вървящото питане остават; отговорът не се обявява пак. */
    @Test fun rotationAndLeavingKeepTheConversation() {
        agree()
        ai.hold = true
        ai.reply = site
        val restoration = StateRestorationTester(compose)
        restoration.setContent { Screen(ThemeMode.LIGHT, ThemePalette.YAVORETS, 1f) }
        waitForDescription(text(R.string.yavora_entry))
        enter()
        ask(question)
        waitFor("BgGPT чете сайта…")
        type("недописан въпрос")
        restoration.emulateSavedInstanceStateRestore()
        waitFor("BgGPT чете сайта…")
        assertTrue(shown("недописан въпрос"))
        // Назад към „Начало“; отговорът идва, докато екранът не се вижда.
        compose.onNode(hasContentDescription(text(R.string.action_back))).performClick()
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag(YAVORA_LIST_TAG)).fetchSemanticsNodes().isEmpty() }
        ai.release()
        until { !container.yavora.ui.value.busy }
        enter()
        waitFor("златен медал")
        assertTrue(shown("недописан въпрос"))
        assertEquals(1, ai.sent.size)
        restoration.emulateSavedInstanceStateRestore()
        waitFor("златен медал")
        assertNull(answerRegion().getOrNull(SemanticsProperties.LiveRegion), "не се обявява втори път")
        // „Нов разговор“ чисти всичко.
        compose.onNode(hasText(text(R.string.yavora_new)) and hasClickAction()).performClick()
        compose.waitUntil(5_000) { !shown("златен медал") }
        assertFalse(shown("недописан въпрос"))
        waitFor(text(R.string.yavora_greeting_try))
        assertEquals("", container.yavora.draft)
        assertEquals(1, brain.forgotten)
    }

    @Test fun hardwareEnterSends() {
        open()
        type("здравей")
        compose.onNode(hasContentDescription(text(R.string.action_send))).assertIsEnabled()
        compose.onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Enter) }
        waitForDescription(text(R.string.yavora_you, "здравей"))
        assertEquals(listOf("здравей"), brain.asked.toList())
        assertEquals("", container.yavora.draft)
    }

    /** Отворена клавиатура (300 dp): полето е над нея, отговорът пак се вижда. */
    @Test fun keyboardOpen() {
        agree()
        ai.reply = site
        open()
        ask(question)
        waitFor("златен медал")
        val density = view.resources.displayMetrics.density
        val value = WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, (24 * density).roundToInt(), 0, 0))
            .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, (24 * density).roundToInt()))
            .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, (300 * density).roundToInt()))
            .setVisible(WindowInsetsCompat.Type.ime(), true)
            .build()
        compose.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(view, value) }
        compose.waitForIdle()
        val field = compose.onNode(hasSetTextAction())
        field.assertIsDisplayed()
        val bottom = field.fetchSemanticsNode().boundsInRoot.bottom / density
        assertTrue(bottom <= 891f - 300f, "полето е до $bottom dp")
        shot("w39-yavora-23-keyboard")
    }

    // ── Докладване ────────────────────────────────────────────────────────

    private fun openReport(mode: ThemeMode, name: String) {
        agree()
        ai.reply = site
        open(mode)
        ask(question)
        waitFor("златен медал")
        tap(text(R.string.yavora_report))
        waitFor("Какво не е наред с отговора?")
        assertTrue(shown("До читалището се изпращат само въпросът ви, отговорът"))
        assertTrue(reports.sent.isEmpty())
        shot(name)
    }

    private fun press(text: String) {
        compose.onAllNodes(hasText(text) and hasClickAction()).onLast().performScrollTo().performClick()
        compose.waitForIdle()
    }

    @Test fun reportIsSentFromTheApp() {
        openReport(ThemeMode.LIGHT, "w39-yavora-24-report")
        press("Обиден или вреден е")
        press(text(R.string.action_send))
        waitFor("Благодарим! Докладът е изпратен до читалището.")
        assertEquals(listOf(YavoraReport(YavoraReportReason.OFFENSIVE, question, site.answer, YavoraOrigin.SITE)), reports.sent.toList())
        shot("w39-yavora-25-report-thanks")
        press(text(R.string.yavora_report_close))
        waitFor(text(R.string.yavora_reported))
        assertFalse(shown(text(R.string.yavora_report)))
    }

    @Test fun reportOfflineThenByMail() {
        reports.result = YavoraReportResult.OFFLINE
        openReport(ThemeMode.DARK, "w39-yavora-26-report-dark")
        press(text(R.string.action_send))
        waitFor("Няма връзка. Докладът не е изпратен.")
        reports.result = YavoraReportResult.UNAVAILABLE
        press(text(R.string.yavora_ai_retry))
        waitFor("Може да го изпратите с имейл до читалището")
        shot("w39-yavora-27-report-by-mail-dark")
        press(text(R.string.yavora_report_email))
        val mail = assertNotNull(shadowOf(app).nextStartedActivity)
        assertEquals(Intent.ACTION_SENDTO, mail.action)
        assertEquals("chitalishte_yavorec@abv.bg", mail.getStringArrayExtra(Intent.EXTRA_EMAIL)?.single())
        val body = mail.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        listOf("Грешен е", question, site.answer).forEach { assertTrue(it in body, body) }
        compose.waitUntil(5_000) { !shown("Какво не е наред с отговора?") }
        assertTrue(shown(text(R.string.yavora_report)), "писмото може и да не е изпратено — отговорът не е отбелязан")
    }

    // ── Собствените отговори ──────────────────────────────────────────────

    private fun local(q: String, expected: String, name: String, mode: ThemeMode = ThemeMode.LIGHT) {
        open(mode)
        ask(q)
        waitFor(expected)
        shot(name)
    }

    @Test fun localEvents() {
        local("какво има този уикенд", "Този уикенд има 2 прояви:", "w39-yavora-28-events")
        assertTrue(shown(text(R.string.yavora_offer_small)))
        tap("Източник: Културен календар")
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag(YAVORA_LIST_TAG)).fetchSemanticsNodes().isEmpty() }
    }

    @Test fun localNoEventsDark() {
        local("какво има през февруари", "няма обявени прояви. Най-близките предстоящи:", "w39-yavora-29-no-events-dark", ThemeMode.DARK)
        assertTrue(shown("следващия месец"))
    }

    @Test fun localBooks() {
        local("детски книги", "Детски книги в каталога: 214 заглавия, 260 екземпляра, от тях 231 налични.", "w39-yavora-30-books")
        tap("Ян Бибиян")
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag(YAVORA_LIST_TAG)).fetchSemanticsNodes().isEmpty() }
    }

    @Test fun onlyAvailableBooksDoNotRepeatTheCount() {
        local("само наличните детски книги", "Детски книги, само наличните в каталога: 95 заглавия, 400 екземпляра.", "w39-yavora-30b-books-available")
        assertFalse(shown("от тях"))
    }

    /** „Покажи всички“ при книги по вид — каталогът със същия отдел. */
    @Test fun allBooksOpenTheFilteredCatalogue() {
        open()
        ask("детски книги")
        tap("Покажи всички (214)")
        compose.waitUntil(15_000) { compose.onAllNodes(hasText("Каталог") and isSelectable()).fetchSemanticsNodes().isNotEmpty() }
        waitFor("за деца")
    }

    @Test fun localBooksDark() = local("детски книги", "Детски книги в каталога", "w39-yavora-31-books-dark", ThemeMode.DARK)

    @Test fun localNear() {
        local("Кой ръководи клуба за народни танци?", "Най-близкото до въпроса, което намерих на сайта:", "w39-yavora-32-near")
        assertTrue(shown("новина · 18 май 2026"))
    }

    @Test fun localNearDark() = local("Кой ръководи клуба за народни танци?", "Най-близкото до въпроса", "w39-yavora-33-near-dark", ThemeMode.DARK)

    @Test fun localQuick() {
        local("Кога работи библиотеката днес?", "Понеделник – петък: 08:00 – 12:00 ч.", "w39-yavora-34-quick")
        assertTrue(shown("Източник: Библиотека"))
    }

    @Test fun localResultsOpenTheSearch() {
        local("яворец", "Намерих 12 книги и 34 материала от сайта за „яворец“.", "w39-yavora-35-results")
        tap("Покажи всички (46)")
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag(YAVORA_LIST_TAG)).fetchSemanticsNodes().isEmpty() }
        val field = compose.onNode(hasSetTextAction())
        field.assertIsDisplayed()
        field.assert(hasText("яворец"))
        // Въпросът от разговора не се записва на телефона…
        field.performImeAction()
        compose.waitForIdle()
        assertEquals(emptyList(), runBlocking { container.settings.recentSearches.first() })
        // …а търсеното тук — да.
        field.performTextReplacement("Левски")
        field.performImeAction()
        until { runBlocking { container.settings.recentSearches.first() } == listOf("Левски") }
    }

    /** Данните от сайта още ги няма — казва се точно това и същият въпрос се пита пак с едно докосване. */
    @Test fun missingDataCanBeRetried() {
        local("има ли устав", text(R.string.yavora_no_data), "w39-yavora-44-no-data")
        tap(text(R.string.action_retry))
        until { brain.asked.toList() == listOf("има ли устав", "има ли устав") }
    }

    /** При отваряне се пита и сайтът: ЯВОРА отговаря от запазеното и без това новото не стига до нея. */
    @Test fun openingRefreshesWhatItAnswersFrom() {
        home()
        compose.waitForIdle()
        assertEquals(0, backend.count("/javora/quick-answers.json"))
        enter()
        until { backend.count("/javora/quick-answers.json") == 1 }
    }

    /** Разговорът е отворен през полунощ или приложението се връща след дни: вчерашното „е“ става „беше“. */
    @Test fun answersFollowTheDate() {
        open()
        ask("кога е Коледа")
        waitFor("Коледа — 25 декември 2026")
        clock.advanceSeconds(3 * 24 * 3_600)
        val scenario = ((compose as AndroidComposeTestRule<*, *>).activityRule as ActivityScenarioRule<*>).scenario
        scenario.moveToState(Lifecycle.State.STARTED)
        scenario.moveToState(Lifecycle.State.RESUMED)
        waitFor("Коледа беше")
    }

    @Test fun showAllOpensTheSearchByItself() {
        open()
        type("покажи всички")
        compose.onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Enter) }
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag(YAVORA_LIST_TAG)).fetchSemanticsNodes().isEmpty() }
        compose.waitUntil(10_000) { compose.onAllNodes(hasSetTextAction() and hasText("Под игото")).fetchSemanticsNodes().isNotEmpty() }
        // „Назад“ — пак в разговора, без търсенето да се отвори отново.
        compose.onNode(hasContentDescription(text(R.string.action_back))).performClick()
        waitFor("са в търсенето.")
        compose.onNode(hasTestTag(YAVORA_LIST_TAG)).assertIsDisplayed()
    }

    @Test fun hintsAsk() {
        open()
        tap("какво можеш")
        waitFor("Не съм изкуствен интелект")
        shot("w39-yavora-36-help")
    }

    // ── Таблет, шрифт, английски ──────────────────────────────────────────

    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun tablet() = answered(site, "златен медал", "w39-yavora-37-tablet")

    @Test fun consentLargeFontDark() {
        open(ThemeMode.DARK, fontScale = 2f)
        ask(question)
        tap(text(R.string.yavora_ask_ai, "BgGPT"))
        waitFor("Ще отговори изкуствен интелект")
        shot("w39-yavora-38-consent-font2-dark")
        tap("На поне 14 години съм")
        tap(text(R.string.yavora_consent_accept))
        until { ai.sent.size == 1 }
    }

    @Config(qualifiers = "en-w411dp-h891dp-xhdpi")
    @Test fun english() {
        open()
        waitFor("YAVORA understands questions in Bulgarian")
        shot("w39-yavora-39-greeting-en")
        agree()
        ai.reply = wiki
        ask(question)
        waitFor("There is no answer on our website. This is from Wikipedia:")
        listOf(
            "Artificial intelligence · BgGPT 4", "Where the answer comes from",
            "Created by INSAIT’s BgGPT from Wikipedia texts (CC BY-SA). It may contain mistakes.", "Report this answer",
        ).forEach { assertTrue(shown(it), it) }
        shot("w39-yavora-40-wiki-en")
        ai.reply = site
        ask("Още нещо за групата?")
        waitFor("Created by INSAIT’s BgGPT from texts on the website. It may contain mistakes.")
    }

    // ── Входовете ─────────────────────────────────────────────────────────

    private fun homeEntry(mode: ThemeMode, name: String) {
        home(mode)
        waitFor(text(R.string.tab_catalog))
        shot(name)
    }

    @Test fun homeEntryLight() = homeEntry(ThemeMode.LIGHT, "w39-yavora-41-home-entry")

    @Test fun homeEntryDark() = homeEntry(ThemeMode.DARK, "w39-yavora-42-home-entry-dark")

    /** От търсенето на „Начало“: празното поле води към разговора, а написаното — направо я пита. */
    @Test fun searchEntry() {
        home()
        compose.onAllNodes(hasSetTextAction()).onFirst().performClick()
        compose.waitUntil(10_000) { compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size >= 2 }
        waitFor("Помощникът на читалището отговаря на въпроси")
        shot("w39-yavora-43-search-entry")
        compose.onAllNodes(hasSetTextAction()).onLast().performTextInput("Белият дома")
        waitFor("Попитай ЯВОРА: „Белият дома“")
        waitFor("Николай Симеонов")
        shot("w39-yavora-44-search-results-entry")
        compose.onNode(hasText("Попитай ЯВОРА: „Белият дома“") and hasClickAction()).performClick()
        waitForDescription("Вие: Белият дома")
        assertEquals(listOf("Белият дома"), brain.asked.toList())
        assertTrue(ai.sent.isEmpty())
        assertFalse("Белият дома" in runBlocking { container.settings.recentSearches.first() }, "въпросът не се записва на диска")
    }

    private fun tab(label: Int) {
        val m = hasText(text(label)) and isSelectable()
        compose.waitUntil(10_000) { compose.onAllNodes(m).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(m).onFirst().performClick()
        compose.waitForIdle()
    }

    @Test fun moreEntry() {
        home()
        tab(R.string.tab_more)
        waitFor("Помощникът на читалището отговаря на въпроси")
        shot("w39-yavora-45-more-entry")
        compose.onNode(hasText("Попитай ЯВОРА") and hasClickAction()).performClick()
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag(YAVORA_LIST_TAG)).fetchSemanticsNodes().isNotEmpty() }
    }

    /** Настройки › Поверителност: превключвателят и оттеглянето — само след дадено съгласие. */
    @Test fun settings() {
        agree()
        home()
        tab(R.string.tab_more)
        compose.onAllNodes(hasText(text(R.string.settings_title)) and hasClickAction()).onFirst().performScrollTo().performClick()
        waitFor(text(R.string.settings_yavora_withdraw))
        val auto = compose.onNode(hasText(text(R.string.yavora_auto, "BgGPT")) and hasClickAction())
        auto.performScrollTo().performClick()
        until { !consent().auto }
        val withdraw = compose.onNode(hasText(text(R.string.settings_yavora_withdraw)) and hasClickAction())
        withdraw.performScrollTo()
        shot("w39-yavora-46-settings")
        withdraw.performClick()
        waitFor(text(R.string.settings_yavora_withdrawn))
        until { consent().terms == null }
        compose.waitUntil(5_000) { compose.onAllNodes(hasText(text(R.string.settings_yavora_withdraw))).fetchSemanticsNodes().isEmpty() }
    }
}
