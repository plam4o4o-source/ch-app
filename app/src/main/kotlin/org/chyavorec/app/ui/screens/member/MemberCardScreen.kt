package org.chyavorec.app.ui.screens.member

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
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
import org.chyavorec.app.ui.components.AppAlertDialog
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.ChLoadingIndicator
import org.chyavorec.app.ui.components.Emblem
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.components.PageEndMark
import org.chyavorec.app.ui.components.QrCodeView
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.SecureScreen
import org.chyavorec.app.ui.components.StatusPill
import org.chyavorec.app.ui.components.errorMessage
import org.chyavorec.app.ui.components.waitText
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.FolkTokens
import org.chyavorec.app.ui.theme.SystemBarIcons
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.AppError
import org.chyavorec.data.members.MemberCard
import org.chyavorec.data.members.MemberDues

@Composable
internal fun memberCardViewModel(key: String = "member-card", withCard: Boolean = true): MemberCardViewModel =
    appViewModel(key = key) { MemberCardViewModel(it, withCard) }

/**
 * „Членска карта“ — електронната членска карта на читалището (отделна от читателската карта):
 * без вход — формата (членски номер + ПИН), с вход — картата, QR кодът (подновява се сам преди да
 * изтече) и членският внос. Без връзка или с изтекъл жив код — запазеният офлайн пропуск (14 дни);
 * изтекъл ли е и той — без QR код, с молба за връзка.
 * Целият екран е защитен (FLAG_SECURE): ПИН-ът и кодът не попадат в снимки и в „Скорошни“.
 */
@Composable
fun MemberCardScreen(onBack: () -> Unit, onOpenDues: () -> Unit) {
    SecureScreen()
    val vm = memberCardViewModel()
    val ui by vm.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var fullscreen by rememberSaveable { mutableStateOf(false) }
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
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
                MemberPhase.SIGNED_IN -> MemberCardBody(
                    ui, qrShown, passShown, onRetry = vm::refresh, onFullscreen = { fullscreen = true }, onOpenDues = onOpenDues,
                    onLogout = { confirmLogout = true }, modifier = inner,
                )
            }
        }
    }
    if (confirmLogout) {
        AppAlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text(stringResource(R.string.member_logout_title)) },
            text = { Text(stringResource(R.string.member_logout_text)) },
            confirmButton = {
                TextButton(onClick = { confirmLogout = false; fullscreen = false; vm.logout(context.applicationContext) }) {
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
                IconButton(onClick = { showPin = !showPin }) {
                    Icon(
                        if (showPin) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = stringResource(if (showPin) R.string.login_hide_password else R.string.login_show_password),
                    )
                }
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
        Button(
            onClick = onSubmit,
            enabled = !ui.submitting && !locked && number.text.isNotBlank() && pin.text.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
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
internal fun memberErrorText(error: AppError): String = when (error) {
    is AppError.Server -> if (error.httpCode == 503) stringResource(R.string.member_error_unavailable) else errorMessage(error)
    else -> errorMessage(error)
}

/** Картата с вход: известие (без връзка / грешка), лицето на картата, QR кодът, вносът и изходът. */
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
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = ScreenGutter, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        MemberNotice(ui, onRetry)
        val card = ui.card
        if (card == null) {
            Box(Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                if (ui.refreshing) ChLoadingIndicator()
            }
        } else {
            MemberCardFace(card)
            MemberQrPanel(card, ui, qrShown, passShown, onFullscreen)
            DuesSummaryCard(card, ui.dues, onOpenDues)
        }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Icon(Icons.AutoMirrored.Outlined.Logout, null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.member_logout))
        }
        PageEndMark()
    }
}

/** Без връзка — последните запазени данни; мостът не отговаря — защо. С „Опитай отново“. */
@Composable
internal fun MemberNotice(ui: MemberUi, onRetry: () -> Unit) {
    val err = ui.error ?: return
    if (ui.refreshing) return
    val text = when (err) {
        AppError.Network -> stringResource(if (ui.card != null) R.string.member_offline_note else R.string.error_network)
        else -> memberErrorText(err)
    }
    InlineNotice(
        if (err == AppError.Network) Icons.Outlined.CloudOff else Icons.Outlined.Info, text,
        actionLabel = stringResource(R.string.action_retry), onAction = onRetry, announce = true,
    )
}

