package org.chyavorec.app.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.core.content.IntentCompat
import org.chyavorec.app.BuildConfig
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.app.notifications.Channel
import org.chyavorec.app.notifications.NotificationIds
import org.chyavorec.app.notifications.Notifier
import org.chyavorec.app.notifications.ReminderAlarm
import org.chyavorec.core.Diagnostics

/**
 * Резултатът от [PackageInstaller] за самообновяването, както и „Отказ“ в известието за
 * изтеглянето ([ACTION_CANCEL_DOWNLOAD]). Не е експортиран — само системата (от името на
 * това приложение) може да го извика.
 */
class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = (context.applicationContext as? AppContainerOwner)?.appContainer ?: return
        val updater = c.appUpdater
        if (intent.action == ACTION_CANCEL_DOWNLOAD) {
            updater.cancelDownload()
            return
        }
        // Тихото обновяване върви от фоновата проверка — и нощем, когато не бива да звъни.
        val silent = ReminderAlarm.isNight(c.clock.now())
        when (val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val background = intent.getBooleanExtra(EXTRA_BACKGROUND, false)
                val confirm = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java)
                if (background || confirm == null) {
                    // От фона не отваряме системен диалог — сесията се отказва и
                    // потребителят получава известие; инсталирането продължава при докосване.
                    val sessionId = intent.getIntExtra(PackageInstaller.EXTRA_SESSION_ID, -1)
                    if (sessionId >= 0) runCatching { context.packageManager.packageInstaller.abandonSession(sessionId) }
                    updater.onNeedsConfirmation()
                    updater.currentInfo()?.let { info ->
                        Notifier.show(
                            context, Channel.UPDATES, NOTIFICATION_ID,
                            context.getString(R.string.notif_update_ready, info.versionName),
                            context.getString(R.string.notif_update_text), DEEP_LINK, silent = silent,
                        )
                    }
                } else {
                    runCatching { context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                        .onFailure { updater.onInstallResult(PackageInstaller.STATUS_FAILURE) }
                }
            }
            // След успешно самообновяване системата затваря приложението; това
            // съобщение идва вече в новата версия — известие, за да е ясно, че е готово.
            PackageInstaller.STATUS_SUCCESS -> {
                updater.onInstallResult(status)
                Notifier.show(
                    context, Channel.UPDATES, NOTIFICATION_ID,
                    context.getString(R.string.notif_updated, BuildConfig.VERSION_NAME),
                    context.getString(R.string.notif_updated_text), null, silent = silent,
                )
            }
            else -> {
                // Само кодът на системата (напр. несъвместим подпис) — без пакет и пътища.
                Diagnostics.note("update.install-status", "PackageInstaller status $status")
                updater.onInstallResult(status)
            }
        }
    }

    companion object {
        const val EXTRA_BACKGROUND = "org.chyavorec.app.update.BACKGROUND"
        const val ACTION_CANCEL_DOWNLOAD = "org.chyavorec.app.update.CANCEL_DOWNLOAD"
        const val NOTIFICATION_ID = NotificationIds.UPDATE
        const val DEEP_LINK = "update"
    }
}
