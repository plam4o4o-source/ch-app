package org.chyavorec.app.ui.screens.member

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.FolkIconPlate
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.events.EventDates
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.EventsRepository
import org.chyavorec.domain.model.AppMessage
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.MessageAudience
import java.time.Instant

/** Връзката към заявлението за членство — отваря формата в приложението (или в сайта). */
internal const val MEMBERSHIP_JOIN_URL = "https://chyavorec.org/chlenstvo"

/** „За членове“ под картата: последните съобщения само за членове и следващите събития. */
@Immutable
data class MembersCornerUi(val messages: List<AppMessage> = emptyList(), val events: List<Event> = emptyList()) {
    val isEmpty: Boolean get() = messages.isEmpty() && events.isEmpty()
}

/**
 * Данните за „За членове“ — само от съществуващите хранилища и кешовете им (без нови адреси):
 * съобщенията от [messages] (общата кутия; опресняването [refreshMessages] ползва кеша, докато е
 * свеж) и събитията от [events] (първо кешът, после обичайното опресняване).
 */
class MembersCornerViewModel(
    messages: StateFlow<List<AppMessage>>,
    private val refreshMessages: suspend () -> Unit,
    private val events: EventsRepository,
) : ViewModel() {
    private val upcoming = MutableStateFlow<List<Event>>(emptyList())

    val ui: StateFlow<MembersCornerUi> = combine(messages, upcoming) { m, e -> MembersCornerUi(forMembers(m), e) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, MembersCornerUi(forMembers(messages.value)))

    init {
        viewModelScope.launch {
            events.cachedCurrent()?.data?.let { upcoming.value = next(it) }
            val fresh = events.events(force = false)
            if (fresh is Outcome.Success) upcoming.value = next(fresh.value.data)
        }
        // Членът вече е „член“ и за съобщенията — опресняването (от кеша, ако е свеж) ги добавя.
        viewModelScope.launch { refreshMessages() }
    }

    companion object {
        const val MAX_MESSAGES = 3
        const val MAX_EVENTS = 3

        /** Съобщенията само за членове (без личните от библиотеката), най-новите първо. */
        fun forMembers(all: List<AppMessage>): List<AppMessage> = all
            .filter { it.audience == MessageAudience.MEMBERS && !it.personal }
            .sortedByDescending { m -> runCatching { Instant.parse(m.createdAt) }.getOrDefault(Instant.EPOCH) }
            .take(MAX_MESSAGES)

        /** Следващите събития: списъкът на хранилището е вече без миналите и подреден. */
        fun next(events: List<Event>): List<Event> = events.take(MAX_EVENTS)
    }
}

@Composable
internal fun membersCornerViewModel(): MembersCornerViewModel = appViewModel(key = "members-corner") { c ->
    MembersCornerViewModel(c.messages.messages, { c.messages.refresh(force = false, includePersonal = false) }, c.eventsRepository)
}

/**
 * „За членове“: до три съобщения само за членове (→ съобщението) и следващите три събития на
 * читалището (→ събитието). Празна част не се показва; без нищо — и заглавието.
 */
@Composable
internal fun MembersCorner(ui: MembersCornerUi, onNavigate: (String) -> Unit, modifier: Modifier = Modifier) {
    if (ui.isEmpty) return
    val context = LocalContext.current
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(stringResource(R.string.members_corner_title), Modifier.padding(top = 8.dp).semantics { heading() })
        if (ui.messages.isNotEmpty()) {
            CornerSubtitle(stringResource(R.string.members_corner_messages))
            AppCard(Modifier.fillMaxWidth()) {
                ui.messages.forEachIndexed { i, m ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    CornerRow(
                        title = m.title,
                        detail = Formatters.date(context, m.createdAt),
                        onClick = { onNavigate(Routes.message(m.id)) },
                        leading = {
                            Icon(FolkIcons.Messages, null, Modifier.size(28.dp), tint = LocalExtendedColors.current.gold)
                        },
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                TextButton(
                    onClick = { onNavigate(Routes.MESSAGES) },
                    modifier = Modifier.align(Alignment.End).padding(horizontal = 8.dp).heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.members_corner_all_messages))
                }
            }
        }
        if (ui.events.isNotEmpty()) {
            CornerSubtitle(stringResource(R.string.members_corner_events))
            AppCard(Modifier.fillMaxWidth()) {
                ui.events.forEachIndexed { i, e ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    CornerRow(
                        title = e.title,
                        detail = listOfNotNull(EventDates.labelWithTime(context, e, ", "), e.place?.takeIf { it.isNotBlank() }).joinToString(" · ").ifBlank { null },
                        onClick = { onNavigate(Routes.event(e.id)) },
                        leading = { EventDateBadge(e) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CornerSubtitle(text: String) {
    Text(
        text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp).semantics { heading() },
    )
}

/** Ред: знак, заглавие и подробност; цял ред е едно докосване и един елемент за TalkBack. */
@Composable
private fun CornerRow(title: String, detail: String?, onClick: () -> Unit, leading: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
            detail?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
            }
        }
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Листчето с деня и месеца (датата е и в реда — за TalkBack листчето мълчи). */
@Composable
private fun EventDateBadge(e: Event) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier
            .widthIn(min = 48.dp)
            .background(cs.secondaryContainer, MaterialTheme.shapes.small)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .clearAndSetSemantics { },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(EventDates.badgeDays(e) ?: "—", style = MaterialTheme.typography.titleMedium, color = cs.onSecondaryContainer, textAlign = TextAlign.Center)
        EventDates.badgeMonth(context, e)?.let {
            Text(it.uppercase(), style = MaterialTheme.typography.labelSmall, color = cs.onSecondaryContainer)
        }
    }
}

/**
 * „Покани приятел да стане член“: споделяне (системният избор) на кратък текст с връзката към
 * заявлението — нищо лично (без име и номер); и „Попълни заявление тук“ — формата в приложението.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun InviteFriendCard(onInvite: () -> Unit, onFillHere: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    AppCard(modifier.fillMaxWidth(), color = cs.secondaryContainer) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FolkIconPlate(
                    FolkIcons.Membership, FolkMotif.ROSETTE, Modifier.clearAndSetSemantics { }, size = 48.dp,
                    container = cs.surfaceContainerLowest, content = cs.onSecondaryContainer,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    stringResource(R.string.member_invite_title), style = MaterialTheme.typography.titleMedium, color = cs.onSecondaryContainer,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
            }
            Text(stringResource(R.string.member_invite_text), style = MaterialTheme.typography.bodyMedium, color = cs.onSecondaryContainer)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(onClick = onInvite, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Outlined.Share, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.member_invite_share))
                }
                TextButton(onClick = onFillHere, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.member_invite_fill_here), color = cs.onSecondaryContainer)
                }
            }
        }
    }
}
