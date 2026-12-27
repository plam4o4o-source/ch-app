package org.chyavorec.core.book

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Цветовете на книгата (0xRRGGBB). Сенките и осветените места са техни по-тъмни и по-светли тонове. */
data class LivingBookPalette(
    val cover: Int,
    /** Гръбчето и дебелината на кориците. */
    val spine: Int,
    /** Орнаментът на корицата. */
    val gild: Int,
    /** Форзацът — вътрешната страна на корицата. */
    val endpaper: Int,
    val page: Int,
    /** Редовете „текст“. */
    val ink: Int,
    /** Ръбовете на листата. */
    val edge: Int,
    val ribbon: Int,
    /** Отметката при успех. */
    val ok: Int,
    /** Ромбчетата по страницата и рамката на форзаца — върху хартията. */
    val stitch: Int,
    /** Ромбчетата над книгата — върху фона на екрана. */
    val spark: Int,
    val shadow: Int,
)

/** Преливките, които рисуващият прави веднъж; геометрията само ги разполага ([LivingBookSink.shade]). */
enum class LivingBookShade {
    /** Лицевата корица: тъмна ивица при гръбчето, после светлината отслабва към ръба. */
    COVER,

    /** Страницата: леко по-тъмна при гънката. */
    PAGE,

    /** Сянката в гънката — кафява, прозрачна в двата края. */
    CREASE,
}

/** Местата и силата на [LivingBookShade] — от 0 (при гръбчето) до 1 (външният ръб). */
object LivingBookShades {
    /** Най-силната светлина върху корицата; по-слабата е тъмен воал върху нея ([LivingBookScene.coverVeil]). */
    const val COVER_LIGHT = 1.08f

    val coverStops = floatArrayOf(0f, 0.0625f, 0.0625f, 0.125f, 0.125f, 1f)
    val coverLight = floatArrayOf(0.78f, 0.78f, 0.715f, 0.715f, 1.035f, 0.866f)

    val pageStops = FloatArray(10) { PAGE_AT[it] }
    val pageLight = FloatArray(10) { pageLightAt(PAGE_AT[it]) }

    private fun pageLightAt(s: Float) = 0.905f + 0.095f * (1 - exp(-s / 0.12f))

    val creaseStops = floatArrayOf(0f, 0.5f, 1f)
    val creaseAlpha = floatArrayOf(0f, 0.75f, 0f)
    const val CREASE_COLOR = 0x5A3C1E

    /** Сянката на масата: кръг с радиус 1, плътен до средата. */
    val glowStops = floatArrayOf(0f, 0.4167f, 0.7667f, 1f)
    val glowAlpha = floatArrayOf(1f, 1f, 0.55f, 0f)

    private val PAGE_AT get() = floatArrayOf(0f, 0.03f, 0.07f, 0.12f, 0.18f, 0.25f, 0.35f, 0.5f, 0.7f, 1f)
}

/**
 * Накъде рисува [LivingBookScene]: фигурите се трупат ([polygon], [polyline]) и се боядисват
 * наведнъж — по-малко рисувания на кадър и без процепи между съседни ивици. Координатите са в
 * пиксели, `x0, y0, x1, y1 …`; масивът се преизползва веднага след извикването.
 */
interface LivingBookSink {
    fun polygon(points: FloatArray, count: Int)
    fun polyline(points: FloatArray, count: Int)

    /** Запълва натрупаното с [rgb] и го изчиства. */
    fun fill(rgb: Int, alpha: Float = 1f)

    /** Очертава натрупаното и го изчиства. */
    fun stroke(rgb: Int, alpha: Float, width: Float, round: Boolean)

    /**
     * Запълва натрупаното с преливката [shade]: началото ѝ е в (ax, ay), краят — в (bx, by), а
     * ивиците ѝ са успоредни на отсечката от (ax, ay) до (cx, cy). [veil] — черен воал отгоре.
     */
    fun shade(shade: LivingBookShade, ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float, alpha: Float, veil: Float)

    /** Мека овална сянка. */
    fun glow(cx: Float, cy: Float, rx: Float, ry: Float, alpha: Float)
}

