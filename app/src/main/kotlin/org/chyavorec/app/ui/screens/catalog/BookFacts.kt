package org.chyavorec.app.ui.screens.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.StitchSpec
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Intents
import org.chyavorec.app.util.rememberDataLabels
import org.chyavorec.app.util.udcSectionName
import org.chyavorec.domain.model.CatalogBook

/** Редовете на библиографските данни — в реда на таблицата. */
internal enum class BookField {
    PUBLISHER, YEAR, ISBN, LANGUAGE, DOC_TYPE, GENRE, KEYWORDS, CALL_NUMBER, INVENTORY, DEPARTMENT, LIBRARY;

    /** Има ли какво да се покаже (празните редове не се рисуват). */
    fun present(b: CatalogBook): Boolean = when (this) {
        PUBLISHER -> b.publisher.isNotBlank() || b.city.isNotBlank()
        YEAR -> b.year.isNotBlank()
        ISBN -> b.isbn.isNotBlank()
        LANGUAGE -> b.language.isNotBlank()
        DOC_TYPE -> b.docType.isNotBlank()
        GENRE -> b.udcSection != null
        KEYWORDS -> b.keywords.isNotBlank()
        CALL_NUMBER -> b.callNumber.isNotBlank()
        DEPARTMENT -> b.department.isNotBlank()
        INVENTORY, LIBRARY -> true
    }
}

/** Лентата с фактите под заглавката: година · сигнатура · раздел (УДК) · език. */
internal val BookFactFields = listOf(BookField.YEAR, BookField.CALL_NUMBER, BookField.GENRE, BookField.LANGUAGE)

/** Колко реда има свитата таблица. */
internal const val BOOK_SUMMARY_ROWS = 3

/**
 * Най-полезните редове извън лентата (отделът е в заглавката): издателството, ISBN и ключовите
 * думи; ако някой липсва — видът и инвентарният номер (който го има винаги).
 */
private val SummaryPriority = listOf(BookField.PUBLISHER, BookField.ISBN, BookField.KEYWORDS, BookField.DOC_TYPE, BookField.INVENTORY)

internal fun bookFactFields(b: CatalogBook): List<BookField> = BookFactFields.filter { it.present(b) }

/** Редовете на свитата таблица (до [BOOK_SUMMARY_ROWS]); „Всички“ показва и останалите. */
internal fun bookSummaryFields(b: CatalogBook): Set<BookField> =
    SummaryPriority.filter { it.present(b) }.take(BOOK_SUMMARY_ROWS).toSet()

/**
 * Колко клетки на ред има лентата: всичките, ако и най-дългата дума на всяка се събира в своя
 * дял ([inner] — вътрешната ширина на клетка при дадения брой колони); иначе две (2 × 2), иначе една.
 * [need] — нужната вътрешна ширина на всяка клетка при дадения брой колони (най-дългата дума,
 * смалена до долната граница; езикът може да е съкратен в тясната клетка).
 */
internal fun factColumns(count: Int, need: (columns: Int) -> List<Dp>, inner: (columns: Int) -> Dp): Int {
    if (count <= 1) return count
    fun fits(columns: Int) = need(columns).all { it <= inner(columns) }
    return when {
        fits(count) -> count
        count > 2 && fits(2) -> 2
        else -> 1
    }
}

/**
 * Вътрешната ширина на клетка, както я реже редът на устройството: [widthPx] на [columns] равни дяла
 * (по цели пиксели — най-тесният), без отстъпите [paddingPx] от двете страни.
 */
internal fun factCellInnerPx(widthPx: Int, columns: Int, paddingPx: Int): Int = widthPx / columns - paddingPx * 2

/**
 * Мащабът на текста в клетка с ширина [inner]: цял на един ред ([full]), ако се събира поне при
 * [VALUE_MIN_SCALE]; иначе — по думи (до два реда), смален само ако и най-дългата дума ([word]) не се събира.
 * [inner] е вече без запаса [FACT_SLACK] — текстът никога не стига точно до ръба (там закръглянето
 * на устройството го пренасяше насред думата: „българск / и“).
 */
