package org.chyavorec.data.site

import org.chyavorec.domain.model.ContactPerson
import org.chyavorec.domain.model.Contacts
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * Чете страницата „Контакти“ на chyavorec.org: адрес (редовете след „Адрес“),
 * лицата за контакт, имейли/телефони (mailto:/tel: и текст), работното време
 * (ден и часове — на един или на два съседни реда) и Facebook.
 * Телефон се показва само ако е публикуван на сайта.
 */
class ContactsExtractor(private val baseUrl: String, private val fallback: Contacts) {

    private val phoneRegex = Regex("(?<![\\d])(?:\\+359|0)[\\s/-]?\\d{2,3}(?:[\\s/-]?\\d{2,3}){2,3}(?![\\d])")
    private val emailRegex = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
    private val roles = listOf("Председател", "Секретар", "Библиотекар", "Касиер", "Ръководител")
    private val labels = setOf("адрес", "имейл", "лица за контакт", "работно време", "телефон", "телефон:", "последвайте ни")

    fun extract(doc: Document, sourceUrl: String): Contacts {
        val container = HtmlContentExtractor(baseUrl).findContainer(doc)
        val lines = textLines(container)
        val text = lines.joinToString("\n")

        val phones = (phoneRegex.findAll(text).map { it.value }.toList() +
            container.select("a[href^=tel:]").map { it.attr("href").removePrefix("tel:") })
            .map(::cleanPhone)
            .filter { it.count(Char::isDigit) >= 9 }
            .distinctBy(::phoneKey)
        val emails = (container.select("a[href^=mailto:]").map { it.attr("href").removePrefix("mailto:").substringBefore('?') } +
            emailRegex.findAll(text).map { it.value }).map { it.trim().lowercase() }.distinct()

        val address = addressAfterLabel(lines) ?: lines.firstOrNull { l ->
            l.contains("Яворец") && (l.contains("пл.") || l.contains("ул.")) && l.length < 160
        }

        val hours = hourLines(lines)

        val persons = lines.mapIndexedNotNull { i, l ->
            val role = roles.firstOrNull { l.equals(it, ignoreCase = true) } ?: return@mapIndexedNotNull null
            val name = lines.getOrNull(i + 1)?.takeIf { it.lowercase().trimEnd(':') !in labels && it.split(' ').size in 2..4 }
                ?: return@mapIndexedNotNull null
            // Номерът под името („Пламен Христов“ / „0897 284 168“) — до следващата длъжност или надпис.
            val phone = lines.drop(i + 2).take(2)
                .takeWhile { l -> roles.none { l.equals(it, ignoreCase = true) } && l.lowercase().trimEnd(':') !in labels }
                .firstNotNullOfOrNull { l -> phoneRegex.find(l)?.value?.let(::cleanPhone) }
                ?.let { p -> phones.firstOrNull { phoneKey(it) == phoneKey(p) } ?: p }
            ContactPerson(role, name, phone)
        }.distinct()

        val facebook = doc.select("a[href*=facebook.com]").firstOrNull()?.attr("href")
        if (address == null && emails.isEmpty() && phones.isEmpty()) return fallback
        return Contacts(
            organization = fallback.organization,
            address = address ?: fallback.address,
            persons = persons,
            phones = phones,
            emails = emails.ifEmpty { fallback.emails },
            website = fallback.website,
            facebook = facebook ?: fallback.facebook,
            workingHours = hours,
            mapQuery = address?.let { "$it, ${fallback.organization}" } ?: fallback.mapQuery,
            fromSite = true,
            sourceUrl = sourceUrl,
        )
    }

    private fun cleanPhone(raw: String): String =
        raw.trim().replace(Regex("[^\\d+ ]"), " ").replace(Regex("\\s+"), " ").trim()

    /** Един и същ номер с „+359“ и с „0“ — последните 9 цифри. */
    private fun phoneKey(phone: String): String = phone.filter(Char::isDigit).takeLast(9)

    private fun addressAfterLabel(lines: List<String>): String? {
        val i = lines.indexOfFirst { it.equals("Адрес", ignoreCase = true) || it.equals("Адрес:", ignoreCase = true) }
        if (i < 0) return null
        val parts = lines.drop(i + 1).takeWhile { it.lowercase().trimEnd(':') !in labels && it.length < 80 }.take(3)
        return parts.joinToString(", ").ifBlank { null }
    }

    /**
     * Работното време от текста на страница — общо за „Контакти“ (читалището) и „Библиотека“
     * ([LibraryHoursExtractor]): редовете, които започват с ден, с часовете на същия или на
     * следващия ред. Разчитат се после с [org.chyavorec.domain.model.OpeningHours.parse].
     */
    companion object {
        private val timeRange = Regex("\\d{1,2}[:.]\\d{2}\\s*(?:ч\\.?)?\\s*[–—-]\\s*\\d{1,2}[:.]\\d{2}")
        private val days = listOf("понеделник", "вторник", "сряда", "четвъртък", "петък", "събота", "неделя")

        /** Непразните редове текст на [element] (без редове само от знаци, напр. „·“). */
        fun textLines(element: Element): List<String> = element.wholeText().lines().map { it.replace('\u00A0', ' ').trim() }
            .filter { it.isNotEmpty() && it.any(Char::isLetterOrDigit) }

        /** Редът започва с ден от седмицата („Понеделник…“). */
        fun startsWithDay(line: String): Boolean = line.lowercase().let { low -> days.any { low.startsWith(it) } }

        /** Редът носи часове („08:00 – 16:30“) или е почивен ден. */
        fun hasHours(line: String): Boolean = timeRange.containsMatchIn(line) || line.lowercase().contains("почивен")

        /**
         * „Понеделник08:00 – 16:30“ (клетките на таблица) → „Понеделник: 08:00 – 16:30“; ден и часове
         * на два реда („Петък“ / „08:00 – 16:00“) → един ред. Без повторения.
         */
        fun hourLines(lines: List<String>): List<String> {
            val hours = mutableListOf<String>()
            lines.forEachIndexed { i, l ->
                if (!startsWithDay(l)) return@forEachIndexed
                when {
                    hasHours(l) -> hours += withColon(l)
                    i + 1 < lines.size && hasHours(lines[i + 1]) -> hours += "${l.trimEnd(':')}: ${lines[i + 1]}"
                    else -> Unit
                }
            }
            return hours.distinct()
        }

        /** „Понеделник08:00 – 16:30“ → „Понеделник: 08:00 – 16:30“. */
        private fun withColon(line: String): String {
            val day = days.first { line.lowercase().startsWith(it) }
            val rest = line.substring(day.length).trimStart(':', ' ', '\u00A0')
            return line.substring(0, day.length) + ": " + rest
        }
    }
}
