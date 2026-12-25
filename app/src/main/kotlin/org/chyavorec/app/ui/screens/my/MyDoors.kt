package org.chyavorec.app.ui.screens.my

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.data.local.OTHER_CARD_HINT_MEMBER
import org.chyavorec.app.data.local.OTHER_CARD_HINT_READER
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.FolkIconPlate
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.cardBorder
import org.chyavorec.app.ui.components.darkTopHighlight
import org.chyavorec.app.ui.components.nightCloth
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.data.repository.CapabilitiesStatus

/*
 * Вълна 37 „hub“: „Моето“ за човек без вход — три врати: „Чета в библиотеката“ (примерната карта,
 * „Вход“ и „Добави читателска карта“ — както досега, със състоянията на входа), „Член съм на
 * читалището“ (входът в членската карта) и „Искам да стана член“ (заявлението). И поканата към
 * другата карта, когато е свързана само едната.
 */

/** Трите врати за гост. Всяка е отделна карта със своя цвят и шевица. */
@Composable
internal fun GuestDoors(
    caps: CapabilitiesStatus,
    onLogin: () -> Unit,
    onAddCard: () -> Unit,
    onRetry: () -> Unit,
    onMember: () -> Unit,
    onJoin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().padding(horizontal = ScreenGutter), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LibraryDoor(caps, onLogin, onAddCard, onRetry)
        Door(
            FolkIcons.Chitalishte, FolkMotif.ROSETTE,
            stringResource(R.string.hub37_door_member_title), stringResource(R.string.hub37_door_member_desc),
            container = cs.primaryContainer, content = cs.onPrimaryContainer,
            plate = cs.primary, onPlate = cs.onPrimary, onClick = onMember,
        )
        Door(
            FolkIcons.Membership, FolkMotif.RHOMBUS,
            stringResource(R.string.hub37_door_join_title), stringResource(R.string.hub37_door_join_desc),
            container = cs.tertiaryContainer, content = cs.onTertiaryContainer,
            plate = cs.tertiary, onPlate = cs.onTertiary, onClick = onJoin,
        )
    }
}

/** Заглавката на врата: шевица с иконата, заглавие и един ред описание. */
@Composable
private fun DoorHeader(icon: ImageVector, motif: FolkMotif, title: String, text: String, content: Color, plate: Color, onPlate: Color, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        FolkIconPlate(icon, motif, size = 52.dp, container = plate, content = onPlate)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = content, modifier = Modifier.semantics { heading() })
            Text(text, style = MaterialTheme.typography.bodyMedium, color = content.copy(alpha = 0.85f), modifier = Modifier.padding(top = 2.dp))
        }
    }
}

