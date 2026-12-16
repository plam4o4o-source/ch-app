package org.chyavorec.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.TestUtil
import org.chyavorec.core.AppError
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.core.Synced
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.data.repository.AboutStoryLoader
import org.chyavorec.data.repository.SiteRepository
import org.chyavorec.data.site.ChyavorecSiteService
import org.chyavorec.data.site.HtmlContentExtractor
import org.chyavorec.data.site.PageStoryExtractor
import org.chyavorec.domain.about.AboutStory
import org.chyavorec.domain.about.StoryPage
import org.chyavorec.domain.model.Contacts
import org.chyavorec.domain.model.PageStory
import org.chyavorec.domain.model.SitePage
import org.chyavorec.domain.model.StoryMoment
import org.chyavorec.domain.repository.InMemoryPayloadCache
import org.jsoup.Jsoup
import java.time.Instant
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * „За читалището“ като разказ — върху РЕАЛНИТЕ страници от chyavorec.org (копия в ресурсите на
 * тестовете, `story-*.html`, сглобени от site-yavorec към 14.12.2026).
 */
class AboutStoryTest {
    private val base = "https://chyavorec.org"
    private val html = HtmlContentExtractor(base) { 2026 }
    private val extractor = PageStoryExtractor(base, html)

    private val resources = mapOf(
        StoryPage.ABOUT to "story-about.html",
        StoryPage.HISTORY to "story-history.html",
        StoryPage.EXHIBITION to "story-izlozhba.html",
        StoryPage.FOLKLORE to "story-folklorna-grupa.html",
        StoryPage.ENSEMBLE to "story-yavorski-hlapeta.html",
        StoryPage.DANCE to "story-tancov-klub.html",
        StoryPage.CLUBS to "story-klubove.html",
        StoryPage.PROJECTS to "story-proekti.html",
    )

    /** Страницата така, както я пази кешът: съдържанието и частите за разказа. */
    private fun page(p: StoryPage, text: String = TestUtil.resource(resources.getValue(p))): SitePage {
        val doc = Jsoup.parse(text, base)
        val container = html.findContainer(doc)
        return SitePage(p.url(base), html.title(doc), html.extract(container), html.images(container), extractor.extract(container))
    }

    private fun story(p: StoryPage): PageStory = page(p).story!!

    private val all by lazy { StoryPage.entries.associateWith { page(it) } }

    @Test fun aboutPageGivesTheIntroAndWhatWeAreProudOf() {
        val s = story(StoryPage.ABOUT)
        assertTrue(s.lead!!.startsWith("Народно читалище „Васил Левски – 1922“ е обществена организация"), s.lead)
        assertTrue(s.lead!!.endsWith("от 1922 година до днес."), s.lead)
        assertEquals(listOf("100-годишен юбилей", "Дигитален клуб", "Жив фолклор"), s.achievements.map { it.title })
        assertEquals("През 2022 г. отбелязахме вековната годишнина с тържество.", s.achievements.first().text)
        // „За нас“ е без снимки и без карти (ръководството и правната информация не са „карти“).
        assertTrue(s.cards.isEmpty(), s.cards.toString())
    }

    @Test fun historyGivesTheBuildingPhotoAndAllMilestones() {
        val s = story(StoryPage.HISTORY)
        assertEquals("$base/assets/images/Chitalishte.webp", s.image?.url)
        assertEquals("Историческа снимка на читалището", s.image?.alt)
        assertTrue(s.lead!!.startsWith("Народно читалище „Васил Левски – 1922“ е едно от най-старите средища"), s.lead)
        assertEquals(14, s.moments.size)
        assertEquals(StoryMoment("1900", "Театрален кръжец и зараждане на идеята", s.moments[0].text), s.moments[0])
        val spade = s.moments.single { it.label == "17 март 1958" }
        assertEquals("Първа копка", spade.title)
        assertEquals("$base/pictures/sabaryane-sgradi.webp", spade.image?.url)
        assertEquals("Разрушаване на стари сгради за строежа на читалището", spade.image?.alt)
    }

