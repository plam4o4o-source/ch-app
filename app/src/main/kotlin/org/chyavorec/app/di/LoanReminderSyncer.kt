package org.chyavorec.app.di

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.chyavorec.app.data.local.SettingsStore
import org.chyavorec.app.notifications.LoanReminderScheduler
import org.chyavorec.app.notifications.ReminderAlarm
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.logFailure
import org.chyavorec.data.repository.AuthRepository
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.LoanReminderPlan
import org.chyavorec.domain.model.LoanReminderSync
import org.chyavorec.domain.model.LoanReminderTimes

/** Напомнянията за срок следват заеманията в кеша, включените известия и входа на читателя. */
internal class LoanReminderSyncer(private val context: Context, private val c: AppContainer, private val storedLoans: StateFlow<List<Loan>?>) {
    /**
     * Напомнянията за срок на заемане — едно място, едно след друго (без надпревара
     * между стар и нов списък): при всеки запис на заеманията в кеша (екраните и фоновата
     * задача), при старт (от кеша) и при включване на известията — пренасрочване;
     * при изход или изключени известия за срокове — отмяна на всички.
     *
     * Пренасрочва се САМО разликата спрямо запомнения план ([LoanReminderSync]): при
     * непроменени заемания (обикновеният старт на процеса, вкл. всяко фоново събуждане)
     * нищо не се пипа — освен веднъж след обновяване на приложението (планът е от друга
     * версия: [SettingsStore.loanReminderPlanVersion]). Докато върви напомняне (LoanReminderWorker) — изчакване: неговото
     * restore()/опресняване не бива да подменя (REPLACE) самото него.
     * Тръгва веднъж, със създаването на [AppContainer.authRepository] ([ReaderSessionWatcher]).
     */
    fun watch(auth: AuthRepository) {
        c.appScope.launch {
            val signedIn = auth.state.map {
                when (it) {
                    is AuthState.SignedIn -> true
                    AuthState.SignedOut -> false
                    // Неизвестно или временно нечетима сесия — напомнянията остават.
                    AuthState.Unknown, AuthState.Unavailable -> null
                }
            }.distinctUntilChanged()
            val enabled = c.settings.settings.map { it.notifyLoans }.distinctUntilChanged()
            // collectLatest: по-нов списък отменя още чакащото прилагане на стария.
            combine(storedLoans, enabled, signedIn) { loans, on, inside -> Triple(loans, on, inside) }.collectLatest { (loans, on, inside) ->
                try {
                    sync(loans, on, inside)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Следващата промяна (или старт) опитва отново — планът не е записан.
                    Diagnostics.record("loans.reminders", e)
                }
            }
        }
    }

    private suspend fun sync(loans: List<Loan>?, on: Boolean, inside: Boolean?) {
        when {
            // Сесията още не е проверена — нищо не се променя.
            inside == null -> Unit
            !on || !inside -> {
                // Празен план = нищо не е планирано; отмяна само ако може да има нещо.
                if (c.settings.loanReminderPlan()?.isEmpty() != true) apply(emptySet(), emptySet()) { c.loanReminders.cancelAll() }
            }
            else -> {
                val list = loans ?: c.libraryRepository.cachedLoans()?.data ?: return
                LoanReminderScheduler.awaitIdle()
                val previous = c.settings.loanReminderPlan()
                // Работното време на библиотеката мени часа само при необичайни часове (виж LoanReminderPlan.remindTime).
                val hours = c.libraryHours()
                val hoursKey = LoanReminderPlan.hoursKey(hours)
                val diff = LoanReminderSync.diff(previous, list, hoursKey)
                // След обновяване — всички наново: вече поставените задачи пазят настройките на
                // старата версия (напр. паузата между опитите). Без двойни известия: вече
                // показаното пази дневникът (LoanReminderWorker), вървящото — awaitIdle().
                val sameVersion = c.settings.loanReminderPlanVersion() == c.config.versionCode
                val changes = if (sameVersion) diff else diff.copy(schedule = list.distinctBy { it.loanId })
                if (sameVersion && changes.isEmpty && previous != null) return
                apply(LoanReminderSync.entries(list, hoursKey), LoanReminderTimes.of(list, c.clock.now(), hours)) { c.loanReminders.applyChanges(changes, hours) }
            }
        }
    }

    /**
     * Задачите, планът и алармата се сменят заедно. По-нов списък, дошъл веднага след записа, иначе би прекъснал стъпката
     * преди алармата, а следващата вижда новия план и няма какво да прави — алармата остава за стария срок или след изход.
     */
    private suspend fun apply(plan: Set<String>, times: Set<String>, tasks: () -> Unit) = withContext(NonCancellable) {
        tasks()
        c.settings.setLoanReminderPlan(plan, c.config.versionCode, times)
        planAlarm()
    }

    /** Напомнянията са се променили — алармата се мести към най-близкото. Отделно: прекъсната промяна не я отменя. */
    fun planAlarm() {
        c.appScope.launch { runCatching { ReminderAlarm.plan(context, c) }.logFailure("reminder.plan") }
    }
}
