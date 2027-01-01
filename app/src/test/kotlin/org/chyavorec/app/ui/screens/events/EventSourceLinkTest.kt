package org.chyavorec.app.ui.screens.events

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.TestBackend
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.ui.ChitalishteRoot
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Връзката в края на проявата. Календарът на сайта дава на всички прояви един и същ адрес — самия календар. Той не е
 * публикация: отваря се сайтът, а проявата остава под него (преди я затваряше и връщаше към списъка).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w320dp-h640dp-mdpi")
class EventSourceLinkTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val backend = TestBackend()
    private val title = "Вечер на стария градски романс"

    @Before fun setUp() {
        TestBackend.allowNotificationsAndNetwork(app)
        backend.start()
        backend.json("/data/news.json", """[{"id":"n-1","title":"Романсът събра три поколения","date":"2026-09-20","category":"Събитие","excerpt":"Разказ.","content":"<p>Залата беше пълна.</p>"}]""")
        backend.json("/rss.xml", """<rss><channel><item><title>Романсът събра три поколения</title><link>/news/romans</link></item></channel></rss>""")
    }

    @After fun tearDown() = backend.shutdown()

    private fun count(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().size
    private fun waitFor(text: String) = compose.waitUntil(20_000) { compose.waitForIdle(); count(text) > 0 }

    /** Отваря проявата с адрес [url] и докосва връзката в края ѝ; връща надписа ѝ. */
    private fun follow(url: String): String {
        backend.json(
            "/javora/index.json",
            """{"generated":"2026-09-01","docs":[{"id":"event-01","type":"event","title":"$title","url":"$url","day":"10","monthNum":"10","year":2026,"excerpt":"В голямата зала.","time":"18:30"}]}""",
        )
        val container = backend.container(app, FixedClock(Instant.parse("2026-09-26T10:00:00Z")))
        val event = runBlocking { (container.eventsRepository.events(true) as Outcome.Success).value.data.single() }
        compose.setContent {
            ChitalishteTheme {
                ChitalishteRoot(container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(DeepLinks.event(event.id)), showIntro = false)
            }
        }
        waitFor("Добави в календара")
        val label = listOf("Виж публикацията", "Отвори в сайта").single { count(it) > 0 }
        compose.onAllNodes(hasText(label) and hasClickAction()).onFirst().performScrollTo().performClick()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        return label
    }

    @Test fun calendarAddressOpensTheSiteOverTheEvent() {
        val label = follow("https://chyavorec.org/events")
        assertTrue(count(title) > 0 && count("Добави в календара") > 0, "проявата се затвори")
        assertEquals("https://chyavorec.org/events", shadowOf(app).nextStartedActivity?.dataString)
        assertEquals("Отвори в сайта", label)
    }

    @Test fun ownPostOpensInTheAppAndBackReturnsToTheEvent() {
        val label = follow("/news/romans")
        waitFor("Залата беше пълна.")
        assertEquals("Виж публикацията", label)
        assertNull(shadowOf(app).nextStartedActivity)
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.mainClock.advanceTimeBy(1_500)
        waitFor("Добави в календара")
        // На същото място в края ѝ, не отначало.
        assertTrue(compose.onAllNodes(hasText(label)).onFirst().fetchSemanticsNode().boundsInRoot.height > 0)
    }
}
