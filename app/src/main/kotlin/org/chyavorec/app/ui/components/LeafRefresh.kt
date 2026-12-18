package org.chyavorec.app.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.LocalExtendedColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

/**
 * [PullToRefreshBox] с нашия индикатор: ред шевица върху светъл диск, която се бродира бод по бод,
 * докато потребителят дърпа ([StitchRefreshIndicator]), вместо стандартния кръг. (Името е от
 * яворовия лист, който беше тук преди — извикванията не се променят.)
 */
@Composable
fun LeafRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    state: PullToRefreshState = rememberPullToRefreshState(),
    content: @Composable BoxScope.() -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = { StitchRefreshIndicator(state, isRefreshing, Modifier.align(Alignment.TopCenter)) },
        content = content,
    )
}

/** Осморъката в индикатора — 11×11 бода (в 32 dp се четат като шевица, а не като точки). */
private val RefreshRosette: StitchChart = StitchCharts.rosette(radius = 5)

/**
 * Индикатор за „дръпни за опресняване“: ред шевица (Lottie [LottieSpec.REFRESH_STITCH] — три ромба
 * от кръстати бодове), бродирана бод по бод пропорционално на дърпането — на прага е завършена
 * (и кратко тактилно потвърждение). Докато трае опресняването, по нея минава златен конец —
 * най-много [MAX_ITERATIONS] пъти; ако опресняването трае по-дълго, мястото ѝ заема досегашната
 * осморъка, по която „тича“ светъл конец (докато има какво да се чака — не безкраен цикъл на
 * анимацията). Накрая завършената шевица избледнява, докато индикаторът се прибира.
 *
 * Дърпането и кадърът се четат само при рисуване (без рекомпозиция на кадър). Анимацията се
 * чете чак при първото дърпане (не при отваряне на екрана); докато я няма или ако не се прочете —
 * осморъката. При намалено движение — готовата редица, без конеца. [stillProgress] — точно този
 * кадър от анимацията (снимките в тестовете).
 */
