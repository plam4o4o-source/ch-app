package org.chyavorec.app.ui.screens.membership

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.AppButton
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.AppOutlinedButton
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.ButtonIcon
import org.chyavorec.app.ui.components.EmbroideredMedallion
import org.chyavorec.app.ui.components.FolkIconPlate
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.GroupLabel
import org.chyavorec.app.ui.components.HapticSignature
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.components.PageEndMark
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.SecureScreen
import org.chyavorec.app.ui.components.appFilterChipColors
import org.chyavorec.app.ui.components.rememberServerSilent
import org.chyavorec.app.ui.components.rememberSuccessFeedback
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Intents
import org.chyavorec.core.AppError
import org.chyavorec.data.site.MembershipApplicationService
import org.chyavorec.domain.model.MembershipField
import org.chyavorec.domain.model.MembershipInterest
import org.chyavorec.domain.model.MembershipKind
import org.chyavorec.domain.model.MembershipRules
import java.time.format.DateTimeFormatter

/**
 * „Стани член“: заявлението за членство от chyavorec.org/chlenstvo — в приложението. Отива
 * през функцията на сайта (`/api/membership`) като писмо само до читалището. Без връзка
 * черновата остава; ако автоматичното изпращане не стане — писмо от своя имейл или сайтът.
 */
@Composable
fun JoinScreen(onBack: () -> Unit, navigate: (String) -> Unit) {
    // Име, адрес и телефон — не в „Скорошни“ и в снимки на екрана (както при входа).
    SecureScreen()
    val context = LocalContext.current
    val container = LocalAppContainer.current
    val vm = appViewModel { c -> JoinViewModel(MembershipApplicationService(c.http, c.config.siteBaseUrl), c.connectivity::isOnline) }
    val state = vm.state
    val today = remember { container.clock.today().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) }
    val to = container.fallbackContacts.emails.firstOrNull().orEmpty()
    JoinContent(
        state = state,
        onBack = onBack,
        onSend = vm::submit,
        onOpenPrivacy = { navigate(Routes.PRIVACY) },
        onOpenContacts = { navigate(Routes.CONTACTS) },
        onEmail = {
            val a = state.application()
            Intents.email(context, to, MembershipRules.letterSubject(a), MembershipRules.letter(a, today))
        },
        onOpenSite = { Intents.openUrl(context, vm.pageUrl) },
    )
}

/** Самият екран (без ViewModel — и за снимките на екрана в тестовете). */
@Composable
fun JoinContent(
    state: JoinFormState,
    onBack: () -> Unit,
    onSend: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenContacts: () -> Unit,
    onEmail: () -> Unit,
    onOpenSite: () -> Unit,
) {
    Scaffold(topBar = { BackTopBar(stringResource(R.string.join_title), onBack) }) { padding ->
        Column(
            Modifier.padding(padding).consumeWindowInsets(padding).imePadding().fillMaxSize()
                .verticalScroll(rememberScrollState()).widthIn(max = 720.dp),
        ) {
            val sent = state.status as? JoinStatus.Sent
            if (sent != null) {
                SentView(sent, onOpenContacts, onBack)
            } else {
                Intro()
                JoinForm(state, onSend, onOpenPrivacy, onEmail, onOpenSite)
            }
            PageEndMark()
        }
    }
}

