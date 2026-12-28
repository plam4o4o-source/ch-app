package org.chyavorec.app.ui.screens.catalog

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.chyavorec.app.MainDispatcherRule
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.data.catalog.CatalogLetter
import org.chyavorec.data.catalog.CatalogTitleResults
import org.chyavorec.data.catalog.CatalogTitles
import org.chyavorec.data.catalog.KatalogParser
import org.chyavorec.data.repository.CatalogRepository
import org.chyavorec.domain.model.CatalogQuery
import org.chyavorec.domain.model.CatalogSnapshot
import org.chyavorec.domain.model.CatalogSort
import org.chyavorec.domain.repository.InMemoryPayloadCache
import org.chyavorec.domain.service.CatalogService
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Каталогът по заглавия: екземплярите са един ред, броят е на заглавията (и екземплярите), а
 * азбучният показалец дочита списъка (на страници по 40) до буквата, преди да се превърти.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CatalogTitlesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @get:Rule val main = MainDispatcherRule(dispatcher)
    private val clock = FixedClock(Instant.parse("2026-09-26T10:00:00Z"))

    /**
     * 28 букви × 8 заглавия, всяко в 2 екземпляра (вторият не е на рафта) — 224 заглавия, 448 записа;
     * авторът започва със същата буква като заглавието („Аов, Автор 1“), за показалеца по автор.
     */
    private val raw: String = buildString {
        append("""{"library":"Б","place":"Яворец","generated":"2026-09-19","shelves":[],"items":[""")
        var inv = 1
        val items = mutableListOf<String>()
        for (letter in "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЮЯ") for (i in 1..8) for (copy in 0..1) {
            items += """{"inv":${inv++},"a":"${letter}ов, Автор $i","t":"$letter заглавие $i","y":"2001","v":"книга","l":"български","u":"8","av":${if (copy == 0) 1 else 0}}"""
        }
        append(items.joinToString(","))
        append("]}")
    }

    private val service = object : CatalogService {
        override suspend fun fetchCatalog(): Outcome<Pair<String, CatalogSnapshot>> = Outcome.Success(raw to KatalogParser.parse(raw))
    }

    private fun vm() = CatalogViewModel(CatalogRepository(service, InMemoryPayloadCache(), clock, dispatcher), dispatcher)

    @Test fun copiesAreOneRowAndCountsAreByTitle() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        val s = vm.state.value
        assertEquals(224, s.totalResults)
        assertEquals(448, s.totalCopies)
        val first = s.page.first()
        assertEquals(2, first.copies)
        assertEquals(1, first.onShelf)
        assertTrue(first.book.available, "показан е екземплярът на рафта")
    }

    @Test fun lettersComeFromTheSearcherAndJumpLoadsThroughTheLetter() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        val s = vm.state.value
        assertEquals(CatalogQuery(), s.lettersQuery)
        assertEquals(28, s.letters.size)
        assertEquals(CatalogLetter('А', 0), s.letters.first())
        val ya = s.letters.single { it.letter == 'Я' }
        assertEquals(27 * 8, ya.position)
        assertEquals(CatalogUiState.PAGE, s.shown)

        var jumped: Boolean? = null
        launch { jumped = vm.showThrough(ya.position) }
        advanceUntilIdle()
        assertEquals(true, jumped)
        val after = vm.state.value
        assertTrue(after.shown > ya.position && after.page.size > ya.position, "прочетено до буквата: ${after.shown}")
        assertEquals("Я заглавие 1", after.page[ya.position].book.title)
        // Извън списъка — без превъртане.
        var outside: Boolean? = null
        launch { outside = vm.showThrough(10_000) }
        advanceUntilIdle()
        assertEquals(false, outside)
    }

    /** На по-бавен телефон началната заявка се търси два пъти едновременно — това не е ново търсене. */
    @Test fun theSameQueryFoundTwiceIsOneSearch() {
        val found = CatalogTitleResults(emptyList(), 0, 0)
        val start = CatalogUiState()
        assertTrue(start.awaitingFirst, "още не е търсено")
        val once = start.withResults(CatalogQuery(), found, emptyList(), emptyList(), CatalogUiState.PAGE)
        assertEquals(1, once.searchId)
        assertTrue(!once.awaitingFirst, "търсено и няма нищо — „Не открихме книги“")
        assertEquals(1, once.withResults(CatalogQuery(), found, emptyList(), emptyList(), CatalogUiState.PAGE).searchId)
        val typed = once.withResults(CatalogQuery(text = "вазов"), found, emptyList(), emptyList(), CatalogUiState.PAGE)
        assertEquals(2, typed.searchId)
        assertEquals(3, typed.withResults(CatalogQuery(), found, emptyList(), emptyList(), CatalogUiState.PAGE).searchId, "изчистено търсене")
    }

    @Test fun lettersOnlyForAlphabeticalSortsWithoutText() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        vm.setSort(CatalogSort.YEAR_DESC)
        advanceUntilIdle()
        assertTrue(vm.state.value.letters.isEmpty())
        vm.setSort(CatalogSort.AUTHOR)
        advanceUntilIdle()
        assertEquals(28, vm.state.value.letters.size)
        vm.setText("заглавие")
        advanceUntilIdle()
        assertTrue(vm.state.value.letters.isEmpty())
        assertTrue(!CatalogTitles.lettersApply(vm.state.value.query))
    }

    @Test fun scrubberTargetsSkipToTheNextPresentLetter() {
        val letters = listOf(CatalogLetter('#', 0), CatalogLetter('А', 3), CatalogLetter('В', 9), CatalogLetter('Я', 40))
        assertEquals(0, scrubberTarget(letters, '#'))
        assertEquals(3, scrubberTarget(letters, 'А'))
        // Без „Б“ — към „В“; след „Я“ няма — последната.
        assertEquals(9, scrubberTarget(letters, 'Б'))
        assertEquals(40, scrubberTarget(letters, 'Ю'))
        assertNull(scrubberTarget(emptyList(), 'А'))
        assertEquals('А', letterAt(letters, 5))
        assertEquals('#', letterAt(letters, 0))
        assertEquals(listOf('#') + "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЮЯ".toList(), scrubberLetters(letters))
        assertEquals("АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЮЯ".toList(), scrubberLetters(letters.drop(1)))
    }

    @Test fun activeFiltersAreCountedOnce() {
        assertEquals(0, activeFilterCount(CatalogQuery(text = "x", sort = CatalogSort.TITLE)))
        assertEquals(3, activeFilterCount(CatalogQuery(docType = "книга", yearFrom = 1900, yearTo = 2000, onlyAvailable = true)))
    }
}
