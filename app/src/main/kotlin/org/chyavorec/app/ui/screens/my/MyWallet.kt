package org.chyavorec.app.ui.screens.my

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.FolkIconPlate
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.cardBorder
import org.chyavorec.app.ui.components.darkTopHighlight
import org.chyavorec.app.ui.components.nightCloth
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.sharedBoundsKey
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.member.MEMBER_CARD_KEY
import org.chyavorec.app.ui.screens.member.MemberCardFace
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Formatters
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/*
 * Вълна 37 „hub“: двете карти в „Моето“ като в портфейл — читателската карта на библиотеката и
 * членската карта на читалището (два отделни входа). Предната е цяла, задната се подава отгоре;
 * плъзгане встрани (или докосване на подаващата се карта, или превключвателят под тях) ги разменя
 * с пружина. При намалено движение — веднага. Под портфейла е съдържанието на предната карта.
 */

/** Колко се подава задната карта над предната. */
private val WalletPeek = 22.dp

/** За тестовете: самият портфейл (двете карти). */
internal const val WALLET_TAG = "my-wallet"

/** Задната карта е малко по-малка (мащабът спрямо горния ѝ ръб). */
private const val BACK_SCALE = 0.94f

/** Колко встрани излиза картата, която отива назад (в средата на размяната). */
private val SwapBump = 64.dp

/** От това плъзгане (или по-бързо от [SwipeVelocity] в секунда) картите се разменят. */
private val SwipeThreshold = 72.dp
private val SwipeVelocity = 700.dp

/** Наклонът на плъзганата карта (градуси на цяла ширина). */
private const val DRAG_TILT = 5f

/**
 * Портфейлът: [library] и [member] — съдържанието на двете карти (`front` — тази карта е отпред;
 * задната не е достъпна за TalkBack — превключването е в [WalletSwitch] и в действието „Покажи
 * другата карта“ на предната). [onSwap] разменя картите (изборът се пази в „Моето“).
 *
 * Височината следва предната карта; задната е подравнена отгоре и се подава точно с [WalletPeek].
 * По-висока задна карта (членската на широк екран — тя пази пропорциите на карта, а читателската
 * е ниска и широка) се отрязва отдолу там, където я покрива предната, за да не надвисва над нея.
 */
