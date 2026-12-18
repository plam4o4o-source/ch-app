package org.chyavorec.app.ui.screens.my

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.GoldSheen
import org.chyavorec.app.ui.components.LottieColors
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.LocalAgslEnabled
import org.chyavorec.app.ui.components.ShaderPool
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.sharedBoundsKey
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.Brand

/** Примерните данни на картата за читател без вход (и във въведението). */
@Composable
internal fun sampleCardData(): CardData = CardData(
    holder = stringResource(R.string.onb_sample_name), number = SAMPLE_CARD_NUMBER, barcode = SAMPLE_CARD_NUMBER,
    status = null, verified = false,
)

private const val SAMPLE_CARD_NUMBER = "19220001"

/** „Картата е издадена“: повдигането и отблясъкът след успешен вход. */
internal object CardIssue {
    /** Колко се повдига картата (dp) и колко расте (дял). */
    const val LIFT_DP = 10f
    const val GROW = 0.03f

    /** Един отблясък на фолиото. */
    const val SWEEP_MS = AppMotion.LongMs

    /**
     * Колко чака навигацията към „Моето“ след успешен вход: отблясъкът минава целия и картата
     * постоява миг повдигната — после прелита в плочката. Без анимации и с TalkBack — веднага.
     */
    const val SHOW_MS = AppMotion.LongMs + AppMotion.QuickMs

    fun navigationDelayMs(reduced: Boolean, touchExploration: Boolean): Long =
        if (reduced || touchExploration) 0L else SHOW_MS.toLong()

    /** Плътността на отблясъка върху картата (по-слаб от златото по буквите на заглавие). */
    const val SWEEP_ALPHA = 0.5f

    /**
     * Първият вход: най-много толкова чака входът анимацията „картата се издава“ (CARD_ISSUE, 1,5 s),
     * ако не дойде краят ѝ (напр. картата не се вижда достатъчно, за да тръгне).
     */
    const val INTRO_TIMEOUT_MS = 2_600L

    /** Анимацията се разтапя в истинската карта. */
    const val INTRO_FADE_MS = AppMotion.MediumMs

    /**
     * Цветовете на анимацията — тези на самата карта, която е еднаква във всички палитри (тъмното
     * бордо (средата на градиента на CardFrame) и златото): така краят ѝ се разтапя в истинската карта без смяна на цвета.
     * Чекмеджето — пергамент със златна рамка (чете се и на светъл, и на тъмен фон).
     */
    val colors = LottieColors(accent = Brand.Gold, ink = lerp(Brand.Ink, Brand.Burgundy, 0.5f), paper = Brand.Parchment, muted = Brand.Muted)
}

/**
 * Примерната карта (с примерни данни) за читател без вход — „Моето“, входът и въведението (едно
 * изпълнение за трите): истинският [LibraryCard] със същата шевица и фолио по наклона. Шевицата
 * тъче веднъж на процес, а сензорът се включва чак при докосване на картата и заспива след ~4 s
 * ([rememberSampleCardMotion]; [live] — както на истинската карта, за въведението). [tiltPaused] —
 * наклонът застива (докато се пише във формата за вход). Без шейдър (до Android 12L) фолиото е
 * резервното, при намалено движение картата е неподвижна. За TalkBack картата е едно изречение,
 * а не името, номерът и баркодът поотделно. Отдолу — [hint] (по подразбиране „Така ще изглежда
 * картата ти“); [onDark] — върху тъмния фон на въведението.
 *
 * [sharedKey] — картата прелита между „Моето“ и входа, а след входа — в плочката „Читателска
 * карта“ ([LIBRARY_CARD_KEY]; на Android 8 и при намалено движение преходите са без нея).
 * [issued] — входът е успешен: картата се повдига леко и по нея минава веднъж отблясък; входът
 * чака отблясъка ([CardIssue.SHOW_MS]), преди да отведе към „Моето“. [intro] — първият вход на
 * телефона: преди това картата „се издава“ (Lottie CARD_ISSUE — излиза от чекмеджето на каталога и
 * логото се отпечатва), а [onIntroDone] казва, че е свършила.
 */
