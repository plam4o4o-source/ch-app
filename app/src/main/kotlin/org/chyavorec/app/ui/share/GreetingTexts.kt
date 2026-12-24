package org.chyavorec.app.ui.share

import android.content.Context
import org.chyavorec.app.R
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.BgLatin
import org.chyavorec.core.BulgarianDates
import org.chyavorec.domain.occasion.CardFact
import org.chyavorec.domain.occasion.CardText
import org.chyavorec.domain.occasion.CardTexts
import org.chyavorec.domain.occasion.GreetingCards
import org.chyavorec.domain.occasion.HolidayCalendar
import org.chyavorec.domain.occasion.NameDay
import org.chyavorec.domain.occasion.NameDays
import org.chyavorec.domain.occasion.Occasion
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** Какво честити картичката в ден, който е и празник, и имен ден. */
enum class GreetingKind { HOLIDAY, NAME_DAY }

/** Съдържанието на честитката за повода: проверените текстове ([CardTexts]), рисунката и живият текст върху нея. */
internal object GreetingTexts {
    /** Какво може да честити картичката: празника, имения ден или едно от двете (по избор). */
    fun kinds(o: Occasion): List<GreetingKind> = when {
        o.id == HolidayCalendar.NAMEDAY_ID -> listOf(GreetingKind.NAME_DAY)
        GreetingCards.nameDay(o) != null -> listOf(GreetingKind.HOLIDAY, GreetingKind.NAME_DAY)
        else -> listOf(GreetingKind.HOLIDAY)
    }

    /**
     * Имената за избор при имен ден (на езика на интерфейса): избраното дава буквата в картичката, а при
     * два слети именни дни — и кой от тях се честити. Празно — няма какво да се избира (рисунката е без
     * буква или името е едно).
     */
    fun names(context: Context, o: Occasion): List<String> {
        val day = GreetingCards.nameDay(o) ?: return emptyList()
        val merged = day.names.map { NameDays.partOf(day, it).id }.distinct().size > 1
        if (day.names.size < 2 || !(merged || hasLetter(day))) return emptyList()
        return day.names(english = !Formatters.isBulgarian(context))
    }

    /** Има ли в рисунката на [day] (или на някой от слетите дни) място за буквата на името. */
    fun hasLetter(day: NameDay): Boolean =
        day.names.any { name -> CardTexts.NAME_DAYS[NameDays.partOf(day, name).id]?.let { GREETING_ART[it.art]?.initial } != null }

    /**
     * Картичката за [o] на [date]: [kind] от [kinds]; [name] — кое от имената на деня е избрано; [line] е
     * вече изчистен. `null` — за повода няма текст (виж [GreetingCards.available]).
     */
    fun card(context: Context, o: Occasion, date: LocalDate, url: String, kind: GreetingKind, name: Int = 0, line: String = ""): ShareCard.Greeting? {
        val english = !Formatters.isBulgarian(context)
        o.custom?.takeIf { kind == GreetingKind.HOLIDAY }?.let { c ->
            // Празник от сайта: неговият текст (на английски — ако е даден), без кутия.
            val en = c.titleEn.takeIf { english }
            return ShareCard.Greeting(o.id, title = en ?: c.titleBg, wish = if (en != null) c.textEn.orEmpty() else c.textBg, line = line, art = SITE_ART, url = url)
        }
        val whole = GreetingCards.nameDay(o)?.takeIf { kind == GreetingKind.NAME_DAY }
        val chosen = whole?.let { it.names.getOrElse(name) { _ -> it.names.first() } }.orEmpty()
        val day = whole?.let { NameDays.partOf(it, chosen) }
        val text = (if (day != null) CardTexts.NAME_DAYS[day.id] else CardTexts.OCCASIONS[o.id]) ?: return null
        return ShareCard.Greeting(
            occasionId = if (day != null) HolidayCalendar.NAMEDAY_ID else o.id,
            title = text.title(english), wish = text.wish(english), line = line, art = text.art, url = url,
            factLabel = factLabel(context, text), fact = text.fact(english),
            names = day?.let { celebrating(context, it) }.orEmpty(),
            // Буквата на името, а на рождения ден на читалището — колко години навършва.
            initial = o.years?.takeIf { day == null }?.toString() ?: GreetingCards.initial(if (english) BgLatin.of(chosen) else chosen),
            date = dayMonth(context, date), year = date.year.toString(),
        )
    }

