package org.chyavorec.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.KeyboardShortcutGroup
import android.view.Menu
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.chyavorec.app.push.PushTopicSync
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.diagnostics.AppPerf
import org.chyavorec.app.messages.MessagePollWorker
import org.chyavorec.app.notifications.DayNoticeWork
import org.chyavorec.app.notifications.ReminderAlarm
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.app.ui.ChitalishteRoot
import org.chyavorec.app.ui.navigation.AppShortcuts
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.screens.donate.DonateIntake
import org.chyavorec.app.ui.navigation.KeyCommand
import org.chyavorec.app.ui.navigation.KeyboardShortcuts
import org.chyavorec.app.ui.navigation.LaunchIntents
import org.chyavorec.app.ui.components.ThemeRevealHost
import org.chyavorec.app.ui.splash.LocalSplashLogoTarget
import org.chyavorec.app.ui.splash.SplashHandoff
import org.chyavorec.app.ui.splash.SplashLogoTarget
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.app.ui.theme.EdgeToEdge
import org.chyavorec.app.ui.theme.SystemBarsAppearance
import org.chyavorec.app.util.AppLanguage
import org.chyavorec.app.widget.WidgetUpdater
import org.chyavorec.core.logFailure
import org.chyavorec.domain.model.MessagePollPolicy

/** Каквото определя цветовете на темата — сменя ли се, разкриването в ThemeRevealHost тръгва. */
private data class ThemeKey(val mode: ThemeMode, val style: ThemeStyle, val dynamic: Boolean)

class MainActivity : ComponentActivity() {

    private val deepLink = MutableStateFlow<String?>(null)
    /** Клавишните комбинации (таблет, Chromebook) към интерфейса — виж [KeyboardShortcuts]. */
    private val keyCommands = MutableSharedFlow<KeyCommand>(extraBufferCapacity = 4)
    private var ready by mutableStateOf(false)
    /** Логото в заглавката на „Начало“ — целта на прехода от splash екрана (SplashHandoff). */
    private val splashTarget = SplashLogoTarget()
    /** Първите прочетени настройки водят направо към „Начало“ (без въведение и първо пускане); null — още не са прочетени. */
    private var homeFirst: Boolean? = null
    /** Splash екранът е върнал иконите в лентите по темата на активността — Compose ги задава наново (SystemBarsAppearance). */
    private var barsReset by mutableIntStateOf(0)

    /** Избраният в настройките език (Android 8–12; на 13+ го прилага системата). */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Кратък splash: държим го само докато настройките се заредят (милисекунди).
        splash.setKeepOnScreenCondition { !ready }
        // От край до край без оттеглените в Android 15 API (виж EdgeToEdge).
        EdgeToEdge.setUp(window)
        // Само при истинско стартиране — не и при пресъздаване (напр. завъртане) или при
        // отваряне от „Последни“ (Android 8–11 подава отново стария intent), иначе същото
        // известие би отваряло екрана отново и отново. Връзка, която не е била отворена
        // преди пресъздаването, идва от запазеното състояние.
        deepLink.value = savedInstanceState?.getString(LaunchIntents.KEY_PENDING_LINK)
        if (LaunchIntents.shouldHandle(intent?.flags ?: 0, restored = savedInstanceState != null)) consumeDeepLink(intent)
        else intent?.let { setIntent(LaunchIntents.consumed(it)) }
        // Логото от splash екрана „полита“ към логото в заглавката на „Начало“ — само ако се отваря
        // „Начало“: известие, уиджет, пряк път или връзка водят другаде (тогава — избледняване).
        val launchLink = deepLink.value != null
        SplashHandoff(
            this, splashTarget, restored = savedInstanceState != null,
            launchedToHome = { homeFirst == true && !launchLink },
            onBarsReset = { barsReset++ },
        ).install(splash)
        val app = application as ChitalishteApp
        // Шрифтовете, мрежовият клиент и проверката на сесията — само при интерфейс, не при фонова задача.
        app.onUiStart(fullyDrawnReporter)
        val container = app.container

