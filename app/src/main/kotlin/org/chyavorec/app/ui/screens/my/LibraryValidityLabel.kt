package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.components.LibraryContactSheet
import org.chyavorec.app.ui.components.STATUS_PILL_ALPHA
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.Contacts
import org.chyavorec.domain.model.LibraryValidity

/** Как изглежда състоянието: иконата и текстът казват същото като цвета (никога само цвят). */
private class ValidityLook(
    val icon: ImageVector,
    val color: Color,
    val text: String,
    /** Втори ред — датата, когато първият казва колко дни остават. */
    val detail: String? = null,
    /** Казаното от екранния четец — с датата с думи (на екрана е кратка, за да не се пренася). */
    val spoken: String = text,
    val renew: Boolean = true,
    /** Скоро изтича или е изтекла — „Как се подновява“ е по-силно. */
    val urgent: Boolean = false,
)

@Composable
private fun validityLook(validity: LibraryValidity): ValidityLook? {
    val ext = LocalExtendedColors.current
    val context = LocalContext.current
    return when (validity) {
        is LibraryValidity.Valid -> ValidityLook(
            Icons.Outlined.CheckCircle, ext.ok,
            text = validity.until?.let { stringResource(R.string.hub38_valid_until, Formatters.shortDate(context, it)) } ?: stringResource(R.string.hub38_valid),
            spoken = validity.until?.let { stringResource(R.string.hub38_valid_until, Formatters.date(context, it)) } ?: stringResource(R.string.hub38_valid),
        )
        is LibraryValidity.Expiring -> {
            val left = when (val days = validity.daysLeft) {
                0 -> stringResource(R.string.hub38_expires_today)
                1 -> stringResource(R.string.hub38_expires_tomorrow)
                else -> pluralStringResource(R.plurals.hub38_expires_in, days, days)
            }
            ValidityLook(
                Icons.Outlined.Schedule, ext.warn,
                text = left,
                detail = stringResource(R.string.hub38_valid_until, Formatters.shortDate(context, validity.until)),
                spoken = left + ". " + stringResource(R.string.hub38_valid_until, Formatters.date(context, validity.until)),
                urgent = true,
            )
        }
        is LibraryValidity.Expired -> ValidityLook(
            Icons.Outlined.ErrorOutline, ext.bad,
            text = validity.on?.let { stringResource(R.string.hub38_expired_on, Formatters.shortDate(context, it)) } ?: stringResource(R.string.hub38_expired),
            spoken = validity.on?.let { stringResource(R.string.hub38_expired_on, Formatters.date(context, it)) } ?: stringResource(R.string.hub38_expired),
            urgent = true,
        )
        LibraryValidity.Suspended -> ValidityLook(Icons.Outlined.Block, ext.warn, stringResource(R.string.hub38_suspended), renew = false)
        LibraryValidity.Unknown -> null
    }
}

/**
 * Валидността на читателската карта — етикет под нея (вместо „Активно“ върху картата и отделния ред
 * с дългата дата): „Валидна до 30.06.2027“ (зелено), „Изтича след 9 дни“ с датата отдолу
 * (кехлибарено) или „Изтекла на …“ (червено), винаги с икона; до него — „Как се подновява“. Целият
 * ред води към „Членство в библиотеката“. Без данни — само тихият ред към същия екран.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LibraryValidityLabel(validity: LibraryValidity, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val look = validityLook(validity)
    // Едно изречение за екранния четец: коя карта, до кога и какво отваря редът.
    val card = stringResource(R.string.my_card)
    val renew = stringResource(R.string.hub38_how_to_renew)
    val description = look?.let { listOfNotNull(card, it.spoken, renew.takeIf { _ -> look.renew }).joinToString(". ") }
    Surface(
        onClick = onOpen,
        shape = MaterialTheme.shapes.medium,
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth().padding(horizontal = ScreenGutter).semantics {
            role = Role.Button
            description?.let { contentDescription = it }
        },
    ) {
        Row(Modifier.heightIn(min = 48.dp).padding(end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (look == null) {
                Icon(FolkIcons.Membership, null, tint = LocalExtendedColors.current.gold, modifier = Modifier.padding(start = 8.dp).size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    stringResource(R.string.hub37_library_status), style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            } else {
                // Тясно място или едър шрифт: „Как се подновява“ минава под етикета, датата не се пренася.
                FlowRow(
                    Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    ValidityPill(look, Modifier.align(Alignment.CenterVertically).padding(end = 8.dp))
                    if (look.renew) {
                        Text(
                            renew, style = MaterialTheme.typography.labelLarge,
                            color = if (look.urgent) cs.primary else cs.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterVertically).padding(vertical = 4.dp),
                        )
                    }
                }
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = if (look?.urgent == true) cs.primary else cs.onSurfaceVariant)
        }
    }
}

@Composable
private fun ValidityPill(look: ValidityLook, modifier: Modifier) {
    Row(
        modifier.background(look.color.copy(alpha = STATUS_PILL_ALPHA), MaterialTheme.shapes.medium).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(look.icon, null, tint = look.color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(look.text, style = MaterialTheme.typography.titleSmall, color = look.color)
            look.detail?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = look.color) }
        }
    }
}

/**
 * „Как се подновява“ на екрана „Членство в библиотеката“: че става в библиотеката, и „Попитай
 * библиотеката“ (обаждане или имейл от контактите — [LibraryContactSheet]).
 */
@Composable
internal fun LibraryRenewNote(modifier: Modifier = Modifier) {
    var ask by rememberSaveable { mutableStateOf(false) }
    InlineNotice(
        Icons.Outlined.Info, stringResource(R.string.hub38_renew_note), modifier,
        actionLabel = stringResource(R.string.book_ask_library), actionIcon = null, onAction = { ask = true },
    )
    if (ask) {
        val c = LocalAppContainer.current
        val contacts by produceState<Contacts?>(null, c) {
            val fromSite = (c.siteRepository.contacts(false) as? Outcome.Success)?.value?.data
            value = fromSite?.takeIf { it.phones.isNotEmpty() || it.emails.isNotEmpty() } ?: c.fallbackContacts
        }
        LibraryContactSheet(
            title = stringResource(R.string.book_ask_library), text = stringResource(R.string.hub38_renew_note), contacts = contacts,
            onDismiss = { ask = false }, emailSubject = stringResource(R.string.hub38_renew_subject),
        )
    }
}
