package org.chyavorec.data

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.RenewAllLoans
import org.chyavorec.data.repository.RenewAllLoans.Result
import org.chyavorec.domain.model.Loan
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** „Удължи всички“: една след друга, най-много по веднъж, частичен неуспех, прекъсната връзка, изход по средата. */
@OptIn(ExperimentalCoroutinesApi::class)
class RenewAllLoansTest {
    private fun loan(id: String, canRenew: Boolean = true, pending: Boolean = false) =
        Loan(id, 1, "Книга $id", "", dueOn = "2026-12-30", canRenew = canRenew, renewPending = pending)

    private val five = (1..5).map { loan("L$it") }
    private val asked = mutableListOf<String>()

    private fun requested(id: String): Outcome<Loan> = Outcome.Success(loan(id, pending = true))

    @Test fun eligibleFollowsTheSingleButton() {
        val all = listOf(loan("A"), loan("B", canRenew = false), loan("C", pending = true), loan("D"), loan("E"))
        fun ids(serverRenews: Boolean = true, stale: Boolean = false, renewing: Set<String> = emptySet()) =
            RenewAllLoans.eligible(all, serverRenews, stale, renewing).map { it.loanId }
        assertEquals(listOf("A", "D", "E"), ids())
        assertEquals(listOf("A", "E"), ids(renewing = setOf("D")))
        assertEquals(emptyList(), ids(serverRenews = false))
        assertEquals(emptyList(), ids(stale = true))
    }

    @Test fun oneAfterAnotherWithProgress() = runTest {
        val gates = five.associate { it.loanId to CompletableDeferred<Unit>() }
        val all = RenewAllLoans(backgroundScope, { id -> asked += id; gates.getValue(id).await(); requested(id) }, { five })
        val updates = mutableListOf<RenewAllLoans.Update>()
        backgroundScope.launch { all.updates.collect { updates += it } }
        runCurrent()
        assertTrue(all.start(five))
        // Второ натискане, докато тече — нищо.
        assertFalse(all.start(five))
        runCurrent()
        five.forEachIndexed { i, l ->
            assertEquals(five.take(i + 1).map { it.loanId }, asked)
            val s = all.state.value!!
            assertEquals(i, s.done)
            assertEquals(l.loanId, s.current)
            assertTrue(s.isWaiting("L5"))
            gates.getValue(l.loanId).complete(Unit)
            runCurrent()
        }
        val end = all.state.value!!
        assertTrue(end.finished)
        assertEquals(5, end.requested)
        assertNull(end.current)
        assertFalse(end.isWaiting("L5"))
        assertEquals(five, updates.map { it.before })
        assertTrue(updates.all { it.after.renewPending })
        all.dismiss()
        assertNull(all.state.value)
    }

    @Test fun refusalsDoNotStopTheRestAndAreNotRepeated() = runTest {
        val refusal = AppError.Conflict(AppError.Conflict.NOT_ALLOWED)
        val all = RenewAllLoans(
            backgroundScope,
            { id ->
                asked += id
                when (id) {
                    "L2" -> Outcome.Failure(refusal)
                    "L3" -> Outcome.Success(loan(id).copy(dueOn = "2027-01-20"))
                    "L4" -> error("срив")
                    else -> requested(id)
                }
            },
            { five },
        )
        all.start(five)
        runCurrent()
        val s = all.state.value!!
        assertEquals(five.map { it.loanId }, asked)
        assertEquals(
            listOf(Result.Requested, Result.Refused(refusal), Result.Renewed("2027-01-20"), Result.Refused(AppError.Unexpected("IllegalStateException")), Result.Requested),
            s.items.map { it.result },
        )
        assertNull(s.stoppedBy)
        assertEquals(listOf(2, 1, 2), listOf(s.requested, s.renewed, s.refused.size))
    }

    /** Без връзка по средата: тази книга е „без отговор“, следващите — „неизпратени“, нищо не се повтаря. */
    @Test fun offlineMidwayStops() = runTest {
        val all = RenewAllLoans(backgroundScope, { id -> asked += id; if (id == "L3") Outcome.Failure(AppError.Network) else requested(id) }, { five })
        all.start(five)
        runCurrent()
        val s = all.state.value!!
        assertTrue(s.finished)
        assertEquals(AppError.Network, s.stoppedBy)
        assertEquals(listOf("L1", "L2", "L3"), asked)
        assertEquals(2, s.requested)
        assertEquals(listOf("L3"), s.noAnswer.map { it.loanId })
        assertEquals(listOf("L4", "L5"), s.notSent.map { it.loanId })
    }

    @Test fun tooManyRequestsStopsWithoutCallingTheBookRefused() = runTest {
        val limit = AppError.RateLimited(60)
        val all = RenewAllLoans(backgroundScope, { id -> asked += id; if (id == "L2") Outcome.Failure(limit) else requested(id) }, { null })
        all.start(five)
        runCurrent()
        val s = all.state.value!!
        assertEquals(limit, s.stoppedBy)
        assertEquals(listOf("L1", "L2"), asked)
        assertTrue(s.refused.isEmpty())
        assertEquals(4, s.notSent.size)
    }

    /** Книга, удължена междувременно от известието, не получава втора заявка. */
    @Test fun renewedElsewhereIsNotAskedAgain() = runTest {
        var cached = five
        val all = RenewAllLoans(
            backgroundScope,
            { id ->
                asked += id
                if (id == "L1") cached = listOf(five[0], loan("L2", pending = true), five[2].copy(dueOn = "2027-02-01"), five[3], five[4])
                requested(id)
            },
            { cached },
        )
        all.start(five)
        runCurrent()
        assertEquals(listOf("L1", "L4", "L5"), asked)
        assertEquals(Result.Requested, all.state.value!!.items[1].result)
        assertEquals(Result.Renewed("2027-02-01"), all.state.value!!.items[2].result)
    }

    @Test fun signOutStopsAndForgets() = runTest {
        val gate = CompletableDeferred<Unit>()
        val all = RenewAllLoans(backgroundScope, { id -> asked += id; gate.await(); requested(id) }, { five })
        all.start(five)
        runCurrent()
        all.clear()
        gate.complete(Unit)
        runCurrent()
        assertEquals(listOf("L1"), asked)
        assertNull(all.state.value)
        // Следващият читател започва начисто.
        assertTrue(all.start(five.take(2)))
        runCurrent()
        assertEquals(2, all.state.value!!.requested)
    }

    /** Непрочетеното обобщение остава за същия ден, не посреща читателя след дни; вървящото не се пипа. */
    @Test fun forgottenSummaryDoesNotComeBackDaysLater() = runTest {
        var now = 1_000_000L
        val gate = CompletableDeferred<Unit>()
        val all = RenewAllLoans(backgroundScope, { gate.await(); requested(it) }, { five }, { now })
        all.start(five)
        runCurrent()
        now += 3 * RenewAllLoans.KEEP_MILLIS
        all.forgetOld()
        assertFalse(all.state.value!!.finished, "още върви — остава")
        gate.complete(Unit)
        runCurrent()
        now += RenewAllLoans.KEEP_MILLIS
        all.forgetOld()
        assertEquals(5, all.state.value!!.requested)
        now += 1
        all.forgetOld()
        assertNull(all.state.value)
    }

    @Test fun nothingToRenewDoesNotStart() = runTest {
        val all = RenewAllLoans(backgroundScope, { requested(it) }, { null })
        assertFalse(all.start(emptyList()))
        assertFalse(all.start(listOf(loan("L1", canRenew = false), loan("L2", pending = true))))
        assertNull(all.state.value)
    }
}
