package org.chyavorec.app.ui.components

import android.content.res.Resources
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import kotlinx.coroutines.delay
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.domain.model.OpenStatus
import org.chyavorec.domain.model.OpeningHours
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * „Отворено до 16:30“ / „Затваря скоро — до 16:30“ / „Затворено · отваря утре в 08:00“ —
 * тих ред с цветна точка. Без работно време ([hours] `null` или [OpenStatus.Unknown]) — нищо.
 * [hours] — на читалището ([rememberCentreHours]) или на библиотеката ([rememberLibraryHours]).
 *
 * Не тиктака всеки кадър: надписът се преизчислява в следващия момент на промяна
 * ([OpeningHours.nextChange]) и само докато екранът е видим (при връщане — веднага).
 * TalkBack го чете като обикновен текст (точката е украса).
 */
@Composable
fun OpenNowBadge(hours: OpeningHours?, modifier: Modifier = Modifier) {
    if (hours == null) return
    val now = rememberStatusNow(listOf(hours))
    val zoned = now.atZone(OpeningHours.ZONE)
    val status = remember(hours, now) { hours.status(zoned) }
    if (status == OpenStatus.Unknown) return
    // LocalResources — при смяна на езика надписът се преизчислява.
    val res = LocalResources.current
    val today = zoned.toLocalDate()
    val text = remember(status, today, res) { openNowText(res, status, today) } ?: return
    val short = remember(status, today, res) { openNowShortText(res, status, today) }
    StatusRow(status, text, short, modifier)
}

/**
 * „Отворено сега“ на „Начало“: за ЧИТАЛИЩЕТО ([centre]) и с името му („Читалище · Отворено до
 * 16:30“), а когато библиотеката ([library]) е с други часове — кратко за нея: „· библиотеката до
 * 12:00“ (отворена, затваря по-рано) или „· библиотеката е затворена“ (читалището още работи).
 * Точката е за читалището. Без работно време на читалището — нищо.
 */
@Composable
fun CentreOpenNowBadge(centre: OpeningHours?, library: OpeningHours?, modifier: Modifier = Modifier) {
    if (centre == null) return
    val now = rememberStatusNow(listOfNotNull(centre, library))
    val zoned = now.atZone(OpeningHours.ZONE)
    val status = remember(centre, now) { centre.status(zoned) }
    if (status == OpenStatus.Unknown) return
    val libraryStatus = remember(library, now) { library?.status(zoned) }
    val res = LocalResources.current
    val today = zoned.toLocalDate()
    val text = remember(status, libraryStatus, today, res) { centreOpenNowText(res, status, libraryStatus, today) } ?: return
    StatusRow(status, text, null, modifier)
}

/** Моментът „сега“ за надписите — подновява се при следващата смяна на кое да е от [hours], докато екранът е видим. */
@Composable
private fun rememberStatusNow(hours: List<OpeningHours>): Instant {
    val clock = LocalAppContainer.current.clock
    var now by remember(clock) { mutableStateOf(clock.now()) }
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val started = lifecycle.isAtLeast(Lifecycle.State.STARTED)
    LaunchedEffect(hours, clock, started) {
        if (!started) return@LaunchedEffect
        while (true) {
            val t = clock.now()
            now = t
            val next = hours.minOf { it.nextChange(t.atZone(OpeningHours.ZONE)) }
            // +1 s запас: да не се събуди милисекунда преди границата.
            delay(Duration.between(t, next).toMillis().coerceAtLeast(0L) + 1_000L)
        }
    }
    return now
}

@Composable
private fun StatusRow(status: OpenStatus, text: String, short: String?, modifier: Modifier) {
    val ext = LocalExtendedColors.current
    val dot = when (status) {
        is OpenStatus.Open -> ext.ok
        is OpenStatus.ClosingSoon -> ext.warn
        else -> MaterialTheme.colorScheme.outline
    }
    FittedBadgeText(text, short, dot, modifier)
}

private val DotSize = 6.dp
private val DotGap = 6.dp

/**
 * Точката и надписът. В тясна колона (до корицата на книгата, едър шрифт, английски)
 * пълният надпис не се събира на един ред — тогава е краткият ([short]); ако и той не се
 * събира, се пренася по думи (балансирано, без разделяне на дума), а точката стои до първия
 * ред. TalkBack чете винаги пълния надпис.
 *
 * Обикновен Layout (не BoxWithConstraints): и двата надписа са съставени, мери се пълният на
 * един ред и се поставя само единият — работи и при IntrinsicSize на родителя.
 */
@Composable
internal fun FittedBadgeText(text: String, short: String?, dot: Color, modifier: Modifier) {
    val style = MaterialTheme.typography.labelMedium.copy(lineBreak = LineBreak.Heading, hyphens = Hyphens.None)
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Layout(
        content = {
            Spacer(Modifier.size(DotSize).background(dot, CircleShape))
            Text(text, style = style, color = color, maxLines = 1, softWrap = false)
            Text(short ?: text, style = style, color = color)
        },
        modifier = modifier.clearAndSetSemantics { this.text = AnnotatedString(text) },
    ) { measurables, constraints ->
        val gap = DotGap.roundToPx()
        val dotPlaceable = measurables[0].measure(Constraints())
        val maxText = if (constraints.hasBoundedWidth) (constraints.maxWidth - dotPlaceable.width - gap).coerceAtLeast(0) else Constraints.Infinity
        val oneLine = measurables[1].measure(Constraints(maxHeight = constraints.maxHeight))
        val shown = if (oneLine.width <= maxText) oneLine else measurables[2].measure(Constraints(maxWidth = maxText, maxHeight = constraints.maxHeight))
        val width = (dotPlaceable.width + gap + shown.width).coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = shown.height.coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(width, height) {
            // Точката — по средата на първия ред (височината на едноредовия надпис).
            dotPlaceable.place(0, (oneLine.height - dotPlaceable.height) / 2)
            shown.place(dotPlaceable.width + gap, 0)
        }
    }
}

