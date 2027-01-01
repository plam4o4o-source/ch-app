package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AppBottomSheet
import org.chyavorec.app.ui.components.AppButton
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.AppTonalButton
import org.chyavorec.app.ui.components.AppTooltip
import org.chyavorec.app.ui.components.LocalConfetti
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.rememberExpandedSheetState
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.data.catalog.ReadingGoal
import java.time.LocalDate

/*
 * Вълна 35 „goals“ (14): целта за годината в „Моето“ — „12 книги през 2027“. Читателят сам избира
 * числото; напредъкът се брои като „Моето четене“ (взетите през годината книги). Целта е само на
 * телефона ([org.chyavorec.app.data.local.ReadingGoalStore]). Постигната — конфетито за постижение
 * веднъж за годината ([ReadingGoal.celebrate]).
 */

/**
 * Картата с целта за годината. Само за влязъл читател с известна история (и празна — нов
 * читател); иначе — нищо. Без цел — покана „Постави цел“; с цел — напредъкът като вълниста лента.
 */
@Composable
fun ReadingGoalCard(modifier: Modifier = Modifier) {
    val vm = readerProgressViewModel()
    val history by vm.history.collectAsStateWithLifecycle()
    val goals by vm.goals.collectAsStateWithLifecycle()
    val h = history ?: return
    val g = goals ?: return
    val c = LocalAppContainer.current
    val today = rememberToday()
    val done = remember(h, today) { ReadingGoal.booksIn(h.history, today.year, today, c.clock.zone()) }
    val view = ReadingGoal.view(g, done, today)
    var editing by rememberSaveable { mutableStateOf(false) }

    // Постигнатата цел — голямото конфети веднъж за годината (решението и записът — заедно).
    val confetti = LocalConfetti.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(view.reached, view.year, view.goal) {
        if (!view.reached) return@LaunchedEffect
        // В обхвата на екрана: смяна на историята веднага след това не прекъсва вече решеното.
        scope.launch { if (c.celebrations.claim { ReadingGoal.celebrate(view, it) } != null) confetti?.celebrate() }
    }

    ReadingGoalContent(view, today, onEdit = { editing = true }, modifier = modifier)
    if (editing) {
        ReadingGoalSheet(
            year = view.year, current = view.goal,
            onSave = { vm.setGoal(view.year, it); editing = false },
            onRemove = { vm.removeGoal(view.year); editing = false },
            onDismiss = { editing = false },
        )
    }
}

/** Картата: покана, напредък, постигната цел или целта за следващата година (декември). */
@Composable
internal fun ReadingGoalContent(
    view: ReadingGoal.View,
    today: LocalDate,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
    /** Каква част от запълването на лентата е минала (снимките: 1); `null` — запълва се при първото показване. */
    stillProgress: Float? = null,
) {
    AppCard(modifier.fillMaxWidth().padding(horizontal = ScreenGutter)) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.goal_title, view.year),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                if (view.goal != null) {
                    AppIconButton(Icons.Outlined.Edit, stringResource(R.string.goal_edit), onClick = onEdit)
                } else {
                    // Същата височина на реда като с бутона — заглавието не „скача“ след поставяне на цел.
                    Spacer(Modifier.height(48.dp))
                }
            }
            Column(Modifier.padding(end = 8.dp)) {
                val goal = view.goal
                when {
                    goal == null -> GoalInvite(view.year, onEdit)
                    view.upcoming -> GoalUpcoming(goal)
                    else -> GoalProgress(view, today, stillProgress)
                }
            }
        }
    }
}

@Composable
private fun GoalInvite(year: Int, onSet: () -> Unit) {
    Text(
        stringResource(R.string.goal_invite_text, year),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(12.dp))
    AppTonalButton(onClick = onSet) { Text(stringResource(R.string.goal_set_action)) }
}

