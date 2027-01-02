package org.chyavorec.app.notifications

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.AppClock
import org.chyavorec.core.AppError
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.LoanDueCalculator
import org.chyavorec.domain.model.LoanNotificationLog
import org.chyavorec.domain.model.LoanReminderKind
import org.chyavorec.domain.model.LoanReminderPlan
import org.chyavorec.domain.model.LoanReminderSync
import org.chyavorec.domain.model.OpeningHours
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

/**
 * Локални напомняния за срок на заета книга: по една еднократна задача на заемане и
 * вид ([LoanReminderPlan]) — уникално име, REPLACE. Навреме ги показва алармата ([ReminderAlarm]);
 * задачите са резервата ѝ. Удължаване (нов срок) пренасрочва
 * същите задачи; върнатата книга се отменя, а работникът проверява отново преди
 * известие. Пренасрочват се само променените заемания ([LoanReminderSync], [applyChanges]).
 */
class LoanReminderScheduler(private val context: Context, private val clock: AppClock) {

    /** [hours] — работното време на библиотеката (часът спрямо него, [LoanReminderPlan.remindTime]); `null` — 10:00 както досега. */
    fun schedule(loans: List<Loan>, hours: OpeningHours? = null) {
        val wm = WorkManager.getInstance(context)
        val now = clock.now()
        for (loan in loans) {
            val dueOn = LoanDueCalculator.parse(loan.dueOn)
            for (kind in LoanReminderKind.entries) {
                val name = uniqueName(loan.loanId, kind)
                val at = dueOn?.let { LoanReminderPlan.at(kind, it, now, hours = hours) }
                if (dueOn == null || at == null) {
                    // Няма какво да се напомня (минал момент/без срок) — без остатък от стария срок.
                    wm.cancelUniqueWork(name)
                    continue
                }
                val request = OneTimeWorkRequestBuilder<LoanReminderWorker>()
                    // Без изискване за мрежа — без интернет работникът чете кеша.
                    .setInitialDelay((at.toEpochMilli() - now.toEpochMilli()).coerceAtLeast(0), TimeUnit.MILLISECONDS)
                    // Повторен опит (временно нечетима сесия) — след 5 мин, после двойно по-дълго.
                    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 5, TimeUnit.MINUTES)
                    .setInputData(workDataOf(KEY_LOAN to loan.loanId, KEY_DUE to dueOn.toString(), KEY_KIND to kind.name))
                    .addTag(TAG)
                    .build()
                wm.enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)
            }
        }
    }

    /** Отменя напомнянията за [loanIds] (напр. върнати книги). */
    fun cancel(loanIds: Collection<String>) {
        if (loanIds.isEmpty()) return
        val wm = WorkManager.getInstance(context)
        for (id in loanIds) for (kind in LoanReminderKind.entries) wm.cancelUniqueWork(uniqueName(id, kind))
    }

    /** Прилага разликата от [LoanReminderSync.diff] — непроменените заемания не се пипат. */
    fun applyChanges(changes: LoanReminderSync.Changes, hours: OpeningHours? = null) {
        cancel(changes.cancel)
        if (changes.schedule.isNotEmpty()) schedule(changes.schedule, hours)
    }

    /** При изход и при изключени известия за срокове. */
    fun cancelAll() {
        WorkManager.getInstance(context).cancelAllWorkByTag(TAG)
    }

    companion object {
        const val TAG = "loan-due"
        const val KEY_LOAN = "loan"
        const val KEY_DUE = "due"
        const val KEY_KIND = "kind"

        fun uniqueName(loanId: String, kind: LoanReminderKind) = "$TAG:$loanId:${kind.name}"

        /**
         * Колко напомняния се показват в момента ([LoanNotice]). Докато има такъв, пренасрочването чака
         * (AppContainer.watchLoanReminders): REPLACE на вървящата задача би я прекъснал —
         * пропуснато или (с наваксването „след минута“) повторено известие.
         */
        private val running = MutableStateFlow(0)

        internal fun workerStarted() = running.update { it + 1 }
        internal fun workerFinished() = running.update { (it - 1).coerceAtLeast(0) }

        /** Изчаква да приключат вървящите напомняния. */
        suspend fun awaitIdle() {
            running.first { it == 0 }
        }
    }
}

