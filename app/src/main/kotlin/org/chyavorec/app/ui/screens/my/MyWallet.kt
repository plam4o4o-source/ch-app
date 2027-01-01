package org.chyavorec.app.ui.screens.my

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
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
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.FolkIconPlate
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.STATUS_PILL_ALPHA
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.cardBorder
import org.chyavorec.app.ui.components.darkTopHighlight
import org.chyavorec.app.ui.components.nightCloth
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.sharedBoundsKey
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.member.MEMBER_CARD_KEY
import org.chyavorec.app.ui.screens.member.MemberCardFace
import org.chyavorec.app.ui.screens.member.MemberCardLockedFace
import org.chyavorec.app.ui.screens.member.formatAmount
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Formatters
import org.chyavorec.domain.model.LoanDueCalculator
import java.time.LocalDate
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

/** Над долния ръб на предната карта, където заоблените ѝ ъгли вече покриват задната. */
private val WalletCorner = 32.dp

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
    val corner = with(density) { WalletCorner.roundToPx() }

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
        // Докъде се вижда всяка карта (в нейните координати): задната свършва над долните заоблени
        // ъгли на предната — иначе правият ѝ ръб се подава в тях.
        val libLimit = lerpInt(lib.height, min(lib.height, ((h1 - corner) / BACK_SCALE).roundToInt()), p)
        val memLimit = lerpInt(min(mem.height, ((h0 - corner) / BACK_SCALE).roundToInt()), mem.height, p)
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
 * Превключвателят под портфейла: „Библиотека“ и „Читалище“ (кое е отпред — избрано). Под избраното
 * има „хапче“, което се плъзга между двете с пружина (и мени ширината си по надписа), а отметката
 * преминава с него; при намалено движение — веднага. [duesUnpaid] — малка точка до „Читалище“
 * (вносът за годината не е платен). Смяната се обявява от TalkBack.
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
    val reduced = rememberReducedMotion()
    val library = stringResource(R.string.hub37_library)
    val centre = stringResource(R.string.hub37_centre)
    // 0 — „хапчето“ е под „Библиотека“, 1 — под „Читалище“ (пружината минава малко отвъд). Чете се
    // само при подреждане и рисуване.
    val position = remember { Animatable(if (memberFront) 1f else 0f) }
    LaunchedEffect(memberFront, reduced) {
        val target = if (memberFront) 1f else 0f
        if (reduced) position.snapTo(target) else position.animateTo(target, AppMotion.defaultSpatial())
    }
    val pill: @Composable () -> Unit = { Box(Modifier.background(cs.secondaryContainer, CircleShape)) }
    val librarySegment: @Composable () -> Unit = {
        WalletSegment(library, selected = !memberFront, share = { 1f - position.value }, onClick = { onSelect(false) })
    }
    val memberSegment: @Composable () -> Unit = {
        WalletSegment(
            centre, selected = memberFront, share = { position.value }, onClick = { onSelect(true) },
            dot = duesUnpaid && !memberFront, dotNote = duesNote,
        )
    }
    Box(modifier.fillMaxWidth().padding(horizontal = ScreenGutter), contentAlignment = Alignment.Center) {
        Layout(
            contents = listOf(pill, librarySegment, memberSegment),
            modifier = Modifier.clip(CircleShape).background(cs.surfaceContainerHigh).padding(horizontal = PillInset).selectableGroup(),
        ) { (pillM, libraryM, memberM), constraints ->
            val loose = Constraints(maxWidth = constraints.maxWidth)
            val first = libraryM.first().measure(loose)
            val second = memberM.first().measure(Constraints(maxWidth = (constraints.maxWidth - first.width).coerceAtLeast(0)))
            val height = maxOf(first.height, second.height)
            val inset = PillInset.roundToPx()
            val p = position.value
            val selection = pillM.first().measure(
                Constraints.fixed(lerpInt(first.width, second.width, p).coerceAtLeast(0), (height - 2 * inset).coerceAtLeast(0)),
            )
            layout(first.width + second.width, height) {
                selection.placeRelative(lerpInt(0, first.width, p), inset)
                first.placeRelative(0, (height - first.height) / 2)
                second.placeRelative(first.width, (height - second.height) / 2)
            }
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

/** Отстъпът на „хапчето“ от ръба на превключвателя (докосването е по цялата височина, 48 dp). */
private val PillInset = 4.dp

/** Разстоянието между отметката и надписа. */
private val CheckGap = 6.dp

/** Един от двата сегмента; [share] (0..1) — колко от „хапчето“ е под него сега. */
@Composable
private fun WalletSegment(
    label: String,
    selected: Boolean,
    share: () -> Float,
    onClick: () -> Unit,
    dot: Boolean = false,
    dotNote: String? = null,
) {
    val cs = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.labelLarge
    val rest = cs.onSurfaceVariant
    val chosen = cs.onSecondaryContainer
    val large = LocalDensity.current.fontScale > LARGE_SWITCH_FONT
    Row(
        Modifier
            .clip(CircleShape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = if (large) 10.dp else 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Check, null, tint = chosen, modifier = Modifier.checkSlot(share).size(18.dp))
        // При едър шрифт надписът се смалява, вместо да се пренася по букви.
        BasicText(
            // С тежест — точката до надписа се измерва преди него и при едър шрифт остава видима.
            label, Modifier.weight(1f, fill = false), style = style, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis,
            color = { lerp(rest, chosen, share().coerceIn(0f, 1f)) },
            autoSize = if (large) TextAutoSize.StepBased(minFontSize = style.fontSize * 0.6f, maxFontSize = style.fontSize) else null,
        )
        if (dot) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier.size(8.dp).background(cs.error, CircleShape)
                    .semantics { dotNote?.let { contentDescription = it } },
            )
        }
    }
}

