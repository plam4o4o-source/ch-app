package org.chyavorec.app.ui.screens.news

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.ColorMath
import org.chyavorec.app.ui.theme.LocalExtendedColors
import kotlin.math.roundToInt

/*
 * Четенето на статия: „конец“ на прочетеното (кръстат бод по горния ръб), паралакс на
 * снимката и плаваща лента с действията (скрива се при четене надолу, връща се нагоре и в края).
 * Превъртането се чете само в слоя/при рисуване — без рекомпозиция на кадър.
 */

/** Математиката на четенето — чисти функции. */
internal object ArticleReading {
    /** Снимката се движи с половината от скоростта на текста. */
    const val PARALLAX = 0.5f

    /** Колко да се превърти в една посока, за да се скрие/покаже лентата с действията (~ред текст). */
    val TOOLBAR_TRAVEL: Dp = 24.dp

    /** Най-малкият отстъп под последния ред (без измерена лента): хапчето 64 dp + 16 dp + въздух. */
    val END_PADDING: Dp = 104.dp

    /** Въздухът между последния ред и лентата (над нея), когато е измерена. */
    val END_GAP: Dp = 24.dp

    /** Отстъпът под текста: лентата ([toolbarPx], отстояние [offsetPx] от ръба) и [gapPx] — не по-малко от [minPx]. */
    fun endPadding(toolbarPx: Int, offsetPx: Float, gapPx: Float, minPx: Float): Float =
        maxOf(minPx, if (toolbarPx > 0) toolbarPx + offsetPx + gapPx else minPx)

    /** Височината на „конеца“ на прочетеното под лентата със заглавието. */
    val THREAD_HEIGHT: Dp = 3.dp

    /** „Конецът“ е само за дълъг текст — поне толкова екрана (по-кратък се вижда почти целият). */
    const val LONG_READ_SCREENS = 1.5f

    /** Най-малкият контраст на конеца спрямо фона (WCAG 1.4.11 за графични елементи). */
    const val THREAD_MIN_CONTRAST = 3.0

    /** Дали текстът с височина [textHeight] е достатъчно дълъг за „конеца“ в прозорец [viewport]. */
    fun isLongRead(textHeight: Int, viewport: Int): Boolean = viewport > 0 && textHeight >= viewport * LONG_READ_SCREENS

    /**
     * Прочетената част от самия текст (без заглавната снимка отгоре и снимките след него): 0 —
     * началото му ([textTop] в превъртаното съдържание) е горе в прозореца, 1 — краят му е долу.
     * Неизмерен или по-нисък от прозореца текст — 0.
     */
    fun textFraction(scroll: Int, textTop: Int, textHeight: Int, viewport: Int): Float {
        val range = textHeight - viewport
        if (viewport <= 0 || range <= 0) return 0f
        return ((scroll - textTop).toFloat() / range).coerceIn(0f, 1f)
    }

    /** Текстът като елемент на списък: [offset] — горният му ръб спрямо прозореца (под нулата — превъртян нагоре). */
    fun itemFraction(offset: Int, size: Int, viewport: Int): Float = textFraction(-offset, 0, size, viewport)

    /**
     * Цветът на конеца: акцентът на темата (злато в „Яворец“), а ако се губи на фона [background]
     * (под [THREAD_MIN_CONTRAST]) — смесен към мастилото [ink], докато се отличи. ARGB, непрозрачни.
     */
    fun threadColor(accent: Int, background: Int, ink: Int): Int {
        var t = 0f
        var c = accent
        while (ColorMath.contrast(c, background) < THREAD_MIN_CONTRAST && t < 1f) {
            t = minOf(1f, t + 0.1f)
            c = ColorMath.mix(accent, ink, t)
        }
        return c
    }

    /** Колко от снимката е „изминала“ (0 — в покой, 1 — превъртяна с цялата си височина). */
    fun heroProgress(scroll: Float, heroHeight: Float): Float =
        if (heroHeight <= 0f) 0f else (scroll / heroHeight).coerceIn(0f, 1f)

