package org.chyavorec.app.ui.theme

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import org.chyavorec.app.ui.components.rememberReducedMotion

/*
 * Червеният контейнер (просрочена книга, спрени известия) — общ за всички палитри.
 * Без него Material ползва базовото #8C1D18, което в тъмна тема крещи извън палитрата;
 * тук е приглушено бордо (тъмна) и бледа роза-пергамент (светла).
 */
private val ErrorContainerLight = Color(0xFFF6DAD5)
private val OnErrorContainerLight = Color(0xFF4E0F15)
private val ErrorContainerDark = Color(0xFF5E1A20)
private val OnErrorContainerDark = Color(0xFFFFDAD6)

/* ---- „Яворец“ — злато и жито (цветовете на сайта; по подразбиране) ---- */

private val YavoretsLight = lightColorScheme(
    primary = Brand.GoldText,
    onPrimary = Color.White,
    primaryContainer = Brand.GoldLight,
    onPrimaryContainer = Brand.Ink,
    secondary = Brand.Burgundy,
    onSecondary = Color.White,
    // Топъл пергамент, не розово: розовото не е в палитрата на сайта (избраните чипове,
    // значките и лентите ползват злато/контейнери — това е само за останалите тонални бутони).
    secondaryContainer = Color(0xFFEDE1CF),
    onSecondaryContainer = Color(0xFF3D0B13),
    tertiary = Color(0xFF3F5E4A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD5E8D9),
    onTertiaryContainer = Color(0xFF10261A),
    background = Brand.Cream,
    onBackground = Brand.Ink,
    surface = Brand.Cream,
    onSurface = Brand.Ink,
    surfaceVariant = Brand.Parchment,
    onSurfaceVariant = Color(0xFF5A4D3D),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCF9F4),
    surfaceContainer = Brand.Parchment,
    surfaceContainerHigh = Color(0xFFEFE8DC),
    surfaceContainerHighest = Color(0xFFE9E0D1),
    // Очертанието (полета, отговори в играта, изключен превключвател) — поне 3:1 и спрямо
    // пистата на превключвателя (surfaceContainerHighest), ~4.3:1 спрямо фона.
    outline = Color(0xFF857350),
    outlineVariant = Color(0xFFE2D6BC),
    error = StatusColors.BadLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    inverseSurface = Brand.Ink,
    inverseOnSurface = Brand.Parchment,
    inversePrimary = Brand.Gold,
)

private val YavoretsDark = darkColorScheme(
    primary = Brand.Gold,
    onPrimary = Brand.Ink,
    primaryContainer = Color(0xFF4A3A12),
    onPrimaryContainer = Brand.GoldLight,
    secondary = Color(0xFFE6A8B1),
    onSecondary = Color(0xFF4A0F19),
    secondaryContainer = Color(0xFF5A1C26),
    onSecondaryContainer = Color(0xFFF7D9DE),
    tertiary = Color(0xFF9FCBAF),
    onTertiary = Color(0xFF0C2A18),
    tertiaryContainer = Color(0xFF26432F),
    onTertiaryContainer = Color(0xFFCBE9D4),
    background = Brand.Ink,
    onBackground = Brand.Parchment,
    surface = Brand.Ink,
    onSurface = Brand.Parchment,
    surfaceVariant = Brand.InkRaised,
    onSurfaceVariant = Color(0xFFD7CBB6),
    // На тъмен фон сенките не се виждат — дълбочината идва от тона: контейнерите са
    // малко по-светли и по-топли от фона (мастило → кафяво-златисто), за да не се сливат.
    surfaceContainerLowest = Color(0xFF120C05),
    surfaceContainerLow = Color(0xFF261B10),
    surfaceContainer = Color(0xFF2E2216),
    surfaceContainerHigh = Color(0xFF392B1D),
    surfaceContainerHighest = Color(0xFF443424),
    // Палецът на изключения превключвател върху пистата — над 3:1.
    outline = Color(0xFF958569),
    outlineVariant = Color(0xFF4A3C2B),
    error = StatusColors.BadDark,
    onError = Color(0xFF4A0008),
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    inverseSurface = Brand.Parchment,
    inverseOnSurface = Brand.Ink,
    inversePrimary = Brand.GoldText,
)

