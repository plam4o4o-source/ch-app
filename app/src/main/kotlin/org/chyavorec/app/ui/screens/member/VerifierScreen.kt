package org.chyavorec.app.ui.screens.member

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.ButtonIcon
import org.chyavorec.app.ui.components.ChLoadingIndicator
import org.chyavorec.app.ui.components.Emblem
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.components.PageEndMark
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.SecureScreen
import org.chyavorec.app.ui.components.errorMessage
import org.chyavorec.app.ui.components.rememberServerSilent
import org.chyavorec.app.ui.components.waitText
import org.chyavorec.app.ui.screens.scan.ScannerLifecycle
import org.chyavorec.app.ui.screens.scan.ScannerState
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.StatusColors
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.AppError
import org.chyavorec.data.members.CardCheck
import org.chyavorec.data.members.CheckSource
import org.chyavorec.data.members.InvalidReason
import org.chyavorec.data.members.VerifiedMember
import org.chyavorec.data.members.organizationNameOrNull
import java.time.Instant

/**
 * „Проверка на членска карта“ — за служителите на читалището (вход с код от администратора).
 * Целият екран е защитен (FLAG_SECURE): кодът и данните на членовете не попадат в снимки на
 * екрана и в „Скорошни“. Скенерът се отваря само с бутона.
 */
