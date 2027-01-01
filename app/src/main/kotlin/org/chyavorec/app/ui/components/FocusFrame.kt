package org.chyavorec.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Рамка около елемента, докато е на фокус от клавиатура (таблет, Chromebook) — за кориците и картите, които нямат
 * обичайния ефект при докосване ([androidx.compose.foundation.Indication]) и иначе фокусът им не личи. Двойна е — цветът
 * на темата отвън и фонът ѝ отвътре, — за да се вижда върху всякаква корица. При докосване фокус няма и нищо не се рисува.
 */
@Composable
internal fun Modifier.focusFrame(interaction: InteractionSource, shape: Shape): Modifier {
    val focused by interaction.collectIsFocusedAsState()
    if (!focused) return this
    return border(3.dp, MaterialTheme.colorScheme.primary, shape).border(4.5.dp, MaterialTheme.colorScheme.surface, shape)
}
