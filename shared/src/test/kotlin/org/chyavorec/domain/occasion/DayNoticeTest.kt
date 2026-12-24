package org.chyavorec.domain.occasion

import java.time.LocalDate
import java.time.MonthDay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Сутрешното известие за празници и имени дни: какво се пада на всеки ден и какво казва. */
class DayNoticeTest {
    private fun day(s: String) = LocalDate.parse(s)
    private fun on(s: String, site: List<SiteOccasion> = emptyList(), prefs: DayNoticePrefs = DayNoticePrefs()) = DayNotices.on(day(s), site, prefs)
    private fun title(n: DayNotice?, en: Boolean = false) = DayNoticeTexts.title(assertNotNull(n), en)
    private fun text(n: DayNotice?, en: Boolean = false) = DayNoticeTexts.text(assertNotNull(n), en)

    private val invites = listOf("честитка", "картичка", "card")
    private val fiveYears = generateSequence(day("2026-01-01")) { it.plusDays(1) }.takeWhile { it.year <= 2030 }.toList()

    @Test fun everyDayOfFiveYears() {
        assertEquals(1826, fiveYears.size)
        for (date in fiveYears) {
            val occasions = HolidayCalendar.occasionsOn(date).filter { it.greeting }
            val notice = DayNotices.on(date)
            // Известие има точно когато има празник, сезон, ден на книгата или имен ден.
            assertEquals(occasions.isNotEmpty(), notice != null, "$date")
            if (notice == null) {
                assertNull(NameDays.on(date), "$date")
                continue
            }
            // Поводът е този на поздрава от „Начало“ — и на честитката.
            assertEquals(HolidayCalendar.decorFor(date).greeting?.id, notice.lead.id, "$date")
            for (en in listOf(false, true)) {
                val all = listOf(DayNoticeTexts.title(notice, en), DayNoticeTexts.text(notice, en), DayNoticeTexts.heading(notice, en))
                all.forEach { t ->
                    assertTrue(t.isNotBlank(), "$date: празен текст ($en)")
                    assertFalse("  " in t || "null" in t || ".." in t || " ." in t, "$date: $t")
                    assertEquals(t.trim(), t)
                }
                if (en) all.forEach { t -> assertFalse(t.any { it in 'А'..'я' }, "$date: кирилица в „$t“") }
                assertTrue(all[0].length <= 90, "$date: дълго заглавие „${all[0]}“")
                // Листът се чете и на следващия ден — без „днес“ и „утре“.
                listOf(all[2], DayNoticeTexts.line(notice, en)).forEach { t ->
                    assertFalse(Regex("днес|утре|today|tomorrow", RegexOption.IGNORE_CASE).containsMatchIn(t), "$date: $t")
                }
                assertEquals(notice.canSend, invites.any { it in all[1] }, "$date: ${all[1]}")
            }
            assertEquals(!notice.quiet, notice.canSend, "$date")
            assertEquals(notice.quiet, date.let { MonthDay.from(it) == MonthDay.of(2, 19) || MonthDay.from(it) == MonthDay.of(6, 2) || notice.lead.id == "good_friday" }, "$date")
            if (notice.quiet) assertNull(notice.nameDay, "$date") else assertEquals(NameDays.on(date), notice.nameDay, "$date")
            notice.nameDay?.names?.forEach { assertTrue(it in DayNoticeTexts.text(notice, false), "$date: липсва $it") }
        }
    }

    @Test fun everyOccasionInTheCalendarHasATextAndACard() {
        val seen = fiveYears.flatMap { d -> HolidayCalendar.occasionsOn(d).filter { it.greeting }.map { it.id } }.toSet() - HolidayCalendar.NAMEDAY_ID
        assertEquals(seen + setOf("christmas_2", "easter_2"), DayNoticeTexts.ids)
        assertEquals(seen - setOf("levski_memorial", "botev", "good_friday"), GreetingCards.IDS - HolidayCalendar.NAMEDAY_ID)
    }

    @Test fun approvedTexts() {
        val onlyHolidays = DayNoticePrefs(nameDays = false)
        assertEquals("Днес е Рождество Христово", title(on("2026-12-25")))
        assertEquals("Честита Коледа! Изпрати на близките си честитка от Яворец.", text(on("2026-12-25", prefs = onlyHolidays)))
        assertEquals(
            "Честита Коледа! Изпрати на близките си честитка от Яворец. Имен ден имат Христо, Христина, Емил, Младен, Радослав, Радослава и други.",
            text(on("2026-12-25")),
        )
        assertEquals("Днес е Стефановден", title(on("2026-12-27")))
        assertEquals("Имен ден имат Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав и други. Честити им с картичка.", text(on("2026-12-27")))
        assertEquals("Today is St Stephen’s Day", title(on("2026-12-27"), en = true))
    }

