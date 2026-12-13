package org.chyavorec.app.ui.screens.site

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.OpenNowBadge
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.LocalThemeStyle
import org.chyavorec.app.ui.theme.paletteDateBadge
import org.chyavorec.core.BulgarianDaysOff
import org.chyavorec.domain.model.OpenInterval
import org.chyavorec.domain.model.OpeningHours
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/**
 * Работното време като таблица (вълна 31): дните на седмицата по редове, читалището и библиотеката
 * една до друга, днешният ред — оцветен. Чиста логика — [rows]; показването — [HoursTableCard].
 */
internal object HoursTable {

    /** Един ден: седмичните часове на двете ([centre], [library]); [today] — днешният; [holiday] — днес е официален почивен ден. */
    data class Day(
        val day: DayOfWeek,
        val centre: List<OpenInterval>,
        val library: List<OpenInterval>,
        val today: Boolean,
        val holiday: Boolean,
    )

    /** Понеделник…неделя; [today] — днешната дата (в официален почивен ден редът ѝ е отбелязан като празник). */
    fun rows(centre: OpeningHours, library: OpeningHours, today: LocalDate): List<Day> {
        val holiday = BulgarianDaysOff.isDayOff(today)
        return DayOfWeek.entries.map { d ->
            val isToday = d == today.dayOfWeek
            Day(d, centre.intervalsOn(d), library.intervalsOn(d), isToday, isToday && holiday)
        }
    }

    /** „08:00–16:30“ (няколко периода — един под друг); празно — почивен ден. */
    fun cell(intervals: List<OpenInterval>): String = intervals.joinToString("\n") { "${clock(it.from)}–${clock(it.until)}" }

    fun clock(t: LocalTime): String =
        if (t == LocalTime.MAX) "24:00" else String.format(java.util.Locale.ROOT, "%02d:%02d", t.hour, t.minute)
}

/**
 * Картата „Работно време“ като таблица (ден — читалище — библиотека). Над колоните — „Отворено до …“
 * на всяка; днешният ред е оцветен и с „ДНЕС“; в официален почивен ден — бележка под таблицата и
 * „празник“ в днешния ред. Ако трите колони не се събират (едър шрифт, тесен екран) — всеки ден е
 * блок от два реда („Читалище 08:00–16:30“). TalkBack чете всеки ден като едно цяло: „Сряда, днес —
 * читалище: от 08:00 до 16:30; библиотека: от 09:00 до 13:00“.
 */
