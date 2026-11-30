package org.chyavorec.domain

import org.chyavorec.domain.model.EnglishLabels
import kotlin.test.Test
import kotlin.test.assertEquals

/** Английските имена на стойностите от каталога и сайта ([EnglishLabels]). */
class EnglishLabelsTest {

    @Test fun catalogueDocTypes() {
        // Всички видове от филтъра „Вид документ“ (InvLib).
        val expected = mapOf(
            "книга" to "book",
            "видеодокумент" to "video recording",
            "картографско издание" to "map",
            "друго" to "other",
            "електронен документ" to "electronic resource",
            "графично издание" to "graphic material",
            "аудиодокумент" to "audio recording",
            "продължаващо издание" to "serial",
            "патент/стандарт" to "patent/standard",
            "нотно издание" to "sheet music",
        )
        expected.forEach { (bg, en) -> assertEquals(en, EnglishLabels.docType(bg), bg) }
    }

    @Test fun catalogueDepartments() {
        assertEquals("for adults", EnglishLabels.department("за възрастни"))
        assertEquals("for children", EnglishLabels.department("за деца"))
        assertEquals("reference", EnglishLabels.department("справочен"))
        assertEquals("local history", EnglishLabels.department("краеведски"))
    }

    @Test fun catalogueLanguagesAreCapitalised() {
        assertEquals("Bulgarian", EnglishLabels.language("български"))
        assertEquals("English", EnglishLabels.language("английски"))
        assertEquals("German", EnglishLabels.language("немски"))
        assertEquals("Russian", EnglishLabels.language("руски"))
        assertEquals("French", EnglishLabels.language("френски"))
        assertEquals("Bulgarian", EnglishLabels.language("Български"))
    }

    @Test fun shelves() {
        assertEquals("most requested", EnglishLabels.shelf("най търсени"))
        assertEquals("Most requested", EnglishLabels.shelf("Най търсени"))
        assertEquals("Most requested", EnglishLabels.shelf("Най-търсени"))
        assertEquals("most requested", EnglishLabels.shelf("  най  търсени "))
    }

    @Test fun siteCategoriesKeepTheCaseOfTheOriginal() {
        assertEquals("Community centre", EnglishLabels.category("Читалище"))
        assertEquals("COMMUNITY CENTRE", EnglishLabels.category("ЧИТАЛИЩЕ"))
        assertEquals("Folk custom", EnglishLabels.category("Народен обичай"))
        assertEquals("FOLK CUSTOM", EnglishLabels.category("НАРОДЕН ОБИЧАЙ"))
        assertEquals("Library", EnglishLabels.category("Библиотека"))
        assertEquals("Event", EnglishLabels.category("Събитие"))
        assertEquals("Ensembles", EnglishLabels.category("Състави"))
        assertEquals("Community centre", EnglishLabels.category("Читалището"))
        assertEquals("Annual reports", EnglishLabels.category("Годишни отчети"))
        assertEquals("Founding documents", EnglishLabels.category("Учредителни документи"))
        assertEquals("Declarations", EnglishLabels.category("Декларации"))
    }

    @Test fun compoundCategoriesTranslateOnlyWhenEveryPartIsKnown() {
        assertEquals("Article 01 · Memories", EnglishLabels.category("Статия 01 · Спомени"))
        assertEquals("ARTICLE 04 · HISTORY", EnglishLabels.category("СТАТИЯ 04 · ИСТОРИЯ"))
        // Непозната част — целият надпис остава (без смесица от двата езика).
        assertEquals("Статия 02 · Яворски хлапета", EnglishLabels.category("Статия 02 · Яворски хлапета"))
    }

    @Test fun unknownAndFreeTextStayAsTheyAre() {
        assertEquals("изкуство и бит", EnglishLabels.category("изкуство и бит"))
        assertEquals("Сиела, Русе", EnglishLabels.docType("Сиела, Русе"))
        assertEquals("особен", EnglishLabels.department("особен"))
        assertEquals("есенни четения", EnglishLabels.shelf("есенни четения"))
        assertEquals("", EnglishLabels.category(""))
        // Вече на английски — без промяна.
        assertEquals("Library", EnglishLabels.category("Library"))
    }

    @Test fun contactRoles() {
        assertEquals("Chair", EnglishLabels.role("Председател"))
        assertEquals("Secretary", EnglishLabels.role("Секретар"))
        assertEquals("Librarian", EnglishLabels.role("Библиотекар"))
        assertEquals("Почетен гост", EnglishLabels.role("Почетен гост"))
    }
}