@Composable
internal fun SampleCardPreview(
    modifier: Modifier = Modifier,
    sharedKey: String? = LIBRARY_CARD_KEY,
    issued: Boolean = false,
    tiltPaused: Boolean = false,
    live: Boolean = false,
    maxWidth: Dp = 300.dp,
    hint: String = stringResource(R.string.guest_card_hint),
    onDark: Boolean = false,
    intro: Boolean = false,
    onIntroDone: () -> Unit = {},
) {
    val description = stringResource(R.string.onb_sample_card_cd)
    val issuedLabel = stringResource(R.string.card_issue_cd)
    val data = sampleCardData()
    val motion = rememberSampleCardMotion(live = live, paused = tiltPaused)
    // „Картата се издава“: докато върви [intro], истинската карта е скрита (мястото ѝ и прелитането
    // остават), после анимацията се разтапя в нея.
    val cardAlpha = remember { Animatable(1f) }
    var introSeen by remember { mutableStateOf(false) }
    LaunchedEffect(intro) {
        if (intro) {
            introSeen = true
            cardAlpha.snapTo(0f)
        } else if (cardAlpha.value < 1f) {
            cardAlpha.animateTo(1f, tween(CardIssue.INTRO_FADE_MS))
        }
    }
    val fading by remember { derivedStateOf { cardAlpha.value < 1f } }
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.widthIn(max = maxWidth).fillMaxWidth()
                .then(if (sharedKey != null) Modifier.sharedBoundsKey(sharedKey) else Modifier)
                .issueMotion(issued)
                .clearAndSetSemantics { contentDescription = if (intro) issuedLabel else description },
        ) {
            LibraryCard(data, Modifier.fillMaxWidth().graphicsLayer { alpha = if (intro) 0f else cardAlpha.value }, motion = motion)
            if (intro || (introSeen && fading)) {
                AppLottie(
                    LottieSpec.CARD_ISSUE,
                    Modifier.matchParentSize().graphicsLayer { alpha = if (intro) 1f else 1f - cardAlpha.value },
                    colors = CardIssue.colors,
                    onComplete = onIntroDone,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            hint,
            style = if (onDark) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
            color = if (onDark) Brand.GoldLight else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 340.dp),
        )
    }
}

/**
 * Повдигането и отблясъкът при [issued]. До успешния вход — нищо (без слой и рисуване);
 * при намалено движение — също нищо (картата просто изчезва с екрана). API 33+: лентата е
 * AGSL шейдърът на [GoldSheen] от [ShaderPool]; по-старите и при грешка — градиент със
 * същото движение. Шейдърът се взима едва при успеха и се връща при изчезването на екрана.
 */
@Composable
private fun Modifier.issueMotion(issued: Boolean): Modifier {
    val reduced = rememberReducedMotion()
    if (!issued || reduced) return this
    val lift = remember { Animatable(0f) }
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { lift.animateTo(1f, AppMotion.defaultSpatial()) }
        sweep.animateTo(1f, tween(CardIssue.SWEEP_MS, easing = FastOutSlowInEasing))
    }
    val agsl = LocalAgslEnabled.current && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val shader = remember(agsl) {
        if (agsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ShaderPool.take(ShaderPool.SHEEN) else null
    }
    DisposableEffect(shader) {
        onDispose { if (shader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) shader.release() }
    }
    val shape: Shape = MaterialTheme.shapes.medium
    val gold = Brand.GoldLight
    val bandColors = remember { listOf(gold.copy(alpha = 0f), gold, Color.White.copy(alpha = 0.9f), gold, gold.copy(alpha = 0f)) }
    return this
        .graphicsLayer {
            val l = lift.value
            translationY = -CardIssue.LIFT_DP * l * density
            scaleX = 1f + CardIssue.GROW * l
            scaleY = 1f + CardIssue.GROW * l
        }
        .drawWithCache {
            val w = size.width
            val h = size.height
            // Отблясъкът — само в заоблената карта (сянката ѝ остава извън него).
            val clip = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
            val ready = shader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader.guard {
                setFloatUniform("uResolution", w, h)
                setColorUniform("uGold", gold.toArgb())
            }
            val band = w * 0.45f
            onDrawWithContent {
                drawContent()
                val p = sweep.value
                if (p <= 0f || p >= 1f) return@onDrawWithContent
                clipPath(clip) {
                    if (ready && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader.guard { setFloatUniform("uProgress", p) }) {
                        drawRect(shader.brush, alpha = CardIssue.SWEEP_ALPHA)
                    } else {
                        // Резерва (API 26–32, счупен шейдър): градиентна ивица със същото движение.
                        val x0 = GoldSheen.center(p) * w - band / 2f
                        drawRect(Brush.linearGradient(bandColors, start = Offset(x0, 0f), end = Offset(x0 + band, band * 0.3f)), alpha = CardIssue.SWEEP_ALPHA)
                    }
                }
            }
        }
}
