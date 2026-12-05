package org.chyavorec.data

import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.chyavorec.TestUtil
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.data.repository.SiteRepository
import org.chyavorec.data.site.ChyavorecSiteService
import org.chyavorec.data.site.QuickAnswer
import org.chyavorec.data.site.QuickAnswerMatcher
import org.chyavorec.data.site.QuickAnswersParser
import org.chyavorec.domain.model.Contacts
import org.chyavorec.domain.repository.CachedPayload
import org.chyavorec.domain.repository.PayloadCache
import java.time.Instant
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Бързите отговори от `/javora/quick-answers.json`: разчитане (всеки с източник), разпознаване
 * точно като на сайта (случаите са пренесени от `javora/javora-search.test.js` и режима
 * „Разговор“), кеш за 12 ч. и офлайн. Файлът в ресурсите е копие от сайта (5 дек. 2026).
 */
class QuickAnswersTest {
    private val base = "https://chyavorec.org"
    private val all = requireNotNull(QuickAnswersParser.parse(TestUtil.resource("site-quick-answers.json"), base))

    private fun id(query: String) = QuickAnswerMatcher.match(query, all)?.id

    @Test fun theSiteFileIsReadWithoutTheDocEntry() {
        assertTrue(all.size >= 40, "${all.size}")
        assertTrue(all.none { it.id.startsWith("_") })
        val hours = all.first { it.id == "library-hours" }
        assertEquals("Работно време на библиотеката", hours.title)
        assertEquals("Библиотека", hours.sourceLabel)
        assertEquals("https://chyavorec.org/library", hours.sourceUrl)
    }

    // javora-search.test.js: „всеки бърз отговор носи източник“
    @Test fun everyAnswerCarriesASourceOnTheSite() {
        assertTrue(all.all { it.answer.isNotBlank() && it.sourceLabel.isNotBlank() && it.sourceUrl.startsWith("$base/") })
    }

    @Test fun entriesWithoutAnOfficialSourceAreDropped() {
        val text = """
            [
              {"_":"бележка","id":"_doc","match":[],"title":"","answer":"","sourceLabel":"","sourceUrl":""},
              {"id":"ok","match":["работно време"],"title":"Т","answer":"О","sourceLabel":"Контакти","sourceUrl":"/kontakti"},
              {"id":"no-source","match":["а"],"title":"Т","answer":"О","sourceLabel":"","sourceUrl":"/x"},
              {"id":"no-url","match":["б"],"title":"Т","answer":"О","sourceLabel":"Х"},
              {"id":"foreign","match":["в"],"title":"Т","answer":"О","sourceLabel":"Х","sourceUrl":"https://evil.example/x"},
              {"id":"script","match":["г"],"title":"Т","answer":"О","sourceLabel":"Х","sourceUrl":"javascript:alert(1)"},
              {"id":"protocol-relative","match":["д"],"title":"Т","answer":"О","sourceLabel":"Х","sourceUrl":"//evil.example/x"},
              {"id":"no-match","match":[],"title":"Т","answer":"О","sourceLabel":"Х","sourceUrl":"/x"},
              {"id":"absolute","match":["е"],"title":"Т","answer":"О","sourceLabel":"Х","sourceUrl":"https://chyavorec.org/history"},
              "junk"
            ]
        """.trimIndent()
        val list = requireNotNull(QuickAnswersParser.parse(text, base))
        assertEquals(listOf("ok", "absolute"), list.map { it.id })
        assertEquals("https://chyavorec.org/kontakti", list[0].sourceUrl)
        assertNull(QuickAnswersParser.parse("{\"not\":\"array\"}", base))
        assertNull(QuickAnswersParser.parse("<html>", base))
    }

    // javora-search.test.js: „бърз отговор: работно време на библиотеката“ — по-дългата фраза печели.
    @Test fun theLongestMatchingPhraseWins() {
        assertEquals("library-hours", id("работно време на библиотеката"))
        assertEquals("chitalishte-hours", id("работно време"))
        assertEquals("library-hours", id("Кога работи библиотеката?"))
        assertEquals("membership-fee", id("колко е членският внос"))
        assertEquals("membership", id("членство"))
    }

    // javora-search.test.js: „няма бърз отговор за произволен текст“
    @Test fun noAnswerForRandomOrEmptyText() {
        assertNull(id("щцшщцшщ"))
        assertNull(id(""))
        assertNull(id("   "))
        assertNull(QuickAnswerMatcher.match(null, all))
        assertNull(id("Под игото"))
    }

