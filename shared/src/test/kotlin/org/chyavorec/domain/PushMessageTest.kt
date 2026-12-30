package org.chyavorec.domain

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.chyavorec.data.site.SiteJsonParser
import org.chyavorec.domain.model.PushMessage
import org.chyavorec.domain.model.PushPolicy
import org.chyavorec.domain.model.PushTopic
import org.chyavorec.domain.model.PushTopics
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Известията през Firebase: договорът със сайта, темите и тихите часове. */
class PushMessageTest {
    private val sofia = ZoneId.of("Europe/Sofia")
    private val data = mapOf(
        "v" to "1", "type" to "news", "id" to "news-1", "title" to "Коледен концерт", "body" to "", "sendId" to "s1",
        "sentAt" to "2026-12-30T10:00:00Z", "priority" to "normal",
    )

    @Test fun parsesAndSurvivesTheDeferredRoundTrip() {
        val m = assertNotNull(PushMessage.parse(data))
        assertEquals(PushMessage.Kind.NEWS, m.kind)
        assertFalse(m.high || m.urgent || m.resend || m.test || m.membersOnly)
        val full = data + mapOf("type" to "message", "body" to "Утре", "priority" to "high", "urgent" to "1", "resend" to "1", "test" to "1", "members" to "1")
        for (d in listOf(data, full)) assertEquals(PushMessage.parse(d), PushMessage.parse(assertNotNull(PushMessage.parse(d)).toData()))
    }

    @Test fun refusesWhatItDoesNotUnderstand() {
        for (bad in listOf(
            emptyMap(), data - "v", data + ("v" to "2"), data + ("type" to "loan"), data - "id", data + ("id" to " "), data + ("id" to "a\nb"),
            data + ("id" to "x".repeat(401)), data - "sendId", data - "title",
            // Само съобщенията може да са без текст (за членове).
            data - "title" + ("members" to "1"),
        )) assertNull(PushMessage.parse(bad), bad.toString())
        assertTrue(assertNotNull(PushMessage.parse(data - "title" + mapOf("type" to "message", "members" to "1"))).membersOnly)
        assertNull(assertNotNull(PushMessage.parse(data + ("sentAt" to "вчера"))).sentAt)
    }

    @Test fun longTextIsCutWithoutSplittingAnEmoji() {
        val m = assertNotNull(PushMessage.parse(data + ("title" to "a".repeat(199) + "🎄🎄")))
        assertEquals("a".repeat(199), m.title)
        assertEquals(500, assertNotNull(PushMessage.parse(data + ("body" to "я".repeat(900)))).body.length)
    }

    @Test fun topicsFollowSettingsAndPermission() {
        assertEquals(emptySet(), PushTopics.wanted(canNotify = false, news = true, events = true, messages = true, test = true))
        assertEquals(setOf(PushTopic.NEWS, PushTopic.ANNOUNCEMENTS), PushTopics.wanted(true, news = true, events = false, messages = true, test = false))
        assertEquals(setOf("news", "events", "announcements", "test"), PushTopic.entries.map { it.id }.toSet())
    }

    private fun delay(at: String, m: PushMessage = PushMessage.parse(data)!!): Duration =
        Duration.ofMillis(PushPolicy.delayMillis(m, Instant.parse(at), sofia))

    @Test fun nightWaitsForEight() {
        assertEquals(Duration.ZERO, delay("2026-12-30T06:00:00Z")) // 08:00
        assertEquals(Duration.ZERO, delay("2026-12-30T18:59:59Z")) // 20:59:59
        assertEquals(Duration.ofHours(11), delay("2026-12-30T19:00:00Z")) // 21:00
        assertEquals(Duration.ofMinutes(1), delay("2026-12-30T05:59:00Z")) // 07:59
        // Лятно време (UTC+3): 21:00 е 18:00 UTC.
        assertEquals(Duration.ofHours(11), delay("2026-07-01T18:00:00Z"))
    }

    @Test fun clockChangeNightsStillEndAtEight() {
        // 28.03.2027: нощта е с час по-къса; 31.10.2027 — с час по-дълга.
        assertEquals(Duration.ofHours(10), delay("2027-03-27T19:00:00Z"))
        assertEquals(Duration.ofHours(12), delay("2027-10-30T18:00:00Z"))
    }

    @Test fun urgentAndTestDoNotWaitAndStaleIsDropped() {
        assertEquals(Duration.ZERO, delay("2026-12-30T23:00:00Z", PushMessage.parse(data + ("urgent" to "1"))!!))
        assertEquals(Duration.ZERO, delay("2026-12-30T23:00:00Z", PushMessage.parse(data + ("test" to "1"))!!))
        val m = PushMessage.parse(data)!!
        assertFalse(PushPolicy.isStale(m, Instant.parse("2027-01-02T09:59:00Z")))
        assertTrue(PushPolicy.isStale(m, Instant.parse("2027-01-02T10:01:00Z")))
    }

    /**
     * Сайтът смята номера на събитието сам (api/_lib/push/events.js) — трябва да е същият като в приложението,
     * иначе известието не отваря събитието. Файлът е копие на scripts/fixtures/push-event-ids.json от сайта.
     */
    @Test fun eventIdsMatchTheWebsite() {
        val cases = Json.parseToJsonElement(javaClass.getResource("/push-event-ids.json")!!.readText()).jsonArray.map { it.jsonObject }
        assertTrue(cases.size >= 30)
        val parser = SiteJsonParser("https://chyavorec.org")
        for (c in cases) {
            val calendar = buildJsonObject {
                put("year", c.getValue("year"))
                put("months", buildJsonObject {
                    put(c.getValue("month").jsonPrimitive.content, buildJsonArray { add(kotlinx.serialization.json.JsonObject(c - setOf("year", "month", "id"))) })
                })
            }
            assertEquals(c.getValue("id").jsonPrimitive.content, parser.parseYearCalendar(calendar.toString(), null)?.events?.single()?.id, c.toString())
        }
    }
}