/** Уводът: кой може да стане член, вноската и защо. */
@Composable
private fun Intro() {
    Row(Modifier.padding(start = ScreenGutter, end = ScreenGutter, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        FolkIconPlate(FolkIcons.Membership, FolkMotif.RHOMBUS, Modifier.clearAndSetSemantics { }, size = 56.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.join_hero_title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.join_hero_text), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Row(
        Modifier.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Fact(stringResource(R.string.join_fee_value), stringResource(R.string.join_fee_label), Modifier.weight(1f))
        Fact(stringResource(R.string.join_since_value), stringResource(R.string.join_since_label), Modifier.weight(1f))
    }
    Group(stringResource(R.string.join_why_label)) {
        listOf(R.string.join_why_1, R.string.join_why_2, R.string.join_why_3, R.string.join_why_4, R.string.join_why_5).forEach {
            Bullet(stringResource(it))
        }
        Text(
            stringResource(R.string.join_who_text), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** Голямо число и надпис под него — като фактите в заглавието на страницата в сайта. */
@Composable
private fun Fact(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer, shape = MaterialTheme.shapes.medium, modifier = modifier) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp).semantics(mergeDescendants = true) {}) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

/** Ред от списък с малък златен ромб отпред (ромбът — „пазещият“ знак от шевиците). */
@Composable
private fun Bullet(text: String) {
    val gold = LocalExtendedColors.current.gold
    Row(verticalAlignment = Alignment.Top) {
        Canvas(Modifier.padding(top = 6.dp).size(8.dp).clearAndSetSemantics { }) {
            val path = Path().apply {
                moveTo(size.width / 2, 0f); lineTo(size.width, size.height / 2)
                lineTo(size.width / 2, size.height); lineTo(0f, size.height / 2); close()
            }
            drawPath(path, gold)
        }
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Group(title: String, content: @Composable ColumnScope.() -> Unit) {
    GroupLabel(title)
    AppCard(Modifier.fillMaxWidth().padding(horizontal = ScreenGutter)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JoinForm(state: JoinFormState, onSend: () -> Unit, onOpenPrivacy: () -> Unit, onEmail: () -> Unit, onOpenSite: () -> Unit) {
    val requesters = remember { MembershipField.entries.associateWith { FocusRequester() } }
    // Към първото грешно поле (TalkBack казва грешката му); полето само се превърта в изгледа.
    LaunchedEffect(state.focusTick) {
        val f = state.focusField ?: return@LaunchedEffect
        runCatching { requesters.getValue(f).requestFocus() }
    }
    val enabled = !state.sending

    Group(stringResource(R.string.join_form_label)) {
        Field(state, MembershipField.NAME, state.name, { state.name = it }, R.string.join_name, MembershipRules.NAME_MAX, requesters,
            capitalization = KeyboardCapitalization.Words, required = true)
        Field(state, MembershipField.PLACE, state.place, { state.place = it }, R.string.join_place, MembershipRules.PLACE_MAX, requesters,
            required = true)
        Field(state, MembershipField.PHONE, state.phone, { state.phone = it }, R.string.join_phone, MembershipRules.PHONE_MAX, requesters,
            keyboard = KeyboardType.Phone, required = true)
        Field(state, MembershipField.EMAIL, state.email, { state.email = it }, R.string.join_email, MembershipRules.EMAIL_MAX, requesters,
            keyboard = KeyboardType.Email, capitalization = KeyboardCapitalization.None)
    }

    Group(stringResource(R.string.join_kind_label)) {
        Column(Modifier.selectableGroup()) {
            MembershipKind.entries.forEach { k ->
                ChoiceRow(stringResource(k.labelRes()), selected = state.kind == k, radio = true, enabled = enabled) {
                    state.kind = k; state.recheck()
                }
            }
        }
        when (state.kind) {
            MembershipKind.MINOR -> {
                // Заявлението за непълнолетен — от родител или настойник (не от самото дете).
                Text(
                    stringResource(R.string.join_minor_note), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Field(state, MembershipField.PARENT, state.parent, { state.parent = it }, R.string.join_parent,
                    MembershipRules.PARENT_MAX, requesters, capitalization = KeyboardCapitalization.Words, required = true)
            }
            MembershipKind.ORG -> Field(state, MembershipField.ORG, state.org, { state.org = it }, R.string.join_org,
                MembershipRules.ORG_MAX, requesters, required = true)
            MembershipKind.ADULT -> Unit
        }
    }

    Group(stringResource(R.string.join_interests_label)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MembershipInterest.entries.forEach { i ->
                val on = i in state.interests
                FilterChip(
                    selected = on, onClick = { state.toggle(i) }, enabled = enabled,
                    label = { Text(stringResource(i.labelRes())) },
                    leadingIcon = if (on) { { Icon(Icons.Outlined.Check, null, Modifier.size(18.dp)) } } else null,
                    colors = appFilterChipColors(),
                )
            }
        }
        Field(state, null, state.note, { state.note = it }, R.string.join_note, MembershipRules.NOTE_MAX, requesters, singleLine = false)
    }

    Spacer(Modifier.height(16.dp))
    Consent(state, requesters.getValue(MembershipField.AGREE), enabled)
    TextButton(onClick = onOpenPrivacy, modifier = Modifier.padding(start = ScreenGutter).heightIn(min = 48.dp)) {
        Text(stringResource(R.string.join_privacy_link))
    }

    // Обобщение на грешките — TalkBack го казва след „Изпрати“ (фокусът е вече на първото поле).
    if (state.errors.isNotEmpty()) {
        Text(
            stringResource(R.string.join_err_summary), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(horizontal = ScreenGutter + 4.dp, vertical = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
        )
    }

    ReadyHeart(state)

    AppButton(
        onClick = onSend,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenGutter).padding(top = 8.dp),
        prominent = true,
    ) {
        if (state.sending) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.join_sending), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        } else {
            Icon(Icons.AutoMirrored.Outlined.Send, null, Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.join_send))
        }
    }

    StatusNotice(state.status, onSend, onEmail, onOpenSite)

    Text(
        stringResource(R.string.join_send_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = ScreenGutter + 4.dp, vertical = 12.dp),
    )
}

/**
 * Попълнено и вярно (още преди „Изпрати“ — изпраща само бутонът): над бутона се появява
 * ръкостискане, което става сърце от кръстати бодове, и „остава само да натиснеш „Изпрати“.
 * Изиграва се веднъж за екрана; ако формата пак стане непълна и после пълна — сърцето е в покой.
 * TalkBack казва текста (учтиво); анимацията е декоративна.
 */
@Composable
private fun ReadyHeart(state: JoinFormState) {
    val ready by remember(state) { derivedStateOf { state.status !is JoinStatus.Sent && MembershipRules.errors(state.application()).isEmpty() } }
    var played by rememberSaveable { mutableStateOf(false) }
    val reduced = rememberReducedMotion()
    AnimatedVisibility(
        visible = ready && !state.sending,
        enter = if (reduced) EnterTransition.None else fadeIn() + expandVertically(),
        exit = if (reduced) ExitTransition.None else fadeOut() + shrinkVertically(),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppLottie(LottieSpec.JOIN_HEART, Modifier.size(72.dp), play = if (played) null else Unit, onComplete = { played = true })
            Spacer(Modifier.width(12.dp))
            Text(
                stringResource(R.string.join_ready), style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

/** Какво стана при последния опит — с действие (опит отново / друг път). Казва се от TalkBack. */
@Composable
private fun StatusNotice(status: JoinStatus, onRetry: () -> Unit, onEmail: () -> Unit, onOpenSite: () -> Unit) {
    val modifier = Modifier.padding(start = ScreenGutter, end = ScreenGutter, top = 12.dp)
    when (status) {
        is JoinStatus.Offline -> {
            // Черновата се отваря и часове по-късно — причината е тази от опита, а не сегашната връзка.
            val silent = rememberServerSilent(AppError.Network) && status.silent
            InlineNotice(
                if (silent) Icons.Outlined.ErrorOutline else FolkIcons.Offline,
                stringResource(if (silent) R.string.join_no_response else R.string.join_offline), modifier,
                actionLabel = stringResource(R.string.action_retry), onAction = onRetry, announce = true,
            )
        }
        JoinStatus.TryAgain -> InlineNotice(Icons.Outlined.ErrorOutline, stringResource(R.string.join_try_again), modifier, announce = true)
        JoinStatus.RateLimited -> InlineNotice(Icons.Outlined.Schedule, stringResource(R.string.join_rate_limited), modifier, announce = true)
        JoinStatus.Unavailable -> Column(modifier) {
            InlineNotice(Icons.Outlined.ErrorOutline, stringResource(R.string.join_unavailable), announce = true)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppOutlinedButton(onClick = onEmail, modifier = Modifier.weight(1f)) {
                    ButtonIcon(Icons.Outlined.Email); Text(stringResource(R.string.join_by_email))
                }
                AppOutlinedButton(onClick = onOpenSite, modifier = Modifier.weight(1f)) {
                    ButtonIcon(Icons.AutoMirrored.Outlined.OpenInNew); Text(stringResource(R.string.join_open_site))
                }
            }
        }
        JoinStatus.Editing, JoinStatus.Sending, is JoinStatus.Sent -> Unit
    }
}

@Composable
private fun Field(
    state: JoinFormState,
    field: MembershipField?,
    value: String,
    onChange: (String) -> Unit,
    label: Int,
    max: Int,
    requesters: Map<MembershipField, FocusRequester>,
    singleLine: Boolean = true,
    required: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
) {
    val errText = field?.takeIf { it in state.errors }?.let { stringResource(it.errorRes()) }
    val requiredText = stringResource(R.string.join_required)
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(max)); state.recheck() },
        label = { Text(if (required) stringResource(label) + " *" else stringResource(label)) },
        isError = errText != null,
        supportingText = errText?.let { { Text(it) } },
        enabled = !state.sending,
        singleLine = singleLine, minLines = if (singleLine) 1 else 3, maxLines = if (singleLine) 1 else 6,
        keyboardOptions = KeyboardOptions(
            capitalization = capitalization, keyboardType = keyboard,
            imeAction = if (singleLine) ImeAction.Next else ImeAction.Default,
        ),
        modifier = Modifier.fillMaxWidth()
            .then(if (field != null) Modifier.focusRequester(requesters.getValue(field)) else Modifier)
            .semantics {
                // „*“ не се чете ясно — TalkBack казва „задължително“; грешката — като грешка на полето.
                if (required) stateDescription = requiredText
                if (errText != null) error(errText)
            },
    )
}

/** Цял ред за избор (радио или отметка) — 48 dp и докосване и по текста; TalkBack чете текста. */
@Composable
private fun ChoiceRow(label: String, selected: Boolean, radio: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .selectable(selected = selected, enabled = enabled, role = if (radio) Role.RadioButton else Role.Checkbox, onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null, enabled = enabled)
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

/** Съгласието — целият ред е отметка; при грешка — рамка и текст под него. */
@Composable
private fun Consent(state: JoinFormState, requester: FocusRequester, enabled: Boolean) {
    val label = stringResource(R.string.join_consent)
    val errText = if (MembershipField.AGREE in state.errors) stringResource(R.string.join_err_agree) else null
    AppCard(
        Modifier.fillMaxWidth().padding(horizontal = ScreenGutter), accent = state.agree || errText != null,
        accentColor = if (errText != null) MaterialTheme.colorScheme.error else androidx.compose.ui.graphics.Color.Unspecified,
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth()
                    .focusRequester(requester)
                    .toggleable(value = state.agree, enabled = enabled, role = Role.Checkbox, onValueChange = { state.agree = it; state.recheck() })
                    .clearAndSetSemantics {
                        text = AnnotatedString(label)
                        if (errText != null) error(errText)
                    }
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = state.agree, onCheckedChange = null, enabled = enabled, modifier = Modifier.padding(8.dp))
                Spacer(Modifier.width(8.dp))
                Text("$label *", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            }
            if (errText != null) {
                Text(
                    errText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 64.dp, end = 16.dp, bottom = 12.dp).clearAndSetSemantics { },
                )
            }
        }
    }
}

/**
 * Изпратено: заявлението влиза в плик, който се запечатва с восъчна розетка и отлита (Lottie,
 * веднъж), а на мястото му ръкостискането става сърце от шевица — „добре дошъл/дошла“ в
 * читалището; после благодарност, вноската и „Готово“. Пликът казва „изпратено“, сърцето —
 * „вече си от нас“. При намалено движение — направо сърцето в покой. Докато пликът се чете или
 * ако не се прочете — шевичният медальон на членството.
 */
@Composable
private fun SentView(sent: JoinStatus.Sent, onOpenContacts: () -> Unit, onDone: () -> Unit) {
    val success = rememberSuccessFeedback(HapticSignature.SEAL)
    LaunchedEffect(Unit) { success() }
    Column(
        Modifier.fillMaxWidth().padding(horizontal = ScreenGutter).padding(top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        var sealed by remember { mutableStateOf(false) }
        val reduced = rememberReducedMotion()
        Crossfade(sealed, Modifier.size(160.dp, 120.dp), animationSpec = if (reduced) snap() else tween(), label = "sent") { heart ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (heart) AppLottie(LottieSpec.JOIN_HEART, Modifier.size(112.dp))
                else AppLottie(
                    LottieSpec.ENVELOPE_SEAL, Modifier.fillMaxSize(), onComplete = { sealed = true },
                    fallback = { EmbroideredMedallion(FolkIcons.Membership, size = 96.dp) },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.join_sent_title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center,
            color = LocalExtendedColors.current.ok,
            modifier = Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite },
        )
        Spacer(Modifier.height(10.dp))
        val thanks = if (sent.email.isNotEmpty()) stringResource(R.string.join_sent_text_email, sent.firstName, sent.email)
        else stringResource(R.string.join_sent_text_phone, sent.firstName)
        Text(thanks, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
        AppCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.join_sent_fee), style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onOpenContacts, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.join_sent_hours)) }
            }
        }
        Spacer(Modifier.height(20.dp))
        AppButton(onClick = onDone, modifier = Modifier.fillMaxWidth(), prominent = true) { Text(stringResource(R.string.join_done)) }
    }
}

/**
 * Поканата в „Моето членство“ за гост и за читател без членство: „Още не си член?“ и бутон
 * към заявлението.
 */
@Composable
fun JoinInvite(onJoin: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier.fillMaxWidth(), accent = true) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            FolkIconPlate(FolkIcons.Membership, FolkMotif.RHOMBUS, Modifier.clearAndSetSemantics { }, size = 48.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.join_invite_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                Text(stringResource(R.string.join_invite_text), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                AppButton(onClick = onJoin) { Text(stringResource(R.string.join_title)) }
            }
        }
    }
}
