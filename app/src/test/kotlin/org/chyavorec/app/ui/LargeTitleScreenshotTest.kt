package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.screens.gallery.GalleryScreen
import org.chyavorec.app.ui.screens.gallery.GalleryTestSite
import org.chyavorec.app.ui.screens.messages.MessagesScreen
import org.chyavorec.app.ui.screens.settings.SettingsScreen
import org.chyavorec.app.ui.screens.site.ContactsScreen
import org.chyavorec.app.ui.screens.site.DocumentsScreen
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals

/**
 * Предложение 05 (вълна 31): вътрешните екрани („Настройки“, „Контакти“, „Галерия“, „Документи“,
 * „Съобщения“) — с голямо заглавие (Cormorant) и шевица под него, което при превъртане се прибира в
 * малката лента. При много едър шрифт и в нисък (хоризонтален) прозорец — само малката лента.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class LargeTitleScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private val messages = """[{"id":"msg-1","title":"Промяна в работното време","body":"От 1 октомври библиотеката работи до 17:00.",
        "audience":"all","priority":"high","createdAt":"2026-09-25T08:00:00Z"},
        {"id":"msg-2","title":"Общо събрание на членовете","body":"Събранието е в салона на читалището от 18:00.","audience":"all",
        "createdAt":"2026-09-24T08:00:00Z"}]"""

    @After fun tearDown() {
        GalleryTestSite.resetImageLoader()
        backend.shutdown()
    }

    private fun waitFor(text: String) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun render(mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f, screen: @Composable () -> Unit) {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.json("/data/app-messages.json", messages)
        backend.routes[GalleryTestSite.PATH] = { MockResponse().setHeader("Content-Type", "text/html; charset=utf-8").setBody(GalleryTestSite.html()) }
        (1..GalleryTestSite.COUNT).forEach { n -> backend.routes["/g/$n.png"] = { GalleryTestSite.image("/g/$n.png")!! } }
        GalleryTestSite.useImageLoader(app)
        val container = backend.container(app, FixedClock(Instant.parse("2026-12-16T08:00:00Z")))
        app.container = container
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalAppContainer provides container, LocalDensity provides Density(d.density, fontScale)) {
                ChitalishteTheme(mode = mode) { screen() }
            }
        }
    }

    /** Заглавията (heading), които TalkBack вижда в момента. */
    private fun headings(): List<String> =
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            .fetchSemanticsNodes().map { n -> n.config.getOrElse(SemanticsProperties.Text) { emptyList() }.joinToString(" ") }

    private fun scrollDown() {
        repeat(2) { compose.onAllNodes(hasScrollAction()).onFirst().performTouchInput { swipeUp() } }
        compose.waitForIdle()
    }

    @Test fun settingsExpanded() {
        render { SettingsScreen(onBack = {}, navigate = {}) }
        waitFor("Изглед")
        // Голямото заглавие е единственото „Настройки“ за TalkBack (в малката лента е скрито).
        assertEquals(1, headings().count { it == "Настройки" }, headings().toString())
        shot("w31-title-settings-expanded")
    }

    @Test fun settingsCollapsed() {
        render { SettingsScreen(onBack = {}, navigate = {}) }
        waitFor("Изглед")
        scrollDown()
        assertEquals(1, compose.onAllNodes(hasText("Настройки")).fetchSemanticsNodes().size, "прибрано — името е в малката лента")
        shot("w31-title-settings-collapsed")
    }

    @Test fun settingsDark() {
        render(ThemeMode.DARK) { SettingsScreen(onBack = {}, navigate = {}) }
        waitFor("Изглед")
        shot("w31-title-settings-dark")
    }

    /** Много едър шрифт: само малката лента (голямото заглавие би заело половин екран). */
    @Test fun settingsLargeFontKeepsTheSmallBar() {
        render(fontScale = 1.6f) { SettingsScreen(onBack = {}, navigate = {}) }
        waitFor("Изглед")
        shot("w31-title-settings-font16")
    }

    /** Шрифт 1.3: голямото заглавие остава. */
    @Test fun settingsFont13() {
        render(fontScale = 1.3f) { SettingsScreen(onBack = {}, navigate = {}) }
        waitFor("Изглед")
        shot("w31-title-settings-font13")
    }

    /** Телефон хоризонтално (нисък прозорец): само малката лента. */
    @Config(qualifiers = "bg-w891dp-h411dp-xhdpi")
    @Test fun settingsLandscapeKeepsTheSmallBar() {
        render { SettingsScreen(onBack = {}, navigate = {}) }
        waitFor("Изглед")
        shot("w31-title-settings-landscape")
    }

    @Test fun contacts() {
        render { ContactsScreen(onBack = {}) }
        waitFor("Работно време")
        shot("w31-title-contacts")
    }

    @Test fun gallery() {
        render { GalleryScreen(onBack = {}, navigate = {}) }
        waitFor(GalleryTestSite.ALBUM)
        shot("w31-title-gallery")
    }

    @Test fun documents() {
        render { DocumentsScreen(onBack = {}, openLink = {}) }
        waitFor("Документи и архив")
        shot("w31-title-documents")
    }

    @Test fun messages() {
        render { MessagesScreen(onBack = {}, openLink = {}) }
        waitFor("Общо събрание на членовете")
        shot("w31-title-messages")
    }

    @Config(qualifiers = "bg-w840dp-h1000dp-xhdpi")
    @Test fun settingsTablet() {
        render { SettingsScreen(onBack = {}, navigate = {}) }
        waitFor("Изглед")
        shot("w31-title-settings-tablet")
    }
}