/* ---- „Левски“ — тъмнозелено и сребро ---- */

private val LevskiLight = lightColorScheme(
    primary = Color(0xFF1E5B3A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDE8D6),
    onPrimaryContainer = Color(0xFF062814),
    secondary = Color(0xFF56616B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDE3E8),
    onSecondaryContainer = Color(0xFF161D23),
    tertiary = Color(0xFF7A5C10),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF2E2B8),
    onTertiaryContainer = Color(0xFF2A1E00),
    background = Color(0xFFF6F8F6),
    onBackground = Color(0xFF121A15),
    surface = Color(0xFFF6F8F6),
    onSurface = Color(0xFF121A15),
    surfaceVariant = Color(0xFFE8EDEA),
    onSurfaceVariant = Color(0xFF414B45),
    surfaceTint = Color(0xFF1E5B3A),
    surfaceBright = Color(0xFFF6F8F6),
    surfaceDim = Color(0xFFD6DCD8),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF1F4F2),
    surfaceContainer = Color(0xFFEBEFEC),
    surfaceContainerHigh = Color(0xFFE4E9E6),
    surfaceContainerHighest = Color(0xFFDDE3DF),
    outline = Color(0xFF6E7972),
    outlineVariant = Color(0xFFC9D1CC),
    error = StatusColors.BadLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    inverseSurface = Color(0xFF2A322D),
    inverseOnSurface = Color(0xFFEEF2EF),
    inversePrimary = Color(0xFF9ED3B2),
)

private val LevskiDark = darkColorScheme(
    primary = Color(0xFF9ED3B2),
    onPrimary = Color(0xFF003920),
    primaryContainer = Color(0xFF1B4D33),
    onPrimaryContainer = Color(0xFFC9EBD5),
    secondary = Color(0xFFC3CCD4),
    onSecondary = Color(0xFF2A3138),
    secondaryContainer = Color(0xFF414A52),
    onSecondaryContainer = Color(0xFFDDE3E9),
    tertiary = Color(0xFFE3C46E),
    onTertiary = Color(0xFF3B2F00),
    tertiaryContainer = Color(0xFF554500),
    onTertiaryContainer = Color(0xFFF7E0A0),
    background = Color(0xFF0F1511),
    onBackground = Color(0xFFDEE4DF),
    surface = Color(0xFF0F1511),
    onSurface = Color(0xFFDEE4DF),
    surfaceVariant = Color(0xFF1F2823),
    onSurfaceVariant = Color(0xFFBFC9C2),
    surfaceTint = Color(0xFF9ED3B2),
    surfaceBright = Color(0xFF353B37),
    surfaceDim = Color(0xFF0F1511),
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = Color(0xFF171E1A),
    surfaceContainer = Color(0xFF1B231E),
    surfaceContainerHigh = Color(0xFF252E28),
    surfaceContainerHighest = Color(0xFF303933),
    outline = Color(0xFF89938C),
    outlineVariant = Color(0xFF3F4943),
    error = StatusColors.BadDark,
    onError = Color(0xFF4A0008),
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    inverseSurface = Color(0xFFDEE4DF),
    inverseOnSurface = Color(0xFF2C322E),
    inversePrimary = Color(0xFF1E5B3A),
)

/* ---- „Шевица“ — червено, черно и слонова кост ---- */

