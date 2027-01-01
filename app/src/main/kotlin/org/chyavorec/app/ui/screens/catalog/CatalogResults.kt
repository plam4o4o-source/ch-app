package org.chyavorec.app.ui.screens.catalog

import org.chyavorec.app.ui.components.AppOutlinedButton
import org.chyavorec.domain.model.BookStatus
import org.chyavorec.app.ui.theme.LocalExtendedColors
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import org.chyavorec.app.ui.components.animateEntrance
import org.chyavorec.app.ui.components.bookCoverShared
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.underBarPadding
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.components.BookStatusPill
import androidx.compose.ui.draw.clip
import org.chyavorec.app.util.rememberDataLabels
import org.chyavorec.domain.model.CatalogBook
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.IntState
import org.chyavorec.data.catalog.CatalogTitle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

/** Назад от книга: в първия кадър само редът ѝ, после всеки втори от другите, после всички (виж [CatalogScreen]). */
internal const val RETURN_FIRST = 0
internal const val RETURN_HALF = 1
internal const val RETURN_ALL = 2

/**
 * Списъкът с резултатите в каталога. Прескача се цял, когато страницата е същата (нова заявка със
 * същите резултати — напр. още една буква, преди търсенето да е свършило), а при нова страница —
 * редовете със същата книга: [onOpen] и [standIn] трябва да са едни и същи (запомнени) функции, а
 * ламбдата на реда държи само тях и книгата. [returnStage] — етапът при връщане от книга (RETURN_*):
 * [standIn] дава височината (px) на празното място вместо реда или null. [row] — самият ред (за тестове):
 * вторият аргумент е дали корицата е пълна (виж [ArrivingRows]). [selectedInv] — книгата, отворена
 * отдясно на списъка (таблет): редът ѝ е отбелязан.
 */
@Composable
internal fun CatalogResultList(
    page: List<CatalogTitle>,
    canLoadMore: Boolean,
    listState: LazyListState,
    header: @Composable () -> Unit,
    staggered: Int,
    returnStage: IntState,
    standIn: (CatalogBook) -> Int?,
    onOpen: (CatalogBook) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    selectedInv: Long? = null,
    row: @Composable (CatalogTitle, Boolean, () -> Unit, Modifier) -> Unit = { t, filled, onClick, m ->
        BookListItem(t.book, onClick, m, coverFilled = filled, copies = t.copies, onShelf = t.onShelf, isSelected = t.book.inv == selectedInv)
    },
) {
    val density = LocalDensity.current
    // Нови резултати в показания списък: новите редове в кадъра на смяната са с празна корица (виж ArrivingRows).
    val arriving = remember { ArrivingRows() }
    androidx.compose.runtime.SideEffect { arriving.show(page) }
    LaunchedEffect(page) { withFrameNanos { arriving.settle(page) } }
    LazyColumn(modifier, state = listState, contentPadding = underBarPadding(bottom = 24.dp)) {
        item(contentType = "header") { header() }
        // Ред на заглавие (екземплярите му са един ред); ключът — показаният екземпляр, който отваря книгата.
        itemsIndexed(page, key = { _, t -> t.book.inv }, contentType = { _, _ -> "book" }) { i, t ->
            val b = t.book
            // Махнатите редове (ново търсене при писане, подредба) изчезват веднага, без избледняване:
            // иначе остават в композицията, докато избледнеят, и новите редове не могат да заемат
            // местата им наново (строят се изцяло) — кадърът със сменените резултати е по-дълъг.
            val animation = Modifier.animateItem(fadeOutSpec = null)
            val stage = returnStage.intValue
            val standInPx = if (stage == RETURN_FIRST || (stage == RETURN_HALF && i % 2 == 1)) standIn(b) else null
            if (standInPx != null) {
                Spacer(animation.fillMaxWidth().height(with(density) { standInPx.toDp() }))
            } else {
                var filled by remember { mutableStateOf(!arriving.isArriving(page)) }
                if (!filled) LaunchedEffect(Unit) { withFrameNanos { filled = true } }
                row(t, filled, { onOpen(b) }, animation.animateEntrance(i, maxStaggered = staggered))
            }
        }
        if (canLoadMore) {
            item(contentType = "more") {
                AppOutlinedButton(onClick = onLoadMore, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(stringResource(R.string.action_load_more))
                }
            }
        }
    }
}

/**
 * Нови резултати в показания списък (буква в търсенето, филтър, подредба): редовете, построени в
 * кадъра, в който страницата се сменя (до ~7 видими), са с празна корица — само основата ѝ (същият
 * размер, цвят и рамка); заглавието, авторът и лентата върху нея, както и истинската корица, идват в
 * следващия кадър. Иначе всички нови редове с кориците се строят в един кадър от 20–35 ms (на
 * емулатор). Височината на реда не се променя (корицата е с твърд размер), а новите редове и без това
 * се появяват с избледняване (animateItem) — разликата не се вижда; за екранния четец корицата е
 * украса (текстът е до нея). Първата показана страница (влизане в раздела, връщане от книга) и
 * редовете при превъртане — веднага цели.
 */
