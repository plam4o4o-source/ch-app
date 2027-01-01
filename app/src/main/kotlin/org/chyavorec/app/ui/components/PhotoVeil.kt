package org.chyavorec.app.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

/** Мастиленият воал зад пергаментов и златен текст — толкова плътен, че да се чете и върху бяла снимка (4,5:1). */
internal const val INK_TEXT_VEIL = 0.62f

/** Черният воал зад бял текст — същото изискване. */
internal const val BLACK_TEXT_VEIL = 0.56f

/** Спирките на воала — [fraction] от височината и плътността там ([photoVeilStops]). */
internal class VeilStop(val fraction: Float, val alpha: Float)

/**
 * Воал, който прелива само извън текста: на [fade] от свободния си край (горния при [up], долния иначе) вече е [text] и
 * оттам до другия край расте до [edge]. Преливането по цялата височина оставяше текста върху почти прозрачното.
 */
internal fun photoVeilStops(height: Float, fade: Float, text: Float, edge: Float, up: Boolean): List<VeilStop> {
    val at = if (height > 0f) (fade / height).coerceIn(0f, 1f) else 0f
    return if (up) listOf(VeilStop(0f, 0f), VeilStop(at, text), VeilStop(1f, edge))
    else listOf(VeilStop(0f, edge), VeilStop(1f - at, text), VeilStop(1f, 0f))
}

/** Рисува воала ([photoVeilStops]) зад съдържанието; отстъпът към свободния край е същият [fade]. */
internal fun Modifier.photoVeil(color: Color, fade: Dp, text: Float, edge: Float, up: Boolean): Modifier = drawWithCache {
    val stops = photoVeilStops(size.height, fade.toPx(), text, edge, up).map { it.fraction to color.copy(alpha = it.alpha) }
    val brush = Brush.verticalGradient(*stops.toTypedArray())
    onDrawBehind { drawRect(brush) }
}
