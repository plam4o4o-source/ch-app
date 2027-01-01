package org.chyavorec.app.ui.screens.my

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.R
import org.chyavorec.app.TestBackend
import org.chyavorec.app.data.local.DiaryBook
import org.chyavorec.app.data.local.ReadingDiaryStore
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.LocalAppContainer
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
import java.time.Instant
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** Библиотеката е поправила заглавието след оценката: в историята стои оценката, а не отново „Хареса ли ти?“. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class HistoryCorrectedTitleTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val backend = TestBackend()
    private lateinit var c: AppContainer

    @Before fun setUp() = runBlocking<Unit> {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        backend.json(
            "${TestBackend.API}/v1/capabilities",
            """{"apiVersion":1,"login":true,"profile":true,"loans":true,"membership":false,"renew":true,"history":true,"messages":false}""",
        )
        backend.json(
            "${TestBackend.API}/v1/me/history",
            """{"items":[{"loanId":"L1","inv":7,"title":"Под игото. Роман","author":"Иван Вазов","dateOut":"2026-09-20","dateIn":"2026-10-10"}]}""",
        )
        c = backend.container(app, FixedClock(Instant.parse("2026-11-01T10:00:00Z")))
        assertIs<Outcome.Success<Unit>>(c.authRepository.login("0042", "1234".toCharArray(), remember = false))
        ReadingDiaryStore(c.database.readingDiary(), c.clock).run {
            rate(DiaryBook("Под игото", "Вазов, Иван", 7L, 2026), 4)
            setNote(DiaryBook("Под игото", "Вазов, Иван", 7L, 2026), "Чудесна")
        }
    }

    @After fun tearDown() = backend.shutdown()

    @Test fun theRatingIsShownUnderTheCorrectedTitle() {
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides c) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) { HistoryScreen(onBack = {}, navigate = {}, onLogin = {}) }
            }
        }
        compose.waitUntil(10_000) { shown("Под игото. Роман") }
        compose.waitUntil(10_000) { shown(app.getString(R.string.diary_title)) && shown("Чудесна") }
        assertTrue(!shown(app.getString(R.string.diary_question)), "пита се отново за вече оценена книга")
    }

    private fun shown(text: String) = compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
}
