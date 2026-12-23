package org.chyavorec.data.yavora

import org.chyavorec.domain.model.SiteSearchDoc
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Равенство с `javora/javora-retrieve.js` върху истинските данни на сайта ([YavoraFixture]). */
class YavoraRetrieverTest {
    private val expected = YavoraFixture.expected
    private val today = LocalDate.parse(expected.today)
    private val retriever = YavoraRetriever.build(YavoraFixture.docs, YavoraFixture.quick)

    private fun top(q: String, n: Int = 1) = retriever.find(q, today).take(n).joinToString(" | ") { it.title }

    @Test fun everyQuestionFindsTheSameTextsInTheSameOrderWithTheSameScore() {
        assertTrue(expected.find.size >= 30)
        for (e in expected.find) {
            val hits = retriever.find(e.q, today)
            assertEquals(e.hits.map { it.title }, hits.map { it.title }, e.q)
            e.hits.zip(hits).forEach { (want, got) ->
                assertEquals(want.score, got.score ?: 0.0, 1e-6, "${e.q}: ${want.title}")
                assertEquals(if (want.url.startsWith("/")) YavoraFixture.BASE + want.url else want.url, got.url, e.q)
                assertEquals(listOf(want.kind, want.date, want.length), listOf(got.kind, got.date, got.text.length), "${e.q}: ${want.title}")
                assertEquals(want.snippet, YavoraRetriever.snippet(got.text, e.q, title = got.title), "${e.q}: ${want.title}")
            }
        }
    }

    @Test fun periodsAreTheSame() {
        for (p in expected.period) {
            assertEquals(p.range, YavoraRetriever.period(p.q, LocalDate.parse(p.today))?.toList().orEmpty(), "${p.q} / ${p.today}")
        }
    }

    @Test fun stemsAreTheSame() {
        val stems = (YavoraFixture.docs.map { it.title } + YavoraFixture.quick.map { it.title }).flatMap(YavoraRetriever::terms).distinct()
        assertEquals(expected.stems, stems)
    }

    // javora-ai.test.js: „откъси: въпросите намират правилната страница“
    @Test fun questionsFindTheRightPage() {
        val q = "Къде гостува фолклорната група през септември?"
        assertTrue("Водица" in top(q))
        assertTrue("Председател" in top("Кой е председател на читалището?"))
        assertTrue("внос" in top("Колко струва членството?"))
        assertTrue("Връзка с читалището" in top("С кого да се свържа ако искам да пея в групата", 2))
        assertTrue(retriever.find("ще и на", today).isEmpty())
        assertTrue(retriever.find("декларации за частни интереси", today).none { it.title.startsWith("Декларации") })
        for (text in listOf(q, "читалище Яворец история театър библиотека")) {
            assertTrue(retriever.find(text, today).sumOf { it.text.length } < 11000)
        }
    }

    // javora-ai.test.js: „период: месец, сезон, година“
    @Test fun periodOfMonthSeasonAndYear() {
        assertEquals("2026-09-01" to "2026-09-31", YavoraRetriever.period("през септември", today))
        assertEquals("2025-09-01", YavoraRetriever.period("през септември", LocalDate.parse("2026-03-01"))?.first)
        assertEquals("2026-09-01" to "2026-11-31", YavoraRetriever.period("тази есен", today))
        assertEquals("2025-01-01" to "2025-12-31", YavoraRetriever.period("през 2025 г.", today))
        assertNull(YavoraRetriever.period("кой е председател", today))
    }

    @Test fun eventsHaveTheirRealDateFromTheYearOfTheCalendar() {
        val christmas = YavoraFixture.docs.first { it.title.startsWith("Коледа — Дядо Коледа") }
        assertEquals("--12-18 –23", christmas.date)
        assertEquals(2026, christmas.year)
        fun dateOf(docs: List<SiteSearchDoc>) =
            assertNotNull(YavoraRetriever.build(docs, emptyList()).find("Дядо Коледа", today).firstOrNull { it.kind == "събитие" }).date
        assertEquals("18 декември 2026 г.", dateOf(listOf(christmas)))
        // Кеш от по-стара версия: без годината — тя е тази на последната новина; и без новини — без дата.
        val news = SiteSearchDoc("n", "news", "Новина", "u", text = "Нещо", date = "2026-12-21")
        assertEquals("18 декември 2026 г.", dateOf(listOf(christmas.copy(year = null), news)))
        assertEquals("", dateOf(listOf(christmas.copy(year = null))))
    }

    @Test fun snippetIsTheBestSentenceWithinTheLimit() {
        val text = "Заглавие тук. На 5 май 2026 г. в с. Яворец гостува д-р. Иванов от Габрово. Ансамбълът спечели награда на събора във Водица."
        assertEquals(
            listOf("Заглавие тук.", "На 5 май 2026 г. в с. Яворец гостува д-р. Иванов от Габрово.", "Ансамбълът спечели награда на събора във Водица."),
            YavoraRetriever.sentences(text),
        )
        assertEquals("Ансамбълът спечели награда на събора във Водица.", YavoraRetriever.snippet(text, "какви награди има"))
        val cut = YavoraRetriever.snippet("дума ".repeat(100), "нещо", max = 50)
        assertTrue(cut.length <= 51 && cut.endsWith("дума…"), cut)
        assertEquals("", YavoraRetriever.snippet("", "нещо"))
    }

    @Test fun emptyDataFindsNothing() {
        assertTrue(YavoraRetriever.build(emptyList(), emptyList()).find("Кой е председател?", today).isEmpty())
    }
}
