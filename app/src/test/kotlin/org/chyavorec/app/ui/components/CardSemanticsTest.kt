package org.chyavorec.app.ui.components

import android.app.Application
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.assertEquals
import org.chyavorec.app.ui.screens.my.RosetteRating
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * TalkBack: етикетът на раздел е едно заглавие (текстът и `heading()` на един възел), а
 * докосваемите карти и плочки казват „бутон“ — със и без собствен етикет на действието.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg")
class CardSemanticsTest {
    @get:Rule val compose = createComposeRule()
    private val isButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

    private fun show(content: @Composable () -> Unit) = compose.setContent { ChitalishteTheme(mode = ThemeMode.LIGHT) { content() } }

    @Test fun sectionLabelIsOneHeadingWithItsText() {
        show { SectionLabel("Общи", Modifier.semantics { heading() }) }
        // Етикетът е с главни букви; заглавието и текстът — на един и същ възел.
        compose.onAllNodes(isHeading()).assertCountEquals(1)
        compose.onNode(isHeading() and hasText("ОБЩИ")).assertExists()
    }

    @Test fun sectionLabelWithoutHeadingIsStillOneNode() {
        show { SectionLabel("Библиотека") }
        compose.onAllNodes(isHeading()).assertCountEquals(0)
        compose.onNodeWithText("БИБЛИОТЕКА").assertExists()
    }

    @Test fun clickableCardIsAButton() {
        show { AppCard(onClick = {}) { Text("Карта") } }
        compose.onNode(hasClickAction()).assert(isButton).assert(hasText("Карта"))
    }

    @Test fun clickableCardWithActionLabelIsAButton() {
        show { AppCard(onClick = {}, onClickLabel = "Отвори") { Text("Карта") } }
        compose.onNode(hasClickAction()).assert(isButton)
    }

    @Test fun plainCardHasNoRole() {
        show { AppCard { Text("Карта") } }
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Role)).assertCountEquals(0)
    }

    @Test fun tilesAreButtons() {
        show {
            TileGrid(
                listOf(
                    TileItem(Icons.Outlined.Info, "За нас", "История", onClick = {}),
                    TileItem(Icons.Outlined.Info, "Контакти", null, onClick = {}),
                ),
            )
        }
        compose.onAllNodes(hasClickAction()).assertCountEquals(2)
        compose.onAllNodes(hasClickAction() and isButton).assertCountEquals(2)
        compose.onNode(hasClickAction() and hasText("За нас")).assert(isButton)
    }

    /** „Всички“ до заглавието: екранният четец казва какво отваря, а на екрана пише само „Всички“. */
    @Test fun sectionActionSaysWhatItOpens() {
        show { SectionHeader("Новини", actionLabel = "Всички", onAction = {}, actionDescription = "Всички новини") }
        compose.onNode(hasClickAction()).assert(hasContentDescription("Всички новини")).assert(!hasText("Всички"))
    }

    /** Редът „етикет: стойност“ е една спирка, а не две. */
    @Test fun infoRowIsOneStop() {
        show { InfoRow("Издателство", "Просвета") }
        compose.onAllNodes(hasText("Издателство") and hasText("Просвета")).assertCountEquals(1)
    }

    /** Заглавието в горната лента е заглавие и за TalkBack; скритото (статията, преди превъртане) не се чете. */
    @Test fun backBarTitleIsAHeading() {
        var shown by mutableStateOf(true)
        show { BackTopBar("Настройки", {}, titleShown = shown) }
        compose.onNode(isHeading() and hasText("Настройки")).assertExists()
        shown = false
        compose.waitForIdle()
        compose.onAllNodes(hasText("Настройки")).assertCountEquals(0)
        compose.onAllNodes(isHeading()).assertCountEquals(0)
    }

    /** Оценката с розетки — и от клавиатура: фокус, ←/→ с една розетка и 1…5 направо; извън 1–5 не излиза. */
    @Test fun ratingWorksFromTheKeyboard() {
        var rating by mutableIntStateOf(3)
        show { RosetteRating(rating, onRate = { rating = it }) }
        val rosettes = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress))
        rosettes.requestFocus().assertIsFocused()
        fun press(key: Key): Int {
            rosettes.performKeyInput { pressKey(key) }
            return compose.runOnIdle { rating }
        }
        assertEquals(4, press(Key.DirectionRight))
        assertEquals(5, press(Key.DirectionRight))
        assertEquals(5, press(Key.DirectionRight))
        assertEquals(4, press(Key.DirectionLeft))
        assertEquals(1, press(Key.One))
        assertEquals(1, press(Key.DirectionLeft))
        assertEquals(5, press(Key.Five))
    }
}
