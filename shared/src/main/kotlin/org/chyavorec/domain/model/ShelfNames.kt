package org.chyavorec.domain.model

import java.util.Locale

/**
 * Имената на витрините от каталога (InvLib ги пише на ръка — „най търсени“) — как се показват на
 * български и коя витрина е класация.
 */
object ShelfNames {

    /**
     * Името за показване: с главна буква и с правописното тире след „най“ на превъзходната
     * степен („най търсени“ → „Най-търсени“). Другото остава както е в каталога.
     */
    fun bulgarian(value: String): String {
        val name = value.trim()
        val fixed = SUPERLATIVE.find(name)?.let { m -> m.groupValues[1] + "-" + name.substring(m.range.last + 1) } ?: name
        return fixed.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
    }

    /**
     * Витрината е подредена по търсене/четене (библиотекарят я нарежда по ред в InvLib — първата
     * книга е най-търсената): на „Начало“ се показва като класация 1, 2, 3…
     */
    fun isRanking(value: String): Boolean = EnglishLabels.key(value) in RANKINGS

    private val RANKINGS = setOf("най търсени", "най търсените", "най четени", "най четените")

    /**
     * Витрина с препоръка на библиотеката („Книга на седмицата“, „Препоръчани“, „Препоръки“,
     * „Найденов препоръчва“, „Книгата на месеца“): на „Начало“ до заглавието ѝ наднича червейчето книгояд.
     */
    fun isRecommendation(value: String): Boolean {
        val key = EnglishLabels.key(value)
        return RECOMMENDS.containsMatchIn(key) || key.endsWith(" на седмицата") || key.endsWith(" на месеца")
    }

    /** „препоръ…“ като отделна дума (препоръчани, препоръки, препоръчва), не в средата на друга. */
    private val RECOMMENDS = Regex("(^|\\s)препоръ")

    /** „най“ в началото, отделено с интервал(и) или каквото и да е тире от думата след него. */
    private val SUPERLATIVE = Regex("^([Нн][Аа][Йй])[\\s\\-‐-―]+(?=\\S)")
}
