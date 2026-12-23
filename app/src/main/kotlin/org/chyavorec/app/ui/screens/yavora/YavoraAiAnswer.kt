package org.chyavorec.app.ui.screens.yavora

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.data.yavora.YavoraAiReply
import org.chyavorec.data.yavora.YavoraOrigin
import org.chyavorec.data.yavora.YavoraRules
import org.chyavorec.data.yavora.YavoraSource
import org.chyavorec.data.yavora.YavoraStep

/** Накъде води разговорът: екраните на приложението, адрес от сайта, външен адрес. */
internal class YavoraLinks(val navigate: (String) -> Unit, val openLink: (String) -> Unit, val openExternal: (String) -> Unit)

/** Текстът от сайта и от BgGPT е на български — така го изговаря и TalkBack в английския интерфейс. */
@Composable
internal fun TextStyle.bulgarian(): TextStyle = copy(localeList = remember { LocaleList("bg") })

internal const val YAVORA_ANSWER_TAG = "yavora-answer"

/**
 * Отговорът на BgGPT. Надписът „Изкуствен интелект“, „Откъде е отговорът“ и бележката под него са
 * задължителни (условията на INSAIT и лицензът на Уикипедия) — винаги и на двата езика. Текстът е
 * обикновен: никога не се тълкува като HTML или Markdown.
 */
@Composable
internal fun YavoraAiCard(message: YavoraMessage.Ai, links: YavoraLinks, onSeen: () -> Unit, onReport: () -> Unit, modifier: Modifier = Modifier) {
    // Решено веднъж: „показан“ се записва веднага, а появата си тече докрай.
    val fresh = remember(message.id) { !message.seen }
    LaunchedEffect(message.id) { onSeen() }
    AppCard(modifier.fillMaxWidth(), accent = true) {
        when (val reply = message.reply) {
            is YavoraAiReply.Found -> FoundAnswer(reply, fresh, links)
            is YavoraAiReply.NotFound -> NotFoundAnswer(reply, fresh, links)
            is YavoraAiReply.Failed -> Unit
        }
        if (message.reportable != null) ReportAction(message.report == YavoraReportState.SENT, onReport)
        else Spacer(Modifier.size(8.dp))
    }
}

@Composable
private fun ColumnScope.FoundAnswer(reply: YavoraAiReply.Found, fresh: Boolean, links: YavoraLinks) {
    val wiki = reply.origin == YavoraOrigin.WIKI
    val reveal = rememberYavoraReveal(reply.answer, play = fresh)
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    // Надписът, уводът и целият отговор са един възел: TalkBack ги казва наведнъж и само при появата.
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp).testTag(YAVORA_ANSWER_TAG).answerSemantics(fresh)) {
        AiTag()
        if (wiki) Text(stringResource(R.string.yavora_ai_wiki), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 10.dp))
        Text(
            reply.answer, style = MaterialTheme.typography.bodyLarge.bulgarian(), onTextLayout = { layout = it },
            modifier = Modifier.padding(top = 8.dp).revealWords(reply.answer, reveal) { layout },
        )
    }
    // Източниците и бележката идват след последната дума (за TalkBack са тук през цялото време).
    Column(Modifier.graphicsLayer { alpha = if (reveal.ms == Float.POSITIVE_INFINITY) 1f else 0f }) {
        val sources = reply.sources.filter { !wiki || it.url.startsWith(WIKIPEDIA) }
        if (sources.isNotEmpty()) {
            Text(
                stringResource(R.string.yavora_ai_sources), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp).semantics { heading() },
            )
            sources.forEach { s -> SourceLink(s, external = wiki) { if (wiki) links.openExternal(s.url) else links.openLink(s.url) } }
        }
        Text(
            stringResource(if (wiki) R.string.yavora_ai_note_wiki else R.string.yavora_ai_note_site),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
        )
    }
}

