package org.chyavorec.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import org.chyavorec.app.ui.components.BLACK_TEXT_VEIL
import org.chyavorec.app.ui.components.INK_TEXT_VEIL
import org.chyavorec.app.ui.components.STATUS_PILL_ALPHA
import org.chyavorec.app.ui.components.VeilStop
import org.chyavorec.app.ui.components.coverColor
import org.chyavorec.app.ui.components.photoVeilStops
import org.chyavorec.app.ui.screens.catalog.SpineText
import org.chyavorec.domain.model.CatalogBook
import org.junit.Test
import kotlin.test.assertTrue

/**
 * Дребният текст (WCAG AA — 4.5:1) върху всеки фон, на който се появява:
 * - златото/акцентът и основният цвят (етикети над секции, дати, „Следващ срок“, бутони-текст);
 * - статусите „Налична“ / „Заета“ / „Скоро срок“ / „Просрочена“ като текст и в етикета си
 *   (собствен фон — [STATUS_PILL_ALPHA] от цвета — над повърхността или контейнера).
 * Фоновете са всички повърхности и контейнери на палитрата (светла и тъмна).
 */
class SmallTextContrastTest {
    private fun ratio(fg: Color, bg: Color) = ColorMath.contrast(fg.toArgb(), bg.toArgb())

    private fun MutableList<String>.check(name: String, fg: Color, bg: Color) {
        val c = ratio(fg, bg)
        if (c < ColorMath.MIN_TEXT_CONTRAST) add("$name = ${"%.2f".format(c)}")
    }

