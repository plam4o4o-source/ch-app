package org.chyavorec.app.push

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.app.notifications.Channel
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.logFailure
import org.chyavorec.domain.model.PushTopic
import org.chyavorec.domain.model.PushTopics
import java.util.concurrent.TimeUnit

/**
 * Темите във Firebase следват настройките „Известия“ и разрешението на системата: включена новина —
 * абониран за `news`, изключена — отписан. Нищо не се регистрира, докато известията не са разрешени;
 * когато и последният вид се изключи, регистрацията се маха.
 *
 * Вика се при отваряне, смяна на настройка, дадено разрешение и нова регистрация. Обикновено само сравнява
 * с вече направеното ([org.chyavorec.app.data.local.SettingsStore.pushTopics]) — без мрежа. Неуспешното
 * (без връзка) се довършва от [PushTopicWorker]. Дотогава новините идват с досегашната проверка.
 */
object PushTopicSync {
    /** Абонаментът се потвърждава наново — ако Google междувременно е изчистил регистрацията. */
    internal const val REFRESH_MILLIS = 30L * 24 * 60 * 60 * 1000
    private const val CALL_TIMEOUT_MS = 30_000L

    private val lock = Mutex()

    suspend fun wanted(context: Context, c: AppContainer): Set<PushTopic> {
        val s = c.settings.current()
        // Аварийно изключване от читалището: без регистрация; новините идват с проверката на сайта.
        if (!s.remote.push) return emptySet()
        // Спрян в системата канал — и без темата му: известието само би събудило телефона.
        fun on(vararg channels: Channel) = Notifier.canNotify(context, *channels)
        return PushTopics.wanted(
            Notifier.canNotify(context),
            news = s.notifyNews && on(Channel.NEWS), events = s.notifyEvents && on(Channel.EVENTS),
            messages = s.notifyMessages && on(Channel.MESSAGES, Channel.MESSAGES_IMPORTANT), test = c.settings.pushTest(),
        )
    }

    /** [syncOrSchedule] от екран: върви в приложението — затварянето на екрана не прекъсва започнатото. */
    fun request(context: Context, c: AppContainer): Job {
        val app = context.applicationContext
        return c.appScope.launch { runCatching { syncOrSchedule(app, c) }.logFailure("push.topics-request") }
    }

    /** Изравнява или, ако сега не може — оставя го на [PushTopicWorker]. */
    suspend fun syncOrSchedule(context: Context, c: AppContainer) {
        if (!c.push.available) return
        if (sync(context, c)) WorkManager.getInstance(context).cancelUniqueWork(PushTopicWorker.NAME) else PushTopicWorker.schedule(context)
    }

    /**
     * Регистрацията [id] е готова. Google вика това и при всяко потвърждаване със същия номер, и след
     * собственото ни `register()` — затова се действа само при СМЕНЕН номер: предишните абонаменти вече не са
     * сигурни и се правят наново. Помни се само отпечатък; номерът не се праща никъде.
     */
    suspend fun onNewRegistration(context: Context, c: AppContainer, id: String) {
        val mark = Integer.toHexString(id.hashCode())
        val before = c.settings.pushRegistration()
        if (before == mark) return
        c.settings.setPushRegistration(mark)
        if (before == null) return
        // Регистрация има, теми — неизвестно: ако междувременно всичко се изключи, пак ще се махне.
        c.settings.setPushTopics(PushState(emptySet(), registered = true), 0)
        PushTopicWorker.schedule(context)
    }

    /** @return false — нещо не е успяло; направеното е запомнено, останалото — при следващ опит. */
    suspend fun sync(context: Context, c: AppContainer): Boolean = lock.withLock {
        val push = c.push
        if (!push.available) return@withLock true
        val wanted = wanted(context, c)
        val now = c.clock.now().toEpochMilli()
        val known = c.settings.pushTopics()
        // null — никога; 0 — след нова регистрация или недовършено.
        val stale = known == null || now - known.at !in 0..REFRESH_MILLIS
        val before = known?.topics.orEmpty()
        if (wanted.isEmpty()) {
            if (known == null || !known.registered) {
                if (known == null) c.settings.setPushTopics(PushState(emptySet(), registered = false), now)
                return@withLock true
            }
            return@withLock step {
                push.unregister()
                c.settings.setPushTopics(PushState(emptySet(), registered = false), now)
            } == Step.DONE
        }
        if (!stale && before == wanted) return@withLock true
        val done = if (stale) mutableSetOf() else before.toMutableSet()
        // Отбелязано като недовършено още преди първата стъпка: спрян процес или изтекло време по средата — Google
        // може вече да я е приел. Следващият път всичко се прави наново (или регистрацията се маха).
        c.settings.setPushTopics(PushState(before, registered = true), 0)
        when (step { push.register() }) {
            Step.DONE -> Unit
            Step.TIMED_OUT -> return@withLock false
            Step.REFUSED -> {
                c.settings.setPushTopics(known, known?.at ?: 0)
                return@withLock false
            }
        }
        var ok = true
        for (t in wanted - done) if (step { push.subscribe(t) } == Step.DONE) done += t else ok = false
        for (t in before - wanted) if (step { push.unsubscribe(t) } == Step.DONE) done -= t else { ok = false; done += t }
        c.settings.setPushTopics(PushState(done, registered = true), if (ok) now else 0)
        ok
    }

    /** [TIMED_OUT] — не се знае дали е стигнало до Google; [REFUSED] — не е. */
    private enum class Step { DONE, TIMED_OUT, REFUSED }

    private suspend fun step(block: suspend () -> Unit): Step = try {
        withTimeout(CALL_TIMEOUT_MS) { block() }
        Step.DONE
    } catch (e: TimeoutCancellationException) {
        Diagnostics.record("push.topics", e)
        Step.TIMED_OUT
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Diagnostics.record("push.topics", e)
        Step.REFUSED
    }
}

/** Какво вече е направено във Firebase: абонираните теми и има ли регистрация. */
data class PushState(val topics: Set<PushTopic>, val registered: Boolean, val at: Long = 0)

/** Довършва абонирането, когато има връзка — с растящи паузи; докато чака, работи досегашната проверка. */
class PushTopicWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val c = (applicationContext as? AppContainerOwner)?.appContainer ?: return Result.success()
        if (PushTopicSync.sync(applicationContext, c)) return Result.success()
        // Без услугите на Google Play няма да успее никога — не се опитва безкрайно; пак при отваряне.
        return if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.success()
    }

    companion object {
        internal const val NAME = "push-topics"
        private const val MAX_ATTEMPTS = 5

        fun schedule(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                NAME, ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<PushTopicWorker>()
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
                    .build(),
            )
        }
    }
}
