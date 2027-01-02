package org.chyavorec.app.ui.screens.home

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.SectionHeader
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.GalleryAlbum
import org.chyavorec.domain.model.GalleryPhoto
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Вълна 32 „home“ — частите поотделно: картите на събитията на „Начало“ (със снимка: период
 * „18–23 / ОКТ“, място и час, без обявен ден; без снимка — обичайната карта, с място, ако не е
 * читалището) и редът от галерията (снимките и мястото им, докато се зареждат).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h1400dp-xhdpi")
class W32HomeCardsScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val server = MockWebServer()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val imageRequests = AtomicInteger()

    @OptIn(DelicateCoilApi::class)
    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val path = request.path?.substringBefore('?').orEmpty()
                val i = path.substringAfterLast('-').substringBefore('.').toIntOrNull() ?: return MockResponse().setResponseCode(404)
                imageRequests.incrementAndGet()
                return MockResponse().setHeader("Content-Type", "image/png").setBody(Buffer().write(W32Images.landscape(i)))
            }
        }
        server.start()
        val app = ApplicationProvider.getApplicationContext<Application>()
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(app).components { add(OkHttpNetworkFetcherFactory(callFactory = { OkHttpClient() })) }.build(),
        )
    }

    @OptIn(DelicateCoilApi::class)
    @After fun stop() {
        SingletonImageLoader.reset()
        server.shutdown()
    }

    private fun url(name: String) = server.url("/assets/uploads/$name").toString()

    private fun events(): List<Event> = listOf(
        Event(
            id = "e1", title = "Есенен събор „Яворец пее“", date = "2026-10-02", time = "11:00", place = "Площадът пред читалището",
            description = "Песни, хора и почерпка за всички.", imageUrl = url("sabor-3.jpg"), sourceUrl = "https://x/events", category = "Читалище",
        ),
        Event(
            id = "e2", title = "Седмица на четенето", date = "2026-10-18", endDate = "2026-10-23", imageUrl = url("chetene-4.jpg"),
            sourceUrl = "https://x/events", category = "Библиотека",
        ),
        Event(
            id = "e3", title = "Коледна работилница за деца и родители", date = null, month = "2026-12", dateIsExplicit = false,
            imageUrl = url("koleda-5.jpg"), sourceUrl = "https://x/events", category = "Читалище",
        ),
        Event(
            id = "e4", title = "Вечер на поезията", date = "2026-10-09", place = "Църквата „Св. Димитър“", description = "Стихове за родния край.",
            sourceUrl = "https://x/events", category = "Библиотека",
        ),
        Event(id = "e5", title = "Ден на будителите", date = "2026-11-01", description = "Тържество в салона на читалището.", sourceUrl = "https://x/events", category = "Читалище"),
    )

    @Composable
    private fun Scaled(fontScale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = fontScale), LocalReducedMotion provides true, content = content)
    }

    private fun shot(name: String) {
        compose.waitUntil(15_000) { compose.waitForIdle(); imageRequests.get() > 0 }
        repeat(12) {
            Thread.sleep(100)
            compose.mainClock.advanceTimeBy(200)
            compose.waitForIdle()
        }
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Картите така, както са в реда на „Начало“ (ширина 280 dp × шрифта, еднаква височина, щом има снимка). */
    private fun cards(name: String, mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        val list = events()
        val common = EventPlace.key("НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец")
        compose.setContent {
            Scaled(fontScale) {
                ChitalishteTheme(mode = mode) {
                    val scale = fontScale.coerceIn(1f, 1.3f)
                    Column(
                        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        list.forEach { e ->
                            HomeEventCard(
                                e, EventPlace.shown(e.place, common), onClick = {}, modifier = Modifier.width(280.dp * scale),
                                minHeight = EventPhotoCardHeight * scale,
                            )
                        }
                    }
                }
            }
        }
        shot(name)
    }

    @Test fun eventCardsLight() {
        cards("w32-home-events-light")
        // Периодът, мястото с часа и проявата без ден; карфицата — и на текстовата карта.
        assertTrue(compose.onAllNodes(hasText("18–23")).fetchSemanticsNodes().isNotEmpty(), "периодът")
        assertTrue(compose.onAllNodes(hasText("11:00 · Площадът пред читалището")).fetchSemanticsNodes().isNotEmpty(), "часът и мястото")
        assertTrue(compose.onAllNodes(hasText("Църквата „Св. Димитър“")).fetchSemanticsNodes().isNotEmpty(), "мястото на текстовата карта")
        // Всяка карта е един бутон (TalkBack чете заглавието, датата и мястото заедно).
        assertEquals(5, compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().size)
    }

    @Test fun eventCardsDark() = cards("w32-home-events-dark", mode = ThemeMode.DARK)

    @Config(qualifiers = "bg-w411dp-h1800dp-xhdpi")
    @Test fun eventCardsFont13() = cards("w32-home-events-font13", fontScale = 1.3f)

    private fun preview(): GalleryPreview {
        val photos = (0 until 6).map { i ->
            GalleryPhoto("izl:$i", if (i == 0) "Читалището през 30-те години" else "", url("izl-$i.jpg"), url("izl-$i.jpg"), "Фотодокументална изложба", "https://x/izlozhba")
        }
        val album = GalleryAlbum("Фотодокументална изложба", photos)
        return HomeGalleryPick.pick(listOf(album))!!
    }

    private fun gallery(name: String, mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        val p = preview()
        compose.setContent {
            Scaled(fontScale) {
                ChitalishteTheme(mode = mode) {
                    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).padding(vertical = 16.dp)) {
                        SectionHeader("Из галерията", label = "Галерия", actionLabel = "Всички снимки", onAction = {}, modifier = Modifier.padding(bottom = 8.dp))
                        HomeGalleryPhotos(HomeGalleryState.Shown(p), navigate = {})
                        SectionHeader("Из галерията", label = "Галерия", actionLabel = "Всички снимки", onAction = {}, modifier = Modifier.padding(top = 32.dp, bottom = 8.dp))
                        HomeGalleryPhotos(HomeGalleryState.Loading, navigate = {})
                    }
                }
            }
        }
        shot(name)
    }

    @Test fun galleryLight() {
        gallery("w32-home-gallery-light")
        // Снимките — бутони с описание (или „Снимка 2“), заглавието на албума и броят.
        assertTrue(compose.onAllNodes(hasContentDescription("Читалището през 30-те години") and hasClickAction()).fetchSemanticsNodes().isNotEmpty())
        assertTrue(compose.onAllNodes(hasContentDescription("Снимка 2") and hasClickAction()).fetchSemanticsNodes().isNotEmpty())
        assertTrue(compose.onAllNodes(hasText("6 снимки")).fetchSemanticsNodes().isNotEmpty())
        assertTrue(compose.onAllNodes(hasContentDescription("Зареждане…")).fetchSemanticsNodes().isNotEmpty(), "мястото, докато се зареждат")
    }

    @Test fun galleryDark() = gallery("w32-home-gallery-dark", mode = ThemeMode.DARK)

    @Config(qualifiers = "bg-w800dp-h1280dp-port-hdpi")
    @Test fun galleryTablet() = gallery("w32-home-gallery-tablet")
}
