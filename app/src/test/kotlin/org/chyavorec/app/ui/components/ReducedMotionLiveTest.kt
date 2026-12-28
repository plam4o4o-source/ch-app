package org.chyavorec.app.ui.components

import android.app.Application
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** „Премахване на анимациите“ важи веднага — и когато се включи, докато приложението е отворено. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class ReducedMotionLiveTest {
    @get:Rule val compose = createComposeRule()
    private val resolver get() = ApplicationProvider.getApplicationContext<Application>().contentResolver
    private val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)

    private fun scale(value: Float) {
        Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, value)
        resolver.notifyChange(uri, null)
        compose.waitForIdle()
    }

    @After fun restore() {
        Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }

    /** Наблюдателите на [observeReducedMotion] (Compose има и свой за същата настройка). */
    private fun observers() = shadowOf(resolver).getContentObservers(uri).count { "MotionKt" in it.javaClass.name }

    @Test fun theFlagFollowsTheSettingWhileTheAppIsOpen() {
        var reduced = false
        var shown by mutableStateOf(true)
        compose.setContent { if (shown) reduced = observeReducedMotion() }
        compose.waitForIdle()
        assertFalse(reduced)
        scale(0f)
        assertTrue(reduced, "изключени анимации — веднага, без ново показване на екрана")
        scale(1f)
        assertFalse(reduced)
        assertEquals(1, observers())
        shown = false
        compose.waitForIdle()
        assertEquals(0, observers(), "затворен екран не оставя наблюдател")
    }
}
