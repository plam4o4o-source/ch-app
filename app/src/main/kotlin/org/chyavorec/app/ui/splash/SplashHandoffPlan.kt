package org.chyavorec.app.ui.splash

import androidx.compose.animation.core.Easing
import org.chyavorec.app.ui.theme.AppMotion
import kotlin.math.abs
import kotlin.math.roundToInt

/** Как си отива splash екранът (виж [SplashHandoffPlan.exit]). */
internal enum class SplashExit {
    /** Пресъздадена активност (завъртане, език): веднага, без анимация — както досега. */
    REMOVE,

    /** Заглавката на „Начало“ още не е разположена — чака се следващ кадър (до [SplashHandoffPlan.TARGET_WAIT_MS]). */
    WAIT,

    /** Кратко избледняване: намалено движение, пестене на батерията, друг екран, без икона или цел. */
    FADE,

    /** Логото „полита“ към логото в заглавката на „Начало“, а фонът избледнява. */
    FLIGHT,
}

/** Правоъгълник в координатите на прозореца (px). */
internal data class PxRect(val left: Float, val top: Float, val width: Float, val height: Float) {
    val centerX: Float get() = left + width / 2f
    val centerY: Float get() = top + height / 2f
}

/**
 * Един кадър от полета: центърът и диаметърът на кръга (бордото на splash иконата → бялата
 * емблема), непрозрачността на летящата емблема и на splash екрана.
 */
internal data class SplashFrame(
    val centerX: Float,
    val centerY: Float,
    val diameter: Float,
    val emblemAlpha: Float,
    val splashAlpha: Float,
)

/**
 * Решенията и геометрията на прехода от splash екрана към логото в заглавката на „Начало“ —
 * без Android изгледи, за да се проверяват с обикновени тестове (виж SplashHandoff).
 */
internal object SplashHandoffPlan {
    /** Полетът — една „част от екрана“ по скалата на движението (300–400 ms). */
    const val FLIGHT_MS = AppMotion.MediumMs

    /** Избледняването вместо полет (и при намалено движение/пестене на батерията). */
    const val FADE_MS = AppMotion.ShortMs

    /** Колко най-много се чака заглавката на „Начало“ след първия кадър, преди да се избледнее. */
    const val TARGET_WAIT_MS = 150L

    /**
     * Видимият кръг на splash иконата: на Android 12+ бордото зад медальона — 160 dp (иконата с
     * фон е 240 dp, кръгът — 2/3 от нея); под Android 12 core-splashscreen рисува иконата без фон
     * в 288 dp, а осмоъгълникът на медальона (0,56 от платното) е ≈ 161 dp. Изгледът е в средата.
     */
    const val ICON_DISC_DP = 160f

    /** Частта от полета, за която емблемата изплува над бордото (после е изцяло видима). */
    const val EMBLEM_FADE_PART = 0.4f

    /** Частта от полета, за която фонът на splash екрана изчезва. */
    const val SPLASH_FADE_PART = 0.75f

    /**
     * Как да си отиде splash екранът. [icon] е видимият кръг на иконата (null — няма икона),
     * [target] — логото в заглавката (null — още не е разположено), [waitedMs] — колко се е
     * чакало за него след първия кадър, [windowWidth]/[windowHeight] — размерът на прозореца.
     */
    fun exit(
        restored: Boolean,
        reducedMotion: Boolean,
        powerSave: Boolean,
        launchedToHome: Boolean,
        icon: PxRect?,
        target: PxRect?,
        waitedMs: Long,
        windowWidth: Float,
        windowHeight: Float,
    ): SplashExit = when {
        restored -> SplashExit.REMOVE
        reducedMotion || powerSave || !launchedToHome -> SplashExit.FADE
        icon == null || icon.width <= 0f || icon.height <= 0f -> SplashExit.FADE
        target == null -> if (waitedMs < TARGET_WAIT_MS) SplashExit.WAIT else SplashExit.FADE
        !isUsableTarget(target, windowWidth, windowHeight) -> SplashExit.FADE
        else -> SplashExit.FLIGHT
    }

