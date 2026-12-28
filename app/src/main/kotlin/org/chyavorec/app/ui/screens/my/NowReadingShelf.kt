package org.chyavorec.app.ui.screens.my

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.LimitFontScale
import org.chyavorec.app.ui.components.PersonalCovers
import org.chyavorec.app.ui.components.STATUS_PILL_ALPHA
import org.chyavorec.app.ui.components.dueColor
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.DueStatus
import org.chyavorec.domain.model.NowReading

/*
 * Вълна 35 „shelf“ (въртележка от вълна 42 — [CoverCarousel]): рафтът „Сега чета“ в „Моето“ — заетите
 * книги като корици, всяка с лентичка „остават N дни“ / „просрочена“ и „пръстен на срока“ около корицата (запълнен колкото
 * остава от срока, червен при просрочие). Логиката е в [NowReading] (shared).
 */

/**
 * „Сега чета“: заетите книги на влезлия читател (от кеша, без мрежа — [rememberCachedLoans])
 * като корици — първата голяма, следващите се подават. Докосване на корица → страницата на книгата (ако я има в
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
 * Каталожните записи на книгите от рафтовете на „Моето“ — от каталога в базата/кеша, без мрежа. Общи са за раздела
 * и живеят с „Моето“: рафт, показан повторно, е с кориците си още в първия кадър. Търсят се с една заявка — при нова
 * книга ([need]) и при нов каталог.
 */
internal class ShelfCatalogViewModel(private val c: AppContainer) : ViewModel() {
    /** Търсените номера; [round] — ново търсене и за същите (предишното може да е било без каталог). */
    private data class Wanted(val invs: Set<Long>, val round: Int)

    private val wanted = MutableStateFlow(Wanted(emptySet(), 0))
    private val _books = MutableStateFlow<Map<Long, CatalogBook>>(emptyMap())
    val books: StateFlow<Map<Long, CatalogBook>> = _books.asStateFlow()

    init {
        viewModelScope.launch {
            combine(wanted, c.catalogRepository.searcherUpdates.map { }.onStart { emit(Unit) }) { w, _ -> w.invs }.collectLatest { invs ->
                if (invs.isEmpty()) return@collectLatest
                withContext(Dispatchers.Default) { lookup(invs) }?.let { _books.value = it }
            }
        }
    }

    /** Рафтът показва книгите [invs] — неизвестните се търсят. */
    fun need(invs: Set<Long>) {
        if (invs.all { it in _books.value }) return
        wanted.update { Wanted(it.invs + invs, it.round + 1) }
    }

    /** `null` — каталогът не е прочетен: остава намереното преди. */
    private suspend fun lookup(invs: Set<Long>): Map<Long, CatalogBook>? = try {
        c.catalogRepository.lookupSearcher(network = false)?.data?.books(invs)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}

/**
 * Каталожните записи, сред които и намерените от [invs] ([ShelfCatalogViewModel]): само те водят към страницата на
 * книгата. Без каталог — празно (кориците водят към „Моите книги“).
 */
@Composable
internal fun rememberCatalogBooks(invs: Set<Long>): Map<Long, CatalogBook> {
    val vm = appViewModel(key = "shelf-catalog") { ShelfCatalogViewModel(it) }
    LaunchedEffect(vm, invs) { vm.need(invs) }
    val books by vm.books.collectAsStateWithLifecycle()
    return books
}

/** Колко отстои пръстенът от корицата и колко е дебел. */
private val RingGap = 5.dp
private val RingStroke = 3.dp
internal val RingInset = RingGap + RingStroke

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
        CoverShelfHeader(stringResource(R.string.my_shelf_title), stringResource(R.string.action_all), stringResource(R.string.my_shelf_all_cd), onAll)
        CoverCarousel(remember(books) { books.map { it.loan.title } }, Modifier.padding(vertical = 4.dp)) { i, slot ->
            val b = books.getOrNull(i) ?: return@CoverCarousel
            val cover = b.loan.inv?.let { catalog[it] }
                ?: remember(b.loan.loanId, b.loan.title, b.loan.author, b.loan.coverUrl) {
                    CatalogBook(inv = b.loan.inv ?: 0L, author = b.loan.author, title = b.loan.title, coverUrl = b.loan.coverUrl.orEmpty())
                }
            val inCatalog = b.loan.inv?.let { it in catalog } == true
            ShelfBook(slot, b, cover, inCatalog, onClick = { onOpen(b) })
        }
    }
}

