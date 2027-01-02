package org.chyavorec.app.data.local

import org.chyavorec.app.push.PushState
import org.chyavorec.domain.model.PushTopic
import org.chyavorec.domain.model.RemoteFlags
import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit as editInCallersContext
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.Diagnostics
import org.chyavorec.domain.occasion.DayNoticePlan
import org.chyavorec.domain.occasion.DayNoticePrefs
import org.chyavorec.domain.occasion.NoticePeople
import java.io.IOException
import java.time.LocalDate

/**
 * Повреден файл с настройки (прекъснат запис, пълна памет…) не бива да спира приложението
 * при всяко пускане: заменя се с празни настройки — всичко се връща към подразбиращото се.
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    corruptionHandler = resetOnCorruption("settings"),
)

/**
 * Записите вървят един след друг, а всеки се изпълнява в контекста на извикалия го. Тръгнал от главната нишка запис би
 * задържал всички след него, докато тя е заета (или завинаги, ако опашката ѝ бъде изчистена — в тестовете). Затова
 * промяната се прави в нишката на DataStore; редът на записите остава (Unconfined не прескача през друга нишка).
 */
private suspend fun DataStore<Preferences>.edit(change: suspend (MutablePreferences) -> Unit): Preferences =
    withContext(Dispatchers.Unconfined) { editInCallersContext(change) }

/**
 * Като [edit], но пълната памет или грешка на диска не стига до извикалия: остава старата стойност и ред в локалния
 * дневник ([name] — кое хранилище). `false` — не е записано.
 */
internal suspend fun DataStore<Preferences>.save(name: String, change: suspend (MutablePreferences) -> Unit): Boolean = try {
    edit(change)
    true
} catch (e: IOException) {
    Diagnostics.record("$name.write", e)
    false
}

/** За всеки DataStore с Preferences в приложението (настройките, състоянието на уиджета). */
internal fun resetOnCorruption(name: String): ReplaceFileCorruptionHandler<Preferences> = ReplaceFileCorruptionHandler { e ->
    Log.w("DataStore", "Повреден файл „$name“ — заменя се с празен", e)
    emptyPreferences()
}

/**
 * Несекретни настройки (DataStore). Лични данни тук НЕ се пазят — освен малките имена от „Моите
 * хора“ ([DayNoticePrefs.people]), които читателят сам е написал; само на телефона (без резервно
 * копие), както списъкът „Искам да прочета“ остават след изход.
 */
data class AppSettings(
    val onboardingDone: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** Палитра („Яворец“, „Левски“, „Шевица“) и „черно (OLED)“ за тъмната тема. */
    val themeStyle: ThemeStyle = ThemeStyle(),
    val dynamicColor: Boolean = false,
    val notifyNews: Boolean = true,
    val notifyEvents: Boolean = true,
    val notifyLoans: Boolean = true,
    val notifyLibrary: Boolean = true,
    val lastNewsId: String? = null,
    /** Автоматично обновяване (само в APK извън Google Play). */
    val autoUpdate: Boolean = true,
    /** Известия за съобщения от читалището. */
    val notifyMessages: Boolean = true,
    /** Анимираното въведение с логото е показано (показва се само при първото стартиране). */
    val introShown: Boolean = false,
    /** Корици от covers.openlibrary.org по ISBN (изкл. = никакви заявки към този сървър). */
    val coversOnline: Boolean = true,
    /** Корици от мрежата (Open Library и на библиотеката) само без отчитане на трафика — по мобилни данни само от кеша. */
    val coversWifiOnly: Boolean = false,
    /** Празнични и сезонни украси на началния екран (поздрави, орнаменти, сняг, листа). */
    val seasonal: Boolean = true,
    /** Каталогът като „полица“ (гръбчета на книги) вместо списък. */
    val catalogShelf: Boolean = false,
    /** Разклащане за „Изненадай ме“; `null` — още не е избрано (при първото ползване: изкл. с TalkBack). */
    val shakeSurprise: Boolean? = null,
    /** Режим за четене: размер на шрифта в статиите. */
    val readerFontSize: ReaderFontSize = ReaderFontSize.M,
    /** Режим за четене: по-тясна колона за текста. */
    val readerNarrow: Boolean = false,
    /** „Размер на текста“ в цялото приложение — умножава системния мащаб на шрифта. */
    val textScale: TextScale = TextScale.STANDARD,
    /** Картата, заеманията, историята и личните съобщения — след отключване с телефона (Поверителност). */
    val requireUnlock: Boolean = false,
    /** „Тази седмица в Яворец“ — тих седмичен преглед (неделя вечер); по подразбиране изключен. */
    val weeklyDigest: Boolean = false,
    /** Любими раздели за реда „Нови на рафта“ в прегледа ([org.chyavorec.domain.model.FavouriteSections]); празно — всички. */
    val digestSections: Set<String> = emptySet(),
    /** „Утре: …“ — напомняне ден преди събитие на читалището с начален час; по подразбиране изключено. */
    val tomorrowReminder: Boolean = false,
    /** Напомняне за членския внос на читалището през декември (само за член с вход). */
    val notifyMemberDues: Boolean = true,
    /** Напомнянето, че читателската карта изтича ([org.chyavorec.app.notifications.CardExpiryStep]). */
    val notifyReaderCard: Boolean = true,
    /** Сутрешното известие за празници и имени дни ([org.chyavorec.app.notifications.DayNoticeWork]). */
    val dayNotice: DayNoticePrefs = DayNoticePrefs(),
    /** Приетите условия за BgGPT в ЯВОРА и дали се включва сам. Разговорът никога не се записва. */
    val yavora: YavoraConsent = YavoraConsent(),
    /** „Отчети за сривове“ към Firebase Crashlytics — само по избор на читателя. */
    val shareCrashes: Boolean = false,
    /** „Данни за бързодействието“ към Firebase Performance Monitoring — само по избор на читателя. */
    val sharePerformance: Boolean = false,
    /** Последно изтеглените дистанционни настройки (вече проверени); без тях — обичайното поведение. */
    val remote: RemoteFlags = RemoteFlags.DEFAULT,
    /** Скритите с „×“ съобщения на „Начало“ ([RemoteFlags.banner], препоръчана версия). */
    val hiddenNotices: Set<String> = emptySet(),
)

/** Размер на шрифта в режим за четене (S/M/L/XL → мащаб на шрифта). */
enum class ReaderFontSize(val scale: Float) { S(0.9f), M(1f), L(1.15f), XL(1.3f) }

/**
 * „Размер на текста“ за цялото приложение: множител върху системния мащаб на шрифта
 * (Настройки → Изглед). Режимът за четене ([ReaderFontSize]) се умножава върху него.
 */
enum class TextScale(val factor: Float) { SMALL(0.9f), STANDARD(1f), LARGE(1.15f), XLARGE(1.3f) }