@Composable
private fun GoalUpcoming(goal: Int) {
    Text(
        pluralStringResource(R.plurals.goal_books, goal, goal),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(Modifier.height(4.dp))
    Text(
        stringResource(R.string.goal_upcoming_text),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun GoalProgress(view: ReadingGoal.View, today: LocalDate, stillProgress: Float?) {
    val goal = view.goal ?: return
    val progress = stringResource(R.string.goal_progress_cd, view.year, view.done, goal)
    val description = if (view.reached) stringResource(R.string.goal_reached_title) + " " + progress else progress
    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.clearAndSetSemantics { contentDescription = description }) {
        Text(
            if (view.reached) stringResource(R.string.goal_reached_title) else stringResource(R.string.goal_progress, view.done, goal),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
        if (!view.reached) {
            Spacer(Modifier.width(8.dp))
            Text(
                pluralStringResource(R.plurals.goal_books, goal, goal).substringAfter(' '),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 3.dp),
            )
        }
    }
    Spacer(Modifier.height(10.dp))
    GoalWave(view, Modifier.fillMaxWidth(), stillProgress)
    Spacer(Modifier.height(10.dp))
    val perMonth = ReadingGoal.perMonthNeeded(view, today)
    val line = when {
        view.reached -> stringResource(R.string.goal_reached_text)
        view.remaining == 1 -> stringResource(R.string.goal_last_one)
        ReadingGoal.onTrack(view, today) -> stringResource(R.string.goal_on_track, view.remaining)
        perMonth != null -> stringResource(R.string.goal_per_month, view.remaining, perMonth)
        else -> null
    }
    if (line != null) {
        Text(line, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Напредъкът към целта — вълнистата лента на Material 3 ([WaveProgress]); постигнатата цел е пълна.
 * При първото показване се запълва (при намалено движение — направо готова). За TalkBack — лента на
 * напредъка в книги; числата са и с думи над нея.
 */
@Composable
private fun GoalWave(view: ReadingGoal.View, modifier: Modifier, stillProgress: Float?) {
    val goal = (view.goal ?: return).toFloat()
    Box(
        modifier.clearAndSetSemantics {
            progressBarRangeInfo = ProgressBarRangeInfo(view.done.toFloat().coerceAtMost(goal), 0f..goal)
        },
    ) { WaveProgress(view.fraction, MaterialTheme.colorScheme.primary, still = stillProgress) }
}

/** Листът за избор на целта: готовите избори, „по-малко/повече“, запис и премахване. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReadingGoalSheet(year: Int, current: Int?, onSave: (Int) -> Unit, onRemove: () -> Unit, onDismiss: () -> Unit) {
    var value by rememberSaveable { mutableIntStateOf(current ?: ReadingGoal.DEFAULT) }
    AppBottomSheet(onDismissRequest = onDismiss, sheetState = rememberExpandedSheetState()) {
        ReadingGoalSheetContent(
            year, value, onValue = { value = ReadingGoal.clamp(it) }, hasGoal = current != null,
            onSave = { onSave(value) }, onRemove = onRemove,
            // „Запази“ е последно: при едър текст или легнал телефон до него се превърта.
            modifier = Modifier.verticalScroll(rememberScrollState()),
        )
    }
}

/** Съдържанието на листа (отделно — за снимките). */
@Composable
internal fun ReadingGoalSheetContent(
    year: Int,
    value: Int,
    onValue: (Int) -> Unit,
    hasGoal: Boolean,
    onSave: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 24.dp)) {
        Text(stringResource(R.string.goal_title, year), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(4.dp))
        Text(stringResource(R.string.goal_sheet_question, year), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        // Готовите избори — две по две.
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ReadingGoal.PRESETS.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { preset -> PresetTile(preset, selected = value == preset, onClick = { onValue(preset) }, modifier = Modifier.weight(1f)) }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        // Точното число — с „по-малко/повече“ (1–100).
        val countText = pluralStringResource(R.plurals.goal_books, value, value)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            StepButton(Icons.Outlined.Remove, stringResource(R.string.goal_less), enabled = value > ReadingGoal.MIN) { onValue(value - 1) }
            Text(
                value.toString(),
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 96.dp).semantics { stateDescription = countText },
            )
            StepButton(Icons.Outlined.Add, stringResource(R.string.goal_more), enabled = value < ReadingGoal.MAX) { onValue(value + 1) }
        }
        Text(
            countText.substringAfter(' '),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clearAndSetSemantics { },
        )
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.goal_private_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        AppButton(onClick = onSave, modifier = Modifier.fillMaxWidth(), prominent = true) { Text(stringResource(R.string.goal_save)) }
        if (hasGoal) {
            TextButton(onClick = onRemove, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.goal_remove)) }
        }
    }
}

/** „По-малко“/„повече“ до точното число — тонален, с подсказка като другите бутони само с икона. */
@Composable
private fun StepButton(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) = AppTooltip(label) {
    FilledTonalIconButton(
        onClick = onClick, enabled = enabled,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) { Icon(icon, contentDescription = label) }
}

/** Описанието на готовия избор. */
private fun presetLabel(preset: Int): Int? = when (preset) {
    6 -> R.string.goal_preset_6
    12 -> R.string.goal_preset_12
    24 -> R.string.goal_preset_24
    52 -> R.string.goal_preset_52
    else -> null
}

@Composable
private fun PresetTile(preset: Int, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
        contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
        shape = MaterialTheme.shapes.medium,
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, scheme.primary) else null,
        modifier = modifier.heightIn(min = 64.dp).selectable(selected, role = Role.RadioButton, onClick = onClick),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(pluralStringResource(R.plurals.goal_books, preset, preset), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            presetLabel(preset)?.let {
                Text(stringResource(it), style = MaterialTheme.typography.bodySmall, color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant)
            }
        }
    }
}
