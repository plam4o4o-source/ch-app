package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.AppAlertDialog
import org.chyavorec.app.ui.components.ChLoadingIndicator
import org.chyavorec.app.ui.components.DuePill
import org.chyavorec.app.ui.components.HapticSignature
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.components.cardBorder
import org.chyavorec.app.ui.components.darkTopHighlight
import org.chyavorec.app.ui.components.errorMessage
import org.chyavorec.app.ui.components.rememberSuccessFeedback
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.ui.components.showAnimated
import org.chyavorec.app.ui.theme.FolkTokens
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.DueStatus
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.LoanDueCalculator
import org.chyavorec.domain.model.ReaderToday

/*
 * „Днес“ — първото под читателската карта в „Моето“: просрочените книги, наближаващият срок с
 * „Удължи“ направо от картата или спокойното „Всичко е наред“. Данните и удължаването са тези на
 * „Моите книги“ ([LoansViewModel]: кешът веднага, от мрежата — ако е по-стар от 3 минути); нов
 * мрежов път няма. Готовите запазени книги не се показват: сървърът не казва кога са готови.
 */

/** Заетите книги за „Днес“ — моделът на „Моите книги“, но без печата „Върната“ (той е там). */
@Composable
internal fun hubLoansViewModel(): LoansViewModel = appViewModel(key = "hub-loans") { LoansViewModel(it, celebrateStamps = false) }

/**
 * Картата „Днес“ с данните и удължаването от [vm]. Удължаването завършва както в „Моите книги“:
 * успех — вибрация „печат“, конфети и снекбар с анимацията (в [snackbar] на „Моето“), отказ —
 * диалог с причината. [onRenewed] — след успешно удължаване (напр. кешираните заемания на
 * „Моето“ се четат наново). Докато заеманията не са известни (или няма вход) — нищо.
 */
@Composable
internal fun MyTodaySection(
    vm: LoansViewModel,
    snackbar: SnackbarHostState,
    onOpenLoans: () -> Unit,
    modifier: Modifier = Modifier,
    onRenewed: () -> Unit = {},
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val serverRenews by vm.canRenew.collectAsStateWithLifecycle()
    val renewing by vm.renewing.collectAsStateWithLifecycle()
    val renew by vm.renewResult.collectAsStateWithLifecycle()
    val today = rememberToday()
    val reader = remember(state.data, today) { ReaderToday.of(state.data, today) }

    val success = rememberSuccessFeedback(HapticSignature.SEAL)
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(renew) {
        val r = renew as? Outcome.Success ?: return@LaunchedEffect
        vm.renewResult.value = null
        success()
        onRenewed()
        val msg = if (r.value.renewPending) resources.getString(R.string.renew_requested)
        else resources.getString(R.string.renew_ok, Formatters.shortDate(context, r.value.dueOn) ?: "—")
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showAnimated(
                msg, renewSnackbarAnimation(r.value.renewPending),
                duration = if (r.value.renewPending) SnackbarDuration.Long else SnackbarDuration.Short,
            )
        }
    }
    (renew as? Outcome.Failure)?.let { r ->
        AppAlertDialog(
            onDismissRequest = { vm.renewResult.value = null },
            confirmButton = { TextButton(onClick = { vm.renewResult.value = null }) { Text(stringResource(R.string.action_ok)) } },
            text = { Text(errorMessage(r.error)) },
        )
    }

    reader ?: return
    val target = ReaderToday.renewTarget(reader, serverRenews, stale = state.fromCache)
    TodayCard(
        reader,
        renewTarget = target,
        renewing = target != null && target.loanId in renewing,
        onRenew = vm::renew,
        onOpenLoans = onOpenLoans,
        modifier = modifier,
    )
}

