package org.chyavorec.app.ui

import android.os.Bundle
import android.os.Parcel
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import org.chyavorec.app.TestBackend
import org.chyavorec.app.TestResources
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.ui.screens.yavora.YAVORA_LIST_TAG
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import java.time.Instant
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Android спира приложението, докато е на заден план (малко памет), и после го връща: екранът е същият, а лични
 * данни не са останали в запазеното състояние. „Убиването“ е истинско — активността, моделите и контейнерът са нови,
 * остава само записаното от системата (минава и през Parcel, както при нея).
 */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class W48ProcessDeathTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val clock = FixedClock(Instant.parse("2026-09-26T10:00:00Z"))
    private lateinit var activity: ActivityController<ComponentActivity>

    @Before fun start() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.json("/katalog.json", TestResources.text("katalog-sample.json"))
        backend.json("/data/app-messages.json", "[]")
        backend.reader()
    }

    @After fun stop() {
        activity.pause().stop().destroy()
        backend.shutdown()
    }

    /** Нов процес: нов контейнер и нова активност със запазеното от предишната ([saved]). */
    private fun open(saved: Bundle? = null, link: String? = null) {
        app.container = backend.container(app, clock)
        activity = Robolectric.buildActivity(ComponentActivity::class.java).create(saved)
        activity.get().setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                ChitalishteRoot(app.container, AppSettings(onboardingDone = true, introShown = true), MutableStateFlow(link), showIntro = false)
            }
        }
        activity.start()
        if (saved != null) activity.restoreInstanceState(saved)
        activity.postCreate(saved).resume().visible()
        settle()
    }

    /** Системата записва състоянието и спира процеса. */
    private fun kill(): Pair<Bundle, ByteArray> {
        settle()
        val saved = Bundle()
        activity.pause().stop().saveInstanceState(saved).destroy()
        val parcel = Parcel.obtain()
        try {
            parcel.writeBundle(saved)
            val bytes = parcel.marshall()
            parcel.setDataPosition(0)
            return parcel.readBundle(javaClass.classLoader)!! to bytes
        } finally {
            parcel.recycle()
        }
    }

    /** Има ли [text] в записаното от системата — низовете в Parcel са в UTF-16, понякога в UTF-8. */
    private fun ByteArray.holds(text: String) =
        text in toString(Charsets.UTF_8) || text in toString(Charsets.UTF_16LE) || text in copyOfRange(1, size).toString(Charsets.UTF_16LE)

    private fun settle() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
    }

    private fun nodes(m: SemanticsMatcher) = compose.onAllNodes(m).fetchSemanticsNodes()
    private fun await(m: SemanticsMatcher) = compose.waitUntil(20_000) { nodes(m).isNotEmpty() }

    private fun click(m: SemanticsMatcher) {
        await(m)
        compose.onAllNodes(m).onFirst().performClick()
        settle()
    }

    private val back = hasContentDescription("Назад") and hasClickAction()
    private val field = hasSetTextAction()
    private val title = "12 -те вятъра"

    /** Търсене → книга → спрян процес: връща се същата книга, а „Назад“ — към същото търсене. */
    @Test fun bookAndSearchComeBack() {
        open()
        click(hasText("Каталог") and isSelectable())
        await(field)
        compose.onAllNodes(field).onFirst().performTextInput("вятъра")
        settle()
        click(hasText(title) and hasClickAction() and !field)
        await(back)

        val (saved, _) = kill()
        open(saved)
        await(back)
        await(hasText(title))
        click(back)
        await(field)
        compose.onAllNodes(field).onFirst().assertTextContains("вятъра")
        await(hasText(title) and hasClickAction() and !field)
    }

    /** Неизпратеният ПИН не се записва никъде: след връщането полето е празно. */
    @Test fun typedPinIsNeverSaved() {
        open(link = "login")
        val password = SemanticsMatcher.keyIsDefined(SemanticsProperties.Password)
        await(password)
        compose.onAllNodes(field and !password).onFirst().performScrollTo().performTextInput("0042")
        compose.onNode(password).performScrollTo().performTextInput("739158")
        settle()
        val (saved, bytes) = kill()
        assertFalse(bytes.holds("739158"), "ПИН-ът е в запазеното състояние")
        open(saved)
        await(password)
        assertTrue(nodes(password).single().config[SemanticsProperties.EditableText].isEmpty())
    }

    /** Разговорът с ЯВОРА — зададеното и недописаното — е само в паметта: няма го в записаното от системата. */
    @Test fun yavoraConversationIsNeverSaved() {
        open()
        click(hasContentDescription("Попитай ЯВОРА") and hasClickAction())
        val talk = hasTestTag(YAVORA_LIST_TAG)
        val asked = hasContentDescription("Каква книга за кукери препоръчваш", substring = true)
        await(talk)
        compose.onNode(field).performTextInput("Каква книга за кукери препоръчваш")
        compose.onNode(field).performImeAction()
        settle()
        await(asked)
        compose.onNode(field).performTextInput("А за сурвакане")
        val (saved, bytes) = kill()
        assertFalse(bytes.holds("кукери"), "въпросът е в запазеното състояние")
        assertFalse(bytes.holds("сурвакане"), "недописаното е в запазеното състояние")

        open(saved)
        await(talk)
        assertTrue(nodes(asked).isEmpty())
        assertTrue(nodes(field).single().config[SemanticsProperties.EditableText].isEmpty())
    }
}
