package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.carousel.CarouselItemDrawInfo
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.domain.model.CatalogBook

/*
 * Вълна 42 „hub“: кориците на „Сега чета“ и „Искам да прочета“ в „Моето“ като въртележка на Material 3
 * (multi-browse) — първата е голяма, следващите се подават. Една книга е с текста си отдясно, а толкова,
 * колкото се събират цели, стоят в ред, без въртележка.
 */

/** Мястото на една книга: ширината ѝ и колко от нея се вижда сега ([CoverCarousel] го пълни). */
@Stable
internal class CoverSlot(
    val width: Dp,
    /** Единствена книга: текстът е отдясно на корицата, не под нея. */
    val aside: Boolean = false,
    /** 1 — цялата; 0 — подава се отстрани (текстът и пръстенът са избледнели). Чете се само при рисуване. */
    val focal: () -> Float = { 1f },
    /** Маската на въртележката; `null` — корицата стои цяла. */
    val mask: CarouselItemDrawInfo? = null,
    /** За екранния четец: „Следваща книга“ и „Предишна книга“. */
    val actions: List<CustomAccessibilityAction> = emptyList(),
)

/** Разстоянието между кориците. */
private val CoverGap = 8.dp

/** Най-широката и най-тясната голяма корица. */
private val CoverMax = 200.dp
private val CoverMin = 132.dp

/** Корицата на единствената книга (текстът е до нея). */
private val CoverAlone = 132.dp

/** Най-много толкова от реда е за съвсем подаващата се корица и пролуките. */
private val CoverPeekRoom = 100.dp

/**
 * Ширината на голямата корица в ред, широк [width]: до нея остава място за една полускрита (около две
 * трети от голямата) и една подаваща се.
 */
internal fun coverSlotWidth(width: Dp): Dp = ((width - CoverPeekRoom) / 1.5f).coerceIn(CoverMin, CoverMax)

/** Колко широка е всяка от [count] корици, ако се събират цели в [width] — иначе `null` (въртележка). */
internal fun coverRowWidth(width: Dp, count: Int): Dp? {
    val each = (width - ScreenGutter * 2 - CoverGap * (count - 1)) / count
    val wanted = coverSlotWidth(width)
    // Две книги — винаги една до друга: едва подаваща се втора изглежда като грешка.
    return if (each >= wanted || count == 2) minOf(each, wanted) else null
}

/** Кориците на [count] книги; [item] рисува книгата с този номер в мястото ѝ ([CoverTile]). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CoverCarousel(count: Int, modifier: Modifier = Modifier, item: @Composable (index: Int, slot: CoverSlot) -> Unit) {
    if (count <= 0) return
    if (count == 1) {
        Box(modifier.fillMaxWidth().padding(horizontal = ScreenGutter)) { item(0, remember { CoverSlot(CoverAlone, aside = true) }) }
        return
    }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val row = coverRowWidth(maxWidth, count)
        if (row != null) {
            val slot = remember(row) { CoverSlot(row) }
            Row(Modifier.padding(horizontal = ScreenGutter), horizontalArrangement = Arrangement.spacedBy(CoverGap)) {
                repeat(count) { item(it, slot) }
            }
            return@BoxWithConstraints
        }
        val state = rememberCarouselState { count }
        val scope = rememberCoroutineScope()
        val reduced = rememberReducedMotion()
        val next = stringResource(R.string.hub42_next_book)
        val previous = stringResource(R.string.hub42_previous_book)
        HorizontalMultiBrowseCarousel(
            state = state,
            preferredItemWidth = coverSlotWidth(maxWidth),
            itemSpacing = CoverGap,
            contentPadding = PaddingValues(horizontal = ScreenGutter),
        ) { index ->
            val info = carouselItemDrawInfo
            // Екранният четец стига до всяка корица и с действие — и до тези, които още не се подават.
            val actions = remember(index, count, reduced, next, previous) {
                fun go(to: Int, label: String) = CustomAccessibilityAction(label) {
                    scope.launch { if (reduced) state.scrollToItem(to) else state.animateScrollToItem(to) }
                    true
                }
                listOfNotNull(go(index + 1, next).takeIf { index < count - 1 }, go(index - 1, previous).takeIf { index > 0 })
            }
            BoxWithConstraints {
                val width = maxWidth
                item(index, remember(width, info, actions) { CoverSlot(width, focal = { focalShare(info.size, info.maxSize) }, mask = info, actions = actions) })
            }
        }
    }
}

/**
 * Колко „на показ“ е корица, широка сега [size], ако цялата е [max]: 1 — цялата, 0 — от три четвърти
 * надолу (полускритата корица е без текст — иначе думите се режат).
 */
