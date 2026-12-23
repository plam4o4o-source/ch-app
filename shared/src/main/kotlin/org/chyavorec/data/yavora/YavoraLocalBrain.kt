package org.chyavorec.data.yavora

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.chyavorec.core.AppClock
import org.chyavorec.core.SystemClock
import org.chyavorec.data.catalog.CatalogSearcher
import org.chyavorec.data.site.QuickAnswer
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.SiteSearchDoc

/**
 * Собствените отговори на ЯВОРА (в процес на писане). Данните идват от [quickAnswers], [siteDocs], [events]
 * и [catalog] (кешът на приложението — и без връзка); `null` каталог — още не е зареден.
 */
class YavoraLocalBrain(
    private val quickAnswers: suspend () -> List<QuickAnswer>,
    private val siteDocs: suspend () -> List<SiteSearchDoc>,
    private val events: suspend () -> List<Event>,
    private val catalog: suspend () -> CatalogSearcher?,
    private val clock: AppClock = SystemClock,
    private val work: CoroutineDispatcher = Dispatchers.Default,
) : YavoraBrain {
    override suspend fun answer(question: String): YavoraLocalAnswer = YavoraLocalAnswer.Nothing(question)

    override fun forget() = Unit
}
