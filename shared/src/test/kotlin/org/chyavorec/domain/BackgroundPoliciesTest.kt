package org.chyavorec.domain

import org.chyavorec.domain.model.AppMessage
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.LoanReminderSync
import org.chyavorec.domain.model.MessagePollPolicy
import org.chyavorec.domain.model.MessagePollPolicy.BASE_MILLIS
import org.chyavorec.domain.model.MessagePollPolicy.MAX_MILLIS
import org.chyavorec.domain.model.MessagePriority
import org.chyavorec.domain.model.NewsPollPolicy
import java.time.Instant
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Пренасрочване на напомнянията само при промяна и адаптивната проверка за съобщения. */
class BackgroundPoliciesTest {
    private fun loan(id: String, due: String?, pending: Boolean = false) =
        Loan(id, 1, "Под игото", "Иван Вазов", dueOn = due, renewPending = pending)

    // --- LoanReminderSync ---

    @Test fun unknownPlanSchedulesEverything() {
        val loans = listOf(loan("L1", "2026-10-20"), loan("L2", "2026-10-25"))
        val changes = LoanReminderSync.diff(null, loans)
        assertEquals(loans, changes.schedule)
        assertTrue(changes.cancel.isEmpty())
    }

    @Test fun unchangedPlanDoesNothing() {
        val loans = listOf(loan("L1", "2026-10-20"), loan("L2", "2026-10-25"))
        val stored = LoanReminderSync.entries(loans)
        // Другият ред на списъка не е промяна.
        assertTrue(LoanReminderSync.diff(stored, loans.reversed()).isEmpty)
    }

    @Test fun renewalAndPendingRescheduleOnlyThatLoan() {
        val stored = LoanReminderSync.entries(listOf(loan("L1", "2026-10-20"), loan("L2", "2026-10-25")))
        val renewed = LoanReminderSync.diff(stored, listOf(loan("L1", "2026-11-10"), loan("L2", "2026-10-25")))
        assertEquals(listOf("L1"), renewed.schedule.map { it.loanId })
        assertTrue(renewed.cancel.isEmpty())
        val pending = LoanReminderSync.diff(stored, listOf(loan("L1", "2026-10-20"), loan("L2", "2026-10-25", pending = true)))
        assertEquals(listOf("L2"), pending.schedule.map { it.loanId })
    }

    @Test fun returnedLoanIsCancelledNewLoanScheduled() {
        val stored = LoanReminderSync.entries(listOf(loan("L|1", "2026-10-20"), loan("L2", "2026-10-25")))
        val changes = LoanReminderSync.diff(stored, listOf(loan("L2", "2026-10-25"), loan("L3", "2026-11-01")))
        assertEquals(listOf("L3"), changes.schedule.map { it.loanId })
        // loanId с разделителя в него се разпознава правилно.
        assertEquals(setOf("L|1"), changes.cancel)
    }

    @Test fun emptyPlanAfterSignOutOrDisabledSchedulesAll() {
        val loans = listOf(loan("L1", "2026-10-20"))
        assertEquals(loans, LoanReminderSync.diff(emptySet(), loans).schedule)
        assertTrue(LoanReminderSync.diff(emptySet(), emptyList()).isEmpty)
    }

    @Test fun duplicateLoanIdsCountOnce() {
        val loans = listOf(loan("L1", "2026-10-20"), loan("L1", "2026-10-20"))
        assertEquals(1, LoanReminderSync.diff(null, loans).schedule.size)
        assertEquals(1, LoanReminderSync.entries(loans).size)
    }

    // --- MessagePollPolicy ---

    @Test fun intervalDoublesUpToSixHoursAndResetsOnChange() {
        var i = BASE_MILLIS
        val seen = mutableListOf<Long>()
        repeat(5) { i = MessagePollPolicy.next(i, changed = false); seen += i / BASE_MILLIS }
        assertEquals(listOf(2L, 4L, 6L, 6L, 6L), seen)
        assertEquals(BASE_MILLIS, MessagePollPolicy.next(MAX_MILLIS, changed = true))
        // Повредена/липсваща стойност → от началото.
        assertEquals(2 * BASE_MILLIS, MessagePollPolicy.next(0L, changed = false))
    }

