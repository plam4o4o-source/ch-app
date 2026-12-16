package org.chyavorec.domain.model

import kotlinx.serialization.Serializable

/** Снимка от страница на сайта с описанието ѝ (alt или надписа под нея); [alt] `null` — без описание. */
@Serializable
data class StoryImage(val url: String, val alt: String? = null)

/**
 * Повтаряща се карта от страница: клуб, проект, постижение. [label] — етикетът над заглавието
 * („Клуб“, „Проект 01 · Библиотека“); [note] — бележка под текста (финансиране, „Разград · 2026“);
 * [status] — състоянието на проект („Приключен · 2013 г.“).
 */
@Serializable
data class StoryCard(
    val title: String,
    val text: String? = null,
    val label: String? = null,
    val note: String? = null,
    val status: String? = null,
    val image: StoryImage? = null,
)

/** Веха от хронология на страница (`.hist-tl-item` и подобните): [label] — годината, както я пише сайтът. */
@Serializable
data class StoryMoment(val label: String, val title: String, val text: String? = null, val image: StoryImage? = null)

/**
 * Частите от една страница на сайта, от които „За читалището“ подрежда своя разказ — разчетени
 * при тегленето на страницата ([SitePage.story]) и кеширани заедно с нея. Липсваща част е `null`
 * или празен списък: сайтът е сменил вида си и разказът просто я пропуска.
 */
@Serializable
data class PageStory(
    /** Заглавието в страницата (h1), с интервал на мястото на пренасянията. */
    val heading: String? = null,
    /** Уводният абзац под заглавието (`.…-hero-desc`). */
    val lead: String? = null,
    /** Първата снимка от съдържанието (без лога, портрети и списъци с хора). */
    val image: StoryImage? = null,
    val moments: List<StoryMoment> = emptyList(),
    val cards: List<StoryCard> = emptyList(),
    val achievements: List<StoryCard> = emptyList(),
)
