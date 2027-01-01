package org.chyavorec.app.ui

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.data.local.ReadingDiaryEntity
import org.chyavorec.app.ui.components.AppBottomSheet
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.PinSectionsSheet
import org.chyavorec.app.ui.components.rememberExpandedSheetState
import org.chyavorec.app.ui.screens.my.ReaderBadgesContent
import org.chyavorec.app.ui.screens.my.ReadingGoalSheet
import org.chyavorec.app.ui.screens.my.RecommendSheet
import org.chyavorec.app.ui.screens.scan.HitSheet
import org.chyavorec.app.ui.screens.scan.ScanResult
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.data.catalog.ReaderBadges
import org.chyavorec.core.ScanTarget
import org.chyavorec.domain.model.CatalogBook
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import org.robolectric.annotation.GraphicsMode

/**
 * Листовете отдолу на легнал телефон с едър текст: съдържанието е по-високо от екрана, а бутонът за
 * действието е последен — до него се стига с превъртане.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w800dp-h360dp-land-xhdpi")
class W48SheetScrollTest {
    @get:Rule val compose = createComposeRule()
    private var done = 0

    private fun show(fontScale: Float = 1.6f, content: @Composable () -> Unit) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale), LocalReducedMotion provides true) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) { content() }
            }
        }
        settle()
    }

    private fun settle() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    /** Бутонът [text] се довежда на екрана и се натиска. */
    private fun press(text: String) {
        val button = compose.onAllNodes(hasText(text) and hasClickAction()).onLast()
        button.performScrollTo()
        settle()
        button.assertIsDisplayed().performClick()
        settle()
        assertEquals(1, done, "„$text“ не се натиска")
    }

    @Test fun readingGoal() {
        show { ReadingGoalSheet(2026, current = null, onSave = { done++ }, onRemove = {}, onDismiss = {}) }
        press("Запази целта")
    }

    @Test fun recommendABook() {
        val entry = ReadingDiaryEntity(
            bookKey = "k", title = "Под игото", author = "Иван Вазов", inv = 1, rating = 5,
            note = "Прочетох я за втори път и пак не можах да я оставя.", readYear = 2026, ratedAtMillis = 0,
        )
        show { RecommendSheet(entry, onDismiss = {}, onShare = { done++ }) }
        press("Сподели като картинка")
    }

    @Test fun badge() {
        val badges = ReaderBadges.badges(ReaderBadges.Counts(3, 1, 2))
        show { ReaderBadgesContent(badges) }
        compose.onAllNodes(hasText("Първа книга") and hasClickAction()).onFirst().performClick()
        settle()
        val close = compose.onAllNodes(hasText("Затвори") and hasClickAction()).onLast()
        close.performScrollTo().assertIsDisplayed()
    }

    @Test fun scannedBook() {
        val book = CatalogBook(inv = 1, author = "Иван Вазов", title = "Под игото", available = true)
        // Както в скенера — листът с намерената книга се отваря само изцяло.
        show { AppBottomSheet(onDismissRequest = {}, sheetState = rememberExpandedSheetState()) { HitSheet(ScanResult.Hit(book, listOf(book), ScanTarget.Inventory(1)), onOpen = { done++ }, onClose = {}) } }
        press("Отвори книгата")
    }

    @Test fun homeShortcuts() {
        show { PinSectionsSheet(onFailed = {}, onDismiss = {}) }
        // Последният раздел в списъка — на екрана след превъртане.
        compose.onAllNodes(hasClickAction() and hasAnyAncestor(isDialog()) and !hasContentDescription("Затваряне на листа", substring = true))
            .onLast().performScrollTo().assertIsDisplayed()
    }
}
