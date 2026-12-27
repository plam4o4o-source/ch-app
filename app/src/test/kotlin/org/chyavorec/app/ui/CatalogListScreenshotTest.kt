package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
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
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.chyavorec.domain.model.CatalogBook
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.assertTrue
import kotlin.test.assertEquals
import org.chyavorec.app.ui.screens.catalog.controlsFit
import org.chyavorec.app.ui.screens.catalog.ControlsFit
import androidx.compose.ui.test.SemanticsMatcher
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.io.File
import java.time.Instant

/**
 * Вълна 31 „catalog“ — списъкът на „Каталог“: бутоните с думи под търсенето (подредба, „Филтри“ с
 * броя, „Полица“; полетата — само докато се пише), азбучният показалец (балончето с буквата и
 * скокът до нея), знакът на малките корици и заглавията с няколко екземпляра като един ред.
 * Примерният каталог + ~50 истински заглавия от българската литература (някои в няколко
 * екземпляра) — над прага на показалеца. Снимки `w31-*` в app/build/reports/screenshots/.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class CatalogListScreenshotTest {
    // Ефектите — по обичайния ред (не UnconfinedTestDispatcher): скокът на показалеца превърта списъка
    // от ефект, а незабавно продължен ефект би превъртал по средата на измерването на кадъра.
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    /** Заглавие, автор, година, екземпляри, от тях на рафта. */
    private class Extra(val title: String, val author: String, val year: String, val copies: Int, val onShelf: Int)

    private val extras = listOf(
        Extra("Под игото", "Вазов, Иван", "1894", 6, 4),
        Extra("Козият рог", "Хайтов, Николай", "1967", 3, 2),
        Extra("Крадецът на праскови", "Станев, Емилиян", "1948", 2, 1),
        Extra("Крали Марко", "", "1967", 1, 1),
        Extra("Тютюн", "Димов, Димитър", "1951", 2, 0),
        Extra("Осъдени души", "Димов, Димитър", "1945", 1, 1),
        Extra("Железният светилник", "Талев, Димитър", "1952", 3, 3),
        Extra("Илинден", "Талев, Димитър", "1953", 1, 1),
        Extra("Преспанските камбани", "Талев, Димитър", "1954", 1, 0),
        Extra("Гласовете ви чувам", "Талев, Димитър", "1966", 1, 1),
        Extra("Време разделно", "Дончев, Антон", "1964", 2, 1),
        Extra("Бай Ганьо", "Константинов, Алеко", "1895", 4, 2),
        Extra("До Чикаго и назад", "Константинов, Алеко", "1894", 1, 1),
        Extra("Гераците", "Елин Пелин", "1911", 1, 1),
        Extra("Земя", "Елин Пелин", "1922", 1, 1),
        Extra("Ян Бибиян", "Елин Пелин", "1933", 2, 2),
        Extra("Старопланински легенди", "Йовков, Йордан", "1927", 2, 2),
        Extra("Жетварят", "Йовков, Йордан", "1920", 1, 1),
        Extra("Албена", "Йовков, Йордан", "1930", 1, 0),
        Extra("Боряна", "Йовков, Йордан", "1932", 1, 1),
        Extra("Чичовци", "Вазов, Иван", "1885", 1, 0),
        Extra("Немили-недраги", "Вазов, Иван", "1883", 1, 1),
        Extra("Нова земя", "Вазов, Иван", "1896", 1, 1),
        Extra("Хъшове", "Вазов, Иван", "1886", 1, 1),
        Extra("Епопея на забравените", "Вазов, Иван", "1884", 1, 1),
        Extra("Лавина", "Димитрова, Блага", "1971", 1, 1),
        Extra("Песен за човека", "Вапцаров, Никола", "1940", 2, 1),
        Extra("Приказка за стълбата", "Смирненски, Христо", "1923", 1, 1),
        Extra("Зимни вечери", "Смирненски, Христо", "1922", 1, 1),
        Extra("Ние, врабчетата", "Радичков, Йордан", "1968", 2, 2),
        Extra("Антихрист", "Станев, Емилиян", "1970", 1, 1),
        Extra("Иван Кондарев", "Станев, Емилиян", "1958", 1, 1),
        Extra("Майстори", "Стоянов, Рачо", "1927", 1, 1),
        Extra("Нощем с белите коне", "Вежинов, Павел", "1975", 1, 1),
        Extra("Подир сенките на облаците", "Яворов, Пейо", "1910", 1, 1),
        Extra("Шибил", "Йовков, Йордан", "1920", 1, 1),
        Extra("Самодива", "Йовков, Йордан", "1925", 1, 1),
        Extra("Разкази", "Чудомир", "1935", 1, 1),
        Extra("Уроци по летене", "Петров, Валери", "1980", 1, 1),
        Extra("Фенерът", "Петров, Валери", "1974", 1, 1),
        Extra("Цветята на злото", "Бодлер, Шарл", "1857", 1, 0),
        Extra("Юнашки песни", "", "1960", 1, 1),
        Extra("Ябълката", "Вежинов, Павел", "1980", 1, 1),
        Extra("Луди години", "Стефанова, Емилия", "1995", 1, 1),
        Extra("Мамино детенце", "Каравелов, Любен", "1875", 1, 1),
        Extra("България в стари гравюри", "", "1980", 1, 1),
        Extra("Есенни листа", "Попов, Илия", "1990", 1, 1),
        Extra("Оркестър без име", "Вълчев, Нико", "1982", 1, 1),
    )

    /** Примерният каталог с добавените заглавия (по един запис на екземпляр). */
    private val catalogJson: String by lazy {
        val sample = Json.parseToJsonElement(TestResources.text("katalog-sample.json")).jsonObject
        var inv = 500_000L
        val items = extras.flatMap { e ->
            (0 until e.copies).map { i ->
                JsonObject(
                    mapOf(
                        "inv" to JsonPrimitive(inv++), "a" to JsonPrimitive(e.author), "t" to JsonPrimitive(e.title),
                        "y" to JsonPrimitive(e.year), "v" to JsonPrimitive("книга"), "l" to JsonPrimitive("български"),
                        "u" to JsonPrimitive("886.7"), "o" to JsonPrimitive("за възрастни"), "g" to JsonPrimitive("ЦБ/886.7"),
                        "av" to JsonPrimitive(if (i < e.onShelf) 1 else 0), "d" to JsonPrimitive("2019-0${1 + i % 9}-1${i % 9}"),
                    ),
                )
            }
        }
        JsonObject(sample + ("items" to JsonArray(sample.getValue("items").jsonArray + items))).toString()
    }

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "/data/news.json" -> MockResponse().setBody(TestResources.text("site-news.json"))
                "/rss.xml" -> MockResponse().setBody(TestResources.text("site-rss.xml"))
                "/javora/index.json" -> MockResponse().setBody(TestResources.text("site-index.json"))
                "/katalog.json" -> MockResponse().setBody(catalogJson)
                "/data/app-messages.json" -> MockResponse().setBody("[]")
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
    }

    @After fun stop() = server.shutdown()

    @Composable
    private fun FontScale(scale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = scale), content = content)
    }

    private fun launch(mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        val cm = ApplicationProvider.getApplicationContext<Application>().getSystemService(ConnectivityManager::class.java)
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
        val base = server.url("/").toString().trimEnd('/')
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
                    ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(null), showIntro = false)
                }
            }
        }
    }

    private fun waitFor(text: String) {
        try {
            compose.waitUntil(20_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }
        } catch (e: Throwable) {
            // Какво има на екрана — в дневника на теста (иначе грешката казва само „не дочака“).
            System.err.println("W31 „$text“ не се появи. Текстове на екрана:\n" + screenTexts().joinToString("\n"))
            throw e
        }
    }

    private fun screenTexts(): List<String> = compose.onAllNodes(hasText("", substring = true), useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { n -> n.config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { it.text } }

    private fun waitForDescription(text: String) =
        compose.waitUntil(20_000) { compose.onAllNodes(hasContentDescription(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun shown(text: String) {
        compose.waitForIdle()
        val nodes = compose.onAllNodes(hasText(text, substring = true))
        val count = nodes.fetchSemanticsNodes().size
        val visible = (0 until count).any { runCatching { nodes[it].assertIsDisplayed() }.isSuccess }
        if (!visible) throw AssertionError("„$text“ не се вижда на екрана ($count съвпадения)")
    }

    private fun openCatalog() {
        val tab = hasText("Каталог") and isSelectable()
        compose.waitUntil(10_000) { compose.onAllNodes(tab).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(tab).onFirst().performClick()
        waitFor("екземпляра")
        waitForDescription("Азбучен показалец")
    }

    private fun shot(name: String, settle: Boolean = true) {
        if (settle) {
            compose.waitForIdle()
            compose.mainClock.advanceTimeBy(1_500)
        }
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private val titles = 26 + 48
    private val copies = 60 + extras.sumOf { it.copies }

    /** Бутоните с думи, броят по заглавия, показалецът, знаците на кориците и редовете с екземпляри. */
    private fun catalogList(mode: ThemeMode, name: String) {
        launch(mode)
        openCatalog()
        shown("$titles резултата  ·  $copies екземпляра")
        shown("Най-подходящи")
        shown("Филтри")
        shown("Полица")
        shown("Изненадай ме")
        // Полетата за търсене — само докато се пише.
        if (compose.onAllNodes(hasText("Заглавие") and isSelectable()).fetchSemanticsNodes().isNotEmpty()) {
            throw AssertionError("полетата не се показват без текст")
        }
        shot(name)
    }

    @Test fun listLight() = catalogList(ThemeMode.LIGHT, "w31-katalog-butoni-light")

    @Test fun listDark() = catalogList(ThemeMode.DARK, "w31-katalog-butoni-dark")

    /** Границите на възел в dp (спрямо корена). */
    private fun boundsDp(matcher: SemanticsMatcher): androidx.compose.ui.geometry.Rect {
        val node = compose.onAllNodes(matcher).onFirst().fetchSemanticsNode()
        val d = node.layoutInfo.density.density
        val r = node.boundsInRoot
        return androidx.compose.ui.geometry.Rect(r.left / d, r.top / d, r.right / d, r.bottom / d)
    }

    private val shelfChip = hasText("Полица") and hasClickAction()

    /** „Полица“ — изцяло на екрана, с поле поне 16 dp отдясно (без превъртане на реда). */
    private fun assertShelfChipHasEndMargin() {
        val chip = boundsDp(shelfChip)
        val width = compose.onRoot().fetchSemanticsNode().let { it.boundsInRoot.width / it.layoutInfo.density.density }
        assertTrue(chip.right <= width - 15.5f, "„Полица“ стига до ${chip.right} от $width dp (поле ${width - chip.right} dp)")
        assertTrue(chip.left > boundsDp(hasText("Филтри") and hasClickAction()).right, "„Полица“ е след „Филтри“")
    }

    /**
     * Емулаторът (1080 px, 420 dpi, шрифт 1,0; w30f50_36x/shots/tour/fn/c-01-list.jpg): „Полица“ стигаше
     * до ръба на екрана — трите бутона не се събираха (редът се превърташе). Сега се събират на 411 dp
     * с поле 16 dp отдясно — и с най-дългите обичайни подредби („Нови постъпления“).
     */
    @Config(qualifiers = "bg-w411dp-h914dp-420dpi")
    @Test fun controlsFitAt411dp() {
        launch()
        openCatalog()
        shown("Най-подходящи")
        assertShelfChipHasEndMargin()
        compose.assertNoMidWordBreak("Най-подходящи", maxLines = 1)
        shot("w31-fix-katalog-butoni-420dpi")
        compose.onAllNodes(hasContentDescription("Подреждане: Най-подходящи")).onFirst().performClick()
        waitFor("Нови постъпления")
        compose.onAllNodes(hasText("Нови постъпления") and hasClickAction()).onFirst().performClick()
        compose.waitUntil(10_000) { compose.onAllNodes(hasContentDescription("Подреждане: Нови постъпления")).fetchSemanticsNodes().isNotEmpty() }
        assertShelfChipHasEndMargin()
        // Целият надпис — без „…“.
        compose.assertNoMidWordBreak("Нови постъпления", maxLines = 1)
        shot("w31-fix-katalog-butoni-420dpi-novi")
    }

    /** Подредбата на реда: първо отпадат иконките, после „▾“, после надписът малко се скъсява, накрая — превъртане. */
    @Test fun controlsFitDropsDecorativeIconsFirst() {
        // Ширините на надписите (Sofia Sans Bold 15 sp): „Най-подходящи“ ~116, „Нови постъпления“ ~133,
        // „Година (стари първо)“ ~154, „Филтри“ ~55, „Полица“ ~54 dp.
        val full = ControlsFit(shelfIcon = true, filtersIcon = true, scroll = false)
        val compact = ControlsFit(shelfIcon = false, filtersIcon = false, scroll = false, gap = 6.dp)
        assertEquals(full, controlsFit(480.dp, 116.dp, 55.dp, 54.dp, null))
        assertEquals(full.copy(shelfIcon = false), controlsFit(411.dp, 116.dp, 55.dp, 54.dp, null))
        assertEquals(compact, controlsFit(411.dp, 133.dp, 55.dp, 54.dp, null))
        assertEquals(compact.copy(sortArrow = false), controlsFit(411.dp, 154.dp, 55.dp, 54.dp, null))
        // Още по-дълъг надпис — със стрелката, леко скъсен („…“), без превъртане.
        assertEquals(compact, controlsFit(411.dp, 165.dp, 55.dp, 54.dp, null))
        // Двоен шрифт — превъртане, с иконките.
        assertEquals(full.copy(scroll = true), controlsFit(411.dp, 232.dp, 110.dp, 108.dp, null))
        // Числото на избраните филтри взима място.
        assertEquals(compact, controlsFit(411.dp, 116.dp, 55.dp, 54.dp, 16.dp))
    }

    /** Едър шрифт (2×): бутоните са на един ред, който се превърта настрани; „Изненадай ме“ е само иконка. */
    @Test fun listLargeFont() {
        launch(fontScale = 2f)
        openCatalog()
        shown("Най-подходящи")
        shot("w31-katalog-butoni-large")
    }

    /** Менюто на подредбата от бутона „Най-подходящи ▾“. */
    @Test fun sortMenu() {
        launch()
        openCatalog()
        compose.onAllNodes(hasContentDescription("Подреждане: Най-подходящи")).onFirst().performClick()
        waitFor("Автор (А–Я)")
        shot("w31-katalog-butoni-sort")
    }

    /** „Филтри“ с броя на избраните; с филтър — показалецът остава (по заглавие, без текст). */
    @Test fun filterCount() {
        launch()
        openCatalog()
        compose.onAllNodes(hasText("Филтри") and hasClickAction()).onFirst().performClick()
        waitFor("Само налични")
        compose.onAllNodes(hasText("Само налични")).onFirst().performClick()
        compose.waitForIdle()
        // Бутонът е в края на листа — първо до него, после затваряне; снимката — без листа.
        compose.onAllNodes(hasText("Покажи", substring = true) and hasClickAction()).onFirst().performScrollTo().performClick()
        compose.waitUntil(10_000) { compose.onAllNodes(hasText("Само налични")).fetchSemanticsNodes().isEmpty() }
        waitForDescription("Филтри: 1 избран")
        // Новото търсене (само наличните) е приключило — броят е друг (търсенето е с debounce в реално време).
        compose.waitUntil(20_000) {
            compose.onAllNodes(hasText("$copies екземпляра", substring = true)).fetchSemanticsNodes().isEmpty() &&
                compose.onAllNodes(hasText("резултата", substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
        shot("w31-katalog-butoni-filters")
    }

    /** Докато се пише: полетата (Всички / Заглавие / Автор…) и заглавията с много екземпляри като един ред. */
    private fun copiesRows(mode: ThemeMode, name: String) {
        launch(mode)
        openCatalog()
        compose.onAllNodes(hasSetTextAction()).onFirst().performTextInput("Белият")
        waitFor("7 екземпляра · 5 на рафта")
        shown("Заглавие")
        shown("6 екземпляра · 6 на рафта")
        shot(name)
    }

    @Test fun copiesLight() = copiesRows(ThemeMode.LIGHT, "w31-ekzemplyari-light")

    @Test fun copiesDark() = copiesRows(ThemeMode.DARK, "w31-ekzemplyari-dark")

    /** Редът на заглавие отваря книгата (инв. № на показания екземпляр) — там са всичките му екземпляри. */
    @Test fun copiesOpenTheBook() {
        launch()
        openCatalog()
        compose.onAllNodes(hasSetTextAction()).onFirst().performTextInput("Козият рог")
        System.err.println("W31 copiesOpenTheBook: въведено")
        waitFor("Хайтов, Николай")
        waitFor("3 екземпляра · 2 на рафта")
        // Редът (с автора), не предложението „Козият рог“ под полето.
        compose.onAllNodes(hasText("Хайтов, Николай") and hasClickAction()).onFirst().performClick()
        waitFor("Сигнатура")
        shot("w31-ekzemplyari-book")
    }

    /** Показалецът при докосване: балончето с буквата до пръста, отбелязаната буква в колоната. */
    private fun scrubberBubble(mode: ThemeMode, name: String) {
        launch(mode)
        openCatalog()
        compose.waitForIdle()
        val scrubber = compose.onAllNodes(hasContentDescription("Азбучен показалец")).onFirst()
        // „К“ е 12-ата от 29 букви („#“ и азбуката без Ъ и Ь): пръстът е на нея — балончето с „К“.
        scrubber.performTouchInput { down(Offset(centerX, top + height * (11.5f / 29f))) }
        System.err.println("W31 scrubber: докоснат")
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(400)
        compose.waitForIdle()
        waitFor("Козият рог")
        shot(name, settle = false)
        scrubber.performTouchInput { up() }
    }

    @Test fun scrubberLight() = scrubberBubble(ThemeMode.LIGHT, "w31-azbuka-light")

    @Test fun scrubberDark() = scrubberBubble(ThemeMode.DARK, "w31-azbuka-dark")

    /** Докосване на „Я“ — последната буква, далеч след първите 40 заглавия: списъкът се дочита до нея. */
    @Test fun scrubberJumpsFarAhead() {
        launch()
        openCatalog()
        val scrubber = compose.onAllNodes(hasContentDescription("Азбучен показалец")).onFirst()
        // Като TalkBack (плъзгачът): последната буква — „Я“.
        val range = scrubber.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].range
        System.err.println("W31 scrubberJumpsFarAhead: $range")
        scrubber.performSemanticsAction(SemanticsActions.SetProgress) { it(range.endInclusive) }
        System.err.println("W31 scrubberJumpsFarAhead: преместен")
        waitFor("Ябълката")
        shown("Ябълката")
        shot("w31-azbuka-ya")
    }

    @Test fun scrubberLargeFont() {
        launch(fontScale = 2f)
        openCatalog()
        shot("w31-azbuka-large")
    }

    /** Малките корици (50 dp) — знак: буква/число и шевица; пълните (124 dp) — непроменени. */
    private fun covers(mode: ThemeMode, name: String) {
        val books = listOf(
            CatalogBook(1, "Джиан, Филип", "\"Ох...\"", udc = "8"),
            CatalogBook(2, "Гарфилд, Джудит и др.", "12 -те вятъра", udc = "8"),
            CatalogBook(3, "Райдър, Майкъл", "66 градуса Северна ширина", udc = "9"),
            CatalogBook(4, "Тойн, Саймън", "Sanktus", udc = "8"),
            CatalogBook(5, "Хайтов, Николай", "Козият рог", udc = "886.7"),
            CatalogBook(6, "Юредж, Рафи", "Tour de Армения : Една обиколка на Армения с велосипед", udc = "91"),
        )
        compose.setContent {
            ChitalishteTheme(mode = mode) {
                Column(Modifier.background(MaterialTheme.colorScheme.background).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("50 dp — знак", color = MaterialTheme.colorScheme.onBackground)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                        books.forEach { BookCover(it, width = 50.dp, showStatusDot = false, decorative = true) }
                    }
                    Text("124 dp — без промяна", color = MaterialTheme.colorScheme.onBackground)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        books.take(3).forEach { BookCover(it, width = 112.dp, showStatusDot = false, decorative = true) }
                    }
                }
            }
        }
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun coversLight() = covers(ThemeMode.LIGHT, "w31-koritsi-light")

    @Test fun coversDark() = covers(ThemeMode.DARK, "w31-koritsi-dark")

    /** Таблет: списъкът с бутоните и показалеца в левия панел. */
    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun tablet() {
        launch()
        openCatalog()
        shot("w31-katalog-tablet")
    }
}
