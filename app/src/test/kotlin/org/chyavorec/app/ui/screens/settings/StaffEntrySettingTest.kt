package org.chyavorec.app.ui.screens.settings

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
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
import org.chyavorec.app.data.local.SecureVerifierSessionStore
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.core.FixedClock
import org.chyavorec.data.members.VerifierInfo
import org.chyavorec.data.members.VerifierKeys
import org.chyavorec.data.members.VerifierSession
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File
import java.time.Instant
import kotlin.test.assertEquals

/**
 * „Настройки › За служителите на читалището › Проверка на членска карта“: редът е за всички
 * (входът е с код от администратора), води към проверката, а след вход на служител казва, че е влязъл.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class StaffEntrySettingTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val sessionFile get() = File(app.noBackupFilesDir, "secure/verifier-session.bin")

    @After fun cleanUp() { sessionFile.delete() }

    private fun launch(): MutableList<String> {
        val config = AppConfig(
            siteBaseUrl = "http://localhost", catalogUrls = emptyList(), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(app, config, FixedClock(Instant.parse("2026-12-21T10:00:00Z")), XorTestCipher(), OkHttpClient())
        val routes = mutableListOf<String>()
        compose.setContent {
            ChitalishteTheme {
                CompositionLocalProvider(LocalAppContainer provides container) { SettingsScreen(onBack = {}, navigate = { routes += it }) }
            }
        }
        return routes
    }

    private fun waitFor(text: String) =
        compose.waitUntil(10_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    @Test fun signedOutRowLeadsToTheCheck() {
        val routes = launch()
        waitFor(app.getString(R.string.settings_staff_verify))
        compose.onNode(hasText(app.getString(R.string.settings_staff).uppercase())).performScrollTo()
        compose.onNode(hasText(app.getString(R.string.settings_staff_verify_out))).performScrollTo()
        compose.onNode(hasText(app.getString(R.string.settings_staff_verify)) and hasClickAction()).performScrollTo().performClick()
        assertEquals(listOf(Routes.MEMBER_VERIFY), routes)
    }

    @Test fun signedInStaffSeesTheScanHint() {
        // Сесия на служител, записана както от входа (същият файл и шифър, без мост).
        runBlocking {
            SecureVerifierSessionStore(sessionFile, XorTestCipher()).save(
                VerifierSession(
                    accessToken = "verifier-token-1",
                    verifier = VerifierInfo("v1", "Секретар"),
                    organization = "НЧ",
                    keys = VerifierKeys("884e24b8", "enc-key-value", "public-key-value"),
                    keysValidUntil = "2027-01-18T00:00:00Z",
                ),
            )
        }
        launch()
        waitFor(app.getString(R.string.settings_staff_verify_in))
        compose.onNode(hasText(app.getString(R.string.settings_staff_verify_in))).performScrollTo()
    }
}
