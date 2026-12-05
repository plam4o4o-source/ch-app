package org.chyavorec.app.ui.screens.my

import org.chyavorec.app.data.local.WantToReadEntity
import org.chyavorec.domain.model.BookStatus
import org.chyavorec.domain.model.CatalogBook
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Наличността и „Кажи ми“ за книга от „Искам да прочета“ — едни и същи в реда (телефон) и в мрежата (таблет). */
class WantToReadStatusTest {
    private fun saved(lastKnown: Boolean, notify: Boolean = false) =
        WantToReadEntity(624, "Белият дома", "Николай Симеонов", 0L, notifyWhenAvailable = notify, lastKnownAvailable = lastKnown)

    @Test fun fromTheCatalogWhenTheBookIsInIt() {
        val row = WantToReadRow(saved(lastKnown = false), CatalogBook(624, "Николай Симеонов", "Белият дома", available = true))
        assertEquals(BookStatus.AVAILABLE, wantStatus(row, catalogRead = true))
    }

    @Test fun missingFromAReadCatalog() {
        assertNull(wantStatus(WantToReadRow(saved(lastKnown = true), null), catalogRead = true))
    }

    @Test fun lastKnownBeforeTheCatalogIsRead() {
        assertEquals(BookStatus.AVAILABLE, wantStatus(WantToReadRow(saved(lastKnown = true), null), catalogRead = false))
        assertEquals(BookStatus.NOT_ON_SHELF, wantStatus(WantToReadRow(saved(lastKnown = false), null), catalogRead = false))
    }

    @Test fun notifyOnlyWhenNotOnTheShelfOrAlreadyOn() {
        assertTrue(canNotify(BookStatus.NOT_ON_SHELF, saved(lastKnown = false)))
        assertTrue(canNotify(null, saved(lastKnown = false)))
        assertFalse(canNotify(BookStatus.AVAILABLE, saved(lastKnown = true)))
        // Включеното известие се изключва и когато книгата вече е на рафта.
        assertTrue(canNotify(BookStatus.AVAILABLE, saved(lastKnown = true, notify = true)))
    }
}
