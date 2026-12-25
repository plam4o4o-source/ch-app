package org.chyavorec.app.notifications

import android.content.Context
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.NewArticles

/**
 * Нова новина на сайта → известие. Вика се от честата проверка ([org.chyavorec.app.messages.MessagePollWorker],
 * на ~2 ч. през деня) и от общата фонова задача ([PeriodicSyncWorker], на ~12 ч. — за приложение, което не е
 * отваряно отдавна). Двете споделят времето на последната проверка ([STEP]) и едно заключване, затова
 * новината се обявява веднъж.
 */
internal object NewsCheck {
    /** Стъпката в [org.chyavorec.app.data.local.SettingsStore.lastSyncStep]. */
    const val STEP = "news"

    private val lock = Mutex()

    /**
     * Проверява, ако [isDue] (по времето на последната проверка) още важи под заключването.
     * Първия път новините само се запомнят. Помнят се видените ([NewArticles]), не само
     * най-новата: изтрита най-нова не прави по-старата „нова“.
     * @return false — проверката е била дължима, но няма свежи данни (грешка/офлайн).
     */
    suspend fun run(context: Context, c: AppContainer, isDue: (now: Long, last: Long) -> Boolean): Boolean = lock.withLock {
        val now = c.clock.now().toEpochMilli()
        if (!isDue(now, c.settings.lastSyncStep(STEP))) return@withLock true
        val synced = (c.newsRepository.latest(force = true) as? Outcome.Success)?.value ?: return@withLock false
        if (synced.fromCache) return@withLock false
        val newest = synced.data.firstOrNull()
        if (newest != null) {
            val found = NewArticles.detect(synced.data, c.settings.seenNewsIds(), c.settings.current().lastNewsId)
            // Първо се записва, после се показва: рестарт по средата не повтаря известието.
            c.settings.setSeenNewsIds(found.seen)
            c.settings.setLastNewsId(newest.id)
            found.announce?.let { article ->
                // Със снимката на новината (ако се свали навреме) и „Сподели“; докосването я отваря.
                Notifier.show(
                    context, Channel.NEWS, NotificationIds.NEWS,
                    context.getString(R.string.notif_new_article), article.title, DeepLinks.article(article.id),
                    actions = listOfNotNull(RichNotifications.shareAction(context, article, NotificationIds.NEWS)),
                    image = RichNotifications.image(context, c, article.imageUrl),
                )
            }
        }
        c.settings.setLastSyncStep(STEP, now)
        true
    }
}
