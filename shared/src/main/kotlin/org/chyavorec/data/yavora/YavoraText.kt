package org.chyavorec.data.yavora

/** Дребните текстови правила на сайта (JavaScript), пренесени дословно — общи за търсенето и за изпращането. */
internal object YavoraText {
    /**
     * Интервалите като `\s` в JavaScript (с неделимия и типографските). Нарочно не е `\s` в регулярен
     * израз: на JVM той е само ASCII, а на Android (ICU) — всички интервали на Unicode.
     */
    fun isSpace(c: Char): Boolean = when (c) {
        ' ', '\t', '\n', '\u000B', '\u000C', '\r', '\u00A0', '\u1680', '\u2028', '\u2029', '\u202F', '\u205F', '\u3000', '\uFEFF' -> true
        else -> c in '\u2000'..'\u200A'
    }

    /** `replace(/\s+/g, ' ').trim()`; с [controls] — и управляващите знаци стават интервал (както `clean` в `api/javora.js`). */
    fun collapse(text: String, controls: Boolean = false): String {
        val out = StringBuilder(text.length)
        var gap = false
        for (c in text) {
            if (isSpace(c) || (controls && (c < ' ' || c == '\u007F'))) {
                gap = true
            } else {
                if (gap && out.isNotEmpty()) out.append(' ')
                gap = false
                out.append(c)
            }
        }
        return out.toString()
    }

    /** Въпросът, както го чисти сървърът: без управляващи знаци и излишни интервали. */
    fun question(text: String): String = collapse(text, controls = true)

    /** Отговорът: всеки ред е изчистен като [question], а абзаците остават разделени с празен ред. */
    fun paragraphs(text: String): String = text.split('\n', '\r').map(::question).filter { it.isNotEmpty() }.joinToString("\n\n")

    /** Броят на думите в изчистен текст (`split(/\s+/).length`). */
    fun wordCount(clean: String): Int = if (clean.isEmpty()) 0 else clean.count { it == ' ' } + 1
}
