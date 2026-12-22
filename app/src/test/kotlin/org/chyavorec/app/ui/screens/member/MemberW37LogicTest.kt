package org.chyavorec.app.ui.screens.member

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.R
import org.chyavorec.data.members.DuesYear
import org.chyavorec.data.members.MemberDues
import org.chyavorec.domain.model.AppMessage
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.MessageAudience
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Вълна 37 „member“ — логиката без екран: „Член от … · N години“ (и множественото число на
 * български и английски), печатите по години от вноса, срокът „31 декември“ и кои съобщения и
 * събития влизат в „За членове“.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg")
class MemberW37LogicTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val today = LocalDate.of(2026, 12, 18)

    @Test fun memberSinceCountsFullYears() {
        assertEquals(MemberSince(2019, 7), memberSince("2019-02-01", today))
        assertEquals(MemberSince(2019, 7), memberSince("2019-02-01T00:00:00Z", today))
        // Годишнината е утре — още 7 пълни години; днес — вече 8.
        assertEquals(MemberSince(2018, 7), memberSince("2018-12-19", today))
        assertEquals(MemberSince(2018, 8), memberSince("2018-12-18", today))
        assertEquals(MemberSince(2026, 0), memberSince("2026-03-01", today))
        assertEquals(MemberSince(2025, 1), memberSince("2025", today))
    }

    @Test fun memberSinceMissingOrBadIsOmitted() {
        assertNull(memberSince(null, today))
        assertNull(memberSince("", today))
        assertNull(memberSince("скоро", today))
        assertNull(memberSince("2019-13-45", today))
        assertNull(memberSince("2027-01-01", today))
        assertNull(memberSince("1800", today))
    }

    private fun localized(tag: String): Context {
        val config = Configuration(app.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return app.createConfigurationContext(config)
    }

    @Test fun yearsPluralInBulgarianAndEnglish() {
        val bg = localized("bg").resources
        assertEquals("1 година", bg.getQuantityString(R.plurals.member_years, 1, 1))
        assertEquals("2 години", bg.getQuantityString(R.plurals.member_years, 2, 2))
        assertEquals("8 години", bg.getQuantityString(R.plurals.member_years, 8, 8))
        assertEquals("Член от 2019 г.", localized("bg").getString(R.string.member_since_year, 2019))
        val en = localized("en").resources
        assertEquals("1 year", en.getQuantityString(R.plurals.member_years, 1, 1))
        assertEquals("8 years", en.getQuantityString(R.plurals.member_years, 8, 8))
        assertEquals("Member since 2019", localized("en").getString(R.string.member_since_year, 2019))
    }

    private fun dues(status: String, years: List<DuesYear>, overdue: List<Int> = emptyList()) = MemberDues(
        year = 2026, amount = 10.0, deadline = "2026-12-31", status = status, overdueYears = overdue, years = years,
    )

    @Test fun stampsPaidDueAndOverdue() {
        val d = dues(
            "overdue",
            listOf(DuesYear(2026, "unpaid", 10.0), DuesYear(2025, "paid", 10.0, "2025-02-14"), DuesYear(2024, "overdue", 8.0)),
            overdue = listOf(2024),
        )
        val stamps = duesStamps(d)
        assertEquals(listOf(2024, 2025, 2026), stamps.map { it.year })
        assertEquals(listOf(StampKind.OVERDUE, StampKind.PAID, StampKind.DUE), stamps.map { it.kind })
        assertEquals("2025-02-14", stamps[1].paidOn)
        assertEquals(listOf(2025), paidYears(stamps))
    }

    @Test fun currentYearIsAlwaysStamped() {
        // Мостът не е изпратил текущата година — печатът „чака“ пак е там; минала неплатена извън
        // `years` (само в `overdueYears`) — също.
        val d = dues("overdue", listOf(DuesYear(2025, "paid", 10.0, "2025-03-01")), overdue = listOf(2023))
        val stamps = duesStamps(d)
        assertEquals(listOf(2023 to StampKind.OVERDUE, 2025 to StampKind.PAID, 2026 to StampKind.DUE), stamps.map { it.year to it.kind })
        // Платена текуща година.
        val paid = duesStamps(dues("paid", listOf(DuesYear(2026, "paid", 10.0, "2026-03-02"))))
        assertEquals(listOf(StampKind.PAID), paid.map { it.kind })
        assertEquals(listOf(2026), paidYears(paid))
        assertEquals(emptyList(), paidYears(duesStamps(dues("unpaid", emptyList()))))
    }

    @Test fun deadlineWithoutYear() {
        assertEquals("31 декември", deadlineDayMonth(localized("bg"), "2026-12-31"))
        assertEquals("31 December", deadlineDayMonth(localized("en"), "2026-12-31"))
        assertNull(deadlineDayMonth(localized("bg"), "не е дата"))
    }

    private fun msg(id: String, audience: MessageAudience, at: String, personal: Boolean = false) =
        AppMessage(id = id, title = id, body = "", audience = audience, createdAt = at, personal = personal)

    @Test fun cornerKeepsOnlyMembersMessagesNewestFirst() {
        val all = listOf(
            msg("all", MessageAudience.ALL, "2026-12-17T08:00:00Z"),
            msg("m1", MessageAudience.MEMBERS, "2026-10-01T08:00:00Z"),
            msg("m2", MessageAudience.MEMBERS, "2026-12-01T08:00:00Z"),
            msg("p:1", MessageAudience.MEMBERS, "2026-12-10T08:00:00Z", personal = true),
            msg("m3", MessageAudience.MEMBERS, "2026-11-01T08:00:00Z"),
            msg("m4", MessageAudience.MEMBERS, "2026-09-01T08:00:00Z"),
        )
        assertEquals(listOf("m2", "m3", "m1"), MembersCornerViewModel.forMembers(all).map { it.id })
        assertEquals(emptyList<AppMessage>(), MembersCornerViewModel.forMembers(all.take(1)))
    }

    @Test fun cornerShowsTheNextThreeEvents() {
        val events = (1..5).map { Event(id = "e$it", title = "Събитие $it", date = "2026-12-2$it", sourceUrl = "https://example.org/$it") }
        assertEquals(listOf("e1", "e2", "e3"), MembersCornerViewModel.next(events).map { it.id })
        assertEquals(MembersCornerUi(), MembersCornerUi(emptyList(), emptyList()))
        assertEquals(true, MembersCornerUi().isEmpty)
    }

    @Test fun inviteLinkIsTheJoinPage() {
        assertEquals("https://chyavorec.org/chlenstvo", MEMBERSHIP_JOIN_URL)
        val text = localized("bg").getString(R.string.member_invite_share_text, MEMBERSHIP_JOIN_URL)
        assertEquals(true, text.endsWith(MEMBERSHIP_JOIN_URL))
    }
}
