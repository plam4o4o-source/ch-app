package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.ChitalishteBirthdayBanner
import org.chyavorec.app.ui.components.FestiveOrnament
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.SeasonScene
import org.chyavorec.app.ui.components.festiveSpec
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.components.seasonSpec
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.FixedClock
import org.chyavorec.domain.occasion.FestiveDay
import org.chyavorec.domain.occasion.HolidayCalendar
import org.chyavorec.domain.occasion.SeasonScenes
import org.chyavorec.domain.occasion.YearSeason
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.io.File
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Вълна 34 „seasons“, снимки `w34s-*.png`:
 * 1. сезонната сцена в заглавката на „Начало“ (кокичета, слънчогледи, листа, снежинки) — началото,
 *    средата и краят в „Яворец“ светла и тъмна, „Нощ“ и „Левски“; и до името (44 dp);
 * 2. новите празнични анимации (3 март, Гергьовден, Еньовден, будителите, Никулден) и мартеницата
 *    с Пижо и Пенда — същите кадри и в заглавката;
 * 3. рожденият ден на читалището: кадрите на „1922“ и целият „Начало“ на 17 декември (светла,
 *    тъмна); обикновен зимен ден в „Нощ“ — снежинките до името.
 * Плюс поведението: мястото на сцената е запазено от първия кадър, а Lottie идва след него.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W34SeasonsScreenshotTest {
    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule val compose = createComposeRule(ComposeUiTestConfig(effectContext = UnconfinedTestDispatcher()))
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val server = MockWebServer()

    @Before fun preload() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        LottieSpec.entries.forEach { checkNotNull(it.loadSync(app)) { "$it" } }
    }

    @After fun stop() = runCatching { server.shutdown() }.let { }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private data class Look(val label: String, val mode: ThemeMode, val palette: ThemePalette)

    private val looks = listOf(
        Look("Яворец · светла", ThemeMode.LIGHT, ThemePalette.YAVORETS),
        Look("Яворец · тъмна", ThemeMode.DARK, ThemePalette.YAVORETS),
        Look("Нощ · тъмна", ThemeMode.DARK, ThemePalette.NIGHT),
        Look("Левски · светла", ThemeMode.LIGHT, ThemePalette.LEVSKI),
    )

    @Composable
    private fun Themed(look: Look, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
        ChitalishteTheme(mode = look.mode, style = ThemeStyle(look.palette)) {
            Surface(modifier, color = MaterialTheme.colorScheme.background) { content() }
        }
    }

    @Composable
    private fun Caption(text: String) = Text(
        text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )

    /** Името в заглавката, както е на „Начало“, и рисунката до него. */
    @Composable
    private fun HeaderMock(modifier: Modifier = Modifier, ornament: @Composable () -> Unit) {
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("НЧ „Васил Левски – 1922“", fontSize = 17.sp, fontWeight = FontWeight.Medium, maxLines = 2)
                Text("с. Яворец", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            ornament()
            Spacer(Modifier.width(4.dp))
        }
    }

    /** Ден от всеки сезон, в който заглавката е без празничен орнамент. */
    private val seasonDays = mapOf(
        YearSeason.SPRING to LocalDate.of(2026, 4, 30),
        YearSeason.SUMMER to LocalDate.of(2026, 8, 3),
        YearSeason.AUTUMN to LocalDate.of(2026, 10, 12),
        YearSeason.WINTER to LocalDate.of(2026, 12, 18),
    )

    @Test fun eachSeasonHasItsSceneOnAnOrdinaryDay() {
        assertEquals(YearSeason.entries.size, YearSeason.entries.map(::seasonSpec).toSet().size)
        for ((season, date) in seasonDays) {
            assertEquals(season, SeasonScenes.headerScene(date, HolidayCalendar.decorFor(date), enabled = true), "$date")
        }
        // Новите празници — всеки със своя анимация (различна от другите).
        assertEquals(FestiveDay.entries.size, FestiveDay.entries.map(::festiveSpec).toSet().size)
    }

    /** Всеки сезон: редове — видовете, колони — началото, средата, краят (голямо) и в заглавката (44 dp). */
    @Config(qualifiers = "bg-w720dp-h900dp-xhdpi")
    @Test fun seasonScenes() {
        var current by mutableStateOf(YearSeason.SPRING)
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) {
                key(current) {
                    val season = current
                    val date = seasonDays.getValue(season)
                    Column(Modifier.fillMaxSize()) {
                        for (look in looks) {
                            Themed(look, Modifier.weight(1f).fillMaxWidth()) {
                                Column {
                                    Caption("${look.label} · $date · $season")
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.padding(horizontal = 8.dp)) {
                                        for (p in listOf(0.25f, 0.5f, 1f)) AppLottie(seasonSpec(season), Modifier.size(120.dp), stillProgress = p)
                                        HeaderMock(Modifier.weight(1f)) { SeasonScene(season, date, stillProgress = 1f) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        for (season in YearSeason.entries) {
            current = season
            shot("w34s-season-" + season.name.lowercase())
        }
    }

    private val holidays = mapOf(
        FestiveDay.LIBERATION to LocalDate.of(2027, 3, 3),
        FestiveDay.GERGYOVDEN to LocalDate.of(2027, 5, 6),
        FestiveDay.ENYOVDEN to LocalDate.of(2027, 6, 24),
        FestiveDay.ENLIGHTENERS to LocalDate.of(2026, 11, 1),
        FestiveDay.NIKULDEN to LocalDate.of(2026, 12, 6),
        FestiveDay.MARTENITSA to LocalDate.of(2027, 3, 1),
    )

    /** Новите празници и мартеницата с Пижо и Пенда: началото, средата, краят и в заглавката. */
    @Config(qualifiers = "bg-w720dp-h900dp-xhdpi")
    @Test fun moreHolidays() {
        var current by mutableStateOf(FestiveDay.LIBERATION)
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) {
                key(current) {
                    val day = current
                    val date = holidays.getValue(day)
                    val ornament = HolidayCalendar.decorFor(date).ornament
                    Column(Modifier.fillMaxSize()) {
                        for (look in looks) {
                            Themed(look, Modifier.weight(1f).fillMaxWidth()) {
                                Column {
                                    Caption("${look.label} · $date · $day")
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.padding(horizontal = 8.dp)) {
                                        for (p in listOf(0.2f, 0.45f, 1f)) AppLottie(festiveSpec(day), Modifier.size(120.dp), stillProgress = p)
                                        HeaderMock(Modifier.weight(1f)) { FestiveOrnament(day, date, ornament, stillProgress = 1f) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        for (day in holidays.keys) {
            current = day
            shot("w34s-holiday-" + day.name.lowercase().replace('_', '-'))
        }
    }

    /** „1922“ с перо и свещ: кадри от изписването в четирите вида. */
    @Config(qualifiers = "bg-w900dp-h700dp-xhdpi")
    @Test fun birthdayFrames() {
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) {
                Column(Modifier.fillMaxSize()) {
                    for (look in looks) {
                        Themed(look, Modifier.weight(1f).fillMaxWidth()) {
                            Column {
                                Caption(look.label)
                                Row(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    for (p in listOf(0.15f, 0.4f, 0.7f, 1f)) {
                                        ChitalishteBirthdayBanner(LocalDate.of(2026, 12, 17), Modifier.weight(1f), stillProgress = p)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        shot("w34s-birthday-frames")
    }

    /** Мястото на сцената е запазено още в първия кадър (заглавката не „скача“), а рисунката идва после. */
    @Test fun sceneReservesItsPlaceFromTheFirstFrame() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                SeasonScene(YearSeason.WINTER, LocalDate.of(2026, 12, 18), Modifier.testTag("scene"))
            }
        }
        compose.onNodeWithTag("scene").assertWidthIsEqualTo(44.dp).assertHeightIsEqualTo(44.dp)
        compose.mainClock.advanceTimeBy(2_000)
        compose.onNodeWithTag("scene").assertWidthIsEqualTo(44.dp)
    }

    /* ---- Целият „Начало“ ---- */

    private fun launch(now: String, mode: ThemeMode, palette: ThemePalette = ThemePalette.YAVORETS) {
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
            ApplicationProvider.getApplicationContext(), config, FixedClock(Instant.parse(now)), XorTestCipher(), OkHttpClient(),
        )
        val settings = AppSettings(onboardingDone = true, introShown = true, themeMode = mode, themeStyle = ThemeStyle(palette))
        compose.setContent {
            ChitalishteTheme(mode = mode, style = ThemeStyle(palette)) {
                ChitalishteRoot(container, settings, MutableStateFlow(null), showIntro = false)
            }
        }
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun homeShot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(3_000)
        shot(name)
    }

    private fun birthdayHome(mode: ThemeMode, name: String) {
        launch("2026-12-17T09:00:00Z", mode)
        waitFor("Честит рожден ден, читалище!")
        waitFor("навършва 104 години")
        // Поздравът разказва основаването — „На този ден“ (същата веха) не се повтаря под него.
        compose.waitForIdle()
        assertTrue(compose.onAllNodes(hasText("На този ден", substring = true)).fetchSemanticsNodes().isEmpty(), "„На този ден“ под поздрава")
        homeShot(name)
    }

    @Test fun homeBirthday() = birthdayHome(ThemeMode.LIGHT, "w34s-home-birthday")

    @Test fun homeBirthdayDark() = birthdayHome(ThemeMode.DARK, "w34s-home-birthday-dark")

    /** Обикновен зимен ден в „Нощ“: снежинките до името. */
    @Test fun homeWinterNight() {
        launch("2026-12-18T09:00:00Z", ThemeMode.DARK, ThemePalette.NIGHT)
        waitFor("Яворец")
        homeShot("w34s-home-winter-night")
    }

    /** Есенен ден (светла): листата до името. */
    @Test fun homeAutumn() {
        launch("2026-10-12T09:00:00Z", ThemeMode.LIGHT)
        waitFor("Яворец")
        homeShot("w34s-home-autumn")
    }
}
