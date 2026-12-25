package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.Emblem
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.LimitFontScale
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.rememberIsTouchExplorationEnabled
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.swipeIsNotATap
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.FolkTokens
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.MemberCardColors
import kotlin.math.roundToInt

/*
 * Вълна 38 „hub“: когато картите отгоре в „Моето“ се превъртят извън екрана, под лентата застава
 * тясна „малка карта“ на предната — цветът ѝ, името и икона на баркод или QR код. Едно докосване
 * отваря същото като голямата. Тя излиза изпод лентата заедно с превъртането (стойността се чете
 * само в графичния слой — без рекомпозиция на кадър). На нея няма номер, нито самия код.
 */

/** Изминатото превъртане, за което малката карта излиза (последната ивица от голямата). */
private val MiniReveal = 56.dp

/** За тестовете: малката карта. */
internal const val MINI_CARD_TAG = "my-mini-card"

/**
 * Колко се е показала малката карта (0 — скрита, 1 — цяла). [cardsEnd] — долният ръб на картите в
 * превъртаното съдържание (0 — няма карти); [range] — за колко пиксела преди него излиза. Ако
 * съдържанието е по-късо и картите не могат да излязат от екрана, малка карта няма. [snap] — без
 * междинни положения (намалено движение, TalkBack).
 */
internal fun miniCardFraction(scroll: Int, maxScroll: Int, cardsEnd: Int, range: Float, snap: Boolean): Float = when {
    cardsEnd <= 0 || maxScroll < cardsEnd -> 0f
    snap || range <= 0f -> if (scroll >= cardsEnd) 1f else 0f
    else -> ((scroll - (cardsEnd - range)) / range).coerceIn(0f, 1f)
}

/**
 * Положението на малката карта: къде свършват картите в съдържанието ([content] и [cards] — на
 * колоната и на картите) и колко е превъртяно. Местата се записват само при подреждане.
 */
@Stable
internal class HubMiniCardState(val scroll: ScrollState, private val range: Float) {
    private var contentTop by mutableIntStateOf(0)
    private var cardsBottom by mutableIntStateOf(0)

    /** Без междинни положения — виж [miniCardFraction]. */
    var snap by mutableStateOf(false)
        internal set

    /** Височината на лентата с малката карта (px) — расте с шрифта. */
    var height by mutableIntStateOf(0)
        internal set

    /** На колоната, в която са картите (последен в нейната верига — след отстъпите ѝ). */
    val content: Modifier = Modifier.onPlaced { contentTop = it.positionInParent().y.roundToInt() }

    /** На самите карти (пръв във веригата им — преди появяването, което ги измества). */
    val cards: Modifier = Modifier.onPlaced { cardsBottom = (it.positionInParent().y + it.size.height).roundToInt() }

    val fraction: Float
        get() = miniCardFraction(scroll.value, scroll.maxValue, if (cardsBottom > 0) contentTop + cardsBottom else 0, range, snap)

    /** Показва ли се (и отчасти) — сменя се само на границата, не на всеки кадър. */
    val shown: Boolean by derivedStateOf { fraction > 0f }

    /** Колко от горния край на съдържанието покриват малката карта и останалите горе раздели (px). */
    val covered: Int get() = (if (shown) height else 0) + (if (tabsPinned) tabsHeight else 0)

    // ── Редът с разделите ([HubTabRow]) ──
    private var tabsTop by mutableIntStateOf(0)
    private var tabsHeight by mutableIntStateOf(0)

    /** Видимата височина на превъртаното съдържание (px). */
    var viewport by mutableIntStateOf(0)
        internal set

    /** Включен е екранен четец: малката карта си има място, а разделите вървят със съдържанието. */
    var screenReader by mutableStateOf(false)
        internal set

    /** На реда с разделите (преди отместването му). */
    val tabs: Modifier = Modifier.onPlaced {
        tabsTop = it.positionInParent().y.roundToInt()
        tabsHeight = it.size.height
    }

    private val tabsY: Int get() = contentTop + tabsTop

    /**
     * С колко е отместен редът с разделите, за да остане горе — на мястото си под цялата малка карта
     * още докато тя излиза (иначе тя би го избутвала надолу).
     */
    val tabsShift: Float get() = if (screenReader || tabsHeight == 0) 0f else pinnedShift(scroll.value, tabsY, height)

    /** Стои ли редът горе — сменя се само на границата. */
    val tabsPinned: Boolean by derivedStateOf { tabsShift > 0f }

    /** Колко място има под реда с разделите — толкова е най-малката височина на раздел. */
    val roomBelowTabs: Int get() = (viewport - tabsHeight).coerceAtLeast(0)

    /** Докъде да се върне превъртането при смяна на раздел: редът е горе, а новият раздел — от началото си. */
    fun tabStart(): Int = if (tabsPinned) tabStartScroll(tabsY - height, contentTop + cardsBottom, range).coerceIn(0, scroll.value) else scroll.value
}

/**
 * Отместването на ред, който в съдържанието е на [top], а трябва да остане на [covered] под горния
 * край на видимото, щом при превъртане [scroll] би излязъл над него.
 */
internal fun pinnedShift(scroll: Int, top: Int, covered: Int): Float = (scroll + covered - top).coerceAtLeast(0).toFloat()

