package org.chyavorec.app.update

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.ConnectivityManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.VisibleForTesting
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.pm.PackageInfoCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.OkHttpClient
import okhttp3.Request
import org.chyavorec.app.AppConfig
import org.chyavorec.app.R
import org.chyavorec.app.data.local.SettingsStore
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.notifications.Channel
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.app.notifications.ReminderAlarm
import org.chyavorec.app.ui.components.UpdateDialog
import org.chyavorec.app.ui.components.UpdateReadyCard
import org.chyavorec.app.ui.components.updateStatusText
import org.chyavorec.core.AppClock
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.Outcome
import org.chyavorec.core.logFailure
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.data.update.ApkSigners
import org.chyavorec.data.update.Checksums
import org.chyavorec.data.update.DexMetadata
import org.chyavorec.data.update.SigningCheck
import org.chyavorec.data.update.UpdateChecker
import org.chyavorec.data.update.UpdateInfo
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.DigestOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/** Състояние на обновяването — показва се в диалога и в настройките. */
sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val info: UpdateInfo) : UpdateState
    /** [progress] е от 0 до 1, или `null`, ако размерът не е известен. */
    data class Downloading(val info: UpdateInfo, val progress: Float?) : UpdateState
    data class Ready(val info: UpdateInfo) : UpdateState
    /** Потребителят трябва да разреши „Инсталиране на неизвестни приложения“ за това приложение. */
    data class NeedsPermission(val info: UpdateInfo) : UpdateState
    data class Installing(val info: UpdateInfo) : UpdateState
    data class Failed(val reason: UpdateFailure, val info: UpdateInfo?) : UpdateState
}

enum class UpdateFailure { CHECK, DOWNLOAD, CHECKSUM, SIGNATURE, INSTALL }

/** „Какво ново във версия X“ — показва се веднъж след обновяване до [versionName]. */
data class WhatsNew(val versionCode: Int, val versionName: String, val notes: String, val notesEn: String) {
    fun notesFor(english: Boolean): String = if (english && notesEn.isNotBlank()) notesEn else notes

    /**
     * Показаните на този език бележки ([notesFor]) са само общият текст („Подобрения и
     * поправки.“) — тогава листът не се показва. Раздел само с `### bg` дава на английски
     * общия текст (tools/whats_new.py), затова се решава поотделно за всеки език.
     */
    fun isGenericFor(english: Boolean): Boolean = notesFor(english).isGenericNote()

    /** Общият текст и на двата езика — записът изобщо не се пази за показване. */
    val isGeneric: Boolean get() = isGenericFor(english = false) && isGenericFor(english = true)

    fun encode(): String = buildJsonObject {
        put("versionCode", versionCode)
        put("versionName", versionName)
        put("notes", notes)
        put("notesEn", notesEn)
    }.toString()

    companion object {
        /** Общият текст от release.yml, когато в store/whats-new.md няма раздел за версията (tools/whats_new.py). */
        private val GENERIC = setOf("Подобрения и поправки.", "Improvements and fixes.")
        private fun String.isGenericNote() = trim().removePrefix("•").trim() in GENERIC

        fun of(info: UpdateInfo) = WhatsNew(info.versionCode, info.versionName, info.notes, info.notesEn)

        fun decode(text: String): WhatsNew? = runCatching {
            val o = Json.parseToJsonElement(text).jsonObject
            WhatsNew(
                versionCode = o.getValue("versionCode").jsonPrimitive.int,
                versionName = o.getValue("versionName").jsonPrimitive.content,
                notes = o["notes"]?.jsonPrimitive?.content.orEmpty(),
                notesEn = o["notesEn"]?.jsonPrimitive?.content.orEmpty(),
            )
        }.getOrNull()
    }
}

/**
 * Самообновяване на APK, инсталиран извън Google Play (от GitHub Releases).
 *
 * 1. `update.json` от последното release → по-висок versionCode ли е;
 * 2. изтегляне на APK файла в личната папка на приложението;
 * 3. проверка на SHA-256 от манифеста **и** че APK-то е за същия пакет,
 *    със същата версия и подписано със същия ключ като инсталираното;
 * 4. инсталиране през [PackageInstaller]. На Android 12+ системата може да
 *    обнови без въпрос, ако приложението само е инсталирало предишната версия;
 *    иначе показва стандартния системен диалог за потвърждение.
 *
 * Само в build-овете извън Google Play (src/selfUpdate, виж [SelfUpdate]); и тук се изпълнява
 * само в prodRelease ([AppConfig.selfUpdate]) — в debug build-овете е изключено.
 */
