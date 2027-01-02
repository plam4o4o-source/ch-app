package org.chyavorec.app.ui.screens.member

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.AppAlertDialog
import org.chyavorec.app.ui.components.AppButton
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.AppOutlinedButton
import org.chyavorec.app.ui.components.AppTonalButton
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.ButtonIcon
import org.chyavorec.app.ui.components.ChLoadingIndicator
import org.chyavorec.app.ui.components.Emblem
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.components.LocalOnline
import org.chyavorec.app.ui.components.PageEndMark
import org.chyavorec.app.ui.components.QrCodeView
import org.chyavorec.app.ui.components.ReadingMaxWidth
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.SecureScreen
import org.chyavorec.app.ui.components.StatusPill
import org.chyavorec.app.ui.components.errorMessage
import org.chyavorec.app.ui.components.isServerSilent
import org.chyavorec.app.ui.components.rememberServerSilent
import org.chyavorec.app.ui.components.sharedBoundsKey
import org.chyavorec.app.ui.components.waitText
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.SystemBarIcons
import org.chyavorec.app.util.Formatters
import org.chyavorec.app.util.Intents
import org.chyavorec.core.AppError
import org.chyavorec.data.members.MemberCard
import org.chyavorec.data.members.MemberDues

@Composable
internal fun memberCardViewModel(key: String = "member-card", withCard: Boolean = true): MemberCardViewModel =
    appViewModel(key = key) { MemberCardViewModel(it, withCard) }

/**
 * „Членска карта“ — електронната членска карта на читалището (отделна от читателската карта):
 * без вход — формата (членски номер + ПИН), с вход — картата (докосване я обръща към QR кода, който
 * се подновява сам преди да изтече), членският внос като печати, „За членове“ и „Покани приятел“.
 * Без връзка или с изтекъл жив код — запазеният офлайн пропуск (14 дни); изтекъл ли е и той — без
 * QR код, с молба за връзка. [navigate] — към съобщение, събитие и заявлението за членство.
 * Целият екран е защитен (FLAG_SECURE): ПИН-ът и кодът не попадат в снимки и в „Скорошни“.
 */
@Composable
fun MemberCardScreen(onBack: () -> Unit, onOpenDues: () -> Unit, navigate: (String) -> Unit = {}) {
    SecureScreen()
    val vm = memberCardViewModel()
    val ui by vm.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var fullscreen by rememberSaveable { mutableStateOf(false) }
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    // Страната на картата — тук, а не в тялото: оцелява и след QR кода на цял екран.
    var showBack by rememberSaveable { mutableStateOf(false) }
    QrRenewal(ui, vm::refresh)
    val qrShown = rememberQrShown(ui)
    val passShown = !qrShown && rememberPassShown(ui)

    if (fullscreen && ui.phase == MemberPhase.SIGNED_IN && ui.card != null) {
        BackHandler { fullscreen = false }
        MemberQrFullscreen(ui.card!!, ui, qrShown, passShown, onClose = { fullscreen = false })
    } else {
        Scaffold(topBar = { BackTopBar(stringResource(R.string.member_card_title), onBack) }) { padding ->
            val inner = Modifier.padding(padding).consumeWindowInsets(padding)
            when (ui.phase) {
                MemberPhase.LOADING -> Box(inner.fillMaxSize(), contentAlignment = Alignment.Center) { ChLoadingIndicator() }
                MemberPhase.SIGNED_OUT -> MemberLoginForm(ui, vm.number, vm.pin, vm.numberInput, vm.pinInput, onSubmit = vm::submit, onLockEnded = vm::lockEnded, modifier = inner)
                MemberPhase.SIGNED_IN -> {
                    // „За членове“ — само при вход (съобщенията за членове са за влезлия член).
                    val corner by membersCornerViewModel().ui.collectAsStateWithLifecycle()
                    val inviteTitle = stringResource(R.string.member_invite_share_title)
                    val inviteText = stringResource(R.string.member_invite_share_text, MEMBERSHIP_JOIN_URL)
                    MemberCardBody(
                        ui, qrShown, passShown, onRetry = vm::refresh, onFullscreen = { fullscreen = true }, onOpenDues = onOpenDues,
                        onLogout = { confirmLogout = true }, modifier = inner,
                        corner = corner,
                        showBack = showBack,
                        onToggleSide = { showBack = !showBack },
                        onNavigate = navigate,
                        onInvite = { Intents.share(context, inviteTitle, inviteText) },
                    )
                }
            }
        }
    }
    if (confirmLogout) {
        AppAlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text(stringResource(R.string.member_logout_title)) },
            text = { Text(stringResource(R.string.member_logout_text)) },
            confirmButton = {
                TextButton(onClick = { confirmLogout = false; fullscreen = false; showBack = false; vm.logout(context.applicationContext) }) {
                    Text(stringResource(R.string.action_logout))
                }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

/**
 * Нов QR код малко преди старият да изтече — само докато екранът се вижда (RESUMED). Върне ли се
 * човек след повече време, опресняването е веднага. Без код (без връзка) — чака връзката.
 */
@Composable
private fun QrRenewal(ui: MemberUi, refresh: () -> Unit) {
    val clock = LocalAppContainer.current.clock
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val renewAt = ui.qrRenewAtMillis
    LaunchedEffect(renewAt, lifecycle) {
        if (renewAt == 0L) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            val wait = renewAt - clock.now().toEpochMilli()
            if (wait > 0) delay(wait)
            refresh()
        }
    }
}

/** Дали QR кодът още е валиден: при изтичане (и при всяко връщане към екрана) — проверка по часовника. */
@Composable
private fun rememberQrShown(ui: MemberUi): Boolean {
    val clock = LocalAppContainer.current.clock
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val until = ui.qrValidUntilMillis
    var valid by remember(until) { mutableStateOf(until > clock.now().toEpochMilli()) }
    LaunchedEffect(until, lifecycle) {
        if (until == 0L) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            valid = until > clock.now().toEpochMilli()
            if (valid) {
                delay(until - clock.now().toEpochMilli())
                valid = until > clock.now().toEpochMilli()
            }
        }
    }
    return valid && ui.qr != null
}

