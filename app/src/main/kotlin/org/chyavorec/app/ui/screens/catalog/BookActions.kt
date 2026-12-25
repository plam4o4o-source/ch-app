package org.chyavorec.app.ui.screens.catalog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.BookmarkIcon
import org.chyavorec.app.ui.components.ButtonMinHeight
import org.chyavorec.app.ui.components.HapticSignature
import org.chyavorec.app.ui.components.LocalConfetti
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.ProminentButtonMinHeight
import org.chyavorec.app.ui.components.rememberAppHaptics
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.rememberSuccessFeedback
import org.chyavorec.app.ui.components.showAnimated
import org.chyavorec.app.ui.screens.my.bookWantToReadViewModel
import org.chyavorec.app.ui.screens.my.rememberNotifyRequest
import org.chyavorec.app.ui.screens.my.showUndo
import org.chyavorec.app.ui.screens.my.stateChange
import org.chyavorec.app.ui.theme.AppMotion
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.domain.model.CatalogBook

/** Главното действие на страницата на книгата — едно, според състоянието. */
internal enum class BookPrimaryAction {
    /** Вече заявена от този телефон — изключеното „Заявена“ с обяснение. */
    HELD,
    /** Библиотечният сървър приема заявки и книгата е на рафта — „Заяви книгата“. */
    HOLD,
    /** Иначе (гост, без заявки, не е на рафта, без връзка) — „Искам да прочета“. */
    WANT_TO_READ,
}

/**
 * Какво има под заглавката: [primary] и второстепенните — нищо не изчезва, само се подрежда.
 * [wantSecondary] — „Искам да прочета“ е второстепенно (главното е заявката); [askAndNotify] —
 * свързаната двойка „Попитай“ + „Кажи ми“ (не е на рафта и друг екземпляр също няма);
 * [notifyWhileOn] — само включеното „Кажи ми“ (друг екземпляр е на рафта, известието е за този инв. №).
 */
internal data class BookActionPlan(
    val primary: BookPrimaryAction,
    val wantSecondary: Boolean,
    val askAndNotify: Boolean,
    val notifyWhileOn: Boolean,
)

internal fun bookActionPlan(canHold: Boolean, held: Boolean, onShelf: Boolean, othersOnShelf: Int): BookActionPlan {
    val primary = when {
        canHold && held -> BookPrimaryAction.HELD
        canHold && onShelf -> BookPrimaryAction.HOLD
        else -> BookPrimaryAction.WANT_TO_READ
    }
    return BookActionPlan(
        primary = primary,
        wantSecondary = primary != BookPrimaryAction.WANT_TO_READ,
        askAndNotify = !onShelf && othersOnShelf == 0,
        notifyWhileOn = !onShelf && othersOnShelf > 0,
    )
}

/** Пълното и вътрешното заобляне на свързаните бутони (като [org.chyavorec.app.ui.components.ConnectedButtonGroup]). */
private val Full = 24.dp
private val Inner = 8.dp
private val InnerPressed = 4.dp
private val ConnectedGap = 3.dp

/** Главното действие е малко по-високо от второстепенните. */
internal val BookPrimaryMinHeight = ProminentButtonMinHeight

/** Мястото на бутон в свързаната група: кои външни ъгли са напълно заоблени. */
internal data class ConnectedSlot(val start: Boolean, val end: Boolean, val top: Boolean, val bottom: Boolean) {
    companion object {
        /** Самостоятелен бутон — хапче. */
        val Alone = ConnectedSlot(start = true, end = true, top = true, bottom = true)
        fun of(index: Int, count: Int, horizontal: Boolean): ConnectedSlot {
            val first = index == 0
            val last = index == count - 1
            return if (horizontal) ConnectedSlot(start = first, end = last, top = true, bottom = true)
            else ConnectedSlot(start = true, end = true, top = first, bottom = last)
        }
    }
}

/**
 * Формата на бутона в групата: външните ъгли — пълни, вътрешните — малки; натиснатият ги
 * „стяга“, включеният ([checked]) става изцяло кръгъл. При намалено движение — без анимация.
 */
@Composable
private fun connectedShape(slot: ConnectedSlot, checked: Boolean, pressed: Boolean): Shape {
    val reduced = rememberReducedMotion()
    val spec: AnimationSpec<Dp> = if (reduced) snap() else AppMotion.fastSpatial()
    val inner = when {
        checked -> Full
        pressed -> InnerPressed
        else -> Inner
    }
    fun corner(outer: Boolean) = if (outer) Full else inner
    val topStart by animateDpAsState(corner(slot.start && slot.top), spec, label = "ts")
    val topEnd by animateDpAsState(corner(slot.end && slot.top), spec, label = "te")
    val bottomStart by animateDpAsState(corner(slot.start && slot.bottom), spec, label = "bs")
    val bottomEnd by animateDpAsState(corner(slot.end && slot.bottom), spec, label = "be")
    return RoundedCornerShape(topStart, topEnd, bottomEnd, bottomStart)
}

