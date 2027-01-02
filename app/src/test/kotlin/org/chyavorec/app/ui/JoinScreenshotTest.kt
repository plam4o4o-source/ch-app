package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.LocalOnline
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.screens.membership.JoinContent
import org.chyavorec.app.ui.screens.membership.JoinFormState
import org.chyavorec.app.ui.screens.membership.JoinStatus
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.domain.model.MembershipField
import org.chyavorec.domain.model.MembershipInterest
import org.chyavorec.domain.model.MembershipKind
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * „Стани член“: празната форма, грешките след „Изпрати“, попълнената (спомагателен член —
 * с родител), без връзка, „по друг начин“ и изпратеното — светла и тъмна тема, шрифт 1.3.
 * Висок прозорец — целият екран в една снимка. Освен визуалния преглед: грешките са
 * обявени като грешки на полетата (TalkBack), а избраният вид показва своето поле.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h2600dp-xhdpi")
class JoinScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun filled() = JoinFormState().apply {
        name = "Мария Петрова Иванова"
        place = "с. Яворец, ул. Първа 1"
        phone = "0888 123 456"
        email = "maria@example.com"
        kind = MembershipKind.MINOR
        parent = "Петър Иванов"
        interests = setOf(MembershipInterest.LIBRARY, MembershipInterest.DANCES, MembershipInterest.KIDS)
        note = "Искам да се запиша и в танцовия клуб."
        agree = true
    }

    private var sends = 0

    private companion object {
        const val MINOR_NOTE = "За член до 18 г. заявлението попълва и изпраща родител или настойник."
    }

    private var online by mutableStateOf<Boolean?>(null)

    private fun show(state: JoinFormState, mode: ThemeMode = ThemeMode.LIGHT, fontScale: Float = 1f, online: Boolean? = null) {
        this.online = online
        compose.setContent {
            FontScale(fontScale) {
                CompositionLocalProvider(LocalReducedMotion provides true, LocalOnline provides this.online) {
                    ChitalishteTheme(mode = mode) {
                        JoinContent(
                            state, onBack = {}, onSend = { sends++; state.validate() }, onOpenPrivacy = {}, onOpenContacts = {},
                            onEmail = {}, onOpenSite = {},
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun FontScale(scale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = scale), content = content)
    }

    private val sendButton get() = compose.onNode(hasText("Изпрати заявлението") and hasClickAction())

    @Test fun emptyLight() {
        show(JoinFormState())
        compose.onNodeWithText("2,00 €").assertExists()
        compose.onNodeWithText("Защо да станеш член", substring = true, ignoreCase = true).assertExists()
        // Възрастен по подразбиране — полета за родител/организация няма.
        compose.onNodeWithText("Име на родител / настойник", substring = true).assertDoesNotExist()
        compose.onNodeWithText(MINOR_NOTE).assertDoesNotExist()
        shot("w27-join-01-empty-light")
    }

    @Test fun errorsAfterSend() {
        val state = JoinFormState().apply { name = "Мария"; kind = MembershipKind.ORG }
        show(state)
        sendButton.performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(1, sends)
        assertEquals(
            listOf(MembershipField.NAME, MembershipField.PLACE, MembershipField.PHONE, MembershipField.ORG, MembershipField.AGREE),
            state.errors,
        )
        compose.onNodeWithText("Моля, напиши имената си.").assertExists()
        compose.onNodeWithText("Провери отбелязаните полета.").assertExists()
        // Грешките са грешки на полетата (TalkBack ги казва с полето).
        val withError = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Error)).fetchSemanticsNodes()
        assertTrue(withError.size >= 5, "полета с грешка: ${withError.size}")
        shot("w27-join-02-errors-light")
    }

    @Test fun filledLight() {
        val state = filled()
        show(state)
        compose.onNodeWithText("Име на родител / настойник", substring = true).assertExists()
        // Спомагателен член (до 18 г.): бележката, че заявлението е от родител или настойник.
        compose.onNodeWithText(MINOR_NOTE).assertExists()
        compose.onNode(hasText("Желая да бъда приет/а", substring = true) and hasClickAction()).assertIsOn()
        shot("w27-join-03-filled-light")
        // Друг вид — полето на родителя изчезва, появява се организацията.
        compose.onNodeWithText("Колективно — организация").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Име на родител / настойник", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Наименование на организацията", substring = true).assertExists()
        compose.onNodeWithText(MINOR_NOTE).assertDoesNotExist()
        assertEquals(MembershipKind.ORG, state.kind)
    }

    @Test fun filledDark() {
        show(filled(), ThemeMode.DARK)
        shot("w27-join-04-filled-dark")
    }

    @Test fun filledFont13() {
        show(filled(), fontScale = 1.3f)
        shot("w27-join-05-filled-font13")
    }

    @Test fun offlineKeepsTheDraft() {
        show(filled().apply { status = JoinStatus.Offline(silent = false) })
        compose.onNodeWithText("Няма връзка с интернет. Заявлението е запазено", substring = true).assertExists()
        shot("w27-join-06-offline-light")
    }

    /** Сайтът не отговаря, а телефонът е с интернет. */
    @Test fun silentServerKeepsTheDraft() {
        show(filled().apply { status = JoinStatus.Offline(silent = true) }, online = true)
        compose.onNodeWithText("Сървърът не отговаря. Заявлението е запазено — опитай отново след малко.").assertExists()
        compose.onNodeWithText("Няма връзка", substring = true).assertDoesNotExist()
    }

    private fun assertOffline() = compose.onNodeWithText("Няма връзка с интернет. Заявлението е запазено", substring = true).assertExists()

    /** Връзката се върна, а заявлението още не е пращано отново: сайтът не е виновен — и ако формата е отворена пак, часове по-късно. */
    @Test fun afterReconnectingTheOldAttemptIsNotBlamedOnTheSite() {
        show(filled().apply { status = JoinStatus.Offline(silent = false) }, online = true)
        assertOffline()
    }

    /** Заявлението е паднало миг преди системата да каже, че връзката я няма — причината е връзката. */
    @Test fun aLostConnectionNoticedLaterIsTheReason() {
        show(filled().apply { status = JoinStatus.Offline(silent = true) }, online = true)
        online = false
        assertOffline()
        online = true
        assertOffline()
    }

    @Test fun sendingDisablesTheForm() {
        show(filled().apply { status = JoinStatus.Sending })
        compose.onNode(hasText("Изпраща се…") and hasClickAction()).assertIsNotEnabled()
    }

    @Test fun unavailableOffersOtherWaysDark() {
        show(filled().apply { status = JoinStatus.Unavailable }, ThemeMode.DARK)
        compose.onNodeWithText("От моя имейл").assertExists()
        compose.onNodeWithText("В сайта").assertExists()
        shot("w27-join-07-unavailable-dark")
    }

    @Config(qualifiers = "bg-w411dp-h891dp-xhdpi")
    @Test fun sentLight() {
        show(JoinFormState().apply { status = JoinStatus.Sent("Мария", "maria@example.com") })
        compose.onNodeWithText("Заявлението е изпратено").assertExists()
        compose.onNodeWithText("maria@example.com", substring = true).assertExists()
        shot("w27-join-08-sent-light")
    }

    @Config(qualifiers = "bg-w411dp-h891dp-xhdpi")
    @Test fun sentDarkFont13() {
        show(JoinFormState().apply { status = JoinStatus.Sent("Мария", "") }, ThemeMode.DARK, fontScale = 1.3f)
        compose.onNodeWithText("по телефона", substring = true).assertExists()
        shot("w27-join-09-sent-dark-font13")
    }

    @Config(qualifiers = "en-w411dp-h2600dp-xhdpi")
    @Test fun englishFilled() {
        show(filled())
        compose.onNodeWithText("Send the application").assertExists()
        shot("w27-join-10-filled-en")
    }
}
