package org.chyavorec.domain

import org.chyavorec.data.catalog.CatalogSearchEngine
import org.chyavorec.data.catalog.ReadingRecommender
import org.chyavorec.data.catalog.ReadingYear
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.CatalogSnapshot
import org.chyavorec.domain.model.DiaryEntry
import org.chyavorec.domain.model.DiaryIndex
import org.chyavorec.domain.model.HistoryItem
import org.chyavorec.domain.model.ReadingDiary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** „Читателски дневник“: правилата, любимата книга на годината и тежестите на оценките в препоръките. */
class ReadingDiaryTest {
    private val zone = ZoneId.of("Europe/Sofia")

    private fun entry(title: String, rating: Int, readYear: Int? = 2026, ratedAt: Long = 1_000, author: String = "Автор", note: String = "") =
        DiaryEntry(ReadingDiary.bookKey(title, author), title, author, null, rating, note, readYear, ratedAt)

    @Test fun ratingAndNoteAreBounded() {
        assertEquals(0, ReadingDiary.clampRating(-3))
        assertEquals(5, ReadingDiary.clampRating(9))
        assertEquals(3, ReadingDiary.clampRating(3))
        assertEquals("Много хубава книга", ReadingDiary.cleanNote("  Много  хубава\nкнига  "))
        assertEquals(ReadingDiary.MAX_NOTE, ReadingDiary.cleanNote("а".repeat(500)).length)
    }

    @Test fun sameTitleAndAuthorShareAKeyIgnoringPunctuation() {
        assertEquals(ReadingDiary.bookKey("Под игото!", "Вазов, Иван"), ReadingDiary.bookKey("Под игото", "вазов иван"))
        assertFalse(ReadingDiary.bookKey("Под игото", "Вазов") == ReadingDiary.bookKey("Чичовци", "Вазов"))
    }

    @Test fun ratingsSkipDismissedEntries() {
        val r = ReadingDiary.ratings(listOf(entry("А", 5), entry("Б", 0), entry("В", 2)))
        assertEquals(setOf(ReadingDiary.bookKey("А", "Автор"), ReadingDiary.bookKey("В", "Автор")), r.keys)
        assertEquals(5, r[ReadingDiary.bookKey("А", "Автор")])
    }

    @Test fun favouriteOfTheYearIsTheBestLikedOneThenTheLatest() {
        val entries = listOf(
            entry("Три", 3, readYear = 2026),
            entry("Четири", 4, readYear = 2026, ratedAt = 10),
            entry("Пет стара", 5, readYear = 2026, ratedAt = 20),
            entry("Пет нова", 5, readYear = 2026, ratedAt = 30),
            entry("Друга година", 5, readYear = 2025, ratedAt = 40),
            entry("Пропусната", 0, readYear = 2026, ratedAt = 50),
        )
        assertEquals("Пет нова", ReadingDiary.favorite(entries, 2026)?.title)
        assertEquals("Друга година", ReadingDiary.favorite(entries, 2025)?.title)
        assertNull(ReadingDiary.favorite(entries, 2024))
    }

    @Test fun yearSummaryGetsTheFavouriteWithoutTheNote() {
        val summary = ReadingYear.Summary(2026, 3, List(12) { if (it < 3) 1 else 0 }, null, 0, 3, emptyList(), 3, ReadingYear.Archetype.CURIOUS)
        val entries = listOf(entry("Под игото", 5, note = "Лична бележка", author = "Иван Вазов"), entry("Средна", 3))
        val with = ReadingDiary.withFavourite(summary, entries, zone)
        assertEquals(ReadingYear.Favourite("Под игото", "Иван Вазов", 5), with.favourite)
        assertFalse("Лична бележка" in with.toString(), "бележката не стига до историята и картата за споделяне")
        // Без харесана книга (под 4 розетки) — нищо; останалото е същото.
        val none = ReadingDiary.withFavourite(summary, listOf(entry("Средна", 3)), zone)
        assertNull(none.favourite)
        assertEquals(summary, none)
    }

    @Test fun favouriteNeedsAtLeastALikedRating() {
        assertNull(ReadingDiary.favorite(listOf(entry("Средна", 3), entry("Лоша", 1)), 2026))
    }

    @Test fun yearFallsBackToTheRatingDateInSofia() {
        // 31.12.2026 22:30 UTC е вече 2027 в София.
        val ratedAt = Instant.parse("2026-12-31T22:30:00Z").toEpochMilli()
        val e = entry("Без година", 5, readYear = null, ratedAt = ratedAt)
        assertEquals("Без година", ReadingDiary.favorite(listOf(e), 2027, zone)?.title)
        assertNull(ReadingDiary.favorite(listOf(e), 2026, zone))
    }

