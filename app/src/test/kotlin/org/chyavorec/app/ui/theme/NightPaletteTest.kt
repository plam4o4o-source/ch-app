package org.chyavorec.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import org.chyavorec.app.ui.components.STATUS_PILL_ALPHA
import org.chyavorec.app.ui.components.ShevitsaPalettes
import org.chyavorec.app.ui.screens.settings.PalettePickerLayout
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Вълна 32: палитрата „Нощ“ (тъмносиньо и виолетово). Светлата и тъмната схема минават общите
 * проверки (PaletteContrastTest, SmallTextContrastTest, OutlineContrastTest — по всички палитри);
 * тук — и вариантите „черно (OLED)“ и висок контраст, тоновете от мострата и това, че другите
 * палитри не се променят.
 */
class NightPaletteTest {
    private fun ratio(fg: Color, bg: Color) = ColorMath.contrast(fg.toArgb(), bg.toArgb())

    /** Дребен текст и статуси върху всяка повърхност на [s] (4.5:1), очертанието — 3:1. */
    private fun readable(name: String, s: ColorScheme, dark: Boolean): List<String> {
        val failures = mutableListOf<String>()
        fun check(n: String, fg: Color, bg: Color, min: Double = ColorMath.MIN_TEXT_CONTRAST) {
            val c = ratio(fg, bg)
            if (c < min) failures += "$name $n = ${"%.2f".format(c)}"
        }
        val tones = paletteStatus(ThemePalette.NIGHT, dark)
        val accent = paletteAccent(ThemePalette.NIGHT, dark)
        check("onPrimary", s.onPrimary, s.primary)
        check("onSecondary", s.onSecondary, s.secondary)
        check("onPrimaryContainer", s.onPrimaryContainer, s.primaryContainer)
        val surfaces = listOf(
            "background" to s.background, "surface" to s.surface, "variant" to s.surfaceVariant,
            "lowest" to s.surfaceContainerLowest, "low" to s.surfaceContainerLow, "container" to s.surfaceContainer,
            "high" to s.surfaceContainerHigh, "highest" to s.surfaceContainerHighest,
        )
        for ((bgName, bg) in surfaces) {
            check("onSurface/$bgName", s.onSurface, bg)
            check("onSurfaceVariant/$bgName", s.onSurfaceVariant, bg)
            check("primary/$bgName", s.primary, bg)
            check("secondary/$bgName", s.secondary, bg)
            check("accent/$bgName", accent, bg)
            for ((n, c) in listOf("ok" to tones.ok, "warn" to tones.warn, "bad" to tones.bad)) {
                check("$n/$bgName", c, bg)
                check("$n pill/$bgName", c, c.copy(alpha = STATUS_PILL_ALPHA).compositeOver(bg))
            }
        }
        check("outline/background", s.outline, s.background, 3.0)
        check("outline/highest", s.outline, s.surfaceContainerHighest, 3.0)
        return failures
    }