/** От този мащаб на шрифта надписите на превключвателя могат да се смалят. */
private const val LARGE_SWITCH_FONT = 1.3f

/** Мястото на отметката: расте и се свива с [share], а самата тя изплува от надписа. */
private fun Modifier.checkSlot(share: () -> Float): Modifier = layout { measurable, constraints ->
    val icon = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
    val s = share().coerceIn(0f, 1f)
    layout(((icon.width + CheckGap.roundToPx()) * s).roundToInt(), icon.height) {
        icon.placeWithLayer(0, 0) {
            alpha = s
            scaleX = s
            scaleY = s
            transformOrigin = TransformOrigin(0f, 0.5f)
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
    locked: Boolean = false,
) {
    // Колкото самата карта ([MemberCardFace]) — по-голямото заобляне би отрязало ъглите ѝ.
    val shape = MaterialTheme.shapes.medium
    val openLabel = stringResource(R.string.hub37_show_qr)
    val touch = when {
        front -> Modifier.clip(shape).clickable(onClickLabel = openLabel, role = Role.Button, onClick = onOpen)
            .then(if (onSwap != null) Modifier.walletSwapAction(onSwap) else Modifier)
        onSwap != null -> Modifier.walletBackCard(onSwap)
        else -> Modifier
    }
    Box(modifier.fillMaxWidth().padding(horizontal = ScreenGutter).then(touch)) {
        val card = ui.card
        if (locked) {
            MemberCardLockedFace(if (front) Modifier.sharedBoundsKey(MEMBER_CARD_KEY) else Modifier)
        } else if (card != null) {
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
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().heightIn(min = MemberSkeletonHeight).clearAndSetSemantics { contentDescription = loading },
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(20.dp)) {
            Text(loading, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        }
    }
}

private val MemberSkeletonHeight = 196.dp

/**
 * Съдържанието под членската карта (когато е отпред или сама) — без повторения: един ред за вноса, а
 * към QR кода води самата карта. [qrHint] — подсказката „Докосни за QR кода“ (в портфейла; сама
 * картата носи своята веднага под себе си).
 */
@Composable
internal fun MemberSection(ui: MemberHubUi, navigate: (String) -> Unit, modifier: Modifier = Modifier, qrHint: Boolean = true) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (qrHint) MemberQrHint(onOpen = { navigate(Routes.MEMBER_CARD) })
        MemberDuesLine(ui, onOpen = { navigate(Routes.MEMBER_DUES) })
    }
}

/**
 * „Докосни за QR кода“ — под членската карта: казва, че картата се докосва, и сама води на същото
 * място (поне 48 dp), за да се намира лесно.
 */
@Composable
internal fun MemberQrHint(onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.hub38_tap_for_qr)
    Box(modifier.fillMaxWidth().padding(horizontal = ScreenGutter), contentAlignment = Alignment.Center) {
        TextButton(onClick = onOpen, modifier = Modifier.heightIn(min = 48.dp)) {
            Icon(Icons.Outlined.QrCode2, null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        }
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
    // Срокът — само докато не е минал („до 31 декември“ през януари обърква); кратката дата не се пренася.
    val ahead = dues?.deadline?.takeIf { !deadlinePassed(it, LocalAppContainer.current.clock.today()) }
    val deadline = Formatters.shortDate(LocalContext.current, ahead)
    return if (deadline != null) stringResource(R.string.hub37_dues_until, year, deadline)
    else stringResource(R.string.member_dues_unpaid_for, year)
}

/** Минал ли е срокът [deadline] (нечетима дата — не). */
private fun deadlinePassed(deadline: String?, today: LocalDate): Boolean = LoanDueCalculator.parse(deadline)?.isBefore(today) == true

/**
 * Единственият ред за вноса: „Вносът за 2026 е платен“ (с отметка) или „Вносът за 2026 — до
 * 31.12.2026“ (кехлибарено) със сумата и „виж как да платиш“; неплатени минали години — отдолу (и
 * тогава редът е червеникав, дори текущата да е платена). Цветът винаги е с икона и текст. Докосване → „Членски внос“; докато данните не са
 * известни — „Членски внос“ с обяснение, за да се стига до екрана винаги. Данните са запазените
 * (без отделна заявка).
 */
@Composable
private fun MemberDuesLine(ui: MemberHubUi, onOpen: () -> Unit) {
    val text = memberDuesText(ui)
    val overdue = ui.dues?.overdueYears?.takeIf { it.isNotEmpty() }?.sorted()?.joinToString(", ")
    val attention = text != null && (ui.duesUnpaid || overdue != null)
    val bulgarian = Formatters.isBulgarian(LocalContext.current)
    val notes = buildList {
        if (text == null) add(stringResource(R.string.hub37_dues_desc))
        ui.dues?.takeIf { ui.duesUnpaid }?.let { add(stringResource(R.string.hub38_dues_amount, formatAmount(it.amount, it.currency, bulgarian))) }
        overdue?.let { add(stringResource(R.string.member_dues_overdue_years, it)) }
    }
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val ext = LocalExtendedColors.current
    val late = overdue != null || (ui.duesUnpaid && deadlinePassed(ui.dues?.deadline, LocalAppContainer.current.clock.today()))
    val tone = if (late) ext.bad else ext.warn
    Surface(
        onClick = onOpen,
        shape = shape,
        color = if (attention) tone.copy(alpha = STATUS_PILL_ALPHA).compositeOver(cs.surfaceContainerLow) else cs.surfaceContainerLow,
        border = cardBorder(),
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenGutter).darkTopHighlight(shape).nightCloth(shape)
            .semantics { role = Role.Button },
    ) {
        Row(Modifier.heightIn(min = 56.dp).padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                when {
                    text == null -> FolkIcons.Membership
                    late -> Icons.Outlined.ErrorOutline
                    attention -> Icons.Outlined.EventAvailable
                    else -> Icons.Outlined.CheckCircle
                },
                null, tint = if (attention) tone else ext.gold, modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(text ?: stringResource(R.string.member_dues_title), style = MaterialTheme.typography.titleSmall)
                notes.forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp)) }
            }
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
