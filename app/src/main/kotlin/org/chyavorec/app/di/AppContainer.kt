package org.chyavorec.app.di

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.annotation.VisibleForTesting
import androidx.core.content.ContextCompat
import androidx.work.WorkManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import coil3.SingletonImageLoader
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.chyavorec.app.AppConfig
import org.chyavorec.app.data.local.AppDatabase
import org.chyavorec.app.data.local.CatalogDatabase
import org.chyavorec.app.data.local.CelebrationStore
import org.chyavorec.app.data.local.DataStoreThrottleStore
import org.chyavorec.app.data.local.FilePayloadCache
import org.chyavorec.app.data.local.FileUnreadableSessionCounter
import org.chyavorec.app.data.local.KeptDiary
import org.chyavorec.app.data.local.MemberMomentsStore
import org.chyavorec.app.data.local.ReadingGoalStore
import org.chyavorec.app.data.local.RoomCatalogIndexStore
import org.chyavorec.app.data.local.SecureMemberSessionStore
import org.chyavorec.app.data.local.SecureVerifierSessionStore
import org.chyavorec.app.data.local.SecureSelfCardStore
import org.chyavorec.app.data.local.SecureSessionStore
import org.chyavorec.app.data.local.SettingsStore
import org.chyavorec.app.data.scan.BarcodeScanner
import org.chyavorec.app.data.scan.PlayServicesBarcodeScanner
import org.chyavorec.app.data.security.CredentialManagerPasswords
import org.chyavorec.app.data.security.DeviceUnlock
import org.chyavorec.app.data.security.PersonalUnlock
import org.chyavorec.app.data.security.SystemDeviceUnlock
import org.chyavorec.app.data.security.SystemPasswords
import org.chyavorec.app.data.security.BytesCipher
import org.chyavorec.app.data.security.KeystoreBytesCipher
import org.chyavorec.app.network.ConnectivityObserver
import org.chyavorec.app.network.NetworkModule
import org.chyavorec.app.network.NetworkModule.onlyTo
import org.chyavorec.app.notifications.LoanReminderScheduler
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.app.notifications.ReminderAlarm
import org.chyavorec.app.notifications.ReminderScheduler
import org.chyavorec.app.notifications.RenewActionWorker
import org.chyavorec.app.notifications.RenewOutcomeNotifier
import org.chyavorec.app.ui.navigation.AppShortcuts
import org.chyavorec.app.ui.screens.my.ReadingYearMemo
import org.chyavorec.app.ui.screens.yavora.YavoraController
import org.chyavorec.app.ui.share.ShareFiles
import org.chyavorec.app.update.SelfUpdate
import org.chyavorec.app.update.SelfUpdates
import org.chyavorec.app.widget.WidgetUpdater
import org.chyavorec.app.messages.MessageCenter
import org.chyavorec.core.AppClock
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.Outcome
import org.chyavorec.core.logFailure
import org.chyavorec.core.reconnections
import org.chyavorec.core.SystemClock
import org.chyavorec.core.TrustedLinks
import org.chyavorec.data.catalog.GitHubCatalogService
import org.chyavorec.data.http.FileDownloader
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.data.members.MemberCardClient
import org.chyavorec.data.members.MemberCardRepository
import org.chyavorec.data.members.MemberVerifierClient
import org.chyavorec.data.members.MemberVerifierRepository
import org.chyavorec.data.invlib.RemoteInvLibClient
import org.chyavorec.data.invlib.UnavailableInvLibServices
import org.chyavorec.app.ui.screens.quiz.QuizStore
import org.chyavorec.data.repository.QuizQuestionsRepository
import org.chyavorec.data.repository.TimelineRepository
import org.chyavorec.data.site.SiteExtrasService
import org.chyavorec.data.repository.AuthRepository
import org.chyavorec.data.repository.AuthState
import org.chyavorec.data.repository.CatalogRepository
import org.chyavorec.data.repository.EventsRepository
import org.chyavorec.data.repository.LibraryRepository
import org.chyavorec.data.repository.MembershipRepository
import org.chyavorec.data.repository.MessagesRepository
import org.chyavorec.data.repository.NewsRepository
import org.chyavorec.data.repository.PersonalImageTrackingCache
import org.chyavorec.data.repository.ProfileRepository
import org.chyavorec.data.repository.ReaderDataRepository
import org.chyavorec.data.repository.RenewAllLoans
import org.chyavorec.data.repository.ReaderMessagesRepository
import org.chyavorec.data.repository.SelfCardRepository
import org.chyavorec.data.repository.SiteRepository
import org.chyavorec.data.site.ChyavorecSiteService
import org.chyavorec.data.yavora.YavoraAi
import org.chyavorec.data.yavora.YavoraAiService
import org.chyavorec.data.yavora.YavoraBrain
import org.chyavorec.data.yavora.YavoraLocalBrain
import org.chyavorec.data.yavora.YavoraReportService
import org.chyavorec.data.yavora.YavoraReports
import org.chyavorec.domain.model.Contacts
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.LoanReminderPlan
import org.chyavorec.domain.model.LoanReminderSync
import org.chyavorec.domain.model.LoanReminderTimes
import org.chyavorec.domain.model.OpeningHours
import org.chyavorec.app.diagnostics.Telemetry
import org.chyavorec.app.push.PushTransport
import org.chyavorec.app.remote.RemoteConfigSource
import org.chyavorec.app.remote.RemoteSettings
import org.chyavorec.app.remote.SwitchableYavora
import org.chyavorec.data.yavora.RequestAttestation
import org.chyavorec.domain.repository.PayloadCache
import org.chyavorec.domain.service.AuthenticationService
import org.chyavorec.domain.service.MembershipService
import org.chyavorec.domain.service.ReaderService
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/** Трите читателски услуги — от една и съща реализация. */
data class ReaderServices(
    val auth: AuthenticationService,
    val reader: ReaderService,
    val membership: MembershipService,
    /** true само в dev с демо данни — UI показва ясна лента „ДЕМО ДАННИ“. */
    val isDemo: Boolean,
)

/** От какво е сглобена ЯВОРА: BgGPT през сървъра на читалището, собствените ѝ отговори и докладите. */
class YavoraParts(val ai: YavoraAi, val brain: YavoraBrain, val reports: YavoraReports)

