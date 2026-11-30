package org.chyavorec.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Сричкопренасянето на заглавие — по писмеността му, не по езика на интерфейса. */
class TextScriptsTest {
    @Test fun cyrillicTitlesUseBulgarian() {
        assertEquals("bg", TextScripts.hyphenationLanguage("Забравеният морето — том 3"))
        assertEquals("bg", TextScripts.hyphenationLanguage("12 -те вятъра"))
        // Смесено, но преобладава кирилицата.
        assertEquals("bg", TextScripts.hyphenationLanguage("Аз обичам Ню Йорк (NY)"))
    }

    @Test fun latinTitlesUseEnglish() {
        assertEquals("en", TextScripts.hyphenationLanguage("Under the Yoke"))
        assertEquals("en", TextScripts.hyphenationLanguage("Harry Potter and the Philosopher’s Stone"))
    }

    @Test fun noLettersNoLanguage() {
        assertNull(TextScripts.hyphenationLanguage("1984"))
        assertNull(TextScripts.hyphenationLanguage(""))
        assertNull(TextScripts.hyphenationLanguage("— 3 —"))
    }
}
