package org.chyavorec.app.ui.screens.settings

import org.chyavorec.app.push.PushTopicSync
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.GroupLabel
import org.chyavorec.app.ui.components.LargeTitleTopBar
import org.chyavorec.app.ui.components.largeTitleScroll
import org.chyavorec.app.ui.components.rememberLargeTitleBehavior
import org.chyavorec.app.ui.components.AppListItem
import org.chyavorec.app.ui.components.rememberIsTouchExplorationEnabled
import org.chyavorec.app.ui.screens.catalog.shakeToSurpriseDefault
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.BrightnessMedium
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonRemove
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.HorizontalDivider
import org.chyavorec.app.ui.components.AppBasicAlertDialog
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableIntStateOf
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.LottieSpec
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.chyavorec.app.R
import org.chyavorec.app.data.local.TextScale
import org.chyavorec.app.data.local.YavoraConsent
import org.chyavorec.app.messages.MessagePollWorker
import org.chyavorec.app.notifications.Channel
import org.chyavorec.app.notifications.DayNoticeWork
import org.chyavorec.core.logFailure
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AppAlertDialog
import org.chyavorec.app.ui.components.LocalThemeReveal
import org.chyavorec.app.ui.components.rememberRevealAnchor
import org.chyavorec.app.ui.components.revealAnchor
import androidx.compose.ui.geometry.Offset
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.PageEndMark
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.yavora.engineName
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.data.yavora.YavoraEngine
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.paletteAccent
import org.chyavorec.app.ui.theme.paletteScheme
import org.chyavorec.app.util.AppLanguage
import org.chyavorec.app.util.Intents
import org.chyavorec.app.widget.WidgetKind
import org.chyavorec.app.widget.WidgetPinning
import org.chyavorec.app.widget.WidgetUpdater

/** Група настройки: етикет и под него една карта ([AppCard]) с редовете на групата. */
@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    GroupLabel(title)
    AppCard(Modifier.fillMaxWidth().padding(horizontal = ScreenGutter), content = content)
}

/** Редовете в картите на групите — без собствен фон (картата е фонът). */
@Composable
internal fun settingsItemColors() = ListItemDefaults.colors(containerColor = Color.Transparent)

@Composable
private fun NavItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) = AppListItem(
    headlineContent = { Text(title) },
    supportingContent = subtitle?.let { { Text(it) } },
    leadingContent = { if (leading != null) leading() else Icon(icon, null) },
    trailingContent = { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null) },
    modifier = modifier.clickable(onClick = onClick),
    colors = settingsItemColors(),
)

/**
 * Ред с превключвател. В картите на „Настройки“ — с [icon], както редовете с „›“: всички заглавия
 * в една карта започват от една линия (без иконата текстът би отскочил с 40 dp наляво).
 */
@Composable
internal fun SwitchItem(
    title: String, subtitle: String?, checked: Boolean, enabled: Boolean = true, icon: ImageVector? = null,
    modifier: Modifier = Modifier, onChange: (Boolean) -> Unit,
) = AppListItem(
    headlineContent = { Text(title) },
    supportingContent = subtitle?.let { { Text(it) } },
    leadingContent = icon?.let { { Icon(it, null) } },
    trailingContent = { Switch(checked, onCheckedChange = null, enabled = enabled) },
    modifier = modifier.selectable(checked, enabled = enabled, role = Role.Switch, onClick = { onChange(!checked) }),
    colors = settingsItemColors(),
)