internal fun factScale(full: Dp, word: Dp, inner: Dp): Float = when {
    full <= inner -> 1f
    full * VALUE_MIN_SCALE <= inner -> inner / full
    word <= inner -> 1f
    else -> (inner / word).coerceIn(VALUE_MIN_SCALE, 1f)
}

/**
 * Съкращението на езика за тясната клетка, както в библиографията: до четири букви, без гласна
 * накрая, с точка („български“ → „бълг.“, „испански“ → „исп.“, „Bulgarian“ → „Bulg.“). Кратко име
 * (до 5 букви) или от няколко думи — без съкращение (`null`).
 */
internal fun abbreviateLanguage(name: String): String? {
    val word = name.trim()
    if (word.length <= 5 || word.any { !it.isLetter() }) return null
    var cut = 4
    while (cut > 2 && word[cut - 1].lowercaseChar() in VOWELS) cut--
    return word.take(cut) + "."
}

private const val VOWELS = "аъоуеиюяыэaeiouy"

/** Отстъпите на клетката отстрани. */
private val CellPadding = 6.dp

/** Запас до ръба на клетката: кернинг, закръгляне на мащаба и на ширината до пиксел. */
internal val FACT_SLACK = 2.dp

/** До толкова може да се смали стойността (дълга сигнатура) или етикетът, преди лентата да мине на 2 × 2. */
internal const val VALUE_MIN_SCALE = 0.75f

private class Fact(val label: String, val value: String, val spoken: String, val copyable: Boolean, val short: String? = null)

/**
 * Лентата с фактите: стойността с Cormorant, под нея малък етикет с главни букви в златно;
 * клетките — разделени с пунктир (бод). За TalkBack клетката е един възел: „Сигнатура, 3-К23“;
 * дълго натискане върху сигнатурата я копира (като реда в таблицата). При едър шрифт или тесен
 * екран — 2 × 2 (или една под друга); езикът, ако не се събира цял — съкратен („бълг.“, както
 * в макета; TalkBack го казва цял). Дума никога не се къса: всяка се мери с истинския шрифт в
 * истинската ширина на клетката (със запас), а на един ред текстът е без пренасяне.
 */
