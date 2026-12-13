package org.chyavorec.app.ui.components

import org.junit.Test
import kotlin.test.assertEquals

/** Знакът на малката генерирана корица: първата буква (главна) или числото в началото на заглавието. */
class CoverMonogramTest {
    @Test fun letterOrLeadingNumber() {
        assertEquals("О", coverMonogram("\"Ох...\""))
        assertEquals("О", coverMonogram("„ох“"))
        assertEquals("12", coverMonogram("12 -те вятъра"))
        assertEquals("66", coverMonogram("66 градуса Северна ширина"))
        assertEquals("6", coverMonogram("6 дни в Ал Араф"))
        assertEquals("1001", coverMonogram("1001 нощ"))
        assertEquals("1", coverMonogram("12345 думи"))
        assertEquals("S", coverMonogram("Sanktus"))
        assertEquals("Т", coverMonogram("  тютюн"))
        assertEquals("", coverMonogram("…"))
    }
}
