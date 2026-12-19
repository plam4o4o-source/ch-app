package org.chyavorec.app.ui.screens.my

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.components.PersonalCovers
import org.chyavorec.app.ui.components.STATUS_PILL_ALPHA
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.components.dueColor
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.DueStatus
import org.chyavorec.domain.model.NowReading

/*
 * Вълна 35 „shelf“: рафтът „Сега чета“ в „Моето“ — заетите книги като корици в ред, всяка с
 * лентичка „остават N дни“ / „просрочена“ и „пръстен на срока“ около корицата (запълнен колкото
 * остава от срока, червен при просрочие). Логиката е в [NowReading] (shared).
 */

/**
 * „Сега чета“: заетите книги на влезлия читател (от кеша, без мрежа — [rememberCachedLoans])
 * като корици в хоризонтален ред. Докосване на корица → страницата на книгата (ако я има в
 * каталога), иначе „Моите книги“; „Всички“ → „Моите книги“. Без вход или без заети книги —
 * нищо (и без празно място). Кориците са само генерирани ([PersonalCovers]).
 */
@Composable
fun NowReadingShelf(navigate: (String) -> Unit, modifier: Modifier = Modifier) {
    val loans = rememberCachedLoans() ?: return
    val today = rememberToday()
    val books = remember(loans, today) { NowReading.shelf(loans, today) }
    if (books.isEmpty()) return
    val catalog = rememberCatalogBooks(remember(books) { books.mapNotNull { it.loan.inv }.toSet() })
    PersonalCovers {
        NowReadingShelfContent(
            books = books,
            catalog = catalog,
            onOpen = { b ->
                val inv = b.loan.inv
                navigate(if (inv != null && inv in catalog) Routes.book(inv, personal = true) else Routes.LOANS)
            },
            onAll = { navigate(Routes.LOANS) },
            modifier = modifier,
        )
    }
}

/**
 * Каталожните записи на [invs] — от каталога в базата/кеша, без мрежа (както в „Моите книги“):
 * само те водят към страницата на книгата. Без каталог — празно (кориците водят към „Моите книги“).
 */
@Composable
internal fun rememberCatalogBooks(invs: Set<Long>): Map<Long, CatalogBook> {
    val c = LocalAppContainer.current
    val found by produceState(emptyMap<Long, CatalogBook>(), c, invs) {
        if (invs.isNotEmpty()) value = withContext(Dispatchers.Default) { lookupBooks(c, invs) }
    }
    return found
}

private suspend fun lookupBooks(c: AppContainer, invs: Set<Long>): Map<Long, CatalogBook> = try {
    val searcher = c.catalogRepository.lookupSearcher(network = false)?.data
    if (searcher == null) emptyMap() else invs.mapNotNull { inv -> runCatching { searcher.book(inv) }.getOrNull()?.let { inv to it } }.toMap()
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    emptyMap()
}

/** Ширината на корицата на рафта (височината е 1.42 пъти). */
private val ShelfCoverWidth = 80.dp

/** Колко отстои пръстенът от корицата и колко е дебел. */
private val RingGap = 5.dp
private val RingStroke = 3.dp
private val RingInset = RingGap + RingStroke

/** Ширината на една книга на рафта (корицата и пръстенът) и разстоянието между книгите. */
private val ShelfItemWidth = ShelfCoverWidth + RingInset * 2
private val ShelfSpacing = 8.dp

/**
 * Рафтът без данни от приложението — за [NowReadingShelf] и снимките. [catalog] — каталожните
 * записи (по-богата корица); иначе корицата е от заглавието и автора, както в „Моите книги“.
 */
@Composable
internal fun NowReadingShelfContent(
    books: List<NowReading.Book>,
    catalog: Map<Long, CatalogBook>,
    onOpen: (NowReading.Book) -> Unit,
    onAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (books.isEmpty()) return
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(start = ScreenGutter, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(stringResource(R.string.my_shelf_title), Modifier.weight(1f).semantics { heading() })
            val allCd = stringResource(R.string.my_shelf_all_cd)
            TextButton(onClick = onAll, modifier = Modifier.heightIn(min = 48.dp)) {
                // Екранният четец казва „Всички заети книги“ — само „Всички“ не казва какво.
                Text(stringResource(R.string.action_all), Modifier.clearAndSetSemantics { contentDescription = allCd })
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, Modifier.size(18.dp))
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = ScreenGutter, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(ShelfSpacing),
        ) {
            items(books, key = { it.loan.loanId }) { b ->
                val cover = b.loan.inv?.let { catalog[it] }
                    ?: remember(b.loan.loanId, b.loan.title, b.loan.author, b.loan.coverUrl) {
                        CatalogBook(inv = b.loan.inv ?: 0L, author = b.loan.author, title = b.loan.title, coverUrl = b.loan.coverUrl.orEmpty())
                    }
                val inCatalog = b.loan.inv?.let { it in catalog } == true
                ShelfBook(b, cover, inCatalog, onClick = { onOpen(b) })
            }
        }
    }
}

/**
 * Една книга: корицата в пръстена на срока, под нея лентичката със срока и заглавието. Лентичката
 * е под корицата, не върху нея — така не скрива автора на генерираната корица, нито пръстена.
 */
