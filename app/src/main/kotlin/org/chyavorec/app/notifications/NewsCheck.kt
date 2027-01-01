package org.chyavorec.app.notifications

import android.content.Context
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.NewArticles

/**
 * Нова новина на сайта → известие. Вика се от честата проверка ([org.chyavorec.app.messages.MessagePollWorker],
 * на ~1 ч. през деня) и от общата фонова задача ([PeriodicSyncWorker], на ~12 ч. — за приложение, което не е
 * отваряно отдавна). Двете споделят времето на последната проверка ([STEP]) и едно заключване, затова
 * новината се обявява веднъж. Новина, дошла през Firebase, минава през същото „видяно“ ([announcePush]).
 */
internal object NewsCheck {
    /** Стъпката в [org.chyavorec.app.data.local.SettingsStore.lastSyncStep]. */
    const val STEP = "news"

    private val lock = Mutex()

    /**
     * Новина [id], пратена от читалището през Firebase: [show] я показва, ако проверката не я е обявила вече
     * (или [resend] — изрично повторена). Записва се преди показването — следващата проверка я прескача.
     * [claim] — отбелязва самото изпращане; чак под заключването: проверката може да го държи дълго, а
     * отбелязано, но непоказано известие би се изгубило.
     * @return дали е показана.
     */
    suspend fun announcePush(c: AppContainer, id: String, resend: Boolean, claim: suspend () -> Boolean, show: suspend () -> Unit): Boolean = lock.withLock {
        withContext(NonCancellable) {
            if (!claim()) return@withContext false
            val seen = c.settings.seenNewsIds()
            val last = c.settings.current().lastNewsId
            if (!resend && (seen?.contains(id) ?: (last == id))) return@withContext false
            when {
                seen != null -> c.settings.setSeenNewsIds((listOf(id) + seen.filterNot { it == id }).take(NewArticles.MAX_SEEN))
                // Запис от стара версия (само най-новата): тази вече е най-новата.
                last != null -> c.settings.setLastNewsId(id)
                // Още няма проверка: първата само ще запомни всичко, и тази — без известие.
                else -> Unit
            }
            show()
            true
        }
    }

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
            // Снимката (ако се свали навреме) е преди записа: спряна тук задача просто повтаря проверката.
            val image = found.announce?.let { RichNotifications.image(context, c, it.imageUrl) }
            // Първо се записва, после се показва: рестарт по средата не повтаря известието. Двете са неделими —
            // записана като видяна, но непоказана новина не би се обявила никога.
            withContext(NonCancellable) {
                c.settings.setSeenNewsIds(found.seen)
                c.settings.setLastNewsId(newest.id)
                found.announce?.let { article ->
                    // С „Сподели“; докосването я отваря.
                    Notifier.show(
                        context, Channel.NEWS, NotificationIds.NEWS,
                        context.getString(R.string.notif_new_article), article.title, DeepLinks.article(article.id),
                        actions = listOfNotNull(RichNotifications.shareAction(context, article, NotificationIds.NEWS)),
                        image = image,
                    )
                }
                c.settings.setLastSyncStep(STEP, now)
            }
            return@withLock true
        }
        c.settings.setLastSyncStep(STEP, now)
        true
    }
}
