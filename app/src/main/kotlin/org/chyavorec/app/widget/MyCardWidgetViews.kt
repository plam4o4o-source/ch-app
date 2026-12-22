package org.chyavorec.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import org.chyavorec.app.R
import org.chyavorec.app.tile.CardTile
import org.chyavorec.app.tile.MemberCardTile
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.widget.WidgetViews.textColor
import org.chyavorec.app.widget.WidgetViews.tone
import org.chyavorec.domain.model.DueStatus
import kotlin.math.roundToInt

/**
 * RemoteViews на уиджета „Моята карта“: читателската (бордо) и членската карта (зелено) — една на
 * цялото място или двете една до друга / една под друга; без карти — покана към „Моето“.
 * Всяка карта е едно голямо поле за докосване. Лицето ѝ ([Look]) е според мястото, разделено на
 * мащаба на шрифта: при едър шрифт се избира по-простото лице, а не отрязан текст; сроковете и
 * сами се смаляват, докато се съберат (autoSize в оформленията).
 */
internal object MyCardWidgetViews {
    /** Свои кодове за трите PendingIntent-а (900–902 са на плочките и другите уиджети, 906 — [CardDateAlarm]). */
    private const val CODE_LIBRARY = 903
    private const val CODE_MEMBER = 904
    private const val CODE_GUEST = 905

    /** Разстоянието между двете карти (drawable/widget_card_gap). */
    private const val GAP = 8f

    /** Двете карти са една до друга от тази ширина нагоре… */
    private const val ROW_WIDTH = 220f

    /** …или под тази височина; иначе — една под друга. */
    private const val COLUMN_HEIGHT = 130f

    /** Най-малкият размер (widget_my_card_info: 110 × 40 dp). */
    val SmallestSize = SizeF(110f, 40f)

    /** Докато размерът не е съобщен (под Android 12). */
    private val UnknownSize = SizeF(220f, 80f)

    /**
     * До 16 размера приема RemoteViews (Android 12+) — само тези, в които изгледът е различен: 190 dp
     * сменя нещо само при две карти една под друга, а ред от 40 dp е еднакъв от 220 dp нагоре.
     */
    val Sizes: List<SizeF> = listOf(
        110f to listOf(40f, 60f, 80f, 130f),
        140f to listOf(40f, 60f, 80f, 130f, 190f),
        220f to listOf(40f, 60f, 80f, 130f),
        300f to listOf(60f, 80f, 130f),
    ).flatMap { (w, heights) -> heights.map { SizeF(w, it) } }

    /** Лицето на картата според мястото ѝ. */
    enum class Look {
        /** Знакът, „Баркод“ и „до 28.12“ един под друг (layout/widget_my_card_tile). */
        TILE,

        /** Знакът вляво, до него „Баркод“ и срокът (layout/widget_my_card_strip). */
        STRIP,

        /** Заглавен ред и срокът под него (layout/widget_my_card_face). */
        FACE,

        /** Като [FACE], но срокът е едър, а „остават 6 дни“ — в етикет. */
        LARGE,
    }

    /** Лицето за карта [width]×[height] dp при едър шрифт [scale]. */
    fun look(width: Float, height: Float, scale: Float): Look = when {
        width / scale < STRIP_WIDTH -> Look.TILE
        height / scale < FACE_HEIGHT -> Look.STRIP
        height / scale < LARGE_HEIGHT -> Look.FACE
        else -> Look.LARGE
    }

    private const val STRIP_WIDTH = 130f
    private const val FACE_HEIGHT = 76f
    private const val LARGE_HEIGHT = 120f

    /** Името на картата и златното хапче се събират на един ред. */
    private const val PILL_WIDTH = 260f

    /** Целият надпис „Връщане до 28 декември · остават 6 дни“ — до два реда. */
    private const val FULL_LINE_WIDTH = 200f

