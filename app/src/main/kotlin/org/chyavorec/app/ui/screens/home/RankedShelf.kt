package org.chyavorec.app.ui.screens.home

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.components.CoverShape
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.bookCoverShared
import org.chyavorec.app.ui.components.focusFrame
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.domain.model.CatalogBook

/**
 * Витрина-класация („Най-търсени“) на „Начало“: книгите по реда, в който ги е наредил
 * библиотекарят (първата — най-търсената), всяка с голяма серифна цифра 1, 2, 3… зад лявия ръб
 * на корицата. Другите витрини остават ред корици ([BookRow]) — така третият рафт не се слива с
 * горните два. Цифрата е рисунка с размера на корицата (не расте с шрифта); TalkBack чете
 * „Място 1“ и заглавието.
 */
@Composable
internal fun RankedShelf(allBooks: List<CatalogBook>, modifier: Modifier = Modifier, onClick: (CatalogBook) -> Unit) {
    // Един инвентарен номер = едно място (повторен ключ срива списъка).
    val books = remember(allBooks) { allBooks.distinctBy { it.inv } }
    LazyRow(
        modifier = modifier,
        // Отгоре и отдолу — място за сянката на корицата; цифрата на първия стои до ръба на текста.
        contentPadding = PaddingValues(start = ScreenGutter - 4.dp, end = ScreenGutter - RankOverlap, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(RankGap - RankOverlap),
    ) {
        itemsIndexed(books, key = { _, b -> b.inv }) { i, b -> RankedCover(i + 1, b, onClick = { onClick(b) }) }
    }
}

/** Едно място: цифрата и корицата върху десния ѝ край; при натискане корицата леко се смалява. */
@Composable
private fun RankedCover(place: Int, book: CatalogBook, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduced = rememberReducedMotion()
    val pressSpec: AnimationSpec<Float> = if (reduced) snap() else AppMotion.fastSpatial()
    val scale = animateFloatAsState(if (pressed && !reduced) 0.96f else 1f, pressSpec, label = "rank-press")
    val placeLabel = stringResource(R.string.home_rank_place, place)
    Row(
        Modifier.clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.Bottom,
    ) {
        RankNumeral(place, Modifier.clearAndSetSemantics { contentDescription = placeLabel })
        BookCover(
            book, width = RankCoverWidth,
            modifier = Modifier.offset(x = -RankOverlap).graphicsLayer { scaleX = scale.value; scaleY = scale.value }
                .focusFrame(interaction, CoverShape).bookCoverShared(book.inv),
        )
    }
}

/**
 * Голямата цифра: светло злато с тънък златен контур (като избродирана с гладък бод), с
 * височината на корицата; долният ѝ край — малко под корицата, както в книжните класации.
 */
@Composable
private fun RankNumeral(place: Int, modifier: Modifier = Modifier) {
    val ext = LocalExtendedColors.current
    val fill = MaterialTheme.colorScheme.primaryContainer
    val outline = ext.gold
    val density = LocalDensity.current
    val size = with(density) { RankNumeralSize.toSp() }
    val stroke = with(density) { 1.6.dp.toPx() }
    val base = remember(size) {
        TextStyle(
            fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = size, lineHeight = size,
            textAlign = TextAlign.Center,
            lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Bottom, LineHeightStyle.Trim.Both),
        )
    }
    val coverHeight = RankCoverWidth * 1.42f
    Box(modifier.height(coverHeight).widthIn(min = RankNumeralMinWidth), contentAlignment = Alignment.BottomCenter) {
        val text = place.toString()
        val glyph = Modifier.wrapContentHeight(Alignment.Bottom, unbounded = true).offset(y = RankNumeralDrop)
        Text(text, style = base, color = fill, maxLines = 1, softWrap = false, modifier = glyph)
        Text(text, style = remember(base, stroke) { base.copy(drawStyle = Stroke(width = stroke)) }, color = outline, maxLines = 1, softWrap = false, modifier = glyph)
    }
}

/** Корицата в класацията — малко по-малка от тези в редовете (116 dp): цифрата е до нея. */
private val RankCoverWidth = 100.dp

/** Колко от корицата ляга върху цифрата. */
private val RankOverlap = 14.dp

/** Разстоянието между корицата и следващата цифра. */
private val RankGap = 6.dp

/** Размерът на цифрата (в dp — не расте с шрифта, като корицата до нея). */
private val RankNumeralSize = 150.dp

private val RankNumeralMinWidth = 48.dp

/** Цифрата слиза малко под долния ръб на корицата. */
private val RankNumeralDrop = 10.dp