    @Test fun specialDays() {
        assertEquals("Днес е вторият ден на Коледа", title(on("2026-12-26")))
        assertEquals("Днес е Нова година", title(on("2027-01-01")))
        assertTrue("Васил" in text(on("2027-01-01")))
        assertEquals("Днес е Великден", title(on("2026-04-12")))
        assertEquals("Днес е вторият ден на Великден", title(on("2026-04-13")))
        // Третият ден вече не е празник — само имен ден на Мартин.
        assertTrue(on("2026-04-14")!!.isNameDay)
        assertEquals(OccasionOrnament.SURVACHKA, on("2027-01-01")!!.ornament)
        assertEquals("Днес е рожденият ден на читалището", title(on("2026-12-17")))
        assertTrue("навършва 104 години" in text(on("2026-12-17")))
        assertTrue("turns 104" in text(on("2026-12-17"), en = true))
        // Сезонът отстъпва на имения ден, но се споменава.
        val winter = fiveYears.first { d -> HolidayCalendar.occasionsOn(d).any { it.id == "winter" } }
        assertTrue(on("$winter")!!.isNameDay)
        assertTrue(text(on("$winter")).endsWith("Днес е и зимното слънцестоене."), text(on("$winter")))
        assertEquals("Днес е зимното слънцестоене", title(on("$winter", prefs = DayNoticePrefs(nameDays = false))))
    }

    @Test fun periodsWithoutAGreetingAreNotANotice() {
        assertNull(on("2026-03-02")) // мартеничка
        assertNull(on("2026-10-20")) // листа
        assertNull(on("2026-12-28")) // сняг
    }

    @Test fun quietDaysAreCalmAndNameless() {
        for (s in listOf("2027-02-19", "2027-06-02", "2027-04-30")) {
            val n = assertNotNull(on(s), s)
            assertTrue(n.quiet && !n.canSend && n.nameDay == null && n.also.isEmpty(), s)
        }
        assertEquals("Днес почитаме паметта на Васил Левски", title(on("2027-02-19")))
        assertEquals("В памет на Васил Левски", DayNoticeTexts.heading(on("2027-02-19")!!, false))
        // Разпети петък 2029 е и ден на св. Методий (Страхил) — остава тих, и при изключени празници.
        assertEquals("good_friday", on("2029-04-06")?.lead?.id)
        assertNull(on("2029-04-06", prefs = DayNoticePrefs(holidays = false)))
    }

    @Test fun switchesFilterTheDay() {
        assertNull(on("2026-12-25", prefs = DayNoticePrefs(holidays = false, nameDays = false)))
        val nameOnly = on("2026-12-06", prefs = DayNoticePrefs(holidays = false))
        assertEquals("Днес е Никулден", title(nameOnly))
        assertTrue(nameOnly!!.isNameDay && text(nameOnly).startsWith("Имен ден имат Никола"))
        assertNull(on("2026-12-27", prefs = DayNoticePrefs(nameDays = false)))
        assertNull(on("2027-03-03", prefs = DayNoticePrefs(holidays = false)))
    }

    @Test fun onlyMyPeopleLimitsNameDaysNotHolidays() {
        val prefs = DayNoticePrefs(onlyMine = true, people = listOf("Стефан", "Ivan", "Станислав"))
        val stefan = assertNotNull(on("2026-12-27", prefs = prefs))
        assertEquals(listOf("Стефан", "Станислав"), stefan.mine)
        assertTrue(stefan.personal)
        assertEquals("Имен ден имат Стефан и Станислав от твоя списък. Честити им с картичка.", text(stefan))
        assertEquals("Днес има имен ден", DayNoticeTexts.lockScreenTitle(stefan, false))
        // На латиница — също точно съвпадение.
        val ivan = assertNotNull(on("2027-01-07", prefs = prefs))
        assertEquals("Имен ден има Ivan от твоя списък. Изпрати честитка от Яворец.", text(ivan))
        // Никой от списъка — имен ден няма, но празникът остава (и без имена).
        assertNull(on("2026-12-09", prefs = prefs))
        val nikulden = assertNotNull(on("2026-12-06", prefs = prefs))
        assertNull(nikulden.nameDay)
        assertFalse(nikulden.personal)
        assertFalse("Имен ден" in text(nikulden))
        // Празен списък — никакви имени дни.
        assertNull(on("2026-12-27", prefs = DayNoticePrefs(onlyMine = true)))
        // Празник с име от списъка: на заключен екран — само празникът.
        val both = on("2026-12-06", prefs = DayNoticePrefs(onlyMine = true, people = listOf("Никола")))!!
        assertTrue(both.personal && text(both).endsWith("Имен ден има Никола от твоя списък."))
        assertEquals("Днес е Никулден", DayNoticeTexts.lockScreenTitle(both, false))
    }

