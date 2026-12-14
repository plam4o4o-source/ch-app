package org.chyavorec.app.ui.screens.catalog

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.chyavorec.domain.model.CatalogBook
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Страницата на книгата: едно главно действие според състоянието (и всичко останало е достъпно
 * под него), редовете на свитата таблица и колко клетки на ред има лентата с фактите.
 */
class BookPageLogicTest {

    @Test fun guestOrNoHoldsOnShelfWantsToReadOnly() {
        val p = bookActionPlan(canHold = false, held = false, onShelf = true, othersOnShelf = 0)
        assertEquals(BookPrimaryAction.WANT_TO_READ, p.primary)
        assertFalse(p.wantSecondary)
        assertFalse(p.askAndNotify)
        assertFalse(p.notifyWhileOn)
    }

    @Test fun notOnShelfAndNoOtherCopyAsksAndNotifies() {
        // Гост или без заявки; и със заявки — заявка за книга, която не е на рафта, няма.
        for (canHold in listOf(false, true)) {
            val p = bookActionPlan(canHold = canHold, held = false, onShelf = false, othersOnShelf = 0)
            assertEquals(BookPrimaryAction.WANT_TO_READ, p.primary)
            assertTrue(p.askAndNotify)
            assertFalse(p.notifyWhileOn)
        }
    }

    @Test fun anotherCopyOnShelfKeepsOnlyAnActiveNotification() {
        val p = bookActionPlan(canHold = false, held = false, onShelf = false, othersOnShelf = 2)
        assertEquals(BookPrimaryAction.WANT_TO_READ, p.primary)
        assertFalse(p.askAndNotify)
        assertTrue(p.notifyWhileOn)
    }

    @Test fun holdIsPrimaryAndWantToReadStaysBelow() {
        val p = bookActionPlan(canHold = true, held = false, onShelf = true, othersOnShelf = 0)
        assertEquals(BookPrimaryAction.HOLD, p.primary)
        assertTrue(p.wantSecondary)
        assertFalse(p.askAndNotify)
    }

    @Test fun heldBookShowsHeldWhateverTheShelfSays() {
        val onShelf = bookActionPlan(canHold = true, held = true, onShelf = true, othersOnShelf = 0)
        assertEquals(BookPrimaryAction.HELD, onShelf.primary)
        assertTrue(onShelf.wantSecondary)
        // Заявена и вече не е на рафта — „Попитай“ и „Кажи ми“ остават.
        val gone = bookActionPlan(canHold = true, held = true, onShelf = false, othersOnShelf = 0)
        assertEquals(BookPrimaryAction.HELD, gone.primary)
        assertTrue(gone.wantSecondary)
        assertTrue(gone.askAndNotify)
    }

    @Test fun heldIsIgnoredWhenTheServerNoLongerTakesHolds() {
        val p = bookActionPlan(canHold = false, held = true, onShelf = true, othersOnShelf = 0)
        assertEquals(BookPrimaryAction.WANT_TO_READ, p.primary)
        assertFalse(p.wantSecondary)
    }

    private val full = CatalogBook(
        inv = 136, author = "Симеон Колев", title = "Белият детството", city = "Плевен", publisher = "Сиела",
        year = "2010", docType = "книга", language = "български", udc = "3", callNumber = "3-К23",
        department = "за деца", keywords = "философия, биография",
    )

    @Test fun factStripHasYearCallNumberSectionAndLanguage() {
        assertEquals(listOf(BookField.YEAR, BookField.CALL_NUMBER, BookField.GENRE, BookField.LANGUAGE), bookFactFields(full))
        // Празните клетки не се рисуват.
        assertEquals(listOf(BookField.YEAR), bookFactFields(CatalogBook(1, "", "Без данни", year = "1972")))
        assertEquals(emptyList(), bookFactFields(CatalogBook(1, "", "Нищо")))
    }