private val ShevitsaLight = lightColorScheme(
    primary = Color(0xFF9C1C24),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD7),
    onPrimaryContainer = Color(0xFF410006),
    secondary = Color(0xFF2B2422),
    onSecondary = Color(0xFFFFF8F0),
    secondaryContainer = Color(0xFFE9E1D8),
    onSecondaryContainer = Color(0xFF1E1814),
    tertiary = Color(0xFF7A5A12),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF6E1B0),
    onTertiaryContainer = Color(0xFF271900),
    background = Color(0xFFFFFBF3),
    onBackground = Color(0xFF1C1716),
    surface = Color(0xFFFFFBF3),
    onSurface = Color(0xFF1C1716),
    surfaceVariant = Color(0xFFF3EBE0),
    onSurfaceVariant = Color(0xFF54463F),
    surfaceTint = Color(0xFF9C1C24),
    surfaceBright = Color(0xFFFFFBF3),
    surfaceDim = Color(0xFFE2D8CC),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCF6EC),
    surfaceContainer = Color(0xFFF6EFE4),
    surfaceContainerHigh = Color(0xFFF0E8DC),
    surfaceContainerHighest = Color(0xFFEAE1D4),
    outline = Color(0xFF86726A),
    outlineVariant = Color(0xFFE0D3C6),
    error = Color(0xFF8C1D18),
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    inverseSurface = Color(0xFF1C1716),
    inverseOnSurface = Color(0xFFF7EFE6),
    inversePrimary = Color(0xFFFFB3AD),
)

private val ShevitsaDark = darkColorScheme(
    primary = Color(0xFFFFB3AD),
    onPrimary = Color(0xFF68000F),
    primaryContainer = Color(0xFF7F1019),
    onPrimaryContainer = Color(0xFFFFDAD7),
    secondary = Color(0xFFE9E1D8),
    onSecondary = Color(0xFF2B2422),
    secondaryContainer = Color(0xFF3A3230),
    onSecondaryContainer = Color(0xFFF2EAE1),
    tertiary = Color(0xFFE8C374),
    onTertiary = Color(0xFF402D00),
    tertiaryContainer = Color(0xFF5C4300),
    onTertiaryContainer = Color(0xFFFFDF9E),
    background = Color(0xFF120D0C),
    onBackground = Color(0xFFEFE6E1),
    surface = Color(0xFF120D0C),
    onSurface = Color(0xFFEFE6E1),
    surfaceVariant = Color(0xFF2A2120),
    onSurfaceVariant = Color(0xFFD8C8C2),
    surfaceTint = Color(0xFFFFB3AD),
    surfaceBright = Color(0xFF3A3130),
    surfaceDim = Color(0xFF120D0C),
    surfaceContainerLowest = Color(0xFF0B0707),
    surfaceContainerLow = Color(0xFF1B1514),
    surfaceContainer = Color(0xFF211918),
    surfaceContainerHigh = Color(0xFF2C2322),
    surfaceContainerHighest = Color(0xFF372D2C),
    outline = Color(0xFFA08C86),
    outlineVariant = Color(0xFF4E4340),
    error = StatusColors.BadDark,
    onError = Color(0xFF4A0008),
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    inverseSurface = Color(0xFFEFE6E1),
    inverseOnSurface = Color(0xFF2C2322),
    inversePrimary = Color(0xFF9C1C24),
)

/*
 * ---- „Нощ“ — тъмносиньо и виолетово (по избор) ----
 * Тоновете идват от „премиум тъмната“ мостра (фон #0B1020, виолетово #8B5CF6, електриковосиньо
 * #38BDF8, смарагд #34D399), с корекции за контраста като в другите палитри: в тъмна тема
 * основният е по-светлото виолетово #A78BFA (#8B5CF6 върху най-светлия контейнер е 3.25:1),
 * а #8B5CF6 остава за канта на разкриването; в светла — синьото за текст е #0369A1 (#0284C7
 * върху бяло е 4.1:1 — остава за конеца на украсите), основният — #6A42D0 (4.5:1 и върху
 * червения контейнер). Повърхностите са фонът, а картите и листовете — контейнерите (#121A2B, #19243A).
 */

