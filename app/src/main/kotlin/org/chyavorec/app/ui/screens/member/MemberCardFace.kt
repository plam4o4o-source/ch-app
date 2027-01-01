package org.chyavorec.app.ui.screens.member

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.ChLoadingIndicator
import org.chyavorec.app.ui.components.Emblem
import org.chyavorec.app.ui.components.QrCodeView
import org.chyavorec.app.ui.components.ShevitsaStrip
import org.chyavorec.app.ui.components.addShevitsaMotif
import org.chyavorec.app.ui.components.focusFrame
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.screens.my.HiddenDetails
import org.chyavorec.app.ui.screens.my.Tilt
import org.chyavorec.app.ui.screens.my.rememberTilt
import org.chyavorec.app.ui.screens.my.wakesTilt
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.FolkTokens
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.MemberCardColors
import org.chyavorec.app.ui.theme.ShevitsaMotif
import org.chyavorec.app.util.Formatters
import org.chyavorec.data.members.MemberCard
import org.chyavorec.data.members.organizationNameOrNull
import java.time.LocalDate
import java.time.Period
import kotlin.math.roundToInt

/** Ключ на shared element прехода: предната членска карта в „Моето“ → картата на екрана ѝ. */
internal const val MEMBER_CARD_KEY = "member-card"

/** Кога е станал член и колко пълни години е оттогава (по часовника на приложението). */
internal data class MemberSince(val year: Int, val years: Int)

/**
 * „Член от“ — от датата на членство (`yyyy-MM-dd…` или само година). Липсва, не се чете или е в
 * бъдещето — `null` (тогава редът не се показва).
 */
internal fun memberSince(since: String?, today: LocalDate): MemberSince? {
    val raw = since?.trim().orEmpty()
    if (raw.isEmpty()) return null
    val date = runCatching { LocalDate.parse(raw.take(10)) }.getOrNull()
    if (date != null) {
        if (date.isAfter(today)) return null
        return MemberSince(date.year, Period.between(date, today).years)
    }
    val year = raw.takeIf { it.length == 4 && it.all(Char::isDigit) }?.toInt() ?: return null
    if (year > today.year || year < MIN_SINCE_YEAR) return null
    return MemberSince(year, today.year - year)
}

/** Датата на членство на картата спрямо днес (по часовника на приложението). */
@Composable
private fun rememberMemberSince(since: String?): MemberSince? {
    val today = LocalAppContainer.current.clock.today()
    return remember(since, today) { memberSince(since, today) }
}

/** „Член от 2019 г. · 7 години“ (първата година — „първа година“); без дата — `null`. */
@Composable
internal fun memberSinceLine(since: String?): String? {
    val s = rememberMemberSince(since) ?: return null
    val years = if (s.years <= 0) {
        stringResource(R.string.member_since_first_year)
    } else {
        pluralStringResource(R.plurals.member_years, s.years, s.years)
    }
    return stringResource(R.string.member_since_year, s.year) + " · " + years
}