    // Режимът „Разговор“: „кой е председателят“ (окончанието минава — фразата е подниз).
    @Test fun endingsAndGreetingsAroundThePhraseStillMatch() {
        assertEquals("chairman", id("кой е председателят"))
        assertEquals("chairman", id("Здравейте, кой е председателят?"))
        assertEquals("secretary", id("КОЙ Е СЕКРЕТАРЯТ"))
    }

    // Нормализацията на сайта: латински двойници, ударение, кавички и тирета.
    @Test fun normalisationMatchesTheSite() {
        assertEquals("chairman", id("кoй e председателят")) // латински „o“ и „e“
        assertEquals("chairman", id("кой е председа́телят"))
        assertEquals("facebook", id("Facebook"))
        assertEquals("рабо - та", QuickAnswerMatcher.normalize("„Рабо — та“"))
        assertEquals("изток-запад", QuickAnswerMatcher.normalize("Изток–Запад!"))
        assertEquals("ВАЗОВ".lowercase(), QuickAnswerMatcher.normalize("BАЗОВ"))
        assertEquals("а б", QuickAnswerMatcher.normalize(" а  б "))
    }

    // Без приблизително сравнение: правописна грешка не дава официален отговор.
    @Test fun typosDoNotProduceAnOfficialAnswer() {
        assertNull(id("кой е предсдател"))
        assertNull(id("работо време"))
    }

    @Test fun equalLengthKeepsTheFirstInTheFile() {
        val a = QuickAnswer("a", listOf("абв"), "A", "a", "S", "$base/a")
        val b = QuickAnswer("b", listOf("абв"), "B", "b", "S", "$base/b")
        assertEquals("a", QuickAnswerMatcher.match("абв", listOf(a, b))?.id)
    }

    private lateinit var server: MockWebServer
    private val clock = FixedClock(Instant.parse("2026-12-05T10:00:00Z"))
    private val http = HttpFetcher(OkHttpClient.Builder().callTimeout(5, TimeUnit.SECONDS).build(), "test")

    @BeforeTest fun start() { server = MockWebServer().apply { start() } }
    @AfterTest fun stop() = server.shutdown()

    private fun site(b: String = server.url("/").toString().trimEnd('/')): ChyavorecSiteService {
        val fallback = Contacts("НЧ", null, emptyList(), emptyList(), emptyList(), b, null, emptyList(), "q", false, null)
        return ChyavorecSiteService(http, b, clock, fallback)
    }

    private inner class MemCache : PayloadCache {
        val map = mutableMapOf<String, CachedPayload>()
        override suspend fun read(key: String) = map[key]
        override suspend fun write(key: String, text: String) { map[key] = CachedPayload(text, clock.now().toEpochMilli()) }
        override suspend fun remove(key: String) { map.remove(key) }
        override suspend fun clear() = map.clear()
    }

    @Test fun answersAreCachedForTwelveHoursAndShownOfflineFromTheCache() = runTest {
        server.enqueue(MockResponse().setBody(TestUtil.resource("site-quick-answers.json")))
        val cache = MemCache()
        val repo = SiteRepository(site(), cache, clock)
        assertEquals(null, repo.cachedQuickAnswers())
        val first = repo.quickAnswers()
        assertEquals("library-hours", QuickAnswerMatcher.match("работно време на библиотеката", first)?.id)
        assertTrue(first.first().sourceUrl.startsWith(server.url("/").toString().trimEnd('/') + "/"))
        assertEquals("/javora/quick-answers.json", server.takeRequest().path)

        // До 12 ч. — без мрежа.
        clock.advanceSeconds(11 * 3600)
        assertEquals(first, repo.quickAnswers())
        assertEquals(1, server.requestCount)

        // След това — опит за опресняване; без връзка (затворен порт) остава последно сваленото.
        clock.advanceSeconds(2 * 3600)
        val offline = SiteRepository(site("http://127.0.0.1:9"), cache, clock)
        assertEquals(first, offline.quickAnswers())
        assertEquals(first, offline.cachedQuickAnswers())
    }

    @Test fun noFileMeansNoAnswersAndABrokenFileIsAnError() = runTest {
        server.enqueue(MockResponse().setResponseCode(404))
        assertEquals(emptyList(), (site().fetchQuickAnswers() as Outcome.Success).value)
        server.enqueue(MockResponse().setBody("<html>"))
        assertIs<Outcome.Failure>(site().fetchQuickAnswers())
        // Без мрежа и без кеш — няма отговори, търсенето продължава без тях.
        assertEquals(emptyList(), SiteRepository(site("http://127.0.0.1:9"), MemCache(), clock).quickAnswers())
    }
}
