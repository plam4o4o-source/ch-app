package org.chyavorec.data

import org.chyavorec.TestUtil
import org.chyavorec.data.site.ContactsExtractor
import org.chyavorec.data.site.HtmlContentExtractor
import org.chyavorec.data.site.LibraryHoursExtractor
import org.chyavorec.data.site.SiteJsonParser
import org.chyavorec.data.site.SiteLinkClassifier
import org.chyavorec.domain.model.ContactPerson
import org.chyavorec.domain.model.Contacts
import org.chyavorec.domain.model.ContentBlock
import org.chyavorec.domain.model.DocumentKind
import org.chyavorec.domain.model.OpenInterval
import org.chyavorec.domain.model.OpeningHours
import org.chyavorec.domain.model.SiteSection
import org.chyavorec.domain.model.Stat
import org.chyavorec.domain.model.TextRun
import org.chyavorec.domain.model.plainText
import org.jsoup.Jsoup
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Тестове върху РЕАЛНИ файлове от chyavorec.org (plam4o4o-source/site-yavorec). */
class SiteParsingTest {
    private val base = "https://chyavorec.org"
    private val parser = SiteJsonParser(base)
    private val fallback = Contacts("НЧ", null, emptyList(), emptyList(), listOf("fallback@abv.bg"), base, null, emptyList(), "q", false, null)

    @Test fun parsesNewsJsonWithPublicLinksFromRss() {
        val links = parser.parseRssLinks(TestUtil.resource("site-rss.xml"))
        val news = parser.parseNews(TestUtil.resource("site-news.json"), links)
        assertEquals(3, news.size)
        val first = news[0]
        assertTrue(first.title.startsWith("45-ти общински фолклорен събор"))
        assertEquals("https://chyavorec.org/news/45-ti-obshtinski-folkloren-sabor-na-narodnoto-tvorchestvo-ot-timok-do", first.url)
        assertEquals("Състави", first.category)
        assertTrue(first.imageUrl!!.startsWith("https://chyavorec.org/assets/uploads/news/"))
        assertTrue(first.contentBlocks.plainText().contains("Този събор е много повече от културно събитие"))
        assertEquals(LocalDate.of(2026, 8, 30).atStartOfDay(java.time.ZoneId.of("Europe/Sofia")).toInstant().toEpochMilli(), first.publishedAtMillis)
        // подредени от най-новата
        assertTrue(news.zipWithNext().all { (a, b) -> (a.publishedAtMillis ?: 0) >= (b.publishedAtMillis ?: 0) })
    }

    @Test fun newsWithoutRssFallsBackToNewsPage() {
        val news = parser.parseNews(TestUtil.resource("site-news.json"), emptyMap())
        assertEquals("https://chyavorec.org/news", news[0].url)
    }

    @Test fun annualCalendarRollsToNextOccurrence() {
        val events = parser.parseEvents(TestUtil.resource("site-index.json"), LocalDate.of(2026, 9, 26))
        assertEquals(8, events.size)
        val spin = events.first()
        // Декемврийските са още тази година, януарските — догодина.
        assertEquals("Световен ден за борба срещу СПИН", spin.title)
        assertEquals("2026-12-01", spin.date)
        assertEquals("Читалище", spin.category)
        val bogoyavlenie = events.first { it.title == "Богоявление" }
        assertEquals("2027-01-06", bogoyavlenie.date)
        assertEquals("Народен обичай", bogoyavlenie.category)
        assertTrue(bogoyavlenie.recurring)
        assertEquals("https://chyavorec.org/events", bogoyavlenie.sourceUrl)
    }

    /** Мястото идва от сайта (поле „place“ в index.json); без него или празно — null. */
    @Test fun eventPlaceFromIndex() {
        val events = parser.parseEvents(TestUtil.resource("site-index.json"), LocalDate.of(2026, 9, 26))
        assertEquals(
            "НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец",
            events.first { it.title == "Световен ден за борба срещу СПИН" }.place,
        )
        assertNull(events.first { it.title == "Богоявление" }.place)
        val blank = """{"docs":[{"id":"e","type":"event","title":"Сбирка","day":"05","monthNum":"10","place":"  "}]}"""
        assertNull(parser.parseEvents(blank, LocalDate.of(2026, 9, 26)).single().place)
        val trimmed = """{"docs":[{"id":"e","type":"event","title":"Сбирка","day":"05","monthNum":"10","place":" Голям салон "}]}"""
        assertEquals("Голям салон", parser.parseEvents(trimmed, LocalDate.of(2026, 9, 26)).single().place)
    }

