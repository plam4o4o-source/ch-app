package org.chyavorec.app.ui.screens.member

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.StitchSpec
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.FolkTokens
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.BulgarianDates
import org.chyavorec.data.members.MemberDues
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** Печатът за една година: платена, текущата (още не е платена, в срок) или минала неплатена. */
internal enum class StampKind { PAID, DUE, OVERDUE }

internal data class DuesStamp(val year: Int, val kind: StampKind, val amount: Double? = null, val paidOn: String? = null)

/**
 * Годините на вноса като печати, от най-старата към текущата: платените — от `years`; текущата
 * ([MemberDues.year]) — платена или „чака“; минала неплатена (или в `overdueYears`) — просрочена.
 * Текущата година е винаги сред печатите, дори мостът да не я е изпратил в `years`.
 */
internal fun duesStamps(dues: MemberDues): List<DuesStamp> {
    val byYear = LinkedHashMap<Int, DuesStamp>()
    for (y in dues.years) {
        val kind = when {
            y.status == "paid" -> StampKind.PAID
            y.year == dues.year -> if (dues.currentYearPaid) StampKind.PAID else StampKind.DUE
            y.year > dues.year -> StampKind.DUE
            else -> StampKind.OVERDUE
        }
        byYear[y.year] = DuesStamp(y.year, kind, y.amount, y.paidOn)
    }
    if (dues.year !in byYear) {
        byYear[dues.year] = DuesStamp(dues.year, if (dues.currentYearPaid) StampKind.PAID else StampKind.DUE, dues.amount)
    }
    for (year in dues.overdueYears) {
        val known = byYear[year]
        if (known?.kind != StampKind.PAID) byYear[year] = DuesStamp(year, StampKind.OVERDUE, known?.amount)
    }
    return byYear.values.sortedBy { it.year }
}

/** Най-новият платен печат — той се „удря“ при отваряне на екрана. */
internal fun newestPaidYear(stamps: List<DuesStamp>): Int? = stamps.lastOrNull { it.kind == StampKind.PAID }?.year

/** „31 декември“ / „31 December“ — срокът без годината (тя е на самия печат). */
internal fun deadlineDayMonth(context: Context, deadline: String?): String? {
    val d = deadline?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() } ?: return null
    return if (Formatters.isBulgarian(context)) {
        "${d.dayOfMonth} ${BulgarianDates.monthName(d.monthValue)}"
    } else {
        "${d.dayOfMonth} ${d.month.getDisplayName(TextStyle.FULL_STANDALONE, Locale.ENGLISH)}"
    }
}

/** Пълният текст на печата за TalkBack и за реда с подробностите (с датата на плащане и сумата). */
@Composable
internal fun stampDescription(stamp: DuesStamp, currency: String, deadline: String?): String {
    val context = LocalContext.current
    val main = when (stamp.kind) {
        StampKind.PAID -> {
            val on = Formatters.date(context, stamp.paidOn)
            if (on != null) stringResource(R.string.member_stamp_cd_paid_on, stamp.year, on) else stringResource(R.string.member_stamp_cd_paid, stamp.year)
        }
        StampKind.DUE -> stringResource(R.string.member_stamp_cd_due, stamp.year, Formatters.date(context, deadline) ?: deadline.orEmpty())
        StampKind.OVERDUE -> stringResource(R.string.member_stamp_cd_overdue, stamp.year)
    }
    val amount = stamp.amount?.let { formatAmount(it, currency, Formatters.isBulgarian(context)) }
    return listOfNotNull(main, amount).joinToString(" · ")
}