private val NightLight = lightColorScheme(
    primary = Color(0xFF6A42D0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9E1FF),
    onPrimaryContainer = Color(0xFF250A63),
    secondary = Color(0xFF0369A1),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEEFB),
    onSecondaryContainer = Color(0xFF04243A),
    tertiary = Color(0xFF047857),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1F5E6),
    onTertiaryContainer = Color(0xFF022C22),
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF172033),
    surface = Color(0xFFF6F7FB),
    onSurface = Color(0xFF172033),
    surfaceVariant = Color(0xFFEDF0F7),
    // #64748B от мострата е 3.8:1 върху най-тъмния контейнер — тук малко по-плътен шисти.
    onSurfaceVariant = Color(0xFF4F5D73),
    surfaceTint = Color(0xFF6A42D0),
    surfaceBright = Color(0xFFF6F7FB),
    surfaceDim = Color(0xFFD8DCE6),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF1F3F9),
    surfaceContainer = Color(0xFFEDF0F7),
    surfaceContainerHigh = Color(0xFFE8EBF3),
    surfaceContainerHighest = Color(0xFFE2E6EF),
    outline = Color(0xFF737F95),
    outlineVariant = Color(0xFFE2E8F0),
    error = StatusColors.BadLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    inverseSurface = Color(0xFF172033),
    inverseOnSurface = Color(0xFFEEF1F7),
    inversePrimary = Color(0xFFC4B5FD),
)

private val NightDark = darkColorScheme(
    primary = Color(0xFFA78BFA),
    onPrimary = Color(0xFF1E0B4B),
    primaryContainer = Color(0xFF4A2E94),
    onPrimaryContainer = Color(0xFFEDE7FF),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF062538),
    secondaryContainer = Color(0xFF0E4466),
    onSecondaryContainer = Color(0xFFD6F0FF),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF032B1F),
    tertiaryContainer = Color(0xFF0B4A37),
    onTertiaryContainer = Color(0xFFC9F7E3),
    background = Color(0xFF0B1020),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF0B1020),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF19243A),
    onSurfaceVariant = Color(0xFFA7B2C5),
    surfaceTint = Color(0xFFA78BFA),
    surfaceBright = Color(0xFF2A3650),
    surfaceDim = Color(0xFF0B1020),
    // Дълбочината е в тона (сенките на тъмно не се виждат): от фона към #121A2B и #19243A.
    surfaceContainerLowest = Color(0xFF070B17),
    surfaceContainerLow = Color(0xFF0F1626),
    surfaceContainer = Color(0xFF121A2B),
    surfaceContainerHigh = Color(0xFF19243A),
    surfaceContainerHighest = Color(0xFF212D45),
    outline = Color(0xFF7C89A3),
    outlineVariant = Color(0xFF26334A),
    error = StatusColors.BadDark,
    onError = Color(0xFF4A0008),
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    inverseSurface = Color(0xFFE2E8F0),
    inverseOnSurface = Color(0xFF172033),
    inversePrimary = Color(0xFF6A42D0),
)

/** Схемата на палитрата (без OLED и висок контраст) — и за мострите в настройките. */
fun paletteScheme(palette: ThemePalette, dark: Boolean): ColorScheme = when (palette) {
    ThemePalette.YAVORETS -> if (dark) YavoretsDark else YavoretsLight
    ThemePalette.LEVSKI -> if (dark) LevskiDark else LevskiLight
    ThemePalette.SHEVITSA -> if (dark) ShevitsaDark else ShevitsaLight
    ThemePalette.NIGHT -> if (dark) NightDark else NightLight
}

/**
 * Акцентът на палитрата (етикети, икони, точки, златната рамка): злато, сребро, червено или
 * лавандула — проверен за 4.5:1 върху фона и всеки контейнер (SmallTextContrastTest).
 */
fun paletteAccent(palette: ThemePalette, dark: Boolean): Color = when (palette) {
    ThemePalette.YAVORETS -> if (dark) Brand.Gold else Brand.GoldText
    ThemePalette.LEVSKI -> if (dark) Color(0xFFC3CCD4) else Color(0xFF56616B)
    ThemePalette.SHEVITSA -> if (dark) Color(0xFFFFB3AD) else Color(0xFF9C1C24)
    ThemePalette.NIGHT -> if (dark) NightAccentDark else NightAccentLight
}

private val NightAccentDark = Color(0xFFC4B5FD)
private val NightAccentLight = Color(0xFF5E3FC0)

/** Цветовете на статусите („Налична“, „Скоро срок“, „Просрочена“) за една палитра. */
@Immutable
data class StatusTones(val ok: Color, val warn: Color, val bad: Color)

private val SharedStatusLight = StatusTones(StatusColors.OkLight, StatusColors.WarnLight, StatusColors.BadLight)
private val SharedStatusDark = StatusTones(StatusColors.OkDark, StatusColors.WarnDark, StatusColors.BadDark)

