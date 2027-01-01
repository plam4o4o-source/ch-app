package org.chyavorec.app.ui

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.FakeBarcodeScanner
import org.chyavorec.app.FakeDeviceUnlock
import org.chyavorec.app.TestBackend
import org.chyavorec.app.TestResources
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.AppConfig
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.data.local.DiaryBook
import org.chyavorec.app.data.local.ReadingDiaryStore
import org.chyavorec.app.data.scan.ScanOutcome
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Instant
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Клавиатурата не закрива полето, в което се пише: номерът на ръка в „Сканиране“ и бележката в читателския
 * дневник — на страницата на книгата и в „Прочетени книги“. На легнал телефон над нея остават под 100 dp.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w360dp-h640dp-xhdpi")
class W48KeyboardTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val backend = TestBackend()
    private val density get() = app.resources.displayMetrics.density
    private val field = hasSetTextAction()

    @Before fun start() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.json("/katalog.json", TestResources.text("katalog-sample.json"))
        backend.json("/data/app-messages.json", "[]")
    }

    @After fun stop() = backend.shutdown()

    private fun show(c: AppContainer, link: String, fontScale: Float = 1f) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale)) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    ChitalishteRoot(c, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(link), showIntro = false)
                }
            }
        }
    }

    private fun shown(matcher: SemanticsMatcher) = compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

    private fun click(text: String) {
        val m = hasText(text, substring = true) and hasClickAction()
        compose.waitUntil(20_000) { shown(m) }
        compose.onAllNodes(m).onFirst().performScrollTo().performClick()
        compose.waitForIdle()
    }

    /** Полето на фокус се вижда поне [min] dp над клавиатурата [ime]. */
    private fun assertFieldAbove(ime: Int, min: Float) {
        compose.keyboard(ime)
        val height = compose.onRoot().fetchSemanticsNode().size.height / density
        val node = compose.onNode(field).fetchSemanticsNode()
        val visible = visibleAbove(node, height - ime, density)
        assertTrue(visible >= min, "над клавиатурата се виждат $visible dp от полето (${node.boundsInRoot} при екран $height dp и клавиатура $ime dp)")
    }

    private fun manualEntry(ime: Int, fontScale: Float = 1f) {
        val base = backend.base
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        val c = AppContainer(
            app, config, FixedClock(Instant.parse("2026-09-26T10:00:00Z")), XorTestCipher(), backend.client,
            scannerOverride = FakeBarcodeScanner(ScanOutcome.Cancelled),
        )
        show(c, "scan", fontScale)
        click("Въведи номера на ръка")
        compose.waitUntil(5_000) { shown(field) }
        compose.onNode(field).requestFocus()
        assertFieldAbove(ime, min = 40f)
        // До „Търси“ се стига с превъртане — и то е над клавиатурата.
        val button = hasText("Търси") and hasClickAction()
        compose.onAllNodes(button).onFirst().performScrollTo()
        compose.waitForIdle()
        val height = compose.onRoot().fetchSemanticsNode().size.height / density
        val visible = visibleAbove(compose.onAllNodes(button).onFirst().fetchSemanticsNode(), height - ime, density)
        assertTrue(visible >= 40f, "от „Търси“ се виждат $visible dp")
    }

    @Config(qualifiers = "bg-w800dp-h360dp-land-xhdpi")
    @Test fun manualNumberOnALowPhone() = manualEntry(ime = 200)

    @Config(qualifiers = "bg-w891dp-h411dp-land-xhdpi")
    @Test fun manualNumberOnAPhoneInLandscape() = manualEntry(ime = 200)

    @Test fun manualNumberWithTheLargestText() = manualEntry(ime = 260, fontScale = 2f)

    /** Влязъл читател с върната книга, на която вече е дал оценка — в дневника има „Добави бележка“. */
    private fun reader(): AppContainer = runBlocking {
        backend.reader()
        backend.json(
            "${TestBackend.API}/v1/capabilities",
            """{"apiVersion":1,"login":true,"profile":true,"loans":true,"membership":false,"renew":true,"history":true,"messages":false}""",
        )
        backend.json(
            "${TestBackend.API}/v1/me/history",
            """{"items":[{"loanId":"L1","inv":399666,"title":"\"Ох...\"","author":"Иван Вазов","dateOut":"2026-09-20","dateIn":"2026-10-10"}]}""",
        )
        val c = backend.container(app, FixedClock(Instant.parse("2026-11-01T10:00:00Z")), unlock = FakeDeviceUnlock(true, true))
        assertIs<Outcome.Success<Unit>>(c.authRepository.login("0042", "1234".toCharArray(), remember = false))
        assertIs<Outcome.Success<*>>(c.libraryRepository.history(force = true))
        ReadingDiaryStore(c.database.readingDiary(), c.clock).rate(DiaryBook("\"Ох...\"", "Иван Вазов", 399666, null), 4)
        c
    }

    private fun note(link: String) {
        show(reader(), link)
        click("Добави бележка")
        compose.waitUntil(5_000) { shown(field) }
        compose.onNode(field).requestFocus()
        assertFieldAbove(ime = 280, min = 48f)
    }

    @Test fun diaryNoteOnTheBookPage() = note("book/399666")

    @Test fun diaryNoteInTheHistory() = note("my/history")
}
