package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.chyavorec.app.ui.theme.AppSpacing

/*
 * Диалогът, листът и менюто са отделни прозорци: композицията им започва с плътността на
 * прозореца (системния мащаб) и губи „Размер на текста“ от ChitalishteRoot. Обвивките
 * по-долу връщат плътността от мястото, откъдето са отворени (с LimitFontScale, ако има).
 */

/** Съдържанието — с [density] (взета извън прозореца). */
@Composable
fun KeepDensity(density: Density, content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalDensity provides density, content = content)

private fun (@Composable () -> Unit).withDensity(density: Density): @Composable () -> Unit = { KeepDensity(density, this) }

/**
 * Диалогът никога не опира в ръбовете на екрана: поне [AppSpacing.Section] (24 dp) от всяка страна. Колко
 * широк го прави прозорецът зависи от телефона и производителя.
 */
@Composable
private fun Modifier.dialogWidth(): Modifier = widthIn(max = (windowWidth() - AppSpacing.Section * 2).coerceAtLeast(0.dp))

/** [AlertDialog] с мащаба на текста от приложението. */
@Composable
fun AppAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    val density = LocalDensity.current
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton.withDensity(density),
        modifier = modifier.dialogWidth(),
        dismissButton = dismissButton?.withDensity(density),
        icon = icon?.withDensity(density),
        title = title?.withDensity(density),
        text = text?.withDensity(density),
    )
}

/** [BasicAlertDialog] (съдържанието — изцяло от извикващия) с мащаба на текста от приложението. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBasicAlertDialog(onDismissRequest: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    BasicAlertDialog(onDismissRequest = onDismissRequest, modifier = modifier.dialogWidth()) { KeepDensity(density, content) }
}

/**
 * Лист, който се отваря само изцяло (без „наполовина“) — вместо отменения
 * rememberModalBottomSheetState(skipPartiallyExpanded = true); същото поведение.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberExpandedSheetState(): SheetState =
    rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))

/**
 * [ModalBottomSheet] с мащаба на текста от приложението.
 *
 * По подразбиране — още отмененият rememberModalBottomSheetState(): само той маха „наполовина“
 * при лист, по-нисък от половината екран, и спира висок лист до средата. Новият
 * rememberBottomSheetState няма такова поведение: с „наполовина“ би показал наполовина и ниските
 * листове, без него — високите („Какво ново“ с едър шрифт) се отварят изцяло. Кое да остане — за решаване.
 *
 * В нисък прозорец (легнал телефон, разделен екран) половината са два-три реда, а бутонът за действието е под
 * ръба — и за фокуса от клавиатура и от TalkBack. Там листът се отваря направо цял.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = isCompactMessageHeight(windowHeight())),
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    ModalBottomSheet(onDismissRequest = onDismissRequest, sheetState = sheetState) {
        KeepDensity(density) { content() }
    }
}

/** [DropdownMenu] с мащаба на текста от приложението. */
@Composable
fun AppDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    DropdownMenu(expanded = expanded, onDismissRequest = onDismissRequest, modifier = modifier) {
        KeepDensity(density) { content() }
    }
}
