package org.chyavorec.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.util.SizeF
import androidx.annotation.RequiresApi
import androidx.annotation.VisibleForTesting
import androidx.core.content.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.chyavorec.app.BuildConfig
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.app.tile.CardTile
import org.chyavorec.app.tile.MemberCardTile
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.util.AppLanguage
import org.chyavorec.core.Outcome
import org.chyavorec.core.logFailure
import org.chyavorec.data.repository.AuthState
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Опресняването на уиджетите „Читалище Яворец“, „Книга на деня“ и „Моята карта“ (AppWidgetManager.updateAppWidget): след синхронизация
 * (PeriodicSyncWorker), след зареждане на заеманията, при вход/изход, при старт на
 * приложението и при смяна на езика (и от системните настройки, при затворено приложение). Грешките се пренебрегват — уиджетът е допълнение.
 */
object WidgetUpdater {
    /** Фоновата работа на уиджета (приемникът, стартът на приложението). */
    internal val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Едно опресняване наведнъж — последното прочетено състояние е последното показано. */
    private val mutex = Mutex()

    /** Отделно за „Моята карта“: след изход тя се чисти веднага, без да чака бавно опресняване на другите. */
    private val cardMutex = Mutex()

    /**
     * Събитията (кеш) и заеманията се четат успоредно, всяко със свой срок — под ~10-те
     * секунди, които системата дава на приемника (goAsync). Бавното едно не отнема другото.
     */
    private const val EVENTS_TIMEOUT_MS = 4_000L
    private const val LOANS_TIMEOUT_MS = 7_000L
    private const val SETTINGS_TIMEOUT_MS = 2_000L
    private const val BOOK_TIMEOUT_MS = 6_000L

    /** Събитията се теглят от мрежата във фон (без кеш) — едно теглене наведнъж. */
    private val fetchingEvents = AtomicBoolean(false)

    private fun provider(context: Context) = ComponentName(context, ChitalishteWidgetReceiver::class.java)

    private fun bookProvider(context: Context) = ComponentName(context, BookOfTheDayWidgetReceiver::class.java)

    private fun cardProvider(context: Context) = ComponentName(context, MyCardWidgetReceiver::class.java)

    private fun manager(context: Context): AppWidgetManager? = runCatching { AppWidgetManager.getInstance(context) }.getOrNull()

    private fun ids(context: Context, provider: ComponentName = provider(context)): IntArray =
        runCatching { manager(context)?.getAppWidgetIds(provider) }.getOrNull() ?: IntArray(0)

    private fun bookIds(context: Context): IntArray = ids(context, bookProvider(context))

    /**
     * Има ли поне едно копие на „Читалище Яворец“ или „Книга на деня“ на началния екран (иначе фоновата
     * задача не тегли данни за тях). „Моята карта“ се брои отделно ([hasCardInstances]) — трябва ѝ само срокът.
     */
    fun hasInstances(context: Context): Boolean = ids(context).isNotEmpty() || bookIds(context).isNotEmpty()

    /** Има ли „Моята карта“ на началния екран — тогава срокът се обновява и във фона (на 12 часа). */
    fun hasCardInstances(context: Context): Boolean = ids(context, cardProvider(context)).isNotEmpty()

    /** Опреснява всички копия на уиджетите; ако данните не се прочетат, остава показаното досега. */
    suspend fun refresh(context: Context) {
        refreshCards(context)
        val ids = ids(context)
        if (ids.isNotEmpty()) update(context, ids, fallback = false)
        val books = bookIds(context)
        if (books.isNotEmpty()) updateBooks(context, books, fallback = false)
    }

    /** „Цветове от тапета“ са включени (и системата ги има — Android 12+); при грешка — фирмените. */
    private suspend fun dynamicColors(c: AppContainer): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            load(SETTINGS_TIMEOUT_MS, "widget.settings") { c.settings.settings.first().dynamicColor } == true

    /**
     * „Искай отключване за личните екрани“ — тогава и на началния екран няма брой книги и срокове;
     * `null` — не се прочете (заеманията са неизвестни: остава показаното, както при тях самите).
     */
    private suspend fun personalLocked(c: AppContainer): Boolean? =
        load(SETTINGS_TIMEOUT_MS, "widget.settings") { c.settings.settings.first().requireUnlock }