    /**
     * Лентата с действията и изминатото в една посока [travel] (< 0 — към края на статията).
     * Бавното четене е много малки стъпки (по няколко пиксела на кадър) — затова се брои
     * изминатото, а не отделната стъпка.
     */
    data class ToolbarState(val visible: Boolean = true, val travel: Float = 0f)

    /**
     * След превъртане с [consumedDy]: изминатото в същата посока се натрупва (смяната на
     * посоката започва отначало); над [threshold] към края лентата се скрива, към началото — се връща.
     */
    fun toolbarStep(state: ToolbarState, consumedDy: Float, threshold: Float): ToolbarState {
        if (consumedDy == 0f) return state
        val travel = if (state.travel == 0f || (state.travel < 0f) == (consumedDy < 0f)) state.travel + consumedDy else consumedDy
        return when {
            travel <= -threshold -> ToolbarState(visible = false)
            travel >= threshold -> ToolbarState(visible = true)
            else -> state.copy(travel = travel)
        }
    }
}

/** Следи превъртането на статията и казва дали лентата с действията да се вижда. */
internal class ToolbarScrollConnection(private val thresholdPx: Float) : NestedScrollConnection {
    private var state = ArticleReading.ToolbarState()
    var visible by mutableStateOf(true)
        private set

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        state = ArticleReading.toolbarStep(state, consumed.y, thresholdPx)
        if (visible != state.visible) visible = state.visible
        return Offset.Zero
    }
}

/**
 * Паралакс на заглавната снимка: при превъртане тя се движи с [ArticleReading.PARALLAX] от
 * скоростта на текста, леко се уголемява и избледнява. Слага се след `clip` — изрязва се в рамката.
 */
internal fun Modifier.heroParallax(scroll: ScrollState): Modifier = graphicsLayer {
    val s = scroll.value.toFloat()
    val f = ArticleReading.heroProgress(s, size.height)
    translationY = s * ArticleReading.PARALLAX
    val k = 1f + 0.06f * f
    scaleX = k
    scaleY = k
    alpha = 1f - 0.4f * f
}

/** Къде е текстът в превъртаното съдържание (пиксели) — мери се при подреждане ([readingText]). */
@Stable
internal class TextSpan {
    var top by mutableIntStateOf(0)
    var height by mutableIntStateOf(0)
}

/** Отбелязва текста на статията за „конеца“: горният му ръб в превъртаното съдържание и височината. */
internal fun Modifier.readingText(span: TextSpan): Modifier = onPlaced { c ->
    // Спрямо съдържанието на превъртаната колона — не се мени при превъртане (само при нов текст).
    val top = c.positionInParent().y.roundToInt()
    if (span.top != top) span.top = top
    if (span.height != c.size.height) span.height = c.size.height
}

/**
 * Прочетеното и дали текстът е достатъчно дълъг — производни (derivedStateOf) на превъртането:
 * [long] се мени рядко (рекомпозиция само тогава), [fraction] се чете само при рисуването на конеца.
 */
internal class ReadingProgress(val long: State<Boolean>, val fraction: State<Float>)

/** Прочетеното в статия с превъртане [scroll] и текст [span]. */
@Composable
internal fun rememberReadingProgress(scroll: ScrollState, span: TextSpan): ReadingProgress = remember(scroll, span) {
    ReadingProgress(
        long = derivedStateOf { ArticleReading.isLongRead(span.height, scroll.viewportSize) },
        fraction = derivedStateOf { ArticleReading.textFraction(scroll.value, span.top, span.height, scroll.viewportSize) },
    )
}

/**
 * Прочетеното в страница-списък [list], чийто текст е елементът [index]. Подминат нагоре
 * текст (видими са само елементите след него) — прочетен; дълъг е, щом е имало накъде да се подмине.
 */
