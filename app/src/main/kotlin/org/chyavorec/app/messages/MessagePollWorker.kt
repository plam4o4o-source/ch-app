package org.chyavorec.app.messages

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.app.notifications.Channel
import org.chyavorec.app.notifications.NewsCheck
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.logFailure
import org.chyavorec.domain.model.MessagePollPolicy
import org.chyavorec.domain.model.NewsPollPolicy
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * Честата проверка на сайта — с едно събуждане за двете:
 * - съобщенията от читалището (важни и обикновени), адаптивно ([MessagePollPolicy]): непроменен файл
 *   удвоява интервала (1 → 6 ч.), ново съобщение или отваряне на приложението го връща на 1 ч.;
 * - новините ([NewsPollPolicy], [NewsCheck]) — на ~1 ч.
 * И двете — само през деня: между 21:00 и 8:00 не се пита нищо, новото идва сутринта.
 *
 * Задачата е ЕДНОКРАТНА и е планирана точно за следващата дължима проверка
 * (само с интернет и достатъчно батерия); в края на всяка проверка се планира следващата.
 * Така процесът не се стартира на всеки час само за да установи, че не е време.
 *
 * Не се планира изобщо, ако и двата вида известия са изключени или забранени, или ако
 * приложението не е отваряно 14 дни — до следващото отваряне (MainActivity.onStart), включване
 * на настройката или даване на разрешение. Пита само статичните `/data/app-messages.json` и
 * `/data/news.json` (условни заявки, 304 без тяло) — без моста и без Blob операции; личните съобщения остават
 * в общата фонова задача.
 */
class MessagePollWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val c = (applicationContext as? AppContainerOwner)?.appContainer ?: return Result.success()
        // Техническа профилактика: сайтът не се пита до края ѝ (най-много RemoteFlags.MAINTENANCE_MAX).
        maintenanceLeft(c)?.let { left ->
            runCatching { schedule(applicationContext, c, fromWorker = true, minDelayMillis = left) }.logFailure("worker.poll-schedule")
            return Result.success()
        }
        // Грешка при съобщенията не спира новините.
        val messagesOk = attempt("worker.poll") { poll(c) }
        val newsOk = attempt("worker.poll-news") { pollNews(c) }
        val ok = messagesOk && newsOk
        // Следващата проверка: след неуспех (грешка/офлайн) — след най-краткия интервал, не веднага.
        runCatching { schedule(applicationContext, c, fromWorker = true, minDelayMillis = if (ok) 0 else MessagePollPolicy.BASE_MILLIS) }
            .logFailure("worker.poll-schedule")
        return Result.success()
    }

    private inline fun attempt(tag: String, block: () -> Boolean): Boolean = try {
        block()
    } catch (e: CancellationException) {
        // Спряна задача (напр. изгубена мрежа) — WorkManager я пуска отново сам.
        throw e
    } catch (e: Exception) {
        Diagnostics.record(tag, e)
        false
    }

    /** Нова новина → известие. @return false — дължима, но неуспешна проверка. */
    private suspend fun pollNews(c: AppContainer): Boolean {
        if (!newsEnabled(applicationContext, c)) return true
        val now = c.clock.now().toEpochMilli()
        val lastOpen = c.settings.messagePoll().lastOpen
        if (lastOpen == 0L) c.settings.setLastAppOpenIfMissing(now)
        if (MessagePollPolicy.isDormant(now, lastOpen) || !NewsPollPolicy.isAllowed(now, ZoneId.systemDefault())) return true
        val interval = c.settings.current().remote.pollNewsMillis
        return NewsCheck.run(applicationContext, c) { at, last -> NewsPollPolicy.isDue(at, last, interval) }
    }

    /** @return false — проверката е била дължима, но не е успяла (нов опит по-късно). */
    private suspend fun poll(c: AppContainer): Boolean {
        if (!enabled(applicationContext, c)) return true
        val now = c.clock.now().toEpochMilli()
        val state = c.settings.messagePoll()
        if (state.lastOpen == 0L) c.settings.setLastAppOpenIfMissing(now)
        // Дотук — само четене на настройките: без мрежа, без Keystore, без разчитане.
        // Нощем съобщенията чакат сутринта, както новините.
        if (MessagePollPolicy.isDormant(now, state.lastOpen) || !NewsPollPolicy.isAllowed(now, ZoneId.systemDefault())) return true
        val base = c.settings.current().remote.pollMessagesMillis
        if (!MessagePollPolicy.isDue(now, state.lastPoll, state.interval, base)) return true
        // Без force: ако приложението/общата задача току-що са свалили файла (до 10 мин.) — без нова заявка.
        val list = MessageWorker.refreshAndNotify(applicationContext, c, includePersonal = false, force = false)
            // Без свежи данни (грешка/офлайн) — нищо не се записва.
            ?: return false
        val signature = MessagePollPolicy.signature(list)
        // Интервалът — от записаното в момента: ако междувременно приложението е отворено, отварянето печели.
        c.settings.recordMessagePoll(now, signature) { stored ->
            // Първата проверка (без отпечатък) не удължава интервала.
            val changed = stored.signature == null || stored.signature != signature
            MessagePollPolicy.intervalAfterPoll(state.interval, state.lastOpen, stored.interval, stored.lastOpen, changed, base)
        }
        return true
    }

    companion object {
        internal const val NAME = "message-poll-next"
        /** Предишната периодична задача (на всеки час) — отменя се веднъж за версия. */
        private const val LEGACY_NAME = "message-poll"

        /** Колко остава до края на обявената профилактика (ms); `null` — няма такава. */
        private suspend fun maintenanceLeft(c: AppContainer): Long? {
            val now = c.clock.now()
            return c.settings.current().remote.maintenanceAt(now)?.until?.let { it.toEpochMilli() - now.toEpochMilli() }
        }

        /** Известията за съобщения са включени и разрешени (и поне един от двата им канала не е спрян в системата). */
        private suspend fun enabled(context: Context, c: AppContainer): Boolean =
            c.settings.current().notifyMessages && Notifier.canNotify(context, Channel.MESSAGES, Channel.MESSAGES_IMPORTANT)

        /** Известията за новини са включени, разрешени и каналът им не е спрян в системата. */
        private suspend fun newsEnabled(context: Context, c: AppContainer): Boolean =
            c.settings.current().notifyNews && Notifier.canNotify(context, Channel.NEWS)

        /**
         * Планира следващата проверка за момента, в който съобщенията или новините станат дължими (по-ранното)
         * — или я отменя, ако и двата вида известия са изключени/забранени или приложението „спи“.
         *
         * - от приложението (отваряне, настройката, разрешението) — REPLACE: новият момент
         *   (напр. след отваряне интервалът е отново 1 ч.) замества стария;
         * - [fromWorker] — от самата задача в края ѝ: APPEND_OR_REPLACE (REPLACE би прекъснал
         *   нея самата; следващата тръгва след приключването ѝ, закъснението се брои оттогава).
         *   Без смисъл от проверка — просто не се планира нищо (веригата свършва тук);
         * - [keep] — при старт на процеса: само ако WorkManager я няма (напр. изгубена верига).
         */
        suspend fun schedule(
            context: Context,
            c: AppContainer,
            fromWorker: Boolean = false,
            keep: Boolean = false,
            minDelayMillis: Long = 0,
        ) = lock.withLock {
            // Под заключване: две почти едновременни планирания (напр. разрешение и настройката)
            // не се разминават — по-късното чете вече записаното и неговото решение остава.
            val wm = WorkManager.getInstance(context)
            val on = enabled(context, c)
            val now = c.clock.now().toEpochMilli()
            val state = c.settings.messagePoll()
            val remote = c.settings.current().remote
            val messages = MessagePollPolicy.nextRunDelay(on, now, state.lastOpen, state.lastPoll, state.interval, minDelayMillis, remote.pollMessagesMillis)
                ?.let { NewsPollPolicy.afterQuiet(now, it, ZoneId.systemDefault()) }
            val news = NewsPollPolicy.nextRunDelay(
                newsEnabled(context, c), now, state.lastOpen, c.settings.lastSyncStep(NewsCheck.STEP), ZoneId.systemDefault(), minDelayMillis,
                interval = remote.pollNewsMillis,
            )
            val delay = listOfNotNull(messages, news).minOrNull()
            if (delay == null) {
                if (!fromWorker) wm.cancelUniqueWork(NAME)
                return@withLock
            }
            val request = OneTimeWorkRequestBuilder<MessagePollWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).setRequiresBatteryNotLow(true).build())
                .build()
            val policy = when {
                fromWorker -> ExistingWorkPolicy.APPEND_OR_REPLACE
                keep -> ExistingWorkPolicy.KEEP
                else -> ExistingWorkPolicy.REPLACE
            }
            wm.enqueueUniqueWork(NAME, policy, request)
            Unit
        }

        private val lock = Mutex()

        /** Веднъж за версия: старата периодична задача (будеше процеса на всеки час) — отменена. */
        fun cancelLegacy(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(LEGACY_NAME)
        }
    }
}
