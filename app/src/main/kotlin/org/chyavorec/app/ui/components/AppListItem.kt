package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp

/*
 * Редът от списък на приложението. Старата форма на ListItem (с headlineContent) е отменена в
 * material3 1.5; новата има други мерки (12 dp между иконата и текста, 10 dp отгоре/отдолу,
 * заоблени ъгли, подравняване според височината). Тук новият ListItem получава мерките на стария,
 * за да не се промени нищо на екраните:
 *  - 16 dp встрани и между водещото/крайното съдържание и текста;
 *  - 8 dp отгоре и отдолу, съдържанието — центрирано; с [threeLine] — 12 dp и подравняване горе
 *    (старият „ред с три реда“: пренесен поясняващ текст);
 *  - правоъгълна форма;
 *  - водещото съдържание — със стила на текста и минималния размер за докосване отвън (новият
 *    ред задава свои, старият — не).
 * Височината (56/72/88 dp за 1/2/3 реда текст) и цветовете са като в стария.
 */

/** Разстоянието между водещото/крайното съдържание и текста в стария ред. */
private val BaselineGap = 16.dp

/** Същото в новия ред (ListTokens.ItemBetweenSpace) — добавя се разликата до [BaselineGap]. */
private val ExpressiveGap = 12.dp

/**
 * Ред от списък с мерките на досегашния ListItem (виж по-горе). [threeLine] — поясняващият текст
 * се пренася на втори ред (старият ред тогава подравняваше горе, с 12 dp отгоре и отдолу).
 */
@Composable
fun AppListItem(
    headlineContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    supportingContent: (@Composable () -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    colors: ListItemColors = ListItemDefaults.colors(),
    threeLine: Boolean = false,
) {
    val outerTextStyle = LocalTextStyle.current
    val outerTouchSize = LocalMinimumInteractiveComponentSize.current
    ListItem(
        modifier = modifier,
        leadingContent = leadingContent?.let { content ->
            {
                Box(Modifier.padding(end = BaselineGap - ExpressiveGap)) {
                    CompositionLocalProvider(
                        LocalTextStyle provides outerTextStyle,
                        LocalMinimumInteractiveComponentSize provides outerTouchSize,
                        content = content,
                    )
                }
            }
        },
        trailingContent = trailingContent?.let { content ->
            {
                Box(Modifier.padding(start = BaselineGap - ExpressiveGap)) {
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides outerTouchSize, content = content)
                }
            }
        },
        supportingContent = supportingContent,
        verticalAlignment = if (threeLine) Alignment.Top else Alignment.CenterVertically,
        shapes = ListItemDefaults.shapes(shape = RectangleShape),
        colors = colors,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = if (threeLine) 12.dp else 8.dp),
        content = headlineContent,
    )
}
