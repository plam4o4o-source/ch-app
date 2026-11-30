package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.domain.model.TextRun
import kotlin.math.roundToInt

/**
 * Типографията на текста от сайта — чисти правила (без рисуване):
 * - сайтът (публикациите, пренесени от Facebook) често разделя абзаците с един `<br>`, не с
 *   отделни `<p>` — тогава всичко „тече“ без въздух. Пренос след дълъг ред е нов абзац; след
 *   кратък (стих, адрес, имена в колона) остава пренос на реда;
 * - буквицата: само за обикновен текст — първият абзац на статията, достатъчно дълъг, започващ
 *   с буква и без връзки (екранният четец го чете цял, като един текст).
 */
internal object ArticleText {
    /** Ред от поне толкова знака, последван от пренос — край на абзац (а не стих/адрес). */
    const val PROSE_LINE = 70

    /** Буквица — само за първи абзац от поне толкова знака (иначе е „кръпка“ до два реда). */
    const val DROP_CAP_MIN_CHARS = 110

    /** Колко реда заема буквицата обикновено; при едър шрифт — по-малко или без нея. */
    const val DROP_CAP_LINES = 3

    /** Буквицата заема най-много тази част от ширината на колоната. */
    const val DROP_CAP_MAX_SHARE = 0.26f

    /** Ширината на буквицата спрямо височината ѝ. */
    const val DROP_CAP_ASPECT = 0.92f

    /** Абзаците в [runs] (`\n` — пренос от `<br>`). Без пренос — същият списък. */
    fun paragraphs(runs: List<TextRun>): List<List<TextRun>> {
        if (runs.none { '\n' in it.text }) return listOf(runs)
        // Редовете — с форматирането на парчетата си.
        val lines = ArrayList<MutableList<TextRun>>().apply { add(ArrayList()) }
        for (r in runs) {
            r.text.split('\n').forEachIndexed { i, part ->
                if (i > 0) lines += ArrayList<TextRun>()
                if (part.isNotEmpty()) lines.last() += r.copy(text = part)
            }
        }
        val out = ArrayList<List<TextRun>>()
        var current = ArrayList<TextRun>()
        var previous = 0
        fun close() {
            if (current.isNotEmpty()) out += current
            current = ArrayList()
        }
        for (line in lines) {
            val length = line.sumOf { it.text.length }
            if (line.all { it.text.isBlank() }) { close(); continue } // празен ред (`<br><br>`) — винаги нов абзац
            if (current.isNotEmpty()) {
                if (previous >= PROSE_LINE) close() else current += TextRun("\n")
            }
            current += line
            previous = length
        }
        close()
        return out.ifEmpty { listOf(runs) }
    }

    /**
     * Става ли [runs] (първият абзац) за буквица. Не и ако започва със съкращение от главни
     * букви („НЧ „Васил Левски“…“) — буквицата би откъснала „Н“ от „Ч“.
     */
    fun dropCapFits(runs: List<TextRun>): Boolean {
        if (runs.isEmpty() || runs.any { it.url != null }) return false
        val text = runs.joinToString("") { it.text }
        val second = text.getOrNull(1)
        return text.length >= DROP_CAP_MIN_CHARS && text.first().isLetter() && second?.isLetter() == true &&
            !second.isUpperCase()
    }

    /**
     * Колко реда да заеме буквицата при височина на реда [lineHeightPx] в колона [widthPx]:
     * [DROP_CAP_LINES], а ако е твърде широка (едър шрифт, тясна колона) — с ред по-малко;
     * 0 — без буквица (до нея не би останало място за текст).
     */
    fun dropCapLines(lineHeightPx: Float, widthPx: Float): Int {
        if (lineHeightPx <= 0f || widthPx <= 0f) return 0
        for (lines in DROP_CAP_LINES downTo 2) {
            if (capHeight(lineHeightPx, lines) * DROP_CAP_ASPECT <= widthPx * DROP_CAP_MAX_SHARE) return lines
        }
        return 0
    }

    /** Височината на буквицата за [lines] реда: от горния ръб на първия ред до основата на последния. */
    fun capHeight(lineHeightPx: Float, lines: Int): Float = lineHeightPx * (lines - 0.22f)
}

/**
 * Абзац от сайта: преносите след дълги редове стават отделни абзаци с [gap] въздух; с [dropCap]
 * първият от тях е с буквица ([DropCapParagraph]), ако става за нея.
 */
@Composable
internal fun SiteParagraph(runs: List<TextRun>, onLink: (String) -> Unit, gap: Dp, dropCap: Boolean = false) {
    val parts = remember(runs) { ArticleText.paragraphs(runs) }
    val style = MaterialTheme.typography.bodyLarge
    val color = MaterialTheme.colorScheme.onSurface
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        parts.forEachIndexed { i, part ->
            val text = runsToAnnotated(part, onLink)
            if (i == 0 && dropCap && ArticleText.dropCapFits(part)) DropCapParagraph(text, style, color)
            else Text(text, style = style, color = color)
        }
    }
}

/**
 * Абзац с буквица: първата буква — в Cormorant (шрифтът на заглавията), в бродирана рамка
 * (златен кант и ромбчета — като медальоните в приложението) на [ArticleText.DROP_CAP_LINES]
 * реда; редовете до нея са по-къси, а останалото е под нея в цялата ширина. Екранният четец чете
 * абзаца като един текст. Ако мястото не стига (едър шрифт, тясна колона) — обикновен абзац.
 */
