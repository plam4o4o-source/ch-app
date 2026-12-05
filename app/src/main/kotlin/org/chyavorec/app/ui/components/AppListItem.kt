package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.sp
import kotlin.math.max

/*
 * Редът от списък на приложението — досегашният (baseline) ред на Material 3. Старата форма на
 * ListItem (с headlineContent) е отменена в material3 1.5, а новата е с други мерки (12 dp между
 * иконата и текста, 10 dp отгоре/отдолу, заоблени ъгли, подравняване според височината), които
 * не могат да се зададат така, че да съвпаднат навсякъде: старият ред решава дали е „с три реда“
 * едва при измерването (пренесен поясняващ текст), а от това зависят отстъпите и подравняването.
 * Затова подредбата е тук — същите правила като в стария ред, само с публичните API:
 *  - 16 dp встрани и между водещото/крайното съдържание и текста;
 *  - един/два реда: 8 dp отгоре и отдолу, всичко центрирано, най-малко 56/72 dp;
 *  - три реда (надзаглавие и пояснение, или пренесено пояснение): 12 dp, подравнено горе, ≥ 88 dp;
 *  - стиловете на текста: заглавие bodyLarge, пояснение bodyMedium, надзаглавие и крайно — labelSmall;
 *  - фонът — Surface с правоъгълна форма (както в стария ред).
 */

