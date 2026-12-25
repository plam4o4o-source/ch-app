package org.chyavorec.domain.model

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Напомнянето, че читателската карта изтича: веднъж от [FIRST_DAYS] и веднъж от [LAST_DAYS] дни преди
 * „Валидна до“ ([LibraryValidity]) — чисто изчисление, без Android и без мрежа.
 *
 * Не е насрочена задача, а въпрос „дължи ли се сега“ към последно запазените данни: така смяната на датата
 * (подновена карта) сама пренарежда всичко, а изпуснат ден се наваксва.
 */
object CardExpiryReminder {
    /** Както предупреждението под картата в „Моето“. */
    const val FIRST_DAYS = LibraryValidity.WARN_DAYS
    const val LAST_DAYS = 7

    /**
     * По-стари данни не напомнят: картата може вече да е подновена. При следващото обновяване
     * (отваряне на приложението, фоновата задача) напомнянето идва по верните.
     */
    val MAX_AGE: Duration = Duration.ofDays(14)

    /** Последното показано напомняне: за коя дата и на колко дни преди нея ([FIRST_DAYS] или [LAST_DAYS]). */
    data class Sent(val until: LocalDate, val threshold: Int) {
        fun encode() = "$until:$threshold"

        companion object {
            fun decode(text: String?): Sent? {
                val parts = text?.split(':')?.takeIf { it.size == 2 } ?: return null
                return Sent(LoanDueCalculator.parse(parts[0]) ?: return null, parts[1].toIntOrNull() ?: return null)
            }
        }
    }

    data class Due(val until: LocalDate, val threshold: Int, /** Данните са от този ден, ако не е днес или вчера — казва се в текста. */ val asOf: LocalDate?) {
        val sent: Sent get() = Sent(until, threshold)
    }

    /**
     * Какво се дължи към [now] или `null`: спряна, изтекла, неизвестна или без дата карта, далечна
     * дата, вече показано, тихите часове ([LoanReminderPlan.isQuiet]) или стари данни ([syncedAt]).
     */
    fun due(membership: Membership?, syncedAt: Instant, now: Instant, sent: Sent?, zone: ZoneId = LoanReminderPlan.ZONE): Due? {
        if (LoanReminderPlan.isQuiet(now, zone)) return null
        val age = Duration.between(syncedAt, now)
        if (age.isNegative || age > MAX_AGE) return null
        val today = now.atZone(zone).toLocalDate()
        val validity = LibraryValidity.of(membership?.status, membership?.validUntil, today) as? LibraryValidity.Expiring ?: return null
        val threshold = if (validity.daysLeft <= LAST_DAYS) LAST_DAYS else FIRST_DAYS
        if (sent != null && sent.until == validity.until && sent.threshold <= threshold) return null
        val synced = syncedAt.atZone(zone).toLocalDate()
        return Due(validity.until, threshold, synced.takeIf { it.isBefore(today.minusDays(1)) })
    }

    /** Показаното вече не важи: картата е подновена (друга дата), спряна или изтекла — известието се маха. */
    fun isOutdated(membership: Membership?, today: LocalDate, sent: Sent): Boolean =
        (LibraryValidity.of(membership?.status, membership?.validUntil, today) as? LibraryValidity.Expiring)?.until != sent.until
}