/** Дали да се покаже офлайн пропускът: запазен и още валиден (проверка и при изтичането му, и при връщане). */
@Composable
private fun rememberPassShown(ui: MemberUi): Boolean {
    val clock = LocalAppContainer.current.clock
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val until = ui.pass?.expiresAtMillis ?: 0L
    var valid by remember(until) { mutableStateOf(until > clock.now().toEpochMilli()) }
    LaunchedEffect(until, lifecycle) {
        if (until == 0L) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            valid = until > clock.now().toEpochMilli()
            if (valid) {
                delay(until - clock.now().toEpochMilli())
                valid = until > clock.now().toEpochMilli()
            }
        }
    }
    return valid && ui.pass != null
}

/** Формата за вход: членски номер и 6-цифрен ПИН (скрит, с „око“). */
@Composable
internal fun MemberLoginForm(
    ui: MemberUi,
    number: TextFieldState,
    pin: TextFieldState,
    numberInput: InputTransformation?,
    pinInput: InputTransformation?,
    onSubmit: () -> Unit,
    onLockEnded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val clock = LocalAppContainer.current.clock
    var showPin by remember { mutableStateOf(false) }
    // Мостът е спрял опитите (429): бутонът е неактивен до края; после съобщението изчезва.
    val lockedUntil = ui.lockedUntilMillis
    LaunchedEffect(lockedUntil) {
        if (lockedUntil == 0L) return@LaunchedEffect
        delay((lockedUntil - clock.now().toEpochMilli()).coerceAtLeast(0))
        onLockEnded()
    }
    val locked = lockedUntil > clock.now().toEpochMilli()
    Column(
        modifier.imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp).widthIn(max = 560.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Emblem(64.dp, Modifier.padding(top = 8.dp))
        Text(
            stringResource(R.string.member_login_heading), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(R.string.member_login_intro), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
        if (ui.sessionEnded) InlineNotice(Icons.Outlined.Info, stringResource(R.string.member_session_ended), announce = true)
        OutlinedTextField(
            state = number,
            inputTransformation = numberInput,
            label = { Text(stringResource(R.string.member_login_number)) },
            leadingIcon = { Icon(Icons.Outlined.Badge, null) },
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next, keyboardType = KeyboardType.Number, autoCorrectEnabled = false),
            modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.Username },
        )
        val err = ui.loginError
        val errText = when {
            ui.inputError == MemberInputError.PIN_FORMAT -> stringResource(R.string.member_login_pin_format)
            err == null -> null
            err == AppError.Unauthorized -> stringResource(R.string.member_login_wrong)
            err is AppError.RateLimited -> stringResource(R.string.member_login_locked, waitText(err.retryAfterSeconds))
            else -> memberErrorText(err)
        }
        OutlinedSecureTextField(
            state = pin,
            inputTransformation = pinInput,
            textObfuscationMode = if (showPin) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
            label = { Text(stringResource(R.string.member_login_pin)) },
            leadingIcon = { Icon(Icons.Outlined.Lock, null) },
            trailingIcon = {
                AppIconButton(
                    if (showPin) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    stringResource(if (showPin) R.string.login_hide_password else R.string.login_show_password),
                    onClick = { showPin = !showPin },
                )
            },
            isError = errText != null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.NumberPassword, autoCorrectEnabled = false),
            onKeyboardAction = { onSubmit() },
            modifier = Modifier.fillMaxWidth().semantics {
                contentType = ContentType.Password
                if (errText != null) error(errText)
            },
        )
        errText?.let {
            Text(
                it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).semantics { liveRegion = LiveRegionMode.Assertive },
            )
        }
        AppButton(
            onClick = onSubmit,
            enabled = !ui.submitting && !locked && number.text.isNotBlank() && pin.text.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
            prominent = true,
        ) {
            if (ui.submitting) ChLoadingIndicator(Modifier.size(28.dp)) else Text(stringResource(R.string.action_login))
        }
        Text(
            stringResource(R.string.member_login_privacy), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PageEndMark()
    }
}