    @Test fun dueOnlyAfterIntervalWithSlack() {
        val now = 100 * BASE_MILLIS
        assertTrue(MessagePollPolicy.isDue(now, 0L, BASE_MILLIS))
        assertTrue(MessagePollPolicy.isDue(now, now - 55 * 60_000L, BASE_MILLIS)) // в отклонението на WorkManager
        assertFalse(MessagePollPolicy.isDue(now, now - 30 * 60_000L, BASE_MILLIS))
        assertFalse(MessagePollPolicy.isDue(now, now - 2 * BASE_MILLIS, 4 * BASE_MILLIS))
        assertTrue(MessagePollPolicy.isDue(now, now - 4 * BASE_MILLIS, 4 * BASE_MILLIS))
        // Часовникът е върнат назад.
        assertTrue(MessagePollPolicy.isDue(now, now + BASE_MILLIS, MAX_MILLIS))
    }

    @Test fun dormantAfterFourteenDaysWithoutOpening() {
        val day = 24 * BASE_MILLIS
        val now = 1000 * day
        assertFalse(MessagePollPolicy.isDormant(now, 0L))
        assertFalse(MessagePollPolicy.isDormant(now, now - 13 * day))
        assertTrue(MessagePollPolicy.isDormant(now, now - 14 * day))
        assertFalse(MessagePollPolicy.isDormant(now, now + day))
    }

    @Test fun signatureIgnoresOrderButSeesEdits() {
        val a = AppMessage("1", "Покана", "Текст", createdAt = "2026-10-01T10:00:00Z")
        val b = AppMessage("2", "Важно", "Друг", priority = MessagePriority.HIGH, createdAt = "2026-10-02T10:00:00Z")
        assertEquals(MessagePollPolicy.signature(listOf(a, b)), MessagePollPolicy.signature(listOf(b, a)))
        assertNotEquals(MessagePollPolicy.signature(listOf(a, b)), MessagePollPolicy.signature(listOf(a, b.copy(body = "Поправен"))))
        assertNotEquals(MessagePollPolicy.signature(listOf(a)), MessagePollPolicy.signature(listOf(a, b)))
    }

    @Test fun nextRunIsScheduledForTheDueTimeOrNotAtAll() {
        val day = 24 * BASE_MILLIS
        val now = 1000 * day
        // Изключени/забранени известия или „заспало“ приложение — без задача.
        assertNull(MessagePollPolicy.nextRunDelay(false, now, now, 0L, BASE_MILLIS))
        assertNull(MessagePollPolicy.nextRunDelay(true, now, now - 14 * day, 0L, BASE_MILLIS))
        // Без предишна проверка — веднага; иначе — точно когато стане дължима.
        assertEquals(0L, MessagePollPolicy.nextRunDelay(true, now, now, 0L, BASE_MILLIS))
        assertEquals(4 * BASE_MILLIS, MessagePollPolicy.nextRunDelay(true, now, now, now - 2 * BASE_MILLIS, 6 * BASE_MILLIS))
        // В отклонението (почти дължима) — веднага.
        assertEquals(0L, MessagePollPolicy.nextRunDelay(true, now, now, now - 55 * 60_000L, BASE_MILLIS))
        // След неуспешна проверка — не веднага, а след най-краткия интервал.
        assertEquals(BASE_MILLIS, MessagePollPolicy.nextRunDelay(true, now, now, 0L, BASE_MILLIS, minDelayMillis = BASE_MILLIS))
        // Неизвестно отваряне (0) не е „заспиване“.
        assertEquals(0L, MessagePollPolicy.nextRunDelay(true, now, 0L, 0L, BASE_MILLIS))
    }

    // --- NewsPollPolicy ---

    private val sofia = ZoneId.of("Europe/Sofia")
    private fun at(iso: String) = Instant.parse(iso).toEpochMilli()