    @Test fun groupPagesGiveTheirNamePhotoAndLead() {
        val folk = story(StoryPage.FOLKLORE)
        assertEquals("Фолклорна група „Явор“", folk.heading)
        assertEquals("$base/assets/images/folk-grupa-s.webp", folk.image?.url)
        assertEquals("Фолклорна група Явор — групова снимка", folk.image?.alt)
        assertTrue(folk.lead!!.startsWith("Фолклорната група „Явор“ е едно от най-обичаните формирования"), folk.lead)

        val dance = story(StoryPage.DANCE)
        assertEquals("Клуб за народни танци", dance.heading)
        assertEquals("$base/assets/images/folk-klub.webp", dance.image?.url)
        assertEquals(
            listOf("Национален фестивал „Капанска китка“", "Национален фестивал „Песни в полите на Балкана“", "Национален фестивал „Насред мегдана“ в Арбанаси"),
            dance.achievements.map { it.title },
        )
        assertEquals("Разград · 2026", dance.achievements.first().note)

        val ensemble = story(StoryPage.ENSEMBLE)
        // Пренасянето в заглавието (<br>) е интервал.
        assertEquals("Сценичен ансамбъл „Яворски хлапета“", ensemble.heading)
        // Логото на ансамбъла не е „снимката на групата“ — първата снимка от сцената.
        assertEquals("$base/assets/images/ans-performance.webp", ensemble.image?.url)
        assertEquals("Спектакъл", ensemble.image?.alt)
        assertEquals(listOf("Театрални постановки", "Изявени таланти", "Регионални участия"), ensemble.achievements.map { it.title })
    }

    @Test fun clubsAreCardsWithPhotos() {
        val s = story(StoryPage.CLUBS)
        assertEquals(
            listOf("Дигитален клуб", "Клуб на пенсионера", "Клуб на инвалида", "Клуб на доброволеца", "„Твори и рисувай“ — съвместен кръжок с ДГ „Дъга“"),
            s.cards.map { it.title },
        )
        val digital = s.cards.first()
        assertEquals("$base/assets/images/DK-K.webp", digital.image?.url)
        assertEquals("Дигитален клуб", digital.image?.alt)
        assertEquals("Клуб", digital.label)
        assertTrue(digital.text!!.startsWith("Дигиталният клуб е създаден с мисията да преодолее дигиталното неравенство"), digital.text)
        assertTrue(s.cards.all { it.image != null && !it.text.isNullOrBlank() })
    }

    @Test fun projectsAreCardsWithFunderAndStatus() {
        val s = story(StoryPage.PROJECTS)
        assertEquals(3, s.cards.size, s.cards.map { it.title }.toString())
        val first = s.cards.first()
        assertEquals("Програма „Глобални библиотеки“", first.title)
        assertEquals("Проект 01 · Библиотека", first.label)
        assertEquals("Фондация „Бил и Мелинда Гейтс“ · Министерство на културата · ПРООН", first.note)
        assertEquals("Приключен · 2013 г.", first.status)
        // Логото на програмата не е снимка на проекта.
        assertEquals("$base/assets/images/DSC00104.webp", first.image?.url)
        assertEquals("„Традиция, възродена в настоящето, за да пребъде“", s.cards[1].title)
        assertTrue(s.cards.all { !it.text.isNullOrBlank() && it.text!!.length > 60 })
    }

    @Test fun composesTheWholeStoryFromTheRealPages() {
        val story = AboutStory.compose(base, all)
        assertEquals("$base/about", story.aboutUrl)
        assertEquals(1922, story.foundedYear)
        assertTrue(story.intro!!.startsWith("Народно читалище „Васил Левски – 1922“"))
        assertEquals("$base/assets/images/Chitalishte.webp", story.heroImage?.url)
        assertEquals(listOf("1922", "104", "7200+", "2"), story.stats.map { it.value })

        val history = assertNotNull(story.history)
        assertEquals("$base/history", history.url)
        // Ключовите вехи: първата, двете с дата, тези със снимка и днешната.
        assertEquals(listOf("1900", "17 дек. 1922", "17 март 1958", "1961", "Днес"), history.moments.map { it.label })

        assertEquals(listOf(StoryPage.FOLKLORE, StoryPage.DANCE, StoryPage.ENSEMBLE), story.groups.map { it.page })
        assertTrue(story.groups.all { it.image != null && !it.text.isNullOrBlank() && it.text!!.length <= AboutStory.EXCERPT })
        assertEquals("Фотодокументална изложба", story.archive?.title)

        assertEquals(5, story.clubs?.cards?.size)
        assertEquals(3, story.projects?.cards?.size)
        assertTrue(story.projects!!.cards.all { it.text!!.length <= AboutStory.EXCERPT })

        // Постиженията: първо на читалището (без етикет), после — на групите (с името им).
        assertEquals(9, story.achievements.size)
        assertEquals(listOf(null, null, null), story.achievements.take(3).map { it.label })
        assertEquals("Клуб за народни танци", story.achievements[3].label)
        assertEquals("Сценичен ансамбъл „Яворски хлапета“", story.achievements.last().label)
        assertFalse(story.isBare)
    }

