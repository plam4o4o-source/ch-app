package org.chyavorec.domain

import org.chyavorec.core.FixedClock
import org.chyavorec.domain.model.LibraryValidity
import org.chyavorec.domain.model.MembershipStatus
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals

/** Етикетът за валидността на читателската карта: границите 31 / 30 / 1 / 0 / −1 дни, липсваща дата и статусите. */
class LibraryValidityTest {
    private val today = LocalDate.of(2026, 12, 19)

    private fun inDays(days: Long, status: MembershipStatus? = MembershipStatus.ACTIVE) =
        LibraryValidity.of(status, today.plusDays(days).toString(), today)

    @Test fun boundaries() {
        assertEquals(LibraryValidity.Valid(today.plusDays(31)), inDays(31))
        assertEquals(LibraryValidity.Expiring(today.plusDays(30), 30), inDays(30))
        assertEquals(LibraryValidity.Expiring(today.plusDays(9), 9), inDays(9))
        assertEquals(LibraryValidity.Expiring(today.plusDays(2), 2), inDays(2))
        assertEquals(LibraryValidity.Expiring(today.plusDays(1), 1), inDays(1))
        assertEquals(LibraryValidity.Expiring(today, 0), inDays(0))
        assertEquals(LibraryValidity.Expired(today.minusDays(1)), inDays(-1))
        assertEquals(LibraryValidity.Expired(today.minusDays(400)), inDays(-400))
    }

    @Test fun missingOrUnreadableDateFollowsTheStatus() {
        for (date in listOf(null, "", "скоро", "2026-13-40")) {
            assertEquals(LibraryValidity.Valid(null), LibraryValidity.of(MembershipStatus.ACTIVE, date, today), "$date")
            assertEquals(LibraryValidity.Expired(null), LibraryValidity.of(MembershipStatus.EXPIRED, date, today), "$date")
            assertEquals(LibraryValidity.Unknown, LibraryValidity.of(MembershipStatus.UNKNOWN, date, today), "$date")
            assertEquals(LibraryValidity.Unknown, LibraryValidity.of(null, date, today), "$date")
        }
    }

    /** Дата с час (както я връщат някои сървъри) — чете се само денят. */
    @Test fun dateWithTimeIsReadByDay() =
        assertEquals(LibraryValidity.Expiring(LocalDate.of(2026, 12, 28), 9), LibraryValidity.of(MembershipStatus.ACTIVE, "2026-12-28T23:59:59Z", today))

    @Test fun serverStatusWins() {
        assertEquals(LibraryValidity.Suspended, inDays(200, MembershipStatus.SUSPENDED))
        assertEquals(LibraryValidity.Suspended, inDays(-5, MembershipStatus.SUSPENDED))
        assertEquals(LibraryValidity.Expired(null), inDays(200, MembershipStatus.EXPIRED))
        assertEquals(LibraryValidity.Expired(today.minusDays(5)), inDays(-5, MembershipStatus.EXPIRED))
        // Неизвестен статус с дата — решава датата.
        assertEquals(LibraryValidity.Valid(today.plusDays(200)), inDays(200, MembershipStatus.UNKNOWN))
    }

    /** Денят е по българско време: 23:30 в Гринуич на 28-и вече е 29-и в София. */
    @Test fun todayComesFromTheAppClock() {
        val clock = FixedClock(Instant.parse("2026-12-28T23:30:00Z"))
        assertEquals(LibraryValidity.Expired(LocalDate.of(2026, 12, 28)), LibraryValidity.of(MembershipStatus.ACTIVE, "2026-12-28", clock.today()))
    }
}
