package org.chyavorec.app.ui.screens.my

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.StitchChart
import org.chyavorec.app.ui.components.StitchCharts
import org.chyavorec.app.ui.components.darkTopHighlight
import org.chyavorec.app.ui.components.drawStitches
import org.chyavorec.app.ui.components.stitchBurgundy
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.UdcCoverColors
import org.chyavorec.app.util.Formatters
import org.chyavorec.app.util.UdcLabels
import org.chyavorec.core.Outcome
import org.chyavorec.data.catalog.ReadingStats
import org.chyavorec.data.catalog.ReadingStreak
import org.chyavorec.data.catalog.ReadingYear
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.HistoryItem
import java.time.format.TextStyle as DateStyle
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * „Моето четене“ в „Моето“: обобщението на историята за графиките ([ReadingStats]).
 * Само за влязъл читател с история; изчислява се извън главната нишка — от кешираната
 * история (ако кеш няма — веднъж от сървъра, както в „Какво съм чел“) и каталога в базата.
 */
class ReadingStatsViewModel(private val c: AppContainer) : ViewModel() {
    private val _stats = MutableStateFlow<ReadingStats.Summary?>(null)
    /** `null` — няма какво да се покаже (не е влязъл, няма история или още се изчислява). */
    val stats: StateFlow<ReadingStats.Summary?> = _stats.asStateFlow()

    private val _years = MutableStateFlow<List<ReadingYear.Summary>>(emptyList())
    /** „Моята читателска година“ — предлаганите години ([ReadingYear.offeredYears]) с поне една книга. */
    val years: StateFlow<List<ReadingYear.Summary>> = _years.asStateFlow()

    /** Опитът да се изтегли история без кеш — веднъж на вход. */
    private var fetched = false

    init {
        viewModelScope.launch {
            if (c.authRepository.state.value is AuthState.Unknown) c.authRepository.restore()
            // Наново при вход/изход и при всяка нова история в кеша (от „Какво съм чел“, /v1/me/all).
            combine(c.authRepository.state, c.libraryRepository.historyVersion) { a, _ -> a }.collectLatest { a ->
                if (a !is AuthState.SignedIn) {
                    _stats.value = null
                    _years.value = emptyList()
                    fetched = false
                    return@collectLatest
                }
                // Извън главната нишка — и справките в каталога (десетки заявки към базата):
                // иначе всяко връщане от базата чака свободен кадър на главната нишка.
                withContext(Dispatchers.Default) {
                    val version = c.libraryRepository.historyVersion.value
                    val history = c.libraryRepository.cachedHistory()?.data ?: loadOnce()
                    if (history.isNullOrEmpty()) {
                        _stats.value = null
                        _years.value = emptyList()
                        return@withContext
                    }
                    val books = readingBooks(c, history)
                    val today = c.clock.today()
                    _stats.value = ReadingStats.compute(history, books, today, c.clock.zone())
                    _years.value = ReadingYear.offeredYears(today).mapNotNull { ReadingYear.compute(history, books, it, c.clock.zone()) }
                        .also { c.readingYears.put(version, it) }
                }
            }
        }
    }

    private suspend fun loadOnce(): List<HistoryItem>? {
        if (fetched) return null
        fetched = true
        return (c.libraryRepository.history(force = false) as? Outcome.Success)?.value?.data
    }
}

/**
 * Каталожните записи на книгите от историята — от каталога в базата (без мрежа); без него
 * разделите по УДК липсват (графиката по раздели и слайдът с раздела се скриват).
 */
internal suspend fun readingBooks(c: AppContainer, history: List<HistoryItem>): Map<String, CatalogBook> = try {
    c.catalogRepository.lookupSearcher(network = false)?.data?.let { ReadingStats.resolveBooks(it, history) }.orEmpty()
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    emptyMap()
}

/** Парче от пръстена по раздели: име, брой, цвят. */
@Immutable
private data class Slice(val label: String, val count: Int, val color: Color)

/** Сив за книгите без раздел и за „Други“. */
private val NoSectionColor = Color(0xFF8C8273)

/** Най-много раздели в легендата — останалите се събират в „Други“. */
private const val LEGEND_MAX = 5

/**
 * Картата „Моето четене“: най-отгоре трите числа (книги тази година, любим автор, най-дълга
 * поредица от месеци), под тях книгите по месеци (колони от кръстат бод), разделите по УДК
 * (пръстен с легенда — само при достатъчно познати раздели, [ReadingStats.sectionsInformative])
 * и серията на четене (кандилото). При първата поява за сесията числата се броят нагоре, а
 * колоните се бродират бод по бод ([ReadingRevealSession]); при намалено движение — направо
 * крайното. Всяка графика има описание за четеца на екрана.
 */
