package org.chyavorec.app.ui.screens.member

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.chyavorec.app.ui.components.GuardedShader
import org.chyavorec.app.ui.components.LocalAgslEnabled
import org.chyavorec.app.ui.components.ShaderPool
import org.chyavorec.app.ui.components.ShaderTags
import org.chyavorec.app.ui.screens.my.CardFoil
import org.chyavorec.app.ui.screens.my.Tilt
import org.chyavorec.app.ui.theme.MemberCardColors

/**
 * Златният отблясък на членската карта: ивица светлина и мек блясък, които следват наклона на
 * телефона — същият наклон и същата сметка като фолиото на читателската карта ([CardFoil]), но
 * само в злато и по-тихо, без дъга. Рисува се ПОД текста и само изсветлява (Screen), най-много с
 * [STRENGTH] — текстът остава четлив (тестът смята контраста).
 */
internal object MemberSheen {
    /** Най-голямата плътност на златото върху зеленото. */
    const val STRENGTH = 0.12f

    /** Къде по картата е точката: посоката на ивицата (дялове от ширината и височината, общо 1). */
    const val ALONG_X = 0.78f
    const val ALONG_Y = 0.22f

    /** Половин ширина на ивицата (в същите дялове). */
    const val BAND = 0.2f

    /** Униформите на [SOURCE] — всички се задават от кода (тестът сверява с текста). */
    val UNIFORMS = listOf("uResolution", "uStrength", "uSheen", "uGlint", "uGlintStrength", "uGold")

    const val SOURCE: String = """
uniform float2 uResolution;
uniform float uStrength;
uniform float uSheen;
uniform float2 uGlint;
uniform float uGlintStrength;
layout(color) uniform half4 uGold;

float hash(float2 p) {
    return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453);
}

half4 main(float2 p) {
    float2 uv = p / uResolution;
    float e = (uv.x * $ALONG_X + uv.y * $ALONG_Y - uSheen) / $BAND;
    float band = 0.6 * exp(-e * e) + 0.4 * exp(-e * e * 9.0);
    float2 d = (uv - uGlint) * float2(uResolution.x / uResolution.y, 1.0);
    float glint = uGlintStrength * exp(-dot(d, d) * 7.0);
    float a = clamp(band + glint, 0.0, 1.0) * uStrength;
    a = clamp(a + (hash(p) - 0.5) / 255.0, 0.0, 1.0);
    return half4(half3(float3(uGold.rgb) * a), half(a));
}
"""
}

/** Слоят с отблясъка — свой, за да не прерисува наклонът и текста. [edgeInset]/[edgeRadius] — златната рамка, която също „хваща“ светлината. */
@Composable
internal fun MemberSheenLayer(tilt: Tilt, edgeInset: Dp, edgeRadius: Dp, modifier: Modifier = Modifier) {
    val agsl = LocalAgslEnabled.current && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val shader = remember(agsl) { if (agsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) MemberSheenShader.createOrNull() else null }
    DisposableEffect(shader) {
        onDispose { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) shader?.release() }
    }
    val draw = remember(shader, tilt, edgeInset, edgeRadius) {
        Modifier.drawWithCache {
            val ready = shader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader.resize(size.width, size.height)
            val glow = SheenGradients(size.width, size.height)
            val line = 1.dp.toPx()
            val inset = edgeInset.toPx() + line / 2f
            val edgeSize = Size((size.width - 2 * inset).coerceAtLeast(0f), (size.height - 2 * inset).coerceAtLeast(0f))
            val corner = CornerRadius((edgeRadius.toPx() - line / 2f).coerceAtLeast(0f))
            val edge = Stroke(line)
            onDrawBehind {
                val s = tilt.shine
                // Ивицата се мести по посоката си: местенето на градиента = местене на точките му.
                val shift = glow.axis * (s.sheen - 0.5f)
                if (ready && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader.update(s)) {
                    drawRect(shader.brush, blendMode = BlendMode.Screen)
                } else {
                    val full = size
                    translate(shift.x, shift.y) { drawRect(glow.band, topLeft = -shift, size = full, blendMode = BlendMode.Screen) }
                    translate(s.glintX * full.width, s.glintY * full.height) {
                        drawCircle(glow.glint, glow.glintRadius, Offset.Zero, alpha = s.glintStrength, blendMode = BlendMode.Screen)
                    }
                }
                translate(shift.x, shift.y) {
                    drawRoundRect(glow.edge, topLeft = Offset(inset, inset) - shift, size = edgeSize, cornerRadius = corner, style = edge)
                }
            }
        }
    }
    Spacer(modifier.clearAndSetSemantics { }.graphicsLayer { }.then(draw))
}

/** Градиентите за размер [w]×[h] в покой: ивицата и блясъкът без шейдър, и светлината по рамката. */
private class SheenGradients(w: Float, h: Float) {
    /** Пътят на ивицата от единия до другия край на картата — същата посока като в шейдъра. */
    val axis: Offset = run {
        val gx = MemberSheen.ALONG_X / w.coerceAtLeast(1f)
        val gy = MemberSheen.ALONG_Y / h.coerceAtLeast(1f)
        Offset(gx, gy) / (gx * gx + gy * gy)
    }
    val band = along(MemberSheen.STRENGTH * 0.6f, MemberSheen.BAND * 1.6f)
    val edge = along(0.9f, MemberSheen.BAND)
    val glintRadius = (h * 0.6f).coerceAtLeast(1f)
    val glint = Brush.radialGradient(
        listOf(Gold.copy(alpha = MemberSheen.STRENGTH), Gold.copy(alpha = 0f)), center = Offset.Zero, radius = glintRadius,
    )

    private fun along(alpha: Float, half: Float) = Brush.linearGradient(
        (0.5f - half) to Gold.copy(alpha = 0f), 0.5f to Gold.copy(alpha = alpha), (0.5f + half) to Gold.copy(alpha = 0f),
        start = Offset.Zero, end = axis,
    )

    private companion object {
        val Gold = MemberCardColors.GoldLight
    }
}

/** RuntimeShader-ът на отблясъка (API 33+); при грешка — резервните градиенти. */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal class MemberSheenShader private constructor(private val guarded: GuardedShader) {
    val brush get() = guarded.brush

    fun resize(w: Float, h: Float): Boolean = guarded.guard {
        setFloatUniform("uResolution", w.coerceAtLeast(1f), h.coerceAtLeast(1f))
        setFloatUniform("uStrength", MemberSheen.STRENGTH)
        setColorUniform("uGold", MemberCardColors.GoldLight.toArgb())
    }

    fun update(s: CardFoil.Shine): Boolean = guarded.guard {
        setFloatUniform("uSheen", s.sheen)
        setFloatUniform("uGlint", s.glintX, s.glintY)
        setFloatUniform("uGlintStrength", s.glintStrength)
    }

    /** Картата изчезва — шейдърът се връща в [ShaderPool]. */
    fun release() = guarded.release()

    companion object {
        const val TAG = ShaderTags.MEMBER
        fun createOrNull(): MemberSheenShader? = ShaderPool.take(ShaderPool.MEMBER)?.let(::MemberSheenShader)
    }
}
