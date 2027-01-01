package org.chyavorec.app.ui.screens.search

import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.chyavorec.app.MainDispatcherRule
import org.chyavorec.app.TestBackend
import org.chyavorec.app.TestResources
import org.chyavorec.app.WorkerTestApp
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

/** Новото от сайта стига до търсенето при следващото отваряне, а не чак когато Android изчисти кеша. */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class)
class GlobalSearchRefreshTest {
    @get:Rule val main = MainDispatcherRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val clock = FixedClock(Instant.parse("2026-12-23T08:00:00Z"))
    private val opened = mutableListOf<GlobalSearchViewModel>()

    private fun index(vararg titles: String) = backend.json(
        "/javora/index.json",
        titles.withIndex().joinToString(",", """{"docs":[""", "]}") { (i, t) -> """{"id":"p$i","type":"page","title":"$t","url":"/p$i","text":"$t в читалището."}""" },
    )

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.json("/data/news.json", "[]")
        backend.json("/katalog.json", TestResources.text("katalog-sample.json"))
        index("Устав", "Дарения")
        app.container = backend.container(app, clock)
    }

    @After fun tearDown() {
        opened.forEach { it.viewModelScope.cancel() }
        backend.shutdown()
    }

    private suspend fun GlobalSearchViewModel.pages(query: String, expected: List<String>) {
        if (ui.value.query != query) setQuery(query)
        val found = withTimeoutOrLast { ui.first { s -> !s.searching && s.results.pages.map { it.doc.title } == expected } }
        assertEquals(expected, found.results.pages.map { it.doc.title }, query)
    }

    private suspend fun GlobalSearchViewModel.withTimeoutOrLast(block: suspend () -> SearchUi): SearchUi =
        runCatching { withContext(Dispatchers.IO) { withTimeout(5_000) { block() } } }.getOrElse { ui.value }

    private fun open() = GlobalSearchViewModel(app.container).also { opened += it; it.refresh() }

    @Test fun newPageIsFoundAtTheNextOpening() = runBlocking {
        val before = open()
        before.pages("дарения", listOf("Дарения"))
        before.pages("самодейност", emptyList())
        assertEquals(1, backend.count("/javora/index.json"))

        // Страницата е публикувана; в рамките на часа сайтът не се пита при всяко отваряне.
        index("Устав", "Дарения", "Самодейност")
        clock.advanceSeconds(30 * 60)
        before.refresh()
        before.pages("самодейност", emptyList())
        assertEquals(1, backend.count("/javora/index.json"))

        // Отвореното търсене на „Начало“ (същият ViewModel) я намира, без да се пише наново…
        clock.advanceSeconds(3_600)
        before.refresh()
        before.pages("самодейност", listOf("Самодейност"))
        assertEquals(2, backend.count("/javora/index.json"))
        // …новият екран „Търсене“ — също, а без връзка остава намерено последното свалено.
        backend.shutdown()
        clock.advanceSeconds(24 * 3_600)
        val after = open()
        after.pages("самодейност", listOf("Самодейност"))
        delay(300)
        assertTrue(after.ui.value.results.pages.isNotEmpty(), "неуспешното опресняване не изтрива намереното")
    }
}
