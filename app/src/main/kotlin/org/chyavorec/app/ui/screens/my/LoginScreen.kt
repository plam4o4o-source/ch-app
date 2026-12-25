package org.chyavorec.app.ui.screens.my

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import org.chyavorec.app.ui.components.AppButton
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.ButtonIcon
import org.chyavorec.app.ui.components.rememberIsTouchExplorationEnabled
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.theme.AppMotion
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import java.util.Locale
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.LibraryContactSheet
import org.chyavorec.app.ui.components.InfoBanner
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.components.waitText
import org.chyavorec.domain.model.Contacts
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Checkbox
import org.chyavorec.app.ui.components.ChLoadingIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.DemoBanner
import org.chyavorec.app.ui.components.PageEndMark
import org.chyavorec.app.ui.components.SecureScreen
import org.chyavorec.app.ui.components.errorMessage
import org.chyavorec.app.ui.components.notAvailableMessage
import org.chyavorec.core.AppError
import org.chyavorec.core.Feature
import org.chyavorec.data.repository.CapabilitiesStatus

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(onBack: () -> Unit, onLoggedIn: () -> Unit, onAddCard: () -> Unit) {
    // Въведеният (или показан с „окото“) ПИН не бива да остава в „Скорошни“ и в снимки на екрана.
    SecureScreen()
    val vm = appViewModel(key = "login") { LoginViewModel(it) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    val capsStatus by vm.capabilitiesStatus.collectAsStateWithLifecycle()
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var askedSaved by rememberSaveable { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val passwords = LocalAppContainer.current.passwords
    // Системният прозорец на мениджъра на пароли се показва над activity-то.
    val activity = LocalActivity.current ?: LocalContext.current
    // Успех: „Картата е издадена“ — картата се повдига и по нея минава отблясък (SampleCardPreview),
    // после навигацията към „Моето“ и картата прелита в плочката. Без анимации и с TalkBack — веднага.
    val reduced = rememberReducedMotion()
    val touchExploration = rememberIsTouchExplorationEnabled()
    val keyboard = LocalSoftwareKeyboardController.current
    val scroll = rememberScrollState()
    // Първият вход на телефона: картата първо „се издава“ (чекмеджето, печатът с логото) — веднъж
    // завинаги (SettingsStore.claimCardIssue). Без анимации и с TalkBack — не (входът е веднага).
    var introFinished by rememberSaveable { mutableStateOf(false) }
    val intro = ui.success && ui.firstIssue && !introFinished && CardIssue.navigationDelayMs(reduced, touchExploration) > 0
    val introEnded = remember { CompletableDeferred<Unit>() }
    LaunchedEffect(ui.success) {
        if (ui.success) {
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            val wait = CardIssue.navigationDelayMs(reduced, touchExploration)
            coroutineScope {
                // „Запази паролата?“ — системата пита; отказът е тих. Приложението не пази ПИН-а.
                launch { vm.offerSave { passwords.offerSave(activity, it) } }
                if (wait > 0) {
                    // Картата трябва да се вижда: клавиатурата се скрива, а формата се връща най-горе.
                    keyboard?.hide()
                    launch { scroll.animateScrollTo(0, AppMotion.defaultSpatial()) }
                    if (ui.firstIssue) {
                        withTimeoutOrNull(CardIssue.INTRO_TIMEOUT_MS) { introEnded.await() }
                        introFinished = true
                    }
                    delay(wait)
                }
            }
            onLoggedIn()
        }
    }
    LaunchedEffect(Unit) { vm.refreshCapabilities() }
    // Временно заключен вход: обратно броене всяка секунда; при нула бутонът се отключва.
    val clock = LocalAppContainer.current.clock
    var lockLeft by remember { mutableLongStateOf(0L) }
    LaunchedEffect(ui.lockedUntilMillis) {
        while (true) {
            val left = ((ui.lockedUntilMillis - clock.now().toEpochMilli()) + 999) / 1000
            lockLeft = left.coerceAtLeast(0)
            if (left <= 0) {
                vm.lockEnded()
                break
            }
            delay(1_000)
        }
    }
    val locked = lockLeft > 0
    var showForgot by rememberSaveable { mutableStateOf(false) }

    Scaffold(topBar = { BackTopBar(stringResource(R.string.login_title), onBack) }) { padding ->
        Column(
            Modifier.padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(scroll).padding(24.dp).widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DemoBanner(vm.isDemo)
            // Картата, която читателят ще има в телефона — както на „Моето“ (прелита оттам).
            // Докато се пише (клавиатурата е отворена) — наклонът застива: без сензор над формата.
            SampleCardPreview(
                Modifier.padding(top = 4.dp, bottom = 6.dp), issued = ui.success && !intro, tiltPaused = WindowInsets.isImeVisible,
                intro = intro, onIntroDone = { introEnded.complete(Unit) },
            )
            Text(stringResource(R.string.login_heading), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
            val status = capsStatus
            val c = (status as? CapabilitiesStatus.Known)?.caps
            when {
                // Без връзка (или сървърът не отговаря) — не е ясно дали входът е включен:
                // „Опитай отново“, а при връщане на връзката се пита само (watchReconnect).
                status is CapabilitiesStatus.Failed -> {
                    InlineNotice(
                        Icons.Outlined.CloudOff, stringResource(R.string.login_caps_failed),
                        actionLabel = stringResource(R.string.action_retry), onAction = vm::refreshCapabilities,
                        announce = true,
                    )
                    // Картата може да се въведе и без връзка.
                    TextButton(onClick = onAddCard, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.card_add_manual)) }
                }
                c == null -> ChLoadingIndicator()
                !c.login -> {
                    // Няма онлайн вход в InvLib — НЕ показваме фиктивна форма.
                    InfoBanner(Icons.Outlined.Info, notAvailableMessage(Feature.LOGIN))
                    AppButton(onClick = onAddCard, modifier = Modifier.fillMaxWidth(), prominent = true) {
                        ButtonIcon(Icons.Outlined.Badge); Text(stringResource(R.string.card_add_manual))
                    }
                }
                else -> {
                    // Вход с едно докосване: запазеният в мениджъра на пароли вход попълва полетата и
                    // се изпраща (веднъж на отваряне; само ако от приложението е запазван вход).
                    LaunchedEffect(Unit) {
                        if (askedSaved) return@LaunchedEffect
                        askedSaved = true
                        vm.askSavedLogin { passwords.savedLogin(activity) }
                    }
                    if (vm.isDemo) Text(stringResource(R.string.login_demo_hint), style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        state = vm.card,
                        inputTransformation = vm.cardInput,
                        label = { Text(stringResource(R.string.login_card)) },
                        leadingIcon = { Icon(Icons.Outlined.Badge, null) },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next, keyboardType = KeyboardType.Ascii, autoCorrectEnabled = false),
                        modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.Username },
                    )
                    val err = ui.error
                    // Заключено: видимо „след 4:59“, а за TalkBack — с думи („след около 5 минути“).
                    val errText = when {
                        locked -> stringResource(R.string.login_locked_countdown, lockCountdown(lockLeft))
                        err == null -> null
                        err == AppError.Unauthorized -> stringResource(R.string.login_wrong)
                        else -> errorMessage(err)
                    }
                    val errSpoken = if (locked) stringResource(R.string.login_locked_countdown, waitText(lockLeft)) else errText
                    // Скрит ПИН (последната цифра се вижда за миг) — „окото“ го показва целия.
                    OutlinedSecureTextField(
                        state = vm.pin,
                        inputTransformation = vm.pinInput,
                        textObfuscationMode = if (showPassword) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
                        label = { Text(stringResource(R.string.login_password)) },
                        leadingIcon = { Icon(Icons.Outlined.Lock, null) },
                        trailingIcon = {
                            AppIconButton(
                                if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                stringResource(if (showPassword) R.string.login_hide_password else R.string.login_show_password),
                                onClick = { showPassword = !showPassword },
                            )
                        },
                        isError = errText != null,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.NumberPassword, autoCorrectEnabled = false),
                        onKeyboardAction = { vm.submit() },
                        modifier = Modifier.fillMaxWidth().semantics {
                            contentType = ContentType.Password
                            if (errSpoken != null) error(errSpoken)
                        },
                    )
                    // Грешката е отделен ред под полето, не подсказка в него (тя се чете само заедно с
                    // полето): TalkBack я казва веднага. Обратното броене при заключване — без обявяване.
                    errText?.let {
                        Text(
                            it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                                .semantics { if (!locked) liveRegion = LiveRegionMode.Assertive },
                        )
                    }
                    // След всеки грешен опит — колко остават до временното блокиране; при блокиране — защо.
                    // Жив регион: TalkBack го чете при промяна (не всяка секунда — броячът е в полето).
                    val status = if (locked) stringResource(R.string.login_locked_status)
                    else ui.attemptsLeft?.let { n -> pluralStringResource(R.plurals.login_attempts_left, n, n) }
                    status?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        )
                    }
                    // Целият ред е едно поле за отметка (TalkBack чете текста, докосване и по текста).
                    // Без деца в дървото на достъпността — иначе ролята не стига до класа (CheckBox, а не View).
                    val rememberLabel = stringResource(R.string.login_remember)
                    Row(
                        Modifier.fillMaxWidth()
                            .toggleable(value = ui.remember, role = Role.Checkbox, onValueChange = vm::setRemember)
                            .clearAndSetSemantics { text = AnnotatedString(rememberLabel) }
                            .heightIn(min = 48.dp).padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(ui.remember, onCheckedChange = null)
                        Spacer(Modifier.width(14.dp))
                        Text(rememberLabel, style = MaterialTheme.typography.bodyMedium)
                    }
                    AppButton(
                        onClick = vm::submit,
                        enabled = !ui.submitting && !locked && vm.card.text.isNotBlank() && vm.pin.text.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        prominent = true,
                    ) {
                        if (ui.submitting) ChLoadingIndicator(Modifier.size(28.dp))
                        else Text(stringResource(R.string.action_login))
                    }
                    // „Забравен ПИН?“ винаги се вижда: възстановяване от сървъра, ако го поддържа,
                    // иначе — как се взима нов ПИН от библиотеката (с бутони за обаждане/имейл).
                    if (c.passwordReset) {
                        TextButton(onClick = vm::forgotPassword, enabled = vm.card.text.isNotBlank(), modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(stringResource(R.string.login_forgot))
                        }
                        if (ui.resetSent) Text(stringResource(R.string.login_reset_sent), style = MaterialTheme.typography.bodySmall)
                    } else {
                        TextButton(onClick = { vm.loadContacts(); showForgot = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(stringResource(R.string.login_forgot))
                        }
                    }
                    Text(stringResource(R.string.login_privacy_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            // Краят на страницата — тих знак (шевица), както в „Настройки“.
            PageEndMark()
        }
    }
    if (showForgot) {
        val contacts by vm.contacts.collectAsStateWithLifecycle()
        ForgotPinSheet(contacts, cardNumber = vm.card.text.toString(), onDismiss = { showForgot = false })
    }
}

/** Обратното броене на блокирания вход: „4:59“, от час нагоре — „1:04:59“. */
internal fun lockCountdown(seconds: Long): String {
    val s = seconds.coerceAtLeast(0)
    val h = s / 3600
    val m = s % 3600 / 60
    val sec = s % 60
    return if (h > 0) String.format(Locale.ROOT, "%d:%02d:%02d", h, m, sec) else String.format(Locale.ROOT, "%d:%02d", m, sec)
}

/**
 * „Забравен ПИН?“, когато сървърът не издава нов ПИН: обяснение и бутони за обаждане
 * и имейл до библиотеката. Без известен телефон/имейл — къде да ги потърси.
 */
@Composable
private fun ForgotPinSheet(contacts: Contacts?, cardNumber: String, onDismiss: () -> Unit) {
    val title = stringResource(R.string.login_forgot_title)
    // Темата на имейла — с номера на картата, ако е въведен (ПИН-ът — никога).
    val number = cardNumber.trim()
    LibraryContactSheet(
        title = title,
        text = notAvailableMessage(Feature.PASSWORD_RESET),
        contacts = contacts,
        onDismiss = onDismiss,
        emailSubject = if (number.isEmpty()) title else stringResource(R.string.login_forgot_subject_card, number),
    )
}
