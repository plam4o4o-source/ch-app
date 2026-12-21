package org.chyavorec.app.ui.navigation

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.MainActivity
import org.chyavorec.app.R
import org.chyavorec.domain.model.CatalogBook
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Прекият път „Членска карта“ (задържане на иконата): само докато има вход като член, само с
 * надписа (без име и номер), през неекспортирания вход — и отваря „Моето › Членска карта“.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class MemberCardShortcutTest {
    private val context get() = ApplicationProvider.getApplicationContext<Application>()
    private val base = "https://chyavorec.org"
    private val main = ComponentName("org.chyavorec.app", MainActivity::class.java.name)

    private fun dynamic() = ShortcutManagerCompat.getDynamicShortcuts(context).associateBy { it.id }

    @Test fun builtWithLabelOnlyThroughThePrivateEntry() {
        val info = AppShortcuts.memberCard(context)
        assertEquals(AppShortcuts.ID_MEMBER_CARD, info.id)
        assertEquals(context.getString(R.string.shortcut_member_card), info.shortLabel.toString())
        assertEquals(context.getString(R.string.shortcut_member_card_long), info.longLabel.toString())
        assertEquals(AppShortcuts.MEMBER_RANK, info.rank)
        val intent = info.intent
        assertEquals(LaunchIntents.ACTION_OPEN_LINK, intent.action)
        assertEquals(LaunchIntents.OPEN_LINK_ALIAS, intent.component?.className)
        assertEquals(DeepLinks.MEMBER_CARD, LaunchIntents.linkOf(intent, base))
        assertEquals(LinkTarget.Screen(Routes.MY, listOf(Routes.MEMBER_CARD)), DeepLinks.target(DeepLinks.MEMBER_CARD, base))
        // Отварянето на картата се отчита към прекия път (launcher-ът го нарежда по-напред).
        assertEquals(AppShortcuts.ID_MEMBER_CARD, AppShortcuts.idOf(DeepLinks.MEMBER_CARD))
    }

    /** Връзката на членската карта не е пряк път на launcher-а — чуждо приложение не я отваря през MainActivity. */
    @Test fun otherAppsCannotOpenTheMemberCard() {
        assertFalse(LaunchIntents.isShortcutLink(DeepLinks.MEMBER_CARD))
        assertFalse(LaunchIntents.isPinnedLink(DeepLinks.MEMBER_CARD))
        for (action in listOf(LaunchIntents.ACTION_SHORTCUT, LaunchIntents.ACTION_PIN, Intent.ACTION_VIEW)) {
            val spoofed = Intent(action, Uri.parse("chyavorec://app/${DeepLinks.MEMBER_CARD}")).setComponent(main)
            assertNull(LaunchIntents.linkOf(spoofed, base), action)
        }
        val extra = Intent(LaunchIntents.ACTION_OPEN_LINK).setComponent(main)
            .putExtra(org.chyavorec.app.notifications.Notifier.EXTRA_DEEP_LINK, DeepLinks.MEMBER_CARD)
        assertNull(LaunchIntents.linkOf(extra, base))
    }

    @Test fun publishedWhileSignedInAndRemovedOnSignOut() {
        assertFalse(AppShortcuts.memberSignedIn(context, signedIn = false), "без вход и без пряк път — нищо")
        assertTrue(AppShortcuts.memberSignedIn(context, signedIn = true))
        assertTrue(AppShortcuts.ID_MEMBER_CARD in dynamic())
        // Отново (нов старт на интерфейса) — без нова заявка към системата.
        assertFalse(AppShortcuts.memberSignedIn(context, signedIn = true))
        assertTrue(AppShortcuts.memberSignedIn(context, signedIn = false))
        assertTrue(AppShortcuts.ID_MEMBER_CARD !in dynamic())
        // След изхода нов вход го публикува наново.
        assertTrue(AppShortcuts.memberSignedIn(context, signedIn = true))
        assertTrue(AppShortcuts.ID_MEMBER_CARD in dynamic())
        AppShortcuts.memberSignedIn(context, signedIn = false)
    }

    /** Членската карта е преди последната книга (launcher с 4 места скрива книгата, не картата); двете съжителстват. */
    @Test fun memberCardRanksBeforeTheLastBook() {
        AppShortcuts.memberSignedIn(context, signedIn = true)
        AppShortcuts.publicBookOpened(context, CatalogBook(inv = 7, author = "Иван Вазов", title = "Под игото"))
        val shortcuts = dynamic()
        assertTrue(AppShortcuts.ID_MEMBER_CARD in shortcuts && AppShortcuts.ID_LAST_BOOK in shortcuts, shortcuts.keys.toString())
        assertTrue(AppShortcuts.MEMBER_RANK < AppShortcuts.LAST_BOOK_RANK)
        // Изходът от библиотеката маха само книгата; изходът като член — само картата.
        AppShortcuts.removeLastBook(context)
        assertEquals(setOf(AppShortcuts.ID_MEMBER_CARD), dynamic().keys)
        AppShortcuts.memberSignedIn(context, signedIn = false)
        assertTrue(dynamic().isEmpty())
    }

    @Test fun watchFollowsTheSession() = runBlocking<Unit> {
        AppShortcuts.watchMember(context, flowOf(true, true))
        assertTrue(AppShortcuts.ID_MEMBER_CARD in dynamic())
        AppShortcuts.watchMember(context, flowOf(true, false))
        assertTrue(AppShortcuts.ID_MEMBER_CARD !in dynamic())
    }
}