/**
 * Напомнянето за срок. Вика се от алармата ([ReminderAlarm]) и от резервната задача ([LoanReminderWorker]); проверката,
 * показването и записът в дневника са под едно заключване — което дойде второ, вижда записа и мълчи.
 * Никога не пренасрочва (нито пряко, нито чрез AppContainer.watchLoanReminders — то чака края му,
 * вж. [LoanReminderScheduler.awaitIdle]).
 */
internal object LoanNotice {
    private val lock = Mutex()

    /**
     * Показва го, ако още важи. [fetchTimeoutMs] — колко се чака библиотеката; [early] — вика го единствената за деня аларма.
     * @return false — сесията временно не се чете (Keystore), не е изход: нов опит по-късно, докато е в своя ден.
     */
    suspend fun show(
        context: Context, c: AppContainer, loanId: String, dueOn: LocalDate, kind: LoanReminderKind, fetchTimeoutMs: Long, early: Boolean = false,
    ): Boolean {
        LoanReminderScheduler.workerStarted()
        try {
            return lock.withLock { remind(context, c, loanId, dueOn, kind, fetchTimeoutMs, early) }
        } finally {
            LoanReminderScheduler.workerFinished()
        }
    }

    private suspend fun remind(
        context: Context, c: AppContainer, loanId: String, dueOn: LocalDate, kind: LoanReminderKind, fetchTimeoutMs: Long, early: Boolean,
    ): Boolean {
        if (!c.settings.current().notifyLoans || !Notifier.canNotify(context)) return true
        // Закъснение (Doze/рестарт) до вечерта или до друг ден → без известие.
        val now = c.clock.now()
        if (!LoanReminderPlan.deliverable(kind, dueOn, now, early = early)) return true
        c.authRepository.restore()
        when (c.authRepository.state.value) {
            is AuthState.SignedIn -> Unit
            AuthState.Unavailable -> return false
            else -> return true
        }
        // Книгата още е заета, срокът е същият, няма чакащо удължаване — по възможно най-пресните данни.
        val loan = currentLoans(c, fetchTimeoutMs)?.firstOrNull { it.loanId == loanId } ?: return true
        if (LoanDueCalculator.parse(loan.dueOn) != dueOn || loan.renewPending) return true

        val today = c.clock.today()
        val log = c.settings.loanNotificationLog()
        if (LoanNotificationLog.wasSent(log, loanId, dueOn, kind.name) || LoanNotificationLog.sentOn(log, loanId, today)) return true
        val (title, text) = when (kind) {
            LoanReminderKind.BEFORE -> context.getString(R.string.notif_due_soon) to
                context.getString(R.string.notif_due_on, loan.title, Formatters.dayMonth(context, dueOn))
            LoanReminderKind.DUE_DAY -> context.getString(R.string.notif_due_today) to loan.title
        }
        // Срок в почивен ден на библиотеката — ред с последния ѝ работен ден (работното време на библиотеката, не на читалището).
        val note = LoanReminderPlan.closedDue(dueOn, now, c.libraryHours())?.let { LoanReminderWorker.closedDueNote(context, it) }
        // Едно ID за двете напомняния: „днес“ заменя „наближава“ в лентата.
        val id = NotificationIds.dueSoon(loanId)
        val actions = RenewActionReceiver.actionsFor(context, c, loan, id)
        // Без прекъсване между показването и записа — иначе второто напомняне би го повторило.
        withContext(NonCancellable) {
            Notifier.show(
                context, Channel.LOANS, id, title, text, "my/loans", actions = actions, bigText = note?.let { "$text\n$it" },
                silent = LoanReminderPlan.isQuiet(now),
            )
            c.settings.addLoanNotification(LoanNotificationLog.entry(loanId, dueOn, kind.name, today), today)
        }
        return true
    }

