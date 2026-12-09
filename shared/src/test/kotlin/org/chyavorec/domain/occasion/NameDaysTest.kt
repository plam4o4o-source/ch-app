package org.chyavorec.domain.occasion

import org.chyavorec.core.BgLatin
import org.chyavorec.core.OrthodoxEaster
import org.chyavorec.domain.occasion.OccasionOrnament as O
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NameDaysTest {
    private fun on(y: Int, m: Int, d: Int) = NameDays.on(LocalDate.of(y, m, d))
    private fun decor(y: Int, m: Int, d: Int, site: List<SiteOccasion> = emptyList()) = HolidayCalendar.decorFor(LocalDate.of(y, m, d), site)

    @Test fun fixedNameDaysByDate() {
        val anne = on(2026, 12, 9)!!
        assertEquals("aninden", anne.id)
        assertEquals("Анинден", anne.feastBg)
        assertEquals(listOf("Анна", "Ана", "Анелия", "Анета", "Аня", "Яна"), anne.names)
        // Всички имена от календара — главните първи, после останалите.
        assertEquals(listOf("Анна", "Ана", "Анелия", "Анета", "Аня", "Яна", "Анка", "Аница", "Янка", "Янко"), anne.all)
        assertTrue(anne.hasMore)
        assertEquals(listOf("Никола", "Николай", "Николина", "Нина", "Никол"), on(2026, 12, 6)?.names)
        assertEquals("vasilovden", on(2027, 1, 1)?.id)
        assertEquals("trifonovden", on(2026, 2, 1)?.id)
        assertEquals("tatyana", on(2026, 1, 12)?.id)
        // Всяка година на същата дата.
        assertEquals("aninden", on(2031, 12, 9)?.id)
        assertNull(on(2026, 12, 10))
        assertNull(on(2026, 10, 12))
        assertNull(on(2028, 2, 29))
    }

    @Test fun movableNameDaysFollowEaster() {
        // Великден 2026 е на 12 април.
        assertEquals(LocalDate.of(2026, 4, 12), OrthodoxEaster.of(2026))
        assertEquals("todorovden", on(2026, 2, 28)?.id) // събота, Великден − 43
        assertEquals("lazarovden", on(2026, 4, 4)?.id)
        assertEquals("tsvetnitsa", on(2026, 4, 5)?.id)
        assertEquals("velikden", on(2026, 4, 12)?.id)
        assertNull(on(2026, 4, 13))
        assertEquals("zhivopriemen", on(2026, 4, 17)?.id) // Светли петък
        assertEquals("tomina", on(2026, 4, 19)?.id)
        assertEquals("balgarski_svetii", on(2026, 6, 14)?.id)
        // Великден 2027 е на 2 май (а Борисовден — също на 2 май; виж по-долу), Тодоровден — 20 март.
        assertEquals("todorovden", on(2027, 3, 20)?.id)
        assertEquals(java.time.DayOfWeek.SATURDAY, LocalDate.of(2027, 3, 20).dayOfWeek)
        assertEquals("tsvetnitsa", on(2027, 4, 25)?.id)
        assertEquals("spasovden", on(2027, 6, 10)?.id)
        assertEquals("vsichki_svetii", on(2027, 6, 27)?.id)
        assertEquals(setOf(-43, -8, -7, 0, 5, 7, 39, 56, 63), NameDays.MOVABLE.keys)
    }

    @Test fun movableAndFixedOnTheSameDateAreMerged() {
        // 2026: Спасовден (Великден + 39) е на 21 май — Св. св. Константин и Елена.
        val may21 = on(2026, 5, 21)!!
        assertEquals("konstantin_elena+spasovden", may21.id)
        assertEquals("Св. св. Константин и Елена · Спасовден", may21.feastBg)
        assertEquals(
            listOf("Константин", "Костадин", "Елена", "Костадинка", "Елеонора", "Спас", "Спаска", "Спасимир", "Сотир"),
            may21.names,
        )
        assertTrue(may21.all.containsAll(NameDays.FIXED.getValue(java.time.MonthDay.of(5, 21)).all))
        assertTrue(may21.all.containsAll(NameDays.MOVABLE.getValue(39).all))
        assertEquals(may21.all, may21.all.distinct())
        // 2027: Великден на Борисовден; 2026: Неделя на всички светии на Св. Валерия.
        assertEquals("borisovden+velikden", on(2027, 5, 2)?.id)
        assertEquals("valeria+vsichki_svetii", on(2026, 6, 7)?.id)
        // Следващата година — пак поотделно.
        assertEquals("konstantin_elena", on(2027, 5, 21)?.id)
        assertEquals("borisovden", on(2026, 5, 2)?.id)
    }

    @Test fun everyEntryIsComplete() {
        val all = NameDays.all
        assertEquals(129, all.size)
        assertEquals(all.size, all.map { it.id }.toSet().size, "повтарящ се id")
        for (n in all) {
            assertTrue(n.names.isNotEmpty() && n.names.size <= 6, "${n.id}: ${n.names.size} главни имена")
            assertEquals(n.names, n.all.take(n.names.size), n.id)
            assertTrue(n.feastBg.isNotBlank() && n.feastEn.isNotBlank(), n.id)
            assertTrue(n.feastBg.length <= 32, "${n.id}: дълго заглавие „${n.feastBg}“")
            assertEquals(n.all, n.all.distinct(), n.id)
            for (name in n.all) {
                assertTrue(name.all { it.code in 0x410..0x44F || it == 'ѝ' }, "${n.id}: „$name“ не е на кирилица")
                assertTrue(name[0].isUpperCase() && name.drop(1).none { it.isUpperCase() }, name)
            }
            // Текстовете се рисуват на картата — само знаци от шрифтовете.
            for (s in listOf(n.feastBg, n.feastEn) + n.all + n.all(english = true)) {
                assertTrue(s.all(GreetingCards::isAllowed), "${n.id}: „$s“")
            }
            assertTrue(n.feastEn.none { it.code in 0x400..0x4FF }, "${n.id}: английското име е на кирилица")
        }
    }

    @Test fun englishNamesAreTransliterated() {
        val anne = on(2026, 12, 9)!!
        assertEquals(listOf("Anna", "Ana", "Anelia", "Aneta", "Anya", "Yana"), anne.names(english = true))
        assertEquals("Yanko", anne.all(english = true).last())
        assertEquals("St Anne’s Day", anne.feast(english = true))
        assertEquals("Анинден", anne.feast(english = false))
        assertEquals(listOf("Vyara", "Vera", "Nadezhda", "Lyubov"), on(2026, 9, 17)!!.names(english = true))
    }

    @Test fun namesAreJoinedWithAnd() {
        assertEquals("", NameDays.join(emptyList(), "и"))
        assertEquals("Сава", NameDays.join(listOf("Сава"), "и"))
        assertEquals("Сава и Савка", NameDays.join(listOf("Сава", "Савка"), "и"))
        assertEquals("Анна, Ана, Анелия, Анета, Аня и Яна", NameDays.join(on(2026, 12, 9)!!.names, "и"))
        assertEquals("Anna, Ana and Ani", NameDays.join(listOf("Anna", "Ana", "Ani"), "and"))
    }


    @Test fun transliterationFollowsTheStreamlinedSystem() {
        assertEquals("Maria", BgLatin.of("Мария"))
        assertEquals("Iliyana", BgLatin.of("Илияна"))
        assertEquals("Ilia", BgLatin.of("Илия"))
        assertEquals("Zhana", BgLatin.of("Жана"))
        assertEquals("Hristo", BgLatin.of("Христо"))
        assertEquals("Tsvetelina", BgLatin.of("Цветелина"))
        assertEquals("Krastyo", BgLatin.of("Кръстьо"))
        assertEquals("Yordan", BgLatin.of("Йордан"))
        assertEquals("Nikolay", BgLatin.of("Николай"))
        assertEquals("Yulia", BgLatin.of("Юлия"))
        assertEquals("Yavorets", BgLatin.of("Яворец"))
        assertEquals("Shtilyan", BgLatin.of("Щилян"))
        assertEquals("Chavdar", BgLatin.of("Чавдар"))
        assertEquals("Sofia", BgLatin.of("София"))
        assertEquals("Mariyan", BgLatin.of("Мариян"))
        assertEquals("Evangelia", BgLatin.of("Евангелия"))
        assertEquals("Balgarka", BgLatin.of("Българка"))
        // „-ия“ само в края на думата, и пред препинателен знак.
        assertEquals("Maria, Anelia i Ana", BgLatin.of("Мария, Анелия и Ана"))
        // Главни букви: „Zh“ в дума с малки букви, „ZH“ в дума с главни.
        assertEquals("ZHANA", BgLatin.of("ЖАНА"))
        assertEquals("YULIA", BgLatin.of("ЮЛИЯ"))
        assertEquals("SHT", BgLatin.of("Щ").uppercase())
        // Латиница, цифри и знаци остават.
        assertEquals("Anna 2026 – „Ok“", BgLatin.of("Anna 2026 – „Ok“"))
    }

    @Test fun pureNameDayHasItsOwnGreeting() {
        val d = decor(2026, 12, 9)
        assertEquals(HolidayCalendar.NAMEDAY_ID, d.greeting?.id)
        assertEquals(HolidayCalendar.NAMEDAY, d.greeting?.priority)
        assertEquals("aninden", d.nameDay?.id)
        assertEquals(O.FLOWER_WREATH, d.ornament)
        assertFalse(d.quiet)
        assertTrue(GreetingCards.available(d))
        // Имен ден в март: поздравът е за имения ден (мартеничката е само фон).
        assertEquals(HolidayCalendar.NAMEDAY_ID, decor(2026, 3, 9).greeting?.id)
        assertEquals("mladentsi", decor(2026, 3, 9).nameDay?.id)
    }

    @Test fun holidayKeepsItsGreetingAndCarriesTheNames() {
        val nikulden = decor(2026, 12, 6)
        assertEquals("nikulden", nikulden.greeting?.id)
        assertEquals("nikulden", nikulden.nameDay?.id)
        assertEquals(O.FISH, nikulden.ornament)
        assertEquals("vasilovden", decor(2027, 1, 1).nameDay?.id)
        assertEquals("new_year", decor(2027, 1, 1).greeting?.id)
        assertEquals("tsvetnitsa", decor(2026, 4, 5).greeting?.id)
        assertEquals("tsvetnitsa", decor(2026, 4, 5).nameDay?.id)
        assertEquals(O.WILLOW, decor(2026, 4, 5).ornament)
        // Без празничен орнамент — и без венчето на имения ден (то е само за чистия имен ден).
        assertEquals(O.NONE, decor(2026, 10, 26).ornament)
        assertEquals("dimitrovden", decor(2026, 10, 26).nameDay?.id)
        val ascension = decor(2026, 5, 21)
        assertEquals("ascension", ascension.greeting?.id)
        assertEquals("konstantin_elena+spasovden", ascension.nameDay?.id)
        assertEquals("easter", decor(2027, 5, 2).greeting?.id)
        assertEquals("borisovden+velikden", decor(2027, 5, 2).nameDay?.id)
        // Великден 2024 е на 5 май: на Гергьовден (Светли понеделник) поздравът е великденски, с имената.
        assertEquals("easter", decor(2024, 5, 6).greeting?.id)
        assertEquals("gergyovden", decor(2024, 5, 6).nameDay?.id)
        assertTrue(HolidayCalendar.occasionsOn(LocalDate.of(2026, 12, 6)).none { it.id == HolidayCalendar.NAMEDAY_ID })
        // 14 февруари: Трифон Зарезан остава, имената (Валентин…) вървят с него; 1 февруари — Трифоновден като имен ден.
        assertEquals("trifon", decor(2026, 2, 14).greeting?.id)
        assertEquals("valentin", decor(2026, 2, 14).nameDay?.id)
        assertEquals(HolidayCalendar.NAMEDAY_ID, decor(2026, 2, 1).greeting?.id)
        assertEquals("christmas_eve", decor(2026, 12, 24).greeting?.id)
        assertEquals("badni_vecher", decor(2026, 12, 24).nameDay?.id)
    }

    @Test fun quietDaysStayQuiet() {
        // 2051: Разпети петък е на 5 май (Св. Ирина) — тих ден, без имена и без честитка.
        val friday = decor(2051, 5, 5)
        assertTrue(friday.quiet)
        assertEquals("good_friday", friday.greeting?.id)
        assertNull(friday.nameDay)
        assertFalse(GreetingCards.available(friday))
        assertNotNull(on(2051, 5, 5))
        // 2025: Разпети петък на 18 април (Св. мъченик Виктор).
        assertTrue(decor(2025, 4, 18).quiet)
        assertNull(decor(2025, 4, 18).nameDay)
        // Тих празник от сайта в имен ден — също.
        val memorial = SiteOccasion(
            java.time.MonthDay.of(12, 9), java.time.MonthDay.of(12, 9), null,
            Occasion("site_pomen", HolidayCalendar.SITE, OccasionMood.QUIET, custom = CustomGreeting("Помен", "Тих ден", null, null)),
        )
        val quiet = decor(2026, 12, 9, listOf(memorial))
        assertTrue(quiet.quiet)
        assertNull(quiet.nameDay)
        assertTrue(HolidayCalendar.occasionsOn(LocalDate.of(2026, 12, 9), listOf(memorial)).none { it.id == HolidayCalendar.NAMEDAY_ID })
    }

    @Test fun siteOccasionKeepsPriorityAndCarriesTheNames() {
        val sabor = SiteOccasion(
            java.time.MonthDay.of(12, 9), java.time.MonthDay.of(12, 9), null,
            Occasion("site_sabor", HolidayCalendar.SITE, custom = CustomGreeting("Събор", "Заповядайте!", null, null)),
        )
        val d = decor(2026, 12, 9, listOf(sabor))
        assertEquals("site_sabor", d.greeting?.id)
        assertEquals("aninden", d.nameDay?.id)
        assertTrue(GreetingCards.available(d))
    }

    @Test fun priorities() {
        assertTrue(HolidayCalendar.SEASON < HolidayCalendar.NAMEDAY)
        assertTrue(HolidayCalendar.NAMEDAY < HolidayCalendar.FOLK)
        assertTrue(HolidayCalendar.NAMEDAY < HolidayCalendar.SITE)
    }

    /** За всеки ден 2024–2060: имен ден в весел ден → поздравът носи имената и има честитка; тих ден — без имена. */
    @Test fun everyNameDayHasAGreetingAndACard() {
        var d = LocalDate.of(2024, 1, 1)
        var seen = 0
        while (d.year <= 2060) {
            val nameDay = NameDays.on(d)
            val decor = HolidayCalendar.decorFor(d)
            if (nameDay == null) {
                assertNull(decor.nameDay, "$d")
                assertTrue(decor.greeting?.id != HolidayCalendar.NAMEDAY_ID, "$d")
            } else if (decor.quiet) {
                assertNull(decor.nameDay, "$d")
            } else {
                seen++
                assertEquals(nameDay, decor.nameDay, "$d")
                assertTrue(GreetingCards.available(decor), "$d")
            }
            d = d.plusDays(1)
        }
        assertTrue(seen > 37 * 40, "$seen")
    }
}
