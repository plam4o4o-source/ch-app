package org.chyavorec.app.notifications

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.util.Formatters
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.CardExpiryReminder
import org.chyavorec.domain.model.LoanReminderPlan
import org.chyavorec.domain.model.Membership
import java.time.Instant

/**
 * Напомнянето, че читателската карта изтича — стъпка на фоновата задача ([PeriodicSyncWorker]): веднъж от
 * 30 и веднъж от 7 дни преди „Валидна до“ ([CardExpiryReminder]). Само за влязъл читател и само от вече
 * запазените на телефона данни — без заявка. Докосването отваря „Членство в библиотеката“, където
 * пише как се подновява.
 */
object CardExpiryStep {
    suspend fun run(context: Context, c: AppContainer) {
        val now = c.clock.now()
        if (LoanReminderPlan.isQuiet(now)) return
        c.authRepository.restore()
        // Временно нечетимата сесия не е вход — следващото пускане пита пак.
        if (c.authRepository.state.value !is AuthState.SignedIn) return
        val (membership, syncedAt) = latest(c) ?: return
        val sent = c.settings.cardExpiryReminded()
        // Подновена междувременно (или спряна) — показаното вече не е вярно.
        if (sent != null && CardExpiryReminder.isOutdated(membership, c.clock.today(), sent)) {
            NotificationManagerCompat.from(context).cancel(NotificationIds.READER_CARD)
        }
        val due = CardExpiryReminder.due(membership, syncedAt, now, sent) ?: return
        // Първо се записва, после се показва: рестарт по средата не повтаря известието.
        c.settings.setCardExpiryReminded(due.sent)
        val until = Formatters.shortDate(context, due.until)
        val asOf = due.asOf?.let { Formatters.shortDate(context, it) }
        // Само дати, без „след N дни“ — известието може да стои в лентата; след последния ден се маха само.
        val end = due.until.plusDays(1).atStartOfDay(LoanReminderPlan.ZONE).toInstant()
        Notifier.show(
            context, Channel.READER_CARD, NotificationIds.READER_CARD,
            context.getString(if (asOf == null) R.string.notif_reader_card_title else R.string.notif_reader_card_check_title),
            if (asOf == null) context.getString(R.string.notif_reader_card_text, until) else context.getString(R.string.notif_reader_card_check_text, asOf, until),
            DeepLinks.MEMBERSHIP,
            // Лично: общ текст на заключен екран, маха се при изход.
            sensitive = true,
            lockScreenTitle = context.getString(R.string.notif_public_reader_card),
            category = NotificationCompat.CATEGORY_REMINDER,
            timeoutAfter = (end.toEpochMilli() - now.toEpochMilli()).coerceAtLeast(1),
            silent = ReminderAlarm.isNight(now),
        )
    }

    /** Членството от профила (както етикетът в „Моето“) или отделно запазеното, ако то е по-ново. */
    private suspend fun latest(c: AppContainer): Pair<Membership, Instant>? {
        val fromProfile = c.profileRepository.cachedProfile()?.let { p -> p.data.membership?.let { it to p.syncedAt } }
        val own = c.membershipRepository.cached()?.let { it.data to it.syncedAt }
        return listOfNotNull(fromProfile, own).maxByOrNull { it.second }
    }
}
