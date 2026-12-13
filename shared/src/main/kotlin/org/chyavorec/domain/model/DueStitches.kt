package org.chyavorec.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Срокът на заемането като ред бодове („шев на срока“ в „Моите книги“): по един бод на ден от
 * заемането до срока, изминалите — запълнени; при просрочие след срока идват още бодове (по един
 * на ден закъснение). При дълъг срок бодовете не стават по-ситни от [maxStitches] на реда — тогава
 * един бод е няколко дни ([daysPerStitch]); закъснението заема най-много четвърт от реда (числото
 * „+N дни“ до него казва колко точно).
 *
 * [total] — бодовете за срока; [done] — от тях изминалите; [overdue] — бодовете след срока.
 */
data class DueStitches(val total: Int, val done: Int, val overdue: Int, val daysPerStitch: Int) {

    /** Срокът е изтекъл (има бодове след него). */
    val isOverdue: Boolean get() = overdue > 0

    companion object {
        /** Най-много бодове на реда (седем седмици по един ден). */
        const val MAX = 49

        /** Най-малко място на реда — и тесен ред има поне толкова бодове. */
        private const val MIN = 4

        /**
         * `null` — няма дата на заемане или срок, или срокът е преди заемането (тогава редът
         * не се рисува — остават числото и думите). [maxStitches] — колкото се събират на ширината.
         */
        fun of(borrowedOn: LocalDate?, dueOn: LocalDate?, today: LocalDate, maxStitches: Int = MAX): DueStitches? {
            if (borrowedOn == null || dueOn == null || dueOn.isBefore(borrowedOn)) return null
            val max = maxStitches.coerceIn(MIN, MAX)
            // Заето и върнато в същия ден е поне един ден.
            val period = ChronoUnit.DAYS.between(borrowedOn, dueOn).coerceAtLeast(1)
            val late = ChronoUnit.DAYS.between(dueOn, today).coerceAtLeast(0)
            // Закъснението — до четвърт от реда (колкото дни е, ако са по-малко); останалото е за срока.
            val lateRoom = late.coerceAtMost((max / 4).toLong()).toInt()
            val perStitch = ceilDiv(period, (max - lateRoom).toLong())
            val total = ceilDiv(period, perStitch).toInt()
            val elapsed = ChronoUnit.DAYS.between(borrowedOn, today).coerceIn(0, period)
            // Бодът е запълнен, щом всичките му дни са минали; в деня на срока — целият ред.
            val done = if (!today.isBefore(dueOn)) total else (elapsed / perStitch).toInt()
            val overdue = ceilDiv(late, perStitch).coerceAtMost(lateRoom.toLong()).toInt()
            return DueStitches(total, done, overdue, perStitch.toInt())
        }

        /** Деление с закръгляне нагоре (Math.ceilDiv е от Java 18 — Android 8 го няма). */
        private fun ceilDiv(a: Long, b: Long): Long = (a + b - 1) / b
    }
}