@Composable
fun StitchRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
    stillProgress: Float? = null,
) {
    val reduced = rememberReducedMotion()
    val haptic = LocalHapticFeedback.current
    val refreshing by rememberUpdatedState(isRefreshing)

    // Тактилен „щрак“ при достигане на прага по време на дърпане (не при програмно опресняване).
    LaunchedEffect(state) {
        snapshotFlow { state.distanceFraction >= 1f }
            .distinctUntilChanged()
            .collect { ripe -> if (ripe && !refreshing) haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate) }
    }

    // След опресняването шевицата остава цяла и избледнява с прибирането (не се „разшива“).
    // Само след истинско опресняване (true → false), не при дърпане, започнало без него.
    var finishing by remember { mutableStateOf(false) }
    val wasRefreshing = remember { BooleanArray(1) }
    // Lottie редицата изиграна [MAX_ITERATIONS] пъти, а опресняването още трае — осморъката.
    var outlasted by remember { mutableStateOf(false) }
    LaunchedEffect(isRefreshing) {
        val ended = wasRefreshing[0] && !isRefreshing
        wasRefreshing[0] = isRefreshing
        if (isRefreshing) {
            finishing = false
        } else if (ended && state.distanceFraction > 0f) {
            finishing = true
            snapshotFlow { state.distanceFraction <= 0f }.first { it }
            finishing = false
        }
        if (!isRefreshing) outlasted = false
    }

    // Анимацията — чак при първото дърпане (или опресняване): отварянето на екрана не я чете.
    var wanted by remember { mutableStateOf(false) }
    LaunchedEffect(state) {
        snapshotFlow { state.distanceFraction > 0f }.first { it }
        wanted = true
    }
    val result = if (wanted || isRefreshing || stillProgress != null) {
        rememberLottieComposition(LottieCompositionSpec.RawRes(LottieSpec.REFRESH_STITCH.res), cacheKey = LottieSpec.REFRESH_STITCH.cacheKey)
    } else {
        null
    }
    val composition = result?.value

    // Кадърът при опресняване: довършва редицата, после конецът минава [MAX_ITERATIONS] пъти.
    val auto = remember { Animatable(0f) }
    val ready = composition != null
    LaunchedEffect(isRefreshing, ready, reduced, stillProgress) {
        if (!isRefreshing || !ready || reduced || stillProgress != null) {
            auto.snapTo(0f)
            return@LaunchedEffect
        }
        auto.snapTo(refreshStitchProgress(state.distanceFraction))
        auto.animateTo(REFRESH_STITCHED, tween(((REFRESH_STITCHED - auto.value) * REFRESH_ROW_MS).roundToInt(), easing = LinearEasing))
        repeat(MAX_ITERATIONS) {
            auto.snapTo(REFRESH_STITCHED)
            auto.animateTo(1f, tween(((1f - REFRESH_STITCHED) * REFRESH_ROW_MS).roundToInt(), easing = LinearEasing))
        }
        outlasted = true
    }
    // Осморъката: след изиграните пъти, ако файлът не се прочете, и при опресняване, започнало
    // преди анимацията да е прочетена, ако четенето се бави. (Обикновено тя идва след кадър-два —
    // не се показва осморъка, която веднага да изчезне.)
    var slow by remember { mutableStateOf(false) }
    LaunchedEffect(isRefreshing, composition != null) {
        slow = false
        if (isRefreshing && composition == null) {
            delay(REFRESH_LOAD_WAIT_MS)
            slow = true
        }
    }
    val rosette = outlasted || result?.isFailure == true || (composition == null && isRefreshing && slow)

    val run: State<Float>? = if (isRefreshing && !reduced && rosette) {
        rememberInfiniteTransition(label = "thread-run").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing)),
            label = "thread-phase",
        )
    } else {
        null
    }

    // Подложката: диск като контейнера на индикатора в M3, но малко по-голям, с ясна сянка и
    // тънък ръб — над сегментите, търсачката и чиповете (същите тонове) розетката не се губи.
    // Светла тема — най-светлата повърхност (сянката я отделя). Тъмна — сянката не се вижда, а
    // по-светъл диск се слива с полетата (същите тонове): тъмен диск със златен ръб.
    val colors = MaterialTheme.colorScheme
    val extended = LocalExtendedColors.current
    val dark = extended.isDark
    val disc = if (dark) colors.surface else colors.surfaceContainerLowest
    val rim = if (dark) extended.gold.copy(alpha = 0.6f) else colors.outlineVariant.copy(alpha = 0.6f)
    PullToRefreshDefaults.IndicatorBox(
        state = state,
        isRefreshing = isRefreshing,
        // Външният размер надделява над 40 dp по подразбиране на IndicatorBox.
        modifier = modifier.size(RefreshDiscSize),
        containerColor = disc,
        elevation = RefreshDiscElevation,
    ) {
        Box(Modifier.matchParentSize().border(1.dp, rim, CircleShape))
        val fade = { if (finishing) state.distanceFraction.coerceIn(0f, 1f) else 1f }
        Crossfade(rosette, animationSpec = tween(if (reduced) 0 else AppMotion.MediumMs), label = "refresh-motif") { showRosette ->
            Box(Modifier.size(RefreshRowWidth).testTag(if (showRosette) RefreshMotifTag.ROSETTE else RefreshMotifTag.ROW), contentAlignment = Alignment.Center) {
                if (showRosette) {
                    StitchedMotif(
                        RefreshRosette,
                        progress = { if (isRefreshing || finishing) 1f else refreshProgress(state.distanceFraction) },
                        modifier = Modifier.size(30.dp),
                        glowPhase = { run?.value ?: -1f },
                        alpha = fade,
                    )
                } else if (composition != null) {
                    LottieAnimation(
                        composition = composition,
                        progress = {
                            when {
                                stillProgress != null -> stillProgress
                                reduced -> LottieSpec.REFRESH_STITCH.restProgress
                                isRefreshing -> auto.value
                                finishing -> LottieSpec.REFRESH_STITCH.restProgress
                                else -> refreshStitchProgress(state.distanceFraction)
                            }
                        },
                        modifier = Modifier.size(RefreshRowWidth, RefreshRowWidth / 2).graphicsLayer { alpha = fade() },
                        dynamicProperties = rememberLottieThemeProperties(LottieColors.theme()),
                    )
                }
            }
        }
    }
}

/** Кое е в диска (за тестовете): Lottie редицата или осморъката. */
internal object RefreshMotifTag {
    const val ROW = "refresh-row"
    const val ROSETTE = "refresh-rosette"
}

/** Редицата шевица в диска: 3 ромба (13 бода) — ~2,9 dp на бод, колкото в осморъката. */
internal val RefreshRowWidth = 38.dp

/**
 * Докъде е бродирана редицата в [LottieSpec.REFRESH_STITCH] (маркерът „stitched“ в JSON-а, кадър
 * 45 от 90): до тук стига дърпането, нататък е конецът при опресняване.
 */
internal const val REFRESH_STITCHED = 0.5f

/** Колко чака опресняването прочитането на редицата, преди да покаже осморъката. */
private const val REFRESH_LOAD_WAIT_MS = 250L

/** Цялата анимация на редицата (бродирането + едно минаване на конеца), ms. */
internal const val REFRESH_ROW_MS = 1500

/** Кадърът на редицата при дърпане [distanceFraction]: на прага — избродирана, без конеца. */
internal fun refreshStitchProgress(distanceFraction: Float): Float = refreshProgress(distanceFraction) * REFRESH_STITCHED

/** Дискът зад розетката — между 40 dp на M3 и 48 dp (розетката е 30 dp, с въздух около нея). */
internal val RefreshDiscSize = 46.dp
private val RefreshDiscElevation = 6.dp

/** Колко от осморъката е избродирано при дърпане [distanceFraction] (1 = прагът): цялата — на прага. */
internal fun refreshProgress(distanceFraction: Float): Float = distanceFraction.coerceIn(0f, 1f)
