package org.chyavorec.app.ui.components

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.app.ui.theme.FolkTokens
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.sectionTitle
import org.chyavorec.app.util.Intents
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.ShevitsaMotif
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import kotlin.math.roundToInt

/** Едно поле отстрани за всички екрани (заглавки на раздели, ленти, карти). */
val ScreenGutter = AppSpacing.ScreenEdge

/**
 * Етикет над заглавие (както на сайта: малки главни букви + три кръстати бода в златно).
 * Редът е един възел за TalkBack — `heading()` от [modifier] стои на него заедно с текста.
 */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    // Златото на темата — следва и палитрите „Левски“/„Шевица“; бодовете — сезонния конец.
    val gold = LocalExtendedColors.current.gold
    Row(modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        StitchMark(rememberSeasonalThread())
        Spacer(Modifier.width(8.dp))
        Text(text.uppercase(), style = MaterialTheme.typography.labelSmall, color = gold)
    }
}

/** Трите бода пред етикета: колко от тях и как са „избродирани“ при напредък [progress] (0..1). */
internal object CrossStitches {
    const val COUNT = 3

    /** Дял (0..1) от [index]-тия бод, избродиран при общ напредък [progress] — един след друг. */
    fun fraction(progress: Float, index: Int): Float = (progress * COUNT - index).coerceIn(0f, 1f)

    /** Колко време бродира (ms) — веднъж, при първото показване. */
    const val DURATION_MS = AppMotion.LongMs
}

/**
 * Три кръстати бода (кръстат бод — основният в шевиците), които се „бродират“ веднъж — при първото
 * показване на етикета: всеки бод първо с една, после с другата диагонала. Флагът „показан“ е
 * rememberSaveable (както [animateEntrance]) — при връщане към екрана и завъртане е веднага готов.
 * При намалено движение — веднага готови. Напредъкът се чете само при рисуване.
 */
@Composable
internal fun StitchMark(color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) = StitchMark(ThreadColors(color), modifier)

/** Същите бодове в сезонния конец ([rememberSeasonalThread]): усукана мартеница или звезден бод. */
@Composable
internal fun StitchMark(thread: ThreadColors, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    var shown by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (reduced || shown) 1f else 0f) }
    LaunchedEffect(reduced) {
        if (reduced) progress.snapTo(1f)
        else if (progress.value < 1f) progress.animateTo(1f, tween(CrossStitches.DURATION_MS, easing = FastOutSlowInEasing))
        shown = true
    }
    androidx.compose.foundation.Canvas(modifier.size(20.dp, 8.dp).clearAndSetSemantics { }) {
        val p = progress.value
        // Същият кръстат бод като в шевиците ([crossStitch]): три клетки една до друга.
        val cell = minOf(size.width / CrossStitches.COUNT, size.height)
        val inset = cell * StitchSpec.Cross.INSET
        val top = (size.height - cell) / 2f + inset
        val bottom = top + cell - 2 * inset
        val second = thread.second
        for (i in 0 until CrossStitches.COUNT) {
            val f = CrossStitches.fraction(p, i)
            if (f <= 0f) continue
            val left = i * cell + inset
            val right = left + cell - 2 * inset
            if (second == null) {
                crossStitch(left, top, right, bottom, thread.primary, cell, StitchMath.firstLeg(f), StitchMath.secondLeg(f))
            } else {
                // Усуканият конец (мартеница): двете диагонали в двата цвята, разменени от бод на бод.
                val (a, b) = if (i % 2 == 0) thread.primary to second else second to thread.primary
                val edgeA = thread.secondEdge.takeIf { a == second }
                val edgeB = thread.secondEdge.takeIf { b == second }
                crossStitch(left, top, right, bottom, a, cell, StitchMath.firstLeg(f), 0f, outline = edgeA)
                crossStitch(left, top, right, bottom, b, cell, 0f, StitchMath.secondLeg(f), outline = edgeB)
            }
            // Звездният бод (Коледа): изправен „+“ над готовия среден кръст — звезда между два кръста.
            if (thread.star && i == CrossStitches.COUNT / 2 && f >= 1f) starStitchCross(left, top, right, bottom, thread.primary, cell * StitchSpec.Cross.STROKE * 0.7f)
        }
    }
}