/** Грешките на моста с думи: 503 — услугата още не е включена; без връзка; останалите — общите. */
@Composable
internal fun memberErrorText(error: AppError, silent: Boolean = rememberServerSilent(error)): String = when (error) {
    is AppError.Server -> if (error.httpCode == 503) stringResource(R.string.member_error_unavailable) else errorMessage(error)
    else -> errorMessage(error, silent = silent)
}

/**
 * Картата с вход: известие (без връзка / грешка), картата (лице ↔ QR код), вносът като печати,
 * „За членове“, „Покани приятел“ и изходът. На таблет — в колона с ограничена ширина.
 */
@Composable
internal fun MemberCardBody(
    ui: MemberUi,
    qrShown: Boolean,
    passShown: Boolean,
    onRetry: () -> Unit,
    onFullscreen: () -> Unit,
    onOpenDues: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    corner: MembersCornerUi = MembersCornerUi(),
    onNavigate: (String) -> Unit = {},
    onInvite: () -> Unit = {},
    showBack: Boolean = false,
    onToggleSide: () -> Unit = {},
) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.widthIn(max = ReadingMaxWidth).fillMaxWidth().padding(horizontal = ScreenGutter, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MemberNotice(ui, onRetry)
            val card = ui.card
            if (card == null) {
                Box(Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                    if (ui.refreshing) ChLoadingIndicator()
                }
            } else {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MemberCardFlip(
                        card, ui, qrShown, passShown, showBack = showBack, onToggle = onToggleSide, onFullscreen = onFullscreen,
                        // Картата „прелита“ от „Моето“ и обратно — само с лицето си (QR кодът не пътува).
                        modifier = Modifier.widthIn(max = MEMBER_CARD_MAX_WIDTH).fillMaxWidth()
                            .then(if (showBack) Modifier else Modifier.sharedBoundsKey(MEMBER_CARD_KEY)),
                    )
                    AppTonalButton(onClick = onToggleSide) {
                        ButtonIcon(if (showBack) Icons.Outlined.Badge else Icons.Outlined.QrCode2)
                        Text(stringResource(if (showBack) R.string.member_card_show_front else R.string.member_card_show_qr), textAlign = TextAlign.Center)
                    }
                    Text(
                        stringResource(R.string.member_card_flip_hint), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                    )
                }
                MemberTilePrompt()
                DuesSummaryCard(card, ui.dues, onOpenDues)
                MembersCorner(corner, onNavigate)
                InviteFriendCard(onInvite = onInvite, onFillHere = { onNavigate(Routes.JOIN) }, modifier = Modifier.padding(top = 8.dp))
            }
            AppOutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                ButtonIcon(Icons.AutoMirrored.Outlined.Logout)
                Text(stringResource(R.string.member_logout))
            }
            PageEndMark()
        }
    }
}

/** Без връзка — последните запазени данни; мостът не отговаря — защо. С „Опитай отново“. */
@Composable
internal fun MemberNotice(ui: MemberUi, onRetry: () -> Unit) {
    val err = ui.error ?: return
    if (ui.refreshing) return
    val silent = isServerSilent(err)
    val text = when {
        err != AppError.Network || ui.card == null -> memberErrorText(err, silent)
        else -> stringResource(if (silent) R.string.stale_banner else R.string.member_offline_note)
    }
    InlineNotice(
        if (err == AppError.Network && !silent) FolkIcons.Offline else Icons.Outlined.Info, text,
        actionLabel = stringResource(R.string.action_retry), onAction = onRetry, announce = true,
    )
}

/** Защо няма код: без интернет — нужен е за нов; с интернет — сървърът не е дал. */
@Composable
internal fun qrMissingText(): String =
    stringResource(if (LocalOnline.current == true) R.string.member_qr_no_response else R.string.member_qr_offline)

/**
 * Кой код е на екрана: живият (докато е валиден), иначе офлайн пропускът (докато е валиден), иначе
 * никакъв — изтеклият не се показва (би бил отказан при проверка).
 */
