package org.chyavorec.domain.model

import java.time.LocalDate

/**
 * Картата „Днес“ в „Моето“: какво има значение за читателя днес — просрочени книги, наближаващ
 * срок или спокойното „Всичко е наред“. Изчислява се от заеманията ([LoanSummary]) — без мрежа.
 * Готовите за вземане запазени книги не са тук: сървърът не казва кога заявката е готова.
 */
sealed interface ReaderToday {
    /** Няма заети книги. */
    data object NoLoans : ReaderToday

    /**
     * Нищо не гори: най-близкият срок е след повече от [LoanDueCalculator] дни ([next]) или
     * сървърът не е дал срок за нито една от [total] книги ([next] = `null`).
     */
    data class Calm(val next: LoanSummary.NextDue?, val total: Int) : ReaderToday

    /** Най-близкият срок наближава (до 3 дни, и в деня на срока). */
    data class DueSoon(val next: LoanSummary.NextDue) : ReaderToday

    /** Поне една книга е просрочена ([LoanSummary.Overdue.first] — най-отдавна просрочената). */
    data class Overdue(val summary: LoanSummary.Overdue) : ReaderToday

    /** Книгата, за която е спешно: най-отдавна просрочената или тази с наближаващия срок. */
    val urgent: Loan?
        get() = when (this) {
            is Overdue -> summary.first
            is DueSoon -> next.loan
            else -> null
        }

    companion object {
        /** `null` — заеманията още не са известни (картата не се показва, вместо да лъже „Всичко е наред“). */
        fun of(loans: List<Loan>?, today: LocalDate, calc: LoanDueCalculator = LoanDueCalculator()): ReaderToday? {
            if (loans == null) return null
            return when (val s = LoanSummary.of(loans, today, calc)) {
                null -> NoLoans
                is LoanSummary.Overdue -> Overdue(s)
                is LoanSummary.NextDue -> if (s.status == DueStatus.PLENTY_OF_TIME) Calm(s, s.total) else DueSoon(s)
                is LoanSummary.NoDueDate -> Calm(null, s.total)
            }
        }

        /**
         * Книгата за бутона „Удължи“ на картата: спешната ([urgent]), ако сървърът приема удължаване
         * ([serverRenews]), данните са пресни (не [stale] — книгата може вече да е върната) и тя може
         * да се удължи онлайн, без вече заявено удължаване. Иначе `null` — бутон няма.
         */
        fun renewTarget(today: ReaderToday?, serverRenews: Boolean, stale: Boolean): Loan? {
            if (!serverRenews || stale) return null
            return today?.urgent?.takeIf { it.canRenew && !it.renewPending }
        }
    }
}