    @Test fun weightsAreSmallAndDeterministic() {
        assertEquals(1, ReadingDiary.weight(null))
        assertEquals(listOf(-1, 0, 1, 2, 3), (1..5).map { ReadingDiary.weight(it) })
    }

    @Test fun shareTextNeverCarriesTheNoteUnlessIncluded() {
        val without = ReadingDiary.recommendation("Под игото", 5, "Лична бележка", includeNote = false, bg = true)
        assertTrue("Под игото — препоръчва читател на НЧ „Васил Левски – 1922“" in without)
        assertTrue("Оценка: 5 от 5" in without)
        assertFalse("Лична бележка" in without)
        val with = ReadingDiary.recommendation("Под игото", 5, "Лична бележка", includeNote = true, bg = true)
        assertTrue("„Лична бележка“" in with)
        // Включена, но няма бележка — нищо излишно.
        assertFalse("„" in ReadingDiary.recommendation("Книга", 4, "  ", includeNote = true, bg = true).substringAfter("Оценка"))
        val en = ReadingDiary.recommendation("Atlas", 4, "", includeNote = false, bg = false)
        assertTrue("recommended by a reader" in en && "Rating: 4 of 5" in en)
    }

    // Препоръки: харесаното се качва, нехаресаното пада; празните оценки — както досега.
    private val books = listOf(
        CatalogBook(1, "Вазов, Иван", "Под игото", udc = "821.1", available = true),
        CatalogBook(2, "Йовков, Йордан", "Чифликът", udc = "821.2", available = true),
        CatalogBook(3, "Вазов, Иван", "Чичовци", udc = "821.1", available = true),
        CatalogBook(4, "Дейвис, Пол", "Физика", udc = "530.1", available = true),
        CatalogBook(5, "Дейвис, Пол", "Космос", udc = "524.8", available = true),
        CatalogBook(6, "Йовков, Йордан", "Старопланински легенди", udc = "821.2", available = true),
        CatalogBook(7, "Гео, Милев", "Септември", udc = "821.1", available = true),
        CatalogBook(8, "Елин Пелин", "Гераците", udc = "821.2", available = true),
        CatalogBook(9, "Дейвис, Пол", "Часът на звездите", udc = "524.8", available = true),
    )
    private val engine = CatalogSearchEngine(CatalogSnapshot("Б", "Яворец", "2026-09-19", books, emptyList()))

    private fun recs(history: List<HistoryItem>, ratings: Map<String, Int> = emptyMap()) =
        ReadingRecommender.recommend(engine, history, 20, ratings).map { it.inv }

    private val historyBoth = listOf(
        HistoryItem("h1", 1, "Под игото", "Вазов, Иван", "2026-01-10", "2026-02-01"),
        HistoryItem("h2", 4, "Физика", "Дейвис, Пол", "2026-03-10", "2026-04-01"),
    )

    @Test fun withoutRatingsTheOrderIsUnchanged() {
        assertEquals(recs(historyBoth), recs(historyBoth, emptyMap()))
    }

    @Test fun likedAuthorAndSectionGoUpAndDislikedGoDown() {
        val vazov = ReadingDiary.bookKey("Под игото", "Вазов, Иван")
        val physics = ReadingDiary.bookKey("Физика", "Дейвис, Пол")
        // Харесан Вазов, нехаресан Дейвис: книги на Вазов/раздел 821.1 водят, на Дейвис/524 падат под тях.
        val likesVazov = recs(historyBoth, mapOf(vazov to 5, physics to 1))
        assertEquals(3L, likesVazov.first(), "същият автор и раздел като харесаното")
        val i3 = likesVazov.indexOf(3L)
        assertTrue(likesVazov.filter { it in setOf(5L, 9L) }.all { likesVazov.indexOf(it) > i3 }, "нехаресаният автор е след харесания")
        // Обратното: харесан Дейвис, нехаресан Вазов.
        val likesDavis = recs(historyBoth, mapOf(vazov to 1, physics to 5))
        assertTrue(likesDavis.indexOf(5L) < likesDavis.indexOf(3L) || 3L !in likesDavis, "Дейвис води при обратни оценки")
        assertEquals(likesDavis, recs(historyBoth, mapOf(vazov to 1, physics to 5)), "детерминирано")
    }

    @Test fun aSingleDislikedReadGivesNothingToRecommend() {
        val vazov = ReadingDiary.bookKey("Под игото", "Вазов, Иван")
        val history = listOf(HistoryItem("h1", 1, "Под игото", "Вазов, Иван"))
        assertTrue(recs(history).isNotEmpty())
        assertTrue(recs(history, mapOf(vazov to 1)).isEmpty())
    }

