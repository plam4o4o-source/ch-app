package org.chyavorec.data.yavora

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Правилата за разпознаване — случаите от javora-search.test.js и javora-ai.test.js на сайта. */
class YavoraQuestionsTest {
    private val saturday = LocalDate.of(2026, 12, 5)

    private fun time(q: String, today: LocalDate = saturday) = YavoraQuestions.time(q, today) { 2026 }
    private fun period(q: String, today: LocalDate = saturday) = time(q, today)?.period?.let { it.from.toString() to it.to.toString() }

    @Test fun periods() {
        assertEquals("2026-12-05" to "2026-12-05", period("какво има днес"))
        assertEquals("2026-12-06" to "2026-12-06", period("какво има утре"))
        assertEquals("2026-12-07" to "2026-12-07", period("вдругиден"))
        assertEquals("2026-12-05" to "2026-12-06", period("какво има този уикенд"))
        assertEquals("2026-12-06" to "2026-12-06", period("този уикенд", saturday.plusDays(1)))
        assertEquals("2026-12-12" to "2026-12-13", period("през уикенда", saturday.plusDays(4)))
        assertEquals("2026-12-05" to "2026-12-06", period("тази седмица"))
        assertEquals("2026-12-07" to "2026-12-13", period("следващата седмица"))
        assertEquals("2027-01-01" to "2027-01-31", period("следващия месец"))
        assertEquals("2026-12-05" to "2026-12-31", period("този месец"))
        assertEquals("2026-12-01" to "2026-12-31", period("прояви през декември"))
        assertEquals("2026-12-01" to "2026-12-31", period("декемврийски прояви"))
        assertEquals("2026-12-06" to "2026-12-06", period("6 декември"))
        assertEquals("на 6 декември", time("на 6-ти декември")?.period?.label)
        assertEquals("2026-02-01" to "2026-02-28", period("31 февруари")) // няма такъв ден — целият месец
        assertNull(period("история на читалището"))
        assertNull(period("тази книга"))
        assertNull(period(""))
    }

    @Test fun whatIsLeftWithoutTheTime() {
        fun rest(q: String) = YavoraQuestions.withoutTime(q, assertNotNull(time(q)))
        assertEquals("", rest("Какво има в читалището през декември?"))
        assertEquals("концерт", rest("концерт през декември"))
    }

    @Test fun bookFilters() {
        assertEquals(YavoraBookQuery(YavoraBookFilter(YavoraBookKind.CHILDREN), ""), YavoraQuestions.books("детски книги"))
        assertEquals(YavoraBookKind.NEWEST, YavoraQuestions.books("нови книги")?.filter?.kind)
        val vazov = assertNotNull(YavoraQuestions.books("налични книги от Вазов"))
        assertEquals(YavoraBookFilter(YavoraBookKind.ALL, onlyAvailable = true, author = "Вазов"), vazov.filter)
        assertEquals("исторически", YavoraQuestions.books("исторически романи от Вазов")?.rest)
        for (q in listOf("Под игото", "танци за деца", "последни новини", "", "книги")) assertNull(YavoraQuestions.books(q), q)
    }

    @Test fun politenessAndWhen() {
        assertEquals("детски книги", YavoraQuestions.withoutPoliteness("имате ли детски книги"))
        assertEquals("търся", YavoraQuestions.withoutPoliteness("търся"))
        assertEquals("Коледа", YavoraQuestions.whenSubject("Кога е Коледа??"))
        assertNull(YavoraQuestions.whenSubject("къде е Коледа"))
        assertTrue(YavoraQuestions.isAboutThePast("роден Васил Левски") && YavoraQuestions.isAboutThePast("осветена църквата"))
        assertFalse(YavoraQuestions.isAboutThePast("Никулден"))
    }

    @Test fun fuzzyAndLatin() {
        assertEquals(0, YavoraQuestions.editDistance("вазов", "вазов", 2))
        assertEquals(1, YavoraQuestions.editDistance("вазов", "вазовв", 2))
        assertEquals(1, YavoraQuestions.editDistance("игото", "игато", 2))
        assertTrue(YavoraQuestions.editDistance("вазов", "ботев", 1) > 1)
        assertTrue(YavoraQuestions.fuzzyEqual("сцена", "сцене") && !YavoraQuestions.fuzzyEqual("дом", "ром"))
        assertEquals("вазов", YavoraQuestions.fromLatin("vazov"))
        assertEquals("щурец", YavoraQuestions.fromLatin("Shturets"))
        assertNull(YavoraQuestions.fromLatin("вазов"))
    }

    // javora-ai.test.js: „без съгласие и с лични данни не се праща нищо“ и „еднакви правила“
    @Test fun personalData() {
        for (q in listOf(
            "Обадете ми се на 0888 123 456", "пишете на ivan@abv.bg моля", "ЕГН 7501020018 записан ли е", "тел. +359 888 123 456", "066/123456 чий е",
            "BG80BNBG96611020345678", "сметка bg80 bnbg 9661", "сметкаBG80BNBG96611020345678", "0888\u00A0123\u00A0456", "0888-123-456", "00359 888 123456",
        )) assertTrue(YavoraRules.isPersonal(q), q)
        for (q in listOf("какво е станало 1922-1944 г.", "има ли нещо на 06.01.2026", "1922-1944", "кога е 06.01.2026", "", "инв. № 12345")) {
            assertFalse(YavoraRules.isPersonal(q), q)
        }
    }
}