/**
 * Заглавието на раздел в съдържанието („Предстоящи събития“, „Библиографски данни“) — един стил
 * навсякъде. В тъмна тема „Яворец“ е по-топло — златисто-пергаментово (heading).
 */
@Composable
fun ContentHeading(text: String, modifier: Modifier = Modifier) = Text(
    text, style = MaterialTheme.typography.sectionTitle, color = LocalExtendedColors.current.heading, modifier = modifier.semantics { heading() },
)

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    /** Какво отваря бутонът, за екранния четец („Всички новини“) — само „Всички“ не казва. */
    actionDescription: String? = null,
) {
    // Бутонът вдясно стои на базовата линия на заглавието, а не на долния ръб на реда.
    Row(modifier.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter - 12.dp)) {
        Column(Modifier.weight(1f).alignBy(LastBaseline)) {
            if (label != null) {
                SectionLabel(label)
                Spacer(Modifier.height(4.dp))
            }
            ContentHeading(title)
        }
        if (actionLabel != null && onAction != null) {
            // Поне 48 dp за докосване и при едър шрифт (бутонът расте с текста, но не и минимумът).
            TextButton(onClick = onAction, modifier = Modifier.alignBy(LastBaseline).heightIn(min = 48.dp)) {
                Text(actionLabel, if (actionDescription != null) Modifier.clearAndSetSemantics { contentDescription = actionDescription } else Modifier)
            }
        }
    }
}

/**
 * Заглавката на вътрешен екран. [paneLabel] — какво TalkBack обявява при отварянето на екрана
 * (обикновено заглавието; детайлите без заглавие в лентата подават името на книгата/събитието).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackTopBar(
    title: String,
    onBack: () -> Unit,
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
    paneLabel: String = title,
    /**
     * false — заглавието е скрито (статията: появява се, щом заглавието в текста мине под лентата).
     * Преливането е само в слоя — без рекомпозиция на кадър; скритото не се чете от TalkBack.
     */
    titleShown: Boolean = true,
) {
    val reduced = rememberReducedMotion()
    val titleSpec: AnimationSpec<Float> = if (reduced) snap() else AppMotion.defaultEffects()
    val titleAlpha by animateFloatAsState(if (titleShown) 1f else 0f, titleSpec, label = "bar-title")
    TopAppBar(
        // Без „нощна черга“: лентата е от плата на екрана (с черга изглеждаше залепена ивица).
        modifier = Modifier.screenPane(paneLabel),
        title = {
            Text(
                title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = titleAlpha
                        translationY = (1f - titleAlpha) * 6.dp.toPx()
                    }
                    .then(if (titleShown) Modifier.semantics { heading() } else Modifier.clearAndSetSemantics { }),
            )
        },
        navigationIcon = {
            AppIconButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.action_back), onClick = onBack)
        },
        actions = actions,
        scrollBehavior = scrollBehavior,
        windowInsets = appBarWindowInsets(),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    )
}

/** Под този мащаб на шрифта вътрешните екрани са с голямо заглавие (по-едрият — с малката лента). */
internal const val LARGE_TITLE_MAX_FONT_SCALE = 1.5f

/** Най-ниският прозорец с голямо заглавие (телефон хоризонтално и разделен екран — малката лента). */
internal val LargeTitleMinWindowHeight = 560.dp

/**
 * Поведението на голямото заглавие ([LargeTitleTopBar]): свива се в малката лента при превъртане
 * надолу и се разгъва отново едва в началото на съдържанието (exitUntilCollapsed). `null` — без
 * голямо заглавие: при много едър шрифт и в нисък прозорец (хоризонтално) — там то би изяло екрана.
 * Свързва се със съдържанието с [largeTitleScroll].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberLargeTitleBehavior(): TopAppBarScrollBehavior? {
    val large = LocalDensity.current.fontScale < LARGE_TITLE_MAX_FONT_SCALE && windowHeight() >= LargeTitleMinWindowHeight
    return if (large) TopAppBarDefaults.exitUntilCollapsedScrollBehavior() else null
}

/**
 * Свързва превъртащото се съдържание с голямото заглавие. Слага се на самия списък/колона (вътре в
 * „дръпни за опресняване“): заглавието се разгъва първо, а чак после се дърпа опресняването.
 */
