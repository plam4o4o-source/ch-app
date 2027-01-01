package org.chyavorec.app

import android.app.Application
import android.content.Context
import android.os.StrictMode
import androidx.activity.FullyDrawnReporter
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.Configuration
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.memoryCacheMaxSizePercentWhileInBackground
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.chyavorec.app.ui.screens.donate.DonationPhotos
import org.chyavorec.data.repository.AuthState
import kotlinx.coroutines.withContext
import okio.Path.Companion.toOkioPath
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.app.diagnostics.AppDiagnostics
import org.chyavorec.app.diagnostics.AppTelemetry
import org.chyavorec.app.remote.RemoteSettings
import org.chyavorec.core.logFailure
import org.chyavorec.data.site.SiteImageAccept
import org.chyavorec.app.notifications.LegacyWork
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.app.messages.MessagePollWorker
import org.chyavorec.app.notifications.PeriodicSyncWorker
import org.chyavorec.app.tile.MemberCardTile
import org.chyavorec.app.ui.navigation.AppShortcuts
import org.chyavorec.app.ui.share.ShareFiles
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.SofiaSans
import org.chyavorec.app.widget.WidgetUpdater
import java.util.concurrent.atomic.AtomicBoolean

class ChitalishteApp : Application(), SingletonImageLoader.Factory, Configuration.Provider, AppContainerOwner {

    lateinit var container: AppContainer
        private set

    override val appContainer: AppContainer get() = container

