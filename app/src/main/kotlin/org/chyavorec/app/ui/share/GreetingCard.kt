package org.chyavorec.app.ui.share

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.QrCodeView
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.SofiaSans
import org.chyavorec.app.util.Formatters
import org.chyavorec.domain.occasion.GreetingCards
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Честитката (9:16) по одобрения макет: рисунка на цялата карта, „ЧЕСТИТКА ОТ ЯВОРЕЦ“, заглавие,
 * личен ред, пожелание, кутия с обичая/празника/името (и кой празнува) и долен ред с читалището и QR.
 * Вътре мерките са тези на макета — 540×960 единици, независимо от плътността. Текстовете се свиват
 * заедно, докато стигнат над долния ред ([GreetingBody]). [picture] — готовата рисунка (при споделяне);
 * без нея картичката си я зарежда сама.
 */
@Composable
internal fun GreetingShareCard(card: ShareCard.Greeting, picture: GreetingPicture? = null) {
    val screen = LocalDensity.current
    val density = remember(screen, card.format) { Density(screen.density * card.format.widthDp.value / WIDTH, 1f) }
    CompositionLocalProvider(LocalDensity provides density) { Card(card, picture) }
}

@Composable
private fun Card(card: ShareCard.Greeting, ready: GreetingPicture?) {
    val art = GREETING_ART.getValue(card.art)
    val c = art.colors
    val density = LocalDensity.current
    val picture by rememberGreetingPicture(card.art, (WIDTH * density.density).roundToInt(), ready)
    val measurer = rememberTextMeasurer(cacheSize = 48)
    val head = stringResource(R.string.greeting_composer_title).uppercase(Formatters.uiLocale(LocalContext.current))
    val org = stringResource(R.string.org_short)
    val place = stringResource(R.string.org_place) + " · chyavorec.org"
    val slots = remember(card, measurer, density) { slots(card, art, measurer, density) }
    val body = remember(card, measurer, density) { GreetingBody.fit(card, art, measurer, density) }
    val labels = remember(card.art, head, org, place, measurer, density) {
        Labels(
            head = measurer.measure(head, sansSemi(10.5f, c.head, spacing = 0.26f), softWrap = false),
            org = measurer.measure(org, serif600(16.5f, 1.1f, c.title), softWrap = false),
            place = measurer.measure(place, sansText(10.5f, 1.3f, c.muted).copy(letterSpacing = 0.04.em), softWrap = false),
        )
    }
    Box(Modifier.size(WIDTH.dp, HEIGHT.dp).background(c.base)) {
        Spacer(
            Modifier.fillMaxSize().drawBehind {
                // При смяна на картичката старата рисунка не остава под новите цветове.
                val p = picture?.takeIf { it.id == card.art }
                if (p != null) image(p.back)
                slots.forEach { slot(it) }
                if (p?.front != null) image(p.front)
                head(labels.head, c.head)
                body.draw(this)
                footer(labels, c)
            },
        )
        // QR кодът: бяло поле 54 с малък отстъп; в кода вече има свободна ивица от едно поле.
        QrCodeView(card.url, "", Modifier.offset(QR_X.dp + 5.dp, FOOT_TOP.dp + 5.dp).size(44.dp), color = QrInk)
    }
}

private class Labels(val head: TextLayoutResult, val org: TextLayoutResult, val place: TextLayoutResult)

private const val WIDTH = GreetingArtRenderer.WIDTH
private const val HEIGHT = GreetingArtRenderer.HEIGHT
private const val CENTER = WIDTH / 2f

/** Долният ред: 54 висок, на 46 от долния край. */
private const val FOOT_TOP = 860f
private const val QR_X = WIDTH - 38f - 54f
private val QrInk = Color(0xFF1B1410)

// ---- стилове (размерите са в единиците на макета) ----

private val CssLine = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

// Българските форми на буквите (в, д, к, т …) са в шрифтовете като „locl“: както в макета, на всеки
// език на телефона. На латиницата не влияе.
private val Bulgarian = LocaleList("bg")

private fun text(family: FontFamily, weight: FontWeight, size: Float, line: Float, color: Color) = TextStyle(
    fontFamily = family, fontWeight = weight, fontSize = size.sp, lineHeight = (size * line).sp, color = color,
    textAlign = TextAlign.Center, lineHeightStyle = CssLine, hyphens = Hyphens.None, lineBreak = LineBreak.Simple,
    localeList = Bulgarian,
)