internal fun shownQrPayload(ui: MemberUi, qrShown: Boolean, passShown: Boolean): String? = when {
    qrShown -> ui.qr?.payload
    passShown -> ui.pass?.payload
    else -> null
}

/** Надписът под офлайн пропуска: „Офлайн пропуск, данни към …“. */
@Composable
internal fun passLabel(ui: MemberUi): String? {
    val pass = ui.pass ?: return null
    val context = LocalContext.current
    return stringResource(R.string.member_pass_label, Formatters.dateTime(context, java.time.Instant.ofEpochMilli(pass.savedAtMillis)))
}

/**
 * Вносът накратко (от данните за вноса, иначе от картата) и последните години като малки печати —
 * води към „Членски внос“.
 */
@Composable
internal fun DuesSummaryCard(card: MemberCard, dues: MemberDues?, onOpen: () -> Unit) {
    AppCard(Modifier.fillMaxWidth(), onClick = onOpen, onClickLabel = stringResource(R.string.member_dues_open)) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = if (dues == null) 16.dp else 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.member_dues_year_title, dues?.year ?: card.duesYear), style = MaterialTheme.typography.titleMedium)
                DuesStatusPill(if (dues?.currentYearPaid == true) "paid" else dues?.status ?: card.duesStatus)
                if (dues != null && !dues.currentYearPaid) {
                    Text(
                        stringResource(R.string.member_dues_deadline, Formatters.date(LocalContext.current, dues.deadline) ?: dues.deadline),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null)
        }
        if (dues != null) DuesStampsStrip(dues, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp))
    }
}

/** Статусът на вноса: зелено — платен, жълто — неплатен в срок, червено — просрочен (и с думи). */
@Composable
internal fun DuesStatusPill(status: String, modifier: Modifier = Modifier) {
    val ext = org.chyavorec.app.ui.theme.LocalExtendedColors.current
    val (text, color) = when (status) {
        "paid" -> stringResource(R.string.member_dues_status_paid) to ext.ok
        "overdue" -> stringResource(R.string.member_dues_status_overdue) to ext.bad
        else -> stringResource(R.string.member_dues_status_unpaid) to ext.warn
    }
    StatusPill(text, color, modifier)
}

/**
 * QR кодът на цял екран: бял фон, максимална яркост, екранът не заспива; името и номерът под него.
 * Офлайн пропускът — с надписа „данни към …“. Без валиден код — обяснението, а не стар код.
 */
@Composable
internal fun MemberQrFullscreen(card: MemberCard, ui: MemberUi, qrShown: Boolean, passShown: Boolean, onClose: () -> Unit) {
    FullBrightness()
    // Белият фон (за четеца) — тъмни икони в лентите и при тъмна тема.
    SystemBarIcons(darkStatusBackground = false, darkNavigationBackground = false)
    Box(Modifier.fillMaxSize().background(Color.White)) {
        AppIconButton(
            Icons.Outlined.Close, stringResource(R.string.action_close),
            onClick = onClose, modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 8.dp, end = 12.dp), tint = Color.Black,
        )
        BoxWithConstraints(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            val side = minOf(maxWidth, maxHeight * 0.62f, 420.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                val payload = shownQrPayload(ui, qrShown, passShown)
                if (payload != null) {
                    QrCodeView(payload, stringResource(R.string.member_qr_cd, card.memberNumber), Modifier.size(side).aspectRatio(1f))
                    if (!qrShown) passLabel(ui)?.let { Text(it, color = Color.Black, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleSmall) }
                } else {
                    Text(
                        qrMissingText(), color = Color.Black, textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge, modifier = Modifier.widthIn(max = 360.dp),
                    )
                }
                Text(card.fullName, color = Color.Black, fontFamily = Cormorant, fontSize = 24.sp, textAlign = TextAlign.Center)
                Text(stringResource(R.string.member_number, card.memberNumber), color = Color.Black, fontFamily = FontFamily.Monospace, fontSize = 18.sp)
            }
        }
    }
}

/** Най-широката членска карта (таблет, хоризонтално) — да остане с размерите на карта. */
private val MEMBER_CARD_MAX_WIDTH = 480.dp

/** Докато е в композицията: максимална яркост и без заспиване на екрана; после — както е било. */
@Composable
private fun FullBrightness() {
    val window = LocalActivity.current?.window
    DisposableEffect(window) {
        val w = window ?: return@DisposableEffect onDispose { }
        val old = w.attributes.screenBrightness
        w.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        w.attributes = w.attributes.apply { screenBrightness = android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL }
        onDispose {
            w.attributes = w.attributes.apply { screenBrightness = old }
            w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}
