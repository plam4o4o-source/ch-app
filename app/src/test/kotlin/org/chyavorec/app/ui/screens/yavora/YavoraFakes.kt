package org.chyavorec.app.ui.screens.yavora

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.chyavorec.app.data.local.YavoraConsent
import org.chyavorec.app.data.local.YavoraConsentStore
import org.chyavorec.data.yavora.YavoraAi
import org.chyavorec.data.yavora.YavoraAiReply
import org.chyavorec.data.yavora.YavoraBrain
import org.chyavorec.data.yavora.YavoraEngine
import org.chyavorec.data.yavora.YavoraLocalAnswer
import org.chyavorec.data.yavora.YavoraReady
import org.chyavorec.data.yavora.YavoraReport
import org.chyavorec.data.yavora.YavoraReportResult
import org.chyavorec.data.yavora.YavoraReports
import org.chyavorec.data.yavora.YavoraStep
import java.util.concurrent.CopyOnWriteArrayList

/**
 * BgGPT и Claude без мрежа: помни какво му е изпратено. С [hold] отговорът чака [release] — за стъпките, за
 * „Нов разговор“ и за излизане от екрана по средата.
 */
class FakeYavoraAi(@Volatile var on: Boolean = true, @Volatile var reply: YavoraAiReply = YavoraAiReply.NotFound(null)) : YavoraAi {
    data class Sent(val question: String, val previous: List<String>, val engine: YavoraEngine = YavoraEngine.BGGPT)

    val sent = CopyOnWriteArrayList<Sent>()
    @Volatile var checks = 0
    @Volatile var prepared = 0
    /** Включен ли е и Claude ([on] е за BgGPT). */
    @Volatile var claude = false
    @Volatile var hold = false
    @Volatile var steps: List<YavoraStep> = emptyList()
    @Volatile var error: Exception? = null
    @Volatile var step: ((YavoraStep) -> Unit)? = null
        private set
    @Volatile private var gate = CompletableDeferred<Unit>()

    override suspend fun ready(): YavoraReady { checks++; return YavoraReady(bggpt = on, claude = claude) }
    override suspend fun prepare() { prepared++ }

    override suspend fun ask(question: String, previous: List<String>, engine: YavoraEngine, onStep: (YavoraStep) -> Unit): YavoraAiReply {
        sent += Sent(question, previous, engine)
        step = onStep
        steps.forEach(onStep)
        if (hold) gate.await()
        error?.let { throw it }
        return reply
    }

    fun release() {
        gate.complete(Unit)
        gate = CompletableDeferred()
        hold = false
    }
}

/** ЯВОРА с готови отговори: [answers] по въпрос, иначе [fallback]. */
class FakeYavoraBrain(
    private val answers: Map<String, YavoraLocalAnswer> = emptyMap(),
    private val fallback: (String) -> YavoraLocalAnswer = { YavoraLocalAnswer.Nothing(it) },
) : YavoraBrain {
    val asked = CopyOnWriteArrayList<String>()
    @Volatile var forgotten = 0
    @Volatile var error: Exception? = null
    /** Данните още се зареждат — отговорът ги чака. */
    @Volatile var gate: CompletableDeferred<Unit>? = null

    override suspend fun answer(question: String): YavoraLocalAnswer {
        asked += question
        gate?.await()
        error?.let { throw it }
        return answers[question] ?: fallback(question)
    }

    override fun forget() { forgotten++ }
}

class FakeYavoraReports(@Volatile var result: YavoraReportResult = YavoraReportResult.SENT) : YavoraReports {
    val sent = CopyOnWriteArrayList<YavoraReport>()

    override suspend fun send(report: YavoraReport): YavoraReportResult { sent += report; return result }
}

/** [full] — паметта на телефона е пълна: нищо не се записва. */
class MemoryYavoraConsent(start: YavoraConsent = YavoraConsent()) : YavoraConsentStore {
    val state = MutableStateFlow(start)
    @Volatile var full = false
    override val yavoraConsent get() = state
    override suspend fun acceptYavoraTerms(terms: String, onlyBgGpt: Boolean) = save { it.copy(terms = terms, onlyBgGpt = onlyBgGpt) }
    override suspend fun withdrawYavoraTerms() = save { it.copy(terms = null, onlyBgGpt = false) }
    override suspend fun setYavoraAuto(on: Boolean) { save { it.copy(auto = on) } }

    private fun save(change: (YavoraConsent) -> YavoraConsent): Boolean {
        if (!full) state.update(change)
        return !full
    }
}
