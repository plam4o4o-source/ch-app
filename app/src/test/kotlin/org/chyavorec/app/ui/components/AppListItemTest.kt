package org.chyavorec.app.ui.components

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals

/**
 * Мерките на реда — като досегашния ListItem (старата форма е отменена в material3 1.5):
 * 16 dp встрани и между иконите и текста, 56/72 dp височина; три реда (пренесено пояснение или
 * надзаглавие с пояснение) — 12 dp отгоре и подравняване горе.
 */
@RunWith(AndroidJUnit4::class)
// Истинско пренасяне на текста (шрифтове и редове) — само в NATIVE графиката.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "w200dp-h400dp-xhdpi")
class AppListItemTest {
    @get:Rule val compose = createComposeRule()

    private fun show(supporting: String? = null, overline: Boolean = false, leadingHeight: Int = 24) {
        compose.setContent {
            MaterialTheme {
                Column(Modifier.fillMaxWidth()) {
                    AppListItem(
                        headlineContent = { Text("Ред", Modifier.testTag("headline")) },
                        overlineContent = if (overline) ({ Text("Раздел") }) else null,
                        supportingContent = supporting?.let { { Text(it) } },
                        leadingContent = { Box(Modifier.size(24.dp, leadingHeight.dp).testTag("leading")) },
                        trailingContent = { Box(Modifier.size(24.dp).testTag("trailing")) },
                        modifier = Modifier.testTag("item"),
                    )
                }
            }
        }
    }

    @Test fun oneLineHasTheBaselineSpacing() {
        show()
        compose.onNodeWithTag("item").assertHeightIsEqualTo(56.dp)
        compose.onNodeWithTag("leading", useUnmergedTree = true).assertLeftPositionInRootIsEqualTo(16.dp)
        // 16 + 24 (иконата) + 16.
        compose.onNodeWithTag("headline", useUnmergedTree = true).assertLeftPositionInRootIsEqualTo(56.dp)
        // 200 − 16 − 24.
        compose.onNodeWithTag("trailing", useUnmergedTree = true).assertLeftPositionInRootIsEqualTo(160.dp)
        // Центрирано: (56 − 24) / 2.
        compose.onNodeWithTag("leading", useUnmergedTree = true).assertTopPositionInRootIsEqualTo(16.dp)
    }

    @Test fun twoLineIs72dp() {
        show(supporting = "Пояснение")
        compose.onNodeWithTag("item").assertHeightIsEqualTo(72.dp)
        compose.onNodeWithTag("leading", useUnmergedTree = true).assertTopPositionInRootIsEqualTo(24.dp)
    }

    @Test fun wrappedSupportingIsThreeLineTopAlignedWith12dp() {
        show(supporting = "Дълго пояснение, което се пренася на още един ред", leadingHeight = 160)
        // 12 + 160 (по-високо от текста) + 12.
        compose.onNodeWithTag("item").assertHeightIsEqualTo(184.dp)
        compose.onNodeWithTag("leading", useUnmergedTree = true).assertTopPositionInRootIsEqualTo(12.dp)
        compose.onNodeWithTag("headline", useUnmergedTree = true).assertTopPositionInRootIsEqualTo(12.dp)
    }

    @Test fun overlineWithSupportingIsThreeLine() {
        show(supporting = "Пояснение", overline = true)
        // Три реда текст: поне 88 dp, всичко — 12 dp от горния край.
        compose.onNodeWithTag("leading", useUnmergedTree = true).assertTopPositionInRootIsEqualTo(12.dp)
        compose.onNodeWithTag("trailing", useUnmergedTree = true).assertTopPositionInRootIsEqualTo(12.dp)
    }

    @Test fun lineCountFollowsTheOldRules() {
        assertEquals(1, listItemLines(hasOverline = false, hasSupporting = false, supportingMultiline = false))
        assertEquals(2, listItemLines(hasOverline = true, hasSupporting = false, supportingMultiline = false))
        assertEquals(2, listItemLines(hasOverline = false, hasSupporting = true, supportingMultiline = false))
        assertEquals(3, listItemLines(hasOverline = true, hasSupporting = true, supportingMultiline = false))
        assertEquals(3, listItemLines(hasOverline = false, hasSupporting = true, supportingMultiline = true))
    }
}
