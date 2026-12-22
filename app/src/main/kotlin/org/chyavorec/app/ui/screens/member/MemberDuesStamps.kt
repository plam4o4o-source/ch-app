package org.chyavorec.app.ui.screens.member

import android.content.Context
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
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
import androidx.compose.ui.zIndex
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AppHaptics
import org.chyavorec.app.ui.components.HapticSignature
import org.chyavorec.app.ui.components.LocalNavAnimatedScope
import org.chyavorec.app.ui.components.StitchSpec
import org.chyavorec.app.ui.components.rememberAppHaptics
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.screens.my.StampAnim
import org.chyavorec.app.ui.screens.my.StampTiming
import org.chyavorec.app.ui.screens.my.inkPress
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

/** Най-много толкова печата се удрят наведнъж (платени са няколко стари години) — другите просто са там. */
private const val MAX_STRIKES = 2

internal fun paidYears(stamps: List<DuesStamp>): List<Int> = stamps.filter { it.kind == StampKind.PAID }.map { it.year }

/**
 * Кои печати да се „ударят“ сега: платените години, които членът още не е виждал платени ([seen]), от
 * по-старата към по-новата и най-много [MAX_STRIKES] (последните).
 */
internal fun freshStamps(paid: List<Int>, seen: Set<Int>): List<Int> = paid.filterNot { it in seen }.sorted().takeLast(MAX_STRIKES)

/** Кои печати вече са видени и движението на новите. */
@Stable
internal class StampStrikes {
    /** Видените платени години; `null` — още не са прочетени (тогава нищо не се удря). */
    var seen by mutableStateOf<Set<Int>?>(null)

    /** Мястото на новия печат се вижда на екрана (не е под сгъвката) — може да се удари. */
    var visible by mutableStateOf(false)
    private val anims = HashMap<Int, StampAnim>()

    fun anim(year: Int): StampAnim = anims.getOrPut(year) { StampAnim() }

    /** Новите печати сред [paid], които чакат удара си или тъкмо се удрят. */
    fun fresh(paid: List<Int>, reduced: Boolean): List<Int> = seen?.takeIf { !reduced }?.let { freshStamps(paid, it) }.orEmpty()
}

/**
 * Печатът „Платено“ на новоплатена година се удря веднъж — там, където членът първо го види (картата
 * или „Членски внос“). Видените се помнят ([org.chyavorec.app.data.local.MemberMomentsStore]);
 * при първото отваряне цялата история ([all]) се записва тихо. [shown] — печатите на този екран.
 * Записът е ПРЕДИ удара: прекъснат от завъртане или изход, той не се повтаря.
 */
@Composable
private fun rememberStampStrikes(all: List<DuesStamp>, shown: List<DuesStamp>, reduced: Boolean): StampStrikes {
    val store = LocalAppContainer.current.memberMoments
    val haptics = rememberAppHaptics()
    val scope = LocalNavAnimatedScope.current
    val strikes = remember { StampStrikes() }
    val paid = remember(shown) { paidYears(shown) }
    LaunchedEffect(Unit) {
        val known = store.stamps()
        if (known == null) {
            val history = paidYears(all)
            store.addStamps(history)
            strikes.seen = history.toSet()
        } else {
            strikes.seen = known
        }
    }
    LaunchedEffect(paid, strikes.seen == null, strikes.visible, reduced) {
        val seen = strikes.seen ?: return@LaunchedEffect
        val fresh = strikes.fresh(paid, reduced)
        if (fresh.isEmpty()) {
            if (!seen.containsAll(paid)) {
                store.addStamps(paid)
                strikes.seen = seen + paid
            }
            return@LaunchedEffect
        }
        if (!strikes.visible) return@LaunchedEffect
        // Екранът вече е застанал — ударът се вижда, а не се губи в прехода.
        val transition = scope?.transition
        if (transition != null) snapshotFlow { transition.currentState == EnterExitState.Visible && !transition.isRunning }.first { it }
        delay(AppMotion.ShortMs.toLong())
        store.addStamps(paid)
        strikes.seen = seen + (paid - fresh.toSet())
        for (year in fresh) {
            strikes.anim(year).strike(haptics)
            strikes.seen = strikes.seen.orEmpty() + year
        }
        strikes.visible = false
    }
    return strikes
}

