package org.chyavorec.app.ui.screens.events

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AppButton
import org.chyavorec.app.ui.components.ButtonIcon
import org.chyavorec.app.ui.components.FolkIconPlate
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.LocalExtendedColors

/**
 * Действията на събитието: едно основно (добави в календара), плочки с етикет под тях —
 * напомняне и маршрут — и „Виж публикацията“ ([ownPost]; иначе „Отвори в сайта“) като обикновена текстова връзка
 * (помощно действие, не плочка). Споделянето е в горната лента. Всяко е поне 48 dp.
 */
@Composable
internal fun EventActions(
    showCalendar: Boolean,
    onCalendar: () -> Unit,
    showReminder: Boolean,
    hasReminder: Boolean,
    onReminder: () -> Unit,
    showRoute: Boolean,
    onRoute: () -> Unit,
    ownPost: Boolean,
    onSource: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (showCalendar) {
            AppButton(onClick = onCalendar, modifier = Modifier.fillMaxWidth(), prominent = true) {
                ButtonIcon(Icons.Outlined.CalendarMonth)
                Text(stringResource(R.string.event_add_calendar))
            }
        }
        // При едър шрифт колоните не побират етикетите — те са отделни редове на цялата ширина
        // (плочката отляво, текстът до нея).
        val wide = LocalDensity.current.fontScale >= WIDE_ACTIONS_FONT_SCALE
        // Звънчето и маршрутът — от набора „Бод“, в осморъките плочки.
        val reminderLabel = stringResource(if (hasReminder) R.string.event_remove_reminder else R.string.event_remind)
        val routeLabel = stringResource(R.string.notif_action_route)
        if (wide) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (showReminder) WideAction(FolkIcons.Notifications, reminderLabel, onReminder, active = hasReminder)
                if (showRoute) WideAction(FolkIcons.Pin, routeLabel, onRoute)
            }
        } else if (showReminder || showRoute) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                if (showReminder) RoundAction(FolkIcons.Notifications, reminderLabel, onReminder, active = hasReminder)
                if (showRoute) RoundAction(FolkIcons.Pin, routeLabel, onRoute)
            }
        }
        SourceLink(stringResource(if (ownPost) R.string.event_source else R.string.action_open_site), onSource, Modifier.align(if (wide) Alignment.Start else Alignment.CenterHorizontally))
    }
}

/** Текстова връзка с малка стрелка навън. */
@Composable
private fun SourceLink(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier = modifier.heightIn(min = 48.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.width(6.dp))
        Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
    }
}

/** От този мащаб на шрифта действията са редове на цялата ширина, не колони. */
internal const val WIDE_ACTIONS_FONT_SCALE = 1.3f

/** Бутон-плочка (56 dp) с етикет вдясно от нея — ред на цялата ширина при едър шрифт. */
@Composable
private fun WideAction(icon: ImageVector, label: String, onClick: () -> Unit, active: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ActionCircle(icon, active)
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
    }
}

/**
 * Бутон-плочка (56 dp) с етикет под нея: плочките делят реда поравно, а докосваемият стълб
 * (по ширината на етикета) е в средата на своя дял и се чете като бутон.
 */
@Composable
private fun RowScope.RoundAction(icon: ImageVector, label: String, onClick: () -> Unit, active: Boolean = false) {
    // Ширината расте с шрифта (112 dp при 1.0), иначе „Напомни ми“ се къса насред думата.
    val maxWidth = (112 * LocalDensity.current.fontScale.coerceIn(1f, 2f)).dp
    Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(min = 72.dp, max = maxWidth).clip(MaterialTheme.shapes.medium)
                .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ActionCircle(icon, active)
            Spacer(Modifier.height(6.dp))
            Text(
                label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center, maxLines = 3,
            )
        }
    }
}

/**
 * Плочката на действието — същата като навсякъде, където икона стои над етикет: осморъка
 * (събитията са на читалището). Включеното напомняне е плътно злато.
 */
@Composable
private fun ActionCircle(icon: ImageVector, active: Boolean) {
    if (active) FolkIconPlate(icon, FolkMotif.ROSETTE, size = 56.dp, container = LocalExtendedColors.current.gold, content = Brand.Ink)
    else FolkIconPlate(icon, FolkMotif.ROSETTE, size = 56.dp)
}