    /**
     * Логото в заглавката става цел само ако е кръгло (квадратни граници — без изкривяване),
     * с размер и изцяло в прозореца (не под ръба при превъртян списък или в разделен екран).
     */
    fun isUsableTarget(target: PxRect, windowWidth: Float, windowHeight: Float): Boolean {
        if (target.width < 1f || target.height < 1f) return false
        if (abs(target.width - target.height) > 1.5f) return false
        if (windowWidth <= 0f || windowHeight <= 0f) return false
        return target.left >= -0.5f && target.top >= -0.5f &&
            target.left + target.width <= windowWidth + 0.5f && target.top + target.height <= windowHeight + 0.5f
    }

    /**
     * Видимият кръг на splash иконата: изгледът ѝ е от [left]/[top] с размер [width]×[height] (px),
     * кръгът е в средата му — [ICON_DISC_DP], но не по-голям от самия изглед. null — без размер.
     */
    fun iconDisc(left: Float, top: Float, width: Float, height: Float, density: Float): PxRect? {
        if (width <= 0f || height <= 0f || density <= 0f) return null
        val d = minOf(width, height, ICON_DISC_DP * density)
        return PxRect(left + (width - d) / 2f, top + (height - d) / 2f, d, d)
    }

    /**
     * Кадърът при линейна част [fraction] (0..1) на полета от кръга [from] към [to]: мястото и
     * размерът следват [easing] (центърът и диаметърът — заедно, без изкривяване), а
     * прозрачностите — линейно (емблемата изплува за [EMBLEM_FADE_PART], фонът изчезва за [SPLASH_FADE_PART]).
     */
    fun frame(from: PxRect, to: PxRect, fraction: Float, easing: Easing = AppMotion.StandardEasing): SplashFrame {
        val f = fraction.coerceIn(0f, 1f)
        val e = easing.transform(f)
        return SplashFrame(
            centerX = lerp(from.centerX, to.centerX, e),
            centerY = lerp(from.centerY, to.centerY, e),
            diameter = lerp(from.width, to.width, e),
            emblemAlpha = (f / EMBLEM_FADE_PART).coerceAtMost(1f),
            splashAlpha = 1f - (f / SPLASH_FADE_PART).coerceAtMost(1f),
        )
    }

    /** Отстъпът на логото в емблемата — 6% от размера ѝ в dp (както в Emblem), в px. */
    fun emblemPadding(sizePx: Int, density: Float): Int {
        val sizeDp = (sizePx / density).roundToInt()
        return (sizeDp * 0.06f * density).roundToInt()
    }

    /**
     * Къде Compose рисува изображение [imageWidth]×[imageHeight] с `ContentScale.Fit` и
     * `Alignment.Center` в поле [boxWidth]×[boxHeight] (px): размерът и отместването се закръглят
     * до цели пиксели (PainterModifier + BitmapPainter). Летящата емблема рисува логото в същия
     * правоъгълник — при смяната с истинското няма отместване и с половин пиксел.
     */
    fun fitRect(boxWidth: Int, boxHeight: Int, imageWidth: Int, imageHeight: Int): IntBox {
        if (boxWidth <= 0 || boxHeight <= 0 || imageWidth <= 0 || imageHeight <= 0) return IntBox(0, 0, 0, 0)
        val scale = minOf(boxWidth.toFloat() / imageWidth, boxHeight.toFloat() / imageHeight)
        val w = (imageWidth * scale).roundToInt()
        val h = (imageHeight * scale).roundToInt()
        return IntBox(((boxWidth - w) / 2f).roundToInt(), ((boxHeight - h) / 2f).roundToInt(), w, h)
    }

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
}

/** Правоъгълник в цели пиксели. */
internal data class IntBox(val left: Int, val top: Int, val width: Int, val height: Int)