private fun serif600(size: Float, line: Float, color: Color) = text(Cormorant, FontWeight.SemiBold, size, line, color)

private fun serifItalic(size: Float, line: Float, color: Color) =
    text(Cormorant, FontWeight.Normal, size, line, color).copy(fontStyle = FontStyle.Italic, lineBreak = LineBreak.Heading)

private fun sansText(size: Float, line: Float, color: Color) = text(SofiaSans, FontWeight.Normal, size, line, color)

/** Малък разреден надпис; [spacing] — в части от размера. */
private fun sansSemi(size: Float, color: Color, spacing: Float) =
    text(SofiaSans, FontWeight.SemiBold, size, 1.174f, color).copy(letterSpacing = spacing.em)

// ---- рисунката и живият текст в нея ----

private fun DrawScope.image(bitmap: ImageBitmap) =
    drawImage(bitmap, dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()), filterQuality = FilterQuality.Medium)

private class SlotText(val slot: GreetingSlot, val text: TextLayoutResult)

private fun slots(card: ShareCard.Greeting, art: GreetingArt, measurer: TextMeasurer, density: Density): List<SlotText> {
    fun one(slot: GreetingSlot?, text: String, style: (Float) -> TextStyle, width: Float): SlotText? {
        if (slot == null || text.isBlank()) return null
        val full = measurer.measure(text, style(slot.size), softWrap = false)
        // Дълъг месец („27 СЕПТЕМВРИ“) — по-дребно, в същата ширина.
        val max = with(density) { width.dp.toPx() }
        val fitted = if (full.size.width > max) measurer.measure(text, style(slot.size * max / full.size.width), softWrap = false) else full
        return SlotText(slot, fitted)
    }
    return listOfNotNull(
        one(art.year, card.year, { serif600(it, 1.2f, Color.Black) }, WIDTH - 30f),
        one(art.initial, card.initial, { serif600(it, 1.2f, Color.Black) }, WIDTH - 30f),
        one(art.date, card.date, { size ->
            val spacing = art.date?.let { it.spacing / it.size } ?: 0f
            sansSemi(size, Color.Black, spacing)
        }, 150f * ((art.date?.size ?: 10.5f) / 10.5f)),
    )
}

/** Текстът стъпва с основната си линия на (x, y) и е центриран по x, както text-anchor="middle" в SVG. */
private fun DrawScope.slot(s: SlotText) {
    val x = s.slot.x.dp.toPx()
    val y = s.slot.y.dp.toPx()
    val at = Offset(x - s.text.size.width / 2f, y - s.text.firstBaseline)
    val ink = s.slot.ink
    rotate(s.slot.rotation, Offset(x, y)) {
        if (ink.stops.size == 1) {
            drawText(s.text, color = Color(ink.stops[0].second), topLeft = at)
        } else {
            // Преливката е в координатите на макета, а drawText я брои от ъгъла на текста.
            val stops = Array(ink.stops.size) { ink.stops[it].first to Color(ink.stops[it].second) }
            val from = Offset(ink.x1.dp.toPx(), ink.y1.dp.toPx()) - at
            val to = Offset(ink.x2.dp.toPx(), ink.y2.dp.toPx()) - at
            drawText(s.text, brush = Brush.linearGradient(*stops, start = from, end = to), topLeft = at)
        }
    }
}

// ---- горният и долният ред ----

private const val LeafPath = "M50 4 Q56 13 60 19 Q63 23 64 27 Q73 20 84 21 Q80 31 74 39 Q84 43 92 52 Q80 57 68 57 Q59 59 55 66 Q53 70 53 73 " +
    "Q51 75 50 75 Q49 75 47 73 Q47 70 45 66 Q41 59 32 57 Q20 57 8 52 Q16 43 26 39 Q20 31 16 21 Q27 20 36 27 Q37 23 40 19 Q44 13 50 4 Z"

/** Яворовото листо в поле 100×100. */
private val Leaf: Path by lazy { PathParser().parsePathString(LeafPath).toPath() }
private val LeafStem: Path by lazy { PathParser().parsePathString("M50 72 C50 82 44 90 33 93").toPath() }

