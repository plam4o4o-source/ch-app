package org.chyavorec.app.ui.screens.gallery

import org.chyavorec.domain.model.GalleryPhoto
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Връщането от прегледа към плочката на показаната снимка и рамката ѝ (вълна 31). */
class GalleryOpenLogicTest {
    @Test fun returnRemembersTheShownPhotoOfTheAlbum() {
        ViewerReturn.opened("Изложба", "Изложба:1")
        ViewerReturn.opened("Изложба", "Изложба:7")
        assertEquals("Изложба:7", ViewerReturn.photoIn("Изложба"))
        assertNull(ViewerReturn.photoIn("Село Яворец"), "друг албум")
    }

    @Test fun scrollsOnlyWhenTheTileWasOffScreen() {
        assertFalse(ViewerReturn.needsScroll(5, 0, 11))
        assertFalse(ViewerReturn.needsScroll(11, 0, 11))
        assertTrue(ViewerReturn.needsScroll(14, 0, 11))
        assertTrue(ViewerReturn.needsScroll(2, 3, 14))
        assertFalse(ViewerReturn.needsScroll(14, -1, -1), "мрежата не е отваряла преглед")
    }

    @Test fun sharedKeyIsPerPhotoAndAspectNeedsASize() {
        val a = GalleryPhoto("Изложба:https://x/1.jpg", "", "t", "f", "Изложба", "")
        val b = a.copy(id = "Село:https://x/1.jpg", album = "Село")
        assertTrue(galleryPhotoKey(a) != galleryPhotoKey(b))
        assertEquals(1.5f, ViewerAspect.of(1200, 800))
        assertNull(ViewerAspect.of(0, 800))
    }
}
