package org.chyavorec.app.notifications

import android.content.Context
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.core.Outcome
import org.chyavorec.data.members.DuesReminder
import org.chyavorec.domain.model.LoanReminderPlan

/**
 * Напомнянето за членския внос на читалището — стъпка на фоновата задача ([PeriodicSyncWorker]).
 * Срокът за година Г е 31.12.Г: от 1 декември, ако вносът за годината не е платен — едно известие,
 * и още едно от 20 декември, ако пак не е ([DuesReminder]). Най-много две на година за член.
 *
 * Само за член с вход, при включена настройка и разрешени известия; не нощем (опитва се при
 * следващото пускане). Мостът се пита само ако днес изобщо може да се дължи напомняне и вносът за
 * годината не е вече видян платен; напомняне идва само от свежи данни (кешът може да не знае, че
 * вносът вече е платен).
 */
object MemberDuesStep {
    suspend fun run(context: Context, c: AppContainer) {
        val today = c.clock.today()
        val step = DuesReminder.stepFor(today)
        if (step == 0) return
        if (LoanReminderPlan.isQuiet(c.clock.now(), c.clock.zone())) return
        val repo = c.memberCardRepository
        val member = repo.ensureLoaded()?.memberNumber ?: return
        val sent = c.settings.memberDuesReminded(today.year, member)
        if (sent >= step) return
        // Вече е видян платен за годината — мостът не се пита отново до края ѝ.
        if (repo.duesSettled(today.year)) return
        val dues = (repo.dues() as? Outcome.Success)?.value ?: return
        val due = DuesReminder.due(dues, today, sent) ?: return
        // Първо се записва, после се показва: рестарт по средата не повтаря известието.
        c.settings.setMemberDuesReminded(today.year, member, due)
        Notifier.show(
            context, Channel.MEMBER_DUES, NotificationIds.MEMBER_DUES,
            context.getString(R.string.notif_member_dues_title, dues.year),
            context.getString(if (due >= 2) R.string.notif_member_dues_text_last else R.string.notif_member_dues_text),
            DeepLinks.MEMBER_DUES,
            // Членството е лично — на заключен екран само общ текст (при скриване на чувствителното).
            sensitive = true,
            // Не е от читателския вход: изходът от библиотеката не го маха (махат го изходът от картата).
            readerData = false,
            lockScreenTitle = context.getString(R.string.notif_public_member),
            category = androidx.core.app.NotificationCompat.CATEGORY_REMINDER,
            silent = ReminderAlarm.isNight(c.clock.now()),
        )
    }
}