@OptIn(ExperimentalMaterial3Api::class)
fun Modifier.largeTitleScroll(behavior: TopAppBarScrollBehavior?): Modifier =
    if (behavior == null) this else nestedScroll(behavior.nestedScrollConnection)

/**
 * Заглавката на вътрешен екран с голямо заглавие (вълна 31): отгоре — малката лента ([BackTopBar])
 * само със „Назад“ и действията, под нея — заглавието с Cormorant и шевица под него. При превъртане
 * голямата част се прибира (височината ѝ следва [behavior] — само в layout, без рекомпозиция на
 * кадър), заглавието изсветлява, а щом е почти прибрана, името се появява в малката лента. TalkBack
 * чете едно от двете заглавия — видимото. [behavior] `null` — само малката лента ([BackTopBar]).
 * Отстъпите за изрязването на камерата (appBarWindowInsets) важат и за голямата част.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LargeTitleTopBar(
    title: String,
    onBack: () -> Unit,
    behavior: TopAppBarScrollBehavior?,
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
) {
    if (behavior == null) {
        BackTopBar(title, onBack, actions = actions)
        return
    }
    val state = behavior.state
    val collapsed by remember(state) { derivedStateOf { state.collapsedFraction > LARGE_TITLE_SWAP } }
    val line = MaterialTheme.colorScheme.outlineVariant
    val gold = LocalExtendedColors.current.gold
    Column(
        Modifier.background(MaterialTheme.colorScheme.surface).drawWithContent {
            drawContent()
            // Тънка черта под прибраната лента — съдържанието минава под нея.
            val f = state.collapsedFraction
            if (f > 0f) drawRect(line.copy(alpha = line.alpha * f), topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - 1.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(size.width, 1.dp.toPx()))
        },
    ) {
        BackTopBar(title, onBack, actions = actions, titleShown = collapsed)
        Box(
            Modifier.fillMaxWidth().clipToBounds().layout { measurable, constraints ->
                val p = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
                val limit = -p.height.toFloat()
                if (state.heightOffsetLimit != limit) state.heightOffsetLimit = limit
                val h = (p.height + state.heightOffset).roundToInt().coerceIn(0, p.height)
                layout(p.width, h) {
                    p.placeRelativeWithLayer(0, h - p.height) {
                        // Изсветлява по-бързо, отколкото се прибира — при половин свиване вече го няма.
                        alpha = (1f - state.collapsedFraction * 1.6f).coerceIn(0f, 1f)
                    }
                }
            },
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .windowInsetsPadding(appBarWindowInsets().only(WindowInsetsSides.Horizontal))
                    .padding(start = ScreenGutter, end = ScreenGutter, top = 4.dp, bottom = 10.dp)
                    .then(if (collapsed) Modifier.clearAndSetSemantics { } else Modifier),
            ) {
                Text(
                    title, style = MaterialTheme.typography.displayMedium, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    color = LocalExtendedColors.current.heading.takeIf { it.isSpecified } ?: MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
                // Подгъвът — шевица под заглавието (ромбове в приглушено злато, като знака за край на страница).
                ShevitsaStrip(
                    ShevitsaMotif.RHOMBUS, gold.copy(alpha = LARGE_TITLE_HEM_ALPHA),
                    Modifier.padding(top = 8.dp).fillMaxWidth().height(9.dp),
                )
            }
        }
    }
}

/** От тази част на свиването името е в малката лента (и за TalkBack), а не в голямото заглавие. */
private const val LARGE_TITLE_SWAP = 0.85f
private const val LARGE_TITLE_HEM_ALPHA = 0.6f

