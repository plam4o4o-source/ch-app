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

/**
 * Мерките на реда — като досегашния ListItem (старата форма е отменена в material3 1.5):
 * 16 dp встрани и между иконите и текста, 56/72 dp височина, 12 dp отгоре за ред с три реда.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "w200dp-h400dp-xhdpi")
class AppListItemTest {
    @get:Rule val compose = createComposeRule()

    private fun show(supporting: Boolean = false, threeLine: Boolean = false, leadingHeight: Int = 24) {
        compose.setContent {
            MaterialTheme {
                Column(Modifier.fillMaxWidth()) {
                    AppListItem(
                        headlineContent = { Text("Ред", Modifier.testTag("headline")) },
                        supportingContent = if (supporting) ({ Text("Пояснение") }) else null,
                        leadingContent = { Box(Modifier.size(24.dp, leadingHeight.dp).testTag("leading")) },
                        trailingContent = { Box(Modifier.size(24.dp).testTag("trailing")) },
                        modifier = Modifier.testTag("item"),
                        threeLine = threeLine,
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
        show(supporting = true)
        compose.onNodeWithTag("item").assertHeightIsEqualTo(72.dp)
        compose.onNodeWithTag("leading", useUnmergedTree = true).assertTopPositionInRootIsEqualTo(24.dp)
    }

    @Test fun threeLineIsTopAlignedWith12dp() {
        show(supporting = true, threeLine = true, leadingHeight = 96)
        // 12 + 96 + 12.
        compose.onNodeWithTag("item").assertHeightIsEqualTo(120.dp)
        compose.onNodeWithTag("leading", useUnmergedTree = true).assertTopPositionInRootIsEqualTo(12.dp)
        compose.onNodeWithTag("headline", useUnmergedTree = true).assertTopPositionInRootIsEqualTo(12.dp)
    }
}
