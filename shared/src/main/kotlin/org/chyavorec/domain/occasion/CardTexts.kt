package org.chyavorec.domain.occasion

/** Какво разказва кутията на честитката — от него идва етикетът ѝ. */
enum class CardFact {
    /** „ОБИЧАЯТ“. */
    CUSTOM,
    /** „ПРАЗНИКЪТ“. */
    FEAST,
    /** „ИМЕТО“. */
    NAME,
    /** „СЕЗОНЪТ“. */
    SEASON,
}

/**
 * Проверените текстове на честитката за един ден: заглавие (нов ред в него — нарочно пренасяне),
 * пожелание (с нови редове — стих), фактът в кутията и рисунката [art] (`greet_<art>` в приложението).
 */
data class CardText(
    val key: String,
    private val titleBg: String,
    private val titleEn: String,
    private val wishBg: String,
    private val wishEn: String,
    val fact: CardFact,
    private val factBg: String,
    private val factEn: String,
    val art: String,
) {
    fun title(english: Boolean): String = if (english) titleEn else titleBg
    fun wish(english: Boolean): String = if (english) wishEn else wishBg
    fun fact(english: Boolean): String = if (english) factEn else factBg
}

/**
 * Текстовете на картичките — одобрени от читалището, с източници в tools/greeting-art/texts
 * ([CARD_TEXT_ROWS], от tools/generate_greetings.py). Има ги за всеки повод и всеки имен ден.
 */
object CardTexts {
    /** По [Occasion.id]. */
    val OCCASIONS: Map<String, CardText>

    /** По [NameDay.id]. */
    val NAME_DAYS: Map<String, CardText>

    init {
        val occasions = LinkedHashMap<String, CardText>()
        val nameDays = LinkedHashMap<String, CardText>()
        for (row in CARD_TEXT_ROWS) {
            val f = row.split('|')
            val text = CardText(f[1], f[2], f[3], f[4], f[5], CardFact.valueOf(f[6]), f[7], f[8], f[9])
            (if (f[0] == "n") nameDays else occasions)[text.key] = text
        }
        OCCASIONS = occasions
        NAME_DAYS = nameDays
    }
}
