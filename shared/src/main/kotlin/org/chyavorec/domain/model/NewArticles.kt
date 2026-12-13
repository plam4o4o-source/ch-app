package org.chyavorec.domain.model

/**
 * Коя новина да се обяви като нова при фоновата синхронизация. Помнят се последните [MAX_SEEN]
 * видени новини (не само най-новата): ако най-новата бъде изтрита от сайта, следващата по ред
 * вече е видяна и не се обявява като „нова“.
 */
object NewArticles {
    /** Колко идентификатора се помнят — много повече от новините в news.json. */
    const val MAX_SEEN = 200

    /** [announce] — новината за известието (или `null`); [seen] — новият списък видени (най-новите първи). */
    data class Detection(val announce: NewsArticle?, val seen: List<String>)

    /**
     * [articles] — новините от сайта, най-новите първи; [seen] — запомнените досега (`null` — още
     * няма такъв списък); [legacyLastId] — старият запис (само най-новата новина) за преминаването.
     * Първият път (нищо запомнено) само се запомнят. Обявява се най-новата невиждана.
     */
    fun detect(articles: List<NewsArticle>, seen: List<String>?, legacyLastId: String?): Detection {
        val ids = articles.map { it.id }
        val known: Set<String>? = when {
            seen != null -> seen.toSet()
            legacyLastId != null -> {
                // Досега се помнеше само най-новата: новите са над нея. Ако я няма в списъка (дълго без
                // синхронизация — излязла е от него), всички са нови — както преди: обявява се най-новата.
                val i = ids.indexOf(legacyLastId)
                if (i < 0) emptySet() else ids.drop(i).toSet()
            }
            else -> null
        }
        val announce = known?.let { k -> articles.firstOrNull { it.id !in k } }
        val merged = (ids + seen.orEmpty().filterNot { it in ids.toSet() }).distinct().take(MAX_SEEN)
        return Detection(announce, merged)
    }
}
