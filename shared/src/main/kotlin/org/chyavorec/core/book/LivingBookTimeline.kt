package org.chyavorec.core.book

import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

/** Вариантите на „Живата книга“ (одобрени мостри) и колко трае всеки. */
enum class LivingBookVariant(val durationMs: Int, val loops: Boolean = false) {
    /** Пълната: затворена книга се отваря, два листа се прелистват, позлатата се избродира. */
    FULL(1400),

    /** Кратката: само отварянето и един лист. */
    MINI(450),

    /** Зареждането: отворена книга, листата се прелистват — цикъл, само докато се зарежда. */
    LOADING(1800, loops = true),

    /** Успехът: отваря се, лист и отметка. */
    SUCCESS(900),
}

/** Един кадър: какво се вижда от книгата. Изменяем — един обект за всички кадри, без заделяне. */
class LivingBookFrame {
    var alpha = 1f
    var scale = 1f

    /** Корицата: 0 — затворена, 1 — отворена. */
    var open = 0f

    /** Листата, които се прелистват ([flipCount] на брой): 0 — вдясно, 1 — легнал вляво. */
    var flip0 = 0f
    var flip1 = 0f
    var flipCount = 0

    /** Каква част от листата е вляво; отрицателно — следва прелистените. */
    var left = -1f

    /** Златните ромбчета на страницата и над книгата. */
    var accent = 0f

    /** Отметката: до 0,35 — късата черта, после дългата. */
    var check = 0f

    fun flip(i: Int): Float = if (i == 0) flip0 else flip1

    private fun reset() {
        alpha = 1f; scale = 1f; open = 1f
        flip0 = 0f; flip1 = 0f; flipCount = 0
        left = -1f; accent = 0f; check = 0f
    }

    /** Кадърът на [variant] в момента [ms]. Времената са от одобрените мостри. */
    fun at(variant: LivingBookVariant, ms: Float): LivingBookFrame {
        reset()
        when (variant) {
            LivingBookVariant.FULL -> {
                alpha = part(ms, 0f, 150f)
                scale = (0.9f + 0.1f * easeOut(part(ms, 0f, 220f))) * (1f + 0.025f * sin(PI * part(ms, 1050f, 1400f)).toFloat())
                open = easeInOut(part(ms, 180f, 680f))
                flipCount = 2
                flip0 = easeInOut(part(ms, 640f, 960f))
                flip1 = easeInOut(part(ms, 740f, 1060f))
                accent = part(ms, 1000f, 1330f)
            }
            LivingBookVariant.MINI -> {
                open = easeInOut(part(ms, 0f, 330f))
                flipCount = 1
                flip0 = easeInOut(part(ms, 190f, 450f))
            }
            LivingBookVariant.LOADING -> {
                val t = ms % variant.durationMs
                left = 0.35f
                flipCount = 2
                // Легналият лист започва отначало отдясно (отдолу всичко е същото — не се вижда прескок).
                flip0 = easeInOut(part(t, 0f, 700f)).let { if (it >= 1f) 0f else it }
                flip1 = easeInOut(part(t, 550f, 1250f)).let { if (it >= 1f) 0f else it }
            }
            LivingBookVariant.SUCCESS -> {
                open = easeInOut(part(ms, 0f, 360f))
                flipCount = 1
                flip0 = easeInOut(part(ms, 210f, 520f))
                check = part(ms, 520f, 860f)
            }
        }
        return this
    }

    /**
     * Спокойният кадър (намалено движение): отворената книга със златото; при успех — с отметката,
     * при кратката — просто отворена. За еднократните е същият като последния им кадър.
     */
    fun rest(variant: LivingBookVariant): LivingBookFrame =
        if (variant.loops) at(LivingBookVariant.FULL, LivingBookVariant.FULL.durationMs.toFloat())
        else at(variant, variant.durationMs.toFloat())
}

/** Колко от отрязъка [from]–[to] е минало в [t] (0–1). */
internal fun part(t: Float, from: Float, to: Float): Float = ((t - from) / (to - from)).coerceIn(0f, 1f)

internal fun easeInOut(t: Float): Float = if (t < 0.5f) 4 * t * t * t else 1 - (-2 * t + 2).pow(3) / 2

internal fun easeOut(t: Float): Float = 1 - (1 - t) * (1 - t) * (1 - t)

internal fun smooth(t: Float): Float = t * t * (3 - 2 * t)
