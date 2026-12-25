package org.chyavorec.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/*
 * Бутоните на приложението — вид според важността, навсякъде един и същ:
 *  - [AppButton] (плътен) — главното действие; най-много един в една област на екрана или в лист;
 *  - [AppTonalButton] (златен контейнер) — помощно действие, което се ползва често („Удължи“, „Опитай отново“);
 *  - [AppOutlinedButton] (контур) — другата възможност до главното и рядкото („Изход“, „Затвори“);
 *  - TextButton — връзка („Всички“) и бутоните на диалозите.
 * Формата е „хапче“, най-малката височина — [ButtonMinHeight], а на бутона през цялата ширина
 * (`prominent`) — [ProminentButtonMinHeight]. `FolkTokensTest` следи за голи Button( и подобни.
 */

/** Най-малката височина на бутон — колкото полето за докосване. */
val ButtonMinHeight = 48.dp

/** Главният бутон през цялата ширина на екран, лист или карта. */
val ProminentButtonMinHeight = 52.dp

private fun Modifier.buttonHeight(prominent: Boolean): Modifier = heightIn(min = if (prominent) ProminentButtonMinHeight else ButtonMinHeight)

/** Плътният бутон — главното действие. */
@Composable
fun AppButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    prominent: Boolean = false,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) = Button(onClick, modifier.buttonHeight(prominent), enabled = enabled, colors = colors, contentPadding = contentPadding, content = content)

/** Тоналният бутон — в златния контейнер на темата ([appTonalButtonColors]). */
@Composable
fun AppTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) = FilledTonalButton(
    onClick, modifier.buttonHeight(prominent = false), enabled = enabled, colors = appTonalButtonColors(), contentPadding = contentPadding, content = content,
)

/** Бутонът с контур; [prominent] — под главния бутон през цялата ширина (същата височина). */
@Composable
fun AppOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    prominent: Boolean = false,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) = OutlinedButton(
    onClick, modifier.buttonHeight(prominent), enabled = enabled, colors = colors, border = border, contentPadding = contentPadding, content = content,
)

/**
 * Иконата пред надписа на бутон: 18 dp (при едър шрифт расте с него до 24) и 8 dp до текста. Името е в
 * надписа — иконата не се чете.
 */
@Composable
fun ButtonIcon(icon: ImageVector) {
    val size = ButtonDefaults.IconSize * LocalDensity.current.fontScale.coerceIn(1f, MAX_ICON_SCALE)
    Icon(icon, contentDescription = null, modifier = Modifier.size(size))
    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
}

private const val MAX_ICON_SCALE = 1.34f
