package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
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
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.io.File
import java.time.Instant
import kotlin.math.roundToInt

/**
 * Вълна 42 „nav“: общото за тестовете на каталога на два панела и на скриващата се долна лента —
 * истинският ChitalishteRoot върху тестов сървър, с дълъг каталог (примерният + истински заглавия).
 */
abstract class W42NavTestBase {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    protected val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    /** Заглавие и автор — по един екземпляр (някои автори — с няколко книги, за „От същия автор“). */
    private val extras = listOf(
        "Под игото" to "Вазов, Иван", "Чичовци" to "Вазов, Иван", "Немили-недраги" to "Вазов, Иван", "Хъшове" to "Вазов, Иван",
        "Козият рог" to "Хайтов, Николай", "Крадецът на праскови" to "Станев, Емилиян", "Антихрист" to "Станев, Емилиян",
        "Иван Кондарев" to "Станев, Емилиян", "Тютюн" to "Димов, Димитър", "Осъдени души" to "Димов, Димитър",
        "Железният светилник" to "Талев, Димитър", "Илинден" to "Талев, Димитър", "Преспанските камбани" to "Талев, Димитър",
        "Време разделно" to "Дончев, Антон", "Бай Ганьо" to "Константинов, Алеко", "До Чикаго и назад" to "Константинов, Алеко",
        "Гераците" to "Елин Пелин", "Земя" to "Елин Пелин", "Ян Бибиян" to "Елин Пелин", "Старопланински легенди" to "Йовков, Йордан",
        "Жетварят" to "Йовков, Йордан", "Албена" to "Йовков, Йордан", "Боряна" to "Йовков, Йордан", "Лавина" to "Димитрова, Блага",
        "Песен за човека" to "Вапцаров, Никола", "Приказка за стълбата" to "Смирненски, Христо", "Зимни вечери" to "Смирненски, Христо",
        "Ние, врабчетата" to "Радичков, Йордан", "Майстори" to "Стоянов, Рачо", "Нощем с белите коне" to "Вежинов, Павел",
        "Подир сенките на облаците" to "Яворов, Пейо", "Разкази" to "Чудомир", "Уроци по летене" to "Петров, Валери",
        "Цветята на злото" to "Бодлер, Шарл", "Луди години" to "Стефанова, Емилия", "Мамино детенце" to "Каравелов, Любен",
        "Есенни листа" to "Попов, Илия", "Оркестър без име" to "Вълчев, Нико", "Юнашки песни" to "Бурин, Иван", "Фенерът" to "Петров, Валери",
    )

    private val catalogJson: String by lazy {
        val sample = Json.parseToJsonElement(TestResources.text("katalog-sample.json")).jsonObject
        val items = extras.mapIndexed { i, (title, author) ->
            JsonObject(
                mapOf(
                    "inv" to JsonPrimitive(500_000L + i), "a" to JsonPrimitive(author), "t" to JsonPrimitive(title),
                    "y" to JsonPrimitive("${1950 + i}"), "v" to JsonPrimitive("книга"), "l" to JsonPrimitive("български"),
                    "u" to JsonPrimitive("886.7"), "o" to JsonPrimitive("за възрастни"), "g" to JsonPrimitive("ЦБ/886.7"),
                    "av" to JsonPrimitive(if (i % 5 == 4) 0 else 1), "d" to JsonPrimitive("2019-0${1 + i % 9}-1${i % 9}"),
                ),
            )
        }
        JsonObject(sample + ("items" to JsonArray(sample.getValue("items").jsonArray + items))).toString()
    }

    /** Дълъг списък с новини (на телефон — няколко екрана). */
    private val newsJson: String = listOf(
        "45-ти общински фолклорен събор", "Нови книги за деца в библиотеката", "Лятна читалня под липите", "Концерт на женския хор",
        "Работилница за мартеници", "Ден на отворените врати", "Среща с млади автори", "Изложба „Старият Яворец“", "Курс по народни танци",
        "Четене на глас с първокласници", "Коледуване по домовете", "Лазаруване в центъра на селото", "Дарение от бивши ученици",
        "Поход до местността Чифлика", "Прожекция на открито", "Обучение за работа с компютър", "Майски празници", "Ден на народните будители",
        "Ремонтът на голямата зала завърши", "Награда за танцовия състав",
    ).mapIndexed { i, title ->
        """{"id":"n-$i","title":"$title","date":"2026-08-${(30 - i).toString().padStart(2, '0')}",
            "category":"${if (i % 3 == 0) "Събитие" else "Библиотека"}","excerpt":"Подробности — в читалището.","content":"<p>Текст.</p>"}"""
    }.joinToString(",", "[", "]")

    @Before fun startServer() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (request.path?.substringBefore('?')) {
                "/data/news.json" -> MockResponse().setBody(newsJson)
                "/rss.xml" -> MockResponse().setBody(TestResources.text("site-rss.xml"))
                "/javora/index.json" -> MockResponse().setBody(TestResources.text("site-index.json"))
                "/katalog.json" -> MockResponse().setBody(catalogJson)
                "/data/app-messages.json" -> MockResponse().setBody("[]")
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
    }

