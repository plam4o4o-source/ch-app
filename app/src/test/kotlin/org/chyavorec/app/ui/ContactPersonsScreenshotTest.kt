package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.screens.site.PersonsCard
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.domain.model.ContactPerson
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.test.assertEquals

/**
 * „Контакти“ › „Лица за контакт“: телефонът на всяко лице е под името му и набира точно него;
 * лице без публикуван номер е само с име.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h500dp-xhdpi")
class ContactPersonsScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private val persons = listOf(
        ContactPerson("Председател", "Пламен Христов", "0897 284 168"),
        ContactPerson("Секретар", "Даниела Цвяткова", "0878 911 273"),
        ContactPerson("Библиотекар", "Мария Петрова"),
    )

    @Test fun eachPhoneSitsUnderItsPersonAndDialsThatNumber() {
        val dialled = mutableListOf<String>()
        compose.setContent {
            ChitalishteTheme(mode = ThemeMode.LIGHT) {
                Surface { Column(Modifier.padding(20.dp)) { PersonsCard(persons, roleOf = { it }) { dialled += it } } }
            }
        }
        compose.onNodeWithText("Председател: Пламен Христов").assertExists()
        compose.onNodeWithText("Библиотекар: Мария Петрова").assertExists()
        compose.onNodeWithContentDescription("Обади се на Даниела Цвяткова: 0878 911 273").assertHasClickAction().performClick()
        compose.onNodeWithContentDescription("Обади се на Пламен Христов: 0897 284 168").performClick()
        assertEquals(listOf("0878 911 273", "0897 284 168"), dialled)

        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "w27-contacts-persons.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
