package org.chyavorec.app.ui.screens.my

import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.chyavorec.domain.motion.BodMotions
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.rememberBodPlay
import org.chyavorec.app.ui.components.AnimatedBod
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AppAlertDialog
import org.chyavorec.app.ui.components.AppOutlinedButton
import org.chyavorec.app.ui.components.AppTonalButton
import org.chyavorec.app.ui.components.ButtonIcon
import org.chyavorec.app.ui.components.errorMessage
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.core.AppError
import org.chyavorec.data.repository.RenewAllLoans

/**
 * „Удължи всички“ над списъка „Моите книги“: бутонът (с потвърждение), а след него на същото място —
 * докъде са стигнали заявките и накрая какво е станало с всяка. Обобщението стои, докато читателят не го
 * затвори: не е съобщение, което изчезва само. [eligible] — колко книги могат да се удължат сега, [total] — всички.
 */
@Composable
internal fun RenewAllSection(state: RenewAllLoans.State?, eligible: Int, total: Int, onStart: () -> Unit, onSeen: () -> Unit) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    // Обобщението идва след хода на този екран — тогава стрелката в календара минава веднъж (а не при всяко връщане).
    var watched by remember { mutableStateOf(false) }
    if (state != null && !state.finished) SideEffect { watched = true }
    when {
        state == null -> AppOutlinedButton(onClick = { confirm = true }) {
            ButtonIcon(FolkIcons.Renew)
            Text(stringResource(R.string.renew_all))
        }
        state.finished -> RenewAllSummary(state, play = watched && state.requested > 0, onPlayed = { watched = false }, onSeen)
        else -> RenewAllProgress(state)
    }
    if (confirm && state == null) {
        AppAlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(pluralStringResource(R.plurals.renew_all_confirm_title, eligible, eligible)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.renew_all_confirm_text))
                    if (eligible < total) Text(stringResource(R.string.renew_all_confirm_rest))
                }
            },
            confirmButton = { TextButton(onClick = { confirm = false; onStart() }) { Text(stringResource(R.string.my35_renew_short)) } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun RenewAllPanel(content: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
    }
}

@Composable
private fun RenewAllProgress(state: RenewAllLoans.State) = RenewAllPanel {
    Text(
        stringResource(R.string.renew_all_progress, (state.done + 1).coerceAtMost(state.total), state.total),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
    // Същото като текста — за екранния четец е само той.
    LinearProgressIndicator(
        progress = { state.done.toFloat() / state.total },
        modifier = Modifier.fillMaxWidth().clearAndSetSemantics { },
    )
}

@Composable
private fun RenewAllSummary(state: RenewAllLoans.State, play: Boolean, onPlayed: () -> Unit, onSeen: () -> Unit) = RenewAllPanel {
    val accepted = state.requested + state.renewed
    val all = accepted == state.total
    // Едно изречение след друго с едно фокусиране — и се казва само, когато се появи.
    Column(Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val tint = if (all) LocalExtendedColors.current.ok else LocalExtendedColors.current.gold
            // Има приета заявка — календарът със стрелката; няма — бележка.
            if (accepted > 0) AnimatedBod(rememberBodPlay(BodMotions.Kind.RENEW, play, onPlayed), contentDescription = null, tint = tint)
            else Icon(Icons.Outlined.Info, contentDescription = null, tint = tint)
            Spacer(Modifier.width(12.dp))
            Text(
                stringResource(
                    when {
                        all -> R.string.renew_all_done
                        accepted > 0 -> R.string.renew_all_partial
                        else -> R.string.renew_all_none
                    },
                ),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (state.requested > 0) Line(pluralStringResource(R.plurals.renew_all_requested, state.requested, state.requested))
        if (state.renewed > 0) Line(pluralStringResource(R.plurals.renew_all_renewed, state.renewed, state.renewed))
        for (item in state.refused) {
            Line(stringResource(R.string.notif_renew_failed_text, item.title, refusalText((item.result as RenewAllLoans.Result.Refused).error)))
        }
        for (item in state.noAnswer) Line(stringResource(R.string.renew_all_no_answer, item.title))
        val left = state.notSent
        if (left.isNotEmpty()) {
            val titles = left.map { stringResource(R.string.renew_all_book, it.title) }.joinToString()
            Line(pluralStringResource(R.plurals.renew_all_not_sent, left.size, left.size, titles))
        }
        state.stoppedBy?.let { Line(errorMessage(it)) }
    }
    // Цветовете на бутона са като в InlineNotice — върху същия фон.
    AppTonalButton(onClick = onSeen) { Text(stringResource(R.string.action_ok)) }
}

@Composable
private fun Line(text: String) = Text(text, style = MaterialTheme.typography.bodyMedium)

/** Причината с думи; грешка на сървъра е „не беше прието“ — тук не се зареждат данни. */
@Composable
private fun refusalText(error: AppError): String = when (error) {
    is AppError.Conflict, AppError.NotFound -> errorMessage(error)
    else -> stringResource(R.string.renew_conflict_other)
}