@Composable
private fun ColumnScope.NotFoundAnswer(reply: YavoraAiReply.NotFound, fresh: Boolean, links: YavoraLinks) {
    val article = reply.article?.takeIf { it.isNotBlank() }
    val near = reply.near
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp).testTag(YAVORA_ANSWER_TAG).answerSemantics(fresh)) {
        AiTag()
        Text(
            stringResource(
                when {
                    near != null -> R.string.yavora_ai_not_found_near
                    article != null -> R.string.yavora_ai_not_found_article
                    else -> R.string.yavora_ai_not_found
                },
            ),
            style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp),
        )
    }
    if (near != null) SourceLink(near, external = false) { links.openLink(near.url) }
    if (article != null) {
        val label = if (near != null) stringResource(R.string.yavora_ai_also_wiki, article) else article
        LinkButton(label, external = true, bulgarian = near == null) { links.openExternal(wikipediaSearch(article)) }
    } else if (near == null) LinkButton(stringResource(R.string.yavora_ai_contacts)) { links.navigate(Routes.CONTACTS) }
}

/** Един възел за TalkBack; [fresh] — обявява се веднъж, при появата си. */
internal fun Modifier.answerSemantics(fresh: Boolean): Modifier =
    semantics(mergeDescendants = true) { if (fresh) liveRegion = LiveRegionMode.Polite }

/** „Изкуствен интелект · BgGPT 4“. */
@Composable
private fun AiTag() = Row(verticalAlignment = Alignment.CenterVertically) {
    val gold = LocalExtendedColors.current.gold
    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = gold, modifier = Modifier.size(16.dp))
    Spacer(Modifier.width(6.dp))
    Text(stringResource(R.string.yavora_ai_tag), style = MaterialTheme.typography.labelMedium, color = gold)
}

@Composable
private fun SourceLink(source: YavoraSource, external: Boolean, onClick: () -> Unit) {
    val details = listOf(source.kind, source.date).filter { it.isNotBlank() }.joinToString(", ")
    LinkButton(if (details.isEmpty()) source.title else "${source.title} · $details", external = external, bulgarian = true, onClick = onClick)
}

/** Връзка под отговор: текстът се пренася, стрелката остава до него. [external] — отваря се извън приложението. */
@Composable
internal fun LinkButton(text: String, modifier: Modifier = Modifier, external: Boolean = false, bulgarian: Boolean = false, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = modifier.padding(horizontal = 4.dp).heightIn(min = 48.dp)) {
        val style = MaterialTheme.typography.labelLarge
        Text(text, style = if (bulgarian) style.bulgarian() else style, modifier = Modifier.weight(1f, fill = false))
        Icon(
            if (external) Icons.AutoMirrored.Outlined.OpenInNew else Icons.AutoMirrored.Outlined.ArrowForward,
            contentDescription = null, modifier = Modifier.padding(start = 6.dp).size(18.dp),
        )
    }
}

@Composable
private fun ReportAction(sent: Boolean, onReport: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    if (sent) {
        Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = LocalExtendedColors.current.ok, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.yavora_reported), style = MaterialTheme.typography.labelLarge, color = muted)
        }
    } else {
        TextButton(onClick = onReport, modifier = Modifier.padding(horizontal = 4.dp).heightIn(min = 48.dp)) {
            Icon(Icons.Outlined.Flag, contentDescription = null, tint = muted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.yavora_report), color = muted)
        }
    }
}

// ── Под последния отговор ─────────────────────────────────────────────────

@Composable
internal fun YavoraPanelView(panel: YavoraPanel, controller: YavoraController, links: YavoraLinks, modifier: Modifier = Modifier) {
    when (panel) {
        is YavoraPanel.Offer -> OfferPanel(panel, { controller.askBgGpt(panel.question) }, modifier)
        is YavoraPanel.Consent -> ConsentPanel(
            panel, onAccept = { controller.accept(panel.question) }, onDecline = { controller.decline() },
            onTerms = { links.openExternal(YavoraRules.TERMS_URL) }, modifier,
        )
        is YavoraPanel.Failed -> InlineNotice(
            Icons.Outlined.CloudOff, panel.message ?: failedText(panel.reason), modifier,
            actionLabel = stringResource(R.string.yavora_ai_retry), onAction = { controller.askBgGpt(panel.question) }, announce = true,
        )
        YavoraPanel.Personal -> InlineNotice(Icons.Outlined.Lock, stringResource(R.string.yavora_ai_personal), modifier, announce = true)
        YavoraPanel.Outdated -> InlineNotice(Icons.Outlined.SystemUpdate, stringResource(R.string.yavora_ai_outdated), modifier, announce = true)
    }
}

