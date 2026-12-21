package org.chyavorec.app.tile

import android.Manifest
import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.R
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.data.local.SecureMemberSessionStore
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.navigation.LaunchIntents
import org.chyavorec.app.ui.navigation.LinkTarget
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.data.members.MemberSession
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Тестовата плочка: вместо да стартира екрана, само записва кога е поискано отварянето. */
class RecordingMemberCardTileService : MemberCardTileService() {
    val launches = mutableListOf<Boolean>()
    override fun launch() { launches += isLocked }
}

/**
 * Плочката „Членска карта“: активна само с вход като член, без лични данни (само надписът);
 * докосването на заключено устройство първо иска отключване; отваря „Моето › Членска карта“
 * (без вход — входа на същия екран) през неекспортирания вход; свързва я само системата.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class MemberCardTileServiceTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val sessionFile get() = File(app.noBackupFilesDir, MemberCardTile.SESSION_FILE)

    @After fun cleanUp() { sessionFile.delete() }

    private fun listen(): Tile {
        val service = Robolectric.buildService(MemberCardTileService::class.java).create().get()
        service.onStartListening()
        return service.qsTile
    }

    @Test fun inactiveWithoutMemberActiveWhenSignedInAndNoPersonalData() = runBlocking<Unit> {
        val empty = listen()
        assertEquals(Tile.STATE_INACTIVE, empty.state)
        assertEquals(app.getString(R.string.tile_member_card_label), empty.label.toString())
        assertEquals(app.getString(R.string.tile_member_card_subtitle_add), empty.subtitle.toString())

        // Сесията се записва както при входа — в същия файл, шифрована (без моста).
        val store = SecureMemberSessionStore(sessionFile, XorTestCipher())
        store.save(MemberSession("access-token-1", "refresh-token-1", 1_797_000_000_000, "7"))
        val active = listen()
        assertEquals(Tile.STATE_ACTIVE, active.state)
        assertEquals(app.getString(R.string.tile_member_card_subtitle), active.subtitle.toString())
        // Панелът се вижда и на заключен екран — нито членски №, нито токен.
        val shown = listOf(active.label, active.subtitle, active.contentDescription).joinToString(" ")
        assertFalse("7" in shown || "token" in shown, shown)

        store.clear()
        assertEquals(Tile.STATE_INACTIVE, listen().state)
    }

    @Test fun tapOnLockedDeviceUnlocksFirst() {
        val service = Robolectric.buildService(RecordingMemberCardTileService::class.java).create().get()
        shadowOf(service).setLocked(true)
        service.onClick()
        // Екранът се отваря едва след отключването (unlockAndRun).
        assertEquals(listOf(false), service.launches)
        service.onClick()
        assertEquals(listOf(false, false), service.launches)
    }

    @Test fun opensTheMemberCardThroughThePrivateEntry() {
        val pending = shadowOf(MemberCardTile.pendingIntent(app))
        assertTrue(pending.isActivity)
        assertTrue(pending.isImmutable)
        val intent = pending.savedIntent
        assertEquals(ComponentName(app.packageName, LaunchIntents.OPEN_LINK_ALIAS), intent.component)
        assertEquals(DeepLinks.MEMBER_CARD, LaunchIntents.linkOf(intent, "https://chyavorec.org"))
        assertEquals(LinkTarget.Screen(Routes.MY, listOf(Routes.MEMBER_CARD)), DeepLinks.target(DeepLinks.MEMBER_CARD, "https://chyavorec.org"))
        assertTrue(intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
        // Отделен PendingIntent от читателската плочка (не се сливат).
        assertFalse(intent.filterEquals(shadowOf(CardTile.pendingIntent(app)).savedIntent))
    }

    @Test fun onlyTheSystemCanBindTheTile() {
        val component = ComponentName(app, MemberCardTileService::class.java)
        val info = app.packageManager.getServiceInfo(component, 0)
        assertEquals(Manifest.permission.BIND_QUICK_SETTINGS_TILE, info.permission)
        val found = app.packageManager.queryIntentServices(Intent(TileService.ACTION_QS_TILE).setPackage(app.packageName), 0)
        assertTrue(found.any { it.serviceInfo.name == MemberCardTileService::class.java.name })
    }
}
