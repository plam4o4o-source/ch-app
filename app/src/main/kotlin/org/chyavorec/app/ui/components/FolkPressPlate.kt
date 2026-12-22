package org.chyavorec.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.LocalExtendedColors
import kotlin.math.min

/** Ромбът, който се „разцъфва“ в розетка при натискане (двете форми на плочките — [FolkShapes]). */
internal object FolkPressMorph {
    val morph: Morph by lazy { Morph(FolkShapes.rhombus, FolkShapes.rosette) }
}

/** Пътят на междинната форма в пиксели — един и същ обект, строи се наново само при нов прогрес. */
internal class FolkPressPath(radius: Float, cx: Float, cy: Float) {
    private val platformPath = android.graphics.Path()
    private val path = platformPath.asComposePath()
    private val toPlate = android.graphics.Matrix().apply {
        setScale(radius, radius)
        postTranslate(cx, cy)
    }
    private var last = Float.NaN

    fun at(progress: Float): Path {
        if (progress != last) {
            FolkPressMorph.morph.toPath(progress, platformPath)
            platformPath.transform(toPlate)
            last = progress
        }
        return path
    }
}

/**
 * Плочката с икона на голям бутон (бързите действия в „Моето“): в покой — ромбът на [FolkIconPlate]
 * (същата готова картинка), а докато бутонът ([interactions]) е натиснат, ромбът се „разцъфва“ в
 * розетката и леко пораства; при пускане се връща с пружина. Краткото докосване също се вижда:
 * формата стига поне до [TAP_PEAK] и тогава се връща. При намалено движение — винаги ромб.
 * Стойността се чете само при рисуване (без рекомпозиция на кадър).
 */
@Composable
fun FolkPressPlate(
    icon: ImageVector,
    interactions: InteractionSource,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    content: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    val reduced = rememberReducedMotion()
    val dark = LocalExtendedColors.current.isDark
    val rim = if (dark || container.alpha < 1f) content.copy(alpha = FolkPlateBitmaps.RIM_ALPHA) else Color.Unspecified
    val press = remember { Animatable(0f) }
    LaunchedEffect(interactions, reduced) {
        if (reduced) {
            press.snapTo(0f)
            return@LaunchedEffect
        }
        interactions.interactions.filterIsInstance<PressInteraction>().collectLatest { i ->
            if (i is PressInteraction.Press) {
                press.animateTo(1f, AppMotion.fastSpatial())
            } else {
                if (i is PressInteraction.Release && press.value < TAP_PEAK) press.animateTo(TAP_PEAK, tween(AppMotion.QuickMs))
                press.animateTo(0f, AppMotion.defaultSpatial())
            }
        }
    }
    val plate = remember(container, rim, dark, press) {
        Modifier.drawWithCache {
            val plateSize = this.size
            val bitmap = FolkPlateBitmaps.get(FolkMotif.RHOMBUS, plateSize, container, rim, solid = dark, density = this)
            // Както в готовата картинка: същият радиус, градиент и ръб.
            val rimPx = if (rim.isSpecified) 1.dp.toPx() else 0f
            val radius = min(plateSize.width, plateSize.height) / 2f * 0.98f - rimPx / 2f
            val shape = FolkPressPath(radius, plateSize.width / 2f, plateSize.height / 2f)
            val fill = if (dark) SolidColor(container) else Brush.linearGradient(
                listOf(container, container.copy(alpha = container.alpha * 0.55f)),
                start = Offset.Zero, end = Offset(plateSize.width, plateSize.height),
            )
            val stroke = Stroke(rimPx)
            onDrawBehind {
                val p = press.value
                if (p == 0f) {
                    drawImage(bitmap)
                } else {
                    val path = shape.at(p.coerceIn(0f, 1f))
                    val grow = 1f + PRESS_GROW * p
                    scale(grow, grow) {
                        drawPath(path, fill)
                        if (rimPx > 0f) drawPath(path, rim, style = stroke)
                    }
                }
            }
        }
    }
    Box(modifier.size(size).then(plate), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(size * 0.46f))
    }
}

/** Докъде стига превръщането при кратко докосване (пръстът е вдигнат, преди пружината да се развие). */
private const val TAP_PEAK = 0.7f

/** Колко пораства натиснатата плочка. */
private const val PRESS_GROW = 0.06f
