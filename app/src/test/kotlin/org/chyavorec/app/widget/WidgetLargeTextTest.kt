package org.chyavorec.app.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.SizeF
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.R
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.domain.model.Loan
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * „Читалище Яворец“ и „Книга на деня“ при всеки размер на системния шрифт (100–200 %): нищо не се реже по средата и не
 * излиза от плочката, а срокът с датата, събитието и бутоните остават. Плочките са като на истински телефони; изгледът
 * е този, който системата избира за тях, и е нарисуван със системния шрифт — с него рисува началният екран.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-xhdpi")
class WidgetLargeTextTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val density get() = app.resources.displayMetrics.density
    private val today = LocalDate.parse("2026-10-17")
    private val scales = listOf(1f, 1.15f, 1.3f, 1.5f, 2f)

    /** 2×2, 3×2 и 4×2 — от най-малките плочки нагоре. */
    private val tiles = listOf(
        110 to 110, 150 to 120, 160 to 180, 180 to 200,
        250 to 110, 260 to 140, 270 to 180, 300 to 120, 330 to 180, 345 to 110, 345 to 130, 360 to 160, 360 to 200, 390 to 220,
    )
    private val bookTiles = listOf(180 to 110, 200 to 130, 250 to 120, 260 to 200, 280 to 180, 345 to 130, 360 to 200, 360 to 260)

    @After fun regularText() = RuntimeEnvironment.setFontScale(1f)

    private fun loan(id: String, due: String?) = Loan(loanId = id, inv = 1, title = "Под игото", author = "Иван Вазов", dueOn = due)

    private fun english(): Context = app.createConfigurationContext(Configuration(app.resources.configuration).apply { setLocale(Locale.ENGLISH) })

    /** Състоянията на уиджета на езика на [context]. */
    private fun states(context: Context): Map<String, WidgetState> {
        val en = context.getString(R.string.ui_language) == "en"
        val events = if (en) listOf(WidgetEvent("Literary evening", "18 October, 18:00"), WidgetEvent("Benjamin Franklin", "17 January 2027"))
        else listOf(WidgetEvent("Литературна вечер", "18 октомври, 18:00"), WidgetEvent("Бенджамин Франклин", "17 януари 2027"))
        val open = WidgetOpen(
            context.getString(R.string.widget_closed_opens_tomorrow, "08:00"), R.drawable.widget_dot_closed, "…", context.getString(R.string.widget_closed_short),
        )
        fun signedIn(vararg due: String?): WidgetState {
            val loans = due.mapIndexed { i, d -> loan("$i", d) }
            return WidgetState(events, context.resources.getQuantityString(R.plurals.widget_books_to_return, loans.size, loans.size), dueGroups(context, loans, today), open = open)
        }
        return mapOf(
            "пет книги" to signedIn("2026-10-20", "2026-10-20", "2026-10-10", null, "2026-10-29"),
            "една книга" to signedIn("2026-10-18"),
            "книги без срок" to signedIn(null, null),
            "без вход" to WidgetState(events, null, emptyList(), open = open, signedOut = true),
            "влязъл без книги" to WidgetState(events.take(1), null, emptyList(), open = open),
            "няма събития" to WidgetState(emptyList(), null, emptyList(), open = open, signedOut = true),
        )
    }

    private val books = mapOf(
        "книга" to BookWidgetState(BookPick(42, "Под игото", "Иван Вазов", udcSection = 8)),
        "без автор" to BookWidgetState(BookPick(42, "Народни приказки", "", udcSection = 8)),
        "без каталог" to BookWidgetState(null),
    )
    private val longBook = BookWidgetState(BookPick(7, "Енциклопедия на българските народни обичаи и празници", "Стоян Константинов Петров", udcSection = 3))

    private fun View.all(): List<View> = if (visibility != View.VISIBLE) emptyList() else
        listOf(this) + ((this as? ViewGroup)?.let { g -> (0 until g.childCount).flatMap { g.getChildAt(it).all() } } ?: emptyList())

    private fun View.texts(): List<TextView> = all().filterIsInstance<TextView>().filter { it.text.isNotEmpty() }
    private fun View.has(text: String) = texts().any { it.text.toString() == text }

    private fun View.offsetIn(root: View): Pair<Int, Int> {
        var x = 0
        var y = 0
        var v: View = this
        while (v !== root) {
            x += v.left
            y += v.top
            v = v.parent as View
        }
        return x to y
    }

    private fun options(tile: SizeF?) = Bundle().apply { if (tile != null) putParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES, arrayListOf(tile)) }

    /** [views] в плочка [w]×[h] dp, както ги показва началният екран: изгледът по размера — от системата, шрифтът — системният. */
    private fun onHomeScreen(views: RemoteViews, w: Int, h: Int): View {
        val apply = RemoteViews::class.java.methods.single { it.name == "apply" && it.parameterTypes.size == 4 && it.parameterTypes[3] == SizeF::class.java }
        val v = apply.invoke(views, app, FrameLayout(app), null, SizeF(w.toFloat(), h.toFloat())) as View
        v.all().filterIsInstance<TextView>().forEach {
            it.typeface = if (it.typeface?.isBold == true && it.id != R.id.widget_title) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
        val width = (w * density).roundToInt()
        val height = (h * density).roundToInt()
        v.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, width, height)
        return v
    }

    private fun main(state: WidgetState, w: Int, h: Int, exact: Boolean = true, context: Context = app): View =
        onHomeScreen(WidgetViews.forWidget(context, state, options(SizeF(w.toFloat(), h.toFloat()).takeIf { exact })), w, h)

    private fun book(state: BookWidgetState, w: Int, h: Int, exact: Boolean = true, context: Context = app): View =
        onHomeScreen(BookWidgetViews.forWidget(context, state, options(SizeF(w.toFloat(), h.toFloat()).takeIf { exact })), w, h)

    /** Отрязаните, излизащите и разделените по средата на дума надписи; [cut] — кои могат да свършат с „…“, но след поне една цяла дума. */
    private fun problems(root: View, vararg cut: Int): List<String> = root.texts().mapNotNull { t ->
        val layout = t.layout ?: return@mapNotNull "„${t.text}“: без място"
        val lines = 0 until layout.lineCount
        val (x, y) = t.offsetIn(root)
        val what = listOfNotNull(
            "…".takeIf { lines.any { layout.getEllipsisCount(it) > 0 && (t.id !in cut || layout.getLineStart(it) + layout.getEllipsisStart(it) < t.text.indexOf(' ')) } },
            "отрязан ред".takeIf { layout.height > t.height - t.paddingTop - t.paddingBottom + 2 },
            "извън плочката".takeIf { x < 0 || y < -2 || x + t.width > root.width || y + t.height > root.height + 2 },
            "разделена дума".takeIf { lines.any { it < layout.lineCount - 1 && !t.text[layout.getLineEnd(it) - 1].isWhitespace() } },
        )
        if (what.isEmpty()) null else "„${t.text}“: ${what.joinToString()}"
    }

    private fun forEach(scales: List<Float> = this.scales, tiles: List<Pair<Int, Int>> = this.tiles, check: (scale: Float, w: Int, h: Int) -> Unit) {
        for (scale in scales) {
            RuntimeEnvironment.setFontScale(scale)
            for ((w, h) in tiles) check(scale, w, h)
        }
    }

    /** Събира всички нарушения, за да се видят наведнъж. */
    private fun assertNoProblems(found: List<String>) = assertTrue(found.isEmpty(), "${found.size}:\n" + found.joinToString("\n"))

    @Test fun nothingIsCutAtAnyTextSize() {
        val found = mutableListOf<String>()
        forEach { scale, w, h ->
            for ((name, state) in states(app)) problems(main(state, w, h)).mapTo(found) { "$scale $name $w×$h $it" }
        }
        assertNoProblems(found)
    }

    @Test fun nothingIsCutInEnglish() {
        val found = mutableListOf<String>()
        forEach(listOf(1f, 1.3f, 2f)) { scale, w, h ->
            val context = english()
            for ((name, state) in states(context)) problems(main(state, w, h, context = context)).mapTo(found) { "$scale $name $w×$h $it" }
        }
        assertNoProblems(found)
    }

    /** Докато началният екран не е съобщил точния размер — готовият за най-близкия; най-много заглавието е с „…“. */
    @Test fun readyViewsFitToo() {
        val found = mutableListOf<String>()
        forEach(listOf(1f, 1.3f, 2f)) { scale, w, h ->
            for ((name, state) in states(app)) {
                val root = main(state, w, h, exact = false)
                problems(root).filterNot { it == "„Литературна вечер“: …" && w == 110 }.mapTo(found) { "$scale $name $w×$h $it" }
            }
        }
        assertNoProblems(found)
    }

    /** Плочка под най-малкия размер (гъста решетка, легнал телефон): уиджетът пак се опреснява и казва главното. */
    @Test fun tilesBelowTheSmallestSizeStillUpdate() {
        val found = mutableListOf<String>()
        forEach(tiles = listOf(520 to 35, 260 to 20, 110 to 40, 60 to 60, 40 to 110)) { scale, w, h ->
            for ((name, state) in states(app)) {
                val main = state.groups.firstOrNull()?.countdown ?: state.events?.firstOrNull()?.title ?: app.getString(R.string.widget_no_events)
                runCatching { main(state, w, h) }.fold(
                    { if (!it.has(main)) found += "$scale $name $w×$h: ${it.texts().map { t -> t.text }}" },
                    { found += "$scale $name $w×$h: $it" },
                )
            }
            for ((name, state) in books) runCatching { book(state, w, h) }.onFailure { found += "$scale $name $w×$h: $it" }
        }
        assertNoProblems(found)
    }

    /** Каквото и да отпадне, най-близкият срок с датата, събитието без заемания и „Сканирай“ (поне 48×48 dp) остават. */
    @Test fun dueDateEventAndScanAlwaysStay() {
        val target = (48 * density).roundToInt()
        forEach { scale, w, h ->
            for ((name, state) in states(app)) {
                val root = main(state, w, h)
                val where = "$scale $name $w×$h: ${root.texts().map { it.text }}"
                val nearest = state.groups.firstOrNull()
                if (nearest != null) {
                    assertTrue(root.has(nearest.countdown), where)
                    assertTrue(nearest.day == null || root.texts().any { it.text.startsWith(nearest.day) }, where)
                } else {
                    assertTrue(root.has(state.events?.firstOrNull()?.title ?: app.getString(R.string.widget_no_events)), where)
                    state.events?.firstOrNull()?.date?.let { assertTrue(root.has(it), where) }
                }
                if (w < 250) continue
                // Името и работното време не опират в бутона.
                val scan = root.findViewById<View>(R.id.widget_scan).offsetIn(root).first
                for (id in listOf(R.id.widget_title, R.id.widget_open_text)) {
                    val text = root.texts().firstOrNull { it.id == id } ?: continue
                    val end = text.offsetIn(root).first + text.paddingLeft + text.layout.getLineRight(0)
                    assertTrue(scan - end >= 4 * density, "$where — „${text.text}“ до бутона: ${(scan - end) / density} dp")
                }
                for (id in listOf(R.id.widget_scan, R.id.widget_catalog, R.id.widget_sign_in)) {
                    val button = root.all().firstOrNull { it.id == id }
                    if (button == null) assertTrue(id != R.id.widget_scan, where)
                    else assertTrue(button.width >= target && button.height >= target, "$where — ${(button as TextView).text} ${button.width}×${button.height}")
                }
            }
        }
    }

    /** При едър шрифт и текстът в уиджета е едър: срокът — поне колкото избрания размер, ако има място. */
    @Test fun textReallyGrows() {
        val state = states(app).getValue("една книга")
        fun size(id: Int) = main(state, 360, 200).findViewById<TextView>(id).textSize
        val regular = size(R.id.widget_group1_text)
        RuntimeEnvironment.setFontScale(2f)
        assertTrue(size(R.id.widget_group1_text) >= 1.8f * regular, "${size(R.id.widget_group1_text)} при $regular")
        assertTrue(size(R.id.widget_group1_chip) >= 1.8f * regular)
    }

    /** Отпадналото от екрана остава за екранния четец: името, броят книги, какво е събитието. */
    @Test fun whatIsHiddenIsStillSpoken() {
        RuntimeEnvironment.setFontScale(2f)
        val loans = main(states(app).getValue("пет книги"), 360, 200)
        assertEquals("Читалище Яворец", loans.findViewById<View>(R.id.widget_logo).contentDescription)
        val small = main(states(app).getValue("пет книги"), 150, 120)
        val line = small.findViewById<TextView>(R.id.widget_due_line)
        assertEquals("10.10 · 1 книга", (line.contentDescription ?: line.text).toString())
        val countdown = small.findViewById<TextView>(R.id.widget_countdown)
        assertEquals("Следващ срок: просрочена", countdown.contentDescription)
        val event = main(states(app).getValue("влязъл без книги"), 250, 110).findViewById<View>(R.id.widget_event_title)
        assertEquals("Следващо събитие: Литературна вечер", event.contentDescription)
        RuntimeEnvironment.setFontScale(1f)
        // Обичайният размер: в тесен 4×2 до срока остава само датата — броят се казва.
        val date = main(states(app).getValue("пет книги"), 330, 180).findViewById<TextView>(R.id.widget_group2_text)
        assertEquals("20.10", date.text.toString())
        assertEquals("20.10 · 2 книги", date.contentDescription)
        assertEquals(null, main(states(app).getValue("влязъл без книги"), 360, 200).findViewById<View>(R.id.widget_event_title).contentDescription)
    }

    @Test fun bookWidgetIsNeverCut() {
        val found = mutableListOf<String>()
        forEach(tiles = bookTiles) { scale, w, h ->
            for (context in listOf(app, english())) for ((name, state) in books) {
                problems(book(state, w, h, context = context)).mapTo(found) { "$scale $name $w×$h $it" }
            }
        }
        assertNoProblems(found)
    }

    /** Дългото заглавие и дългото име на автора могат да свършат с „…“, но всичко друго е цяло. */
    @Test fun longTitlesEndWithAnEllipsisAtMost() {
        val found = mutableListOf<String>()
        val event = WidgetState(
            listOf(WidgetEvent("Тържествен концерт-спектакъл по случай Деня на народните будители", "1 ноември, 18:00"), WidgetEvent("Бенджамин Франклин", "17 януари 2027")),
            null, emptyList(), signedOut = true,
        )
        forEach { scale, w, h ->
            problems(main(event, w, h), R.id.widget_event_title).filterNot { w == 110 }.mapTo(found) { "$scale събитие $w×$h $it" }
        }
        forEach(tiles = bookTiles) { scale, w, h ->
            for (exact in listOf(true, false)) problems(book(longBook, w, h, exact), R.id.widget_book_title, R.id.widget_book_author).mapTo(found) { "$scale книга $w×$h $it" }
        }
        assertNoProblems(found)
    }

    /** „Удебелен текст“ на системата (Android 12+) — и той се побира. */
    @Test fun boldSystemTextIsMeasured() {
        val bold = app.createConfigurationContext(Configuration(app.resources.configuration).apply { fontWeightAdjustment = 300 })
        val regular = WidgetText(app)
        val heavy = WidgetText(bold)
        assertTrue(heavy.width("Отворено до 16:30", 12f) > regular.width("Отворено до 16:30", 12f))
        assertEquals(heavy.width("Сканирай", 12f, bold = true), heavy.width("Сканирай", 12f))
    }

    @Test fun shots() {
        for ((scale, percent) in listOf(1f to "100", 1.3f to "130", 2f to "200")) {
            RuntimeEnvironment.setFontScale(scale)
            val states = states(app)
            shot("w48-widget-$percent", listOf(
                main(states.getValue("пет книги"), 360, 180), main(states.getValue("без вход"), 360, 180),
                main(states.getValue("пет книги"), 270, 140), main(states.getValue("влязъл без книги"), 270, 140),
                main(states.getValue("една книга"), 160, 160), main(states.getValue("влязъл без книги"), 160, 160),
                book(books.getValue("книга"), 260, 160), book(longBook, 260, 160), book(books.getValue("без каталог"), 200, 130),
            ))
        }
    }

    /** Плочките една под друга в две колони върху „тапет“. */
    private fun shot(name: String, views: List<View>) {
        val gap = (12 * density).roundToInt()
        val rows = views.chunked(2)
        val bmp = Bitmap.createBitmap((2 * 360 * density).roundToInt() + 3 * gap, rows.sumOf { r -> r.maxOf { it.height } + gap } + gap, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(0x5F, 0x76, 0x8A))
        var y = gap
        for (row in rows) {
            row.forEachIndexed { i, v ->
                canvas.save()
                canvas.translate((gap + i * (360 * density + gap)), y.toFloat())
                v.draw(canvas)
                canvas.restore()
            }
            y += row.maxOf { it.height } + gap
        }
        val dir = File("build/reports/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
