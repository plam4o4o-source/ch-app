package org.chyavorec.domain.occasion

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Текстовете на честитките (CardTextsData.kt, от tools/generate_greetings.py). */
class CardTextsTest {
    private val all = CardTexts.OCCASIONS.values + CardTexts.NAME_DAYS.values
    private val both = listOf(false, true)

    @Test fun theApprovedCardsAreThere() {
        assertEquals("Весела\nБъдни вечер!", CardTexts.OCCASIONS.getValue("christmas_eve").title(english = false))
        val stefan = CardTexts.NAME_DAYS.getValue("stefanovden")
        assertEquals("Честит Стефановден!", stefan.title(english = false))
        assertEquals("Името Стефан идва от гръцката дума за „венец“. Носете го със здраве и радост!", stefan.wish(english = false))
        assertEquals("w_laurel", stefan.art)
        assertEquals(CardFact.FEAST, stefan.fact)
    }

    @Test fun everyOccasionAndNameDayHasItsText() {
        assertEquals(GreetingCards.IDS - HolidayCalendar.NAMEDAY_ID, CardTexts.OCCASIONS.keys)
        assertEquals(NameDays.all.map { it.id }.toSet(), CardTexts.NAME_DAYS.keys)
        assertEquals(129, CardTexts.NAME_DAYS.size)
        assertEquals(CARD_TEXT_ROWS.size, all.size, "повторен ключ")
    }

    @Test fun nothingIsEmptyOrTooLongForTheCard() {
        for (t in all) for (english in both) {
            val where = "${t.key} ($english)"
            assertTrue(t.title(english).length in 1..40, "$where: заглавие")
            assertTrue(t.wish(english).length in 1..125, "$where: пожелание")
            assertTrue(t.fact(english).length in 1..(if (english) 190 else 170), "$where: факт")
            assertTrue(t.art.matches(Regex("[a-z][a-z0-9_]*")), where)
            for (s in listOf(t.title(english), t.wish(english), t.fact(english))) {
                assertEquals(s.trim(), s, where)
                assertTrue(s.all { it == '\n' || GreetingCards.isAllowed(it) || it == '\u00A0' }, "$where: $s")
            }
            assertTrue('\n' !in t.fact(english), where)
        }
    }

    @Test fun wishesDoNotRepeat() {
        for (english in both) {
            val repeated = all.groupBy { it.wish(english) }.filterValues { it.size > 1 }.values.map { l -> l.map { it.key } }
            assertEquals(emptyList(), repeated)
        }
    }

    @Test fun theNewYearWishIsAVerse() {
        assertEquals(3, CardTexts.OCCASIONS.getValue("new_year").wish(english = false).lines().size)
    }

    @Test fun nameDayIdsAreUniqueAndMergedDaysFindTheirPart() {
        assertEquals(NameDays.all.size, NameDays.all.map { it.id }.toSet().size)
        // 7 юни 2026: Св. Валерия и Неделя на всички светии.
        val day = NameDays.on(LocalDate.of(2026, 6, 7))!!
        assertTrue('+' in day.id)
        assertEquals("valeria", NameDays.partOf(day, "Валерия").id)
        assertEquals("vsichki_svetii", NameDays.partOf(day, "Панайот").id)
        assertEquals(day, NameDays.partOf(day, "Никой"))
        val single = NameDays.on(LocalDate.of(2026, 12, 9))!!
        assertEquals(single, NameDays.partOf(single, "Анна"))
    }
}