/**
 * Ръчно DI: един обект с всички зависимости, създаден от Application.
 * [cipherOverride] позволява тестовете да подменят Android Keystore.
 */
class AppContainer(
    private val context: Context,
    val config: AppConfig = AppConfig.fromBuildConfig(),
    val clock: AppClock = SystemClock,
    cipherOverride: BytesCipher? = null,
    /** Само за тестове (MockWebServer по HTTP); production ползва [NetworkModule.okHttp]. */
    okHttpOverride: okhttp3.OkHttpClient? = null,
    /** Само за тестове: мениджър на пароли без системния прозорец. */
    passwordsOverride: SystemPasswords? = null,
    /** Само за тестове: скенер на баркодове без Google Play услуги. */
    scannerOverride: BarcodeScanner? = null,
    /** Само за тестове: отключване на личните екрани без системния прозорец. */
    unlockOverride: DeviceUnlock? = null,
    /** Само за тестове: ЯВОРА с фалшив BgGPT и готови отговори — без никаква заявка. */
    yavoraOverride: YavoraParts? = null,
    /** Само за тестове: доставката на известия без Firebase. */
    pushOverride: PushTransport? = null,
    /** Само за тестове: дистанционни настройки без Firebase. */
    remoteOverride: RemoteConfigSource? = null,
    /** Само за тестове: отчети, които не напускат теста. */
    telemetryOverride: Telemetry? = null,
) {
    private val cipher: BytesCipher by lazy { cipherOverride ?: KeystoreBytesCipher() }

    private val userAgent = "ChitalishteYavorec-Android/${config.versionName} (Android ${Build.VERSION.RELEASE})"
    val okHttp by lazy { okHttpOverride ?: NetworkModule.okHttp(context, userAgent, siteHost = java.net.URI(config.siteBaseUrl).host.orEmpty()) }
    val http by lazy { HttpFetcher(okHttp, userAgent) }
    /**
     * Читателският API (мостът към InvLib) — собствен клиент без HTTP кеш: личните отговори
     * (профил, заемания, история, съобщения) не се пазят нешифровани в cacheDir/http.
     * Връзките и настройките се споделят с [okHttp].
     */
    private val readerHttp by lazy { HttpFetcher(okHttp.newBuilder().cache(null).onlyTo(config.inflibApiUrl).build(), userAgent) }
    /**
     * PDF-ите от „Документи и архив“ за приложение на телефона — в cacheDir/documents (до 50 MB,
     * до седмица), само от сайта (и след пренасочванията). Без общия timeout на [okHttp]: той
     * покрива и цялото тяло, а 50 MB по бавна мрежа траят повече (както при обновленията).
     */
    internal val documentsHttp by lazy { okHttp.newBuilder().callTimeout(0, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build() }
    val documents by lazy {
        FileDownloader(documentsHttp, File(context.cacheDir, "documents"), allowedUrl = { TrustedLinks.isSiteUrl(it.toString(), config.siteBaseUrl) })
    }
    val connectivity by lazy { ConnectivityObserver(context) }

    /** Известията от читалището през Firebase (само в prod; в dev и без Firebase — [PushTransport.None]). */
    val push: PushTransport by lazy { pushOverride ?: if (config.isProduction) FlavorServices.push(context) else PushTransport.None }
    /** App Check за заявките на ЯВОРА — допълнителна защита, без нея всичко работи. */
    val attestation: RequestAttestation by lazy { if (config.isProduction) FlavorServices.attestation(context) else RequestAttestation.None }

    val settings by lazy { SettingsStore(context) }
    /** Дистанционните настройки (само в prod; другаде — винаги обичайните стойности). */
    val remote by lazy {
        RemoteSettings(remoteOverride ?: if (config.isProduction) FlavorServices.remoteConfig(context) else RemoteConfigSource.None, settings, clock)
    }
    /** Отчетите за сривове и бързодействие — само в prod и само по избор на читателя. */
    val telemetry: Telemetry by lazy { telemetryOverride ?: if (config.isProduction) FlavorServices.telemetry(context) else Telemetry.None }
    /** Потребителските данни (любими, напомняния) — с миграции, никога с изтриване ([AppDatabase.create]). */
    val database: AppDatabase by lazy { AppDatabase.create(context) }
    /**
     * Пълнотекстовият индекс на каталога (FTS4) — отделна база-кеш, която се попълва
     * отново от katalog.json; отваря се едва при първото търсене в каталога. Ако не се
     * чете (повреден файл), индексът я създава наново ([RoomCatalogIndexStore]).
     */
    val catalogDatabase: CatalogDatabase by lazy { CatalogDatabase.create(context) }

    /** Публичен кеш (новини, каталог, страници) — в noBackup папката. */
    val publicCache by lazy { FilePayloadCache(File(context.noBackupFilesDir, "cache/public")) }
    /**
     * Шифрован кеш за читателските данни. Помни адресите на личните изображения (корици на
     * заетите книги, снимката в профила): при изчистването му (изход, нов читател, старт без
     * сесия) от кеша на изображенията се махат само те ([evictPersonalImages]).
     */
    val readerCache: PayloadCache by lazy {
        PersonalImageTrackingCache(FilePayloadCache(File(context.noBackupFilesDir, "cache/reader"), cipher), ::evictPersonalImages)
    }

    /**
     * Показва се само ако страницата „Контакти“ не се зареди и няма запазени от нея (напр. първо
     * пускане без интернет). Данни от сайта към 10.2026 — адресът е съдържание (на български, като сайта).
     */
    val fallbackContacts = Contacts(
        organization = context.getString(org.chyavorec.app.R.string.app_subtitle),
        address = "пл. 9-ти Септември 3, с. Яворец, общ. Габрово, ПК 5334",
        phones = emptyList(),
        emails = listOf("chitalishte_yavorec@abv.bg"),
        website = config.siteBaseUrl,
        facebook = "https://www.facebook.com/nchvasillevski1922/",
        // Работното време — на езика на интерфейса от ресурсите (contacts_fallback_hours, виж ContactsScreen).
        workingHours = emptyList(),
        mapQuery = "пл. 9-ти Септември 3, 5334 Яворец, Габрово",
        fromSite = false,
        sourceUrl = null,
    )

    val siteService by lazy { ChyavorecSiteService(http, config.siteBaseUrl, clock, fallbackContacts) }
    /**
     * Каталогът (katalog.json — няколко MB) — без общия timeout на [okHttp] (45 s за цялата заявка
     * с тялото): по бавна мрежа свалянето трае повече и се прекъсваше всеки път. Спрялата връзка
     * все пак се прекъсва от readTimeout (30 s без байт). HTTP кешът и връзките са общи с [okHttp].
     */
    internal val catalogOkHttp by lazy { okHttp.newBuilder().callTimeout(0, TimeUnit.SECONDS).build() }
    private val catalogHttp by lazy { HttpFetcher(catalogOkHttp, userAgent) }
    val catalogService by lazy {
        GitHubCatalogService(
            catalogHttp, config.catalogUrls, legacyUrls = config.catalogLegacyUrls,
            legacyCacheEvicted = object : GitHubCatalogService.LegacyCacheFlag {
                override suspend fun isSet() = settings.catalogHttpCacheEvicted()
                override suspend fun set() = settings.setCatalogHttpCacheEvicted()
            },
        )
    }

    val readerServices: ReaderServices by lazy {
        val demo = FlavorServices.demoReaderServices(config, clock)
        when {
            demo != null -> demo
            config.inflibConfigured -> {
                // Възможностите (не са лични) се помнят 24 ч в публичния кеш.
                val remote = RemoteInvLibClient(readerHttp, config.inflibApiUrl, clock, Build.MODEL ?: "Android", publicCache)
                ReaderServices(remote, remote, remote, isDemo = false)
            }
            else -> {
                val none = UnavailableInvLibServices()
                ReaderServices(none, none, none, isDemo = false)
            }
        }
    }

    val newsRepository by lazy { NewsRepository(siteService, publicCache, clock) }
    val eventsRepository by lazy { EventsRepository(siteService, publicCache, clock, onFresh = { fresh, previous -> reminders.reconcile(fresh, previous) }) }
    private val catalogLazy = lazy { CatalogRepository(catalogService, publicCache, clock, index = RoomCatalogIndexStore(recreate = { CatalogDatabase.recreate(context) }) { catalogDatabase }) }
    val catalogRepository by catalogLazy

    /** Освобождава паметта на каталога, ако изобщо е ползван в този процес (фоновите задачи често минават без него). */
    fun trimCatalogMemory() {
        if (catalogLazy.isInitialized()) catalogRepository.trimMemory()
    }

    @VisibleForTesting
    internal val catalogCreated: Boolean get() = catalogLazy.isInitialized()
    val siteRepository by lazy { SiteRepository(siteService, publicCache, clock, newsRepository) }

    /**
     * Работното време на ЧИТАЛИЩЕТО („Отворено сега“ на „Начало“ и в уиджета): от запазените
     * контакти от сайта (само кеша — без мрежа), а ако редовете им не се разчетат — вграденото
     * (contacts_fallback_hours). За книгите е [libraryHours] — библиотеката работи само сутрин.
     */
    suspend fun centreHours(): OpeningHours? {
        val site = try {
            siteRepository.cachedContacts()?.data?.takeIf { it.fromSite }?.workingHours
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Diagnostics.record("contacts.hours", e)
            null
        }
        return OpeningHours.resolve(site.orEmpty(), context.getString(org.chyavorec.app.R.string.contacts_fallback_hours).lines())
    }

    /**
     * Редовете с работното време на БИБЛИОТЕКАТА от страницата „Библиотека“ на сайта: само от кеша,
     * а с [refresh] — и от сайта, ако кешът е по-стар от 6 ч. (без връзка — запазеното). `null` —
     * няма от сайта (тогава — вграденото library_fallback_hours).
     */
    suspend fun siteLibraryHours(refresh: Boolean = false): List<String>? = try {
        if (refresh) (siteRepository.libraryHours(false) as? Outcome.Success)?.value?.data
        else siteRepository.cachedLibraryHours()?.data
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Diagnostics.record("library.hours", e)
        null
    }

    /**
     * Работното време на библиотеката — за всичко около книгите: бележката „върни книгата до …“
     * (известия и „Моите книги“), часа на напомнянията, „Отворено“ в каталога. От сайта
     * ([siteLibraryHours]), а неразчетено — вграденото (library_fallback_hours).
     */
    suspend fun libraryHours(refresh: Boolean = false): OpeningHours? =
        OpeningHours.resolve(siteLibraryHours(refresh).orEmpty(), context.getString(org.chyavorec.app.R.string.library_fallback_hours).lines())

    // „Старият вестник“, „Лента на времето“, „Познай Яворец“.
    /** Статиите от юбилейния вестник (PDF) за четеца — отделна папка, пази се дълго (офлайн четене). */
    val newspaper by lazy {
        FileDownloader(
            documentsHttp, File(context.cacheDir, "vestnik"), maxBytes = 20L * 1024 * 1024, retainMillis = 365L * 24 * 60 * 60 * 1000,
            allowedUrl = { TrustedLinks.isSiteUrl(it.toString(), config.siteBaseUrl) },
        )
    }
    private val siteExtras by lazy { SiteExtrasService(http, config.siteBaseUrl) }
    val timelineRepository by lazy { TimelineRepository(siteExtras, publicCache, clock) }
    val quizQuestionsRepository by lazy { QuizQuestionsRepository(siteExtras, publicCache, clock) }
    val quizStore by lazy { QuizStore(context) }
    /** Отпразнуваните постижения (конфети веднъж) — виж [org.chyavorec.domain.model.Celebrations]. */
    val celebrations by lazy { CelebrationStore(context) }
    /** Кое от членската карта вече е показано с движение (печати, розетки) — само години, до изхода на члена. */
    val memberMoments by lazy { MemberMomentsStore(context) }
    /** Целта за годината в „Моето“ — само на телефона, лична като читателския дневник. */
    val readingGoals by lazy { ReadingGoalStore(context) }

    val authRepository by lazy {
        AuthRepository(
            readerServices.auth, SecureSessionStore(File(context.noBackupFilesDir, "secure/session.bin"), cipher), clock, readerCache,
            // Защитата от налучкване на ПИН-а оцелява при рестарт (не се нулира при изход).
            throttleStore = DataStoreThrottleStore(context),
            unreadableCounter = FileUnreadableSessionCounter(File(context.noBackupFilesDir, "secure/session.unreadable")),
            // Анулирането на сесията на моста след „Изход“ не чака екрана и не спира с него.
            revokeScope = appScope,
        ).also(::onAuthCreated)
    }
    /** „Моята читателска година“, изчислена в „Моето“ — историята се отваря от нея веднага; при смяна на читателя се забравя. */
    val readingYears by lazy { ReadingYearMemo().also { memo -> authRepository.addReaderResetListener(memo::clear) } }

    /**
     * Едно общо хранилище за читателските данни (един кеш на вид, `/v1/me/all` при наличие,
     * профилът на ниво приложение) — всички читателски репозиторита го споделят.
     */
    val readerDataRepository by lazy {
        ReaderDataRepository(readerServices.reader, authRepository, readerCache, clock, readerServices.membership) { loans ->
            storedLoans.value = loans
        }
    }
    val profileRepository by lazy {
        ProfileRepository(readerServices.reader, authRepository, readerCache, clock, readerServices.membership, readerDataRepository)
    }
    val libraryRepository by lazy { LibraryRepository(readerServices.reader, authRepository, readerCache, clock, readerDataRepository) }
    /** „Удължи всички“ — на ниво приложение: излизането от „Моите книги“ не го прекъсва; изходът на читателя — да. */
    val renewAll by lazy {
        RenewAllLoans(appScope, libraryRepository::renew, { libraryRepository.cachedLoans()?.data }, { clock.now().toEpochMilli() })
            .also { authRepository.addReaderResetListener(it::clear) }
    }
    /** Заеманията, чиято заявка за удължаване тече — общо за „Днес“ и „Моите книги“ (на таблет са един до друг). */
    val renewingLoans = MutableStateFlow<Set<String>>(emptySet())
    val membershipRepository by lazy {
        MembershipRepository(readerServices.membership, authRepository, readerCache, clock, readerDataRepository)
    }
    /** Системният мениджър на пароли за входа (картата и ПИН-ът се пазят от системата, не от приложението). */
    val passwords: SystemPasswords by lazy { passwordsOverride ?: CredentialManagerPasswords(context) }
    /** Скенерът на баркодове (на Google Play услугите). */
    val scanner: BarcodeScanner by lazy { scannerOverride ?: PlayServicesBarcodeScanner() }
    /** Заключването на телефона за личните екрани (по избор, Настройки › Поверителност). */
    val deviceUnlock: DeviceUnlock by lazy { unlockOverride ?: SystemDeviceUnlock(context) }
    /** Отключени ли са личните екрани в този процес (до фонов режим над минута или угаснал екран). */
    val personalUnlock by lazy { PersonalUnlock(android.os.SystemClock::elapsedRealtime) }
    val selfCardRepository by lazy { SelfCardRepository(SecureSelfCardStore(File(context.noBackupFilesDir, "secure/card.bin"), cipher)) }

    /**
     * Електронната членска карта на ЧИТАЛИЩЕТО (не читателската карта): отделен вход с членски
     * номер и ПИН към моста в сайта (`/api/members/yavorec/v1/…`). Без HTTP кеш (отговорите са
     * лични); сесията — в свой шифрован файл, картата и вносът — в свой шифрован кеш (без QR кода).
     */
    private val membersHttp by lazy { HttpFetcher(okHttp.newBuilder().cache(null).onlyTo(config.siteBaseUrl).build(), userAgent) }
    val memberCache: PayloadCache by lazy { FilePayloadCache(File(context.noBackupFilesDir, "cache/member"), cipher) }
    val memberCardRepository by lazy {
        MemberCardRepository(
            MemberCardClient(membersHttp, membersBaseUrl),
            SecureMemberSessionStore(File(context.noBackupFilesDir, "secure/member-session.bin"), cipher),
            clock,
            memberCache,
            // Изходът не чака мрежата: сървърът научава за него във фона (и ако екранът вече е затворен).
            revokeScope = appScope,
        ).also(::onMembersCreated)
    }
    private val membersBaseUrl get() = "${config.siteBaseUrl.trimEnd('/')}/api/members/$MEMBERS_ORG"

    /**
     * „Проверка на членска карта“ (служители): вход с код от CHITALIUM, ключовете за проверка без
     * интернет — в свой шифрован файл (отделно от членската сесия). Проверката онлайн чака кратко:
     * без отговор до [VERIFIER_TIMEOUT_S] секунди кодът се проверява с ключовете на телефона.
     */
    val memberVerifierRepository by lazy {
        val http = HttpFetcher(
            okHttp.newBuilder().cache(null).onlyTo(config.siteBaseUrl).callTimeout(VERIFIER_TIMEOUT_S, java.util.concurrent.TimeUnit.SECONDS).build(),
            userAgent,
        )
        MemberVerifierRepository(
            MemberVerifierClient(http, membersBaseUrl),
            SecureVerifierSessionStore(File(context.noBackupFilesDir, "secure/verifier-session.bin"), cipher),
            clock,
            MEMBERS_ORG,
        )
    }

    /**
     * ЯВОРА отговаря от вече заредените данни на сайта и каталога (кешът; без него — от мрежата, както
     * търсенето), а BgGPT пита сървъра на сайта (`/api/javora`). Услугите правят от [okHttp] свой клиент —
     * без HTTP кеш (въпросите и отговорите не се пишат на диска) и с по-дълго чакане.
     */
    private val yavoraParts by lazy {
        yavoraOverride ?: YavoraParts(
            ai = SwitchableYavora(YavoraAiService(okHttp, userAgent, config.siteBaseUrl, attestation = attestation)) { settings.current().remote.yavora },
            brain = YavoraLocalBrain(
                quickAnswers = { siteRepository.cachedQuickAnswers() ?: siteRepository.quickAnswers() },
                siteDocs = { siteRepository.cachedSearchIndex() ?: (siteRepository.searchIndex(false) as? Outcome.Success)?.value?.data },
                // Целият календар, и с миналите прояви („кога беше Лазаровден“).
                events = { eventsRepository.cached()?.data ?: eventsRepository.events(false).let { eventsRepository.cached()?.data } },
                catalog = { catalogRepository.lookupSearcher()?.data },
                clock = clock,
            ),
            reports = YavoraReportService(okHttp, userAgent, config.siteBaseUrl, attestation = attestation),
        )
    }
    /** Разговорът с ЯВОРА — в паметта на приложението: оцелява при смяна на екрана и завъртане, не се записва. */
    val yavora: YavoraController get() = yavoraTalk.value
    private val yavoraTalk = lazy {
        YavoraController(yavoraParts.ai, yavoraParts.brain, yavoraParts.reports, settings, CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate))
    }

    val messagesRepository by lazy { MessagesRepository(siteService, publicCache, clock) }
    /** Лични съобщения от библиотеката — в шифрования читателски кеш (изтрива се при изход). */
    val readerMessagesRepository by lazy {
        ReaderMessagesRepository(readerServices.reader, authRepository, readerCache, clock, readerDataRepository)
    }
    val messages by lazy {
        MessageCenter(
            messagesRepository, authRepository, selfCardRepository, settings, readerMessagesRepository, clock,
            // Влязъл член на читалището (членската карта) — също „член“ за съобщенията.
            memberSignedIn = { memberCardRepository.ensureLoaded() != null },
        )
    }

    /** Самообновяване от GitHub Releases; в Google Play build-а — празно (виж [SelfUpdate]). */
    val updater: SelfUpdate by lazy { SelfUpdates.create(context, okHttp, http, config, settings, clock) }

    val reminders by lazy { ReminderScheduler(context, database.reminders(), clock, onChanged = ::planReminderAlarm) }
    val loanReminders by lazy { LoanReminderScheduler(context, clock) }

    /** Последно записаните в кеша заемания (`null` = още няма запис в този процес). */
    private val storedLoans = MutableStateFlow<List<Loan>?>(null)

    /** Обхватът на процеса: работа, която не бива да спира със смяната на екрана (напр. запис в дневника). */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /**
     * „Връзката се върна“ — по едно събитие при преход офлайн → онлайн, стабилен 2 s
     * ([reconnections]). Екраните с кеширани данни или грешка се опресняват сами (вж.
     * org.chyavorec.app.ui.watchReconnect). Мрежата се наблюдава само докато има слушател И
     * приложението е на преден план (ViewModel-ите на разделите живеят и във фонов режим):
     * скрито приложение не тегли нищо при връщане на Wi-Fi-то, а при следващото показване —
     * едно опресняване, ако междувременно връзката е била изгубена.
     */
    val reconnected: SharedFlow<Unit> by lazy {
        connectivity.online.reconnections(foreground = processForeground()).shareIn(appScope, SharingStarted.WhileSubscribed(), replay = 0)
    }

    /**
     * Отключването на личните екрани изтича: фонов режим (ProcessLifecycleOwner) над минута или
     * угаснал екран. Само от главната нишка, веднъж (Application.onUiStart).
     */
    fun watchPersonalUnlock() {
        val unlock = personalUnlock
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = unlock.onForeground()
            override fun onStop(owner: LifecycleOwner) = unlock.onBackground()
        })
        val screenOff = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = unlock.onScreenOff()
        }
        ContextCompat.registerReceiver(context, screenOff, IntentFilter(Intent.ACTION_SCREEN_OFF), ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    /** Дали процесът е на преден план (има видима Activity) — ProcessLifecycleOwner, STARTED. */
    private fun processForeground(): Flow<Boolean> =
        ProcessLifecycleOwner.get().lifecycle.currentStateFlow.map { it.isAtLeast(Lifecycle.State.STARTED) }

    /** Application е включило наблюдателите ([watchReader]); тестовите контейнери — не. */
    private var readerWatchArmed = false
    /** Вече създаденото [authRepository] (под [readerWatchLock]). */
    private var createdAuth: AuthRepository? = null
    private var readerWatchStarted = false
    private val readerWatchLock = Any()

    /** Вика се от инициализацията на [authRepository]. */
    private fun onAuthCreated(auth: AuthRepository) = synchronized(readerWatchLock) {
        createdAuth = auth
        if (readerWatchArmed) startReaderWatchers(auth)
    }

    /**
     * Изход на члена (и отказано подновяване) или вход на друг: „вече показаното“ за картата
     * ([memberMoments]) се забравя — следващият вижда своите печати и розетки.
     */
    private fun onMembersCreated(members: MemberCardRepository) {
        appScope.launch {
            var known = members.ensureLoaded()?.memberNumber
            members.session.collect { s ->
                val number = s?.memberNumber
                if (number != known) {
                    known = number
                    memberMoments.clear()
                }
            }
        }
    }

    /**
     * Наблюдателите на входа/изхода ([watchSignOut], [watchLoanReminders]) — включва ги
     * Application веднъж, но те тръгват едва със създаването на [authRepository]. Фоново
     * събуждане, което не стига до читателските данни (напр. проверката за съобщения от
     * сайта), не създава хранилището на сесията и не пипа Keystore-а. Състоянието на входа
     * не може да се промени без [authRepository], така че нищо не се пропуска; при старт на
     * интерфейса то се създава веднага (ChitalishteApp.onUiStart).
     */
    fun watchReader() = synchronized(readerWatchLock) {
        readerWatchArmed = true
        createdAuth?.let { startReaderWatchers(it) }
    }

    /** Само под [readerWatchLock]. */
    private fun startReaderWatchers(auth: AuthRepository) {
        if (readerWatchStarted) return
        readerWatchStarted = true
        watchSignOut(auth)
        watchLoanReminders(auth)
        watchRenewOutcomes(auth)
        watchLoansForCardWidget()
        watchUnavailableSession(auth)
    }

    /**
     * Временно нечетима сесия ([AuthState.Unavailable], Keystore) — нови опити във фон през
     * нарастващи паузи ([AuthRepository.retryRestore]); при успех — вход без нов вход от читателя.
     */
    private fun watchUnavailableSession(auth: AuthRepository) {
        appScope.launch {
            auth.state.collectLatest { s ->
                if (s != AuthState.Unavailable) return@collectLatest
                try {
                    auth.retryRestore()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Diagnostics.record("auth.retry-restore", e)
                }
            }
        }
    }

    /**
     * Отговорът на библиотеката на заявка за удължаване → известие ([RenewOutcomeNotifier]) —
     * при всеки запис на заеманията в кеша (опресняване на екрана, `/v1/me/all`, фоновата задача).
     * Една след друга (collect, не collectLatest): прекъсната проверка не бива да повтори известие.
     */
    private fun watchRenewOutcomes(auth: AuthRepository) {
        appScope.launch {
            storedLoans.filterNotNull().collect { loans ->
                if (auth.state.value !is AuthState.SignedIn) return@collect
                try {
                    RenewOutcomeNotifier.check(context, this@AppContainer, loans)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Diagnostics.record("loans.renew-outcomes", e)
                }
            }
        }
    }

    /**
     * Най-близкият срок в уиджета „Моята карта“ следва всеки запис на заеманията в кеша — и от
     * `/v1/me/all`, и след удължаване (без копие на началния екран не прави нищо).
     */
    private fun watchLoansForCardWidget() {
        appScope.launch {
            storedLoans.filterNotNull().collect { runCatching { WidgetUpdater.refreshCards(context) }.logFailure("widget.card") }
        }
    }

    /**
     * Изборът от потвърждението на ръчния „Изход“ ([signOut]): читателският дневник остава на
     * телефона. Взима се (и се нулира) от наблюдателя при прехода към изход. Изходът, който не е по желание
     * на читателя ([AuthRepository.sessionExpired]), пази дневника и без този избор.
     */
    private val keepDiaryOnSignOut = AtomicBoolean(false)

    /**
     * Ръчният „Изход“ от „Моето“. [keepDiary] — читателят е махнал отметката „Изтрий и бележките
     * от читателския дневник“: дневникът остава за следващ вход на същия читател ([KeptDiary]).
     * Не чака мрежата: мостът научава за изхода във фона ([AuthRepository.logout]). Изборът се записва преди
     * изхода — спре ли процесът по средата, следващият старт знае дали дневникът остава и чий е.
     */
    suspend fun signOut(keepDiary: Boolean) {
        val reader = (authRepository.state.value as? AuthState.SignedIn)?.readerId
        keepDiaryOnSignOut.set(keepDiary)
        if (reader != null) {
            runCatching { settings.setKeptDiaryOwner(if (keepDiary) KeptDiary.ownerKey(reader) else null) }.logFailure("signout.diary")
        }
        try {
            authRepository.logout()
        } finally {
            // Изходът не е станал (напр. вече е бил излязъл) — изборът не бива да остане за
            // следващ, принудителен изход. Станал ли е, наблюдателят го е взел или ще го вземе.
            if (authRepository.state.value !is AuthState.SignedOut) {
                keepDiaryOnSignOut.set(false)
                if (keepDiary) runCatching { settings.setKeptDiaryOwner(null) }.logFailure("signout.diary")
            }
        }
    }

    /**
     * При ВСЕКИ преход от вход към изход — ръчен изход или принудителен (отказано
     * подновяване на сесията) — изчиства личните следи ([clearReaderTraces]). Също при старт
     * без сесия, ако предишният процес е имал вход („не ме помни“ и спрян процес — следващият
     * на същия телефон не бива да види нищо), и при вход на друг читател без изход между двата.
     * Временно нечетима сесия ([AuthState.Unavailable]) НЕ е изход — нищо не се изчиства; нов вход
     * на нейно място — само ако не е на същия читател. Читателският дневник и целта остават при ръчния
     * изход с махната отметка ([signOut]) и когато сесията е прекратена не от читателя (изтекла, отказана,
     * нечетима) — копие няма и писаното от него не бива да изчезва без негово решение. Остават само за
     * същия читател: без вход не се показват, а вход на друг ги изтрива.
     */
    private fun watchSignOut(auth: AuthRepository) {
        appScope.launch { runCatching { evictLegacyReaderHttpCache() }.logFailure("signout.http-cache") }
        appScope.launch {
            var wasSignedIn = false
            var previous: AuthState? = null
            // Последният влязъл читател — чий е оставеният при изхода дневник.
            var reader: String? = null
            auth.state.collect { s ->
                val before = previous
                previous = s
                if (s is AuthState.SignedIn) {
                    // Изборът при изхода важи само за прехода към изход, който го последва.
                    keepDiaryOnSignOut.set(false)
                    reader = s.readerId
                    // Дневникът, оставен при изход от друг читател, не е за този.
                    runCatching {
                        val kept = settings.keptDiaryOwner()
                        if (kept != null) {
                            if (KeptDiary.clearOnSignIn(kept, s.readerId)) database.readingDiary().clear()
                            settings.setKeptDiaryOwner(null)
                        }
                    }.logFailure("signin.kept-diary")
                    // Целта за годината, оставена с дневника от друг читател, също не е за този.
                    runCatching { readingGoals.signIn(s.readerId) }.logFailure("signin.reading-goal")
                    // Unavailable може и да не е видяно (StateFlow пропуска междинни стойности).
                    val replaced = before !is AuthState.SignedIn && auth.loginReplacedUnreadable &&
                        runCatching { settings.tracesOwner() }.getOrNull() != KeptDiary.ownerKey(s.readerId)
                    if ((before is AuthState.SignedIn && before.readerId != s.readerId) || replaced) clearReaderTraces()
                    // Само при истински вход (SignedOut → SignedIn) или прочетена най-после сесия.
                    // Възстановената при студен старт (Unknown → SignedIn) не променя уиджета.
                    if (before is AuthState.SignedOut || before is AuthState.Unavailable) WidgetUpdater.refresh(context)
                    wasSignedIn = true
                    runCatching { settings.setReaderTraces(true, KeptDiary.ownerKey(s.readerId)) }.logFailure("signin.traces")
                } else if (s is AuthState.SignedOut) {
                    val traces = wasSignedIn || runCatching { settings.readerTraces() }.getOrDefault(false)
                    wasSignedIn = false
                    val of = reader
                    reader = null
                    // Дневникът остава само ако се знае чий е.
                    val owner = when {
                        // Ръчният изход с махната отметка или сесия, прекратена не от читателя.
                        keepDiaryOnSignOut.getAndSet(false) || auth.sessionExpired.value ->
                            of?.let(KeptDiary::ownerKey) ?: runCatching { settings.tracesOwner() }.getOrNull()
                        // Нов процес: предишният е спрял по средата на „Изход“, но изборът „остава“ е записан ([signOut]).
                        of == null -> runCatching { settings.keptDiaryOwner() }.getOrNull()
                        else -> null
                    }
                    if (traces) clearReaderTraces(keepDiaryFor = owner, keepGoalFor = of)
                }
            }
        }
    }

    /**
     * Личните следи на излезлия читател: съобщенията в паметта, историята на търсенето и
     * следите от известията (DataStore), читателският дневник, напомнянията за срок и чакащите
     * „Удължи“, показаните лични известия, прекият път „последната книга“ и отговорите на моста в
     * HTTP кеша. Шифрованият читателски кеш и сесията се трият в
     * [AuthRepository] — заедно с личните изображения (снимка в профила, корици на заети
     * книги; [readerCache], [evictPersonalImages]); останалите изображения остават.
     * [keepDiaryFor] — отпечатъкът на читателя, чийто дневник остава за следващия му вход ([KeptDiary]); `null` — трие се.
     * [keepGoalFor] — читателят, чиято цел остава с дневника (`null` — не се знае; целта сама помни чия е).
     */
    private suspend fun clearReaderTraces(keepDiaryFor: String? = null, keepGoalFor: String? = null) {
        // Първо началният екран: „Моята карта“ веднага спира да показва срока на излезлия читател.
        runCatching { WidgetUpdater.refreshCards(context) }.logFailure("signout.widget")
        // Личните съобщения изчезват веднага и от паметта (кешът им е в readerCache).
        runCatching { messages.clearPersonal() }.logFailure("signout.messages")
        runCatching { settings.clearPersonal() }.logFailure("signout.settings")
        runCatching { celebrations.clearReader() }.logFailure("signout.celebrations")
        // Читателският дневник (оценки и бележки) върви с историята на четенето — трие се при
        // изход, освен ако остава за същия читател (тогава се помни чий е).
        // Не се ли запише чий е, дневникът не остава (иначе би го видял и следващият читател).
        val kept = keepDiaryFor != null &&
            runCatching { settings.setKeptDiaryOwner(keepDiaryFor) }.logFailure("signout.diary").isSuccess
        if (!kept) {
            runCatching { database.readingDiary().clear() }.logFailure("signout.diary")
            runCatching { settings.setKeptDiaryOwner(null) }.logFailure("signout.diary")
        }
        // Целта за годината — като дневника: остава само с него.
        if (!kept || keepGoalFor != null) {
            runCatching { readingGoals.signOut(keptFor = keepGoalFor.takeIf { kept }) }.logFailure("signout.reading-goal")
        }
        // Напомнянията за срок на предишния читател — отменени, списъкът му — забравен.
        storedLoans.value = null
        runCatching { loanReminders.cancelAll() }.logFailure("signout.reminders")
        // Чакащите „Удължи“ от известията — нито заявка от чуждо име, нито известие след изхода.
        runCatching { RenewActionWorker.cancelAll(context) }.logFailure("signout.renew-actions")
        // Отменените задачи пазят заглавието на книгата и читателя още около ден — и те се махат.
        runCatching { WorkManager.getInstance(context).pruneWork() }.logFailure("signout.work")
        // Разговорът с ЯВОРА — въпросите му са следа, като историята на търсенето (съгласието за BgGPT остава).
        runCatching { if (yavoraTalk.isInitialized()) withContext(Dispatchers.Main) { yavora.reset() } }.logFailure("signout.yavora")
        // „Последната книга“ на иконата — следа от разглеждането, като историята на търсенето.
        runCatching { AppShortcuts.removeLastBook(context) }.logFailure("signout.shortcut")
        // Вече показаните известия за заемания и лични съобщения.
        runCatching { Notifier.cancelPersonal(context) }.logFailure("signout.notifications")
        runCatching { evictReaderApiFromHttpCache() }.logFailure("signout.http-cache")
        // Споделените картинки — слайдовете от „Моята читателска година“ са лични.
        runCatching { withContext(Dispatchers.IO) { ShareFiles.clear(context) } }.logFailure("signout.share")
        // Локалният дневник на грешките остава: без лични данни е (записите се изчистват при
        // запис), а при принудителен изход в него е и причината — изтриването би я загубило.
        runCatching { settings.setReaderTraces(false) }
        // Уиджетът не бива да показва заглавия на книги след изход.
        runCatching { WidgetUpdater.refresh(context) }
    }

    /**
     * Еднократно: отговорите на моста, кеширани от по-стари версии (преди собствения клиент без
     * кеш и `no-store`), се изтриват от HTTP кеша на [okHttp].
     */
    private suspend fun evictLegacyReaderHttpCache() {
        if (settings.readerHttpCacheEvicted()) return
        evictReaderApiFromHttpCache()
        settings.setReaderHttpCacheEvicted()
    }

    /** Изтрива от HTTP кеша на [okHttp] всички записи за адреса на моста (InvLib API). */
    private suspend fun evictReaderApiFromHttpCache() = withContext(Dispatchers.IO) {
        val host = config.inflibApiUrl.toHttpUrlOrNull()?.host ?: return@withContext
        val cache = okHttp.cache ?: return@withContext
        val urls = cache.urls()
        while (urls.hasNext()) {
            if (urls.next().toHttpUrlOrNull()?.host == host) urls.remove()
        }
    }

    /** Кешът на изображенията (Coil) — паметта и дискът. През Coil, а не с изтриване на папката: дисковият кеш е отворен. */
    private suspend fun clearImageCaches() = withContext(Dispatchers.IO) {
        runCatching {
            val images = SingletonImageLoader.get(context)
            images.memoryCache?.clear()
            images.diskCache?.clear()
        }
        Unit
    }

    /**
     * Само личните изображения ([urls]) — от паметта и от диска на Coil. Ключът и в двата е
     * самият адрес (Coil 3: UriKeyer / NetworkFetcher без собствен ключ); в паметта има по
     * запис за всеки размер, затова се махат всички ключове с този адрес.
     */
    private suspend fun evictPersonalImages(urls: Set<String>) = withContext(Dispatchers.IO) {
        val images = SingletonImageLoader.get(context)
        images.memoryCache?.let { memory -> memory.keys.filter { it.key in urls }.forEach { memory.remove(it) } }
        images.diskCache?.let { disk -> urls.forEach { disk.remove(it) } }
        Unit
    }

    /**
     * Напомнянията за срок на заемане — едно място, едно след друго (без надпревара
     * между стар и нов списък): при всеки запис на заеманията в кеша (екраните и фоновата
     * задача), при старт (от кеша) и при включване на известията — пренасрочване;
     * при изход или изключени известия за срокове — отмяна на всички.
     *
     * Пренасрочва се САМО разликата спрямо запомнения план ([LoanReminderSync]): при
     * непроменени заемания (обикновеният старт на процеса, вкл. всяко фоново събуждане)
     * нищо не се пипа — освен веднъж след обновяване на приложението (планът е от друга
     * версия: [SettingsStore.loanReminderPlanVersion]). Докато върви напомняне (LoanReminderWorker) — изчакване: неговото
     * restore()/опресняване не бива да подменя (REPLACE) самото него.
     * Тръгва веднъж, със създаването на [authRepository] ([watchReader]).
     */
    private fun watchLoanReminders(auth: AuthRepository) {
        appScope.launch {
            val signedIn = auth.state.map {
                when (it) {
                    is AuthState.SignedIn -> true
                    AuthState.SignedOut -> false
                    // Неизвестно или временно нечетима сесия — напомнянията остават.
                    AuthState.Unknown, AuthState.Unavailable -> null
                }
            }.distinctUntilChanged()
            val enabled = settings.settings.map { it.notifyLoans }.distinctUntilChanged()
            // collectLatest: по-нов списък отменя още чакащото прилагане на стария.
            combine(storedLoans, enabled, signedIn) { loans, on, inside -> Triple(loans, on, inside) }.collectLatest { (loans, on, inside) ->
                try {
                    syncLoanReminders(loans, on, inside)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Следващата промяна (или старт) опитва отново — планът не е записан.
                    Diagnostics.record("loans.reminders", e)
                }
            }
        }
    }

    private suspend fun syncLoanReminders(loans: List<Loan>?, on: Boolean, inside: Boolean?) {
        when {
            // Сесията още не е проверена — нищо не се променя.
            inside == null -> Unit
            !on || !inside -> {
                // Празен план = нищо не е планирано; отмяна само ако може да има нещо.
                if (settings.loanReminderPlan()?.isEmpty() != true) {
                    loanReminders.cancelAll()
                    settings.setLoanReminderPlan(emptySet(), config.versionCode)
                    planReminderAlarm()
                }
            }
            else -> {
                val list = loans ?: libraryRepository.cachedLoans()?.data ?: return
                LoanReminderScheduler.awaitIdle()
                val previous = settings.loanReminderPlan()
                // Работното време на библиотеката мени часа само при необичайни часове (виж LoanReminderPlan.remindTime).
                val hours = libraryHours()
                val hoursKey = LoanReminderPlan.hoursKey(hours)
                val diff = LoanReminderSync.diff(previous, list, hoursKey)
                // След обновяване — всички наново: вече поставените задачи пазят настройките на
                // старата версия (напр. паузата между опитите). Без двойни известия: вече
                // показаното пази дневникът (LoanReminderWorker), вървящото — awaitIdle().
                val sameVersion = settings.loanReminderPlanVersion() == config.versionCode
                val changes = if (sameVersion) diff else diff.copy(schedule = list.distinctBy { it.loanId })
                if (sameVersion && changes.isEmpty && previous != null) return
                loanReminders.applyChanges(changes, hours)
                settings.setLoanReminderPlan(LoanReminderSync.entries(list, hoursKey), config.versionCode, LoanReminderTimes.of(list, clock.now(), hours))
                planReminderAlarm()
            }
        }
    }

    /** Напомнянията са се променили — алармата се мести към най-близкото. Отделно: прекъсната промяна не я отменя. */
    private fun planReminderAlarm() {
        appScope.launch { runCatching { ReminderAlarm.plan(context, this@AppContainer) }.logFailure("reminder.plan") }
    }

    /**
     * Опреснява уиджета във фон (на ниво приложение, не на екрана) — напр. след
     * успешно зареждане на заеманията. Грешките се пренебрегват.
     */
    fun refreshWidget() {
        appScope.launch { runCatching { WidgetUpdater.refresh(context) } }
    }

    /**
     * „Изчисти временните данни“ — само публичните данни: новините, събитията, страниците, каталогът
     * (katalog.json с хеша/ETag-а, обобщението и „За теб“, индексът в базата), HTTP кешът,
     * изображенията (и кориците), свалените PDF документи, картинките за споделяне и прекият път „последната книга“. Сесията, картата, запазените новини, „Искам да прочета“,
     * напомнянията, историята и настройките остават.
     *
     * Върви на ниво приложение и без отмяна: излизането от „Настройки“ по средата не оставя
     * наполовина изчистен кеш (напр. празен индекс с търсачка към него до рестарт) —
     * екранът само чака края, за да покаже резултата. Второ натискане, докато тече, чака същото.
     */
    suspend fun clearPublicCache() {
        val job = synchronized(this) {
            clearing?.takeIf { it.isActive } ?: appScope.async(Dispatchers.IO) {
                withContext(NonCancellable) {
                    // Първо каталогът: спира попълването на индекса и забравя състоянието в паметта.
                    runCatching { catalogRepository.clear() }.logFailure("cache.catalog")
                    runCatching { publicCache.clear() }.logFailure("cache.public")
                    runCatching { okHttp.cache?.evictAll() }
                    runCatching { documents.clear() }.logFailure("cache.documents")
                    runCatching { newspaper.clear() }.logFailure("cache.newspaper")
                    runCatching { ShareFiles.clear(context) }.logFailure("cache.share")
                    runCatching { org.chyavorec.app.ui.screens.donate.DonationPhotos.clear(context) }.logFailure("cache.donate")
                    runCatching { AppShortcuts.removeLastBook(context) }.logFailure("cache.shortcut")
                    clearImageCaches()
                }
            }.also { clearing = it }
        }
        job.await()
    }

    @Volatile private var clearing: Deferred<Unit>? = null
}

/** Кодът на читалището в моста за членската карта (`/api/members/{код}/…`; и в AAD на CHM2 кодовете). */
private const val MEMBERS_ORG = "yavorec"

/** Колко чака проверката онлайн, преди кодът да се провери без интернет (с ключовете на телефона). */
private const val VERIFIER_TIMEOUT_S = 8L