/**
 * Самата карта „Днес“ (без модела — и за снимките): етикетът „Днес“, знак за състоянието
 * (отметка — всичко е наред; пясъчен часовник — наближава/просрочено), какво да се направи и
 * голямото число на дните вдясно; под тях — вълнистата лента на срока ([DueWave]); отдолу — „Удължи“ за спешната книга ([renewTarget]; `null` —
 * без бутон) и „Моите книги“. Тонът (ивица отляво и фон) е спокоен, предупредителен или червен —
 * но и думите казват същото. [closedNote] — срокът е в почивен ден на библиотеката.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TodayCard(
    today: ReaderToday,
    renewTarget: Loan?,
    renewing: Boolean,
    onRenew: (Loan) -> Unit,
    onOpenLoans: () -> Unit,
    modifier: Modifier = Modifier,
    closedNote: String? = rememberClosedDueNote((today as? ReaderToday.DueSoon)?.next?.dueOn),
) {
    val cs = MaterialTheme.colorScheme
    val ext = LocalExtendedColors.current
    val tone = when (today) {
        is ReaderToday.Overdue -> cs.error
        is ReaderToday.DueSoon -> ext.warn
        else -> ext.ok
    }
    val container = when (today) {
        is ReaderToday.Overdue -> cs.errorContainer.copy(alpha = OVERDUE_CONTAINER)
        is ReaderToday.DueSoon -> lerp(cs.surfaceContainerLow, ext.warn, DUE_SOON_TINT)
        else -> cs.surfaceContainerLow
    }
    val urgent = today is ReaderToday.Overdue || today is ReaderToday.DueSoon
    val shape = MaterialTheme.shapes.medium
    Surface(
        shape = shape,
        color = container,
        contentColor = cs.onSurface,
        border = if (urgent) BorderStroke(FolkTokens.BorderWidth, tone.copy(alpha = 0.4f)) else cardBorder(),
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp).darkTopHighlight(shape),
    ) {
        Column(
            Modifier
                .drawBehind { drawRect(tone, size = Size(StripeWidth.toPx(), size.height)) }
                .padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = if (today is ReaderToday.NoLoans) 16.dp else 8.dp),
        ) {
            SectionLabel(stringResource(R.string.my35_today_label))
            Spacer(Modifier.size(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TodaySign(today, tone)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(todayTitle(today), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    todayLine(today)?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    when (today) {
                        is ReaderToday.DueSoon -> DuePill(today.next.status, today.next.daysLeft, Modifier.padding(top = 4.dp))
                        // Върху червеникавия фон — в цвета на текста (BadDark там е бледо).
                        is ReaderToday.Overdue -> if (today.summary.count == 1) {
                            DuePill(DueStatus.OVERDUE, -today.summary.daysOverdue, Modifier.padding(top = 4.dp), color = cs.onErrorContainer)
                        }
                        else -> Unit
                    }
                }
                // Голямото число — както в „Моите книги“; при много едър шрифт — без него (чипът казва същото).
                val days = when (today) {
                    is ReaderToday.DueSoon -> today.next.daysLeft
                    is ReaderToday.Overdue -> if (today.summary.count == 1) -today.summary.daysOverdue else null
                    else -> null
                }
                if (days != null && LocalDensity.current.fontScale < LARGE_FONT_NO_NUMERAL) {
                    Spacer(Modifier.width(8.dp))
                    DueDaysNumeral(days, if (today is ReaderToday.DueSoon) dueNumeralColor(today.next.status) else cs.onErrorContainer)
                }
            }
            // Колко от срока е минал: спешната книга или (при спокойните) следващата за връщане. При няколко
            // просрочени няма един срок — казва го броят.
            waveLoan(today)?.let { loan ->
                val due = LoanDueCalculator.parse(loan.dueOn)
                if (due != null) DueWave(LoanDueCalculator.parse(loan.borrowedOn), due, rememberToday(), tone, Modifier.padding(top = 12.dp, end = 4.dp))
            }
            closedNote?.let { ClosedDueLine(it, Modifier.padding(top = 8.dp)) }
            if (today !is ReaderToday.NoLoans) {
                FlowRow(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    when {
                        renewTarget != null -> RenewNow(renewTarget, renewing, onRenew, Modifier.align(Alignment.CenterVertically))
                        // Заявено удължаване — същата рамчица като в „Моите книги“, вместо бутона.
                        today.urgent?.renewPending == true -> Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = Color.Transparent,
                            border = BorderStroke(FolkTokens.BorderWidth, cs.primary),
                            modifier = Modifier.align(Alignment.CenterVertically).padding(vertical = 8.dp),
                        ) {
                            Text(
                                stringResource(R.string.loan_renew_pending),
                                style = MaterialTheme.typography.labelMedium, color = cs.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    TextButton(onClick = onOpenLoans, modifier = Modifier.heightIn(min = 48.dp).align(Alignment.CenterVertically)) {
                        Text(stringResource(R.string.my_books))
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

/** Книгата, чийто срок рисува вълнистата лента ([DueWave]); `null` — няма една такава. */
private fun waveLoan(today: ReaderToday): Loan? = when (today) {
    ReaderToday.NoLoans -> null
    is ReaderToday.Calm -> today.next?.loan
    is ReaderToday.DueSoon -> today.next.loan
    is ReaderToday.Overdue -> today.summary.first.takeIf { today.summary.count == 1 }
}