/**
 * „Жива книга“ — чистата геометрия: точки в пространството → проекция → плоскости (без Android).
 * x е от гръбчето надясно, y — по височината на страницата, z — към читателя. Книгата е широка 1 и
 * висока [H]; рисува се вписана в полето на [draw].
 *
 * Под [SIMPLE_BELOW_DP] книгата е значка (снекбарът): по-едра в полето, без редове текст, без сянка
 * и искри, с дебели очертания и отметка през двете страници.
 *
 * Един обект за една рисунка: помни буферите си, затова не заделя памет по кадри.
 */
class LivingBookScene(private val sink: LivingBookSink) {
    private val buf = FloatArray(4 * (SEGMENTS + 1) + 8)
    private val buf2 = FloatArray(64)
    private val leafX = FloatArray(SEGMENTS + 1)
    private val leafZ = FloatArray(SEGMENTS + 1)
    private var n = 0

    // Проекцията на кадъра.
    private var ox = 0f
    private var oy = 0f
    private var u = 1f
    private var midX = 0f
    private var midY = 0f
    private var shiftX = 0f
    private var minStroke = 1f
    private var simple = false

    // Дебелината на листата вляво и вдясно.
    private var thickLeft = 0f
    private var thickRight = 0f

    // Повърхността, върху която се чертае ([on]).
    private var surface = Surface.PAGE
    private var cosA = 1f
    private var sinA = 0f
    private var base = 0f
    private var lift = 0f
    private var dir = 1f
    private var thick = 0f
    private var bulge = 0f

    private enum class Surface { COVER, PAGE, LEAF }

    private fun project(x: Float, y: Float, z: Float) {
        val h = y - H / 2
        val depth = -h * TILT_SIN + z * TILT_COS
        val k = CAMERA / (CAMERA - depth)
        ox = midX + (x - shiftX) * k * u
        oy = midY - (h * TILT_COS + z * TILT_SIN) * k * u
    }

    /** Точка (s — от гръбчето, y — по височината) от текущата повърхност. */
    private fun on(s: Float, y: Float) {
        when (surface) {
            Surface.COVER -> project(s * cosA - lift * sinA, y, base + s * sinA + lift * cosA)
            Surface.PAGE -> project(dir * s, y, base + top(s, bulge, thick))
            Surface.LEAF -> {
                val f = s.coerceIn(0f, 1f) * SEGMENTS
                val i = min(SEGMENTS - 1, f.toInt())
                val q = f - i
                val x = leafX[i] + (leafX[i + 1] - leafX[i]) * q
                val z = leafZ[i] + (leafZ[i + 1] - leafZ[i]) * q
                project(x, y, COVER_THICK + 0.02f + max(z, top(abs(x), 1f, if (x > 0) thickRight else thickLeft) * 1.02f))
            }
        }
    }

    private fun cover(angle: Float, z: Float, off: Float) {
        surface = Surface.COVER
        cosA = cos(angle)
        sinA = sin(angle)
        base = z
        lift = off
    }

    private fun page(side: Float, thickness: Float, open: Float) {
        surface = Surface.PAGE
        dir = side
        thick = thickness
        bulge = open
        base = COVER_THICK
    }

    private fun add() {
        buf[n * 2] = ox
        buf[n * 2 + 1] = oy
        n++
    }

    private fun put(s: Float, y: Float) { on(s, y); add() }

    private fun put3(x: Float, y: Float, z: Float) { project(x, y, z); add() }

    private fun polygon() { sink.polygon(buf, n); n = 0 }

    private fun polyline() { sink.polyline(buf, n); n = 0 }

    private fun quad(ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float, dx: Float, dy: Float) {
        buf[0] = ax; buf[1] = ay; buf[2] = bx; buf[3] = by; buf[4] = cx; buf[5] = cy; buf[6] = dx; buf[7] = dy
        n = 4
        polygon()
    }

    /** Дебелина на чертата [w] (в мярката на мострата), но не под видимото. */
    private fun width(w: Float): Float = max(w * u / 250f, minStroke)