@Composable
internal fun CardWallet(
    memberFront: Boolean,
    onSwap: () -> Unit,
    library: @Composable (front: Boolean) -> Unit,
    member: @Composable (front: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduced = rememberReducedMotion()
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    // 0 — библиотеката е отпред, 1 — читалището.
    val target = if (memberFront) 1f else 0f
    var progress by remember { mutableFloatStateOf(target) }
    var dragX by remember { mutableFloatStateOf(0f) }
    // Накъде излиза предната карта при размяната (+1 — надясно) и коя карта е плъзгана.
    var direction by remember { mutableFloatStateOf(1f) }
    var draggedMember by remember { mutableStateOf(memberFront) }
    var settle by remember { mutableStateOf<Job?>(null) }
    val currentFront by rememberUpdatedState(memberFront)
    val currentSwap by rememberUpdatedState(onSwap)

    LaunchedEffect(target, reduced) {
        if (reduced || progress == target) {
            progress = target
        } else {
            animate(progress, target, animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) { v, _ -> progress = v }
        }
    }

    fun release() {
        settle?.cancel()
        settle = if (reduced || dragX == 0f) {
            dragX = 0f
            null
        } else scope.launch { animate(dragX, 0f, animationSpec = AppMotion.defaultSpatial()) { v, _ -> dragX = v } }
    }

    val threshold = with(density) { SwipeThreshold.toPx() }
    val fling = with(density) { SwipeVelocity.toPx() }
    val bump = with(density) { SwapBump.toPx() }
    val peek = with(density) { WalletPeek.roundToPx() }

    val librarySlot: @Composable () -> Unit = { Box { library(!memberFront) } }
    val memberSlot: @Composable () -> Unit = { Box { member(memberFront) } }
    Layout(
        contents = listOf(librarySlot, memberSlot),
        modifier = modifier
            .fillMaxWidth()
            .testTag(WALLET_TAG)
            .draggable(
                rememberDraggableState { delta -> dragX += delta },
                Orientation.Horizontal,
                onDragStarted = {
                    settle?.cancel()
                    draggedMember = currentFront
                },
                onDragStopped = { velocity ->
                    if (abs(dragX) > threshold || abs(velocity) > fling) {
                        val toward = if (abs(dragX) > 1f) dragX else velocity
                        direction = if (toward >= 0f) 1f else -1f
                        currentSwap()
                    }
                    release()
                },
            ),
    ) { (libM, memM), constraints ->
        val w = constraints.maxWidth
        val fixed = Constraints(minWidth = w, maxWidth = w)
        val lib = libM.first().measure(fixed)
        val mem = memM.first().measure(fixed)
        val p = progress
        // Височината с библиотеката отпред (0) и с читалището отпред (1).
        val h0 = lib.height + peek
        val h1 = mem.height + peek
        // Докъде се вижда всяка карта (в нейните координати): задната — до дъното на предната.
        val libLimit = lerpInt(lib.height, min(lib.height, (h1 / BACK_SCALE).roundToInt()), p)
        val memLimit = lerpInt(min(mem.height, (h0 / BACK_SCALE).roundToInt()), mem.height, p)
        layout(w, lerpInt(h0, h1, p)) {
            // Картата, която отива назад, излиза встрани в средата на пътя си.
            val away = 4f * p * (1f - p) * direction * bump
            lib.placeWithLayer(0, lerpInt(h0 - lib.height, 0, p), zIndex = 1f - p) {
                val s = 1f + (BACK_SCALE - 1f) * p
                scaleX = s
                scaleY = s
                transformOrigin = TransformOrigin(0.5f, 0f)
                if (libLimit < lib.height) {
                    clip = true
                    shape = CutBelow(libLimit.toFloat())
                }
                val dragged = if (!draggedMember) dragX else 0f
                translationX = dragged + if (memberFront) away else 0f
                rotationZ = if (w > 0) dragged / w * DRAG_TILT else 0f
            }
            mem.placeWithLayer(0, lerpInt(0, h1 - mem.height, p), zIndex = p) {
                val s = BACK_SCALE + (1f - BACK_SCALE) * p
                scaleX = s
                scaleY = s
                transformOrigin = TransformOrigin(0.5f, 0f)
                if (memLimit < mem.height) {
                    clip = true
                    shape = CutBelow(memLimit.toFloat())
                }
                val dragged = if (draggedMember) dragX else 0f
                translationX = dragged + if (!memberFront) away else 0f
                rotationZ = if (w > 0) dragged / w * DRAG_TILT else 0f
            }
        }
    }
}

/** Отрязва слоя под [bottom] (сянката встрани и отгоре остава). */
private class CutBelow(private val bottom: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Rectangle(Rect(-size.width, -size.height, size.width * 2f, bottom))
}

private fun lerpInt(a: Int, b: Int, t: Float): Int = (a + (b - a) * t).roundToInt()

/** Действието за TalkBack върху предната карта: „Покажи другата карта“. */
@Composable
internal fun Modifier.walletSwapAction(onSwap: () -> Unit): Modifier {
    val label = stringResource(R.string.hub37_wallet_switch)
    val swap by rememberUpdatedState(onSwap)
    return semantics { customActions = listOf(CustomAccessibilityAction(label) { swap(); true }) }
}

/** Задната карта: само докосване (разменя), без място в TalkBack. */
internal fun Modifier.walletBackCard(onSwap: () -> Unit): Modifier = clearAndSetSemantics { }.clickable(onClick = onSwap)

/**
 * Превключвателят под портфейла: „Библиотека“ и „Читалище“ (кое е отпред — избрано). [duesUnpaid] —
 * малка точка до „Читалище“ (вносът за годината не е платен). Смяната се обявява от TalkBack.
 */
@Composable
internal fun WalletSwitch(
    memberFront: Boolean,
    duesUnpaid: Boolean,
    duesNote: String?,
    swapped: Boolean,
    onSelect: (member: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val library = stringResource(R.string.hub37_library)
    val centre = stringResource(R.string.hub37_centre)
    Box(modifier.fillMaxWidth().padding(horizontal = ScreenGutter), contentAlignment = Alignment.Center) {
        Row(
            Modifier.clip(CircleShape).background(cs.surfaceContainerHigh).padding(4.dp).selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WalletSegment(library, selected = !memberFront, onClick = { onSelect(false) })
            WalletSegment(centre, selected = memberFront, onClick = { onSelect(true) }, dot = duesUnpaid && !memberFront, dotNote = duesNote)
        }
        // Кое е отпред — казва се само след смяна (не при отваряне на „Моето“).
        val front = stringResource(R.string.hub37_wallet_front, if (memberFront) centre else library)
        Box(
            Modifier.size(1.dp).semantics {
                liveRegion = LiveRegionMode.Polite
                if (swapped) contentDescription = front
            },
        )
    }
}

@Composable
private fun WalletSegment(label: String, selected: Boolean, onClick: () -> Unit, dot: Boolean = false, dotNote: String? = null) {
    val cs = MaterialTheme.colorScheme
    val color = if (selected) cs.onSecondaryContainer else cs.onSurfaceVariant
    Row(
        Modifier
            .clip(CircleShape)
            .background(if (selected) cs.secondaryContainer else Color.Transparent)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .heightIn(min = 40.dp)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) {
            Icon(Icons.Outlined.Check, null, tint = color, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = color, textAlign = TextAlign.Center)
        if (dot) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier.size(8.dp).background(cs.error, CircleShape)
                    .semantics { dotNote?.let { contentDescription = it } },
            )
        }
    }
}

