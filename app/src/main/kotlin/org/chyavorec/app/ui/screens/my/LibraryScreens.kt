package org.chyavorec.app.ui.screens.my

import org.chyavorec.app.ui.components.AppAlertDialog
import org.chyavorec.app.ui.components.AppCard
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.runtime.Stable
import org.chyavorec.app.ui.components.AppSnackbarHost
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.showAnimated
import org.chyavorec.app.ui.theme.AppMotion
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import kotlinx.coroutines.delay
import org.chyavorec.app.ui.components.StitchSpec
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.screens.events.LeafHalfShape
import org.chyavorec.app.ui.screens.membership.JoinInvite
import org.chyavorec.app.ui.screens.events.LeafPaper
import org.chyavorec.app.ui.theme.Brand
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.stateDescription
import org.chyavorec.domain.model.DueStatus
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.LocalThemeStyle
import org.chyavorec.app.ui.theme.paletteLeafTones
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import org.chyavorec.app.ui.components.LeafRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalResources
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.DemoBanner
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.components.ChLoadingIndicator
import org.chyavorec.app.ui.components.DuePill
import org.chyavorec.app.ui.components.dueColor
import org.chyavorec.app.ui.components.EmptyView
import org.chyavorec.app.ui.components.ErrorView
import org.chyavorec.app.ui.components.InfoRow
import org.chyavorec.app.ui.components.MembershipPill
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.QrCodeView
import org.chyavorec.app.ui.components.PersonalCovers
import org.chyavorec.app.ui.components.RemoteImage
import org.chyavorec.app.ui.components.SecureScreen
import org.chyavorec.app.ui.components.MessageView
import org.chyavorec.data.repository.AuthState
import org.chyavorec.data.repository.RenewAllLoans
import androidx.compose.runtime.Immutable
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Badge
import org.chyavorec.app.ui.components.rememberLibraryHours
import org.chyavorec.app.ui.components.SkeletonList
import org.chyavorec.app.ui.components.StateContent
import org.chyavorec.app.ui.components.SyncBanner
import org.chyavorec.app.ui.components.SyncStamp
import org.chyavorec.app.ui.components.errorMessage
import org.chyavorec.app.ui.components.bookCoverShared
import org.chyavorec.app.ui.components.HapticSignature
import org.chyavorec.app.ui.components.rememberSuccessFeedback
import org.chyavorec.app.util.Formatters
import org.chyavorec.app.util.Intents
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.LoanDueCalculator
import org.chyavorec.domain.model.MembershipEvaluator

/**
 * Покана за вход за читател, който не е влизал (или е излязъл сам): какво ще види тук след входа
 * и бутонът „Вход“ — вместо „Сесията е изтекла“ ([rememberIsGuest]).
 */
@Immutable
internal data class GuestInvite(val icon: ImageVector, @param:StringRes val title: Int, @param:StringRes val text: Int)

internal val GuestLoans = GuestInvite(Icons.Outlined.CollectionsBookmark, R.string.guest_loans_title, R.string.guest_loans_text)
internal val GuestMembership = GuestInvite(Icons.Outlined.Badge, R.string.guest_membership_title, R.string.guest_membership_text)
internal val GuestHistory = GuestInvite(Icons.Outlined.AutoStories, R.string.guest_history_title, R.string.guest_history_text)

/**
 * Гост: изобщо не е влизал или е излязъл сам. Сесия, прекратена от сървъра или нечетима дълго
 * ([org.chyavorec.data.repository.AuthRepository.sessionExpired]), и временно нечетимата сесия
 * не са гост — там остава „Сесията е изтекла. Моля, влез отново.“.
 */
@Composable
internal fun rememberIsGuest(): Boolean {
    val auth = LocalAppContainer.current.authRepository
    val state by auth.state.collectAsStateWithLifecycle()
    val expired by auth.sessionExpired.collectAsStateWithLifecycle()
    return state == AuthState.SignedOut && !expired
}

/** Поканата за вход на госта: илюстрацията, какво ще има тук след входа, „Вход“ и откъде са номерът и ПИН-ът. */
@Composable
internal fun GuestInvitation(invite: GuestInvite, onLogin: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        MessageView(invite.icon, stringResource(invite.title), stringResource(invite.text), ornament = true)
        Button(onClick = onLogin, modifier = Modifier.heightIn(min = 48.dp)) {
            Icon(Icons.AutoMirrored.Outlined.Login, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.action_login))
        }
        Text(
            stringResource(R.string.guest_pin_note), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 12.dp),
        )
    }
}

