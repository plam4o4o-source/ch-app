package org.chyavorec.data.catalog

import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.HistoryItem
import org.chyavorec.domain.model.Loan

/**
 * „Следваща книга за теб“ в „Моето“: първите три от личните препоръки на „За теб“
 * ([ReadingRecommender] през търсачката, подредени от [ForYouPicks.personal] — наличните първи,
 * по едно заглавие), без прочетеното и без заетите в момента книги. Без общия подбор: ако
 * личните препоръки са празни, редът не се показва.
 */
object NextBookPicks {
    const val COUNT = 3

    fun pick(recommended: List<CatalogBook>, history: List<HistoryItem>, loans: List<Loan>, limit: Int = COUNT): List<CatalogBook> {
        if (recommended.isEmpty() || limit <= 0) return emptyList()
        val exclude = HashSet<Long>().apply {
            history.mapNotNullTo(this) { it.inv }
            loans.mapNotNullTo(this) { it.inv }
        }
        // Заетото в момента — и по заглавие (друг екземпляр на същата книга не е „следваща“).
        val onLoan = loans.mapTo(HashSet()) { ReadingRecommender.titleKey(it.title, it.author) }
        val candidates = recommended.filter { ReadingRecommender.titleKey(it.title, it.author) !in onLoan }
        return ForYouPicks.personal(candidates, emptyList(), exclude, limit)
    }
}