/**
 * Превъртането, при което редът с разделите е точно на мястото си горе ([pinned]). Ако там малката
 * карта още не е излязла цялата (картите свършват на [cardsEnd]), — съвсем малко по-нагоре, където
 * изобщо я няма: не остава наполовина.
 */
internal fun tabStartScroll(pinned: Int, cardsEnd: Int, range: Float): Int =
    if (pinned >= cardsEnd) pinned else minOf(pinned, (cardsEnd - range).toInt())

/** За тестовете: превъртаното съдържание на „Моето“. */
internal const val HUB_CONTENT_TAG = "my-hub-content"

/** [talkBack] — включен е екранен четец (тогава картата не се плъзга, а съдържанието ѝ прави място). */
@Composable
internal fun rememberHubMiniCard(scroll: ScrollState, talkBack: Boolean = rememberIsTouchExplorationEnabled()): HubMiniCardState {
    val range = with(LocalDensity.current) { MiniReveal.toPx() }
    val snap = rememberReducedMotion() || talkBack
    val state = remember(scroll, range) { HubMiniCardState(scroll, range) }
    SideEffect {
        state.snap = snap
        state.screenReader = talkBack
    }
    return state
}

/**
 * Превъртаната колона на „Моето“. Елемент, който получава фокус от клавиатурата, се довежда под
 * малката карта и разделите, а не зад тях: горният край на видимото е с толкова по-надолу, колкото
 * покриват.
 * Хоризонталните редове вътре (кориците) остават с обичайното си поведение.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun HubScrollColumn(mini: HubMiniCardState, content: @Composable ColumnScope.() -> Unit) {
    val usual = LocalBringIntoViewSpec.current
    val belowMini = remember(usual, mini) {
        object : BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
                val top = mini.covered
                return usual.calculateScrollDistance(offset - top, size, containerSize - top)
            }
        }
    }
    CompositionLocalProvider(LocalBringIntoViewSpec provides belowMini) {
        Column(Modifier.fillMaxSize().onSizeChanged { mini.viewport = it.height }.testTag(HUB_CONTENT_TAG).verticalScroll(mini.scroll)) {
            CompositionLocalProvider(LocalBringIntoViewSpec provides usual) { content() }
        }
    }
}

/**
 * Малката карта на предната карта: [member] — членската (зелена, QR код), иначе читателската
 * (мастило и бордо, баркод). [name] — името на картата (`null` — още не е заредено). Плъзгане по
 * нея превърта съдържанието, а докато то още се движи, докосване само го спира. За TalkBack е
 * преди съдържанието, което покрива.
 */
@Composable
internal fun BoxScope.HubMiniCard(state: HubMiniCardState, member: Boolean, name: String?, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    if (!state.shown) return
    val cs = MaterialTheme.colorScheme
    val open by rememberUpdatedState(onOpen)
    val line = cs.outlineVariant.copy(alpha = 0.6f)
    Box(
        modifier.align(Alignment.TopCenter).fillMaxWidth().clipToBounds()
            .semantics { isTraversalGroup = true; traversalIndex = -1f },
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .onSizeChanged { state.height = it.height }
                .graphicsLayer { translationY = (state.fraction - 1f) * size.height }
                .background(cs.surface)
                .drawBehind {
                    val h = 1.dp.toPx()
                    drawRect(line, topLeft = Offset(0f, size.height - h), size = Size(size.width, h))
                }
                .scrollable(state.scroll, Orientation.Vertical, reverseDirection = true)
                .padding(top = 4.dp, bottom = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Докосването важи само когато картата е цялата на мястото си.
            MiniCardFace(member, name, onClick = { if (state.fraction >= 1f && !state.scroll.isScrollInProgress) open() })
        }
    }
}

@Composable
private fun MiniCardFace(member: Boolean, name: String?, onClick: () -> Unit) {
    val dark = LocalExtendedColors.current.isDark
    val shape = MaterialTheme.shapes.small
    val brush = if (member) Brush.linearGradient(if (dark) MemberCardColors.ForestDark else MemberCardColors.Forest) else LibraryCardBrush
    val openLabel = stringResource(if (member) R.string.hub37_show_qr else R.string.card_show)
    Row(
        Modifier
            .widthIn(max = HubMaxWidth).fillMaxWidth().padding(horizontal = ScreenGutter)
            .testTag(MINI_CARD_TAG)
            .swipeIsNotATap()
            .clip(shape)
            .background(brush)
            .border(FolkTokens.BorderWidth, Brand.Gold.copy(alpha = FolkTokens.GOLD_BORDER_ALPHA), shape)
            .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LimitFontScale(1.3f) {
            Emblem(30.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(if (member) R.string.member_card_title else R.string.my_card).uppercase(), color = Brand.GoldLight,
                    style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                name?.takeIf { it.isNotBlank() }?.let {
                    Text(it, color = Brand.Parchment, fontFamily = Cormorant, fontSize = 19.sp, lineHeight = 22.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.width(10.dp))
            // Само знак какво ще се отвори — без самия код.
            Box(Modifier.size(38.dp).background(Brand.Parchment, MaterialTheme.shapes.extraSmall), contentAlignment = Alignment.Center) {
                Icon(if (member) Icons.Outlined.QrCode2 else FolkIcons.Barcode, null, tint = Brand.Ink, modifier = Modifier.size(26.dp))
            }
        }
    }
}
