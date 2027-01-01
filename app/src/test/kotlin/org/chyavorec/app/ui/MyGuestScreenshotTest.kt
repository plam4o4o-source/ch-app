package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.ContentBlocksView
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.screens.my.LoanDueCard
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.repository.SelfCardSave
import org.chyavorec.domain.model.ContentBlock
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.LoanSummary
import org.chyavorec.domain.model.Stat
import org.chyavorec.domain.model.TextRun
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Вълна 26 „my“: гостът в „Моето“ (покана за вход, не „Сесията е изтекла“ — тя остава за
 * прекратена от сървъра сесия), срок в почивен ден в „Моите книги“ и на „Начало“, въпросът
 * „Хареса ли ти?“ — един наведнъж — и броячите на „За нас“. Цялото приложение с моста на
 * [TestBackend]; снимките са за визуален преглед (клонът „screenshots“).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class MyGuestScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    /** Петък, 27.11.2026, 10:00 в София — последният работен ден преди почивните събота и неделя. */
    private val clock = FixedClock(Instant.parse("2026-11-27T08:00:00Z"))
    private lateinit var container: AppContainer

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        // С история („Какво съм чел“) — иначе като reader().
        backend.json(
            "${TestBackend.API}/v1/capabilities",
            """{"apiVersion":1,"login":true,"profile":true,"loans":true,"membership":true,"renew":true,"history":true,"messages":false}""",
        )
        backend.json("${TestBackend.API}/v1/me/messages", """{"messages":[]}""")
        container = backend.container(app, clock)
        app.container = container
    }

    @After fun tearDown() = backend.shutdown()

    private fun launch(deepLink: String? = null, mode: ThemeMode = ThemeMode.LIGHT) {
        compose.setContent {
            ChitalishteTheme(mode = mode) {
                ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(deepLink), showIntro = false)
            }
        }
    }

    private fun signIn() = runBlocking<Unit> {
        assertIs<Outcome.Success<Unit>>(container.authRepository.login("0042", "1234".toCharArray(), remember = false))
    }

    private fun waitFor(text: String, substring: Boolean = true) =
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text, substring = substring)).fetchSemanticsNodes().isNotEmpty() }

    private fun count(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().size

    private fun shown(text: String) {
        compose.waitForIdle()
        val nodes = compose.onAllNodes(hasText(text, substring = true))
        val n = nodes.fetchSemanticsNodes().size
        if ((0 until n).none { runCatching { nodes[it].assertIsDisplayed() }.isSuccess }) throw AssertionError("„$text“ не се вижда ($n в дървото)")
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

    // ── Гост ──────────────────────────────────────────────────────────────

    /** Вълна 37: гостът вижда трите врати — библиотеката (примерната карта и „Вход“), члена на читалището и заявлението. */
    @Test fun guestHubInvitesToSignIn() {
        launch()
        clickTab("Моето")
        waitFor("Така ще изглежда картата ти")
        waitFor("Чета в библиотеката")
        shown("Член съм на читалището")
        assertEquals(0, count("след вход"))
        // Отделният ред „Моето членство“ и групата „Членство“ ги няма вече.
        assertEquals(0, count("Моето членство"))
        compose.onAllNodes(hasText("Искам да стана член")).onFirst().performScrollTo()
        shown("Искам да стана член")
        shot("w26-my-01-guest-hub")
    }

    @Test fun guestLoansIsAnInvitationNotAnError() {
        launch(deepLink = "my/loans")
        waitFor("Влез, за да видиш книгите си")
        shown("напомняне преди срока")
        shown("Читателският номер и ПИН-ът са от библиотеката.")
        assertEquals(0, count("Сесията е изтекла"))
        assertEquals(0, count("Нещо се обърка"))
        shot("w26-my-02-guest-loans")
    }

    /** Членството в библиотеката е при читателската карта (въведена без вход): редът под нея води към поканата. */
    @Test fun guestMembershipIsAnInvitation() {
        runBlocking { assertEquals(SelfCardSave.SAVED, container.selfCardRepository.save("R-0042", "")) }
        launch()
        clickTab("Моето")
        waitFor("Читател на библиотеката")
        compose.onAllNodes(hasText("Читател на библиотеката", substring = true)).onFirst().performScrollTo().performClick()
        waitFor("Влез, за да видиш членството си")
        shown("Членство в библиотеката")
        shown("QR код")
        assertEquals(0, count("Сесията е изтекла"))
        shot("w26-my-03-guest-membership")
    }

    @Test fun guestHistoryIsAnInvitationDark() {
        launch(deepLink = "my/history", mode = ThemeMode.DARK)
        waitFor("Влез, за да видиш прочетеното")
        shown("читателският дневник")
        assertEquals(0, count("Сесията е изтекла"))
        shot("w26-my-04-guest-history-dark")
    }

    /** Сървърът прекратява сесията (отказано подновяване) — тук „Сесията е изтекла“ е вярно. */
    @Test fun sessionEndedByTheServerStillSaysExpired() {
        signIn()
        backend.routes["${TestBackend.API}/v1/me/loans"] = { MockResponse().setResponseCode(401).setBody("""{"error":"unauthorized"}""") }
        backend.routes["${TestBackend.API}/v1/auth/refresh"] = { MockResponse().setResponseCode(401).setBody("""{"error":"invalid_grant"}""") }
        launch(deepLink = "my/loans")
        waitFor("Сесията е изтекла")
        assertTrue(container.authRepository.sessionExpired.value)
        assertEquals(0, count("Влез, за да видиш книгите си"))
        shot("w26-my-05-session-expired")
    }

    // ── Срок в почивен ден ────────────────────────────────────────────────

    private fun loan(id: String, title: String, author: String, out: String, due: String) =
        """{"loanId":"$id","inv":${id.hashCode() and 0xffff},"title":"$title","author":"$author","dateOut":"$out","dateDue":"$due","renewPending":false,"canRenew":true}"""

    @Test fun loansShowTheClosedDayHint() {
        backend.loans(
            loan("L1", "Под игото", "Иван Вазов", "2026-10-31", "2026-11-28"),     // събота — утре; последният работен ден е днес
            loan("L2", "Тютюн", "Димитър Димов", "2026-11-10", "2026-12-02"),      // сряда — работен ден
            loan("L3", "Бай Ганьо", "Алеко Константинов", "2026-11-14", "2026-12-05"), // събота след седмица
        )
        signIn()
        launch(deepLink = "my/loans")
        waitFor("Под игото")
        waitFor("до днес 12:00")
        shown("В събота библиотеката не работи — върни книгата до днес 12:00")
        shot("w26-my-06-loans-closed-day")
        // Книгата до сряда (работен ден) е без бележка; „Бай Ганьо“ (събота след седмица) — „до петък“.
        compose.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("до петък 12:00", substring = true))
        shown("В събота библиотеката не работи — върни книгата до петък 12:00")
        assertEquals(1, count("до петък 12:00"))
    }

    /** Картата „Следващ срок“ на „Начало“ — със същия ред (работното време на библиотеката — вграденото: до 12:00). */
    @Test fun homeNextDueCardShowsTheClosedDayHint() {
        val today = LocalDate.of(2026, 11, 27)
        val sat = Loan("1", 101, "Под игото", "Иван Вазов", borrowedOn = "2026-10-31", dueOn = "2026-11-28", canRenew = true)
        val wed = Loan("2", 102, "Тютюн", "Димитър Димов", borrowedOn = "2026-11-10", dueOn = "2026-12-02", canRenew = true)
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    Column(
                        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).padding(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionLabel("Начало", Modifier.padding(start = 20.dp))
                        LoanDueCard(LoanSummary.of(listOf(sat, wed), today)!!, onClick = {}, modifier = Modifier.padding(horizontal = 16.dp))
                        LoanDueCard(LoanSummary.of(listOf(wed), today)!!, onClick = {}, modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
        waitFor("до днес 12:00")
        assertEquals(1, count("библиотеката не работи"))
        shot("w26-my-07-home-next-due-closed-day")
    }

    // ── „Хареса ли ти?“ — един въпрос наведнъж ───────────────────────────

    private fun read(id: String, title: String, author: String, out: String, back: String) =
        """{"loanId":"$id","inv":null,"title":"$title","author":"$author","dateOut":"$out","dateIn":"$back"}"""

    @Test fun historyAsksAboutOneBookAtATime() {
        backend.loans()
        backend.json(
            "${TestBackend.API}/v1/me/history",
            """{"items":[${listOf(
                read("H1", "Немили-недраги", "Вазов, Иван", "2026-11-02", "2026-11-25"),
                read("H2", "Чичовци", "Вазов, Иван", "2026-10-28", "2026-11-25"),
                read("H3", "Железният светилник", "Талев, Димитър", "2026-10-20", "2026-11-24"),
                read("H4", "Бай Ганьо", "Константинов, Алеко", "2026-10-10", "2026-11-20"),
                read("H5", "Тютюн", "Димов, Димитър", "2026-10-01", "2026-11-18"),
            ).joinToString(",")}],"generated":"2026-11-27T07:00:00Z"}""",
        )
        signIn()
        launch(deepLink = "my/history")
        waitFor("Немили-недраги")
        waitFor("Хареса ли ти?")
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        assertEquals(1, count("Хареса ли ти?"), "въпросът е под една книга, не под всяка")
        shot("w26-my-08-history-one-prompt")
    }

    // ── „За нас“: броячите ────────────────────────────────────────────────

    private val aboutBlocks = listOf(
        ContentBlock.Paragraph(listOf(TextRun("Народно читалище „Васил Левски – 1922“ е обществена организация с нестопанска цел, пазител на образованието, културата и народната традиция в с. Яворец от 1922 година до днес."))),
        ContentBlock.Stats(
            listOf(
                Stat("1922", "Година на основаване"), Stat("104", "Години история"),
                Stat("7200+", "Тома в библиотеката"), Stat("2", "Активни групи"),
            ),
        ),
        ContentBlock.Paragraph(listOf(TextRun("Нашата мисия"))),
        ContentBlock.Heading(2, "Какво представляваме"),
    )

    private fun about(mode: ThemeMode, name: String) {
        compose.setContent {
            ChitalishteTheme(mode = mode) {
                Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(20.dp)) {
                    ContentBlocksView(aboutBlocks, onLink = {}, onImage = {})
                }
            }
        }
        shown("Година на основаване")
        shown("7200+")
        assertEquals(0, count("1922Година"))
        shot(name)
    }

    @Test fun aboutCountersLight() = about(ThemeMode.LIGHT, "w26-my-09-about-counters-light")

    @Test fun aboutCountersDark() = about(ThemeMode.DARK, "w26-my-10-about-counters-dark")
}