/**
 * Лицето на членската карта — в основния цвят на палитрата (различна от мастилено-бордовата
 * читателска), със златна рамка и печата на читалището. За TalkBack — едно описание.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MemberCardFace(card: MemberCard, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val status = stringResource(if (card.isActive) R.string.member_status_active else R.string.member_status_inactive)
    val duesLine = stringResource(if (card.duesPaid) R.string.member_dues_paid_for else R.string.member_dues_unpaid_for, card.duesYear)
    val since = Formatters.date(context, card.since)?.let { stringResource(R.string.member_since, it) }
    val organization = card.organization.ifBlank { stringResource(R.string.org_short) }
    val description = listOfNotNull(
        stringResource(R.string.member_card_title), organization, card.fullName,
        stringResource(R.string.member_number, card.memberNumber), card.kindText.takeIf { it.isNotBlank() }, since, status, duesLine,
    ).joinToString(". ")
    Surface(
        color = cs.primary, contentColor = cs.onPrimary, shape = MaterialTheme.shapes.large, border = FolkTokens.goldBorder(),
        modifier = modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Emblem(40.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.member_card_title).uppercase(), style = MaterialTheme.typography.labelSmall, color = cs.onPrimary.copy(alpha = 0.8f))
                    Text(organization, fontFamily = Cormorant, fontSize = 18.sp, maxLines = 2)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(card.fullName, fontFamily = Cormorant, fontSize = 26.sp, lineHeight = 30.sp)
            Text(stringResource(R.string.member_number, card.memberNumber), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 2.dp))
            val details = listOfNotNull(card.kindText.takeIf { it.isNotBlank() }, since).joinToString(" · ")
            if (details.isNotEmpty()) {
                Text(details, style = MaterialTheme.typography.bodyMedium, color = cs.onPrimary.copy(alpha = 0.85f), modifier = Modifier.padding(top = 2.dp))
            }
            Spacer(Modifier.height(14.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CardFact(if (card.isActive) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline, status)
                CardFact(if (card.duesPaid) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline, duesLine)
            }
        }
    }
}

/** Факт върху картата: икона + текст (цветът не носи смисъла сам), в цвета на картата. */
@Composable
private fun CardFact(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    val on = MaterialTheme.colorScheme.onPrimary
    Row(
        Modifier.background(on.copy(alpha = 0.14f), CircleShape).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(16.dp), tint = on)
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = on)
    }
}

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
private fun passLabel(ui: MemberUi): String? {
    val pass = ui.pass ?: return null
    val context = LocalContext.current
    return stringResource(R.string.member_pass_label, Formatters.dateTime(context, java.time.Instant.ofEpochMilli(pass.savedAtMillis)))
}

/** QR кодът на бял фон (четецът го хваща във всяка тема); без валиден код — защо го няма. */
@Composable
internal fun MemberQrPanel(card: MemberCard, ui: MemberUi, qrShown: Boolean, passShown: Boolean, onFullscreen: () -> Unit) {
    val payload = shownQrPayload(ui, qrShown, passShown)
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (payload != null) {
                val openLabel = stringResource(R.string.member_qr_fullscreen)
                Box(
                    Modifier
                        .size(232.dp)
                        .background(Color.White, FolkTokens.SmallShape)
                        .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onFullscreen)
                        .padding(16.dp),
                ) {
                    QrCodeView(payload, stringResource(R.string.member_qr_cd, card.memberNumber), Modifier.fillMaxSize())
                }
                if (qrShown) {
                    Text(
                        stringResource(R.string.member_qr_refresh_note), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp),
                    )
                } else {
                    // Офлайн пропускът: ясно, че данните в него са към момента на получаването му.
                    passLabel(ui)?.let {
                        Text(it, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp))
                    }
                    ui.pass?.let { p ->
                        Text(
                            stringResource(R.string.member_pass_note, Formatters.dateTime(LocalContext.current, java.time.Instant.ofEpochMilli(p.expiresAtMillis))),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                TextButton(onClick = onFullscreen, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Outlined.Fullscreen, null)
                    Spacer(Modifier.width(8.dp))
                    Text(openLabel)
                }
            } else if (ui.refreshing) {
                Box(Modifier.size(232.dp), contentAlignment = Alignment.Center) { ChLoadingIndicator() }
            } else {
                // Без стар код: изтеклият не се показва (би бил отказан на гишето).
                Box(
                    Modifier.size(168.dp).border(FolkTokens.BorderWidth, MaterialTheme.colorScheme.outlineVariant, FolkTokens.SmallShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.QrCode2, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.outline)
                }
                Text(
                    stringResource(R.string.member_qr_offline), style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
}

/** Вносът накратко (от данните за вноса, иначе от картата) — води към „Членски внос“. */
@Composable
internal fun DuesSummaryCard(card: MemberCard, dues: MemberDues?, onOpen: () -> Unit) {
    AppCard(Modifier.fillMaxWidth(), onClick = onOpen, onClickLabel = stringResource(R.string.member_dues_open)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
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
        IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 8.dp, end = 12.dp)) {
            Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.action_close), tint = Color.Black)
        }
        BoxWithConstraints(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            val side = minOf(maxWidth, maxHeight * 0.62f, 420.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                val payload = shownQrPayload(ui, qrShown, passShown)
                if (payload != null) {
                    QrCodeView(payload, stringResource(R.string.member_qr_cd, card.memberNumber), Modifier.size(side).aspectRatio(1f))
                    if (!qrShown) passLabel(ui)?.let { Text(it, color = Color.Black, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleSmall) }
                } else {
                    Text(
                        stringResource(R.string.member_qr_offline), color = Color.Black, textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge, modifier = Modifier.widthIn(max = 360.dp),
                    )
                }
                Text(card.fullName, color = Color.Black, fontFamily = Cormorant, fontSize = 24.sp, textAlign = TextAlign.Center)
                Text(stringResource(R.string.member_number, card.memberNumber), color = Color.Black, fontFamily = FontFamily.Monospace, fontSize = 18.sp)
            }
        }
    }
}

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