    @Test fun missingPagesAreSkipped() {
        val onlyAbout = AboutStory.compose(base, mapOf(StoryPage.ABOUT to all.getValue(StoryPage.ABOUT)))
        assertNotNull(onlyAbout.intro)
        assertNull(onlyAbout.history)
        assertNull(onlyAbout.heroImage)
        assertTrue(onlyAbout.groups.isEmpty())
        assertNull(onlyAbout.projects)
        assertEquals(3, onlyAbout.achievements.size)

        val nothing = AboutStory.compose(base, emptyMap())
        assertTrue(nothing.isBare)
        assertEquals("$base/about", nothing.aboutUrl)
        assertNull(nothing.foundedYear)
    }

    /** Сайтът е сменил вида си: без познатите класове — празни части, не боклук. */
    @Test fun changedPagesGiveNothingRatherThanJunk() {
        val changed = """<html><head><title>Проекти | НЧ</title></head><body><div id="hp"><div id="hp-inner">
            <h1>Проекти</h1><div class="new-thing"><span>✦</span><div>Кратко</div></div>
            <img src="/assets/images/logo-programa.webp" alt="Лого"><div class="x-card"><p>Без заглавие, но с достатъчно дълъг текст за абзац тук.</p></div>
            </div></div></body></html>"""
        val p = page(StoryPage.PROJECTS, changed)
        val s = p.story!!
        assertEquals("Проекти", s.heading)
        assertNull(s.image)
        assertTrue(s.cards.isEmpty() && s.moments.isEmpty() && s.achievements.isEmpty())
        val story = AboutStory.compose(base, mapOf(StoryPage.PROJECTS to p, StoryPage.FOLKLORE to page(StoryPage.FOLKLORE, changed)))
        assertNull(story.projects)
        assertTrue(story.groups.isEmpty(), "група само със заглавие не е карта")
        // Кешът от по-стара версия (без частите) — също нищо.
        assertTrue(AboutStory.compose(base, mapOf(StoryPage.CLUBS to p.copy(story = null))).isBare)
    }

    @Test fun keyMomentsKeepTheFirstAndTheLast() {
        val many = (1..12).map { StoryMoment("${1900 + it}", "Веха $it", image = null) }
        assertEquals(listOf("1901", "1912"), AboutStory.keyMoments(many).map { it.label })
        val dated = (1..12).map { StoryMoment(if (it % 2 == 0) "1 май ${1900 + it}" else "${1900 + it}", "Веха $it") }
        val picked = AboutStory.keyMoments(dated)
        assertEquals(AboutStory.MAX_MOMENTS, picked.size)
        assertEquals("1901", picked.first().label)
        assertEquals("1 май 1912", picked.last().label)
    }

    @Test fun excerptEndsOnASentence() {
        val long = "Първото изречение е тук и е достатъчно дълго, за да има смисъл. " + "Второто изречение продължава още малко. ".repeat(10)
        val e = AboutStory.excerpt(long)!!
        assertTrue(e.length <= AboutStory.EXCERPT && e.endsWith("."), e)
        val noStop = "дума ".repeat(80)
        assertTrue(AboutStory.excerpt(noStop)!!.endsWith("…"))
        assertNull(AboutStory.excerpt("✦ ✦"))
    }

    private fun ok(p: SitePage, fromCache: Boolean = false, error: AppError? = null) =
        Outcome.Success(Synced(p, Instant.parse("2026-12-16T08:00:00Z"), fromCache, error))

