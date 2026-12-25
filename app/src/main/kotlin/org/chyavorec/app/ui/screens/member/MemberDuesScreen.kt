package org.chyavorec.app.ui.screens.member

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.ChLoadingIndicator
import org.chyavorec.app.ui.components.InfoRow
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.components.PageEndMark
import org.chyavorec.app.ui.components.ReadingMaxWidth
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.components.SecureScreen
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Formatters
import org.chyavorec.app.util.Intents
import org.chyavorec.data.members.DuesPayment
import org.chyavorec.data.members.MemberDues
import java.util.Locale
import kotlin.math.roundToInt

/**
 * „Членски внос“: за текущата година (сума, срок 31.12, статус), неплатените минали години,
 * вносът по години като печати и „Как да платя“ (IBAN, получател, банка и основание — с копиране).
 * Без връзка — запазеното. Без вход — обратно към картата (там е входът).
 */
@Composable
fun MemberDuesScreen(onBack: () -> Unit, onSignIn: () -> Unit) {
    SecureScreen()
    val vm = memberCardViewModel(key = "member-dues", withCard = false)
    val ui by vm.ui.collectAsStateWithLifecycle()
    // Сесията е приключила (или изход) — входът е на екрана на картата.
    LaunchedEffect(ui.phase) { if (ui.phase == MemberPhase.SIGNED_OUT) onSignIn() }
    Scaffold(topBar = { BackTopBar(stringResource(R.string.member_dues_title), onBack) }) { padding ->
        val inner = Modifier.padding(padding).consumeWindowInsets(padding)
        val dues = ui.dues
        if (dues == null) {
            Column(inner.fillMaxSize().padding(ScreenGutter), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                MemberNotice(ui, vm::refresh)
                if (ui.phase == MemberPhase.LOADING || ui.refreshing) {
                    Box(Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) { ChLoadingIndicator() }
                }
            }
        } else {
            MemberDuesBody(ui, dues, onRetry = vm::refresh, modifier = inner)
        }
    }
}

/**
 * Вносът: текущата година, печатите по години (платени, текущата и неплатените минали) и „Как да
 * платя“. Докосване на неплатен печат превърта до данните за плащане.
 */
@Composable
internal fun MemberDuesBody(ui: MemberUi, dues: MemberDues, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val reduced = rememberReducedMotion()
    // Къде започва „Как да платя“ в превъртаното съдържание (за печата на неплатена година).
    var payTop by remember { mutableIntStateOf(0) }
    val showPayment: () -> Unit = {
        scope.launch { if (reduced) scroll.scrollTo(payTop) else scroll.animateScrollTo(payTop) }
    }
    Column(modifier.fillMaxSize().verticalScroll(scroll), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            Modifier.widthIn(max = ReadingMaxWidth).fillMaxWidth().padding(horizontal = ScreenGutter, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MemberNotice(ui, onRetry)
            AppCard(Modifier.fillMaxWidth(), accent = !dues.currentYearPaid) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        stringResource(R.string.member_dues_year_title, dues.year), style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    DuesStatusPill(if (dues.currentYearPaid) "paid" else dues.status, Modifier.padding(vertical = 4.dp))
                    InfoRow(stringResource(R.string.member_dues_amount), formatAmount(dues.amount, dues.currency, Formatters.isBulgarian(context)))
                    InfoRow(stringResource(R.string.member_dues_deadline_label), Formatters.date(context, dues.deadline) ?: dues.deadline)
                    if (dues.overdueYears.isNotEmpty()) {
                        Text(
                            stringResource(R.string.member_dues_overdue_years, dues.overdueYears.sorted().joinToString(", ")),
                            style = MaterialTheme.typography.bodyMedium, color = LocalExtendedColors.current.bad,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }

            // Печатите по години — платените „ударени“, текущата чака, неплатените минали в червено.
            SectionLabel(stringResource(R.string.member_dues_history), Modifier.padding(top = 8.dp).semantics { heading() })
            AppCard(Modifier.fillMaxWidth()) {
                DuesStampsGrid(dues, onPay = showPayment, modifier = Modifier.fillMaxWidth().padding(12.dp))
            }

            SectionLabel(
                stringResource(R.string.member_dues_how),
                Modifier.padding(top = 8.dp).onGloballyPositioned { payTop = it.positionInParent().y.roundToInt() }.semantics { heading() },
            )
            PaymentCard(dues.payment)
            PageEndMark()
        }
    }
}

/** „Как да платя“: банковите данни с бутон за копиране; без IBAN — на място в читалището. */
@Composable
private fun PaymentCard(payment: DuesPayment) {
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            val iban = payment.iban
            if (iban.isNullOrBlank()) {
                InlineNotice(Icons.Outlined.Info, stringResource(R.string.member_dues_no_payment))
                return@Column
            }
            Text(
                stringResource(R.string.member_dues_how_intro), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp),
            )
            CopyRow(stringResource(R.string.member_dues_iban), iban.chunked(4).joinToString(" "), copyValue = iban)
            payment.holder?.takeIf { it.isNotBlank() }?.let { CopyRow(stringResource(R.string.member_dues_holder), it) }
            payment.bank?.takeIf { it.isNotBlank() }?.let { InfoRow(stringResource(R.string.member_dues_bank), it) }
            payment.reason.takeIf { it.isNotBlank() }?.let { CopyRow(stringResource(R.string.member_dues_reason), it) }
        }
    }
}

/** Ред „етикет — стойност“ с бутон „Копирай“ (TalkBack: „Копирай: IBAN“). */
@Composable
private fun CopyRow(label: String, value: String, copyValue: String = value) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
        AppIconButton(
            Icons.Outlined.ContentCopy, stringResource(R.string.member_copy, label),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                Intents.copy(context, label, copyValue)
            },
        )
    }
}

/** „10 €“, „12,50 €“ (български) / „€10“, „€12.50“ (английски); друга валута — с кода ѝ. */
internal fun formatAmount(amount: Double, currency: String, bulgarian: Boolean): String {
    val whole = amount % 1.0 == 0.0
    val number = if (whole) String.format(Locale.ROOT, "%d", amount.toLong()) else String.format(Locale.ROOT, "%.2f", amount)
    val local = if (bulgarian) number.replace('.', ',') else number
    val euro = currency.equals("EUR", ignoreCase = true)
    return when {
        euro && bulgarian -> "$local\u00A0€"
        euro -> "€$local"
        else -> "$local\u00A0${currency.uppercase(Locale.ROOT)}"
    }
}
