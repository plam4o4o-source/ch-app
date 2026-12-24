package org.chyavorec.app.ui.share

import android.content.Context
import org.chyavorec.app.R
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.BgLatin
import org.chyavorec.core.BulgarianDates
import org.chyavorec.domain.occasion.CardFact
import org.chyavorec.domain.occasion.CardText
import org.chyavorec.domain.occasion.CardTexts
import org.chyavorec.domain.occasion.ChitalishteBirthday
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

/**
 * Съдържанието на честитката за повода: проверените текстове ([CardTexts]), а докато за деня няма
 * одобрен текст — общите низове `greeting_*`/`nameday_*`; рисунката; живият текст върху нея.
 */
internal object GreetingTexts {
    /** Общите низове: (заглавие, пожелание); `null` — няма. */
    fun res(id: String): Pair<Int, Int>? = when (id) {
        "spring" -> R.string.greeting_title_spring to R.string.greeting_wish_spring
        "summer" -> R.string.greeting_title_summer to R.string.greeting_wish_summer
        "autumn" -> R.string.greeting_title_autumn to R.string.greeting_wish_autumn
        "winter" -> R.string.greeting_title_winter to R.string.greeting_wish_winter
        "new_year" -> R.string.greeting_title_new_year to R.string.greeting_wish_new_year
        "liberation" -> R.string.greeting_title_liberation to R.string.greeting_wish_liberation
        "labour" -> R.string.greeting_title_labour to R.string.greeting_wish_labour
        "gergyovden" -> R.string.greeting_title_gergyovden to R.string.greeting_wish_gergyovden
        "may24" -> R.string.greeting_title_may24 to R.string.greeting_wish_may24
        "unification" -> R.string.greeting_title_unification to R.string.greeting_wish_unification
        "independence" -> R.string.greeting_title_independence to R.string.greeting_wish_independence
        "easter" -> R.string.greeting_title_easter to R.string.greeting_wish_easter
        "christmas_eve" -> R.string.greeting_title_christmas_eve to R.string.greeting_wish_christmas_eve
        "christmas" -> R.string.greeting_title_christmas to R.string.greeting_wish_christmas
        "levski_birth" -> R.string.greeting_title_levski_birth to R.string.greeting_wish_levski_birth
        "enlighteners" -> R.string.greeting_title_enlighteners to R.string.greeting_wish_enlighteners
        "children_book" -> R.string.greeting_title_children_book to R.string.greeting_wish_children_book
        "book_day" -> R.string.greeting_title_book_day to R.string.greeting_wish_book_day
        "children_day" -> R.string.greeting_title_children_day to R.string.greeting_wish_children_day
        "jordan" -> R.string.greeting_title_jordan to R.string.greeting_wish_jordan
        "babinden" -> R.string.greeting_title_babinden to R.string.greeting_wish_babinden
        "trifon" -> R.string.greeting_title_trifon to R.string.greeting_wish_trifon
        "baba_marta" -> R.string.greeting_title_baba_marta to R.string.greeting_wish_baba_marta
        "lazarovden" -> R.string.greeting_title_lazarovden to R.string.greeting_wish_lazarovden
        "tsvetnitsa" -> R.string.greeting_title_tsvetnitsa to R.string.greeting_wish_tsvetnitsa
        "forgiveness" -> R.string.greeting_title_forgiveness to R.string.greeting_wish_forgiveness
        "ascension" -> R.string.greeting_title_ascension to R.string.greeting_wish_ascension
        "enyovden" -> R.string.greeting_title_enyovden to R.string.greeting_wish_enyovden
        "ilinden" -> R.string.greeting_title_ilinden to R.string.greeting_wish_ilinden
        "assumption" -> R.string.greeting_title_assumption to R.string.greeting_wish_assumption
        "dimitrovden" -> R.string.greeting_title_dimitrovden to R.string.greeting_wish_dimitrovden
        "nikulden" -> R.string.greeting_title_nikulden to R.string.greeting_wish_nikulden
        "ignazhden" -> R.string.greeting_title_ignazhden to R.string.greeting_wish_ignazhden
        ChitalishteBirthday.ID -> R.string.greeting_title_chitalishte_birthday to R.string.greeting_wish_chitalishte_birthday
        else -> null
    }

    /** Какво може да честити картичката: празника, имения ден или едно от двете (по избор). */
    fun kinds(o: Occasion): List<GreetingKind> = when {
        o.id == HolidayCalendar.NAMEDAY_ID -> listOf(GreetingKind.NAME_DAY)
        GreetingCards.nameDay(o) != null -> listOf(GreetingKind.HOLIDAY, GreetingKind.NAME_DAY)
        else -> listOf(GreetingKind.HOLIDAY)
    }