/**
 * Заглавка на основните раздели: логото + името на раздела + търсене вдясно —
 * еднаква за „Новини“, „Моето“ и „Още“ (както заглавката на началния екран).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    onSearch: (() -> Unit)? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    /** По-ниска лента при малка височина на прозореца (телефон хоризонтално). */
    expandedHeight: androidx.compose.ui.unit.Dp = TopAppBarDefaults.TopAppBarExpandedHeight,
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
) {
    // Свита лента (enterAlways): съдържанието ѝ остава в дървото, изрязано над екрана — TalkBack
    // би стигал до невидим бутон без име. Докато е скрита повече от наполовина, е извън семантиката.
    val hidden by remember(scrollBehavior) {
        derivedStateOf { (scrollBehavior?.state?.collapsedFraction ?: 0f) > 0.5f }
    }
    val hiddenSemantics = if (hidden) Modifier.clearAndSetSemantics { } else Modifier
    TopAppBar(
        modifier = Modifier.screenPane(title),
        title = {
            Row(hiddenSemantics, verticalAlignment = Alignment.CenterVertically) {
                if (!LocalRailEmblemShown.current) {
                    Emblem(34.dp)
                    Spacer(Modifier.width(12.dp))
                }
                // Заглавието на основен раздел — над заглавките на разделите под него. При едър шрифт
                // по-дългото („Новини и събития“) се смалява до 3/4, вместо да се реже („Новини и съби…“);
                // многоточие — само ако и така не стига (както етикетите на долната лента).
                val style = MaterialTheme.typography.headlineSmall
                androidx.compose.foundation.text.BasicText(
                    title,
                    style = style.copy(
                        color = LocalExtendedColors.current.heading.takeIf { it.isSpecified } ?: androidx.compose.material3.LocalContentColor.current,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(
                        minFontSize = style.fontSize * 0.75f, maxFontSize = style.fontSize,
                    ),
                    modifier = Modifier.semantics { heading() },
                )
            }
        },
        actions = {
            Row(hiddenSemantics, verticalAlignment = Alignment.CenterVertically) {
                actions()
                if (onSearch != null) {
                    AppIconButton(FolkIcons.Search, stringResource(R.string.action_search), onClick = onSearch)
                }
            }
        },
        expandedHeight = expandedHeight,
        scrollBehavior = scrollBehavior,
        windowInsets = appBarWindowInsets(),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    )
}

/**
 * Отстъпите на горните ленти: както по подразбиране (часовникът отгоре, системната навигация
 * встрани), и изрязването за камерата — хоризонтално (темата е с режим „always“), бутонът
 * „Назад“ и действията не остават под него. Поетото от страничната лента не се повтаря.
 */
@Composable
internal fun appBarWindowInsets(): WindowInsets =
    WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)

/** Името на екрана за TalkBack (обявява се при поява на екрана); празно — нищо. */
private fun Modifier.screenPane(label: String): Modifier =
    if (label.isBlank()) this else semantics { paneTitle = label }

/** Тънката рамка на картите (outlineVariant, леко приглушена). */
@Composable
fun cardBorder(): BorderStroke = BorderStroke(FolkTokens.BorderWidth, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

/**
 * Единственият вид карта в приложението: запълнена (surfaceContainerLow) с тънка рамка
 * и без сянка — сянка има само въртележката на „Начало“. С [onClick] картата е бутон.
 * [accent] — златна рамка ([FolkTokens.goldBorder]) за картите-акцент (веха, „На този ден“,
 * резултат); [accentColor] — рамка в цвят на състояние (вярно/грешно) със същата дебелина.
 * [onClickLabel] — какво казва TalkBack за докосването („Отвори…“).
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    accent: Boolean = false,
    accentColor: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceContainerLow,
    onClickLabel: String? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = MaterialTheme.shapes.medium
    val border = when {
        accentColor.isSpecified -> BorderStroke(FolkTokens.BorderWidth, accentColor)
        accent -> FolkTokens.goldBorder()
        else -> cardBorder()
    }
    val m = modifier.darkTopHighlight(shape).nightCloth(shape)
    when {
        onClick == null -> Surface(shape = shape, color = color, border = border, modifier = m) { Column(content = content) }
        // Surface(onClick) не казва ролята — TalkBack: „бутон“, като в клона с етикет долу.
        onClickLabel == null -> Surface(
            onClick = onClick, enabled = enabled, shape = shape, color = color, border = border, interactionSource = interactionSource,
            modifier = m.semantics { role = androidx.compose.ui.semantics.Role.Button },
        ) { Column(content = content) }
        // С име на действието: същата повърхност, докосването е със собствен етикет за TalkBack.
        else -> Surface(
            shape = shape, color = color, border = border,
            modifier = m.clip(shape).clickable(
                interactionSource = interactionSource, indication = androidx.compose.material3.ripple(),
                enabled = enabled, onClickLabel = onClickLabel, role = androidx.compose.ui.semantics.Role.Button, onClick = onClick,
            ),
        ) { Column(content = content) }
    }
}

/** Карта ([AppCard]) с леко „натискане“ (micro-interaction) при докосване. */
@Composable
fun PressableCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduced = rememberReducedMotion()
    val pressSpec: AnimationSpec<Float> = if (reduced) snap() else AppMotion.fastSpatial()
    val scale = animateFloatAsState(if (pressed && !reduced) 0.97f else 1f, pressSpec, label = "press")
    // Мащабът се чете само в graphicsLayer — пружината не прекомпозира картата на всеки кадър.
    AppCard(
        modifier = modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value },
        onClick = onClick, interactionSource = interaction,
    ) { content() }
}

