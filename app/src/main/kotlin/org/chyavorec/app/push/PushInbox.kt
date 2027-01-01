package org.chyavorec.app.push

import android.app.NotificationManager
import android.content.Context
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.messages.MessageWorker
import org.chyavorec.app.notifications.Channel
import org.chyavorec.app.notifications.NewsCheck
import org.chyavorec.app.notifications.NotificationIds
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.app.notifications.RichNotifications
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.PushMessage
import org.chyavorec.domain.model.PushPolicy
import java.time.ZoneId

/**
 * Пристигнало през Firebase известие → известие на телефона. Показва се веднага от полученото (без
 * мрежа — изискване на FCM), после [PushWorker] сваля публикацията, за да е готова при докосване, и
 * добавя снимката — тихо, в същото известие.
 *
 * Двойно известие няма: всяко изпращане се показва веднъж ([org.chyavorec.app.data.local.SettingsStore.claimPush]),
 * а „видяното“ е общо с досегашните проверки ([NewsCheck], [MessageWorker]) — което от двете научи
 * първо, то известява. Нощем се отлага за 8:00 ([PushPolicy]).
 */
object PushInbox {
    enum class Result { SHOWN, DEFERRED, SYNC, IGNORED }

    internal const val MARGIN_MS = 1_000L

    /**
     * От услугата на FCM, която има само няколко секунди. Ако редовната проверка на сайта държи заключването по-дълго,
     * известието още не е отбелязано като показано — поема го [PushWorker].
     */
    suspend fun deliver(context: Context, c: AppContainer, m: PushMessage, timeoutMs: Long): Result =
        withTimeoutOrNull(timeoutMs) { receive(context, c, m) } ?: Result.DEFERRED.also { PushWorker.defer(context, m, 0) }

    /** [fromWorker] — вика го самата отложена задача (ново отлагане се реди след нея). */
    suspend fun receive(context: Context, c: AppContainer, m: PushMessage, fromWorker: Boolean = false): Result {
        // Настройката може да е сменена, докато отписването чака връзка — тя решава.
        if (!wants(context, c, m)) return Result.IGNORED
        val now = c.clock.now()
        if (PushPolicy.isStale(m, now)) return Result.IGNORED
        val wait = PushPolicy.delayMillis(m, now, ZoneId.systemDefault())
        if (wait > 0) {
            // Секунда запас след 8:00 — тръгнала миг по-рано, задачата пак би го отложила.
            PushWorker.defer(context, m, wait + MARGIN_MS, fromWorker)
            return Result.DEFERRED
        }
        val claim: suspend () -> Boolean = { c.settings.claimPush(m.sendId) }
        // Съобщение за членове: текстът не минава през Firebase — решава досегашната проверка.
        if (m.membersOnly) return withContext(NonCancellable) {
            if (!claim()) return@withContext Result.IGNORED
            PushWorker.sync(context, m.urgent)
            Result.SYNC
        }
        val shown = when {
            m.test || m.kind == PushMessage.Kind.EVENT -> withContext(NonCancellable) { claim().also { if (it) show(context, m) } }
            m.kind == PushMessage.Kind.NEWS -> NewsCheck.announcePush(c, m.id, m.resend, claim) { show(context, m) }
            else -> MessageWorker.announcePush(c, m.id, m.resend, claim) { show(context, m) }
        }
        if (shown && m.test) return Result.SHOWN
        if (!shown) return Result.IGNORED
        PushWorker.enrich(context, m)
        return Result.SHOWN
    }

    private suspend fun wants(context: Context, c: AppContainer, m: PushMessage): Boolean {
        if (!Notifier.canNotify(context)) return false
        val s = c.settings.current()
        if (!s.remote.push) return false
        if (m.test) return c.settings.pushTest()
        return when (m.kind) {
            PushMessage.Kind.NEWS -> s.notifyNews
            PushMessage.Kind.EVENT -> s.notifyEvents
            PushMessage.Kind.MESSAGE -> s.notifyMessages
        }
    }

    /** Догонва мрежата: свежият списък (и кеш), снимката и бутоните — в още показаното известие. */
    internal suspend fun enrich(context: Context, c: AppContainer, m: PushMessage) {
        when (m.kind) {
            PushMessage.Kind.NEWS -> {
                val article = (c.newsRepository.latest(force = true) as? Outcome.Success)?.value?.data?.firstOrNull { it.id == m.id } ?: return
                val image = RichNotifications.image(context, c, article.imageUrl)
                if (!isShowing(context, m)) return
                show(context, m, silent = true, image = image, actions = listOfNotNull(RichNotifications.shareAction(context, article, idOf(m))))
            }
            PushMessage.Kind.EVENT -> {
                val event = (c.eventsRepository.events(true) as? Outcome.Success)?.value?.data?.firstOrNull { it.id == m.id } ?: return
                val image = RichNotifications.image(context, c, event.imageUrl)
                if (!isShowing(context, m)) return
                show(context, m, silent = true, image = image, actions = RichNotifications.eventActions(context, event, c.clock.zone(), idOf(m)))
            }
            PushMessage.Kind.MESSAGE -> c.messages.refresh(force = true, includePersonal = false)
        }
    }

    internal fun idOf(m: PushMessage): Int = when {
        m.test -> NotificationIds.PUSH_TEST
        m.kind == PushMessage.Kind.NEWS -> NotificationIds.NEWS
        m.kind == PushMessage.Kind.EVENT -> NotificationIds.event(m.id)
        else -> NotificationIds.message(m.id)
    }

    /** Показва ли се още точно това известие (не е махнато и не е заменено от по-ново). */
    private fun isShowing(context: Context, m: PushMessage): Boolean {
        val text = textOf(m)
        return context.getSystemService(NotificationManager::class.java)?.activeNotifications.orEmpty()
            .any { it.id == idOf(m) && it.notification.extras.getCharSequence(android.app.Notification.EXTRA_TEXT)?.toString() == text }
    }

    private fun textOf(m: PushMessage): String = when (m.kind) {
        PushMessage.Kind.NEWS -> m.title
        PushMessage.Kind.EVENT -> if (m.body.isBlank()) m.title else m.title + " — " + m.body
        PushMessage.Kind.MESSAGE -> m.body.ifBlank { m.title }
    }

    private fun show(
        context: Context,
        m: PushMessage,
        silent: Boolean = false,
        image: android.graphics.Bitmap? = null,
        actions: List<androidx.core.app.NotificationCompat.Action> = emptyList(),
    ) {
        val channel = when (m.kind) {
            PushMessage.Kind.NEWS -> Channel.NEWS
            PushMessage.Kind.EVENT -> Channel.EVENTS
            PushMessage.Kind.MESSAGE -> if (m.high) Channel.MESSAGES_IMPORTANT else Channel.MESSAGES
        }
        val title = when (m.kind) {
            PushMessage.Kind.NEWS -> context.getString(R.string.notif_new_article)
            PushMessage.Kind.EVENT -> context.getString(R.string.notif_new_event)
            PushMessage.Kind.MESSAGE -> m.title
        }
        val link = when (m.kind) {
            PushMessage.Kind.NEWS -> DeepLinks.article(m.id)
            PushMessage.Kind.EVENT -> DeepLinks.event(m.id)
            PushMessage.Kind.MESSAGE -> DeepLinks.message(m.id)
        }
        Notifier.show(
            context, channel, idOf(m),
            if (m.test) context.getString(R.string.notif_push_test, title) else title,
            textOf(m), link, silent = silent, image = image, actions = actions,
        )
    }
}
