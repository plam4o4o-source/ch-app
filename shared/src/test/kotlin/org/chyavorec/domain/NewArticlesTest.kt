package org.chyavorec.domain

import org.chyavorec.domain.model.NewArticles
import org.chyavorec.domain.model.NewsArticle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NewArticlesTest {
    private fun a(id: String) = NewsArticle(id, "Новина $id", "https://chyavorec.org/news/$id")
    private fun list(vararg ids: String) = ids.map { a(it) }

    @Test fun firstRunOnlyRemembers() {
        val d = NewArticles.detect(list("c", "b", "a"), seen = null, legacyLastId = null)
        assertNull(d.announce)
        assertEquals(listOf("c", "b", "a"), d.seen)
    }

    @Test fun announcesTheNewestUnseen() {
        val d = NewArticles.detect(list("d", "c", "b"), seen = listOf("c", "b", "a"), legacyLastId = "c")
        assertEquals("d", d.announce?.id)
        assertEquals(listOf("d", "c", "b", "a"), d.seen)
    }

    @Test fun deletedNewestDoesNotAnnounceAnOlderOne() {
        // „c“ е изтрита от сайта — „b“ вече е видяна, не е нова.
        val d = NewArticles.detect(list("b", "a"), seen = listOf("c", "b", "a"), legacyLastId = "c")
        assertNull(d.announce)
        assertEquals(listOf("b", "a", "c"), d.seen)
    }

    @Test fun migratesFromTheLegacyLastId() {
        assertEquals("d", NewArticles.detect(list("d", "c", "b"), seen = null, legacyLastId = "c").announce?.id)
        assertNull(NewArticles.detect(list("c", "b"), seen = null, legacyLastId = "c").announce)
        // Старата последна вече не е в списъка — както преди: най-новата (еднократно, при преминаването).
        assertEquals("b", NewArticles.detect(list("b", "a"), seen = null, legacyLastId = "x").announce?.id)
    }

    @Test fun seenIsBounded() {
        val old = (1..NewArticles.MAX_SEEN).map { "old$it" }
        val d = NewArticles.detect(list("new"), seen = old, legacyLastId = null)
        assertEquals(NewArticles.MAX_SEEN, d.seen.size)
        assertEquals("new", d.seen.first())
        assertEquals("new", d.announce?.id)
    }
}