    @Test fun ratingsOfOtherBooksChangeNothing() {
        val other = ReadingDiary.bookKey("Нещо друго", "Някой")
        assertEquals(recs(historyBoth), recs(historyBoth, mapOf(other to 1)))
    }

    @Test fun prefilterIgnoresNonPositiveSections() {
        val vazov = ReadingDiary.bookKey("Под игото", "Вазов, Иван")
        val physics = ReadingDiary.bookKey("Физика", "Дейвис, Пол")
        val plain = assertNotNull(ReadingRecommender.prefilter(historyBoth, engine::book))
        assertTrue(plain.udcSections.containsAll(setOf(8, 5)))
        val rated = assertNotNull(ReadingRecommender.prefilter(historyBoth, engine::book, mapOf(vazov to 5, physics to 1)))
        assertEquals(setOf(8), rated.udcSections, "нехаресаният раздел не е кандидат")
    }

    private fun loan(id: String, title: String, back: String?, author: String = "Автор") = HistoryItem(id, null, title, author, "2026-10-01", back)

    @Test fun promptsOneAtATimeOnlyAmongTheLastThreeReturned() {
        val today = LocalDate.parse("2026-11-12")
        val history = listOf(
            loan("a", "Нова А", "2026-11-10"),
            loan("b", "Нова Б", "2026-11-05"),
            loan("c", "Нова В", "2026-11-01"),
            loan("d", "Нова Г", "2026-10-20"),   // четвърта — извън последните три
            loan("old", "Стара", "2026-08-01"),  // над месец
            loan("open", "Още заета", null),
            loan("future", "От бъдещето", "2026-12-01"),
        )
        // Един въпрос наведнъж — за най-скоро върнатата (не три еднакви карти една под друга).
        assertEquals(setOf("a"), ReadingDiary.promptLoanIds(history, emptyList(), today))
        // Питано веднъж („Не сега“ или оценка) — повече не; въпросът минава към следващата.
        val asked = listOf(entry("Нова А", 0, author = "Автор"), entry("Нова Б", 4, author = "Автор"))
        assertEquals(setOf("c"), ReadingDiary.promptLoanIds(history, asked, today))
        // Последните три са отговорени — по-старата „Нова Г“ остава без въпрос.
        val all = asked + entry("Нова В", 5, author = "Автор")
        assertEquals(emptySet(), ReadingDiary.promptLoanIds(history, all, today))
    }

    /** Библиотеката е поправила заглавието: записът е със стария ключ, но за същия инвентарен номер — не се пита пак. */
    @Test fun correctedTitleIsNotAskedAgain() {
        val today = LocalDate.parse("2026-11-12")
        val history = listOf(loan("a", "Под игото. Роман", "2026-11-10").copy(inv = 7), loan("b", "Нова Б", "2026-11-05").copy(inv = 8))
        val asked = listOf(entry("Под игото", 4).copy(inv = 7))
        assertEquals(setOf("b"), ReadingDiary.promptLoanIds(history, asked, today))
        // Без инвентарен номер няма по какво да се познае, че е същата.
        assertEquals(setOf("a"), ReadingDiary.promptLoanIds(history.map { it.copy(inv = null) }, asked, today))
        // Оценката важи за препоръките и под поправеното заглавие; „Не сега“ не е оценка.
        val corrected = ReadingDiary.bookKey("Под игото. Роман", "Автор")
        assertEquals(4, ReadingDiary.ratings(asked, history)[corrected])
        assertEquals(mapOf(asked[0].bookKey to 4), ReadingDiary.ratings(asked))
        assertTrue(ReadingDiary.ratings(listOf(asked[0].copy(rating = 0)), history).isEmpty())
        // Запис и под старото, и под новото заглавие: важи последно пипнатият — в двете посоки.
        val both = listOf(asked[0].copy(ratedAtMillis = 2_000), entry("Под игото. Роман", 2, ratedAt = 1_000).copy(inv = 7))
        assertEquals(4, DiaryIndex(both).of(history[0])?.rating)
        assertEquals(2, DiaryIndex(both.map { it.copy(ratedAtMillis = 3_000 - it.ratedAtMillis) }).of(history[0])?.rating)
        // Друга книга със същия ключ, но друг екземпляр — пак същият запис (екземплярите споделят оценка).
        assertEquals(4, DiaryIndex(asked).of(loan("c", "Под игото", "2026-11-01").copy(inv = 99))?.rating)
    }

    @Test fun oneQuestionPerBookEvenWhenBorrowedTwice() {
        val today = LocalDate.parse("2026-11-12")
        val twice = listOf(loan("x1", "Двойна", "2026-11-10"), loan("x2", "Двойна", "2026-11-02"))
        assertEquals(setOf("x1"), ReadingDiary.promptLoanIds(twice, emptyList(), today))
    }
}
