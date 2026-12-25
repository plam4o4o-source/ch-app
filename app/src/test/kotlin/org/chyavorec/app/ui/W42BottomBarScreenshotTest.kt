package org.chyavorec.app.ui

import android.app.Application
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.geometry.Offset
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.theme.ThemeMode
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Вълна 42 „nav“: долната лента се отдръпва при превъртане надолу в каталога и новините и се връща
 * при превъртане нагоре, в края, в началото, при смяна на екрана и при кратък списък; не се крие с
 * екранен четец, клавиатура и намалено движение. Списъкът не се мести и не сменя размера си.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class W42BottomBarScreenshotTest : W42NavTestBase() {
    private val list = SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)
    private val barMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup) and hasAnyDescendant(tabMatcher("Начало"))
    private val rootHeight get() = compose.onRoot().fetchSemanticsNode().size.height.toFloat()

    private fun barTop(): Float = place(nodes(barMatcher).first()).top
    private fun listBounds() = nodes(list).maxBy { it.size.height }.let(::place)

    private fun assertBarShown(why: String) {
        settle()
        val top = barTop()
        assertTrue(top < rootHeight - 100, "$why: лентата е скрита (горен ръб ${dp(top)} dp от ${dp(rootHeight)})")
        compose.onAllNodes(tabMatcher("Начало")).onFirst().assertIsDisplayed()
    }

    /** Скритата лента не оставя невидими раздели в дървото за достъпност. */
    private fun assertBarHidden(why: String) {
        settle()
        assertTrue(nodes(barMatcher).isEmpty(), "$why: лентата още е на екрана")
        assertTrue(nodes(tabMatcher("Начало")).isEmpty(), "$why: разделите още са в дървото")
    }

    private fun content(): SemanticsNodeInteraction = compose.onRoot()

    /** Плъзгане на пръста с [dy] dp (отрицателно — нагоре, т.е. надолу по списъка), без инерция. */
    private fun drag(dy: Int, durationMillis: Long = 1_500) {
        content().performTouchInput {
            val from = if (dy < 0) height * 0.7f else height * 0.45f
            swipe(Offset(width * 0.4f, from), Offset(width * 0.4f, from + dy * density), durationMillis)
        }
        settle()
    }

    private fun toEnd() = repeat(30) {
        content().performTouchInput { swipe(Offset(width * 0.4f, height * 0.75f), Offset(width * 0.4f, height * 0.35f), 120) }
        settle()
    }

    @Test fun catalogueHidesTheBarAndKeepsTheListInPlace() {
        launch()
        openCatalog()
        touchMode()
        assertBarShown("в началото")
        val before = listBounds()
        assertEquals(dp(rootHeight), dp(before.bottom), "списъкът минава под лентата")
        // Дребно мръдване не я крие.
        drag(-30)
        assertBarShown("след 30 dp")
        drag(-250)
        assertBarHidden("след превъртане надолу")
        assertEquals(before, listBounds(), "списъкът смени мястото или размера си")
        shot("w42-nav-01-katalog-skrita-lenta")
        drag(60)
        assertBarShown("при превъртане нагоре")
        assertEquals(before, listBounds())
        shot("w42-nav-02-katalog-varnata-lenta")
    }

    /** В края на списъка лентата е на мястото си, а последният ред („Още резултати“ или книга) е над нея. */
    @Test fun barReturnsAtTheEndAndDoesNotCoverTheLastRow() {
        launch()
        openCatalog()
        touchMode()
        toEnd()
        assertBarShown("в края")
        val top = barTop()
        val last = nodes(hasClickAction()).map(::place).filter { it.top < top && it.width > rootHeight / 4 }.maxOf { it.bottom }
        assertTrue(last <= top + 1, "последният ред (${dp(last)} dp) е под лентата (${dp(top)} dp)")
        // Показалецът с буквите — целият над лентата.
        val scrubber = place(nodes(hasContentDescription("Азбучен показалец")).first())
        assertTrue(scrubber.bottom <= top + 1, "показалецът стига до ${dp(scrubber.bottom)} dp, лентата е от ${dp(top)}")
        shot("w42-nav-03-katalog-kray")
    }

    @Test fun barReturnsAfterOpeningABookAndOnTabReturn() {
        launch()
        openCatalog()
        touchMode()
        drag(-400)
        assertBarHidden("след превъртане")
        content().performTouchInput { click(Offset(width * 0.4f, height * 0.6f)) }
        waitFor("Сигнатура")
        assertTrue(nodes(barMatcher).isEmpty(), "книгата е на цял екран")
        back()
        assertBarShown("назад от книгата")
        compose.onAllNodes(tabMatcher("Каталог")).onFirst().assertIsSelected()
    }

    /** Ново търсене с малко резултати: съдържанието е късо — лентата се връща сама. */
    @Test fun shortResultsBringTheBarBack() {
        launch()
        openCatalog()
        touchMode()
        drag(-300)
        assertBarHidden("след превъртане")
        compose.onAllNodes(hasSetTextAction()).onFirst().performTextInput("Тютюн")
        compose.waitUntil(20_000) { nodes(hasText("1 резултат ", substring = true)).isNotEmpty() }
        assertBarShown("кратък списък")
        drag(-300)
        assertBarShown("кратък списък, плъзгане")
    }

    @Test fun newsHidesTheBarDark() {
        launch(ThemeMode.DARK)
        click(tabMatcher("Новини"))
        waitFor("45-ти общински фолклорен събор")
        touchMode()
        // Първо се прибира заглавната лента, после списъкът тръгва.
        drag(-350)
        drag(-250)
        assertBarHidden("новините")
        shot("w42-nav-04-novini-skrita-lenta-dark")
        drag(40)
        assertBarShown("новините нагоре")
        shot("w42-nav-05-novini-varnata-lenta-dark")
    }

    /** „Още“ (кратък списък с раздели) и „Моето“ — лентата е неподвижна. */
    @Test fun otherTabsKeepTheBar() {
        launch()
        waitFor("45-ти")
        touchMode()
        for (label in listOf("Още", "Моето", "Начало")) {
            click(tabMatcher(label))
            drag(-300)
            assertBarShown(label)
        }
    }

    @Test fun largeFontHidden() {
        launch(fontScale = 2f)
        openCatalog()
        touchMode()
        drag(-300)
        assertBarHidden("шрифт 200 %")
        shot("w42-nav-06-katalog-skrita-lenta-font200")
    }

    /** Без интернет, три бутона: „Няма интернет връзка“ слиза с лентата, но остава над системната навигация. */
    @Test fun offlineBarFollowsAboveSystemNavigation() {
        launch(online = false)
        openCatalog()
        touchMode()
        navigationInset(48)
        // Точният текст — не „Няма интернет връзка. Показваме…“ над списъка.
        val offline = hasText("Няма интернет връзка")
        val before = nodes(offline).map(::place).maxOf { it.bottom }
        assertTrue(before <= barTop() + 1, "над лентата")
        drag(-300)
        assertBarHidden("без интернет")
        val after = nodes(offline).map(::place).maxOf { it.bottom }
        val limit = rootHeight - 48 * compose.activity.resources.displayMetrics.density
        assertTrue(after > before + 100 && after <= limit + 1, "лентата без интернет е до ${dp(after)} dp (преди ${dp(before)}, навигацията от ${dp(limit)})")
        shot("w42-nav-07-katalog-bez-internet-3butona")
    }

    // --- Кога не се крие ---

    @Test fun staysWithTouchExploration() {
        launch()
        openCatalog()
        touchMode()
        drag(-300)
        assertBarHidden("преди екранния четец")
        shadowOf(compose.activity.getSystemService(AccessibilityManager::class.java)).setTouchExplorationEnabled(true)
        assertBarShown("включен екранен четец")
        drag(-300)
        assertBarShown("с екранен четец")
        // И списъкът свършва над нея — фокусът не може да попадне на ред отдолу.
        assertTrue(listBounds().bottom <= barTop() + 1, "списъкът е под лентата")
    }

    @Test fun staysWithKeyboard() {
        launch()
        openCatalog()
        touchMode()
        drag(-300)
        assertBarHidden("преди клавиатурата")
        touchMode(false)
        assertBarShown("натиснат клавиш")
        drag(-300)
        assertBarShown("с клавиатура")
        assertTrue(listBounds().bottom <= barTop() + 1, "списъкът е под лентата")
    }

    @Test fun staysWithReducedMotion() {
        Settings.Global.putFloat(compose.activity.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        try {
            launch()
            openCatalog()
            touchMode()
            drag(-300)
            assertBarShown("намалено движение")
        } finally {
            Settings.Global.putFloat(compose.activity.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }
    }
}
