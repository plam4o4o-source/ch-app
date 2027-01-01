package org.chyavorec.app.notifications

import android.content.Context
import android.os.Build
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.app.messages.MessageWorker
import org.chyavorec.app.widget.WidgetUpdater
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.DueStatus
import org.chyavorec.domain.model.LoanDueCalculator
import org.chyavorec.domain.model.LoanNotificationLog
import org.chyavorec.domain.model.LoanReminderPlan
import org.chyavorec.app.remote.RemoteSettings
import org.chyavorec.domain.model.MessagePollPolicy
import org.chyavorec.domain.model.NewsPollPolicy
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * Единствената периодична фонова задача (на ~6 часа, само при интернет и
 * достатъчно батерия). Замества трите отделни задачи отпреди — съобщения (~3 ч),
 * синхронизация (~12 ч) и обновяване (~12 ч) — за да се буди устройството
 * веднъж вместо три пъти. Всяка стъпка има собствен интервал и условие и не
 * пита мрежата, ако резултатът не трябва на никого:
 *
 * - съобщения от сайта и лични (при вход) — при всяко пускане, ако известията
 *   за съобщения са включени и разрешени; тези от сайта — само ако приложението е
 *   отваряно през последните 14 дни ([MessagePollPolicy.isDormant]);
 * - нова новина → известие ([NewsCheck]) — на 12 часа, само ако честата проверка ([org.chyavorec.app.messages.MessagePollWorker],
 *   на ~1 ч.) не е питала междувременно, и не в тихите часове; ако е включено и известията са разрешени;
 * - заемания → известие за просрочие и за отговора на заявка за удължаване — на 12 часа, ако е включено и разрешено,
 *   или ако има уиджет (той показва броя книги за връщане, а „Моята карта“ — най-близкия срок); напомнянията за
 *   наближаващ срок са локални ([LoanReminderScheduler]) и не зависят от мрежата;
 * - „Искам да прочета“ с „Кажи ми, когато е на рафта“ → известие — при всяко пускане, само ако има
 *   такава книга и известията „Отново на рафта“ са включени; каталогът се пита условно (ETag, 304 без тяло)
 *   и не по-често от веднъж на 30 минути ([WantToReadAlerts.refreshAndCheck]); не и ако приложението „спи“;
 * - празници и имени дни ([DayNoticeWork]) — само проверка дали утринната аларма не е изпусната, без мрежа;
 * - членският внос на читалището ([MemberDuesStep]) — през декември, само за член с вход, най-много два пъти;
 * - читателската карта изтича ([CardExpiryStep]) — 30 и 7 дни преди датата, само при вход, от вече запазените
 *   данни (след стъпките, които ги обновяват), без собствена заявка;
 * - „Тази седмица в Яворец“ (седмичен преглед, [WeeklyDigestStep]) и „Утре: …“ — само при включена настройка
 *   и разрешени известия, не и ако приложението „спи“; прегледът е един на седмица (неделя вечер), без аларми;
 * - срок на книга и звънче на проява ([ReminderAlarm]) — както утринното известие: имат собствена аларма, тук е само
 *   проверката дали не е изпусната;
 * - събития — на 12 часа, само ако има уиджет;
 * - проверка за нова версия — веднъж на 24 часа (само APK извън Google Play).
 *
 * Уиджетът се опреснява оттук само ако е добавен на началния екран.
 */
class PeriodicSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val c = (applicationContext as? AppContainerOwner)?.appContainer ?: return Result.success()
        // Дистанционните настройки (най-много веднъж на 12 часа) — и без отваряне на приложението, докато то не „спи“.
        if (!MessagePollPolicy.isDormant(c.clock.now().toEpochMilli(), c.settings.messagePoll().lastOpen)) {
            step("sync.remote") { RemoteSettings.refreshAndApply(applicationContext, c) }
        }
        val settings = c.settings.current()
        val now = c.clock.now().toEpochMilli()
        // Техническа профилактика: сайтът и библиотеката не се питат до края ѝ; без мрежа вървят само местните напомняния.
        if (settings.remote.maintenanceAt(c.clock.now()) != null) {
            step("sync.day-notice") { DayNoticeWork.run(applicationContext, c) }
            step("sync.reminders") { ReminderAlarm.run(applicationContext, c) }
            return Result.success()
        }
        val canNotify = Notifier.canNotify(applicationContext)
        // Нощем нищо не звъни. На отдавна неотваряно приложение системата обикновено пуска задачите само нощем —
        // тогава същата проверка тръгва и сутринта, от алармата ([ReminderAlarm]); денем няма какво да чака.
        c.settings.setMorningSync(canNotify && LoanReminderPlan.isQuiet(c.clock.now(), c.clock.zone()) && StandbyBucket.isRare(applicationContext))
        val widget = WidgetUpdater.hasInstances(applicationContext)
        // „Моята карта“ показва само срока — тя е повод за заемането, но не и за събитията.
        val cardWidget = WidgetUpdater.hasCardInstances(applicationContext)

        // Съобщения — всеки път (общите от сайта — и в MessagePollWorker, адаптивно 1–6 ч.; личните само
        // при влязъл читател). Без force: току-що свалените (до 10 мин.) съобщения от сайта не се теглят отново.
        // Приложението не е отваряно 14 дни — файлът от сайта не се пита (както в MessagePollWorker и
        // според политиката за поверителност); личните съобщения на влезлия читател — да.
        if (settings.notifyMessages && Notifier.canNotify(applicationContext, Channel.MESSAGES, Channel.MESSAGES_IMPORTANT)) {
            val dormant = MessagePollPolicy.isDormant(now, c.settings.messagePoll().lastOpen)
            step("sync.messages") { MessageWorker.refreshAndNotify(applicationContext, c, force = false, includeSite = !dormant) }
        }

        // Новините — на ~1 ч. през деня от MessagePollWorker; тук само ако той не е питал (приложението „спи“).
        if (settings.notifyNews && Notifier.canNotify(applicationContext, Channel.NEWS) && NewsPollPolicy.isAllowed(now, ZoneId.systemDefault())) {
            step("sync.news") { NewsCheck.run(applicationContext, c) { at, last -> last > at || at - last >= SYNC_INTERVAL_MS } }
        }

        val notifyLoans = settings.notifyLoans && canNotify
        if ((notifyLoans || widget || cardWidget) && due(c, STEP_LOANS, now, SYNC_INTERVAL_MS)) {
            step("sync.loans") { if (syncLoans(c, notifyLoans)) c.settings.setLastSyncStep(STEP_LOANS, now) }
        }

        // „Кажи ми, когато е на рафта“ — само ако има такава книга, известията „Отново на рафта“ са включени и
        // приложението не „спи“ (14 дни неотваряно — както съобщенията от сайта). Каталогът — условна заявка (ETag).
        if (settings.notifyLibrary && canNotify && !MessagePollPolicy.isDormant(now, c.settings.messagePoll().lastOpen)) {
            step("sync.want-to-read") { WantToReadAlerts.refreshAndCheck(applicationContext, c) }
        }

        // Седмичен преглед и „Утре: …“ — по желание (изключени по подразбиране), не и ако приложението „спи“.
        if ((settings.weeklyDigest || settings.tomorrowReminder) && canNotify &&
            !MessagePollPolicy.isDormant(now, c.settings.messagePoll().lastOpen)
        ) {
            if (settings.weeklyDigest) step("sync.digest") { WeeklyDigestStep.run(applicationContext, c) }
            if (settings.tomorrowReminder) step("sync.tomorrow") { WeeklyDigestStep.runTomorrow(applicationContext, c) }
        }

        // Празници и имени дни: изпусната аларма (спряно приложение, пестене на батерията) — наваксва се
        // същия ден до 20:00; алармата за следващия ден се поставя наново. Без мрежа.
        step("sync.day-notice") { DayNoticeWork.run(applicationContext, c) }

        // Срок на книга и звънче на проява: пропуснатото за днес се показва, алармата за следващото се поставя наново.
        step("sync.reminders") { ReminderAlarm.run(applicationContext, c) }

        // Членският внос на читалището — през декември, само за член с вход (най-много две напомняния годишно).
        if (settings.notifyMemberDues && canNotify) {
            step("sync.member-dues") { MemberDuesStep.run(applicationContext, c) }
        }

        // Читателската карта изтича — от запазения профил (съобщенията и заеманията по-горе може току-що да са го обновили).
        if (settings.notifyReaderCard && canNotify) {
            step("sync.reader-card") { CardExpiryStep.run(applicationContext, c) }
        }

        // Събитията трябват само на уиджета (кеш до 5 минути — без излишни заявки).
        if (widget && due(c, STEP_EVENTS, now, SYNC_INTERVAL_MS)) {
            step("sync.events") {
                if (c.eventsRepository.events(force = false) is Outcome.Success) c.settings.setLastSyncStep(STEP_EVENTS, now)
            }
        }

        if (c.updater.enabled && settings.autoUpdate && now - c.settings.lastUpdateCheck.first() >= UPDATE_INTERVAL_MS) {
            // Само APK-ът от GitHub (виж SelfUpdate); в Google Play build-а enabled = false.
            step("sync.update") { c.updater.checkInBackground() }
        }

        // Опресняване и при смяна на деня (следващото събитие), но само ако има уиджет.
        if (widget) WidgetUpdater.refresh(applicationContext) else WidgetUpdater.refreshCards(applicationContext)
        c.settings.setLastBackgroundSync(now)
        return Result.success()
    }

    /**
     * Грешка в една стъпка не спира останалите; прекратяването на задачата се зачита.
     * Грешката остава в локалния дневник под етикета [tag].
     */
    private inline fun step(tag: String, block: () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Следващият опит е при следващото пускане.
            Diagnostics.record(tag, e)
        }
    }

    private suspend fun due(c: AppContainer, step: String, now: Long, interval: Long): Boolean {
        val last = c.settings.lastSyncStep(step)
        // Часовникът е върнат назад (last > now) → стъпката се смята за дължима.
        return last > now || now - last >= interval
    }

    /**
     * Заеманията (само при вход и наличен API). Записът в кеша сам пренасрочва
     * локалните напомняния за срок ([LoanReminderScheduler]). При [notify] — известие
     * за ПРОСРОЧЕНА книга, веднъж на заемане: само от свежи данни (кешът може да не знае,
     * че книгата е върната), само през деня и не в ден, в който за нея вече е имало известие.
     * „Наближава срок“ вече идва от напомнянията (2 дни преди и в деня на срока).
     * @return true, ако няма какво да се тегли (без вход) или данните са свежи и всичко е показано;
     *   false и при временно нечетима сесия.
     */
    private suspend fun syncLoans(c: AppContainer, notify: Boolean): Boolean {
        c.authRepository.restore()
        when (c.authRepository.state.value) {
            is AuthState.SignedIn -> Unit
            // Сесията временно не се чете (Keystore) — не е изход: стъпката остава дължима (следващото пускане).
            AuthState.Unavailable -> return false
            else -> return true
        }
        // Без force: ако стъпката „съобщения“ преди секунди е минала през `/v1/me/all`, заеманията
        // вече са свежи в кеша (до 3 мин.) — без втора заявка. Иначе — от мрежата, както досега.
        val synced = (c.libraryRepository.loans(force = false) as? Outcome.Success)?.value ?: return false
        if (synced.fromCache) return false
        // Отговор на заявка за удължаване („удължено до…“ / „отказано“) — нощем изчаква.
        val renewOnTime = RenewOutcomeNotifier.check(applicationContext, c, synced.data)
        if (!notify) return true
        val calc = LoanDueCalculator()
        val now = c.clock.now()
        val today = c.clock.today()
        val already = c.settings.notifiedLoans()
        val current = mutableSetOf<String>()
        var deferred = false
        for (loan in synced.data) {
            if (calc.reminderStatus(loan, today) != DueStatus.OVERDUE) continue
            val dueOn = LoanDueCalculator.parse(loan.dueOn) ?: continue
            val key = "${loan.loanId}:${DueStatus.OVERDUE}"
            if (key in already) {
                current += key
                continue
            }
            // Нощем — не; стъпката остава дължима и се опитва при следващото пускане.
            if (LoanReminderPlan.isQuiet(now)) {
                deferred = true
                continue
            }
            // Днес вече е имало известие за тази книга → утре.
            if (LoanNotificationLog.sentOn(c.settings.loanNotificationLog(), loan.loanId, today)) continue
            current += key
            val id = NotificationIds.overdue(loan.loanId)
            Notifier.show(
                applicationContext, Channel.LOANS, id,
                applicationContext.getString(R.string.notif_overdue), loan.title, "my/loans",
                lockScreenTitle = applicationContext.getString(R.string.notif_public_overdue),
                actions = RenewActionReceiver.actionsFor(applicationContext, c, loan, id),
            )
            c.settings.addLoanNotification(LoanNotificationLog.entry(loan.loanId, dueOn, LoanNotificationLog.OVERDUE, today), today)
        }
        c.settings.setNotifiedLoans(current)
        return !deferred && renewOnTime
    }

    companion object {
        private const val NAME = "periodic-sync"
        internal const val MORNING_NAME = "periodic-sync-morning"
        /** Предишните отделни задачи — отменят се (веднъж за версия), за да не се будят паралелно с тази. */
        private val LEGACY_NAMES = listOf("app-messages", "background-sync", "app-update")

        private const val STEP_LOANS = "loans"
        private const val STEP_EVENTS = "events"
        /** Малко под 12 ч, за да не се пропусне цял 6-часов цикъл заради отклонение в планирането. */
        private const val SYNC_INTERVAL_MS = 11 * 60 * 60 * 1000L
        private const val UPDATE_INTERVAL_MS = 23 * 60 * 60 * 1000L

        /**
         * [update] = true — само веднъж за версия (вж. ChitalishteApp): отмяна на старите задачи и
         * UPDATE, за да минат и вече инсталираните копия на новия период/ограничения, без да се
         * нулира графикът. Иначе — KEEP: задачата се добавя само ако WorkManager я няма.
         */
        fun schedule(context: Context, update: Boolean) {
            val wm = WorkManager.getInstance(context)
            if (update) LEGACY_NAMES.forEach { wm.cancelUniqueWork(it) }
            val request = PeriodicWorkRequestBuilder<PeriodicSyncWorker>(6, TimeUnit.HOURS, 2, TimeUnit.HOURS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).setRequiresBatteryNotLow(true).build())
                .build()
            val policy = if (update) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP
            wm.enqueueUniquePeriodicWork(NAME, policy, request)
        }

        /** Същата проверка сега, веднъж — от сутрешната аларма, за нощем отложеното. */
        fun morning(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                MORNING_NAME, ExistingWorkPolicy.KEEP,
                OneTimeWorkRequestBuilder<PeriodicSyncWorker>()
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    // Бързата задача има собствена квота — обикновената на приложението вече може да е изразходвана.
                    .apply { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST) }
                    .build(),
            )
        }
    }
}
