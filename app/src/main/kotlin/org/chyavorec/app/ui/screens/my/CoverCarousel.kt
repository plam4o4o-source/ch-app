package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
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
import kotlin.math.roundToInt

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
    /** Колко реда да пази заглавието под корицата — колкото иска най-дългото в реда. */
    val titleLines: Int = 1,
)

/** Разстоянието между кориците. */
private val CoverGap = 8.dp

/** Най-широката и най-тясната голяма корица. */
private val CoverMax = 200.dp
private val CoverMin = 132.dp

/** Корицата на единствената книга (текстът е до нея). */
private val CoverAlone = 132.dp

/** Толкова от реда е за съвсем подаващата се корица, пролуките и разликата до полускритата. */
private val CoverPeekRoom = 100.dp

/**
 * Ширината на голямата корица в ред, широк [width] (без полетата отстрани): до нея остава място за една полускрита (около две
 * трети от голямата) и една подаваща се.
 */
internal fun coverSlotWidth(width: Dp): Dp = ((width - CoverPeekRoom) / 1.5f).coerceIn(CoverMin, CoverMax)

/** Колко широка е всяка от [count] корици, ако се събират цели в [width] — иначе `null` (въртележка). */
internal fun coverRowWidth(width: Dp, count: Int): Dp? {
    val inner = width - ScreenGutter * 2
    val each = (inner - CoverGap * (count - 1)) / count
    val wanted = coverSlotWidth(inner)
    // Две книги — винаги една до друга: едва подаваща се втора изглежда като грешка.
    return if (each >= wanted || count == 2) minOf(each, wanted) else null
}

/**
 * Колко реда искат заглавията под кориците (1 или 2) при ширина [width]: еднакво за целия ред, за да не
 * се мени височината му при превъртане — и без празен ред, ако всички се събират на един.
 */
@Composable
private fun rememberTitleLines(titles: List<String>, width: Dp): Int {
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val style = MaterialTheme.typography.titleSmall
    val density = LocalDensity.current
    return remember(titles, width, style, density) {
        val room = with(density) { (width - TitleInset * 2).roundToPx() }
        // Спира на първото по-дълго — в дълъг списък не се мерят всички.
        if (titles.any { measurer.measure(it, style, constraints = Constraints(maxWidth = room), density = density).lineCount > 1 }) 2 else 1
    }
}

/** Кориците на книгите със заглавия [titles]; [item] рисува книгата с този номер в мястото ѝ ([CoverTile]). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CoverCarousel(titles: List<String>, modifier: Modifier = Modifier, item: @Composable (index: Int, slot: CoverSlot) -> Unit) {
    val count = titles.size
    if (count <= 0) return
    if (count == 1) {
        Box(modifier.fillMaxWidth().padding(horizontal = ScreenGutter)) { item(0, remember { CoverSlot(CoverAlone, aside = true) }) }
        return
    }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val row = coverRowWidth(maxWidth, count)
        if (row != null) {
            val lines = rememberTitleLines(titles, row)
            val slot = remember(row, lines) { CoverSlot(row, titleLines = lines) }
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
        val preferred = coverSlotWidth(maxWidth - ScreenGutter * 2)
        val lines = rememberTitleLines(titles, preferred)
        HorizontalMultiBrowseCarousel(
            state = state,
            preferredItemWidth = preferred,
            // Полетата са извън въртележката: с contentPadding тя смалява голямата корица в началото и реже пръстена ѝ.
            modifier = Modifier.padding(horizontal = ScreenGutter),
            itemSpacing = CoverGap,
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
                val slot = remember(width, info, actions, lines) {
                    CoverSlot(width, focal = { focalShare(info.size, info.maxSize) }, mask = info, actions = actions, titleLines = lines)
                }
                item(index, slot)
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

/**
 * Подаващата се корица се вижда от началото си (гръбчето и началото на заглавието), а не от средата, както
 * я изрязва въртележката: с толкова пиксела се мести надясно. [maskLeft] — лявата граница на видимото в
 * мястото на книгата, [inset] — отстъпът на корицата в него (пръстенът).
 */
internal fun coverShift(maskLeft: Float, inset: Float): Float = (maskLeft - inset).coerceAtLeast(0f)

/** Колко от корица, широка [cover], се вижда — от началото ѝ. */
internal fun coverVisible(maskLeft: Float, maskRight: Float, inset: Float, cover: Float): Float =
    (maskRight - inset - coverShift(maskLeft, inset)).coerceIn(0f, cover)

