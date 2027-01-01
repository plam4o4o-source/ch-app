package org.chyavorec.app.push

import android.content.Context
import android.os.Build
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.app.messages.MessageWorker
import org.chyavorec.app.notifications.NewsCheck
import org.chyavorec.domain.model.PushMessage
import org.chyavorec.domain.model.PushPolicy
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * Работата след пристигнало известие, която не бива да е в самата услуга на FCM (няколко секунди):
 * - [MODE_SHOW] — дошлото нощем се показва сутринта;
 * - [MODE_ENRICH] — публикацията и снимката към вече показаното;
 * - [MODE_SYNC] — обикновената проверка на сайта веднага (съобщение за членове; изгубени известия). Стигне ли до
 *   нощта (телефонът е бил без връзка), същата проверка се насрочва за сутринта — спешната не чака.
 */
class PushWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val c = (applicationContext as? AppContainerOwner)?.appContainer ?: return Result.success()
        when (inputData.getString(KEY_MODE)) {
            MODE_SHOW -> message()?.let { runCatchingWork("push.show") { PushInbox.receive(applicationContext, c, it, fromWorker = true) } }
            MODE_ENRICH -> message()?.let { runCatchingWork("push.enrich") { PushInbox.enrich(applicationContext, c, it) } }
            MODE_SYNC -> {
                val urgent = inputData.getBoolean(KEY_URGENT, false)
                val untilMorning = PushPolicy.quietDelayMillis(c.clock.now(), ZoneId.systemDefault())
                if (untilMorning > 0 && !urgent) {
                    syncInTheMorning(applicationContext, untilMorning + PushInbox.MARGIN_MS)
                    return Result.success()
                }
                runCatchingWork("push.sync") { MessageWorker.refreshAndNotify(applicationContext, c, includePersonal = false, urgent = urgent) }
                if (untilMorning == 0L && c.settings.current().notifyNews) runCatchingWork("push.sync") { NewsCheck.run(applicationContext, c) { _, _ -> true } }
            }
        }
        return Result.success()
    }

    private suspend fun runCatchingWork(tag: String, block: suspend () -> Unit) {
        try {
            block()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            org.chyavorec.core.Diagnostics.record(tag, e)
        }
    }

    private fun message(): PushMessage? = PushMessage.parse(
        inputData.keyValueMap.filterKeys { it != KEY_MODE }.mapNotNull { (k, v) -> (v as? String)?.let { k to it } }.toMap(),
    )

    companion object {
        private const val KEY_MODE = "mode"
        private const val KEY_URGENT = "urgentSync"
        internal const val MODE_SHOW = "show"
        internal const val MODE_ENRICH = "enrich"
        internal const val MODE_SYNC = "sync"
        internal const val SYNC_NAME = "push-sync"

        internal fun data(mode: String, m: PushMessage): Data =
            workDataOf(*(m.toData().map { (k, v) -> k to v } + (KEY_MODE to mode)).toTypedArray())

        /**
         * За след [delayMillis] — без мрежа: всичко нужно е в самото съобщение. KEEP: повторно пристигнало не удвоява;
         * [fromWorker] — от самата задача (още върви и KEEP не би поставил нищо): следващата се реди след нея.
         */
        fun defer(context: Context, m: PushMessage, delayMillis: Long, fromWorker: Boolean = false) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                "push-show-" + m.sendId, if (fromWorker) ExistingWorkPolicy.APPEND_OR_REPLACE else ExistingWorkPolicy.KEEP,
                OneTimeWorkRequestBuilder<PushWorker>()
                    .setInputData(data(MODE_SHOW, m))
                    .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                    .build(),
            )
        }

        fun enrich(context: Context, m: PushMessage) = now(context, "push-enrich-" + m.sendId, data(MODE_ENRICH, m))

        /** [urgent] — и нощем; с отделно име, за да не го замени следващата обикновена проверка. */
        fun sync(context: Context, urgent: Boolean = false) =
            now(context, if (urgent) "$SYNC_NAME-urgent" else SYNC_NAME, workDataOf(KEY_MODE to MODE_SYNC, KEY_URGENT to urgent))

        /** Реди се след самата задача (още върви); следващо известие от Firebase преди това я заменя с проверка веднага. */
        private fun syncInTheMorning(context: Context, delayMillis: Long) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                SYNC_NAME, ExistingWorkPolicy.APPEND_OR_REPLACE,
                OneTimeWorkRequestBuilder<PushWorker>()
                    .setInputData(workDataOf(KEY_MODE to MODE_SYNC))
                    .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .build(),
            )
        }

        private fun now(context: Context, name: String, data: Data) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                name, ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<PushWorker>()
                    .setInputData(data)
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    // Под Android 12 бързата задача иска услуга на преден план с известие — излишна тук.
                    .apply { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST) }
                    .build(),
            )
        }
    }
}