/** Врата-бутон (цялата карта води към [onClick]). */
@Composable
private fun Door(
    icon: ImageVector,
    motif: FolkMotif,
    title: String,
    text: String,
    container: Color,
    content: Color,
    plate: Color,
    onPlate: Color,
    onClick: () -> Unit,
) {
    val shape = MaterialTheme.shapes.medium
    Surface(
        onClick = onClick, shape = shape, color = container, contentColor = content,
        modifier = Modifier.fillMaxWidth().darkTopHighlight(shape),
    ) {
        Row(Modifier.heightIn(min = 88.dp).padding(start = 16.dp, end = 10.dp, top = 16.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            DoorHeader(icon, motif, title, text, content, plate, onPlate, Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = content)
        }
    }
}

/**
 * „Чета в библиотеката“: примерната карта (малка), „Вход“ и „Добави читателска карта“. Без връзка /
 * входът не е включен — както досега: добавяне на карта и кратката бележка (с „Опитай отново“).
 */
@Composable
private fun LibraryDoor(caps: CapabilitiesStatus, onLogin: () -> Unit, onAddCard: () -> Unit, onRetry: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val canLogin = caps is CapabilitiesStatus.Known && caps.caps.login
    Surface(
        shape = shape, color = cs.surfaceContainerLow, border = cardBorder(),
        modifier = Modifier.fillMaxWidth().darkTopHighlight(shape).nightCloth(shape),
    ) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            DoorHeader(
                FolkIcons.Books, FolkMotif.RHOMBUS,
                stringResource(R.string.hub37_door_library_title), stringResource(R.string.hub37_door_library_desc),
                content = cs.onSurface, plate = cs.primaryContainer, onPlate = cs.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            SampleCardPreview(maxWidth = 220.dp)
            Spacer(Modifier.height(12.dp))
            when {
                canLogin -> Column(Modifier.widthIn(max = 420.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Button(onClick = onLogin, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                        Icon(Icons.AutoMirrored.Outlined.Login, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.action_login))
                    }
                    Text(
                        stringResource(R.string.guest_pin_note), style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp),
                    )
                    TextButton(onClick = onAddCard, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.action_add_card)) }
                }
                // Без връзка не знаем дали входът е включен — не казваме „не е включен“.
                caps is CapabilitiesStatus.Failed -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    DoorAddCardButton(onAddCard)
                    InlineNotice(
                        Icons.Outlined.CloudOff, stringResource(R.string.login_caps_failed_short),
                        actionLabel = stringResource(R.string.action_retry), onAction = onRetry,
                    )
                }
                // Входът не е включен: вместо вход — дигиталната карта.
                caps is CapabilitiesStatus.Known -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    DoorAddCardButton(onAddCard)
                    InlineNotice(Icons.Outlined.Info, stringResource(R.string.na_login))
                }
                // Още се пита (обикновено от кеша — за миг): само добавянето на карта.
                else -> TextButton(onClick = onAddCard, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.action_add_card)) }
            }
        }
    }
}

@Composable
private fun DoorAddCardButton(onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp)) {
        Icon(Icons.Outlined.Badge, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.action_add_card))
    }
    Spacer(Modifier.height(12.dp))
}

/**
 * „Имаш и другата карта?“ — когато е свързана само едната: читателят — „Член си и на читалището?“
 * (→ членската карта), членът — „Четеш и в библиотеката?“ (→ вход, и „Добави карта“). Скрива се с
 * „×“ завинаги (само на телефона). Докато настройката не е прочетена — скрита (без мигване).
 */
@Composable
internal fun OtherCardHint(member: Boolean, navigate: (String) -> Unit, modifier: Modifier = Modifier) {
    val settings = LocalAppContainer.current.settings
    val kind = if (member) OTHER_CARD_HINT_READER else OTHER_CARD_HINT_MEMBER
    val dismissed by settings.otherCardHintsDismissed.collectAsStateWithLifecycle(initialValue = AllOtherCardHints)
    if (kind in dismissed) return
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val open = {
        navigate(if (member) Routes.LOGIN else Routes.MEMBER_CARD)
    }
    Surface(
        shape = shape, color = cs.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth().padding(horizontal = ScreenGutter),
    ) {
        Row(Modifier.padding(start = 4.dp, end = 0.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                TextButton(onClick = open, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(
                        if (member) FolkIcons.Card else FolkIcons.Chitalishte, null,
                        tint = cs.primary, modifier = Modifier.padding(end = 10.dp),
                    )
                    Text(
                        stringResource(if (member) R.string.hub37_hint_reader else R.string.hub37_hint_member),
                        style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f, fill = false),
                    )
                }
                if (member) {
                    TextButton(
                        onClick = { navigate(Routes.CARD) },
                        modifier = Modifier.padding(start = 34.dp).heightIn(min = 48.dp),
                    ) { Text(stringResource(R.string.hub37_hint_add_card)) }
                }
            }
            AppIconButton(
                Icons.Outlined.Close, stringResource(R.string.hub37_hint_dismiss),
                onClick = { scope.launch { settings.dismissOtherCardHint(kind) } },
            )
        }
    }
}

/** До прочитането на настройката — все едно и двете покани са скрити. */
private val AllOtherCardHints = setOf(OTHER_CARD_HINT_MEMBER, OTHER_CARD_HINT_READER)
