package org.chyavorec.app.tile

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import org.chyavorec.app.R
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.navigation.LaunchIntents
import java.io.File

/**
 * Плочката „Членска карта“ в бързите настройки — като [CardTileService], но за членската карта
 * на читалището: отваря „Моето › Членска карта“ през неекспортирания вход ([LaunchIntents.openLink]).
 * Без вход като член същият екран показва входа (членски № и ПИН). На заключено устройство първо се
 * иска отключване — картата е лична, а екранът ѝ е FLAG_SECURE. Плочката показва само надписа, без
 * име и номер: панелът се вижда и на заключен екран.
 */
open class MemberCardTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        val tile = qsTile ?: return
        MemberCardTile.render(this, tile)
        tile.updateTile()
    }

    override fun onClick() {
        super.onClick()
        if (isLocked) unlockAndRun { launch() } else launch()
    }

    /** Отваря екрана и прибира панела. */
    internal open fun launch() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(MemberCardTile.pendingIntent(this))
        } else {
            launchBeforeU()
        }
    }

    /** До Android 13 има само вариантът с Intent; от Android 14 (където е забранен) се ползва PendingIntent. */
    @SuppressLint("StartActivityAndCollapseDeprecated")
    @Suppress("DEPRECATION")
    private fun launchBeforeU() = startActivityAndCollapse(MemberCardTile.openIntent(this))
}

object MemberCardTile {
    const val LINK = DeepLinks.MEMBER_CARD
    /** requestCode на PendingIntent-а — свой (900 и 901 са на читателската плочка и уиджета), извън числата на известията. */
    private const val REQUEST_CODE = 902
    /** Същият файл като в AppContainer (запомнената членска сесия). */
    internal const val SESSION_FILE = "secure/member-session.bin"

    /** Активна — има запомнена членска сесия. Само дали файлът съществува — без Keystore и без данните на члена. */
    fun active(context: Context): Boolean = File(context.noBackupFilesDir, SESSION_FILE).exists()

    fun render(context: Context, tile: Tile) {
        val active = active(context)
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = context.getString(R.string.tile_member_card_label)
        tile.contentDescription = tile.label
        tile.icon = Icon.createWithResource(context, R.drawable.ic_tile_member_card)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = context.getString(if (active) R.string.tile_member_card_subtitle else R.string.tile_member_card_subtitle_add)
        }
    }

    fun openIntent(context: Context): Intent =
        LaunchIntents.openLink(context, LINK).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)

    /** Неизменим и изричен (към неекспортирания вход на приложението). */
    fun pendingIntent(context: Context): PendingIntent = PendingIntent.getActivity(
        context, REQUEST_CODE, openIntent(context), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /**
     * Системният диалог „Добави плочка“ (Android 13+), като [CardTile.requestAdd]. [onAnswer] се вика
     * при какъвто и да е отговор — предложението не се показва отново.
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun requestAdd(context: Context, onAnswer: () -> Unit) {
        val bar = context.getSystemService(StatusBarManager::class.java) ?: return
        runCatching {
            bar.requestAddTileService(
                ComponentName(context, MemberCardTileService::class.java),
                context.getString(R.string.tile_member_card_label),
                Icon.createWithResource(context, R.drawable.ic_tile_member_card),
                ContextCompat.getMainExecutor(context),
            ) { result ->
                when (result) {
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED,
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED,
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED,
                    -> onAnswer()
                }
            }
        }
    }
}
