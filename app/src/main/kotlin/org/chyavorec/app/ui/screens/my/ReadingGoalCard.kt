package org.chyavorec.app.ui.screens.my

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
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
import org.chyavorec.app.ui.components.CrossStitchSpec
import org.chyavorec.app.ui.components.LocalConfetti
import org.chyavorec.app.ui.components.crossStitch
import org.chyavorec.app.ui.components.darkTopHighlight
import org.chyavorec.app.ui.components.rememberExpandedSheetState
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.ui.components.stitchBurgundy
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.LocalExtendedColors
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
 * читател); иначе — нищо. Без цел — покана „Постави цел“; с цел — напредъкът като ред от бодове.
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
    /** Колко от бодовете са избродирани (снимките: 1); `null` — бродират се при първото показване. */
    stillProgress: Float? = null,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp).darkTopHighlight(MaterialTheme.shapes.large),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.goal_title, view.year),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                if (view.goal != null) {
                    IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, stringResource(R.string.goal_edit)) }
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
    FilledTonalButton(onClick = onSet, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.goal_set_action)) }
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
    GoalStitches(view, Modifier.fillMaxWidth(), stillProgress)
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

/** Най-много бодове в реда; по-голяма цел — всеки бод е част от нея. */
internal const val GOAL_MAX_STITCHES = 24

/** Колко бода има редът за [goal] и колко от тях са избродирани при [view]. */
internal fun goalStitches(view: ReadingGoal.View): Pair<Int, Int> {
    val goal = view.goal ?: return 0 to 0
    val cells = goal.coerceAtMost(GOAL_MAX_STITCHES)
    val filled = if (view.reached) cells else (view.fraction * cells).toInt().coerceIn(0, cells)
    return cells to filled
}

/**
 * Напредъкът като ред от кръстати бодове: по бод на книга (до [GOAL_MAX_STITCHES]), избродираните —
 * в злато и бордо през един, оставащите — бледи. При първото показване се бродират един след друг
 * (при намалено движение — направо готови). За TalkBack — лента на напредъка.
 */
@Composable
private fun GoalStitches(view: ReadingGoal.View, modifier: Modifier, stillProgress: Float?) {
    val (cells, filled) = goalStitches(view)
    if (cells == 0) return
    val reduced = rememberReducedMotion()
    var played by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (reduced || played || stillProgress != null) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) progress.animateTo(1f, tween(AppMotion.StitchMs, easing = LinearOutSlowInEasing))
        played = true
    }
    val gold = LocalExtendedColors.current.gold
    val burgundy = stitchBurgundy()
    val empty = MaterialTheme.colorScheme.outlineVariant
    Canvas(
        modifier.height(18.dp).semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(view.done.toFloat().coerceAtMost((view.goal ?: 1).toFloat()), 0f..(view.goal ?: 1).toFloat())
        },
    ) {
        // Между бодовете остава въздух и при 24 бода на тесен екран.
        val cell = minOf(size.width / cells * 0.78f, size.height)
        val gap = (size.width - cell * cells) / cells
        val inset = cell * CrossStitchSpec.INSET
        val top = (size.height - cell) / 2f
        val p = stillProgress ?: progress.value
        for (i in 0 until cells) {
            val left = i * (cell + gap) + gap / 2f
            val l = left + inset
            val t = top + inset
            val r = left + cell - inset
            val b = top + cell - inset
            if (i < filled) {
                // Бодовете се бродират един след друг: първо „/“, после „\“.
                val f = (p * filled - i).coerceIn(0f, 1f)
                crossStitch(l, t, r, b, empty, cell, alpha = 0.45f)
                if (f > 0f) crossStitch(l, t, r, b, if (i % 2 == 0) burgundy else gold, cell, first = (f * 2f).coerceAtMost(1f), second = (f * 2f - 1f).coerceAtLeast(0f))
            } else {
                drawCircle(empty, radius = cell * 0.09f, center = Offset((l + r) / 2f, (t + b) / 2f))
            }
        }
    }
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
            FilledTonalIconButton(onClick = { onValue(value - 1) }, enabled = value > ReadingGoal.MIN) {
                Icon(Icons.Outlined.Remove, stringResource(R.string.goal_less))
            }
            Text(
                value.toString(),
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 96.dp).semantics { stateDescription = countText },
            )
            FilledTonalIconButton(onClick = { onValue(value + 1) }, enabled = value < ReadingGoal.MAX) {
                Icon(Icons.Outlined.Add, stringResource(R.string.goal_more))
            }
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
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.goal_save)) }
        if (hasGoal) {
            TextButton(onClick = onRemove, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.goal_remove)) }
        }
    }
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