    /** Фонови задачи на ниво процес (напр. планиране на WorkManager извън главната нишка). */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /**
     * OkHttp без HTTP кеш за изображенията — Coil има собствен дисков кеш (иначе всяка снимка се пази двойно).
     * Към chyavorec.org — `Accept` с WebP/AVIF, за да не връща оптимизаторът на Vercel JPEG.
     */
    private val imageHttp by lazy {
        container.okHttp.newBuilder().cache(null)
            .addInterceptor(SiteImageAccept.Interceptor(android.os.Build.VERSION.SDK_INT))
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) watchForMistakes()
        // Локалният дневник на грешките (само на устройството) — и за сривовете.
        container = AppContainer(this)
        AppDiagnostics.install(this, reports = container.config.isProduction)
        // Наблюдателите на входа/изхода тръгват едва със създаването на AuthRepository — фоново
        // събуждане, което не стига до читателските данни, не пипа Keystore-а.
        container.watchReader()
        // Каналите за известия и инициализацията на WorkManager (база данни) не бива да бавят първия кадър.
        appScope.launch { setUpBackground() }
    }

    /**
     * Само в debug: незатворен ресурс (курсор, поток, отговор на OkHttp, Surface…), неотписан приемник и
     * четене, писане или мрежа на главната нишка — в logcat със стека на мястото (тагът StrictMode).
     * В release е изрязано (BuildConfig.DEBUG е константа).
     */
    private fun watchForMistakes() {
        StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectDiskReads().detectDiskWrites().detectNetwork().penaltyLog().build())
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectLeakedClosableObjects()
                .detectLeakedRegistrationObjects()
                .detectLeakedSqlLiteObjects()
                .penaltyLog()
                .build(),
        )
    }

    private val uiStarted = AtomicBoolean(false)

    private companion object {
        /** Изчакване на KEEP планирането на проверката за съобщения, когато е стартиран интерфейс. */
        const val KEEP_POLL_DELAY_MS = 3_000L
    }

    /**
     * Стартира интерфейсът (MainActivity.onCreate), а не само фонова задача — веднъж за процес.
     * Веднага — само нужното на първия екран:
     * - подготовка за първия кадър ([warmUp]) — във фоновите събуждания не трябва;
     * - проверка на сесията: при старт без сесия („не ме помни“ и спрян процес) следите на
     *   предишния читател се изчистват веднага (AppContainer.watchReader), а не едва при първия
     *   екран, който стигне до читателските данни; временно нечетима сесия (фоново събуждане
     *   преди това) се чете отново;
     * - звънчетата за събития от по-стара версия ([org.chyavorec.app.notifications.EventKeyMigration]):
     *   страница на събитие, отворена веднага, чете звънчето по новия ключ.
     * Останалото ([startAfterFirstScreen]) — след първия екран ([FirstScreenGate]): не се състезава с
     * първия кадър за процесора и диска (на стар телефон това са стотици ms).
     *
     * [drawn] — известява за пълното показване на първия екран (reportFullyDrawn).
     */
    fun onUiStart(drawn: FullyDrawnReporter) {
        if (!uiStarted.compareAndSet(false, true)) return
        val startedAt = System.currentTimeMillis()
        // Отключването на личните екрани изтича във фонов режим и при угаснал екран.
        container.watchPersonalUnlock()
        appScope.launch { warmUp() }
        // Само тук нечетимата сесия се брои към изхода — фоновите събуждания не броят.
        appScope.launch {
            runCatching { container.authRepository.restore(countLaunch = true) }.logFailure("startup.restore")
            // Влязъл (или влизал) читател от по-стара версия — без „картата се издава“ при следващ вход.
            runCatching {
                val state = container.authRepository.state.value
                container.settings.markCardIssueSeenIfReturning(state is AuthState.SignedIn || state == AuthState.Unavailable)
            }.logFailure("startup.card-issue")
        }
        // Звънчетата и преките пътища към събития от по-стара версия — към стабилните ключове (веднъж). Не се
        // отлага: иначе страница на събитие, отворена веднага (известие), показва звънчето като изключено.
        // След първия път е само прочетен флаг.
        appScope.launch { org.chyavorec.app.notifications.EventKeyMigration.runOnce(this@ChitalishteApp, container) }
        val gate = FirstScreenGate().apply { watch(drawn, ProcessLifecycleOwner.get().lifecycle) }
        appScope.launch {
            gate.await()
            startAfterFirstScreen(startedAt)
        }
    }

    /**
     * Работата при старт, която не е нужна на първия екран (виж [onUiStart]). Нищо не се губи от
     * изчакването: наблюденията започват от сегашното състояние (последно приетия каталог, входа,
     * картите), а уиджетите и без това се опресняват след него.
     */
    private fun startAfterFirstScreen(startedAt: Long) {
        // Дистанционните настройки (най-много веднъж на 12 часа): важат от следващото отваряне.
        appScope.launch(Dispatchers.IO) { runCatching { RemoteSettings.refreshAndApply(this@ChitalishteApp, container) }.logFailure("startup.remote") }
        // „Кажи ми, когато е на рафта“ — при всеки нов каталог, приет на преден план (фоновият — PeriodicSyncWorker).
        appScope.launch { org.chyavorec.app.notifications.WantToReadAlerts.watch(this@ChitalishteApp, container) }
        // „Членска карта“ при задържане на иконата — докато има вход като член (изходът я маха).
        appScope.launch(Dispatchers.IO) { watchMemberShortcut() }
        // Уиджетът „Моята карта“: входът с членската карта, въведената карта и заключването на личните екрани.
        appScope.launch(Dispatchers.IO) { runCatching { WidgetUpdater.watchCards(this@ChitalishteApp, container) }.logFailure("startup.card-widget") }
        // Уиджетът: генерираният преглед в избора (Android 15+) и опресняване на копията — във фон.
        WidgetUpdater.onUiStart(this)
        appScope.launch(Dispatchers.IO) {
            pruneFilesOnStart(this@ChitalishteApp, container, startedAt)
        }
    }

    /**
     * Прекият път „Членска карта“ следва входа като член. Временно нечетима сесия (Keystore) не е
     * изход: докато файлът ѝ е на диска ([MemberCardTile.active]), прекият път остава.
     */
    private suspend fun watchMemberShortcut() {
        runCatching {
            val members = container.memberCardRepository
            members.ensureLoaded()
            AppShortcuts.watchMember(this, members.session.map { it != null || MemberCardTile.active(this) })
        }.logFailure("startup.member-shortcut")
    }

    /**
     * Подготовка за първия кадър извън главната нишка (паралелно със създаването на
     * Activity). Нищо не се променя — само се изпълнява по-рано и на друга нишка. Три
     * независими задачи, по реда на нуждата от тях:
     * - шрифтовете (Cormorant, Sofia Sans): Compose ги зарежда блокиращо при първото
     *   измерване на текст. Зареждат се през същия път — FontFamily.Resolver на Compose (с
     *   настройките на теглото), чийто кеш е общ за процеса, — така че първият кадър ги взема
     *   наготово. Загряването през Resources.getFont не пълни този кеш: главната нишка пак
     *   създаваше всеки Typeface (5 файла в първия кадър, Perfetto на емулатор). Първи и сами:
     *   ако главната нишка стигне до текста преди тях, зарежда ги сама. Без курсива (само за
     *   цитати и статии);
     * - OkHttp клиентът и кешираните данни на „Начало“ ([warmData]);
     * - украсата на първите кадри ([warmDecor]) — шейдърът на шевицата, формите на раздела,
     *   плочката на лентата. Шейдърът на фолиото се превежда едва след първия кадър (ShaderWarmup).
     */
    private fun warmUp() {
        appScope.launch { warmFonts() }
        appScope.launch { warmData() }
        appScope.launch { warmDecor() }
    }

    private fun warmFonts() {
        val resolver = createFontFamilyResolver(this)
        for (family in listOf(Cormorant, SofiaSans)) {
            (family as? FontListFontFamily)?.fonts?.forEach { font ->
                if (font.style != FontStyle.Italic) runCatching { resolver.resolve(family, font.weight, font.style) }.logFailure("startup.warm-fonts")
            }
        }
    }

    /**
     * Мрежовият клиент (`by lazy` в AppContainer): изграждането му зарежда TLS (доверените
     * сертификати на системата, SSLSocketFactory) — иначе това става на главната нишка при
     * създаването на ViewModel-а на началния екран. После — кешираното, което ще чете
     * „Начало“ (новини с пълните текстове, събития, обобщение на каталога): хранилищата и
     * зависимостите им се строят тук, а `cached()` помни резултата в паметта — ViewModel-ът го
     * взема без диск и без декодиране.
     */
    private suspend fun warmData() {
        runCatching { container.http }
        coroutineScope {
            launch { runCatching { container.newsRepository.cached() }.logFailure("startup.warm-news") }
            launch { runCatching { container.eventsRepository.cachedCurrent() }.logFailure("startup.warm-events") }
            launch { runCatching { container.catalogRepository.homeSummary() }.logFailure("startup.warm-catalog") }
            // Дали голямата книга в каталога е показана — решава се в първия кадър на раздела.
            launch { runCatching { container.celebrations.celebrated() }.logFailure("startup.warm-celebrations") }
        }
    }

    private suspend fun warmDecor() {
        // Шейдърът на шевицата (втората секунда на „Начало“) се превежда в нишката на пула, без да чакаме.
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            runCatching { org.chyavorec.app.ui.components.ShaderPool.prepare(org.chyavorec.app.ui.components.ShaderPool.WEAVE) }
        }
        // Формите на индикатора на раздела (graphics-shapes) са в първия кадър на лентата.
        runCatching { org.chyavorec.app.ui.components.TabRosetteShapes.morph }
        // Плочката на везаната лента на „Начало“ — иначе се рисува на главната нишка в първия кадър.
        runCatching {
            val dark = when (container.settings.current().themeMode) {
                org.chyavorec.app.ui.theme.ThemeMode.LIGHT -> false
                org.chyavorec.app.ui.theme.ThemeMode.DARK -> true
                org.chyavorec.app.ui.theme.ThemeMode.SYSTEM ->
                    (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                        android.content.res.Configuration.UI_MODE_NIGHT_YES
            }
            org.chyavorec.app.ui.screens.home.prewarmHomeBand(resources.displayMetrics.density, dark)
        }.logFailure("startup.warm-band")
    }

    /**
     * Процесът се стартира и при всяко събуждане на фонова задача — затова пълната настройка
     * (канали, отмяна на старите задачи, UPDATE на периодичните) е само веднъж за версия и
     * език (имената на каналите са преведени). Иначе — само KEEP: задачите се добавят
     * отново единствено ако WorkManager ги е загубил. Notifier.show сам създава липсващ канал.
     */
    private suspend fun setUpBackground() {
        appScope.launch { runCatching { watchTelemetry() }.logFailure("startup.telemetry") }
        val stamp = "${BuildConfig.VERSION_CODE}:${resources.configuration.locales[0].toLanguageTag()}"
        val fresh = runCatching { container.settings.backgroundSetup() != stamp }.getOrDefault(true)
        if (fresh) runCatching { Notifier.createChannels(this) }
        // Една обща периодична задача (съобщения, новини, заемания, уиджет, обновяване).
        val sync = runCatching { PeriodicSyncWorker.schedule(this, update = fresh) }.logFailure("startup.schedule-sync")
        // Съобщенията от читалището (адаптивно 1–6 ч.) и новините (~1 ч. през деня) — само статичните файлове от сайта:
        // еднократна задача за следващата дължима проверка (вж. MessagePollWorker). Старата
        // периодична (на всеки час) се отменя; KEEP — само ако веригата е изгубена.
        if (fresh) runCatching { MessagePollWorker.cancelLegacy(this) }.logFailure("startup.cancel-poll")
        // При старт на интерфейс MainActivity.onStart планира проверката сама (REPLACE) — KEEP не е
        // спешен и не се състезава с първия кадър за WorkManager и настройките.
        if (!fresh && uiStarted.get()) delay(KEEP_POLL_DELAY_MS)
        val poll = runCatching { MessagePollWorker.schedule(this, container, keep = true) }.logFailure("startup.schedule-poll")
        if (fresh) {
            // Остатъците от по-старите версии: задачите на уиджета с Glance и динамичният „Искам да прочета“.
            withContext(Dispatchers.IO) {
                runCatching { LegacyWork.cancelGlance(this@ChitalishteApp) }.logFailure("startup.legacy-work")
                runCatching { AppShortcuts.removeLegacy(this@ChitalishteApp) }.logFailure("startup.legacy-shortcut")
            }
        }
        if (fresh && sync.isSuccess && poll.isSuccess) runCatching { container.settings.setBackgroundSetup(stamp) }
    }

    /**
     * Отчетите извън телефона следват избора в „Настройки“. Без съгласие нищо не се зарежда, докато не е
     * минал първият екран — тогава само се изтрива събраното за срив, ако има такъв.
     */
    private suspend fun watchTelemetry() {
        val telemetry = container.telemetry
        if (!telemetry.available) return
        var first = true
        container.settings.settings.map { it.shareCrashes to it.sharePerformance }.distinctUntilChanged().collect { (crashes, performance) ->
            // Само при старта: отказът по-късно важи веднага, иначе затворено междувременно приложение би изпратило още.
            if (first && !crashes && !performance && uiStarted.get()) delay(KEEP_POLL_DELAY_MS)
            first = false
            AppTelemetry.configure(telemetry, crashes, performance)
        }
    }

    /**
     * Приложението е скрито (или системата иска памет във фонов режим): кешът на картинките в
     * паметта се смалява (снимките — после от диска), плочките на шевицата се освобождават, а
     * индексът за търсене в каталога — при следващо търсене се зарежда отново от диска. Виж [MemoryTrim].
     */
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        MemoryTrim.onTrimMemory(level, imageLoader?.memoryCache) {
            if (::container.isInitialized) container.trimCatalogMemory()
        }
    }

    /**
     * Нова конфигурация на живия процес — и сменен език от системните настройки (без
     * пресъздаване на процеса): уиджетът — на новия, без да чака отваряне на приложението.
     */
    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        WidgetUpdater.refreshIfLanguageChanged(this)
    }

    /** Общият ImageLoader, щом е създаден (за [onTrimMemory] — без да го създава само заради това). */
    @Volatile private var imageLoader: ImageLoader? = null

    /**
     * Изображенията се кешират на диска — работят и офлайн (Coil 3 не зачита Cache-Control по
     * подразбиране). Докато интерфейсът не се вижда, кешът в паметта е до четвърт (Coil го връща
     * при следващото отваряне на екран) — виж [MemoryTrim].
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader = ImageLoader.Builder(context)
        .components { add(OkHttpNetworkFetcherFactory(callFactory = { imageHttp })) }
        .memoryCache { MemoryCache.Builder().maxSizePercent(context, 0.15).build() }
        .memoryCacheMaxSizePercentWhileInBackground(MemoryTrim.HIDDEN_IMAGE_SHARE)
        .diskCache { DiskCache.Builder().directory(cacheDir.resolve("image_cache").toOkioPath()).maxSizeBytes(80L * 1024 * 1024).build() }
        .crossfade(true)
        .build()
        .also { imageLoader = it }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setMinimumLoggingLevel(android.util.Log.ERROR).build()
}

/**
 * Временните файлове след старта на интерфейса ([startedAt], ms). Документите и вестникът — без прекъснатите
 * `.part` от предишния процес и без остарелите по своя срок (документите — седмица и до 50 MB общо, вестникът — година,
 * за четене без връзка); започнатото междувременно сваляне остава. Личното стои най-кратко: картинките за споделяне (и
 * слайдовете от „Моята читателска година“) — час, копията на снимките за „Дари спомен“ — ден (иначе стояха до
 * следващото отваряне на екрана). Блокиращо.
 */
internal fun pruneFilesOnStart(context: Context, container: AppContainer, startedAt: Long) {
    // Секунда по-рано: Android 8 дава времето на файла в цели секунди (надолу).
    val before = startedAt - 1_000
    runCatching { container.documents.prune(partialBefore = before) }.logFailure("startup.documents")
    runCatching { container.newspaper.prune(partialBefore = before) }.logFailure("startup.newspaper")
    runCatching { ShareFiles.prune(context) }.logFailure("startup.share")
    runCatching { DonationPhotos.cleanup(context) }.logFailure("startup.donate")
}
