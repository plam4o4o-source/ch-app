package org.chyavorec.app.ui.screens.gallery

import org.chyavorec.domain.model.GalleryPhoto
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Връщането от прегледа към плочката на показаната снимка и рамката ѝ (вълна 31). */
class GalleryOpenLogicTest {
    @Test fun returnGivesTheShownPhotoOfTheAlbumOnce() {
        ViewerReturn.opened("Изложба", "Изложба:1")
        ViewerReturn.opened("Изложба", "Изложба:7")
        assertNull(ViewerReturn.consume("Село Яворец"), "друг албум")
        assertEquals("Изложба:7", ViewerReturn.consume("Изложба"))
        assertNull(ViewerReturn.consume("Изложба"), "само веднъж — следващото отваряне на албума е без превъртане")
    }

    @Test fun scrollsOnlyWhenTheTileIsNotVisible() {
        assertFalse(ViewerReturn.needsScroll(5, (0..17).toList()))
        assertTrue(ViewerReturn.needsScroll(27, (0..17).toList()))
        assertTrue(ViewerReturn.needsScroll(2, (3..20).toList()))
    }

    @Test fun sharedKeyIsPerPhotoAndAspectNeedsASize() {
        val a = GalleryPhoto("Изложба:https://x/1.jpg", "", "t", "f", "Изложба", "")
        val b = a.copy(id = "Село:https://x/1.jpg", album = "Село")
        assertTrue(galleryPhotoKey(a) != galleryPhotoKey(b))
        assertEquals(1.5f, ViewerAspect.of(1200, 800))
        assertNull(ViewerAspect.of(0, 800))
    }
}