/** Собственият текст за неуспеха — когато сървърът не е пратил свой. */
@Composable
private fun failedText(reason: YavoraAiReply.Reason): String = stringResource(
    when (reason) {
        YavoraAiReply.Reason.BUSY -> R.string.yavora_ai_busy
        YavoraAiReply.Reason.SERVER -> R.string.yavora_ai_server
        else -> R.string.yavora_ai_offline
    },
)

@Composable
private fun OfferPanel(offer: YavoraPanel.Offer, onAsk: () -> Unit, modifier: Modifier) {
    if (offer.small) {
        Column(modifier.fillMaxWidth()) {
            Text(stringResource(R.string.yavora_offer_small), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = onAsk, modifier = Modifier.heightIn(min = 48.dp)) { AskLabel() }
        }
        return
    }
    AppCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(R.string.yavora_offer_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            Text(
                stringResource(R.string.yavora_offer_text), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            FilledTonalButton(
                onClick = onAsk, modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) { AskLabel() }
        }
    }
}

@Composable
private fun AskLabel() {
    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(8.dp))
    Text(stringResource(R.string.yavora_ask_bggpt))
}

/** Условията преди първото питане. Отметката винаги започва празна; без нея нищо не се изпраща. */
@Composable
private fun ConsentPanel(panel: YavoraPanel.Consent, onAccept: () -> Unit, onDecline: () -> Unit, onTerms: () -> Unit, modifier: Modifier) {
    var checked by rememberSaveable(panel.id) { mutableStateOf(false) }
    var missing by rememberSaveable(panel.id) { mutableStateOf(false) }
    val errorText = stringResource(R.string.yavora_consent_error)
    AppCard(modifier.fillMaxWidth(), accent = true) {
        Column(Modifier.padding(16.dp)) {
            Column(Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                Text(stringResource(R.string.yavora_consent_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                Text(stringResource(R.string.yavora_consent_text), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
            }
            Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(R.string.yavora_consent_1, R.string.yavora_consent_2, R.string.yavora_consent_3, R.string.yavora_consent_4)
                    .forEach { ConsentPoint(stringResource(it)) }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp)
                    .toggleable(value = checked, role = Role.Checkbox, onValueChange = { checked = it; missing = false })
                    .semantics { if (missing) error(errorText) }
                    .heightIn(min = 48.dp).padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = checked, onCheckedChange = null)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.yavora_consent_check), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            }
            if (missing) {
                Text(
                    errorText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
        LinkButton(stringResource(R.string.yavora_consent_terms), external = true, onClick = onTerms)
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
            Button(onClick = { if (checked) onAccept() else missing = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.yavora_consent_accept))
            }
            TextButton(onClick = onDecline, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.yavora_consent_decline))
            }
        }
    }
}

@Composable
private fun ConsentPoint(text: String) = Row(Modifier.semantics(mergeDescendants = true) {}) {
    Text("•", style = MaterialTheme.typography.bodyMedium, color = LocalExtendedColors.current.gold)
    Spacer(Modifier.width(8.dp))
    Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
}

/** Стъпката с думи — под трите ромба. */
@Composable
internal fun stepLabel(step: YavoraStep): String = stringResource(
    when (step) {
        YavoraStep.SITE -> R.string.yavora_step_site
        YavoraStep.WIKI -> R.string.yavora_step_wiki
        YavoraStep.WRITE -> R.string.yavora_step_write
    },
)

/** Търсенето на темата в българската Уикипедия — както връзката на сайта. */
internal fun wikipediaSearch(article: String): String = "https://bg.wikipedia.org/w/index.php?search=" + Uri.encode(article)

private const val WIKIPEDIA = "https://bg.wikipedia.org/"