    @Test fun smallAccentAndStatusTextIsReadableOnEverySurface() {
        val failures = mutableListOf<String>()
        for (palette in ThemePalette.entries) {
            for (dark in listOf(false, true)) {
                val s = paletteScheme(palette, dark)
                val p = "$palette/${if (dark) "dark" else "light"}"
                val surfaces = listOf(
                    "background" to s.background, "surface" to s.surface,
                    "lowest" to s.surfaceContainerLowest, "low" to s.surfaceContainerLow, "container" to s.surfaceContainer,
                    "high" to s.surfaceContainerHigh, "highest" to s.surfaceContainerHighest,
                )
                // Статусите на палитрата (общите StatusColors; в „Нощ“ — нейните).
                val tones = paletteStatus(palette, dark)
                val status = listOf("ok" to tones.ok, "warn" to tones.warn, "bad" to tones.bad)
                for ((bgName, bg) in surfaces) {
                    failures.check("$p accent/$bgName", paletteAccent(palette, dark), bg)
                    failures.check("$p primary/$bgName", s.primary, bg)
                    failures.check("$p secondary/$bgName", s.secondary, bg)
                    for ((n, c) in status) {
                        failures.check("$p $n/$bgName", c, bg)
                        failures.check("$p $n pill/$bgName", c, c.copy(alpha = STATUS_PILL_ALPHA).compositeOver(bg))
                    }
                }
                // Датата в значката на събитие (плътна — бордо с пергамент в „Яворец“).
                val (badge, onBadge) = paletteDateBadge(palette, dark)
                failures.check("$p date badge", onBadge, badge)
                // Избраният филтър (FilterChip) — в златния контейнер, като индикатора в лентата.
                failures.check("$p selected chip", s.onPrimaryContainer, s.primaryContainer)
                // „Просрочено“ на червената карта в „Начало“ — етикетът е в цвета на текста ѝ.
                val err = s.errorContainer
                failures.check("$p overdue pill/errorContainer", s.onErrorContainer, s.onErrorContainer.copy(alpha = STATUS_PILL_ALPHA).compositeOver(err))
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /**
     * Въвеждането е винаги на тъмен фон (мастило → бордо): бутонът е злато с мастило, а не
     * основният цвят на темата — в светла тема той беше #785A10 върху бордо (1.76:1).
     */
    @Test fun onboardingButtonsAreReadableOnTheDarkGradient() {
        val failures = mutableListOf<String>()
        failures.check("button text", Brand.Ink, Brand.Gold)
        for ((n, bg) in listOf("ink" to Brand.Ink, "burgundy" to Brand.Burgundy)) {
            failures.check("outlined text/$n", Brand.Parchment, bg)
            failures.check("skip/$n", Brand.GoldLight, bg)
            // Бутонът и рамката му се различават от фона (не-текстов контраст, 3:1).
            if (ratio(Brand.Gold, bg) < 3.0) failures += "gold/$n = ${"%.2f".format(ratio(Brand.Gold, bg))}"
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
        assertTrue(ratio(Brand.GoldText, Brand.Burgundy) < 3.0)
    }

    /** Плътността на воала на височина [at] от [height] (по спирките му, с равномерно преливане между тях). */
    private fun alphaAt(stops: List<VeilStop>, at: Float, height: Float): Float {
        val f = at / height
        val next = stops.indexOfFirst { it.fraction >= f }.coerceAtLeast(1)
        val a = stops[next - 1]
        val b = stops[next]
        val t = if (b.fraction > a.fraction) (f - a.fraction) / (b.fraction - a.fraction) else 1f
        return a.alpha + (b.alpha - a.alpha) * t
    }

    /**
     * Текст върху снимка: и бяла снимка отдолу не го прави нечетим. Албумът на „Начало“ — заглавие (пергамент) и
     * брой снимки под него (светло злато), на един и на два реда; прегледът — бял текст в горната лента, чак до долния край на бутоните.
     */
    @Test fun textOverAWhitePhotoIsReadable() {
        val failures = mutableListOf<String>()
        // Височините са в dp: 28 над текста, заглавие 28 на ред, броят 20, отстъп 12 отдолу.
        for (lines in 1..2) {
            val height = 28f + 28f * lines + 20f + 12f
            val stops = photoVeilStops(height, fade = 28f, text = INK_TEXT_VEIL, edge = 0.82f, up = true)
            failures.check("албум, заглавие на $lines", Brand.Parchment, Brand.Ink.copy(alpha = alphaAt(stops, 28f, height)).compositeOver(Color.White))
            failures.check("албум, брой под $lines", Brand.GoldLight, Brand.Ink.copy(alpha = alphaAt(stops, 28f + 28f * lines, height)).compositeOver(Color.White))
        }
        // Горната лента: 24 системна + 8 + 48 бутон и 32 преливане под него.
        val height = 24f + 8f + 48f + 32f
        val stops = photoVeilStops(height, fade = 32f, text = BLACK_TEXT_VEIL, edge = 0.7f, up = false)
        for (at in listOf(24f, 52f, 80f)) {
            failures.check("преглед на $at dp", Color.White, Color.Black.copy(alpha = alphaAt(stops, at, height)).compositeOver(Color.White))
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /** Заглавието и авторът (8 sp) по гръбчетата на рафта — върху цвета на всеки раздел. */
    @Test fun spineTextIsReadableInEverySection() {
        val failures = mutableListOf<String>()
        for (section in 0..9) {
            val base = coverColor(CatalogBook(inv = 1, author = "Вазов, Иван", title = "Под игото", udc = "$section"))
            failures.check("раздел $section", SpineText.compositeOver(base), base)
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /** Числата от анализа (за отчета): старите стойности не минаваха, новите — да. */
    @Test fun oldGoldAndWarnFailedWhereTheNewOnesPass() {
        val highest = Color(0xFFE9E0D1)
        assertTrue(ratio(Brand.GoldDark, highest) < ColorMath.MIN_TEXT_CONTRAST)
        assertTrue(ratio(Brand.GoldText, highest) >= ColorMath.MIN_TEXT_CONTRAST)
        val oldWarn = Color(0xFF9A5B00)
        val cream = Brand.Cream
        assertTrue(ratio(oldWarn, oldWarn.copy(alpha = 0.14f).compositeOver(cream)) < ColorMath.MIN_TEXT_CONTRAST)
        assertTrue(ratio(StatusColors.WarnLight, StatusColors.WarnLight.copy(alpha = STATUS_PILL_ALPHA).compositeOver(cream)) >= ColorMath.MIN_TEXT_CONTRAST)
    }
}