/*
 * „Нощ“: в тъмна тема — смарагдът от палитрата, кехлибар и розово (студени като фона); в светла —
 * по-плътни смарагд и кехлибар (споделените са топли за пергамент), червеното е общото.
 */
private val NightStatusLight = StatusTones(Color(0xFF065F46), Color(0xFF92400E), StatusColors.BadLight)
private val NightStatusDark = StatusTones(Color(0xFF34D399), Color(0xFFFBBF24), Color(0xFFFDA4AF))

/**
 * Статусите на палитрата — проверени за 4.5:1 като текст и в етикета си върху всяка повърхност
 * (SmallTextContrastTest). Общите [StatusColors] за всички палитри освен „Нощ“.
 */
fun paletteStatus(palette: ThemePalette, dark: Boolean): StatusTones = when (palette) {
    ThemePalette.NIGHT -> if (dark) NightStatusDark else NightStatusLight
    else -> if (dark) SharedStatusDark else SharedStatusLight
}

/**
 * Конецът на украсите (медальони, бодове, кръстчета, конфети), ако палитрата има свой:
 * в „Нощ“ — електриковосиньото на мострата (#38BDF8 / #0284C7), до лавандуловия акцент — както
 * бордото е до златото в другите палитри. Декоративен (не текст). `null` — бордото на марката.
 */
fun paletteThread(palette: ThemePalette, dark: Boolean): Color? = when (palette) {
    ThemePalette.NIGHT -> if (dark) NightThreadDark else NightThreadLight
    else -> null
}

private val NightThreadDark = Color(0xFF38BDF8)
private val NightThreadLight = Color(0xFF0284C7)

/** Кантът на кръговото разкриване при смяна към палитрата: злато; в „Нощ“ — виолетово. */
fun paletteRevealEdge(palette: ThemePalette, dark: Boolean): Color = when (palette) {
    ThemePalette.NIGHT -> if (dark) NightAccentDark else Color(0xFF8B5CF6)
    else -> Brand.Gold
}

/**
 * Мастилото на голямата карта на „Начало“ (плоскостта под снимката, с текст в пергамент и светло
 * злато): във всички палитри — мастилото на марката (в тъмна тема — по-светлото); в „Нощ“ —
 * тъмносиньото на палитрата, за да не стои кафяво петно върху синия фон.
 */
fun paletteHeroInk(palette: ThemePalette, dark: Boolean): Color = when (palette) {
    ThemePalette.NIGHT -> if (dark) Color(0xFF19243A) else Color(0xFF121A2B)
    else -> if (dark) Brand.InkRaised else Brand.Ink
}

/**
 * Цветовете на листа от стенния календар (събитие): заглавката — [field] с шевицата и чертата под
 * нея в [stitch], месецът в [title], разделът в [label]; [accent] — денят от седмицата, ромбът,
 * „след N дни“ и часът върху хартията.
 */
@Immutable
data class LeafTones(val field: Color, val stitch: Color, val title: Color, val label: Color, val accent: Color)

/**
 * Листът на събитието в палитрата: бордо със злато, пергамент и светло злато (както досега) във
 * всички палитри; в „Нощ“ — виолетовото на [paletteFallbackGradient] с електриковосиния конец,
 * светъл текст и лавандуловия акцент, за да не стои бордо лист на тъмносиния фон.
 */
fun paletteLeafTones(palette: ThemePalette, dark: Boolean): LeafTones = when (palette) {
    ThemePalette.NIGHT -> LeafTones(
        field = NightLeafField, stitch = NightThreadDark, title = Color(0xFFF8FAFC), label = NightAccentDark,
        accent = paletteAccent(palette, dark),
    )
    else -> LeafTones(Brand.Burgundy, Brand.Gold, Brand.Parchment, Brand.GoldLight, if (dark) Brand.GoldLight else Brand.GoldText)
}

private val NightLeafField = Color(0xFF4A2E94)

