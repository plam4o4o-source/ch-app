package org.chyavorec.app.ui.screens.gallery

import org.chyavorec.domain.model.GalleryAlbum
import org.chyavorec.domain.model.GalleryPhoto
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Снимките, които сайтът няма (404/410): отпадат от албума и от броя му, празен албум изчезва,
 * а след деня снимката пак се пробва — ако сайтът я върне, тя се появява. Записаното на диска
 * се връща в нов процес (без изтеклите, най-много [TimedUrlSet.MAX_ENTRIES]).
 */
class PhotoMissesTest {
    private var now = 1_000_000L
    private val misses = TimedUrlSet(ttlMs = TimedUrlSet.DAY_MS, now = { now })

    private fun photo(n: Int, album: String) = GalleryPhoto("$album-$n", "", "https://chyavorec.org/files/exh-$n-t.jpg", "https://chyavorec.org/files/exh-$n.jpg", album, "")
    private val exhibition = GalleryAlbum("Фотодокументална изложба", (1..4).map { photo(it, "Фотодокументална изложба") })
    private val feast = GalleryAlbum("Празници", listOf(photo(9, "Празници")))

    @Test fun missingPhotosLeaveTheAlbumAndItsCount() {
        misses.record(exhibition.photos[1].thumbUrl)
        misses.record(exhibition.photos[3].thumbUrl)
        val albums = listOf(exhibition, feast).withoutMissing(misses.active())
        assertEquals(listOf(1, 3).map { "Фотодокументална изложба-$it" }, albums[0].photos.map { it.id })
        assertEquals(2, albums[0].photos.size, "броят в албума е без липсващите")
        assertSame(feast, albums[1], "албум без пропуски остава същият")
    }

    @Test fun anAlbumWithoutPhotosIsHidden() {
        misses.record(feast.photos.single().thumbUrl)
        assertEquals(listOf(exhibition.name), listOf(exhibition, feast).withoutMissing(misses.active()).map { it.name })
    }

    @Test fun noMissesKeepsTheSameList() {
        val albums = listOf(exhibition, feast)
        assertSame(albums, albums.withoutMissing(misses.active()))
    }

    @Test fun aMissExpiresAfterADaySoARestoredPhotoComesBack() {
        val url = exhibition.photos[0].thumbUrl
        misses.record(url)
        now += TimedUrlSet.DAY_MS
        assertTrue(url in misses.active(), "до края на деня — още липсва")
        now += 1
        assertTrue(misses.active().isEmpty(), "след деня — пак се пробва")
        assertEquals(4, listOf(exhibition).withoutMissing(misses.active()).single().photos.size)
    }

    @Test fun aClockTurnedBackDoesNotExtendTheMiss() {
        misses.record(exhibition.photos[0].thumbUrl)
        now -= 1
        assertTrue(misses.active().isEmpty())
    }

    @Test fun repeatingAFreshMissDoesNotChangeTheState() {
        val url = exhibition.photos[0].thumbUrl
        misses.record(url)
        val before = misses.marks.value
        now += 1_000
        misses.record(url)
        assertSame(before, misses.marks.value, "без излишно прекомпозиране")
    }

    @Test fun expiredMissesArePrunedOnTheNextRecord() {
        misses.record(exhibition.photos[0].thumbUrl)
        now += TimedUrlSet.DAY_MS + 1
        misses.record(exhibition.photos[1].thumbUrl)
        assertEquals(setOf(exhibition.photos[1].thumbUrl), misses.marks.value.keys)
    }

    @Test fun blankAddressesAreIgnored() {
        misses.record(null)
        misses.record("")
        assertTrue(misses.marks.value.isEmpty())
    }

    private class FakeDisk : TimedUrlSet.Persistence {
        val saved = LinkedHashMap<String, Long>()
        override fun put(url: String, at: Long) { saved[url] = at }
        override fun remove(url: String) { saved.remove(url) }
    }

    @Test fun recordedAndForgottenMarksGoToTheDisk() {
        val disk = FakeDisk()
        misses.persistence = disk
        val url = exhibition.photos[0].thumbUrl
        misses.record(url)
        assertEquals(mapOf(url to now), disk.saved)
        now += 1_000
        misses.record(url)
        assertEquals(mapOf(url to now - 1_000), disk.saved, "повторението не се записва наново")
        misses.forget(url)
        assertTrue(disk.saved.isEmpty())
        assertTrue(misses.active().isEmpty())
        misses.forget(url)
    }

    /** Смърт на процеса: новият процес чете записаното — броят е същият още от първия кадър. */
    @Test fun aNewProcessRestoresTheMissesFromTheDisk() {
        val disk = FakeDisk()
        misses.persistence = disk
        misses.record(exhibition.photos[1].thumbUrl)
        misses.record(exhibition.photos[2].thumbUrl)
        now += 60_000
        val restarted = TimedUrlSet(ttlMs = TimedUrlSet.DAY_MS, now = { now })
        val keep = restarted.restore(disk.saved)
        assertEquals(disk.saved, keep)
        val albums = listOf(exhibition, feast).withoutMissing(restarted.active())
        assertEquals(2, albums[0].photos.size, "корицата, албумът и прегледът: 2, не 4")
    }

    @Test fun restoreDropsExpiredMarksAndKeepsNewerOnesFromMemory() {
        val old = exhibition.photos[0].thumbUrl
        val kept = exhibition.photos[1].thumbUrl
        val fresh = exhibition.photos[2].thumbUrl
        val saved = mapOf(old to now - TimedUrlSet.DAY_MS - 1, kept to now - 10, fresh to now - 50)
        // Отбелязана в паметта преди зареждането — по-новото време остава.
        misses.record(fresh)
        val keep = misses.restore(saved)
        assertEquals(mapOf(kept to now - 10, fresh to now), keep)
        assertEquals(setOf(kept, fresh), misses.active())
    }

    @Test fun theStoreIsBoundedKeepingTheNewestMarks() {
        val small = TimedUrlSet(ttlMs = TimedUrlSet.DAY_MS, maxEntries = 3, now = { now })
        (1..5).forEach { now += 1; small.record("https://chyavorec.org/p$it.jpg") }
        assertEquals((3..5).map { "https://chyavorec.org/p$it.jpg" }.toSet(), small.active())
        val keep = small.restore((10..15).associate { "https://chyavorec.org/q$it.jpg" to now - 100 + it })
        assertEquals(3, keep.size)
        assertEquals((3..5).map { "https://chyavorec.org/p$it.jpg" }.toSet(), keep.keys, "най-новите остават")
    }

    @Test fun aMissingPhotoLosesItsPresentMark() {
        val url = "https://chyavorec.org/pictures/x.jpg"
        try {
            PhotoChecks.record(url)
            recordMissingPhoto(url)
            assertTrue(url in PhotoMisses.active())
            assertTrue(!PhotoChecks.isActive(url), "следващата проверка я пита пак")
        } finally {
            PhotoMisses.clear(); PhotoChecks.clear()
        }
    }
}
