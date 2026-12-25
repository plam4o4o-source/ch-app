package org.chyavorec.app.ui.components

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

/** Единствената карта в „Моето“: плъзгане настрани не я отваря, докосване — да ([swipeIsNotATap]). */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "w411dp-h800dp-xhdpi")
class TouchGuardsTest {
    @get:Rule val compose = createComposeRule()
    private var opened = 0

    @Test fun swipingTheOnlyCardDoesNotOpenIt() {
        compose.setContent {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Box(Modifier.testTag("card").swipeIsNotATap().width(380.dp).height(200.dp).clickable { opened++ })
                Box(Modifier.height(1200.dp))
            }
        }
        val card = compose.onNodeWithTag("card")
        for (ms in listOf(300L, 700L)) {
            card.performTouchInput { swipe(centerRight.copy(x = right * 0.85f), centerLeft.copy(x = right * 0.15f), ms) }
            card.performTouchInput { swipe(centerLeft.copy(x = right * 0.15f), centerRight.copy(x = right * 0.85f), ms) }
        }
        compose.waitForIdle()
        assertEquals(0, opened)
        card.performClick()
        compose.waitForIdle()
        assertEquals(1, opened)
    }
}