    /** Рисува [f] в поле [w] × [h] пиксела; [density] — пиксели в dp. */
    fun draw(f: LivingBookFrame, w: Float, h: Float, density: Float, p: LivingBookPalette) {
        if (w <= 0f || h <= 0f || f.alpha <= 0f) return
        simple = min(w / FIT_W, h / FIT_H) < SIMPLE_BELOW_DP * density
        if (simple) {
            u = min(w / FIT_SIMPLE_W, h / FIT_SIMPLE_H) * f.scale
            // Отворената книга е в средата; изправената корица се подава с ~1 dp за миг.
            midY = h * 0.57f
            minStroke = 1.1f * density
        } else {
            u = min(w / FIT_W, h / FIT_H) * f.scale
            midY = h * 0.595f
            minStroke = 0.5f * density
        }
        midX = w / 2
        val open = f.open.coerceIn(0f, 1f)
        shiftX = 0.5f * (1 - smooth(open))
        val angle = open * PI.toFloat()
        val lifted = angle < HALF_PI

        val share = if (f.left >= 0f) f.left else 0.3f * landed(f)
        thickLeft = THICK * share
        thickRight = THICK * (1 - share)

        if (!simple) shadow(smooth(open))
        plate(p, 0f, 0f, front = false)
        // Колко са „полегнали“ листата, докато корицата се вдига.
        val settle = smooth(part(open, 0.1f, 0.9f))
        if (lifted) {
            stack(p, 1f, thickRight, settle)
            if (open > 0.02f) text(p, 1f, 0.9f, LINES, mirrored = false)
        }
        val hinge = COVER_THICK + THICK * (1 - smooth(part(open, 0.35f, 1f)))
        if (lifted) {
            spine(p, hinge + COVER_THICK)
            plate(p, angle, hinge, front = true)
        } else {
            plate(p, angle, hinge * (1 - smooth(part(open, 0.5f, 1f))), front = true)
            opened(f, p, smooth(part(open, 0.75f, 1f)))
        }
    }

    private fun landed(f: LivingBookFrame): Float {
        if (f.flipCount == 0) return 0f
        var sum = 0f
        for (i in 0 until f.flipCount) sum += part(f.flip(i), 0.8f, 1f)
        return sum / f.flipCount
    }

    /** Отворената книга над корицата: листата от двете страни, гънката, прелистването и украсата. */
    private fun opened(f: LivingBookFrame, p: LivingBookPalette, flat: Float) {
        val left = thickLeft >= THINNEST
        if (left) stack(p, -1f, thickLeft, 1f)
        stack(p, 1f, thickRight, 1f)
        if (left) {
            page(-1f, thickLeft, 1f)
            text(p, 5f, 0.75f, LINES, mirrored = true)
        }
        page(1f, thickRight, 1f)
        text(p, 1f, 0.9f, if (f.check > 0f) 3 else if (f.accent > 0f) 6 else LINES, mirrored = false)
        crease(flat)
        if (f.accent > 0f && !simple) stitch(p, f.accent)
        leaves(f, p)
        if (f.check > 0f) tick(p, f.check)
        if (flat > 0f && !simple) ribbon(p, flat)
        if (f.accent > 0f && !simple) spark(p, f.accent)
    }

    /** Листата във въздуха: вляво — от по-легналия към по-изправения, после десните. */
    private fun leaves(f: LivingBookFrame, p: LivingBookPalette) {
        val a = f.flip0
        val b = if (f.flipCount > 1) f.flip1 else 0f
        val hi = max(a, b)
        val lo = min(a, b)
        if (hi >= 0.5f && hi < 1f) leaf(hi, p)
        if (lo >= 0.5f && lo < 1f) leaf(lo, p)
        if (lo > 0f && lo < 0.5f) leaf(lo, p)
        if (hi > 0f && hi < 0.5f) leaf(hi, p)
    }