internal class ArrivingRows {
    private var shown: List<*>? = null
    private var arriving: List<*>? = null

    /** След всяка композиция на списъка: друга страница от показаната — новите ѝ редове закъсняват. */
    fun show(page: List<*>) {
        val before = shown
        if (before != null && before != page) arriving = page
        shown = page
    }

    /** В началото на следващия кадър: редовете, построени оттук нататък, са веднага цели. */
    fun settle(page: List<*>) {
        if (arriving === page) arriving = null
    }

    /** Дали ред, построен сега за [page], да вземе корицата в следващия кадър. */
    fun isArriving(page: List<*>): Boolean = arriving === page
}

/**
 * Ред в каталога (~80 dp). Наличността е тиха: при налична книга — точка и „налична“
 * в реда с данните; цветен етикет има само книга, която не е на рафта (жълт/червен).
 * Статусът е и текст, затова цветната лента под корицата тук не е нужна.
 * [copies] > 1 — заглавие с няколко екземпляра (един ред в списъка): „3 екземпляра · 2 на рафта“
 * вместо „налична“; етикет има само ако никой от тях не е на рафта ([onShelf] = 0).
 * [isSelected] — книгата е отворена отдясно (таблет): отбелязана като разделите в „Още“.
 */
@Composable
fun BookListItem(
    b: CatalogBook,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    coverFilled: Boolean = true,
    copies: Int = 1,
    onShelf: Int = if (b.available) 1 else 0,
    isSelected: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val available = if (copies > 1) onShelf > 0 else b.status == BookStatus.AVAILABLE
    Row(
        modifier.fillMaxWidth()
            // Отбелязаният ред е със същия размер — съдържанието му не се мести.
            .then(
                if (isSelected) Modifier.padding(horizontal = SelectedRowInset).clip(shape).background(cs.secondaryContainer).border(1.5.dp, cs.primary, shape)
                else Modifier,
            )
            .clickable(onClick = onClick)
            // „Избрана“ и за TalkBack — само отворената (другите — без „не е избрана“ на всеки ред).
            .then(if (isSelected) Modifier.semantics { selected = true } else Modifier)
            .padding(horizontal = if (isSelected) 16.dp - SelectedRowInset else 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BookCover(b, width = 50.dp, showStatusDot = false, modifier = Modifier.bookCoverShared(b.inv), decorative = true, filled = coverFilled)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            val muted = if (isSelected) cs.onSecondaryContainer else cs.onSurfaceVariant
            Text(
                b.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis,
                color = if (isSelected) cs.onSecondaryContainer else Color.Unspecified,
            )
            if (b.author.isNotBlank()) {
                Text(b.author, style = MaterialTheme.typography.bodyMedium, color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            val labels = rememberDataLabels()
            val meta = listOf(b.year, labels.docType(b.docType), labels.department(b.department)).filter { it.isNotBlank() }.joinToString(" · ")
            val ok = if (isSelected) cs.onSecondaryContainer else LocalExtendedColors.current.ok
            val copiesText = if (copies > 1) pluralStringResource(R.plurals.book_copies, copies, copies) else null
            val shelfText = when {
                copies > 1 && onShelf > 0 -> pluralStringResource(R.plurals.catalog_copies_on_shelf, onShelf, onShelf)
                available -> stringResource(R.string.status_available).lowercase()
                else -> null
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (available) {
                    Spacer(Modifier.size(6.dp).background(ok, CircleShape))
                    Spacer(Modifier.width(5.dp))
                }
                // Един ред: броят екземпляри и колко са на рафта първи, данните след тях (те се съкращават).
                val line = remember(copiesText, shelfText, meta, ok, muted) {
                    buildAnnotatedString {
                        if (copiesText != null) withStyle(SpanStyle(color = muted)) { append(copiesText) }
                        if (shelfText != null) {
                            if (copiesText != null) withStyle(SpanStyle(color = muted)) { append(" · ") }
                            withStyle(SpanStyle(color = ok)) { append(shelfText) }
                        }
                        if (meta.isNotEmpty()) withStyle(SpanStyle(color = muted)) {
                            if (copiesText != null || shelfText != null) append("  ·  ")
                            append(meta)
                        }
                    }
                }
                Text(line, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            // Полупрозрачен върху червеникавия контейнер на отбелязания ред, етикетът е под 4.5:1.
            if (!available) BookStatusPill(b.status, Modifier.padding(top = 4.dp), onTinted = isSelected)
        }
    }
}

/** Отстъпът на отбелязания ред от ръбовете на списъка. */
private val SelectedRowInset = 6.dp