    @After fun stopServer() = server.shutdown()

    /** Часовникът на приложението в теста — мести се напред за „на другия ден“. */
    protected val clock = FixedClock(Instant.parse("2026-09-26T10:00:00Z"))

    /** Размерът на прозореца на приложението (dp); `null` — целият екран на теста. Сгъването го сменя. */
    protected var window by mutableStateOf<DpSize?>(null)

    /** Връзката, която приложението получава, докато е отворено (известие, пряк път) — от [launch] нататък. */
    protected val links = MutableStateFlow<String?>(null)

    protected fun launch(mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f, deepLink: String? = null, online: Boolean = true, environment: String = "test", settings: AppSettings = AppSettings(onboardingDone = true, introShown = true)) {
        // С връзка — без лентата „Няма интернет връзка“.
        val cm = ApplicationProvider.getApplicationContext<Application>().getSystemService(ConnectivityManager::class.java)
        val caps = ShadowNetworkCapabilities.newInstance()
        if (online) {
            shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
        val base = server.url("/").toString().trimEnd('/')
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = environment, useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(
            ApplicationProvider.getApplicationContext(), config,
            clock, XorTestCipher(), OkHttpClient(),
        )
        // Извън „test“ приложението пита за известията — тук вече е отговорено.
        if (environment != "test") runBlocking { container.settings.setNotificationPermissionAsked() }
        links.value = deepLink
        compose.setContent {
            val d = LocalDensity.current
            val real = LocalWindowInfo.current
            val size = window
            val info = if (size == null) real else object : WindowInfo by real {
                override val containerSize = with(d) { IntSize(size.width.roundToPx(), size.height.roundToPx()) }
            }
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale), LocalWindowInfo provides info) {
                // Едно и също място в композицията — смяната на размера не губи състоянието (както при сгъване).
                Box(if (size == null) Modifier else Modifier.requiredSize(size), contentAlignment = Alignment.TopStart) {
                    ChitalishteTheme(mode = mode) {
                        ChitalishteRoot(container, settings, links, showIntro = false)
                    }
                }
            }
        }
    }

    /** Прозорецът — в режим на докосване или (`false`) като след клавиш от клавиатура. */
    protected fun touchMode(touch: Boolean = true) {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(touch)
        compose.waitForIdle()
        val view = (compose.onRoot().fetchSemanticsNode().root as ViewRootForTest).view
        compose.runOnUiThread {
            if (view.isInTouchMode != touch) {
                val root = View::class.java.getMethod("getViewRootImpl").invoke(view)!!
                root.javaClass.getDeclaredMethod("ensureTouchModeLocally", Boolean::class.javaPrimitiveType)
                    .apply { isAccessible = true }.invoke(root, touch)
            }
        }
        settle()
        check(view.isInTouchMode == touch) { "режимът на докосване не се смени" }
    }

    /** Системната навигация отдолу ([dp]) — три бутона 48, жестове около 20. */
    protected fun navigationInset(dp: Int) {
        val view = (compose.onRoot().fetchSemanticsNode().root as ViewRootForTest).view
        val px = (dp * view.resources.displayMetrics.density).roundToInt()
        val value = WindowInsetsCompat.Builder().setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, px)).build()
        compose.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(view, value) }
        settle()
    }

    protected fun settle() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
    }

    protected fun nodes(matcher: SemanticsMatcher): List<SemanticsNode> = compose.onAllNodes(matcher).fetchSemanticsNodes()

    protected fun waitFor(text: String) =
        compose.waitUntil(20_000) { nodes(hasText(text, substring = true)).isNotEmpty() }

    protected fun gone(text: String) {
        settle()
        val count = nodes(hasText(text, substring = true)).size
        if (count > 0) throw AssertionError("„$text“ е още на екрана ($count)")
    }

    protected fun click(matcher: SemanticsMatcher) {
        compose.waitUntil(20_000) { nodes(matcher).isNotEmpty() }
        compose.onAllNodes(matcher).onFirst().performClick()
        settle()
    }

    protected fun tabMatcher(label: String) = hasText(label) and isSelectable()

    protected fun openCatalog() {
        click(tabMatcher("Каталог"))
        waitFor("резултата")
        compose.waitUntil(20_000) { nodes(hasContentDescription("Азбучен показалец")).isNotEmpty() }
        settle()
    }

    /** Ред на книга в каталога (не заглавието ѝ в отворения екран на книгата, нито полето за търсене). */
    protected fun row(title: String) = hasText(title) and hasClickAction() and !hasSetTextAction()

    /** Мястото на възела (px) — и извън екрана, където boundsInRoot е празен. */
    protected fun place(node: SemanticsNode): Rect = with(node) {
        Rect(positionInRoot, androidx.compose.ui.geometry.Size(size.width.toFloat(), size.height.toFloat()))
    }

    protected fun dp(px: Float): Int = (px / compose.activity.resources.displayMetrics.density).roundToInt()

    protected fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        settle()
    }

    protected fun shot(name: String) {
        settle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