    /**
     * Заеманията за проверката. Кешът се опреснява от общата задача на ~11 ч. — книгата
     * може вече да е върната. Затова при интернет и кеш, по-стар от [LoanReminderWorker.FRESH_ENOUGH_MS],
     * първо кратка заявка (до [timeoutMs]); при неуспех — кешът, както досега.
     */
    private suspend fun currentLoans(c: AppContainer, timeoutMs: Long): List<Loan>? {
        val cached = c.libraryRepository.cachedLoans()
        val age = cached?.let { c.clock.now().toEpochMilli() - it.syncedAt.toEpochMilli() }
        val stale = age == null || age !in 0 until LoanReminderWorker.FRESH_ENOUGH_MS
        if (stale && c.connectivity.isOnline()) {
            val fresh = try {
                withTimeoutOrNull(timeoutMs) { c.libraryRepository.loans(force = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Diagnostics.record("worker.loan-reminder.fetch", e)
                null
            }
            (fresh as? Outcome.Success)?.value?.let { return it.data }
            // Изход/отнет достъп → без известие.
            if ((fresh as? Outcome.Failure)?.error is AppError.Unauthorized) return null
        }
        return cached?.data
    }
}

/** Резервата на алармата: показва напомнянето, ако тя не го е направила вече ([LoanNotice]). */
class LoanReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        remind()
    } catch (e: Exception) {
        // Грешката остава в локалния дневник; WorkManager я отчита както досега.
        Diagnostics.record("worker.loan-reminder", e)
        throw e
    }

    private suspend fun remind(): Result {
        val c = (applicationContext as? AppContainerOwner)?.appContainer ?: return Result.success()
        val loanId = inputData.getString(LoanReminderScheduler.KEY_LOAN) ?: return Result.success()
        val dueOn = inputData.getString(LoanReminderScheduler.KEY_DUE)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: return Result.success()
        val kind = inputData.getString(LoanReminderScheduler.KEY_KIND)
            ?.let { k -> LoanReminderKind.entries.firstOrNull { it.name == k } } ?: return Result.success()
        // „Успех“ при нечетима сесия би изгубил напомнянето — планът го води за насрочено и не го пренасрочва.
        val done = LoanNotice.show(applicationContext, c, loanId, dueOn, kind, FETCH_TIMEOUT_MS)
        return if (done || runAttemptCount >= MAX_UNAVAILABLE_RETRIES) Result.success() else Result.retry()
    }

    internal companion object {
        private val HOUR_MINUTE: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        /**
         * „В петък библиотеката не работи — върни книгата до четвъртък 16:30“ (или „… до днес 16:30“,
         * когато последният работен ден е днес). Същият ред е и в списъка „Моите книги“.
         */
        fun closedDueNote(context: Context, closed: LoanReminderPlan.ClosedDue): String {
            val on = context.getString(R.string.open_days_on).split(',').getOrElse(closed.dueDay.value - 1) { "" }
            val by = closed.returnBy
            val line = if (by == null) {
                context.getString(R.string.notif_due_closed_day, on)
            } else if (closed.returnByToday) {
                context.getString(R.string.notif_due_closed_return_today, on, by.format(HOUR_MINUTE))
            } else {
                val day = context.getString(R.string.event_weekdays).split(',').getOrElse(by.dayOfWeek.value - 1) { "" }
                context.getString(R.string.notif_due_closed_return_by, on, day, by.format(HOUR_MINUTE))
            }
            // „в петък …“ → „В петък …“ (изречението започва с деня).
            return line.replaceFirstChar { it.titlecase() }
        }
        const val FRESH_ENOUGH_MS = 30 * 60 * 1000L
        const val FETCH_TIMEOUT_MS = 15_000L
        /** Опитите при временно нечетима сесия: през 5, 10, 20, 40, 80 мин ([LoanReminderScheduler.schedule]). */
        const val MAX_UNAVAILABLE_RETRIES = 5
    }
}