    /** Контурът на корицата: права при гръбчето, заоблени външни ъгли. */
    private fun outline(into: FloatArray?) {
        val x1 = 1 + OVER
        var k = 0
        fun point(s: Float, y: Float) {
            if (into == null) put(s, y)
            else { on(s, y); into[k++] = ox; into[k++] = oy }
        }
        point(0f, -OVER)
        for (i in 0..CORNER) point(x1 - ROUND + ROUND * CORNER_SIN[i], -OVER + ROUND - ROUND * CORNER_SIN[CORNER - i])
        for (i in 0..CORNER) point(x1 - ROUND + ROUND * CORNER_SIN[CORNER - i], H + OVER - ROUND + ROUND * CORNER_SIN[i])
        point(0f, H + OVER)
    }

    /** Корица, завъртяна на [angle] около гръбчето: дебелината, после лицето или форзацът. */
    private fun plate(p: LivingBookPalette, angle: Float, z: Float, front: Boolean) {
        val face = angle < FACE_HIDDEN
        val far = if (face) 0f else COVER_THICK
        val near = COVER_THICK - far
        cover(angle, z, far)
        outline(null)
        polygon()
        sink.fill(tone(p.spine, 0.85f))
        cover(angle, z, far)
        outline(buf2)
        cover(angle, z, near)
        val count = 2 * CORNER + 4
        for (light in 0..1) {
            for (i in (if (light == 0) 0 else 4) until (if (light == 0) 4 else count - 1)) {
                val ax = buf2[i * 2]; val ay = buf2[i * 2 + 1]; val bx = buf2[i * 2 + 2]; val by = buf2[i * 2 + 3]
                edgePoint(i + 1)
                val cx = ox; val cy = oy
                edgePoint(i)
                quad(ax, ay, bx, by, cx, cy, ox, oy)
            }
            sink.fill(tone(p.spine, if (light == 0) 1.2f else 0.95f))
        }
        if (face) {
            outline(null)
            polygon()
            val light = 0.82f + 0.26f * cos(angle - 0.35f)
            shade(LivingBookShade.COVER, 1 + OVER, -OVER, H + OVER, coverVeil(light))
            if (front) {
                if (!simple) cloth()
                gild(p, 0.92f * light + 0.08f)
            }
        } else if (front) {
            outline(null)
            polygon()
            sink.fill(tone(p.endpaper, 0.86f + 0.16f * abs(cos(angle))))
            frame(0.07f, 0.07f, 1f - 0.07f, H - 0.07f)
            sink.stroke(p.stitch, 1f, width(1.6f), round = true)
            if (simple) {
                outline(null)
                put(0f, -OVER)
                polyline()
                sink.stroke(p.cover, 1f, width(0f), round = true)
            }
        }
    }

    /**
     * Преливка от гръбчето до [width] по текущата повърхност. Ивиците вървят по линията на осмина
     * от ширината (ръбът на тъмната ивица): перспективата накланя всяка линия по малко различно.
     */
    private fun shade(kind: LivingBookShade, width: Float, y0: Float, y1: Float, veil: Float) {
        on(0f, y0)
        val ax = ox; val ay = oy
        on(width, y0)
        val bx = ox; val by = oy
        on(width / 8, y0)
        val dx = ox; val dy = oy
        on(width / 8, y1)
        sink.shade(kind, ax, ay, bx, by, ax + ox - dx, ay + oy - dy, 1f, veil)
    }

    /** Точка [i] от контура на корицата ([outline]) върху текущата повърхност. */
    private fun edgePoint(i: Int) {
        val x1 = 1 + OVER
        when {
            i == 0 -> on(0f, -OVER)
            i <= CORNER + 1 -> on(x1 - ROUND + ROUND * CORNER_SIN[i - 1], -OVER + ROUND - ROUND * CORNER_SIN[CORNER - i + 1])
            i <= 2 * CORNER + 2 -> (i - CORNER - 2).let { on(x1 - ROUND + ROUND * CORNER_SIN[CORNER - it], H + OVER - ROUND + ROUND * CORNER_SIN[it]) }
            else -> on(0f, H + OVER)
        }
    }

