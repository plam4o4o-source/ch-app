package org.chyavorec.app.ui.screens.gallery

import android.app.Application
import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.swipeDown
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.annotation.ExperimentalCoilApi
import coil3.network.ConnectivityChecker
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.app.R
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.domain.model.GalleryPhoto
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals

/**
 * Прегледът на цял екран: тап скрива/показва контролите (и системните ленти), плъзгане надолу
 * след прага го затваря, а по-кратко — не. С екранен четец контролите не се крият.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class)
class PhotoViewerGesturesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val server = MockWebServer()

    @OptIn(DelicateCoilApi::class, ExperimentalCoilApi::class)
    @Before fun start() {
        // Снимката липсва на сайта — прегледът стига бързо до едно и също, стабилно съдържание.
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest) = MockResponse().setResponseCode(404)
        }
        server.start()
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(app).components {
                add(OkHttpNetworkFetcherFactory(callFactory = { OkHttpClient() }, connectivityChecker = { ConnectivityChecker.ONLINE }))
            }.build(),
        )
    }

    @OptIn(DelicateCoilApi::class)
    @After fun stop() {
        PhotoMisses.clear()
        SingletonImageLoader.reset()
        server.shutdown()
    }

    private val photo get() = GalleryPhoto("1", "Сцена", server.url("/p/1-thumb.jpg").toString(), server.url("/p/1.jpg").toString(), "Празници", "")
    private val close get() = app.getString(R.string.action_close)
    private val missing get() = app.getString(R.string.photo_missing_on_site)
    private fun controlsShown() = compose.onAllNodesWithContentDescription(close).fetchSemanticsNodes().isNotEmpty()

    private fun showViewer(onClose: () -> Unit = {}) {
        compose.setContent { ChitalishteTheme { PhotoViewer(listOf(photo), 0, onClose) } }
        compose.waitUntil(10_000) { compose.onAllNodesWithText(missing).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun tapTogglesTheControls() {
        showViewer()
        assertEquals(true, controlsShown())
        compose.onNodeWithText(missing).performTouchInput { click() }
        compose.waitUntil(5_000) { !controlsShown() }
        compose.onNodeWithText(missing).performTouchInput { click() }
        compose.waitUntil(5_000) { controlsShown() }
    }

    @Test fun dragPastTheThresholdCloses() {
        var closed = 0
        showViewer(onClose = { closed++ })
        // Кратко плъзгане — снимката се връща, прегледът остава.
        compose.onRoot().performTouchInput { swipeDown(startY = centerY, endY = centerY + height * 0.06f, durationMillis = 500) }
        compose.waitForIdle()
        assertEquals(0, closed)
        // След прага — затваря се.
        compose.onRoot().performTouchInput { swipeDown(startY = centerY, endY = bottom - 1f, durationMillis = 300) }
        compose.waitForIdle()
        assertEquals(1, closed)
    }

    /** От клавиатура: ←/→ прелистват снимките; в двата края — без превъртане. */
    @Test fun arrowKeysTurnThePhotos() {
        val three = (1..3).map { GalleryPhoto("$it", "", server.url("/p/$it-thumb.jpg").toString(), server.url("/p/$it.jpg").toString(), "Празници", "") }
        compose.setContent { ChitalishteTheme { PhotoViewer(three, 0, {}) } }
        fun at(n: Int) = compose.onAllNodesWithText("$n / 3", substring = true).fetchSemanticsNodes().isNotEmpty()
        compose.waitUntil(10_000) { at(1) }
        fun press(key: Key) {
            compose.onRoot().performKeyInput { pressKey(key) }
            compose.waitForIdle()
        }
        press(Key.DirectionLeft)
        assertEquals(true, at(1), "← на първата")
        press(Key.DirectionRight)
        assertEquals(true, at(2), "→ — втората")
        press(Key.DirectionRight)
        press(Key.DirectionRight)
        assertEquals(true, at(3), "→ на последната")
        press(Key.DirectionLeft)
        assertEquals(true, at(2), "← — назад")
    }

    /** TalkBack обявява прегледа с име: албумът (или статията), а без тях — „Галерия“. */
    @Test fun viewerHasAPaneTitle() {
        var page by mutableStateOf("")
        var photos by mutableStateOf(listOf(photo))
        compose.setContent { ChitalishteTheme { key(page, photos) { PhotoViewer(photos, 0, {}, pageTitle = page) } } }
        compose.waitForIdle()
        fun pane() = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle))
            .fetchSemanticsNodes().map { it.config[SemanticsProperties.PaneTitle] }
        assertEquals(listOf(app.getString(R.string.photo_viewer_pane, "Празници")), pane())
        page = "Ден на хляба"
        compose.waitForIdle()
        assertEquals(listOf(app.getString(R.string.photo_viewer_pane, "Ден на хляба")), pane())
        page = ""
        photos = listOf(photo.copy(album = ""))
        compose.waitForIdle()
        assertEquals(listOf(app.getString(R.string.gallery_title)), pane())
    }

    @Test fun controlsStayWithAScreenReader() {
        shadowOf(compose.activity.getSystemService(AccessibilityManager::class.java)).setTouchExplorationEnabled(true)
        showViewer()
        compose.onNodeWithText(missing).performTouchInput { click() }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        assertEquals(true, controlsShown(), "с TalkBack „Затвори“ остава достъпно")
    }

    /**
     * Плаващата лента долу: „Сподели“, „Отвори в сайта“ (страницата на снимката е в сайта) и
     * „За снимката“ — описанието на цял текст над лентата. Скрива се с тапа, заедно с горната.
     */
    @Config(qualifiers = "bg-w411dp-h891dp-xhdpi")
    @Test fun floatingToolbarActionsAndCaption() {
        val withPage = photo.copy(title = "Сцена от празника на селото с певческата група и гостите от съседните села", pageUrl = "https://chyavorec.org/galeriya")
        compose.setContent { ChitalishteTheme { PhotoViewer(listOf(withPage), 0, {}) } }
        compose.waitUntil(10_000) { compose.onAllNodesWithText(missing).fetchSemanticsNodes().isNotEmpty() }
        val share = app.getString(R.string.action_share)
        compose.onAllNodesWithContentDescription(share).assertCountEquals(1)
        compose.onAllNodesWithContentDescription(app.getString(R.string.action_open_site)).assertCountEquals(1)
        val info = compose.onNodeWithContentDescription(app.getString(R.string.photo_info))
        info.assertIsOff()
        info.performClick()
        compose.mainClock.advanceTimeBy(1_000)
        info.assertIsOn()
        compose.onAllNodesWithText(withPage.title).assertCountEquals(1)
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        java.io.File("build/reports/screenshots").apply { mkdirs() }.resolve("w19m-05-gallery-toolbar.png")
            .outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        // Тап по снимката — лентата се скрива заедно с горната.
        compose.onNodeWithText(missing).performTouchInput { click() }
        compose.waitUntil(5_000) { compose.onAllNodesWithContentDescription(share).fetchSemanticsNodes().isEmpty() }
    }
}