    /** Изгледът за копие с опции [options] (AppWidgetManager.getAppWidgetOptions). */
    fun forWidget(context: Context, shown: CardWidgetState, options: Bundle?): RemoteViews {
        // Предпазно, както при главния уиджет: на заключен екран — без срокове.
        val state = if (WidgetViews.isKeyguard(options) && shown.library?.status != null) {
            shown.copy(library = lockedLine(context))
        } else shown
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return RemoteViews(Sizes.associateWith { build(context, state, it) })
        val minW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) ?: 0
        val minH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT) ?: 0
        val maxW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH) ?: 0
        val maxH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT) ?: 0
        if (minW <= 0 || minH <= 0) return build(context, state, UnknownSize)
        val landscape = pick(SizeF(maxW.toFloat(), minH.toFloat()))
        val portrait = pick(SizeF(minW.toFloat(), maxH.toFloat()))
        return if (landscape == portrait) build(context, state, landscape)
        else RemoteViews(build(context, state, landscape), build(context, state, portrait))
    }

    /** Най-големият от размерите, който се побира в [available]; ако никой — най-малкият. */
    internal fun pick(available: SizeF): SizeF =
        Sizes.filter { it.width <= available.width && it.height <= available.height }.maxByOrNull { it.width * it.height } ?: SmallestSize

    /** Изгледът за размер [size]. */
    fun build(context: Context, state: CardWidgetState, size: SizeF): RemoteViews {
        val scale = textScale(context)
        val cards = listOfNotNull(state.library?.let { library(context, it) }, if (state.member) member(context) else null)
        if (cards.isEmpty()) return guest(context, state.dynamic, size, scale)
        val both = cards.size > 1
        val row = !both || size.width >= ROW_WIDTH || size.height < COLUMN_HEIGHT
        val width = if (both && row) (size.width - GAP) / 2 else size.width
        val height = if (both && !row) (size.height - GAP) / 2 else size.height
        val root = RemoteViews(context.packageName, if (row) R.layout.widget_my_card_row else R.layout.widget_my_card_column)
        // Началният екран може да приложи новия изглед върху стария — без старите карти.
        root.removeAllViews(android.R.id.background)
        cards.forEach { root.addView(android.R.id.background, card(context, it, width, height, scale)) }
        return root
    }

    /** Колко по-едър от обичайния е шрифтът на телефона (1 — обичаен или по-дребен; от Android 14 — нелинейно). */
    private fun textScale(context: Context): Float {
        val metrics = context.resources.displayMetrics
        return (TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 14f, metrics) / (14f * metrics.density)).coerceAtLeast(1f)
    }

    /** Една карта: облик, надписи и накъде води. */
    private class Card(
        /** „Баркод“ / „QR код“. */
        val action: String,
        /** „Читателска карта“ / „Членска карта“. */
        val title: String,
        val line: CardLine,
        /** За TalkBack — цялата карта наведнъж. */
        val description: String,
        @DrawableRes val icon: Int,
        @DrawableRes val background: Int,
        @DrawableRes val faceBackground: Int,
        val open: PendingIntent,
    )

    private fun library(context: Context, line: CardLine) = Card(
        action = context.getString(R.string.mycard_widget_barcode),
        title = context.getString(R.string.tile_card_label),
        line = line,
        description = context.getString(R.string.mycard_widget_cd_library, line.full),
        icon = R.drawable.ic_widget_barcode,
        background = R.drawable.widget_card_library_bg,
        faceBackground = R.drawable.widget_card_library_face_bg,
        open = WidgetViews.link(context, CardTile.LINK, CODE_LIBRARY),
    )

    private fun member(context: Context): Card {
        val title = context.getString(R.string.tile_member_card_label)
        return Card(
            action = context.getString(R.string.mycard_widget_qr),
            title = title,
            line = CardLine(context.getString(R.string.org_short), compact = title),
            description = context.getString(R.string.mycard_widget_cd_member),
            icon = R.drawable.ic_widget_qr,
            background = R.drawable.widget_card_member_bg,
            faceBackground = R.drawable.widget_card_member_face_bg,
            open = WidgetViews.link(context, MemberCardTile.LINK, CODE_MEMBER),
        )
    }

    private fun card(context: Context, card: Card, width: Float, height: Float, scale: Float): RemoteViews {
        val look = look(width, height, scale)
        val v = when (look) {
            Look.TILE -> tile(context, card, height)
            Look.STRIP -> strip(context, card, width / scale, height / scale)
            Look.FACE, Look.LARGE -> face(context, card, width / scale, large = look == Look.LARGE)
        }
        v.setImageViewResource(R.id.widget_card_icon, card.icon)
        v.setContentDescription(R.id.widget_card, card.description)
        v.setOnClickPendingIntent(R.id.widget_card, card.open)
        return v
    }

    private fun tile(context: Context, card: Card, height: Float): RemoteViews {
        val v = RemoteViews(context.packageName, R.layout.widget_my_card_tile)
        v.background(context, card.background, start = 4, top = 4, end = 4, bottom = 4)
        v.setTextViewText(R.id.widget_card_title, card.action)
        // Първо името на кода, после срокът, накрая знакът — колкото се събере (височините са от оформлението).
        val metrics = context.resources.displayMetrics
        fun sp(value: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, metrics) / metrics.density
        val afterTitle = height - 8f - sp(22f)
        val tiny = card.line.tiny?.takeIf { afterTitle >= sp(18f) }
        val afterLine = if (tiny != null) afterTitle - sp(18f) else afterTitle
        v.setViewVisibility(R.id.widget_card_line, if (tiny != null) View.VISIBLE else View.GONE)
        v.setTextViewText(R.id.widget_card_line, tiny.orEmpty())
        v.textColor(context, R.id.widget_card_line, lineColor(card.line.status))
        v.setViewVisibility(R.id.widget_card_icon, if (afterLine >= 24f) View.VISIBLE else View.GONE)
        return v
    }

    private fun strip(context: Context, card: Card, width: Float, height: Float): RemoteViews {
        val v = RemoteViews(context.packageName, R.layout.widget_my_card_strip)
        v.background(context, card.background, start = 10, top = 4, end = 10, bottom = 4)
        v.setTextViewText(R.id.widget_card_title, card.action)
        v.setViewVisibility(R.id.widget_card_title, if (height >= 56f) View.VISIBLE else View.GONE)
        v.setTextViewText(R.id.widget_card_line, glued(if (width < 160f) card.line.short else card.line.compact))
        v.textColor(context, R.id.widget_card_line, lineColor(card.line.status))
        return v
    }

    private fun face(context: Context, card: Card, width: Float, large: Boolean): RemoteViews {
        val v = RemoteViews(context.packageName, R.layout.widget_my_card_face)
        v.background(context, card.faceBackground, start = 12, top = 8, end = 12, bottom = 12)
        // Широката — като картата в „Моето“: емблемата и името, а вдясно хапчето; тясната — направо „Баркод“.
        val pill = width >= PILL_WIDTH
        v.setViewVisibility(R.id.widget_card_logo, if (pill) View.VISIBLE else View.GONE)
        v.setViewVisibility(R.id.widget_card_icon, if (pill) View.GONE else View.VISIBLE)
        v.setTextViewText(R.id.widget_card_title, if (pill) card.title else card.action)
        v.setViewVisibility(R.id.widget_card_pill, if (pill) View.VISIBLE else View.GONE)
        v.setTextViewText(R.id.widget_card_pill_text, card.action)
        v.setImageViewResource(R.id.widget_card_pill_icon, card.icon)
        v.setInt(R.id.widget_card_pill_icon, "setColorFilter", context.getColor(R.color.widget_card_ink))
        val line = card.line
        val detail = line.detail
        v.setViewVisibility(R.id.widget_card_line, if (large) View.GONE else View.VISIBLE)
        // Едрият надпис иска ширина за „30 септември“ със системния шрифт на началния екран; иначе — по-дребният.
        val roomy = width >= FULL_LINE_WIDTH
        val headline = if (roomy) R.id.widget_card_headline else R.id.widget_card_headline_narrow
        v.setViewVisibility(R.id.widget_card_headline, if (large && roomy) View.VISIBLE else View.GONE)
        v.setViewVisibility(R.id.widget_card_headline_narrow, if (large && !roomy) View.VISIBLE else View.GONE)
        v.setViewVisibility(R.id.widget_card_chip, if (large && detail != null) View.VISIBLE else View.GONE)
        if (large) {
            v.setTextViewText(headline, glued(if (pill || detail != null) line.headline else line.compact))
            if (detail == null) return v
            val overdue = line.status == DueStatus.OVERDUE
            v.setTextViewText(R.id.widget_card_chip, detail)
            v.setInt(R.id.widget_card_chip, "setBackgroundResource", if (overdue) R.drawable.widget_card_chip_overdue_bg else R.drawable.widget_card_chip_bg)
            v.textColor(context, R.id.widget_card_chip, chipColor(line.status))
        } else {
            v.setTextViewText(R.id.widget_card_line, glued(if (pill || (width >= FULL_LINE_WIDTH && detail != null)) line.full else line.compact))
            v.textColor(context, R.id.widget_card_line, lineColor(line.status))
        }
        return v
    }

    /** Без карти: покана към „Моето“ — там са входът, запазването на карта и членската карта. */
    private fun guest(context: Context, dynamic: Boolean, size: SizeF, scale: Float): RemoteViews {
        val v = RemoteViews(context.packageName, R.layout.widget_my_card_guest)
        val width = size.width / scale
        val height = size.height / scale
        val low = height < FACE_HEIGHT
        v.setInt(android.R.id.background, "setBackgroundResource", if (dynamic) R.drawable.widget_dyn_background else R.drawable.widget_background)
        v.padding(context, android.R.id.background, start = 14, top = if (low) 4 else 10, end = 14, bottom = if (low) 8 else 10)
        val title = context.getString(R.string.mycard_widget_label)
        val invitation = context.getString(R.string.mycard_widget_guest)
        v.setViewVisibility(R.id.widget_title, if (low) View.GONE else View.VISIBLE)
        v.setTextViewText(R.id.widget_title, title)
        v.tone(context, R.id.widget_title, WidgetViews.Tone.TITLE, dynamic)
        val roomy = width >= FULL_LINE_WIDTH && height >= FACE_HEIGHT
        v.setTextViewText(R.id.widget_card_guest, if (roomy) invitation else context.getString(R.string.mycard_widget_guest_short))
        v.tone(context, R.id.widget_card_guest, WidgetViews.Tone.TEXT, dynamic)
        val button = height >= LARGE_HEIGHT && width >= STRIP_WIDTH
        v.setViewVisibility(R.id.widget_card_guest_button, if (button) View.VISIBLE else View.GONE)
        v.setTextViewText(R.id.widget_card_guest_button, context.getString(R.string.mycard_widget_guest_button))
        v.setInt(
            R.id.widget_card_guest_button, "setBackgroundResource",
            if (dynamic) R.drawable.widget_dyn_card_guest_button_bg else R.drawable.widget_card_guest_button_bg,
        )
        v.tone(context, R.id.widget_card_guest_button, WidgetViews.Tone.BUTTON_TEXT, dynamic)
        v.setContentDescription(android.R.id.background, "$title. $invitation")
        v.setOnClickPendingIntent(android.R.id.background, WidgetViews.link(context, DeepLinks.MY, CODE_GUEST))
        return v
    }

    /** „15 декември“ и „6 дни“ не се разделят на два реда (неразделим интервал след число). */
    private fun glued(text: String): String = text.replace(AFTER_NUMBER, "$1\u00A0")

    private val AFTER_NUMBER = Regex("(\\d) (?=\\p{L})")

    @ColorRes
    private fun lineColor(status: DueStatus?): Int = when (status) {
        DueStatus.OVERDUE -> R.color.widget_card_overdue_line
        DueStatus.DUE_SOON -> R.color.widget_card_soon_text
        else -> R.color.widget_card_text
    }

    @ColorRes
    private fun chipColor(status: DueStatus?): Int = when (status) {
        DueStatus.OVERDUE -> R.color.widget_card_overdue_text
        DueStatus.DUE_SOON -> R.color.widget_card_soon_text
        else -> R.color.widget_card_ok_text
    }

    /** Фонът на картата; отстъпът — СЛЕД него (смяната на фона може да го нулира). */
    private fun RemoteViews.background(context: Context, @DrawableRes background: Int, start: Int, top: Int, end: Int, bottom: Int) {
        setInt(R.id.widget_card, "setBackgroundResource", background)
        padding(context, R.id.widget_card, start, top, end, bottom)
    }

    private fun RemoteViews.padding(context: Context, id: Int, start: Int, top: Int, end: Int, bottom: Int) {
        val density = context.resources.displayMetrics.density
        fun px(dp: Int) = (dp * density).roundToInt()
        setViewPadding(id, px(start), px(top), px(end), px(bottom))
    }
}