/**
 * Членската карта в „Моето“: лицето на картата от екрана ѝ ([MemberCardFace]) или заместител със
 * същия размер, докато картата не е заредена. Отпред ([front]) докосването отваря картата с QR
 * кода, а [onSwap] (в портфейла) е действието „Покажи другата карта“; отзад — разменя картите.
 * [dot] — малка точка в горния ъгъл (вносът не е платен), когато картата се подава отзад.
 */
@Composable
internal fun MemberWalletCard(
    ui: MemberHubUi,
    front: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    onSwap: (() -> Unit)? = null,
    dot: Boolean = false,
) {
    val shape = MaterialTheme.shapes.large
    val openLabel = stringResource(R.string.hub37_show_qr)
    val touch = when {
        front -> Modifier.clip(shape).clickable(onClickLabel = openLabel, role = Role.Button, onClick = onOpen)
            .then(if (onSwap != null) Modifier.walletSwapAction(onSwap) else Modifier)
        onSwap != null -> Modifier.walletBackCard(onSwap)
        else -> Modifier
    }
    Box(modifier.fillMaxWidth().padding(horizontal = ScreenGutter).then(touch)) {
        val card = ui.card
        if (card != null) {
            // Само предната карта е „жива“ (отблясък по наклона) и „прелита“ в екрана си; задната — без сензор и шейдър.
            val tilt = if (front && !rememberReducedMotion()) rememberTilt() else null
            MemberCardFace(card, if (front) Modifier.sharedBoundsKey(MEMBER_CARD_KEY) else Modifier, tilt = tilt)
        } else {
            MemberCardSkeleton()
        }
        if (dot) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(top = 7.dp, end = 18.dp).size(10.dp)
                    .border(1.5.dp, MaterialTheme.colorScheme.onPrimary, CircleShape)
                    .background(MaterialTheme.colorScheme.error, CircleShape),
            )
        }
    }
}

/** Мястото на членската карта, докато не е заредена — със същата форма и приблизителния ѝ размер. */
@Composable
private fun MemberCardSkeleton() {
    val loading = stringResource(R.string.hub37_member_loading)
    Surface(
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().heightIn(min = MemberSkeletonHeight).clearAndSetSemantics { contentDescription = loading },
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(20.dp)) {
            Text(loading, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        }
    }
}

private val MemberSkeletonHeight = 196.dp

/**
 * Съдържанието под членската карта (когато е отпред или сама): редът за вноса, голямото „Покажи QR
 * кода“ и редовете „Членски внос“ и „Членска карта“.
 */
@Composable
internal fun MemberSection(ui: MemberHubUi, navigate: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MemberDuesLine(ui, onOpen = { navigate(Routes.MEMBER_DUES) })
        Button(
            onClick = { navigate(Routes.MEMBER_CARD) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenGutter).heightIn(min = 56.dp),
        ) {
            Icon(Icons.Outlined.QrCode2, null)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.hub37_show_qr), style = MaterialTheme.typography.titleMedium)
        }
        HubRowGroup(
            listOf(
                HubRow(FolkIcons.Membership, stringResource(R.string.member_dues_title), stringResource(R.string.hub37_dues_desc)) {
                    navigate(Routes.MEMBER_DUES)
                },
                HubRow(
                    FolkIcons.Chitalishte, stringResource(R.string.member_card_title), stringResource(R.string.hub37_member_card_desc),
                    motif = FolkMotif.ROSETTE,
                ) { navigate(Routes.MEMBER_CARD) },
            ),
        )
    }
}

