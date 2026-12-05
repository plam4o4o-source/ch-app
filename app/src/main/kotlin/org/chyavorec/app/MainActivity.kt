package org.chyavorec.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.FrameMetrics
import android.view.KeyEvent
import android.view.Window
import android.view.KeyboardShortcutGroup
import android.view.Menu
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.diagnostics.AppPerf
import org.chyavorec.app.messages.MessagePollWorker
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.app.ui.ChitalishteRoot
import org.chyavorec.app.ui.navigation.AppShortcuts
import org.chyavorec.app.ui.screens.donate.DonateIntake
import org.chyavorec.app.ui.navigation.KeyCommand
import org.chyavorec.app.ui.navigation.KeyboardShortcuts
import org.chyavorec.app.ui.navigation.LaunchIntents
import org.chyavorec.app.ui.components.ThemeRevealHost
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
        val app = application as ChitalishteApp
        // Шрифтовете, мрежовият клиент и проверката на сесията — само при интерфейс, не при фонова задача.
        app.onUiStart()
        val container = app.container

        setContent {
            val settings by container.settings.settings.collectAsStateWithLifecycle(initialValue = null)
            val s: AppSettings? = settings
            // Темата се създава едва с настройките — първият кадър е с избраната палитра
            // (без преход от палитрата по подразбиране); дотогава е splash екранът.
            if (s != null) {
                ready = true
                // Смяна на темата/палитрата в Настройки — кръгово разкриване от натиснатия контрол (ThemeReveal).
                ThemeRevealHost(themeKey = ThemeKey(s.themeMode, s.themeStyle, s.dynamicColor)) {
                    ChitalishteTheme(mode = s.themeMode, dynamicColor = s.dynamicColor, style = s.themeStyle) {
                        SystemBarsAppearance {
                            ChitalishteRoot(container = container, settings = s, deepLink = deepLink, keyCommands = keyCommands)
                        }
                    }
                }
            }
        }
        // „Бързодействие“ (само локално): времето до първия кадър и до пълното показване, плавността по екрани.
        AppPerf.attach(this, restored = savedInstanceState != null)
        openStartupGateOnFirstFrame(app.startupGate)
    }

    /**
     * Първият кадър със съдържание е нарисуван (FrameMetrics идват след рисуването и на
     * RenderThread; splash екранът дотогава не пуска рисуване) — несрочната работа при старт
     * тръгва (виж [StartupGate]).
     */
    private fun openStartupGateOnFirstFrame(gate: StartupGate) {
        if (gate.isOpen) return
        val handler = Handler(Looper.getMainLooper())
        val listener = object : Window.OnFrameMetricsAvailableListener {
            override fun onFrameMetricsAvailable(window: Window, frameMetrics: FrameMetrics, dropCountSinceLastInvocation: Int) {
                gate.firstFrameShown()
                handler.post { runCatching { window.removeOnFrameMetricsAvailableListener(this) } }
            }
        }
        runCatching { window.addOnFrameMetricsAvailableListener(listener, handler) }.onFailure { gate.firstFrameShown() }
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
        val app = application as ChitalishteApp
        val container = app.container
        // Извън главната нишка: WorkManager.getInstance (първо използване = база данни) и четенето на
        // настройките не бива да са в пътя на първите кадри (и да се състезават със setUpBackground);
        // при студен старт — след първия кадър (виж StartupGate), при връщане — веднага.
        lifecycleScope.launch(Dispatchers.Default) {
            app.startupGate.await()
            runCatching {
                container.settings.markAppOpened(container.clock.now().toEpochMilli(), MessagePollPolicy.BASE_MILLIS, OPEN_RECORD_GAP_MS)
            }
            runCatching { MessagePollWorker.schedule(applicationContext, container) }.logFailure("startup.schedule-poll")
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (LaunchIntents.shouldHandle(intent.flags, restored = false)) consumeDeepLink(intent)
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
        // Отворено от пряк път — ползването му се отчита (извън главната нишка — IPC към системата).
        if (link != null && intent.action == LaunchIntents.ACTION_SHORTCUT) {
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
    }
}