    /** „Празнуват Стефан, Стефка … Станислав и други.“ */
    private fun celebrating(context: Context, day: NameDay): String {
        val names = day.names(english = !Formatters.isBulgarian(context))
        val list = names.joinToString(", ") + if (day.hasMore) " " + context.getString(R.string.greeting_and_others) else ""
        return context.getString(if (names.size == 1 && !day.hasMore) R.string.greeting_celebrates_one else R.string.greeting_celebrate, list)
    }

    private fun factLabel(context: Context, text: CardText): String = context.getString(
        when (text.fact) {
            CardFact.CUSTOM -> R.string.greeting_fact_custom
            CardFact.FEAST -> R.string.greeting_fact_feast
            CardFact.NAME -> R.string.greeting_fact_name
            CardFact.SEASON -> R.string.greeting_fact_season
        },
    )

    /** „27 ДЕКЕМВРИ“ / „27 DECEMBER“ — разреденият надпис под буквата. */
    fun dayMonth(context: Context, d: LocalDate): String {
        val month = if (Formatters.isBulgarian(context)) BulgarianDates.monthName(d.monthValue)
        else d.month.getDisplayName(TextStyle.FULL_STANDALONE, Locale.ENGLISH)
        return "${d.dayOfMonth} $month".uppercase(Formatters.uiLocale(context))
    }

    /**
     * Текстът, който се споделя с картинката: заглавието, личният ред, пожеланието, имената и адресът.
     * Празник, който е и имен ден, честити и имениците, а всички имена от календара са на отделен ред.
     */
    fun shareText(context: Context, card: ShareCard.Greeting, o: Occasion, kind: GreetingKind): String {
        val all = allNamesLine(context, o)
        val names = when {
            kind == GreetingKind.HOLIDAY -> nameLine(context, o)
            // Изречението с главните имена е излишно, ако следва пълният списък.
            all.isEmpty() -> card.names
            else -> ""
        }
        return listOf(card.title.replace('\n', ' '), card.line, card.wish, names, all, card.url).filter { it.isNotBlank() }.joinToString("\n")
    }

    /** Празник, който е и имен ден: „Честит имен ден на …!“; иначе "". */
    private fun nameLine(context: Context, o: Occasion): String {
        val day = GreetingCards.nameDay(o) ?: return ""
        return context.getString(R.string.nameday_card_line, nameDayNames(context, day, everyone = true))
    }

    /** „Имен ден: …“ с всички имена от календара — само ако са повече от главните; иначе "". */
    private fun allNamesLine(context: Context, o: Occasion): String {
        val day = GreetingCards.nameDay(o)?.takeIf { it.hasMore } ?: return ""
        return context.getString(R.string.nameday_home_line, nameDayAllNames(context, day))
    }

    private const val SITE_ART = "site"
}

/**
 * Главните имена на [day] на езика на интерфейса: „Анна, Ана и Ани“ / „Anna, Ana and Ani“; с
 * [everyone] и ако празнуват и други — „Анна, Ана, Ани и всички, които празнуват“.
 */
internal fun nameDayNames(context: Context, day: NameDay, everyone: Boolean = false): String {
    val names = day.names(english = !Formatters.isBulgarian(context))
    val list = if (everyone && day.hasMore) names + context.getString(R.string.nameday_everyone) else names
    return NameDays.join(list, context.getString(R.string.nameday_and))
}

/** Всички имена на [day] от календара, на езика на интерфейса. */
internal fun nameDayAllNames(context: Context, day: NameDay): String =
    NameDays.join(day.all(english = !Formatters.isBulgarian(context)), context.getString(R.string.nameday_and))
