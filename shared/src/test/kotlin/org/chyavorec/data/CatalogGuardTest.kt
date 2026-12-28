package org.chyavorec.data

import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.core.AppError
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.catalog.GitHubCatalogService
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.data.repository.CatalogRepository
import org.chyavorec.domain.repository.InMemoryPayloadCache
import java.time.Instant
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Празен или рязко по-малък katalog.json не заменя офлайн каталога (но истинско намаление се приема). */
class CatalogGuardTest {
    private val server = MockWebServer()
    private val clock = FixedClock(Instant.parse("2026-11-02T10:00:00Z"))
    private val cache = InMemoryPayloadCache()
    @Volatile private var body = ""
    @Volatile private var asked = 0

    @BeforeTest fun start() {
        server.dispatcher = object : Dispatcher() {
            // Като истинския адрес: ETag по съдържанието и 304 за познатото.
            override fun dispatch(request: RecordedRequest): MockResponse {
                asked++
                val etag = "\"${body.hashCode()}\""
                return if (request.getHeader("If-None-Match") == etag) MockResponse().setResponseCode(304).setHeader("ETag", etag)
                else MockResponse().setBody(body).setHeader("ETag", etag)
            }
        }
        server.start()
    }

    @AfterTest fun stop() = server.shutdown()

    /** Нов процес: паметта е празна, дисковият кеш остава. */
    private fun repo() = CatalogRepository(
        GitHubCatalogService(HttpFetcher(OkHttpClient(), "test"), listOf(server.url("/katalog.json").toString())), cache, clock,
    )

    private fun books(n: Int, generated: String = "2026-11-01") =
        """{"library":"Б","place":"Я","generated":"$generated","items":[""" +
            (1..n).joinToString(",") { """{"inv":$it,"a":"Автор","t":"Книга $it","av":1}""" } + "]}"

    private suspend fun CatalogRepository.load(force: Boolean = true) = (catalog(force) as Outcome.Success).value

    private suspend fun CatalogRepository.size(force: Boolean = true) = load(force).data.snapshot.books.size

    private fun days(n: Long) = clock.advanceSeconds(n * 24 * 3600)

    @Test fun emptyFileKeepsTheCachedCatalog() = runTest {
        body = books(300)
        assertEquals(300, repo().size())
        for (bad in listOf("{}", """{"library":"Б","items":[]}""", """{"items":[{"inv":1},{"t":"без номер"}]}""")) {
            body = bad
            days(10) // и дълго повтарян, празният файл не се приема
            val r = repo().load()
            assertEquals(300, r.data.snapshot.books.size)
            assertTrue(r.fromCache)
            assertEquals(AppError.Parse("katalog.json"), r.refreshError)
            assertEquals(300, (repo().refreshHomeSummary(true) as Outcome.Success).value.data.count)
        }
        // Поправеният файл се приема веднага — отхвърленият не е запомнен като текущ.
        body = books(301, "2026-11-03")
        val fixed = repo().load()
        assertEquals(301, fixed.data.snapshot.books.size)
        assertFalse(fixed.fromCache)
    }

    @Test fun emptyFileOnFirstInstallIsAnError() = runTest {
        body = """{"library":"Б","items":[]}"""
        val r = repo()
        assertEquals(Outcome.Failure(AppError.Parse("katalog.json")), r.catalog(true))
        assertIs<Outcome.Failure>(r.refreshHomeSummary(true))
        assertNull(r.homeSummary())
        assertNull(cache.read(CatalogRepository.KEY))
    }

    @Test fun drasticDropIsHeldBackAndTheOldFileComesBack() = runTest {
        body = books(300)
        repo().size()
        clock.advanceSeconds(31 * 60)
        body = books(149, "2026-11-02")
        val held = repo().load()
        assertEquals(300, held.data.snapshot.books.size)
        assertEquals(AppError.Parse("katalog.json"), held.refreshError)

        // Не се тегли пак при всяко отваряне, но и не се смята за текущ: след половин час — отново.
        val before = asked
        val again = repo().load(force = false)
        assertEquals(300, again.data.snapshot.books.size)
        assertEquals(AppError.Parse("katalog.json"), again.refreshError)
        assertEquals(before, asked)
        clock.advanceSeconds(31 * 60)
        assertEquals(300, repo().size(force = false))
        assertEquals(before + 1, asked)

        // Поправен след три дни: приема се веднага, а отброяването е забравено.
        days(3)
        body = books(310, "2026-11-05")
        assertEquals(310, repo().size())
        assertNull(cache.read(CatalogRepository.SHRUNK_KEY))
        days(3)
        body = books(100, "2026-11-08")
        assertEquals(310, repo().size(), "ново намаление се отброява от начало")
    }

    @Test fun oldFileRestoredUnchangedResetsTheCount() = runTest {
        val good = books(300)
        body = good
        repo().size()
        body = books(100)
        repo().size()
        body = good // 304
        assertFalse(repo().load().fromCache)
        assertNull(cache.read(CatalogRepository.SHRUNK_KEY))
    }

    @Test fun reallySmallerLibraryIsAcceptedAfterSomeDays() = runTest {
        body = books(300)
        repo().size()
        body = books(100, "2026-11-02")
        assertEquals(300, repo().size())
        days(4)
        assertEquals(300, repo().size())
        days(1)
        // Междувременно библиотеката е добавила книга — все още е малък; приема се.
        body = books(101, "2026-11-07")
        val r = repo().load()
        assertEquals(101, r.data.snapshot.books.size)
        assertFalse(r.fromCache)
        assertNull(cache.read(CatalogRepository.SHRUNK_KEY))
        assertEquals(101, repo().size())
    }

    @Test fun clearingTheCacheAcceptsTheSmallerCatalogAtOnce() = runTest {
        body = books(300)
        repo().size()
        body = books(100)
        val r = repo()
        assertEquals(300, r.size())
        r.clear()
        assertNull(cache.read(CatalogRepository.SHRUNK_KEY))
        assertEquals(100, r.size())
    }

    @Test fun ordinaryChangesAndSmallCatalogsAreNotHeld() = runTest {
        body = books(300)
        repo().size()
        body = books(150) // точно половината — обичайна промяна
        assertEquals(150, repo().size())
        body = books(10) // под 200 книги в кеша — без предпазване
        assertEquals(10, repo().size())
    }
}
