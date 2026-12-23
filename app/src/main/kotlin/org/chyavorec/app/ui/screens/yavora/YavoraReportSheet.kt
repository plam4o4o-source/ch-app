package org.chyavorec.app.ui.screens.yavora

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AppBottomSheet
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.components.rememberExpandedSheetState
import org.chyavorec.app.util.Intents
import org.chyavorec.data.yavora.YavoraOrigin
import org.chyavorec.data.yavora.YavoraReportReason

/**
 * „Докладвай отговора“ — в самото приложение (изискване на Google Play за съдържание от изкуствен
 * интелект). Нищо не тръгва преди „Изпрати“. Ако сървърът не приема доклади, човекът може да ги прати
 * сам с имейл до читалището ([email]) — със същото съдържание.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun YavoraReportSheet(message: YavoraMessage.Ai, email: String, onSend: (YavoraReportReason) -> Unit, onDismiss: () -> Unit) {
    AppBottomSheet(onDismissRequest = onDismiss, sheetState = rememberExpandedSheetState()) {
        YavoraReportContent(message, email, onSend, onDismiss, Modifier.verticalScroll(rememberScrollState()))
    }
}

@Composable
internal fun YavoraReportContent(
    message: YavoraMessage.Ai,
    email: String,
    onSend: (YavoraReportReason) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var reason by rememberSaveable(message.id) { mutableStateOf(YavoraReportReason.WRONG) }
    val context = LocalContext.current
    Column(modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 24.dp)) {
        Text(stringResource(R.string.yavora_report), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(8.dp))
        if (message.report == YavoraReportState.SENT) {
            Text(
                stringResource(R.string.yavora_report_thanks), style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.yavora_report_close)) }
            return@Column
        }
        val sending = message.report == YavoraReportState.SENDING
        Text(stringResource(R.string.yavora_report_question), style = MaterialTheme.typography.bodyLarge)
        Column(Modifier.padding(vertical = 8.dp).selectableGroup()) {
            YavoraReportReason.entries.forEach { r ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .selectable(selected = reason == r, enabled = !sending, role = Role.RadioButton, onClick = { reason = r })
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = reason == r, onClick = null, enabled = !sending)
                    Spacer(Modifier.width(12.dp))
                    Text(reasonLabel(r), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                }
            }
        }
        Text(stringResource(R.string.yavora_report_sent_data), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        val unavailable = message.report == YavoraReportState.UNAVAILABLE
        if (message.report == YavoraReportState.OFFLINE) {
            InlineNotice(Icons.Outlined.CloudOff, stringResource(R.string.yavora_report_offline), announce = true)
            Spacer(Modifier.height(12.dp))
        } else if (unavailable) {
            InlineNotice(Icons.Outlined.ErrorOutline, stringResource(R.string.yavora_report_unavailable), announce = true)
            Spacer(Modifier.height(12.dp))
        }
        if (unavailable) {
            val subject = stringResource(R.string.yavora_report_email_subject)
            val body = reportLetter(message, reason)
            Button(onClick = { Intents.email(context, email, subject, body); onDismiss() }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Icon(Icons.Outlined.Email, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.yavora_report_email))
            }
        } else {
            Button(onClick = { onSend(reason) }, enabled = !sending, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(
                    stringResource(
                        when (message.report) {
                            YavoraReportState.SENDING -> R.string.yavora_report_sending
                            YavoraReportState.OFFLINE -> R.string.yavora_ai_retry
                            else -> R.string.action_send
                        },
                    ),
                )
            }
        }
        TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.action_cancel)) }
    }
}

@Composable
private fun reasonLabel(reason: YavoraReportReason): String = stringResource(
    when (reason) {
        YavoraReportReason.WRONG -> R.string.yavora_report_wrong
        YavoraReportReason.OFFENSIVE -> R.string.yavora_report_offensive
        YavoraReportReason.OTHER -> R.string.yavora_report_other
    },
)

/** Писмото до читалището — точно това, което би изпратил докладът. */
@Composable
private fun reportLetter(message: YavoraMessage.Ai, reason: YavoraReportReason): String {
    val (answer, origin) = message.reportable ?: ("" to YavoraOrigin.SITE)
    val from = stringResource(
        when (origin) {
            YavoraOrigin.SITE -> R.string.yavora_report_from_site
            YavoraOrigin.WIKI -> R.string.yavora_report_from_wiki
            YavoraOrigin.WEB -> R.string.yavora_report_from_web
        },
    )
    return stringResource(R.string.yavora_report_email_body, reasonLabel(reason), message.question, answer, from, engineName(message.engine))
}
