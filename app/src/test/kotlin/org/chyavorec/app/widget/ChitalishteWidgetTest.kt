package org.chyavorec.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Bundle
import android.os.LocaleList
import android.os.Process
import android.util.SizeF
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.FlakyKeystoreCipher
import org.chyavorec.app.MainActivity
import org.chyavorec.app.R
import org.chyavorec.app.TestBackend
import org.chyavorec.app.TestResources
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.app.ui.navigation.LaunchIntents
import org.chyavorec.app.util.AppLanguage
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.DueStatus
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.Loan
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Уиджетът (RemoteViews): сроковете — само брой книги и дати, без заглавия; следващото
 * събитие или „Няма предстоящи събития“; размерите и името по ширината; бутоните (48 dp);
 * докосванията (изрични PendingIntent-и през собствения вход); опресняването през
 * ChitalishteWidgetReceiver, изходът от профила, временно нечетимата сесия и бавните събития;
 * езикът на приложението; генерираният преглед. Снимките (90–95) — до тези на ScreenshotTest
 * (app/build/reports/screenshots/).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-xhdpi")
class ChitalishteWidgetTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val today = LocalDate.parse("2026-10-17")
    private var backend: TestBackend? = null

    @After fun tearDown() {
        runBlocking { WidgetUpdater.awaitIdle() }
        backend?.shutdown()
    }

    private fun loan(id: String, due: String?) = Loan(loanId = id, inv = 1, title = "Под игото", author = "Иван Вазов", dueOn = due)

    /** Просрочена, две за 20.10, една за 29.10 и една без срок. */
    private fun signedInState(): WidgetState {
        val loans = listOf(
            loan("a", "2026-10-20"), loan("b", "2026-10-20"), loan("c", "2026-10-10"), loan("d", null), loan("e", "2026-10-29"),
        )
        val total = app.resources.getQuantityString(R.plurals.widget_books_to_return, loans.size, loans.size)
        return WidgetState(listOf(WidgetEvent("Литературна вечер", "18 октомври, 18:00")), total, dueGroups(app, loans, today), open = openNow)
    }

    /** Работното време в заглавката (както „Отворено сега“ в приложението). */
    private val openNow get() = WidgetOpen("Отворено до 16:30", R.drawable.widget_dot_open)

    /** Плочка 4×2 на повечето телефони — по-висока от най-малкия размер. */
    private val tile = SizeF(345f, 130f)

    /** Без вход: две предстоящи събития (и покана за вход в широкия). */
    private fun signedOutState() = WidgetState(
        listOf(WidgetEvent("Литературна вечер", "18 октомври, 18:00"), WidgetEvent("Бенджамин Франклин", "17 януари 2027")),
        null,
        emptyList(),
        open = WidgetOpen("Затворено · пон. 08:00", R.drawable.widget_dot_closed),
        signedOut = true,
    )

    private fun apply(views: RemoteViews): View = views.apply(app, FrameLayout(app))

    /** Изгледът, измерен и разположен в [wDp]×[hDp]. */
    private fun layOut(views: RemoteViews, wDp: Int, hDp: Int): View {
        val density = app.resources.displayMetrics.density
        val w = (wDp * density).roundToInt()
        val h = (hDp * density).roundToInt()
        val v = apply(views)
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, w, h)
        return v
    }

    /** Отместването (x, y) на изгледа спрямо [root]. */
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

    private fun View.text(id: Int): String = findViewById<TextView>(id).text.toString()
    private fun View.visible(id: Int): Boolean = findViewById<View>(id).visibility == View.VISIBLE

    /** Всички видими текстове в изгледа. */
    private fun View.texts(): List<String> = when {
        visibility != View.VISIBLE -> emptyList()
        this is TextView -> listOf(text.toString())
        this is ViewGroup -> (0 until childCount).flatMap { getChildAt(it).texts() }
        else -> emptyList()
    }

    /** Докосване на [id] — връзката, с която се отваря приложението (или null за обикновено отваряне). */
    private fun View.click(id: Int): android.content.Intent {
        assertTrue(findViewById<View>(id).performClick())
        return assertNotNull(shadowOf(app).nextStartedActivity)
    }

    private fun assertLink(expected: String, intent: android.content.Intent) {
        assertEquals(LaunchIntents.ACTION_OPEN_LINK, intent.action)
        assertEquals(LaunchIntents.OPEN_LINK_ALIAS, intent.component?.className)
        assertEquals(expected, intent.getStringExtra(Notifier.EXTRA_DEEP_LINK))
    }

    @Test fun dueGroupsHaveOnlyCountsAndDates() {
        val groups = signedInState().groups
        assertEquals(listOf("просрочена", "след 3 дни", "след 12 дни", "без срок"), groups.map { it.countdown })
        assertEquals(listOf(DueStatus.OVERDUE, DueStatus.DUE_SOON, DueStatus.PLENTY_OF_TIME, null), groups.map { it.status })
        // Датата е първа: в тясна колона „…“ реже броя, не датата.
        assertEquals(listOf("10.10 · 1 книга", "20.10 · 2 книги", "29.10 · 1 книга", "1 книга"), groups.map { it.line })
        // В широкия: само датата за една книга, иначе датата и броят.
        assertEquals(listOf("10.10", "20.10 · 2 книги", "29.10", "1 книга"), groups.map { it.short })
    }

    @Test fun smallShowsNearestDueAndOpensLoans() {
        val state = signedInState()
        val v = apply(WidgetViews.build(app, state, WidgetViews.SmallSize))
        assertTrue(v.visible(R.id.widget_loans))
        assertFalse(v.visible(R.id.widget_event_column))
        assertEquals("просрочена", v.text(R.id.widget_countdown))
        assertEquals(app.getColor(R.color.widget_overdue_text), v.findViewById<TextView>(R.id.widget_countdown).currentTextColor)
        assertEquals("10.10 · 1 книга", v.text(R.id.widget_due_line))
        assertEquals("5 книги за връщане", v.text(R.id.widget_loans_total))
        assertTrue(v.texts().none { "Под игото" in it || "Вазов" in it })

        assertLink("my/loans", v.click(R.id.widget_loans))
        val open = v.click(android.R.id.background)
        assertEquals(MainActivity::class.java.name, open.component?.className)
        assertEquals(android.content.Intent.ACTION_MAIN, open.action)
    }

    @Test fun smallWithoutLoansShowsNextEvent() {
        val state = signedInState().copy(loansTotal = null, groups = emptyList())
        val v = apply(WidgetViews.build(app, state, WidgetViews.SmallSize))
        assertFalse(v.visible(R.id.widget_loans))
        assertTrue(v.visible(R.id.widget_event))
        assertEquals("Литературна вечер", v.text(R.id.widget_event_title))
        assertEquals("18 октомври, 18:00", v.text(R.id.widget_event_date))
        assertLink("events", v.click(R.id.widget_event_column))
    }

    @Test fun wideShowsGroupsByHeightEventAndButtons() {
        val state = signedInState()
        val v = apply(WidgetViews.build(app, state, tile))
        assertEquals("5 книги за връщане", v.text(R.id.widget_loans_total))
        assertEquals("просрочена", v.text(R.id.widget_group1_chip))
        assertEquals("10.10", v.text(R.id.widget_group1_text))
        assertEquals("след 3 дни", v.text(R.id.widget_group2_chip))
        assertEquals(app.getColor(R.color.widget_soon_text), v.findViewById<TextView>(R.id.widget_group2_chip).currentTextColor)
        assertEquals("20.10 · 2 книги", v.text(R.id.widget_group2_text))
        // 4×2 — два срока; по-високият — три, а най-ниският — един (вторият би бил отрязан).
        assertFalse(v.visible(R.id.widget_group3))
        val low = apply(WidgetViews.build(app, state, WidgetViews.FullWideSize))
        assertTrue(low.visible(R.id.widget_group1))
        assertFalse(low.visible(R.id.widget_group2))
        val tall = apply(WidgetViews.build(app, state, WidgetViews.FullWideTallSize))
        assertTrue(tall.visible(R.id.widget_group3))
        assertEquals("след 12 дни", tall.text(R.id.widget_group3_chip))
        assertEquals("Литературна вечер", v.text(R.id.widget_event_title))

        assertLink("scan", v.click(R.id.widget_scan))
        assertLink("catalog", v.click(R.id.widget_catalog))
        assertLink("my/loans", v.click(R.id.widget_loans))
        assertLink("events", v.click(R.id.widget_event_column))
    }

    @Test fun signedOutWithoutEventsShowsNoEvents() {
        for (size in listOf(WidgetViews.SmallSize, WidgetViews.WideSize)) {
            val v = apply(WidgetViews.build(app, EmptyWidgetState, size))
            assertFalse(v.visible(R.id.widget_loans))
            assertFalse(v.visible(R.id.widget_event))
            assertTrue(v.visible(R.id.widget_no_events))
            assertEquals(app.getString(R.string.widget_no_events), v.text(R.id.widget_no_events))
        }
    }

    @Test fun unknownEventsShowNeitherEventNorNoEvents() {
        // Без кеш на събитията (теглят се във фон) — не „Няма предстоящи събития“.
        val state = WidgetState(null, null, emptyList())
        for (size in listOf(WidgetViews.SmallSize, WidgetViews.FullWideSize)) {
            val v = apply(WidgetViews.build(app, state, size))
            assertFalse(v.visible(R.id.widget_event))
            assertFalse(v.visible(R.id.widget_no_events))
        }
    }

    @Test fun tallSignedOutShowsTwoEvents() {
        val state = signedOutState()
        val density = app.resources.displayMetrics.density
        for (size in listOf(SizeF(160f, 180f), WidgetViews.WideTallSize, WidgetViews.FullWideTallSize)) {
            val v = layOut(WidgetViews.build(app, state, size), size.width.roundToInt(), size.height.roundToInt())
            assertEquals("Предстоящи събития", v.text(R.id.widget_next_event_label))
            assertEquals("Литературна вечер", v.text(R.id.widget_event_title))
            assertTrue(v.visible(R.id.widget_event2))
            assertEquals("Бенджамин Франклин", v.text(R.id.widget_event2_title))
            assertEquals("17 януари 2027", v.text(R.id.widget_event2_date))
            // Едно докосване за двете събития — колоната (поне 48 dp), не вторият ред сам (~36 dp).
            assertFalse(v.findViewById<View>(R.id.widget_event2).isClickable)
            assertTrue(v.findViewById<View>(R.id.widget_event_column).height >= 48 * density, "колоната е под 48 dp")
            assertLink("events", v.click(R.id.widget_event_column))
        }
        // Ниските — едно; високият със заемания — също едно (колоната е половината).
        for (v in listOf(
            apply(WidgetViews.build(app, state, SizeF(160f, 140f))),
            apply(WidgetViews.build(app, state, tile)),
            apply(WidgetViews.build(app, signedInState().copy(events = state.events), WidgetViews.FullWideTallSize)),
        )) {
            assertFalse(v.visible(R.id.widget_event2))
            assertEquals("Следващо събитие", v.text(R.id.widget_next_event_label))
        }
    }

    @Test fun titleFollowsWidth() {
        fun at(w: Float, h: Float) = layOut(WidgetViews.build(app, signedInState(), SizeF(w, h)), w.roundToInt(), h.roundToInt())
        // Цялото име, където се събира до бутоните; по-тясно — краткото, а където и то не се събира — само емблемата, с описание.
        for ((v, name) in listOf(at(345f, 130f) to "Читалище Яворец", at(300f, 130f) to "Читалище", at(150f, 130f) to "Читалище", at(250f, 130f) to null, at(110f, 110f) to null)) {
            val title = v.findViewById<TextView>(R.id.widget_title)
            assertEquals(name != null, v.visible(R.id.widget_title), "$name")
            if (name != null) {
                assertEquals(name, title.text.toString())
                assertEquals(0, title.layout.getEllipsisCount(0), name)
            }
            assertEquals(if (name == null) "Читалище Яворец" else null, v.findViewById<View>(R.id.widget_logo).contentDescription)
        }
    }

    /** „Каталог“ не опира в ръбовете си: на всяка ширина (по избрания за нея размер) текстът е цял и с полетата си. */
    @Test fun catalogPillKeepsItsPaddingAtEveryWidth() {
        val pad = (10 * app.resources.displayMetrics.density).roundToInt()
        for (wDp in listOf(420, 380, 360, 345, 344, 300, 250)) {
            val v = layOut(WidgetViews.build(app, signedInState(), SizeF(wDp.toFloat(), 140f)), wDp, 140)
            val catalog = v.findViewById<TextView>(R.id.widget_catalog)
            // Отстъпът се задава след фона (фонът с отстъп иначе го нулира) — и при двата бутона.
            for (b in listOf(catalog, v.findViewById<TextView>(R.id.widget_scan))) {
                assertEquals(pad to pad, b.paddingLeft to b.paddingRight, "страничните полета на „${b.text}“ в $wDp dp")
            }
            assertEquals(0, catalog.layout.getEllipsisCount(0), "„${catalog.text}“ в $wDp dp")
            val room = catalog.width - catalog.paddingLeft - catalog.paddingRight
            assertTrue(room + 1 >= catalog.paint.measureText(catalog.text.toString()), "„Каталог“ в $wDp dp: $room px")
            assertTrue(catalog.offsetIn(v).first + catalog.width <= v.width - v.paddingRight, "„Каталог“ излиза вдясно в $wDp dp")
        }
    }

    @Test fun narrowWithLoansShowsOnlyDueDates() {
        // 3×2: в половин ширина датите не се събират до етикетите — само сроковете, на цяла ширина.
        val narrow = layOut(WidgetViews.build(app, signedInState(), WidgetViews.WideSize), 270, 140)
        assertFalse(narrow.visible(R.id.widget_event_column))
        val date = narrow.findViewById<TextView>(R.id.widget_group1_text)
        assertEquals("10.10", date.text.toString())
        assertTrue(date.layout.getEllipsisCount(0) == 0, "датата е отрязана")
        // Без заемания — събитието; по-широкият — и двете колони.
        assertTrue(apply(WidgetViews.build(app, signedOutState(), WidgetViews.WideSize)).visible(R.id.widget_event))
        assertTrue(apply(WidgetViews.build(app, signedInState(), SizeF(300f, 100f))).visible(R.id.widget_event_column))
    }

    @Test fun buttonsAreAtLeast48dpApart() {
        val density = app.resources.displayMetrics.density
        val v = layOut(WidgetViews.build(app, signedInState(), WidgetViews.FullWideSize), 345, 140)
        val scan = v.findViewById<View>(R.id.widget_scan)
        val catalog = v.findViewById<View>(R.id.widget_catalog)
        for (b in listOf(scan, catalog)) {
            assertTrue(b.height >= (48 * density).roundToInt(), "${b.height}")
            assertTrue(b.width >= (48 * density).roundToInt(), "${b.width}")
        }
        val gap = catalog.offsetIn(v).first - scan.offsetIn(v).first - scan.width
        assertTrue(gap >= (8 * density).roundToInt(), "$gap")
        // Полето за докосване започва от горния ръб; съдържанието е под него, не върху него.
        assertEquals(0, scan.offsetIn(v).second)
        assertTrue(v.findViewById<View>(R.id.widget_loans).offsetIn(v).second >= scan.height)
    }

    /** „Отворено до 16:30“ под името — в широките и във високия малък; в ниския малък няма място. */
    @Test fun openingHoursLineSitsUnderTheName() {
        val state = signedInState()
        for (size in listOf(WidgetViews.FullWideSize, SizeF(310f, 100f), SizeF(160f, 180f))) {
            val v = apply(WidgetViews.build(app, state, size))
            assertTrue(v.visible(R.id.widget_open), "$size")
            assertEquals("Отворено до 16:30", v.text(R.id.widget_open_text))
        }
        assertFalse(apply(WidgetViews.build(app, state, WidgetViews.SmallSize)).visible(R.id.widget_open))
        // До бутоните на 3×2 целият надпис не се събира — само „Отворено“, не отрязан; четецът казва пълния.
        val monday = Instant.parse("2026-10-19T07:00:00Z")
        val hours = assertNotNull(org.chyavorec.domain.model.OpeningHours.parse(listOf("Понеделник – петък: 08:00 – 16:30")))
        for ((now, word, full) in listOf(
            Triple(monday, "Отворено", "Читалище · Отворено до 16:30"),
            Triple(monday.minusSeconds(6 * 3600), "Затворено", "Читалище · Затворено · отваря днес в 08:00"),
        )) {
            val narrow = layOut(WidgetViews.build(app, state.copy(open = widgetOpen(app, hours, now)), SizeF(270f, 140f)), 270, 140)
            assertEquals(word, narrow.text(R.id.widget_open_text))
            assertEquals(0, narrow.findViewById<TextView>(R.id.widget_open_text).layout.getEllipsisCount(0))
            assertEquals(full, narrow.findViewById<View>(R.id.widget_open_text).contentDescription)
        }
        // Без работно време — редът е скрит.
        assertFalse(apply(WidgetViews.build(app, state.copy(open = null), WidgetViews.FullWideSize)).visible(R.id.widget_open))
        // До бутоните: не добавя височина — сроковете започват под бутоните, както без него.
        val with = layOut(WidgetViews.build(app, state, WidgetViews.FullWideSize), 345, 140)
        val without = layOut(WidgetViews.build(app, state.copy(open = null), WidgetViews.FullWideSize), 345, 140)
        assertEquals(without.findViewById<View>(R.id.widget_loans).offsetIn(without).second, with.findViewById<View>(R.id.widget_loans).offsetIn(with).second)
    }

    @Test fun openingStatusTextsAndTheNextRefresh() {
        val hours = assertNotNull(org.chyavorec.domain.model.OpeningHours.parse(listOf("Понеделник – петък: 08:00 – 16:30")))
        // Понеделник 19.10.2026, 10:00 българско време (UTC+3) — отворено; събота — затворено.
        val monday = Instant.parse("2026-10-19T07:00:00Z")
        val open = assertNotNull(widgetOpen(app, hours, monday))
        assertEquals("Отворено до 16:30", open.text)
        assertEquals(R.drawable.widget_dot_open, open.dot)
        // Събота — кратко (редът е до бутоните): денят съкратен, без „отваря в … в …“.
        val closed = assertNotNull(widgetOpen(app, hours, Instant.parse("2026-10-17T10:00:00Z")))
        assertEquals("Затворено · пон. 08:00", closed.text)
        // TalkBack — пълният надпис и чие е работното време (видимият е съкратен до бутоните).
        assertEquals("Читалище · Затворено · отваря в понеделник в 08:00", closed.description)
        assertEquals("Читалище · Отворено до 16:30", open.description)
        assertEquals(R.drawable.widget_dot_closed, closed.dot)
        // Следващата смяна — „затваря скоро“ в 16:00 (и секунда запас); без работно време — няма.
        assertEquals(Instant.parse("2026-10-19T13:00:01Z"), WidgetStatusAlarm.nextRefresh(hours, monday))
        assertEquals(null, WidgetStatusAlarm.nextRefresh(null, monday))
    }

    @Test fun officialHolidayIsClosedInTheWidget() {
        val hours = assertNotNull(org.chyavorec.domain.model.OpeningHours.parse(listOf("Понеделник – петък: 08:00 – 16:30")))
        // Петък 25.12.2026, 10:00 българско време (UTC+2): Коледа — затворено; 28.12 е прехвърлен почивен → вторник.
        val christmas = Instant.parse("2026-12-25T08:00:00Z")
        val closed = assertNotNull(widgetOpen(app, hours, christmas))
        assertEquals("Затворено · вт. 08:00", closed.text)
        assertEquals(R.drawable.widget_dot_closed, closed.dot)
        // В празника следващата смяна е полунощ (не „затваря скоро“ в 16:00).
        assertEquals(Instant.parse("2026-12-25T22:00:01Z"), WidgetStatusAlarm.nextRefresh(hours, christmas))
    }

    /**
     * Кратките надписи за затворено в уиджета (в приложението — пълните, без промяна): днес, утре,
     * друг ден; на двата езика и по всяко време от седмицата — до WIDGET_OPEN_MAX_CHARS знака.
     */
    @Test fun widgetOpeningTextsStayShort() {
        val today = LocalDate.parse("2026-10-19")
        val at = { d: LocalDate, h: Int -> d.atTime(h, 0) }
        val bg = app.resources
        assertEquals("Затворено · днес 13:00", widgetOpenText(bg, org.chyavorec.domain.model.OpenStatus.Closed(at(today, 13)), today))
        assertEquals("Затваря в 16:30", widgetOpenText(bg, org.chyavorec.domain.model.OpenStatus.ClosingSoon(java.time.LocalTime.of(16, 30)), today))
        assertEquals("Затворено · утре 08:00", widgetOpenText(bg, org.chyavorec.domain.model.OpenStatus.Closed(at(today.plusDays(1), 8)), today))
        assertEquals("Затворено · пет. 08:00", widgetOpenText(bg, org.chyavorec.domain.model.OpenStatus.Closed(at(today.plusDays(4), 8)), today))
        val en = app.createConfigurationContext(android.content.res.Configuration(bg.configuration).apply { setLocale(java.util.Locale.ENGLISH) }).resources
        assertEquals("Closed · Mon 08:00", widgetOpenText(en, org.chyavorec.domain.model.OpenStatus.Closed(at(today.plusDays(7), 8)), today))
        assertEquals("Closed · tomorrow 08:00", widgetOpenText(en, org.chyavorec.domain.model.OpenStatus.Closed(at(today.plusDays(1), 8)), today))
        // Отворено / затваря скоро — същите като в приложението.
        assertEquals(
            org.chyavorec.app.ui.components.openNowText(bg, org.chyavorec.domain.model.OpenStatus.Open(java.time.LocalTime.of(16, 30)), today),
            widgetOpenText(bg, org.chyavorec.domain.model.OpenStatus.Open(java.time.LocalTime.of(16, 30)), today),
        )
        // Всеки четвърт час от седмицата, с обедна почивка (отваря пак днес) и вграденото работно време:
        // до WIDGET_OPEN_MAX_CHARS знака и без „…“ до бутоните на 4×2 с цялото име (345 dp).
        val seen = mutableSetOf<String>()
        val schedules = listOf(
            listOf("Понеделник – петък: 08:00 – 12:00 и 13:00 – 17:00", "Събота: 09:00 – 13:00"),
            app.getString(R.string.contacts_fallback_hours).lines(),
        )
        for (lines in schedules) {
            val hours = assertNotNull(org.chyavorec.domain.model.OpeningHours.parse(lines))
            var t = Instant.parse("2026-10-19T00:00:00Z")
            repeat(7 * 24 * 4) {
                for (res in listOf(bg, en)) {
                    val zoned = t.atZone(org.chyavorec.domain.model.OpeningHours.ZONE)
                    val text = assertNotNull(widgetOpenText(res, hours.status(zoned), zoned.toLocalDate()))
                    assertTrue(text.length <= WIDGET_OPEN_MAX_CHARS, "„$text“ (${text.length}) в $t")
                    seen += text
                }
                t = t.plusSeconds(15 * 60)
            }
        }
        assertTrue(seen.size >= 10, seen.toString())
        for (text in seen) {
            val v = layOut(WidgetViews.build(app, signedOutState().copy(open = WidgetOpen(text, R.drawable.widget_dot_closed)), WidgetViews.FullWideSize), 345, 140)
            assertEquals("Читалище Яворец", v.text(R.id.widget_title))
            assertEquals(0, v.findViewById<TextView>(R.id.widget_open_text).layout.getEllipsisCount(0), text)
        }
    }

    /**
     * Една аларма (без будене, неточна) за следващата смяна — не периодично будене; отменя се.
     * Android 12+: прозорецът свършва точно в момента (системата изпраща алармите без будене в края му).
     */
    @Test fun openingStatusAlarmIsScheduledOnceAndCancelled() {
        val alarms = shadowOf(app.getSystemService(android.app.AlarmManager::class.java))
        val now = Instant.parse("2026-10-19T07:00:00Z")
        val at = Instant.parse("2026-10-19T13:00:01Z")
        WidgetStatusAlarm.schedule(app, at, now)
        WidgetStatusAlarm.schedule(app, at.plusSeconds(60), now)
        assertEquals(1, alarms.scheduledAlarms.size)
        val alarm = assertNotNull(alarms.peekNextScheduledAlarm())
        assertEquals(at.plusSeconds(60).toEpochMilli(), alarm.triggerAtMs + alarm.windowLengthMs)
        assertEquals(WidgetStatusAlarm.MIN_WINDOW_MS, alarm.windowLengthMs)
        assertEquals(android.app.AlarmManager.RTC, alarm.getType())
        WidgetStatusAlarm.cancel(app)
        assertTrue(alarms.scheduledAlarms.isEmpty())
    }

    /** Близо до момента: прозорецът е 75 % от времето до началото (системата не го разширява), под 9 s — без прозорец. */
    @Test fun openingStatusAlarmNearTheBoundary() {
        val alarms = shadowOf(app.getSystemService(android.app.AlarmManager::class.java))
        val now = Instant.parse("2026-10-19T04:59:00Z")
        val at = Instant.parse("2026-10-19T05:00:01Z")
        WidgetStatusAlarm.schedule(app, at, now)
        val near = assertNotNull(alarms.peekNextScheduledAlarm())
        assertEquals(at.toEpochMilli(), near.triggerAtMs + near.windowLengthMs)
        assertTrue(near.windowLengthMs >= 0.75 * (near.triggerAtMs - now.toEpochMilli()), "${near.windowLengthMs}")
        WidgetStatusAlarm.schedule(app, at, at.minusSeconds(5))
        val last = assertNotNull(alarms.peekNextScheduledAlarm())
        assertEquals(at.toEpochMilli(), last.triggerAtMs)
        // set(): прозорецът се смята от системата (WINDOW_HEURISTIC) — под 10 s до момента той е 0.
        assertEquals(-1L, last.windowLengthMs)
        WidgetStatusAlarm.cancel(app)
    }

    /** До Android 12 системата спазва малкия прозорец: пет секунди след момента, без изтегляне напред. */
    @Config(sdk = [30])
    @Test fun openingStatusAlarmBeforeAndroid12() {
        val alarms = shadowOf(app.getSystemService(android.app.AlarmManager::class.java))
        val at = Instant.parse("2026-10-19T13:00:01Z")
        WidgetStatusAlarm.schedule(app, at, Instant.parse("2026-10-19T07:00:00Z"))
        val alarm = assertNotNull(alarms.peekNextScheduledAlarm())
        assertEquals(at.toEpochMilli(), alarm.triggerAtMs)
        assertEquals(WidgetStatusAlarm.LEGACY_WINDOW_MS, alarm.windowLengthMs)
        assertEquals(android.app.AlarmManager.RTC, alarm.getType())
        WidgetStatusAlarm.cancel(app)
    }

    /**
     * Правилата на AlarmManager от Android 12 (AOSP AlarmManagerService.setImpl): прозорецът е поне
     * min(10 мин., 75 % от времето до началото); set() без прозорец — 75 %, но 0 под 10 s, и до час;
     * началото — поне 5 s напред. Планът никога не бива разширен след момента; ако системата изпрати
     * алармата най-рано (в началото — заедно с чужда), пренасрочването стига момента за малко стъпки.
     */
    @Test fun openingStatusAlarmIsNeverStretchedPastTheBoundary() {
        fun systemEnd(p: WidgetStatusAlarm.Plan, now: Long): Long {
            val start = maxOf(p.start, now + 5_000)
            val futurity = start - now
            val window = when (val w = p.window) {
                null -> if (futurity < 10_000) 0L else minOf((futurity * 0.75).toLong(), 3_600_000L)
                else -> maxOf(w, minOf((futurity * 0.75).toLong(), WidgetStatusAlarm.MIN_WINDOW_MS))
            }
            return start + window
        }
        val at = Instant.parse("2026-10-19T05:00:01Z").toEpochMilli()
        for (left in listOf(9_500L, 10_000L, 30_000L, 60_000L, 5 * 60_000L, 13 * 60_000L, 24 * 60_000L, 3_600_000L, 16 * 3_600_000L, 3 * 86_400_000L)) {
            val now = at - left
            val p = WidgetStatusAlarm.plan(at, now, 34)
            assertEquals(at, p.end, "$left")
            assertEquals(at, systemEnd(p, now), "$left: системата би разширила прозореца")
            // Най-лошото: всеки път идва в началото на прозореца — пак стига момента за малко стъпки.
            var t = now
            var hops = 0
            while (true) {
                val q = WidgetStatusAlarm.plan(at, t, 34)
                hops++
                if (q.window == null) {
                    assertTrue(maxOf(q.start, t + 5_000) - at <= 5_000, "$left: ${maxOf(q.start, t + 5_000) - at} ms след момента")
                    break
                }
                assertTrue(q.start < at)
                t = q.start
            }
            assertTrue(hops <= 8, "$left: $hops стъпки")
        }
        // Вече минал момент — веднага (системата пуска до 5 s напред).
        assertEquals(WidgetStatusAlarm.Plan(at, null), WidgetStatusAlarm.plan(at, at + 1_000, 34))
    }

    /** Алармата опреснява уиджета (сроковете остават) и се пренасрочва — към полунощ, прозорецът свършва в 00:00:01. */
    @Test fun openingStatusAlarmRefreshesTheWidget() = runBlocking<Unit> {
        val id = signedInWidget()
        WidgetUpdater.refresh(app)
        // Към 17.10.2026, 13:00 (събота) — затворено; следващата смяна е в полунощ („утре“ → „в понеделник“).
        val alarms = shadowOf(app.getSystemService(android.app.AlarmManager::class.java))
        val midnight = Instant.parse("2026-10-17T21:00:01Z").toEpochMilli()
        fun end() = assertNotNull(alarms.peekNextScheduledAlarm()).let { it.triggerAtMs + it.windowLengthMs }
        assertEquals(midnight, end())
        WidgetStatusAlarm.cancel(app)
        ChitalishteWidgetReceiver().onReceive(app, android.content.Intent(app, ChitalishteWidgetReceiver::class.java).setAction(WidgetStatusAlarm.ACTION))
        WidgetUpdater.awaitIdle()
        assertTrue("след 3 дни" in shown(id), shown(id).toString())
        assertEquals(midnight, end())
    }

    /** Без вход широкият не стои наполовина празен: до събитията — покана за вход (към входа). */
    @Test fun signedOutWideInvitesToSignIn() {
        val v = layOut(WidgetViews.build(app, signedOutState(), SizeF(345f, 170f)), 345, 170)
        assertTrue(v.visible(R.id.widget_guest))
        assertTrue(v.visible(R.id.widget_event))
        assertEquals(app.getString(R.string.widget_sign_in_hint), v.text(R.id.widget_guest_text))
        assertEquals("Вход", v.text(R.id.widget_sign_in))
        assertLink("login", v.click(R.id.widget_guest))
        assertTrue(v.visible(R.id.widget_guest_text))
        assertEquals(null, v.findViewById<View>(R.id.widget_sign_in).contentDescription)
        // По-ниският: текстът не се събира над бутона — остава само той, цял (48 dp), а четецът казва за какво е.
        val density = app.resources.displayMetrics.density
        val low = layOut(WidgetViews.build(app, signedOutState(), tile), 345, 130)
        assertFalse(low.visible(R.id.widget_guest_text))
        assertTrue(low.findViewById<View>(R.id.widget_sign_in).height >= (48 * density).roundToInt())
        assertEquals("Вход. ${app.getString(R.string.widget_sign_in_hint)}", low.findViewById<View>(R.id.widget_sign_in).contentDescription)
        assertLink("login", low.click(R.id.widget_guest))
        // Влязъл без заемания и най-тесният (3×2) — без поканата.
        assertFalse(apply(WidgetViews.build(app, signedOutState().copy(signedOut = false), tile)).visible(R.id.widget_guest))
        assertFalse(apply(WidgetViews.build(app, signedOutState(), SizeF(250f, 170f))).visible(R.id.widget_guest))
        // Заключен екран — без покана.
        assertFalse(signedOutState().withoutLoans().signedOut)
    }

    /** „Книга на деня“ расте с плочката: по-висока — по-едра корица, по-едро заглавие на повече редове. */
    @Test fun bookWidgetGrowsWithItsTile() {
        val compact = bookWidgetLook(BookWidgetViews.CompactSize)
        val tall = bookWidgetLook(SizeF(250f, 200f))
        assertEquals(56f, compact.coverWidthDp, 1f)
        assertTrue(tall.coverHeightDp > compact.coverHeightDp * 1.3f, "$tall")
        assertTrue(tall.coverHeightDp <= BookWidgetViews.MAX_COVER_HEIGHT_DP + 0.01f)
        assertTrue(tall.titleSp > compact.titleSp && tall.titleLines > compact.titleLines)
        // Корицата никога не взима повече от ~40 % от ширината.
        val narrowTall = bookWidgetLook(SizeF(180f, 240f))
        assertTrue(narrowTall.coverWidthDp <= 180f * 0.4f + 0.01f, "$narrowTall")
        // Изгледът: корицата е с размера за плочката (смалена от общия битмап), заглавието — по-едро.
        val density = app.resources.displayMetrics.density
        val v = layOut(BookWidgetViews.build(app, BookWidgetState(BookPick(42, "Под игото", "Иван Вазов")), SizeF(250f, 200f)), 260, 210)
        val cover = v.findViewById<View>(R.id.widget_book_cover)
        assertEquals(tall.coverHeightDp * density, cover.height.toFloat(), 2f)
        assertEquals(tall.titleSp * app.resources.configuration.fontScale * density, v.findViewById<TextView>(R.id.widget_book_title).textSize, 1f)
    }

    private fun options(minW: Int = 0, minH: Int = 0, maxW: Int = 0, maxH: Int = 0, sizes: List<SizeF>? = null) = Bundle().apply {
        putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, minW)
        putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, minH)
        putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, maxW)
        putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, maxH)
        if (sizes != null) putParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES, ArrayList(sizes))
    }

    /** Изгледът е за точните размери на плочката; готовите са след тях (и само те — докато точните не са съобщени). */
    @Test fun sizesAreTheExactOnesFirst() {
        val portrait = SizeF(347.4f, 131.8f)
        val landscape = SizeF(520f, 104f)
        val ready = WidgetViews.Sizes
        assertEquals(listOf(portrait, landscape) + ready, sizesOf(options(sizes = listOf(portrait, landscape)), ready, WidgetViews.WideSize))
        assertEquals(ready, sizesOf(null, ready, WidgetViews.WideSize))
        assertEquals(ready, sizesOf(options(sizes = emptyList()), ready, WidgetViews.WideSize))
        // По-стар начален екран на Android 12+ съобщава само най-малкия и най-големия.
        assertEquals(listOf(SizeF(520f, 104f), SizeF(347f, 131f)) + ready, sizesOf(options(347, 104, 520, 131, emptyList()), ready, WidgetViews.WideSize))
        // RemoteViews приема до 16 — сгъваем телефон с много размери не бива да оставя уиджета без изглед.
        val many = (1..20).map { SizeF(200f + it, 120f) }
        assertEquals(16, sizesOf(options(sizes = many), ready, WidgetViews.WideSize).size)
        assertNotNull(WidgetViews.forWidget(app, signedInState(), options(sizes = many)))
        assertNotNull(BookWidgetViews.forWidget(app, BookWidgetState(null), options(sizes = many)))
    }

    /** До Android 12 — един изглед за легнал и един за изправен телефон; без размер — широкият. */
    @Config(sdk = [30])
    @Test fun sizesBeforeAndroid12AreTheTwoOrientations() {
        assertEquals(listOf(SizeF(520f, 104f), SizeF(347f, 131f)), sizesOf(options(347, 104, 520, 131), WidgetViews.Sizes, WidgetViews.WideSize))
        assertEquals(listOf(SizeF(347f, 131f)), sizesOf(options(347, 131, 347, 131), WidgetViews.Sizes, WidgetViews.WideSize))
        assertEquals(listOf(WidgetViews.WideSize), sizesOf(null, WidgetViews.Sizes, WidgetViews.WideSize))
        assertEquals(listOf(SizeF(520f, 104f), WidgetViews.WideSize), sizesOf(options(0, 104, 520, 0), WidgetViews.Sizes, WidgetViews.WideSize))
        val v = apply(WidgetViews.forWidget(app, signedInState(), options(347, 104, 520, 131)))
        assertEquals("Читалище Яворец", v.text(R.id.widget_title))
    }

    @Test fun receiverRefreshesAndSignOutClearsLoans() = runBlocking<Unit> {
        val backend = TestBackend().start().also { backend = it }
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        app.container = backend.container(app, FixedClock(Instant.parse("2026-10-17T10:00:00Z")))
        val manager = AppWidgetManager.getInstance(app)
        val id = 7
        shadowOf(manager).bindAppWidgetId(id, ComponentName(app, ChitalishteWidgetReceiver::class.java))
        assertTrue(WidgetUpdater.hasInstances(app))

        // Ново копие: без вход и без събития (сайтът не отговаря) — не „Няма предстоящи събития“.
        ChitalishteWidgetReceiver().onUpdate(app, manager, intArrayOf(id))
        WidgetUpdater.awaitIdle()
        val empty = shadowOf(manager).getViewFor(id).texts()
        assertTrue(empty.none { "Няма предстоящи" in it }, empty.toString())
        backend.json("/javora/index.json", INDEX)
        assertIs<Outcome.Success<*>>(app.container.eventsRepository.events(force = true))
        WidgetUpdater.refresh(app)
        assertTrue("Литературна вечер" in shadowOf(manager).getViewFor(id).texts())

        assertIs<Outcome.Success<Unit>>(app.container.authRepository.login("0042", "1234".toCharArray(), remember = false))
        backend.loans(
            """{"loanId":"L1","inv":7,"title":"Под игото","author":"Иван Вазов","dateOut":"2026-10-01","dateDue":"2026-10-20"}""",
        )
        assertIs<Outcome.Success<*>>(app.container.libraryRepository.loans(force = true))
        WidgetUpdater.refresh(app)
        val signedIn = shadowOf(manager).getViewFor(id).texts()
        assertTrue("след 3 дни" in signedIn, signedIn.toString())
        assertTrue(signedIn.none { "Под игото" in it || "Вазов" in it })

        app.container.authRepository.logout()
        WidgetUpdater.refresh(app)
        val signedOut = shadowOf(manager).getViewFor(id).texts()
        assertTrue(signedOut.none { "след" in it }, signedOut.toString())
        assertTrue("Литературна вечер" in signedOut)
    }

    private val clock = FixedClock(Instant.parse("2026-10-17T10:00:00Z"))

    /** Влязъл читател със заемания в кеша и копие на уиджета (още непоказано). */
    private suspend fun signedInWidget(cipher: FlakyKeystoreCipher? = null): Int {
        val backend = TestBackend().start().also { backend = it }
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        backend.loans(
            """{"loanId":"L1","inv":7,"title":"Под игото","author":"Иван Вазов","dateOut":"2026-10-01","dateDue":"2026-10-20"}""",
        )
        app.container = if (cipher != null) backend.container(app, clock, cipher) else backend.container(app, clock)
        assertIs<Outcome.Success<Unit>>(app.container.authRepository.login("0042", "1234".toCharArray(), remember = cipher != null))
        assertIs<Outcome.Success<*>>(app.container.libraryRepository.loans(force = true))
        val id = 7
        shadowOf(AppWidgetManager.getInstance(app)).bindAppWidgetId(id, ComponentName(app, ChitalishteWidgetReceiver::class.java))
        return id
    }

    private fun shown(id: Int) = shadowOf(AppWidgetManager.getInstance(app)).getViewFor(id).texts()

    /** Друг размер на системния шрифт — кое се събира в плочката, се преценява пак (процесът още живее или при отваряне). */
    @Test fun textSizeChangeRefreshesTheWidgets() = runBlocking<Unit> {
        val id = signedInWidget()
        val manager = AppWidgetManager.getInstance(app)
        val book = 8
        shadowOf(manager).bindAppWidgetId(book, ComponentName(app, BookOfTheDayWidgetReceiver::class.java))
        // Всяко опресняване прави нов изглед — по него се познава.
        shadowOf(manager).setAlwaysRecreateViewsDuringUpdate(true)
        WidgetUpdater.refresh(app)
        val before = listOf(id, book).map { shadowOf(manager).getViewFor(it) }
        WidgetUpdater.refreshForLanguage(app)
        assertEquals(before, listOf(id, book).map { shadowOf(manager).getViewFor(it) })
        try {
            RuntimeEnvironment.setFontScale(1.5f)
            WidgetUpdater.refreshForLanguage(app)
            val after = listOf(id, book).map { shadowOf(manager).getViewFor(it) }
            assertTrue(after[0] !== before[0] && after[1] !== before[1])
            // Веднъж за новия размер.
            WidgetUpdater.refreshForLanguage(app)
            assertEquals(after, listOf(id, book).map { shadowOf(manager).getViewFor(it) })
        } finally {
            RuntimeEnvironment.setFontScale(1f)
        }
    }

    /** „Искай отключване за личните екрани“ — броят и сроковете ги няма и на началния екран; сменя се сам. */
    @Test fun requiredUnlockHidesTheDueDates() = runBlocking<Unit> {
        val id = signedInWidget()
        val settings = app.container.settings
        settings.setRequireUnlock(false)
        WidgetUpdater.refresh(app)
        assertTrue("след 3 дни" in shown(id), shown(id).toString())
        val watch = launch(Dispatchers.Default) { WidgetUpdater.watchCards(app, app.container) }
        try {
            // Наблюдението е тръгнало (първото състояние се пропуска).
            delay(500)
            settings.setRequireUnlock(true)
            withTimeout(10_000) { while (shown(id).any { "след" in it || "20.10" in it || "книг" in it }) delay(50) }
            WidgetUpdater.refresh(app)
            val locked = shown(id)
            assertTrue(locked.none { "след" in it || "20.10" in it || "книг" in it || "Вход" in it }, locked.toString())
            // И новото копие (обновено приложение, рестарт) — без тях.
            ChitalishteWidgetReceiver().onUpdate(app, AppWidgetManager.getInstance(app), intArrayOf(id))
            WidgetUpdater.awaitIdle()
            assertTrue(shown(id).none { "след" in it || "книг" in it }, shown(id).toString())
            settings.setRequireUnlock(false)
            withTimeout(10_000) { while ("след 3 дни" !in shown(id)) delay(50) }
        } finally {
            settings.setRequireUnlock(false)
            watch.cancelAndJoin()
        }
    }

    @Test fun unreadableSessionKeepsShownLoans() = runBlocking<Unit> {
        val cipher = FlakyKeystoreCipher(broken = false)
        val id = signedInWidget(cipher)
        WidgetUpdater.refresh(app)
        assertTrue("след 3 дни" in shown(id))

        // Нов процес: запазената сесия временно не се чете (Keystore) — това не е изход.
        cipher.broken = true
        app.container = backend!!.container(app, clock, cipher)
        WidgetUpdater.refresh(app)
        WidgetUpdater.awaitIdle()
        assertIs<AuthState.Unavailable>(app.container.authRepository.state.value)
        assertTrue("след 3 дни" in shown(id), shown(id).toString())

        // Ново копие (няма какво да се запази): известното, без заемания — и не „Няма предстоящи събития“.
        ChitalishteWidgetReceiver().onUpdate(app, AppWidgetManager.getInstance(app), intArrayOf(id))
        WidgetUpdater.awaitIdle()
        val fresh = shown(id)
        assertTrue(fresh.none { "след" in it || "Няма предстоящи" in it }, fresh.toString())
    }

    @Test fun slowEventsDoNotHideLoans() = runBlocking<Unit> {
        val id = signedInWidget()
        // Събитията ги няма в кеша, а сайтът отговаря бавно — теглят се във фон.
        backend!!.routes["/javora/index.json"] = { MockResponse().setBody(INDEX).setBodyDelay(3, TimeUnit.SECONDS) }
        val started = System.nanoTime()
        WidgetUpdater.update(app, intArrayOf(id), fallback = true)
        assertTrue(System.nanoTime() - started < TimeUnit.SECONDS.toNanos(3))
        val first = shown(id)
        assertTrue("след 3 дни" in first, first.toString())
        assertTrue(first.none { "Няма предстоящи" in it }, first.toString())

        // Изтеглени във фон — веднъж (опресняването след тях не тегли отново); сроковете остават.
        WidgetUpdater.awaitIdle()
        assertEquals(listOf("Литературна вечер"), app.container.eventsRepository.cachedRolled()?.data?.map { it.title })
        assertEquals(1, backend!!.count("/javora/index.json"))
        assertTrue("след 3 дни" in shown(id), shown(id).toString())
    }

    /** Android 8–12: езикът на приложението е в SharedPreferences (AppLanguage). */
    private fun storeAppLanguage(tag: String) {
        app.getSharedPreferences("app_language", Context.MODE_PRIVATE).edit().putString("tag", tag).commit()
    }

    @Config(sdk = [30])
    @Test fun appLanguageAppliesToLabelsAndData() {
        storeAppLanguage("en")
        val defaults = LocaleList.getDefault()
        val text = AppLanguage.localized(app)
        // Без странични ефекти за процеса (за разлика от AppLanguage.wrap).
        assertEquals(defaults, LocaleList.getDefault())
        val loans = listOf(loan("a", "2026-10-20"), loan("b", "2026-10-20"), loan("c", "2026-10-10"))
        val events = listOf(Event(id = "e1", title = "Literary evening", date = "2026-10-18", time = "18:00", sourceUrl = "https://x/events"))
        val state = widgetState(text, events, loans, today)
        assertEquals("3 books to return", state.loansTotal)
        assertEquals(listOf("overdue", "in 3 days"), state.groups.map { it.countdown })
        assertEquals("20 Oct · 2 books", state.groups[1].short)
        val texts = apply(WidgetViews.build(text, state, tile)).texts()
        listOf("Chitalishte Yavorets", "Scan", "Next event", "18 October 2026, 18:00", "in 3 days").forEach {
            assertTrue(it in texts, texts.toString())
        }
        assertTrue(texts.none { t -> t.any { it in 'а'..'я' } }, texts.toString())
    }

    @Config(sdk = [30])
    @Test fun languageChangeRefreshesWidget() = runBlocking<Unit> {
        val id = signedInWidget()
        backend!!.json("/javora/index.json", INDEX)
        WidgetUpdater.refresh(app)
        WidgetUpdater.awaitIdle()
        assertTrue("след 3 дни" in shown(id))

        // Същият език — нищо; сменен в настройките — уиджетът се опреснява на новия.
        WidgetUpdater.refreshIfLanguageChanged(app)
        WidgetUpdater.awaitIdle()
        assertTrue("след 3 дни" in shown(id))
        storeAppLanguage("en")
        WidgetUpdater.refreshIfLanguageChanged(app)
        WidgetUpdater.awaitIdle()
        val english = shown(id)
        assertTrue("in 3 days" in english, english.toString())
        assertTrue("1 book to return" in english && "Scan" in english, english.toString())
    }

    /**
     * Android 13+: езикът е сменен от системните настройки на приложението (или на телефона)
     * при затворено приложение — процесът е с новия език, а системата праща само
     * ACTION_LOCALE_CHANGED. Приемникът на уиджета го слуша (манифестът) и го опреснява.
     */
    @Config(sdk = [34])
    @Test fun localeChangedBroadcastRefreshesWidget() = runBlocking<Unit> {
        val locale = Intent(Intent.ACTION_LOCALE_CHANGED).setPackage(app.packageName)
        val receivers = app.packageManager.queryBroadcastReceivers(locale, 0).map { it.activityInfo.name }
        assertTrue(ChitalishteWidgetReceiver::class.java.name in receivers, receivers.toString())

        val id = signedInWidget()
        backend!!.json("/javora/index.json", INDEX)
        WidgetUpdater.refresh(app)
        WidgetUpdater.awaitIdle()
        assertTrue("след 3 дни" in shown(id))

        // Същият език (напр. сменен е само езикът на телефона, а приложението е на своя) — нищо.
        ChitalishteWidgetReceiver().onReceive(app, locale)
        WidgetUpdater.awaitIdle()
        assertTrue("след 3 дни" in shown(id))

        RuntimeEnvironment.setQualifiers("+en")
        ChitalishteWidgetReceiver().onReceive(app, locale)
        WidgetUpdater.awaitIdle()
        val english = shown(id)
        assertTrue("in 3 days" in english, english.toString())
        assertTrue(english.none { t -> t.any { it in 'а'..'я' } }, english.toString())
    }

    /** Сверен часовник / нова часова зона: приемникът ги слуша, за да смята надписа наново. */
    @Test fun clockAndTimeZoneChangesReachTheWidgetReceiver() {
        for (action in listOf(Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED)) {
            val receivers = app.packageManager.queryBroadcastReceivers(Intent(action).setPackage(app.packageName), 0)
                .map { it.activityInfo.name }
            assertTrue(ChitalishteWidgetReceiver::class.java.name in receivers, "$action: $receivers")
        }
    }

    @Test fun previewIsPublishedOncePerVersionWithSampleTexts() {
        val manager = AppWidgetManager.getInstance(app)
        val provider = ComponentName(app, ChitalishteWidgetReceiver::class.java)
        assertTrue(WidgetUpdater.publishPreview(app))
        // Вече публикуван за тази версия и език — не отново.
        assertFalse(WidgetUpdater.publishPreview(app))
        val preview = manager.getWidgetPreview(provider, Process.myUserHandle(), AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN)
        val texts = apply(assertNotNull(preview)).texts()
        listOf(
            R.string.widget_preview_books, R.string.widget_preview_due, R.string.widget_preview_date,
            R.string.widget_preview_event, R.string.widget_preview_event_date, R.string.shortcut_scan,
        ).forEach { assertTrue(app.getString(it) in texts, texts.toString()) }
    }

    @Test fun previewPolicyRetriesFailuresAfterADay() {
        val day = 24 * 60 * 60 * 1000L
        assertTrue(WidgetUpdater.shouldPublishPreview("2:bg", null, 0, 10 * day))
        assertFalse(WidgetUpdater.shouldPublishPreview("2:bg", "2:bg", 0, 10 * day))
        // Неуспешен опит преди час — не; след ден — да; нова версия — пак само след ден от опита.
        assertFalse(WidgetUpdater.shouldPublishPreview("2:bg", "1:bg", 10 * day - 3_600_000, 10 * day))
        assertTrue(WidgetUpdater.shouldPublishPreview("2:bg", "1:bg", 9 * day, 10 * day))
        assertTrue(WidgetUpdater.shouldPublishPreview("2:en", "2:bg", 0, 10 * day))
    }

    // Фирмени цветове, динамични при настройка, заключен екран, „Книга на деня“, добавяне.

    @Config(sdk = [30])
    @Test fun brandColoursOnOldAndroid() = brandColours()

    @Config(sdk = [34])
    @Test fun brandColoursOnAndroid12PlusToo() = brandColours()

    private fun brandColours() {
        // Фирмената палитра е по подразбиране на всички версии: златотъмно заглавие, бордо дата на събитието.
        assertEquals(Color.parseColor("#785A10"), app.getColor(R.color.widget_title))
        assertEquals(Color.parseColor("#F5F0E8"), app.getColor(R.color.widget_bg))
        val v = apply(WidgetViews.build(app, signedInState(), WidgetViews.FullWideSize))
        assertEquals(app.getColor(R.color.widget_title), v.findViewById<TextView>(R.id.widget_title).currentTextColor)
        assertEquals(app.getColor(R.color.widget_event_date), v.findViewById<TextView>(R.id.widget_event_date).currentTextColor)
        assertEquals(app.getColor(R.color.widget_button_text), v.findViewById<TextView>(R.id.widget_scan).currentTextColor)
    }

    @Config(sdk = [34])
    @Test fun dynamicColoursOnlyWhenTheSettingIsOn() {
        val brand = apply(WidgetViews.build(app, signedInState(), WidgetViews.FullWideSize))
        val dynamic = apply(WidgetViews.build(app, signedInState().copy(dynamic = true), WidgetViews.FullWideSize))
        assertEquals(app.getColor(R.color.widget_title), brand.findViewById<TextView>(R.id.widget_title).currentTextColor)
        assertEquals(app.getColor(R.color.widget_dyn_title), dynamic.findViewById<TextView>(R.id.widget_title).currentTextColor)
        assertTrue(app.getColor(R.color.widget_dyn_title) != app.getColor(R.color.widget_title))
        // Изключването връща фирмените и върху вече показан изглед (reapply) — цветът се задава винаги.
        val reapplied = apply(WidgetViews.build(app, signedInState().copy(dynamic = true), WidgetViews.FullWideSize))
        WidgetViews.build(app, signedInState(), WidgetViews.FullWideSize).reapply(app, reapplied)
        assertEquals(app.getColor(R.color.widget_title), reapplied.findViewById<TextView>(R.id.widget_title).currentTextColor)
    }

    private fun keyguardOptions() = Bundle().apply {
        putInt(AppWidgetManager.OPTION_APPWIDGET_HOST_CATEGORY, AppWidgetProviderInfo.WIDGET_CATEGORY_KEYGUARD)
    }

    /** Главният уиджет (заемания) е само за началния екран; на заключения — само публичната „Книга на деня“. */
    @Test fun onlyTheBookOfTheDayWidgetMayBeOnTheLockScreen() {
        fun category(file: String) = Regex("""android:widgetCategory="([^"]*)"""")
            .find(java.io.File("src/main/res/xml/$file").readText())!!.groupValues[1]
        assertEquals("home_screen", category("widget_info.xml"))
        assertEquals("home_screen|keyguard", category("widget_book_info.xml"))
    }

    /** Предпазният клон: ако домакинът все пак съобщи keyguard, няма данни за заемания. */
    @Config(sdk = [30])
    @Test fun lockScreenShowsOnlyTheNextEvent() {
        val home = apply(WidgetViews.forWidget(app, signedInState(), Bundle()))
        assertTrue(home.visible(R.id.widget_loans))
        val locked = apply(WidgetViews.forWidget(app, signedInState(), keyguardOptions()))
        // Без брой книги и срокове (и без изход към „Моите заемания“); следващото събитие остава.
        assertFalse(locked.visible(R.id.widget_loans))
        val texts = locked.texts()
        assertTrue(texts.none { "връщане" in it || "след" in it || "просрочена" in it || "книг" in it }, texts.toString())
        assertTrue("Литературна вечер" in texts, texts.toString())
        assertTrue(WidgetViews.isKeyguard(keyguardOptions()))
        assertFalse(WidgetViews.isKeyguard(Bundle()))
        assertFalse(WidgetViews.isKeyguard(null))
        assertFalse(signedInState().withoutLoans().hasLoans)
    }

    @Config(sdk = [34])
    @Test fun lockScreenViewsOnAndroid12PlusHaveNoLoansInAnySize() {
        assertNotNull(WidgetViews.forWidget(app, signedInState(), keyguardOptions()))
        for (size in listOf(WidgetViews.SmallSize, WidgetViews.FullWideSize, WidgetViews.FullWideTallSize)) {
            val v = apply(WidgetViews.build(app, signedInState().withoutLoans(), size))
            assertTrue(v.texts().none { "връщане" in it || "след" in it }, v.texts().toString())
        }
    }

    @Test fun bookWidgetShowsCoverTitleAndAuthorAndOpensTheBook() {
        val v = apply(BookWidgetViews.build(app, BookWidgetState(BookPick(42, "Тютюн", "Димитър Димов", udcSection = 8))))
        assertEquals("Книга на деня", v.text(R.id.widget_title))
        assertEquals("Тютюн", v.text(R.id.widget_book_title))
        assertEquals("Димитър Димов", v.text(R.id.widget_book_author))
        assertTrue(v.visible(R.id.widget_book_cover))
        assertFalse(v.visible(R.id.widget_book_empty))
        assertLink("book-of-the-day/42", v.click(android.R.id.background))
    }

    @Test fun bookWidgetToleratesSparseRecords() {
        // Оскъден запис: само заглавие, без автор и раздел — редът на автора се скрива, корицата пак се рисува.
        val v = apply(BookWidgetViews.build(app, BookWidgetState(BookPick(7, "Без автор", ""))))
        assertEquals("Без автор", v.text(R.id.widget_book_title))
        assertFalse(v.visible(R.id.widget_book_author))
        assertTrue(v.visible(R.id.widget_book_cover))
    }

    @Test fun bookWidgetWithoutCatalogueIsFriendly() {
        val v = apply(BookWidgetViews.build(app, BookWidgetState(null)))
        assertTrue(v.visible(R.id.widget_book_empty))
        assertEquals(app.getString(R.string.widget_book_empty), v.text(R.id.widget_book_empty))
        assertFalse(v.visible(R.id.widget_book_cover))
        assertFalse(v.visible(R.id.widget_book_title))
        assertLink("catalog", v.click(android.R.id.background))
    }

    @Test fun generatedCoverIsARoundedBitmapWithTheAuthorColour() {
        val yavorets = org.chyavorec.app.ui.theme.ThemePalette.YAVORETS
        val bmp = BookWidgetCover.render(app, BookPick(1, "Под игото", "Иван Вазов"), 186, yavorets, dark = false)
        assertEquals(186, bmp.width)
        assertEquals((186 * BookWidgetCover.RATIO).roundToInt(), bmp.height)
        // Ъглите са изрязани (прозрачни), средата е непрозрачна.
        assertEquals(0, Color.alpha(bmp.getPixel(0, 0)))
        assertEquals(255, Color.alpha(bmp.getPixel(bmp.width / 2, bmp.height / 2)))
        // Един автор — един фон (стабилен), независимо от заглавието.
        val same = BookWidgetCover.render(app, BookPick(3, "Чичовци", "Иван Вазов"), 186, yavorets, dark = false)
        assertEquals(bmp.getPixel(150, 6), same.getPixel(150, 6))
    }

    @Test fun bookOfTheDayComesFromTheCachedCatalogueAndStaysForTheDay() = runBlocking<Unit> {
        val backend = TestBackend().start().also { backend = it }
        TestBackend.allowNotificationsAndNetwork(app)
        backend.json("/katalog.json", TestResources.text("katalog-sample.json"))
        app.container = backend.container(app, clock)
        val manager = AppWidgetManager.getInstance(app)
        val id = 9
        shadowOf(manager).bindAppWidgetId(id, ComponentName(app, BookOfTheDayWidgetReceiver::class.java))
        assertTrue(WidgetUpdater.hasInstances(app))

        // Каталогът още не е в кеша — приятелска бележка (не празно място).
        WidgetUpdater.updateBooks(app, intArrayOf(id), fallback = true)
        assertTrue(app.getString(R.string.widget_book_empty) in shadowOf(manager).getViewFor(id).texts())

        assertIs<Outcome.Success<*>>(app.container.catalogRepository.searcher(force = true))
        WidgetUpdater.updateBooks(app, intArrayOf(id), fallback = false)
        val first = shadowOf(manager).getViewFor(id)
        val title = first.findViewById<TextView>(R.id.widget_book_title).text.toString()
        assertTrue(title.isNotBlank())
        assertTrue(first.findViewById<View>(R.id.widget_book_cover).visibility == View.VISIBLE)
        // Същият ден — същата книга (изборът се помни, не зависи от наличността).
        WidgetUpdater.updateBooks(app, intArrayOf(id), fallback = false)
        assertEquals(title, shadowOf(manager).getViewFor(id).findViewById<TextView>(R.id.widget_book_title).text.toString())
        assertTrue(app.getString(R.string.widget_book_empty) !in shadowOf(manager).getViewFor(id).texts())
        WidgetUpdater.awaitIdle()
    }

    @Config(sdk = [34])
    @Test fun addingWidgetRequestAgreesWithSupport() {
        assertEquals(WidgetPinning.supported(app), WidgetPinning.request(app, WidgetKind.BOOK))
    }

    @Config(sdk = [35])
    @Test fun generatedPreviewIsPublishedForBothWidgets() {
        assertTrue(WidgetUpdater.publishPreview(app))
        // Примерната книга на прегледа („Книга на деня“) — със заглавие, автор и корица.
        val v = apply(BookWidgetViews.build(app, previewBookState(app)))
        assertEquals(app.getString(R.string.widget_book_preview_title), v.text(R.id.widget_book_title))
        assertEquals(app.getString(R.string.widget_book_preview_author), v.text(R.id.widget_book_author))
        assertTrue(v.visible(R.id.widget_book_cover))
    }

    // Снимки за визуален преглед (не сравняват пиксели).

    /** Най-тясната ширина с цялото име (345 dp) — „Каталог“ с полетата си. */
    @Test fun shotWideLight() = shot("90-widget-wide", WidgetViews.build(app, signedInState(), WidgetViews.FullWideTallSize), 345, 180)

    /** 4 клетки на по-тесен телефон (330 dp): краткото име до бутоните. */
    @Test fun shotWideShort() = shot("90-widget-wide-330", WidgetViews.build(app, signedInState(), SizeF(330f, 180f)), 330, 180)

    @Config(qualifiers = "+night")
    @Test fun shotWideDark() = shot("91-widget-wide-dark", WidgetViews.build(app, signedInState(), WidgetViews.FullWideSize), 380, 140)

    @Test fun shotSmall() = shot("92-widget-small", WidgetViews.build(app, signedInState(), WidgetViews.SmallSize), 160, 150)

    @Test fun shotSignedOut() = shot("93-widget-wide-signed-out", WidgetViews.build(app, signedOutState(), WidgetViews.FullWideTallSize), 380, 180)

    /** 3×2: до бутоните — само емблемата. */
    @Test fun shotNarrow() = shot("94-widget-narrow", WidgetViews.build(app, signedInState(), WidgetViews.WideSize), 270, 140)

    @Test fun shotSmallTallSignedOut() = shot("95-widget-small-tall", WidgetViews.build(app, signedOutState(), WidgetViews.SmallTallSize), 160, 200)

    @Test fun shotBook() = shot("97-widget-book", BookWidgetViews.build(app, BookWidgetState(BookPick(42, "Под игото", "Иван Вазов", udcSection = 8))), 200, 110)

    /** Истински 3×2 на телефон (~260 × 200 dp): корицата и заглавието растат с плочката. */
    @Test fun shotBookLarge() = shot(
        "97-widget-book-3x2",
        BookWidgetViews.build(app, BookWidgetState(BookPick(42, "Под игото", "Иван Вазов", udcSection = 8)), SizeF(250f, 200f)), 260, 200,
    )

    /** 4×2 с цялото име (най-тясната ширина за него, 345 dp) и най-дългия кратък надпис. */
    @Test fun shotSignedOutReopensToday() = shot(
        "93-widget-wide-signed-out-345",
        WidgetViews.build(app, signedOutState().copy(open = WidgetOpen("Затворено · утре 08:00", R.drawable.widget_dot_closed)), WidgetViews.FullWideSize), 345, 140,
    )

    @Config(qualifiers = "+night")
    @Test fun shotSignedOutDark() = shot("93-widget-wide-signed-out-dark", WidgetViews.build(app, signedOutState(), WidgetViews.FullWideSize), 380, 140)

    @Config(qualifiers = "+night")
    @Test fun shotBookDark() = shot("97-widget-book-dark", BookWidgetViews.build(app, BookWidgetState(BookPick(42, "Тютюн", "Димитър Димов", udcSection = 8))), 200, 110)

    /** Оскъден запис (само дълго заглавие, без автор). */
    @Test fun shotBookSparse() = shot("97-widget-book-sparse", BookWidgetViews.build(app, BookWidgetState(BookPick(7, "Енциклопедия на българските народни обичаи и празници", ""))), 200, 110)

    /** Каталогът още не е зареден — приятелска бележка. */
    @Test fun shotBookEmpty() = shot("97-widget-book-empty", BookWidgetViews.build(app, BookWidgetState(null)), 200, 110)

    /** Динамичните цветове от тапета (Android 12+, при включена настройка) — за сравнение с фирмените горе. */
    @Config(sdk = [34])
    @Test fun shotWideDynamic() = shot("97-widget-wide-dynamic", WidgetViews.build(app, signedInState().copy(dynamic = true), WidgetViews.FullWideSize), 380, 140)

    /** Предпазният клон за заключен екран: само следващото събитие. */
    @Config(sdk = [30])
    @Test fun shotLockScreen() = shot("97-widget-lockscreen", WidgetViews.forWidget(app, signedInState(), keyguardOptions()), 360, 140)

    /** Изгледът [wDp]×[hDp] върху „тапет“, с поле около уиджета. */
    private fun shot(name: String, views: RemoteViews, wDp: Int, hDp: Int) {
        val density = app.resources.displayMetrics.density
        val w = (wDp * density).roundToInt()
        val h = (hDp * density).roundToInt()
        val pad = (16 * density).roundToInt()
        val v = apply(views)
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, w, h)
        val bmp = Bitmap.createBitmap(w + 2 * pad, h + 2 * pad, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(0x5F, 0x76, 0x8A))
        canvas.translate(pad.toFloat(), pad.toFloat())
        v.draw(canvas)
        val outDir = File("build/reports/screenshots").apply { mkdirs() }
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        /** index.json на сайта с едно годишно събитие (18 октомври). */
        const val INDEX = """{"generated":"2026-10-01","docs":[{"id":"event-1","type":"event","title":"Литературна вечер","url":"/events","day":"18","monthNum":"10"}]}"""
    }
}
