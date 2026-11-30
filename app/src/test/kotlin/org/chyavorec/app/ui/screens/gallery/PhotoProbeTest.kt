package org.chyavorec.app.ui.screens.gallery

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Тихата проверка на снимките в галерията (HEAD): най-много две заявки едновременно, всяка
 * снимка веднъж (липсващите — ден, наличните — седмица), отвореният албум пред другите, а при
 * първия неясен отговор (без връзка, претоварен сайт) — спира.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PhotoProbeTest {
    private var now = 5_000_000L
    private val misses = TimedUrlSet(ttlMs = TimedUrlSet.DAY_MS, now = { now })
    private val checks = TimedUrlSet(ttlMs = TimedUrlSet.WEEK_MS, now = { now })
    private val asked = mutableListOf<String>()

    private fun url(n: Int) = "https://chyavorec.org/pictures/exh/$n-t.jpg"

    private fun TestScope.probe(answer: suspend (String) -> PhotoCheck) =
        PhotoProbe(this, head = { asked += it; answer(it) }, misses = misses, checks = checks)

    @Test fun missingPhotosAreRecordedAndPresentOnesAreNotAskedAgain() = runTest {
        val gone = setOf(url(2), url(3))
        val p = probe { if (it in gone) PhotoCheck.Missing else PhotoCheck.Present }
        p.request((1..4).map(::url))
        advanceUntilIdle()
        assertEquals(gone, misses.active(), "броят на корицата: 2, не 4")
        assertEquals(setOf(url(1), url(4)), checks.active())
        assertEquals(4, asked.size)

        // Ново отваряне на галерията — нищо не се пита (сайтът е малък).
        p.request((1..4).map(::url))
        advanceUntilIdle()
        assertEquals(4, asked.size)

        // След деня липсващите се питат пак (сайтът може да ги е върнал); наличните — едва след седмица.
        now += TimedUrlSet.DAY_MS + 1
        p.request((1..4).map(::url))
        advanceUntilIdle()
        assertEquals(listOf(url(2), url(3)), asked.drop(4))
    }

    @Test fun atMostTwoRequestsAtATime() = runTest {
        val gates = (1..6).associate { url(it) to CompletableDeferred<PhotoCheck>() }
        var running = 0
        var peak = 0
        val p = probe { u ->
            running++; peak = maxOf(peak, running)
            gates.getValue(u).await().also { running-- }
        }
        p.request((1..6).map(::url))
        runCurrent()
        assertEquals(2, running)
        gates.values.forEach { it.complete(PhotoCheck.Present) }
        advanceUntilIdle()
        assertEquals(2, peak)
        assertEquals(6, asked.size)
        assertEquals(0, p.pending)
    }

    @Test fun anUnclearAnswerStopsTheProbe() = runTest {
        val p = probe { if (it == url(1)) PhotoCheck.Unknown else PhotoCheck.Present }
        p.request((1..8).map(::url))
        advanceUntilIdle()
        assertTrue(asked.size <= 2, "без връзка/претоварване — не продължава: $asked")
        assertTrue(misses.active().isEmpty(), "неясното не е „липсва“")
        assertEquals(0, p.pending)
        // Следващото отваряне опитва пак.
        val before = asked.size
        p.request((1..8).map(::url))
        advanceUntilIdle()
        assertTrue(url(1) in asked.drop(before))
    }

    @Test fun anErrorCountsAsUnclear() = runTest {
        val p = probe { throw java.io.IOException("Unable to resolve host") }
        p.request((1..3).map(::url))
        advanceUntilIdle()
        assertTrue(misses.active().isEmpty())
        assertTrue(checks.active().isEmpty())
        assertEquals(0, p.pending)
    }

    @Test fun theOpenedAlbumGoesFirst() = runTest {
        val gate = CompletableDeferred<PhotoCheck>()
        val p = probe { if (it == url(1) || it == url(2)) gate.await() else PhotoCheck.Present }
        p.request((1..6).map(::url))
        runCurrent()
        // Двата работника чакат 1 и 2; отвореният албум (10, 11) — пред 3..6.
        p.request(listOf(url(10), url(11), url(5)), first = true)
        gate.complete(PhotoCheck.Present)
        advanceUntilIdle()
        assertEquals(listOf(url(1), url(2)), asked.take(2))
        assertEquals(setOf(url(10), url(11), url(5)), asked.subList(2, 5).toSet())
        assertEquals(8, asked.size, "всяка снимка — веднъж")
    }

    @Test fun onlyPhotosFromTheSiteOverHttpsAreProbed() = runTest {
        val p = PhotoProbe(this, head = { asked += it; PhotoCheck.Present }, misses = misses, checks = checks)
        p.request(listOf("http://chyavorec.org/a.jpg", "https://example.org/b.jpg", "https://www.chyavorec.org/c.jpg"))
        advanceUntilIdle()
        assertEquals(listOf("https://www.chyavorec.org/c.jpg"), asked)
    }

    @Test fun answersFromTheSite() {
        assertEquals(PhotoCheck.Missing, PhotoProbe.checkOf(404))
        assertEquals(PhotoCheck.Missing, PhotoProbe.checkOf(410))
        assertEquals(PhotoCheck.Present, PhotoProbe.checkOf(200))
        assertEquals(PhotoCheck.Unknown, PhotoProbe.checkOf(429))
        assertEquals(PhotoCheck.Unknown, PhotoProbe.checkOf(503))
        assertEquals(PhotoCheck.Unknown, PhotoProbe.checkOf(403))
    }
}