/**
 * Лицето на членската карта — само лицето (без обръщане): горско зелено със златна рамка, лента
 * шевица с розетки и голяма бледа розетка отдясно, гербът и името на читалището, името на члена,
 * „Член № …“, видът и статусът на членството. Работи при всяка ширина (и в „портфейла“ на
 * „Моето“): пропорциите на карта са минимална височина — при едър шрифт картата расте, не реже.
 * За TalkBack — едно описание.
 *
 * В средата — по една розетка за всяка година членство ([MemberYearsEmbroidery]; [stitching] —
 * избродирва новите). [tilt] — наклонът на телефона за златния отблясък ([MemberSheenLayer]); без него
 * картата е без отблясък (задната в портфейла, намалено движение).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MemberCardFace(
    card: MemberCard,
    modifier: Modifier = Modifier,
    tilt: Tilt? = null,
    stitching: RosetteStitching? = null,
) {
    val title = stringResource(R.string.member_card_title)
    val organization = organizationNameOrNull(card.organization) ?: stringResource(R.string.org_short)
    val number = stringResource(R.string.member_card_number, card.memberNumber)
    val kind = card.kindText.takeIf { it.isNotBlank() }
    val since = memberSinceLine(card.since)
    val status = stringResource(if (card.isActive) R.string.member_status_active else R.string.member_status_inactive)
    val description = listOfNotNull(title, organization, card.fullName, number, kind, since, status).joinToString(". ")
    MemberCardFrame(modifier.clearAndSetSemantics { contentDescription = description }, tilt) {
        MemberCardHeader(title, organization)
        // Розетките са в свободното място до пропорциите на картата — не я правят по-висока.
        MemberYearsEmbroidery(rememberMemberSince(card.since)?.years, Modifier.weight(1f).fillMaxWidth(), stitching)
        Text(card.fullName.ifBlank { "—" }, color = MemberCardColors.Parchment, fontFamily = Cormorant, fontSize = 26.sp, lineHeight = 30.sp)
        since?.let {
            Text(it, color = MemberCardColors.GoldLight, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
        }
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                number, color = MemberCardColors.Parchment, style = MaterialTheme.typography.titleSmall,
                fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.CenterVertically),
            )
            kind?.let { MemberCardChip(null, it) }
            MemberCardChip(if (card.isActive) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline, status)
        }
    }
}

/** Гербът, „Членска карта“ и читалището, а под тях — лентата с розетки. */
@Composable
private fun MemberCardHeader(title: String, organization: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Emblem(36.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title.uppercase(), color = MemberCardColors.GoldLight, style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                organization, color = MemberCardColors.Parchment, fontFamily = Cormorant, fontSize = 17.sp, lineHeight = 20.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
        }
    }
    Spacer(Modifier.height(10.dp))
    // Розетките (а не ромбовете на читателската карта) — знакът на членската.
    ShevitsaStrip(ShevitsaMotif.ROSETTE, MemberCardColors.Gold.copy(alpha = 0.85f), Modifier.fillMaxWidth().height(12.dp))
    Spacer(Modifier.height(12.dp))
}

/** Лицето при заключени лични екрани: същата карта без името, номера, годините, вида и статуса ([HiddenDetails]). */
@Composable
internal fun MemberCardLockedFace(modifier: Modifier = Modifier) {
    val title = stringResource(R.string.member_card_title)
    val organization = stringResource(R.string.org_short)
    val description = listOf(title, organization, stringResource(R.string.unlock_hidden)).joinToString(". ")
    MemberCardFrame(modifier.clearAndSetSemantics { contentDescription = description }, tilt = null) {
        MemberCardHeader(title, organization)
        Spacer(Modifier.weight(1f))
        HiddenDetails(MemberCardColors.Parchment)
    }
}

/** Етикет върху картата: (икона +) текст — цветът не носи смисъла сам. */
@Composable
private fun MemberCardChip(icon: ImageVector?, text: String) {
    Row(
        Modifier.background(MemberCardColors.GoldLight.copy(alpha = 0.16f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(16.dp), tint = MemberCardColors.GoldLight)
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelMedium, color = MemberCardColors.Parchment)
    }
}

/**
 * Гърбът на картата: QR кодът (живият, докато е валиден; иначе офлайн пропускът — [shownQrPayload])
 * на бял фон, с надписите за валидността и „Покажи на цял екран“. Без валиден код — защо го няма.
 */
