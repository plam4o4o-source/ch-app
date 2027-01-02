package org.chyavorec.app.ui.components

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.TestBackend
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.screens.events.EventsContent
import org.chyavorec.app.ui.screens.events.EventsViewModel
import org.chyavorec.app.ui.screens.news.NewsListScreen
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Списък, оставен най-горе, показва и новото, което идва отпред — нова новина след тихото опресняване при връщане, проява в
 * по-ранен месец; без [StayAtTop] то е скрито над екрана (списъкът пази мястото си по ключ). Който е превъртял надолу,
 * остава, където е чел.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class StayAtTopTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val backend = TestBackend()
    private val clock = FixedClock(Instant.parse("2026-09-26T10:00:00Z"))

    private fun news(from: Int) = (from..25).joinToString(",", "[", "]") { i ->
        """{"id":"n-$i","title":"Новина номер $i","date":"2026-08-${(30 - i).toString().padStart(2, '0')}",
            "category":"Събитие","excerpt":"Кратко описание.","content":"<p>Текст $i.</p>"}"""
    }

    @Before fun start() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(ApplicationProvider.getApplicationContext())
        backend.json("/data/news.json", news(1))
    }

    private fun show(content: @Composable (AppContainer) -> Unit) {
        val container = backend.container(ApplicationProvider.getApplicationContext(), clock)
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container) { ChitalishteTheme { content(container) } }
        }
    }

    private fun showNews() {
        show { NewsListScreen(navigate = {}) }
        await("Новина номер 1")
    }

    @After fun stop() = backend.shutdown()

    private fun shown(text: String) = compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
    private fun await(text: String) {
        compose.waitUntil(15_000) { shown(text) }
        compose.waitForIdle()
    }

    /** Приложението е във фон повече от час, на сайта излиза нова новина, човекът се връща. */
    private fun returnLater() {
        backend.json("/data/news.json", news(0))
        clock.advanceSeconds(3_700)
        val before = backend.count("/data/news.json")
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        // waitForIdle — зареждането продължава на главната нишка, а условието само по себе си не я пуска.
        compose.waitUntil(15_000) { compose.waitForIdle(); backend.count("/data/news.json") > before }
    }

    private fun assertNewestIsOnTop() {
        showNews()
        returnLater()
        await("Новина номер 0")
        compose.onAllNodes(hasText("Новина номер 0")).onFirst().assertIsDisplayed()
    }

    @Test fun theNewestIsShownWhenTheListWasAtTheTop() = assertNewestIsOnTop()

    @Test @Config(qualifiers = "bg-w1280dp-h800dp-xhdpi")
    fun theNewestIsShownInTheTabletGridToo() = assertNewestIsOnTop()

    private fun segment(label: String) {
        compose.onAllNodes(hasText(label) and hasClickAction()).onFirst().performClick()
        compose.waitForIdle()
    }

    /** Новината излиза, докато е избран „Календар“ — списъкът тогава не е на екрана, но при връщане тя пак е отгоре. */
    @Test fun theNewestIsShownAfterTheCalendarWasOpen() {
        showNews()
        segment("Календар")
        assertTrue(!shown("Новина номер 1"))
        returnLater()
        repeat(20) { Thread.sleep(50); compose.waitForIdle() }
        segment("Новини")
        await("Новина номер 2")
        compose.onAllNodes(hasText("Новина номер 0")).onFirst().assertIsDisplayed()
    }

    @Test fun theReadersPlaceIsKept() {
        showNews()
        compose.onRoot().performTouchInput {
            swipe(Offset(centerX, height * 0.8f), Offset(centerX, height * 0.3f), durationMillis = 400)
        }
        compose.waitForIdle()
        val visible = (1..25).first { i -> compose.onAllNodes(hasText("Новина номер $i")).fetchSemanticsNodes().any { it.boundsInRoot.top > 700f } }
        val top = { compose.onAllNodes(hasText("Новина номер $visible")).onFirst().fetchSemanticsNode().boundsInRoot.top }
        val before = top()
        returnLater()
        // Новият списък е дошъл (броят страници се вижда от заявката) и е показан.
        repeat(20) { Thread.sleep(50); compose.waitForIdle() }
        assertEquals(before, top(), 1f)
        assertTrue(!shown("Новина номер 0"))
    }

    private fun event(day: Int, month: Int, title: String) =
        """{"id":"event-$month-$day","type":"event","title":"$title","url":"/events","day":"$day","monthNum":"$month","year":2026,"excerpt":""}"""

    private fun site(vararg events: String) = backend.json("/javora/index.json", """{"generated":"2026-09-26","docs":[${events.joinToString(",")}]}""")

    /** Първата проява беше през ноември, а на сайта излиза една за октомври — с нейния месец отпред. */
    @Test fun anEventInAnEarlierMonthIsShown() {
        val november = (10..25).map { event(it, 11, "Проява номер $it") }.toTypedArray()
        site(*november)
        lateinit var vm: EventsViewModel
        show { c ->
            vm = remember { EventsViewModel(c.eventsRepository, c.reminders, c.clock) }
            EventsContent(vm, navigate = {})
        }
        await("Проява номер 10")
        site(event(20, 10, "Нова проява"), *november)
        clock.advanceSeconds(6 * 60) // индексът на сайта се помни 5 минути
        vm.refresh()
        await("Нова проява")
        compose.onAllNodes(hasText("Нова проява")).onFirst().assertIsDisplayed()
    }

    /** Същото, когато новата проява дойде, докато се гледа месецът в календара. */
    @Test fun anEventAddedWhileTheMonthIsShownIsOnTopInTheList() {
        val november = (10..25).map { event(it, 11, "Проява номер $it") }.toTypedArray()
        site(*november)
        lateinit var vm: EventsViewModel
        show { c ->
            vm = remember { EventsViewModel(c.eventsRepository, c.reminders, c.clock) }
            EventsContent(vm, navigate = {})
        }
        await("Проява номер 10")
        vm.setCalendarMode(true)
        compose.waitForIdle()
        site(event(20, 10, "Нова проява"), *november)
        clock.advanceSeconds(6 * 60)
        vm.refresh()
        compose.waitUntil(15_000) { compose.waitForIdle(); vm.ui.value.state.data.orEmpty().any { it.title == "Нова проява" } }
        vm.setCalendarMode(false)
        await("Проява номер 11")
        compose.onAllNodes(hasText("Нова проява")).onFirst().assertIsDisplayed()
    }
}
