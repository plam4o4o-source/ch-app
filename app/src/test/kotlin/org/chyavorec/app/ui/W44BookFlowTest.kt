package org.chyavorec.app.ui

import android.app.Application
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.theme.ThemeMode
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals

/**
 * Вълна 44 „Жива книга“ в самото приложение: страницата на книгата, отворена от уиджета „Книга на
 * деня“ (надписът и малката книга — само тогава), и че каталогът се показва веднага щом е готов.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W44BookFlowTest : W42NavTestBase() {
    /** „Тютюн“ от примерния каталог. */
    private val inv = 500_008L
    private val label = "Книга на деня"

    private fun fromWidget(name: String, mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f) {
        launch(mode, fontScale, deepLink = DeepLinks.bookOfTheDay(inv))
        waitFor("Сигнатура")
        settle()
        assertEquals(1, nodes(hasText(label)).size)
        shot(name)
    }

    @Test fun widgetOpensTheBookWithItsLabelLight() {
        fromWidget("w44-book-40-kniga-na-denya-light")
        // „Назад“ — към каталога, а същата книга оттам е без надпис.
        back()
        waitFor("резултата")
    }

    @Test fun widgetOpensTheBookDark() = fromWidget("w44-book-41-kniga-na-denya-dark", ThemeMode.DARK)

    @Test fun widgetOpensTheBookFont200() = fromWidget("w44-book-42-kniga-na-denya-font200", fontScale = 2f)

    @Config(qualifiers = "bg-w1280dp-h800dp-land-hdpi")
    @Test fun widgetOpensTheBookOnATablet() = fromWidget("w44-book-43-kniga-na-denya-tablet")

    @Test fun sameBookFromAShortcutHasNoLabel() {
        launch(deepLink = DeepLinks.catalogBook(inv))
        waitFor("Сигнатура")
        settle()
        assertEquals(0, nodes(hasText(label)).size)
    }

    @Test fun catalogueReplacesTheBookAsSoonAsItIsReady() {
        launch()
        click(tabMatcher("Каталог"))
        // Без изчакване на анимацията: списъкът идва, а skeleton-ът с книгата си отива.
        waitFor("резултата")
        settle()
        assertEquals(0, nodes(hasContentDescription("Зареждане…")).size)
    }
}
