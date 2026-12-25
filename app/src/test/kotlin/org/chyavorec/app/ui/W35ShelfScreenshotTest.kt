package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.screens.my.NowReadingShelfContent
import org.chyavorec.app.ui.screens.my.OneYearAgoContent
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.domain.model.HistoryItem
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.NowReading
import org.chyavorec.domain.model.OneYearAgo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Вълна 35 „shelf“: рафтът „Сега чета“ (въртележка от корици с лентичка и пръстен на срока, вълна 42) и картичката
 * „Преди година четеше…“ — самостоятелно (в „Моето“ ги нарежда интеграцията), в „Яворец“ светла
 * и тъмна и „Нощ“ (`w35-shelf-*`). Примерни данни; за визуален преглед (клонът „screenshots“) —
 * не сравнява пиксели.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h2000dp-xhdpi")
class W35ShelfScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private val today = LocalDate.of(2026, 12, 19)

    private data class Look(val label: String, val mode: ThemeMode, val palette: ThemePalette)

    private val looks = listOf(
        Look("Яворец · светла", ThemeMode.LIGHT, ThemePalette.YAVORETS),
        Look("Яворец · тъмна", ThemeMode.DARK, ThemePalette.YAVORETS),
        Look("Нощ · тъмна", ThemeMode.DARK, ThemePalette.NIGHT),
    )

    private fun loan(id: String, title: String, author: String, borrowed: String?, due: String?) =
        Loan(id, id.toLong(), title, author, borrowedOn = borrowed, dueOn = due)

    private val many = listOf(
        loan("1", "Под игото", "Иван Вазов", "2026-11-10", "2026-12-10"),
        loan("2", "Тютюн", "Димитър Димов", "2026-11-19", "2026-12-19"),
        loan("3", "Железният светилник", "Димитър Талев", "2026-11-22", "2026-12-22"),
        loan("4", "Време разделно", "Антон Дончев", "2026-12-11", "2027-01-10"),
        loan("5", "Бай Ганьо", "Алеко Константинов", null, null),
    )

    private val one = listOf(loan("6", "Пипи Дългото чорапче", "Астрид Линдгрен", "2026-12-12", "2027-01-11"))
    private val overdue = listOf(
        loan("7", "Малкият принц", "Антоан дьо Сент-Екзюпери", "2026-10-20", "2026-11-19"),
        loan("8", "Хайди", "Йохана Шпири", "2026-11-01", "2026-12-01"),
    )

    private val yearAgo = OneYearAgo.pick(
        listOf(
            HistoryItem("h1", 101, "Пипи Дългото чорапче", "Астрид Линдгрен", dateOut = "2025-12-17", dateIn = "2026-01-10"),
            HistoryItem("h2", 102, "Винету", "Карл Май", dateOut = "2025-12-28", dateIn = "2026-01-20"),
            HistoryItem("h3", 103, "Хари Потър и философският камък", "Джоан Роулинг", dateOut = "2025-12-09", dateIn = "2026-01-02"),
        ),
        today,
    )!!
    private val yearAgoAlone = OneYearAgo.pick(
        listOf(HistoryItem("h4", null, "Приказки за животните и хората от далечния север", "Народни", dateOut = "2025-12-20")),
        today,
    )!!

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** [content] във всеки от видовете — един под друг; [reduced] — без анимация (крайното състояние). */
    private fun showLooks(reduced: Boolean = true, content: @Composable () -> Unit) {
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides reduced) {
                Column(Modifier.fillMaxSize()) {
                    for (look in looks) {
                        ChitalishteTheme(mode = look.mode, style = ThemeStyle(look.palette)) {
                            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(vertical = 6.dp)) {
                                Text(
                                    look.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                                )
                                content()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun shelf(loans: List<Loan>) = NowReading.shelf(loans, today)

    @Test fun manyLoans() {
        showLooks { NowReadingShelfContent(shelf(many), emptyMap(), onOpen = {}, onAll = {}) }
        // Лентичките казват срока с думи.
        assertEquals(3, compose.onAllNodes(hasText("просрочена")).fetchSemanticsNodes().size)
        assertEquals(3, compose.onAllNodes(hasText("срокът е днес")).fetchSemanticsNodes().size)
        assertEquals(3, compose.onAllNodes(hasText("остават 3 дни")).fetchSemanticsNodes().size)
        shot("w35-shelf-many")
    }

    @Test fun oneLoan() {
        showLooks { NowReadingShelfContent(shelf(one), emptyMap(), onOpen = {}, onAll = {}) }
        shot("w35-shelf-one")
    }

    @Test fun overdueLoans() {
        showLooks { NowReadingShelfContent(shelf(overdue), emptyMap(), onOpen = {}, onAll = {}) }
        assertEquals(6, compose.onAllNodes(hasText("просрочена")).fetchSemanticsNodes().size)
        shot("w35-shelf-overdue")
    }

    /** Без заети книги — рафтът не рисува нищо (и няма заглавие „Сега чета“). */
    @Test fun noLoansRendersNothing() {
        showLooks { NowReadingShelfContent(emptyList(), emptyMap(), onOpen = {}, onAll = {}) }
        assertTrue(compose.onAllNodes(hasText("Сега чета", substring = true, ignoreCase = true)).fetchSemanticsNodes().isEmpty())
        shot("w35-shelf-none")
    }

    /** Пръстенът по средата на навиването (без намалено движение) — после стига мястото си. */
    @Test fun ringMidAnimation() {
        compose.mainClock.autoAdvance = false
        showLooks(reduced = false) { NowReadingShelfContent(shelf(many), emptyMap(), onOpen = {}, onAll = {}) }
        compose.mainClock.advanceTimeBy(400)
        shot("w35-shelf-ring-mid")
        compose.mainClock.advanceTimeBy(2_000)
        shot("w35-shelf-ring-end")
    }

    @Test fun tapOpensBookAndAllOpensLoans() {
        val opened = mutableListOf<String>()
        var all = 0
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                NowReadingShelfContent(shelf(many), emptyMap(), onOpen = { opened += it.loan.loanId }, onAll = { all++ })
            }
        }
        compose.onAllNodes(hasText("Под игото") and hasClickAction()).onFirst().performClick()
        compose.onAllNodes(hasContentDescription("Всички заети книги") and hasClickAction()).onFirst().performClick()
        assertEquals(listOf("1"), opened)
        assertEquals(1, all)
    }

    /** Картичката е един бутон; етикетът казва къде води: книгата в каталога или „Прочетени книги“. */
    @Test fun yearAgoTapOpensBookOrHistory() {
        var taps = 0
        val inCatalog = org.chyavorec.domain.model.CatalogBook(inv = 101, author = "Астрид Линдгрен", title = "Пипи Дългото чорапче")
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                Column {
                    OneYearAgoContent(yearAgo, inCatalog, onClick = { taps++ })
                    OneYearAgoContent(yearAgoAlone, null, onClick = { taps += 10 })
                }
            }
        }
        val book = compose.onAllNodes(hasText("Пипи Дългото чорапче") and hasClickAction()).fetchSemanticsNodes()
        assertEquals(1, book.size)
        assertEquals("Отвори книгата в каталога", book.single().config[SemanticsActions.OnClick].label)
        assertEquals(Role.Button, book.single().config[SemanticsProperties.Role])
        val history = compose.onAllNodes(hasText("Приказки", substring = true) and hasClickAction()).fetchSemanticsNodes().single()
        assertEquals("Отвори „Прочетени книги“", history.config[SemanticsActions.OnClick].label)
        compose.onAllNodes(hasText("Пипи Дългото чорапче") and hasClickAction()).onFirst().performClick()
        compose.onAllNodes(hasText("Приказки", substring = true) and hasClickAction()).onFirst().performClick()
        assertEquals(11, taps)
    }

    @Test fun oneYearAgo() {
        showLooks {
            Column {
                OneYearAgoContent(yearAgo, null, onClick = {}, modifier = Modifier.padding(vertical = 4.dp))
                OneYearAgoContent(yearAgoAlone, null, onClick = {}, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
        assertEquals(3, compose.onAllNodes(hasText("и още 2 книги около тази дата")).fetchSemanticsNodes().size)
        shot("w35-shelf-year-ago")
    }

    /** Рафтът и картичката заедно, както биха стояли в „Моето“. */
    @Test fun together() {
        showLooks {
            Column {
                NowReadingShelfContent(shelf(many.take(3)), emptyMap(), onOpen = {}, onAll = {})
                OneYearAgoContent(yearAgo, null, onClick = {}, modifier = Modifier.padding(top = 8.dp))
            }
        }
        shot("w35-shelf-together")
    }
}
