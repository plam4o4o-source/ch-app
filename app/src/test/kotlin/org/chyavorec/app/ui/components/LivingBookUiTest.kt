package org.chyavorec.app.ui.components

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.screens.catalog.BookOfTheDayLabel
import org.chyavorec.app.ui.screens.catalog.BookOfTheDayRequests
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.core.book.LivingBookVariant
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * [LivingBook]: пълната се изиграва веднъж и свършва в спокойния кадър, зареждането се върти само
 * докато се зарежда и екранът се вижда, намаленото движение е направо отворената книга, а голямата
 * книга в каталога и „Книга на деня“ идват веднъж.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class LivingBookUiTest {
    @get:Rule val compose = createComposeRule()

    private fun frames(ms: Long) {
        repeat((ms / 16).toInt()) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
    }

    private fun show(reduced: Boolean = false, content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides reduced) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) { content() }
            }
        }
    }

    @Composable
    private fun Frame(tag: String, content: @Composable () -> Unit) = Box(Modifier.testTag(tag).background(Color.White)) { content() }

    private fun pixels(tag: String): IntArray {
        val bmp: Bitmap = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()
        return IntArray(bmp.width * bmp.height).also { bmp.getPixels(it, 0, bmp.width, 0, 0, bmp.width, bmp.height) }
    }

    /** Каква част от пикселите се различава видимо. */
    private fun difference(a: IntArray, b: IntArray): Float {
        assertEquals(a.size, b.size)
        val n = a.indices.count { i ->
            listOf(16, 8, 0).any { s -> kotlin.math.abs(((a[i] shr s) and 0xFF) - ((b[i] shr s) and 0xFF)) > 24 }
        }
        return n.toFloat() / a.size
    }

    private fun blank(p: IntArray) = p.all { it == android.graphics.Color.WHITE }

    @Test fun fullPlaysOnceAndRestsAsTheStillPicture() {
        var finished = 0
        show {
            Row {
                Frame("live") { LivingBook(LivingBookVariant.FULL, Modifier.size(180.dp, 142.dp), onFinished = { finished++ }) }
                Frame("rest") { LivingBook(LivingBookVariant.FULL, Modifier.size(180.dp, 142.dp), stillProgress = 1f) }
            }
        }
        assertTrue(blank(pixels("live")), "първият кадър е без книгата")
        frames(800)
        assertEquals(0, finished)
        val middle = pixels("live")
        assertFalse(blank(middle))
        assertTrue(difference(middle, pixels("rest")) > 0.02f)
        frames(900)
        assertEquals(1, finished)
        assertTrue(difference(pixels("live"), pixels("rest")) < 0.005f, "свършва в спокойния кадър")
        frames(3_000)
        assertEquals(1, finished, "без повторение")
    }

    @Test fun reducedMotionIsTheOpenBookAtOnce() {
        var finished = 0
        show(reduced = true) {
            Row {
                Frame("full") { LivingBook(LivingBookVariant.FULL, Modifier.size(160.dp, 126.dp), onFinished = { finished++ }) }
                Frame("loading") { LivingBook(LivingBookVariant.LOADING, Modifier.size(160.dp, 126.dp)) }
            }
        }
        frames(48)
        assertEquals(1, finished)
        val loading = pixels("loading")
        assertFalse(blank(loading))
        assertTrue(difference(pixels("full"), loading) < 0.005f)
        frames(600)
        assertEquals(0f, difference(loading, pixels("loading")), "не се движи")
    }

    @Test fun loadingTurnsLeavesOnlyWhileLoading() {
        var loading by mutableStateOf(true)
        show { Frame("book") { LivingBook(LivingBookVariant.LOADING, Modifier.size(180.dp, 142.dp), playing = loading) } }
        frames(300)
        val a = pixels("book")
        frames(200)
        val b = pixels("book")
        assertTrue(difference(a, b) > 0.01f, "прелиства се")
        // Няколко цикъла по-късно — още се движи.
        frames(4_000)
        val c = pixels("book")
        frames(200)
        assertTrue(difference(c, pixels("book")) > 0.01f, "продължава, докато се зарежда")
        loading = false
        frames(32)
        val stopped = pixels("book")
        frames(500)
        assertEquals(0f, difference(stopped, pixels("book")), "спира веднага щом зареждането свърши")
    }

    @Test fun stopsInTheBackgroundAndContinues() {
        val owner = object : LifecycleOwner {
            override val lifecycle = LifecycleRegistry.createUnsafe(this)
        }
        compose.runOnUiThread { owner.lifecycle.currentState = Lifecycle.State.RESUMED }
        show {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                Frame("book") { LivingBook(LivingBookVariant.LOADING, Modifier.size(180.dp, 142.dp)) }
            }
        }
        frames(300)
        compose.runOnUiThread { owner.lifecycle.currentState = Lifecycle.State.CREATED }
        frames(48)
        val stopped = pixels("book")
        frames(400)
        assertEquals(0f, difference(stopped, pixels("book")), "под STARTED стои")
        compose.runOnUiThread { owner.lifecycle.currentState = Lifecycle.State.RESUMED }
        frames(300)
        assertTrue(difference(stopped, pixels("book")) > 0.01f, "продължава")
    }

    @Test fun screenReaderSkipsTheBook() {
        show { Frame("book") { LivingBook(LivingBookVariant.LOADING, Modifier.size(96.dp, 76.dp), stillProgress = 0.3f) } }
        val children = compose.onNodeWithTag("book").fetchSemanticsNode().children
        assertTrue(children.all { it.config.none() }, "$children")
    }

    @Test fun firstCatalogueOpeningIsBigOnceAndOnlyIfTheListIsNotReady() {
        var claims = 0
        var visible by mutableStateOf(true)
        val seen = mutableListOf<BookOpening>()
        show {
            if (visible) {
                val opening = rememberFirstOpening(seen = { claims > 0 }, claim = { ++claims == 1 })
                if (seen.lastOrNull() != opening) seen += opening
                BookLoading("Прелистваме каталога…", opening = opening)
            }
        }
        // Списъкът дойде за 100 ms — голямата книга не е тръгвала и не е изхабена.
        frames(100)
        visible = false
        frames(300)
        assertEquals(0, claims)
        assertFalse(BookOpening.FIRST in seen, "$seen")
        // Истинско зареждане: голямата, веднъж.
        visible = true
        frames(500)
        assertEquals(1, claims)
        assertEquals(BookOpening.FIRST, seen.last())
        visible = false
        frames(32)
        seen.clear()
        visible = true
        frames(500)
        assertEquals(listOf(BookOpening.LOADING), seen, "следващия път — малката")
        assertEquals(1, claims)
    }

    @Test fun bookOfTheDayLabelOnlyFromTheWidget() {
        var inv by mutableStateOf(7L)
        BookOfTheDayRequests.request(null)
        show { BookOfTheDayLabel(inv) }
        frames(48)
        compose.onNodeWithText("Книга на деня").assertDoesNotExist()
        BookOfTheDayRequests.request(42)
        inv = 8
        frames(48)
        compose.onNodeWithText("Книга на деня").assertDoesNotExist()
        inv = 42
        frames(48)
        compose.onNodeWithText("Книга на деня").assertExists()
        assertFalse(BookOfTheDayRequests.isFor(42), "взета е — друго отваряне на същата книга е без надпис")
        inv = 7
        frames(48)
        inv = 42
        frames(48)
        compose.onNodeWithText("Книга на деня").assertDoesNotExist()
    }

    @Test fun everyPaletteHasItsOwnCover() {
        val covers = ThemePalette.entries.associateWith { LivingBookColors.of(it, dark = false).cover }
        assertEquals(ThemePalette.entries.size, covers.values.toSet().size, "$covers")
        // „Яворец“ е бордо, „Нощ“ — виолетово (одобрените мостри).
        assertEquals(0x7A212E, covers[ThemePalette.YAVORETS])
        assertEquals(0x48308C, LivingBookColors.of(ThemePalette.NIGHT, dark = true).cover)
        for (p in ThemePalette.entries) for (dark in listOf(false, true)) {
            val c = LivingBookColors.of(p, dark)
            assertNotEquals(c.cover, c.gild)
            assertTrue(contrast(c.gild, c.cover) >= 3f, "$p $dark: орнаментът не личи върху корицата")
            assertTrue(contrast(c.ok, c.page) >= 4.5f, "$p $dark: отметката")
        }
    }

    private fun contrast(a: Int, b: Int) = org.chyavorec.app.ui.theme.ColorMath.contrast(a or (0xFF shl 24), b or (0xFF shl 24))
}