    private fun newsDelay(now: Long, last: Long, enabled: Boolean = true, open: Long = now, min: Long = 0, zone: ZoneId = sofia) =
        NewsPollPolicy.nextRunDelay(enabled, now, open, last, zone, min)

    @Test fun newsAreCheckedEveryHourByDay() {
        val now = at("2026-12-25T10:00:00Z") // 12:00 в София
        assertEquals(0L, newsDelay(now, 0L))
        assertEquals(BASE_MILLIS, newsDelay(now, now))
        assertEquals(BASE_MILLIS / 2, newsDelay(now, now - BASE_MILLIS / 2))
        assertEquals(0L, newsDelay(now, now - 2 * BASE_MILLIS))
        assertTrue(NewsPollPolicy.isDue(now, now - BASE_MILLIS))
        assertFalse(NewsPollPolicy.isDue(now, now - BASE_MILLIS / 2))
        // След неуспех — след час, не веднага; изключено или „заспало“ — без задача.
        assertEquals(BASE_MILLIS, newsDelay(now, 0L, min = BASE_MILLIS))
        assertNull(newsDelay(now, 0L, enabled = false))
        assertNull(newsDelay(now, 0L, open = now - 15 * 24 * BASE_MILLIS))
    }

    @Test fun newsWaitForTheMorningInQuietHours() {
        // 20:30 в София + 1 ч. = 21:30 → 8:00 на другия ден.
        val evening = at("2026-12-25T18:30:00Z")
        assertEquals(at("2026-12-26T06:00:00Z") - evening, newsDelay(evening, evening))
        // 02:00 през нощта, дължима → 8:00 същия ден.
        val night = at("2026-12-26T00:00:00Z")
        assertEquals(6 * BASE_MILLIS, newsDelay(night, 0L))
        assertFalse(NewsPollPolicy.isAllowed(night, sofia))
        // Нощта е по часа на телефона: тогава в Ню Йорк е 19:00.
        assertTrue(NewsPollPolicy.isAllowed(night, ZoneId.of("America/New_York")))
        assertEquals(0L, newsDelay(night, 0L, zone = ZoneId.of("America/New_York")))
    }

    /** Общото правило на тихите часове — за новините и за съобщенията. */
    @Test fun afterQuietMovesOnlyNightMomentsToEight() {
        val hour = 60 * 60 * 1000L
        val evening = at("2026-12-10T17:30:00Z") // 19:30 в София
        assertEquals(hour, NewsPollPolicy.afterQuiet(evening, hour, sofia))
        // 21:30 → 8:00 на другата сутрин.
        assertEquals(at("2026-12-11T06:00:00Z") - evening, NewsPollPolicy.afterQuiet(evening, 2 * hour, sofia))
        val night = at("2026-12-10T23:00:00Z") // 01:00
        assertEquals(7 * hour, NewsPollPolicy.afterQuiet(night, 0, sofia))
        assertEquals(8 * hour, NewsPollPolicy.afterQuiet(night, 8 * hour, sofia))
    }

    @Test fun openingTheAppDuringAPollWinsOverDoubling() {
        val open = 500 * BASE_MILLIS
        // Нищо не се е случило междувременно — обичайното удвояване / връщане при промяна.
        assertEquals(4 * BASE_MILLIS, MessagePollPolicy.intervalAfterPoll(2 * BASE_MILLIS, open, 2 * BASE_MILLIS, open, changed = false))
        assertEquals(BASE_MILLIS, MessagePollPolicy.intervalAfterPoll(2 * BASE_MILLIS, open, 2 * BASE_MILLIS, open, changed = true))
        // Отворено по време на заявката: markAppOpened е върнал интервала на 1 ч.
        assertEquals(BASE_MILLIS, MessagePollPolicy.intervalAfterPoll(4 * BASE_MILLIS, open, BASE_MILLIS, open, changed = false))
        // Записано е по-ново отваряне (интервалът вече е бил 1 ч.) — пак без удвояване.
        assertEquals(BASE_MILLIS, MessagePollPolicy.intervalAfterPoll(BASE_MILLIS, open, BASE_MILLIS, open + 1, changed = false))
    }
}