@Composable
internal fun rememberReadingProgress(list: LazyListState, index: Int): ReadingProgress = remember(list, index) {
    fun text() = list.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
    fun viewport() = list.layoutInfo.viewportSize.height
    ReadingProgress(
        long = derivedStateOf { text()?.let { ArticleReading.isLongRead(it.size, viewport()) } ?: (list.firstVisibleItemIndex > index) },
        fraction = derivedStateOf {
            text()?.let { ArticleReading.itemFraction(it.offset, it.size, viewport()) } ?: if (list.firstVisibleItemIndex > index) 1f else 0f
        },
    )
}

/**
 * „Конецът“ на прочетеното: тънка (3 dp) линия под лентата със заглавието — ред кръстати бодове,
 * избродиран до [progress] (0..1), със светла точка-игла в края, над едва видима основа по цялата
 * ширина. При намалено движение — обикновена линия; не се анимира — просто следва превъртането.
 * Цветът е акцентът на темата (злато върху пергамента; в тъмна, OLED и с висок контраст — техният
 * акцент, поне 3:1 спрямо фона). Декоративен — скрит от TalkBack (позицията се чува от самия текст).
 * [progress] се чете само при рисуване: превъртането не прекомпозира нищо.
 */
@Composable
internal fun ReadingThread(progress: () -> Float, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val accent = LocalExtendedColors.current.gold
    val background = MaterialTheme.colorScheme.background
    val ink = MaterialTheme.colorScheme.onSurface
    val gold = remember(accent, background, ink) { Color(ArticleReading.threadColor(accent.toArgb(), background.toArgb(), ink.toArgb())) }
    Spacer(
        modifier.clearAndSetSemantics { }.drawWithCache {
            val h = size.height
            val inset = h * 0.14f
            val stitches = Path()
            if (!reduced) {
                // Всеки бод е „X“ с ширина колкото височината — допират се с ъглите, като ред по канава.
                var x = 0f
                while (x < size.width) {
                    stitches.moveTo(x + inset, h - inset); stitches.lineTo(x + h - inset, inset)
                    stitches.moveTo(x + inset, inset); stitches.lineTo(x + h - inset, h - inset)
                    x += h
                }
            }
            val thread = Stroke(width = h * 0.34f, cap = StrokeCap.Round)
            // Основата — колко има още; тънка и бледа, за да не спори с текста.
            val base = gold.copy(alpha = 0.22f)
            val baseHeight = maxOf(1f, h * 0.3f)
            onDrawBehind {
                val end = size.width * progress().coerceIn(0f, 1f)
                // Започнат текст — лентичката е плътна (редовете минават под нея, не през бодовете);
                // в началото — само основата над снимката.
                if (end > 0f) drawRect(background)
                drawRect(base, Offset(0f, (h - baseHeight) / 2f), Size(size.width, baseHeight))
                if (end <= 0f) return@onDrawBehind
                if (reduced) {
                    drawRect(gold, Offset(0f, h * 0.2f), Size(end, h * 0.6f))
                } else {
                    clipRect(right = end) { drawPath(stitches, gold, style = thread) }
                    drawCircle(Brand.GoldLight, h * 0.4f, Offset(end, h / 2f))
                }
            }
        },
    )
}

/**
 * Плаващата лента с действията на статията — по образеца на плаващата лента на Material 3
 * Expressive (хапче 64 dp, бутони 48 dp), с тънък златен кант. [visible] — скрива се надолу
 * (при намалено движение — само избледнява). [onHeight] — височината ѝ (за отстъпа под текста).
 */
@Composable
internal fun ArticleToolbar(
    visible: Boolean,
    modifier: Modifier = Modifier,
    onHeight: (Int) -> Unit = {},
    content: @Composable RowScope.() -> Unit,
) {
    val reduced = rememberReducedMotion()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reduced) fadeIn() else slideInVertically { it } + fadeIn(),
        exit = if (reduced) fadeOut() else slideOutVertically { it } + fadeOut(),
        label = "article-toolbar",
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, LocalExtendedColors.current.gold.copy(alpha = 0.35f)),
            modifier = Modifier.semantics { isTraversalGroup = true }.onSizeChanged { onHeight(it.height) },
        ) {
            Row(
                Modifier.heightIn(min = 64.dp).padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}
