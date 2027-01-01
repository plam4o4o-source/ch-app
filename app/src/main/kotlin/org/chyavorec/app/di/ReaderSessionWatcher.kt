package org.chyavorec.app.di

import android.content.Context
import androidx.work.WorkManager
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.chyavorec.app.data.local.KeptDiary
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.app.notifications.RenewActionWorker
import org.chyavorec.app.notifications.RenewOutcomeNotifier
import org.chyavorec.app.ui.navigation.AppShortcuts
import org.chyavorec.app.ui.share.ShareFiles
import org.chyavorec.app.widget.WidgetUpdater
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.logFailure
import org.chyavorec.data.repository.AuthRepository
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.Loan

/**
 * Какво следва от входа и изхода на читателя: личните следи изчезват от телефона, дневникът и целта остават само за
 * същия читател, отговорът за удължаване стига като известие, а уиджетът и напомнянията следват заеманията.
 * Отделно от [AppContainer], който само го сглобява и препраща ([AppContainer.watchReader], [AppContainer.signOut]).
 */
internal class ReaderSessionWatcher(
    private val context: Context,
    private val c: AppContainer,
    private val storedLoans: MutableStateFlow<List<Loan>?>,
    private val reminders: LoanReminderSyncer,
    private val caches: AppCaches,
) {
    /** Application е включило наблюдателите ([arm]); тестовите контейнери — не. */
    private var readerWatchArmed = false
    /** Вече създаденото [AppContainer.authRepository] (под [readerWatchLock]). */
    private var createdAuth: AuthRepository? = null
    private var readerWatchStarted = false
    private val readerWatchLock = Any()

    /** Вика се от инициализацията на [AppContainer.authRepository]. */
    fun onAuthCreated(auth: AuthRepository) = synchronized(readerWatchLock) {
        createdAuth = auth
        if (readerWatchArmed) startReaderWatchers(auth)
    }

    /**
     * Наблюдателите на входа/изхода ([watchSignOut], [LoanReminderSyncer]) — включва ги
     * Application веднъж, но те тръгват едва със създаването на [AppContainer.authRepository]. Фоново
     * събуждане, което не стига до читателските данни (напр. проверката за съобщения от
     * сайта), не създава хранилището на сесията и не пипа Keystore-а. Състоянието на входа
     * не може да се промени без [AppContainer.authRepository], така че нищо не се пропуска; при старт на
     * интерфейса то се създава веднага (ChitalishteApp.onUiStart).
     */
    fun arm() = synchronized(readerWatchLock) {
        readerWatchArmed = true
        createdAuth?.let { startReaderWatchers(it) }
    }

    /** Само под [readerWatchLock]. */
    private fun startReaderWatchers(auth: AuthRepository) {
        if (readerWatchStarted) return
        readerWatchStarted = true
        watchSignOut(auth)
        reminders.watch(auth)
        watchRenewOutcomes(auth)
        watchLoansForCardWidget()
        watchUnavailableSession(auth)
    }

    /**
     * Временно нечетима сесия ([AuthState.Unavailable], Keystore) — нови опити във фон през
     * нарастващи паузи ([AuthRepository.retryRestore]); при успех — вход без нов вход от читателя.
     */
    private fun watchUnavailableSession(auth: AuthRepository) {
        c.appScope.launch {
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
        c.appScope.launch {
            storedLoans.filterNotNull().collect { loans ->
                if (auth.state.value !is AuthState.SignedIn) return@collect
                try {
                    RenewOutcomeNotifier.check(context, c, loans)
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
        c.appScope.launch {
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
        val reader = (c.authRepository.state.value as? AuthState.SignedIn)?.readerId
        keepDiaryOnSignOut.set(keepDiary)
        if (reader != null) {
            runCatching { c.settings.setKeptDiaryOwner(if (keepDiary) KeptDiary.ownerKey(reader) else null) }.logFailure("signout.diary")
        }
        try {
            c.authRepository.logout()
        } finally {
            // Изходът не е станал (напр. вече е бил излязъл) — изборът не бива да остане за
            // следващ, принудителен изход. Станал ли е, наблюдателят го е взел или ще го вземе.
            if (c.authRepository.state.value !is AuthState.SignedOut) {
                keepDiaryOnSignOut.set(false)
                if (keepDiary) runCatching { c.settings.setKeptDiaryOwner(null) }.logFailure("signout.diary")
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
        c.appScope.launch { runCatching { caches.evictLegacyReaderHttp() }.logFailure("signout.http-cache") }
        c.appScope.launch {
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
                        val kept = c.settings.keptDiaryOwner()
                        if (kept != null) {
                            if (KeptDiary.clearOnSignIn(kept, s.readerId)) c.database.readingDiary().clear()
                            c.settings.setKeptDiaryOwner(null)
                        }
                    }.logFailure("signin.kept-diary")
                    // Целта за годината, оставена с дневника от друг читател, също не е за този.
                    runCatching { c.readingGoals.signIn(s.readerId) }.logFailure("signin.reading-goal")
                    // Unavailable може и да не е видяно (StateFlow пропуска междинни стойности).
                    val replaced = before !is AuthState.SignedIn && auth.loginReplacedUnreadable &&
                        runCatching { c.settings.tracesOwner() }.getOrNull() != KeptDiary.ownerKey(s.readerId)
                    if ((before is AuthState.SignedIn && before.readerId != s.readerId) || replaced) clearReaderTraces()
                    // Само при истински вход (SignedOut → SignedIn) или прочетена най-после сесия.
                    // Възстановената при студен старт (Unknown → SignedIn) не променя уиджета.
                    if (before is AuthState.SignedOut || before is AuthState.Unavailable) WidgetUpdater.refresh(context)
                    wasSignedIn = true
                    runCatching { c.settings.setReaderTraces(true, KeptDiary.ownerKey(s.readerId)) }.logFailure("signin.traces")
                } else if (s is AuthState.SignedOut) {
                    val traces = wasSignedIn || runCatching { c.settings.readerTraces() }.getOrDefault(false)
                    wasSignedIn = false
                    val of = reader
                    reader = null
                    // Дневникът остава само ако се знае чий е.
                    val owner = when {
                        // Ръчният изход с махната отметка или сесия, прекратена не от читателя.
                        keepDiaryOnSignOut.getAndSet(false) || auth.sessionExpired.value ->
                            of?.let(KeptDiary::ownerKey) ?: runCatching { c.settings.tracesOwner() }.getOrNull()
                        // Нов процес: предишният е спрял по средата на „Изход“, но изборът „остава“ е записан ([signOut]).
                        of == null -> runCatching { c.settings.keptDiaryOwner() }.getOrNull()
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
     * книги; [AppContainer.readerCache], [AppCaches.evictPersonalImages]); останалите изображения остават.
     * [keepDiaryFor] — отпечатъкът на читателя, чийто дневник остава за следващия му вход ([KeptDiary]); `null` — трие се.
     * [keepGoalFor] — читателят, чиято цел остава с дневника (`null` — не се знае; целта сама помни чия е).
     */
    private suspend fun clearReaderTraces(keepDiaryFor: String? = null, keepGoalFor: String? = null) {
        // Преди всичко друго — чий дневник остава: спре ли процесът оттук нататък, следващото пускане го намира.
        // Не се ли запише, дневникът не остава (иначе би го видял и следващият читател).
        val kept = keepDiaryFor != null &&
            runCatching { c.settings.setKeptDiaryOwner(keepDiaryFor) }.logFailure("signout.diary").isSuccess
        // После началният екран: „Моята карта“ веднага спира да показва срока на излезлия читател.
        runCatching { WidgetUpdater.refreshCards(context) }.logFailure("signout.widget")
        // Личните съобщения изчезват веднага и от паметта (кешът им е в readerCache).
        runCatching { c.messages.clearPersonal() }.logFailure("signout.messages")
        runCatching { c.settings.clearPersonal() }.logFailure("signout.settings")
        runCatching { c.celebrations.clearReader() }.logFailure("signout.celebrations")
        // Читателският дневник (оценки и бележки) върви с историята на четенето — трие се при
        // изход, освен ако остава за същия читател.
        if (!kept) {
            runCatching { c.database.readingDiary().clear() }.logFailure("signout.diary")
            runCatching { c.settings.setKeptDiaryOwner(null) }.logFailure("signout.diary")
        }
        // Целта за годината — като дневника: остава само с него.
        if (!kept || keepGoalFor != null) {
            runCatching { c.readingGoals.signOut(keptFor = keepGoalFor.takeIf { kept }) }.logFailure("signout.reading-goal")
        }
        // Напомнянията за срок на предишния читател — отменени, списъкът му — забравен.
        storedLoans.value = null
        runCatching { c.loanReminders.cancelAll() }.logFailure("signout.reminders")
        // Чакащите „Удължи“ от известията — нито заявка от чуждо име, нито известие след изхода.
        runCatching { RenewActionWorker.cancelAll(context) }.logFailure("signout.renew-actions")
        // Отменените задачи пазят заглавието на книгата и читателя още около ден — и те се махат.
        runCatching { WorkManager.getInstance(context).pruneWork() }.logFailure("signout.work")
        // Разговорът с ЯВОРА — въпросите му са следа, като историята на търсенето (съгласието за BgGPT остава).
        runCatching { c.resetYavora() }.logFailure("signout.yavora")
        // „Последната книга“ на иконата — следа от разглеждането, като историята на търсенето.
        runCatching { AppShortcuts.removeLastBook(context) }.logFailure("signout.shortcut")
        // Вече показаните известия за заемания и лични съобщения.
        runCatching { Notifier.cancelPersonal(context) }.logFailure("signout.notifications")
        runCatching { caches.evictReaderHttp() }.logFailure("signout.http-cache")
        // Споделените картинки — слайдовете от „Моята читателска година“ са лични.
        runCatching { withContext(Dispatchers.IO) { ShareFiles.clear(context) } }.logFailure("signout.share")
        // Локалният дневник на грешките остава: без лични данни е (записите се изчистват при
        // запис), а при принудителен изход в него е и причината — изтриването би я загубило.
        runCatching { c.settings.setReaderTraces(false) }
        // Уиджетът не бива да показва заглавия на книги след изход.
        runCatching { WidgetUpdater.refresh(context) }
    }
}
