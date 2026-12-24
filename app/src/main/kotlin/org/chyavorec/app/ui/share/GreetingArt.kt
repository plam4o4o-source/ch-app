package org.chyavorec.app.ui.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Рисунките на честитките: макетът е 540×960 (tools/greeting-art), рисунката заема цялата карта, а
 * текстът и кутията се пишат върху нея ([GreetingShareCard]). Файлът е ред на фигура — запълване,
 * щрих, път (форматът е описан в tools/greeting-art/export.js); тук се чертае в bitmap извън
 * главната нишка — веднъж за прегледа и веднъж, в пълен размер, за споделянето.
 */
internal class GreetingArt(
    @param:RawRes val file: Int,
    /** Откъде започва текстът (px от макета). */
    val top: Int,
    val colors: GreetingColors,
    /** Живият текст върху рисунката: годината, буквата на името и датата. */
    val year: GreetingSlot? = null,
    val initial: GreetingSlot? = null,
    val date: GreetingSlot? = null,
)

/** Цветовете на картичката — свои за всяка рисунка (ARGB). [base] е фонът, докато рисунката се чертае. */
@Suppress("LongParameterList")
internal class GreetingColors(
    base: Long, ink: Long, title: Long, accent: Long, muted: Long, line: Long, head: Long, seal: Long, panel: Long, leaf: Long,
) {
    val base = Color(base)
    val ink = Color(ink)
    val title = Color(title)
    val accent = Color(accent)
    val muted = Color(muted)
    val line = Color(line)
    val head = Color(head)
    val seal = Color(seal)
    val panel = Color(panel)
    val leaf = Color(leaf)
}

/** Боята на живия текст: един цвят или линейна преливка между две точки от макета. */
internal class GreetingInk(val stops: List<Pair<Float, Long>>, val x1: Float = 0f, val y1: Float = 0f, val x2: Float = 0f, val y2: Float = 0f)

/** Място за жив текст: центърът [x] и основната линия [y], размерът и разредката — в px от макета. */
internal class GreetingSlot(
    val x: Float, val y: Float, val size: Float, val ink: GreetingInk, val spacing: Float = 0f, val rotation: Float = 0f,
)

/** Начертаната рисунка [id]: [back] е под живия текст, [front] — частта, която е пред него (ако има). */
@Immutable
internal class GreetingPicture(val id: String, val back: ImageBitmap, val front: ImageBitmap?)

internal object GreetingArtRenderer {
    const val WIDTH = 540
    const val HEIGHT = 960

    /** Къде се чертае; тестовете със снимки го сменят, за да е готова картичката още в първия кадър. */
    @Volatile
    var dispatcher: CoroutineDispatcher = Dispatchers.Default

    /** Рисунката [id] на ширина [widthPx]; `null` — няма такава или паметта не стига (остава цветът на фона). */
    suspend fun load(context: Context, id: String, widthPx: Int): GreetingPicture? {
        val art = GREETING_ART[id] ?: return null
        if (widthPx <= 0) return null
        return withContext(dispatcher) {
            val (back, front) = context.resources.openRawResource(art.file).bufferedReader().use { it.readLines() }.let { lines ->
                val cut = lines.indexOf(FRONT)
                if (cut < 0) lines to emptyList() else lines.take(cut) to lines.drop(cut + 1)
            }
            val check = { ensureActive() }
            try {
                GreetingPicture(id, bitmap(back, widthPx, check), if (front.isEmpty()) null else bitmap(front, widthPx, check))
            } catch (_: OutOfMemoryError) {
                null
            }
        }
    }

    private fun bitmap(lines: List<String>, widthPx: Int, check: () -> Unit): ImageBitmap {
        val bitmap = Bitmap.createBitmap(widthPx, (widthPx * HEIGHT / WIDTH.toFloat()).roundToInt(), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(widthPx / WIDTH.toFloat(), bitmap.height / HEIGHT.toFloat())
        val fill = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply { style = Paint.Style.STROKE }
        for (line in lines) {
            check() // затворен лист или сменена рисунка — не се дочертава
            when {
                line.isEmpty() -> Unit
                line.startsWith("( ") -> {
                    canvas.save()
                    canvas.clipPath(path(line.substring(2)))
                }
                line == ")" -> canvas.restore()
                else -> shape(canvas, line, fill, stroke)
            }
        }
        return bitmap.asImageBitmap()
    }

    private fun shape(canvas: Canvas, line: String, fill: Paint, stroke: Paint) {
        val (filling, outline, data) = line.split('\t')
        val path = path(data)
        if (filling.isNotEmpty()) {
            val evenOdd = filling[0] == 'e'
            if (evenOdd) path.fillType = android.graphics.Path.FillType.EVEN_ODD
            fill.brush(if (evenOdd) filling.substring(1) else filling)
            canvas.drawPath(path, fill)
        }
        if (outline.isNotEmpty()) {
            val (width, cap, join, brush) = outline.split(' ', limit = 4)
            stroke.strokeWidth = width.toFloat()
            stroke.strokeCap = when (cap) { "r" -> Paint.Cap.ROUND; "s" -> Paint.Cap.SQUARE; else -> Paint.Cap.BUTT }
            stroke.strokeJoin = when (join) { "r" -> Paint.Join.ROUND; "b" -> Paint.Join.BEVEL; else -> Paint.Join.MITER }
            stroke.brush(brush)
            canvas.drawPath(path, stroke)
        }
    }

    private fun path(data: String): android.graphics.Path = PathParser().parsePathString(data).toPath().asAndroidPath()

    /** Цвят, „l x1 y1 x2 y2 място цвят …“ или „r cx cy радиус мащабY ъгъл място цвят …“. */
    private fun Paint.brush(text: String) {
        val t = text.split(' ')
        if (t.size == 1) {
            shader = null
            color = color(text)
            return
        }
        color = android.graphics.Color.BLACK
        val from = if (t[0] == "l") 5 else 6
        val at = FloatArray((t.size - from) / 2) { t[from + it * 2].toFloat() }
        val colors = IntArray(at.size) { color(t[from + it * 2 + 1]) }
        fun n(i: Int) = t[i].toFloat()
        shader = if (t[0] == "l") {
            LinearGradient(n(1), n(2), n(3), n(4), colors, at, Shader.TileMode.CLAMP)
        } else {
            RadialGradient(0f, 0f, n(3), colors, at, Shader.TileMode.CLAMP).apply {
                setLocalMatrix(Matrix().apply { setScale(1f, n(4)); postRotate(n(5)); postTranslate(n(1), n(2)) })
            }
        }
    }

    private fun color(hex: String): Int = hex.toLong(16).toInt() or if (hex.length == 6) 0xFF000000.toInt() else 0

    private const val FRONT = "="
}

/** Рисунката за показване на екрана; `null`, докато се чертае. При смяна старата остава, докато новата е готова. */
@Composable
internal fun rememberGreetingPicture(id: String, widthPx: Int, ready: GreetingPicture?): State<GreetingPicture?> {
    val context = LocalContext.current
    return produceState(ready, id, widthPx, ready) { value = ready ?: GreetingArtRenderer.load(context, id, widthPx) }
}
