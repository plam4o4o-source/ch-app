package org.chyavorec.data.yavora

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.runCurrent
import org.chyavorec.TestUtil
import org.chyavorec.core.FixedClock
import org.chyavorec.data.catalog.CatalogSearchEngine
import org.chyavorec.data.catalog.CatalogSearcher
import org.chyavorec.data.catalog.EngineCatalogSearcher
import org.chyavorec.data.catalog.KatalogParser
import org.chyavorec.data.site.QuickAnswer
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.CatalogQuery
import org.chyavorec.domain.model.CatalogSnapshot
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.SiteSearchDoc
import java.time.Instant
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Собствените отговори на ЯВОРА — същите като `composeAnswer` на сайта (случаите от javora-search.test.js и [YavoraFixture]). */
class YavoraLocalBrainTest {
    private fun clock(day: String) = FixedClock(Instant.parse("${day}T10:00:00Z"))

    private fun brain(
        day: String = "2026-12-23",
        docs: List<SiteSearchDoc> = YavoraFixture.docs,
        events: List<Event> = YavoraFixture.events,
        quick: List<QuickAnswer> = YavoraFixture.quick,
        catalog: CatalogSearcher? = null,
    ) = YavoraLocalBrain({ quick }, { docs }, { events }, { catalog }, clock(day))

    // ── Данните от javora-search.test.js, раздел 14 ──
    private fun event(id: String, title: String, text: String, date: String?, month: String, end: String? = null) =
        Event(id, title, date, description = text, sourceUrl = "https://chyavorec.org/events", endDate = end, month = month)

    private val calendar = listOf(
        event("ev1", "Никулден", "Курбан за Никулден", "2026-12-06", "2026-12"),
        event("ev2", "Коледен концерт", "Концерт на децата", "2026-12-20", "2026-12"),
        event("ev3", "Бабинден", "Народен обичай", "2026-01-21", "2026-01"),
        event("ev4", "Лазаруване", "Без точна дата", null, "2026-04"),
    )
    private val pages = listOf(
        SiteSearchDoc("h1", "history", "История на читалището", "https://chyavorec.org/history", text = "Читалището е основано през 1922 година."),
        SiteSearchDoc("d1", "document", "Устав", "https://chyavorec.org/load", text = "Основен вътрешен документ на читалището."),
    )
    private fun small(catalog: CatalogSearcher? = null) = brain("2026-12-05", pages, calendar, catalog = catalog) // събота

    private fun book(inv: Long, title: String, author: String, department: String, available: Boolean, year: String = "2000", registered: String = "2020-01-01") =
        CatalogBook(inv, author, title, department = department, available = available, year = year, registeredOn = registered, docType = "книга")

    private val shelf = EngineCatalogSearcher(
        CatalogSearchEngine(
            CatalogSnapshot(
                "Библиотека", "Яворец", "2026-12-20",
                listOf(
                    book(1, "Под игото", "Вазов, Иван", "за възрастни", false, "1995"),
                    book(2, "Под игото", "Вазов, Иван", "за възрастни", true, "1995"),
                    book(3, "Чичовци", "Вазов, Иван", "за възрастни", false),
                    book(4, "Ян Бибиян", "Пелин, Елин", "за деца", true, "2010", "2026-12-01"),
                    book(5, "Пипи Дългото чорапче", "Линдгрен, Астрид", "за деца", false, "2015"),
                    book(6, "Село Яворец", "Христов, Пламен", "краеведски", true, "2024", "2026-11-01"),
                ),
                emptyList(),
            ),
        ),
    )

    private val YavoraLocalAnswer.name: String get() = this::class.simpleName!!

    @Test fun answersLikeTheSite() = runTest {
        for (e in YavoraFixture.expected.chat) {
            val a = brain().answer(e.q)
            assertEquals(e.kind, a.name, e.q)
            assertEquals(e.full, a.offer == YavoraAiOffer.FULL, "BgGPT: ${e.q}")
            when (a) {
                is YavoraLocalAnswer.Quick -> assertEquals(e.title, a.answer.title, e.q)
                is YavoraLocalAnswer.Events -> assertEquals(e.rows, a.events.ifEmpty { a.upcoming }.map { it.title }, e.q)
                is YavoraLocalAnswer.When -> assertEquals(e.rows, listOf(a.event.title), e.q)
                is YavoraLocalAnswer.Near -> assertEquals(e.rows, a.hits.map { it.source.title }, e.q)
                is YavoraLocalAnswer.Results -> assertEquals(e.rows, a.pages.map { it.source.title }, e.q)
                else -> Unit
            }
        }
    }