@Composable
internal fun MemberCardBack(
    card: MemberCard,
    ui: MemberUi,
    qrShown: Boolean,
    passShown: Boolean,
    onFullscreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val payload = shownQrPayload(ui, qrShown, passShown)
    val context = LocalContext.current
    val openLabel = stringResource(R.string.member_qr_fullscreen)
    MemberCardFrame(modifier, tilt = null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.member_card_back_title).uppercase(), color = MemberCardColors.GoldLight,
                style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp, modifier = Modifier.weight(1f),
            )
            Text(
                stringResource(R.string.member_card_number, card.memberNumber), color = MemberCardColors.Parchment,
                style = MaterialTheme.typography.labelLarge, fontFamily = FontFamily.Monospace,
            )
        }
        Spacer(Modifier.height(8.dp))
        ShevitsaStrip(ShevitsaMotif.ROSETTE, MemberCardColors.Gold.copy(alpha = 0.85f), Modifier.fillMaxWidth().height(10.dp))
        Spacer(Modifier.height(14.dp))
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val side = minOf(maxWidth * 0.72f, 240.dp)
            when {
                payload != null -> Box(
                    Modifier
                        .size(side)
                        .background(Color.White, FolkTokens.SmallShape)
                        .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onFullscreen)
                        .padding(12.dp),
                ) {
                    QrCodeView(payload, stringResource(R.string.member_qr_cd, card.memberNumber), Modifier.fillMaxSize())
                }
                ui.refreshing -> Box(Modifier.size(side), contentAlignment = Alignment.Center) {
                    ChLoadingIndicator(color = MemberCardColors.GoldLight)
                }
                // Без стар код: изтеклият не се показва (би бил отказан на гишето).
                else -> Box(
                    Modifier.size(side * 0.6f).border(FolkTokens.BorderWidth, MemberCardColors.GoldLight.copy(alpha = 0.6f), FolkTokens.SmallShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.QrCode2, null, Modifier.size(64.dp), tint = MemberCardColors.GoldLight.copy(alpha = 0.8f))
                }
            }
        }
        val note = MaterialTheme.typography.bodySmall
        when {
            payload != null && qrShown -> Text(
                stringResource(R.string.member_qr_refresh_note), style = note, color = MemberCardColors.Parchment.copy(alpha = 0.9f),
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            )
            payload != null -> {
                // Офлайн пропускът: ясно, че данните в него са към момента на получаването му.
                passLabel(ui)?.let {
                    Text(
                        it, style = MaterialTheme.typography.titleSmall, color = MemberCardColors.Parchment,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    )
                }
                ui.pass?.let { p ->
                    Text(
                        stringResource(R.string.member_pass_note, Formatters.dateTime(context, java.time.Instant.ofEpochMilli(p.expiresAtMillis))),
                        style = note, color = MemberCardColors.Parchment.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    )
                }
            }
            !ui.refreshing -> Text(
                stringResource(R.string.member_qr_offline), style = MaterialTheme.typography.bodyMedium, color = MemberCardColors.Parchment,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
        }
        if (payload != null) {
            TextButton(
                onClick = onFullscreen,
                colors = ButtonDefaults.textButtonColors(contentColor = MemberCardColors.GoldLight),
                modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp),
            ) {
                Icon(Icons.Outlined.Fullscreen, null)
                Spacer(Modifier.width(8.dp))
                Text(openLabel)
            }
        }
    }
}

/**
 * Картата, която се обръща: лицето ([MemberCardFace]) ↔ гърбът с QR кода ([MemberCardBack]).
 * Докосване (или бутонът под нея) я обръща с 3D завъртане около вертикалата, както читателската
 * карта на цял екран; при намалено движение — само преливане. Височината на двете страни се
 * различава — промяната е плавна ([smoothHeight]). Златният отблясък е само на лицето: докато се вижда
 * QR кодът, сензорът на наклона е спрян и върху кода няма нищо.
 */
@Composable
internal fun MemberCardFlip(
    card: MemberCard,
    ui: MemberUi,
    qrShown: Boolean,
    passShown: Boolean,
    showBack: Boolean,
    onToggle: () -> Unit,
    onFullscreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduced = rememberReducedMotion()
    val haptic = LocalHapticFeedback.current
    val label = stringResource(if (showBack) R.string.member_card_show_front else R.string.member_card_show_qr)
    val interaction = remember { MutableInteractionSource() }
    val tilt = if (reduced) null else rememberTilt(paused = showBack)
    val stitching = rememberRosetteStitching(rememberMemberSince(card.since)?.years)
    val flip = Modifier.focusFrame(interaction, RoundedCornerShape(FolkTokens.RadiusCard))
        .clickable(interactionSource = interaction, indication = null, onClickLabel = label, role = Role.Button) {
            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onToggle()
        }
    if (reduced) {
        Crossfade(targetState = showBack, animationSpec = tween(AppMotion.ShortMs), modifier = modifier.then(flip), label = "member-card-side") { back ->
            if (back) MemberCardBack(card, ui, qrShown, passShown, onFullscreen) else MemberCardFace(card)
        }
    } else {
        val rotation by animateFloatAsState(
            if (showBack) 180f else 0f, tween(AppMotion.MediumMs + AppMotion.QuickMs, easing = FastOutSlowInEasing), label = "member-card-flip",
        )
        Box(
            modifier
                .smoothHeight()
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .then(flip),
        ) {
            if (rotation > 90f) {
                // Гърбът е завъртян още 180°, за да не се чете огледално.
                MemberCardBack(card, ui, qrShown, passShown, onFullscreen, Modifier.graphicsLayer { rotationY = 180f })
            } else {
                MemberCardFace(card, tilt = tilt, stitching = stitching)
            }
        }
    }
}

/** Последната височина, към която [smoothHeight] върви. */
private class HeightTarget {
    var px = -1
}

/**
 * Плавна смяна на височината (лицето и гърбът са различно високи) — без да реже съдържанието,
 * за разлика от animateContentSize: сянката и завъртяната в 3D карта не се изрязват. Докато
 * височината се променя, съдържанието е нарисувано цяло, а мястото под него следва плавно.
 */
