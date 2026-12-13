package org.chyavorec.app.notifications

import android.content.Context
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.navigation.PinnedShortcuts
import org.chyavorec.core.Outcome
import org.chyavorec.core.logFailure

/**
 * Еднократно след обновяването: звънчетата и закачените преки пътища към събития от по-стара
 * версия са по поредния номер от сайта („event-07“) — преназначават се към стабилния ключ на
 * същата проява или отпадат ([ReminderScheduler.migrateLegacy], [PinnedShortcuts.migrateLegacyEvents]).
 * Без събития (без кеш и без връзка) — нищо, опитва се при следващото стартиране. Връзките в
 * вече показани известия със стария номер просто не намират проява („Няма го“), а не чужда.
 */
object EventKeyMigration {
    private const val PREFS = "event-keys"
    private const val DONE = "v2-done"

    suspend fun runOnce(context: Context, c: AppContainer) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(DONE, false)) return
        runCatching {
            val events = c.eventsRepository.cachedCurrent()?.data
                ?: (c.eventsRepository.events(false) as? Outcome.Success)?.value?.data
                ?: return
            c.reminders.migrateLegacy(events)
            PinnedShortcuts.migrateLegacyEvents(
                context, c.config.siteBaseUrl, c.eventsRepository.legacyCached().orEmpty(), events, c.clock.today(),
                context.getString(R.string.pin_event_gone),
            )
            c.eventsRepository.dropLegacyCache()
            prefs.edit().putBoolean(DONE, true).apply()
        }.logFailure("events.key-migration")
    }
}
