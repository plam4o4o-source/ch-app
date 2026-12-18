package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.LimitFontScale
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.StitchSpec
import org.chyavorec.app.ui.components.dueColor
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.domain.model.DueStitches
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.DuePill
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.util.Formatters
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.DueStatus
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.LoanReminderPlan
import org.chyavorec.domain.model.OpeningHours
import org.chyavorec.domain.model.LoanSummary
import org.chyavorec.app.notifications.LoanReminderWorker
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.rememberLibraryHours
import org.chyavorec.app.ui.theme.LocalExtendedColors
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate

/**
 * Кешираните заемания на влезлия читател — САМО от шифрования кеш, без мрежа
 * (за „Начало“ и плочката „Моите книги“). Чете се наново при вход/изход и при
 * всяко връщане към екрана (напр. след „Моите книги“ или фоновото опресняване).
 * `null` — не е влязъл или още няма кеширани заемания.
 */
class LoanSummaryViewModel(private val c: AppContainer) : ViewModel() {
    private val _loans = MutableStateFlow<List<Loan>?>(null)
    val loans: StateFlow<List<Loan>?> = _loans.asStateFlow()

    init {
        viewModelScope.launch {
            if (c.authRepository.state.value is AuthState.Unknown) c.authRepository.restore()
            c.authRepository.state.collect { reload() }
        }
    }

    fun reload() {
        viewModelScope.launch {
            val signedIn = c.authRepository.state.value is AuthState.SignedIn
            _loans.value = if (signedIn) runCatching { c.libraryRepository.cachedLoans()?.data }.getOrNull() else null
        }
    }
}

/** Кешираните заемания на влезлия читател (`null` — няма вход/кеш). */
@Composable
fun rememberCachedLoans(): List<Loan>? {
    val vm = appViewModel(key = "loan-summary") { LoanSummaryViewModel(it) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.reload() }
    val loans by vm.loans.collectAsStateWithLifecycle()
    return loans
}

/** Обобщението за днес (`null` — няма вход или заети книги: картата не се показва). */
@Composable
fun rememberLoanSummary(): LoanSummary? {
    val loans = rememberCachedLoans()
    val today = rememberToday()
    return remember(loans, today) { LoanSummary.of(loans, today) }
}

/**
 * Кратко описание за плочката „Моите книги“: следващият срок или колко книги са
 * просрочени. `null` — няма данни (тогава плочката показва общото описание).
 */
@Composable
fun loanSummaryLine(summary: LoanSummary?, loans: List<Loan>?): String? {
    val context = LocalContext.current
    return when (summary) {
        is LoanSummary.Overdue -> pluralStringResource(R.plurals.home_loans_overdue, summary.count, summary.count)
        is LoanSummary.NextDue -> stringResource(R.string.my_books_next_due, Formatters.dayMonth(context, summary.dueOn))
        is LoanSummary.NoDueDate -> pluralStringResource(R.plurals.home_loans_total, summary.total, summary.total)
        null -> if (loans != null && loans.isEmpty()) stringResource(R.string.loans_empty) else null
    }
}

/**
 * Срок в почивен ден на библиотеката: „В събота библиотеката не работи — върни книгата до петък
 * 12:00“ (същият ред като в напомнянето, [LoanReminderWorker.closedDueNote]); последният работен
 * ден е днес — „… до днес 12:00“. [hours] — работното време на БИБЛИОТЕКАТА (не на читалището).
 * `null` — денят е работен, срокът е минал или работното време още се чете. Опреснява се в полунощ и при затварянето в последния работен ден.
 */
