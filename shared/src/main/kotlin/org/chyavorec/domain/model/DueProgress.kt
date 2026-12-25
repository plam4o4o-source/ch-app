package org.chyavorec.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Колко от срока на заемането е минал (вълна 42): 0 — взета днес, 1 — в деня на срока и след него.
 * Рисува се като вълниста лента в „Моите книги“ и в картата „Днес“; дните ги казват числото и думите до нея.
 */
object DueProgress {
    /**
     * `null` — няма дата на заемане или срок, или срокът е преди заемането (тогава лентата не се
     * рисува). Заето и дължимо в един ден е поне един ден.
     */
    fun elapsed(borrowedOn: LocalDate?, dueOn: LocalDate?, today: LocalDate): Float? {
        if (borrowedOn == null || dueOn == null || dueOn.isBefore(borrowedOn)) return null
        if (!today.isBefore(dueOn)) return 1f
        val period = ChronoUnit.DAYS.between(borrowedOn, dueOn).coerceAtLeast(1)
        return (ChronoUnit.DAYS.between(borrowedOn, today).toFloat() / period).coerceIn(0f, 1f)
    }
}
