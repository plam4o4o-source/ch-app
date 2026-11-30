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
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.domain.model.CatalogBook
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

/**
 * Списъкът с резултатите в каталога при писане в търсенето: ново състояние със същите книги (всяка
 * буква) не строи редовете наново, а при нова страница се строят само новите книги; отварянето и
 * празните места при връщане от книга минават през подадените функции.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class CatalogResultListTest {
    @get:Rule val compose = createComposeRule()

    private fun books(vararg inv: Long) = inv.map { CatalogBook(it, "Автор $it", "Заглавие $it") }

    /** Кои редове са построени (композицията на реда е изпълнена, не прескочена). */
    private val composed = mutableListOf<Long>()

    // Извън setContent — едни и същи функции при всяка рекомпозиция, както редът по подразбиране.
    private val row: @Composable (CatalogBook, () -> Unit, Modifier) -> Unit = { b, onClick, m ->
        composed += b.inv
        Text(b.title, m.clickable(onClick = onClick))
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

        // Нова страница: само новата книга.
        page = all
        letters = "при"
        compose.waitForIdle()
        assertEquals(listOf(1L, 2L, 3L, 4L), composed)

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
}