/** Ред от списък с мерките на досегашния ListItem на Material 3 (виж по-горе). */
@Composable
fun AppListItem(
    headlineContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    overlineContent: (@Composable () -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    colors: ListItemColors = ListItemDefaults.colors(),
) {
    val typography = MaterialTheme.typography
    val headline: @Composable () -> Unit = {
        ProvideColorAndStyle(colors.contentColor(enabled = true, selected = false, dragged = false), typography.bodyLarge, headlineContent)
    }
    val supporting: (@Composable () -> Unit)? = supportingContent?.let {
        { ProvideColorAndStyle(colors.supportingContentColor(enabled = true, selected = false, dragged = false), typography.bodyMedium, it) }
    }
    val overline: (@Composable () -> Unit)? = overlineContent?.let {
        { ProvideColorAndStyle(colors.overlineContentColor(enabled = true, selected = false, dragged = false), typography.labelSmall, it) }
    }
    // Водещото — само с цвета (стилът на текста остава отвън, както в стария ред).
    val leading: (@Composable () -> Unit)? = leadingContent?.let {
        {
            Box(Modifier.padding(end = ItemGap)) {
                CompositionLocalProvider(
                    LocalContentColor provides colors.leadingContentColor(enabled = true, selected = false, dragged = false),
                    content = it,
                )
            }
        }
    }
    val trailing: (@Composable () -> Unit)? = trailingContent?.let {
        {
            Box(Modifier.padding(start = ItemGap)) {
                ProvideColorAndStyle(colors.trailingContentColor(enabled = true, selected = false, dragged = false), typography.labelSmall, it)
            }
        }
    }
    Surface(
        modifier = Modifier.semantics(mergeDescendants = true) {}.then(modifier),
        shape = RectangleShape,
        color = colors.containerColor(enabled = true, selected = false, dragged = false),
        contentColor = colors.contentColor(enabled = true, selected = false, dragged = false),
    ) {
        val measurePolicy = remember { AppListItemMeasurePolicy() }
        Layout(
            contents = listOf(headline, overline ?: {}, supporting ?: {}, leading ?: {}, trailing ?: {}),
            measurePolicy = measurePolicy,
        )
    }
}

@Composable
private fun ProvideColorAndStyle(color: Color, style: TextStyle, content: @Composable () -> Unit) =
    CompositionLocalProvider(
        LocalContentColor provides color,
        LocalTextStyle provides LocalTextStyle.current.merge(style),
        content = content,
    )

/** Отстъп встрани (16 dp) и между водещото/крайното съдържание и текста. */
private val SidePadding = 16.dp
private val ItemGap = 16.dp

/** Отгоре и отдолу: 8 dp за един/два реда, 12 dp за три. */
private val VerticalPadding = 8.dp
private val ThreeLineVerticalPadding = 12.dp

/** Най-малката височина за 1/2/3 реда текст. */
private val OneLineHeight = 56.dp
private val TwoLineHeight = 72.dp
private val ThreeLineHeight = 88.dp

/** Колко реда текст има редът: 3 — надзаглавие и пояснение или пренесено пояснение; 2 — едното; 1 — само заглавие. */
internal fun listItemLines(hasOverline: Boolean, hasSupporting: Boolean, supportingMultiline: Boolean): Int = when {
    (hasOverline && hasSupporting) || supportingMultiline -> 3
    hasOverline || hasSupporting -> 2
    else -> 1
}

private fun verticalPadding(lines: Int): Dp = if (lines == 3) ThreeLineVerticalPadding else VerticalPadding

private fun minHeight(lines: Int): Dp = when (lines) {
    1 -> OneLineHeight
    2 -> TwoLineHeight
    else -> ThreeLineHeight
}

// При мерките за вътрешния размер (intrinsics) редовете на поясненията не се знаят — приблизително.
private fun Density.isSupportingMultilineHeuristic(estimatedSupportingHeight: Int): Boolean =
    estimatedSupportingHeight > 30.sp.roundToPx()

private val Placeable?.widthOrZero: Int get() = this?.width ?: 0
private val Placeable?.heightOrZero: Int get() = this?.height ?: 0

private fun Int.minusSafely(n: Int): Int = if (this == Constraints.Infinity) this else (this - n).coerceAtLeast(0)

/** Подредбата на стария ред: заглавие, надзаглавие, пояснение, водещо, крайно (в този ред в contents). */
private class AppListItemMeasurePolicy : MultiContentMeasurePolicy {
    override fun MeasureScope.measure(measurables: List<List<Measurable>>, constraints: Constraints): MeasureResult {
        val (headlineMeasurable, overlineMeasurable, supportingMeasurable, leadingMeasurable, trailingMeasurable) = measurables
        var currentTotalWidth = 0
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val horizontalPadding = (SidePadding * 2).roundToPx()

        // Отстъпът отгоре/отдолу зависи от броя редове, а той — от поясненията: първо приблизително
        // (intrinsics), после точно (по базовите линии на измереното пояснение).
        val intrinsicLeadingWidth = leadingMeasurable.firstOrNull()?.minIntrinsicWidth(constraints.maxHeight) ?: 0
        val intrinsicTrailingWidth = trailingMeasurable.firstOrNull()?.minIntrinsicWidth(constraints.maxHeight) ?: 0
        val intrinsicSupportingWidth = looseConstraints.maxWidth.minusSafely(intrinsicLeadingWidth + intrinsicTrailingWidth + horizontalPadding)
        val intrinsicSupportingHeight = supportingMeasurable.firstOrNull()?.minIntrinsicHeight(intrinsicSupportingWidth) ?: 0
        val intrinsicLines = listItemLines(
            hasOverline = overlineMeasurable.firstOrNull() != null,
            hasSupporting = supportingMeasurable.firstOrNull() != null,
            supportingMultiline = isSupportingMultilineHeuristic(intrinsicSupportingHeight),
        )
        val intrinsicVerticalPadding = (verticalPadding(intrinsicLines) * 2).roundToPx()
        val paddedLooseConstraints = looseConstraints.offset(horizontal = -horizontalPadding, vertical = -intrinsicVerticalPadding)

        val leadingPlaceable = leadingMeasurable.firstOrNull()?.measure(paddedLooseConstraints)
        currentTotalWidth += leadingPlaceable.widthOrZero
        val trailingPlaceable = trailingMeasurable.firstOrNull()?.measure(paddedLooseConstraints.offset(horizontal = -currentTotalWidth))
        currentTotalWidth += trailingPlaceable.widthOrZero

        var currentTotalHeight = 0
        val headlinePlaceable = headlineMeasurable.firstOrNull()?.measure(paddedLooseConstraints.offset(horizontal = -currentTotalWidth))
        currentTotalHeight += headlinePlaceable.heightOrZero
        val supportingPlaceable = supportingMeasurable.firstOrNull()
            ?.measure(paddedLooseConstraints.offset(horizontal = -currentTotalWidth, vertical = -currentTotalHeight))
        currentTotalHeight += supportingPlaceable.heightOrZero
        val supportingMultiline = supportingPlaceable != null && supportingPlaceable[FirstBaseline] != supportingPlaceable[LastBaseline]
        val overlinePlaceable = overlineMeasurable.firstOrNull()
            ?.measure(paddedLooseConstraints.offset(horizontal = -currentTotalWidth, vertical = -currentTotalHeight))

        val lines = listItemLines(overlinePlaceable != null, supportingPlaceable != null, supportingMultiline)
        val topPadding = verticalPadding(lines)

        val width = calculateWidth(
            leadingPlaceable.widthOrZero, trailingPlaceable.widthOrZero,
            maxOf(headlinePlaceable.widthOrZero, overlinePlaceable.widthOrZero, supportingPlaceable.widthOrZero),
            horizontalPadding, constraints,
        )
        val height = calculateHeight(
            leadingPlaceable.heightOrZero, trailingPlaceable.heightOrZero,
            headlinePlaceable.heightOrZero + overlinePlaceable.heightOrZero + supportingPlaceable.heightOrZero,
            lines, (topPadding * 2).roundToPx(), constraints,
        )
        val start = SidePadding.roundToPx()
        val top = topPadding.roundToPx()
        val threeLine = lines == 3
        return layout(width, height) {
            leadingPlaceable?.placeRelative(start, if (threeLine) top else Alignment.CenterVertically.align(leadingPlaceable.height, height))
            val mainX = start + leadingPlaceable.widthOrZero
            var y = if (threeLine) {
                top
            } else {
                Alignment.CenterVertically.align(headlinePlaceable.heightOrZero + overlinePlaceable.heightOrZero + supportingPlaceable.heightOrZero, height)
            }
            overlinePlaceable?.placeRelative(mainX, y)
            y += overlinePlaceable.heightOrZero
            headlinePlaceable?.placeRelative(mainX, y)
            y += headlinePlaceable.heightOrZero
            supportingPlaceable?.placeRelative(mainX, y)
            trailingPlaceable?.placeRelative(
                width - start - trailingPlaceable.width,
                if (threeLine) top else Alignment.CenterVertically.align(trailingPlaceable.height, height),
            )
        }
    }

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(measurables: List<List<IntrinsicMeasurable>>, width: Int): Int =
        intrinsicHeight(measurables, width, IntrinsicMeasurable::maxIntrinsicHeight)

    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurables: List<List<IntrinsicMeasurable>>, width: Int): Int =
        intrinsicHeight(measurables, width, IntrinsicMeasurable::minIntrinsicHeight)

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurables: List<List<IntrinsicMeasurable>>, height: Int): Int =
        intrinsicWidth(measurables, height, IntrinsicMeasurable::maxIntrinsicWidth)

    override fun IntrinsicMeasureScope.minIntrinsicWidth(measurables: List<List<IntrinsicMeasurable>>, height: Int): Int =
        intrinsicWidth(measurables, height, IntrinsicMeasurable::minIntrinsicWidth)

    private fun IntrinsicMeasureScope.intrinsicWidth(
        measurables: List<List<IntrinsicMeasurable>>,
        height: Int,
        measure: IntrinsicMeasurable.(Int) -> Int,
    ): Int {
        val (headline, overline, supporting, leading, trailing) = measurables
        return calculateWidth(
            leading.firstOrNull()?.measure(height) ?: 0,
            trailing.firstOrNull()?.measure(height) ?: 0,
            maxOf(headline.firstOrNull()?.measure(height) ?: 0, overline.firstOrNull()?.measure(height) ?: 0, supporting.firstOrNull()?.measure(height) ?: 0),
            (SidePadding * 2).roundToPx(),
            Constraints(),
        )
    }

    private fun IntrinsicMeasureScope.intrinsicHeight(
        measurables: List<List<IntrinsicMeasurable>>,
        width: Int,
        measure: IntrinsicMeasurable.(Int) -> Int,
    ): Int {
        val (headline, overline, supporting, leading, trailing) = measurables
        var remainingWidth = width.minusSafely((SidePadding * 2).roundToPx())
        val leadingHeight = leading.firstOrNull()?.let {
            val h = it.measure(remainingWidth)
            remainingWidth = remainingWidth.minusSafely(it.maxIntrinsicWidth(Constraints.Infinity))
            h
        } ?: 0
        val trailingHeight = trailing.firstOrNull()?.let {
            val h = it.measure(remainingWidth)
            remainingWidth = remainingWidth.minusSafely(it.maxIntrinsicWidth(Constraints.Infinity))
            h
        } ?: 0
        val overlineHeight = overline.firstOrNull()?.measure(remainingWidth) ?: 0
        val headlineHeight = headline.firstOrNull()?.measure(remainingWidth) ?: 0
        val supportingHeight = supporting.firstOrNull()?.measure(remainingWidth) ?: 0
        val lines = listItemLines(overlineHeight > 0, supportingHeight > 0, isSupportingMultilineHeuristic(supportingHeight))
        return calculateHeight(
            leadingHeight, trailingHeight, headlineHeight + overlineHeight + supportingHeight,
            lines, (verticalPadding(lines) * 2).roundToPx(), Constraints(),
        )
    }

    private fun calculateWidth(leadingWidth: Int, trailingWidth: Int, mainWidth: Int, horizontalPadding: Int, constraints: Constraints): Int =
        if (constraints.hasBoundedWidth) constraints.maxWidth else horizontalPadding + leadingWidth + mainWidth + trailingWidth

    private fun Density.calculateHeight(
        leadingHeight: Int,
        trailingHeight: Int,
        mainHeight: Int,
        lines: Int,
        verticalPadding: Int,
        constraints: Constraints,
    ): Int {
        val minHeight = max(constraints.minHeight, minHeight(lines).roundToPx())
        return max(minHeight, verticalPadding + maxOf(leadingHeight, mainHeight, trailingHeight)).coerceAtMost(constraints.maxHeight)
    }
}
