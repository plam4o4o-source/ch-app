package org.chyavorec.app.ui

import android.app.Application
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.theme.ThemeMode
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Вълна 42 „nav“: каталогът на широк екран — списъкът вляво, избраната книга вдясно: отбелязана в
 * списъка (и за TalkBack), търсенето и мястото в списъка остават, книга от книгата се отваря в
 * панела, а сгъването и разгъването (тесен ↔ широк прозорец) пазят отворената книга.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w1280dp-h800dp-land-hdpi")
class W42CatalogPaneScreenshotTest : W42NavTestBase() {
    private val wide = DpSize(1280.dp, 800.dp)
    private val narrow = DpSize(411.dp, 800.dp)

    /** Списъкът с резултатите (вертикален, с редове по ключ). */
    private val results = hasScrollToNodeAction() and
        androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)

    private fun scrollTo(title: String) {
        compose.onAllNodes(results).onFirst().performScrollToNode(hasText(title))
        settle()
    }

    /** Заглавията на отбелязаните редове (без разделите и чиповете). */
    private fun selectedRows(): List<String> = nodes(hasText("", substring = true))
        .filter { it.config.getOrNull(SemanticsProperties.Selected) == true && it.config.getOrNull(SemanticsProperties.Role) == null }
        .mapNotNull { n -> n.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text }

    private fun onCatalogTab() = compose.onAllNodes(tabMatcher("Каталог")).onFirst().assertIsDisplayed().assertIsSelected()

    private fun openBook(title: String) {
        scrollTo(title)
        click(row(title))
        waitFor("Сигнатура")
        settle()
    }

    private fun selectionShot(mode: ThemeMode, fontScale: Float, name: String) {
        launch(mode, fontScale)
        openCatalog()
        assertEquals(emptyList(), selectedRows())
        scrollTo("Бай Ганьо")
        val top = place(nodes(row("Бай Ганьо")).first()).top
        openBook("Бай Ганьо")
        assertEquals(listOf("Бай Ганьо"), selectedRows())
        assertEquals(dp(top), dp(place(nodes(row("Бай Ганьо")).first()).top), "списъкът се премести при избора")
        onCatalogTab()
        shot(name)
        // Друга книга от списъка — на мястото на първата.
        openBook("Боряна")
        assertEquals(listOf("Боряна"), selectedRows())
        back()
        gone("Сигнатура")
        waitFor("Избери книга вляво")
        assertEquals(emptyList(), selectedRows())
        onCatalogTab()
    }

    @Test fun selectedBookIsMarkedLight() = selectionShot(ThemeMode.LIGHT, 1f, "w42-nav-10-tablet-izbrana-light")

    @Test fun selectedBookIsMarkedDark() = selectionShot(ThemeMode.DARK, 1f, "w42-nav-11-tablet-izbrana-dark")

    @Test fun selectedBookIsMarkedLargeFont() = selectionShot(ThemeMode.LIGHT, 2f, "w42-nav-12-tablet-izbrana-font200")

    /** Разгънат сгъваем телефон (841 × 701 dp): и там е списък и книга. */
    @Config(qualifiers = "bg-w841dp-h701dp-land-420dpi")
    @Test fun unfoldedPhone() {
        launch()
        openCatalog()
        openBook("Бай Ганьо")
        onCatalogTab()
        assertEquals(listOf("Бай Ганьо"), selectedRows())
        shot("w42-nav-13-razganat-telefon")
    }

    private fun bookShown(title: String) {
        settle()
        compose.waitUntil(20_000) { nodes(isHeading() and hasText(title)).isNotEmpty() }
    }

    /** Книга от „От същия автор“ — в панела над първата; в списъка остава отбелязана избраната от него. */
    @Test fun relatedBookOpensInThePaneAndBackReturns() {
        launch()
        openCatalog()
        openBook("Антихрист")
        bookShown("Антихрист")
        val related = hasContentDescription("Иван Кондарев", substring = true) or hasText("Иван Кондарев", substring = true)
        // Редът с книгите на автора е вдясно, под данните на книгата.
        compose.onAllNodes(related and hasClickAction()).onLast().performScrollTo().performClick()
        bookShown("Иван Кондарев")
        onCatalogTab()
        assertEquals(listOf("Антихрист"), selectedRows())
        back()
        bookShown("Антихрист")
        onCatalogTab()
        assertEquals(listOf("Антихрист"), selectedRows())
        back()
        gone("Сигнатура")
        onCatalogTab()
    }

    /** Авторът в отворената книга: книгите му — в списъка вляво, а книгата остава отворена. */
    @Test fun authorLinkSearchesBesideTheOpenBook() {
        launch()
        openCatalog()
        openBook("Антихрист")
        compose.onAllNodes(hasText("Станев, Емилиян") and hasClickAction() and !hasAnyAncestor(results)).onLast().performClick()
        compose.waitUntil(20_000) { nodes(hasText("3 резултата", substring = true)).isNotEmpty() }
        bookShown("Антихрист")
        assertEquals(listOf("Антихрист"), selectedRows())
        onCatalogTab()
        shot("w42-nav-14-tablet-avtor")
    }

    /** Търсенето остава при избор, при сгъване (книгата — на цял екран) и при разгъване (пак отдясно). */
    @Test fun foldingKeepsTheBookAndTheSearch() {
        window = wide
        launch()
        openCatalog()
        compose.onAllNodes(hasSetTextAction()).onFirst().performTextInput("Димов")
        compose.waitUntil(20_000) { nodes(hasText("2 резултата", substring = true)).isNotEmpty() }
        settle()
        click(row("Тютюн"))
        waitFor("Сигнатура")
        assertEquals(listOf("Тютюн"), selectedRows())
        window = narrow
        settle()
        waitFor("Сигнатура")
        assertTrue(nodes(tabMatcher("Каталог")).isEmpty(), "на тесен прозорец книгата е на цял екран")
        window = wide
        settle()
        waitFor("Сигнатура")
        onCatalogTab()
        assertEquals(listOf("Тютюн"), selectedRows())
        assertTrue(nodes(hasSetTextAction() and hasText("Димов")).isNotEmpty(), "търсенето се е изгубило")
        // Пак тесен: „Назад“ от книгата е към резултатите.
        window = narrow
        settle()
        waitFor("Сигнатура")
        back()
        gone("Сигнатура")
        onCatalogTab()
        assertTrue(nodes(row("Тютюн")).isNotEmpty())
    }

    /** На телефон връзката към книга отваря целия екран. */
    @Config(qualifiers = "bg-w411dp-h891dp-xxhdpi")
    @Test fun phoneDeepLinkIsFullScreen() {
        launch(deepLink = server.url("/").toString().trimEnd('/') + "/elektronen-katalog#zapis=624")
        waitFor("Сигнатура")
        settle()
        assertTrue(nodes(tabMatcher("Каталог")).isEmpty(), "книгата е на цял екран")
        back()
        onCatalogTab()
    }
}