@Composable
internal fun HoursTableCard(centre: OpeningHours, library: OpeningHours, modifier: Modifier = Modifier) {
    val clock = LocalAppContainer.current.clock
    val today = clock.now().atZone(OpeningHours.ZONE).toLocalDate()
    val rows = remember(centre, library, today) { HoursTable.rows(centre, library, today) }
    val dayNames = stringResource(R.string.event_weekdays).split(',').map { n -> n.trim().replaceFirstChar { it.titlecase() } }
    val shortNames = stringResource(R.string.calendar_weekdays).split(',').map { it.trim() }
    val closed = stringResource(R.string.contacts_hours_closed)
    val holidayCell = stringResource(R.string.hours_holiday_cell)
    val centreLabel = stringResource(R.string.contacts_hours_centre)
    val libraryLabel = stringResource(R.string.contacts_hours_library)
    val gold = LocalExtendedColors.current.gold
    AppCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Schedule, null, tint = gold)
                Spacer(Modifier.width(14.dp))
                Text(
                    stringResource(R.string.contacts_hours), style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.semantics { heading() },
                )
            }
            fun text(intervals: List<OpenInterval>, holiday: Boolean) = when {
                holiday -> holidayCell
                intervals.isEmpty() -> closed
                else -> HoursTable.cell(intervals)
            }
            BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 10.dp)) {
                // Мери се с удебеления шрифт на днешния ред — най-широкия от всички.
                val boldStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                val measurer = rememberTextMeasurer()
                val density = LocalDensity.current
                fun width(t: String, style: TextStyle): Dp =
                    with(density) { t.lines().maxOf { measurer.measure(it, style, softWrap = false).size.width }.toDp() }
                val todayMark = stringResource(R.string.hours_today).uppercase()
                val markWidth = width(todayMark, todayMarkStyle()) + TodayMarkExtra
                fun dayWidth(names: List<String>) =
                    rows.maxOf { r -> width(names.getOrNull(r.day.value - 1).orEmpty(), boldStyle) + if (r.today) markWidth else 0.dp }
                // Заглавките на колоните се пренасят по думи („COMMUNITY / CENTRE“) — мери се най-дългата дума.
                val labelWords = (centreLabel + " " + libraryLabel).uppercase().split(' ').filter { it.isNotBlank() }
                val cellWidth = maxOf(
                    rows.flatMap { listOf(text(it.centre, it.holiday), text(it.library, it.holiday)) }.maxOf { width(it, boldStyle) },
                    labelWords.maxOf { width(it, columnLabelStyle()) },
                )
                val room = minOf(maxWidth, TableMaxWidth)
                fun fits(names: List<String>) = dayWidth(names) + cellWidth * 2 + ColumnGap * 2 + RowPadding * 2 <= room
                // Пълните имена на дните; ако не се събират — кратките („Пн“; TalkBack чете пълните);
                // ако и така не — всеки ден е блок.
                val shownNames = when {
                    fits(dayNames) -> dayNames
                    fits(shortNames) -> shortNames
                    else -> null
                }
                val fits = shownNames != null
                val dayWidth = dayWidth(shownNames ?: dayNames)
                Column(Modifier.widthIn(max = TableMaxWidth)) {
                    if (fits) {
                        // Заглавките на колоните: името (в злато, главни) и „Отворено до …“ под него.
                        Row(Modifier.padding(horizontal = RowPadding).padding(bottom = 6.dp)) {
                            Spacer(Modifier.width(dayWidth + ColumnGap))
                            ColumnHead(centreLabel, centre, Modifier.weight(1f))
                            Spacer(Modifier.width(ColumnGap))
                            ColumnHead(libraryLabel, library, Modifier.weight(1f))
                        }
                    } else {
                        ColumnHead(centreLabel, centre, Modifier.padding(horizontal = RowPadding, vertical = 2.dp))
                        ColumnHead(libraryLabel, library, Modifier.padding(horizontal = RowPadding).padding(top = 4.dp, bottom = 6.dp))
                    }
                    rows.forEach { r ->
                        val name = dayNames.getOrNull(r.day.value - 1) ?: r.day.name
                        val shown = shownNames?.getOrNull(r.day.value - 1) ?: name
                        val c = text(r.centre, r.holiday)
                        val l = text(r.library, r.holiday)
                        val spoken = hoursRowDescription(name, r, c, l, closed, holidayCell, centreLabel, libraryLabel)
                        // Затворено и в двете — приглушено (почивните дни не „крещят“ колкото работните).
                        val off = r.holiday || (r.centre.isEmpty() && r.library.isEmpty())
                        HoursRow(shown, c, l, r.today, off, todayMark, fits, dayWidth, centreLabel, libraryLabel,
                            Modifier.clearAndSetSemantics { contentDescription = spoken })
                    }
                    if (rows.any { it.holiday }) HolidayNote(Modifier.padding(top = 10.dp))
                }
            }
        }
    }
}

/** Отстъпът и полетата на „ДНЕС“ до името на деня (освен самия текст). */
private val TodayMarkExtra = 20.dp
private val ColumnGap = 8.dp
private val RowPadding = 6.dp

@Composable
private fun todayMarkStyle(): TextStyle = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.07.em)

/** Заглавките на колоните — малки главни в злато, с по-малка разредка от етикетите (да се събира и на 360 dp). */
@Composable
private fun columnLabelStyle(): TextStyle = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.08.em)
/** На таблет таблицата не се разтяга по цялата карта. */
private val TableMaxWidth = 560.dp