/**
 * Когато няма вход — обяснение и бутон, вместо празни/фиктивни данни. [guest] — покана за вход
 * (читател, който не е влизал), иначе — „Сесията е изтекла“.
 */
@Composable
internal fun NeedsLogin(error: AppError, onLogin: () -> Unit, guest: GuestInvite? = null) {
    if (error == AppError.Unauthorized && guest != null) {
        GuestInvitation(guest, onLogin)
    } else if (error == AppError.Unauthorized) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            ErrorView(error, onRetry = null)
            Button(onClick = onLogin) {
                Icon(Icons.AutoMirrored.Outlined.Login, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.action_login))
            }
        }
    } else {
        ErrorView(error, onRetry = null)
    }
}

@Composable
fun LoansScreen(onBack: () -> Unit, onLogin: () -> Unit, onOpenBook: ((Long) -> Unit)? = null, onOpenHistory: (() -> Unit)? = null) {
    // Заетите книги са лични — не в „Скорошни“ и в снимки на екрана.
    SecureScreen()
    // Мастилото на печата „Върната“ — преведено във фона, докато книгите се зареждат.
    PrepareStampInk()
    // …и без корици от интернет (адресът на корицата би издал коя книга е заета).
    PersonalCovers { LoansContent(onBack, onLogin, onOpenBook, onOpenHistory) }
}