@Composable
fun rememberClosedDueNote(dueOn: LocalDate?, hours: OpeningHours? = rememberLibraryHours()): String? {
    val c = LocalAppContainer.current
    val today = rememberToday()
    val context = LocalContext.current
    var now by remember(today) { mutableStateOf(c.clock.now()) }
    val closed = remember(dueOn, hours, now) { dueOn?.let { LoanReminderPlan.closedDueAhead(it, now, hours) } }
    LaunchedEffect(closed) {
        val by = closed?.returnBy ?: return@LaunchedEffect
        val at = by.atZone(LoanReminderPlan.ZONE).toInstant()
        delay(Duration.between(c.clock.now(), at).toMillis().coerceAtLeast(0L) + 1_000L)
        now = c.clock.now()
    }
    return remember(closed, context) { closed?.let { LoanReminderWorker.closedDueNote(context, it) } }
}

/**
 * Редът „библиотеката не работи в деня на срока“ под срока — на картата в „Моите книги“ и на
 * „Начало“: малка иконка и текст в цвета на предупреждението.
 */
@Composable
internal fun ClosedDueLine(note: String, modifier: Modifier = Modifier, color: Color = LocalExtendedColors.current.warn) {
    Row(modifier, verticalAlignment = Alignment.Top) {
        Icon(Icons.Outlined.EventBusy, contentDescription = null, tint = color, modifier = Modifier.padding(top = 1.dp).size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(note, style = MaterialTheme.typography.bodyMedium, color = color)
    }
}

/**
 * Картата „Следващ срок / Просрочено“ на „Начало“: една книга и срокът ѝ или броят
 * просрочени; вдясно — същото голямо число като на картата в „Моите книги“ ([DueDaysNumeral]).
 * Цялата карта е бутон към „Моите книги“. [closedNote] — срокът е в почивен ден
 * ([rememberClosedDueNote]).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoanDueCard(
    summary: LoanSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    closedNote: String? = rememberClosedDueNote((summary as? LoanSummary.NextDue)?.dueOn),
) {
    val context = LocalContext.current
    val overdue = summary is LoanSummary.Overdue
    val container = if (overdue) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    val onContainer = if (overdue) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
    // Върху errorContainer етикетът и знакът са в onErrorContainer: „error“ в тъмната тема е твърде блед там.
    val accent = if (overdue) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary
    val shape = MaterialTheme.shapes.medium
    val openLabel = stringResource(R.string.home_loans_open)
    Surface(
        color = container,
        contentColor = onContainer,
        shape = shape,
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp).clip(shape)
            .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onClick)
            // Етикет, текст и срок се четат като едно цяло.
            .semantics(mergeDescendants = true) {},
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (overdue) Icons.Outlined.ErrorOutline else Icons.Outlined.CollectionsBookmark,
                contentDescription = null, tint = accent,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    stringResource(if (overdue) R.string.home_loans_label_overdue else R.string.home_loans_label_next),
                    style = MaterialTheme.typography.labelMedium, color = accent,
                )
                when (summary) {
                    is LoanSummary.Overdue -> {
                        Text(
                            pluralStringResource(R.plurals.home_loans_overdue, summary.count, summary.count),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        // При една книга — коя е и с колко дни; при няколко — само броят (подробно в „Моите книги“).
                        if (summary.count == 1) {
                            Text(summary.first.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            // Върху червения фон на картата — в цвета на текста ѝ (BadDark там е под 4.5:1).
                            DuePill(DueStatus.OVERDUE, -summary.daysOverdue, Modifier.padding(top = 4.dp), color = accent)
                        }
                    }
                    is LoanSummary.NextDue -> {
                        Text(
                            stringResource(R.string.home_loans_return_by, Formatters.dayMonth(context, summary.dueOn), summary.loan.title),
                            style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis,
                        )
                        // При едър шрифт „N заети книги“ минава под чипа (не се свива буква по буква).
                        FlowRow(
                            Modifier.padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            DuePill(summary.status, summary.daysLeft, Modifier.align(Alignment.CenterVertically))
                            if (summary.total > 1) {
                                Text(
                                    pluralStringResource(R.plurals.home_loans_total, summary.total, summary.total),
                                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.align(Alignment.CenterVertically),
                                )
                            }
                        }
                        closedNote?.let { ClosedDueLine(it, Modifier.padding(top = 4.dp)) }
                    }
                    is LoanSummary.NoDueDate -> Text(
                        pluralStringResource(R.plurals.home_loans_total, summary.total, summary.total),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
            // Голямото число — като на картата в „Моите книги“ (при няколко просрочени — само броят с думи).
            // При много едър шрифт — без него: мястото е за думите (чипът казва същото).
            val roomy = LocalDensity.current.fontScale < LARGE_FONT_NO_NUMERAL
            val days = if (!roomy) null else when (summary) {
                is LoanSummary.NextDue -> summary.daysLeft
                is LoanSummary.Overdue -> if (summary.count == 1) -summary.daysOverdue else null
                is LoanSummary.NoDueDate -> null
            }
            // Пясъчният часовник: срокът наближава (≤ 3 дни) или е изтекъл (и при няколко просрочени).
            val glass = if (!roomy) null else when (summary) {
                is LoanSummary.NextDue -> hourglassFor(summary.daysLeft)
                is LoanSummary.Overdue -> LottieSpec.HOURGLASS_OVERDUE
                is LoanSummary.NoDueDate -> null
            }
            if (glass != null) {
                Spacer(Modifier.width(8.dp))
                DueHourglass(glass)
            }
            if (days != null) {
                Spacer(Modifier.width(8.dp))
                DueDaysNumeral(days, if (summary is LoanSummary.NextDue) dueNumeralColor(summary.status) else accent)
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Голямото число вдясно на картата на заемането (и на „Начало“): колко дни остават — „4 / дни“;
 * просрочена — „+5 / дни“; в деня на срока — „днес“. Само повтаря чипа с думи до него — за
 * екранния четец го няма (чипът казва същото), а шрифтът му расте най-много до 1.3×.
 */
@Composable
internal fun DueDaysNumeral(daysLeft: Long, color: Color, modifier: Modifier = Modifier) {
    val days = kotlin.math.abs(daysLeft).toInt()
    val numeral = when {
        daysLeft < 0 -> stringResource(R.string.due_numeral_overdue, days)
        daysLeft == 0L -> stringResource(R.string.due_numeral_today)
        else -> days.toString()
    }
    val unit = if (daysLeft == 0L) null else pluralStringResource(R.plurals.due_numeral_days, days, days)
    LimitFontScale(1.3f) {
        Column(modifier.clearAndSetSemantics { }, horizontalAlignment = Alignment.End) {
            Text(
                numeral,
                style = if (daysLeft == 0L) DueNumeralTodayStyle else DueNumeralStyle,
                color = color, maxLines = 1,
            )
            if (unit != null) {
                Text(unit.uppercase(), style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1)
            }
        }
    }
}

/** От колко дни до срока нататък пясъкът в часовника тече ([DueHourglass]). */
internal const val HOURGLASS_DAYS = 3L

/**
 * Кой пясъчен часовник е до голямото число: просрочена — обръщащият се; до [HOURGLASS_DAYS] дни
 * (и в деня на срока) — с течащия пясък; иначе — никакъв.
 */
internal fun hourglassFor(daysLeft: Long?): LottieSpec? = when {
    daysLeft == null -> null
    daysLeft < 0 -> LottieSpec.HOURGLASS_OVERDUE
    daysLeft <= HOURGLASS_DAYS -> LottieSpec.HOURGLASS_RUNNING
    else -> null
}

/**
 * Пясъчният часовник до голямото число на срока: [spec] от [hourglassFor] (`null` — нищо). Изиграва
 * се веднъж при появата и застава в спокоен кадър; при намалено движение — само той. Декоративен —
 * чипът с думи до него казва същото.
 */
@Composable
internal fun DueHourglass(spec: LottieSpec?, modifier: Modifier = Modifier) {
    if (spec == null) return
    Box(modifier.size(HourglassWidth, HourglassHeight), contentAlignment = Alignment.Center) {
        // Обръщащият се е на квадратно платно (да не се реже по диагонала) — излиза извън мястото си, без да го мени.
        val overdue = spec == LottieSpec.HOURGLASS_OVERDUE
        AppLottie(spec, Modifier.requiredSize(if (overdue) HourglassFlipSize else HourglassWidth, if (overdue) HourglassFlipSize else HourglassHeight), play = spec)
    }
}

internal val HourglassWidth = 24.dp
internal val HourglassHeight = 32.dp
private val HourglassFlipSize = 36.dp

private val DueNumeralStyle = TextStyle(fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 40.sp, lineHeight = 40.sp)
private val DueNumeralTodayStyle = DueNumeralStyle.copy(fontSize = 28.sp, lineHeight = 32.sp)

/** Цветът на голямото число: просрочено — в цвета за грешка, иначе — както чипа ([dueColor]). */
@Composable
internal fun dueNumeralColor(status: DueStatus): Color =
    if (status == DueStatus.OVERDUE) MaterialTheme.colorScheme.error else dueColor(status)

/**
 * „Шевът на срока“: по един кръстат бод на ден от заемането ([borrowedOn]) до срока ([dueOn]),
 * изминалите — запълнени в [color], оставащите — бледи и по-тънки, върху тънък конец. Просрочена —
 * срокът е запълнен в златото на темата, а след отвесна черта на срока идват бодовете на
 * закъснението в цвета за грешка. Дълъг срок или тесен ред — бод е няколко дни ([DueStitches]).
 * Само рисунка (числото, чипът и датите казват същото с думи); без дата на заемане — нищо.
 */
@Composable
internal fun DueStitchRow(borrowedOn: LocalDate?, dueOn: LocalDate, today: LocalDate, color: Color, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val gold = LocalExtendedColors.current.gold
    BoxWithConstraints(modifier.fillMaxWidth().height(StitchRowHeight).clearAndSetSemantics { }) {
        val max = (maxWidth / StitchPitch).toInt()
        val stitches = remember(borrowedOn, dueOn, today, max) { DueStitches.of(borrowedOn, dueOn, today, max) } ?: return@BoxWithConstraints
        val pending = cs.outlineVariant
        val late = cs.error
        val filled = if (stitches.isOverdue) gold else color
        Canvas(Modifier.fillMaxSize()) {
            val count = stitches.total + stitches.overdue
            val step = size.width / count
            val r = minOf(3.6.dp.toPx(), step * 0.33f)
            val y = size.height / 2f
            // Конецът отдолу — тичащ бод през целия ред.
            drawLine(pending.copy(alpha = 0.6f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx(), pathEffect = StitchSpec.Running.pathEffect(density))
            for (i in 0 until count) {
                val x = step * i + step / 2f
                val done = i < stitches.done || i >= stitches.total
                val c = when {
                    i >= stitches.total -> late
                    i < stitches.done -> filled
                    else -> pending
                }
                val w = (if (done) 1.9f else 1.2f) * density
                drawLine(c, Offset(x - r, y - r), Offset(x + r, y + r), w, StrokeCap.Round)
                drawLine(c, Offset(x + r, y - r), Offset(x - r, y + r), w, StrokeCap.Round)
            }
            // Срокът — отвесна черта между последния бод на срока и първия на закъснението.
            if (stitches.isOverdue) {
                val x = step * stitches.total
                drawLine(late, Offset(x, 0f), Offset(x, size.height), 1.2.dp.toPx())
            }
        }
    }
}

/** От този мащаб на шрифта картата на „Начало“ е без голямото число. */
private const val LARGE_FONT_NO_NUMERAL = 1.5f

private val StitchRowHeight = 14.dp

/** Най-малкото разстояние между два бода — по-ситни не се четат (тогава бод е няколко дни). */
private val StitchPitch = 7.dp

