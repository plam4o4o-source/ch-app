package org.chyavorec.app.ui.components

import org.chyavorec.domain.model.TextRun
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** Абзаците от сайта (пренос `<br>` след дълъг ред — нов абзац) и кога има буквица. */
class ArticleTextTest {
    private fun text(parts: List<List<TextRun>>) = parts.map { p -> p.joinToString("") { it.text } }

    private val first = "Групата за народни танци при НЧ „Васил Левски – 1922“ с. Яворец с ръководител Ради Мирчев, достойно участие във фолклорния фестивал „Врабево в ритми“ 2026"
    private val second = "С много настроение, талант и любов към българския фолклор Групата за народни танци взе участие в Третия фолклорен фестивал."

    @Test fun aBreakAfterALongLineStartsANewParagraph() {
        val parts = ArticleText.paragraphs(listOf(TextRun("$first\n$second")))
        assertEquals(listOf(first, second), text(parts))
    }

    @Test fun shortLinesStayTogetherAsLineBreaks() {
        val verse = "Хубава си, моя горо,\nмиловидна, моя мила,\nкой те види, той те люби"
        val address = "НЧ „Васил Левски – 1922“\nс. Яворец\nобщина Троян"
        assertEquals(listOf(verse), text(ArticleText.paragraphs(listOf(TextRun(verse)))))
        assertEquals(listOf(address), text(ArticleText.paragraphs(listOf(TextRun(address)))))
    }

    @Test fun anEmptyLineIsAlwaysAParagraphBreak() {
        assertEquals(listOf("Кратко.", "Още."), text(ArticleText.paragraphs(listOf(TextRun("Кратко.\n\nОще.")))))
    }

    @Test fun formattingAndLinksKeepTheirRuns() {
        val runs = listOf(
            TextRun("$first\nВиж "),
            TextRun("снимките", url = "https://chyavorec.org/galeriya"),
            TextRun(" и "),
            TextRun("програмата", bold = true),
            TextRun("."),
        )
        val parts = ArticleText.paragraphs(runs)
        assertEquals(2, parts.size)
        assertEquals(listOf(TextRun(first)), parts[0])
        assertEquals("https://chyavorec.org/galeriya", parts[1][1].url)
        assertTrue(parts[1][3].bold)
        assertEquals("Виж снимките и програмата.", parts[1].joinToString("") { it.text })
    }

    @Test fun withoutBreaksTheSameRunsComeBack() {
        val runs = listOf(TextRun(first))
        assertSame(runs, ArticleText.paragraphs(runs).single())
    }

    @Test fun dropCapOnlyForALongParagraphStartingWithALetter() {
        assertTrue(ArticleText.dropCapFits(listOf(TextRun("$first $second"))))
        assertTrue(ArticleText.dropCapFits(listOf(TextRun("The community centre's folk dance group took part in the third folklore festival in Vrabevo, with dancers of all ages, a live band and a big, warm audience from the whole region."))))
        assertFalse(ArticleText.dropCapFits(listOf(TextRun("Кратко съобщение за събранието."))), "кратък абзац")
        assertFalse(ArticleText.dropCapFits(listOf(TextRun("„Врабево в ритми“ $first"))), "започва с кавички")
        assertFalse(ArticleText.dropCapFits(listOf(TextRun("2026 $first"))), "започва с цифра")
        assertFalse(ArticleText.dropCapFits(listOf(TextRun("В "), TextRun("сайта", url = "https://chyavorec.org"), TextRun(" $first"))), "с връзка")
        assertFalse(ArticleText.dropCapFits(listOf(TextRun("НЧ „Васил Левски – 1922“ – с. Яворец се включва $first"))), "съкращение")
        assertFalse(ArticleText.dropCapFits(emptyList()))
    }

    @Test fun dropCapShrinksOrDisappearsWithALargeFont() {
        // Колона 371 dp при xhdpi (742 px): нормален шрифт (ред 50 px) и 1.3× — три реда.
        assertEquals(3, ArticleText.dropCapLines(50f, 742f))
        assertEquals(3, ArticleText.dropCapLines(65f, 742f))
        // 2× — два реда (иначе до нея остава тясна ивица текст).
        assertEquals(2, ArticleText.dropCapLines(100f, 742f))
        // Съвсем тясно — без буквица.
        assertEquals(0, ArticleText.dropCapLines(100f, 300f))
        assertEquals(0, ArticleText.dropCapLines(0f, 742f))
    }
}
