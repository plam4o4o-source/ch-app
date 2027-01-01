package org.chyavorec.app.ui

import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onRoot
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.roundToInt

/**
 * Отстъпите на прозореца — както ги съобщава системата на изгледа на Compose: горна лента [status], системна
 * навигация [navigation] и клавиатура [ime] (`0` — прибрана), в dp. Височината на клавиатурата е от долния ръб на екрана.
 */
internal fun ComposeTestRule.keyboard(ime: Int, navigation: Int = 24, status: Int = 24) {
    val root: RootForTest? = onRoot().fetchSemanticsNode().root
    val view = (root as ViewRootForTest).view
    val density = view.resources.displayMetrics.density
    fun px(dp: Int) = (dp * density).roundToInt()
    val value = WindowInsetsCompat.Builder()
        .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, px(status), 0, 0))
        .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, px(navigation)))
        .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, px(ime)))
        .setVisible(WindowInsetsCompat.Type.ime(), ime > 0)
        .build()
    runOnUiThread { ViewCompat.dispatchApplyWindowInsets(view, value) }
    waitForIdle()
    mainClock.advanceTimeBy(1_500)
    waitForIdle()
}

/** Колко dp от височината на [node] се виждат над [bottom] dp от горния ръб на екрана (останалото е закрито или извън него). */
internal fun visibleAbove(node: SemanticsNode, bottom: Float, density: Float): Float {
    val r = node.boundsInRoot
    return ((minOf(r.bottom / density, bottom) - r.top / density)).coerceAtLeast(0f)
}
