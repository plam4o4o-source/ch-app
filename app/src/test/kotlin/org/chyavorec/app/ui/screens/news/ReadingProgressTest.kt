package org.chyavorec.app.ui.screens.news

import android.app.Application
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.theme.ColorMath
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * „Конецът“ на прочетеното (вълна 32): брои се само текстът — без заглавната снимка отгоре и
 * галерията отдолу; показва се само за текст поне ~1.5 екрана; цветът се отличава от фона.
 * Мерките са в пиксели при плътност 1 (1 dp = 1 px).
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "w411dp-h891dp-mdpi")
class ReadingProgressTest {
    @get:Rule val compose = createComposeRule()

    @Test fun theTextIsReadFromItsTopToItsEnd() {
        // Текст от 300 до 2300 в прозорец 1000: от 300 (началото горе) до 1300 (краят долу).
        assertEquals(0f, ArticleReading.textFraction(0, 300, 2000, 1000), "снимката отгоре не се брои")
        assertEquals(0f, ArticleReading.textFraction(300, 300, 2000, 1000))
        assertEquals(0.5f, ArticleReading.textFraction(800, 300, 2000, 1000))
        assertEquals(1f, ArticleReading.textFraction(1300, 300, 2000, 1000))
        assertEquals(1f, ArticleReading.textFraction(1800, 300, 2000, 1000), "галерията след текста не се брои")
        // Неизмерен текст или прозорец, текст по-нисък от прозореца — 0.
        assertEquals(0f, ArticleReading.textFraction(500, 0, 0, 1000))
        assertEquals(0f, ArticleReading.textFraction(500, 0, 2000, 0))
        assertEquals(0f, ArticleReading.textFraction(500, 0, 900, 1000))
        // Елемент на списък: горният ръб спрямо прозореца.
        assertEquals(0f, ArticleReading.itemFraction(50, 2000, 1000))
        assertEquals(0.5f, ArticleReading.itemFraction(-500, 2000, 1000))
        assertEquals(1f, ArticleReading.itemFraction(-1200, 2000, 1000))
    }

    @Test fun onlyALongTextGetsTheThread() {
        assertTrue(ArticleReading.isLongRead(1500, 1000))
        assertTrue(ArticleReading.isLongRead(4000, 1000))
        assertFalse(ArticleReading.isLongRead(1499, 1000), "под 1.5 екрана — почти целият се вижда")
        assertFalse(ArticleReading.isLongRead(1500, 0), "неизмерен прозорец")
    }

    @Test fun theThreadStandsOutFromTheBackground() {
        val cream = ColorMath.of(0xFFFAF7F2)
        val ink = ColorMath.of(0xFF1A1208)
        // Златото за текст в „Яворец“ (светла) и златото в тъмна — без промяна.
        val goldText = ColorMath.of(0xFF785A10)
        assertEquals(goldText, ArticleReading.threadColor(goldText, cream, ink))
        val gold = ColorMath.of(0xFFC9A84C)
        assertEquals(gold, ArticleReading.threadColor(gold, ink, ColorMath.of(0xFFF5F0E8)))
        assertEquals(gold, ArticleReading.threadColor(gold, ColorMath.BLACK, ColorMath.WHITE), "OLED")
        // Светло злато върху пергамент се губи — потъмнява до 3:1, но остава злато (не мастило).
        val fixed = ArticleReading.threadColor(gold, cream, ink)
        assertTrue(ColorMath.contrast(fixed, cream) >= ArticleReading.THREAD_MIN_CONTRAST)
        assertNotEquals(ink, fixed)
        // Акцент като фона — смесва се докрай, ако трябва.
        assertTrue(ColorMath.contrast(ArticleReading.threadColor(cream, cream, ink), cream) >= ArticleReading.THREAD_MIN_CONTRAST)
    }

    /** Статия: снимка 300, текст 2000, галерия 500 в прозорец 800 (по-нисък от екрана) — мерките идват от подреждането. */
    @Test fun articleMeasuresOnlyItsText() {
        val scroll = ScrollState(0)
        lateinit var read: ReadingProgress
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                val span = remember { TextSpan() }
                read = rememberReadingProgress(scroll, span)
                Column(Modifier.size(400.dp, 800.dp).verticalScroll(scroll)) {
                    Spacer(Modifier.height(300.dp))
                    Column(Modifier.fillMaxWidth().readingText(span)) { Spacer(Modifier.height(2000.dp)) }
                    Spacer(Modifier.height(500.dp))
                }
            }
        }
        fun at(px: Int): Float {
            compose.runOnIdle { scroll.dispatchRawDelta(px - scroll.value.toFloat()) }
            compose.waitForIdle()
            return compose.runOnIdle { read.fraction.value }
        }
        compose.runOnIdle { assertTrue(read.long.value) }
        assertEquals(0f, at(0))
        assertEquals(0f, at(300))
        assertEquals(0.5f, at(900))
        assertEquals(1f, at(1500))
        assertEquals(1f, at(2000), "краят на превъртането — след галерията")
    }

    @Test fun shortArticleHasNoThread() {
        val scroll = ScrollState(0)
        lateinit var read: ReadingProgress
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                val span = remember { TextSpan() }
                read = rememberReadingProgress(scroll, span)
                Column(Modifier.size(400.dp, 800.dp).verticalScroll(scroll)) {
                    Spacer(Modifier.height(300.dp))
                    Column(Modifier.fillMaxWidth().readingText(span)) { Spacer(Modifier.height(1100.dp)) }
                }
            }
        }
        compose.runOnIdle { assertFalse(read.long.value) }
    }

    /** Страница от сайта (списък): лента 50, текст 2000, източник 100 в прозорец 800. */
    @Test fun sitePageMeasuresItsTextItem() {
        val (list, read) = listPage(text = 2000.dp)
        fun by(px: Float): Float {
            compose.runOnIdle { list.dispatchRawDelta(px) }
            compose.waitForIdle()
            return compose.runOnIdle { read().fraction.value }
        }
        compose.runOnIdle { assertTrue(read().long.value) }
        assertEquals(0f, by(0f), "лентата над текста не се брои")
        assertEquals(0.5f, by(650f))
        assertEquals(1f, by(700f), "докрай — източникът под текста не се брои")
    }

    @Test fun shortSitePageHasNoThread() {
        val (_, read) = listPage(text = 1100.dp)
        compose.runOnIdle { assertFalse(read().long.value) }
    }

    private fun listPage(text: Dp): Pair<LazyListState, () -> ReadingProgress> {
        val list = LazyListState()
        var read: ReadingProgress? = null
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                read = rememberReadingProgress(list, index = 1)
                LazyColumn(Modifier.size(400.dp, 800.dp), state = list) {
                    item { Spacer(Modifier.height(50.dp)) }
                    item { Spacer(Modifier.height(text)) }
                    item { Spacer(Modifier.height(100.dp)) }
                }
            }
        }
        compose.waitForIdle()
        return list to { checkNotNull(read) }
    }
}
