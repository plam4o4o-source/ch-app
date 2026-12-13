package org.chyavorec.app.ui.screens.events

import android.content.Context
import org.chyavorec.app.R
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.BulgarianDates
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventCalendar
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * Датата на проява като текст — както я пише сайтът: „20 декември 2026“, „18–23 декември
 * 2026“, „30 ноември – 2 декември 2026“; без обявен ден — само месецът („декември 2026“).
 * На английски: „December 18–23, 2026“, „December 2026“.
 */
object EventDates {
    /** Пълният текст на датата или `null` — проявата е без дата и месец. */
    fun label(context: Context, e: Event): String? {
        val start = EventCalendar.start(e)
        if (start == null) return EventCalendar.yearMonth(e)?.let { monthYear(context, it) }
        val end = EventCalendar.end(e)!!
        if (!end.isAfter(start)) return Formatters.date(context, start)
        val bg = Formatters.isBulgarian(context)
        return when {
            start.year != end.year -> Formatters.date(context, start) + " – " + Formatters.date(context, end)
            start.monthValue == end.monthValue ->
                if (bg) "${start.dayOfMonth}–${end.dayOfMonth} ${BulgarianDates.monthName(start.monthValue)} ${start.year}"
                else "${monthName(context, start.monthValue)} ${start.dayOfMonth}–${end.dayOfMonth}, ${start.year}"
            bg -> "${start.dayOfMonth} ${BulgarianDates.monthName(start.monthValue)} – " +
                "${end.dayOfMonth} ${BulgarianDates.monthName(end.monthValue)} ${end.year}"
            else -> start.format(DateTimeFormatter.ofPattern("MMMM d", Locale.ENGLISH)) + " – " +
                end.format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH))
        }
    }

    /** Датата и часът на един ред („20 декември 2026, 18:30“) — за уиджета и споделянето. */
    fun labelWithTime(context: Context, e: Event, separator: String): String? =
        listOfNotNull(label(context, e), e.time?.takeIf { it.isNotBlank() }).joinToString(separator).ifBlank { null }

    /** Месецът и годината: „декември 2026“ / „December 2026“. */
    fun monthYear(context: Context, ym: YearMonth): String = monthName(context, ym.monthValue) + " " + ym.year

    /** Редът за проява без обявен ден: „декември 2026 — без точен ден“. */
    fun undatedLine(context: Context, e: Event): String? =
        EventCalendar.yearMonth(e)?.let { context.getString(R.string.event_month_only, monthYear(context, it)) }

    /** Числата в значката: „20“ или „18–23“ (период в един месец); `null` — без ден. */
    fun badgeDays(e: Event): String? {
        val start = EventCalendar.start(e) ?: return null
        val end = EventCalendar.end(e)!!
        return if (end.isAfter(start) && end.monthValue == start.monthValue && end.year == start.year) {
            "${start.dayOfMonth}–${end.dayOfMonth}"
        } else start.dayOfMonth.toString()
    }

    /** Месецът в значката („ДЕК“): на началото, а без ден — на месеца на проявата. */
    fun badgeMonth(context: Context, e: Event): String? {
        val day: LocalDate = EventCalendar.start(e) ?: EventCalendar.yearMonth(e)?.atDay(1) ?: return null
        return Formatters.monthShort(context, day)
    }

    private fun monthName(context: Context, month: Int): String =
        if (Formatters.isBulgarian(context)) BulgarianDates.monthName(month)
        else java.time.Month.of(month).getDisplayName(TextStyle.FULL_STANDALONE, Locale.ENGLISH)
}
