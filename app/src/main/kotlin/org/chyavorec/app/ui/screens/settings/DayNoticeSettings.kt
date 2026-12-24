package org.chyavorec.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AppAlertDialog
import org.chyavorec.app.ui.components.AppListItem
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.components.limitedInput
import org.chyavorec.app.util.Formatters
import org.chyavorec.domain.occasion.DayNoticePrefs
import org.chyavorec.domain.occasion.NoticePeople
import java.time.LocalDate

/**
 * „Празници и имени дни“ в Настройки › Известия: двата превключвателя, „Само за моите хора“ (само
 * при включени имени дни) и списъкът с имена. Без състояние — разрешението за известия, записът и
 * новото планиране на алармата са в [NotificationSettingsScreen].
 */
@Composable
internal fun DayNoticeRows(
    prefs: DayNoticePrefs,
    today: LocalDate,
    onHolidays: (Boolean) -> Unit,
    onNameDays: (Boolean) -> Unit,
    onOnlyMine: (Boolean) -> Unit,
    onPeople: (List<String>) -> Unit,
) {
    SectionLabel(stringResource(R.string.notice_group), Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp).semantics { heading() })
    SwitchItem(stringResource(R.string.notice_holidays), stringResource(R.string.notice_holidays_desc), prefs.holidays, onChange = onHolidays)
    SwitchItem(stringResource(R.string.notice_name_days), stringResource(R.string.notice_name_days_desc), prefs.nameDays, onChange = onNameDays)
    if (prefs.nameDays) {
        SwitchItem(stringResource(R.string.notice_only_mine), stringResource(R.string.notice_only_mine_desc), prefs.onlyMine, onChange = onOnlyMine)
        if (prefs.onlyMine) PeopleEditor(prefs.people, today, onPeople)
    }
    Text(
        stringResource(R.string.notice_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

/** Списъкът „Моите хора“: име с датите на имения му ден, премахване, добавяне (само име, което има ден в календара). */
@Composable
private fun PeopleEditor(people: List<String>, today: LocalDate, onPeople: (List<String>) -> Unit) {
    var clearing by remember { mutableStateOf(false) }
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        Text(
            stringResource(R.string.notice_people_title, people.size, NoticePeople.MAX), style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp).semantics { heading() },
        )
        Text(
            stringResource(if (people.isEmpty()) R.string.notice_people_empty else R.string.notice_people_private),
            style = MaterialTheme.typography.bodySmall, color = secondary, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 4.dp),
        )
        people.forEach { name ->
            AppListItem(
                headlineContent = { Text(name) },
                supportingContent = { Text(nameDaysOf(name, today) ?: stringResource(R.string.notice_people_unknown, name)) },
                trailingContent = {
                    IconButton(onClick = { onPeople(people - name) }) {
                        Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.notice_people_remove, name), tint = secondary)
                    }
                },
            )
        }
        if (people.size < NoticePeople.MAX) {
            AddPerson(people, today, onAdd = { onPeople(NoticePeople.add(people, it)) })
        } else {
            Text(stringResource(R.string.notice_people_full), style = MaterialTheme.typography.bodySmall, color = secondary, modifier = Modifier.padding(16.dp))
        }
        if (people.isNotEmpty()) {
            TextButton(onClick = { clearing = true }, modifier = Modifier.padding(horizontal = 8.dp)) { Text(stringResource(R.string.want_clear)) }
        }
    }
    if (clearing) {
        AppAlertDialog(
            onDismissRequest = { clearing = false },
            title = { Text(stringResource(R.string.want_clear)) },
            text = { Text(stringResource(R.string.notice_people_clear_confirm)) },
            confirmButton = { TextButton(onClick = { clearing = false; onPeople(emptyList()) }) { Text(stringResource(R.string.action_clear)) } },
            dismissButton = { TextButton(onClick = { clearing = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

/** Полето за ново име: още докато се пише, казва кога е имен денят му — или че календарът няма такъв. */
@Composable
private fun AddPerson(people: List<String>, today: LocalDate, onAdd: (String) -> Unit) {
    val field = rememberTextFieldState()
    val input = remember { limitedInput(NoticePeople.MAX_LENGTH, keep = NoticePeople::isAllowed) }
    val name = NoticePeople.clean(field.text.toString())
    val days = name?.let { nameDaysOf(it, today) }
    val duplicate = name != null && people.any { it.equals(name, ignoreCase = true) }
    val ready = name != null && days != null && !duplicate
    fun add() {
        if (!ready) return
        onAdd(name.orEmpty())
        field.clearText()
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            state = field,
            inputTransformation = input,
            label = { Text(stringResource(R.string.notice_people_field)) },
            supportingText = {
                Text(
                    when {
                        name == null -> stringResource(R.string.notice_people_hint)
                        duplicate -> stringResource(R.string.notice_people_duplicate, name)
                        days == null -> stringResource(R.string.notice_people_unknown, name)
                        else -> stringResource(R.string.notice_people_found, days)
                    },
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            onKeyboardAction = { add() },
            modifier = Modifier.fillMaxWidth(),
        )
        FilledTonalButton(onClick = ::add, enabled = ready, modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)) {
            Text(stringResource(R.string.notice_people_add))
        }
    }
}

/** „27 декември · Стефановден“; повече дни — един под друг; `null` — името няма ден в календара. */
@Composable
private fun nameDaysOf(name: String, today: LocalDate): String? {
    val context = LocalContext.current
    return remember(name, today, context) {
        val english = !Formatters.isBulgarian(context)
        NoticePeople.upcoming(name, today).takeIf { it.isNotEmpty() }
            ?.joinToString("\n") { Formatters.dayAndMonth(context, it.date) + " · " + it.day.feast(english) }
    }
}
