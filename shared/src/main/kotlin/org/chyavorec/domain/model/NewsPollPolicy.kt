package org.chyavorec.domain.model

import java.time.Instant
import java.time.ZoneId

/**
 * Колко често фоновата проверка пита сайта за нова новина — чисти изчисления, без Android.
 *
 * - на [INTERVAL_MILLIS] през деня; непроменен news.json е отговор 304 без тяло (условна заявка);
 * - в тихите часове ([LoanReminderPlan.isQuiet], по часа на телефона) не се пита и не се известява:
 *   новина от вечерта идва сутринта;
 * - приложението не е отваряно 14 дни ([MessagePollPolicy.isDormant]) → честата проверка спира и
 *   остава само рядката (на ~12 ч.) от общата фонова задача.
 */
object NewsPollPolicy {
    const val INTERVAL_MILLIS = MessagePollPolicy.BASE_MILLIS

    /** Дали е време за проверка. Без предишна или с върнат назад часовник — да. */
    fun isDue(nowMillis: Long, lastPollMillis: Long, interval: Long = INTERVAL_MILLIS): Boolean =
        MessagePollPolicy.isDue(nowMillis, lastPollMillis, interval, base = interval)

    /** Може ли да се пита (и известява) сега: извън тихите часове по [zone]. */
    fun isAllowed(nowMillis: Long, zone: ZoneId): Boolean = !LoanReminderPlan.isQuiet(Instant.ofEpochMilli(nowMillis), zone)

    /**
     * След колко ms да тръгне следващата проверка, или `null` — да не се планира (изключени/забранени
     * известия, „заспало“ приложение). Момент в тихите часове се отлага за края им.
     * [minDelayMillis] — най-малко толкова (след неуспешна проверка).
     */
    fun nextRunDelay(
        enabled: Boolean,
        nowMillis: Long,
        lastOpenMillis: Long,
        lastPollMillis: Long,
        zone: ZoneId,
        minDelayMillis: Long = 0,
        interval: Long = INTERVAL_MILLIS,
    ): Long? {
        val wait = MessagePollPolicy.nextRunDelay(enabled, nowMillis, lastOpenMillis, lastPollMillis, interval, minDelayMillis, base = interval)
            ?: return null
        val at = Instant.ofEpochMilli(nowMillis + wait)
        if (!LoanReminderPlan.isQuiet(at, zone)) return wait
        val local = at.atZone(zone)
        val day = if (local.toLocalTime() >= LoanReminderPlan.QUIET_FROM) local.toLocalDate().plusDays(1) else local.toLocalDate()
        return day.atTime(LoanReminderPlan.QUIET_UNTIL).atZone(zone).toInstant().toEpochMilli() - nowMillis
    }
}