@Composable
fun SettingsScreen(onBack: () -> Unit, navigate: (String) -> Unit) {
    val c = LocalAppContainer.current
    val settings by c.settings.settings.collectAsStateWithLifecycle(initialValue = null)
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var themeDialog by remember { mutableStateOf(false) }
    var langDialog by remember { mutableStateOf(false) }
    var textSizeDialog by remember { mutableStateOf(false) }
    var clearDialog by remember { mutableStateOf(false) }
    val clearedMsg = stringResource(R.string.settings_cache_cleared)
    val yavoraWithdrawnMsg = stringResource(R.string.settings_yavora_withdrawn)
    val context = LocalContext.current
    // Смяната на темата и палитрата се разкрива в кръг от натиснатия контрол (ThemeReveal; без него — веднага).
    val reveal = LocalThemeReveal.current
    val themeAnchor = rememberRevealAnchor()
    val oledAnchor = rememberRevealAnchor()
    fun changeTheme(from: Offset?, apply: suspend () -> Unit) {
        scope.launch { if (reveal != null) reveal.change(from, apply) else apply() }
    }
    val s = settings ?: return

    // Голямо заглавие с шевица, което се прибира в малката лента при превъртане.
    val titleBar = rememberLargeTitleBehavior()
    Scaffold(topBar = { LargeTitleTopBar(stringResource(R.string.settings_title), onBack, titleBar) }, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(Modifier.padding(padding).largeTitleScroll(titleBar).verticalScroll(rememberScrollState()).widthIn(max = 720.dp)) {
            SettingsGroup(stringResource(R.string.settings_appearance)) {
                // Изборът е светла/тъмна/както системата — иконата е „яркост“, не само луната на тъмната.
                NavItem(
                    Icons.Outlined.BrightnessMedium, stringResource(R.string.settings_theme), themeLabel(s.themeMode),
                    modifier = Modifier.revealAnchor(themeAnchor),
                    // Лампата за четене: свети в тъмна тема, угасва в светла — само при смяна.
                    leading = { ThemeLamp(LocalExtendedColors.current.isDark) },
                ) { themeDialog = true }
                NavItem(Icons.Outlined.FormatSize, stringResource(R.string.settings_text_size), textScaleLabel(s.textScale)) { textSizeDialog = true }
                val dynamicOn = s.dynamicColor && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
                AppListItem(
                    headlineContent = { Text(stringResource(R.string.settings_palette)) },
                    supportingContent = { Text(if (dynamicOn) stringResource(R.string.palette_dynamic_note) else paletteLabel(s.themeStyle.palette)) },
                    leadingContent = { Icon(Icons.Outlined.Palette, null) },
                    colors = settingsItemColors(),
                )
                PalettePicker(selected = s.themeStyle.palette, enabled = !dynamicOn) { palette, from ->
                    if (palette != s.themeStyle.palette) changeTheme(from) { c.settings.setThemeStyle(s.themeStyle.copy(palette = palette)) }
                }
                if (s.themeMode != ThemeMode.LIGHT) {
                    SwitchItem(
                        stringResource(R.string.settings_oled), stringResource(R.string.settings_oled_desc), s.themeStyle.oledBlack,
                        icon = Icons.Outlined.DarkMode, modifier = Modifier.revealAnchor(oledAnchor),
                    ) {
                        changeTheme(oledAnchor.center()) { c.settings.setThemeStyle(s.themeStyle.copy(oledBlack = it)) }
                    }
                }
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    SwitchItem(stringResource(R.string.settings_dynamic), stringResource(R.string.settings_dynamic_desc), s.dynamicColor, icon = Icons.Outlined.Wallpaper) {
                        // Уиджетът следва настройката — опреснява се веднага.
                        scope.launch { c.settings.setDynamicColor(it); WidgetUpdater.refresh(context) }
                    }
                }
                NavItem(Icons.Outlined.Language, stringResource(R.string.settings_language), currentLanguageLabel()) { langDialog = true }
                SwitchItem(stringResource(R.string.settings_seasonal), stringResource(R.string.settings_seasonal_desc), s.seasonal, icon = Icons.Outlined.Celebration) {
                    scope.launch { c.settings.setSeasonal(it) }
                }
                // Още неизбрано — както при първото ползване: изкл., ако е включен TalkBack.
                val touchExploration = rememberIsTouchExplorationEnabled()
                SwitchItem(
                    stringResource(R.string.settings_shake_surprise), stringResource(R.string.settings_shake_surprise_desc),
                    s.shakeSurprise ?: shakeToSurpriseDefault(touchExploration),
                    icon = Icons.Outlined.Vibration,
                ) {
                    scope.launch { c.settings.setShakeSurprise(it) }
                }
            }

            // Уиджети: само където началният екран позволява добавяне от приложението (Android 8+).
            val pinFailed = stringResource(R.string.settings_widget_pin_failed)
            if (remember(context) { WidgetPinning.supported(context) }) {
                SettingsGroup(stringResource(R.string.settings_widgets)) {
                    listOf(
                        Triple(WidgetKind.MAIN, R.string.settings_widget_add, R.string.settings_widget_add_desc),
                        Triple(WidgetKind.CARD, R.string.settings_widget_card_add, R.string.settings_widget_card_add_desc),
                        Triple(WidgetKind.BOOK, R.string.settings_widget_book_add, R.string.settings_widget_book_add_desc),
                    ).forEach { (kind, title, desc) ->
                        AppListItem(
                            headlineContent = { Text(stringResource(title)) },
                            supportingContent = { Text(stringResource(desc)) },
                            leadingContent = { Icon(if (kind == WidgetKind.BOOK) FolkIcons.BookOfDay else Icons.Outlined.Widgets, null) },
                            modifier = Modifier.clickable {
                                // Успехът е системното прозорче на началния екран; бележка — само при отказ.
                                if (!WidgetPinning.request(context, kind)) scope.launch { snackbar.showSnackbar(pinFailed) }
                            },
                            colors = settingsItemColors(),
                        )
                    }
                }
            }

            SettingsGroup(stringResource(R.string.settings_notifications)) {
                NavItem(Icons.Outlined.NotificationsNone, stringResource(R.string.settings_notifications_choose), stringResource(R.string.settings_notifications_desc)) {
                    navigate(Routes.NOTIFICATIONS)
                }
            }

            val updater = c.updater
            // Само APK-ът от GitHub; Google Play build-ът няма самообновяване (виж SelfUpdate).
            if (updater.enabled) {
                GroupLabel(stringResource(R.string.settings_updates))
                // Готовата версия — своя карта над групата (не карта в картата).
                updater.ReadyCard(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp))
                AppCard(Modifier.fillMaxWidth().padding(horizontal = ScreenGutter)) {
                    SwitchItem(stringResource(R.string.update_auto), stringResource(R.string.update_auto_desc), s.autoUpdate, icon = Icons.Outlined.Update) { on ->
                        scope.launch { c.settings.setAutoUpdate(on) }
                    }
                    NavItem(Icons.Outlined.SystemUpdate, stringResource(R.string.update_check_now), updater.statusText()) {
                        updater.checkNow()
                    }
                }
            } else {
                SettingsGroup(stringResource(R.string.settings_updates)) {
                    // Версията е в „За приложението“ по-долу — тук само как се обновява.
                    AppListItem(
                        headlineContent = {
                            Text(stringResource(if (c.config.buildType == "play") R.string.update_disabled_play else R.string.update_disabled_dev))
                        },
                        leadingContent = { Icon(Icons.Outlined.SystemUpdate, null) },
                        colors = settingsItemColors(),
                    )
                }
            }

            SettingsGroup(stringResource(R.string.settings_data)) {
                SwitchItem(stringResource(R.string.settings_covers_online), stringResource(R.string.settings_covers_online_desc), s.coversOnline, icon = Icons.Outlined.Image) {
                    scope.launch { c.settings.setCoversOnline(it) }
                }
                SwitchItem(stringResource(R.string.settings_covers_wifi_only), stringResource(R.string.settings_covers_wifi_only_desc), s.coversWifiOnly, icon = Icons.Outlined.Wifi) {
                    scope.launch { c.settings.setCoversWifiOnly(it) }
                }
                if (c.telemetry.available) {
                    SwitchItem(stringResource(R.string.settings_share_crashes), stringResource(R.string.settings_share_crashes_desc), s.shareCrashes, icon = Icons.Outlined.BugReport) {
                        scope.launch { c.settings.setShareCrashes(it) }
                    }
                    SwitchItem(stringResource(R.string.settings_share_performance), stringResource(R.string.settings_share_performance_desc), s.sharePerformance, icon = Icons.Outlined.Speed) {
                        scope.launch { c.settings.setSharePerformance(it) }
                    }
                }
                NavItem(Icons.Outlined.DeleteSweep, stringResource(R.string.settings_clear_cache), stringResource(R.string.settings_clear_cache_desc)) { clearDialog = true }
            }

            SettingsGroup(stringResource(R.string.settings_privacy)) {
                RequireUnlockItem(s.requireUnlock)
                YavoraConsentItems(s.yavora) { scope.launch { snackbar.showSnackbar(yavoraWithdrawnMsg) } }
            }

            // Служителите на читалището — проверката на членски карти (свой вход с код), тихо накрая.
            StaffGroup(navigate)

            SettingsGroup(stringResource(R.string.settings_legal)) {
                NavItem(Icons.Outlined.PrivacyTip, stringResource(R.string.privacy_title)) { navigate(Routes.PRIVACY) }
                NavItem(Icons.Outlined.PersonRemove, stringResource(R.string.account_delete_web), stringResource(R.string.account_delete_web_desc)) {
                    Intents.openUrl(context, Intents.ACCOUNT_DELETION_URL)
                }
                NavItem(Icons.Outlined.Description, stringResource(R.string.terms_title)) { navigate(Routes.TERMS) }
                NavItem(Icons.Outlined.Info, stringResource(R.string.about_title), stringResource(R.string.about_version, c.config.versionName)) { navigate(Routes.ABOUT) }
                // Локалният дневник на грешките — вижда се и се споделя само по избор на читателя.
                NavItem(Icons.Outlined.BugReport, stringResource(R.string.settings_diagnostics), stringResource(R.string.settings_diagnostics_desc)) {
                    navigate(Routes.DIAGNOSTICS)
                }
            }
            // Краят на страницата — тих знак (единствената лента на екрана).
            PageEndMark()
        }
    }

    if (themeDialog) {
        ChoiceDialog(
            title = stringResource(R.string.settings_theme),
            options = ThemeMode.entries.map { it to themeLabel(it) },
            selected = s.themeMode,
            onSelect = { mode ->
                themeDialog = false
                // Кръгът тръгва от реда „Тема“ (диалогът е отделен прозорец и вече се затваря).
                if (mode != s.themeMode) changeTheme(themeAnchor.center()) { c.settings.setTheme(mode) }
            },
            onDismiss = { themeDialog = false },
        )
    }
    if (textSizeDialog) {
        ChoiceDialog(
            title = stringResource(R.string.settings_text_size),
            note = stringResource(R.string.settings_text_size_note),
            options = TextScale.entries.map { it to textScaleLabel(it) },
            selected = s.textScale,
            onSelect = { scale -> textSizeDialog = false; scope.launch { c.settings.setTextScale(scale) } },
            onDismiss = { textSizeDialog = false },
        )
    }
    if (langDialog) {
        val current = AppLanguage.current(context)
        ChoiceDialog(
            title = stringResource(R.string.settings_language),
            options = listOf("" to stringResource(R.string.language_system), "bg" to "Български", "en" to "English"),
            selected = current.substringBefore('-'),
            onSelect = { tag ->
                langDialog = false
                AppLanguage.set(context, tag)
            },
            onDismiss = { langDialog = false },
        )
    }
    if (clearDialog) {
        AppAlertDialog(
            onDismissRequest = { clearDialog = false },
            title = { Text(stringResource(R.string.settings_clear_cache)) },
            text = { Text(stringResource(R.string.settings_clear_cache_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    clearDialog = false
                    scope.launch { c.clearPublicCache(); snackbar.showSnackbar(clearedMsg) }
                }) { Text(stringResource(R.string.action_clear)) }
            },
            dismissButton = { TextButton(onClick = { clearDialog = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

/**
 * „За служителите на читалището“: „Проверка на членска карта“ (вход с код от администратора;
 * след вход — сканирането). Хранилището се създава извън главната нишка; до отговора — „вход“.
 */
@Composable
private fun StaffGroup(navigate: (String) -> Unit) {
    val c = LocalAppContainer.current
    val signedIn by produceState(false, c) {
        val verifiers = withContext(Dispatchers.IO) {
            runCatching { c.memberVerifierRepository.also { it.ensureLoaded() } }.logFailure("settings.verifier").getOrNull()
        } ?: return@produceState
        verifiers.session.collect { value = it != null }
    }
    SettingsGroup(stringResource(R.string.settings_staff)) {
        NavItem(
            Icons.Outlined.QrCodeScanner,
            stringResource(R.string.settings_staff_verify),
            stringResource(if (signedIn) R.string.settings_staff_verify_in else R.string.settings_staff_verify_out),
        ) { navigate(Routes.MEMBER_VERIFY) }
    }
}

/**
 * „Искай отключване за личните екрани“: и включването, и изключването минават през
 * проверката с телефона (иначе всеки с отключения телефон би я изключил). Без заключване на
 * екрана не може да се включи — обяснено в описанието; проверява се наново при връщане от
 * настройките на телефона.
 */
@Composable
private fun RequireUnlockItem(on: Boolean) {
    val c = LocalAppContainer.current
    val scope = rememberCoroutineScope()
    val activity = LocalActivity.current ?: LocalContext.current
    var available by remember { mutableStateOf(c.deviceUnlock.available()) }
    LifecycleResumeEffect(Unit) {
        available = c.deviceUnlock.available()
        onPauseOrDispose { }
    }
    val title = stringResource(R.string.unlock_prompt_title)
    val subtitle = stringResource(R.string.settings_require_unlock)
    SwitchItem(
        stringResource(R.string.settings_require_unlock),
        stringResource(if (available || on) R.string.settings_require_unlock_desc else R.string.settings_require_unlock_unavailable),
        checked = on,
        enabled = available || on,
        icon = Icons.Outlined.Lock,
    ) { want ->
        scope.launch {
            // Без заключване на телефона няма с какво да се провери — изключва се направо.
            val ok = !available || c.deviceUnlock.authenticate(activity, title, subtitle)
            if (!ok) return@launch
            // Първо отключено, после изискването: няма миг, в който то е включено, а сесията — заключена
            // (записът в DataStore се вижда преди продължението тук да се изпълни).
            if (want) c.personalUnlock.unlock()
            c.settings.setRequireUnlock(want)
        }
    }
}

/**
 * BgGPT в ЯВОРА: само след дадено съгласие (преди това няма нито какво да се изключва, нито какво да
 * се обещава). Оттеглянето спира и вървящото питане; следващото минава пак през условията.
 */
@Composable
private fun YavoraConsentItems(consent: YavoraConsent, onWithdrawn: () -> Unit) {
    if (consent.terms == null) return
    val yavora = LocalAppContainer.current.yavora
    // Приетото за Claude важи и за резервата BgGPT — и се оттегля за двата.
    val claude = consent.terms == YavoraEngine.CLAUDE.terms
    val name = engineName(if (claude) YavoraEngine.CLAUDE else YavoraEngine.BGGPT)
    SwitchItem(stringResource(R.string.yavora_auto, name), stringResource(R.string.settings_yavora_auto_desc, name), consent.auto, icon = Icons.Outlined.AutoAwesome) {
        yavora.setAuto(it)
    }
    AppListItem(
        headlineContent = { Text(stringResource(if (claude) R.string.settings_yavora_withdraw_both else R.string.settings_yavora_withdraw)) },
        supportingContent = { Text(stringResource(R.string.settings_yavora_withdraw_desc)) },
        leadingContent = { Icon(Icons.Outlined.Block, null) },
        modifier = Modifier.clickable(role = Role.Button) { yavora.withdrawConsent(); onWithdrawn() },
        colors = settingsItemColors(),
    )
}

@Composable
private fun currentLanguageLabel(): String {
    val tags = AppLanguage.current(LocalContext.current)
    return when {
        tags.startsWith("bg") -> "Български"
        tags.startsWith("en") -> "English"
        else -> stringResource(R.string.language_system)
    }
}

/**
 * Лампата за четене на реда „Тема“ (на мястото на иконата, 24 dp място — рисунката е малко по-голяма
 * и излиза в отстъпа): в тъмна тема свети, в светла — угасена. При смяна на темата (вкл. „Както
 * системата“, щом системата смени) светва/угасва веднъж, иначе стои спокойно; при намалено
 * движение — само крайното състояние. Декоративна: редът казва темата.
 */
@Composable
internal fun ThemeLamp(dark: Boolean, modifier: Modifier = Modifier, stillProgress: Float? = null) {
    // Коя стойност на [dark] вече е показана: първата — само кадърът в покой, всяка следваща — изиграване.
    val shown = remember { booleanArrayOf(dark) }
    val changes = remember { intArrayOf(0) }
    val play: Any? = remember(dark) {
        if (shown[0] == dark) null else {
            shown[0] = dark
            ++changes[0]
        }
    }
    Box(modifier.size(24.dp), contentAlignment = Alignment.Center) {
        AppLottie(
            if (dark) LottieSpec.READING_LAMP_ON else LottieSpec.READING_LAMP_OFF,
            Modifier.requiredSize(ThemeLampSize),
            play = play,
            stillProgress = stillProgress,
            fallback = { Icon(Icons.Outlined.BrightnessMedium, null) },
        )
    }
}

private val ThemeLampSize = 40.dp

@Composable
fun textScaleLabel(scale: TextScale): String = stringResource(
    when (scale) {
        TextScale.SMALL -> R.string.text_size_small
        TextScale.STANDARD -> R.string.text_size_standard
        TextScale.LARGE -> R.string.text_size_large
        TextScale.XLARGE -> R.string.text_size_xlarge
    },
)

@Composable
fun themeLabel(mode: ThemeMode): String = stringResource(
    when (mode) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    },
)

@Composable
fun paletteLabel(palette: ThemePalette): String = stringResource(
    when (palette) {
        ThemePalette.YAVORETS -> R.string.palette_yavorets
        ThemePalette.LEVSKI -> R.string.palette_levski
        ThemePalette.SHEVITSA -> R.string.palette_shevitsa
        ThemePalette.NIGHT -> R.string.palette_night
    },
)

@Composable
private fun paletteDescription(palette: ThemePalette): String = stringResource(
    when (palette) {
        ThemePalette.YAVORETS -> R.string.palette_yavorets_desc
        ThemePalette.LEVSKI -> R.string.palette_levski_desc
        ThemePalette.SHEVITSA -> R.string.palette_shevitsa_desc
        ThemePalette.NIGHT -> R.string.palette_night_desc
    },
)

/**
 * Избор на палитра: по една „мостра“ за всяка — фонът, основният, вторичният и
 * акцентният цвят на палитрата в текущия режим (светъл/тъмен). Радио група.
 *
 * Четирите мостри — в един ред, ако всяка дума на имената и описанията се побира в мострата
 * (таблет, широк екран); иначе две по две; при едър шрифт или тесен екран — една под друга, в цяла
 * ширина: думите не се разкъсват по средата („слонов/а кост“). Проверката е измерване на
 * най-дългата дума, не праг на шрифта.
 */
@Composable
private fun PalettePicker(selected: ThemePalette, enabled: Boolean, onSelect: (ThemePalette, Offset?) -> Unit) {
    val dark = LocalExtendedColors.current.isDark
    val labels = ThemePalette.entries.map { paletteLabel(it) to paletteDescription(it) }
    val nameStyle = MaterialTheme.typography.labelLarge
    val descStyle = MaterialTheme.typography.bodySmall
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        val width = maxWidth
        val columns = remember(labels, width, nameStyle, descStyle, density) {
            fun widest(text: String, style: TextStyle) =
                text.split(' ').maxOf { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width }
            fun fits(n: Int): Boolean {
                // Вътрешната ширина на една мостра в ред от n (без отстъпите ѝ).
                val inner = (width - PALETTE_GAP * (n - 1)) / n - PALETTE_PAD * 2
                val room = with(density) { inner.toPx() }
                return inner >= SWATCHES_WIDTH && labels.none { (name, desc) -> widest(name, nameStyle) > room || widest(desc, descStyle) > room }
            }
            PalettePickerLayout.columns(ThemePalette.entries.size, ::fits)
        }
        val group = Modifier.fillMaxWidth().selectableGroup()
        if (columns == 1) {
            Column(group, verticalArrangement = Arrangement.spacedBy(PALETTE_GAP)) {
                ThemePalette.entries.forEach { PaletteSwatch(it, it == selected, enabled, dark, stacked = true, onSelect, Modifier.fillMaxWidth()) }
            }
        } else {
            Column(group, verticalArrangement = Arrangement.spacedBy(PALETTE_GAP)) {
                ThemePalette.entries.chunked(columns).forEach { row ->
                    // Еднаква височина на мострите в реда — описанието се пренася на редове при едър шрифт.
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(PALETTE_GAP)) {
                        row.forEach { PaletteSwatch(it, it == selected, enabled, dark, stacked = false, onSelect, Modifier.weight(1f).fillMaxHeight()) }
                    }
                }
            }
        }
    }
}

/** Колко мостри в ред: всички, ако се побират; иначе по две; иначе една под друга. */
internal object PalettePickerLayout {
    fun columns(count: Int, fits: (Int) -> Boolean): Int = listOf(count, 2).firstOrNull { it in 2..count && fits(it) } ?: 1
}

private val PALETTE_GAP = 10.dp
private val PALETTE_PAD = 10.dp

/** Четирите кръгчета на мострата: 4 × 18 dp и 3 × 4 dp между тях. */
private val SWATCHES_WIDTH = 84.dp

/** Една мостра: в ред — кръгчетата, името и описанието едно под друго; [stacked] — в цяла ширина, отметката вдясно. */
@Composable
private fun PaletteSwatch(
    palette: ThemePalette, isSelected: Boolean, enabled: Boolean, dark: Boolean, stacked: Boolean,
    onSelect: (ThemePalette, Offset?) -> Unit, modifier: Modifier,
) {
    val shape = MaterialTheme.shapes.medium
    // Оттук тръгва разкриването на новата палитра.
    val anchor = rememberRevealAnchor()
    val scheme = paletteScheme(palette, dark)
    Surface(
        shape = shape,
        color = scheme.background,
        contentColor = scheme.onBackground,
        border = BorderStroke(
            if (isSelected) 2.dp else 1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier.revealAnchor(anchor).clip(shape)
            .selectable(selected = isSelected, enabled = enabled, role = Role.RadioButton) { onSelect(palette, anchor.center()) }
            .alpha(if (enabled) 1f else 0.5f),
    ) {
        val swatches = @Composable {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(scheme.primary, scheme.secondary, paletteAccent(palette, dark), scheme.primaryContainer).forEach { color ->
                    Box(
                        Modifier.size(18.dp).clip(CircleShape).background(color)
                            .border(1.dp, scheme.onBackground.copy(alpha = 0.18f), CircleShape),
                    )
                }
            }
        }
        val check = @Composable {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = if (isSelected) scheme.primary else Color.Transparent,
                modifier = Modifier.size(18.dp),
            )
        }
        if (stacked) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    swatches()
                    Spacer(Modifier.height(8.dp))
                    Text(paletteLabel(palette), style = MaterialTheme.typography.labelLarge)
                    Text(paletteDescription(palette), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(12.dp))
                check()
            }
        } else {
            Column(Modifier.padding(PALETTE_PAD), horizontalAlignment = Alignment.CenterHorizontally) {
                swatches()
                Spacer(Modifier.height(8.dp))
                Text(paletteLabel(palette), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                Text(
                    paletteDescription(palette),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.height(4.dp))
                check()
            }
        }
    }
}

