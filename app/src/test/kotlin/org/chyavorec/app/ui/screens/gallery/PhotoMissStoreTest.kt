package org.chyavorec.app.ui.screens.gallery

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.domain.model.GalleryAlbum
import org.chyavorec.domain.model.GalleryPhoto
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Пропуските на диска (SharedPreferences): след смърт на процеса корицата, албумът и прегледът
 * броят без липсващите от първия кадър; изтеклите записи се махат при зареждането.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class PhotoMissStoreTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    private fun waitUntil(what: String, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + 10_000
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("не дочакахме: $what")
            Thread.sleep(10)
        }
    }

    private fun photo(n: Int) = GalleryPhoto("e-$n", "", "https://chyavorec.org/pictures/e-$n-t.jpg", "https://chyavorec.org/pictures/e-$n.jpg", "Изложба", "")

    @Test fun missesSurviveAProcessDeath() {
        val prefs = app.getSharedPreferences("photo_misses_test", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val album = GalleryAlbum("Изложба", (1..30).map(::photo))

        // Първият процес: 21 снимки липсват на сайта.
        val first = TimedUrlSet()
        PhotoMissStore.bind(prefs, first)
        (10..30).forEach { first.record(photo(it).thumbUrl) }
        waitUntil("записът на диска") { prefs.all.size == 21 }

        // Новият процес (прегледът, възстановен на „1 / 9“): същото от диска.
        val restarted = TimedUrlSet()
        PhotoMissStore.bind(prefs, restarted)
        assertEquals(9, listOf(album).withoutMissing(restarted.active()).single().photos.size)
    }

    @Test fun expiredMissesAreRemovedFromTheDiskOnLoad() {
        val prefs = app.getSharedPreferences("photo_misses_test2", Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        prefs.edit().clear()
            .putLong(photo(1).thumbUrl, now - TimedUrlSet.DAY_MS - 60_000)
            .putLong(photo(2).thumbUrl, now - 60_000)
            .putString("чуждо", "x")
            .commit()
        val set = TimedUrlSet()
        PhotoMissStore.bind(prefs, set)
        assertEquals(setOf(photo(2).thumbUrl), set.active(), "върнатата на сайта снимка се показва пак")
        waitUntil("изтеклият запис е махнат") { !prefs.contains(photo(1).thumbUrl) }
        assertTrue(prefs.contains(photo(2).thumbUrl))

        set.forget(photo(2).thumbUrl)
        waitUntil("забравеният запис е махнат") { !prefs.contains(photo(2).thumbUrl) }
        assertFalse(set.isActive(photo(2).thumbUrl))
    }
}
