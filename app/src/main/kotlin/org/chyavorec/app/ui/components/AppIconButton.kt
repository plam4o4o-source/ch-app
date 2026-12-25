package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity

/**
 * Бутон само с икона: [label] е и името за екранния четец, и подсказката при задържане (или при
 * посочване с мишка и фокус от клавиатура). Всички бутони само с икона минават оттук —
 * `FolkTokensTest` следи за голи `IconButton(`.
 */
@Composable
fun AppIconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** Без цвят — цветът на бутона (с приглушения за изключен). */
    tint: Color = Color.Unspecified,
) {
    AppIconButton(label, onClick, modifier, enabled) {
        if (tint.isSpecified) Icon(icon, contentDescription = label, tint = tint) else Icon(icon, contentDescription = label)
    }
}

/** Същият бутон със своя картинка (отметка, значка с брой, индикатор) — името [label] стои и на нея. */
@Composable
fun AppIconButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    AppTooltip(label, modifier) { IconButton(onClick = onClick, enabled = enabled, content = content) }
}

/**
 * Подсказката на Material 3 (plain tooltip) над бутон само с икона [content]. [modifier] е на мястото
 * на бутона (подравняване, отстъп) — не му се дава отделно. С екранен четец подсказката я няма: името
 * на бутона вече е прочетено и не бива да се чуе втори път. Задържането не натиска бутона ([holdIsNotATap]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTooltip(label: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val hold = !rememberIsTouchExplorationEnabled()
    // TooltipBox не дава модификатора на най-външната си кутия — подравняването би се изгубило.
    Box(modifier.holdIsNotATap(hold), propagateMinConstraints = true) {
        TooltipBox(
            positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
            tooltip = {
                // Отделен прозорец: „Размер на текста“ от приложението се връща оттук.
                KeepDensity(density) { PlainTooltip { Text(label, style = MaterialTheme.typography.bodyMedium) } }
            },
            state = rememberTooltipState(),
            enableUserInput = hold,
            content = content,
        )
    }
}
