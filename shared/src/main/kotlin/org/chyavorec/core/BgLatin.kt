package org.chyavorec.core

/**
 * Българска кирилица → латиница по Обтекаемата система (Закон за транслитерацията, 2009 г.):
 * ж zh, ц ts, ч ch, ш sh, щ sht, ъ a, ь y, ю yu, я ya, й y, х h; „-ия“ в края на дума → „-ia“
 * („Мария“ → „Maria“, „Илияна“ → „Iliyana“). Главна буква със съчетание дава „Zh“ в дума с
 * малки букви и „ZH“ в дума с главни. Знаците извън българската азбука остават, каквито са.
 */
object BgLatin {
    private val MAP: Map<Char, String> = mapOf(
        'а' to "a", 'б' to "b", 'в' to "v", 'г' to "g", 'д' to "d", 'е' to "e", 'ж' to "zh", 'з' to "z",
        'и' to "i", 'й' to "y", 'к' to "k", 'л' to "l", 'м' to "m", 'н' to "n", 'о' to "o", 'п' to "p",
        'р' to "r", 'с' to "s", 'т' to "t", 'у' to "u", 'ф' to "f", 'х' to "h", 'ц' to "ts", 'ч' to "ch",
        'ш' to "sh", 'щ' to "sht", 'ъ' to "a", 'ь' to "y", 'ю' to "yu", 'я' to "ya",
    )

    fun of(text: String): String {
        val out = StringBuilder(text.length + 8)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            val lower = c.lowercaseChar()
            // „-ия“ в края на дума: „и“ + „я“, след които няма буква.
            if (lower == 'я' && i > 0 && text[i - 1].lowercaseChar() == 'и' && (i + 1 == text.length || !text[i + 1].isLetter())) {
                out.append(if (c.isUpperCase()) 'A' else 'a')
                i++
                continue
            }
            val latin = MAP[lower]
            when {
                latin == null -> out.append(c)
                !c.isUpperCase() -> out.append(latin)
                latin.length == 1 -> out.append(latin.uppercase())
                else -> {
                    // „Ж“ в „Жана“ → „Zh“; в „ЖАНА“ (или съседна главна отпред) → „ZH“.
                    val next = text.getOrNull(i + 1)
                    val prev = text.getOrNull(i - 1)
                    val allCaps = (next != null && next.isLetter() && next.isUpperCase()) ||
                        ((next == null || !next.isLetter()) && prev != null && prev.isLetter() && prev.isUpperCase())
                    out.append(if (allCaps) latin.uppercase() else latin.replaceFirstChar { it.uppercaseChar() })
                }
            }
            i++
        }
        return out.toString()
    }
}