/** Поканата към читателя: „Член си и на читалището?“ ([SettingsStore.otherCardHintsDismissed]). */
const val OTHER_CARD_HINT_MEMBER = "member"
/** Поканата към члена: „Четеш и в библиотеката?“. */
const val OTHER_CARD_HINT_READER = "reader"

private const val MAX_MESSAGE_IDS = 300
/** Последните показани изпращания от Firebase. */
private const val MAX_PUSH_IDS = 100

/** Толкова се помни звънналото звънче — резервната задача може да дойде и с ден закъснение. */
private const val BELL_MEMORY_MS = 3 * 24 * 60 * 60 * 1000L
private const val MAX_BELLS = 20
/** Регистрацията във Firebase е махната (без теми). */
private const val PUSH_OFF = "off"
private const val MAX_PENDING_READS = 100
private const val MAX_TOMORROW_KEYS = 60
private const val MAX_HIDDEN_NOTICES = 20
/** Същият като [org.chyavorec.domain.model.Inbox.PERSONAL_PREFIX]. */
private const val PERSONAL_ID_PREFIX = org.chyavorec.domain.model.Inbox.PERSONAL_PREFIX

class SettingsStore(
    context: Context,
    /** Хранилището — едно за процеса; тестовете подават такова, което не може да пише. */
    private val store: DataStore<Preferences> = context.dataStore,
) : YavoraConsentStore {
    /**
     * Промяна, поискана от човека, не е записана (пълна памет) — коренът на приложението го казва. Старата стойност остава,
     * затова и превключвателят се връща на мястото си.
     */
    val writeFailures: SharedFlow<Unit> get() = failures
    private val failures = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /**
     * Запис, от който не зависи нищо друго: при пълна памет или грешка на диска — ред в дневника и `false`, а не срив на
     * екрана. [tell] = false — записът не е поискан от човека и не му се съобщава. Където „записано“ решава нещо (`claim…`,
     * показаните известия, чий е оставеният дневник), се вика [edit] и грешката стига до извикалия.
     */
    private suspend fun save(tell: Boolean = true, change: suspend (MutablePreferences) -> Unit): Boolean =
        store.save("settings", change).also { saved -> if (!saved && tell) failures.tryEmit(Unit) }

    private object Keys {
        val onboarding = booleanPreferencesKey("onboarding_done")
        val theme = stringPreferencesKey("theme_mode")
        val themeStyle = stringPreferencesKey("theme_style")
        val dynamic = booleanPreferencesKey("dynamic_color")
        val notifyNews = booleanPreferencesKey("notify_news")
        val notifyEvents = booleanPreferencesKey("notify_events")
        val notifyLoans = booleanPreferencesKey("notify_loans")
        val notifyLibrary = booleanPreferencesKey("notify_library")
        val lastNewsId = stringPreferencesKey("last_news_id")
        val seenNewsIds = stringPreferencesKey("seen_news_ids")
        val notifiedLoans = stringSetPreferencesKey("notified_loans")
        val loanNotificationLog = stringSetPreferencesKey("loan_notification_log")
        val renewWatch = stringSetPreferencesKey("renew_watch")
        val renewNotified = stringSetPreferencesKey("renew_notified")
        val recentSearches = stringPreferencesKey("recent_searches")
        val lastBackgroundSync = longPreferencesKey("last_bg_sync")
        val autoUpdate = booleanPreferencesKey("auto_update")
        val lastUpdateCheck = longPreferencesKey("last_update_check")
        val notifiedUpdate = intPreferencesKey("notified_update_code")
        val snoozedUpdate = intPreferencesKey("snoozed_update_code")
        val snoozedUntil = longPreferencesKey("snoozed_update_until")
        val pendingWhatsNew = stringPreferencesKey("pending_whats_new")
        val notifyMessages = booleanPreferencesKey("notify_messages")
        val pushTest = booleanPreferencesKey("push_test_device")
        val pushTopics = stringPreferencesKey("push_topics")
        val pushTopicsAt = longPreferencesKey("push_topics_at")
        val pushRegistration = stringPreferencesKey("push_registration")
        val pushHandled = stringPreferencesKey("push_handled")
        val readMessages = stringSetPreferencesKey("read_messages")
        val notifiedMessages = stringSetPreferencesKey("notified_messages")
        val messagesInitialized = booleanPreferencesKey("messages_initialized")
        val personalMessagesInitialized = booleanPreferencesKey("personal_messages_initialized")
        val personalReadPending = stringSetPreferencesKey("personal_read_pending")
        val introShown = booleanPreferencesKey("intro_shown")
        val coversOnline = booleanPreferencesKey("covers_online")
        val coversWifiOnly = booleanPreferencesKey("covers_wifi_only")
        val seasonal = booleanPreferencesKey("seasonal_decor")
        val dismissedOccasion = stringPreferencesKey("dismissed_occasion")
        val notificationPermissionAsked = booleanPreferencesKey("notification_permission_asked")
        val cardTilePromptDone = booleanPreferencesKey("card_tile_prompt_done")
        val memberTilePromptDone = booleanPreferencesKey("member_tile_prompt_done")
        val otherCardHintDismissed = stringSetPreferencesKey("other_card_hint_dismissed")
        val catalogShelf = booleanPreferencesKey("catalog_shelf")
        val shakeSurprise = booleanPreferencesKey("shake_surprise")
        val readerFontSize = stringPreferencesKey("reader_font_size")
        val readerNarrow = booleanPreferencesKey("reader_narrow")
        val textScale = stringPreferencesKey("text_scale")
        val loanReminderPlan = stringSetPreferencesKey("loan_reminder_plan")
        val loanReminderPlanVersion = intPreferencesKey("loan_reminder_plan_version")
        val loanReminderTimes = stringSetPreferencesKey("loan_reminder_times")
        val eventBellsRung = stringPreferencesKey("event_bells_rung")
        val morningSync = booleanPreferencesKey("morning_sync")
        val lastWakeAlarm = longPreferencesKey("last_wake_alarm")
        val returnStampKnown = stringSetPreferencesKey("return_stamp_known")
        val returnStampPending = stringSetPreferencesKey("return_stamp_pending")
        val returnStampDone = stringSetPreferencesKey("return_stamp_done")
        val backgroundSetup = stringPreferencesKey("background_setup")
        val lastAppOpen = longPreferencesKey("last_app_open")
        val messagePollAt = longPreferencesKey("message_poll_at")
        val messagePollInterval = longPreferencesKey("message_poll_interval")
        val messagesSignature = stringPreferencesKey("messages_signature")
        val readerTraces = booleanPreferencesKey("reader_traces")
        val tracesOwner = stringPreferencesKey("reader_traces_owner")
        val keptDiaryOwner = stringPreferencesKey("kept_diary_owner")
        val readerHttpCacheEvicted = booleanPreferencesKey("reader_http_cache_evicted")
        val catalogHttpCacheEvicted = booleanPreferencesKey("catalog_http_cache_evicted")
        val passwordManagerUsed = booleanPreferencesKey("password_manager_used")
        val requireUnlock = booleanPreferencesKey("require_unlock")
        val weeklyDigest = booleanPreferencesKey("weekly_digest")
        val digestSections = stringSetPreferencesKey("digest_sections")
        val digestBaseline = longPreferencesKey("digest_baseline")
        val digestLastSlot = longPreferencesKey("digest_last_slot")
        val digestShown = stringPreferencesKey("digest_shown")
        val tomorrowReminder = booleanPreferencesKey("tomorrow_reminder")
        val tomorrowReminded = stringSetPreferencesKey("tomorrow_reminded")
        val cardIssueShown = booleanPreferencesKey("card_issue_shown")
        val notifyMemberDues = booleanPreferencesKey("notify_member_dues")
        /** „година:брой“ — колко напомняния за членския внос са показани за годината (без лични данни). */
        val memberDuesReminded = stringPreferencesKey("member_dues_reminded")
        val notifyReaderCard = booleanPreferencesKey("notify_reader_card")
        /** „дата:дни“ — последното показано напомняне, че картата изтича; изчиства се при изход. */
        val cardExpiryReminded = stringPreferencesKey("card_expiry_reminded")
        val noticeHolidays = booleanPreferencesKey("notice_holidays")
        val noticeNameDays = booleanPreferencesKey("notice_name_days")
        val noticeOnlyMine = booleanPreferencesKey("notice_only_mine")
        /** „Моите хора“ — по едно име на ред. */
        val noticePeople = stringPreferencesKey("notice_people")
        /** Денят, за който е поставена алармата (ГГГГ-ММ-ДД), и последните показани дни (по един на ред). */
        val dayNoticePlanned = stringPreferencesKey("day_notice_planned")
        val dayNoticeShown = stringPreferencesKey("day_notice_shown")
        val yavoraTerms = stringPreferencesKey("yavora_terms")
        val yavoraAuto = booleanPreferencesKey("yavora_auto")
        val yavoraOnlyBgGpt = booleanPreferencesKey("yavora_only_bggpt")
        val shareCrashes = booleanPreferencesKey("share_crashes")
        val sharePerformance = booleanPreferencesKey("share_performance")
        val remote = stringPreferencesKey("remote_config")
        val remoteAt = longPreferencesKey("remote_config_at")
        val remoteTriedAt = longPreferencesKey("remote_config_tried_at")
        /** По едно на ред, последното скрито — най-долу. */
        val hiddenNotices = stringPreferencesKey("hidden_notices")
    }

    val settings: Flow<AppSettings> = store.data.map { p ->
        AppSettings(
            onboardingDone = p[Keys.onboarding] ?: false,
            themeMode = p[Keys.theme]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            themeStyle = ThemeStyle.decode(p[Keys.themeStyle]),
            dynamicColor = p[Keys.dynamic] ?: false,
            notifyNews = p[Keys.notifyNews] ?: true,
            notifyEvents = p[Keys.notifyEvents] ?: true,
            notifyLoans = p[Keys.notifyLoans] ?: true,
            notifyLibrary = p[Keys.notifyLibrary] ?: true,
            lastNewsId = p[Keys.lastNewsId],
            autoUpdate = p[Keys.autoUpdate] ?: true,
            notifyMessages = p[Keys.notifyMessages] ?: true,
            introShown = p[Keys.introShown] ?: false,
            coversOnline = p[Keys.coversOnline] ?: true,
            coversWifiOnly = p[Keys.coversWifiOnly] ?: false,
            seasonal = p[Keys.seasonal] ?: true,
            catalogShelf = p[Keys.catalogShelf] ?: false,
            shakeSurprise = p[Keys.shakeSurprise],
            readerFontSize = p[Keys.readerFontSize]?.let { runCatching { ReaderFontSize.valueOf(it) }.getOrNull() } ?: ReaderFontSize.M,
            readerNarrow = p[Keys.readerNarrow] ?: false,
            textScale = p[Keys.textScale]?.let { runCatching { TextScale.valueOf(it) }.getOrNull() } ?: TextScale.STANDARD,
            requireUnlock = p[Keys.requireUnlock] ?: false,
            weeklyDigest = p[Keys.weeklyDigest] ?: false,
            digestSections = p[Keys.digestSections].orEmpty(),
            tomorrowReminder = p[Keys.tomorrowReminder] ?: false,
            notifyMemberDues = p[Keys.notifyMemberDues] ?: true,
            notifyReaderCard = p[Keys.notifyReaderCard] ?: true,
            dayNotice = DayNoticePrefs(
                holidays = p[Keys.noticeHolidays] ?: true,
                nameDays = p[Keys.noticeNameDays] ?: true,
                onlyMine = p[Keys.noticeOnlyMine] ?: false,
                people = NoticePeople.sanitize(p[Keys.noticePeople]?.split('\n').orEmpty()),
            ),
            yavora = YavoraConsent(terms = p[Keys.yavoraTerms], auto = p[Keys.yavoraAuto] ?: true, onlyBgGpt = p[Keys.yavoraOnlyBgGpt] ?: false),
            shareCrashes = p[Keys.shareCrashes] ?: false,
            sharePerformance = p[Keys.sharePerformance] ?: false,
            remote = remoteFlags(p[Keys.remote]),
            hiddenNotices = p[Keys.hiddenNotices]?.split('\n')?.toSet().orEmpty(),
        )
    }

    /** Разчетените дистанционни настройки — веднъж за всеки нов запис, а не при всяка промяна на настройка. */
    @Volatile private var parsedRemote: Pair<String?, RemoteFlags> = null to RemoteFlags.DEFAULT
    private fun remoteFlags(raw: String?): RemoteFlags {
        val known = parsedRemote
        return if (known.first == raw) known.second else RemoteFlags.decode(raw).also { parsedRemote = raw to it }
    }

    suspend fun setShareCrashes(on: Boolean) = save { it[Keys.shareCrashes] = on }
    suspend fun setSharePerformance(on: Boolean) = save { it[Keys.sharePerformance] = on }

    /** Кога дистанционните настройки са изтеглени успешно и кога последно е опитано (0 — никога). */
    suspend fun remoteTimes(): Pair<Long, Long> = store.data.first().let { (it[Keys.remoteAt] ?: 0L) to (it[Keys.remoteTriedAt] ?: 0L) }
    suspend fun setRemoteTried(at: Long) = store.edit { it[Keys.remoteTriedAt] = at }
    suspend fun setRemote(raw: String, at: Long) = store.edit { it[Keys.remote] = raw; it[Keys.remoteAt] = at }

    suspend fun hideNotice(key: String) = save {
        val kept = it[Keys.hiddenNotices]?.split('\n').orEmpty().filter { k -> k != key }
        it[Keys.hiddenNotices] = (kept + key).takeLast(MAX_HIDDEN_NOTICES).joinToString("\n")
    }

    suspend fun current(): AppSettings = settings.first()

    override val yavoraConsent: Flow<YavoraConsent> = settings.map { it.yavora }.distinctUntilChanged()
    override suspend fun acceptYavoraTerms(terms: String, onlyBgGpt: Boolean): Boolean =
        save { it[Keys.yavoraTerms] = terms; it[Keys.yavoraOnlyBgGpt] = onlyBgGpt }
    override suspend fun withdrawYavoraTerms(): Boolean = save { it.remove(Keys.yavoraTerms); it.remove(Keys.yavoraOnlyBgGpt) }
    override suspend fun setYavoraAuto(on: Boolean) { save { it[Keys.yavoraAuto] = on } }

    suspend fun setOnboardingDone() = save { it[Keys.onboarding] = true }
    suspend fun setTheme(mode: ThemeMode) = save { it[Keys.theme] = mode.name }
    suspend fun setThemeStyle(style: ThemeStyle) = save { it[Keys.themeStyle] = style.encode() }
    suspend fun setDynamicColor(on: Boolean) = save { it[Keys.dynamic] = on }
    suspend fun setNotifyNews(on: Boolean) = save { it[Keys.notifyNews] = on }
    suspend fun setNotifyEvents(on: Boolean) = save { it[Keys.notifyEvents] = on }
    suspend fun setNotifyLoans(on: Boolean) = save { it[Keys.notifyLoans] = on }
    suspend fun setNotifyLibrary(on: Boolean) = save { it[Keys.notifyLibrary] = on }
    suspend fun setNotifyMemberDues(on: Boolean) = save { it[Keys.notifyMemberDues] = on }

    suspend fun setNotifyReaderCard(on: Boolean) = save { it[Keys.notifyReaderCard] = on }

    /** Последното показано напомняне, че читателската карта изтича. */
    suspend fun cardExpiryReminded(): org.chyavorec.domain.model.CardExpiryReminder.Sent? =
        org.chyavorec.domain.model.CardExpiryReminder.Sent.decode(store.data.first()[Keys.cardExpiryReminded])

    suspend fun setCardExpiryReminded(sent: org.chyavorec.domain.model.CardExpiryReminder.Sent) =
        store.edit { it[Keys.cardExpiryReminded] = sent.encode() }

    /** Колко напомняния за членския внос за [year] е видял членът с номер [member] на този телефон. */
    suspend fun memberDuesReminded(year: Int, member: String): Int =
        DuesReminded.count(store.data.first()[Keys.memberDuesReminded], year, member)

    suspend fun setMemberDuesReminded(year: Int, member: String, count: Int) =
        store.edit { it[Keys.memberDuesReminded] = DuesReminded.with(it[Keys.memberDuesReminded], year, member, count) }
    suspend fun setLastNewsId(id: String) = store.edit { it[Keys.lastNewsId] = id }

    /** Видените новини (най-новите първи, [org.chyavorec.domain.model.NewArticles]); `null` — още няма такъв списък. */
    suspend fun seenNewsIds(): List<String>? =
        store.data.first()[Keys.seenNewsIds]?.split('\n')?.filter { it.isNotEmpty() }
    suspend fun setSeenNewsIds(ids: List<String>) = store.edit { it[Keys.seenNewsIds] = ids.joinToString("\n") }
    suspend fun setLastBackgroundSync(millis: Long) = store.edit { it[Keys.lastBackgroundSync] = millis }

    /** Кога за последно е минала успешно стъпка [step] на фоновата синхронизация (0 = никога). */
    suspend fun lastSyncStep(step: String): Long = store.data.first()[longPreferencesKey("bg_step_$step")] ?: 0L
    suspend fun setLastSyncStep(step: String, millis: Long) = store.edit { it[longPreferencesKey("bg_step_$step")] = millis }

    suspend fun setAutoUpdate(on: Boolean) = save { it[Keys.autoUpdate] = on }
    val lastUpdateCheck: Flow<Long> = store.data.map { it[Keys.lastUpdateCheck] ?: 0L }
    suspend fun setLastUpdateCheck(millis: Long) = save(tell = false) { it[Keys.lastUpdateCheck] = millis }
    suspend fun notifiedUpdateCode(): Int = store.data.first()[Keys.notifiedUpdate] ?: 0
    suspend fun setNotifiedUpdateCode(code: Int) = save(tell = false) { it[Keys.notifiedUpdate] = code }
    suspend fun snoozeUpdate(code: Int, untilMillis: Long) = save(tell = false) {
        it[Keys.snoozedUpdate] = code
        it[Keys.snoozedUntil] = untilMillis
    }
    suspend fun updateSnoozed(code: Int, nowMillis: Long): Boolean {
        val p = store.data.first()
        return p[Keys.snoozedUpdate] == code && (p[Keys.snoozedUntil] ?: 0L) > nowMillis
    }

    /** „Какво ново“ на инсталиращата се версия (JSON, виж AppUpdater) — показва се веднъж след обновяването. */
    suspend fun pendingWhatsNew(): String? = store.data.first()[Keys.pendingWhatsNew]
    suspend fun setPendingWhatsNew(value: String?) = save(tell = false) {
        if (value == null) it.remove(Keys.pendingWhatsNew) else it[Keys.pendingWhatsNew] = value
    }

    suspend fun setIntroShown() = save(tell = false) { it[Keys.introShown] = true }
    suspend fun setCoversOnline(on: Boolean) = save { it[Keys.coversOnline] = on }
    suspend fun setCoversWifiOnly(on: Boolean) = save { it[Keys.coversWifiOnly] = on }
    suspend fun setSeasonal(on: Boolean) = save { it[Keys.seasonal] = on }
    /** Скритият с „×“ празничен поздрав — `ГГГГ-ММ-ДД|id`; на следващия ден вече не важи. */
    val dismissedOccasion: Flow<String?> = store.data.map { it[Keys.dismissedOccasion] }
    suspend fun setDismissedOccasion(key: String) = save { it[Keys.dismissedOccasion] = key }
    /** Разрешението за известия (Android 13+) е поискано веднъж след въведението — не се пита отново. */
    suspend fun notificationPermissionAsked(): Boolean = store.data.first()[Keys.notificationPermissionAsked] ?: false
    suspend fun setNotificationPermissionAsked() = save(tell = false) { it[Keys.notificationPermissionAsked] = true }
    /** „Добави в бързите настройки“ под картата — отговорено в системния диалог или скрито с „×“; не се предлага отново. */
    val cardTilePromptDone: Flow<Boolean> = store.data.map { it[Keys.cardTilePromptDone] ?: false }
    suspend fun setCardTilePromptDone(done: Boolean = true) = save { it[Keys.cardTilePromptDone] = done }
    /** Предложението „Добави в бързите настройки“ за плочката на членската карта — вече отговорено. */
    val memberTilePromptDone: Flow<Boolean> = store.data.map { it[Keys.memberTilePromptDone] ?: false }
    suspend fun setMemberTilePromptDone(done: Boolean = true) = save { it[Keys.memberTilePromptDone] = done }
    /**
     * „Имаш и другата карта?“ в „Моето“ — поканите, скрити с „×“ ([OTHER_CARD_HINT_MEMBER],
     * [OTHER_CARD_HINT_READER]). Само на телефона; не се предлагат отново.
     */
    val otherCardHintsDismissed: Flow<Set<String>> = store.data.map { it[Keys.otherCardHintDismissed] ?: emptySet() }
    suspend fun dismissOtherCardHint(kind: String) = save {
        it[Keys.otherCardHintDismissed] = (it[Keys.otherCardHintDismissed] ?: emptySet()) + kind
    }
    suspend fun setCatalogShelf(on: Boolean) = save { it[Keys.catalogShelf] = on }
    suspend fun setShakeSurprise(on: Boolean) = save { it[Keys.shakeSurprise] = on }
    /** Подразбиращата се стойност — само ако още не е избрана (първото ползване). */
    suspend fun initShakeSurprise(on: Boolean) = save(tell = false) { if (it[Keys.shakeSurprise] == null) it[Keys.shakeSurprise] = on }
    suspend fun setReaderFontSize(size: ReaderFontSize) = save { it[Keys.readerFontSize] = size.name }
    suspend fun setReaderNarrow(on: Boolean) = save { it[Keys.readerNarrow] = on }
    suspend fun setTextScale(scale: TextScale) = save { it[Keys.textScale] = scale.name }
    suspend fun setRequireUnlock(on: Boolean) = save { it[Keys.requireUnlock] = on }
    suspend fun setNotifyMessages(on: Boolean) = save { it[Keys.notifyMessages] = on }
    val readMessageIds: Flow<Set<String>> = store.data.map { it[Keys.readMessages].orEmpty() }
    suspend fun readMessageIdsNow(): Set<String> = readMessageIds.first()
    /** Пазят се най-много [MAX_MESSAGE_IDS] идентификатора (старите отпадат). */
    suspend fun addReadMessages(ids: Collection<String>) = save(tell = false) {
        it[Keys.readMessages] = (it[Keys.readMessages].orEmpty() + ids).toList().takeLast(MAX_MESSAGE_IDS).toSet()
    }

    /** „Тестово устройство“ („Диагностика“): получава и пробните известия от админ панела. */
    val pushTestFlow: Flow<Boolean> = store.data.map { it[Keys.pushTest] ?: false }
    suspend fun pushTest(): Boolean = pushTestFlow.first()
    suspend fun setPushTest(on: Boolean) = save { it[Keys.pushTest] = on }

    /** Направеното във Firebase ([org.chyavorec.app.push.PushTopicSync]); `null` — никога или след нова регистрация. */
    suspend fun pushTopics(): PushState? {
        val p = store.data.first()
        val raw = p[Keys.pushTopics] ?: return null
        val ids = raw.removePrefix(PUSH_OFF).split(',').toSet()
        return PushState(PushTopic.entries.filter { it.id in ids }.toSet(), registered = !raw.startsWith(PUSH_OFF), at = p[Keys.pushTopicsAt] ?: 0L)
    }
    suspend fun setPushTopics(state: PushState?, atMillis: Long) = store.edit { p ->
        if (state == null) {
            p.remove(Keys.pushTopics)
            p.remove(Keys.pushTopicsAt)
        } else {
            p[Keys.pushTopics] = if (state.registered) state.topics.joinToString(",") { it.id } else PUSH_OFF
            p[Keys.pushTopicsAt] = atMillis
        }
    }

    /** Отпечатък на регистрацията във Firebase — да се познае сменената. */
    suspend fun pushRegistration(): String? = store.data.first()[Keys.pushRegistration]
    suspend fun setPushRegistration(mark: String) = store.edit { it[Keys.pushRegistration] = mark }

    /** Отбелязва изпращането като показано. @return false — вече е било (повторен опит на сървъра или на FCM). */
    suspend fun claimPush(sendId: String): Boolean {
        var fresh = false
        store.edit { p ->
            val seen = p[Keys.pushHandled]?.split('\n')?.filter { it.isNotEmpty() }.orEmpty()
            fresh = sendId !in seen
            if (fresh) p[Keys.pushHandled] = (seen + sendId).takeLast(MAX_PUSH_IDS).joinToString("\n")
        }
        return fresh
    }

    suspend fun notifiedMessageIds(): Set<String> = store.data.first()[Keys.notifiedMessages].orEmpty()
    /**
     * Добавя [ids] към известените (обединение, не замяна — съобщение, временно липсващо във файла,
     * не се известява повторно). Подадените се преместват най-отзад, за да не отпаднат първи при
     * ограничението [MAX_MESSAGE_IDS], докато още са във файла.
     */
    suspend fun setNotifiedMessages(ids: Set<String>) = store.edit {
        it[Keys.notifiedMessages] = ((it[Keys.notifiedMessages].orEmpty() - ids) + ids).toList().takeLast(MAX_MESSAGE_IDS).toSet()
    }
    suspend fun messagesInitialized(): Boolean = store.data.first()[Keys.messagesInitialized] ?: false
    suspend fun setMessagesInitialized() = store.edit { it[Keys.messagesInitialized] = true }

    /** Личните съобщения (от библиотеката) вече са били проверени поне веднъж след входа. */
    suspend fun personalMessagesInitialized(): Boolean = store.data.first()[Keys.personalMessagesInitialized] ?: false
    suspend fun setPersonalMessagesInitialized() = store.edit { it[Keys.personalMessagesInitialized] = true }

    /** Id-та (в InvLib) на лични съобщения, чието „прочетено“ още не е стигнало до сървъра. */
    suspend fun pendingPersonalReads(): Set<String> = store.data.first()[Keys.personalReadPending].orEmpty()
    suspend fun addPendingPersonalReads(ids: Collection<String>) = save(tell = false) {
        it[Keys.personalReadPending] = (it[Keys.personalReadPending].orEmpty() + ids).toList().takeLast(MAX_PENDING_READS).toSet()
    }
    suspend fun removePendingPersonalReads(ids: Collection<String>) = save(tell = false) {
        it[Keys.personalReadPending] = it[Keys.personalReadPending].orEmpty() - ids.toSet()
    }

    /** Кои заемания вече са получили известие за даден статус (ключ „loanId:STATUS“). */
    suspend fun notifiedLoans(): Set<String> = store.data.first()[Keys.notifiedLoans].orEmpty()
    suspend fun setNotifiedLoans(keys: Set<String>) = store.edit { it[Keys.notifiedLoans] = keys }

    /** Показани известия за заемания ([org.chyavorec.domain.model.LoanNotificationLog]). */
    suspend fun loanNotificationLog(): Set<String> = store.data.first()[Keys.loanNotificationLog].orEmpty()
    suspend fun addLoanNotification(entry: String, today: java.time.LocalDate) = store.edit {
        it[Keys.loanNotificationLog] = org.chyavorec.domain.model.LoanNotificationLog.add(it[Keys.loanNotificationLog].orEmpty(), entry, today)
    }

    /**
     * Чакащите удължавания и показаните отговори на библиотеката
     * ([org.chyavorec.domain.model.RenewOutcomes]); наблюдаваните `null` — още неизвестни.
     */
    suspend fun renewWatch(): Set<String>? = store.data.first()[Keys.renewWatch]
    suspend fun renewNotified(): Set<String> = store.data.first()[Keys.renewNotified].orEmpty()
    suspend fun setRenewState(watch: Set<String>, notified: Set<String>) = store.edit {
        it[Keys.renewWatch] = watch
        it[Keys.renewNotified] = notified
    }

    /**
     * Запомненият план на напомнянията за срок ([org.chyavorec.domain.model.LoanReminderSync]):
     * `null` — неизвестен, празен — нищо не е планирано.
     */
    suspend fun loanReminderPlan(): Set<String>? = store.data.first()[Keys.loanReminderPlan]

    /** Версията (versionCode), която е поставила задачите от плана; `null` — от 1.2.28 и по-старите. */
    suspend fun loanReminderPlanVersion(): Int? = store.data.first()[Keys.loanReminderPlanVersion]

    /** [times] — часовете на същите напомняния ([org.chyavorec.domain.model.LoanReminderTimes]), за алармата им. */
    suspend fun setLoanReminderPlan(plan: Set<String>, versionCode: Int? = null, times: Set<String> = emptySet()) = store.edit {
        it[Keys.loanReminderPlan] = plan
        it[Keys.loanReminderTimes] = times
        if (versionCode != null) it[Keys.loanReminderPlanVersion] = versionCode
    }

    /** Часовете на предстоящите напомняния за срок; `null` — планът е от версия, която не ги е пазила. */
    suspend fun loanReminderTimes(): Set<String>? = store.data.first()[Keys.loanReminderTimes]

    /** Фоновата проверка е намерила през нощта нещо за показване — сутринта тя тръгва от алармата. */
    suspend fun morningSync(): Boolean = store.data.first()[Keys.morningSync] ?: false
    suspend fun setMorningSync(waiting: Boolean) {
        if (morningSync() != waiting) save(tell = false) { if (waiting) it[Keys.morningSync] = true else it.remove(Keys.morningSync) }
    }

    /** Кога (ms) за последно е излязла аларма на приложението: отдавна неотварявано, следващата получава чак 24 часа след нея. */
    suspend fun lastWakeAlarm(): Long? = store.data.first()[Keys.lastWakeAlarm]
    suspend fun setLastWakeAlarm(at: Long) { save(tell = false) { it[Keys.lastWakeAlarm] = at } }

    /**
     * Звънчето на проявата [eventId] за момента [at] вече е звъняло: алармата и резервната задача са за един и същ
     * момент. Без [at] (задача от стара версия) — ако е звъняло през последните дни.
     */
    suspend fun eventBellRung(eventId: String, at: Long?): Boolean = bells(store.data.first()).any { it.second == eventId && (at == null || it.first == at) }

    suspend fun addEventBellRung(eventId: String, at: Long, now: Long) = store.edit { p ->
        setBells(p, (bells(p).filter { now - it.first < BELL_MEMORY_MS } + (at to eventId)).takeLast(MAX_BELLS))
    }

    /** Звънчето на [eventId] е поставено пак: напомнило е по-рано днес (единствената аларма за деня), но в часа си ще звънне отново. */
    suspend fun forgetEventBellRung(eventId: String) = save(tell = false) { p -> setBells(p, bells(p).filter { it.second != eventId }) }

    private fun setBells(p: MutablePreferences, bells: List<Pair<Long, String>>) {
        if (bells.isEmpty()) p.remove(Keys.eventBellsRung) else p[Keys.eventBellsRung] = bells.joinToString("\n") { "${it.first} ${it.second}" }
    }

    /** Записите „момент проява“, най-старият — първи. */
    private fun bells(p: Preferences): List<Pair<Long, String>> = p[Keys.eventBellsRung]?.split('\n').orEmpty()
        .mapNotNull { line -> line.substringBefore(' ').toLongOrNull()?.let { it to line.substringAfter(' ') } }

    /**
     * Печатът „Върната“ ([org.chyavorec.domain.model.ReturnStamps]): прочита състоянието, прилага [block]
     * и го записва в една атомарна транзакция — само идентификатори на заемания, без заглавия.
     */
    suspend fun <R> updateReturnStamps(block: (org.chyavorec.domain.model.ReturnStamps.State) -> Pair<org.chyavorec.domain.model.ReturnStamps.State, R>): R {
        var out: Any? = null
        store.edit {
            val (next, result) = block(returnStampsOf(it))
            val known = next.known
            if (known != null) it[Keys.returnStampKnown] = known else it.remove(Keys.returnStampKnown)
            it[Keys.returnStampPending] = org.chyavorec.domain.model.ReturnStamps.encode(next.pending)
            it[Keys.returnStampDone] = org.chyavorec.domain.model.ReturnStamps.encode(next.done)
            out = result
        }
        @Suppress("UNCHECKED_CAST")
        return out as R
    }

    /** Текущото състояние на печатите — без запис. */
    suspend fun returnStamps(): org.chyavorec.domain.model.ReturnStamps.State = returnStampsOf(store.data.first())

    private fun returnStampsOf(p: Preferences) = org.chyavorec.domain.model.ReturnStamps.State(
        known = p[Keys.returnStampKnown],
        pending = org.chyavorec.domain.model.ReturnStamps.decode(p[Keys.returnStampPending]),
        done = org.chyavorec.domain.model.ReturnStamps.decode(p[Keys.returnStampDone]),
    )

    /** „версия:език“, за която периодичните задачи и каналите за известия вече са настроени. */
    suspend fun backgroundSetup(): String? = store.data.first()[Keys.backgroundSetup]
    suspend fun setBackgroundSetup(stamp: String) = store.edit { it[Keys.backgroundSetup] = stamp }

    /** Състоянието на фоновата проверка за съобщения ([org.chyavorec.domain.model.MessagePollPolicy]). */
    data class MessagePoll(val lastOpen: Long, val lastPoll: Long, val interval: Long, val signature: String?)

    suspend fun messagePoll(): MessagePoll = store.data.first().let(::messagePollOf)

    private fun messagePollOf(p: Preferences) =
        MessagePoll(p[Keys.lastAppOpen] ?: 0L, p[Keys.messagePollAt] ?: 0L, p[Keys.messagePollInterval] ?: 0L, p[Keys.messagesSignature])

    /** След успешна проверка: кога, следващият интервал и отпечатъкът на съобщенията. */
    suspend fun setMessagePoll(at: Long, interval: Long, signature: String) = store.edit {
        it[Keys.messagePollAt] = at
        it[Keys.messagePollInterval] = interval
        it[Keys.messagesSignature] = signature
    }

    /**
     * Като [setMessagePoll], но интервалът се смята в същата транзакция от ЗАПИСАНОТО в момента
     * ([interval] получава него) — отваряне на приложението по време на заявката не се презаписва.
     */
    suspend fun recordMessagePoll(at: Long, signature: String, interval: (stored: MessagePoll) -> Long) = store.edit {
        val next = interval(messagePollOf(it))
        it[Keys.messagePollAt] = at
        it[Keys.messagePollInterval] = next
        it[Keys.messagesSignature] = signature
    }

    /** Без запомнено отваряне (напр. след обновяване) — 14-дневният срок започва оттук. */
    suspend fun setLastAppOpenIfMissing(millis: Long) = save(tell = false) {
        if (it[Keys.lastAppOpen] == null) it[Keys.lastAppOpen] = millis
    }

    /**
     * Приложението е отворено: проверките за съобщения отново на най-краткия интервал.
     * Записва се най-много веднъж на [minGapMillis] (DataStore не пише непроменени данни).
     */
    suspend fun markAppOpened(millis: Long, baseInterval: Long, minGapMillis: Long) = save(tell = false) {
        val last = it[Keys.lastAppOpen] ?: 0L
        if (last > millis || millis - last >= minGapMillis) it[Keys.lastAppOpen] = millis
        if ((it[Keys.messagePollInterval] ?: baseInterval) != baseInterval) it[Keys.messagePollInterval] = baseInterval
    }

    val recentSearches: Flow<List<String>> = store.data.map { p ->
        p[Keys.recentSearches]?.split('\u001F')?.filter { it.isNotBlank() }.orEmpty()
    }

    suspend fun addRecentSearch(query: String) {
        val q = query.trim().take(80)
        if (q.length < 2) return
        save(tell = false) { p ->
            val list = p[Keys.recentSearches]?.split('\u001F')?.filter { it.isNotBlank() }.orEmpty()
            p[Keys.recentSearches] = (listOf(q) + list.filterNot { it.equals(q, ignoreCase = true) }).take(10).joinToString("\u001F")
        }
    }

    suspend fun clearRecentSearches() = save { it.remove(Keys.recentSearches) }

    /** „Отмени“ след изчистването: изчистените търсения се връщат след добавените междувременно. */
    suspend fun restoreRecentSearches(cleared: List<String>) = save { p ->
        val now = p[Keys.recentSearches]?.split('\u001F')?.filter { it.isNotBlank() }.orEmpty()
        val merged = (now + cleared.filterNot { q -> now.any { it.equals(q, ignoreCase = true) } }).take(10)
        if (merged.isNotEmpty()) p[Keys.recentSearches] = merged.joinToString("\u001F")
    }

    /**
     * Имало е вход, чиито следи (известия, напомняния, настройките по-долу) още не са изчистени.
     * Пази се на диска: при „не ме помни“ и спрян процес следващият старт е без сесия, но
     * следите на предишния читател трябва да се изчистят.
     */
    suspend fun readerTraces(): Boolean = store.data.first()[Keys.readerTraces] ?: false

    /** [owner] — отпечатъкът на влезлия ([KeptDiary.ownerKey]): при изход, който не е по негово желание, се знае чий е дневникът. */
    suspend fun setReaderTraces(on: Boolean, owner: String? = null) = store.edit {
        it[Keys.readerTraces] = on
        if (!on) it.remove(Keys.tracesOwner) else if (owner != null) it[Keys.tracesOwner] = owner
    }

    /** Чии са следите на телефона ([setReaderTraces]); `null` — няма или са от версия, която не го е помнила. */
    suspend fun tracesOwner(): String? = store.data.first()[Keys.tracesOwner]

    /**
     * Читателският дневник е оставен на телефона (изборът в потвърждението на „Изход“ или изтекла сесия) — чий е:
     * отпечатък на читателя ([KeptDiary.ownerKey]), не самият номер. При следващ вход на друг
     * читател дневникът се трие; `null` — нищо не е оставено.
     */
    suspend fun keptDiaryOwner(): String? = store.data.first()[Keys.keptDiaryOwner]
    suspend fun setKeptDiaryOwner(owner: String?) = store.edit {
        if (owner == null) it.remove(Keys.keptDiaryOwner) else it[Keys.keptDiaryOwner] = owner
    }

    /**
     * „Картата се издава“ (анимацията при първия вход с читателски номер): `true` само при първото
     * извикване на телефона — то записва ключа, всяко следващо (и след изход) връща `false`.
     */
    suspend fun claimCardIssue(): Boolean {
        var first = false
        store.edit {
            first = it[Keys.cardIssueShown] == null
            it[Keys.cardIssueShown] = true
        }
        return first
    }

    /** Тестовете: като на нов телефон — анимацията още не е показвана. */
    internal suspend fun forgetCardIssue() { store.edit { it.remove(Keys.cardIssueShown) } }

    /**
     * Надграждане от версия без анимацията: читателят вече е влизал ([signedIn] — сесия сега, или
     * следа от по-ранен вход: запазен вход в мениджъра на пароли, оставен дневник) — анимацията
     * не му се показва и при следващ вход. Без следа — нищо (първият вход тепърва предстои).
     */
    suspend fun markCardIssueSeenIfReturning(signedIn: Boolean) {
        store.edit {
            if (it[Keys.cardIssueShown] != null) return@edit
            if (signedIn || it[Keys.passwordManagerUsed] == true || it[Keys.keptDiaryOwner] != null) it[Keys.cardIssueShown] = true
        }
    }

    /** Еднократно: старите отговори на моста са изтрити от HTTP кеша (преди него нямаше `no-store`). */
    suspend fun readerHttpCacheEvicted(): Boolean = store.data.first()[Keys.readerHttpCacheEvicted] ?: false
    suspend fun setReaderHttpCacheEvicted() = store.edit { it[Keys.readerHttpCacheEvicted] = true }

    /** Еднократно: копията на katalog.json от по-старите версии са изтрити от HTTP кеша. */
    suspend fun catalogHttpCacheEvicted(): Boolean = store.data.first()[Keys.catalogHttpCacheEvicted] ?: false
    suspend fun setCatalogHttpCacheEvicted() { store.edit { it[Keys.catalogHttpCacheEvicted] = true } }

    /**
     * Вход от приложението е запазван в мениджъра на пароли (самите данни са в него, не тук) —
     * само тогава екранът за вход го пита при отваряне (иначе без системен прозорец всеки път).
     */
    suspend fun passwordManagerUsed(): Boolean = store.data.first()[Keys.passwordManagerUsed] ?: false
    suspend fun setPasswordManagerUsed(on: Boolean) { save(tell = false) { it[Keys.passwordManagerUsed] = on } }

    // --- Седмичен преглед „Тази седмица в Яворец“ и напомняне „Утре“ (виж WeeklyDigestStep) ---

    /**
     * Включва прегледа: записва начална точка (сега) — първият преглед идва едва със следващия слот
     * и брои „нови“ само СЛЕД нея, затова включването не залива с вече познатото. Изключването
     * забравя състоянието (следващото включване пак е „първо“).
     */
    suspend fun setWeeklyDigest(on: Boolean, nowMillis: Long, slotMillis: Long) = save {
        it[Keys.weeklyDigest] = on
        if (on) {
            it[Keys.digestBaseline] = nowMillis
            it[Keys.digestLastSlot] = slotMillis
        } else {
            it.remove(Keys.digestBaseline)
            it.remove(Keys.digestLastSlot)
        }
        // Ново включване (и изключване) е „първо“: без вече показано.
        it.remove(Keys.digestShown)
    }

    suspend fun setDigestSections(sections: Set<String>) = save { it[Keys.digestSections] = sections }

    /** Началната точка и последният обработен слот на прегледа ([org.chyavorec.domain.model.WeeklyDigest.State]). */
    suspend fun digestState(): org.chyavorec.domain.model.WeeklyDigest.State = store.data.first().let {
        org.chyavorec.domain.model.WeeklyDigest.State(it[Keys.digestBaseline], it[Keys.digestLastSlot])
    }

    /**
     * След обработен слот: [baselineMillis] се сменя само ако е подаден (при показан/празен преглед).
     * [shown] — ключовете на вече показаното (виж [digestShown]); без него — непроменени. [resetShown] —
     * начална точка без история (първо пускане): следващият преглед е „първи“.
     */
    suspend fun markDigestSlot(slotMillis: Long, baselineMillis: Long? = null, shown: List<String>? = null, resetShown: Boolean = false) = store.edit {
        it[Keys.digestLastSlot] = slotMillis
        if (baselineMillis != null) it[Keys.digestBaseline] = baselineMillis
        if (resetShown) it.remove(Keys.digestShown)
        if (shown != null) it[Keys.digestShown] = shown.joinToString("\n") { k -> k.replace('\n', ' ') }
    }

    /**
     * Ключовете на новините и книгите, показани в предишните прегледи (подредени, най-новите накрая;
     * най-много [org.chyavorec.domain.model.WeeklyDigest.MAX_SHOWN]). `null` — още не е показван преглед
     * от това включване: първият преглед брои само СЛЕД началната точка (без наводняване).
     */
    suspend fun digestShown(): List<String>? = store.data.first()[Keys.digestShown]?.split('\n')?.filter { it.isNotEmpty() }

    suspend fun setTomorrowReminder(on: Boolean) = save { it[Keys.tomorrowReminder] = on }
    suspend fun tomorrowReminded(): Set<String> = store.data.first()[Keys.tomorrowReminded].orEmpty()

    /** Запомня напомнените събития („id|дата“); най-много [MAX_TOMORROW_KEYS] (старите отпадат). */
    suspend fun addTomorrowReminded(keys: Collection<String>) = store.edit {
        it[Keys.tomorrowReminded] = (it[Keys.tomorrowReminded].orEmpty() + keys).toList().takeLast(MAX_TOMORROW_KEYS).toSet()
    }

    // --- Празници и имени дни, 8:00 (виж DayNoticeWork) ---

    suspend fun setNoticeHolidays(on: Boolean) = save { it[Keys.noticeHolidays] = on }
    suspend fun setNoticeNameDays(on: Boolean) = save { it[Keys.noticeNameDays] = on }
    suspend fun setNoticeOnlyMine(on: Boolean) = save { it[Keys.noticeOnlyMine] = on }

    /** „Моите хора“; празен списък — ключът се маха. Изходът на читателя не го пипа ([clearPersonal]). */
    suspend fun setNoticePeople(people: List<String>) = save {
        val clean = NoticePeople.sanitize(people)
        if (clean.isEmpty()) it.remove(Keys.noticePeople) else it[Keys.noticePeople] = clean.joinToString("\n")
    }

    /** За кой ден е поставена алармата; `null` — не е планирано (изключено, без разрешение, нова инсталация). */
    suspend fun dayNoticePlanned(): LocalDate? = store.data.first()[Keys.dayNoticePlanned]?.let(::parseDay)
    suspend fun setDayNoticePlanned(date: LocalDate?) = store.edit {
        if (date == null) it.remove(Keys.dayNoticePlanned) else it[Keys.dayNoticePlanned] = date.toString()
    }

    /** Дните, за които известието вече е показано (последните [DayNoticePlan.MAX_SHOWN]). */
    suspend fun dayNoticeShown(): Set<LocalDate> = shownDays(store.data.first())

    /** Отбелязва [date] като показан; `false` — вече е бил (в една транзакция — никога два пъти). */
    suspend fun claimDayNotice(date: LocalDate): Boolean {
        var first = false
        store.edit {
            val shown = shownDays(it)
            first = date !in shown
            if (first) it[Keys.dayNoticeShown] = DayNoticePlan.remember(shown, date).joinToString("\n")
        }
        return first
    }

    /** Тестовете: като на нов телефон — нищо не е планирано и показвано. */
    internal suspend fun forgetDayNotices() { store.edit { it.remove(Keys.dayNoticePlanned); it.remove(Keys.dayNoticeShown) } }

    private fun shownDays(p: Preferences): Set<LocalDate> = p[Keys.dayNoticeShown]?.split('\n')?.mapNotNull(::parseDay).orEmpty().toSet()
    private fun parseDay(s: String): LocalDate? = runCatching { LocalDate.parse(s) }.getOrNull()

    /**
     * Изчистване на личните следи (история на търсенето, известия за заемания,
     * следите от личните съобщения: прочетени/известени „p:“ id-та и чакащите „прочетено“).
     */
    suspend fun clearPersonal() = store.edit {
        it.remove(Keys.recentSearches)
        it.remove(Keys.notifiedLoans)
        it.remove(Keys.loanNotificationLog)
        it.remove(Keys.cardExpiryReminded)
        it.remove(Keys.renewWatch)
        it.remove(Keys.renewNotified)
        it.remove(Keys.returnStampKnown)
        it.remove(Keys.returnStampPending)
        it.remove(Keys.returnStampDone)
        it.remove(Keys.personalReadPending)
        it.remove(Keys.personalMessagesInitialized)
        it[Keys.readMessages] = it[Keys.readMessages].orEmpty().filterNot { id -> id.startsWith(PERSONAL_ID_PREFIX) }.toSet()
        it[Keys.notifiedMessages] = it[Keys.notifiedMessages].orEmpty().filterNot { id -> id.startsWith(PERSONAL_ID_PREFIX) }.toSet()
    }
}
