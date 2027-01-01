package org.chyavorec.app.ui

import android.app.Application
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.data.local.CelebrationStore
import org.chyavorec.app.data.local.SettingsStore
import org.chyavorec.app.ui.components.FIRST_BOOK_TAG
import org.chyavorec.app.ui.screens.catalog.CatalogSearchRequest
import org.chyavorec.app.ui.screens.catalog.CatalogSearchRequests
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.domain.model.Celebrations
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Вълна 44: голямата „Жива книга“ при първото отваряне на каталога за деня — в началото на списъка, готов
 * или бавен; веднъж на ден; не и при търсене или в превъртян списък. Местата в списъка (показалецът,
 * връщането от книга) са същите.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W44FirstCatalogueTest : W42NavTestBase() {
    private val store get() = CelebrationStore(ApplicationProvider.getApplicationContext())
    private val book = hasTestTag(FIRST_BOOK_TAG)
    private val scrubber = hasContentDescription("Азбучен показалец")
    private val results = hasScrollToNodeAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)

    @Before fun freshInstall() = runBlocking { store.forgetAll() }

    @After fun noRequests() {
        CatalogSearchRequests.pending.value = null
    }

    private fun start(mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) = launch(mode, fontScale, environment = "first-book")

    private fun books() = nodes(book).size
    private fun claimed() = runBlocking { Celebrations.catalogueSeen(clock.today(), store.celebrated()) }
    private fun awaitClaim() = compose.waitUntil(10_000) { claimed() }
    private fun top(m: SemanticsMatcher) = place(nodes(m).first()).top

    private fun catalogShot(name: String, mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        start(mode, fontScale)
        openCatalog()
        assertEquals(1, books())
        shot(name)
    }

    @Test fun readyListStartsWithTheBookOnce() {
        start()
        openCatalog()
        assertEquals(1, books())
        awaitClaim()
        // Под нея: броят резултати, после книгите — на екрана и отварящи се.
        assertTrue(top(book) < top(hasText("резултата", substring = true)))
        assertTrue(top(hasText("резултата", substring = true)) < top(row("12 -те вятъра")))
        shot("w44-book-50-parvo-otvaryane-light")
        click(row("12 -те вятъра"))
        waitFor("Сигнатура")
        back()
        waitFor("резултата")
        assertEquals(0, books(), "след връщане — обикновеният списък")
        assertTrue(top(hasText("резултата", substring = true)) < top(row("12 -те вятъра")))
        click(tabMatcher("Начало"))
        openCatalog()
        assertEquals(0, books())
    }

    /** На другия ден посреща отново — веднъж; в списък, оставен превъртян, изчаква. */
    @Test fun nextDayItComesBackOnce() {
        start()
        openCatalog()
        assertEquals(1, books())
        awaitClaim()
        click(tabMatcher("Начало"))
        clock.advanceSeconds(24 * 3600L)
        assertFalse(claimed(), "новият ден още не е отбелязан")
        openCatalog()
        assertEquals(1, books(), "на другия ден — пак")
        awaitClaim()
        assertEquals(setOf(Celebrations.catalogueDayKey(clock.today())), runBlocking { store.celebrated() }, "пази се само последният ден")
        click(tabMatcher("Начало"))
        openCatalog()
        assertEquals(0, books(), "втори път същия ден — без нея")
        // Трети ден, а списъкът е оставен превъртян: книгата би била над видимото — остава за после.
        compose.onAllNodes(results).onFirst().performScrollToNode(hasText("Боряна"))
        settle()
        // Леко нагоре — долната лента, отдръпната при превъртането, се връща.
        compose.onAllNodes(results).onFirst().performTouchInput {
            swipe(Offset(centerX, height * 0.4f), Offset(centerX, height * 0.55f), durationMillis = 400)
        }
        settle()
        assertTrue(nodes(hasText("резултата", substring = true)).isEmpty(), "списъкът е превъртян")
        click(tabMatcher("Начало"))
        clock.advanceSeconds(24 * 3600L)
        openCatalogScrolled()
        assertEquals(0, books())
        assertFalse(claimed(), "не е показана — не се брои")
    }

    /** Каталогът, оставен превъртян: редът с броя резултати е над видимото. */
    private fun openCatalogScrolled() {
        click(tabMatcher("Каталог"))
        compose.waitUntil(20_000) { nodes(scrubber).isNotEmpty() }
        settle()
    }

    /** Изглед „Полица“: при връщане от книга рафтовете са на екрана още в първия кадър — без миг със скелета или списъка. */
    @Test fun shelfViewIsThereFromTheFirstFrame() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val stored = SettingsStore(app)
        runBlocking { stored.setCatalogShelf(true) }
        try {
            launch(environment = "first-book", settings = AppSettings(onboardingDone = true, introShown = true, catalogShelf = true))
            click(tabMatcher("Каталог"))
            val spine = hasContentDescription("12 -те вятъра", substring = true) and hasClickAction()
            click(spine)
            waitFor("Сигнатура")
            compose.mainClock.autoAdvance = false
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            // Ред от списъка носи заглавието като текст, гръбчето на рафта — само като описание.
            val row = hasText("12 -те вятъра", substring = true) and hasClickAction()
            var shown = 0
            repeat(40) { frame ->
                compose.mainClock.advanceTimeByFrame()
                assertTrue(nodes(row).isEmpty(), "списък в кадър $frame")
                // Полето за търсене е знакът, че екранът на каталога е построен.
                if (nodes(hasSetTextAction()).isNotEmpty()) {
                    assertTrue(nodes(spine).isNotEmpty(), "каталог без рафтове в кадър $frame")
                    shown++
                }
            }
            assertTrue(shown > 0, "полицата не се е върнала")
        } finally {
            compose.mainClock.autoAdvance = true
            runBlocking { stored.setCatalogShelf(false) }
        }
    }

    @Test fun nightLook() = catalogShot("w44-book-51-parvo-otvaryane-dark", ThemeMode.DARK)

    @Test fun largeFont() = catalogShot("w44-book-52-parvo-otvaryane-font200", fontScale = 2f)

    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun tabletTwoPane() = catalogShot("w44-book-53-parvo-otvaryane-tablet")

    @Config(qualifiers = "bg-w360dp-h640dp-xhdpi")
    @Test fun smallPhone() = catalogShot("w44-book-54-parvo-otvaryane-malak")

    /** Нисък екран (телефон хоризонтално) — без нея; остава за следващия път. */
    @Config(qualifiers = "bg-w891dp-h411dp-land-xhdpi")
    @Test fun lowScreenKeepsItForLater() {
        start()
        click(tabMatcher("Каталог"))
        waitFor("резултата")
        settle()
        assertEquals(0, books())
        assertFalse(claimed())
    }

    @Test fun slowListKeepsTheSameBook() {
        val fast = server.dispatcher
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = fast.dispatch(request).apply {
                if (request.path.orEmpty().startsWith("/katalog.json")) setHeadersDelay(8, TimeUnit.SECONDS)
            }
        }
        start()
        click(tabMatcher("Каталог"))
        compose.waitUntil(10_000) { books() == 1 }
        val loading = nodes(hasContentDescription("Зареждане…")).isNotEmpty()
        val at = place(nodes(book).first())
        assertTrue(loading, "списъкът още се зарежда")
        assertTrue(nodes(hasText("резултата", substring = true)).isEmpty())
        waitFor("резултата")
        settle()
        assertEquals(1, books(), "същата книга остава в началото на списъка")
        assertEquals(at.top, place(nodes(book).first()).top, 1f, "без скок")
        awaitClaim()
    }

    @Test fun searchFromAnotherScreenKeepsItForLater() {
        CatalogSearchRequests.pending.value = CatalogSearchRequest("Тютюн")
        start()
        click(tabMatcher("Каталог"))
        waitFor("Димов, Димитър")
        settle()
        assertEquals(0, books())
        assertFalse(claimed(), "неизползвана — за обикновено отваряне")
    }

    @Test fun ownSearchRemovesIt() {
        start()
        openCatalog()
        assertEquals(1, books())
        compose.onAllNodes(hasSetTextAction()).onFirst().performTextInput("Тютюн")
        compose.waitUntil(20_000) { books() == 0 }
        waitFor("Димов, Димитър")
    }

    /** Показалецът и връщането от книга работят по местата в списъка — с книгата в началото също. */
    @Test fun scrubberAndReturnKeepTheirPlaces() {
        start()
        openCatalog()
        assertEquals(1, books())
        // Дочитането до далечна буква върви извън главната нишка — чака се.
        jump(nodes(scrubber).first().config[SemanticsProperties.ProgressBarRangeInfo].range.endInclusive)
        compose.waitUntil(20_000) { letter() !in listOf("", "цифри и латиница", "А") && books() == 0 }
        // Обратно до „Б“ (след „#“ и „А“): най-горният ред е първото заглавие с нея.
        jump(2f)
        compose.waitUntil(20_000) { letter() == "Б" }
        settle()
        val listTop = place(nodes(results).first()).top
        assertEquals(listTop, top(row("Бай Ганьо")), 2f, "първото заглавие с Б е най-горе")
        // Връщане от книга — на същото място.
        compose.onAllNodes(results).onFirst().performScrollToNode(hasText("Боряна"))
        settle()
        val before = top(row("Боряна"))
        click(row("Боряна"))
        waitFor("Сигнатура")
        back()
        waitFor("Боряна")
        settle()
        assertEquals(before, top(row("Боряна")), 1f)
        // Най-горе вече няма книга.
        compose.onAllNodes(results).onFirst().performScrollToIndex(0)
        waitFor("резултата")
        settle()
        assertEquals(0, books())
    }

    private fun letter() = nodes(scrubber).first().config[SemanticsProperties.StateDescription]

    private fun jump(value: Float) {
        compose.onNode(scrubber).performSemanticsAction(SemanticsActions.SetProgress) { it(value); Unit }
    }
}
