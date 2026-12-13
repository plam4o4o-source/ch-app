package org.chyavorec.app.ui.screens.catalog

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.data.catalog.CatalogTitle
import org.chyavorec.domain.model.CatalogBook
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher

/**
 * Списъкът с резултатите в каталога при писане в търсенето: ново състояние със същите книги (всяка
 * буква) не строи редовете наново, а при нова страница се строят само новите книги; отварянето и
 * празните места при връщане от книга минават през подадените функции.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class CatalogResultListTest {
    // Ефектите тръгват веднага (UnconfinedTestDispatcher), както при старото правило.
    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule val compose = createComposeRule(ComposeUiTestConfig(effectContext = UnconfinedTestDispatcher()))

    private fun books(vararg inv: Long) = inv.map { CatalogTitle(CatalogBook(it, "Автор $it", "Заглавие $it")) }

    /** Кои редове са построени с пълна корица (композицията на реда е изпълнена, не прескочена). */
    private val composed = mutableListOf<Long>()
    /** Кои редове са построени първо с празна корица (нови резултати, виж ArrivingRows). */
    private val placeholders = mutableListOf<Long>()

    // Извън setContent — едни и същи функции при всяка рекомпозиция, както редът по подразбиране.
    private val row: @Composable (CatalogTitle, Boolean, () -> Unit, Modifier) -> Unit = { t, filled, onClick, m ->
        if (filled) composed += t.book.inv else placeholders += t.book.inv
        Text(t.book.title, m.clickable(onClick = onClick))
    }
    private val header: @Composable () -> Unit = { Text("резултати") }

    @Test fun sameBooksAreNotComposedAgain() {
        val all = books(1, 2, 3, 4)
        var page by mutableStateOf(all.take(3))
        var letters by mutableStateOf("п")
        val opened = mutableListOf<Long>()
        compose.setContent {
            ChitalishteTheme {
                // Като CatalogScreen: всяка буква сменя състоянието и екранът се прекомпозира.
                Text("Търси: $letters")
                val stage = remember { mutableIntStateOf(RETURN_ALL) }
                val onOpen = remember { { b: CatalogBook -> opened += b.inv; Unit } }
                val standIn = remember { { _: CatalogBook -> null as Int? } }
                CatalogResultList(
                    page = page, canLoadMore = false, listState = rememberLazyListState(), header = header, staggered = 0,
                    returnStage = stage, standIn = standIn, onOpen = onOpen, onLoadMore = {}, row = row,
                )
            }
        }
        compose.waitForIdle()
        assertEquals(listOf(1L, 2L, 3L), composed)

        // Още една буква, същите резултати (дори нов, но равен списък) — редовете не се строят.
        letters = "пр"
        compose.waitForIdle()
        page = all.take(3)
        compose.waitForIdle()
        assertEquals(listOf(1L, 2L, 3L), composed)

        // Нова страница: само новата книга — първо с празна корица, после цяла.
        page = all
        letters = "при"
        compose.waitForIdle()
        assertEquals(listOf(1L, 2L, 3L, 4L), composed)
        assertEquals(listOf(4L), placeholders)

        compose.onNodeWithText("Заглавие 2").performClick()
        assertEquals(listOf(2L), opened)
    }

    @Test fun returnFromBookFirstOnlyItsRow() {
        val stage = mutableIntStateOf(RETURN_FIRST)
        compose.setContent {
            ChitalishteTheme {
                // Отворена е книга 2: другите видими редове са празни места в първия кадър.
                val standIn = remember { { b: CatalogBook -> if (b.inv == 2L) null else 120 } }
                CatalogResultList(
                    page = books(1, 2, 3, 4), canLoadMore = false, listState = rememberLazyListState(), header = header, staggered = 0,
                    returnStage = stage, standIn = standIn, onOpen = {}, onLoadMore = {}, row = row,
                )
            }
        }
        compose.waitForIdle()
        assertEquals(listOf(2L), composed)
        assertEquals(emptyList<Long>(), placeholders)
        // После редовете на четните позиции (1 и 3; 4 е още празно място), после всички — всеки ред веднъж.
        stage.intValue = RETURN_HALF
        compose.waitForIdle()
        assertEquals(setOf(1L, 2L, 3L), composed.toSet())
        assertEquals(3, composed.size)
        stage.intValue = RETURN_ALL
        compose.waitForIdle()
        assertEquals(setOf(1L, 2L, 3L, 4L), composed.toSet())
        assertEquals(4, composed.size)
    }

    @Test fun arrivingRowsGetTheirCoverAfterThePlaceholder() {
        var page by mutableStateOf(books(1, 2))
        val log = mutableListOf<String>()
        val logged: @Composable (CatalogTitle, Boolean, () -> Unit, Modifier) -> Unit = { t, filled, _, m ->
            log += "${t.book.inv}${if (filled) "+" else "-"}"
            Text(t.book.title, m)
        }
        compose.setContent {
            ChitalishteTheme {
                val stage = remember { mutableIntStateOf(RETURN_ALL) }
                val onOpen = remember { { _: CatalogBook -> } }
                val standIn = remember { { _: CatalogBook -> null as Int? } }
                CatalogResultList(
                    page = page, canLoadMore = false, listState = rememberLazyListState(), header = header, staggered = 0,
                    returnStage = stage, standIn = standIn, onOpen = onOpen, onLoadMore = {}, row = logged,
                )
            }
        }
        compose.waitForIdle()
        // Първата страница — веднага с кориците.
        assertEquals(listOf("1+", "2+"), log)

        // Нови резултати: новите редове първо с празна корица, после цели; останалият ред (2) не се строи наново.
        log.clear()
        page = books(2, 3, 4)
        compose.waitForIdle()
        assertEquals(4, log.size)
        assertEquals(setOf("3-", "4-"), log.take(2).toSet())
        assertEquals(setOf("3+", "4+"), log.drop(2).toSet())
    }

    @Test fun arrivingRowsOnlyForANewPageAndOnlyUntilTheNextFrame() {
        val r = ArrivingRows()
        val first = books(1, 2)
        r.show(first)
        // Първата показана страница не закъснява.
        assertEquals(false, r.isArriving(first))
        // Равна страница (нов списък със същите книги) — също не.
        val same = books(1, 2)
        r.show(same)
        assertEquals(false, r.isArriving(same))
        val next = books(3)
        r.show(next)
        assertEquals(true, r.isArriving(next))
        // Отказ за по-стара страница не нулира новата.
        r.settle(first)
        assertEquals(true, r.isArriving(next))
        r.settle(next)
        assertEquals(false, r.isArriving(next))
    }
}