    private fun site(id: String, from: MonthDay, to: MonthDay = from, quiet: Boolean = false) = SiteOccasion(
        from, to, null,
        Occasion(
            "site_$id", if (quiet) HolidayCalendar.MEMORIAL - 1 else HolidayCalendar.SITE,
            mood = if (quiet) OccasionMood.QUIET else OccasionMood.FESTIVE,
            custom = CustomGreeting("Празник на Яворец", "Заповядай на мегдана.", "Yavorets Day", null),
        ),
    )

    @Test fun siteOccasions() {
        val fair = listOf(site("fair", MonthDay.of(10, 12), MonthDay.of(10, 15)))
        val n = on("2026-10-12", fair)
        assertEquals("Празник на Яворец", title(n))
        assertEquals("Заповядай на мегдана. Изпрати на близките си честитка от Яворец.", text(n))
        assertEquals("Yavorets Day", title(n, en = true))
        assertEquals("Send your loved ones a greeting card from Yavorets.", text(n, en = true))
        // Само в първия ден; през останалите имените дни си остават (14 октомври — Петковден).
        assertNull(on("2026-10-13", fair))
        assertEquals("petkovden", on("2026-10-14", fair)?.nameDay?.id)
        assertTrue(on("2026-10-14", fair)!!.isNameDay)
        // На официален празник: водещ е той, местният се споменава.
        assertTrue(text(on("2027-03-03", listOf(site("m3", MonthDay.of(3, 3))))).endsWith("Днес е и Празник на Яворец."))
        // Тих период (траур): известие само в първия ден, после — тишина, без имени дни.
        val mourning = listOf(site("m", MonthDay.of(10, 13), MonthDay.of(10, 15), quiet = true))
        assertTrue(on("2026-10-13", mourning)!!.quiet)
        assertEquals("Заповядай на мегдана.", text(on("2026-10-13", mourning)))
        assertNull(on("2026-10-14", mourning))
        assertEquals("petkovden", on("2026-10-14")?.nameDay?.id)
        // Период през Нова година започва само веднъж.
        val winter = listOf(site("w", MonthDay.of(12, 30), MonthDay.of(1, 3)))
        assertNotNull(on("2026-12-30", winter))
        assertEquals("new_year", on("2027-01-01", winter)?.lead?.id)
        assertTrue(on("2027-01-01", winter)!!.also.isEmpty())
    }

    @Test fun feastPhrases() {
        fun bg(s: String) = title(on(s))
        assertEquals("Днес е денят на св. Силвестър", bg("2027-01-02"))
        assertEquals("Днес е денят на св. св. Кирил и Методий", bg("2026-05-11"))
        assertEquals("Днес е денят на Вяра, Надежда и Любов", bg("2026-09-17"))
        assertEquals("Днес е празникът „Поясът на Богородица“", bg("2026-08-31"))
        assertEquals("Today is the feast of the Virgin’s Belt", title(on("2026-08-31"), en = true))
        assertEquals("Today is the Synaxis of the Seventy Apostles", title(on("2027-01-04"), en = true))
        assertEquals("Today is the feast of Sts Faith, Hope and Love", title(on("2026-09-17"), en = true))
    }

    /** Списъкът за преглед: всички поводи и имени дни (само с променливата NOTICE_LIST=файл). */
    @Test fun printList() {
        val out = System.getenv("NOTICE_LIST") ?: return
        java.io.File(out).printWriter().use { w ->
            for (d in fiveYears.take(730)) {
                val n = DayNotices.on(d) ?: continue
                for (en in listOf(false, true)) w.println("$d|${if (en) "en" else "bg"}|${n.lead.id}|${DayNoticeTexts.title(n, en)}|${DayNoticeTexts.text(n, en)}")
            }
        }
    }
}