    /** Нишките на платното — едва видими. */
    private fun cloth() {
        val w = 0.7f * u / 250f
        if (w < 0.35f) return
        for (i in 0 until 46) {
            put(0f, i / 45f * H)
            put(1f, i / 45f * H)
            polyline()
        }
        sink.stroke(0xFFFFFF, 0.05f * min(1f, w), max(w, 1f), round = false)
    }

    private fun frame(x0: Float, y0: Float, x1: Float, y1: Float) {
        put(x0, y0); put(x1, y0); put(x1, y1); put(x0, y1); put(x0, y0)
        polyline()
    }

    private fun rhomb(x: Float, y: Float, r: Float, line: Boolean) {
        put(x, y + r); put(x + r, y); put(x, y - r); put(x - r, y)
        if (line) { put(x, y + r); polyline() } else polygon()
    }

    /** Златният орнамент на корицата. */
    private fun gild(p: LivingBookPalette, alpha: Float) {
        val a = alpha.coerceIn(0f, 1f)
        val x = 0.56f
        val y = H / 2 + 0.05f
        if (simple) {
            frame(0.2f, 0.13f, 0.92f, H - 0.13f)
            sink.stroke(p.gild, a, width(0f), round = true)
            rhomb(x, H / 2, 0.2f, line = false)
            sink.fill(p.gild, a)
            return
        }
        frame(0.17f, 0.09f, 0.95f, H - 0.09f)
        rhomb(x, y, 0.235f, line = true)
        sink.stroke(p.gild, a, width(2.2f), round = true)
        frame(0.205f, 0.125f, 0.915f, H - 0.125f)
        rhomb(x, y, 0.17f, line = true)
        sink.stroke(p.gild, a, width(1.1f), round = true)
        rhomb(x, y, 0.075f, line = false)
        for (i in 0 until 4) {
            val sx = if (i < 2) 1f else -1f
            val sy = if (i % 2 == 0) 1f else -1f
            // Четирите до средата — по осите; навън — по диагоналите.
            rhomb(x + 0.125f * (sx + sy) / 2, y + 0.125f * (sx - sy) / 2, 0.026f, line = false)
            rhomb(x + sx * 0.2f, y + sy * 0.2f, 0.04f, line = false)
            rhomb(x + sx * 0.265f, y + sy * 0.265f, 0.018f, line = false)
        }
        for (i in 0 until 9) {
            val r = if (i % 2 == 1) 0.013f else 0.026f
            rhomb(0.29f + i * 0.0675f, 0.235f, r, line = false)
            rhomb(0.29f + i * 0.0675f, H - 0.235f, r, line = false)
        }
        sink.fill(p.gild, a)
    }

    /** Платът между двете корици, докато книгата се отваря. */
    private fun spine(p: LivingBookPalette, z: Float) {
        put3(-0.012f, -OVER, 0f); put3(-0.012f, H + OVER, 0f); put3(-0.012f, H + OVER, z); put3(-0.012f, -OVER, z)
        polygon()
        sink.fill(tone(p.spine, 0.9f))
        put3(-0.012f, -OVER, 0f); put3(0.03f, -OVER, 0f); put3(0.03f, -OVER, z); put3(-0.012f, -OVER, z)
        polygon()
        sink.fill(tone(p.spine, 1.05f))
    }

