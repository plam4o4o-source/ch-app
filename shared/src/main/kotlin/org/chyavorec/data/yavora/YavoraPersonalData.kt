package org.chyavorec.data.yavora

import java.text.Normalizer

/**
 * Личните данни във въпрос, които общите правила със сървъра ([YavoraRules.isPersonal]) пропускат: номер в скоби,
 * с тирета или наклонени черти между интервали, без нула отпред, ЕГН на групи, имейл с интервал около „@“, номер
 * на карта. По-строго е само на телефона — спреният въпрос изобщо не тръгва.
 *
 * Сравняват се само цифрите на всяка поредица, затова начинът на изписване няма значение. ISBN номерата, датите,
 * часовете и годините се отделят първо: „24.12.2026 17:30“ и „1922–1944“ не са номера. Група от номер обаче често
 * прилича на година („4111 1111 1111 1905“) — затова вторият път се отделят само целите дати и часовете, а поредица,
 * която започва с година („1922, 1944, 1989“) или е само от месец, брой и години ([isYears]), не се гледа.
 */
internal object YavoraPersonalData {
    private val DASHES = Regex("[\u2010-\u2015\u2212]")
    private const val YEAR = "(?:1[89]|20)\\d{2}"
    private const val DATE = "\\d{1,2}[./-]\\d{1,2}[./-]$YEAR"
    private const val TIME = "(?:[01]?\\d|2[0-3])[:.][0-5]\\d"
    private val CALENDAR = Regex("(?<!\\d)(?:$DATE|$YEAR|$TIME)(?!\\d)")

    /** Без отделните години. Дата с интервали — само ако пред нея няма други цифри: „75 01 02 1922“ е ЕГН, „26 02 2027, 10 ч.“ — не. */
    private val DATES = Regex("(?<!\\d)(?:$DATE|(?<!\\d )\\d{1,2} \\d{1,2} $YEAR|$YEAR[./-]\\d{1,2}[./-]\\d{1,2}|$TIME)(?!\\d)")
    private val YEAR_FIRST = Regex("$YEAR(?!\\d)")
    private val ISBN = Regex("(?<!\\d)97[89](?:[ -]?\\d){10}(?!\\d)")

    /** ЕГН по двойки с точки или тирета („75.01.02.0018“) — парчетата му приличат на час и на дата. */
    private val EGN_PAIRS = Regex("(?<!\\d)\\d{2}([.-]| - )\\d{2}\\1\\d{2}\\1\\d{4}(?!\\d)")
    private val RUN = Regex("\\d(?:[\\s().,/_-]{0,3}\\d)+")
    private val EMAIL = Regex(
        "[\\p{L}\\d._%+-]+\\s?(?:@|[(\\[]\\s?at\\s?[)\\]])\\s?[\\p{L}\\d-]+(?:\\s?\\.\\s?[\\p{L}\\d-]+)*\\s?\\.\\s?\\p{L}{2,}", RegexOption.IGNORE_CASE,
    )
    private val IBAN = Regex("(?:^|[^\\p{L}\\d_])BG\\s?\\d{2}\\s?[A-Z]{4}", RegexOption.IGNORE_CASE)
    private val PHONE = Regex("(?:00)?359\\d{8,9}|0[2-9]\\d{7,8}|8[789]\\d{7}")
    private val EGN_WEIGHTS = intArrayOf(2, 4, 8, 5, 10, 9, 7, 3, 6)

    /** [text] — вече с обикновени интервали ([YavoraText.question]). */
    fun isIn(text: String): Boolean {
        // И цифрите с пълна ширина („０８８８“) стават обикновени.
        val s = DASHES.replace(Normalizer.normalize(text, Normalizer.Form.NFKC), "-")
            .replace(ISBN) { if (isIsbn(digits(it.value))) "x" else it.value }
        if (EMAIL.containsMatchIn(s) || IBAN.containsMatchIn(s)) return true
        return EGN_PAIRS.findAll(s).any { isEgn(digits(it.value)) } ||
            RUN.findAll(CALENDAR.replace(s, "x")).any { isNumber(digits(it.value)) } ||
            RUN.findAll(DATES.replace(s, "x")).any { !YEAR_FIRST.matchesAt(it.value, 0) && !isYears(it.value) && isNumber(digits(it.value)) }
    }

    private fun digits(s: String): String = s.filter { it in '0'..'9' }

    /** „05.1989 – 1990“, „бр. 02, 1950, 1951“: поне две години, а останалото е до две цифри — никой номер не се пише така. */
    private fun isYears(run: String): Boolean {
        val groups = run.split(Regex("\\D+"))
        return groups.count { YEAR_FIRST.matches(it) } > 1 && groups.all { it.length <= 2 || YEAR_FIRST.matches(it) }
    }

    /** С вярна контролна цифра (EAN-13). */
    private fun isIsbn(d: String): Boolean = d.withIndex().sumOf { (i, c) -> (c - '0') * (if (i % 2 == 0) 1 else 3) } % 10 == 0

    private fun isNumber(digits: String): Boolean = PHONE.matches(digits) || isEgn(digits) || isBankCard(digits)

    /** Десет цифри с истинска дата и вярна контролна — 10-цифрен инвентарен или ISBN номер не е ЕГН. */
    private fun isEgn(d: String): Boolean {
        if (d.length != 10) return false
        val month = d.substring(2, 4).toInt().let { if (it > 40) it - 40 else if (it > 20) it - 20 else it }
        if (month !in 1..12 || d.substring(4, 6).toInt() !in 1..31) return false
        return EGN_WEIGHTS.indices.sumOf { (d[it] - '0') * EGN_WEIGHTS[it] } % 11 % 10 == d[9] - '0'
    }

    /** Номер на банкова карта: 15–19 цифри с вярна контролна сума (Luhn). */
    private fun isBankCard(d: String): Boolean = d.length in 15..19 && d.reversed().withIndex().sumOf { (i, c) ->
        val n = (c - '0') * (if (i % 2 == 1) 2 else 1)
        if (n > 9) n - 9 else n
    } % 10 == 0
}
