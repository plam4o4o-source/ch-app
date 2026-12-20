package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.printToString
import androidx.compose.ui.semantics.SemanticsActions
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.screens.membership.JoinDraft
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant

/**
 * Откъде се стига до „Стани член“: поканата в „Моето членство“ за гост и плочката в „Още“, и
 * адресът chyavorec.org/chlenstvo. Цялото приложение с моста на [TestBackend] (без вход).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class JoinEntryScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val clock = FixedClock(Instant.parse("2026-12-05T08:00:00Z"))
    private lateinit var container: AppContainer

    @Before fun setUp() {
        JoinDraft.clear()
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        container = backend.container(app, clock)
        app.container = container
    }

    @After fun tearDown() {
        JoinDraft.clear()
        backend.shutdown()
    }

    private fun launch(deepLink: String? = null, mode: ThemeMode = ThemeMode.LIGHT) {
        compose.setContent {
            ChitalishteTheme(mode = mode) {
                ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(deepLink), showIntro = false)
            }
        }
    }

    private fun waitFor(text: String) {
        try {
            compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }
        } catch (e: androidx.compose.ui.test.ComposeTimeoutException) {
            // Какво има на екрана вместо това — за прегледа на неуспеха в CI.
            throw AssertionError("„$text“ не се появи. Екранът:\n" + compose.onRoot().printToString(maxDepth = 40), e)
        }
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun clickTab(label: String) {
        val m = hasText(label) and isSelectable()
        compose.waitUntil(10_000) { compose.onAllNodes(m).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(m).onFirst().performClick()
    }

    @Test fun guestMembershipInvitesToJoin() {
        launch()
        clickTab("Моето")
        waitFor("Моето членство")
        // Редът в „Моето“ влиза с анимация: докосване по координати по време на нея понякога не
        // стига до реда — затова действието на самия ред, след като екранът се успокои.
        compose.waitForIdle()
        compose.onAllNodes(hasText("Моето членство", substring = true) and hasClickAction()).onFirst()
            .performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        waitFor("Още не си член?")
        compose.onAllNodes(hasText("Още не си член?")).onFirst().performScrollTo()
        shot("w27-join-11-guest-membership-invite")
        // Действието на бутона (не докосване по координати — под него може да е лента на системата).
        compose.onAllNodes(hasText("Стани член") and hasClickAction()).onFirst().performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitFor("Изпрати заявлението")
        waitFor("Име, презиме и фамилия")
    }

    @Test fun moreTileOpensTheForm() {
        launch(mode = ThemeMode.DARK)
        clickTab("Още")
        waitFor("Стани член")
        compose.onAllNodes(hasText("Стани член")).onFirst().performScrollTo()
        shot("w27-join-12-more-tile-dark")
        compose.onAllNodes(hasText("Стани член")).onFirst().performClick()
        waitFor("Изпрати заявлението")
        shot("w27-join-13-form-from-more-dark")
    }

    @Test fun siteLinkOpensTheForm() {
        launch(deepLink = "https://chyavorec.org/chlenstvo")
        waitFor("Изпрати заявлението")
    }
}