    /** Листата от едната страна: външният ръб, предният ръб с листовете и горната страница. */
    private fun stack(p: LivingBookPalette, side: Float, thickness: Float, open: Float) {
        if (thickness < THINNEST) return
        page(side, thickness, open)
        put3(side, 0f, base); put3(side, H, base); put(1f, H); put(1f, 0f)
        polygon()
        sink.fill(tone(p.page, 0.8f))
        for (i in 0..SEGMENTS) put(i / SEGMENTS_F, 0f)
        put3(side, 0f, base); put3(0f, 0f, base)
        polygon()
        sink.fill(tone(p.page, 0.86f))
        if (!simple) {
            val layers = max(2, (thickness / THICK * 9).roundToInt())
            for (k in 1 until layers) {
                for (i in 0..SEGMENTS) {
                    val s = i / SEGMENTS_F
                    put3(side * s, 0f, base + top(s, open, thickness) * k / layers)
                }
                polyline()
            }
            // Листовете по ръба са по-тънки от видимото — вместо по-дебели са по-бледи.
            val w = 0.9f * u / 250f
            sink.stroke(p.edge, (w / minStroke).coerceIn(0.35f, 1f), max(w, minStroke), round = false)
        }
        for (i in 0..SEGMENTS) put(i / SEGMENTS_F, 0f)
        for (i in SEGMENTS downTo 0) put(i / SEGMENTS_F, H)
        polygon()
        shade(LivingBookShade.PAGE, 1f, 0f, H, 0f)
        for (i in 0..SEGMENTS) put(i / SEGMENTS_F, 0f)
        if (simple) {
            // Значката стои и на светъл, и на тъмен фон — страницата има свой контур.
            put(1f, H)
            for (i in SEGMENTS downTo 0) put(i / SEGMENTS_F, H)
            put(0f, 0f)
        }
        polyline()
        sink.stroke(if (simple) p.cover else p.edge, 1f, width(0.8f), round = true)
    }

    /** Редовете „текст“ върху текущата повърхност. */
    private fun text(p: LivingBookPalette, seed: Float, alpha: Float, lines: Int, mirrored: Boolean) {
        if (simple || alpha <= 0f) return
        for (i in 0 until lines) {
            val y = H - 0.24f - i * 0.105f
            if (y < 0.2f) break
            val end = if (i % 4 == 3) 0.55f else 0.94f + 0.06f * sin(seed + i * 2.1f)
            for (j in 0..8) {
                val s = 0.16f + 0.72f * end * j / 8
                put(if (mirrored) 1.04f - s else s, y)
            }
            polyline()
        }
        sink.stroke(p.ink, alpha, width(2.1f), round = true)
    }

    /** Лист, прелистен до [t]: коренът води, краят изостава. */
    private fun leaf(t: Float, p: LivingBookPalette) {
        curl(t)
        surface = Surface.LEAF
        // Целият лист отдолу — за да не прозира друго между ивиците с различен тон.
        for (i in 0..SEGMENTS) put(i / SEGMENTS_F, 0f)
        for (i in SEGMENTS downTo 0) put(i / SEGMENTS_F, H)
        polygon()
        sink.fill(tone(p.page, 0.92f))
        var shadeFrom = 0
        var shadeOf = -1
        on(0f, 0f)
        var px = ox
        for (i in 0 until SEGMENTS) {
            on((i + 1) / SEGMENTS_F, 0f)
            // Колкото по-изправено е парчето, толкова по-тъмно; съседните с един тон са една фигура.
            val k = (min(1f, abs((ox - px) / u * SEGMENTS)) * SHADES).roundToInt()
            px = ox
            if (k != shadeOf) {
                if (i > 0) strip(shadeFrom, i, shadeOf, p)
                shadeFrom = i
                shadeOf = k
            }
        }
        strip(shadeFrom, SEGMENTS, shadeOf, p)
        for (i in 0..SEGMENTS) put(i / SEGMENTS_F, 0f)
        for (i in SEGMENTS downTo 0) put(i / SEGMENTS_F, H)
        if (simple) put(0f, 0f)
        polyline()
        sink.stroke(if (simple) p.cover else p.edge, 1f, width(1f), round = true)
        text(p, if (t < 0.5f) 3f else 5f, 0.75f * min(1f, abs(t - 0.5f) * 5), LINES, mirrored = t > 0.5f)
    }

    private fun strip(from: Int, to: Int, shade: Int, p: LivingBookPalette) {
        for (i in from until to) {
            val s0 = i / SEGMENTS_F
            val s1 = min(1f, (i + 1) / SEGMENTS_F + 0.01f)
            put(s0, 0f); put(s1, 0f); put(s1, H); put(s0, H)
            polygon()
        }
        sink.fill(tone(p.page, 0.8f + 0.2f * shade / SHADES))
    }