/**
 * Работното време на ЧИТАЛИЩЕТО от запазените контакти (само кеша — без мрежа при старт) или
 * вграденото; `null`, докато се чете. За „Начало“ и „Контакти“ — не за книгите.
 */
@Composable
fun rememberCentreHours(): OpeningHours? {
    val container = LocalAppContainer.current
    val hours by produceState<OpeningHours?>(null, container) { value = container.centreHours() }
    return hours
}

/**
 * Работното време на БИБЛИОТЕКАТА — за всичко около книгите (срокове, „Отворено“ в каталога):
 * веднага вграденото или запазеното, а с [refresh] — и от сайта, ако е по-старо от 6 ч.
 */
@Composable
fun rememberLibraryHours(refresh: Boolean = true): OpeningHours? {
    val lines = rememberLibraryHoursLines(refresh)
    return remember(lines) { OpeningHours.parse(lines) }
}

/**
 * Редовете с работното време на библиотеката (за показване в „Контакти“): от сайта (страницата
 * „Библиотека“, кеш/мрежа като [rememberLibraryHours]), а неразчетени или още без тях — вградените.
 */
@Composable
fun rememberLibraryHoursLines(refresh: Boolean = true): List<String> {
    val container = LocalAppContainer.current
    val fallback = stringResource(R.string.library_fallback_hours)
    val site by produceState<List<String>?>(null, container, refresh) {
        value = container.siteLibraryHours(refresh = false)
        if (refresh) container.siteLibraryHours(refresh = true)?.let { value = it }
    }
    return remember(site, fallback) { site?.takeIf { OpeningHours.parse(it) != null } ?: fallback.lines() }
}

private val HOUR_MINUTE: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/** Надписът за [status] спрямо [today] (българска дата); `null` при [OpenStatus.Unknown]. */
internal fun openNowText(res: Resources, status: OpenStatus, today: LocalDate): String? {
    fun hm(t: LocalTime) = t.format(HOUR_MINUTE)
    return when (status) {
        is OpenStatus.Open -> res.getString(R.string.open_now_until, hm(status.until))
        is OpenStatus.ClosingSoon -> res.getString(R.string.open_now_closing_soon, hm(status.until))
        is OpenStatus.Closed -> {
            val day = status.nextOpen.toLocalDate()
            val time = hm(status.nextOpen.toLocalTime())
            when (day) {
                today -> res.getString(R.string.open_now_opens_today, time)
                today.plusDays(1) -> res.getString(R.string.open_now_opens_tomorrow, time)
                else -> {
                    val on = res.getString(R.string.open_days_on).split(',').getOrElse(day.dayOfWeek.value - 1) { "" }
                    res.getString(R.string.open_now_opens_on, on, time)
                }
            }
        }
        OpenStatus.Unknown -> null
    }
}

/**
 * Краткият надпис — когато пълният ([openNowText]) не се събира на един ред: без „Затворено ·“
 * (сивата точка и „Отваря…“ го казват). `null` — няма по-кратък („Отворено до 16:30“).
 */
internal fun openNowShortText(res: Resources, status: OpenStatus, today: LocalDate): String? {
    fun hm(t: LocalTime) = t.format(HOUR_MINUTE)
    return when (status) {
        is OpenStatus.ClosingSoon -> res.getString(R.string.open_now_short_closing, hm(status.until))
        is OpenStatus.Closed -> {
            val day = status.nextOpen.toLocalDate()
            val time = hm(status.nextOpen.toLocalTime())
            when (day) {
                today -> res.getString(R.string.open_now_short_opens_today, time)
                today.plusDays(1) -> res.getString(R.string.open_now_short_opens_tomorrow, time)
                else -> {
                    val on = res.getString(R.string.open_days_on).split(',').getOrElse(day.dayOfWeek.value - 1) { "" }
                    res.getString(R.string.open_now_short_opens_on, on, time)
                }
            }
        }
        is OpenStatus.Open, OpenStatus.Unknown -> null
    }
}

/**
 * Надписът на „Начало“ ([CentreOpenNowBadge]): „Читалище · <надписът за [centre]>“ и, ако
 * библиотеката е с други часове, „· библиотеката до 12:00“ / „· библиотеката е затворена“.
 * `null` при [OpenStatus.Unknown] за читалището.
 */
internal fun centreOpenNowText(res: Resources, centre: OpenStatus, library: OpenStatus?, today: LocalDate): String? {
    val text = res.getString(R.string.open_now_centre, openNowText(res, centre, today) ?: return null)
    val hint = libraryHint(res, centre, library) ?: return text
    return res.getString(R.string.open_now_with_library, text, hint)
}

private fun OpenStatus.openUntil(): LocalTime? = when (this) {
    is OpenStatus.Open -> until
    is OpenStatus.ClosingSoon -> until
    else -> null
}

/** Краткото за библиотеката — само когато се различава от читалището. */
private fun libraryHint(res: Resources, centre: OpenStatus, library: OpenStatus?): String? {
    val libraryUntil = library?.openUntil()
    return when {
        libraryUntil != null && libraryUntil != centre.openUntil() ->
            res.getString(R.string.open_now_library_until, libraryUntil.format(HOUR_MINUTE))
        centre.openUntil() != null && library is OpenStatus.Closed -> res.getString(R.string.open_now_library_closed)
        else -> null
    }
}
