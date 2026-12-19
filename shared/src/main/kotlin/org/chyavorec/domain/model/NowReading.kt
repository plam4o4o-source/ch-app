package org.chyavorec.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/**
 * Рафтът „Сега чета“ в „Моето“: заетите книги като корици в ред, с лентичка „остават N дни“ /
 * „просрочена“ и „пръстен на срока“ около всяка корица. Изчислява се само от кешираните
 * заемания (без мрежа).
 */
object NowReading {
    /**
     * Обичайният срок на заемане (дни) — само когато сървърът не е върнал дата на заемане и
     * пръстенът няма от какво да разбере колко дълъг е бил срокът.
     */
    const val FALLBACK_PERIOD_DAYS = 30L

    /**
     * Една книга на рафта. [dueOn]/[daysLeft]/[status] — `null`, ако сървърът не е върнал срок
     * (тогава няма лентичка и пръстенът е празен). [ring] — колко от пръстена е запълнено (0..1).
     */
    data class Book(
        val loan: Loan,
        val dueOn: LocalDate?,
        val daysLeft: Long?,
        val status: DueStatus?,
        val ring: Float,
    ) {
        val isOverdue: Boolean get() = status == DueStatus.OVERDUE
    }

    /**
     * Книгите на рафта: първо просрочените (най-отдавна просрочената най-напред), после по
     * срок, без срок — най-накрая; при равен срок — по заглавие (редът да не „скача“).
     * Празен списък — няма вход или заети книги (тогава рафтът не се показва).
     */
    fun shelf(loans: List<Loan>?, today: LocalDate, calc: LoanDueCalculator = LoanDueCalculator()): List<Book> =
        loans.orEmpty().map { loan ->
            val due = LoanDueCalculator.parse(loan.dueOn)
            Book(
                loan = loan,
                dueOn = due,
                daysLeft = due?.let { calc.daysLeft(it, today) },
                status = due?.let { calc.status(it, today) },
                ring = ringFraction(LoanDueCalculator.parse(loan.borrowedOn), due, today),
            )
        }.sortedWith(compareBy<Book, LocalDate?>(nullsLast()) { it.dueOn }.thenBy { it.loan.title }.thenBy { it.loan.loanId })

    /**
     * Колко от пръстена на срока е запълнено: оставащите дни спрямо целия срок (1 — току-що
     * взета, 0 — днес е срокът). Просрочена — целият пръстен (в цвета за грешка). Без срок —
     * 0; без дата на заемане (или с дата след срока) — спрямо [FALLBACK_PERIOD_DAYS].
     */
    fun ringFraction(borrowedOn: LocalDate?, dueOn: LocalDate?, today: LocalDate): Float {
        if (dueOn == null) return 0f
        val left = ChronoUnit.DAYS.between(today, dueOn)
        if (left < 0) return 1f
        val period = borrowedOn?.takeIf { !it.isAfter(dueOn) }
            ?.let { ChronoUnit.DAYS.between(it, dueOn).coerceAtLeast(1) }
            ?: FALLBACK_PERIOD_DAYS
        return (left.toFloat() / period).coerceIn(0f, 1f)
    }
}

/**
 * „Една година назад“: книгата, взета около същата дата преди година (± [WINDOW_DAYS] дни), от
 * историята на четенето — за картичката „Преди година четеше…“ в „Моето“.
 */
object OneYearAgo {
    /** Колко дни преди и след „днес преди година“ се търси. */
    const val WINDOW_DAYS = 15L

    /** [item] — най-близката до датата книга; [more] — колко други са взети в същия прозорец. */
    data class Pick(val item: HistoryItem, val borrowedOn: LocalDate, val more: Int)

    /**
     * `null` — в прозореца няма книга (тогава картичката не се показва). Най-близката до
     * „днес преди година“ печели; при равно разстояние — по-ранната, после по заглавие. Една
     * книга, заемана два пъти в прозореца, се брои веднъж.
     */
    fun pick(history: List<HistoryItem>?, today: LocalDate, windowDays: Long = WINDOW_DAYS): Pick? {
        if (history.isNullOrEmpty()) return null
        // 29 февруари → 28 февруари на миналата година.
        val target = today.minusYears(1)
        val inWindow = history.mapNotNull { h ->
            LoanDueCalculator.parse(h.dateOut)?.let { d -> h to d }
        }.filter { (_, d) -> abs(ChronoUnit.DAYS.between(target, d)) <= windowDays }
        if (inWindow.isEmpty()) return null
        val sorted = inWindow.sortedWith(
            compareBy<Pair<HistoryItem, LocalDate>> { abs(ChronoUnit.DAYS.between(target, it.second)) }
                .thenBy { it.second }
                .thenBy { it.first.title }
                .thenBy { it.first.loanId },
        )
        val (best, date) = sorted.first()
        val distinct = sorted.map { bookKey(it.first) }.distinct().size
        return Pick(best, date, distinct - 1)
    }

    /** Една и съща книга — по инвентарен номер, иначе по заглавие и автор. */
    private fun bookKey(h: HistoryItem): String = h.inv?.let { "#$it" } ?: (h.title.trim().lowercase() + "|" + h.author.trim().lowercase())
}
