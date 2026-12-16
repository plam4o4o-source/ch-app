package org.chyavorec.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.Brand
import kotlin.math.hypot

/**
 * Смяна на темата или палитрата (Настройки) с кръгово разкриване от натиснатия контрол: снимка
 * на стария екран (веднъж, при натискането) се рисува върху новия и в нея се отваря растящ кръг
 * със златен кант — новите цветове „изгряват“ от мястото на докосването.
 *
 * Евтино и без накъсване: един кадър се записва в GraphicsLayer и се взима като картинка; докато
 * кръгът расте, само тя се прерисува (кръгът се чете при рисуване), а темата под нея се сменя
 * наведнъж ([instant]) — не цвят по цвят, който прекомпозира целия екран на всеки кадър. Смяната
 * не пресъздава активността (темата е състояние в Compose). При намалено движение, при зает
 * разкриващ кадър или ако снимката не стане — смяната е веднага, както досега.
 */
@Stable
class ThemeReveal internal constructor() {
    /** Темата под снимката се сменя наведнъж (чете се от [org.chyavorec.app.ui.theme.animateColorScheme]). */
    var instant by mutableStateOf(false)
        private set

    /**
     * Цветът на канта по ръба на кръга — задава го темата под разкриването (злато; в „Нощ“ —
     * виолетово). Чете се само при рисуване.
     */
    var edge: Color = Brand.Gold

    internal var capturing by mutableStateOf(false)
    internal var snapshot by mutableStateOf<ImageBitmap?>(null)
    internal var origin = Offset.Unspecified
    internal val progress = Animatable(0f)

    /** Записаният кадър — пише се при рисуване, затова не е състояние. */
    @Volatile internal var recorded = false

    /** Ключът на текущата тема (режим, палитра…) — сменя се, щом новата тема е композирана. */
    internal var themeKey by mutableStateOf<Any?>(null)

    internal var reduced = false
    internal var capture: (suspend () -> ImageBitmap?)? = null

    /**
     * Сменя темата с [apply] (записът на настройката), като новата се разкрива в кръг от [from]
     * (в координатите на прозореца; без него — от средата). Без анимация — само [apply].
     */
    suspend fun change(from: Offset?, apply: suspend () -> Unit) {
        val grab = capture
        if (reduced || grab == null || snapshot != null || capturing) {
            apply()
            return
        }
        val before = themeKey
        val image = try {
            recorded = false
            capturing = true
            // Кадърът със записа (и още един — за сигурност, че е нарисуван).
            var frames = 0
            while (!recorded && frames++ < 3) withFrameNanos { }
            // Бавна снимка (зает GPU) — по-добре веднага, отколкото със закъснение.
            if (recorded) withTimeoutOrNull(CAPTURE_TIMEOUT_MS) { grab() } else null
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        } finally {
            capturing = false
        }
        if (image == null) {
            apply()
            return
        }
        origin = from ?: Offset.Unspecified
        progress.snapTo(0f)
        snapshot = image
        instant = true
        try {
            apply()
            // Новата тема идва от настройките (DataStore) — след композирането ѝ кръгът тръгва.
            withTimeoutOrNull(THEME_WAIT_MS) { snapshotFlow { themeKey }.first { it != before } }
            withFrameNanos { }
            progress.animateTo(1f, tween(REVEAL_MS, easing = FastOutSlowInEasing))
        } finally {
            snapshot = null
            instant = false
        }
    }

    internal companion object {
        /** Колко трае разкриването. */
        const val REVEAL_MS = AppMotion.LongMs + AppMotion.ShortMs

        /** Най-много толкова за снимката на стария екран (обикновено — няколко ms). */
        const val CAPTURE_TIMEOUT_MS = 250L

        /** Ако новата тема не дойде дотогава (напр. същата тема), снимката се маха. */
        const val THEME_WAIT_MS = 1_500L

        /** Радиусът, при който кръг около [origin] покрива целия [size]: до най-далечния ъгъл. */
        fun coverRadius(origin: Offset, size: Size): Float {
            val o = if (origin.isSpecified) origin else Offset(size.width / 2f, size.height / 2f)
            return maxOf(
                hypot(o.x, o.y), hypot(size.width - o.x, o.y),
                hypot(o.x, size.height - o.y), hypot(size.width - o.x, size.height - o.y),
            )
        }
    }
}

/** Разкриването на темата за екраните под [ThemeRevealHost] (`null` — без него: смяната е веднага). */
val LocalThemeReveal = staticCompositionLocalOf<ThemeReveal?> { null }

/**
 * Корен за [ThemeReveal]: рисува съдържанието (при натискане — веднъж през GraphicsLayer, за
 * снимката) и над него — снимката на стария екран с растящ кръг. [themeKey] — текущата тема
 * (сменя ли се, разкриването тръгва).
 */
@Composable
fun ThemeRevealHost(themeKey: Any, content: @Composable () -> Unit) {
    val reveal = remember { ThemeReveal() }
    val layer = rememberGraphicsLayer()
    reveal.reduced = rememberReducedMotion()
    reveal.capture = { layer.toImageBitmap() }
    SideEffect { reveal.themeKey = themeKey }
    val hole = remember { Path() }
    Box(
        Modifier.fillMaxSize().drawWithContent {
            if (reveal.capturing) {
                layer.record { this@drawWithContent.drawContent() }
                drawLayer(layer)
                reveal.recorded = true
            } else {
                drawContent()
            }
            val image = reveal.snapshot ?: return@drawWithContent
            val o = reveal.origin.takeIf { it.isSpecified } ?: Offset(size.width / 2f, size.height / 2f)
            val r = ThemeReveal.coverRadius(o, size) * reveal.progress.value
            hole.rewind()
            hole.addOval(Rect(o, r))
            clipPath(hole, ClipOp.Difference) { drawImage(image) }
            // Кантът по ръба (злато или конецът на новата палитра) на кръга — като конец, който „разшива“ старото.
            if (r > 0f) drawCircle(reveal.edge, r, o, alpha = 0.7f * (1f - reveal.progress.value), style = Stroke(2.dp.toPx()))
        },
    ) {
        CompositionLocalProvider(LocalThemeReveal provides reveal, content = content)
    }
}

/** Мястото на контрол, от който тръгва разкриването ([revealAnchor]); центърът — при докосването. */
class RevealAnchor {
    internal var coords: LayoutCoordinates? = null

    /** Средата на контрола в координатите на прозореца, ако е на екрана. */
    fun center(): Offset? = coords?.takeIf { it.isAttached }?.boundsInRoot()?.center
}

@Composable
fun rememberRevealAnchor(): RevealAnchor = remember { RevealAnchor() }

/** Запомня мястото на контрола за [anchor] (без прекомпозиция; центърът се смята при докосване). */
fun Modifier.revealAnchor(anchor: RevealAnchor): Modifier = onPlaced { anchor.coords = it }
