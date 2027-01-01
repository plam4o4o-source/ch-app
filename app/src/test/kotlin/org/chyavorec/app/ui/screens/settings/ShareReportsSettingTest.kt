package org.chyavorec.app.ui.screens.settings

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.chyavorec.app.AppConfig
import org.chyavorec.app.R
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.diagnostics.Telemetry
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** „Настройки › Данни“: отчетите за сривове и бързодействие са изключени и всеки се включва отделно. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class ShareReportsSettingTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private lateinit var container: AppContainer

    private fun show(telemetry: Telemetry?) {
        val config = AppConfig(
            siteBaseUrl = "http://localhost", catalogUrls = emptyList(), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        container = AppContainer(app, config, FixedClock(Instant.parse("2026-12-22T10:00:00Z")), XorTestCipher(), OkHttpClient(), telemetryOverride = telemetry)
        compose.setContent {
            ChitalishteTheme {
                CompositionLocalProvider(LocalAppContainer provides container) { SettingsScreen(onBack = {}, navigate = {}) }
            }
        }
        compose.waitUntil(10_000) { compose.onAllNodes(hasText(app.getString(R.string.settings_clear_cache))).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun switch(title: Int) = compose.onNode(hasText(app.getString(title)) and isSelectable())

    @After fun tearDown() = runBlocking<Unit> { container.settings.setShareCrashes(false); container.settings.setSharePerformance(false) }

    @Test fun bothAreOffAndEachIsItsOwnChoice() {
        show(object : Telemetry by Telemetry.None { override val available = true })
        val crashes = switch(R.string.settings_share_crashes).performScrollTo()
        crashes.assertIsNotSelected()
        switch(R.string.settings_share_performance).assertIsNotSelected()
        crashes.performClick()
        compose.waitUntil(10_000) { runBlocking { container.settings.current().shareCrashes } }
        // Записаното стига до екрана отделно (Flow от DataStore) — изчаква се и самият превключвател.
        val shown = hasText(app.getString(R.string.settings_share_crashes)) and isSelectable() and isSelected()
        compose.waitUntil(10_000) { compose.onAllNodes(shown).fetchSemanticsNodes().isNotEmpty() }
        crashes.assertIsSelected()
        switch(R.string.settings_share_performance).assertIsNotSelected()
        assertEquals(false, runBlocking { container.settings.current().sharePerformance })
    }

    @Test fun withoutFirebaseThereIsNothingToChoose() {
        show(Telemetry.None)
        assertTrue(compose.onAllNodes(hasText(app.getString(R.string.settings_share_crashes))).fetchSemanticsNodes().isEmpty())
    }
}