/**
 * Ограничава мащаба на системния шрифт до [max] за елементи с фиксирана височина по
 * спецификация (етикетите на долната лента) — над него текстът би се рязал.
 */
@Composable
fun LimitFontScale(max: Float, content: @Composable () -> Unit) {
    val d = LocalDensity.current
    if (d.fontScale <= max) content()
    else CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = max), content = content)
}

/** От този мащаб на шрифта [InfoRow] подрежда етикета над стойността. */
private const val INFO_ROW_STACK_FONT_SCALE = 1.3f

/**
 * Ред „етикет — стойност“. [copyable] — дълго натискане копира стойността (сигнатура, инв. №).
 * Всички редове са с един ритъм: поне 40 dp (едноредовият — точно толкова), текстът е по средата.
 */
@Composable
fun InfoRow(label: String, value: String?, modifier: Modifier = Modifier, copyable: Boolean = false) {
    if (value.isNullOrBlank()) return
    val copy = if (copyable) {
        val context = LocalContext.current
        val haptic = LocalHapticFeedback.current
        val copyLabel = stringResource(R.string.action_copy)
        val doCopy = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            Intents.copy(context, label, value)
        }
        // Задържането — на целия ред (на цялата ширина), не само върху текста.
        Modifier
            .pointerInput(value) { detectTapGestures(onLongPress = { doCopy() }) }
            .semantics { onLongClick(copyLabel) { doCopy(); true } }
    } else Modifier
    // Екранният четец чете етикета и стойността наведнъж („Издателство, Просвета“), а не в две спирки.
    val together = Modifier.semantics(mergeDescendants = true) { }
    // Еднакво за копируемите и останалите (досега копируемите бяха с 48 dp и още отстъп — неравен ред).
    val rhythm = Modifier.fillMaxWidth().then(together).then(copy).heightIn(min = 40.dp).wrapContentHeight(Alignment.CenterVertically).padding(vertical = 9.dp)
    if (LocalDensity.current.fontScale >= INFO_ROW_STACK_FONT_SCALE) {
        // Едър шрифт: етикетът е над стойността на цялата ширина — „Издателство“ не се къса насред.
        Column(modifier.then(rhythm), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
        return
    }
    Row(modifier.then(rhythm), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.42f))
        Text(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.58f))
    }
}

/** Скрити долна/странична лента на приложението (сцена на цял екран над раздела) — от корена. */
val LocalAppChromeHidden = compositionLocalOf<MutableState<Boolean>?> { null }

/** Страничната лента (таблет) вече показва емблемата — заглавката на раздела я пропуска (да няма две печата един до друг). */
val LocalRailEmblemShown = compositionLocalOf { false }

/** Докато е в композицията, лентите на приложението са скрити (напр. „Изненадай ме“). */
@Composable
fun HideAppChrome() {
    val hidden = LocalAppChromeHidden.current ?: return
    DisposableEffect(hidden) {
        hidden.value = true
        onDispose { hidden.value = false }
    }
}
