package org.chyavorec.app.ui.components

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Rect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.chyavorec.app.ui.theme.AppMotion

/**
 * Флагът „намалено движение“, прочетен веднъж в корена ([observeReducedMotion]) и
 * подаден надолу — елементите на списъците не четат системните настройки поотделно.
 * `null` = не е подаден (preview, екран извън корена) → чете се на място.
 */
val LocalReducedMotion = staticCompositionLocalOf<Boolean?> { null }

internal fun readReducedMotion(context: android.content.Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

/**
 * Чете системната настройка и я следи, докато екранът е отворен (изключването на анимациите от
 * бързите настройки или от Достъпност не спира приложението), и при всяко връщане към приложението
 * (ON_RESUME) — за подаване в [LocalReducedMotion] веднъж близо до корена.
 */
@Composable
fun observeReducedMotion(): Boolean {
    val context = LocalContext.current
    var reduced by remember { mutableStateOf(readReducedMotion(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { reduced = readReducedMotion(context) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { reduced = readReducedMotion(context) }
        }
        val resolver = context.contentResolver
        resolver.registerContentObserver(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer)
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return reduced
}

/** Дали потребителят е изключил анимациите (Достъпност → „Премахване на анимациите“). */
@Composable
fun rememberReducedMotion(): Boolean {
    val provided = LocalReducedMotion.current
    if (provided != null) return provided
    val context = LocalContext.current
    return remember { readReducedMotion(context) }
}

/**
 * Екранният четец, следен веднъж в корена ([observeTouchExploration]) — всеки бутон с подсказка
 * ([AppTooltip]) пита за него. `null` = не е подаден → следи се на място.
 */
val LocalTouchExploration = staticCompositionLocalOf<Boolean?> { null }

/**
 * Дали е включен екранен четец с изследване чрез докосване (TalkBack). Тогава нищо не се сменя
 * само (въртележката), а контролите не се крият.
 */
@Composable
fun rememberIsTouchExplorationEnabled(): Boolean = LocalTouchExploration.current ?: observeTouchExploration()

/** Следи включването и изключването на екранния четец, докато екранът е отворен. */
@Composable
fun observeTouchExploration(): Boolean {
    val context = LocalContext.current
    val am = remember(context) { context.getSystemService(AccessibilityManager::class.java) }
    var enabled by remember(am) { mutableStateOf(am?.isTouchExplorationEnabled == true) }
    DisposableEffect(am) {
        val listener = AccessibilityManager.TouchExplorationStateChangeListener { enabled = it }
        am?.addTouchExplorationStateChangeListener(listener)
        onDispose { am?.removeTouchExplorationStateChangeListener(listener) }
    }
    return enabled
}

/**
 * Колко дълго вървят декоративните анимации (въртележката, анимациите в празните
 * екрани): ~30 s, после спират — иначе екранът, оставен отворен, рисува кадри без край
 * и харчи батерията. При намалено движение изобщо не тръгват.
 */
object MotionBudget {
    const val DECOR_MS = 30_000L
    /** Смяна на страницата във въртележката на „Начало“. */
    const val CAROUSEL_INTERVAL_MS = 6_000L

    /** Времето за [periodMs]-цикъл: цели цикли (поне един), колкото се побират в [budgetMs] — спира в края на цикъл. */
    fun loopMs(periodMs: Int, budgetMs: Long = DECOR_MS): Long {
        if (periodMs <= 0) return 0L
        return (budgetMs / periodMs).coerceAtLeast(1L) * periodMs
    }

    /** Колко пъти въртележката сменя страницата сама (5 по 6 s ≈ 30 s); с по-малко от 2 страници — нито веднъж. */
    fun carouselAdvances(itemCount: Int, intervalMs: Long = CAROUSEL_INTERVAL_MS, budgetMs: Long = DECOR_MS): Int =
        if (itemCount < 2 || intervalMs <= 0) 0 else (budgetMs / intervalMs).toInt()

    /**
     * Дали въртележката да превърти сама следващата страница: не при намалено движение,
     * с екранен четец ([screenReader] — страницата не се сменя под фокуса му), когато
     * приложението не е на преден план (не е RESUMED), след като бюджетът ([carouselAdvances])
     * е изчерпан и след като човекът я е поел ([taken]: докосване или фокус от клавиатурата).
     */
    fun carouselAutoAdvance(
        reduced: Boolean, taken: Boolean, resumed: Boolean, advancesDone: Int, itemCount: Int, screenReader: Boolean = false,
    ): Boolean = !reduced && !screenReader && !taken && resumed && advancesDone < carouselAdvances(itemCount)
}

/**
 * Плавно появяване на елемент от списък (fade + лек slide) с малко закъснение по
 * индекс. Изпълнява се веднъж за елемента (състоянието оцелява при скролиране) и
 * само за първите [maxStaggered] елемента — по-нататъшните се показват веднага.
 *
 * Евтино за списъците: при намалено движение не прави нищо; щом елементът се
 * е появил (или е извън първите), не добавя нищо към модификатора. Самата
 * анимация е [Modifier.Node] — стойността се чете само в слоя (без рекомпозиция
 * на всеки кадър). Променен [maxStaggered] след началото не прекъсва вече
 * започнала анимация.
 */
@Composable
fun Modifier.animateEntrance(index: Int, maxStaggered: Int = 10): Modifier {
    if (rememberReducedMotion()) return this
    var shown by rememberSaveable { mutableStateOf(index >= maxStaggered) }
    if (shown) return this
    return this then EntranceElement(delayMillis = index * AppMotion.StaggerMs.toLong(), onFinished = { shown = true })
}

private class EntranceElement(
    private val delayMillis: Long,
    private val onFinished: () -> Unit,
) : ModifierNodeElement<EntranceNode>() {
    override fun create() = EntranceNode(delayMillis, onFinished)
    override fun update(node: EntranceNode) {
        node.onFinished = onFinished
    }
    // Ламбдата пише в едно и също (запомнено) състояние — не участва в сравнението.
    override fun equals(other: Any?) = other is EntranceElement && other.delayMillis == delayMillis
    override fun hashCode() = delayMillis.hashCode()
    override fun InspectorInfo.inspectableProperties() {
        name = "animateEntrance"
        properties["delayMillis"] = delayMillis
    }
}

private class EntranceNode(private val delayMillis: Long, var onFinished: () -> Unit) : Modifier.Node(), LayoutModifierNode {
    private val progress = Animatable(0f)
    private val layer: GraphicsLayerScope.() -> Unit = {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * 22.dp.toPx()
    }

    override fun onAttach() {
        coroutineScope.launch {
            delay(delayMillis)
            progress.animateTo(1f, tween(AppMotion.MediumMs + AppMotion.QuickMs, easing = FastOutSlowInEasing))
            onFinished()
        }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) { placeable.placeWithLayer(0, 0, layerBlock = layer) }
    }
}

/* ---- Shared element преходи между списък и детайли (Navigation Compose) ---- */

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalNavAnimatedScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/**
 * false по време на смяна на раздел от долната лента: тогава екраните се сменят
 * по споделената ос X и „прелитащи“ корици/снимки между два раздела биха се
 * засекли с плъзгането (напр. една и съща книга в „Начало“ и „Каталог“).
 */
val LocalSharedTransitionsEnabled = compositionLocalOf { true }

/**
 * true за екран, който влиза с анимиран преход (навигация, „назад“ с бутон, смяна на раздел): в
 * първия си кадър той още е невидим (появява се с fadeIn от 0), затова част от съдържанието му
 * може да се построи кадър по-късно, без това да се види. false при жеста „назад“ (предишният
 * екран се вижда още в началото му), без анимации и извън навигацията. Не се сменя, докато
 * екранът е в композицията.
 */
val LocalEnteringUnseen = compositionLocalOf { false }

/**
 * Смяна на раздел от долната лента: false в първия кадър на входящия раздел, true от следващия.
 * Входящият раздел е невидим в началото на прехода (fadeIn със закъснение — axisEnter в
 * ChitalishteRoot), затова по-тежката част от съдържанието му може да се построи кадър по-късно,
 * без това да се види: два по-къси кадъра вместо един дълъг. Иначе (първото показване, назад,
 * жестът „назад“, без анимации) — true веднага. Състоянието на превъртане да е извън отложената
 * част (иначе празният първи кадър би го нулирал).
 */
@Composable
fun rememberTabContentReady(): Boolean {
    val defer = LocalSharedScope.current != null && !LocalSharedTransitionsEnabled.current && LocalEnteringUnseen.current
    var ready by remember { mutableStateOf(!defer) }
    if (!ready) LaunchedEffect(Unit) {
        withFrameNanos { }
        ready = true
    }
    return ready
}

/**
 * Пружинен преход на границите на shared element-а (леко „подскачане“ в края) —
 * при прекъснат жест „назад“ пружината естествено се връща без скок.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
internal val SpringBounds = BoundsTransform { _: Rect, _: Rect ->
    spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow, visibilityThreshold = Rect.VisibilityThreshold)
}

/**
 * Дали shared element преходите са активни тук: в навигацията, без „намалено
 * движение“ и не при смяна на раздел. Извън навигация (preview, тестове) — false.
 */
@Composable
fun sharedTransitionsActive(): Boolean {
    val reduced = rememberReducedMotion()
    return LocalSharedScope.current != null && LocalNavAnimatedScope.current != null &&
        LocalSharedTransitionsEnabled.current && !reduced
}

/**
 * Свързва елемент с общ [key] между два екрана (напр. корицата на книга в
 * списъка и в детайлите), така че да „прелети“ при навигация. Ключовете са
 * стабилни идентификатори: `book-<инв. №>`, `news-<id>`, `news-title-<id>`, `library-card`, `member-card`.
 * Извън навигация (preview, тестове) и при намалено движение е no-op.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedElementKey(key: String): Modifier {
    val shared = LocalSharedScope.current ?: return this
    val nav = LocalNavAnimatedScope.current ?: return this
    val reduced = rememberReducedMotion()
    if (reduced || !LocalSharedTransitionsEnabled.current) return this
    return with(shared) {
        this@sharedElementKey.sharedElement(rememberSharedContentState(key), animatedVisibilityScope = nav, boundsTransform = SpringBounds)
    }
}

/**
 * Като [sharedElementKey], но за елементи с различно съдържание в двата екрана
 * (заглавие с различен размер на шрифта, картата в списъка и на цял екран):
 * общи са само границите, а съдържанието се мащабира и преминава с fade.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedBoundsKey(key: String): Modifier {
    val shared = LocalSharedScope.current ?: return this
    val nav = LocalNavAnimatedScope.current ?: return this
    val reduced = rememberReducedMotion()
    if (reduced || !LocalSharedTransitionsEnabled.current) return this
    return with(shared) {
        this@sharedBoundsKey.sharedBounds(rememberSharedContentState(key), animatedVisibilityScope = nav, boundsTransform = SpringBounds)
    }
}
