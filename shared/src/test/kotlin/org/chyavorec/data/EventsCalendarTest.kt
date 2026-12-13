package org.chyavorec.data

import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.TestUtil
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.data.repository.EventsRepository
import org.chyavorec.data.site.ChyavorecSiteService
import org.chyavorec.data.site.SiteJsonParser
import org.chyavorec.domain.model.Contacts
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventCalendar
import org.chyavorec.domain.model.EventKeys
import org.chyavorec.domain.model.TomorrowReminder
import org.chyavorec.domain.model.WeeklyDigest
import org.chyavorec.domain.repository.InMemoryPayloadCache
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Календарът на сайта по години — с РЕАЛНИТЕ файлове от chyavorec.org (site-yavorec):
 * `site-index-2026-12.json` — javora/index.json от 12.12.2026 (само проявите и една страница),
 * `site-events-2027.json` — data/events-2027.json. `site-index-2027-01.json` е индексът, какъвто
 * build-preview.py ще сглоби на 1 януари от data/events-2027.json (ден „21–23“, без ден — "").
 */
class EventsCalendarTest {
    private lateinit var server: MockWebServer
    private val parser = SiteJsonParser("https://chyavorec.org")
    private val requests = CopyOnWriteArrayList<String>()

    @Volatile private var index = TestUtil.resource("site-index-2026-12.json")
    /** null — 404 („още не е публикуван“); "503" — временна грешка. */
    @Volatile private var next2027: String? = TestUtil.resource("site-events-2027.json")

