package org.chyavorec.data

import kotlinx.coroutines.test.runTest
import org.chyavorec.core.AppError
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.SiteRepository
import org.chyavorec.domain.model.Contacts
import org.chyavorec.domain.model.DocumentKind
import org.chyavorec.domain.model.GalleryAlbum
import org.chyavorec.domain.model.GalleryPhoto
import org.chyavorec.domain.model.NewsArticle
import org.chyavorec.domain.model.SiteDocument
import org.chyavorec.domain.model.SiteLink
import org.chyavorec.domain.model.SiteMaintenance
import org.chyavorec.domain.model.SitePage
import org.chyavorec.domain.model.SiteSearchDoc
import org.chyavorec.domain.repository.InMemoryPayloadCache
import org.chyavorec.domain.service.SiteContentService
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Режимът „поддръжка“ на сайта (`/data/maintenance.json`) в приложението. */
class SiteMaintenanceTest {
    private val clock = FixedClock(Instant.parse("2026-09-26T10:00:00Z"))
    private val base = "https://chyavorec.org"

    @Test fun parsesTheAdminFile() {
        assertEquals(SiteMaintenance.NONE, SiteMaintenance.parse("""{"siteOff": false, "pagesOff": []}"""))
        val m = SiteMaintenance.parse("""{"siteOff": false, "pagesOff": ["/history/", "/load", 5, ""], "extra": 1}""")!!
        assertEquals(setOf("/history", "/load"), m.pagesOff)
        assertTrue(m.isOff("/history"))
        assertTrue(m.isOffUrl("$base/history/"))
        assertFalse(m.isOffUrl("$base/about"))
        assertFalse(m.isOffUrl("не е адрес"))
        assertTrue(SiteMaintenance.parse("""{"siteOff": true}""")!!.isOffUrl("$base/about"))
        assertNull(SiteMaintenance.parse("<html>captive portal</html>"))
        assertNull(SiteMaintenance.parse("[]"))
    }

    private class Site : SiteContentService {
        var maintenance: Outcome<SiteMaintenance> = Outcome.Success(SiteMaintenance.NONE)
        var maintenanceCalls = 0
        var pageCalls = 0
        override suspend fun fetchMaintenance(): Outcome<SiteMaintenance> {
            maintenanceCalls++
            return maintenance
        }
        override suspend fun fetchPage(url: String): Outcome<SitePage> {
            pageCalls++
            return Outcome.Success(SitePage(url, "Страница", emptyList(), emptyList()))
        }
        override suspend fun fetchGallery(news: List<NewsArticle>?): Outcome<List<GalleryPhoto>> = Outcome.Success(
            listOf(
                GalleryPhoto("h1", "", "t", "https://chyavorec.org/a.jpg", "История", "https://chyavorec.org/history"),
                GalleryPhoto("n1", "", "t", "https://chyavorec.org/b.jpg", "Природата", "https://chyavorec.org/nature"),
                GalleryPhoto("news:1", "", "t", "https://chyavorec.org/c.jpg", GalleryAlbum.NEWS, "https://chyavorec.org/news/1"),
            ),
        )
        override suspend fun fetchDocuments(): Outcome<List<SiteDocument>> = Outcome.Success(
            listOf(
                SiteDocument("d", "Устав", "https://chyavorec.org/u.pdf", kind = DocumentKind.DOCUMENT),
                SiteDocument("p", "Статия", "https://chyavorec.org/p.pdf", kind = DocumentKind.PUBLICATION),
            ),
        )
        override suspend fun discoverLinks(): Outcome<List<SiteLink>> = error("-")
        override suspend fun fetchContacts(links: List<SiteLink>): Outcome<Contacts> = error("-")
        override suspend fun fetchSearchIndex(): Outcome<List<SiteSearchDoc>> = error("-")
        override suspend fun fetchFeast(date: String): Outcome<org.chyavorec.domain.model.DailyFeast> = error("-")
        override suspend fun fetchMessages(): Outcome<List<org.chyavorec.domain.model.AppMessage>> = error("-")
    }

    @Test fun stoppedPageShowsMaintenanceInsteadOfTheCachedCopy() = runTest {
        val site = Site()
        val repo = SiteRepository(site, InMemoryPayloadCache { clock.now().toEpochMilli() }, clock)
        assertTrue(repo.page("$base/history") is Outcome.Success)
        // Админът спира страницата: след 10 мин. приложението научава — без старото съдържание.
        site.maintenance = Outcome.Success(SiteMaintenance(pagesOff = setOf("/history")))
        clock.advanceSeconds(11 * 60)
        assertEquals(Outcome.Failure(AppError.Maintenance), repo.page("$base/history"))
        assertTrue(repo.page("$base/about") is Outcome.Success)
        // Кешира се: втора проверка в 10-те минути не тегли файла отново.
        val calls = site.maintenanceCalls
        repo.page("$base/history")
        assertEquals(calls, site.maintenanceCalls)
        // Без връзка — последно известното.
        site.maintenance = Outcome.Failure(AppError.Network)
        clock.advanceSeconds(11 * 60)
        assertEquals(Outcome.Failure(AppError.Maintenance), repo.page("$base/history"))
    }

    @Test fun withoutConnectionAndCacheNothingIsStopped() = runTest {
        val site = Site().apply { maintenance = Outcome.Failure(AppError.Network) }
        val repo = SiteRepository(site, InMemoryPayloadCache { clock.now().toEpochMilli() }, clock)
        assertEquals(SiteMaintenance.NONE, repo.maintenance())
        assertTrue(repo.page("$base/history") is Outcome.Success)
    }

    @Test fun galleryAndDocumentsHideStoppedParts() = runTest {
        val site = Site().apply { maintenance = Outcome.Success(SiteMaintenance(pagesOff = setOf("/history", "/load"))) }
        val repo = SiteRepository(site, InMemoryPayloadCache { clock.now().toEpochMilli() }, clock)
        val albums = (repo.gallery() as Outcome.Success).value.data.map { it.name }
        assertEquals(listOf("Природата", GalleryAlbum.NEWS), albums)
        assertEquals(listOf("p"), (repo.documents() as Outcome.Success).value.data.map { it.id })
        // Спрени и двете части на документите — „в ремонт“.
        site.maintenance = Outcome.Success(SiteMaintenance(pagesOff = setOf("/load", "/istoricheski-publikacii")))
        assertEquals(Outcome.Failure(AppError.Maintenance), repo.documents(force = true))
        // Целият сайт — всичко.
        site.maintenance = Outcome.Success(SiteMaintenance(siteOff = true))
        assertEquals(Outcome.Failure(AppError.Maintenance), repo.gallery(force = true))
        assertEquals(Outcome.Failure(AppError.Maintenance), repo.page("$base/about", force = true))
    }
}
