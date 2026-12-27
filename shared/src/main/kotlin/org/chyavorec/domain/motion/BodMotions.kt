package org.chyavorec.domain.motion

import kotlin.math.PI
import kotlin.math.sin

/**
 * Къде се рисува кадърът: линии от бодове ([line] — първите [count] числа от масива, x и y по ред),
 * плътен ромб и изрязване до правоъгълник (между [clip] и [unclip]). Масивът е работен — ползва се
 * веднага, не се пази.
 */
interface BodSink {
    fun line(points: FloatArray, count: Int, closed: Boolean)
    fun diamond(x: Float, y: Float, r: Float)
    fun clip(left: Float, top: Float, right: Float, bottom: Float)
    fun unclip()
}

/**
 * Трите малки движения „Бод“ (образецът „Жива книга“, одобрен от собственика): чертежът на всеки
 * кадър върху решетката 24 × 24, без Android — рисува го `AnimatedBod`. Кадърът зависи само от хода
 * 0…1; времето е линейно, ускорението и забавянето са вътре в чертежа.
 *
 * Пресмята се в един работен масив (без нови обекти на кадър) — само от една нишка.
 */
class BodMotions {
    enum class Kind(val millis: Int) {
        /** Лупата става стрелка „Назад“ (търсенето на „Начало“) — и обратно. */
        SEARCH_BACK(300),

        /** Стрелката „надолу“ над поднос става отметка — файлът е изтеглен. */
        DOWNLOAD_DONE(350),

        /** Стрелката в календара излиза вдясно и влиза отново отляво — удължаването е прието. */
        RENEW(350),
    }

    private val scratch = FloatArray(16)

    /** Кадърът на [kind] при ход [progress] (0 — началото, 1 — краят). */
    fun frame(kind: Kind, progress: Float, sink: BodSink) {
        val k = progress.coerceIn(0f, 1f)
        when (kind) {
            Kind.SEARCH_BACK -> searchBack(k, sink)
            Kind.DOWNLOAD_DONE -> downloadDone(k, sink)
            Kind.RENEW -> renew(k, sink)
        }
    }

    // Рамката на лупата се сгъва до върха на стрелката (двойно, затова краищата са удължени с
    // половин бод — както квадратният край на линията), дръжката — до тялото ѝ, ромбът се прибира.
    private fun searchBack(k: Float, sink: BodSink) {
        val e = inOut(k)
        sink.mixed(Lens, ArrowHead, e, closed = true)
        sink.mixed(LensHandle, ArrowShaft, e, closed = false)
        val r = LENS_DIAMOND * (1f - segment(k, 0f, 0.5f))
        if (r > 0f) sink.diamond(10f, 10f, r)
    }

    private fun downloadDone(k: Float, sink: BodSink) {
        val a = inOut(segment(k, 0f, 0.5f))
        val b = inOut(segment(k, 0.35f, 1f))
        sink.fixed(Tray, closed = false)
        val drop = 2.6f * a * (1f - b)
        sink.mixed(DownShaft, CheckLong, b, closed = false, dropFrom = drop)
        sink.mixed(DownHead, CheckShort, b, closed = false, dropFrom = drop)
    }

    private fun renew(k: Float, sink: BodSink) {
        val lift = -1.2f * sin(PI.toFloat() * segment(k, 0f, 0.5f))
        sink.fixed(Leaf, closed = true)
        sink.fixed(RingLeft, closed = false, dy = lift, firstOnly = true)
        sink.fixed(RingRight, closed = false, dy = lift, firstOnly = true)
        val x = if (k < 0.5f) 12f * inOut(segment(k, 0f, 0.5f)) else -12f * (1f - out(segment(k, 0.5f, 1f)))
        // Стрелката се вижда само вътре в листа.
        sink.clip(4.4f, 6.4f, 19.6f, 19.6f)
        sink.fixed(RenewShaft, closed = false, dx = x)
        sink.fixed(RenewHead, closed = false, dx = x)
        sink.unclip()
    }

    /** Между [from] и [to]; [dropFrom] — отместване надолу на началната форма. */
    private fun BodSink.mixed(from: FloatArray, to: FloatArray, t: Float, closed: Boolean, dropFrom: Float = 0f) {
        for (i in from.indices) {
            val a = if (i % 2 == 1) from[i] + dropFrom else from[i]
            scratch[i] = a + (to[i] - a) * t
        }
        line(scratch, from.size, closed)
    }

    private fun BodSink.fixed(points: FloatArray, closed: Boolean, dx: Float = 0f, dy: Float = 0f, firstOnly: Boolean = false) {
        for (i in points.indices) {
            val moved = !firstOnly || i < 2
            scratch[i] = points[i] + if (!moved) 0f else if (i % 2 == 0) dx else dy
        }
        line(scratch, points.size, closed)
    }

    companion object {
        /** Ходът между [from] и [to] като 0…1. */
        internal fun segment(t: Float, from: Float, to: Float): Float = ((t - from) / (to - from)).coerceIn(0f, 1f)

        /** Плавно тръгване и спиране (кубично). */
        internal fun inOut(t: Float): Float = if (t < 0.5f) 4f * t * t * t else (-2f * t + 2f).let { 1f - it * it * it / 2f }

        /** Плавно спиране (кубично). */
        internal fun out(t: Float): Float = (1f - t).let { 1f - it * it * it }

        private const val LENS_DIAMOND = 2.3f

        // Лупата е точно FolkIcons.Search.
        internal val Lens = floatArrayOf(7.4f, 3f, 12.6f, 3f, 17f, 7.4f, 17f, 12.6f, 12.6f, 17f, 7.4f, 17f, 3f, 12.6f, 3f, 7.4f)
        internal val LensHandle = floatArrayOf(15.8f, 15.8f, 21f, 21f)

        // Стрелката „Назад“: рамото (11, 5.5) → (4.5, 12) → (11, 18.5), минато два пъти.
        internal val ArrowHead = floatArrayOf(7.75f, 8.75f, 11.6f, 4.9f, 7.75f, 8.75f, 4.5f, 12f, 7.75f, 15.25f, 11.6f, 19.1f, 7.75f, 15.25f, 4.5f, 12f)
        internal val ArrowShaft = floatArrayOf(6f, 12f, 20f, 12f)

        internal val Tray = floatArrayOf(3.5f, 15f, 3.5f, 20.5f, 20.5f, 20.5f, 20.5f, 15f)
        internal val DownShaft = floatArrayOf(12f, 3f, 12f, 9f, 12f, 14f)
        internal val DownHead = floatArrayOf(7.8f, 9.8f, 12f, 14f, 16.2f, 9.8f)
        internal val CheckLong = floatArrayOf(17.5f, 5f, 14f, 9.5f, 10.5f, 14f)
        internal val CheckShort = floatArrayOf(6.5f, 10f, 10.5f, 14f, 10.5f, 14f)

        // Календарът със стрелката е точно FolkIcons.Renew.
        internal val Leaf = floatArrayOf(3.5f, 5.5f, 20.5f, 5.5f, 20.5f, 20.5f, 3.5f, 20.5f)
        internal val RingLeft = floatArrayOf(8f, 3f, 8f, 5.5f)
        internal val RingRight = floatArrayOf(16f, 3f, 16f, 5.5f)
        internal val RenewShaft = floatArrayOf(7.5f, 13f, 15.8f, 13f)
        internal val RenewHead = floatArrayOf(12.8f, 9.8f, 16f, 13f, 12.8f, 16.2f)
    }
}