        setContent {
            val settings by container.settings.settings.collectAsStateWithLifecycle(initialValue = null)
            val s: AppSettings? = settings
            // Темата се създава едва с настройките — първият кадър е с избраната палитра
            // (без преход от палитрата по подразбиране); дотогава е splash екранът.
            if (s != null) {
                if (homeFirst == null) homeFirst = s.onboardingDone && s.introShown
                ready = true
                // Смяна на темата/палитрата в Настройки — кръгово разкриване от натиснатия контрол (ThemeReveal).
                ThemeRevealHost(themeKey = ThemeKey(s.themeMode, s.themeStyle, s.dynamicColor)) {
                    ChitalishteTheme(mode = s.themeMode, dynamicColor = s.dynamicColor, style = s.themeStyle) {
                        SystemBarsAppearance(reapply = barsReset) {
                            CompositionLocalProvider(LocalSplashLogoTarget provides splashTarget) {
                                ChitalishteRoot(container = container, settings = s, deepLink = deepLink, keyCommands = keyCommands)
                            }
                        }
                    }
                }
            }
        }
        // „Бързодействие“ (само локално): времето до първия кадър и до пълното показване, плавността по екрани.
        AppPerf.attach(this, restored = savedInstanceState != null)
    }

    /**
     * Приложението е отворено: фоновата проверка за съобщения отново е на най-краткия
     * интервал, а 14-дневният срок без отваряне ([MessagePollPolicy]) започва отначало —
     * и следващата проверка се планира наново (или се отменя, ако известията са изключени
     * или забранени — напр. от системните настройки).
     */
    override fun onStart() {
        super.onStart()
        // Сменен език (активността се пресъздава за него) — уиджетът също, не едва при следващия процес.
        WidgetUpdater.refreshIfLanguageChanged(this)
        val container = (application as ChitalishteApp).container
        // Извън главната нишка: WorkManager.getInstance (първо използване = база данни) и четенето на
        // настройките не бива да са в пътя на първите кадри (и да се състезават със setUpBackground).
        lifecycleScope.launch(Dispatchers.Default) {
            runCatching {
                val base = container.settings.current().remote.pollMessagesMillis
                container.settings.markAppOpened(container.clock.now().toEpochMilli(), base, OPEN_RECORD_GAP_MS)
            }
            runCatching { MessagePollWorker.schedule(applicationContext, container) }.logFailure("startup.schedule-poll")
            // Празници и имени дни: алармата наново (принудително спряно приложение я губи; известията може
            // да са пуснати или спрени от системата) и наваксване на изпуснатото — след първите кадри.
            delay(DAY_NOTICE_DELAY_MS)
            runCatching { DayNoticeWork.run(applicationContext, container) }.logFailure("startup.day-notice")
            // Срок на книга и звънче на проява: същото за тяхната аларма.
            runCatching { ReminderAlarm.run(applicationContext, container) }.logFailure("startup.reminders")
            // Темите във Firebase — според настройките и разрешението (обикновено само сравнение, без мрежа).
            runCatching { PushTopicSync.syncOrSchedule(applicationContext, container) }.logFailure("startup.push-topics")
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        when {
            !LaunchIntents.shouldHandle(intent.flags, restored = false) -> Unit
            // Няколко известия, събрани от системата под един ред — на „Начало“, не на последния екран.
            LaunchIntents.isNoticeGroup(intent, referrer, packageName) -> deepLink.value = DeepLinks.HOME
            else -> consumeDeepLink(intent)
        }
    }

    /**
     * Ctrl+F и „/“ — търсене, Ctrl+1…5 — разделите, Esc — „Назад“. Активността получава
     * клавиша едва ако екранът не го е обработил (виж [KeyboardShortcuts.dispatch]).
     */
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val command = KeyboardShortcuts.command(event) ?: return super.onKeyDown(keyCode, event)
        if (command == KeyCommand.Back) onBackPressedDispatcher.onBackPressed() else keyCommands.tryEmit(command)
        return true
    }

    /** Комбинациите — и в системния списък (Meta+/). */
    override fun onProvideKeyboardShortcuts(data: MutableList<KeyboardShortcutGroup>, menu: Menu?, deviceId: Int) {
        super.onProvideKeyboardShortcuts(data, menu, deviceId)
        data += KeyboardShortcuts.group(this)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        deepLink.value?.let { outState.putString(LaunchIntents.KEY_PENDING_LINK, it) }
    }

    /**
     * Прочита deep link-а от собственото известие или уиджет (extra), от пряк път на иконата
     * (`chyavorec://app/<връзка>`) или от адрес на сайта (App Links, `https://chyavorec.org/...`)
     * и го премахва от intent-а (еднократен). Чужди intent-и (MainActivity е exported) не
     * отварят произволна връзка или страница — виж [LaunchIntents.linkOf].
     */
    private fun consumeDeepLink(intent: Intent?) {
        if (intent == null) return
        val siteBaseUrl = (application as ChitalishteApp).container.config.siteBaseUrl
        // „Сподели → Читалище Яворец“ от галерията: снимките чакат екрана „Дари спомен“.
        val link = DonateIntake.receive(this, intent) ?: LaunchIntents.linkOf(intent, siteBaseUrl)
        deepLink.value = link
        // Избрано действие от известието за празника — бутоните му не го махат сами.
        if (link != null && DeepLinks.dayOf(link) != null) DayNoticeWork.dismiss(this)
        // Отворено от пряк път — ползването му се отчита (извън главната нишка — IPC към системата).
        // Членската карта идва през собствения вход (пряк път, плочка, известие) — отчита се и тя.
        if (link != null && (intent.action == LaunchIntents.ACTION_SHORTCUT || link == DeepLinks.MEMBER_CARD)) {
            lifecycleScope.launch(Dispatchers.IO) { AppShortcuts.launched(applicationContext, link) }
        }
        intent.removeExtra(Notifier.EXTRA_DEEP_LINK)
        intent.data = null
        // Обработеният intent се заменя с обикновен — повторно четене не отваря нищо.
        setIntent(LaunchIntents.consumed(intent))
    }

    companion object {
        /** Времето на отваряне се записва най-много веднъж на час (стига за 14-дневния срок). */
        private const val OPEN_RECORD_GAP_MS = 60 * 60 * 1000L
        /** Утринната аларма се преглежда след първите кадри. */
        private const val DAY_NOTICE_DELAY_MS = 3_000L
    }
}