/** Фонът без снимка (с водния знак на логото): бордо → мастило; в „Нощ“ — виолетово → тъмносиньо. */
fun paletteFallbackGradient(palette: ThemePalette): List<Color> = when (palette) {
    ThemePalette.NIGHT -> listOf(NightLeafField, Color(0xFF1E1B4B), Color(0xFF0B1020))
    else -> listOf(Brand.Burgundy, Color(0xFF3A1A18), Brand.Ink)
}

/**
 * Плътната значка за датата на събитие (фон to текст): в „Яворец“ — бордо с пергамент,
 * както в уиджета; в другите палитри — основният им цвят (в тъмна тема — контейнерът му).
 */
fun paletteDateBadge(palette: ThemePalette, dark: Boolean): Pair<Color, Color> {
    val s = paletteScheme(palette, dark)
    return when {
        palette == ThemePalette.YAVORETS -> Brand.Burgundy to Brand.Parchment
        dark -> s.primaryContainer to s.onPrimaryContainer
        else -> s.primary to s.onPrimary
    }
}

/**
 * Една скала за заоблянията в цялото приложение:
 * small 12 (миниатюри, етикети), medium 20 (карти), large 28 (големи снимки, лентата).
 */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Допълнителни цветове извън Material схемата. */
@Immutable
data class ExtendedColors(
    val ok: Color,
    val warn: Color,
    val bad: Color,
    val gold: Color,
    val isDark: Boolean,
    /** Топлият златисто-пергаментов цвят на заглавията в тъмна „Яворец“; Unspecified — цветът на темата. */
    val heading: Color = Color.Unspecified,
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(StatusColors.OkLight, StatusColors.WarnLight, StatusColors.BadLight, Brand.Gold, false)
}

/** Избраната палитра (за генерираните корици и мострите в настройките). */
val LocalThemeStyle = staticCompositionLocalOf { ThemeStyle() }

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Продължителност на прехода между две схеми (смяна на палитра/тема, цветове от корица). */
private const val SCHEME_ANIMATION_MS = AppMotion.MediumMs + AppMotion.QuickMs

@Composable
fun ChitalishteTheme(
    mode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    style: ThemeStyle = ThemeStyle(),
    content: @Composable () -> Unit,
) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val dynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val highContrast = observeHighContrast()
    val scheme: ColorScheme = remember(dark, dynamic, style, highContrast, context) {
        var s = when {
            dynamic -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            else -> paletteScheme(style.palette, dark)
        }
        if (dark && style.oledBlack) s = s.toOledBlack()
        if (highContrast) s = s.toHighContrast(dark)
        s
    }
    val accent = paletteAccent(style.palette, dark)
    // Статусите на палитрата са проверени върху нейните повърхности; с цветовете от тапета — общите.
    val status = paletteStatus(if (dynamic) ThemePalette.YAVORETS else style.palette, dark)
    val extended = if (dark) {
        // „Нощна черга“: заглавията в „Яворец“ са по-топли — между пергамент и светло злато (над 10:1 върху мастилото).
        val heading = if (!dynamic && style.palette == ThemePalette.YAVORETS) lerp(Brand.Parchment, Brand.GoldLight, 0.45f) else Color.Unspecified
        ExtendedColors(status.ok, status.warn, status.bad, accent, true, heading)
    } else {
        ExtendedColors(status.ok, status.warn, status.bad, accent, false)
    }
    // Кантът на кръговото разкриване (Настройки) — в цвета на новата палитра.
    val reveal = org.chyavorec.app.ui.components.LocalThemeReveal.current
    if (reveal != null) {
        val edge = paletteRevealEdge(if (dynamic) ThemePalette.YAVORETS else style.palette, dark)
        SideEffect { reveal.edge = edge }
    }
    val colors = animateColorScheme(scheme)
    CompositionLocalProvider(LocalExtendedColors provides extended, LocalThemeStyle provides style) {
        MaterialTheme(colorScheme = colors, typography = AppTypography, shapes = AppShapes, content = content)
    }
}

