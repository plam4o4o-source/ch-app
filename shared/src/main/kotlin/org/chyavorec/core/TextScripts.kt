package org.chyavorec.core

/**
 * Писмеността на текст — за избора на правила за сричкопренасяне по самия текст, а не по
 * езика на интерфейса: българско заглавие се пренася по българските правила („Забра-веният“)
 * и при английски интерфейс, а английско — по английските и при български.
 */
object TextScripts {
    /** Езиков таг за пренасянето на [text]: преобладава кирилица → "bg", латиница → "en"; без букви — `null`. */
    fun hyphenationLanguage(text: String): String? {
        var cyrillic = 0
        var latin = 0
        for (c in text) {
            if (!c.isLetter()) continue
            when (Character.UnicodeScript.of(c.code)) {
                Character.UnicodeScript.CYRILLIC -> cyrillic++
                Character.UnicodeScript.LATIN -> latin++
                else -> {}
            }
        }
        return when {
            cyrillic == 0 && latin == 0 -> null
            cyrillic >= latin -> "bg"
            else -> "en"
        }
    }
}
