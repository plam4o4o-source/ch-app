package org.chyavorec.app

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Несрочната работа при старт: след първия кадър, без интерфейс — след кратко изчакване, никога безкрайно. */
@OptIn(ExperimentalCoroutinesApi::class)
class StartupGateTest {
    @Test fun withUiItWaitsForTheFirstFrame() = runTest {
        val gate = StartupGate(uiStartWaitMs = 1_500, firstFrameWaitMs = 6_000)
        val done = async { gate.await(); currentTime }
        advanceTimeBy(300)
        gate.uiStarting()
        advanceTimeBy(1_500)
        runCurrent()
        // Интерфейсът е стартирал — не стига изтеклото изчакване за него, чака се кадърът.
        assertFalse(done.isCompleted)
        gate.firstFrameShown()
        runCurrent()
        assertEquals(1_800L, done.await())
        assertTrue(gate.isOpen)
    }

    @Test fun withoutUiItGoesAfterTheShortWait() = runTest {
        val gate = StartupGate(uiStartWaitMs = 1_500, firstFrameWaitMs = 6_000)
        gate.await()
        assertEquals(1_500L, currentTime)
        assertFalse(gate.isOpen)
    }

    @Test fun aMissingFrameDoesNotBlockForever() = runTest {
        val gate = StartupGate(uiStartWaitMs = 1_500, firstFrameWaitMs = 6_000)
        gate.uiStarting()
        gate.await()
        assertEquals(6_000L, currentTime)
    }

    @Test fun afterTheFirstFrameItIsImmediate() = runTest {
        val gate = StartupGate()
        gate.firstFrameShown()
        gate.await()
        assertEquals(0L, currentTime)
    }
}