/**
 * Всеки цвят от [target] се анимира поотделно (при намалено движение и при кръговото разкриване
 * от Настройки — [org.chyavorec.app.ui.components.ThemeReveal] — веднага).
 * Първата стойност е самата схема — при стартиране няма преход. Щом всички цветове
 * стигнат целта, се връща самият [target] (същата инстанция) — темата не се
 * „сменя“ при всяка рекомпозиция и дървото под нея не се преначертава излишно.
 */
@Composable
fun animateColorScheme(target: ColorScheme): ColorScheme {
    val reduced = rememberReducedMotion()
    // При кръговото разкриване (Настройки) новата тема е под снимката на старата — сменя се наведнъж.
    val instant = org.chyavorec.app.ui.components.LocalThemeReveal.current?.instant == true
    val spec = remember<AnimationSpec<Color>>(reduced, instant) { if (reduced || instant) snap() else tween(SCHEME_ANIMATION_MS, easing = FastOutSlowInEasing) }
    val primary = animated(target.primary, spec, "primary")
    val onPrimary = animated(target.onPrimary, spec, "onPrimary")
    val primaryContainer = animated(target.primaryContainer, spec, "primaryContainer")
    val onPrimaryContainer = animated(target.onPrimaryContainer, spec, "onPrimaryContainer")
    val inversePrimary = animated(target.inversePrimary, spec, "inversePrimary")
    val secondary = animated(target.secondary, spec, "secondary")
    val onSecondary = animated(target.onSecondary, spec, "onSecondary")
    val secondaryContainer = animated(target.secondaryContainer, spec, "secondaryContainer")
    val onSecondaryContainer = animated(target.onSecondaryContainer, spec, "onSecondaryContainer")
    val tertiary = animated(target.tertiary, spec, "tertiary")
    val onTertiary = animated(target.onTertiary, spec, "onTertiary")
    val tertiaryContainer = animated(target.tertiaryContainer, spec, "tertiaryContainer")
    val onTertiaryContainer = animated(target.onTertiaryContainer, spec, "onTertiaryContainer")
    val background = animated(target.background, spec, "background")
    val onBackground = animated(target.onBackground, spec, "onBackground")
    val surface = animated(target.surface, spec, "surface")
    val onSurface = animated(target.onSurface, spec, "onSurface")
    val surfaceVariant = animated(target.surfaceVariant, spec, "surfaceVariant")
    val onSurfaceVariant = animated(target.onSurfaceVariant, spec, "onSurfaceVariant")
    val surfaceTint = animated(target.surfaceTint, spec, "surfaceTint")
    val inverseSurface = animated(target.inverseSurface, spec, "inverseSurface")
    val inverseOnSurface = animated(target.inverseOnSurface, spec, "inverseOnSurface")
    val error = animated(target.error, spec, "error")
    val onError = animated(target.onError, spec, "onError")
    val errorContainer = animated(target.errorContainer, spec, "errorContainer")
    val onErrorContainer = animated(target.onErrorContainer, spec, "onErrorContainer")
    val outline = animated(target.outline, spec, "outline")
    val outlineVariant = animated(target.outlineVariant, spec, "outlineVariant")
    val scrim = animated(target.scrim, spec, "scrim")
    val surfaceBright = animated(target.surfaceBright, spec, "surfaceBright")
    val surfaceDim = animated(target.surfaceDim, spec, "surfaceDim")
    val surfaceContainer = animated(target.surfaceContainer, spec, "surfaceContainer")
    val surfaceContainerHigh = animated(target.surfaceContainerHigh, spec, "surfaceContainerHigh")
    val surfaceContainerHighest = animated(target.surfaceContainerHighest, spec, "surfaceContainerHighest")
    val surfaceContainerLow = animated(target.surfaceContainerLow, spec, "surfaceContainerLow")
    val surfaceContainerLowest = animated(target.surfaceContainerLowest, spec, "surfaceContainerLowest")
    val settled = primary == target.primary &&
        onPrimary == target.onPrimary &&
        primaryContainer == target.primaryContainer &&
        onPrimaryContainer == target.onPrimaryContainer &&
        inversePrimary == target.inversePrimary &&
        secondary == target.secondary &&
        onSecondary == target.onSecondary &&
        secondaryContainer == target.secondaryContainer &&
        onSecondaryContainer == target.onSecondaryContainer &&
        tertiary == target.tertiary &&
        onTertiary == target.onTertiary &&
        tertiaryContainer == target.tertiaryContainer &&
        onTertiaryContainer == target.onTertiaryContainer &&
        background == target.background &&
        onBackground == target.onBackground &&
        surface == target.surface &&
        onSurface == target.onSurface &&
        surfaceVariant == target.surfaceVariant &&
        onSurfaceVariant == target.onSurfaceVariant &&
        surfaceTint == target.surfaceTint &&
        inverseSurface == target.inverseSurface &&
        inverseOnSurface == target.inverseOnSurface &&
        error == target.error &&
        onError == target.onError &&
        errorContainer == target.errorContainer &&
        onErrorContainer == target.onErrorContainer &&
        outline == target.outline &&
        outlineVariant == target.outlineVariant &&
        scrim == target.scrim &&
        surfaceBright == target.surfaceBright &&
        surfaceDim == target.surfaceDim &&
        surfaceContainer == target.surfaceContainer &&
        surfaceContainerHigh == target.surfaceContainerHigh &&
        surfaceContainerHighest == target.surfaceContainerHighest &&
        surfaceContainerLow == target.surfaceContainerLow &&
        surfaceContainerLowest == target.surfaceContainerLowest
    if (settled) return target
    return target.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = surfaceTint,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = scrim,
        surfaceBright = surfaceBright,
        surfaceDim = surfaceDim,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainerLowest = surfaceContainerLowest,
    )
}