    @BeforeTest fun start() {
        server = MockWebServer().apply {
            dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    requests += request.path.orEmpty()
                    return when (request.path) {
                        "/javora/index.json" -> MockResponse().setBody(index)
                        "/data/events-2027.json" -> when (val n = next2027) {
                            null -> MockResponse().setResponseCode(404).setBody("<!DOCTYPE html><title>404</title>")
                            "503" -> MockResponse().setResponseCode(503)
                            else -> MockResponse().setBody(n)
                        }
                        // Сайтът връща HTML страница с 404 за липсващ файл.
                        else -> MockResponse().setResponseCode(404).setBody("<!DOCTYPE html><title>404</title>")
                    }
                }
            }
            start()
        }
    }

    @AfterTest fun stop() = server.shutdown()

    private fun clockAt(day: String) = FixedClock(Instant.parse("${day}T10:00:00Z"))

    private fun site(clock: FixedClock): ChyavorecSiteService {
        val base = server.url("/").toString().trimEnd('/')
        val fallback = Contacts("НЧ", null, emptyList(), emptyList(), emptyList(), base, null, emptyList(), "q", false, null)
        return ChyavorecSiteService(HttpFetcher(OkHttpClient.Builder().callTimeout(5, TimeUnit.SECONDS).build(), "test"), base, clock, fallback)
    }

    private fun Outcome<org.chyavorec.core.Synced<List<Event>>>.list(): List<Event> = assertIs<Outcome.Success<org.chyavorec.core.Synced<List<Event>>>>(this).value.data

    private fun List<Event>.titles() = map { it.title }

    // ------------------------------------------------------------------ разчитане

    @Test fun realIndexKeepsYearRangesAndUndatedEntries() {
        val cal = parser.parseIndexCalendar(index, 2000)
        assertEquals(2026, cal.year)
        // Всички 75 прояви — и двете многодневни, и 12-те без ден (досега отпадаха).
        assertEquals(75, cal.events.size)
        assertEquals(12, cal.events.count { EventCalendar.isUndated(it) })
        val christmas = cal.events.single { it.title == "Коледа — Дядо Коледа пристига" }
        assertEquals("2026-12-18", christmas.date)
        assertEquals("2026-12-23", christmas.endDate)
        assertEquals("ev:2026-12-18~2026-12-23:коледа-дядо-коледа-пристига", christmas.id)
        val newYear = cal.events.single { it.title == "Нова година" }
        assertEquals("2026-12-21" to "2026-12-23", newYear.date to newYear.endDate)
        val pelin = cal.events.single { it.title == "„Празник на пелина“" }
        assertNull(pelin.date)
        assertNull(pelin.time)
        assertEquals("2026-12", pelin.month)
        assertEquals("ev:2026-12:празник-на-пелина", pelin.id)
        // Истинската година: януари 2026, не „следващото настъпване“.
        assertEquals("2026-01-12", cal.events.single { it.title == "Джек Лондон" }.date)
        assertEquals("2026-04-04", cal.events.single { it.title == "Лазаровден" }.date)
    }

    @Test fun nextYearFileParsesRangesFromToAndNullDays() {
        val cal = parser.parseYearCalendar(TestUtil.resource("site-events-2027.json"), "Читалището")!!
        assertEquals(2027, cal.year)
        assertEquals(99, cal.events.size)
        val christmas = cal.events.single { it.title == "Коледа — Дядо Коледа пристига" }
        assertEquals("2027-12-21" to "2027-12-23", christmas.date to christmas.endDate)
        assertEquals("2027-01-02", cal.events.first().date)
        assertEquals("Блага Димитрова", cal.events.first().title)
        assertEquals("Читалището", cal.events.first().place)
        val chintulov = cal.events.single { it.title == "Добри Чинтулов" }
        assertNull(chintulov.date)
        assertEquals("2027-09", chintulov.month)
        // Два пъти „Участие във фестивали“ (юни и юли) — различни ключове по месеца.
        assertEquals(3, cal.events.count { it.title == "Участие във фестивали" })
        assertEquals(cal.events.size, cal.events.map { it.id }.toSet().size)
        assertNull(parser.parseYearCalendar("""{"months":{}}""", null), "файл без година не е календар")
    }

    @Test fun dayRangesWithAnyDashOrSpace() {
        assertEquals(6 to null, parser.parseDays("06", null))
        assertEquals(21 to 23, parser.parseDays("21", "23"))
        for (d in listOf("18 –23", "18–23", "18 - 23", "18-23", "18 — 23", "18 − 23", "18 ‒23", " 18 –23 ")) {
            assertEquals(18 to 23, parser.parseDays(d, null), d)
        }
        assertNull(parser.parseDays("", null))
        assertNull(parser.parseDays(null, null))
        assertNull(parser.parseDays("18 и 20", null))
        // Период през края на месеца („30–2“) — краят е в следващия месец.
        val cross = parser.parseIndexCalendar(
            """{"docs":[{"type":"event","title":"Седмица","day":"30–2","monthNum":"11","year":2026}]}""", 2026,
        ).events.single()
        assertEquals("2026-11-30" to "2026-12-02", cross.date to cross.endDate)
        // Невъзможен ден — под месеца, без ден (не изчезва).
        val bad = parser.parseIndexCalendar("""{"docs":[{"type":"event","title":"Х","day":"31","monthNum":"02","year":2027}]}""", 2026).events.single()
        assertNull(bad.date)
        assertEquals("2027-02", bad.month)
    }

    // ------------------------------------------------------------------ декември → януари

    @Test fun december13ShowsChristmasRangeAndJanuary2027() = runTest {
        val clock = clockAt("2026-12-13")
        val list = EventsRepository(site(clock), InMemoryPayloadCache { clock.now().toEpochMilli() }, clock).events(force = true).list()
        assertEquals(
            listOf("Коледа — Дядо Коледа пристига", "Игнажден", "Нова година", "„Празник на пелина“", "Блага Димитрова", "Умберто Еко"),
            list.take(6).titles(),
        )
        // Никакви януарски прояви от 2026 с дата 2027.
        assertFalse(list.any { it.title == "Джек Лондон" })
        assertTrue(list.none { (it.date ?: it.month!!) < "2026-12" })
        // Лазаровден — само датата от календара за 2027.
        assertEquals(listOf("2027-04-24"), list.filter { it.title == "Лазаровден" }.map { it.date })
        assertTrue("/data/events-2027.json" in requests)
    }

    @Test fun december24DropsFinishedRangesButKeepsUndatedMonth() = runTest {
        val clock = clockAt("2026-12-24")
        val list = EventsRepository(site(clock), InMemoryPayloadCache { clock.now().toEpochMilli() }, clock).events(force = true).list()
        assertEquals(listOf("„Празник на пелина“", "Блага Димитрова"), list.take(2).titles())
        assertFalse(list.any { it.title == "Нова година" && it.date!!.startsWith("2026") })
    }

    @Test fun december21KeepsTheRunningRange() = runTest {
        val clock = clockAt("2026-12-21")
        val list = EventsRepository(site(clock), InMemoryPayloadCache { clock.now().toEpochMilli() }, clock).events(force = true).list()
        assertEquals("Коледа — Дядо Коледа пристига", list.first().title)
        assertTrue(EventCalendar.isOngoing(list.first(), LocalDate.of(2026, 12, 21)))
    }

    @Test fun newYearWithNextYearFile() = runTest {
        val clock = clockAt("2026-12-31")
        val repo = EventsRepository(site(clock), InMemoryPayloadCache { clock.now().toEpochMilli() }, clock)
        assertEquals(listOf("„Празник на пелина“", "Блага Димитрова"), repo.events(force = true).list().take(2).titles())
        // 1 януари, без връзка: кешът — само 2027, нищо от 2026.
        clock.advanceSeconds(24 * 3600L)
        val cached = repo.cachedCurrent()!!.data
        assertEquals("Блага Димитрова", cached.first().title)
        assertTrue(cached.all { (it.date ?: it.month!!).startsWith("2027") })
    }

    @Test fun newYearWithoutNextYearFileDoesNotResurrect2026() = runTest {
        next2027 = null
        val clock = clockAt("2026-12-31")
        val cache = InMemoryPayloadCache { clock.now().toEpochMilli() }
        val repo = EventsRepository(site(clock), cache, clock)
        assertEquals(listOf("„Празник на пелина“"), repo.events(force = true).list().titles())
        // 1 януари: старият индекс (2026) в кеша не връща нито една минала проява.
        clock.advanceSeconds(24 * 3600L)
        assertEquals(emptyList(), repo.cachedCurrent()!!.data)
        // Сайтът още не е сменил индекса — пак празно, без грешка; 404 за 2027 е нормално.
        assertEquals(emptyList(), repo.events(force = true).list())
        // Сайтът сменя индекса на 2027 (без календар за 2028) — януари 2027.
        index = TestUtil.resource("site-index-2027-01.json")
        clock.advanceSeconds(600)
        val list = repo.events(force = true).list()
        assertEquals(listOf("Блага Димитрова", "Умберто Еко", "Богоявление · Йордановден"), list.take(3).titles())
        assertEquals("2027-12-21", list.single { it.title == "Коледа — Дядо Коледа пристига" }.date)
        assertEquals("2027-12-23", list.single { it.title == "Коледа — Дядо Коледа пристига" }.endDate)
        // Календарът за 2028 се тегли чак от октомври 2027.
        assertFalse(requests.any { it.contains("events-2028") })
    }

    @Test fun january2027IndexMatchesTheKeysFromTheNextYearFile() {
        // Една и съща проява има един и същ ключ — от data/events-2027.json през декември и от индекса през януари:
        // звънчето, поставено през декември, остава на нея.
        val fromFile = parser.parseYearCalendar(TestUtil.resource("site-events-2027.json"), null)!!.events.map { it.id }.toSet()
        val fromIndex = parser.parseIndexCalendar(TestUtil.resource("site-index-2027-01.json"), 2027).events.map { it.id }.toSet()
        assertEquals(fromFile, fromIndex)
    }

    @Test fun nextYearIsFetchedOnlyFromOctober() = runTest {
        val clock = clockAt("2026-09-30")
        val repo = EventsRepository(site(clock), InMemoryPayloadCache { clock.now().toEpochMilli() }, clock)
        val sep = repo.events(force = true).list()
        assertFalse(requests.any { it.contains("events-2027") })
        assertTrue(sep.all { it.date?.startsWith("2026") ?: true })
        clock.advanceSeconds(24 * 3600L)
        val oct = repo.events(force = true).list()
        assertTrue("/data/events-2027.json" in requests)
        assertEquals("2027-12-27", oct.last { it.date != null }.date)
    }

    @Test fun unchangedFilesAreNotParsedAgainButANewNextYearFileIs() = runTest {
        val clock = clockAt("2026-12-13")
        val svc = site(clock)
        val repo = EventsRepository(svc, InMemoryPayloadCache { clock.now().toEpochMilli() }, clock)
        val first = repo.events(force = true).list()
        assertEquals(1, svc.indexParses)
        clock.advanceSeconds(600)
        assertEquals(first, repo.events(force = true).list())
        assertEquals(1, svc.indexParses)
        // Нова версия на календара за 2027 — разчита се отново.
        next2027 = next2027!!.replace("Блага Димитрова", "Блага Николова Димитрова")
        clock.advanceSeconds(600)
        assertTrue(repo.events(force = true).list().any { it.title == "Блага Николова Димитрова" })
    }

    @Test fun temporaryErrorOnNextYearKeepsTheCachedJanuary() = runTest {
        val clock = clockAt("2026-12-13")
        val repo = EventsRepository(site(clock), InMemoryPayloadCache { clock.now().toEpochMilli() }, clock)
        repo.events(force = true).list()
        next2027 = "503"
        clock.advanceSeconds(600)
        val r = assertIs<Outcome.Success<org.chyavorec.core.Synced<List<Event>>>>(repo.events(force = true)).value
        assertTrue(r.fromCache)
        assertTrue(r.data.any { it.title == "Блага Димитрова" })
    }

    @Test fun temporaryErrorWithoutCacheGivesTheCurrentYear() = runTest {
        next2027 = "503"
        val clock = clockAt("2026-12-13")
        val list = EventsRepository(site(clock), InMemoryPayloadCache { clock.now().toEpochMilli() }, clock).events(force = true).list()
        assertEquals("„Празник на пелина“", list.last().title)
    }

    // ------------------------------------------------------------------ стабилни ключове

    @Test fun keysDoNotMoveWhenTheCalendarChanges() {
        val before = parser.parseIndexCalendar(index, 2026).events
        // Нова проява в началото на годината: позиционните id на сайта се изместват с едно.
        val shifted = index.replaceFirst("\"id\": \"event-01\"", "\"id\": \"event-00\", \"type\": \"event\", \"title\": \"Нова\", \"day\": \"02\", \"monthNum\": \"01\", \"year\": 2026}, {\"id\": \"event-01\"")
        val after = parser.parseIndexCalendar(shifted, 2026).events
        assertEquals(before.size + 1, after.size)
        assertEquals(before.map { it.id }.toSet(), after.map { it.id }.toSet() - "ev:2026-01-02:нова")
        assertTrue(after.none { EventKeys.isLegacy(it.id) })
    }

    @Test fun normalisedTitleAndMatching() {
        assertEquals("празник-на-пелина", EventKeys.normalizeTitle("  „Празник на пелина“ "))
        assertEquals("ивановден-стоян-михайловски", EventKeys.normalizeTitle("Ивановден · Стоян Михайловски"))
        assertTrue(EventKeys.isLegacy("event-07"))
        assertTrue(EventKeys.isLegacy("event-1-6-Богоявление"))
        assertFalse(EventKeys.isLegacy("ev:2026-12-20:игнажден"))
        assertFalse(EventKeys.isLegacy("event-reminder"))
        val events = parser.parseIndexCalendar(index, 2026).events + parser.parseYearCalendar(TestUtil.resource("site-events-2027.json"), null)!!.events
        // Старо напомняне за „Игнажден“ 18:00 на 19.12 → проявата на 20.12.2026.
        val days = setOf(LocalDate.of(2026, 12, 19), LocalDate.of(2026, 12, 20))
        assertEquals("ev:2026-12-20:игнажден", EventKeys.match("Игнажден", days, events)?.id)
        // „Джек Лондон“ с „превъртена“ дата 12.01.2027 — в 2027 няма такава проява: няма съвпадение.
        assertNull(EventKeys.match("Джек Лондон", setOf(LocalDate.of(2027, 1, 11), LocalDate.of(2027, 1, 12)), events))
        // Същото заглавие, друг ден — не.
        assertNull(EventKeys.match("Игнажден", setOf(LocalDate.of(2026, 12, 21)), events))
        // Пряк път (само ден и месец): най-ранната актуална.
        assertEquals("ev:2026-12-20:игнажден", EventKeys.matchMonthDay("Игнажден", 12, 20, events, LocalDate.of(2026, 12, 13))?.id)
        assertEquals("ev:2027-12-20:игнажден", EventKeys.matchMonthDay("Игнажден", 12, 20, events, LocalDate.of(2026, 12, 21))?.id)
        assertNull(EventKeys.matchMonthDay("Джек Лондон", 1, 12, events, LocalDate.of(2026, 12, 13)))
    }

    // ------------------------------------------------------------------ прегледът и „Утре: …“

    @Test fun digestAndTomorrowIgnoreUndatedAndKeepRunningRanges() {
        val events = EventCalendar.current(parser.parseIndexCalendar(index, 2026).events, LocalDate.of(2026, 12, 19))
        val week = WeeklyDigest.upcomingEvents(events, LocalDateTime.parse("2026-12-19T09:00"))
        assertEquals(listOf("Коледа — Дядо Коледа пристига", "Игнажден", "Нова година"), week.map { it.title })
        assertTrue(week.none { EventCalendar.isUndated(it) })
        // Без ден — никога „Утре: …“ (и с час в данните).
        val undated = events.single { EventCalendar.isUndated(it) }.copy(time = "18:00")
        assertEquals(emptyList(), TomorrowReminder.pick(listOf(undated), LocalDate.of(2026, 12, 30), emptySet(), emptySet()))
        assertNotEquals(null, EventCalendar.lastDay(undated))
    }
}
