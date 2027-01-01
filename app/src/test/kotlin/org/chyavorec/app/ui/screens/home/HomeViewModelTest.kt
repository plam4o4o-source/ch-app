package org.chyavorec.app.ui.screens.home

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.LocalDate
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.chyavorec.app.AppConfig
import org.chyavorec.app.TestResources
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.di.AppContainer
import org.chyavorec.core.FixedClock
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration
import java.time.Instant
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Отварянето на началния екран: всичко се зарежда, а кешираните новини и книгите от
 * обобщението на каталога влизат в една промяна на състоянието (една прекомпозиция на
 * HomeScreen), не поотделно. Броят на промените не се проверява — той зависи от реда, в
 * който пристигат мрежовите отговори, т.е. от натоварването на машината.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class HomeViewModelTest {
    private val server = MockWebServer()

    /** Докато е затворена, новините и каталогът „висят“ (бавна мрежа / първото теглене на каталога). */
    @Volatile private var slow: CountDownLatch? = null

    /** Пътищата, които сайтът няма (напр. без календар). */
    @Volatile private var missing: Set<String> = emptySet()

    /** Поисканите адреси (без частта след „?“). */
    private val asked = CopyOnWriteArrayList<String>()

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when (val path = request.path?.substringBefore('?')?.also { asked += it }) {
                in missing -> MockResponse().setResponseCode(404)
                "/data/news.json", "/katalog.json" -> {
                    slow?.await(15, TimeUnit.SECONDS)
                    MockResponse().setBody(TestResources.text(if (path == "/katalog.json") "katalog-sample.json" else "site-news.json"))
                }
                "/rss.xml" -> MockResponse().setBody(TestResources.text("site-rss.xml"))
                "/javora/index.json" -> MockResponse().setBody(TestResources.text("site-index.json"))
                "/api/calendar" -> MockResponse().setBody("""{"date":"2026-9-26","line":"Преставяне на св. апостол и евангелист **Йоан Богослов**"}""")
                // Страница от галерията (албумът „Фолклорна група „Явор““) с четири снимки.
                "/folklorna-grupa" -> MockResponse().setBody(GALLERY_PAGE)
                else -> MockResponse().setResponseCode(404)
            }
        }
        server.start()
    }

    @After fun stop() = server.shutdown()

    private fun container(): AppContainer {
        val base = server.url("/").toString().trimEnd('/')
        val config = AppConfig(
            siteBaseUrl = base, catalogUrls = listOf("$base/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        )
        return AppContainer(
            ApplicationProvider.getApplicationContext(), config,
            FixedClock(Instant.parse("2026-09-26T10:00:00Z")), XorTestCipher(), OkHttpClient(),
        )
    }

    // Обобщението се чете на IO нишка, а изчакването му е по часовника на Robolectric,
    // който цикълът по-долу върти — с кратко изчакване на бавна машина новините от
    // кеша биха излезли сами. Минута (повече от целия цикъл) = винаги се изчаква.
    private fun viewModel(c: AppContainer, coalesceMs: Long = 60_000, network: Boolean = true) = HomeViewModel(
        c.newsRepository, c.eventsRepository, c.catalogRepository, c.siteRepository, c.clock,
        c.libraryRepository, c.authRepository, seasonal = flowOf(false), dismissedOccasion = flowOf(null),
        coalesceMs = coalesceMs, hasNetwork = { network },
    )

    /** Върти главната нишка (и часовника на Robolectric), докато [done] или до 15 с. */
    private fun spinUntil(done: () -> Boolean) {
        val main = shadowOf(Looper.getMainLooper())
        val end = System.currentTimeMillis() + 15_000
        while (System.currentTimeMillis() < end && !done()) {
            main.idleFor(Duration.ofMillis(20))
            Thread.sleep(20)
        }
    }

    /** Отваря началния екран и връща всяко различно състояние, докато всичко се зареди и утихне. */
    private fun open(c: AppContainer): List<HomeUiState> {
        val vm = viewModel(c)
        val states = Collections.synchronizedList(ArrayList<HomeUiState>())
        val scope = CoroutineScope(Dispatchers.Unconfined)
        vm.state.onEach { states += it }.launchIn(scope)
        // ViewModel-ът работи на главната нишка (Robolectric) — тя се върти, докато
        // всичко пристигне и състоянието спре да се мени.
        val main = shadowOf(Looper.getMainLooper())
        val end = System.currentTimeMillis() + 20_000
        var quietSince = System.currentTimeMillis()
        var seen = 0
        while (System.currentTimeMillis() < end) {
            // Часовникът на Robolectric напредва само така (кратките изчаквания във ViewModel-а).
            main.idleFor(Duration.ofMillis(20))
            val s = vm.state.value
            if (states.size != seen) { seen = states.size; quietSince = System.currentTimeMillis() }
            val loaded = s.news.data != null && !s.news.refreshing && s.newBooks.isNotEmpty() && s.forYou.isNotEmpty() && s.feast != null
            if (loaded && System.currentTimeMillis() - quietSince > 1_500) break
            Thread.sleep(20)
        }
        scope.cancel()
        return states.toList()
    }

    @Test fun openingHomeLoadsEverythingAndShowsCachedNewsWithBooks() {
        // Първо пускане: без кеш — всичко от мрежата.
        val cold = open(container())
        assertLoaded(cold.last(), "първо пускане")

        // Ново пускане на процеса (нов контейнер, същите файлове): кешът наведнъж, после мрежата.
        val warm = open(container())
        assertLoaded(warm.last(), "с кеш")
        // Първото състояние с новини е от кеша (мрежата още се опреснява) и вече има книгите от
        // обобщението; и след него никое състояние с новини не е без книгите.
        val first = warm.first { it.news.data != null }
        assertTrue(first.news.refreshing, "първите новини са от кеша: $first")
        assertTrue(first.newBooks.isNotEmpty() && first.catalogCount != null, "кешираните новини и книги — в една промяна: $first")
        val withoutBooks = warm.filter { it.news.data != null && (it.newBooks.isEmpty() || it.catalogCount == null) }
        assertTrue(withoutBooks.isEmpty(), "новини без книгите: $withoutBooks")
    }

    /**
     * Празникът и събитията идват по-късно от останалото, но мястото им е запазено от първото
     * състояние — не се вмъкват после над вече показаните книги (началото не „скача“).
     */
    @Test fun feastAndEventsKeepTheirPlaceWhileLoading() {
        val states = open(container())
        states.forEach { s ->
            assertTrue(s.eventsPending || s.upcoming.isNotEmpty(), "без място за събитията: $s")
            assertTrue(s.feastPending || s.feast != null, "без място за празника: $s")
        }
        val last = states.last()
        assertTrue(!last.eventsPending && last.upcoming.isNotEmpty(), "събитията: $last")
        assertTrue(!last.feastPending && last.feast != null, "празникът: $last")
    }

    /**
     * Събитията не чакат новините и каталога (първото теглене на каталога е дълго) —
     * запазеното им място се освобождава веднага щом календарът е готов.
     */
    @Test fun eventsDoNotWaitForNewsAndCatalog() {
        val gate = CountDownLatch(1).also { slow = it }
        try {
            val vm = viewModel(container(), coalesceMs = 100)
            spinUntil { !vm.state.value.eventsPending }
            val s = vm.state.value
            assertTrue(!s.eventsPending && s.upcoming.isNotEmpty(), "събитията: $s")
            assertTrue(s.news.data == null && s.newBooks.isEmpty(), "новините и каталогът още се зареждат: $s")
        } finally {
            gate.countDown()
        }
    }

    /** Сайт без календар и без празник: запазените места не остават завинаги. */
    @Test fun missingCalendarReleasesThePlaceholders() {
        missing = setOf("/javora/index.json", "/api/calendar")
        val vm = viewModel(container(), coalesceMs = 100)
        spinUntil { vm.state.value.let { !it.eventsPending && !it.feastPending } }
        val s = vm.state.value
        assertTrue(!s.eventsPending && s.upcoming.isEmpty(), "събитията: $s")
        assertTrue(!s.feastPending && s.feast == null, "празникът: $s")
    }

    /**
     * Снимките от галерията: мястото им е запазено, докато се зареждат (без кеш, с мрежа); после —
     * албумите от същото хранилище като „Галерия“, а при следващо отваряне — веднага от кеша.
     */
    @Test fun galleryKeepsItsPlaceAndComesFromTheGalleryRepository() {
        val c = container()
        val vm = viewModel(c, coalesceMs = 100)
        assertTrue(vm.state.value.galleryPending, "мястото е запазено от първото състояние")
        spinUntil { !vm.state.value.galleryPending }
        val s = vm.state.value
        val preview = HomeGalleryPick.pick(s.gallery)
        assertNotNull(preview, "албумът: ${s.gallery?.map { it.name to it.photos.size }}")
        assertEquals("Фолклорна група „Явор“", preview.album.name)
        assertEquals(3, preview.photos.size)
        // Ново отваряне без мрежа — от кеша, без да чака.
        val offline = viewModel(container(), coalesceMs = 100, network = false)
        spinUntil { offline.state.value.gallery != null }
        assertEquals("Фолклорна група „Явор“", HomeGalleryPick.pick(offline.state.value.gallery)?.album?.name)
        assertFalse(offline.state.value.galleryPending)
    }

    /** Без кеш и без мрежа редът с галерията не чака (и не се показва). */
    @Test fun galleryWithoutCacheOfflineIsHidden() {
        val vm = viewModel(container(), coalesceMs = 100, network = false)
        spinUntil { !vm.state.value.galleryPending }
        assertFalse(vm.state.value.galleryPending)
        assertNull(vm.state.value.gallery)
    }

    /** Всичко е заредено и нищо не се опреснява. */
    private fun HomeViewModel.awaitQuiet() = spinUntil {
        state.value.let { it.news.data != null && !it.news.refreshing && !it.eventsPending && it.newBooks.isNotEmpty() && it.feast != null && !it.galleryPending }
    }

    /** Процесът е останал жив през нощта (и през Нова година): „Начало“ е за днес, а не за деня на отварянето. */
    @Test fun aNewDayDropsThePastAndCountsTheYear() {
        val c = container()
        val clock = c.clock as FixedClock
        val vm = viewModel(c, coalesceMs = 100)
        vm.awaitQuiet()
        val before = vm.state.value
        val first = before.upcoming.first { it.date != null }
        assertEquals(104, before.yearsSinceFounding)
        // Денят след първата проява; отговор от сайта няма — стига и това, което телефонът вече знае.
        missing = setOf("/javora/index.json", "/data/news.json", "/rss.xml", "/katalog.json")
        val next = LocalDate.parse(first.endDate ?: first.date).plusDays(1)
        clock.advanceSeconds(Duration.between(clock.now(), next.atTime(9, 0).atZone(clock.zone()).toInstant()).seconds)
        vm.onDay(clock.today())
        spinUntil { vm.state.value.upcoming.none { it.id == first.id } }
        assertTrue(vm.state.value.upcoming.none { it.id == first.id }, "„${first.title}“ е минала, а стои в предстоящите")
        // След Нова година.
        clock.advanceSeconds(Duration.between(clock.now(), LocalDate.of(2027, 1, 1).atTime(9, 0).atZone(clock.zone()).toInstant()).seconds)
        vm.onDay(clock.today())
        assertEquals(105, vm.state.value.yearsSinceFounding)
    }

    /** Връщане след час (например от известие за новина): новините се проверяват сами, без индикатора за дърпане. */
    @Test fun returningAfterAnHourRefreshesQuietly() {
        val c = container()
        val clock = c.clock as FixedClock
        val vm = viewModel(c, coalesceMs = 100)
        vm.awaitQuiet()
        fun news() = asked.count { it == "/data/news.json" }
        val before = news()
        clock.advanceSeconds(20 * 60)
        vm.onReturn()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
        assertEquals(before, news(), "кратко отсъствие — без заявки")
        val states = Collections.synchronizedList(ArrayList<HomeUiState>())
        val scope = CoroutineScope(Dispatchers.Unconfined)
        vm.state.onEach { states += it }.launchIn(scope)
        clock.advanceSeconds(41 * 60)
        vm.onReturn()
        spinUntil { news() > before }
        vm.awaitQuiet()
        scope.cancel()
        assertEquals(before + 1, news())
        assertTrue(states.none { it.news.refreshing }, "индикаторът за дърпане не се показва")
        vm.onReturn()
        assertEquals(before + 1, news(), "веднага след това — не пак")
    }

    private fun assertLoaded(s: HomeUiState, label: String) {
        assertNotNull(s.news.data, label)
        assertTrue(s.news.data.isNotEmpty() && !s.news.refreshing, "$label — новините: $s")
        assertTrue(s.newBooks.isNotEmpty() && s.catalogCount != null, "$label — каталогът: $s")
        assertTrue(s.forYou.isNotEmpty(), "$label — „За теб“: $s")
        assertNotNull(s.feast, "$label — празникът")
    }

    private companion object {
        val GALLERY_PAGE = """
            <html><head><title>Фолклорна група „Явор“ | НЧ</title></head><body><main>
            <h1>Фолклорна група „Явор“</h1>
            <p>Фолклорната група при читалището пази песните и обичаите на Яворец от десетилетия.</p>
            <img src="/assets/images/folk-1.jpg" alt="На сцената">
            <img src="/assets/images/folk-2.jpg" alt="Носиите">
            <img src="/assets/images/folk-3.jpg" alt="Събор">
            <img src="/assets/images/folk-4.jpg" alt="Репетиция">
            </main></body></html>
        """.trimIndent()
    }
}