/**
 * Подаваща се корица ([info]): преместена до началото си и изрязана със заоблени ъгли. Чете се при рисуване — следва превъртането.
 *
 * Корицата (преливки, шарка, текст) е голяма и скъпа за рисуване на слаб телефон, затова слоят ѝ се пази като
 * картинка (Offscreen): докато „Моето“ се превърта, тя само се мести, вместо да се рисува наново на всеки кадър.
 * Отместването е в цели пиксели — иначе запазеният текст би се размил.
 */
private fun Modifier.peekingCover(info: CarouselItemDrawInfo, inset: Dp): Modifier = graphicsLayer {
    compositingStrategy = CompositingStrategy.Offscreen
    val gap = inset.toPx()
    val mask = info.maskRect
    val visible = coverVisible(mask.left, mask.right, gap, size.width)
    val peeking = visible < size.width - 0.5f
    translationX = if (peeking) coverShift(mask.left, gap).roundToInt().toFloat() else 0f
    // И цялата е изрязана (по правоъгълника си): във въртележката кориците са без сянка — иначе тя би примигвала.
    clip = true
    shape = if (peeking) PeekShape(visible) else RectangleShape
}

/** Избледнява с отдръпването на корицата. Нищо в него не се застъпва, затова прозрачността е без междинен слой. */
private fun Modifier.fadeWith(slot: CoverSlot): Modifier = graphicsLayer {
    alpha = slot.focal()
    compositingStrategy = CompositingStrategy.ModulateAlpha
}

/** Видимата част от корицата. Цялата корица остава със своите ъгли. */
private data class PeekShape(private val visible: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Rounded(RoundRect(0f, 0f, visible, size.height, CornerRadius(with(density) { PeekCorner.toPx() })))
}

private val PeekCorner = 8.dp

/**
 * Текстът на подаваща се корица: разтваря се към ръба ѝ, вместо буквите да се режат, а на съвсем
 * тясната го няма (остават цветът и гръбчето). На цялата корица — без промяна и без отделен слой.
 */
private fun Modifier.peekingText(info: CarouselItemDrawInfo, inset: Dp): Modifier = graphicsLayer {
    val mask = info.maskRect
    val visible = coverVisible(mask.left, mask.right, inset.toPx(), size.width)
    if (visible < size.width - 0.5f) {
        compositingStrategy = CompositingStrategy.Offscreen
        alpha = ((visible - TextGone.toPx()) / (TextWhole - TextGone).toPx()).coerceIn(0f, 1f)
    }
}.drawWithContent {
    drawContent()
    val mask = info.maskRect
    val visible = coverVisible(mask.left, mask.right, inset.toPx(), size.width)
    if (visible < size.width - 0.5f) {
        drawRect(
            Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = visible - TextFadeFrom.toPx(), endX = visible - TextFadeTo.toPx()),
            blendMode = BlendMode.DstIn,
        )
    }
}

/** Под [TextGone] видима ширина текстът го няма, от [TextWhole] — е целият. */
private val TextGone = 56.dp
private val TextWhole = 80.dp

/** Разтварянето — толкова преди видимия ръб започва и толкова преди него е свършило. */
private val TextFadeFrom = 44.dp
private val TextFadeTo = 10.dp

/** Отстъпът на заглавието под корицата от ръбовете ѝ. */
private val TitleInset = 6.dp

/** Пръстенът на срока около корицата ([DueRing]). */
internal class CoverRing(val fraction: Float, val color: Color?)

/**
 * Една книга: корицата (с [ring] — в пръстена на срока), под нея (или до нея) [note] и заглавието.
 * Цялата е един бутон със заглавието и [note] за екранния четец — и когато само се подава.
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
            if (ring != null) DueRing(ring.fraction, ring.color, Modifier.matchParentSize().fadeWith(slot))
            val mask = slot.mask
            BookCover(
                cover, width = slot.width - inset * 2, showStatusDot = false, decorative = true,
                modifier = Modifier.padding(inset).then(if (mask != null) Modifier.peekingCover(mask, inset) else Modifier),
                textModifier = if (mask != null) Modifier.peekingText(mask, inset) else Modifier,
                // Във въртележката слоят е на [peekingCover]; една книга или ред с цели — тук, със сянката отвън.
                cached = mask == null,
            )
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
        Column(touch.width(slot.width).padding(bottom = 4.dp)) {
            picture()
            Column(Modifier.fadeWith(slot).padding(horizontal = TitleInset), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Spacer(Modifier.height(4.dp))
                note?.invoke()
                // Авторът е на самата корица. Редовете са колкото иска най-дългото заглавие — при превъртане височината не се мени.
                Text(
                    title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface,
                    minLines = slot.titleLines, maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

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
