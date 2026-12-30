package org.chyavorec.domain

import org.chyavorec.domain.model.MessagePollPolicy
import org.chyavorec.domain.model.NewsPollPolicy
import org.chyavorec.domain.model.RemoteFlags
import org.chyavorec.domain.model.RemoteSeason
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RemoteFlagsTest {
    private val now = Instant.parse("2026-12-30T10:00:00Z")

    @Test fun `нищо зададено е обичайното поведение`() {
        assertEquals(RemoteFlags.DEFAULT, RemoteFlags.of(emptyMap()))
        for (raw in listOf(null, "", "не е json", "[1,2]", "{}")) assertEquals(RemoteFlags.DEFAULT, RemoteFlags.decode(raw))
        with(RemoteFlags.DEFAULT) {
            assertTrue(yavora && push && seasonalAnimations && bookAnimation)
            assertEquals(MessagePollPolicy.BASE_MILLIS, pollMessagesMillis)
            assertEquals(NewsPollPolicy.INTERVAL_MILLIS, pollNewsMillis)
            assertFalse(updateRecommended(1))
        }
    }

    @Test fun `сгрешена стойност не променя нищо`() {
        val bad = RemoteFlags.KEYS.associateWith { "???" } + mapOf(RemoteFlags.YAVORA to "0", RemoteFlags.PUSH to "no", "secret" to "x")
        assertEquals(RemoteFlags.DEFAULT, RemoteFlags.of(bad))
    }

    @Test fun `зададените стойности`() {
        val f = RemoteFlags.of(
            mapOf(
                "season" to "christmas", "seasonal_animations" to "FALSE", "book_animation" to "false", "features" to "new_card, Bad!, quiz_2",
                "recommended_version" to "1576400", "yavora_enabled" to "false", "push_enabled" to "false",
                "poll_messages_minutes" to "120", "poll_news_minutes" to "90",
            ),
        )
        assertEquals(RemoteSeason.CHRISTMAS, f.season)
        assertFalse(f.seasonalAnimations || f.bookAnimation || f.yavora || f.push)
        assertEquals(setOf("new_card", "quiz_2"), f.features)
        assertTrue(f.feature("quiz_2") && !f.feature("other"))
        // versionCode 1 е локален build — без подкана.
        assertTrue(f.updateRecommended(1576372) && !f.updateRecommended(1576400) && !f.updateRecommended(1))
        assertEquals(120 * 60_000L, f.pollMessagesMillis)
        assertEquals(90 * 60_000L, f.pollNewsMillis)
    }

    @Test fun `интервалите са ограничени`() {
        fun of(v: String) = RemoteFlags.of(mapOf("poll_messages_minutes" to v, "poll_news_minutes" to v))
        assertEquals(30, of("1").pollMessagesMinutes)
        assertEquals(30, of("-5").pollNewsMinutes)
        assertEquals(1440, of("999999").pollNewsMinutes)
    }

    @Test fun `банер - само обикновен текст, срок и сгрешен срок`() {
        fun banner(json: String) = RemoteFlags.of(mapOf("banner" to json)).banner
        val b = assertNotNull(banner("""{"id":"ny","bg":" Честита\n\nНова  година ","en":"Happy New Year","url":"https://chyavorec.org/news","until":"2027-01-02"}"""))
        assertEquals("Честита Нова година", b.text(true))
        assertEquals("Happy New Year", b.text(false))
        // До края на 2 януари в Яворец (UTC+2).
        assertEquals(Instant.parse("2027-01-02T22:00:00Z"), b.until)
        val f = RemoteFlags(banner = b)
        assertEquals(b, f.bannerAt(now))
        assertNull(f.bannerAt(Instant.parse("2027-01-02T22:00:00Z")))
        assertNull(banner("""{"bg":"x","until":"скоро"}"""))
        assertNull(banner("""{"en":"само английски"}"""))
        assertNull(banner("""["bg"]"""))
        assertEquals("само български", banner("""{"bg":"само български"}""")?.text(false))
        assertEquals(300, banner("""{"bg":"${"я".repeat(900)}"}""")?.bg?.length)
        // Без id — постоянен, но различен за различен текст (иначе скритият банер би скрил и следващия).
        assertEquals(banner("""{"bg":"а"}""")?.id, banner("""{"bg":"а"}""")?.id)
        assertTrue(banner("""{"bg":"а"}""")?.id != banner("""{"bg":"б"}""")?.id)
    }

    @Test fun `профилактиката има край и не може да е безкрайна`() {
        fun at(until: String?) = RemoteFlags.of(
            mapOf("maintenance" to """{"bg":"Поддръжка"${until?.let { ",\"until\":\"$it\"" }.orEmpty()}}"""),
        ).maintenanceAt(now)
        assertNotNull(at("2026-12-30T14:00:00+02:00"))
        assertNull(at(null))
        assertNull(at("2026-12-30T11:00:00+02:00"))
        assertNull(at("2027-12-30"))
    }

    @Test fun `запазеното на телефона дава същите настройки`() {
        val values = mapOf("season" to "off", "banner" to """{"bg":"Кавички \" и нов ред","until":"2027-01-02"}""", "push_enabled" to "false", "непознат" to "1")
        val raw = RemoteFlags.encode(values)
        assertFalse("непознат" in raw)
        assertEquals(RemoteFlags.of(values), RemoteFlags.decode(raw))
        assertEquals("{}", RemoteFlags.encode(emptyMap()))
    }

    @Test fun `зададеният най-кратък интервал важи за проверките`() {
        val h = 3_600_000L
        val base = 2 * h
        assertEquals(base, MessagePollPolicy.normalize(0, base))
        assertFalse(MessagePollPolicy.isDue(10 * h, 9 * h, 0, base))
        assertTrue(MessagePollPolicy.isDue(12 * h, 9 * h, 0, base))
        assertEquals(4 * h, MessagePollPolicy.next(base, changed = false, base = base))
        assertEquals(base, MessagePollPolicy.next(4 * h, changed = true, base = base))
        // Над обичайния таван от 6 часа — без грешка и без удвояване.
        assertEquals(24 * h, MessagePollPolicy.next(24 * h, changed = false, base = 24 * h))
        assertFalse(NewsPollPolicy.isDue(10 * h, 9 * h, base))
        assertTrue(NewsPollPolicy.isDue(11 * h, 9 * h, base))
    }
}