/**
 * Избор на една от няколко възможности. Редовете са поне 48 dp (мишена за докосване), а
 * групата — `selectableGroup`, за да обяви TalkBack „1 от 4“.
 *
 * Не е AlertDialog с редовете в `text`: той оставя 24 dp под текста, а редовете (48 dp) имат и
 * свой въздух — празнината до „Затвори“ ставаше двойна. Тук отстъпите са като на другите
 * диалози (24 dp по краищата, 16 dp под заглавието), а под последния ред — само 8 dp.
 * Редовете са на цялата ширина (вълничката стига до краищата), текстът — на 24 dp.
 */
@Composable
internal fun <T> ChoiceDialog(
    title: String, options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, onDismiss: () -> Unit, note: String? = null,
) {
    AppBasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AlertDialogDefaults.shape,
            color = AlertDialogDefaults.containerColor,
            tonalElevation = AlertDialogDefaults.TonalElevation,
        ) {
            Column(Modifier.padding(vertical = ChoiceDialogPadding)) {
                Text(
                    title, style = MaterialTheme.typography.headlineSmall, color = AlertDialogDefaults.titleContentColor,
                    modifier = Modifier.padding(start = ChoiceDialogPadding, end = ChoiceDialogPadding, bottom = 16.dp).semantics { heading() },
                )
                // При едър шрифт редовете може да не се съберат — превъртат се, бутонът остава.
                CompositionLocalProvider(LocalContentColor provides AlertDialogDefaults.textContentColor) {
                    ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).selectableGroup()) {
                            if (note != null) {
                                Text(note, modifier = Modifier.padding(start = ChoiceDialogPadding, end = ChoiceDialogPadding, bottom = 8.dp))
                            }
                            options.forEach { (value, label) ->
                                Row(
                                    Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(value == selected, role = Role.RadioButton) { onSelect(value) }
                                        .padding(horizontal = ChoiceDialogPadding, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RadioButton(value == selected, onClick = null)
                                    Text(label, modifier = Modifier.padding(start = 12.dp))
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(start = ChoiceDialogPadding, end = ChoiceDialogPadding, top = 8.dp), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
                }
            }
        }
    }
}

