package org.chyavorec.app.notifications

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Преминаване от тихия канал „Новини“ (до 1.2.61) към този със звук. Отделно от [NotifierTest]: там каналите са
 * вече създадени, а системата връща изтрит канал със старите му настройки — тук новият още не е съществувал.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class NewsChannelMigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val nm = context.getSystemService(NotificationManager::class.java)

    /** Телефон с по-стара версия: каналът [Channel.QUIET_NEWS] в старата група, с [importance]. */
    private fun oldVersion(importance: Int) {
        nm.createNotificationChannelGroup(NotificationChannelGroup("group_centre", "Читалището"))
        nm.createNotificationChannel(NotificationChannel(Channel.QUIET_NEWS, "Новини", importance).apply { group = "group_centre" })
        Notifier.createChannels(context)
    }

    @Test fun quietChannelIsReplacedByOneWithSoundInTheSameGroup() {
        oldVersion(NotificationManager.IMPORTANCE_LOW)
        val news = nm.getNotificationChannel(Channel.NEWS.id)
        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, news.importance)
        assertEquals("group_centre", news.group)
        assertNull(nm.getNotificationChannel(Channel.QUIET_NEWS))
    }

    /** Който е спрял „Новини“ от системните настройки, не започва да ги получава с новия канал. */
    @Test fun blockedChannelStaysBlocked() {
        oldVersion(NotificationManager.IMPORTANCE_NONE)
        assertEquals(NotificationManager.IMPORTANCE_NONE, nm.getNotificationChannel(Channel.NEWS.id).importance)
        assertNull(nm.getNotificationChannel(Channel.QUIET_NEWS))
    }

    @Test fun newInstallHasOnlyTheChannelWithSound() {
        Notifier.createChannels(context)
        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, nm.getNotificationChannel(Channel.NEWS.id).importance)
        assertNull(nm.getNotificationChannel(Channel.QUIET_NEWS))
    }
}
