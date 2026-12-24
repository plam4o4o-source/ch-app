package org.chyavorec.app.ui.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AppBottomSheet
import org.chyavorec.app.ui.components.HolidayOrnament
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.share.GreetingComposerSheet
import org.chyavorec.app.ui.share.ShareImageHost
import org.chyavorec.app.ui.share.nameDayAllNames
import org.chyavorec.app.ui.share.rememberShareImageState
import org.chyavorec.app.ui.theme.ShevitsaCalendar
import org.chyavorec.app.util.Formatters
import org.chyavorec.domain.occasion.DayNotice
import org.chyavorec.domain.occasion.DayNoticeTexts
import org.chyavorec.domain.occasion.DayNotices
import org.chyavorec.domain.occasion.NameDays
import java.time.LocalDate
import java.time.format.TextStyle

/** Именният ден на 25 декември: „Коледа“ под „Рождество Христово“ е същият празник. */
private const val CHRISTMAS_NAMES = "koleda"

/** Денят от известието: [full] — всичко за датата (независимо от настройките), [send] — поводът на честитката. */
private data class DayContent(val full: DayNotice?, val send: DayNotice?)

/** Без мрежа: календарът и местните празници от кеша. Честитката е за повода, който известието е показало. */
private suspend fun loadDay(c: AppContainer, date: LocalDate): DayContent {
    val site = runCatching { c.siteRepository.cachedOccasions() }.getOrNull().orEmpty()
    val full = DayNotices.on(date, site)
    val noticed = DayNotices.on(date, site, c.settings.current().dayNotice)
    return DayContent(full, listOfNotNull(noticed, full).firstOrNull { it.canSend })
}

/**
 * Отваря връзката от известието за празник или имен ден ([DeepLinks.dayOf]) над текущия екран: лист
 * с празника, датата и всички имена, или направо редактора на честитката за ТАЗИ дата — и ако
 * известието е отворено след полунощ. [link] `null` — нищо.
 */
@Composable
fun DayLinkHost(link: String?, onClose: () -> Unit) {
    // Извън листовете: споделянето довършва и след затварянето на редактора.
    val share = rememberShareImageState()
    ShareImageHost(share)
    val day = remember(link) { link?.let(DeepLinks::dayOf) } ?: return
    val container = LocalAppContainer.current
    var sending by rememberSaveable(link) { mutableStateOf(day.greeting) }
    val content by produceState<DayContent?>(null, link) { value = loadDay(container, day.date) }
    val loaded = content ?: return
    val full = loaded.full
    val send = loaded.send
    if (full == null) {
        LaunchedEffect(link) { onClose() }
        return
    }
    if (sending && send != null) {
        GreetingComposerSheet(
            send.lead, send.ornament, ShevitsaCalendar.motifFor(day.date), container.config.siteBaseUrl, share, date = day.date, onDismiss = onClose,
        )
    } else {
        AppBottomSheet(onDismissRequest = onClose) {
            DaySheetBody(full, onSend = if (send != null) ({ sending = true }) else null)
        }
    }
}

/** Съдържанието на листа — без самия лист (за тестовете и снимките). [onSend] `null` — тих ден, без честитка. */
@Composable
internal fun DaySheetBody(notice: DayNotice, onSend: (() -> Unit)?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val english = !Formatters.isBulgarian(context)
    val date = remember(notice.date, context) {
        notice.date.dayOfWeek.getDisplayName(TextStyle.FULL, Formatters.uiLocale(context)) + ", " + Formatters.date(context, notice.date)
    }
    val heading = DayNoticeTexts.heading(notice, english)
    val line = DayNoticeTexts.line(notice, english)
    val also = DayNoticeTexts.alsoNames(notice, english)
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionLabel(date)
                Text(heading, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.semantics { heading() })
            }
            Spacer(Modifier.width(12.dp))
            HolidayOrnament(notice.ornament, quiet = notice.quiet)
        }
        if (line.isNotBlank()) {
            Text(line, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        }
        if (also.isNotEmpty()) {
            Text(
                stringResource(R.string.day_also, NameDays.join(also, stringResource(R.string.nameday_and))),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        notice.nameDay?.let { day ->
            val feast = day.feast(english)
            Text(
                // Празникът на имената — само ако не е същият като в заглавието (17 декември: пророк Даниил).
                if (feast in heading || day.id == CHRISTMAS_NAMES) stringResource(R.string.day_names_title) else stringResource(R.string.day_names_title_feast, feast),
                style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp).semantics { heading() },
            )
            Text(nameDayAllNames(context, day), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        }
        if (onSend != null) {
            Button(onClick = onSend, modifier = Modifier.padding(top = 8.dp).fillMaxWidth().heightIn(min = 48.dp)) {
                Icon(Icons.Outlined.CardGiftcard, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.greeting_send))
            }
        }
    }
}