@Composable
private fun Modifier.smoothHeight(): Modifier {
    val scope = rememberCoroutineScope()
    val height = remember { Animatable(0f) }
    val target = remember { HeightTarget() }
    return layout { measurable, constraints ->
        val p = measurable.measure(constraints)
        val h = when {
            target.px < 0 -> {
                target.px = p.height
                scope.launch { height.snapTo(p.height.toFloat()) }
                p.height
            }
            target.px != p.height -> {
                target.px = p.height
                val to = p.height.toFloat()
                scope.launch { height.animateTo(to, tween(AppMotion.MediumMs, easing = FastOutSlowInEasing)) }
                height.value.roundToInt()
            }
            height.isRunning -> height.value.roundToInt()
            else -> p.height
        }
        layout(p.width, h.coerceIn(constraints.minHeight, constraints.maxHeight)) { p.place(0, 0) }
    }
}

/**
 * Рамката на двете страни: преливащото зелено, голямата бледа розетка, златната рамка. Шрифтът
 * вътре е ограничен до [MAX_CARD_FONT_SCALE] (пропорциите остават като на карта); ако текстът
 * пак не се събира, картата расте надолу.
 */
@Composable
private fun MemberCardFrame(modifier: Modifier, tilt: Tilt?, content: @Composable ColumnScope.() -> Unit) {
    val dark = LocalExtendedColors.current.isDark
    val shape = RoundedCornerShape(FolkTokens.RadiusCard)
    val colors = if (dark) MemberCardColors.ForestDark else MemberCardColors.Forest
    Box(
        modifier
            .then(if (tilt != null) Modifier.wakesTilt(tilt) else Modifier)
            .fillMaxWidth()
            .memberCardProportions()
            .shadow(10.dp, shape)
            .clip(shape)
            .background(Brush.linearGradient(colors)),
        propagateMinConstraints = true,
    ) {
        RosetteWatermark(Modifier.matchParentSize())
        Box(
            Modifier.matchParentSize().padding(FRAME_INSET)
                .border(1.dp, MemberCardColors.Gold.copy(alpha = if (dark) 0.75f else 0.5f), RoundedCornerShape(FolkTokens.RadiusCard - FRAME_INSET)),
        )
        // Отблясъкът е над плата и рамката, но под текста.
        if (tilt != null) MemberSheenLayer(tilt, FRAME_INSET, FolkTokens.RadiusCard - FRAME_INSET, Modifier.matchParentSize())
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = density.fontScale.coerceAtMost(MAX_CARD_FONT_SCALE))) {
            Column(Modifier.fillMaxWidth().padding(18.dp), content = content)
        }
    }
}

/** Голяма бледа розетка, отрязана от десния край — „воден знак“ на членската карта. */
@Composable
private fun RosetteWatermark(modifier: Modifier) {
    Spacer(
        modifier.drawWithCache {
            val s = size.height * 0.95f
            val path = Path().apply {
                fillType = PathFillType.EvenOdd
                addShevitsaMotif(ShevitsaMotif.ROSETTE, size.width - s * 0.72f, (size.height - s) / 2f, s)
            }
            onDrawBehind { drawPath(path, MemberCardColors.GoldLight.copy(alpha = 0.08f)) }
        },
    )
}

/**
 * Пропорциите на ID-1 (85.6 × 54 мм) като МИНИМАЛНА височина спрямо ширината (както читателската
 * карта): изглежда като истинска карта, но ако съдържанието е по-високо, расте с него.
 */
private fun Modifier.memberCardProportions() = layout { measurable, constraints ->
    if (!constraints.hasBoundedWidth) {
        val p = measurable.measure(constraints)
        return@layout layout(p.width, p.height) { p.place(0, 0) }
    }
    val width = constraints.maxWidth
    val minHeight = (width / CARD_RATIO).roundToInt()
    val placeable = measurable.measure(Constraints(minWidth = width, maxWidth = width, minHeight = minHeight))
    val w = width.coerceIn(constraints.minWidth, constraints.maxWidth)
    layout(w, placeable.height.coerceIn(constraints.minHeight, constraints.maxHeight)) { placeable.place(0, 0) }
}

private const val CARD_RATIO = 1.586f
/** Златната рамка — толкова навътре от ръба на картата. */
private val FRAME_INSET = 3.dp
private const val MAX_CARD_FONT_SCALE = 1.3f
private const val MIN_SINCE_YEAR = 1900