/** Текстът за вноса (за реда и за точката на превключвателя); `null` — още няма данни. */
@Composable
internal fun memberDuesText(ui: MemberHubUi): String? {
    val dues = ui.dues
    val card = ui.card
    val year = dues?.year ?: card?.duesYear ?: return null
    val paid = dues?.currentYearPaid ?: card?.duesPaid ?: return null
    if (paid) return stringResource(R.string.member_dues_paid_for, year)
    val deadline = dues?.let { Formatters.date(LocalContext.current, it.deadline) }
    return if (deadline != null) stringResource(R.string.hub37_dues_until, year, deadline)
    else stringResource(R.string.member_dues_unpaid_for, year)
}

/**
 * „Днес“ за члена — един ред: „Вносът за 2027 е платен“ (с отметка) или „Вносът за 2027 — до 31
 * декември 2027 г.“; неплатени минали години — отдолу. Докосване → „Членски внос“. Данните са
 * запазените (без отделна заявка).
 */
@Composable
private fun MemberDuesLine(ui: MemberHubUi, onOpen: () -> Unit) {
    val text = memberDuesText(ui) ?: return
    val paid = !ui.duesUnpaid
    val overdue = ui.dues?.overdueYears?.takeIf { it.isNotEmpty() }?.joinToString(", ")
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    Surface(
        onClick = onOpen,
        shape = shape,
        color = if (paid) cs.surfaceContainerLow else cs.tertiaryContainer,
        border = cardBorder(),
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenGutter).darkTopHighlight(shape).nightCloth(shape),
    ) {
        Row(Modifier.heightIn(min = 56.dp).padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (paid) Icons.Outlined.CheckCircle else Icons.Outlined.EventAvailable, null,
                tint = if (paid) LocalExtendedColors.current.gold else cs.onTertiaryContainer, modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(text, style = MaterialTheme.typography.titleSmall, color = if (paid) cs.onSurface else cs.onTertiaryContainer)
                overdue?.let {
                    Text(
                        stringResource(R.string.member_dues_overdue_years, it), style = MaterialTheme.typography.bodySmall,
                        color = if (paid) cs.onSurfaceVariant else cs.onTertiaryContainer, modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = if (paid) cs.onSurfaceVariant else cs.onTertiaryContainer)
        }
    }
}

/**
 * Членството в библиотеката — с читателската карта (вместо отделния ред „Моето членство“):
 * „Читател на библиотеката · валидна до …“; докосване → „Членство в библиотеката“.
 */
@Composable
internal fun LibraryMembershipLine(validUntil: String?, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val date = validUntil?.let { Formatters.date(LocalContext.current, it) }
    val text = if (date != null) stringResource(R.string.hub37_library_valid_until, date) else stringResource(R.string.hub37_library_status)
    Surface(
        onClick = onOpen,
        shape = MaterialTheme.shapes.medium,
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth().padding(horizontal = ScreenGutter),
    ) {
        Row(Modifier.heightIn(min = 48.dp).padding(start = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(FolkIcons.Membership, null, tint = LocalExtendedColors.current.gold, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant,
                maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
            )
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = cs.onSurfaceVariant)
        }
    }
}

/** „Сканирай карта“ — най-горе в „Моето“, само за служител с достъп до проверката. */
@Composable
internal fun StaffScanCard(onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    Surface(
        onClick = onOpen,
        shape = shape,
        color = cs.secondaryContainer,
        modifier = modifier.fillMaxWidth().padding(horizontal = ScreenGutter).darkTopHighlight(shape),
    ) {
        Row(Modifier.heightIn(min = 72.dp).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            FolkIconPlate(
                FolkIcons.Scan, FolkMotif.RHOMBUS, size = 48.dp, container = cs.primary, content = cs.onPrimary,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.hub37_scan_title), style = MaterialTheme.typography.titleMedium, color = cs.onSecondaryContainer)
                Text(stringResource(R.string.hub37_scan_desc), style = MaterialTheme.typography.bodySmall, color = cs.onSecondaryContainer.copy(alpha = 0.85f))
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = cs.onSecondaryContainer)
        }
    }
}