@Composable
internal fun DropCapParagraph(text: AnnotatedString, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    // Простото пренасяне („алчно“) — редовете до буквицата се рисуват точно както са измерени.
    val bodyStyle = style.copy(color = color, lineBreak = LineBreak.Simple)
    val capColor = MaterialTheme.colorScheme.primary
    val gold = LocalExtendedColors.current.gold
    val thread = stitchBurgundy()
    val field = gold.copy(alpha = if (LocalExtendedColors.current.isDark) 0.10f else 0.08f)
    BoxWithConstraints(modifier.fillMaxWidth().clearAndSetSemantics { this.text = text }) {
        val widthPx = constraints.maxWidth.toFloat()
        // Истинската стъпка на реда (при едър шрифт Android мащабира нелинейно — не lineHeight.toPx()).
        val lineHeightPx = remember(bodyStyle, density) {
            measurer.measure("А\nА", bodyStyle).let { it.getLineBottom(1) - it.getLineBottom(0) }
        }
        val lines = if (constraints.hasBoundedWidth) ArticleText.dropCapLines(lineHeightPx, widthPx) else 0
        if (lines == 0) {
            Text(text, style = bodyStyle)
            return@BoxWithConstraints
        }
        val capH = ArticleText.capHeight(lineHeightPx, lines)
        val capW = capH * ArticleText.DROP_CAP_ASPECT
        val gapPx = with(density) { 10.dp.toPx() }
        val besideW = (widthPx - capW - gapPx).roundToInt().coerceAtLeast(1)
        val letter = text.text.substring(0, 1)
        val rest = text.subSequence(1, text.length)
        val beside = remember(rest, bodyStyle, besideW, density) {
            measurer.measure(rest, bodyStyle, constraints = Constraints(maxWidth = besideW))
        }
        val shown = minOf(lines, beside.lineCount)
        val split = beside.getLineEnd(shown - 1)
        val besideH = beside.getLineBottom(shown - 1)
        // Буквата — в пиксели, без мащаба на шрифта (размерът ѝ идва от височината на рамката);
        // широка буква (Ш, Ж, W, М) се смалява, за да не опира в канта.
        val (cap, capPx) = remember(letter, capColor, capH, capW, density) {
            val flat = Density(density.density, 1f)
            fun measureAt(px: Float) = measurer.measure(
                letter,
                TextStyle(fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, color = capColor, fontSize = (px / density.density).sp),
                density = flat,
            )
            val px = capH * 0.86f
            val first = measureAt(px)
            val room = capW * 0.72f
            if (first.size.width <= room) first to px
            else (px * room / first.size.width).let { smaller -> measureAt(smaller) to smaller }
        }
        Column {
            Row {
                Spacer(
                    Modifier.size(with(density) { capW.toDp() }, with(density) { capH.toDp() }).drawBehind {
                        drawCapFrame(field, gold, thread)
                        // Главната буква е висока ~0.64 от размера на шрифта: центрира се по нея, не по реда.
                        val capTop = (size.height - capPx * 0.64f) / 2f
                        val baseline = capTop + capPx * 0.64f
                        drawText(cap, topLeft = Offset((size.width - cap.size.width) / 2f, baseline - cap.firstBaseline))
                    },
                )
                Spacer(Modifier.width(with(density) { gapPx.toDp() }))
                Spacer(
                    Modifier.size(with(density) { besideW.toDp() }, with(density) { besideH.toDp() })
                        .drawBehind { clipRect(bottom = besideH) { drawText(beside) } },
                )
            }
            val remainder = rest.subSequence(split, rest.length)
            val trimmed = remainder.text.indexOfFirst { !it.isWhitespace() }
            if (trimmed >= 0) {
                val gapBelow = (capH - besideH).coerceAtLeast(0f)
                if (gapBelow > 0f) Spacer(Modifier.height(with(density) { gapBelow.toDp() }))
                Text(remainder.subSequence(trimmed, remainder.length), style = bodyStyle)
            }
        }
    }
}

/** Рамката на буквицата: поле, тънък златен кант и ромбчета в ъглите (бордо) и по средата (злато). */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCapFrame(field: Color, gold: Color, thread: Color) {
    val r = size.minDimension * 0.08f
    drawRoundRect(field, cornerRadius = CornerRadius(r, r))
    val inset = size.minDimension * 0.06f
    val stroke = (size.minDimension * 0.018f).coerceAtLeast(1f)
    drawRoundRect(
        gold, topLeft = Offset(inset, inset), size = Size(size.width - 2 * inset, size.height - 2 * inset),
        cornerRadius = CornerRadius(r * 0.6f, r * 0.6f), style = Stroke(width = stroke),
    )
    // Ромбче (като по осите на медальона) на всеки ъгъл на канта и по едно по средата на страните.
    val d = size.minDimension * 0.07f
    val corners = listOf(
        Offset(inset, inset), Offset(size.width - inset, inset),
        Offset(inset, size.height - inset), Offset(size.width - inset, size.height - inset),
    )
    for (c in corners) drawPath(rhombus(c, d), thread)
    for (c in listOf(Offset(size.width / 2f, inset), Offset(size.width / 2f, size.height - inset))) drawPath(rhombus(c, d * 0.6f), gold)
}

private fun rhombus(c: Offset, r: Float): Path = Path().apply {
    moveTo(c.x, c.y - r); lineTo(c.x + r, c.y); lineTo(c.x, c.y + r); lineTo(c.x - r, c.y); close()
}