class AppUpdater(
    private val context: Context,
    okHttp: OkHttpClient,
    http: HttpFetcher,
    private val config: AppConfig,
    private val settings: SettingsStore,
    private val clock: AppClock,
) : SelfUpdate {
    override val enabled: Boolean = config.selfUpdate && config.updateManifestUrl.isNotBlank()
    val installedVersionName: String get() = config.versionName

    private val checker = UpdateChecker(http, config.updateManifestUrl)
    /**
     * Изтеглянето може да трае повече от общия timeout на споделения клиент.
     * Без HTTP кеш: APK-то (десетки MB) иначе би изместило всичко друго от него.
     */
    private val downloadClient by lazy {
        okHttp.newBuilder().cache(null).callTimeout(0, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build()
    }
    private val dir get() = File(context.noBackupFilesDir, "updates")
    /** Грешка в обновяването никога не бива да срине приложението. */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, _ -> })
    private val mutex = Mutex()

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    /** Молба към UI да покаже диалога (напр. след докосване на известие). */
    private val _prompt = MutableStateFlow(false)
    val prompt: StateFlow<Boolean> = _prompt.asStateFlow()

    /** „Какво ново“ след обновяване — докато не бъде затворено (виж [loadWhatsNew]). */
    private val _whatsNew = MutableStateFlow<WhatsNew?>(null)
    val whatsNew: StateFlow<WhatsNew?> = _whatsNew.asStateFlow()

    /** Проверката, пусната от UI (диалог/настройки) — за да не тръгнат две едновременно. */
    @Volatile private var uiCheck: Job? = null

    /**
     * Показва диалога. Ако още няма данни за версията (напр. докоснато известие в
     * нов процес, а проверката при стартиране е пропусната, защото е правена
     * скоро) — те се зареждат, за да има какво да покаже диалогът.
     */
    override fun showPrompt() {
        if (!enabled) return
        _prompt.value = true
        if (_state.value == UpdateState.Idle && uiCheck?.isActive != true) {
            uiCheck = scope.launch { check(userInitiated = true) }
        }
    }
    fun hidePrompt() { _prompt.value = false }

    /**
     * При стартиране на приложението: тиха проверка (най-много веднъж на
     * [LAUNCH_CHECK_INTERVAL_MS], заедно с фоновите); по Wi-Fi новата версия се
     * изтегля веднага. Диалогът се показва, освен ако потребителят е отложил
     * същата версия („По-късно“ — за [SNOOZE_MS]). Ръчната проверка ([checkNow])
     * не е ограничена.
     */
    override fun checkOnLaunch() {
        if (!enabled) return
        scope.launch {
            cleanup()
            loadWhatsNew()
            if (!settings.current().autoUpdate) return@launch
            val sinceLast = clock.now().toEpochMilli() - settings.lastUpdateCheck.first()
            if (sinceLast in 0L until LAUNCH_CHECK_INTERVAL_MS) {
                // Проверката е правена скоро, но изтеглената версия чака („По-късно“) — да я
                // предлагат настройките (без диалог: отлагането важи).
                restoreDownloaded()
                return@launch
            }
            val info = check(userInitiated = false) ?: return@launch
            if (isUnmetered()) download(info)
            val s = _state.value
            if ((s is UpdateState.Available || s is UpdateState.Ready) &&
                !settings.updateSnoozed(info.versionCode, clock.now().toEpochMilli())
            ) {
                _prompt.value = true
            }
        }
    }

    /**
     * Бележките на току-що инсталираната версия (записани при [install]) — веднъж: записът се
     * изтрива, щом се покажат. Запис за по-стара версия вече не важи; за по-нова — тя още не е
     * инсталирана и записът остава. Само общият текст ([WhatsNew.isGeneric]) не се показва
     * (а за единия език — [WhatsNew.isGenericFor] в листа).
     */
    internal suspend fun loadWhatsNew() {
        val saved = settings.pendingWhatsNew() ?: return
        val w = WhatsNew.decode(saved)
        if (w != null && w.versionCode > config.versionCode) return
        settings.setPendingWhatsNew(null)
        if (w != null && w.versionCode == config.versionCode && w.notes.isNotBlank() && !w.isGeneric) _whatsNew.value = w
    }

    fun dismissWhatsNew() { _whatsNew.value = null }

    /**
     * Изтеглена (и проверена) версия от предишно пускане — след „По-късно“ и рестарт състоянието
     * е празно, а файлът е тук. Данните за версията (име, сума) идват от update.json — тихо, само
     * ако има такъв файл; после [check] я разпознава като готова ([UpdateState.Ready]).
     * @return дали се стигна до проверка.
     */
    internal suspend fun restoreDownloaded(): Boolean = withContext(Dispatchers.IO) {
        if (!enabled || _state.value != UpdateState.Idle) return@withContext false
        val pending = dir.listFiles()?.any { f ->
            f.name.endsWith(".apk") && (f.name.removePrefix("update-").substringBefore('.').toIntOrNull() ?: 0) > config.versionCode
        } == true
        if (!pending) return@withContext false
        check(userInitiated = false)
        true
    }

    /** От „Настройки › Обновления“: ако има изтеглена версия, да се види веднага (виж [restoreDownloaded]). */
    fun restoreDownloadedAsync() {
        if (!enabled || _state.value != UpdateState.Idle || uiCheck?.isActive == true) return
        uiCheck = scope.launch { restoreDownloaded() }
    }

    /** „По-късно“ в диалога. */
    fun snooze() {
        _prompt.value = false
        val info = currentInfo() ?: return
        scope.launch { settings.snoozeUpdate(info.versionCode, clock.now().toEpochMilli() + SNOOZE_MS) }
    }

    /** „Провери за нова версия“ от настройките: диалогът веднага (с „Проверка…“), после резултатът. */
    override fun checkNow() {
        if (!enabled) return
        uiCheck = scope.launch {
            val info = check(userInitiated = true)
            if (info != null) _prompt.value = true
        }
        showPrompt()
    }

    /**
     * Автоматично обновяване (PeriodicSyncWorker): проверка → изтегляне (само по Wi-Fi/неограничена
     * мрежа) → тихо инсталиране, ако системата го позволява и приложението не се използва в момента;
     * иначе — едно известие за версията (нощем — без звук).
     */
    override suspend fun checkInBackground() {
        if (!enabled) return
        val info = check(userInitiated = false) ?: return
        val file = if (isUnmetered()) download(info) else null

        if (file != null && canUpdateSilently() && !appInForeground()) {
            if (install(background = true)) return
        }
        if (settings.notifiedUpdateCode() != info.versionCode) {
            val title = if (file != null) R.string.notif_update_ready else R.string.notif_update_available
            Notifier.show(
                context, Channel.UPDATES, UpdateInstallReceiver.NOTIFICATION_ID,
                context.getString(title, info.versionName),
                context.getString(R.string.notif_update_text), UpdateInstallReceiver.DEEP_LINK,
                silent = ReminderAlarm.isNight(clock.now()),
            )
            settings.setNotifiedUpdateCode(info.versionCode)
        }
    }

    @Composable
    override fun Dialog() = UpdateDialog(this)

    @Composable
    override fun ReadyCard(modifier: Modifier) {
        val current by state.collectAsStateWithLifecycle()
        // Изтеглена версия от предишно пускане (отложена с „По-късно“) — да се види и тук.
        LaunchedEffect(this) { restoreDownloadedAsync() }
        UpdateReadyCard(current, this, modifier)
    }

    @Composable
    override fun statusText(): String {
        val current by state.collectAsStateWithLifecycle()
        return updateStatusText(current, this)
    }

    /**
     * „Изтегли и инсталирай“: изтеглянето е задача на WorkManager ([UpdateDownloadWorker]) —
     * продължава и след излизане от приложението, с известие за хода ѝ. Ако задачата не може
     * да се пусне — както преди, в процеса (ходът се вижда само в диалога).
     */
    fun startDownloadAndInstall() {
        val info = currentInfo() ?: return
        cancelRequested = false
        // Версията (за ранното известие на задачата) — във входните данни: състоянието по-долу
        // става „Проверка…“, преди задачата да го прочете, и [currentInfo] там е `null`.
        val queued = runCatching { UpdateDownloadWorker.enqueue(context, info) }.logFailure("update.enqueue").isSuccess
        if (queued) {
            queuedInfo = info
            // Задачата първо проверява версията наново (виж UpdateDownloadWorker) — в диалога веднага.
            _state.value = UpdateState.Checking
            return
        }
        scope.launch {
            if (download(info) != null) install(background = false)
        }
    }

    /** Поискан е отказ — изтеглянето спира при следващото парче ([fetchOnce]). */
    @Volatile private var cancelRequested = false

    /** Версията, за която е пусната задачата за изтегляне — към нея се връща прекъсната проверка ([abandonCheck]). */
    @Volatile private var queuedInfo: UpdateInfo? = null

    /**
     * Проверката е прекъсната (отказ, спряна задача, грешка): диалогът не остава на „Проверка…“ —
     * връща се към [restore] или към предложението за изтеглената версия ([queuedInfo]), иначе — нищо.
     */
    internal fun abandonCheck(restore: UpdateState? = null) {
        if (_state.value != UpdateState.Checking) return
        _state.value = restore?.takeIf { it != UpdateState.Checking }
            ?: queuedInfo?.let { UpdateState.Available(it) }
            ?: UpdateState.Idle
    }

    /** „Отказ“ (известието или диалогът): изтеглянето спира, а частично изтегленият файл се изтрива. */
    fun cancelDownload() {
        cancelRequested = true
        runCatching { UpdateDownloadWorker.cancel(context) }.logFailure("update.cancel")
        scope.launch {
            // Текущото изтегляне държи mutex-а — файловете се трият, едва след като то спре.
            mutex.withLock {
                cancelRequested = false
                dir.listFiles()?.filter { it.name.endsWith(".part") || it.name.endsWith(".part.tag") }?.forEach { it.delete() }
                val s = _state.value
                if (s is UpdateState.Downloading) _state.value = UpdateState.Available(s.info)
                // Отказ още по време на проверката (задачата е спряна, преди да започне изтеглянето).
                abandonCheck()
            }
        }
    }

    fun startInstall() {
        scope.launch { install(background = false) }
    }

    /** След връщане от системните настройки за „неизвестни приложения“. */
    fun onResume() {
        val s = _state.value
        if (s is UpdateState.NeedsPermission && canRequestInstalls()) startInstall()
    }

    /**
     * @return новата версия или `null` (няма нова, грешка или изключено).
     * При [userInitiated] = false грешките не се показват.
     */
    suspend fun check(userInitiated: Boolean): UpdateInfo? {
        if (!enabled) return null
        val busy = _state.value
        if (busy is UpdateState.Downloading || busy is UpdateState.Installing) return (busy as? UpdateState.Downloading)?.info
        _state.value = UpdateState.Checking
        var done = false
        try {
            return checked(userInitiated).also { done = true }
        } finally {
            // Прекъсната проверка (CancellationException и др.) — не „Проверка…“ завинаги.
            if (!done) abandonCheck(busy)
        }
    }

    private suspend fun checked(userInitiated: Boolean): UpdateInfo? {
        val result = checker.check(config.versionCode, Build.VERSION.SDK_INT)
        settings.setLastUpdateCheck(clock.now().toEpochMilli())
        return when (result) {
            is Outcome.Failure -> {
                _state.value = if (userInitiated) UpdateState.Failed(UpdateFailure.CHECK, null) else UpdateState.Idle
                null
            }
            is Outcome.Success -> {
                val info = result.value
                if (info == null) {
                    _state.value = UpdateState.UpToDate
                    cleanup()
                } else {
                    _state.value = if (verifiedFile(info) != null) UpdateState.Ready(info) else UpdateState.Available(info)
                }
                info
            }
        }
    }

    /**
     * Изтегля и проверява APK файла. Повторно извикване за същата версия ползва вече
     * изтегления файл; прекъснато изтегляне продължава оттам, докъдето е стигнало
     * (HTTP Range), а контролната сума се проверява за целия файл.
     */
    suspend fun download(info: UpdateInfo): File? = mutex.withLock {
        withContext(Dispatchers.IO) {
            verifiedFile(info)?.let {
                fetchDexMetadata(info)
                _state.value = UpdateState.Ready(info)
                return@withContext it
            }
            _state.value = UpdateState.Downloading(info, if (info.sizeBytes != null) 0f else null)
            dir.mkdirs()
            val part = File(dir, "update-${info.versionCode}.apk.part")
            // Валидаторът (ETag/Last-Modified) на частично изтегления файл — за If-Range.
            val validator = File(dir, "update-${info.versionCode}.apk.part.tag")
            val discard = {
                part.delete()
                validator.delete()
            }
            val target = apkFile(info)
            val digest = try {
                fetch(info, part, validator) { isActive }
            } catch (e: Exception) {
                // Прекъсване (задачата е спряна) или грешка в мрежата: наличната част остава за продължаване.
                if (e is CancellationException) {
                    _state.value = UpdateState.Available(info)
                    throw e
                }
                // Отказ от потребителя: без продължаване по-късно — частта се изтрива.
                if (e is CancelledException) {
                    discard()
                    _state.value = UpdateState.Available(info)
                    return@withContext null
                }
                Diagnostics.record("update.download", e)
                if (e is TooLargeException) discard()
                _state.value = UpdateState.Failed(UpdateFailure.DOWNLOAD, info)
                return@withContext null
            }
            validator.delete()
            val sha = digest.digest().joinToString("") { "%02x".format(it) }
            if (sha != info.sha256) {
                Diagnostics.note("update.download", "checksum mismatch")
                discard()
                _state.value = UpdateState.Failed(UpdateFailure.CHECKSUM, info)
                return@withContext null
            }
            // Подписът — едва след като сумата от update.json е потвърдена (по-горе).
            when (apkCheck(part, info)) {
                ApkCheck.OK -> Unit
                ApkCheck.WRONG_SIGNATURE -> {
                    discard()
                    _state.value = UpdateState.Failed(UpdateFailure.SIGNATURE, info)
                    return@withContext null
                }
                // Неразчетен подпис = неуспешна проверка (не „по-добре инсталирай“): файлът се изтрива.
                ApkCheck.INVALID -> {
                    discard()
                    _state.value = UpdateState.Failed(UpdateFailure.CHECKSUM, info)
                    return@withContext null
                }
            }
            target.delete()
            if (!part.renameTo(target)) {
                discard()
                _state.value = UpdateState.Failed(UpdateFailure.DOWNLOAD, info)
                return@withContext null
            }
            // Сумата току-що е сметната — файлът не се хешира повторно (виж [sha256Of]).
            verified = VerifiedApk(target.absolutePath, target.length(), target.lastModified(), sha)
            fetchDexMetadata(info)
            _state.value = UpdateState.Ready(info)
            target
        }
    }

    /**
     * Изтегля [part] докрай и връща SHA-256 на целия файл (заедно с вече наличната част).
     * [active] — задачата още тече (иначе спира между две парчета, а частта остава).
     */
    private fun fetch(info: UpdateInfo, part: File, validator: File, active: () -> Boolean): MessageDigest {
        fetchOnce(info, part, validator, active)?.let { return it }
        // Наличната част не пасва на файла на сървъра (416) — отначало.
        part.delete()
        validator.delete()
        return fetchOnce(info, part, validator, active) ?: throw IOException("range not satisfiable")
    }

    /** @return сумата или `null`, ако сървърът отхвърли продължаването (416). */
    private fun fetchOnce(info: UpdateInfo, part: File, validator: File, active: () -> Boolean): MessageDigest? {
        val digest = MessageDigest.getInstance("SHA-256")
        var existing = if (part.isFile) part.length() else 0L
        val expected = info.sizeBytes
        if (existing > MAX_APK_BYTES || (expected != null && existing > expected)) {
            part.delete()
            validator.delete()
            existing = 0L
        }
        // Файлът е изтеглен целият, но не е бил проверен (напр. процесът е спрян) — без заявка.
        if (expected != null && existing > 0L && existing == expected) {
            digestFile(part, digest)
            return digest
        }
        val builder = Request.Builder().url(info.apkUrl).header("User-Agent", "ChitalishteYavorec-Android/${config.versionName}")
        if (existing > 0L) {
            builder.header("Range", "bytes=$existing-")
            // If-Range: ако файлът на сървъра е сменен, идва целият (200) вместо чуждо парче.
            runCatching { validator.readText().trim() }.getOrNull()?.takeIf { it.isNotEmpty() }?.let { builder.header("If-Range", it) }
        }
        downloadClient.newCall(builder.build()).execute().use { response ->
            if (response.code == 416 && existing > 0L) return null
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body
            val resume = existing > 0L && response.code == 206
            if (resume) {
                // „bytes <начало>-<край>/<общо>“ — парчето трябва да започва точно след наличното.
                val range = response.header("Content-Range").orEmpty()
                if (!range.startsWith("bytes $existing-")) throw IOException("bad Content-Range")
                digestFile(part, digest)
            } else {
                if (response.code == 206) throw IOException("unexpected partial content")
                // 200: сървърът праща целия файл (не поддържа Range или файлът е сменен) — отначало.
                existing = 0L
                val tag = response.header("ETag")?.takeUnless { it.startsWith("W/") } ?: response.header("Last-Modified")
                if (tag.isNullOrBlank()) validator.delete() else runCatching { validator.writeText(tag) }
            }
            val total = body.contentLength().takeIf { it > 0 }?.let { it + existing } ?: expected
            if (total != null && total > MAX_APK_BYTES) throw TooLargeException()
            body.byteStream().use { input ->
                DigestOutputStream(FileOutputStream(part, resume), digest).use { out ->
                    val buf = ByteArray(64 * 1024)
                    var read = existing
                    var lastReported = -1
                    while (true) {
                        if (cancelRequested) throw CancelledException()
                        if (!active()) throw CancellationException("update download stopped")
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        read += n
                        if (read > MAX_APK_BYTES) throw TooLargeException()
                        if (total != null) {
                            val pct = (read * 100 / total).toInt()
                            if (pct != lastReported) {
                                lastReported = pct
                                _state.value = UpdateState.Downloading(info, (read.toFloat() / total).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
            }
        }
        return digest
    }

    private fun digestFile(file: File, digest: MessageDigest) {
        file.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                digest.update(buf, 0, n)
            }
        }
    }

    private class TooLargeException : IOException("too large")
    private class CancelledException : IOException("cancelled")

    /** Android-ът, за който се избира .dm; тестовете го подменят. */
    @VisibleForTesting
    internal var sdkInt: Int = Build.VERSION.SDK_INT

    private fun dmFile(info: UpdateInfo) = File(dir, "update-${info.versionCode}.dm")

    /** Белег: инсталиране с .dm на тази версия вече е опитано — следващите опити са без него. */
    private fun dmTried(info: UpdateInfo) = File(dir, "update-${info.versionCode}.dm.tried")

    /**
     * Профилът за бърз старт за този Android ([UpdateInfo.dexMetadataFor]) — по желание: изтегля
     * се след APK-а, проверява се сумата му и всяка грешка просто го пропуска (обновяването е
     * същото и без него). Вече изтеглен и проверен файл не се тегли пак.
     * @return проверения файл или `null`.
     */
    internal fun fetchDexMetadata(info: UpdateInfo): File? {
        if (!DEX_METADATA_ENABLED) return null
        val dm = info.dexMetadataFor(sdkInt) ?: return null
        if (dmTried(info).exists()) return null
        val target = dmFile(info)
        val part = File(dir, "update-${info.versionCode}.dm.part")
        return try {
            if (target.isFile && Checksums.sha256(target) == dm.sha256) return target
            target.delete()
            dir.mkdirs()
            val request = Request.Builder().url(dm.url).header("User-Agent", "ChitalishteYavorec-Android/${config.versionName}").build()
            val digest = MessageDigest.getInstance("SHA-256")
            downloadClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                response.body.byteStream().use { input ->
                    DigestOutputStream(FileOutputStream(part), digest).use { out ->
                        val buf = ByteArray(64 * 1024)
                        var read = 0L
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            read += n
                            if (read > DexMetadata.MAX_BYTES) throw IOException("dm too large")
                            out.write(buf, 0, n)
                        }
                    }
                }
            }
            if (digest.digest().joinToString("") { "%02x".format(it) } != dm.sha256) throw IOException("dm checksum mismatch")
            if (!part.renameTo(target)) throw IOException("dm rename failed")
            target
        } catch (e: Exception) {
            // Само белег в локалния дневник: без .dm обновяването продължава както досега.
            Diagnostics.note("update.dm", e.message ?: e.javaClass.simpleName)
            part.delete()
            target.delete()
            null
        }
    }

    /** Изтегленият и проверен .dm за инсталиране, ако има такъв и още не е опитван (Android 9+). */
    internal fun dexMetadataForInstall(info: UpdateInfo): File? {
        if (!DEX_METADATA_ENABLED || sdkInt < DexMetadata.MIN_SDK || dmTried(info).exists()) return null
        val dm = info.dexMetadataFor(sdkInt) ?: return null
        val f = dmFile(info).takeIf { it.isFile } ?: return null
        return if (runCatching { Checksums.sha256(f) }.getOrNull() == dm.sha256) f else { f.delete(); null }
    }

    /** Записът на .dm в сесията не стана — сесията се изоставя и се прави нова без него. */
    private class DexMetadataWriteException(cause: Throwable) : IOException(cause)

    /** Последната сесия съдържаше .dm (за [onInstallResult]: при неуспех заради него — още веднъж без него). */
    @Volatile internal var lastSessionHadDm = false
    @Volatile private var lastInstallBackground = false

    /**
     * Инсталиране на изтеглената версия. При [background] = true (фонова задача)
     * се допуска само тихо обновяване; ако системата поиска потвърждение,
     * вместо диалог се показва известие.
     */
    suspend fun install(background: Boolean): Boolean = withContext(Dispatchers.IO) {
        val info = currentInfo() ?: return@withContext false
        val file = verifiedFile(info) ?: run {
            _state.value = UpdateState.Available(info)
            return@withContext false
        }
        if (!canRequestInstalls()) {
            _state.value = UpdateState.NeedsPermission(info)
            return@withContext false
        }
        _state.value = UpdateState.Installing(info)
        // Бележките — за листа „Какво ново“ при първото отваряне на новата версия.
        // Грешка в записа не спира инсталирането.
        if (info.notes.isNotBlank()) {
            try {
                settings.setPendingWhatsNew(WhatsNew.of(info).encode())
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Diagnostics.record("update.whatsNew", e)
            }
        }
        try {
            lastInstallBackground = background
            val dm = runCatching { dexMetadataForInstall(info) }.getOrNull()
            try {
                commitSession(file, dm?.let { it to dmTried(info) }, background)
            } catch (e: DexMetadataWriteException) {
                // .dm не се записа (напр. системата не го приема) — същото обновяване без него.
                Diagnostics.note("update.dm", "write: ${e.cause?.javaClass?.simpleName}")
                runCatching { dm?.delete() }
                commitSession(file, null, background)
            }
            true
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Diagnostics.record("update.install", e)
            _state.value = UpdateState.Failed(UpdateFailure.INSTALL, info)
            false
        }
    }

    /**
     * Сесия на PackageInstaller с APK-а и (Android 9+, ако има) .dm до него — `base.dm` до
     * `base.apk`; системата компилира приложението по профила още при инсталирането. [dm] е
     * файлът и белегът му ([dmTried]). Записът на .dm е отделно: грешка в него изоставя сесията
     * ([DexMetadataWriteException]) и [install] прави нова само с APK-а.
     */
    private fun commitSession(file: File, dm: Pair<File, File>?, background: Boolean) {
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(context.packageName)
            setSize(file.length() + (dm?.first?.length() ?: 0L))
            setInstallReason(PackageManager.INSTALL_REASON_USER)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
            }
        }
        val sessionId = installer.createSession(params)
        installer.openSession(sessionId).use { session ->
            try {
                session.openWrite("base.apk", 0, file.length()).use { out ->
                    file.inputStream().use { it.copyTo(out) }
                    session.fsync(out)
                }
            } catch (e: Exception) {
                // Недописана сесия не остава да заема място до рестарт — изоставя се; грешката е за [install].
                runCatching { session.abandon() }
                throw e
            }
            if (dm != null) {
                val (metadata, tried) = dm
                try {
                    session.openWrite("base.dm", 0, metadata.length()).use { out ->
                        metadata.inputStream().use { it.copyTo(out) }
                        session.fsync(out)
                    }
                } catch (e: Exception) {
                    runCatching { session.abandon() }
                    throw DexMetadataWriteException(e)
                }
                // Само веднъж на версия: ако инсталирането с него пропадне, следващото е без него.
                runCatching { tried.createNewFile() }
            }
            lastSessionHadDm = dm != null
            val intent = Intent(context, UpdateInstallReceiver::class.java)
                .setPackage(context.packageName)
                .putExtra(UpdateInstallReceiver.EXTRA_BACKGROUND, background)
            // Системата добавя статуса като extra, затова PendingIntent-ът трябва да е mutable (изричен Intent).
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0)
            val pending = PendingIntent.getBroadcast(context, sessionId, intent, flags)
            session.commit(pending.intentSender)
        }
    }

    /** Отговор от системата след инсталиране (виж [UpdateInstallReceiver]). */
    fun onInstallResult(status: Int) {
        val info = currentInfo() ?: return
        val hadDm = lastSessionHadDm
        lastSessionHadDm = false
        when (installOutcome(status, hadDm)) {
            InstallOutcome.RETRY_WITHOUT_DM -> {
                // Сесията с .dm пропадна по причина, която може да е от профила: още веднъж, само с APK-а
                // (белегът [dmTried] вече е сложен) — обновяването никога не пропада заради профила.
                Diagnostics.note("update.dm", "install with dm failed ($status), retrying without it")
                runCatching { dmFile(info).delete() }
                _state.value = UpdateState.Ready(info)
                scope.launch { install(lastInstallBackground) }
            }
            InstallOutcome.DECLINED -> {
                // Отказ в системния диалог — не е грешка, файлът остава готов; следващият опит може пак с .dm.
                if (hadDm) runCatching { dmTried(info).delete() }
                _state.value = UpdateState.Ready(info)
            }
            InstallOutcome.DONE -> _state.value = UpdateState.Idle
            // Истинската причина веднага, без втори системен диалог (белегът остава — следващият опит е без .dm).
            InstallOutcome.SIGNATURE -> _state.value = UpdateState.Failed(UpdateFailure.SIGNATURE, info)
            InstallOutcome.FAILED -> _state.value = UpdateState.Failed(UpdateFailure.INSTALL, info)
        }
    }

    /** Фоновата задача остави инсталирането за по-късно (нужно е потвърждение). */
    fun onNeedsConfirmation() {
        currentInfo()?.let {
            // Сесията от фона е изоставена, без да е опитана — .dm остава за следващия опит.
            if (lastSessionHadDm) runCatching { dmTried(it).delete() }
            lastSessionHadDm = false
            _state.value = UpdateState.Ready(it)
        }
    }

    fun dismissError() {
        if (_state.value is UpdateState.Failed || _state.value is UpdateState.UpToDate) _state.value = UpdateState.Idle
    }

    fun currentInfo(): UpdateInfo? = when (val s = _state.value) {
        is UpdateState.Available -> s.info
        is UpdateState.Downloading -> s.info
        is UpdateState.Ready -> s.info
        is UpdateState.NeedsPermission -> s.info
        is UpdateState.Installing -> s.info
        is UpdateState.Failed -> s.info
        else -> null
    }

    fun canRequestInstalls(): Boolean = context.packageManager.canRequestPackageInstalls()

    /** Android 12+ обновява без въпрос само ако това приложение е инсталирало текущата версия. */
    fun canUpdateSilently(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        val installer = runCatching { context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName }.getOrNull()
        return installer == context.packageName && canRequestInstalls()
    }

    suspend fun appInForeground(): Boolean = withContext(Dispatchers.Main) {
        ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
    }

    fun isUnmetered(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        return !cm.isActiveNetworkMetered
    }

    private fun apkFile(info: UpdateInfo) = File(dir, "update-${info.versionCode}.apk")

    private fun verifiedFile(info: UpdateInfo): File? {
        val f = apkFile(info)
        if (!f.isFile) return null
        return if (sha256Of(f) == info.sha256) f else { f.delete(); null }
    }

    /** Проверената сума на изтегления файл — за същия път, размер и време на промяна не се смята наново. */
    private data class VerifiedApk(val path: String, val length: Long, val modified: Long, val sha256: String)
    @Volatile private var verified: VerifiedApk? = null

    /** SHA-256 на файла; APK-то (десетки MB) се хешира веднъж, а не при всяка проверка/инсталиране. */
    private fun sha256Of(f: File): String? {
        val length = f.length()
        val modified = f.lastModified()
        verified?.let { v -> if (v.path == f.absolutePath && v.length == length && v.modified == modified) return v.sha256 }
        val sha = runCatching { Checksums.sha256(f) }.getOrNull() ?: return null
        verified = VerifiedApk(f.absolutePath, length, modified, sha)
        return sha
    }

    /** Изтрива изтеглени файлове за вече инсталирани (или по-стари) версии. */
    private fun cleanup() {
        dir.listFiles()?.forEach { f ->
            val code = f.name.removePrefix("update-").substringBefore('.').toIntOrNull()
            if (code == null || code <= config.versionCode) f.delete()
        }
    }

    internal enum class ApkCheck { OK, WRONG_SIGNATURE, INVALID }

    /** Проверката на изтегления APK ([verifyApk]); тестовете я подменят — Robolectric не чете APK файлове. */
    @VisibleForTesting
    internal var apkCheck: (File, UpdateInfo) -> ApkCheck = { file, info -> verifyApk(file, info) }

    /**
     * Пакетът, версията и подписът на изтегления APK. Подписите се сравняват изцяло
     * ([SigningCheck]); ако не могат да се разчетат (от APK-то или от инсталираното
     * приложение) — отказ, а причината остава в локалния дневник.
     */
    private fun verifyApk(file: File, info: UpdateInfo): ApkCheck {
        val pm = context.packageManager
        val archive = packageInfo("archive") { flags -> pm.getPackageArchiveInfo(file.absolutePath, flags) }
        if (archive == null) {
            Diagnostics.note("update.verify", "archive unreadable")
            return ApkCheck.INVALID
        }
        if (archive.packageName != context.packageName) {
            Diagnostics.note("update.verify", "wrong package")
            return ApkCheck.INVALID
        }
        if (PackageInfoCompat.getLongVersionCode(archive) != info.versionCode.toLong()) {
            Diagnostics.note("update.verify", "wrong version")
            return ApkCheck.INVALID
        }
        val installed = packageInfo("installed") { flags -> pm.getPackageInfo(context.packageName, flags) }
        // Двете страни се сравняват по един и същи начин: ако едната няма signingInfo — и двете по signatures.
        val legacy = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) archive.signingInfo == null || installed?.signingInfo == null else true
        return when (SigningCheck.decide(signers(archive, legacy, "archive"), installed?.let { signers(it, legacy, "installed") })) {
            SigningCheck.Result.MATCH -> ApkCheck.OK
            SigningCheck.Result.MISMATCH -> {
                Diagnostics.note("update.verify", "signature mismatch")
                ApkCheck.WRONG_SIGNATURE
            }
            SigningCheck.Result.UNREADABLE -> {
                Diagnostics.note("update.verify", "signatures unreadable")
                ApkCheck.INVALID
            }
        }
    }

    /**
     * Android 9+ — `GET_SIGNING_CERTIFICATES` (с веригата на смяна на ключа), по-старите —
     * `GET_SIGNATURES`. На Android 9 getPackageArchiveInfo разчита подписите на файл само при
     * `GET_SIGNATURES` (иначе signingInfo е null) — затова там се искат и двете.
     */
    @Suppress("DEPRECATION")
    private fun packageInfo(what: String, get: (Int) -> PackageInfo?): PackageInfo? = runCatching {
        get(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_SIGNATURES
            else PackageManager.GET_SIGNATURES,
        )
    }.logFailure("update.verify.$what").getOrNull()

    /** Подписите като SHA-256 на сертификатите; `null` — системата не ги е върнала. */
    @Suppress("DEPRECATION")
    private fun signers(info: PackageInfo, legacy: Boolean, what: String): ApkSigners? = runCatching {
        if (!legacy && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            signingCertificates(info)
        } else {
            // Старият начин (и резерва, ако signingInfo липсва): целият набор подписи.
            info.signatures.hashes()?.let { ApkSigners(it) }
        }
    }.logFailure("update.verify.$what").getOrNull()

    @RequiresApi(Build.VERSION_CODES.P)
    private fun signingCertificates(info: PackageInfo): ApkSigners? {
        val s = info.signingInfo ?: return null
        val current = s.apkContentsSigners.hashes() ?: return null
        val multiple = s.hasMultipleSigners()
        return ApkSigners(current, history = if (multiple) emptySet() else s.signingCertificateHistory.hashes().orEmpty(), multipleSigners = multiple)
    }

    private fun Array<out Signature>?.hashes(): Set<String>? = this?.map { Checksums.sha256(it.toByteArray().inputStream()) }?.toSet()

    companion object {
        private const val SNOOZE_MS = 24 * 60 * 60 * 1000L
        /** Автоматичната проверка при стартиране — най-много веднъж на 12 часа. */
        private const val LAUNCH_CHECK_INTERVAL_MS = 12 * 60 * 60 * 1000L
        private const val MAX_APK_BYTES = 200L * 1024 * 1024
        /**
         * Профилът за бърз старт (.dm от update.json) се инсталира заедно с APK-а. Изключване —
         * тук, ако някога пречи (тогава update.json може да го съдържа, приложението го пропуска).
         */
        internal const val DEX_METADATA_ENABLED = true

        /**
         * Какво следва от статуса на сесията. Без .dm се опитва пак само при обща грешка
         * (STATUS_FAILURE) или неприет пакет (STATUS_FAILURE_INVALID — напр. лош профил); отказ,
         * конфликт, място, несъвместимост, блокиране… не са от профила — повторът само би показал
         * втори системен диалог преди истинската причина.
         */
        internal fun installOutcome(status: Int, hadDm: Boolean): InstallOutcome = when (status) {
            PackageInstaller.STATUS_SUCCESS -> InstallOutcome.DONE
            PackageInstaller.STATUS_FAILURE_ABORTED -> InstallOutcome.DECLINED
            PackageInstaller.STATUS_FAILURE, PackageInstaller.STATUS_FAILURE_INVALID ->
                if (hadDm) InstallOutcome.RETRY_WITHOUT_DM else InstallOutcome.FAILED
            // Различен подпис от инсталираното приложение.
            PackageInstaller.STATUS_FAILURE_CONFLICT, PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> InstallOutcome.SIGNATURE
            else -> InstallOutcome.FAILED
        }
    }
}

/** Изходът от сесия на PackageInstaller ([AppUpdater.installOutcome]). */
internal enum class InstallOutcome { DONE, DECLINED, RETRY_WITHOUT_DM, SIGNATURE, FAILED }

/** Самообновяването на приложението — в този build винаги [AppUpdater] (виж [SelfUpdate]). */
internal val AppContainer.appUpdater: AppUpdater get() = updater as AppUpdater