    @Test fun smallTalk() = runTest {
        val b = small()
        assertEquals(YavoraLocalAnswer.Greeting, b.answer("здравей"))
        assertEquals(YavoraLocalAnswer.HowAreYou, b.answer("здравей, как си?"))
        assertEquals(YavoraLocalAnswer.Thanks, b.answer("благодаря много"))
        assertEquals(YavoraLocalAnswer.Goodbye, b.answer("  Довиждане!  "))
        assertEquals(YavoraLocalAnswer.Help, b.answer("какво можеш?"))
        assertEquals(YavoraLocalAnswer.Nothing(""), b.answer("   "))
    }

    @Test fun quickAnswerAlsoAfterAGreeting() = runTest {
        val short = assertIs<YavoraLocalAnswer.Quick>(small().answer("кой е председателят"))
        assertTrue("Пламен Христов" in short.answer.answer && short.answer.sourceUrl.isNotBlank())
        assertEquals(YavoraAiOffer.NONE, short.offer)
        // Повече от три думи — въпросът може да е бил друг.
        val long = assertIs<YavoraLocalAnswer.Quick>(small().answer("здравейте, кой е председателят"))
        assertEquals(short.answer, long.answer)
        assertEquals(YavoraAiOffer.SMALL, long.offer)
        assertTrue("Мирчев" in assertIs<YavoraLocalAnswer.Quick>(small().answer("Кой води танцовия клуб?")).answer.answer)
        assertTrue("Кържин" in assertIs<YavoraLocalAnswer.Quick>(small().answer("Кой ръководи фолклорната група")).answer.answer)
    }

    @Test fun aPeriodInTheQuestionBeatsTheGeneralQuickAnswer() = runTest {
        assertIs<YavoraLocalAnswer.Quick>(brain().answer("Какво предстои"))
        assertIs<YavoraLocalAnswer.Events>(brain().answer("какво предстои през януари"))
        // Работното време остава.
        assertEquals("library-hours", assertIs<YavoraLocalAnswer.Quick>(brain().answer("Кога работи библиотеката този месец?")).answer.id)
    }