@Composable
internal fun BookFactStrip(b: CatalogBook, modifier: Modifier = Modifier) {
    val labels = rememberDataLabels()
    val facts = bookFactFields(b).map { f ->
        when (f) {
            BookField.YEAR -> Fact(stringResource(R.string.book_year), b.year, b.year, false)
            BookField.CALL_NUMBER -> Fact(stringResource(R.string.book_call_number), b.callNumber, b.callNumber, true)
            BookField.GENRE -> Fact(
                stringResource(R.string.book_genre), stringResource(R.string.book_udc_short, b.udc),
                stringResource(R.string.book_genre_udc, udcSectionName(b.udcSection), b.udc), false,
            )
            else -> labels.language(b.language).let { Fact(stringResource(R.string.book_language), it, it, false, short = abbreviateLanguage(it)) }
        }
    }
    if (facts.isEmpty()) return
    val gold = LocalExtendedColors.current.gold
    val dots = gold.copy(alpha = 0.5f)
    // Като картите (FolkTokens.RadiusCard).
    val shape = MaterialTheme.shapes.medium
    val valueStyle = MaterialTheme.typography.titleLarge
    val labelStyle = MaterialTheme.typography.labelSmall
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    fun px(text: String, style: TextStyle): Int = measurer.measure(text, style, maxLines = 1, softWrap = false).size.width
    fun widest(text: String, style: TextStyle): Dp =
        text.split(' ').filter { it.isNotEmpty() }.maxOfOrNull { word -> with(density) { px(word, style).toDp() } } ?: 0.dp
    fun full(text: String, style: TextStyle): Dp = with(density) { px(text, style).toDp() }
    val labelWords = facts.map { widest(it.label.uppercase(), labelStyle) }
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
    ) {
        val paddingPx = with(density) { CellPadding.roundToPx() }
        fun inner(columns: Int): Dp = with(density) { factCellInnerPx(constraints.maxWidth, columns, paddingPx).toDp() } - FACT_SLACK
        // Стойността за [columns] колони: езикът — съкратен, ако цял не се събира без смаляване.
        fun value(i: Int, columns: Int): String {
            val f = facts[i]
            val short = f.short ?: return f.value
            return if (widest(f.value, valueStyle) <= inner(columns)) f.value else short
        }
        fun need(columns: Int): List<Dp> = facts.indices.map { i -> maxOf(labelWords[i], widest(value(i, columns), valueStyle)) * VALUE_MIN_SCALE }
        val columns = factColumns(facts.size, { need(it) }, { inner(it) })
        val cellInner = inner(columns)
        Column(Modifier.fillMaxWidth()) {
            facts.indices.chunked(columns).forEachIndexed { row, indices ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .then(if (row > 0) Modifier.dottedEdge(dots, top = true) else Modifier),
                ) {
                    indices.forEachIndexed { col, i ->
                        val shown = value(i, columns)
                        val valueFull = full(shown, valueStyle)
                        val scale = factScale(valueFull, widest(shown, valueStyle), cellInner)
                        val label = facts[i].label.uppercase()
                        val labelFull = full(label, labelStyle)
                        val labelScale = factScale(labelFull, labelWords[i], cellInner)
                        FactCell(
                            facts[i], shown,
                            valueStyle.copy(fontSize = valueStyle.fontSize * scale, lineHeight = valueStyle.lineHeight * scale),
                            // На един ред (събира се цял) — без пренасяне; иначе само между думите (всяка се събира).
                            valueWrap = valueFull * scale > cellInner && ' ' in shown,
                            labelStyle.copy(fontSize = labelStyle.fontSize * labelScale, lineHeight = labelStyle.lineHeight * labelScale),
                            labelWrap = labelFull * labelScale > cellInner && ' ' in label,
                            gold,
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .then(if (col > 0) Modifier.dottedEdge(dots, top = false) else Modifier),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FactCell(
    fact: Fact,
    value: String,
    valueStyle: TextStyle,
    valueWrap: Boolean,
    labelStyle: TextStyle,
    labelWrap: Boolean,
    gold: Color,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val copyLabel = stringResource(R.string.action_copy)
    val copy = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        Intents.copy(context, fact.label, fact.value)
    }
    Column(
        modifier
            .then(if (fact.copyable) Modifier.pointerInput(fact.value) { detectTapGestures(onLongPress = { copy() }) } else Modifier)
            .clearAndSetSemantics {
                // Етикетът (както е написан, не с главни букви), после стойността.
                this[SemanticsProperties.Text] = listOf(AnnotatedString(fact.label), AnnotatedString(fact.spoken))
                if (fact.copyable) onLongClick(copyLabel) { copy(); true }
            }
            .padding(horizontal = CellPadding, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Без пренасяне текстът не може да се скъса насред дума (а и не е нужно — събира се със запас).
        Text(value, style = valueStyle, textAlign = TextAlign.Center, maxLines = 2, softWrap = valueWrap, overflow = TextOverflow.Visible)
        Text(
            fact.label.uppercase(), style = labelStyle, color = gold, textAlign = TextAlign.Center, maxLines = 2,
            softWrap = labelWrap, overflow = TextOverflow.Visible, modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** Тичащ бод между клетките (отляво) или редовете (отгоре) — [StitchSpec.Running]. */
private fun Modifier.dottedEdge(color: Color, top: Boolean): Modifier = drawBehind {
    val stitch = StitchSpec.Running
    val w = stitch.widthDp * density
    val effect = stitch.pathEffect(density)
    if (top) drawLine(color, Offset(0f, w / 2), Offset(size.width, w / 2), w, StrokeCap.Round, effect)
    else drawLine(color, Offset(w / 2, 0f), Offset(w / 2, size.height), w, StrokeCap.Round, effect)
}