internal fun focalShare(size: Float, max: Float): Float =
    if (max <= 0f) 1f else ((size / max - FOCAL_FROM) / (1f - FOCAL_FROM)).coerceIn(0f, 1f)

private const val FOCAL_FROM = 0.75f

/** Пръстенът на срока около корицата ([DueRing]). */
internal class CoverRing(val fraction: Float, val color: Color?)

/**
 * Една книга: корицата (с [ring] — в пръстена на срока), под нея (или до нея) [note] и заглавието.
 * Цялата е един бутон със заглавието, автора и [note] за екранния четец — и когато само се подава.
 */
@Composable
internal fun CoverTile(
    slot: CoverSlot,
    cover: CatalogBook,
    title: String,
    author: String,
    clickLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ring: CoverRing? = null,
    note: (@Composable () -> Unit)? = null,
) {
    val inset = if (ring != null) RingInset else 0.dp
    val picture: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center) {
            if (ring != null) DueRing(ring.fraction, ring.color, Modifier.matchParentSize().graphicsLayer { alpha = slot.focal() })
            val masked = if (slot.mask != null) Modifier.clip(remember(slot.mask, inset) { MaskedCover(slot.mask, inset) }) else Modifier
            BookCover(cover, width = slot.width - inset * 2, showStatusDot = false, decorative = true, modifier = Modifier.padding(inset).then(masked))
        }
    }
    val touch = modifier
        .clip(MaterialTheme.shapes.small)
        .clickable(onClickLabel = clickLabel, role = Role.Button, onClick = onClick)
        .semantics(mergeDescendants = true) { if (slot.actions.isNotEmpty()) customActions = slot.actions }
    val cs = MaterialTheme.colorScheme
    if (slot.aside) {
        Row(touch.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            picture()
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface, maxLines = 4, overflow = TextOverflow.Ellipsis)
                if (author.isNotBlank()) {
                    Text(author, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                note?.invoke()
            }
        }
    } else {
        Column(touch.width(slot.width).padding(bottom = 6.dp)) {
            picture()
            Column(Modifier.graphicsLayer { alpha = slot.focal() }.padding(horizontal = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Spacer(Modifier.height(4.dp))
                note?.invoke()
                // Винаги два реда за заглавието — при превъртане височината на реда не се мени.
                Text(title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    author.ifBlank { " " }, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = if (author.isBlank()) Modifier.clearAndSetSemantics { } else Modifier,
                )
            }
        }
    }
}

/**
 * Видимата част от корица с отстъп [inset] в мястото ѝ — маската на въртележката със заоблени ъгли.
 * Цяла корица не се реже (сянката ѝ остава). Чете се при рисуване — следва превъртането.
 */
private class MaskedCover(private val info: CarouselItemDrawInfo, private val inset: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val gap = with(density) { inset.toPx() }
        val mask = info.maskRect
        val left = mask.left - gap
        val right = mask.right - gap
        if (left <= 0f && right >= size.width) {
            return Outline.Rectangle(Rect(-size.width, -size.height, size.width * 2f, size.height * 2f))
        }
        val from = left.coerceIn(0f, size.width)
        val to = right.coerceIn(from, size.width)
        return Outline.Rounded(RoundRect(from, 0f, to, size.height, CornerRadius(with(density) { MaskCorner.toPx() })))
    }
}

private val MaskCorner = 8.dp

/** Заглавието на ред с корици и „Всички“ отдясно; [allDescription] — какво отваря то (за екранния четец). */
@Composable
internal fun CoverShelfHeader(title: String, all: String, allDescription: String, onAll: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(start = ScreenGutter, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        SectionLabel(title, Modifier.weight(1f).semantics { heading() })
        TextButton(onClick = onAll, modifier = Modifier.heightIn(min = 48.dp)) {
            // Екранният четец казва какво отваря — само „Всички“ не казва.
            Text(all, Modifier.clearAndSetSemantics { contentDescription = allDescription })
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, Modifier.size(18.dp))
        }
    }
}
