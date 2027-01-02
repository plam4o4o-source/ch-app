package org.chyavorec.app.ui.screens.membership

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.chyavorec.app.MainDispatcherRule
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.data.site.MembershipApplicationService
import org.chyavorec.domain.model.MembershipField
import org.chyavorec.domain.model.MembershipKind
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotSame
import kotlin.test.assertSame

/**
 * „Стани член“: проверката преди изпращане, черновата при липса на връзка (същият ключ при
 * повторния опит) и забравянето ѝ след успех. Сървърът е MockWebServer — никога истинският
 * (той праща писмо до читалището).
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class JoinViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private lateinit var server: MockWebServer
    private val http = HttpFetcher(OkHttpClient.Builder().retryOnConnectionFailure(false).callTimeout(5, TimeUnit.SECONDS).build(), "test")

    @Before fun start() { JoinDraft.clear(); server = MockWebServer().apply { start() } }
    @After fun stop() { JoinDraft.clear(); server.shutdown() }

    private var online = false
    private fun vm() = JoinViewModel(MembershipApplicationService(http, server.url("/").toString())) { online }

    private fun JoinFormState.fill() {
        name = "Мария Иванова"; place = "с. Яворец"; phone = "0888 123 456"; agree = true
    }

    /** Следващата истинска заявка (прекъснатата връзка оставя в опашката празен запис). */
    private fun nextPost(): okhttp3.mockwebserver.RecordedRequest {
        while (true) {
            val r = server.takeRequest(5, TimeUnit.SECONDS) ?: error("няма заявка")
            if (r.method == "POST") return r
        }
    }

    /** Изчаква края на изпращането (заявката е на IO нишка). */
    private fun JoinFormState.awaitDone() {
        val until = System.currentTimeMillis() + 5000
        while (sending && System.currentTimeMillis() < until) Thread.sleep(10)
    }

    @Test fun invalidFormShowsAllErrorsAndFocusesTheFirst() {
        val vm = vm()
        vm.state.name = "Мария"
        vm.state.kind = MembershipKind.ORG
        val tick = vm.state.focusTick
        vm.submit()
        assertEquals(listOf(MembershipField.NAME, MembershipField.PLACE, MembershipField.PHONE, MembershipField.ORG, MembershipField.AGREE), vm.state.errors)
        assertEquals(MembershipField.NAME, vm.state.focusField)
        assertEquals(tick + 1, vm.state.focusTick)
        assertEquals(JoinStatus.Editing, vm.state.status)
        assertEquals(0, server.requestCount)
        // Оправеното поле губи грешката си веднага, другите остават.
        vm.state.name = "Мария Иванова"
        vm.state.recheck()
        assertEquals(listOf(MembershipField.PLACE, MembershipField.PHONE, MembershipField.ORG, MembershipField.AGREE), vm.state.errors)
    }

    @Test fun offlineKeepsTheDraftAndRetriesWithTheSameKey() {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        server.enqueue(MockResponse().setBody("""{"ok":true}"""))
        val vm = vm()
        vm.state.fill()
        vm.submit()
        vm.state.awaitDone()
        assertEquals(JoinStatus.Offline(silent = false), vm.state.status)
        assertEquals("Мария Иванова", vm.state.name)
        // Излизане и връщане: същата чернова.
        assertSame(vm.state, vm().state)

        val idBefore = vm.state.id
        vm.submit()
        vm.state.awaitDone()
        val sent = assertIs<JoinStatus.Sent>(vm.state.status)
        assertEquals("Мария", sent.firstName)
        assertEquals("", sent.email)
        // Прекъснатият опит може да е стигнал до сървъра — повторният е със същия ключ (без второ писмо).
        val body = Json.parseToJsonElement(nextPost().body.readUtf8()).jsonObject
        assertEquals(idBefore, body["id"]!!.jsonPrimitive.content)
        assertEquals("Мария Иванова", body["name"]!!.jsonPrimitive.content)
        // След успех черновата се забравя — следващото отваряне е с празна форма.
        assertNotSame(vm.state, vm().state)
    }

    /** Телефонът е с интернет, а сайтът не отговаря — причината се помни от опита. */
    @Test fun aSilentServerIsNotALostConnection() {
        online = true
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        val vm = vm()
        vm.state.fill()
        vm.submit()
        vm.state.awaitDone()
        online = false
        assertEquals(JoinStatus.Offline(silent = true), vm.state.status)
    }

    /** „Назад“, докато се изпраща: формулярът не остава заключен, а повторният опит е със същия ключ. */
    @Test fun leavingWhileSendingKeepsTheFormUsable() {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))
        server.enqueue(MockResponse().setBody("""{"ok":true}"""))
        val screen = ViewModelStore()
        val vm = vm().also { screen.put("join", it) }
        vm.state.fill()
        vm.submit()
        assertTrue(vm.state.sending)
        val first = Json.parseToJsonElement(nextPost().body.readUtf8()).jsonObject["id"]!!.jsonPrimitive.content
        screen.clear()

        val again = vm()
        again.state.awaitDone()
        assertEquals(JoinStatus.TryAgain, again.state.status)
        assertEquals("Мария Иванова", again.state.name)
        again.submit()
        again.state.awaitDone()
        assertIs<JoinStatus.Sent>(again.state.status)
        assertEquals(first, Json.parseToJsonElement(nextPost().body.readUtf8()).jsonObject["id"]!!.jsonPrimitive.content, "без второ писмо")
    }

    @Test fun serverResponsesBecomeStatuses() {
        server.enqueue(MockResponse().setResponseCode(503).setBody("""{"error":"x","fallback":true}"""))
        server.enqueue(MockResponse().setResponseCode(429).setBody("""{"error":"x"}"""))
        server.enqueue(MockResponse().setResponseCode(400).setBody("""{"error":"още веднъж"}"""))
        server.enqueue(MockResponse().setResponseCode(400).setBody("""{"error":"x","field":"mbEmail"}"""))
        val vm = vm()
        vm.state.fill()
        for (expected in listOf(JoinStatus.Unavailable, JoinStatus.RateLimited, JoinStatus.TryAgain)) {
            vm.submit()
            vm.state.awaitDone()
            assertEquals(expected, vm.state.status)
        }
        vm.submit()
        vm.state.awaitDone()
        assertEquals(JoinStatus.Editing, vm.state.status)
        assertEquals(listOf(MembershipField.EMAIL), vm.state.errors)
        assertEquals(MembershipField.EMAIL, vm.state.focusField)
    }
}
