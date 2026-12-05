package org.chyavorec.data.site

import org.jsoup.nodes.Document

/**
 * Работното време на БИБЛИОТЕКАТА от страницата „Библиотека“ (`/library`) — разделът
 * „⏰ Работно Време“ (таблица ден → часове). То е различно от това на читалището
 * („Контакти“, [ContactsExtractor]): библиотеката работи само сутрин.
 *
 * Чете се само разделът след заглавието „Работно време“: редовете с дни, докато вървят
 * подред (другите раздели на страницата не се смесват). Без такъв раздел — празен списък
 * (тогава приложението ползва вграденото работно време на библиотеката).
 */
class LibraryHoursExtractor(private val baseUrl: String) {

    fun extract(doc: Document): List<String> {
        val lines = ContactsExtractor.textLines(HtmlContentExtractor(baseUrl).findContainer(doc))
        val heading = lines.indexOfFirst { it.lowercase().contains("работно време") }
        if (heading < 0) return emptyList()
        val after = lines.drop(heading + 1)
        // Първият ден — веднага под заглавието (до няколко реда пояснение).
        val first = after.take(HEADING_GAP).indexOfFirst(ContactsExtractor::startsWithDay)
        if (first < 0) return emptyList()
        val section = after.drop(first).takeWhile { ContactsExtractor.startsWithDay(it) || ContactsExtractor.hasHours(it) }
        return ContactsExtractor.hourLines(section)
    }

    private companion object {
        const val HEADING_GAP = 3
    }
}