    @Test fun combinesTheOutcomesOfThePages() {
        val maintenance = StoryPage.entries.associateWith { Outcome.Failure(AppError.Maintenance) }
        assertEquals(Outcome.Failure(AppError.Maintenance), AboutStoryLoader.combine(base, maintenance))

        val offline = StoryPage.entries.associateWith { if (it == StoryPage.ABOUT) Outcome.Failure(AppError.NotFound) else Outcome.Failure(AppError.Network) }
        assertEquals(Outcome.Failure(AppError.Network), AboutStoryLoader.combine(base, offline))

        // Част от страниците от кеша, останалите без връзка: разказът с каквото има и мрежовата грешка.
        val partial = StoryPage.entries.associateWith { p ->
            if (p == StoryPage.ABOUT || p == StoryPage.CLUBS) ok(all.getValue(p), fromCache = true) else Outcome.Failure(AppError.Network)
        }
        val r = assertIs<Outcome.Success<Synced<AboutStory>>>(AboutStoryLoader.combine(base, partial))
        assertTrue(r.value.fromCache)
        assertEquals(AppError.Network, r.value.refreshError)
        assertNotNull(r.value.data.clubs)
        assertNull(r.value.data.history)

        // Спряна „История“ — частта я няма, без грешка за опресняване.
        val stopped = StoryPage.entries.associateWith { p -> if (p == StoryPage.HISTORY) Outcome.Failure(AppError.Maintenance) else ok(all.getValue(p)) }
        val s = assertIs<Outcome.Success<Synced<AboutStory>>>(AboutStoryLoader.combine(base, stopped))
        assertNull(s.value.data.history)
        assertNull(s.value.refreshError)
        assertFalse(s.value.fromCache)
        // Сградата — от изложбата, щом „История“ е спряна.
        assertEquals("$base/assets/images/Chitalishte.webp", s.value.data.heroImage?.url)
    }

    /** Цялата верига: сайтът → кешът на страниците → разказът; без връзка — от кеша; спряна страница — без нея. */
    @Test fun loadsThroughThePageCacheAndWorksOffline() = runBlocking {
        val server = MockWebServer()
        var online = true
        var maintenance = """{"siteOff": false, "pagesOff": []}"""
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                if (!online) return MockResponse().setResponseCode(503)
                val path = request.path.orEmpty().substringBefore('?')
                if (path == "/data/maintenance.json") return MockResponse().setBody(maintenance)
                val p = StoryPage.entries.firstOrNull { it.path == path } ?: return MockResponse().setResponseCode(404)
                return MockResponse().setHeader("Content-Type", "text/html; charset=utf-8").setBody(TestUtil.resource(resources.getValue(p)))
            }
        }
        server.start()
        try {
            val url = server.url("/").toString().trimEnd('/')
            val clock = FixedClock(Instant.parse("2026-12-16T08:00:00Z"))
            val http = HttpFetcher(OkHttpClient.Builder().callTimeout(5, TimeUnit.SECONDS).build(), "test", Dispatchers.IO)
            val fallback = Contacts("НЧ", null, emptyList(), emptyList(), emptyList(), url, null, emptyList(), "q", false, null)
            val repo = SiteRepository(ChyavorecSiteService(http, url, clock, fallback), InMemoryPayloadCache { clock.now().toEpochMilli() }, clock)
            val loader = AboutStoryLoader(repo, url)

            val fresh = assertIs<Outcome.Success<Synced<AboutStory>>>(loader.load())
            assertFalse(fresh.value.fromCache)
            assertEquals(5, fresh.value.data.history?.moments?.size)
            assertEquals("$url/assets/images/Chitalishte.webp", fresh.value.data.heroImage?.url)
            // Отвореният от разказа екран на страница чете същия кеш.
            assertNotNull((repo.page("$url/proekti") as Outcome.Success).value.data.story)

            online = false
            val offline = assertIs<Outcome.Success<Synced<AboutStory>>>(loader.load(force = true))
            assertTrue(offline.value.fromCache)
            assertNotNull(offline.value.refreshError)
            assertEquals(fresh.value.data, offline.value.data)

            online = true
            maintenance = """{"siteOff": false, "pagesOff": ["/history", "/proekti/"]}"""
            val stopped = assertIs<Outcome.Success<Synced<AboutStory>>>(loader.load(force = true))
            assertNull(stopped.value.data.history)
            assertNull(stopped.value.data.projects)
            assertNotNull(stopped.value.data.clubs)

            maintenance = """{"siteOff": true}"""
            assertEquals(Outcome.Failure(AppError.Maintenance), loader.load(force = true))
        } finally {
            server.shutdown()
        }
    }
}
