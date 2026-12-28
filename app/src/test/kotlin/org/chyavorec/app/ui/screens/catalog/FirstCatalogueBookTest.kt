package org.chyavorec.app.ui.screens.catalog

import org.junit.Test
import kotlin.test.assertEquals

/** Кога се показва голямата книга в каталога ([FirstCatalogueBook]) — решението, без екрана. */
class FirstCatalogueBookTest {
    private fun FirstCatalogueBook.at(
        seen: Boolean? = false, shelf: Boolean? = false, direct: Boolean = true, plain: Boolean = true, fits: Boolean = true,
        atTop: Boolean = true, hasResults: Boolean = false, searchId: Int = 0,
    ) = update(seen, shelf, direct, plain, fits, atTop, hasResults, searchId)

    @Test fun firstPlainOpeningKeepsItWhileTheListArrivesAndRefreshes() {
        val b = FirstCatalogueBook()
        assertEquals(null, b.at(seen = null, shelf = null), "още се чете")
        assertEquals(null, b.at(shelf = null))
        assertEquals(true, b.at())
        assertEquals(true, b.at(hasResults = true, searchId = 1))
        // Отбелязана като показана, опреснен индекс (същото търсене) — остава до края на посещението.
        assertEquals(true, b.at(seen = true, hasResults = true, searchId = 1))
    }

    @Test fun readyListShowsItAtOnce() = assertEquals(true, FirstCatalogueBook().at(hasResults = true, searchId = 3))

    @Test fun notAgainTheSameDay() = assertEquals(false, FirstCatalogueBook().at(seen = true))

    /** Списък, оставен превъртян: книгата би била над видимото — без нея; превъртане след това не я маха. */
    @Test fun scrolledListWaitsForAnotherVisit() {
        assertEquals(false, FirstCatalogueBook().at(atTop = false, hasResults = true, searchId = 1))
        val shown = FirstCatalogueBook().apply { at(hasResults = true, searchId = 1) }
        assertEquals(true, shown.at(atTop = false, hasResults = true, searchId = 1), "мястото се гледа само при решението")
    }

    @Test fun notForSearchShelfPaneOrLowScreenAndNeverPopsInLater() {
        val cases = listOf<FirstCatalogueBook.() -> Boolean?>(
            { at(plain = false) }, { at(direct = false) }, { at(shelf = true) }, { at(fits = false) }, { at(atTop = false) },
            // Отговорът е ясен и преди да са прочетени постиженията — без чакане.
            { at(seen = null, plain = false) },
        )
        for ((i, case) in cases.withIndex()) {
            val b = FirstCatalogueBook()
            assertEquals(false, b.case(), "случай $i")
            assertEquals(false, b.at(hasResults = true, searchId = 1), "случай $i: не изскача по-късно")
        }
    }

    @Test fun endsWithTheReadersOwnSearchOrShelf() {
        val typed = FirstCatalogueBook().apply { at(hasResults = true, searchId = 1) }
        // Докато се пише, още са старите резултати; с новите — без нея, и след изчистване също.
        assertEquals(true, typed.at(plain = false, hasResults = true, searchId = 1))
        assertEquals(false, typed.at(plain = false, hasResults = true, searchId = 2))
        assertEquals(false, typed.at(hasResults = true, searchId = 3))
        val whileLoading = FirstCatalogueBook().apply { at() }
        assertEquals(false, whileLoading.at(plain = false, hasResults = true, searchId = 1))
        val shelf = FirstCatalogueBook().apply { at(hasResults = true, searchId = 1) }
        assertEquals(false, shelf.at(shelf = true, hasResults = true, searchId = 1))
    }
}
