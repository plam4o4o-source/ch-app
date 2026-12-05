package org.chyavorec.app.ui.screens.my

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.data.local.WantToReadEntity
import org.chyavorec.app.ui.components.AvailableMark
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.components.BookStatusPill
import org.chyavorec.app.ui.components.adaptiveCellWidth
import org.chyavorec.app.ui.components.bookCoverShared
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.domain.model.BookStatus

/*
 * „Искам да прочета“ на таблет: кориците в мрежа (като рафт), под всяка — заглавие, автор,
 * наличност и „⋮“. Същите действия като в реда на телефона: докосване — книгата, плъзгане
 * настрани или „Премахни“ — маха я, „Кажи ми“ — и като действия за екранния четец.
 */

/** Най-тясната клетка на мрежата. */
private val TileMinWidth = 148.dp
private val GridGap = 8.dp
private val GridEdge = 12.dp

/** Вътрешният отстъп на плочката — кориците и текстът са на [GridEdge] + толкова от ръба (20 dp, като в списъка). */
private val TilePadding = 8.dp

@Composable
internal fun WantToReadGrid(
    ui: WantToReadUi,
    width: Dp,
    onOpen: (WantToReadEntity) -> Unit,
    onToggleNotify: (WantToReadEntity) -> Unit,
    onRemove: (WantToReadEntity) -> Unit,
) {
    val cell = adaptiveCellWidth(width - GridEdge * 2, TileMinWidth, GridGap)
    val catalogRead = ui.generatedOn != null
    LazyVerticalGrid(
        columns = GridCells.Adaptive(TileMinWidth),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = GridEdge, end = GridEdge, bottom = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(GridGap),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item("header", span = { GridItemSpan(maxLineSpan) }) { WantToReadHeader(ui.generatedOn, horizontal = TilePadding) }
        items(ui.rows, key = { it.saved.inv }) { row ->
            SwipeToRemove(onRemove = { onRemove(row.saved) }, modifier = Modifier.animateItem().clip(MaterialTheme.shapes.medium)) {
                WantToReadTile(
                    row, catalogRead, coverWidth = cell - TilePadding * 2,
                    onOpen = { onOpen(row.saved) },
                    onToggleNotify = { onToggleNotify(row.saved) },
                    onRemove = { onRemove(row.saved) },
                )
            }
        }
    }
}

@Composable
private fun WantToReadTile(
    row: WantToReadRow,
    catalogRead: Boolean,
    coverWidth: Dp,
    onOpen: () -> Unit,
    onToggleNotify: () -> Unit,
    onRemove: () -> Unit,
) {
    val saved = row.saved
    val reduced = rememberReducedMotion()
    val status = wantStatus(row, catalogRead)
    val canNotify = canNotify(status, saved)
    val removeLabel = stringResource(R.string.want_remove)
    val notifyLabel = stringResource(if (saved.notifyWhenAvailable) R.string.want_notify_stop else R.string.want_notify)
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onOpen)
            .padding(TilePadding)
            .semantics {
                customActions = listOfNotNull(
                    CustomAccessibilityAction(removeLabel) { onRemove(); true },
                    if (canNotify) CustomAccessibilityAction(notifyLabel) { onToggleNotify(); true } else null,
                )
            },
    ) {
        BookCover(
            row.shown, width = coverWidth, showStatusDot = false,
            modifier = Modifier.align(Alignment.CenterHorizontally).bookCoverShared(saved.inv), decorative = true,
        )
        Spacer(Modifier.height(6.dp))
        // Заглавието и авторът — до „⋮“; наличността — на свой ред под тях (етикетът не се пречупва).
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f).padding(top = 4.dp)) {
                Text(saved.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (saved.author.isNotBlank()) {
                    Text(
                        saved.author, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            WantToReadMenu(saved, canNotify, onToggleNotify, onRemove)
        }
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AnimatedContent(status, Modifier.align(Alignment.CenterVertically), transitionSpec = { stateChange(reduced) }, label = "want-status") { st ->
                when (st) {
                    null -> Text(
                        stringResource(R.string.want_missing), style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    BookStatus.AVAILABLE -> AvailableMark()
                    else -> BookStatusPill(st)
                }
            }
            if (saved.notifyWhenAvailable) {
                Icon(
                    Icons.Outlined.NotificationsActive, contentDescription = stringResource(R.string.want_notify_on),
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.CenterVertically).size(18.dp),
                )
            }
        }
    }
}
