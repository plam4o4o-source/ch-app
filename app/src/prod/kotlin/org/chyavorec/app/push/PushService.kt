package org.chyavorec.app.push

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.core.Diagnostics
import org.chyavorec.domain.model.PushMessage

/**
 * Приема известията от Firebase — на преден план, във фон и при спрян процес (само данни, затова
 * винаги идват тук). Вика се във фонова нишка с няколко секунди време: известието се показва веднага,
 * а мрежата остава за [PushWorker]. „Принудително спряно“ от настройките приложение не получава нищо
 * до следващото отваряне — така е в самия Android.
 */
class PushService : FirebaseMessagingService() {
    private val container: AppContainer? get() = (application as? AppContainerOwner)?.appContainer

    override fun onMessageReceived(message: RemoteMessage) {
        val push = PushMessage.parse(message.data) ?: return
        run("push.receive") { c -> PushInbox.deliver(applicationContext, c, push, SHOW_MS) }
    }

    /** Google е изхвърлил чакащи известия (дълго без връзка) — обикновената проверка на сайта наваксва. */
    override fun onDeletedMessages() = PushWorker.sync(applicationContext)

    /** Нова, потвърдена или сменена регистрация — само за темите ([PushTopicSync.onNewRegistration]). */
    override fun onRegistered(installationId: String) = run("push.registered") { c -> PushTopicSync.onNewRegistration(applicationContext, c, installationId) }

    private fun run(tag: String, block: suspend (AppContainer) -> Unit) {
        val c = container ?: return
        try {
            runBlocking { withTimeout(WORK_MS) { block(c) } }
        } catch (e: Exception) {
            Diagnostics.record(tag, e)
        }
    }

    private companion object {
        const val WORK_MS = 8_000L

        /** Толкова се чака показването; остатъкът стига, за да го поеме [PushWorker]. */
        const val SHOW_MS = 6_000L
    }
}