/** Знакът вляво: отметка в кръг (спокойно) или пясъчният часовник (наближава/просрочено). */
@Composable
private fun TodaySign(today: ReaderToday, tone: Color) {
    Box(Modifier.size(SignSize), contentAlignment = Alignment.Center) {
        when (today) {
            is ReaderToday.DueSoon -> DueHourglass(hourglassFor(today.next.daysLeft))
            is ReaderToday.Overdue -> DueHourglass(hourglassFor(-today.summary.daysOverdue))
            else -> Box(
                Modifier.size(SignSize).background(tone.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.TaskAlt, contentDescription = null, tint = tone, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
private fun todayTitle(today: ReaderToday): String = when (today) {
    ReaderToday.NoLoans, is ReaderToday.Calm -> stringResource(R.string.my35_today_all_good)
    is ReaderToday.DueSoon ->
        if (today.next.daysLeft == 0L) stringResource(R.string.due_today) else stringResource(R.string.my35_today_due_soon)
    is ReaderToday.Overdue -> pluralStringResource(R.plurals.home_loans_overdue, today.summary.count, today.summary.count)
}

@Composable
private fun todayLine(today: ReaderToday): String? {
    val context = LocalContext.current
    return when (today) {
        ReaderToday.NoLoans -> stringResource(R.string.loans_empty)
        is ReaderToday.Calm -> today.next?.let { stringResource(R.string.my35_today_next_due, Formatters.dayMonth(context, it.dueOn), it.loan.title) }
            ?: pluralStringResource(R.plurals.home_loans_total, today.total, today.total)
        is ReaderToday.DueSoon -> stringResource(R.string.home_loans_return_by, Formatters.dayMonth(context, today.next.dueOn), today.next.loan.title)
        // При една — коя е; при няколко — най-отдавна просрочената (останалите са в „Моите книги“).
        is ReaderToday.Overdue ->
            if (today.summary.count == 1) today.summary.first.title
            else stringResource(R.string.my35_today_overdue_oldest, today.summary.first.title)
    }
}

/** „Удължи“ за спешната книга — тоналният бутон от „Моите книги“; докато заявката тече — с индикатора. */
@Composable
private fun RenewNow(loan: Loan, renewing: Boolean, onRenew: (Loan) -> Unit, modifier: Modifier = Modifier) {
    val busy = stringResource(R.string.loan_renewing)
    val label = stringResource(R.string.my35_renew_cd, loan.title)
    FilledTonalButton(
        onClick = { onRenew(loan) },
        enabled = !renewing,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        contentPadding = PaddingValues(start = 16.dp, end = 20.dp),
        modifier = modifier.heightIn(min = 48.dp).semantics {
            contentDescription = label
            if (renewing) stateDescription = busy
        },
    ) {
        if (renewing) {
            ChLoadingIndicator(Modifier.size(20.dp), contentDescription = null)
        } else {
            Icon(Icons.Outlined.Update, contentDescription = null, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.my35_renew_short))
    }
}

/** Ивицата отляво в тона на състоянието. */
private val StripeWidth = 4.dp

/** Мястото на знака (кръгът с отметката и пясъчният часовник са в една колона). */
private val SignSize = 40.dp

/** Колко силно е червеникавото на просрочената карта (текстът върху него остава с контраст). */
private const val OVERDUE_CONTAINER = 0.45f

/** Колко предупредителен тон има фонът при наближаващ срок. */
private const val DUE_SOON_TINT = 0.08f

/** От този мащаб на шрифта картата е без голямото число (както на „Начало“). */
private const val LARGE_FONT_NO_NUMERAL = 1.5f
