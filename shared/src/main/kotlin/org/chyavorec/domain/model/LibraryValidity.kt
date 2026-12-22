package org.chyavorec.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Валидността на читателската карта с едно изречение (етикетът под нея в „Моето“): валидна,
 * изтича скоро, изтекла или спряна от библиотеката — от статуса на сървъра и реалната дата.
 */
sealed interface LibraryValidity {
    /** Валидна; [until] — до кога (`null` — библиотеката не е казала дата). */
    data class Valid(val until: LocalDate?) : LibraryValidity

    /** Валидна, но изтича до [WARN_DAYS] дни; [daysLeft] = 0 — днес е последният ден. */
    data class Expiring(val until: LocalDate, val daysLeft: Int) : LibraryValidity

    /** Изтекла; [on] — последният ден, в който е била валидна (`null` — не е известен). */
    data class Expired(val on: LocalDate?) : LibraryValidity

    /** Спряна от библиотеката — каквато и да е датата. */
    data object Suspended : LibraryValidity

    /** Без данни (картата е въведена ръчно, профилът още се зарежда). */
    data object Unknown : LibraryValidity

    companion object {
        /** От толкова дни преди края етикетът предупреждава. */
        const val WARN_DAYS = 30

        /**
         * „Спряна“ и „изтекла“ от сървъра са над датата; иначе решава датата — „активна“ от
         * стари данни не остава зелена след края. Липсваща или нечетима дата — само по статуса.
         */
        fun of(status: MembershipStatus?, validUntil: String?, today: LocalDate): LibraryValidity {
            if (status == MembershipStatus.SUSPENDED) return Suspended
            val until = LoanDueCalculator.parse(validUntil)
            val daysLeft = until?.let { ChronoUnit.DAYS.between(today, it) }
            return when {
                until == null || daysLeft == null -> when (status) {
                    MembershipStatus.ACTIVE -> Valid(null)
                    MembershipStatus.EXPIRED -> Expired(null)
                    else -> Unknown
                }
                daysLeft < 0 -> Expired(until)
                // Сървърът казва „изтекла“, а датата е напред — без датата, която си противоречи.
                status == MembershipStatus.EXPIRED -> Expired(null)
                daysLeft <= WARN_DAYS -> Expiring(until, daysLeft.toInt())
                else -> Valid(until)
            }
        }
    }
}
