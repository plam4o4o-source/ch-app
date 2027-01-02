package org.chyavorec.app.ui.components

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

/** Сигналът „от началото“ към раздел, който още не е на екрана ([TabReselectBus.showFromTop]). */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class TabReselectTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    /** На „Начало“ слушат двама — списъкът и търсенето: получават го и двамата, по веднъж, колкото и пъти да се отвори после. */
    @Test fun everyListenerOfAScreenOpenedLaterHearsItOnce() {
        val bus = TabReselectBus()
        var open by mutableStateOf(false)
        var list = 0
        var search = 0
        compose.setContent {
            CompositionLocalProvider(LocalTabReselect provides bus) {
                if (open) {
                    TabReselectEffect("home") { list++ }
                    TabReselectEffect("home") { search++ }
                }
            }
        }
        compose.runOnIdle { bus.showFromTop("home"); open = true }
        compose.waitForIdle()
        assertEquals(1 to 1, list to search)
        compose.runOnIdle { open = false }
        compose.runOnIdle { open = true }
        compose.waitForIdle()
        assertEquals(1 to 1, list to search)
        // Вече на екрана — веднага, пак и двамата.
        compose.runOnIdle { bus.showFromTop("home") }
        compose.waitForIdle()
        assertEquals(2 to 2, list to search)
    }
}