/** Отстъпът на диалозите (като на AlertDialog). */
private val ChoiceDialogPadding = 24.dp

/** Каналите, които се управляват от превключвателите на [NotificationSettingsScreen]. */
private val settingsChannels = listOf(Channel.LOANS, Channel.READER_CARD, Channel.EVENTS, Channel.MESSAGES, Channel.MESSAGES_IMPORTANT, Channel.NEWS, Channel.LIBRARY, Channel.DIGEST, Channel.MEMBER_DUES, Channel.HOLIDAYS)

@Composable
fun NotificationSettingsScreen(onBack: () -> Unit) {
    val c = LocalAppContainer.current
    val settings by c.settings.settings.collectAsStateWithLifecycle(initialValue = null)
    val scope = rememberCoroutineScope()
    val permission = rememberNotificationPermission()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    // Проверява се при всяко връщане (напр. от системните настройки).
    val status = rememberNotificationStatus(settingsChannels)
    val s = settings ?: return
    val loansSupported = remember { mutableStateOf<Boolean?>(null) }
    // Без връзка не е известно (`null` — обичайното описание), а не „не се поддържа“.
    androidx.compose.runtime.LaunchedEffect(Unit) {
        loansSupported.value = (c.authRepository.capabilitiesResult() as? org.chyavorec.core.Outcome.Success)?.value?.loans
    }
    val deniedMsg = stringResource(R.string.notifications_denied)
    // Колко пъти е включено известие на този екран: всяко включване удря звънчето веднъж (Lottie).
    var rings by remember { mutableIntStateOf(0) }

    Scaffold(topBar = { BackTopBar(stringResource(R.string.my_notifications), onBack) }, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {
            NotificationsBlockedBanner(status, Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp))
            Row(Modifier.padding(start = 16.dp, end = 20.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                // Звънчето стои спокойно и удря само при включено известие (не при изключване) —
                // при намалено движение остава неподвижно. Декоративно: превключвателят казва всичко.
                AppLottie(
                    LottieSpec.NOTIFICATION_BELL, Modifier.size(48.dp), play = rings.takeIf { it > 0 },
                    fallback = { Icon(Icons.Outlined.NotificationsNone, null, tint = LocalExtendedColors.current.gold) },
                )
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.notifications_intro), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            }
            // Включване — само с разрешение: при отказ превключвателят остава изключен.
            fun enable(on: Boolean, save: suspend (Boolean) -> Unit) {
                if (!on) {
                    scope.launch { save(false) }
                    return
                }
                permission.requestWithResult { access ->
                    if (access == NotificationAccess.GRANTED) scope.launch { save(true); rings++ }
                    else scope.launch { snackbar.showNotificationsBlocked(context, access, deniedMsg) }
                }
            }
            // Фоновата проверка за съобщения и новини се планира (или отменя) веднага с настройката.
            SwitchItem(stringResource(R.string.channel_messages), stringResource(R.string.channel_messages_desc), s.notifyMessages) {
                enable(it, { v ->
                    c.settings.setNotifyMessages(v)
                    runCatching { MessagePollWorker.schedule(context.applicationContext, c) }.logFailure("settings.schedule-poll")
                    runCatching { PushTopicSync.syncOrSchedule(context.applicationContext, c) }.logFailure("settings.push-topics")
                })
            }
            SwitchItem(stringResource(R.string.channel_news), stringResource(R.string.channel_news_desc), s.notifyNews) {
                enable(it, { v ->
                    c.settings.setNotifyNews(v)
                    runCatching { MessagePollWorker.schedule(context.applicationContext, c) }.logFailure("settings.schedule-poll")
                    runCatching { PushTopicSync.syncOrSchedule(context.applicationContext, c) }.logFailure("settings.push-topics")
                })
            }
            // „Събития“ спира и звънчетата на събитията, и живото известие (Android 16) — виж EventReminderWorker.
            SwitchItem(stringResource(R.string.channel_events), stringResource(R.string.settings_events_switch_desc), s.notifyEvents) { 
                enable(it, { v ->
                    c.settings.setNotifyEvents(v)
                    runCatching { PushTopicSync.syncOrSchedule(context.applicationContext, c) }.logFailure("settings.push-topics")
                })
             }
            SwitchItem(
                stringResource(R.string.channel_loans),
                if (loansSupported.value == false) stringResource(R.string.notifications_loans_na) else stringResource(R.string.channel_loans_desc),
                s.notifyLoans,
            ) { enable(it, { v -> c.settings.setNotifyLoans(v) }) }
            SwitchItem(stringResource(R.string.channel_reader_card), stringResource(R.string.channel_reader_card_desc), s.notifyReaderCard) {
                enable(it, { v -> c.settings.setNotifyReaderCard(v) })
            }
            SwitchItem(stringResource(R.string.channel_library), stringResource(R.string.notifications_library_desc), s.notifyLibrary) { enable(it, { v -> c.settings.setNotifyLibrary(v) }) }
            // Членският внос на читалището — през декември, само за член с вход в „Членска карта“.
            SwitchItem(stringResource(R.string.channel_member_dues), stringResource(R.string.notifications_member_dues_desc), s.notifyMemberDues) {
                enable(it, { v -> c.settings.setNotifyMemberDues(v) })
            }
            // Седмичен преглед (изключен по подразбиране): разрешението за известия се иска чак при включването.
            val digestDepartments by produceState(emptyList<String>()) {
                value = runCatching {
                    (c.catalogRepository.publishedSearcher() ?: c.catalogRepository.lookupSearcher(network = false))?.data?.facets?.departments
                }.getOrNull().orEmpty().filter { it.isNotBlank() }
            }
            val digestFirst = stringResource(R.string.digest_first_note)
            DigestSettingsRows(
                digest = s.weeklyDigest,
                onDigest = { on ->
                    enable(on, { v ->
                        val now = c.clock.now()
                        c.settings.setWeeklyDigest(v, now.toEpochMilli(), org.chyavorec.domain.model.WeeklyDigest.slotStart(now, c.clock.zone()).toEpochMilli())
                        if (v) snackbar.showSnackbar(digestFirst)
                    })
                },
                sections = s.digestSections,
                departments = digestDepartments,
                onToggleSection = { key -> scope.launch { c.settings.setDigestSections(if (key in s.digestSections) s.digestSections - key else s.digestSections + key) } },
                tomorrow = s.tomorrowReminder,
                onTomorrow = { on -> enable(on, { v -> c.settings.setTomorrowReminder(v) }) },
            )
            // Празници и имени дни (8:00): всяка промяна мести алармата за следващия ден с повод.
            suspend fun replan() = runCatching { DayNoticeWork.run(context.applicationContext, c) }.logFailure("settings.day-notice")
            DayNoticeRows(
                prefs = s.dayNotice,
                today = rememberToday(),
                onHolidays = { on -> enable(on, { v -> c.settings.setNoticeHolidays(v); replan() }) },
                onNameDays = { on -> enable(on, { v -> c.settings.setNoticeNameDays(v); replan() }) },
                onOnlyMine = { on -> scope.launch { c.settings.setNoticeOnlyMine(on); replan() } },
                onPeople = { people -> scope.launch { c.settings.setNoticePeople(people); replan() } },
            )
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            NavItem(FolkIcons.Settings, stringResource(R.string.notifications_system)) { openNotificationSettings(context) }
            Text(stringResource(R.string.notifications_push_note), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(20.dp))
        }
    }
}