@Composable
fun VerifierScreen(onBack: () -> Unit) {
    SecureScreen()
    val vm = appViewModel(key = "member-verifier") { VerifierViewModel(it) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    // Прозорецът на скенера се показва над activity-то.
    val activity = LocalActivity.current ?: LocalContext.current
    ScannerLifecycle(vm.launcher)
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    Scaffold(topBar = { BackTopBar(stringResource(R.string.verify_title), onBack) }) { padding ->
        val inner = Modifier.padding(padding).consumeWindowInsets(padding)
        when (ui.phase) {
            VerifierPhase.LOADING -> Box(inner.fillMaxSize(), contentAlignment = Alignment.Center) { ChLoadingIndicator() }
            VerifierPhase.SIGNED_OUT -> VerifierLoginForm(ui, vm.code, vm.codeInput, onSubmit = vm::submit, onLockEnded = vm::lockEnded, modifier = inner)
            VerifierPhase.SIGNED_IN -> VerifierBody(ui, onScan = { vm.scan(activity) }, onLogout = { confirmLogout = true }, modifier = inner)
        }
    }
    if (confirmLogout) {
        AppAlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text(stringResource(R.string.verify_logout_title)) },
            text = { Text(stringResource(R.string.verify_logout_text)) },
            confirmButton = {
                TextButton(onClick = { confirmLogout = false; vm.signOut() }) { Text(stringResource(R.string.action_logout)) }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

/** Входът на служителя: кодът за проверка (скрит, с „око“). */
@Composable
internal fun VerifierLoginForm(
    ui: VerifierUi,
    code: TextFieldState,
    codeInput: InputTransformation?,
    onSubmit: () -> Unit,
    onLockEnded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val clock = LocalAppContainer.current.clock
    var showCode by remember { mutableStateOf(false) }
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
            stringResource(R.string.verify_title), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(R.string.verify_login_intro), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
        if (ui.sessionEnded) InlineNotice(Icons.Outlined.Info, stringResource(R.string.verify_session_ended), announce = true)
        val err = ui.loginError
        val silent = rememberServerSilent(err)
        val errText = when {
            ui.inputError == VerifierInputError.CODE_FORMAT -> stringResource(R.string.verify_login_code_format)
            err == null -> null
            err == AppError.Unauthorized -> stringResource(R.string.verify_login_wrong)
            err is AppError.RateLimited -> stringResource(R.string.verify_login_locked, waitText(err.retryAfterSeconds))
            err == AppError.Network && !silent -> stringResource(R.string.verify_login_offline)
            err is AppError.Server && err.httpCode == 503 -> stringResource(R.string.verify_error_unavailable)
            else -> errorMessage(err, silent = silent)
        }
        OutlinedSecureTextField(
            state = code,
            inputTransformation = codeInput,
            textObfuscationMode = if (showCode) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
            label = { Text(stringResource(R.string.verify_login_code)) },
            leadingIcon = { Icon(Icons.Outlined.Lock, null) },
            trailingIcon = {
                AppIconButton(
                    if (showCode) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    stringResource(if (showCode) R.string.login_hide_password else R.string.login_show_password),
                    onClick = { showCode = !showCode },
                )
            },
            isError = errText != null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false,
                keyboardType = KeyboardType.Password, imeAction = ImeAction.Done,
            ),
            onKeyboardAction = { onSubmit() },
            modifier = Modifier.fillMaxWidth().semantics { if (errText != null) error(errText) },
        )
        errText?.let {
            Text(
                it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).semantics { liveRegion = LiveRegionMode.Assertive },
            )
        }
        AppButton(
            onClick = onSubmit,
            enabled = !ui.submitting && !locked && code.text.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            prominent = true,
        ) {
            if (ui.submitting) ChLoadingIndicator(Modifier.size(28.dp)) else Text(stringResource(R.string.action_login))
        }
        Text(
            stringResource(R.string.verify_login_privacy), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PageEndMark()
    }
}

/** С вход: кой проверява и до кога важат ключовете, резултатът, бутонът за сканиране и изходът. */
@Composable
internal fun VerifierBody(ui: VerifierUi, onScan: () -> Unit, onLogout: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val clock = LocalAppContainer.current.clock
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = ScreenGutter, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ui.session?.let { s ->
            AppCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.verify_signed_in_as, s.verifier.name), style = MaterialTheme.typography.titleMedium)
                    organizationNameOrNull(s.organization)?.let { name ->
                        Text(name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (s.keysUsable(clock.now().toEpochMilli())) {
                        Text(
                            stringResource(R.string.verify_keys_until, Formatters.date(context, Instant.ofEpochMilli(s.keysValidUntilMillis).atZone(clock.zone()).toLocalDate())),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            // Изтекли ключове: проверката без интернет е спряна (онлайн — работи).
            if (!s.keysUsable(clock.now().toEpochMilli())) InlineNotice(FolkIcons.Offline, stringResource(R.string.verify_keys_expired))
        }
        when {
            ui.checking -> Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ChLoadingIndicator()
                    Text(stringResource(R.string.verify_checking), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                }
            }
            ui.result != null -> VerifyResultCard(ui.result)
            else -> Text(
                stringResource(R.string.verify_hint), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (ui.scanner == ScannerState.UNAVAILABLE) InlineNotice(Icons.Outlined.Info, stringResource(R.string.verify_scanner_unavailable), announce = true)
        AppButton(
            onClick = onScan,
            enabled = !ui.checking && ui.scanner != ScannerState.OPEN,
            modifier = Modifier.fillMaxWidth(),
            prominent = true,
        ) {
            ButtonIcon(Icons.Outlined.QrCodeScanner)
            Text(stringResource(if (ui.result != null) R.string.verify_scan_next else R.string.verify_scan))
        }
        AppOutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            ButtonIcon(Icons.AutoMirrored.Outlined.Logout)
            Text(stringResource(R.string.verify_logout))
        }
        PageEndMark()
    }
}

/**
 * Отговорът — голям и в цвят, който се вижда от разстояние: зелено „Валидна карта“ / червено
 * „Невалидна“ (с икона и думи — цветът не носи смисъла сам). Еднакъв във всички теми.
 */
@Composable
internal fun VerifyResultCard(result: CardCheck, modifier: Modifier = Modifier) {
    val valid = result is CardCheck.Valid
    Surface(
        color = if (valid) VALID_GREEN else INVALID_RED, contentColor = Color.White, shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Assertive },
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (valid) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel, null, Modifier.size(44.dp))
                Spacer(Modifier.width(12.dp))
                Text(
                    stringResource(
                        when (result) {
                            is CardCheck.Valid -> R.string.verify_valid
                            is CardCheck.Invalid -> R.string.verify_invalid
                            CardCheck.KeysExpired -> R.string.verify_keys_expired_title
                        },
                    ),
                    fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold,
                )
            }
            when (result) {
                is CardCheck.Valid -> ValidDetails(result)
                is CardCheck.Invalid -> Text(stringResource(reasonText(result.reason)), style = MaterialTheme.typography.bodyLarge)
                CardCheck.KeysExpired -> Text(stringResource(R.string.verify_keys_expired), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

private fun reasonText(reason: InvalidReason): Int = when (reason) {
    InvalidReason.NOT_A_CARD -> R.string.verify_reason_not_card
    InvalidReason.EXPIRED -> R.string.verify_reason_expired
    InvalidReason.NOT_MEMBER -> R.string.verify_reason_not_member
    InvalidReason.UNKNOWN_KEY -> R.string.verify_reason_unknown_key
}

@Composable
private fun ValidDetails(r: CardCheck.Valid) {
    val context = LocalContext.current
    val m = r.member
    Text(m.fullName, fontFamily = Cormorant, fontSize = 30.sp, lineHeight = 34.sp, modifier = Modifier.padding(top = 6.dp))
    Text(stringResource(R.string.member_number, m.memberNumber), style = MaterialTheme.typography.titleMedium)
    kindLabel(m)?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
    Spacer(Modifier.height(4.dp))
    ResultFact(
        if (m.active) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
        stringResource(if (m.active) R.string.member_status_active else R.string.member_status_inactive),
    )
    ResultFact(
        if (m.duesPaid) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
        stringResource(if (m.duesPaid) R.string.verify_dues_paid else R.string.verify_dues_unpaid, m.duesYear),
    )
    if (m.overdueYears.isNotEmpty()) {
        ResultFact(Icons.Outlined.ErrorOutline, stringResource(R.string.member_dues_overdue_years, m.overdueYears.joinToString(", ")))
    }
    Spacer(Modifier.height(4.dp))
    val issued = r.issuedAtMillis?.let { Formatters.dateTime(context, Instant.ofEpochMilli(it)) }
    // Жив код (минути) или офлайн пропуск (до 14 дни) — и откога е.
    val codeKind = if (r.live) stringResource(R.string.verify_live_code) else issued?.let { stringResource(R.string.verify_offline_pass, it) }
    codeKind?.let { Text(it, style = MaterialTheme.typography.titleSmall) }
    val asOf = r.dataAsOfMillis?.let { Formatters.dateTime(context, Instant.ofEpochMilli(it)) }
    Text(
        when {
            r.source == CheckSource.OFFLINE && asOf != null -> stringResource(R.string.verify_checked_offline, asOf)
            r.source == CheckSource.ONLINE && asOf != null -> stringResource(R.string.verify_checked_online, asOf)
            else -> stringResource(R.string.verify_checked_online_plain)
        },
        style = MaterialTheme.typography.bodyMedium,
    )
    // Честното ограничение на пропуска: може да е снимка на екрана — името е за сравнение с човека.
    if (!r.live) Text(stringResource(R.string.verify_pass_caution), style = MaterialTheme.typography.bodySmall)
}

/** Видът членство: от моста (с думи) или от кода (`regular`/`supporting`/`collective`). */
@Composable
private fun kindLabel(m: VerifiedMember): String? = m.kindText ?: when (m.kind) {
    "regular" -> stringResource(R.string.member_kind_regular)
    "supporting" -> stringResource(R.string.member_kind_supporting)
    "collective" -> stringResource(R.string.member_kind_collective)
    else -> null
}

@Composable
private fun ResultFact(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

/** Наситените „светли“ цветове на състоянията — с бял текст над 6:1 във всяка тема (и на слънце). */
private val VALID_GREEN = StatusColors.OkLight
private val INVALID_RED = StatusColors.BadLight
