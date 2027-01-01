package org.chyavorec.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.edit
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.data.catalog.BookOfTheDay
import org.chyavorec.domain.model.CatalogBook
import java.time.LocalDate
import kotlin.math.roundToInt

/** Книгата на деня в уиджета: само каквото се показва и каквото отваря книгата — публични данни от каталога. */
internal data class BookPick(
    val inv: Long,
    val title: String,
    val author: String,
    val udcSection: Int? = null,
    val docType: String = "",
)

internal fun CatalogBook.toPick() = BookPick(inv, title, author, udcSection, docType)

/**
 * Какво показва уиджетът „Книга на деня“. [book] `null` — каталогът още не е в кеша на
 * телефона (приятелска бележка, докосване — към приложението).
 */
internal data class BookWidgetState(
    val book: BookPick?,
    /** „Цветове от тапета“ са включени (Android 12+). */
    val dynamic: Boolean = false,
    /** Палитрата на приложението — от нея е цветът на генерираната корица. */
    val palette: ThemePalette = ThemePalette.YAVORETS,
)

/** Примерната книга на прегледа в избора на уиджети. */
internal fun previewBookState(context: Context) =
    BookWidgetState(BookPick(1, context.getString(R.string.widget_book_preview_title), context.getString(R.string.widget_book_preview_author), udcSection = 8))

private const val PREFS = "widget_book"
private const val KEY_DAY = "day"
private const val KEY_INV = "inv"

/**
 * Книгата на деня [today] от кеша на каталога (без мрежа). Избраната за деня се помни (ден + инв. №):
 * наличността се сменя със синхронизациите и без това изборът би се променял през деня. `null` —
 * няма каталог в кеша или е празен.
 */
internal suspend fun loadBookOfTheDay(c: AppContainer, prefs: SharedPreferences, today: LocalDate): CatalogBook? {
    val searcher = c.catalogRepository.lookupSearcher(network = false)?.data ?: return null
    val day = today.toString()
    if (prefs.getString(KEY_DAY, null) == day) {
        val inv = prefs.getLong(KEY_INV, 0L)
        if (inv > 0) searcher.book(inv)?.takeIf { it.title.isNotBlank() }?.let { return it }
    }
    val book = BookOfTheDay.pick(searcher, today) ?: return null
    prefs.edit {
        putString(KEY_DAY, day)
        putLong(KEY_INV, book.inv)
    }
    return book
}

internal fun bookPrefs(context: Context): SharedPreferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

/**
 * Колко едро е съдържанието на „Книга на деня“ — по размера на копието ([bookWidgetLook]): корицата е колкото позволява височината (до [BookWidgetViews.MAX_COVER_HEIGHT_DP]),
 * а заглавието, авторът и надписът растат с нея — в голяма плочка съдържанието не е дребно в ъгъла.
 */
internal data class BookWidgetLook(
    val coverWidthDp: Float,
    val coverHeightDp: Float,
    val labelSp: Float,
    val titleSp: Float,
    val titleLines: Int,
    val authorSp: Float,
)

/** Изгледът за копие с размер [size] (dp). */
internal fun bookWidgetLook(size: SizeF): BookWidgetLook {
    // Полетата на уиджета (2 × 10 dp) и подгъвът с шевицата отдолу.
    val room = size.height - BookWidgetViews.VERTICAL_CHROME_DP
    val height = room.coerceIn(BookWidgetViews.MIN_COVER_HEIGHT_DP, BookWidgetViews.MAX_COVER_HEIGHT_DP)
    // Корицата — до ~40 % от ширината: за заглавието остава място.
    val width = minOf(height / BookWidgetCover.RATIO, size.width * 0.4f)
    val tall = size.height >= BookWidgetViews.TALL_HEIGHT_DP
    val roomy = tall && size.width >= BookWidgetViews.ROOMY_WIDTH_DP
    return BookWidgetLook(
        coverWidthDp = width,
        coverHeightDp = width * BookWidgetCover.RATIO,
        labelSp = if (tall) 19f else 17f,
        titleSp = when {
            roomy -> 20f
            tall -> 18f
            else -> 15f
        },
        titleLines = if (tall) 3 else 2,
        authorSp = if (tall) 14f else 12f,
    )
}