/**
 * Вносът по години като печати. Платен — плътен печат „Платено“; текущата неплатена година —
 * празен прекъснат кръг „до 31 декември“; минала неплатена — червен контур „Неплатено“.
 * Докосване: платен — показва датата на плащане отдолу; неплатен — [onPay] (данните за плащане).
 * Най-новият платен печат се „удря“ при отваряне ([press]; при намалено движение — без това).
 * TalkBack: всеки печат е един елемент с целия текст.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DuesStampsGrid(dues: MemberDues, onPay: () -> Unit, modifier: Modifier = Modifier, press: Boolean = true) {
    val context = LocalContext.current
    val stamps = remember(dues) { duesStamps(dues) }
    val reduced = rememberReducedMotion()
    val newest = remember(stamps) { newestPaidYear(stamps) }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    var pressed by rememberSaveable { mutableStateOf(false) }
    val animate = press && !reduced && !pressed && newest != null
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(animate) {
        if (!animate) return@LaunchedEffect
        delay(AppMotion.ShortMs.toLong())
        // Пружина с отскок: печатът пада, „притиска“ се леко под размера си и се отпуска.
        progress.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 420f))
        pressed = true
    }
    val due = deadlineDayMonth(context, dues.deadline)
    val captionScale = LocalDensity.current.fontScale.coerceIn(1f, MAX_STAMP_FONT_SCALE)
    val detailsLabel = stringResource(R.string.member_stamp_details)
    val payLabel = stringResource(R.string.member_stamp_how_to_pay)
    Column(modifier) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            stamps.forEach { stamp ->
                val description = stampDescription(stamp, dues.currency, dues.deadline)
                val paid = stamp.kind == StampKind.PAID
                Column(
                    Modifier
                        .clip(FolkTokens.SmallShape)
                        .clickable(onClickLabel = if (paid) detailsLabel else payLabel, role = Role.Button) {
                            if (paid) {
                                selected = if (selected == stamp.year) null else stamp.year
                            } else {
                                onPay()
                            }
                        }
                        .semantics { contentDescription = description }
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Прогресът се чете само при рисуване — без прекомпозиране на всеки кадър.
                    val pressMod = if (stamp.year == newest) {
                        Modifier.graphicsLayer {
                            val p = progress.value
                            val s = 1.9f - 0.9f * p
                            scaleX = s
                            scaleY = s
                            alpha = p.coerceIn(0f, 1f)
                        }
                    } else {
                        Modifier
                    }
                    DuesStampCircle(stamp, STAMP_SIZE, pressMod.clearAndSetSemantics { })
                    if (stamp.kind == StampKind.DUE && due != null) {
                        Text(
                            stringResource(R.string.member_stamp_due, due), style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                            modifier = Modifier.width(STAMP_SIZE * captionScale + 8.dp).padding(top = 4.dp).clearAndSetSemantics { },
                        )
                    }
                }
            }
        }
        val chosen = stamps.firstOrNull { it.year == selected && it.kind == StampKind.PAID }
        if (chosen != null) {
            Text(
                stampDescription(chosen, dues.currency, dues.deadline), style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

/** Последните [max] години като малки печати (без надписи и докосване) — в обобщението на картата. */
@Composable
internal fun DuesStampsStrip(dues: MemberDues, modifier: Modifier = Modifier, max: Int = 4) {
    val stamps = remember(dues) { duesStamps(dues).takeLast(max) }
    val descriptions = stamps.map { stampDescription(it, dues.currency, dues.deadline) }
    Row(
        modifier.semantics { contentDescription = descriptions.joinToString(". ") },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        stamps.forEach { DuesStampCircle(it, STAMP_SIZE_SMALL, Modifier.clearAndSetSemantics { }, small = true) }
    }
}

/**
 * Самият печат: кръг с вътрешен пръстен, годината и (при големия) думата. Леко наклонен — като
 * ударен на ръка; размерът расте с едрия шрифт (до 1.3×), а шрифтът вътре е ограничен със същото,
 * за да не излиза от кръга.
 */
@Composable
internal fun DuesStampCircle(stamp: DuesStamp, size: Dp, modifier: Modifier = Modifier, small: Boolean = false) {
    val ext = LocalExtendedColors.current
    val cs = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val scale = density.fontScale.coerceIn(1f, MAX_STAMP_FONT_SCALE)
    val side = size * scale
    val tilt = remember(stamp.year) { ((stamp.year * 37) % 9 - 4).toFloat() }
    val ink = when (stamp.kind) {
        StampKind.PAID -> ext.ok
        StampKind.DUE -> cs.outline
        StampKind.OVERDUE -> ext.bad
    }
    val text = when (stamp.kind) {
        StampKind.PAID -> cs.surface
        StampKind.DUE -> cs.onSurfaceVariant
        StampKind.OVERDUE -> ext.bad
    }
    Box(
        modifier
            .size(side)
            .rotate(tilt)
            .drawBehind {
                val r = this.size.minDimension / 2f
                val ring = 2.dp.toPx()
                when (stamp.kind) {
                    StampKind.PAID -> {
                        drawCircle(ink, r)
                        drawCircle(text.copy(alpha = 0.7f), r - 4.dp.toPx(), style = Stroke(1.dp.toPx()))
                    }
                    // Текущата година — „тропосана“ (пунктирът на бода), още не е ударена.
                    StampKind.DUE -> {
                        val bod = StitchSpec.Basting.stroke(this.density, DUE_STITCH_SCALE)
                        drawCircle(ink, r - bod.width / 2f, style = bod)
                    }
                    StampKind.OVERDUE -> {
                        drawCircle(ink.copy(alpha = 0.08f), r)
                        drawCircle(ink, r - ring / 2f, style = Stroke(ring))
                        drawCircle(ink, r - 5.dp.toPx(), style = Stroke(1.dp.toPx()))
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = scale)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val word = when (stamp.kind) {
                    StampKind.PAID -> stringResource(R.string.member_stamp_paid)
                    StampKind.OVERDUE -> stringResource(R.string.member_stamp_unpaid)
                    StampKind.DUE -> null
                }
                if (!small && word != null) {
                    Text(word.uppercase(), color = text, fontSize = 9.sp, lineHeight = 10.sp, letterSpacing = 0.4.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Text(
                    stamp.year.toString(), color = text, fontFamily = Cormorant, fontWeight = FontWeight.Bold,
                    fontSize = if (small) 14.sp else 22.sp, lineHeight = if (small) 16.sp else 24.sp, maxLines = 1,
                )
            }
        }
    }
}

private val STAMP_SIZE = 80.dp
private val STAMP_SIZE_SMALL = 48.dp
private const val MAX_STAMP_FONT_SCALE = 1.3f
/** Тропосаният кръг на текущата година — малко по-едър бод от обичайния. */
private const val DUE_STITCH_SCALE = 1.25f