/**
 * Една книга: корицата в пръстена на срока, под нея лентичката със срока и заглавието. Лентичката
 * е под корицата, не върху нея — така не скрива автора на генерираната корица, нито пръстена.
 */
@Composable
private fun ShelfBook(slot: CoverSlot, book: NowReading.Book, cover: CatalogBook, inCatalog: Boolean, onClick: () -> Unit) {
    val ribbon = ribbonText(book)
    val color = book.status?.let { dueColor(it) }
    CoverTile(
        slot, cover, title = book.loan.title, author = book.loan.author,
        clickLabel = stringResource(if (inCatalog) R.string.loan_open_book else R.string.my_shelf_open_loans),
        onClick = onClick,
        ring = CoverRing(book.ring, color),
        note = when {
            ribbon != null && color != null -> ({ DueRibbon(ribbon, color) })
            // Без срок — празен ред със същата височина: заглавията стоят на една линия.
            slot.aside -> null
            else -> ({ DueRibbon(" ", Color.Transparent, Modifier.clearAndSetSemantics { }) })
        },
    )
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
 * проверен), плътен. Шрифтът ѝ расте до 1.5×, а на тясна корица се
 * смалява — „остават 22 дни“ не бива да се отреже по средата.
 */
@Composable
private fun DueRibbon(text: String, color: Color, modifier: Modifier = Modifier) {
    val bg = if (color == Color.Transparent) color else color.copy(alpha = STATUS_PILL_ALPHA).compositeOver(MaterialTheme.colorScheme.surface)
    LimitFontScale(1.5f) {
        val style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.sp, fontWeight = FontWeight.SemiBold, color = color)
        BasicText(
            text,
            style = style,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            autoSize = TextAutoSize.StepBased(minFontSize = style.fontSize * 0.6f, maxFontSize = style.fontSize),
            modifier = modifier.background(bg, RibbonShape).padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

/**
 * Пръстенът на срока около корицата: цял, в приглушения [color] (цветът на срока — червен при
 * просрочие), и върху него дъга в пълния цвят — [fraction] (0..1) от пръстена, от долната среда по
 * часовника. Започва до лентичката със срока и лежи върху пръстен: малкият остатък („2 дни“) иначе
 * стоеше като откъсната чертица на горния ръб, под реда с разделите. При появата се „навива“ до мястото си; при намалено движение — направо там.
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
    val track = color?.copy(alpha = RING_TRACK_ALPHA) ?: MaterialTheme.colorScheme.outlineVariant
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
                val trackStroke = if (color != null) fullStroke else Stroke(width = sw * 0.5f)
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

/** Плътността на пръстена под дъгата. */
private const val RING_TRACK_ALPHA = 0.28f

/** Заоблен правоъгълник, който започва от долната среда и върви по часовника (за дъгата на срока). */
private fun ringPath(r: Rect, radius: Float): Path = Path().apply {
    val rad = radius.coerceAtMost(minOf(r.width, r.height) / 2f)
    val d = rad * 2f
    moveTo(r.center.x, r.bottom)
    lineTo(r.left + rad, r.bottom)
    arcTo(Rect(r.left, r.bottom - d, r.left + d, r.bottom), 90f, 90f, false)
    lineTo(r.left, r.top + rad)
    arcTo(Rect(r.left, r.top, r.left + d, r.top + d), 180f, 90f, false)
    lineTo(r.right - rad, r.top)
    arcTo(Rect(r.right - d, r.top, r.right, r.top + d), -90f, 90f, false)
    lineTo(r.right, r.bottom - rad)
    arcTo(Rect(r.right - d, r.bottom - d, r.right, r.bottom), 0f, 90f, false)
    close()
}