@Composable
private fun ShelfBook(book: NowReading.Book, cover: CatalogBook, inCatalog: Boolean, onClick: () -> Unit) {
    val ribbon = ribbonText(book)
    val clickLabel = stringResource(if (inCatalog) R.string.loan_open_book else R.string.my_shelf_open_loans)
    Column(
        Modifier
            .width(ShelfItemWidth)
            .clickable(onClickLabel = clickLabel, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {}
            .padding(bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val color = book.status?.let { dueColor(it) }
        Box(contentAlignment = Alignment.Center) {
            DueRing(book.ring, color, Modifier.matchParentSize())
            BookCover(cover, width = ShelfCoverWidth, showStatusDot = false, decorative = true, modifier = Modifier.padding(RingInset))
        }
        if (ribbon != null && color != null) DueRibbon(ribbon, color, Modifier.padding(top = 2.dp, bottom = 2.dp))
        Text(
            book.loan.title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

/** „остават 5 дни“ / „срокът е днес“ / „просрочена“; без срок — `null` (няма лентичка). */
@Composable
private fun ribbonText(book: NowReading.Book): String? {
    val days = book.daysLeft ?: return null
    return when {
        book.status == DueStatus.OVERDUE -> stringResource(R.string.my_shelf_overdue)
        days == 0L -> stringResource(R.string.my_shelf_due_today)
        else -> pluralStringResource(R.plurals.due_days_left, days.toInt(), days.toInt())
    }
}

/** Лентичката с изрязани краища (като панделка). */
private val RibbonShape = GenericShape { size, _ ->
    val notch = size.height * 0.32f
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - notch, size.height / 2f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    lineTo(notch, size.height / 2f)
    close()
}

/**
 * Цветът е като на етикетите за статус ([STATUS_PILL_ALPHA] върху повърхността — контрастът им е
 * проверен), плътен. Може да е малко по-широка от корицата (до половината разстояние до съседната
 * книга от всяка страна) — „остават 22 дни“ се събира и на един ред.
 */
@Composable
private fun DueRibbon(text: String, color: Color, modifier: Modifier = Modifier) {
    val bg = color.copy(alpha = STATUS_PILL_ALPHA).compositeOver(MaterialTheme.colorScheme.surface)
    Text(
        text,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp, fontWeight = FontWeight.SemiBold),
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .wrapContentWidth(unbounded = true)
            .widthIn(max = ShelfItemWidth + ShelfSpacing)
            .background(bg, RibbonShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

/**
 * Пръстенът на срока около корицата: тънка следа и над нея дъга от горната среда по часовника,
 * колкото е [fraction] (0..1) от целия пръстен, в [color] (цветът на срока — червен при
 * просрочие). При появата се „навива“ до мястото си; при намалено движение — направо там.
 * Само рисунка: лентичката казва същото с думи. [color] `null` — без срок: само следата.
 */
@Composable
internal fun DueRing(fraction: Float, color: Color?, modifier: Modifier = Modifier, cornerRadius: Dp = 12.dp) {
    val reduced = rememberReducedMotion()
    val target = if (color == null) 0f else fraction.coerceIn(0f, 1f)
    val progress = remember { Animatable(if (reduced) target else 0f) }
    LaunchedEffect(target, reduced) {
        if (reduced) progress.snapTo(target)
        else progress.animateTo(target, tween(AppMotion.StitchMs, easing = AppMotion.StandardEasing))
    }
    val track = MaterialTheme.colorScheme.outlineVariant
    Box(
        modifier
            .clearAndSetSemantics { }
            .drawWithCache {
                val sw = RingStroke.toPx()
                val half = sw / 2f
                val path = ringPath(Rect(half, half, size.width - half, size.height - half), cornerRadius.toPx())
                val measure = PathMeasure().apply { setPath(path, false) }
                val segment = Path()
                val stroke = Stroke(width = sw, cap = StrokeCap.Round)
                // Цял пръстен — без закръглени краища (иначе на мястото на срещата им има подутина).
                val fullStroke = Stroke(width = sw)
                val trackStroke = Stroke(width = sw * 0.5f)
                onDrawBehind {
                    drawPath(path, track, style = trackStroke)
                    val p = progress.value
                    if (color != null && p > 0f) {
                        segment.reset()
                        measure.getSegment(0f, measure.length * p, segment, true)
                        drawPath(segment, color, style = if (p >= 1f) fullStroke else stroke)
                    }
                }
            },
    )
}

/** Заоблен правоъгълник, който започва от горната среда и върви по часовника (за дъгата на срока). */
private fun ringPath(r: Rect, radius: Float): Path = Path().apply {
    val rad = radius.coerceAtMost(minOf(r.width, r.height) / 2f)
    val d = rad * 2f
    moveTo(r.center.x, r.top)
    lineTo(r.right - rad, r.top)
    arcTo(Rect(r.right - d, r.top, r.right, r.top + d), -90f, 90f, false)
    lineTo(r.right, r.bottom - rad)
    arcTo(Rect(r.right - d, r.bottom - d, r.right, r.bottom), 0f, 90f, false)
    lineTo(r.left + rad, r.bottom)
    arcTo(Rect(r.left, r.bottom - d, r.left + d, r.bottom), 90f, 90f, false)
    lineTo(r.left, r.top + rad)
    arcTo(Rect(r.left, r.top, r.left + d, r.top + d), 180f, 90f, false)
    close()
}