    /** Профилът на прелиствания лист (x, z по дължината му) при напредък [t]. */
    internal fun curl(t: Float) {
        val angle = t * PI.toFloat()
        val bend = CURL * sin(PI.toFloat() * t)
        leafX[0] = 0f
        leafZ[0] = 0f
        for (i in 0 until SEGMENTS) {
            val s = (i + 0.5f) / SEGMENTS
            val a = (angle + bend * (1 - 1.9f * s)).coerceIn(0f, PI.toFloat())
            leafX[i + 1] = leafX[i] + cos(a) / SEGMENTS
            leafZ[i + 1] = leafZ[i] + sin(a) / SEGMENTS
        }
    }

    internal fun leafX(i: Int) = leafX[i]
    internal fun leafZ(i: Int) = leafZ[i]

    private fun shadow(open: Float) {
        project(-open - OVER, 0f, 0f)
        val l = ox
        project(1 + OVER, 0f, 0f)
        val r = ox
        project(0f, -0.06f, 0f)
        val y = oy
        project(0f, H / 2, 0f)
        val mid = oy
        val cx = (l + r) / 2
        val rx = (r - l) / 2 * 1.12f * 1.08f
        sink.glow(cx, mid + (y - mid) * 0.52f, rx, (y - mid) * 0.8f * 1.08f, 0.2f)
        sink.glow(cx, y, rx, u * 0.12f * 1.08f, 0.34f)
    }

    /** Сянката в гънката между страниците. */
    private fun crease(flat: Float) {
        if (flat <= 0f) return
        project(-FOLD, H / 2, COVER_THICK)
        val ax = ox
        project(FOLD, H / 2, COVER_THICK)
        val bx = ox
        for (i in 0 until 5) fold(FOLD_AT[i], 0f)
        for (i in 4 downTo 0) fold(FOLD_AT[i], H)
        polygon()
        sink.shade(LivingBookShade.CREASE, ax, 0f, bx, 0f, ax, bx - ax, 0.34f * flat, 0f)
    }

    private fun fold(x: Float, y: Float) = put3(x, y, COVER_THICK + top(abs(x), 1f, if (x > 0) thickRight else thickLeft))

    /** Редът ромбчета, който се избродира долу на дясната страница. */
    private fun stitch(p: LivingBookPalette, t: Float) {
        page(1f, thickRight, 1f)
        for (i in 0 until 9) {
            val k = easeOut(part(t, i / 9f * 0.6f, i / 9f * 0.6f + 0.4f))
            if (k <= 0f) continue
            val x = 0.2f + i * 0.08f
            val r = (if (i % 2 == 1) 0.02f else 0.04f) * k
            put(x, STITCH_Y + r * 1.25f); put(x + r, STITCH_Y); put(x, STITCH_Y - r * 1.25f); put(x - r, STITCH_Y)
            polygon()
        }
        sink.fill(p.stitch)
    }

    private fun ribbon(p: LivingBookPalette, k: Float) {
        val w = 0.034f
        val end = -OVER - 0.2f * k
        val z = COVER_THICK + 0.03f
        put3(-w, 0.04f, z); put3(w, 0.04f, z); put3(w, -OVER - 0.01f, z); put3(w, end, -0.02f)
        put3(0f, end + 0.05f, -0.02f); put3(-w, end, -0.02f); put3(-w, -OVER - 0.01f, z)
        polygon()
        sink.fill(p.ribbon)
    }

    /** Ромбчетата, които изгряват над гръбчето. */
    private fun spark(p: LivingBookPalette, t: Float) {
        val k = easeOut(t)
        project(0f, H, COVER_THICK + 0.05f)
        val x = ox
        val y = oy - u * (0.08f + 0.12f * k)
        flatRhomb(x, y, u * 0.062f * k)
        for (side in -1..1 step 2) {
            flatRhomb(x + side * u * 0.16f * k, y + u * 0.035f, u * 0.032f * k)
            flatRhomb(x + side * u * 0.27f * k, y + u * 0.085f, u * 0.018f * k)
        }
        sink.fill(p.spark, part(t, 0f, 0.35f))
    }