    @Test fun eventsByPeriod() = runTest {
        val december = assertIs<YavoraLocalAnswer.Events>(small().answer("какво има през декември"))
        assertEquals(listOf("ev1", "ev2"), december.events.map { it.id })
        assertEquals(2, december.total)
        assertEquals(YavoraPeriod("през декември", LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-31")), december.period)
        assertEquals(YavoraAiOffer.SMALL, december.offer)
        assertEquals(YavoraAiOffer.NONE, small().answer("прояви през декември").offer)

        val tomorrow = assertIs<YavoraLocalAnswer.Events>(small().answer("какво има утре"))
        assertEquals(listOf("ev1") to "утре", tomorrow.events.map { it.id } to tomorrow.period.label)

        val nextWeek = assertIs<YavoraLocalAnswer.Events>(small().answer("какво има следващата седмица"))
        assertTrue(nextWeek.events.isEmpty() && nextWeek.total == 0)
        assertEquals(listOf("ev1", "ev2"), nextWeek.upcoming.map { it.id })

        // „концерт през декември“ — само концертът; без обявен ден — под месеца.
        assertEquals(listOf("ev2"), assertIs<YavoraLocalAnswer.Events>(small().answer("концерт през декември")).events.map { it.id })
        assertEquals(listOf("ev4"), assertIs<YavoraLocalAnswer.Events>(small().answer("прояви през април")).events.map { it.id })
    }

    @Test fun aPastMonthMeansTheNextPublishedCalendar() = runTest {
        val next = event("n1", "Бабинден", "Народен обичай", "2027-01-21", "2027-01")
        val b = brain("2026-12-05", pages, calendar + next)
        assertEquals(listOf("n1"), assertIs<YavoraLocalAnswer.Events>(b.answer("какво има през януари")).events.map { it.id })
        assertEquals("n1", assertIs<YavoraLocalAnswer.When>(b.answer("кога е Бабинден?")).event.id)
        // Още непубликуван — показва се миналият (периодът е отпреди днес).
        val old = assertIs<YavoraLocalAnswer.Events>(small().answer("какво има през януари"))
        assertEquals(listOf("ev3"), old.events.map { it.id })
        assertTrue(old.period.to < LocalDate.parse("2026-12-05"))
    }

    @Test fun whenIsTheHoliday() = runTest {
        val nikulden = assertIs<YavoraLocalAnswer.When>(small().answer("кога е Никулден?"))
        assertEquals("ev1", nikulden.event.id)
        assertEquals(YavoraAiOffer.NONE, nikulden.offer)
        val undated = assertIs<YavoraLocalAnswer.When>(small().answer("кога е Лазаруване")).event
        assertEquals(null to "2026-04", undated.date to undated.month)
        // Минало събитие, а не празник от календара.
        assertTrue(brain().answer("кога е роден Васил Левски?") !is YavoraLocalAnswer.When)
        assertTrue(brain().answer("Кога е осветена църквата") !is YavoraLocalAnswer.When)
    }

    @Test fun aQuestionShowsTheSentenceItself() = runTest {
        val a = assertIs<YavoraLocalAnswer.Near>(brain().answer("Къде гостува фолклорната група през септември?"))
        assertTrue("Водица" in a.hits.first().source.title)
        assertTrue(a.hits.all { it.snippet.isNotBlank() && it.snippet.length <= 191 && it.source.url.startsWith("https://chyavorec.org/") })
        assertEquals("новина", a.hits.first().source.kind)
        assertEquals(YavoraAiOffer.FULL, a.offer)
    }

    @Test fun searchCountsAndNothing() = runTest {
        val a = assertIs<YavoraLocalAnswer.Results>(small().answer("история на читалището"))
        assertEquals("История на читалището", a.pages.first().source.title)
        assertEquals("https://chyavorec.org/history", a.pages.first().source.url)
        assertEquals("история на читалището", a.query)
        assertEquals(YavoraLocalAnswer.Nothing("кззз щщщ ффф"), small(shelf).answer("кззз щщщ ффф"))
        assertEquals(YavoraAiOffer.FULL, small().answer("кззз щщщ ффф").offer)
        // Опасен текст е просто текст.
        assertEquals("<script>x</script>", assertIs<YavoraLocalAnswer.Nothing>(small().answer("<script>x</script>")).query)
    }

    @Test fun showAllRemembersTheQuestionUntilForgotten() = runTest {
        val b = small()
        b.answer("устав")
        assertEquals(YavoraLocalAnswer.OpenSearch("устав"), b.answer("покажи всички"))
        b.forget()
        assertIs<YavoraLocalAnswer.Nothing>(b.answer("покажи всички"))
        b.answer("устав")
        b.answer("какво можеш")
        assertIs<YavoraLocalAnswer.Nothing>(b.answer("покажи всички"))
    }

    @Test fun aLateAnswerDoesNotFillTheNewConversation() = runTest {
        val gate = CompletableDeferred<Unit>()
        val b = YavoraLocalBrain({ gate.await(); emptyList() }, { pages }, { calendar }, { null }, clock("2026-12-05"), StandardTestDispatcher(testScheduler))
        val late = async { b.answer("устав") }
        runCurrent()
        b.forget()
        gate.complete(Unit)
        assertIs<YavoraLocalAnswer.Results>(late.await())
        assertIs<YavoraLocalAnswer.Nothing>(b.answer("покажи всички"))
    }

    // ── Книги ──

    @Test fun booksByKind() = runTest {
        val b = small(shelf)
        val children = assertIs<YavoraLocalAnswer.Books>(b.answer("детски книги"))
        assertEquals(YavoraBookFilter(YavoraBookKind.CHILDREN), children.filter)
        assertEquals(listOf(2, 2, 1), listOf(children.titles, children.copies, children.available))
        assertEquals("Ян Бибиян", children.books.first().title) // наличната е първа
        // „а само наличните?“ — върху предишния въпрос
        val onShelf = assertIs<YavoraLocalAnswer.Books>(b.answer("а само наличните?"))
        assertEquals(YavoraBookFilter(YavoraBookKind.CHILDREN, onlyAvailable = true), onShelf.filter)
        assertEquals(listOf("Ян Бибиян"), onShelf.books.map { it.title })

        val local = assertIs<YavoraLocalAnswer.Books>(b.answer("имате ли краеведски книги"))
        assertEquals(listOf("Село Яворец"), local.books.map { it.title })
        assertEquals(YavoraAiOffer.SMALL, local.offer)
        val none = assertIs<YavoraLocalAnswer.Books>(b.answer("справочници"))
        assertTrue(none.books.isEmpty() && none.titles == 0)
    }

    @Test fun booksByAuthorAndNewest() = runTest {
        val vazov = assertIs<YavoraLocalAnswer.Books>(small(shelf).answer("книги от Вазов"))
        assertEquals("Вазов", vazov.filter.author)
        assertEquals(listOf(2, 3, 1), listOf(vazov.titles, vazov.copies, vazov.available))
        assertEquals(2L, vazov.books.first().inv) // картата сочи наличния екземпляр
        assertEquals(listOf("Под игото"), assertIs<YavoraLocalAnswer.Books>(small(shelf).answer("налични от Вазов")).books.map { it.title })

        val newest = assertIs<YavoraLocalAnswer.Books>(small(shelf).answer("нови книги"))
        assertEquals(YavoraBookKind.NEWEST to true, newest.filter.kind to newest.filter.newest)
        assertEquals(listOf("Ян Бибиян", "Село Яворец"), newest.books.take(2).map { it.title })
        val newestChildren = assertIs<YavoraLocalAnswer.Books>(small(shelf).answer("нови детски книги"))
        assertEquals(YavoraBookFilter(YavoraBookKind.CHILDREN, newest = true), newestChildren.filter)
    }

    @Test fun dancesForChildrenAreNotBooks() = runTest {
        val a = assertIs<YavoraLocalAnswer.Quick>(small(shelf).answer("Има ли танци за деца"))
        assertEquals("kids-dance", a.answer.id)
    }

    @Test fun plainSearchFindsBooksToo() = runTest {
        val a = assertIs<YavoraLocalAnswer.Results>(small(shelf).answer("Под игото"))
        assertEquals(listOf("Под игото"), a.books.map { it.title })
        assertEquals(1, a.bookCount)
        assertEquals("Под игото", assertIs<YavoraLocalAnswer.Results>(small(shelf).answer("търся книга Под игото")).books.first().title)
        assertEquals(2, assertIs<YavoraLocalAnswer.Results>(small(shelf).answer("vazov")).bookCount)
        assertEquals(5, assertIs<YavoraLocalAnswer.Results>(small(shelf).answer("книги")).bookCount)
    }

    @Test fun theRealCatalogSample() = runTest {
        val sample = KatalogParser.parse(TestUtil.resource("katalog-sample.json"))
        val a = small(EngineCatalogSearcher(CatalogSearchEngine(sample))).answer("нови книги")
        assertTrue(assertIs<YavoraLocalAnswer.Books>(a).books.isNotEmpty())
    }

    @Test fun aBrokenCatalogDoesNotStopTheAnswer() = runTest {
        val broken = object : CatalogSearcher by shelf {
            override suspend fun searchTitlesFirst(query: CatalogQuery, limit: Int) = error("базата не отговаря")
        }
        assertIs<YavoraLocalAnswer.Results>(small(broken).answer("устав"))
        assertTrue(assertIs<YavoraLocalAnswer.Books>(small(broken).answer("детски книги")).books.isEmpty())
        val failing = YavoraLocalBrain({ emptyList() }, { pages }, { calendar }, { error("няма каталог") }, clock("2026-12-05"))
        assertIs<YavoraLocalAnswer.Results>(failing.answer("устав"))
    }

    @Test fun withoutAnyDataItStillAnswersHonestly() = runTest {
        val b = brain(docs = emptyList(), events = emptyList(), quick = emptyList())
        assertIs<YavoraLocalAnswer.Nothing>(b.answer("Кой е председателят на читалището?"))
        assertTrue(assertIs<YavoraLocalAnswer.Events>(b.answer("какво има през декември")).upcoming.isEmpty())
        assertNull((b.answer("кога е Коледа") as? YavoraLocalAnswer.When)?.event)
    }

    /** Първо отваряне без връзка: „данните ги няма“, а не „няма такова“ и „няма обявени прояви“. */
    @Test fun withoutDownloadedDataItSaysSo() = runTest {
        var docs: List<SiteSearchDoc>? = null
        var events: List<Event>? = null
        val b = YavoraLocalBrain({ emptyList() }, { docs }, { events }, { null }, clock("2026-12-05"))
        for (q in listOf("устав", "Кой е председателят на читалището?", "какво има през декември")) assertEquals(YavoraLocalAnswer.NoData, b.answer(q), q)
        assertEquals(YavoraLocalAnswer.Greeting, b.answer("здравей"))
        // Данните идват — същите въпроси вече имат отговор, а празният календар е честно „няма“.
        docs = pages
        events = emptyList()
        assertIs<YavoraLocalAnswer.Results>(b.answer("устав"))
        assertTrue(assertIs<YavoraLocalAnswer.Events>(b.answer("какво има през декември")).events.isEmpty())
        assertIs<YavoraLocalAnswer.Nothing>(b.answer("хеликоптер"))
    }

    @Test fun preparesOnceWhileTheDataIsTheSame() = runTest {
        var reads = 0
        val counting = object : AbstractList<SiteSearchDoc>() {
            override val size get() = pages.size
            override fun get(index: Int): SiteSearchDoc { reads++; return pages[index] }
        }
        val b = YavoraLocalBrain({ emptyList() }, { counting }, { calendar }, { null }, clock("2026-12-05"))
        b.answer("устав")
        val first = reads
        b.answer("история на читалището")
        // Само сравнението на списъците, без ново подготвяне.
        assertTrue(first > 0 && reads - first <= pages.size, "$first → $reads")
    }
}