@Composable
private fun ColumnHead(label: String, hours: OpeningHours, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label.uppercase(), style = columnLabelStyle(), color = LocalExtendedColors.current.gold)
        OpenNowBadge(hours, Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun HoursRow(
    day: String, centre: String, library: String, today: Boolean, off: Boolean, todayMark: String,
    columns: Boolean, dayWidth: Dp, centreLabel: String, libraryLabel: String, modifier: Modifier,
) {
    val highlight = if (today) LocalExtendedColors.current.gold.copy(alpha = if (LocalExtendedColors.current.isDark) 0.28f else 0.36f) else androidx.compose.ui.graphics.Color.Transparent
    val base = MaterialTheme.typography.bodyMedium
    val style = if (today) base.copy(fontWeight = FontWeight.Bold) else base
    val color = if (off && !today) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
    val dayStyle = base.copy(fontWeight = if (today) FontWeight.Bold else FontWeight.SemiBold)
    Column(
        modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraSmall).background(highlight)
            .heightIn(min = 40.dp).padding(horizontal = RowPadding, vertical = 9.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        if (columns) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.width(dayWidth), verticalAlignment = Alignment.CenterVertically) {
                    Text(day, style = dayStyle, color = color, maxLines = 1)
                    if (today) TodayMark(todayMark, Modifier.padding(start = 6.dp))
                }
                Spacer(Modifier.width(ColumnGap))
                Text(centre, style = style, color = color, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(ColumnGap))
                Text(library, style = style, color = color, modifier = Modifier.weight(1f))
            }
        } else {
            // Едър шрифт / тесен екран: денят отгоре, под него двата графика с имената им.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(day, style = dayStyle, color = color)
                if (today) TodayMark(todayMark, Modifier.padding(start = 8.dp))
            }
            Text("$centreLabel: $centre", style = style, color = color, modifier = Modifier.padding(top = 2.dp))
            Text("$libraryLabel: $library", style = style, color = color)
        }
    }
}

/** „ДНЕС“ — малка плътна значка (бордо с пергамент, като значката с датата на събитие). */
@Composable
private fun TodayMark(text: String, modifier: Modifier = Modifier) {
    val (badge, onBadge) = paletteDateBadge(LocalThemeStyle.current.palette, LocalExtendedColors.current.isDark)
    Text(
        text, style = todayMarkStyle(),
        color = onBadge, maxLines = 1,
        modifier = modifier.clip(RoundedCornerShape(50)).background(badge).padding(horizontal = 6.dp, vertical = 1.dp),
    )
}

/** Днес е официален почивен ден — читалището и библиотеката не работят (каквото и да пише за деня). */
@Composable
private fun HolidayNote(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(horizontal = RowPadding), verticalAlignment = Alignment.Top) {
        Icon(Icons.Outlined.EventBusy, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 1.dp).size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.hours_holiday_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** Какво чете TalkBack за деня: „Сряда, днес — читалище: от 08:00 до 16:30; библиотека: почивен ден“. */
@Composable
private fun hoursRowDescription(
    name: String, r: HoursTable.Day, centre: String, library: String, closed: String, holiday: String,
    centreLabel: String, libraryLabel: String,
): String {
    val res = LocalResources.current
    fun spoken(intervals: List<OpenInterval>, shown: String) = when {
        r.holiday -> holiday
        intervals.isEmpty() -> closed
        else -> intervals.joinToString(", ") { res.getString(R.string.hours_range_cd, HoursTable.clock(it.from), HoursTable.clock(it.until)) }
    }
    val day = if (r.today) stringResource(R.string.hours_today_day_cd, name) else name
    return stringResource(
        R.string.hours_row_cd, day,
        centreLabel.lowercase(), spoken(r.centre, centre),
        libraryLabel.lowercase(), spoken(r.library, library),
    )
}