/** Ударът, както при печата „Върната“: пада, вибрация „печат“, смачква се за миг и мастилото попива. */
private suspend fun StampAnim.strike(haptics: AppHaptics) {
    press.animateTo(1f, tween(StampTiming.PRESS, easing = FastOutLinearInEasing))
    haptics.play(HapticSignature.SEAL)
    coroutineScope {
        launch { ink.animateTo(1f, tween(StampTiming.INK)) }
        launch {
            squash.animateTo(0.93f, tween(StampTiming.SQUASH))
            squash.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
    }
}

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
 * Новоплатена година: печатът ѝ се удря веднъж ([rememberStampStrikes]; при намалено движение — без това).
 * TalkBack: всеки печат е един елемент с целия текст.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DuesStampsGrid(dues: MemberDues, onPay: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val stamps = remember(dues) { duesStamps(dues) }
    val reduced = rememberReducedMotion()
    val strikes = rememberStampStrikes(stamps, stamps, reduced)
    val fresh = strikes.fresh(paidYears(stamps), reduced)
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    val due = deadlineDayMonth(context, dues.deadline)
    val captionScale = LocalDensity.current.fontScale.coerceIn(1f, MAX_STAMP_FONT_SCALE)
    val detailsLabel = stringResource(R.string.member_stamp_details)
    val payLabel = stringResource(R.string.member_stamp_how_to_pay)
    Column(modifier) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            stamps.forEach { stamp ->
                val description = stampDescription(stamp, dues.currency, dues.deadline)
                val paid = stamp.kind == StampKind.PAID
                val anim = if (stamp.year in fresh) strikes.anim(stamp.year) else null
                Column(
                    // Падащият печат е по-едър от мястото си: над съседите и неизрязан.
                    (if (anim == null) Modifier.clip(FolkTokens.SmallShape) else Modifier.zIndex(1f))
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
                    StrikingStamp(stamp, STAMP_SIZE, anim, onVisible = { strikes.visible = true })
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
    val all = remember(dues) { duesStamps(dues) }
    val stamps = remember(all, max) { all.takeLast(max) }
    val reduced = rememberReducedMotion()
    val strikes = rememberStampStrikes(all, stamps, reduced)
    val fresh = strikes.fresh(paidYears(stamps), reduced)
    val descriptions = stamps.map { stampDescription(it, dues.currency, dues.deadline) }
    Row(
        modifier.semantics { contentDescription = descriptions.joinToString(". ") },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        stamps.forEach { stamp ->
            val anim = if (stamp.year in fresh) strikes.anim(stamp.year) else null
            StrikingStamp(
                stamp, STAMP_SIZE_SMALL, anim, onVisible = { strikes.visible = true },
                modifier = if (anim != null) Modifier.zIndex(1f) else Modifier, small = true,
            )
        }
    }
}

/**
 * Печатът на мястото си. С [anim] (новоплатена година) отдолу стои тропосаният кръг на още неплатената
 * година, а печатът пада върху него; [onVisible] — щом мястото се види на екрана.
 */
@Composable
private fun StrikingStamp(
    stamp: DuesStamp,
    size: Dp,
    anim: StampAnim?,
    onVisible: () -> Unit,
    modifier: Modifier = Modifier,
    small: Boolean = false,
) {
    if (anim == null) {
        DuesStampCircle(stamp, size, modifier.clearAndSetSemantics { }, small)
        return
    }
    Box(
        modifier.clearAndSetSemantics { }.onGloballyPositioned {
            val seen = it.boundsInWindow()
            if (seen.width > 0f && seen.height >= it.size.height * VISIBLE_SHARE) onVisible()
        },
        contentAlignment = Alignment.Center,
    ) {
        DuesStampCircle(DuesStamp(stamp.year, StampKind.DUE), size, Modifier.graphicsLayer { alpha = 1f - anim.press.value }, small)
        DuesStampCircle(stamp, size, Modifier.inkPress(anim, restRotation = 0f, inked = FALLING_INK), small)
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
/** Толкова от мястото на печата трябва да се вижда, за да се удари. */
private const val VISIBLE_SHARE = 0.6f
/** Мастилото по печата, докато пада: вижда се как идва, а останалото попива след удара. */
private const val FALLING_INK = 0.5f
/** Тропосаният кръг на текущата година — малко по-едър бод от обичайния. */
private const val DUE_STITCH_SCALE = 1.25f
