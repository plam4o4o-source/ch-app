package org.chyavorec.app.ui.components

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.screens.membership.JoinScreen
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.core.FixedClock
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Картата не остава в „Скорошни“ и в снимки: FLAG_SECURE само докато е на екрана. */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class)
class SecureScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val secure get() = compose.activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0

    @Test fun flagIsSetWhileShownAndClearedOnLeaving() {
        val card = mutableStateOf(true)
        val fullscreen = mutableStateOf(false)
        compose.setContent {
            if (card.value) SecureScreen()
            if (fullscreen.value) SecureScreen()
        }
        compose.waitForIdle()
        assertTrue(secure)
        // Преходът „карта → цял екран“: двата екрана са за миг заедно — излизащият не сваля флага.
        fullscreen.value = true
        compose.waitForIdle()
        card.value = false
        compose.waitForIdle()
        assertTrue(secure)
        fullscreen.value = false
        compose.waitForIdle()
        assertFalse(secure)
    }

    /** „Стани член“: името, адресът и телефонът се пишат тук — и те не остават в „Скорошни“. */
    @Test fun theMembershipApplicationIsProtected() {
        val app = ApplicationProvider.getApplicationContext<WorkerTestApp>()
        val backend = TestBackend().start()
        try {
            app.container = backend.container(app, FixedClock(Instant.parse("2026-12-18T10:00:00Z")))
            val open = mutableStateOf(true)
            compose.setContent {
                ChitalishteTheme {
                    CompositionLocalProvider(LocalAppContainer provides app.container) { if (open.value) JoinScreen(onBack = {}, navigate = {}) }
                }
            }
            compose.waitForIdle()
            assertTrue(secure)
            open.value = false
            compose.waitForIdle()
            assertFalse(secure)
        } finally {
            backend.shutdown()
        }
    }
}
