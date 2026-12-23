package org.chyavorec.app.ui.screens.yavora

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.work.WorkerTestApp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Клавиатурата скъсява разговора: краят му остава видим, а прочетеното по-нагоре не мърда. */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class)
class YavoraKeyboardTest {
    @get:Rule val compose = createComposeRule()
    private val list = LazyListState()
    private var height by mutableStateOf(600)

    private fun show() {
        compose.setContent {
            KeepEndWhenShorter(list)
            LazyColumn(Modifier.fillMaxWidth().height(height.dp), state = list) {
                items(ROWS) { Box(Modifier.fillMaxWidth().height(100.dp)) }
            }
        }
        compose.waitForIdle()
    }

    private fun resize(to: Int) {
        height = to
        compose.waitForIdle()
    }

    private fun scrollTo(index: Int) {
        compose.runOnIdle { list.requestScrollToItem(index) }
        compose.waitForIdle()
    }

    @Test fun theEndStaysVisibleWhileTheKeyboardOpens() {
        show()
        scrollTo(ROWS - 1)
        assertFalse(list.canScrollForward)
        // Отваря се на няколко кадъра.
        listOf(560, 480, 390, 300).forEach { h ->
            resize(h)
            assertFalse(list.canScrollForward, "$h dp")
        }
        assertEquals(ROWS - 1, list.layoutInfo.visibleItemsInfo.last().index)
        resize(600)
        assertFalse(list.canScrollForward)
    }

    @Test fun earlierMessagesDoNotMove() {
        show()
        scrollTo(3)
        resize(300)
        assertEquals(3 to 0, list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset)
        assertTrue(list.canScrollForward)
    }

    private companion object { const val ROWS = 20 }
}