/** Цветовете на бутона (с преливане; при намалено движение — веднага). */
@Composable
private fun animatedColors(container: Color, content: Color): Pair<Color, Color> {
    val reduced = rememberReducedMotion()
    val spec: AnimationSpec<Color> = if (reduced) snap() else AppMotion.defaultEffects()
    val c by animateColorAsState(container, spec, label = "action-bg")
    val f by animateColorAsState(content, spec, label = "action-fg")
    return c to f
}

/**
 * Иконата и надписът на бутон — центрирани, до два реда по думи при едър шрифт (тогава и
 * подравнени в средата; на един ред — без, иначе оформлението „прелива“ фалшиво).
 * [spoken] = false — надписът не е текст за TalkBack (бутонът има свое име).
 */
@Composable
private fun ActionLabel(icon: @Composable () -> Unit, text: String, color: Color, modifier: Modifier = Modifier, spoken: Boolean = true) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        icon()
        Spacer(Modifier.width(8.dp))
        val twoLines = LocalDensity.current.fontScale >= 1.3f
        val style = MaterialTheme.typography.labelLarge
        // Смалява се най-много до 0.8× (както беше хапчето „Искам да прочета“): на един ред
        // разредката иначе може да пренесе последната буква и надписът да се отреже.
        BasicText(
            text, style = style.copy(color = color, textAlign = if (twoLines) TextAlign.Center else TextAlign.Unspecified),
            maxLines = if (twoLines) 2 else 1, overflow = TextOverflow.Ellipsis,
            autoSize = TextAutoSize.StepBased(minFontSize = style.fontSize * 0.8f, maxFontSize = style.fontSize, stepSize = 0.25.sp),
            modifier = if (spoken) Modifier else Modifier.clearAndSetSemantics { },
        )
    }
}

/**
 * „Искам да прочета“. Главно ([prominent]): плътно в основния цвят, а запазено — тонално (свършено е).
 * Второстепенно (в групата): тонално, а запазено — плътно (като включен бутон от свързаната група).
 * За TalkBack — избираемо (Role.Checkbox), както беше хапчето; панделката „пада“ при запазване.
 */