    private fun flatRhomb(x: Float, y: Float, r: Float) =
        quad(x, y - r * 1.25f, x + r, y, x, y + r * 1.25f, x - r, y)

    /** Отметката: на дясната страница, а в значката — през двете, за да се чете. */
    private fun tick(p: LivingBookPalette, t: Float) {
        val down = part(t, 0f, 0.35f)
        val up = easeOut(part(t, 0.35f, 1f))
        page(1f, thickRight, 1f)
        val pts = if (simple) TICK_SIMPLE else TICK
        for (i in 0..2) {
            if (i == 2 && up <= 0f) break
            val k = if (i == 0) 0f else if (i == 1) down else up
            val from = if (i == 0) 0 else i - 1
            val x = pts[from * 2] + (pts[i * 2] - pts[from * 2]) * k
            val y = pts[from * 2 + 1] + (pts[i * 2 + 1] - pts[from * 2 + 1]) * k
            if (simple) put3(x, y, COVER_THICK + THICK) else put(x, y)
        }
        polyline()
        sink.stroke(p.ok, 1f, if (simple) 0.17f * u else width(11f), round = true)
    }

    companion object {
        const val H = 1.36f

        /** Под толкова dp за една страница книгата е значка. */
        const val SIMPLE_BELOW_DP = 22f

        /** Полето на книгата: ширина към височина (малко по-високо от нея — за изправената корица). */
        const val ASPECT = 2.62f / 2.26f

        private const val FIT_W = 2.62f
        private const val FIT_H = 2.02f
        private const val FIT_SIMPLE_W = 2.2f
        private const val FIT_SIMPLE_H = 1.75f

        internal const val SEGMENTS = 18
        private const val SEGMENTS_F = 18f
        private const val SHADES = 40

        internal const val THICK = 0.15f
        private const val COVER_THICK = 0.022f
        private const val OVER = 0.035f
        private const val ROUND = 0.05f
        private const val CORNER = 6
        private const val THINNEST = 0.004f
        private const val CURL = 0.95f
        private const val LINES = 9
        private const val FOLD = 0.13f
        private const val STITCH_Y = 0.3f
        private const val CAMERA = 7.2f
        private const val HALF_PI = (PI / 2).toFloat()

        /** Наклонът на масата към читателя — 34°. */
        private val TILT_COS = cos(34 * PI / 180).toFloat()
        private val TILT_SIN = sin(34 * PI / 180).toFloat()

        /** Над този ъгъл (98°) от корицата се вижда форзацът. */
        private const val FACE_HIDDEN = (98 * PI / 180).toFloat()

        private val CORNER_SIN = FloatArray(CORNER + 1) { sin(it / CORNER.toDouble() * PI / 2).toFloat() }
        private val FOLD_AT = floatArrayOf(-FOLD, -0.05f, 0f, 0.05f, FOLD)
        private val TICK = floatArrayOf(0.3f, 0.62f, 0.46f, 0.44f, 0.76f, 0.86f)
        private val TICK_SIMPLE = floatArrayOf(-0.42f, 0.66f, -0.08f, 0.24f, 0.56f, 1.16f)

        /**
         * Височината на листата на разстояние [s] от гръбчето: затворена книга — плоска; отворена
         * ([open] = 1) — листата потъват в гънката и леко се издуват до нея.
         */
        internal fun top(s: Float, open: Float, thickness: Float): Float {
            val x = abs(s)
            val rise = 1 - exp(-x / 0.085f)
            return thickness * ((1 - open) + open * (rise * (1.12f - 0.12f * x)))
        }

        /** Черният воал, който сваля светлината на корицата от най-силната до [light]. */
        internal fun coverVeil(light: Float): Float = (1 - light / LivingBookShades.COVER_LIGHT).coerceIn(0f, 1f)

        /** [rgb] по-тъмен (под 1) или по-светъл (над 1). */
        fun tone(rgb: Int, k: Float): Int {
            fun ch(shift: Int) = (((rgb shr shift) and 0xFF) * k).roundToInt().coerceIn(0, 255) shl shift
            return ch(16) or ch(8) or ch(0)
        }
    }
}
