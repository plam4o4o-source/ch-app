package org.chyavorec.app.ui.screens.home

import android.app.Application
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.R
import org.chyavorec.app.ui.navigation.Routes
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** „Членска карта“ в бързите действия на „Начало“ — само при вход като член, и пак четири плочки. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class QuickActionsMemberTest {

    @Test fun withoutMemberSessionNothingChanges() {
        for (target in QuickActionsFor.entries) {
            assertEquals(quickActions(target), quickActions(target, member = false))
            assertTrue(quickActions(target).none { it.route == Routes.MEMBER_CARD }, target.name)
        }
    }

    @Test fun memberCardJoinsTheReaderNextToTheLibraryCard() {
        assertEquals(
            listOf(Routes.LOANS, Routes.CARD, Routes.MEMBER_CARD, Routes.WANT_TO_READ),
            quickActions(QuickActionsFor.READER, member = true).map { it.route },
        )
    }

    @Test fun memberCardReplacesAboutForAGuest() {
        assertEquals(
            listOf(Routes.EVENTS, Routes.GALLERY, Routes.MEMBER_CARD, Routes.CONTACTS),
            quickActions(QuickActionsFor.GUEST, member = true).map { it.route },
        )
    }

    /** Пак по четири (един ред или 2 × 2 — височината не се мени), с надпис „Членска карта“ и розетката на читалището. */
    @Test fun stillFourWithTheCentreRosette() {
        for (target in QuickActionsFor.entries) {
            val actions = quickActions(target, member = true)
            assertEquals(4, actions.size, target.name)
            val card = actions.single { it.route == Routes.MEMBER_CARD }
            assertEquals(R.string.qa_member_card, card.labelRes)
            assertEquals(org.chyavorec.app.ui.components.FolkMotif.ROSETTE, card.motif)
        }
    }
}
