package org.chyavorec.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.chyavorec.core.AppError
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.EventsRepository
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.repository.InMemoryPayloadCache
import org.chyavorec.domain.service.EventsService
import org.chyavorec.domain.service.Fetched
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals

class EventsRepositoryTest {
    private val clock = FixedClock(Instant.parse("2026-09-26T10:00:00Z"))

    private fun ev(id: String, date: String?, time: String? = null, endDate: String? = null, month: String? = null) =
        Event(id = id, title = id, date = date, time = time, sourceUrl = "https://example.org/$id", endDate = endDate, month = month)

    private class FakeEvents(val list: List<Event>) : EventsService {
        override suspend fun fetchEvents(): Outcome<List<Event>> = Outcome.Success(list)
    }

    @Test fun pastEventsAreDroppedNotRolledForward() = runTest {
        // Календарът е по години: минали прояви от 2026 не стават „2027“ — просто отпадат.
        val source = listOf(
            ev("baba-marta", "2026-03-01"),
            ev("new-year", "2026-01-01"),
            ev("concert", "2026-11-05"),
            ev("christmas", "2026-12-24"),
            ev("today-late", "2026-09-26", time = "18:00"),
            ev("today-early", "2026-09-26", time = "10:00"),
            ev("jan-2027", "2027-01-02"),
            // Многодневна, започнала вчера — тече; без ден през септември — до края на месеца.
            ev("fair", "2026-09-25", endDate = "2026-09-27"),
            ev("festival", null, month = "2026-09"),
            ev("august", null, month = "2026-08"),
        )
        val repo = EventsRepository(FakeEvents(source), InMemoryPayloadCache(), clock, Dispatchers.Unconfined)

        val current = (repo.events(force = true) as Outcome.Success).value.data
        assertEquals(
            listOf("fair", "today-early", "today-late", "festival", "concert", "christmas", "jan-2027"),
            current.map { it.id },
        )
        assertEquals("2026-12-24", current.first { it.id == "christmas" }.date)
        assertEquals(current.map { it.id }, repo.upcoming(repo.cachedCurrent()!!.data).map { it.id })
        assertEquals(current, repo.cachedRolled()!!.data)
    }

    @Test fun upcomingSortsEvenUnsortedInput() {
        val repo = EventsRepository(FakeEvents(emptyList()), InMemoryPayloadCache(), clock, Dispatchers.Unconfined)
        val out = repo.upcoming(listOf(ev("b", "2026-12-01"), ev("past", "2026-01-01"), ev("a", "2026-10-01"), ev("no-date", null)))
        assertEquals(listOf("a", "b"), out.map { it.id })
    }

    @Test fun cacheReadLaterDropsWhatHasPassedMeanwhile() = runTest {
        val repo = EventsRepository(FakeEvents(listOf(ev("sep", "2026-09-28"), ev("oct", "2026-10-02"))), InMemoryPayloadCache(), clock, Dispatchers.Unconfined)
        repo.events(force = true)
        clock.advanceSeconds(3 * 24 * 3600L)
        assertEquals(listOf("oct"), repo.cachedCurrent()!!.data.map { it.id })
    }

    /** [next] — отговорът на сайта; хеш `null` — непълни данни. */
    private class HashedEvents(var next: Outcome<Fetched<List<Event>>>) : EventsService {
        override suspend fun fetchEvents(): Outcome<List<Event>> = error("не се ползва")
        override suspend fun fetchEventsIfChanged(knownHash: String?, fresh: Boolean) = next
    }

    @Test fun onlyFreshCompleteCalendarsReachTheListener() = runTest {
        val a = listOf(ev("past", "2026-03-01"), ev("a", "2026-10-02"))
        val b = listOf(ev("b", "2026-10-09"))
        val site = HashedEvents(Outcome.Success(Fetched.Changed(a, "h1")))
        val cache = InMemoryPayloadCache()
        val seen = mutableListOf<Pair<List<Event>, List<Event>?>>()
        val repo = EventsRepository(site, cache, clock, Dispatchers.Unconfined, onFresh = { fresh, previous -> seen += fresh to previous })

        repo.events(force = true)
        assertEquals(listOf<Pair<List<Event>, List<Event>?>>(a to null), seen, "целият календар, и с миналите")
        // Пресен кеш, грешка и непълни данни — нищо.
        repo.events(force = false)
        site.next = Outcome.Failure(AppError.Network)
        repo.events(force = true)
        site.next = Outcome.Success(Fetched.Changed(b, null))
        repo.events(force = true)
        assertEquals(1, seen.size)
        // Нов календар — с предишния; същият — потвърден.
        site.next = Outcome.Success(Fetched.Changed(a, "h1"))
        repo.events(force = true)
        site.next = Outcome.Success(Fetched.Unchanged)
        repo.events(force = true)
        assertEquals(listOf(a to b, a to null), seen.drop(1))
    }

    @Test fun listenerErrorDoesNotStopTheEvents() = runTest {
        val list = listOf(ev("a", "2026-10-02"))
        val repo = EventsRepository(
            HashedEvents(Outcome.Success(Fetched.Changed(list, "h1"))), InMemoryPayloadCache(), clock, Dispatchers.Unconfined,
            onFresh = { _, _ -> error("база") },
        )
        assertEquals(list, (repo.events(force = true) as Outcome.Success).value.data)
    }
}
