package org.chyavorec.app.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.FlakyKeystoreCipher
import org.chyavorec.app.R
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.app.tile.CardTile
import org.chyavorec.app.tile.MemberCardTile
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.navigation.LaunchIntents
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.AuthState
import org.chyavorec.data.repository.SelfCardSave
import org.chyavorec.domain.model.DueStatus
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
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Уиджетът „Моята карта“: надписите за срока (1 ден / 2 дни, днес, просрочено), състоянията
 * (читател, член, и двете, запазена карта, никой), докосванията към съществуващите екрани, без
 * код, номер, име и заглавие; изходът, полунощ, заключването на личните екрани; текстът се събира
 * във всеки размер и при шрифт 2,0. Снимките (w38-card-widget-*) — в app/build/reports/screenshots/.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-xhdpi")
class MyCardWidgetTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val today = LocalDate.parse("2026-12-22")
    private val clock = FixedClock(Instant.parse("2026-12-22T10:00:00Z"))
    private val density get() = app.resources.displayMetrics.density
    private var backend: TestBackend? = null

    @After fun tearDown() {
        runBlocking {
            WidgetUpdater.awaitIdle()
            if (backend != null) app.container.settings.setRequireUnlock(false)
        }
        listOf(CardTile.CARD_FILE, CardTile.SESSION_FILE, MemberCardTile.SESSION_FILE).forEach { File(app.noBackupFilesDir, it).delete() }
        backend?.shutdown()
    }

    private fun loan(due: String?) = Loan(loanId = "L$due", inv = 7, title = "Под игото", author = "Иван Вазов", dueOn = due)

    private fun line(vararg due: String?, context: Context = app): CardLine =
        assertNotNull(libraryLine(context, LibraryCard.Loans(due.map(::loan)), today))

    // Надписите.

    @Test fun nearestDueDateWithDaysLeft() {
        val six = line("2027-01-10", "2026-12-28", null)
        assertEquals("Връщане до 28 декември · остават 6 дни", six.full)
        assertEquals("До 28 декември · остават 6 дни", six.compact)
        assertEquals("до 28.12 · 6 дни", six.short)
        assertEquals("до 28.12", six.tiny)
        assertEquals(DueStatus.PLENTY_OF_TIME, six.status)
        // Един ден — единствено число.
        assertEquals("Връщане до 23 декември · остава 1 ден", line("2026-12-23").full)
        assertEquals("до 23.12 · 1 ден", line("2026-12-23").short)
        assertEquals("Връщане до 24 декември · остават 2 дни", line("2026-12-24").full)
        assertEquals(DueStatus.DUE_SOON, line("2026-12-24").status)
        assertEquals("Връщане до 12 януари · остават 21 дни", line("2027-01-12").full)
    }

    @Test fun dueTodayAndOverdue() {
        val now = line("2026-12-22")
        assertEquals("Срокът за връщане е днес · 22 декември", now.full)
        assertEquals("днес", now.tiny)
        assertEquals("Срокът изтече на 21 декември · преди 1 ден", line("2026-12-21").full)
        // Най-отдавна просрочената е най-близкият срок.
        val week = line("2026-12-28", "2026-12-15", "2026-12-20")
        assertEquals("Срокът изтече на 15 декември · преди 7 дни", week.full)
        assertEquals("Просрочено · 7 дни", week.compact)
        assertEquals("изтекъл", week.tiny)
        assertEquals(DueStatus.OVERDUE, week.status)
    }

    @Test fun statesWithoutADate() {
        assertEquals("Няма заети книги", line().full)
        assertNull(line().tiny)
        assertEquals("Заетите книги са без срок", line(null).full)
        assertNull(libraryLine(app, LibraryCard.None, today))
        assertEquals("Запазена на телефона", libraryLine(app, LibraryCard.Saved, today)?.full)
        assertEquals("Сроковете още не са заредени", libraryLine(app, LibraryCard.Unknown, today)?.full)
        assertEquals("Сроковете се виждат след отключване", libraryLine(app, LibraryCard.Locked, today)?.full)
    }

    @Test fun englishWording() {
        val en = app.createConfigurationContext(Configuration(app.resources.configuration).apply { setLocale(Locale.ENGLISH) })
        assertEquals("Return by 28 December · 6 days left", line("2026-12-28", context = en).full)
        assertEquals("Return by 23 December · 1 day left", line("2026-12-23", context = en).full)
        assertEquals("by 28 Dec · 6 days", line("2026-12-28", context = en).short)
        assertEquals("Was due 21 December · 1 day ago", line("2026-12-21", context = en).full)
        assertEquals("Due back today · 22 December", line("2026-12-22", context = en).full)
    }

    // Изгледът.

    private fun reader(vararg due: String? = arrayOf("2026-12-28")) = CardWidgetState(library = line(*due))
    private fun both(vararg due: String? = arrayOf("2026-12-28")) = reader(*due).copy(member = true)
    private val memberOnly = CardWidgetState(member = true)

    private val allStates: Map<String, CardWidgetState>
        get() = mapOf(
            "читател" to reader(), "утре" to reader("2026-12-23"), "днес" to reader("2026-12-22"), "просрочено" to reader("2026-09-15"),
            "без заети" to reader(*emptyArray<String?>()), "без срок" to reader(null as String?),
            "запазена" to CardWidgetState(libraryLine(app, LibraryCard.Saved, today)),
            "незаредени" to CardWidgetState(libraryLine(app, LibraryCard.Unknown, today)),
            "заключени" to CardWidgetState(libraryLine(app, LibraryCard.Locked, today)),
            "член" to memberOnly, "двете" to both("2027-09-28"), "двете, просрочено" to both("2026-09-15"),
            "двете, заключени" to CardWidgetState(libraryLine(app, LibraryCard.Locked, today), member = true),
            "никой" to CardWidgetState(),
        )

    private fun layOut(views: RemoteViews, wDp: Float, hDp: Float): View = layOut(views.apply(app, FrameLayout(app)), wDp, hDp)

    private fun layOut(v: View, wDp: Float, hDp: Float, each: (TextView) -> Unit = {}): View {
        val w = (wDp * density).roundToInt()
        val h = (hDp * density).roundToInt()
        v.all().filterIsInstance<TextView>().forEach(each)
        // Два пъти, както при истинския домакин: autoSize избира размера при първото подреждане.
        repeat(2) {
            v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
            v.layout(0, 0, w, h)
        }
        return v
    }

    private fun View.all(): List<View> = when {
        visibility != View.VISIBLE -> emptyList()
        this is ViewGroup -> listOf<View>(this) + (0 until childCount).flatMap { getChildAt(it).all() }
        else -> listOf(this)
    }

    private fun View.texts() = all().filterIsInstance<TextView>().map { it.text.toString().replace('\u00A0', ' ') }.filter { it.isNotEmpty() }
    private fun View.targets() = all().filter { it.isClickable }
    private fun View.descriptions() = targets().map { it.contentDescription.toString() }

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

    private fun build(state: CardWidgetState, wDp: Float, hDp: Float) = MyCardWidgetViews.build(app, state, MyCardWidgetViews.pick(SizeF(wDp, hDp)))

    private fun tap(v: View): Intent {
        assertTrue(v.performClick())
        return assertNotNull(shadowOf(app).nextStartedActivity)
    }

    private fun assertLink(expected: String, intent: Intent) {
        assertEquals(LaunchIntents.ACTION_OPEN_LINK, intent.action)
        assertEquals(LaunchIntents.OPEN_LINK_ALIAS, intent.component?.className)
        assertEquals(expected, intent.getStringExtra(Notifier.EXTRA_DEEP_LINK))
    }

    @Test fun oneTapOpensTheBarcodeOrTheQrCode() {
        for ((w, h) in listOf(160f to 90f, 160f to 190f, 340f to 90f, 340f to 180f)) {
            val library = layOut(build(reader(), w, h), w, h).targets().single()
            assertLink("my/card", tap(library))
            assertLink(DeepLinks.MEMBER_CARD, tap(layOut(build(memberOnly, w, h), w, h).targets().single()))
            // И двете — две отделни полета, първо читателската.
            val (first, second) = layOut(build(both(), w, h), w, h).targets()
            assertLink("my/card", tap(first))
            assertLink(DeepLinks.MEMBER_CARD, tap(second))
            assertLink("my", tap(layOut(build(CardWidgetState(), w, h), w, h).targets().single()))
        }
    }

    @Test fun pendingIntentsAreImmutableWithTheirOwnCodes() {
        layOut(build(both(), 340f, 90f), 340f, 90f)
        layOut(build(CardWidgetState(), 340f, 90f), 340f, 90f)
        for ((code, link) in listOf(903 to "my/card", 904 to DeepLinks.MEMBER_CARD, 905 to "my")) {
            val pending = PendingIntent.getActivity(app, code, LaunchIntents.openLink(app, link), PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
            assertTrue(shadowOf(assertNotNull(pending, "$code → $link")).isImmutable)
        }
    }

    @Test fun labelsFollowTheRoom() {
        // Две карти в ред 4×1: „Баркод“ и „QR код“, срокът — под първата.
        val row = layOut(build(both(), 340f, 90f), 340f, 90f)
        assertEquals(listOf("Баркод", "До 28 декември · остават 6 дни", "QR код", "Членска карта"), row.texts())
        // Две в 2×1: само имената и краткият срок.
        assertEquals(listOf("Баркод", "до 28.12", "QR код"), layOut(build(both(), 160f, 90f), 160f, 90f).texts())
        // И в по-нисък ред (60–78 dp на повечето телефони) срокът остава.
        assertEquals(listOf("Баркод", "до 28.12", "QR код"), layOut(build(both(), 160f, 70f), 160f, 70f).texts())
        assertEquals(listOf("Баркод", "до 28.12 · 6 дни"), layOut(build(reader(), 160f, 70f), 160f, 70f).texts())
        // Една в 4×1: името, хапчето и целият надпис; в 4×2 остатъкът е в етикет.
        assertEquals(listOf("Читателска карта", "Баркод", "Връщане до 28 декември · остават 6 дни"), layOut(build(reader(), 340f, 90f), 340f, 90f).texts())
        assertEquals(listOf("Читателска карта", "Баркод", "Връщане до 28 декември", "остават 6 дни"), layOut(build(reader(), 340f, 180f), 340f, 180f).texts())
        assertEquals(listOf("Членска карта", "QR код", app.getString(R.string.org_short)), layOut(build(memberOnly, 340f, 180f), 340f, 180f).texts())
        // За TalkBack — цялата карта наведнъж, и в най-малкия размер.
        assertEquals(
            listOf("Читателска карта. Връщане до 28 декември · остават 6 дни. Отваря баркода.", "Членска карта на читалището. Отваря QR кода."),
            layOut(build(both(), 110f, 40f), 110f, 40f).descriptions(),
        )
    }

    @Test fun faceFollowsSizeAndFontScale() {
        assertEquals(MyCardWidgetViews.Look.TILE, MyCardWidgetViews.look(70f, 90f, 1f))
        assertEquals(MyCardWidgetViews.Look.STRIP, MyCardWidgetViews.look(160f, 60f, 1f))
        assertEquals(MyCardWidgetViews.Look.FACE, MyCardWidgetViews.look(160f, 90f, 1f))
        assertEquals(MyCardWidgetViews.Look.LARGE, MyCardWidgetViews.look(300f, 130f, 1f))
        assertEquals(MyCardWidgetViews.Look.STRIP, MyCardWidgetViews.look(300f, 130f, 2f))
        assertEquals(MyCardWidgetViews.Look.TILE, MyCardWidgetViews.look(160f, 190f, 2f))
        assertTrue(MyCardWidgetViews.Sizes.size <= 16, "RemoteViews приема до 16 размера")
        assertEquals(SizeF(300f, 80f), MyCardWidgetViews.pick(SizeF(345f, 95f)))
        assertEquals(SizeF(140f, 80f), MyCardWidgetViews.pick(SizeF(165f, 100f)))
        assertEquals(MyCardWidgetViews.SmallestSize, MyCardWidgetViews.pick(SizeF(60f, 30f)))
    }

    /** Размерите, в които се проверява: най-малките за всеки избор и няколко истински. */
    private val rooms = MyCardWidgetViews.Sizes.map { it.width to it.height } + listOf(165f to 100f, 165f to 215f, 250f to 95f, 345f to 95f, 345f to 215f)

    /** Всеки текст се побира в мястото си — без „…“ и без отрязан ред; полетата за докосване са поне 48 dp. */
    private fun problems(): List<String> = rooms.flatMap { (w, h) ->
        allStates.flatMap { (name, state) ->
            val root = layOut(build(state, w, h), w, h)
            val clipped = root.all().filterIsInstance<TextView>().filter { it.text.isNotEmpty() }.mapNotNull { t ->
                val layout = t.layout ?: return@mapNotNull "„${t.text}“ без подредба"
                val (x, y) = t.offsetIn(root)
                val cut = (0 until layout.lineCount).any { layout.getEllipsisCount(it) > 0 }
                // Букви извън полето (2 px — заради заоблянето): по-висок текст от реда си се реже.
                val room = if (t.layoutParams.height > 0) h * density else (t.height - t.paddingTop - t.paddingBottom).toFloat()
                val tall = layout.height > room + 2
                val outside = x < 0 || y < -2 || x + t.width > root.width || y + t.height > root.height + 2
                if (cut || tall || outside) "„${t.text}“ (cut=$cut tall=$tall outside=$outside, ${t.textSize / density} dp, ${t.width / density}×${t.height / density})" else null
            }
            val small = if (h < 48f) emptyList() else root.targets().filter { it.width < 48 * density - 1 || it.height < 48 * density - 1 }
                .map { "поле ${it.width / density}×${it.height / density}" }
            (clipped + small).map { "$name $w×$h: $it" }
        }
    }

    @Test fun everythingFitsInEverySize() = assertEquals(emptyList(), problems())

    @Config(qualifiers = "en-xhdpi")
    @Test fun everythingFitsInEnglish() = assertEquals(emptyList(), problems())

    @Test fun everythingFitsWithLargeFont() {
        RuntimeEnvironment.setFontScale(1.3f)
        assertEquals(emptyList(), problems())
    }

    @Test fun everythingFitsWithTheLargestFont() {
        RuntimeEnvironment.setFontScale(2f)
        assertEquals(emptyList(), problems())
    }

    /** Началният екран не зарежда шрифта на приложението, а рисува със системния (по-широк) — и с него нито една дума или дата не се разделя. */
    private fun splitWords(): List<String> = rooms.flatMap { (w, h) ->
        allStates.flatMap { (name, state) ->
            val views = build(state, w, h).apply(app, FrameLayout(app))
            val root = layOut(views, w, h) { it.typeface = Typeface.DEFAULT }
            root.all().filterIsInstance<TextView>().filter { it.text.isNotEmpty() }.mapNotNull { t ->
                val layout = t.layout ?: return@mapNotNull null
                val split = (0 until layout.lineCount - 1).any { !t.text[layout.getLineEnd(it) - 1].isWhitespace() }
                if (split) "$name $w×$h: „${t.text}“ (${t.textSize / density} dp, ${t.width / density} dp)" else null
            }
        }
    }

    @Test fun noWordIsSplitWithTheSystemFont() = assertEquals(emptyList(), splitWords())

    @Config(qualifiers = "en-xhdpi")
    @Test fun noWordIsSplitWithTheSystemFontInEnglish() = assertEquals(emptyList(), splitWords())

    @Test fun keyguardShowsNoDates() {
        val options = Bundle().apply { putInt(AppWidgetManager.OPTION_APPWIDGET_HOST_CATEGORY, AppWidgetProviderInfo.WIDGET_CATEGORY_KEYGUARD) }
        val locked = MyCardWidgetViews.forWidget(app, both(), options).apply(app, FrameLayout(app))
        assertTrue(locked.descriptions().first().contains("след отключване"), locked.descriptions().toString())
        // Уиджетът и не се предлага за заключения екран.
        assertTrue("""android:widgetCategory="home_screen"""" in File("src/main/res/xml/widget_my_card_info.xml").readText())
    }

    /** Под Android 12 — отделни изгледи за изправен и хоризонтален екран по размера от опциите. */
    @Config(sdk = [30])
    @Test fun oldAndroidPicksByTheReportedSize() {
        val options = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 340)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 500)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 50)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 180)
        }
        assertTrue("остават 6 дни" in MyCardWidgetViews.forWidget(app, reader(), options).apply(app, FrameLayout(app)).texts())
        assertEquals(1, MyCardWidgetViews.forWidget(app, reader(), Bundle()).apply(app, FrameLayout(app)).targets().size)
    }

    /** Началният екран може да приложи новия изглед върху стария — картата не се повтаря. */
    @Test fun reapplyReplacesTheCards() {
        val v = layOut(build(both(), 340f, 90f), 340f, 90f)
        build(memberOnly, 340f, 90f).reapply(app, v)
        assertEquals(listOf("Членска карта на читалището. Отваря QR кода."), v.descriptions())
    }

    // Опресняването.

    private val id = 21
    private val manager get() = AppWidgetManager.getInstance(app)
    private val alarms get() = shadowOf(app.getSystemService(AlarmManager::class.java))

    private fun start(cipher: FlakyKeystoreCipher? = null): TestBackend {
        val b = TestBackend().start().also { backend = it }
        TestBackend.allowNotificationsAndNetwork(app)
        b.reader()
        FakeMemberBridge().install(b)
        app.container = if (cipher != null) b.container(app, clock, cipher) else b.container(app, clock)
        shadowOf(manager).bindAppWidgetId(id, ComponentName(app, MyCardWidgetReceiver::class.java))
        return b
    }

    private suspend fun signInReader(remember: Boolean = false, due: String = "2026-12-28") {
        backend!!.loans("""{"loanId":"L1","inv":7,"title":"Под игото","author":"Иван Вазов","dateOut":"2026-12-01","dateDue":"$due"}""")
        assertIs<Outcome.Success<Unit>>(app.container.authRepository.login("0042", "1234".toCharArray(), remember = remember))
        assertIs<Outcome.Success<*>>(app.container.libraryRepository.loans(force = true))
    }

    private fun shown(): String {
        val view: View? = shadowOf(manager).getViewFor(id)
        return view?.descriptions().orEmpty().joinToString(" | ")
    }

    private suspend fun awaitShown(what: String, check: (String) -> Boolean) {
        runCatching { withTimeout(10_000) { while (!runCatching { check(shown()) }.getOrDefault(false)) delay(20) } }.onFailure { throw AssertionError("$what: ${shown()}", it) }
    }

    @Test fun readerSignInAndSignOut() = runBlocking<Unit> {
        start()
        MyCardWidgetReceiver().onUpdate(app, manager, intArrayOf(id))
        WidgetUpdater.awaitIdle()
        assertTrue(shown().startsWith("Моята карта"), shown())
        assertTrue(alarms.scheduledAlarms.isEmpty())

        signInReader()
        val asked = backend!!.requests.size
        WidgetUpdater.refresh(app)
        assertEquals("Читателска карта. Връщане до 28 декември · остават 6 дни. Отваря баркода.", shown())
        // Само от запазеното на телефона — без нито една заявка; и без кодове, номера, имена и заглавия.
        assertEquals(asked, backend!!.requests.size)
        for (secret in listOf("0042", "R1", "Под игото", "Вазов", "книг")) assertFalse(secret in shown(), shown())

        app.container.authRepository.logout()
        WidgetUpdater.refresh(app)
        assertTrue(shown().startsWith("Моята карта"), shown())
        assertFalse("декември" in shown())
        assertTrue(alarms.scheduledAlarms.isEmpty())
    }

    /** Истинският изход: наблюдателят на приложението чисти уиджета сам, без отваряне на екран. */
    @Test fun signOutClearsTheWidgetByItself() = runBlocking<Unit> {
        start()
        app.container.watchReader()
        signInReader()
        // Записът на заеманията в кеша сам е стигнал до уиджета.
        awaitShown("заеманията не стигнаха") { "28 декември" in it }
        app.container.signOut(keepDiary = false)
        awaitShown("срокът остана след изхода") { "декември" !in it && it.startsWith("Моята карта") }
        withTimeout(10_000) { while (app.container.settings.readerTraces()) delay(20) }
    }

    @Test fun memberSignInAndSignOutReachTheWidget() = runBlocking<Unit> {
        start()
        signInReader()
        WidgetUpdater.refreshCards(app)
        val watch = CoroutineScope(Dispatchers.Default).launch { WidgetUpdater.watchCards(app, app.container) }
        try {
            // Наблюдението е тръгнало (първото състояние се пропуска).
            delay(500)
            assertIs<Outcome.Success<Unit>>(app.container.memberCardRepository.login("7", FakeMemberBridge.PIN))
            awaitShown("членската карта не се появи") { "Членска карта" in it && "28 декември" in it }
            app.container.memberCardRepository.logout()
            awaitShown("членската карта остана") { "Членска карта" !in it && "28 декември" in it }

            // „Искай отключване за личните екрани“ — срокът се скрива и извън приложението.
            app.container.settings.setRequireUnlock(true)
            awaitShown("срокът остана при заключване") { "след отключване" in it && "декември" !in it }
            app.container.settings.setRequireUnlock(false)
            awaitShown("срокът не се върна") { "28 декември" in it }
        } finally {
            watch.cancelAndJoin()
        }
    }

    @Test fun savedCardWithoutSignInHasOnlyTheBarcode() = runBlocking<Unit> {
        start()
        assertEquals(SelfCardSave.SAVED, app.container.selfCardRepository.save("R-0042", "Мария Петрова"))
        WidgetUpdater.refreshCards(app)
        assertEquals("Читателска карта. Запазена на телефона. Отваря баркода.", shown())
        app.container.selfCardRepository.clear()
        WidgetUpdater.refreshCards(app)
        assertTrue(shown().startsWith("Моята карта"), shown())
    }

    @Test fun midnightCountsTheDaysAgain() = runBlocking<Unit> {
        start()
        signInReader()
        WidgetUpdater.refreshCards(app)
        // Една аларма без будене — в 00:00:01 българско време (зимно — UTC+2).
        val alarm = assertNotNull(alarms.peekNextScheduledAlarm())
        assertEquals(1, alarms.scheduledAlarms.size)
        assertEquals(AlarmManager.RTC, alarm.getType())
        assertEquals(Instant.parse("2026-12-22T22:00:01Z").toEpochMilli(), alarm.triggerAtMs + alarm.windowLengthMs)

        clock.advanceSeconds(12 * 3600 + 5)
        MyCardWidgetReceiver().onReceive(app, Intent(app, MyCardWidgetReceiver::class.java).setAction(CardDateAlarm.ACTION))
        WidgetUpdater.awaitIdle()
        assertTrue("остават 5 дни" in shown(), shown())
        // Пренасрочена за следващата полунощ; с последното копие си отива и тя.
        val next = assertNotNull(alarms.peekNextScheduledAlarm())
        assertEquals(Instant.parse("2026-12-23T22:00:01Z").toEpochMilli(), next.triggerAtMs + next.windowLengthMs)
        MyCardWidgetReceiver().onDisabled(app)
        assertTrue(alarms.scheduledAlarms.isEmpty())
    }

    @Test fun unreadableSessionKeepsTheShownDate() = runBlocking<Unit> {
        val cipher = FlakyKeystoreCipher(broken = false)
        start(cipher)
        signInReader(remember = true)
        WidgetUpdater.refreshCards(app)
        assertTrue("28 декември" in shown(), shown())

        // Нов процес, Keystore временно не отговаря — това не е изход.
        cipher.broken = true
        app.container = backend!!.container(app, clock, cipher)
        WidgetUpdater.refreshCards(app)
        assertIs<AuthState.Unavailable>(app.container.authRepository.state.value)
        assertTrue("28 декември" in shown(), shown())
        // Ново копие няма какво да запази — картата е без срок, но баркодът е на едно докосване.
        MyCardWidgetReceiver().onUpdate(app, manager, intArrayOf(id))
        WidgetUpdater.awaitIdle()
        assertEquals("Читателска карта. Сроковете още не са заредени. Отваря баркода.", shown())
    }

    /** Друг размер на шрифта или нощна тема при жив процес — изгледът се прави наново, езикът е същият. */
    @Test fun fontAndLanguageChangesRebuildTheWidget() = runBlocking<Unit> {
        start()
        signInReader()
        WidgetUpdater.refreshCards(app)
        val look = app.getSharedPreferences("widget", Context.MODE_PRIVATE)
        val stamp = look.getString("card_look", null)
        RuntimeEnvironment.setFontScale(2f)
        WidgetUpdater.refreshForLanguage(app)
        assertTrue(stamp != look.getString("card_look", null), "$stamp")
        RuntimeEnvironment.setQualifiers("+en")
        WidgetUpdater.refreshForLanguage(app)
        WidgetUpdater.awaitIdle()
        assertTrue("Return by 28 December" in shown(), shown())
    }

    /** Само „Моята карта“ на началния екран: във фон се обновява срокът, но не и събитията. */
    @Test fun cardWidgetAloneCountsOnlyForTheDueDate() {
        start()
        assertFalse(WidgetUpdater.hasInstances(app))
        assertTrue(WidgetUpdater.hasCardInstances(app))
    }

    @Test fun everyWidgetKindIsDeclaredAndCanBeAdded() {
        shadowOf(manager).setRequestPinAppWidgetSupported(true)
        val declared = app.packageManager.queryBroadcastReceivers(Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).setPackage(app.packageName), 0)
            .map { it.activityInfo.name }.toSet()
        assertEquals(WidgetKind.entries.map { it.receiver.name }.toSet(), declared)
        for (kind in WidgetKind.entries) assertTrue(WidgetPinning.request(app, kind), "$kind")
        for (action in listOf(Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED)) {
            val receivers = app.packageManager.queryBroadcastReceivers(Intent(action).setPackage(app.packageName), 0).map { it.activityInfo.name }
            assertTrue(MyCardWidgetReceiver::class.java.name in receivers, "$action: $receivers")
        }
    }

    @Config(sdk = [35])
    @Test fun generatedPreviewShowsBothCards() {
        assertTrue(WidgetUpdater.publishPreview(app))
        // Подмененият AppWidgetManager помни само последния преглед (главния уиджет) — тук се проверява самият изглед.
        val texts = build(previewCardState(app), 300f, 80f).apply(app, FrameLayout(app)).texts()
        for (t in listOf("Баркод", "QR код", app.getString(R.string.mycard_widget_preview_due))) assertTrue(t in texts, texts.toString())
        // Статичният преглед (Android 12–14) е със същите надписи.
        val layout = View.inflate(app, R.layout.widget_my_card_preview, null).texts()
        assertEquals(texts, layout)
    }

    // Снимки за визуален преглед (не сравняват пиксели).

    private class Shot(val label: String, val state: CardWidgetState, val w: Int, val h: Int, val x: Int, val y: Int)

    /** Уиджетите [shots] върху „тапет“ [wDp]×[hDp], с надпис над всеки. */
    private fun sheet(name: String, wDp: Int, hDp: Int, shots: List<Shot>) {
        fun px(dp: Int) = (dp * density).roundToInt()
        val bmp = Bitmap.createBitmap(px(wDp), px(hDp), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val night = (app.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        canvas.drawColor(if (night) Color.rgb(0x26, 0x30, 0x3A) else Color.rgb(0x8F, 0xA6, 0xB8))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 11 * density }
        for (s in shots) {
            canvas.drawText(s.label, px(s.x).toFloat(), px(s.y).toFloat() - 5 * density, paint)
            val v = layOut(build(s.state, s.w.toFloat(), s.h.toFloat()), s.w.toFloat(), s.h.toFloat())
            canvas.save()
            canvas.translate(px(s.x).toFloat(), px(s.y).toFloat())
            v.draw(canvas)
            canvas.restore()
        }
        val out = File("build/reports/screenshots").apply { mkdirs() }
        File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Двете карти, читател, член и гост във всички размери от 2×1 до 4×2. */
    private fun sizes(name: String) = sheet(
        name, 740, 800,
        listOf(
            Shot("4×2 · двете карти", both(), 345, 190, 16, 30),
            Shot("4×2 · читател, просрочено", reader("2026-12-15"), 345, 190, 378, 30),
            Shot("4×1 · двете карти", both("2026-12-24"), 345, 92, 16, 250),
            Shot("4×1 · читател", reader(), 345, 92, 378, 250),
            Shot("4×1 · член", memberOnly, 345, 92, 16, 372),
            Shot("4×1 · без вход", CardWidgetState(), 345, 92, 378, 372),
            Shot("2×2 · двете", both(), 165, 190, 16, 494),
            Shot("2×2 · читател", reader("2026-12-22"), 165, 190, 196, 494),
            Shot("2×2 · член", memberOnly, 165, 190, 376, 494),
            Shot("2×2 · без вход", CardWidgetState(), 165, 190, 556, 494),
            Shot("2×1 · двете", both(), 165, 76, 16, 714),
            Shot("2×1 · читател", reader(), 165, 76, 196, 714),
            Shot("2×1 · без заети", reader(*emptyArray<String?>()), 165, 76, 376, 714),
            Shot("2×1 · без вход", CardWidgetState(), 165, 76, 556, 714),
        ),
    )

    @Test fun shotSizesLight() = sizes("w38-card-widget-light")

    @Config(qualifiers = "+night")
    @Test fun shotSizesNight() = sizes("w38-card-widget-night")

    @Test fun shotLargestFont() {
        RuntimeEnvironment.setFontScale(2f)
        sizes("w38-card-widget-font-200")
    }

    @Config(qualifiers = "en-xhdpi")
    @Test fun shotEnglish() = sizes("w38-card-widget-en")

    /** Най-тесните и най-ниските места и редките състояния. */
    @Test fun shotSmallest() = sheet(
        "w38-card-widget-small", 520, 330,
        listOf(
            Shot("110×40 · двете", both(), 110, 40, 16, 30),
            Shot("110×40 · читател", reader(), 110, 40, 142, 30),
            Shot("110×40 · без вход", CardWidgetState(), 110, 40, 268, 30),
            Shot("300×40 · просрочено", reader("2026-12-15"), 300, 40, 16, 104),
            Shot("140×61 · читател", reader(), 140, 61, 340, 104),
            Shot("4×1 · запазена карта", CardWidgetState(libraryLine(app, LibraryCard.Saved, today)), 300, 80, 16, 200),
            Shot("2×1 · отключване", CardWidgetState(libraryLine(app, LibraryCard.Locked, today)), 160, 90, 340, 200),
        ),
    )
}