@Composable
private fun LoansContent(onBack: () -> Unit, onLogin: () -> Unit, onOpenBook: ((Long) -> Unit)?, onOpenHistory: (() -> Unit)?) {
    val vm = appViewModel(key = "loans") { LoansViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    val canRenew by vm.canRenew.collectAsStateWithLifecycle()
    val renewing by vm.renewing.collectAsStateWithLifecycle()
    val inCatalog by vm.inCatalog.collectAsStateWithLifecycle()
    val renew by vm.renewResult.collectAsStateWithLifecycle()
    val stamps by vm.stamps.collectAsStateWithLifecycle()
    val leaves by vm.leaves.collectAsStateWithLifecycle()
    val renewAll by vm.renewAllState.collectAsStateWithLifecycle()
    val today = LocalAppContainer.current.clock.today()
    val calc = LoanDueCalculator()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    // Удължаването е „печат“ (вж. HapticSignature.SEAL).
    val success = rememberSuccessFeedback(HapticSignature.SEAL)
    val context = LocalContext.current
    val resources = LocalResources.current
    // Успешното удължаване — кратко съобщение, потвърждение с вибрация и шевичено конфети, без диалог за затваряне.
    LaunchedEffect(renew) {
        val r = renew as? Outcome.Success ?: return@LaunchedEffect
        vm.renewResult.value = null
        success()
        val msg = if (r.value.renewPending) resources.getString(R.string.renew_requested)
        else resources.getString(R.string.renew_ok, Formatters.shortDate(context, r.value.dueOn) ?: "—")
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            // Заявката (удължава се при следващото обновяване) е по-дълъг текст — показва се по-дълго.
            // Пред текста (Lottie, веднъж): удължен срок — стрелките се връщат назад и листът на календара
            // се обръща към новата дата; само заявка (датата още е старата) — избродираната отметка.
            snackbar.showAnimated(msg, renewSnackbarAnimation(r.value.renewPending), duration = if (r.value.renewPending) SnackbarDuration.Long else SnackbarDuration.Short)
        }
    }

    val guest = rememberIsGuest()

    Scaffold(topBar = { BackTopBar(stringResource(R.string.my_books), onBack) }, snackbarHost = { AppSnackbarHost(snackbar) }) { padding ->
        LeafRefreshBox(state.refreshing, onRefresh = { vm.refresh() }, modifier = Modifier.padding(padding).fillMaxSize()) {
            Column {
                DemoBanner(vm.isDemo)
                val err = state.error
                if (state.data == null && err != null && (err == AppError.Unauthorized || err is AppError.NotAvailable)) {
                    // Поканата е по-висока от „Сесията е изтекла“ — при едър шрифт се превърта.
                    Column(Modifier.verticalScroll(rememberScrollState())) { NeedsLogin(err, onLogin, guest = GuestLoans.takeIf { guest }) }
                    return@Column
                }
                SyncBanner(state.fromCache, state.syncedAt, state.refreshError)
                if (!state.fromCache && state.data != null) SyncStamp(state.syncedAt)
                // Върната книга от последното отваряне: печат „Върната“ (вж. ReturnStamps).
                stamps?.let { ReturnStampPanel(it, onOpenHistory, onBookShown = vm::stampShown, onDone = { vm.stampsDone() }) }
                StateContent(
                    state = state,
                    onRetry = { vm.refresh() },
                    isEmpty = { it.isEmpty() },
                    skeleton = { SkeletonList() },
                    empty = {
                        EmptyView(
                            stringResource(R.string.loans_empty), stringResource(R.string.loans_empty_hint),
                            // Совата библиотекар (Lottie) — без втора значка до нея.
                            icon = Icons.Outlined.CollectionsBookmark, lottie = LottieSpec.LIBRARY_OWL,
                        )
                    },
                    errorSubject = stringResource(R.string.subject_loans),
                ) { loans ->
                    // Без краен срок — най-отдолу.
                    val sorted = loans.sortedWith(compareBy(nullsLast<String>()) { it.dueOn })
                    // Работното време на библиотеката — веднъж за списъка (за реда „библиотеката не работи в деня на срока“).
                    val hours = rememberLibraryHours()
                    val eligible = RenewAllLoans.eligible(loans, canRenew, stale = state.fromCache, renewing = renewing)
                    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // „Удължи всички“ — при поне две такива книги; после на същото място са ходът и обобщението.
                        // Елементът е винаги тук (и празен): появи ли се по-късно (отговорът на сървъра идва след
                        // кеша), списъкът би останал закотвен за първата книга, а бутонът — скрит над нея.
                        item(key = "renew-all") {
                            val shown = renewAll != null || eligible.size >= RenewAllLoans.MIN_BOOKS
                            Box(Modifier.fillMaxWidth().padding(top = if (shown) 8.dp else 0.dp)) {
                                if (shown) {
                                    RenewAllSection(renewAll, eligible.size, loans.size, onStart = vm::renewAll, onSeen = vm::renewAllSeen)
                                }
                            }
                        }
                        items(sorted, key = { it.loanId }) { loan ->
                            // Към страницата на книгата — само ако я има в каталога (иначе „не е намерена“).
                            val open = loan.inv?.takeIf { it in inCatalog && onOpenBook != null }?.let { inv -> { onOpenBook?.invoke(inv); Unit } }
                            LoanCard(
                                loan, calc, today, stale = state.fromCache,
                                serverRenews = canRenew,
                                renewing = loan.loanId in renewing || renewAll?.current == loan.loanId,
                                queued = renewAll?.isWaiting(loan.loanId) == true,
                                onRenew = { vm.renew(loan) },
                                onOpen = open,
                                leaf = leaves[loan.loanId],
                                onLeafPlayed = { vm.leafPlayed(loan.loanId) },
                                closedNote = rememberClosedDueNote(LoanDueCalculator.parse(loan.dueOn), hours),
                                onCalendar = { due -> Intents.addLoanToCalendar(context, loan.title, due) },
                            )
                        }
                    }
                }
            }
        }
    }
    // Отказът (напр. книгата е заявена от друг читател) се чете спокойно — в диалог.
    (renew as? Outcome.Failure)?.let { r ->
        AppAlertDialog(
            onDismissRequest = { vm.renewResult.value = null },
            confirmButton = { TextButton(onClick = { vm.renewResult.value = null }) { Text(stringResource(R.string.action_ok)) } },
            text = { Text(errorMessage(r.error)) },
        )
    }
}

/** Анимацията в снекбара след успешно удължаване: часовникът и календарът — само ако срокът вече е нов. */
internal fun renewSnackbarAnimation(pending: Boolean): LottieSpec = if (pending) LottieSpec.SUCCESS_CHECK else LottieSpec.RENEW_CLOCK

