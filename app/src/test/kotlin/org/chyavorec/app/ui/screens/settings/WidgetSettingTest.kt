package org.chyavorec.app.ui.screens.settings

import android.app.Application
import android.appwidget.AppWidgetManager
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import okhttp3.OkHttpClient
import org.chyavorec.app.AppConfig
import org.chyavorec.app.R
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.core.FixedClock
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Instant

/** „Настройки › Уиджети“: по един ред за всеки уиджет (вкл. „Моята карта“), щом началният екран го позволява. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class WidgetSettingTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()

    @Test fun everyWidgetCanBeAddedFromSettings() {
        shadowOf(AppWidgetManager.getInstance(app)).setRequestPinAppWidgetSupported(true)
        val config = AppConfig(
            siteBaseUrl = "http://localhost", catalogUrls = emptyList(), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(app, config, FixedClock(Instant.parse("2026-12-22T10:00:00Z")), XorTestCipher(), OkHttpClient())
        compose.setContent {
            ChitalishteTheme {
                CompositionLocalProvider(LocalAppContainer provides container) { SettingsScreen(onBack = {}, navigate = {}) }
            }
        }
        val card = app.getString(R.string.settings_widget_card_add)
        compose.waitUntil(10_000) { compose.onAllNodes(hasText(card)).fetchSemanticsNodes().isNotEmpty() }
        for (title in listOf(app.getString(R.string.settings_widget_add), card, app.getString(R.string.settings_widget_book_add))) {
            compose.onNode(hasText(title) and hasClickAction()).performScrollTo()
        }
    }
}