    @Test fun nightIsReadableInEveryVariant() {
        val light = paletteScheme(ThemePalette.NIGHT, false)
        val dark = paletteScheme(ThemePalette.NIGHT, true)
        val failures = readable("light", light, false) +
            readable("dark", dark, true) +
            readable("oled", dark.toOledBlack(), true) +
            readable("high contrast light", light.toHighContrast(false), false) +
            readable("high contrast dark", dark.toHighContrast(true), true) +
            readable("high contrast oled", dark.toOledBlack().toHighContrast(true), true)
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /** Фоновете, текстът и акцентите от мострата, които минават контраста, са непроменени. */
    @Test fun keepsTheToneOfTheBrief() {
        val dark = paletteScheme(ThemePalette.NIGHT, true)
        assertEquals(Color(0xFF0B1020), dark.background)
        assertEquals(Color(0xFF121A2B), dark.surfaceContainer)
        assertEquals(Color(0xFF19243A), dark.surfaceVariant)
        assertEquals(Color(0xFF38BDF8), dark.secondary)
        assertEquals(Color(0xFF34D399), dark.tertiary)
        assertEquals(Color(0xFFF8FAFC), dark.onSurface)
        assertEquals(Color(0xFFA7B2C5), dark.onSurfaceVariant)
        assertEquals(Color(0xFF26334A), dark.outlineVariant)
        val light = paletteScheme(ThemePalette.NIGHT, false)
        assertEquals(Color(0xFFF6F7FB), light.background)
        assertEquals(Color.White, light.surfaceContainerLowest)
        assertEquals(Color(0xFFEDF0F7), light.surfaceVariant)
        assertEquals(Color(0xFF172033), light.onSurface)
        assertEquals(Color(0xFFE2E8F0), light.outlineVariant)
        // Виолетовото #8B5CF6 върху най-светлия тъмен контейнер не държи 4.5:1 — затова основният е по-светъл.
        assertTrue(ratio(Color(0xFF8B5CF6), dark.surfaceContainerHighest) < ColorMath.MIN_TEXT_CONTRAST)
        assertTrue(ratio(Color(0xFF0284C7), Color.White) < ColorMath.MIN_TEXT_CONTRAST)
    }

    /** Другите палитри остават каквито бяха: общите статуси, бордото на конеца, лентата, златният кант. */
    @Test fun otherPalettesAreUnchanged() {
        for (p in ThemePalette.entries - ThemePalette.NIGHT) {
            for (dark in listOf(false, true)) {
                val tones = paletteStatus(p, dark)
                assertEquals(if (dark) StatusColors.OkDark else StatusColors.OkLight, tones.ok)
                assertEquals(if (dark) StatusColors.WarnDark else StatusColors.WarnLight, tones.warn)
                assertEquals(if (dark) StatusColors.BadDark else StatusColors.BadLight, tones.bad)
                assertNull(paletteThread(p, dark))
                assertEquals(ShevitsaPalettes.ribbon(dark), ShevitsaPalettes.ribbon(dark, p))
                assertEquals(Brand.Gold, paletteRevealEdge(p, dark))
                assertEquals(if (dark) Brand.InkRaised else Brand.Ink, paletteHeroInk(p, dark))
                // Листът на събитие — точно както преди: бордо заглавка, злато, пергамент, светло злато.
                assertEquals(
                    LeafTones(Brand.Burgundy, Brand.Gold, Brand.Parchment, Brand.GoldLight, if (dark) Brand.GoldLight else Brand.GoldText),
                    paletteLeafTones(p, dark),
                )
            }
            assertEquals(listOf(Brand.Burgundy, Color(0xFF3A1A18), Brand.Ink), paletteFallbackGradient(p))
        }
    }

    /** Текстът на голямата карта на „Начало“ (пергамент, светло злато, датата при 78 %) върху мастилото на всяка палитра. */
    @Test fun heroCaptionIsReadableOnTheHeroInk() {
        val failures = mutableListOf<String>()
        for (p in ThemePalette.entries) for (dark in listOf(false, true)) {
            val ink = paletteHeroInk(p, dark)
            for ((n, fg) in listOf("parchment" to Brand.Parchment, "gold" to Brand.GoldLight, "date" to Brand.Parchment.copy(alpha = 0.78f).compositeOver(ink))) {
                val c = ratio(fg, ink)
                if (c < ColorMath.MIN_TEXT_CONTRAST) failures += "$p dark=$dark $n = ${"%.2f".format(c)}"
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /** Листът на събитие в „Нощ“: виолетова заглавка (не бордо), четими месец и раздел, акцентът на палитрата. */
    @Test fun nightLeafFollowsThePalette() {
        val failures = mutableListOf<String>()
        for (dark in listOf(false, true)) {
            val t = paletteLeafTones(ThemePalette.NIGHT, dark)
            assertNotEquals(Brand.Burgundy, t.field)
            assertNotEquals(Brand.Gold, t.stitch)
            assertEquals(paletteAccent(ThemePalette.NIGHT, dark), t.accent)
            for ((n, fg) in listOf("title" to t.title, "label" to t.label)) {
                val c = ratio(fg, t.field)
                if (c < ColorMath.MIN_TEXT_CONTRAST) failures += "dark=$dark $n = ${"%.2f".format(c)}"
            }
            // Акцентът (денят, „след N дни“) върху хартията на листа.
            val paper = if (dark) paletteScheme(ThemePalette.NIGHT, true).surfaceContainerHigh else org.chyavorec.app.ui.screens.events.LeafPaper
            if (ratio(t.accent, paper) < ColorMath.MIN_TEXT_CONTRAST) failures += "dark=$dark accent/paper"
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /** „Нощ“ има свои конци и корици — не бордо и злато. */
    @Test fun nightHasItsOwnThreadsAndCovers() {
        for (dark in listOf(false, true)) {
            assertNotEquals(null, paletteThread(ThemePalette.NIGHT, dark))
            assertNotEquals(ShevitsaPalettes.ribbon(dark), ShevitsaPalettes.ribbon(dark, ThemePalette.NIGHT))
            assertNotEquals(Brand.Gold, paletteRevealEdge(ThemePalette.NIGHT, dark))
        }
        val others = (ThemePalette.entries - ThemePalette.NIGHT).flatMap { it.coverAnchors.toList() }.toSet()
        assertTrue(ThemePalette.NIGHT.coverAnchors.none { it in others })
        assertEquals(ThemeStyle(ThemePalette.NIGHT, oledBlack = true), ThemeStyle.decode("NIGHT+oled"))
    }

    /** Мострите в настройките: четири в ред, ако се побират; иначе две по две; иначе една под друга. */
    @Test fun palettePickerColumns() {
        assertEquals(4, PalettePickerLayout.columns(4) { true })
        assertEquals(2, PalettePickerLayout.columns(4) { it <= 2 })
        assertEquals(1, PalettePickerLayout.columns(4) { false })
        assertEquals(3, PalettePickerLayout.columns(3) { true })
        assertEquals(2, PalettePickerLayout.columns(3) { it == 2 })
    }
}
