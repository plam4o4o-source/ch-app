package org.chyavorec.data.repository

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.core.Synced
import org.chyavorec.domain.about.AboutStory
import org.chyavorec.domain.about.StoryPage
import org.chyavorec.domain.model.SitePage

/**
 * Зарежда „За читалището“: страниците от [StoryPage] през кеша на страниците в [site] (същия, от
 * който чете и екранът на страница — отворената от разказа страница е веднага там) и подрежда
 * разказа ([AboutStory.compose]).
 *
 * - Спряна страница („в ремонт“), липсваща или неразчетена — частта ѝ се пропуска.
 * - Без връзка — каквото е в кеша (с `fromCache` и грешката, за банера и опресняването при
 *   връщане на връзката); без нищо в кеша — грешката (за „в ремонт“ — ако е спрян целият сайт).
 * - Страница от кеша на по-стара версия (без [SitePage.story]) се тегли наново веднъж.
 */
class AboutStoryLoader(private val site: SiteRepository, private val baseUrl: String) {
    /** Страниците, които вече са теглени наново заради стар кеш — само по веднъж. */
    private val upgraded = java.util.Collections.synchronizedSet(HashSet<StoryPage>())

    suspend fun load(force: Boolean = false): Outcome<Synced<AboutStory>> = coroutineScope {
        val results = StoryPage.entries.map { p -> async { p to page(p, force) } }.awaitAll().toMap()
        combine(baseUrl, results)
    }

    private suspend fun page(p: StoryPage, force: Boolean): Outcome<Synced<SitePage>> {
        val r = site.page(p.url(baseUrl), force)
        if (force || r !is Outcome.Success || r.value.data.story != null || !upgraded.add(p)) return r
        return site.page(p.url(baseUrl), force = true).takeIf { it is Outcome.Success } ?: r
    }

    companion object {
        /** Грешки, които не се поправят от мрежата: страницата я няма, спряна е или е с друг вид. */
        private fun AppError.isFinal() = this == AppError.NotFound || this == AppError.Maintenance || this is AppError.Parse

        /** Слива резултатите на отделните страници в един (чиста функция — тества се без мрежа). */
        fun combine(baseUrl: String, results: Map<StoryPage, Outcome<Synced<SitePage>>>): Outcome<Synced<AboutStory>> {
            val loaded = results.mapNotNull { (p, r) -> (r as? Outcome.Success)?.let { p to it.value } }.toMap()
            val failures = results.values.mapNotNull { (it as? Outcome.Failure)?.error }
            // Грешка, която мрежата може да поправи — за банера и за опресняването при връщане на връзката.
            val retryable = failures.firstOrNull { !it.isFinal() }
            if (loaded.isEmpty()) {
                val error = retryable ?: (results[StoryPage.ABOUT] as? Outcome.Failure)?.error ?: failures.firstOrNull() ?: AppError.NotFound
                return Outcome.Failure(error)
            }
            val story = AboutStory.compose(baseUrl, loaded.mapValues { it.value.data })
            return Outcome.Success(
                Synced(
                    data = story,
                    // Най-старото време — разказът е толкова пресен, колкото най-старата му част.
                    syncedAt = loaded.values.minOf { it.syncedAt },
                    fromCache = loaded.values.any { it.fromCache },
                    refreshError = loaded.values.firstNotNullOfOrNull { it.refreshError } ?: retryable,
                ),
            )
        }
    }
}