    @Test fun summaryShowsThreeMostUsefulRowsOutsideTheStrip() {
        // ISBN го няма (InvLib не го публикува) — следващият е видът.
        assertEquals(setOf(BookField.PUBLISHER, BookField.KEYWORDS, BookField.DOC_TYPE), bookSummaryFields(full))
        assertEquals(
            setOf(BookField.PUBLISHER, BookField.ISBN, BookField.KEYWORDS),
            bookSummaryFields(full.copy(isbn = "9789546551135")),
        )
        // Почти празен запис — поне инвентарният номер.
        assertEquals(setOf(BookField.INVENTORY), bookSummaryFields(CatalogBook(7, "", "Само заглавие")))
        // Нищо от лентата и отделът (в заглавката) не е в свитата таблица.
        assertTrue(bookSummaryFields(full).none { it in BookFactFields || it == BookField.DEPARTMENT })
    }

    @Test fun factColumnsFallBackToTwoByTwoThenOne() {
        val need = List(4) { 80.dp }
        fun inner(width: Dp) = { columns: Int -> width / columns }
        assertEquals(4, factColumns(4, { need }, inner(371.dp)))
        assertEquals(2, factColumns(4, { need }, inner(280.dp)))
        assertEquals(1, factColumns(4, { need }, inner(150.dp)))
        // Една широка клетка решава за всички.
        assertEquals(2, factColumns(4, { listOf(80.dp, 120.dp, 80.dp, 80.dp) }, inner(371.dp)))
        assertEquals(3, factColumns(3, { List(3) { 90.dp } }, inner(300.dp)))
        assertEquals(1, factColumns(1, { listOf(90.dp) }, inner(50.dp)))
        // Съкратеният език в тясната клетка задържа четирите колони („бълг.“ вместо 2 × 2).
        assertEquals(4, factColumns(4, { c -> if (c == 4) List(4) { 60.dp } else listOf(60.dp, 60.dp, 60.dp, 90.dp) }, inner(300.dp)))
    }

    /** Ширината на клетката — по цели пиксели, както я реже редът (1080 px, 420 dpi: 411 dp, полета 20 dp). */
    @Test fun factCellInnerIsTheNarrowestCellMinusPadding() {
        // 1080 − 2 × 52,5 px полета ≈ 974 px; клетка 243 px, отстъпи 16 px от двете страни.
        assertEquals(211, factCellInnerPx(974, 4, 16))
        assertEquals(455, factCellInnerPx(974, 2, 16))
    }

    @Test fun languageAbbreviationKeepsTheConsonantStem() {
        assertEquals("бълг.", abbreviateLanguage("български"))
        assertEquals("англ.", abbreviateLanguage("английски"))
        assertEquals("исп.", abbreviateLanguage("испански"))
        assertEquals("итал.", abbreviateLanguage("италиански"))
        assertEquals("Bulg.", abbreviateLanguage("Bulgarian"))
        // Кратко или от няколко думи — без съкращение.
        assertNull(abbreviateLanguage("руски"))
        assertNull(abbreviateLanguage("на два езика"))
    }

    @Test fun connectedSlotsRoundOnlyTheOuterCorners() {
        assertEquals(ConnectedSlot(start = true, end = false, top = true, bottom = true), ConnectedSlot.of(0, 2, horizontal = true))
        assertEquals(ConnectedSlot(start = false, end = true, top = true, bottom = true), ConnectedSlot.of(1, 2, horizontal = true))
        assertEquals(ConnectedSlot(start = true, end = true, top = true, bottom = false), ConnectedSlot.of(0, 2, horizontal = false))
        assertEquals(ConnectedSlot(start = true, end = true, top = false, bottom = true), ConnectedSlot.of(1, 2, horizontal = false))
        assertEquals(ConnectedSlot.Alone, ConnectedSlot.of(0, 1, horizontal = true))
    }

    @Test fun factScaleKeepsOneLineThenWrapsByWords() {
        // Събира се — без смаляване.
        assertEquals(1f, factScale(full = 70.dp, word = 70.dp, inner = 80.dp))
        // „ЦБ/840/Д 51“: смалена, но на един ред.
        assertEquals(0.8f, factScale(full = 100.dp, word = 80.dp, inner = 80.dp), 0.001f)
        // Не се събира и смалена — по думи, в пълен размер.
        assertEquals(1f, factScale(full = 200.dp, word = 70.dp, inner = 80.dp))
        // И думата не се събира — смалява се, но не под долната граница.
        assertEquals(VALUE_MIN_SCALE, factScale(full = 200.dp, word = 200.dp, inner = 80.dp))
        assertEquals(0.8f, factScale(full = 200.dp, word = 100.dp, inner = 80.dp), 0.001f)
    }
}