/**
 * Една заета книга: корицата, заглавието и колко остава (с думи и с голямо число вдясно), под
 * тях — „шевът на срока“ (бод на ден, изминалите — запълнени, [DueStitchRow]) и датите на двата
 * му края, отдолу — „Удължи срока“ и колко пъти е удължавана. Цветът никога не е единственият
 * знак: числото, чипът и датите казват същото с думи. [serverRenews] — дали сървърът изобщо
 * приема удължаване; ако тази книга не може да се удължи, картата казва защо, вместо просто да
 * няма бутон. [onOpen] (`null` — книгата я няма в каталога) отваря страницата на книгата.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LoanCard(
    loan: Loan,
    calc: LoanDueCalculator,
    today: java.time.LocalDate,
    stale: Boolean,
    serverRenews: Boolean,
    renewing: Boolean,
    onRenew: () -> Unit,
    onOpen: (() -> Unit)?,
    leaf: DueLeaf? = null,
    onLeafPlayed: () -> Unit = {},
    /** Срокът е в почивен ден: „В събота библиотеката не работи — върни книгата до петък 16:00“. */
    closedNote: String? = null,
    /** Чака реда си в „Удължи всички“ — бутонът ѝ е неактивен, но без индикатор (той е на текущата). */
    queued: Boolean = false,
    /** „Добави срока в календара“ с деня на срока; `null` — без това действие. */
    onCalendar: ((java.time.LocalDate) -> Unit)? = null,
) {
    val context = LocalContext.current
    val due = LoanDueCalculator.parse(loan.dueOn)
    val status = due?.let { calc.status(it, today) }
    val overdue = status == DueStatus.OVERDUE
    val openLabel = stringResource(R.string.loan_open_book)
    // Просрочена — картата е с червеникав фон и рамка (заедно с „+N дни“ и „Срокът изтече на …“).
    val cs = MaterialTheme.colorScheme
    AppCard(
        Modifier.fillMaxWidth(),
        color = if (overdue) cs.errorContainer.copy(alpha = OVERDUE_TINT) else cs.surfaceContainerLow,
        accentColor = if (overdue) cs.error.copy(alpha = 0.35f) else Color.Unspecified,
    ) {
        // Цялата карта води към книгата (ако я има в каталога); бутонът за удължаване е отделна цел.
        val open = if (onOpen != null) Modifier.clickable(onClickLabel = openLabel, role = Role.Button, onClick = onOpen) else Modifier
        // Току-що удължено: срокът е „нов лист“ от календара (само докато е същият срок).
        val renewed = leaf?.takeIf { !overdue && it.newDue == loan.dueOn }
        val flip = if (renewed != null) rememberLeafFlip(renewed, onLeafPlayed) else null
        // Чипът, числото и шевът показват стария срок до средата на обръщането — сменят се заедно с листа.
        val shownDue = if (renewed != null && flip?.turned == false) LoanDueCalculator.parse(renewed.oldDue) ?: due else due
        val shownStatus = shownDue?.let { calc.status(it, today) }
        val shownDays = shownDue?.let { calc.daysLeft(it, today) }
        Column(open.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 10.dp)) {
            Row(Modifier.fillMaxWidth()) {
                // Същата „издателска“ корица като в каталога (на този личен екран — само генерирана, вж. PersonalCovers).
                val cover = remember(loan.loanId, loan.title, loan.author, loan.coverUrl) {
                    CatalogBook(inv = loan.inv ?: 0L, author = loan.author, title = loan.title, coverUrl = loan.coverUrl.orEmpty())
                }
                // „Прелита“ към страницата на книгата — само когато картата води до нея.
                val loanInv = loan.inv
                val shared = if (onOpen != null && loanInv != null) Modifier.bookCoverShared(loanInv) else Modifier
                BookCover(cover, width = 64.dp, showStatusDot = false, modifier = shared, decorative = true)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    // Цветът — изрично: върху полупрозрачния фон на просрочената карта Surface не го знае.
                    Text(loan.title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (loan.author.isNotBlank()) {
                        Text(loan.author, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                    }
                    // Колко остава — с думи (и за екранния четец); числото вдясно е същото, едро.
                    if (shownStatus != null && shownDays != null) DuePill(shownStatus, shownDays, Modifier.padding(top = 4.dp))
                }
                if (shownStatus != null && shownDays != null) {
                    // Срокът наближава (≤ 3 дни) или е изтекъл — пясъчният часовник до числото.
                    hourglassFor(shownDays)?.let { glass ->
                        Spacer(Modifier.width(8.dp))
                        DueHourglass(glass, Modifier.padding(top = 4.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    DueDaysNumeral(shownDays, dueNumeralColor(shownStatus))
                }
            }
            // Шевът на срока — по един бод на ден от заемането до срока (без дата на заемане — няма).
            val borrowed = LoanDueCalculator.parse(loan.borrowedOn)
            if (shownStatus != null && shownDue != null && borrowed != null && !shownDue.isBefore(borrowed)) {
                DueStitchRow(borrowed, shownDue, today, dueColor(shownStatus), Modifier.padding(top = 12.dp))
            }
            // Двата края на шева: кога е взета и срокът (просрочен — в цвета за грешка).
            FlowRow(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    stringResource(R.string.loan_borrowed, Formatters.shortDate(context, loan.borrowedOn) ?: "—"),
                    style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(end = 12.dp).align(Alignment.CenterVertically),
                )
                val dueText = Formatters.shortDate(context, loan.dueOn) ?: "—"
                if (renewed != null && flip != null) {
                    RenewedDueLine(flip, oldText = Formatters.shortDate(context, renewed.oldDue) ?: "—", newText = dueText)
                } else {
                    Text(
                        if (overdue) stringResource(R.string.loan_due_overdue, dueText) else stringResource(R.string.loan_due, dueText),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (overdue) cs.error else cs.onSurface,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                }
            }
            // Срокът е в почивен ден — под датите, на цялата ширина. Не и докато листът още показва
            // стария срок (бележката е за новия).
            if (closedNote != null && !overdue && (renewed == null || flip?.turned != false)) {
                ClosedDueLine(closedNote, Modifier.padding(top = 8.dp))
            }
            if (stale) Text(stringResource(R.string.loan_stale_note), style = MaterialTheme.typography.labelMedium, color = cs.error, modifier = Modifier.padding(top = 6.dp))
            RenewState(loan)
            // Удължаването, срокът в календара и колко пъти е удължавана — на един ред (при едър шрифт — един под друг).
            FlowRow(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                RenewAction(loan, serverRenews = serverRenews, stale = stale, renewing = renewing, queued = queued, onRenew = onRenew, textModifier = Modifier.align(Alignment.CenterVertically))
                // Срокът в календара на телефона — само за срок, който предстои и е от пресни данни.
                if (onCalendar != null && due != null && !overdue && !stale) {
                    // Надписът е къс, за да стои до „Удължи срока“; екранният четец казва цялото.
                    val label = stringResource(R.string.loan_calendar)
                    TextButton(
                        onClick = { onCalendar(due) },
                        contentPadding = PaddingValues(start = 12.dp, end = 16.dp),
                        modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = label },
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.loan_calendar_short), Modifier.clearAndSetSemantics { })
                    }
                }
                if (loan.renewals > 0) {
                    Text(
                        pluralStringResource(R.plurals.loan_renewed_times, loan.renewals, loan.renewals),
                        style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically).padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
}

/** Колко силен е червеникавият фон на просрочената карта (текстът върху него остава с контраст). */
private const val OVERDUE_TINT = 0.45f

/**
 * Бутонът „Удължи срока“ (тонален, с индикатор, докато заявката тече) или — ако тази книга
 * не може да се удължи онлайн — обяснение защо. Чакащо/отказано удължаване вече е
 * показано от [RenewState]; при остарели данни бутон няма (може вече да е върната).
 */
@Composable
private fun RenewAction(loan: Loan, serverRenews: Boolean, stale: Boolean, renewing: Boolean, queued: Boolean, onRenew: () -> Unit, textModifier: Modifier) {
    when {
        loan.renewPending || stale -> Unit
        serverRenews && loan.canRenew -> {
            val busy = stringResource(R.string.loan_renewing)
            FilledTonalButton(
                onClick = onRenew,
                enabled = !renewing && !queued,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                contentPadding = PaddingValues(start = 16.dp, end = 20.dp),
                modifier = Modifier.heightIn(min = 48.dp).semantics { if (renewing) stateDescription = busy },
            ) {
                if (renewing) {
                    // Индикаторът на приложението; за екранните четци „изпраща се“ е в stateDescription на бутона.
                    ChLoadingIndicator(Modifier.size(20.dp), contentDescription = null)
                } else {
                    Icon(Icons.Outlined.Update, contentDescription = null, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.loan_renew))
            }
        }
        // Отказът от библиотеката вече казва причината — не я повтаряме.
        loan.renewResult?.isRejected == true -> Unit
        else -> Text(
            stringResource(R.string.loan_cannot_renew),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = textModifier.padding(vertical = 4.dp),
        )
    }
}

/** Чакащо удължаване или последният отговор на библиотеката (до 7 дни). */
@Composable
private fun RenewState(loan: Loan) {
    val result = loan.renewResult
    when {
        loan.renewPending -> Surface(
            shape = RoundedCornerShape(50),
            color = Color.Transparent,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier.padding(top = 6.dp),
        ) {
            Text(
                stringResource(R.string.loan_renew_pending),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        result?.status == "rejected" -> Text(
            result.reason?.takeIf { it.isNotBlank() }?.let { stringResource(R.string.loan_renew_rejected, it) }
                ?: stringResource(R.string.loan_renew_rejected_noreason),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(top = 6.dp),
        )
        result?.status == "done" -> Text(
            stringResource(R.string.loan_renew_done),
            style = MaterialTheme.typography.labelMedium,
            color = LocalExtendedColors.current.ok,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

/** [onJoin] — „Стани член“ (за гост и за читател без членство; картата на члена не се променя). */
@Composable
fun MembershipScreen(onBack: () -> Unit, onLogin: () -> Unit, onJoin: (() -> Unit)? = null) {
    // QR кодът на членството е като картата — не в „Скорошни“ и в снимки на екрана.
    SecureScreen()
    val vm = appViewModel(key = "membership") { MembershipViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    val today = LocalAppContainer.current.clock.today()
    val context = androidx.compose.ui.platform.LocalContext.current
    val guest = rememberIsGuest()

    Scaffold(topBar = { BackTopBar(stringResource(R.string.my_membership), onBack) }) { padding ->
        LeafRefreshBox(state.refreshing, onRefresh = { vm.refresh() }, modifier = Modifier.padding(padding).fillMaxSize()) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                DemoBanner(vm.isDemo)
                val err = state.error
                if (state.data == null && err != null && (err == AppError.Unauthorized || err is AppError.NotAvailable)) {
                    NeedsLogin(err, onLogin, guest = GuestMembership.takeIf { guest })
                    // Гост или данните за членство не идват онлайн: може още да не е член — заявлението.
                    if (onJoin != null && (guest || err is AppError.NotAvailable)) {
                        JoinInvite(onJoin, Modifier.padding(horizontal = ScreenGutter, vertical = 16.dp).widthIn(max = 640.dp))
                    }
                    return@Column
                }
                // Влязъл читател без членство (сървърът няма запис за него) — също поканата.
                if (state.data == null && err == AppError.NotFound && onJoin != null) {
                    JoinInvite(onJoin, Modifier.padding(horizontal = ScreenGutter, vertical = 16.dp).widthIn(max = 640.dp))
                    return@Column
                }
                SyncBanner(state.fromCache, state.syncedAt, state.refreshError)
                StateContent(
                    state = state, onRetry = { vm.refresh() }, isEmpty = { false },
                    skeleton = { SkeletonList(rows = 3, withImage = false) }, empty = {},
                    errorSubject = stringResource(R.string.subject_membership),
                ) { m ->
                    Column(Modifier.padding(20.dp).widthIn(max = 640.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(m.holderName, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
                        // Статусът се изчислява и от реалната дата на валидност.
                        MembershipPill(MembershipEvaluator.effectiveStatus(m, today))
                        Spacer(Modifier.height(8.dp))
                        InfoRow(stringResource(R.string.membership_number), m.memberNumber)
                        InfoRow(stringResource(R.string.membership_since), Formatters.date(context, m.since))
                        InfoRow(stringResource(R.string.membership_valid_until), Formatters.date(context, m.validUntil))
                        m.barcodePayload?.let {
                            Spacer(Modifier.height(12.dp))
                            QrCodeView(it, stringResource(R.string.card_qr_desc), Modifier.size(180.dp).align(Alignment.CenterHorizontally))
                        }
                        if (state.fromCache) Text(stringResource(R.string.loan_stale_note), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                        else SyncStamp(state.syncedAt)
                        // „Как се подновява“ от „Моето“ води тук — отговорът и връзката с библиотеката.
                        LibraryRenewNote(Modifier.padding(top = 12.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(onBack: () -> Unit) {
    // Име, читателски номер, имейл — не в „Скорошни“ и в снимки на екрана.
    SecureScreen()
    val vm = accountViewModel()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val caps by vm.capabilities.collectAsStateWithLifecycle()
    val deletion by vm.deletion.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }
    val today = LocalAppContainer.current.clock.today()

    Scaffold(topBar = { BackTopBar(stringResource(R.string.my_profile), onBack) }) { padding ->
        StateContent(
            state = profile, onRetry = { vm.loadProfile() }, isEmpty = { false },
            skeleton = { SkeletonList(rows = 3, withImage = false) }, empty = {},
            modifier = Modifier.padding(padding),
        ) { p ->
            Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp).widthIn(max = 640.dp)) {
                DemoBanner(vm.isDemo)
                if (p.photoUrl != null) {
                    RemoteImage(p.photoUrl, stringResource(R.string.profile_photo), Modifier.size(96.dp).clip(RoundedCornerShape(50)))
                    Spacer(Modifier.height(12.dp))
                }
                Text(p.fullName.ifBlank { stringResource(R.string.my_profile) }, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(8.dp))
                InfoRow(stringResource(R.string.profile_reader_number), p.cardNumber)
                InfoRow(stringResource(R.string.profile_category), p.category)
                InfoRow(stringResource(R.string.profile_email), p.email)
                InfoRow(stringResource(R.string.profile_registered), Formatters.date(context, p.registeredOn))
                p.membership?.let { MembershipPill(MembershipEvaluator.effectiveStatus(it, today), Modifier.padding(vertical = 8.dp)) }
                SyncStamp(profile.syncedAt)
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.profile_edit_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                if (caps?.accountDeletion == true) {
                    OutlinedButton(onClick = { confirmDelete = true }) { Text(stringResource(R.string.profile_delete_request)) }
                } else {
                    // Сървърът не поддържа искане от приложението → публичната страница за изтриване.
                    OutlinedButton(onClick = { Intents.openUrl(context, Intents.ACCOUNT_DELETION_URL) }) {
                        Text(stringResource(R.string.account_delete_web))
                    }
                }
            }
        }
    }
    if (confirmDelete) {
        AppAlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.profile_delete_request)) },
            text = { Text(stringResource(R.string.profile_delete_text)) },
            confirmButton = { TextButton(onClick = { confirmDelete = false; vm.requestDeletion() }) { Text(stringResource(R.string.action_send)) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
    deletion?.let { r ->
        AppAlertDialog(
            onDismissRequest = { vm.deletion.value = null },
            confirmButton = { TextButton(onClick = { vm.deletion.value = null }) { Text(stringResource(R.string.action_ok)) } },
            text = { Text(if (r is Outcome.Success) stringResource(R.string.profile_delete_sent) else errorMessage((r as Outcome.Failure).error)) },
        )
    }
}

/**
 * „Нов лист“: заемане, удължено в този екран — [oldDue] и [newDue] са сроковете от сървъра;
 * [played] — листът вече е обърнат (състоянието е във ViewModel-а, както печатът „Върната“:
 * не се повтаря при рекомпозиция, завъртане и превъртане на списъка).
 */
data class DueLeaf(val oldDue: String?, val newDue: String, val played: Boolean = false)

/** Колко трае обръщането на листа (и колко чака, преди да започне — снекбарът и печатът вървят заедно с него). */
internal object DueLeafTiming {
    const val DELAY_MS = AppMotion.ShortMs.toLong()
    const val FLIP_MS = AppMotion.LongMs + AppMotion.QuickMs
    const val FADE_MS = AppMotion.MediumMs

    /** Средата на обръщането: тук листът е „откъснат“ и чипът с дните минава на новия срок. */
    const val TURNED_AT = 0.5f
}

/**
 * Обръщането на листа (0..1) — едно за листа и чипа с дните под него. Веднъж ([DueLeaf.played]);
 * при намалено движение — преливане, а чипът е на новия срок веднага.
 */
@Stable
internal class LeafFlip(val progress: Animatable<Float, AnimationVector1D>, val reduced: Boolean) {
    /** Старата дата вече е обърната (или няма анимация) — чипът показва новия срок. */
    val turned: Boolean by derivedStateOf { reduced || progress.value >= DueLeafTiming.TURNED_AT }
}

@Composable
private fun rememberLeafFlip(leaf: DueLeaf, onPlayed: () -> Unit): LeafFlip {
    val reduced = rememberReducedMotion()
    val flip = remember { LeafFlip(Animatable(if (leaf.played) 1f else 0f), reduced) }
    val played by rememberUpdatedState(onPlayed)
    LaunchedEffect(Unit) {
        val p = flip.progress
        if (p.value < 1f) {
            if (reduced) {
                p.animateTo(1f, tween(DueLeafTiming.FADE_MS))
            } else {
                delay(DueLeafTiming.DELAY_MS)
                p.animateTo(1f, tween(DueLeafTiming.FLIP_MS, easing = FastOutSlowInEasing))
            }
        }
        played()
    }
    return flip
}

/**
 * Срокът след удължаване — като откъснат лист от стенния календар ([LeafHalfShape] и хартията на
 * листа на събитието): старата дата се обръща нагоре около горния си ръб и открива новата отдолу.
 * Веднъж ([DueLeaf.played]); при намалено движение — само преливане. Снекбарът остава — той
 * съобщава срока и на екранния четец; редът се чете като „Нов срок: … (беше …)“.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RenewedDueLine(leafFlip: LeafFlip, oldText: String, newText: String) {
    val reduced = leafFlip.reduced
    val flip = leafFlip.progress
    // Старият лист излиза от композицията веднага щом е обърнат — в покой е само новият.
    val turning by remember { derivedStateOf { flip.value < 1f } }
    val description = stringResource(R.string.renew_leaf_cd, newText, oldText)
    // При много едър шрифт листът минава на нов ред под „Връщане:“.
    FlowRow(
        Modifier.padding(top = 2.dp).clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            stringResource(R.string.loan_due, "").trim(), style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.align(Alignment.CenterVertically),
        )
        Box(Modifier.align(Alignment.CenterVertically)) {
            DueLeafChip(newText, Modifier.graphicsLayer { if (reduced) alpha = flip.value })
            if (turning) {
                DueLeafChip(
                    oldText,
                    Modifier.graphicsLayer {
                        val t = flip.value
                        if (reduced) {
                            alpha = 1f - t
                        } else {
                            // Листът се обръща нагоре и назад около горния си ръб, накрая — избледнява.
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            cameraDistance = 10f * density
                            rotationX = 110f * t
                            alpha = (1f - (t - 0.6f) / 0.4f).coerceIn(0f, 1f)
                        }
                    },
                )
            }
        }
    }
}

/** Малкият лист с дата: бордо горен ръб (в „Нощ“ — виолетов), хартия, „прегризани“ долни ъгли и перфорация отдолу. */
@Composable
private fun DueLeafChip(text: String, modifier: Modifier = Modifier) {
    val dark = LocalExtendedColors.current.isDark
    val paper = if (dark) MaterialTheme.colorScheme.surfaceContainerHigh else LeafPaper
    val ink = if (dark) MaterialTheme.colorScheme.onSurface else Brand.Ink
    val shape = remember { LeafHalfShape(top = true, corner = 6.dp, notch = 3.dp) }
    Column(
        modifier.width(IntrinsicSize.Max).shadow(2.dp, shape).background(paper)
            .drawBehind {
                // Перфорацията по долния ръб — тичащ бод.
                drawRunningStitch(ink.copy(alpha = 0.3f), 4.dp.toPx(), size.width - 4.dp.toPx(), size.height - 1.dp.toPx())
            },
    ) {
        // Горният ръб — като заглавката на листа на събитие (бордо; в „Нощ“ — виолетово).
        Box(Modifier.fillMaxWidth().height(4.dp).background(paletteLeafTones(LocalThemeStyle.current.palette, dark).field))
        Text(
            text, style = MaterialTheme.typography.titleSmall, color = ink, maxLines = 1,
            modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 5.dp),
        )
    }
}

/**
 * Хоризонтален тичащ бод ([StitchSpec.Running]) от [start] до [end] на височина [y] — същите черти
 * и празнини като пунктирния му ефект, но като отделни заоблени правоъгълници (без алокации).
 */
private fun DrawScope.drawRunningStitch(color: Color, start: Float, end: Float, y: Float) {
    val spec = StitchSpec.Running
    val w = spec.widthDp * density
    val dash = spec.dashDp * density
    val period = (spec.dashDp + spec.gapDp) * density
    val corner = CornerRadius(w / 2f)
    var x = start
    while (x < end) {
        val len = minOf(dash, end - x)
        if (len >= w) drawRoundRect(color, Offset(x, y - w / 2f), Size(len, w), corner)
        x += period
    }
}
