package org.chyavorec.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.app.ui.theme.FolkTokens

/*
 * Групата редове — еднаква в „Още“ и „Моето“: редове един под друг с тънка пролука, горният и
 * долният — със заоблените ъгли на картата, вътрешните — с малки; над нея — етикет ([GroupLabel]).
 */

/**
 * Заглавието на група от карти или редове: шевичените бодове и главни букви ([SectionLabel]), в полето
 * на екрана, заглавие за TalkBack. [top] — по-малко само за първата група под лента или друго съдържание.
 */
@Composable
fun GroupLabel(text: String, modifier: Modifier = Modifier, top: Dp = AppSpacing.Section) = SectionLabel(
    text, modifier.padding(start = ScreenGutter, end = ScreenGutter, top = top, bottom = AppSpacing.Small).semantics { heading() },
)

/** [count] реда ([row] получава номера и формата му) в полетата на екрана. */
@Composable
fun ListGroup(count: Int, modifier: Modifier = Modifier, row: @Composable (index: Int, shape: RoundedCornerShape) -> Unit) {
    Column(modifier.fillMaxWidth().padding(horizontal = ScreenGutter), verticalArrangement = Arrangement.spacedBy(RowGap)) {
        repeat(count) { i ->
            val top = if (i == 0) FolkTokens.RadiusCard else InnerCorner
            val bottom = if (i == count - 1) FolkTokens.RadiusCard else InnerCorner
            row(i, RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom))
        }
    }
}

/**
 * Ред на група: [leading] (плочка или икона), заглавие с пояснение и стрелка. [isSelected] — отворен
 * отдясно на таблета: в тоналния контейнер с рамка и „избран“ за TalkBack.
 */
@Composable
fun GroupRow(
    title: String,
    subtitle: String?,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    leading: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isSelected) cs.secondaryContainer else cs.surfaceContainerHigh)
            .then(if (isSelected) Modifier.border(SelectedBorder, cs.primary, shape) else Modifier)
            .clickable(role = Role.Button, onClick = onClick)
            .then(if (isSelected) SelectedSemantics else Modifier)
            .heightIn(min = 56.dp)
            .padding(start = AppSpacing.Medium, end = AppSpacing.Small, top = AppSpacing.Small, bottom = AppSpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            // На цялата ширина: едноредов текст с многоточие иначе е по-тесен от абзаца си (и се брои за отрязан).
            Text(
                title, style = MaterialTheme.typography.titleMedium, color = if (isSelected) cs.onSecondaryContainer else cs.onSurface,
                maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth(),
            )
            subtitle?.let {
                Text(
                    it, style = MaterialTheme.typography.bodySmall, color = if (isSelected) cs.onSecondaryContainer else cs.onSurfaceVariant,
                    maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = cs.onSurfaceVariant)
    }
}

/** Пролуката между редовете и вътрешните им ъгли (външните — като на картите). */
private val RowGap = 2.dp
private val InnerCorner = 6.dp

/** Отвореният отдясно раздел е „избран“ за TalkBack (другите — без „не е избран“ на всеки ред). */
internal val SelectedSemantics = Modifier.semantics { selected = true }

/** Рамката на отметнатия (отворен отдясно на таблета) вход. */
internal val SelectedBorder = 1.5.dp
