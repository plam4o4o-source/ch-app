package org.chyavorec.domain

import org.chyavorec.domain.model.ShelfNames
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Имената на витрините ([ShelfNames]): „най търсени“ от каталога → „Най-търсени“; кои са класации. */
class ShelfNamesTest {

    @Test fun superlativeGetsItsHyphen() {
        // Точно както идва от katalog.json.
        assertEquals("Най-търсени", ShelfNames.bulgarian("най търсени"))
        assertEquals("Най-търсени", ShelfNames.bulgarian("Най търсени"))
        assertEquals("Най-търсени", ShelfNames.bulgarian("  най   търсени "))
        assertEquals("Най-търсени", ShelfNames.bulgarian("Най-търсени"))
        assertEquals("Най-търсени", ShelfNames.bulgarian("най – търсени"))
        assertEquals("НАЙ-ЧЕТЕНИ", ShelfNames.bulgarian("НАЙ ЧЕТЕНИ"))
    }

    @Test fun otherNamesOnlyCapitalised() {
        assertEquals("Есенни четения", ShelfNames.bulgarian("есенни четения"))
        assertEquals("Найденов препоръчва", ShelfNames.bulgarian("Найденов препоръчва"))
        assertEquals("Най", ShelfNames.bulgarian("най"))
        assertEquals("", ShelfNames.bulgarian(""))
    }

    @Test fun rankingShelves() {
        assertTrue(ShelfNames.isRanking("най търсени"))
        assertTrue(ShelfNames.isRanking("Най-търсени"))
        assertTrue(ShelfNames.isRanking("Най четени"))
        assertFalse(ShelfNames.isRanking("Нови постъпления"))
        assertFalse(ShelfNames.isRanking("Препоръчани"))
    }

    /** Червейчето книгояд наднича само до витрините с препоръка на библиотеката. */
    @Test fun recommendationShelves() {
        assertTrue(ShelfNames.isRecommendation("Книга на седмицата"))
        assertTrue(ShelfNames.isRecommendation("книгата на седмицата"))
        assertTrue(ShelfNames.isRecommendation("Книгата на месеца"))
        assertTrue(ShelfNames.isRecommendation("Препоръчани"))
        assertTrue(ShelfNames.isRecommendation("препоръки"))
        assertTrue(ShelfNames.isRecommendation("Найденов препоръчва"))
        assertFalse(ShelfNames.isRecommendation("най търсени"))
        assertFalse(ShelfNames.isRecommendation("Нови постъпления"))
        assertFalse(ShelfNames.isRecommendation("Седмицата на детската книга"))
        assertFalse(ShelfNames.isRecommendation(""))
    }
}
