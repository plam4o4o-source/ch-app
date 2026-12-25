package org.chyavorec.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.core.ScrollAwayBar

/**
 * Долната лента с разделите, която се отдръпва надолу, докато се превърта дълъг списък, и се връща
 * веднага при превъртане нагоре, в началото и в края на списъка, при смяна на екрана и когато
 * съдържанието стане късо. Правилата са в [ScrollAwayBar]; тук — връзката с екрана.
 *
 * Кой участва: екран, минаващ под лентата ([LocalUnderBottomBar]), с [HideBottomBarOnScroll] за
 * списъка си. Списъкът има постоянен отстъп отдолу колкото лентата ([underBarPadding]), а тя се мести
 * само в слоя си ([slidingBottomBar]) — при превъртане нищо не се мери наново.
 *
 * Не се крие ([allowed]) при намалено движение, с TalkBack (или друга услуга с изследване чрез
 * докосване) и докато се работи с клавиатура или D-pad: тогава и списъците свършват над нея, както
 * останалите екрани, за да не остане под нея избран ред.
 */
@Stable
class BottomBarAutoHide internal constructor(allowed: Boolean) {
    private val rule = ScrollAwayBar()
    internal val shift = Animatable(0f)
    internal var barHeight by mutableIntStateOf(0)
    private var list: LazyListState? = null
    internal var density: Density = Density(1f)
    internal var tabShown = false

    /** Може ли изобщо да се крие сега. */
    var allowed by mutableStateOf(allowed)
        internal set

    /** Лентата е отдръпната (или тъкмо се отдръпва). */
    var hidden by mutableStateOf(false)
        private set

    fun show() {
        rule.show()
        hidden = false
    }

    /** Списъкът на екрана; `null` — няма дълъг списък и превъртането не мести лентата. */
    internal fun attach(state: LazyListState) {
        list = state
    }

    internal fun detach(state: LazyListState) {
        if (list !== state) return
        list = null
        // Отворена е книга: лентата вече си отива с екрана — да не изскочи за миг.
        if (tabShown) show()
    }

    /** Превъртането още преди лентата отгоре и списъка да са взели своето — нагоре лентата се връща веднага. */
    val connection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val state = list
            if (state != null && available.y != 0f) {
                val down = -available.y / density.density
                hidden = rule.onScroll(down, mayHide = allowed && tabShown && state.longAhead())
            }
            return Offset.Zero
        }
    }

    internal suspend fun animate(reduced: Boolean) {
        snapshotFlow { hidden }.collectLatest { h ->
            val target = if (h) 1f else 0f
            if (reduced) shift.snapTo(target) else shift.animateTo(target, tween(AppMotion.ShortMs, easing = AppMotion.StandardEasing))
        }
    }
}

/** За самата лента: отдръпва се цялата, с отстъпа за системната навигация в нея. */
internal fun Modifier.slidingBottomBar(bar: BottomBarAutoHide): Modifier = this
    .onSizeChanged { bar.barHeight = it.height }
    .graphicsLayer { translationY = bar.shift.value * size.height }

/** За нещо точно над лентата (известие, „Няма интернет връзка“): слиза с нея, но не под системната навигация. */
@Composable
internal fun Modifier.followBottomBar(bar: BottomBarAutoHide): Modifier {
    val navigation = WindowInsets.navigationBars
    return graphicsLayer { translationY = bar.shift.value * (bar.barHeight - navigation.getBottom(this)).coerceAtLeast(0) }
}

/** Списъкът вече е превъртян, а надолу има още достатъчно, за да си струва лентата да се отдръпне. */
private fun LazyListState.longAhead(): Boolean {
    if (!canScrollBackward || !canScrollForward) return false
    val info = layoutInfo
    return ScrollAwayBar.enoughLeft(info.visibleItemsInfo.lastOrNull()?.index ?: -1, info.totalItemsCount)
}

/** [tabShown] — отпред е раздел (с лента), а не екран над него. */
@Composable
internal fun rememberBottomBarAutoHide(tabShown: Boolean): BottomBarAutoHide {
    val reduced = rememberReducedMotion()
    val exploring = rememberIsTouchExplorationEnabled()
    val touch = LocalInputModeManager.current.inputMode == InputMode.Touch
    val allowed = !reduced && !exploring && touch
    val bar = remember { BottomBarAutoHide(allowed) }
    val density = LocalDensity.current
    SideEffect {
        bar.density = density
        bar.tabShown = tabShown
        bar.allowed = allowed
        if (!allowed) bar.show()
    }
    LaunchedEffect(bar, reduced) { bar.animate(reduced) }
    return bar
}

/** Без отстъп за лента. */
val NoBarPadding: PaddingValues = PaddingValues(0.dp)

/**
 * Отстъпът за долната лента, която стои над съдържанието на екрана (виж [BottomBarAutoHide]). Нула —
 * екранът и така свършва над лентата (или лентата е отстрани) и няма от какво да отстъпва.
 */
val LocalUnderBottomBar = compositionLocalOf { NoBarPadding }

/** Лентата, ако може да се отдръпва; `null` — екран извън корена (тест) или странична лента. */
val LocalBottomBarAutoHide = compositionLocalOf<BottomBarAutoHide?> { null }

/** Превъртането на [state] (дълъг списък на раздел) отдръпва и връща долната лента, докато е в композицията. */
@Composable
fun HideBottomBarOnScroll(state: LazyListState) {
    val bar = LocalBottomBarAutoHide.current ?: return
    DisposableEffect(bar, state) {
        bar.attach(state)
        onDispose { bar.detach(state) }
    }
    // Началото и краят на списъка, и късият списък (ново търсене, филтър) — лентата е на мястото си.
    LaunchedEffect(bar, state) {
        snapshotFlow { state.canScrollForward && state.canScrollBackward }.collect { between -> if (!between) bar.show() }
    }
}

/** Отстъпите на списък: дадените и отдолу още колкото лентата над него ([LocalUnderBottomBar]). */
@Composable
fun underBarPadding(start: Dp = 0.dp, top: Dp = 0.dp, end: Dp = 0.dp, bottom: Dp = 0.dp): PaddingValues {
    val bar = LocalUnderBottomBar.current
    return remember(bar, start, top, end, bottom) { UnderBarPadding(bar, PaddingValues(start, top, end, bottom)) }
}

/** Отстъпът на лентата се чете при мерене (не при композиция) — както от Scaffold. */
private class UnderBarPadding(private val bar: PaddingValues, private val own: PaddingValues) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp = own.calculateLeftPadding(layoutDirection)
    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp = own.calculateRightPadding(layoutDirection)
    override fun calculateTopPadding(): Dp = own.calculateTopPadding()
    override fun calculateBottomPadding(): Dp = own.calculateBottomPadding() + bar.calculateBottomPadding()
}

/** Известие (snackbar) на екран, минаващ под лентата: над нея, а отдръпне ли се тя — слиза с нея. */
@Composable
fun Modifier.aboveBottomBar(): Modifier {
    val padded = padding(LocalUnderBottomBar.current)
    val bar = LocalBottomBarAutoHide.current ?: return padded
    return padded.followBottomBar(bar)
}