    /** Часът идва от сайта (поле „time“ в index.json), винаги като HH:mm; без него, празен или невалиден — null. */
    @Test fun eventTimeFromIndex() {
        fun time(field: String) = parser.parseEvents(
            """{"docs":[{"id":"e","type":"event","title":"Сбирка","day":"05","monthNum":"10"$field}]}""",
            LocalDate.of(2026, 9, 26),
        ).single().time
        assertEquals("18:30", time(""","time":"18:30""""))
        assertEquals("18:30", time(""","time":"18.30""""))
        assertEquals("09:05", time(""","time":"9:05""""))
        assertNull(time(""))
        assertNull(time(""","time":"""""))
        assertNull(time(""","time":"  """"))
        assertNull(time(""","time":"вечерта""""))
        // Календарът на сайта без часове — както досега.
        assertTrue(parser.parseEvents(TestUtil.resource("site-index.json"), LocalDate.of(2026, 9, 26)).all { it.time == null })
    }

    @Test fun nextOccurrenceOnTheSameDayIsToday() {
        assertEquals(LocalDate.of(2026, 1, 6), parser.nextOccurrence(1, 6, LocalDate.of(2026, 1, 6)))
        assertEquals(LocalDate.of(2028, 2, 29), parser.nextOccurrence(2, 29, LocalDate.of(2027, 3, 1)))
        assertEquals(LocalDate.of(2027, 2, 28), parser.nextOccurrence(2, 29, LocalDate.of(2026, 3, 1)))
    }

    @Test fun searchIndexAndPublications() {
        val docs = parser.parseIndex(TestUtil.resource("site-index.json"))
        assertEquals(21, docs.size)
        val about = docs.first { it.id == "page-about" }
        assertEquals("https://chyavorec.org/about", about.url)
        val pubs = parser.publications(docs)
        assertEquals(2, pubs.size)
        assertEquals("https://chyavorec.org/vestnik/baba_damjana_razkazva.pdf", pubs[0].url)
        assertEquals(DocumentKind.PUBLICATION, pubs[0].kind)
    }

    @Test fun filesJson() {
        val files = parser.parseFiles(TestUtil.resource("site-files.json"))
        assertEquals(3, files.size)
        val report = files.first { it.title == "Отчет за дейност 2025" }
        assertEquals("https://chyavorec.org/assets/uploads/files/f-msupekcxhslk-5_Otchet-D-2025.pdf", report.url)
        assertEquals("Годишни отчети", report.category)
        assertEquals("393.1 KB", report.size)
    }

    @Test fun extractsRealPageContent() {
        val doc = Jsoup.parse(TestUtil.resource("site-about.html"), base)
        val ex = HtmlContentExtractor(base)
        assertEquals("За нас", ex.title(doc))
        val blocks = ex.extract(doc)
        val text = blocks.plainText()
        assertTrue(text.contains("обществена организация с нестопанска цел"))
        assertTrue(text.contains("1922"), "броячите получават стойността от data-target")
        assertTrue(text.contains("7200"))
        assertTrue(text.contains("Пламен Христов"))
        assertFalse(text.contains("function("), "скриптовете не са съдържание")
        assertFalse(text.contains("Начало\nНовини"), "навигацията не е съдържание")
        assertTrue(blocks.none { it is ContentBlock.Image && (it.url.contains("logo-256") || it.url.endsWith("/x")) })
    }

    /** Броячите на „За нас“ — число и надпис по двойки, а не слепено „1922Година на основаване“. */
    @Test fun aboutCountersArePairsNotGluedText() {
        val doc = Jsoup.parse(TestUtil.resource("site-about.html"), base)
        val blocks = HtmlContentExtractor(base) { 2026 }.extract(doc)
        val stats = blocks.filterIsInstance<ContentBlock.Stats>().single()
        assertEquals(
            listOf(
                Stat("1922", "Година на основаване"),
                Stat("104", "Години история"),
                Stat("7200+", "Тома в библиотеката"),
                Stat("2", "Активни групи"),
            ),
            stats.items,
        )
        val text = blocks.plainText()
        listOf("1922Година", "104Години", "7200Тома", "2Активни").forEach { assertFalse(text.contains(it), "слепено: $it") }
        // Описанието преди броячите и разделът след тях остават.
        val i = blocks.indexOf(stats)
        assertTrue((blocks[i - 1] as ContentBlock.Paragraph).plainText.startsWith("Народно читалище „Васил Левски – 1922“ е"))
        assertEquals(ContentBlock.Paragraph(listOf(TextRun("Нашата мисия"))), blocks[i + 1])
    }

    @Test fun countersFollowTheSiteScript() {
        val html = """
            <div id="hp"><div class="hp-inner">
              <p>Читалището пази паметта на селото повече от век — ето го в числа.</p>
              <div class="ab-hero-stats">
                <div class="ab-hero-stat"><span class="ab-hero-stat-num" data-target="104" data-founded-year="1922">0</span><span class="ab-hero-stat-label">Години история</span></div>
                <div class="ab-hero-stat"><span class="ab-hero-stat-num" data-target="7200" data-suffix="+">0</span><span class="ab-hero-stat-label">Тома</span></div>
              </div>
              <p>Броят ни е <span data-target="12">0</span>души в хора.</p>
              <div class="one"><div class="section"><h2>Самодейци</h2><p>Групата има <span data-target="30">0</span>участници.</p></div></div>
            </div></div>
        """.trimIndent()
        val blocks = HtmlContentExtractor(base) { 2030 }.extract(Jsoup.parse(html, base))
        // „Години история“ — от годината на основаване, както скриптът на сайта (не застарялото 104).
        assertEquals(
            ContentBlock.Stats(listOf(Stat("108", "Години история"), Stat("7200+", "Тома"))),
            blocks.filterIsInstance<ContentBlock.Stats>().single(),
        )
        // Брояч в изречение — с интервал след числото, без двойни интервали; раздел с един брояч не е „брояч“.
        val paragraphs = blocks.filterIsInstance<ContentBlock.Paragraph>().map { it.plainText }
        assertTrue("Броят ни е 12 души в хора." in paragraphs, paragraphs.toString())
        assertTrue("Групата има 30 участници." in paragraphs, paragraphs.toString())
        assertEquals(ContentBlock.Heading(2, "Самодейци"), blocks.filterIsInstance<ContentBlock.Heading>().single())
    }

    @Test fun extractsRealContacts() {
        val doc = Jsoup.parse(TestUtil.resource("site-kontakti.html"), base)
        val c = ContactsExtractor(base, fallback).extract(doc, "$base/kontakti")
        assertTrue(c.fromSite)
        assertEquals("пл. 9-ти Септември 3, с. Яворец, общ. Габрово, обл. Габрово · ПК 5334", c.address)
        assertEquals(listOf("chitalishte_yavorec@abv.bg"), c.emails)
        assertTrue(c.phones.isEmpty(), "сайтът не публикува телефон — не се измисля")
        assertEquals(listOf(ContactPerson("Председател", "Пламен Христов"), ContactPerson("Секретар", "Даниела Цвяткова")), c.persons)
        assertEquals("Понеделник: 08:00 – 16:30", c.workingHours.first())
        assertTrue(c.workingHours.contains("Петък: 08:00 – 16:00"))
        assertTrue(c.workingHours.contains("Неделя: Почивен ден"))
        assertEquals(7, c.workingHours.size)
    }

    /** Страницата от 5 дек. 2026: телефоните (tel: и текст) — по веднъж, в реда на сайта, и всеки при своето лице. */
    @Test fun extractsContactPhonesOnceEach() {
        val doc = Jsoup.parse(TestUtil.resource("site-kontakti-phones.html"), base)
        val c = ContactsExtractor(base, fallback).extract(doc, "$base/kontakti")
        assertEquals(listOf("0897 284 168", "0878 911 273"), c.phones)
        assertEquals(
            listOf(ContactPerson("Председател", "Пламен Христов", "0897 284 168"), ContactPerson("Секретар", "Даниела Цвяткова", "0878 911 273")),
            c.persons,
        )
        assertEquals(listOf("chitalishte_yavorec@abv.bg"), c.emails)
        assertEquals(7, c.workingHours.size)
    }

    /**
     * Страницата „Библиотека“ от 5 дек. 2026 (копие на library/index.html): работното време на
     * библиотеката — понеделник–петък 08:00–12:00, различно от читалищното в „Контакти“.
     */
    @Test fun extractsRealLibraryHours() {
        val doc = Jsoup.parse(TestUtil.resource("site-library.html"), base)
        val lines = LibraryHoursExtractor(base).extract(doc)
        assertEquals(
            listOf(
                "Понеделник: 08:00 – 12:00", "Вторник: 08:00 – 12:00", "Сряда: 08:00 – 12:00", "Четвъртък: 08:00 – 12:00",
                "Петък: 08:00 – 12:00", "Събота: Почивен ден", "Неделя: Почивен ден",
            ),
            lines,
        )
        val hours = assertNotNull(OpeningHours.parse(lines))
        for (d in DayOfWeek.entries.take(5)) assertEquals(listOf(OpenInterval(LocalTime.of(8, 0), LocalTime.of(12, 0))), hours.intervalsOn(d), "$d")
        assertFalse(hours.isOpenOn(LocalDate.of(2026, 12, 5)))
        // Не е работното време на читалището (страницата „Контакти“).
        val centre = OpeningHours.parse(ContactsExtractor(base, fallback).extract(Jsoup.parse(TestUtil.resource("site-kontakti.html"), base), "x").workingHours)
        assertNotEquals(centre, hours)
    }

    /** Само разделът „Работно време“: дни от други раздели не се смесват; без раздела — празно. */
    @Test fun libraryHoursOnlyFromTheirSection() {
        val page = """<div id='hp'><div id='hp-inner'>
            <h2>Клубове</h2><p>Петък</p><p>17:00 – 19:00</p>
            <div>⏰ Работно време</div>
            <table><tr><td>Понеделник</td><td>09:00 – 13:00</td></tr>
            <tr><td>Вторник</td><td>Почивен ден</td></tr></table>
            <div>Правила</div><p>Неделя</p><p>10:00 – 11:00</p></div></div>"""
        assertEquals(listOf("Понеделник: 09:00 – 13:00", "Вторник: Почивен ден"), LibraryHoursExtractor(base).extract(Jsoup.parse(page, base)))
        assertEquals(emptyList(), LibraryHoursExtractor(base).extract(Jsoup.parse("<div id='hp'><div id='hp-inner'><p>Понеделник: 09:00 – 13:00</p></div></div>", base)))
    }

    @Test fun contactsFallbackWhenNothingFound() {
        val doc = Jsoup.parse("<div id='hp'><div class='hp-inner'><p>Страницата се обновява. Моля, заповядайте отново по-късно.</p></div></div>", base)
        assertEquals(fallback, ContactsExtractor(base, fallback).extract(doc, "x"))
    }

    @Test fun classifiesSiteSections() {
        assertEquals(SiteSection.ABOUT, SiteLinkClassifier.link("За нас", "/about", base).kind)
        assertEquals(SiteSection.EXHIBITION, SiteLinkClassifier.link("Изложба", "/fotodokumentalna-izlozhba", base).kind)
        assertEquals(SiteSection.ENSEMBLE, SiteLinkClassifier.link("Ансамбъл", "/yavorski-hlapeta", base).kind)
        assertEquals(SiteSection.NEWS, SiteLinkClassifier.link("Новина", "/news/abc", base).kind)
        assertEquals(SiteSection.DIGITAL_CLUB, SiteLinkClassifier.link("Дигитален клуб", "/digital", base).kind)
        assertEquals("https://chyavorec.org/library", SiteLinkClassifier.link("Библиотека", "/library", base).url)
    }
}
