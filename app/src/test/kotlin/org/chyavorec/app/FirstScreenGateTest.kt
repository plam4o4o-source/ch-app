package org.chyavorec.app

import androidx.activity.FullyDrawnReporter
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Работата при старт, която не е нужна на първия екран, го изчаква ([FirstScreenGate]): след пълното
 * показване, веднага при скриване и най-късно след крайния срок.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FirstScreenGateTest {
    private val process = object : LifecycleOwner {
        val registry = LifecycleRegistry.createUnsafe(this)
        override val lifecycle: Lifecycle get() = registry
    }.apply { registry.currentState = Lifecycle.State.RESUMED }
    private val reporter = FullyDrawnReporter({ it.run() }) { }
    private val gate = FirstScreenGate().apply { watch(reporter, process.lifecycle) }
    private var openedAt: Long? = null

    private fun TestScope.start() = launch {
        gate.await()
        openedAt = currentTime
    }

    /** Екранът съобщава, че е показан изцяло (ReportDrawnWhen). */
    private fun reportDrawn() {
        reporter.addReporter()
        reporter.removeReporter()
    }

    @Test fun opensShortlyAfterTheFirstScreenIsFullyDrawn() = runTest {
        start()
        advanceTimeBy(1_500)
        assertNull(openedAt, "първият екран още се рисува")
        reportDrawn()
        advanceTimeBy(FirstScreenGate.SETTLE_MS - 100)
        assertNull(openedAt, "първите кадри след показването")
        advanceTimeBy(200)
        assertEquals(1_500 + FirstScreenGate.SETTLE_MS, openedAt)
    }

    @Test fun opensAtOnceWhenTheAppIsClosedQuickly() = runTest {
        start()
        advanceTimeBy(300)
        process.registry.currentState = Lifecycle.State.CREATED
        advanceTimeBy(1)
        assertEquals(300L, openedAt)
    }

    /** Скрито веднага след показването — без остатъка от изчакването. */
    @Test fun hidingAfterTheFirstScreenSkipsTheRestOfTheWait() = runTest {
        start()
        reportDrawn()
        advanceTimeBy(400)
        process.registry.currentState = Lifecycle.State.CREATED
        advanceTimeBy(1)
        assertEquals(400L, openedAt)
    }

    @Test fun opensAnywayWhenTheScreenNeverReports() = runTest {
        start()
        advanceTimeBy(FirstScreenGate.MAX_WAIT_MS + FirstScreenGate.SETTLE_MS + 1)
        assertEquals(FirstScreenGate.MAX_WAIT_MS + FirstScreenGate.SETTLE_MS, openedAt)
    }
}