/**
 * RemoteViews на уиджета „Книга на деня“ (layout/widget_book). От 3×2 нагоре; съдържанието расте с
 * плочката ([bookWidgetLook]), а колко от надписите се събират и колко едро — по измерения текст ([fitTitle]).
 * Изгледите са за точните размери на копието ([sizedViews]). Корицата е един Bitmap (с ширината на най-едрата корица) за всички размери —
 * изгледът я смалява (adjustViewBounds + най-голяма ширина/височина).
 */
internal object BookWidgetViews {
    const val VERTICAL_CHROME_DP = 30f

    /** Полетата отстрани (2 × 14 dp) и отстъпът между корицата и текста (12 dp). */
    const val HORIZONTAL_CHROME_DP = 40f
    const val MIN_COVER_HEIGHT_DP = 80f
    /** Таван на корицата: битмапът остава под ~0,5 MB и при най-гъстите екрани (RemoteViews се праща между процеси). */
    const val MAX_COVER_HEIGHT_DP = 116f
    const val TALL_HEIGHT_DP = 150f
    const val ROOMY_WIDTH_DP = 250f

    /** Най-малкият размер (widget_book_info: 180 × 110 dp) — и изгледът по подразбиране. */
    val CompactSize = SizeF(180f, 110f)
    internal val Sizes = listOf(CompactSize, SizeF(180f, 150f), SizeF(250f, 150f), SizeF(250f, 200f), SizeF(320f, 240f))

    /** Изгледът за копие с опции [options] (AppWidgetManager.getAppWidgetOptions). */
    fun forWidget(context: Context, state: BookWidgetState, options: Bundle?): RemoteViews {
        val sizes = sizesOf(options, Sizes, unknown = CompactSize)
        // Една корица (най-едрата) за всички размери — не по Bitmap за всеки.
        val cover = cover(context, state, sizes.maxOf { bookWidgetLook(it).coverWidthDp })
        return sizedViews(sizes) { build(context, state, it, cover) }
    }

    private fun cover(context: Context, state: BookWidgetState, widthDp: Float): Bitmap? {
        val book = state.book ?: return null
        val density = context.resources.displayMetrics.density
        val dark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        return BookWidgetCover.render(context, book, (widthDp * density).roundToInt(), state.palette, dark)
    }