@Composable
private fun animated(color: Color, spec: AnimationSpec<Color>, label: String): Color =
    animateColorAsState(color, spec, label = label).value

/** Тъмна схема с чисто черен фон (OLED): фоновете стават черни, контейнерите — почти черни. */
internal fun ColorScheme.toOledBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = lerp(surfaceContainerLow, Color.Black, 0.6f),
    surfaceContainer = lerp(surfaceContainer, Color.Black, 0.5f),
    surfaceContainerHigh = lerp(surfaceContainerHigh, Color.Black, 0.4f),
    surfaceContainerHighest = lerp(surfaceContainerHighest, Color.Black, 0.3f),
    surfaceVariant = lerp(surfaceVariant, Color.Black, 0.4f),
    surfaceBright = lerp(surfaceBright, Color.Black, 0.3f),
)

/**
 * Висок контраст (системната настройка): второстепенният текст става като основния,
 * очертанията — по-плътни, акцентите — по-близо до текста.
 */
internal fun ColorScheme.toHighContrast(dark: Boolean): ColorScheme {
    val ink = onSurface
    return copy(
        onSurfaceVariant = ink,
        onBackground = ink,
        outline = lerp(outline, ink, 0.5f),
        outlineVariant = lerp(outlineVariant, ink, 0.35f),
        primary = lerp(primary, ink, if (dark) 0.25f else 0.3f),
        secondary = lerp(secondary, ink, if (dark) 0.25f else 0.3f),
    )
}

/**
 * Дали потребителят е поискал висок контраст: „Текст с висок контраст“ (публичен API
 * от Android 16 — чете се с reflection, за да не зависи компилацията от точното SDK)
 * или системното ниво на контраста от Android 14 (UiModeManager.getContrast ≥ 0.5,
 * т.е. „средно“ или „високо“). Опреснява се при връщане към приложението.
 */
@Composable
private fun observeHighContrast(): Boolean {
    val context = LocalContext.current
    var on by remember { mutableStateOf(readHighContrast(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { on = readHighContrast(context) }
    return on
}

private fun readHighContrast(context: Context): Boolean = runCatching {
    if (Build.VERSION.SDK_INT >= 36) {
        val am = context.getSystemService(AccessibilityManager::class.java)
        val text = runCatching {
            AccessibilityManager::class.java.getMethod("isHighContrastTextEnabled").invoke(am) as? Boolean
        }.getOrNull()
        if (text == true) return@runCatching true
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        val ui = context.getSystemService(UiModeManager::class.java)
        if (ui != null && ui.contrast >= 0.5f) return@runCatching true
    }
    false
}.getOrDefault(false)