@Composable
internal fun BookWantToReadButton(
    book: CatalogBook,
    snackbar: SnackbarHostState,
    modifier: Modifier = Modifier,
    prominent: Boolean = true,
    slot: ConnectedSlot = ConnectedSlot.Alone,
) {
    val vm = bookWantToReadViewModel(book.inv)
    val saved by vm.saved.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    val haptic = LocalHapticFeedback.current
    val success = rememberSuccessFeedback(HapticSignature.STITCH)
    // При първата книга — само вибрацията (конфетито е голямото, за постижение).
    val haptics = rememberAppHaptics()
    val firstSuccess = { haptics.play(HapticSignature.STITCH) }
    val confetti = LocalConfetti.current
    val isSaved = saved != null
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scheme = MaterialTheme.colorScheme
    val filled = if (prominent) !isSaved else isSaved
    val (container, content) = animatedColors(
        if (filled) scheme.primary else scheme.primaryContainer,
        if (filled) scheme.onPrimary else scheme.onPrimaryContainer,
    )
    val shape = connectedShape(slot, checked = !prominent && isSaved, pressed = pressed)
    ActionLabel(
        icon = {
            BookmarkIcon(
                isSaved, contentDescription = null, tint = content, modifier = Modifier.size(18.dp),
                savedIcon = Icons.Outlined.Bookmark, unsavedIcon = Icons.Outlined.BookmarkBorder,
            )
        },
        text = stringResource(R.string.want_title),
        color = content,
        modifier = modifier
            .heightIn(min = if (prominent) BookPrimaryMinHeight else ButtonMinHeight)
            .clip(shape)
            .background(container)
            .selectable(isSaved, interactionSource = interaction, indication = ripple(), role = Role.Checkbox) {
                // Добавянето е успех — вибрацията (и конфетито) идват, щом книгата е записана.
                if (isSaved) haptic.performHapticFeedback(HapticFeedbackType.ToggleOff)
                vm.toggle(book) { removed, first ->
                    if (removed == null && first) {
                        // Първата книга в списъка изобщо — постижение: голямото конфети, веднъж.
                        firstSuccess()
                        confetti?.celebrate(fromTap = true)
                    } else if (removed == null) {
                        success()
                    }
                    scope.launch {
                        snackbar.currentSnackbarData?.dismiss()
                        if (removed == null) {
                            // Книгата прелита и застава на рафта в снекбара (Lottie, веднъж) — добавена е в списъка.
                            val message = if (first) R.string.want_first_added else R.string.want_added
                            snackbar.showAnimated(resources.getString(message), LottieSpec.BOOK_SHELF)
                        } else if (snackbar.showUndo(resources.getString(R.string.want_removed, removed.title), resources)) {
                            vm.restore(removed)
                        }
                    }
                }
            }
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

/**
 * „Попитай“ (библиотеката) — тонален бутон от двойката; отваря листа с телефона и имейла.
 * Видимият надпис е краткият, името за TalkBack — пълното „Попитай библиотеката“ (съдържа видимия).
 */
@Composable
internal fun BookAskButton(onClick: () -> Unit, modifier: Modifier = Modifier, slot: ConnectedSlot = ConnectedSlot.Alone) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scheme = MaterialTheme.colorScheme
    val name = stringResource(R.string.book_ask_library)
    ActionLabel(
        icon = { Icon(Icons.Outlined.Call, null, tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp)) },
        text = stringResource(R.string.book_ask_short),
        color = scheme.onPrimaryContainer,
        spoken = false,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(connectedShape(slot, checked = false, pressed = pressed))
            .background(scheme.primaryContainer)
            .clickable(interactionSource = interaction, indication = ripple(), role = Role.Button, onClick = onClick)
            // Пълното име вместо краткия надпис (той не се чете отделно).
            .semantics { contentDescription = name }
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

/**
 * „Кажи ми, когато е на рафта“ — превключвател (за TalkBack — Switch с едно и също име;
 * състоянието казва превключвателят, не смененият надпис). Изключен — тонален, включен — плътен
 * и изцяло кръгъл в двойката (като в свързаната група), сам — тонален със звънеца „звъни“;
 * изключването може да се отмени от снекбара.
 * [onlyWhileOn] — само ако известието вече е включено (друг екземпляр е на рафта, но
 * включеното известие трябва да може да се изключи и оттук); след изключване остава до излизане.
 */
@Composable
internal fun BookNotifyButton(
    book: CatalogBook,
    snackbar: SnackbarHostState,
    modifier: Modifier = Modifier,
    onlyWhileOn: Boolean = false,
    slot: ConnectedSlot = ConnectedSlot.Alone,
) {
    val vm = bookWantToReadViewModel(book.inv)
    val saved by vm.saved.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    val haptic = LocalHapticFeedback.current
    val requestNotify = rememberNotifyRequest(snackbar)
    val on = saved?.notifyWhenAvailable == true
    var wasOn by rememberSaveable(book.inv) { mutableStateOf(false) }
    LaunchedEffect(on) { if (on) wasOn = true }
    if (onlyWhileOn && !on && !wasOn) return
    val reduced = rememberReducedMotion()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scheme = MaterialTheme.colorScheme
    // В двойката включеният е плътен (като в свързаната група); сам (друг екземпляр е на рафта) —
    // остава тонален: не бива да изглежда като главното действие над него.
    val filled = on && slot != ConnectedSlot.Alone
    val (container, content) = animatedColors(
        if (filled) scheme.primary else scheme.primaryContainer,
        if (filled) scheme.onPrimary else scheme.onPrimaryContainer,
    )
    val name = stringResource(R.string.want_notify)
    Row(
        modifier
            .heightIn(min = 48.dp)
            .clip(connectedShape(slot, checked = on, pressed = pressed))
            .background(container)
            .toggleable(value = on, interactionSource = interaction, indication = ripple(), role = Role.Switch) { turnOn ->
                if (turnOn) {
                    requestNotify { haptic.performHapticFeedback(HapticFeedbackType.ToggleOn); vm.setNotify(book, true) }
                } else {
                    haptic.performHapticFeedback(HapticFeedbackType.ToggleOff)
                    val before = saved
                    vm.setNotify(book, false)
                    scope.launch {
                        if (snackbar.showUndo(resources.getString(R.string.want_notify_unset), resources) && before != null) vm.restore(before)
                    }
                }
            }
            .semantics { contentDescription = name }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        AnimatedContent(on, transitionSpec = { stateChange(reduced) }, label = "notify") { isOn ->
            // Видимият надпис се сменя; екранният четец казва името и състоянието.
            ActionLabel(
                icon = {
                    Icon(
                        if (isOn) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsNone, null,
                        tint = content, modifier = Modifier.size(18.dp),
                    )
                },
                text = stringResource(if (isOn) R.string.book_notify_short_on else R.string.book_notify_short),
                color = content,
                spoken = false,
            )
        }
    }
}

/**
 * Свързана група от второстепенни действия: една до друга, ако надписите се събират (иначе —
 * една под друга, пак свързани). [labels] — видимите надписи (за мярката); [item] рисува i-тия
 * бутон с мястото му в групата.
 */
@Composable
internal fun ConnectedActions(
    labels: List<String>,
    modifier: Modifier = Modifier,
    item: @Composable (index: Int, slot: ConnectedSlot, modifier: Modifier) -> Unit,
) {
    if (labels.isEmpty()) return
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge
    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val count = labels.size
        val share = (maxWidth - ConnectedGap * (count - 1)) / count
        // Иконата (18) + празното (8) + отстъпите (2 × 16) + надписът на един ред.
        val horizontal = count == 1 || labels.all { label ->
            val text = with(density) { measurer.measure(label, style, maxLines = 1).size.width.toDp() }
            text + 58.dp <= share
        }
        if (horizontal) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ConnectedGap)) {
                labels.indices.forEach { i -> item(i, ConnectedSlot.of(i, count, horizontal = true), Modifier.weight(1f)) }
            }
        } else {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(ConnectedGap)) {
                labels.indices.forEach { i -> item(i, ConnectedSlot.of(i, count, horizontal = false), Modifier.fillMaxWidth()) }
            }
        }
    }
}