    fun build(context: Context, state: BookWidgetState, size: SizeF = CompactSize, coverBitmap: Bitmap? = null): RemoteViews {
        val v = RemoteViews(context.packageName, R.layout.widget_book)
        val dynamic = state.dynamic
        val look = bookWidgetLook(size)
        val text = WidgetText(context)
        val label = context.getString(R.string.widget_book_label)
        // Колоната с текста — до корицата (без нея — на цялата ширина); колко от надписите се събират, решава мереният текст.
        val column = size.width - HORIZONTAL_CHROME_DP - if (state.book == null) 0f else look.coverWidthDp
        val height = size.height - VERTICAL_CHROME_DP
        with(WidgetViews) {
            v.setInt(android.R.id.background, "setBackgroundResource", if (dynamic) R.drawable.widget_dyn_background else R.drawable.widget_background)
            v.tone(context, R.id.widget_title, WidgetViews.Tone.TITLE, dynamic)
            v.tone(context, R.id.widget_book_title, WidgetViews.Tone.TEXT, dynamic)
            v.tone(context, R.id.widget_book_author, WidgetViews.Tone.MUTED, dynamic)
            v.tone(context, R.id.widget_book_empty, WidgetViews.Tone.MUTED, dynamic)
        }
        v.setTextViewText(R.id.widget_title, label)
        val book = state.book
        if (book == null) {
            v.setViewVisibility(R.id.widget_book_cover, View.GONE)
            v.setViewVisibility(R.id.widget_book_title, View.GONE)
            v.setViewVisibility(R.id.widget_book_author, View.GONE)
            v.setViewVisibility(R.id.widget_book_empty, View.VISIBLE)
            val note = context.getString(R.string.widget_book_empty)
            val noteSp = look.authorSp + 1f
            val labelSize = text.oneLine(label, text.size(look.labelSp), column)
            // Бележката — цяла; името на уиджета остава, ако и под него (с отстъпа между тях) тя е едра.
            val below = text.fitNote(note, noteSp, column, height - text.height(labelSize) - 4, to = text.readable)
            val fit = below ?: text.fitNote(note, noteSp, column, height) ?: NoteFit(WidgetText.MIN_SIZE, 5, height)
            v.setViewVisibility(R.id.widget_title, if (below != null) View.VISIBLE else View.GONE)
            v.setTextViewText(R.id.widget_book_empty, note)
            with(WidgetViews) {
                v.textSize(R.id.widget_title, look.labelSp, labelSize.takeIf { it < text.size(look.labelSp) })
                v.textSize(R.id.widget_book_empty, noteSp, fit.size)
            }
            v.setInt(R.id.widget_book_empty, "setMaxLines", fit.lines)
            // Още няма каталог — към каталога в приложението (там се зарежда).
            v.setOnClickPendingIntent(android.R.id.background, WidgetViews.link(context, "catalog"))
            return v
        }
        val density = context.resources.displayMetrics.density
        v.setViewVisibility(R.id.widget_book_cover, View.VISIBLE)
        v.setImageViewBitmap(R.id.widget_book_cover, coverBitmap ?: cover(context, state, look.coverWidthDp))
        // Корицата — с размера за плочката (битмапът може да е по-едър: смалява се, без да се изкриви).
        v.setInt(R.id.widget_book_cover, "setMaxWidth", (look.coverWidthDp * density).roundToInt())
        v.setInt(R.id.widget_book_cover, "setMaxHeight", (look.coverHeightDp * density).roundToInt())
        // Заглавието и авторът — цели и колкото може по-едро; дългите — с „…“ в края (2 dp са отстъпът над заглавието).
        val author = book.author.ifBlank { null }
        val fit = text.fitTitle(
            book.title, author, look.titleSp, look.authorSp, column, height - 2, label, look.labelSp, maxLines = look.titleLines + 1, cutLine = true,
        ) ?: TitleFit.smallest(look.titleLines)
        v.setViewVisibility(R.id.widget_title, if (fit.label) View.VISIBLE else View.GONE)
        v.setViewVisibility(R.id.widget_book_title, View.VISIBLE)
        v.setTextViewText(R.id.widget_book_title, book.title)
        v.setInt(R.id.widget_book_title, "setMaxLines", fit.titleLines)
        // Оскъден запис — без автор: редът се скрива, а не остава празен.
        v.setViewVisibility(R.id.widget_book_author, if (author == null) View.GONE else View.VISIBLE)
        v.setTextViewText(R.id.widget_book_author, book.author)
        v.setInt(R.id.widget_book_author, "setMaxLines", fit.lineLines.coerceAtLeast(1))
        with(WidgetViews) {
            v.textSize(R.id.widget_title, look.labelSp, fit.labelSize)
            v.textSize(R.id.widget_book_title, look.titleSp, fit.titleSize)
            v.textSize(R.id.widget_book_author, look.authorSp, fit.lineSize)
            v.labelled(R.id.widget_book_title, book.title, label, shown = fit.label)
        }
        v.setViewVisibility(R.id.widget_book_empty, View.GONE)
        // Докосването — страницата на книгата над каталога, с надписа „Книга на деня“.
        v.setOnClickPendingIntent(android.R.id.background, WidgetViews.link(context, DeepLinks.bookOfTheDay(book.inv)))
        return v
    }
}

/**
 * Уиджет „Книга на деня“ — всеки ден друга книга от каталога. Опреснява се от общата фонова
 * работа на уиджетите ([WidgetUpdater]); смяната на деня се хваща от синхронизацията (~6 ч).
 */
class BookOfTheDayWidgetReceiver : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        inWidgetScope { WidgetUpdater.updateBooks(context, appWidgetIds, fallback = true) }
    }

    /** Нов размер на копието — изгледът се прави точно за него ([sizedViews]); от Android 12 дотогава стои най-близкият готов. */
    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        inWidgetScope { WidgetUpdater.updateBooks(context, intArrayOf(appWidgetId), fallback = Build.VERSION.SDK_INT < Build.VERSION_CODES.S) }
    }
}
