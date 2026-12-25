package org.chyavorec.domain

import org.chyavorec.domain.model.CardExpiryReminder
import org.chyavorec.domain.model.CardExpiryReminder.Sent
import org.chyavorec.domain.model.Membership
import org.chyavorec.domain.model.MembershipStatus
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** „Картата изтича“: границите 30 и 7 дни, по веднъж за дата, нощем не, стари данни и неподходящи карти — нищо. */
class CardExpiryReminderTest {
    private val zone = ZoneId.of("Europe/Sofia")
    private val until = LocalDate.of(2027, 3, 31)

    private fun at(day: LocalDate, time: String = "10:00"): Instant = LocalDateTime.parse("${day}T$time").atZone(zone).toInstant()
    private fun card(status: MembershipStatus = MembershipStatus.ACTIVE, date: String? = until.toString()) =
        Membership("7", "Читател", validUntil = date, status = status)

    private fun due(daysBefore: Long, sent: Sent? = null, m: Membership? = card(), time: String = "10:00", syncedDaysAgo: Long = 0) =
        at(until.minusDays(daysBefore), time).let { now -> CardExpiryReminder.due(m, now.minusSeconds(syncedDaysAgo * 86_400 + 60), now, sent) }

    @Test fun thresholds() {
        assertNull(due(31))
        assertEquals(30, due(30)?.threshold)
        assertEquals(30, due(8)?.threshold)
        assertEquals(7, due(7)?.threshold)
        assertEquals(7, due(0)?.threshold)
        assertNull(due(-1))
        assertEquals(until, due(30)?.until)
    }

    @Test fun oncePerThresholdAndDate() {
        val first = assertNotNull(due(30)).sent
        assertNull(due(29, first))
        assertNull(due(8, first))
        val last = assertNotNull(due(7, first)).sent
        assertEquals(Sent(until, 7), last)
        assertNull(due(6, last))
        assertNull(due(0, last))
        // Второто е показано първо (данните са дошли късно) — първото вече не се показва.
        assertNull(due(20, last))
        // Подновена карта: новата дата си има свои напомняния.
        assertEquals(30, due(30, Sent(until.minusYears(1), 7))?.threshold)
    }

    @Test fun onlyDuringTheDay() {
        assertNull(due(30, time = "07:59"))
        assertNotNull(due(30, time = "08:00"))
        assertNotNull(due(30, time = "20:59"))
        assertNull(due(30, time = "21:00"))
    }

    @Test fun nothingForSuspendedExpiredOrUnknown() {
        assertNull(due(10, m = card(MembershipStatus.SUSPENDED)))
        assertNull(due(10, m = card(MembershipStatus.EXPIRED)))
        assertNull(due(10, m = card(date = null)))
        assertNull(due(10, m = card(MembershipStatus.UNKNOWN, date = "скоро")))
        assertNull(due(10, m = null))
    }

    /** До вчера — без уговорка; до две седмици — с деня на данните; по-стари (или от „бъдещето“) — нищо. */
    @Test fun ageOfTheData() {
        assertNull(assertNotNull(due(30)).asOf)
        assertNull(assertNotNull(due(30, syncedDaysAgo = 1)).asOf)
        assertEquals(until.minusDays(32), due(30, syncedDaysAgo = 2)?.asOf)
        assertNotNull(due(20, syncedDaysAgo = 13))
        assertNull(due(20, syncedDaysAgo = 14))
        assertNull(due(20, syncedDaysAgo = -1))
    }

    @Test fun shownReminderBecomesOutdated() {
        val sent = Sent(until, 30)
        val today = until.minusDays(20)
        assertFalse(CardExpiryReminder.isOutdated(card(), today, sent))
        assertTrue(CardExpiryReminder.isOutdated(card(date = until.plusYears(1).toString()), today, sent))
        assertTrue(CardExpiryReminder.isOutdated(card(MembershipStatus.SUSPENDED), today, sent))
        assertTrue(CardExpiryReminder.isOutdated(card(), until.plusDays(1), sent))
    }

    @Test fun sentIsReadBack() {
        assertEquals(Sent(until, 7), Sent.decode(Sent(until, 7).encode()))
        for (bad in listOf(null, "", "2027-03-31", "x:7", "2027-03-31:x")) assertNull(Sent.decode(bad), "$bad")
    }
}
