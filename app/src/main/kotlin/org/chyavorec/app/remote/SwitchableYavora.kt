package org.chyavorec.app.remote

import org.chyavorec.data.yavora.YavoraAi
import org.chyavorec.data.yavora.YavoraAiReply
import org.chyavorec.data.yavora.YavoraEngine
import org.chyavorec.data.yavora.YavoraReady
import org.chyavorec.data.yavora.YavoraStep

/**
 * Изкуственият интелект в ЯВОРА с дистанционен ключ: изключен — както когато сървърът не е готов. Отговорите
 * от данните на сайта и каталога работят и тогава. Включването не заобикаля сървъра — той решава сам.
 */
class SwitchableYavora(private val ai: YavoraAi, private val enabled: suspend () -> Boolean) : YavoraAi {
    override suspend fun ready(): YavoraReady = if (enabled()) ai.ready() else YavoraReady(bggpt = false, claude = false)

    override suspend fun prepare() { if (enabled()) ai.prepare() }

    override suspend fun ask(question: String, previous: List<String>, engine: YavoraEngine, onStep: (YavoraStep) -> Unit): YavoraAiReply =
        if (enabled()) ai.ask(question, previous, engine, onStep) else YavoraAiReply.Failed(YavoraAiReply.Reason.SERVER, null)
}