private fun DrawScope.leaf(left: Float, top: Float, side: Float, color: Color) {
    val x = left.dp.toPx()
    val y = top.dp.toPx()
    val k = side.dp.toPx() / 100f
    withTransform({
        translate(x, y)
        scale(k, k, Offset.Zero)
    }) {
        drawPath(Leaf, color)
        drawPath(LeafStem, color, style = Stroke(6f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.head(text: TextLayoutResult, color: Color) {
    val width = 24f + text.size.width.toDp().value
    val left = CENTER - width / 2f
    leaf(left, 44f, 15f, color)
    drawText(text, topLeft = Offset((left + 24f).dp.toPx(), 51.5f.dp.toPx() - text.size.height / 2f))
}

private fun DrawScope.footer(t: Labels, c: GreetingColors) {
    val middle = FOOT_TOP + 27f
    drawCircle(c.seal, 19.dp.toPx(), Offset(57.dp.toPx(), middle.dp.toPx()))
    leaf(46f, middle - 11f, 22f, c.leaf)
    val gap = 2.dp.toPx()
    val top = middle.dp.toPx() - (t.org.size.height + gap + t.place.size.height) / 2f
    drawText(t.org, topLeft = Offset(87.dp.toPx(), top))
    drawText(t.place, topLeft = Offset(87.dp.toPx(), top + t.org.size.height + gap))
    // Полето на QR кода — с нарисувана мека сянка (картата се чертае и в софтуерно платно).
    for (i in 4 downTo 0) {
        val spread = i * 1.5f
        drawRoundRect(
            Color.Black.copy(alpha = 0.035f), Offset((QR_X - spread).dp.toPx(), (FOOT_TOP + 2f - spread).dp.toPx()),
            Size((54f + 2 * spread).dp.toPx(), (54f + 2 * spread).dp.toPx()), CornerRadius((9f + spread).dp.toPx()),
        )
    }
    drawRoundRect(Color.White, Offset(QR_X.dp.toPx(), FOOT_TOP.dp.toPx()), Size(54.dp.toPx(), 54.dp.toPx()), CornerRadius(9.dp.toPx()))
}

// ---- текстът ----

/**
 * Средната част — вече подредена: всяко парче със своето y (px). [bottom] е долният ѝ край в единиците
 * на макета; [fit] намира най-едрия мащаб, при който той е над долния ред.
 */
internal class GreetingBody private constructor(
    private val card: ShareCard.Greeting,
    private val art: GreetingArt,
    private val measurer: TextMeasurer,
    private val density: Density,
    /** 1 — размерите от макета. Заглавието и разстоянията следват мащаба, дребните текстове спират по-рано. */
    val scale: Float,
) {
    private class Piece(val layout: TextLayoutResult, val top: Float)

    private val pieces = ArrayList<Piece>()
    private var ruleTop = 0f
    private var boxTop = -1f
    private var boxBottom = -1f

    /** Долният край на текста, в единиците на макета. */
    val bottom: Float

    private val shift: Float

    /** Заглавието е на редовете, на които е разделено (нито един не се е пренесъл). */
    val titleFits: Boolean

    init {
        val c = art.colors
        var y = art.top.toFloat()
        fun add(text: String, style: TextStyle, width: Float, lines: Int = Int.MAX_VALUE): TextLayoutResult {
            val w = with(density) { width.dp.roundToPx() }
            val l = measurer.measure(text, style, TextOverflow.Ellipsis, maxLines = lines, constraints = Constraints(minWidth = w, maxWidth = w))
            // Височината е тази на редовете: при сбит ред (заглавието) Android добавя въздух над първия и
            // под последния, за да не отреже буквите — той не измества текста надолу.
            val height = l.lineCount * style.lineHeight.value
            pieces += Piece(l, y + (height - with(density) { l.size.height.toDp().value }) / 2f)
            y += height
            return l
        }
        // На един ред, ако се събира в пълния си размер; иначе — на два равни.
        val oneLine = measurer.measure(card.title, serif600(50f, 1.04f, c.title), softWrap = false).size.width <= with(density) { TEXT_WIDTH.dp.toPx() }
        val title = if (oneLine) card.title else GreetingCards.titleLines(card.title)
        val heading = add(title, serif600(50f * scale, 1.04f, c.title).copy(lineBreak = LineBreak.Heading), TEXT_WIDTH, lines = 5)
        titleFits = heading.lineCount == title.count { it == '\n' } + 1
        if (card.line.isNotBlank()) {
            y += 9f * scale
            add(card.line, serifItalic(lineSize(card.line), 1.2f, c.accent), TEXT_WIDTH, lines = 3)
        }
        if (card.wish.isNotBlank()) {
            y += 15f * scale
            // Стих (с нови редове) — курсив, както е в макета.
            if ('\n' in card.wish) add(card.wish, serifItalic(22f * max(scale, 0.8f), 1.32f, c.ink).copy(lineBreak = LineBreak.Simple), TEXT_WIDTH)
            else add(card.wish, sansText(16.5f * max(scale, 0.8f), if (scale < 0.9f) 1.42f else 1.55f, c.ink), 436f, lines = 9)
        }
        y += 16f * scale
        ruleTop = y
        y += 9f
        val fact = listOf(card.fact, card.names).filter { it.isNotBlank() }.joinToString(" ")
        if (fact.isNotBlank()) {
            y += 14f * scale
            boxTop = y
            y += 1f + 11f * scale
            if (card.factLabel.isNotBlank()) {
                add(card.factLabel, sansSemi(9f, c.accent, spacing = 0.24f), TEXT_WIDTH, lines = 1)
                y += 4f
            }
            add(fact, sansText(12.8f * max(scale, 0.86f), if (scale < 0.9f) 1.4f else 1.5f, c.muted), TEXT_WIDTH - 34f)
            y += 12f * scale + 1f
            boxBottom = y
        }
        bottom = y
        // Без кутия под текста остава празно — той слиза малко към средата.
        shift = if (boxTop < 0f) ((LIMIT - bottom) * 0.3f).coerceIn(0f, 44f) else 0f
    }

    /** Личният ред: кратък — 25, дълъг — толкова, че да е на два реда. */
    private fun lineSize(line: String): Float {
        val w = with(density) { TEXT_WIDTH.dp.roundToPx() }
        return LINE_SIZES.map { it * max(scale, 0.8f) }.firstOrNull {
            measurer.measure(line, serifItalic(it, 1.2f, Color.Black), constraints = Constraints(maxWidth = w)).lineCount <= 2
        } ?: LINE_SIZES.last()
    }

    fun draw(scope: DrawScope) = with(scope) {
        val c = art.colors
        if (boxTop >= 0f) {
            val at = Offset(MARGIN.dp.toPx(), boxTop.dp.toPx())
            val size = Size(TEXT_WIDTH.dp.toPx(), (boxBottom - boxTop).dp.toPx())
            drawRoundRect(c.panel, at, size, CornerRadius(14.dp.toPx()))
            val half = 0.5f.dp.toPx()
            drawRoundRect(
                c.line, at + Offset(half, half), Size(size.width - 2 * half, size.height - 2 * half), CornerRadius(13.5f.dp.toPx()),
                style = Stroke(1.dp.toPx()),
            )
        }
        rule(c.accent)
        pieces.forEach { drawText(it.layout, topLeft = Offset(CENTER.dp.toPx() - it.layout.size.width / 2f, (it.top + shift).dp.toPx())) }
    }

    /** Седемте ромбчета между две чертички — 150×9. */
    private fun DrawScope.rule(color: Color) {
        val left = CENTER - 75f
        val y = ruleTop + shift + 4.5f
        val path = Path()
        for (i in 0..6) {
            val x = (left + 30f + i * 15f).dp.toPx()
            val r = (if (i == 3) 4.5f else 2.6f).dp.toPx()
            val cy = y.dp.toPx()
            path.moveTo(x, cy - r); path.lineTo(x + r, cy); path.lineTo(x, cy + r); path.lineTo(x - r, cy); path.close()
        }
        drawPath(path, color)
        for (x in listOf(left, left + 132f)) drawLine(color, Offset(x.dp.toPx(), y.dp.toPx()), Offset((x + 18f).dp.toPx(), y.dp.toPx()), 1.dp.toPx())
    }

    companion object {
        private const val MARGIN = 42f
        private const val TEXT_WIDTH = WIDTH - 2 * MARGIN
        private val LINE_SIZES = listOf(25f, 22f, 19.5f, 17f)

        /** Най-ниското място на текста: малко над долния ред. */
        const val LIMIT = FOOT_TOP - 8f
        private const val MIN_SCALE = 0.5f

        /** Най-едрият мащаб, при който всичко се събира; заглавие, което иначе се пренася, може да се свие до 0.8. */
        fun fit(card: ShareCard.Greeting, art: GreetingArt, measurer: TextMeasurer, density: Density): GreetingBody {
            var scale = 1f
            while (true) {
                val body = GreetingBody(card, art, measurer, density, scale)
                if (body.bottom <= LIMIT && (body.titleFits || scale <= 0.8f) || scale <= MIN_SCALE) return body
                scale -= 0.04f
            }
        }
    }
}
