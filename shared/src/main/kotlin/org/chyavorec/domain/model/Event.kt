package org.chyavorec.domain.model

import kotlinx.serialization.Serializable

/**
 * Събитие от календара на читалището (chyavorec.org/events). Календарът на сайта е
 * по години: всяка проява е с годината си ([date] — точната дата, не „следващото
 * настъпване“). Минала проява просто отпада ([EventCalendar.isOver]) — нищо не се
 * „превърта“ към следващата година; следващата година идва от собствения си календар
 * (`/data/events-<година>.json`).
 *
 * Три вида:
 * - еднодневна — [date];
 * - многодневна („18–23 декември“) — [date] е началото, [endDate] — краят (включително);
 * - без ден („◆“ в месеца на сайта) — [date] = `null`, а [month] („2026-12“) е месецът.
 *   Такава проява не задейства напомняния и известия за конкретен ден.
 *
 * [id] е стабилният ключ от годината, датата и заглавието ([EventKeys.stable]), не
 * поредният номер от сайта („event-07“ се сменя при всяка промяна на календара).
 */
@Serializable
data class Event(
    val id: String,
    val title: String,
    /** ISO дата (yyyy-MM-dd) — началото; `null` — без обявен ден ([month] казва месеца). */
    val date: String?,
    /** HH:mm или null. */
    val time: String? = null,
    val place: String? = null,
    val organizer: String? = null,
    val description: String = "",
    val imageUrl: String? = null,
    val sourceUrl: String,
    val category: String? = null,
    val dateIsExplicit: Boolean = true,
    val source: EventSource = EventSource.CALENDAR,
    /** Краят на многодневна проява (ISO, включително); `null` — еднодневна или без ден. */
    val endDate: String? = null,
    /** Месецът на проявата (yyyy-MM) — единствената дата на проява без обявен ден. */
    val month: String? = null,
)

@Serializable
enum class EventSource { CALENDAR, NEWS }
