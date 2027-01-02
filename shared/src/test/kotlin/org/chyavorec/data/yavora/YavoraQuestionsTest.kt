package org.chyavorec.data.yavora

import java.time.LocalDate
import kotlin.random.Random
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

    /** Същите данни, изписани другояче (номерата са измислени): общите правила със сървъра ги пропускат. */
    @Test fun personalDataInUnusualWriting() {
        for (q in listOf(
            "(0888) 123 456", "0888 / 123 456", "0888 - 123 - 456", "0888 – 123 – 456", "0888–123–456", "359888123456", "359 888 123 456",
            "0 888 123 456", "0-888-123-456", "888 123 456", "(066) 123 456", "(02) 123 45 67", "(06712) 23 45", "0888,123,456", "0888_123_456",
            "\uFF10\uFF18\uFF18\uFF18\uFF11\uFF12\uFF13\uFF14\uFF15\uFF16", "обади се на (0888) 123 - 456 след 18:00",
            "750102 0018", "750102-0018", "75 01 02 00 18", "ЕГН 75 0102 0018",
            "ivan @ abv.bg", "ivan@ abv.bg", "ivan (at) abv.bg", "BG 80 BNBG 9661",
            "4111 1111 1111 1111", "4111-1111-1111-1111", "4111111111111111",
        )) assertTrue(YavoraRules.isPersonal(q), q)
    }

    /** Една от групите на номера прилича на година (18xx, 19xx, 20xx) — номерът пак е номер. */
    @Test fun personalNumbersWithAGroupLikeAYear() {
        for (q in listOf(
            "4111 1111 1111 1905", "4111-1922-1111-1110", "картата ми е 5555 4444 3333 2002, кога да дойда?", "5200 1844 1111 1114",
            "750102 1924", "750102-1924", "ЕГН 75 01 02 1842", "75 0102 2010",
            "(02) 983 1944", "02/983-1922", "(066) 80 2012", "0888 12 1944", "088 812 1944", "+359 88 812 2026",
            "75.01.02.0018", "75-01-02-1924", "75 - 01 - 02 - 1924",
        )) assertTrue(YavoraRules.isPersonal(q), q)
        // Много случайни номера с вярна контролна цифра, на обичайните групи.
        val random = Random(48)
        repeat(4_000) {
            val card = card(random)
            val egn = egn(random)
            val phone = "08" + random.nextInt(7, 10) + "%07d".format(random.nextInt(10_000_000))
            for (q in listOf(
                card, card.chunked(4).joinToString(" "), card.chunked(4).joinToString("-"),
                egn, egn.take(6) + " " + egn.drop(6), egn.take(6).chunked(2).joinToString(" ") + " " + egn.drop(6),
                egn.take(6).chunked(2).joinToString(".") + "." + egn.drop(6), egn.take(6).chunked(2).joinToString("-") + "-" + egn.drop(6),
                phone, phone.take(4) + " " + phone.drop(4).take(2) + " " + phone.drop(6), phone.take(3) + " " + phone.drop(3).take(3) + " " + phone.drop(6),
            )) assertTrue(YavoraRules.isPersonal(q), q)
        }
    }

    private fun card(random: Random): String {
        val start = "4" + List(14) { random.nextInt(10) }.joinToString("")
        return start + (0..9).first { last ->
            (start + last).reversed().withIndex().sumOf { (i, c) -> (c - '0').let { if (i % 2 == 0) it else if (it > 4) it * 2 - 9 else it * 2 } } % 10 == 0
        }
    }

    private fun egn(random: Random): String {
        val born = LocalDate.of(1920, 1, 1).plusDays(random.nextLong(38_000))
        val start = "%02d%02d%02d%03d".format(born.year % 100, born.monthValue + if (born.year >= 2000) 40 else 0, born.dayOfMonth, random.nextInt(1_000))
        return start + listOf(2, 4, 8, 5, 10, 9, 7, 3, 6).withIndex().sumOf { (i, w) -> (start[i] - '0') * w } % 11 % 10
    }

    /**
     * Всеки ден от две години, изписан по обичайните начини, с час или без. Само добавеното на телефона: общите със
     * сървъра правила ([YavoraRules]) вземат „06.01.2027 18:00“ за телефон и така е и на сайта.
     */
    @Test fun datesAreNotNumbers() {
        for (n in 0L until 730) {
            val d = LocalDate.of(2026, 1, 1).plusDays(n)
            val (day, month) = "%02d".format(d.dayOfMonth) to "%02d".format(d.monthValue)
            val from = "%02d".format(maxOf(1, d.dayOfMonth - 3))
            for (q in listOf(
                "$day.$month.${d.year} 17:30", "$day.$month.${d.year}, ${8 + n % 13} ч.", "17.30-19.00 $day.$month.${d.year}", "$from–$day.$month.${d.year}",
                "$from-$day.$month.${d.year} 10", "$day.$month. - $day.$month.${d.year}", "$day $month ${d.year}", "$day $month ${d.year}, ${8 + n % 13} ч.",
                "$d 18:30", "$d 18", "$day/$month/${d.year}", "$month.${d.year}", "${1900 + n % 120}, ${1900 + n % 97}, ${d.year}",
                "$day.$month.${d.year % 100} 17-18 ч.", "$day $month ${d.year} - $from $month ${d.year}", "9.00-12.00, 13.00-17.30",
            )) assertFalse(YavoraPersonalData.isIn(q), q)
        }
    }

    /** Месец или брой с две години е толкова дълъг, колкото телефон („05.1989 – 1990“), а ISBN с година — колкото карта. */
    @Test fun issuesPeriodsAndIsbnWithAYearAreNotNumbers() {
        for (q in listOf(
            "вестник от 05.1989 – 1990", "сп. „Пламък“, бр. 02, 1950, 1951", "том 03, 1922, 1944", "бр. 07 (1950, 1951)",
            "хорът от 09.1944 до 2026 и от 05.1950 – 1951 г.", "„Под игото“, ISBN 978-954-528-011-5 (2008)",
        )) assertFalse(YavoraRules.isPersonal(q), q)
        for (month in 1..12) for (year in 1_878..2_027) {
            val m = "%02d".format(month)
            for (q in listOf("$m.$year – ${year + 1}", "$m/$year-${year + 1}", "бр. $m, $year, ${year + 2}", "$m $year, $year")) {
                assertFalse(YavoraPersonalData.isIn(q), q)
            }
        }
        val random = Random(978)
        repeat(4_000) {
            val start = (if (it % 2 == 0) "978954" else "979888") + List(6) { random.nextInt(10) }.joinToString("")
            val isbn = start + (10 - start.withIndex().sumOf { (i, c) -> (c - '0') * (if (i % 2 == 0) 1 else 3) } % 10) % 10
            val year = random.nextInt(1_950, 2_028)
            for (q in listOf("$isbn, $year", "ISBN ${isbn.take(3)}-${isbn.drop(3).take(3)}-${isbn.drop(6).take(2)}-${isbn.drop(8).take(4)}-${isbn.takeLast(1)} ($year)")) {
                assertFalse(YavoraPersonalData.isIn(q), q)
            }
        }
        // Номер, пред който стои само кодът на селището, пак е номер.
        for (q in listOf("02 981 1950", "(02) 9811 950", "05 2 600 1950", "0888 1950 11")) assertTrue(YavoraPersonalData.isIn(q), q)
    }

    /** Дати, часове, години, инвентарни номера и ISBN не са лични данни. */
    @Test fun ordinaryNumbersAreNotPersonal() {
        for (q in listOf(
            "от 01.06.2026 до 15.09.2026", "Какво има на 06.01.2027 в 18:00?", "на 24.12.2026 г. 17.30 ч.", "2026-12-24 18:30", "24/12/2026",
            "инв. № 12 345 и 12 346", "ISBN 978-954-09-1234-5", "ISBN 954-09-1234-5", "1922, 1944, 1989 и 2026 г.", "книги от 1900 до 1950, 1960-1970",
            "от 9.00 до 12.00 и от 13.00 до 17.00", "100 години, 105 г. от рождението 1922–2003", "клас 5-7, 8-12 години", "пощенски код 5334", "пл. 9-ти септември 3",
        )) assertFalse(YavoraRules.isPersonal(q), q)
    }
}