@Composable
fun ReadingStatsCard(stats: ReadingStats.Summary, onOpenHistory: () -> Unit, modifier: Modifier = Modifier) {
    val stitches = remember(stats.months) { stats.months.sumOf { it.count.coerceAtLeast(0) } }
    val bars = rememberReveal(ReadingRevealSession.bars, ReadingReveal.stitchMs(stitches))
    val ring = rememberReveal(ReadingRevealSession.ring, AppMotion.StitchMs + AppMotion.ShortMs, FastOutSlowInEasing)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp).darkTopHighlight(MaterialTheme.shapes.large),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 14.dp)) {
            Column(Modifier.padding(end = 8.dp)) {
                StatRow(stats)
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            // При едър шрифт „Цялата история“ минава на свой ред (иначе заглавието се пренася по букви).
            FlowRow(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.reading_months_label),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(end = 12.dp),
                )
                TextButton(onClick = onOpenHistory) { Text(stringResource(R.string.reading_open_history)) }
            }
            Column(Modifier.padding(end = 8.dp)) {
                MonthBars(stats, progress = bars.progress, modifier = Modifier.revealWhenVisible(bars))
                val sections = rememberSlices(stats)
                if (sections != null) {
                    Spacer(Modifier.height(18.dp))
                    Text(stringResource(R.string.reading_sections_label), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    SectionRing(sections, stats.total, progress = ring.progress, modifier = Modifier.revealWhenVisible(ring))
                }
                Spacer(Modifier.height(16.dp))
                // Серията на четене: кандилото — само при жива серия (иначе нищо).
                if (stats.weekStreak > 0) {
                    StreakLine(stats.weekStreak)
                    Spacer(Modifier.height(12.dp))
                }
                Text(
                    stringResource(R.string.reading_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Кандилото със серията: броят седмици се брои нагоре при първата поява за сесията; после (и при
 * намалено движение) кандилото е направо с пламъка на степента, без да пламва наново.
 */
@Composable
private fun StreakLine(weeks: Int) {
    val reveal = rememberReveal(ReadingRevealSession.streak, ReadingReveal.COUNT_MS)
    ReadingFlame(
        weeks,
        Modifier.revealWhenVisible(reveal),
        stillProgress = if (reveal.startedDone) kandiloProgress(ReadingStreak.stage(weeks)) else null,
        shownWeeks = reveal.progress,
    )
}

/**
 * Месеците за последните 12 месеца като колони от кръстат бод — по един бод за книга; рекордният
 * месец е в златен конец, текущият — с удебелена буква; броят — над колоната.
 */
@Composable
private fun MonthBars(stats: ReadingStats.Summary, progress: () -> Float, modifier: Modifier = Modifier) {
    val locale = Formatters.uiLocale(LocalContext.current)
    val months = stats.months
    val peak = stats.peakMonth
    val description = if (peak == null) {
        stringResource(R.string.reading_months_none_cd)
    } else {
        val name = peak.month.month.getDisplayName(DateStyle.FULL_STANDALONE, locale)
        pluralStringResource(R.plurals.reading_months_cd, stats.lastMonthsTotal, stats.lastMonthsTotal, name)
    }
    val initials = remember(months, locale) {
        months.map { it.month.month.getDisplayName(DateStyle.NARROW_STANDALONE, locale).uppercase(locale) }
    }
    val extended = LocalExtendedColors.current
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = labelColor)
    val currentLabelStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
    val counts = remember(months) { months.map { it.count } }
    Box(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description }) {
        EmbroideredMonths(
            counts = counts,
            labels = initials,
            progress = progress,
            thread = stitchBurgundy(),
            peak = extended.gold,
            baseline = MaterialTheme.colorScheme.outlineVariant,
            valueStyle = labelStyle.copy(fontWeight = FontWeight.Bold),
            labelStyle = { i -> if (i == initials.lastIndex) currentLabelStyle else labelStyle },
        )
    }
}

/** Отсечките в пояса по раздели. */
internal const val BELT_SEGMENTS = 40

/** Схемата на месечните колони от кръстат бод — чисти функции (тестват се без рисуване). */
internal object ChartStitches {
    /** Над толкова реда клетката се смалява, та колоната да се побере в същата височина. */
    const val FULL_ROWS = 9

    /** Най-малко редове — за да не е плоска графиката при малки числа. */
    private const val MIN_ROWS = 6

    /** Редовете: най-високата колона и един ред над нея — за числото. */
    fun rows(max: Int): Int = maxOf(MIN_ROWS, max + 1)

    /** Колони: месец i е на всеки [pitch] колони (по подразбиране бод през пролука); крайни пролуки. */
    fun columns(months: Int, pitch: Int = 2): Int = pitch * months + 1

    /** Колоната на месец [i]: в средата на своето място. */
    fun columnOf(i: Int, pitch: Int = 2): Int = pitch * i + (pitch + 1) / 2

    /**
     * Стъпката между колоните, когато клетката е смалена: колкото да се запълни ширината
     * ([widthInCells] клетки), но между 2 и 6 — така колоните остават под буквите на месеците.
     */
    fun pitch(months: Int, widthInCells: Float): Int =
        if (months <= 0) 2 else ((widthInCells - 1f) / months).toInt().coerceIn(2, 6)

    /** Клетката се смалява, когато редовете са над [FULL_ROWS]; 1 — пълна. */
    fun cellScale(rows: Int): Float = if (rows <= FULL_ROWS) 1f else FULL_ROWS.toFloat() / rows

    /**
     * Колко от [BELT_SEGMENTS] отсечки на пояса са за всеки раздел (по [counts]): пропорционално,
     * но поне една за непразен раздел; сборът винаги е [BELT_SEGMENTS] (ако разделите са не повече от тях).
     */
    fun beltSegments(counts: List<Int>): IntArray {
        val sum = counts.sumOf { it.coerceAtLeast(0) }.toDouble()
        if (counts.isEmpty() || sum <= 0.0) return IntArray(counts.size)
        val out = IntArray(counts.size) { i ->
            if (counts[i] <= 0) 0 else maxOf(1, (counts[i] / sum * BELT_SEGMENTS).roundToInt())
        }
        // Изравняване до точния сбор: излишъкът се взема от най-голямата отсечка, липсата се дава на нея.
        var diff = BELT_SEGMENTS - out.sum()
        while (diff != 0) {
            val big = out.indices.maxByOrNull { out[it] } ?: break
            if (diff < 0 && out[big] <= 1) break
            out[big] += if (diff > 0) 1 else -1
            diff += if (diff > 0) -1 else 1
        }
        return out
    }

    /** Рекордният месец (при равенство — по-късният); -1 — няма книги. */
    fun peakIndex(counts: List<Int>): Int {
        val top = counts.maxOrNull() ?: return -1
        return if (top <= 0) -1 else counts.lastIndexOf(top)
    }

    /**
     * Схемата: по един бод за книга, отдолу нагоре, месец след месец отляво надясно.
     * Рекордният месец е със златен конец ([StitchCharts.GOLD]), останалите — бордо.
     */
    fun chart(counts: List<Int>, pitch: Int = 2): StitchChart {
        val n = counts.size
        val rows = rows(counts.maxOrNull()?.coerceAtLeast(0) ?: 0)
        val peak = peakIndex(counts)
        val col = ArrayList<Int>()
        val row = ArrayList<Int>()
        val thread = ArrayList<Byte>()
        counts.forEachIndexed { i, c ->
            for (k in 0 until c.coerceAtLeast(0).coerceAtMost(rows - 1)) {
                col += columnOf(i, pitch)
                row += rows - 1 - k
                thread += if (i == peak) StitchCharts.GOLD else StitchCharts.BURGUNDY
            }
        }
        return StitchChart(
            columns(n, pitch), rows, col.toIntArray(), row.toIntArray(), thread.toByteArray(),
            FloatArray(col.size),
        )
    }
}

/**
 * Колони от кръстат бод със стойности и етикети на месеците. Клетката е по ширината (най-много
 * [maxCell]) и се смалява при колони над [ChartStitches.FULL_ROWS] бода; етикетите са точно под
 * колоните. [valueStyle] `null` — без числа над колоните. Рисуването е само при [progress].
 */
@Composable
internal fun EmbroideredMonths(
    counts: List<Int>,
    labels: List<String>,
    progress: () -> Float,
    thread: Color,
    peak: Color,
    baseline: Color,
    modifier: Modifier = Modifier,
    valueStyle: TextStyle? = null,
    labelStyle: (Int) -> TextStyle,
    maxCell: Dp = 16.dp,
    labelColor: Color = Color.Unspecified,
) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val rows = ChartStitches.rows(counts.maxOrNull()?.coerceAtLeast(0) ?: 0)
        val months = counts.size
        val cell = minOf(maxWidth / ChartStitches.columns(months), maxCell) * ChartStitches.cellScale(rows)
        // Смалена клетка — колоните се раздалечават, та да останат под буквите.
        val pitch = ChartStitches.pitch(months, maxWidth / cell)
        val chart = remember(counts, pitch) { ChartStitches.chart(counts, pitch) }
        val total = chart.size
        // Брой бодове до края на всяка колона — за появата на числата.
        val ends = remember(counts) { counts.runningFold(0) { acc, c -> acc + c.coerceAtLeast(0).coerceAtMost(chart.rows - 1) }.drop(1) }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.padding(top = 6.dp).size(cell * chart.columns, cell * chart.rows)) {
                val p = progress()
                drawLine(baseline, Offset(0f, size.height - 0.5f), Offset(size.width, size.height - 0.5f), strokeWidth = 1.dp.toPx())
                drawStitches(chart, p, gold = peak, burgundy = thread)
                if (valueStyle != null) {
                    val c = size.width / chart.columns
                    counts.forEachIndexed { i, n ->
                        if (n <= 0) return@forEachIndexed
                        val shown = (p * total - ends[i] + 1f).coerceIn(0f, 1f)
                        if (shown <= 0f) return@forEachIndexed
                        val text = measurer.measure(n.toString(), valueStyle)
                        val high = n.coerceAtMost(chart.rows - 1)
                        drawText(
                            text,
                            topLeft = Offset((ChartStitches.columnOf(i, pitch) + 0.5f) * c - text.size.width / 2f, size.height - high * c - text.size.height - 1.dp.toPx()),
                            alpha = shown,
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            // Етикетите: по едно място от [pitch] клетки, центрирани под колоната на месеца.
            val offset = cell * ((pitch + 1) / 2 + 0.5f - pitch / 2f)
            Box(Modifier.width(cell * chart.columns)) {
                Row(Modifier.padding(start = offset).width(cell * (pitch * months))) {
                    labels.forEachIndexed { i, s ->
                        Text(
                            s, style = labelStyle(i), textAlign = TextAlign.Center, maxLines = 1,
                            color = labelColor,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Разделите за пръстена (най-много [LEGEND_MAX] реда); `null` — данните са бедни
 * ([ReadingStats.sectionsInformative]: под два познати раздела или ≥ 70 % „Без раздел“).
 */
@Composable
private fun rememberSlices(stats: ReadingStats.Summary): List<Slice>? {
    val dark = LocalExtendedColors.current.isDark
    val other = stringResource(R.string.reading_sections_other)
    val res = LocalResources.current
    return remember(stats.sections, dark, other, res) {
        // Бедни данни (почти всичко „Без раздел“ или един раздел) — без пръстена.
        if (!ReadingStats.sectionsInformative(stats.sections)) return@remember null
        // В тъмна тема цветовете на кориците са малко изсветлени, за да се четат върху тъмния фон.
        fun tone(c: Color) = if (dark) lerp(c, Color.White, 0.22f) else c
        val all = stats.sections.map { s ->
            Slice(res.getString(UdcLabels.res(s.section)), s.count, tone(s.section?.let { UdcCoverColors[it] } ?: NoSectionColor))
        }
        if (all.size <= LEGEND_MAX) all
        else all.take(LEGEND_MAX - 1) + Slice(other, all.drop(LEGEND_MAX - 1).sumOf { it.count }, tone(NoSectionColor))
    }
}

/** Пръстен по раздели (с броя в средата) и легенда до него. */
@Composable
private fun SectionRing(slices: List<Slice>, total: Int, progress: () -> Float, modifier: Modifier = Modifier) {
    val summary = slices.joinToString(", ") { "${it.label} – ${it.count}" }
    val description = stringResource(R.string.reading_sections_cd, summary)
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val segments = remember(slices) { ChartStitches.beltSegments(slices.map { it.count }) }
    Row(
        modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(108.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(108.dp)) {
                val stroke = 16.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(inset, inset)
                drawArc(track, 0f, 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(stroke))
                // Тъкан пояс: пръстенът е от кратки отсечки (по една „нишка“), цветът им — разделът;
                // нечетните отсечки са по-тънки и по-светли — като преплетени нишки.
                val sweep = 360f / BELT_SEGMENTS
                val shown = BELT_SEGMENTS * progress()
                val gap = 1.4f
                var j = 0
                for ((si, s) in slices.withIndex()) {
                    repeat(segments[si]) {
                        val visible = (shown - j).coerceIn(0f, 1f)
                        if (visible > 0f) {
                            val over = j % 2 == 0
                            drawArc(
                                if (over) s.color else lerp(s.color, Color.White, 0.22f),
                                -90f + j * sweep + gap / 2f, (sweep - gap) * visible, useCenter = false,
                                topLeft = topLeft, size = arcSize,
                                style = Stroke(if (over) stroke else stroke * 0.72f),
                            )
                        }
                        j++
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(total.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                // Малки букви — labelMedium (разредката на labelSmall е само за ГЛАВНИ).
                Text(stringResource(R.string.reading_total), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            slices.forEach { s ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).background(s.color, CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        s.label, style = MaterialTheme.typography.bodySmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(s.count.toString(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/**
 * Трите числа в един ред (вместо три плочки): книги тази година, любим автор, най-дълга поредица
 * от месеци — голямата стойност отгоре, думите под нея; тънки черти помежду. Без любим автор —
 * две колони. Числата се броят нагоре при първата поява за сесията, едно след друго.
 */
@Composable
private fun StatRow(stats: ReadingStats.Summary) {
    val author = stats.favouriteAuthor?.let(::shortAuthor)?.takeIf { it.isNotBlank() }
    val count = 2
    val reveal = rememberReveal(ReadingRevealSession.numbers, ReadingReveal.numbersMs(count))
    val stagger = ReadingReveal.NUMBER_STAGGER_MS.toFloat() / ReadingReveal.numbersMs(count)
    val numberStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
    // Първата колона — подравнена с текста под нея (без отстъп отляво).
    val books: @Composable (Modifier) -> Unit = { m ->
        StatColumn(pluralStringResource(R.plurals.reading_stat_books, stats.thisYear), m, first = true) {
            CountingText(stats.thisYear, { ReadingReveal.staggered(reveal.progress(), 0, count, stagger) }, numberStyle) { it.toString() }
        }
    }
    val favourite: (@Composable (Modifier, Boolean) -> Unit)? = author?.let { name ->
        { m, first ->
            StatColumn(stringResource(R.string.reading_favourite_author), m, first) {
                // Името — също в Cormorant, по-дребно; до два реда. На един ред — колкото реда
                // на числата, та думите под трите стойности да са на една линия.
                val numberLine = with(LocalDensity.current) { numberStyle.lineHeight.toDp() }
                Box(Modifier.heightIn(min = numberLine), contentAlignment = Alignment.CenterStart) {
                    Text(
                        name,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 23.sp),
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
    val months: @Composable (Modifier, Boolean) -> Unit = { m, first ->
        StatColumn(pluralStringResource(R.plurals.reading_stat_months, stats.longestStreak), m, first) {
            CountingText(stats.longestStreak, { ReadingReveal.staggered(reveal.progress(), 1, count, stagger) }, numberStyle) { it.toString() }
        }
    }
    // При много едър шрифт — едно под друго: в три тесни колони думите се пренасят по букви.
    if (LocalDensity.current.fontScale >= STACKED_FONT_SCALE) {
        Column(Modifier.fillMaxWidth().revealWhenVisible(reveal), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            books(Modifier.fillMaxWidth())
            favourite?.invoke(Modifier.fillMaxWidth(), true)
            months(Modifier.fillMaxWidth(), true)
        }
        return
    }
    // Еднаква височина на колоните (по най-високата) — чертите между тях са от горе до долу.
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).revealWhenVisible(reveal)) {
        books(Modifier.weight(1f))
        if (favourite != null) {
            StatDivider()
            favourite(Modifier.weight(1.2f), false)
        }
        StatDivider()
        months(Modifier.weight(1f), false)
    }
}

/** От този мащаб на шрифта числата и значките не се събират в един ред. */
internal const val STACKED_FONT_SCALE = 1.7f

/** Колона от реда с числата: стойността отгоре, думите под нея; за четеца — заедно. */
@Composable
private fun StatColumn(label: String, modifier: Modifier = Modifier, first: Boolean = false, value: @Composable () -> Unit) {
    Column(
        // (Едно под друго височината е неограничена — fillMaxHeight не прави нищо.)
        modifier.fillMaxHeight().padding(start = if (first) 0.dp else 10.dp, end = 8.dp).semantics(mergeDescendants = true) {},
    ) {
        value()
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
private fun StatDivider() {
    VerticalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
}

/** „Вазов, Иван“ → „Иван Вазов“ (както се казва на глас); друго — както е. */
internal fun shortAuthor(author: String): String {
    val parts = author.split(',').map { it.trim() }
    return if (parts.size == 2 && parts.all { it.isNotEmpty() }) "${parts[1]} ${parts[0]}" else author.trim()
}
