package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import org.chyavorec.app.TestBackend
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.core.FixedClock
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Сайтът и каталогът не отговарят, а телефонът е с интернет — на малък екран (320×640 dp): казва се истинската причина и
 * „Опитай отново“ се вижда над долната лента, без превъртане.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w320dp-h640dp-mdpi")
class SilentServerScreensTest {
    @get:Rule val compose = createComposeRule()

    private fun count(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().size

    private fun check(tab: String) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        TestBackend.allowNotificationsAndNetwork(app)
        val backend = TestBackend().start()
        val container = backend.container(app, FixedClock(Instant.parse("2026-09-26T10:00:00Z")))
        backend.shutdown()
        compose.setContent {
            ChitalishteTheme { ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(tab), showIntro = false) }
        }
        compose.waitUntil(20_000) { count("Няма отговор") > 0 }
        compose.waitForIdle()
        val screen = compose.captureScreen()
        File("build/reports/screenshots").apply { mkdirs() }.resolve("w48-silent-server-$tab.png").outputStream()
            .use { screen.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertEquals(0, count("Няма връзка") + count("Няма интернет") + count("интернет връзката си"))
        val bar = compose.onAllNodes(hasText("Моето") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).onFirst().fetchSemanticsNode().boundsInRoot
        val retry = compose.onAllNodes(hasText("Опитай отново") and hasClickAction()).onFirst().fetchSemanticsNode()
        assertTrue(retry.boundsInRoot.height >= retry.size.height - 1 && retry.boundsInRoot.bottom <= bar.top, "$tab: ${retry.boundsInRoot}, лентата е от ${bar.top}")
    }

    @Test fun news() = check("news")

    @Test fun catalog() = check("catalog")
}