    /** Главните имена на деня — за избора на буквата (на езика на интерфейса). */
    fun names(context: Context, o: Occasion): List<String> = GreetingCards.nameDay(o)?.names(!Formatters.isBulgarian(context)).orEmpty()

    /**
     * Картичката за [o] на [date]: [kind] от [kinds]; [name] — кое от [names] е избрано (буквата и — при
     * два слети именни дни — кой от тях); [line] е вече изчистен. `null` — за повода няма текст.
     */
    fun card(context: Context, o: Occasion, date: LocalDate, url: String, kind: GreetingKind, name: Int = 0, line: String = ""): ShareCard.Greeting? =
        if (kind == GreetingKind.NAME_DAY) nameDayCard(context, o, date, url, name, line) else holidayCard(context, o, date, url, line)

    private fun holidayCard(context: Context, o: Occasion, date: LocalDate, url: String, line: String): ShareCard.Greeting? {
        val english = !Formatters.isBulgarian(context)
        val text = if (o.custom == null) CardTexts.OCCASIONS[o.id] else null
        val (title, wish) = when {
            text != null -> text.title(english) to text.wish(english)
            else -> texts(context, o)
        } ?: return null
        val own = when {
            o.custom != null -> null
            o.id == ChitalishteBirthday.ID -> "birthday"
            else -> o.id
        }
        return ShareCard.Greeting(
            occasionId = o.id, title = title, wish = wish, line = line, art = art(text?.art, own, "site", "w_laurel"), url = url,
            fact = text?.fact(english).orEmpty(), factLabel = text?.let { factLabel(context, it) }.orEmpty(),
            // Венецът без имен ден (няма друга рисунка): денят от месеца вместо буква.
            initial = (o.years ?: date.dayOfMonth).toString(), date = dayMonth(context, date), year = (o.years ?: date.year).toString(),
        )
    }

    private fun nameDayCard(context: Context, o: Occasion, date: LocalDate, url: String, name: Int, line: String): ShareCard.Greeting? {
        val whole = GreetingCards.nameDay(o) ?: return null
        val english = !Formatters.isBulgarian(context)
        val chosen = whole.names.getOrElse(name) { whole.names.first() }
        val day = NameDays.partOf(whole, chosen)
        val text = CardTexts.NAME_DAYS[day.id]
        return ShareCard.Greeting(
            occasionId = HolidayCalendar.NAMEDAY_ID,
            title = text?.title(english) ?: context.getString(R.string.nameday_card_title),
            wish = text?.wish(english)
                ?: context.getString(R.string.nameday_card_wish, day.feast(english), nameDayNames(context, day, everyone = true)),
            line = line, art = art(text?.art, "w_laurel"), url = url,
            fact = text?.fact(english).orEmpty(), factLabel = text?.let { factLabel(context, it) }.orEmpty(),
            // Общото пожелание вече изброява имената.
            names = if (text == null) "" else celebrating(context, day),
            initial = GreetingCards.initial(if (english) BgLatin.of(chosen) else chosen),
            date = dayMonth(context, date), year = date.year.toString(),
        )
    }

    /** Първата от [ids], която я има. */
    private fun art(vararg ids: String?): String = ids.firstOrNull { it != null && it in GREETING_ART } ?: GREETING_ART.keys.first()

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
     * Общите текстове на празника. Празниците от сайта носят собствен текст (на английски — ако е
     * даден, иначе на български).
     */
    private fun texts(context: Context, o: Occasion): Pair<String, String>? {
        o.custom?.let { c ->
            val bg = Formatters.isBulgarian(context)
            val en = c.titleEn
            return if (bg || en == null) c.titleBg to c.textBg else en to (c.textEn ?: "")
        }
        val (title, wish) = res(o.id) ?: return null
        return context.getString(title) to context.getString(wish)
    }

    /**
     * Текстът, който се споделя с картинката: заглавието, личният ред, пожеланието, имената и адресът.
     * Празник, който е и имен ден, честити и имениците, а всички имена от календара са на отделен ред.
     */
    fun shareText(context: Context, card: ShareCard.Greeting, o: Occasion, kind: GreetingKind): String {
        val nameLine = if (kind == GreetingKind.NAME_DAY) card.names else nameLine(context, o)
        val all = allNamesLine(context, o)
        // При имен ден изречението с главните имена е излишно, ако следва пълният списък.
        val names = if (kind == GreetingKind.NAME_DAY && all.isNotEmpty()) "" else nameLine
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