    /**
     * Чете данните и обновява копията [ids]. Ако заеманията не се прочетат (сесията временно
     * не се чете, срокът изтече) — остава показаното досега; само при [fallback] (ново копие,
     * обновено приложение, рестарт — старият изглед може да липсва или да не е валиден) се
     * показва каквото е известно, без заемания. При „Искай отключване за личните екрани“ е само
     * със събитията ([WidgetState.withoutLoans]). Без кеш на събитията те се теглят във фон
     * ([fetchEvents]) и уиджетът се опреснява след това; дотогава вместо тях няма нищо, а не
     * „Няма предстоящи събития“.
     */
    internal suspend fun update(context: Context, ids: IntArray, fallback: Boolean, fetchEvents: Boolean = true) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val manager = manager(context) ?: return@withLock
            val c = (context.applicationContext as? AppContainerOwner)?.appContainer
            // Един контекст с езика на приложението — за надписите и за данните (дати, бройки).
            val text = AppLanguage.localized(context.applicationContext ?: context)
            // Кога надписът за работното време се сменя — тогава уиджетът се опреснява сам (WidgetStatusAlarm).
            var refreshAt: java.time.Instant? = null
            // „Сега“ за алармата — по часовника на приложението (в работа — системния).
            val clockNow: () -> java.time.Instant = c?.clock?.let { k -> { k.now() } } ?: { java.time.Instant.now() }
            val state = if (c == null) {
                if (fallback) EmptyWidgetState else return@withLock
            } else {
                val dynamic = dynamicColors(c)
                val locked = personalLocked(c)
                val (events, loans, hours) = coroutineScope {
                    val e = async { load(EVENTS_TIMEOUT_MS, "widget.events") { loadWidgetEvents(c) } }
                    val l = async { if (locked == false) load(LOANS_TIMEOUT_MS, "widget.loans") { loadWidgetLoans(c) } else null }
                    // Работното време на читалището (редът е под името му) — от запазените контакти или вграденото (без мрежа).
                    val h = async { load(SETTINGS_TIMEOUT_MS, "widget.hours") { c.centreHours() } }
                    Triple(e.await(), l.await(), h.await())
                }
                if (events == null && fetchEvents) fetchEventsInBackground(context.applicationContext ?: context, c)
                val today = c.clock.today()
                val now = c.clock.now()
                val open = hours?.let { widgetOpen(text, it, now) }
                refreshAt = WidgetStatusAlarm.nextRefresh(hours, now)
                val signedOut = c.authRepository.state.value == AuthState.SignedOut
                when {
                    locked == true -> widgetState(text, events, emptyList(), today, dynamic, open).withoutLoans()
                    loans != null -> widgetState(text, events, loans, today, dynamic, open, signedOut)
                    fallback -> widgetState(text, events, emptyList(), today, dynamic, open, signedOut)
                    else -> {
                        // Показаното остава; надписът за работното време — при следващата смяна (нов опит).
                        WidgetStatusAlarm.schedule(context.applicationContext ?: context, refreshAt, clockNow())
                        return@withLock
                    }
                }
            }
            var shown = false
            ids.forEach { id ->
                runCatching {
                    manager.updateAppWidget(id, WidgetViews.forWidget(text, state, manager.getAppWidgetOptions(id)))
                    shown = true
                }.logFailure("widget.refresh")
            }
            if (shown) runCatching {
                prefs(context).edit {
                    putString(KEY_LANGUAGE, text.getString(R.string.ui_language))
                    putString(KEY_TEXT_LOOK, textLook(text))
                }
            }
            if (shown) WidgetStatusAlarm.schedule(context.applicationContext ?: context, refreshAt, clockNow())
        }
    }

    /** Само уиджетът „Читалище Яворец“ (смяна на надписа за работното време — книгата на деня не зависи от него). */
    suspend fun refreshMain(context: Context) {
        val ids = ids(context)
        if (ids.isNotEmpty()) update(context, ids, fallback = false) else WidgetStatusAlarm.cancel(context)
    }

    /**
     * Опреснява копията [ids] на „Книга на деня“: книгата на деня от кеша на каталога (без мрежа,
     * [loadBookOfTheDay]). Без каталог в кеша — приятелска бележка; ако четенето не успее (срок,
     * грешка), остава показаното досега, освен при [fallback] (ново копие — старият изглед може да липсва).
     */
    internal suspend fun updateBooks(context: Context, ids: IntArray, fallback: Boolean) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val manager = manager(context) ?: return@withLock
            val c = (context.applicationContext as? AppContainerOwner)?.appContainer
            val text = AppLanguage.localized(context.applicationContext ?: context)
            val state = if (c == null) {
                if (fallback) BookWidgetState(null) else return@withLock
            } else {
                val dynamic = dynamicColors(c)
                val palette = load(SETTINGS_TIMEOUT_MS, "widget.settings") { c.settings.settings.first().themeStyle.palette }
                val known = loadKnown(BOOK_TIMEOUT_MS, "widget.book") { loadBookOfTheDay(c, bookPrefs(context), c.clock.today()) }
                when {
                    known != null -> BookWidgetState(known.value?.toPick(), dynamic, palette ?: ThemePalette.YAVORETS)
                    fallback -> BookWidgetState(null, dynamic, palette ?: ThemePalette.YAVORETS)
                    else -> return@withLock
                }
            }
            runCatching { prefs(context).edit { putString(KEY_TEXT_LOOK, textLook(text)) } }
            ids.forEach { id ->
                runCatching { manager.updateAppWidget(id, BookWidgetViews.forWidget(text, state, manager.getAppWidgetOptions(id))) }.logFailure("widget.book")
            }
        }
    }

    /**
     * Само „Моята карта“ — от запазеното на телефона, без мрежа. [fallback] — виж [updateCards].
     */
    suspend fun refreshCards(context: Context, fallback: Boolean = false) {
        val ids = ids(context, cardProvider(context))
        if (ids.isNotEmpty()) updateCards(context, ids, fallback)
    }

    /**
     * Опреснява копията [ids] на „Моята карта“: читателската карта с най-близкия срок и членската.
     * Ако читателската сесия временно не се чете или срокът изтече, остава показаното досега — освен при
     * [fallback] (ново копие; сменен е входът с членската карта или заключването на личните екрани):
     * тогава картата е без срок. Изходът се вижда веднага — без вход сроковете изобщо не се четат.
     */
    internal suspend fun updateCards(context: Context, ids: IntArray, fallback: Boolean) = withContext(Dispatchers.IO) {
        cardMutex.withLock {
            val manager = manager(context) ?: return@withLock
            val app = context.applicationContext ?: context
            val c = (app as? AppContainerOwner)?.appContainer
            val text = AppLanguage.localized(app)
            val state = if (c == null) {
                if (fallback) CardWidgetState() else return@withLock
            } else {
                val library = load(LOANS_TIMEOUT_MS, "widget.card") { loadLibraryCard(app, c) }
                    ?: when {
                        fallback -> if (CardTile.active(app)) LibraryCard.Unknown else LibraryCard.None
                        else -> {
                            CardDateAlarm.schedule(app, c.clock)
                            return@withLock
                        }
                    }
                val member = load(SETTINGS_TIMEOUT_MS, "widget.member") { loadMemberCard(app, c) } ?: MemberCardTile.active(app)
                if (library == LibraryCard.None) CardDateAlarm.cancel(app) else CardDateAlarm.schedule(app, c.clock)
                CardWidgetState(libraryLine(text, library, c.clock.today()), member, dynamicColors(c))
            }
            runCatching { prefs(app).edit { putString(KEY_CARD_LOOK, cardLook(text)) } }
            ids.forEach { id ->
                runCatching { manager.updateAppWidget(id, MyCardWidgetViews.forWidget(text, state, manager.getAppWidgetOptions(id))) }.logFailure("widget.card")
            }
        }
    }

    /**
     * „Моята карта“ следва и това, за което няма друг повод за опресняване: вход и изход с членската
     * карта, запазване или премахване на въведената карта и „Искай отключване за личните екрани“ (то скрива
     * сроковете и от „Читалище Яворец“). Първото състояние се пропуска — при старта уиджетите и без това се
     * опресняват ([onUiStart]).
     */
    suspend fun watchCards(context: Context, c: AppContainer) {
        c.memberCardRepository.ensureLoaded()
        var shown: Boolean? = null
        combine(
            c.memberCardRepository.session.map { it != null },
            c.selfCardRepository.card.map { it != null },
            c.settings.settings.map { it.requireUnlock },
        ) { member, saved, locked -> Triple(member, saved, locked) }
            .distinctUntilChanged()
            .collect { (_, _, locked) ->
                val before = shown
                shown = locked
                if (before == null) return@collect
                runCatching { refreshCards(context, fallback = true) }.logFailure("widget.card")
                if (before != locked) runCatching { refreshMain(context) }.logFailure("widget.refresh")
            }
    }

    /** Последното копие на „Моята карта“ е махнато — без аларма и без помнен облик. */
    internal fun cardsRemoved(context: Context) {
        CardDateAlarm.cancel(context)
        runCatching { prefs(context).edit { remove(KEY_CARD_LOOK) } }
    }

    /** Размерът и плътността на системния шрифт, по които е избрано какво се събира ([WidgetText]). */
    private fun textLook(text: Context): String {
        val config = text.resources.configuration
        return "${config.fontScale}|${if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) config.fontWeightAdjustment else 0}"
    }

    /** Езикът, мащабът на шрифта и ден/нощ, с които е направен изгледът — при смяна се прави наново. */
    private fun cardLook(text: Context): String {
        val config = text.resources.configuration
        val night = (config.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        return "${text.getString(R.string.ui_language)}|${config.fontScale}|$night"
    }

    /** Прочетена стойност, която може да е `null` („няма“) — различава се от неуспешното четене. */
    private class Known<T>(val value: T?)

    private suspend fun <T> loadKnown(timeoutMs: Long, tag: String, block: suspend () -> T?): Known<T>? =
        withTimeoutOrNull(timeoutMs) { runCatching { Known(block()) }.logFailure(tag).getOrNull() }

    /** [block] до [timeoutMs]; грешка или изтекъл срок — null (неизвестно). */
    private suspend fun <T> load(timeoutMs: Long, tag: String, block: suspend () -> T?): T? =
        withTimeoutOrNull(timeoutMs) { runCatching { block() }.logFailure(tag).getOrNull() }

    /** Събитията от мрежата (бавна заявка не бави уиджета); при успех — опресняване, без ново теглене. */
    private fun fetchEventsInBackground(context: Context, c: AppContainer) {
        if (!fetchingEvents.compareAndSet(false, true)) return
        scope.launch {
            try {
                val ok = runCatching { c.eventsRepository.events(force = false) is Outcome.Success }
                    .logFailure("widget.events-fetch").getOrDefault(false)
                if (ok) {
                    val ids = ids(context)
                    if (ids.isNotEmpty()) update(context, ids, fallback = false, fetchEvents = false)
                }
            } finally {
                fetchingEvents.set(false)
            }
        }
    }

    /**
     * Езикът на приложението е сменен (настройките; от Android 13 и системните настройки на
     * приложението) — уиджетът и генерираният преглед се опресняват. Извиква се при всеки
     * старт на активността (MainActivity.onStart — и след пресъздаването ѝ за новия език) и
     * при смяна на конфигурацията на живия процес (ChitalishteApp.onConfigurationChanged).
     */
    fun refreshIfLanguageChanged(context: Context) {
        val app = context.applicationContext
        scope.launch { refreshForLanguage(app) }
    }

    /**
     * Опреснява, ако уиджетът е показан на друг език. Системата праща ACTION_LOCALE_CHANGED
     * (ChitalishteWidgetReceiver) и при затворено приложение — при смяна на езика на телефона
     * и, от Android 13, на езика само на приложението от системните му настройки.
     */
    internal suspend fun refreshForLanguage(context: Context) {
        val app = context.applicationContext ?: context
        val text = AppLanguage.localized(app)
        val language = text.getString(R.string.ui_language)
        val shown = runCatching { prefs(app).getString(KEY_LANGUAGE, null) }.getOrNull()
        val cards = runCatching { prefs(app).getString(KEY_CARD_LOOK, null) }.getOrNull()
        if ((shown == null || shown == language) && (cards == null || cards.substringBefore('|') == language)) {
            val measured = runCatching { prefs(app).getString(KEY_TEXT_LOOK, null) }.getOrNull()
            // Същият език, но друг размер на шрифта — всички уиджети мерят текста си; ден/нощ — само „Моята карта“.
            if (measured != null && measured != textLook(text)) refresh(app)
            else if (cards != null && cards != cardLook(text)) refreshCards(app)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) publishPreview(app)
        refresh(app)
    }

    private const val PREFS = "widget"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_CARD_LOOK = "card_look"
    private const val KEY_TEXT_LOOK = "text_look"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /**
     * При старт на интерфейса (ChitalishteApp.onUiStart), във фон: остатъците от Glance,
     * генерираният преглед (Android 15+) и опресняване на копията.
     */
    fun onUiStart(context: Context) {
        val app = context.applicationContext
        scope.launch {
            runCatching { deleteGlanceState(app) }.logFailure("widget.cleanup")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) publishPreview(app)
            refresh(app)
        }
    }

    /** Изчаква фоновата работа на уиджета, и започнатата междувременно (за тестовете). */
    @VisibleForTesting
    internal suspend fun awaitIdle() {
        while (true) {
            val running = scope.coroutineContext.job.children.toList()
            if (running.isEmpty()) return
            running.joinAll()
        }
    }

    /** Състоянието на копията от Glance (до v1.2.27) — files/datastore/appWidget-<id>…, вече не трябва. */
    private fun deleteGlanceState(context: Context) {
        File(context.filesDir, "datastore").listFiles { f -> f.name.startsWith("appWidget") }?.forEach { it.delete() }
    }

    /** Размерът на прегледа на „Моята карта“ — ред от 4 клетки, двете карти една до друга. */
    private val CardPreviewSize = SizeF(300f, 80f)

    private const val PREVIEW_PREFS = "widget_preview"
    private const val KEY_STAMP = "stamp"
    private const val KEY_ATTEMPT = "attempt"

    /** Неуспешен опит се повтаря най-рано след ден (системата ограничава честотата). */
    private const val PREVIEW_RETRY_MS = 24 * 60 * 60 * 1000L

    /**
     * Дали да се публикува генерираният преглед: веднъж за версия и език ([stamp] —
     * текстовете са преведени), а след неуспех — най-рано след [PREVIEW_RETRY_MS].
     */
    internal fun shouldPublishPreview(stamp: String, published: String?, lastAttempt: Long, now: Long): Boolean =
        stamp != published && (now - lastAttempt !in 0 until PREVIEW_RETRY_MS)

    /**
     * Android 15+: генериран преглед в избора на уиджети — широкият изглед с примерните данни
     * ([previewWidgetState]), „Книга на деня“ с примерна корица и „Моята карта“ с двете карти; винаги във фирмените цветове.
     * setWidgetPreview може да върне false (ограничение на честотата) или да хвърли — тогава
     * остава previewLayout от widget_info.xml и се опитва пак по-късно.
     */
    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    internal fun publishPreview(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREVIEW_PREFS, Context.MODE_PRIVATE)
        val stamp = "${BuildConfig.VERSION_CODE}:${context.resources.configuration.locales[0].toLanguageTag()}"
        val now = System.currentTimeMillis()
        if (!shouldPublishPreview(stamp, prefs.getString(KEY_STAMP, null), prefs.getLong(KEY_ATTEMPT, 0L), now)) return false
        prefs.edit { putLong(KEY_ATTEMPT, now) }
        val ok = runCatching {
            val manager = manager(context) ?: return false
            val views = WidgetViews.build(context, previewWidgetState(context), WidgetViews.FullWideTallSize)
            val book = BookWidgetViews.build(context, previewBookState(context))
            val category = AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN
            val cards = MyCardWidgetViews.build(context, previewCardState(context), CardPreviewSize)
            // И трите опита се правят; успехът е само ако са успели и трите (иначе — нов опит утре).
            val third = manager.setWidgetPreview(cardProvider(context), category, cards)
            val second = manager.setWidgetPreview(bookProvider(context), category, book)
            val main = manager.setWidgetPreview(provider(context), category, views)
            main && second && third
        }.logFailure("widget.preview").getOrDefault(false)
        if (ok) prefs.edit { putString(KEY_STAMP, stamp) }
        return ok
    }
}

/**
 * Извън главната нишка; приемникът живее, докато [block] свърши (goAsync — до ~10 с).
 * Извън истинско съобщение (напр. в тестовете) goAsync връща null.
 */
internal fun BroadcastReceiver.inWidgetScope(block: suspend () -> Unit) {
    val pending: BroadcastReceiver.PendingResult? = goAsync()
    WidgetUpdater.scope.launch {
        try {
            block()
        } finally {
            pending?.finish()
        }
    }
}
