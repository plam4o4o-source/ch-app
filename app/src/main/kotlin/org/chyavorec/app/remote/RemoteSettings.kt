package org.chyavorec.app.remote

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import org.chyavorec.app.data.local.SettingsStore
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.push.PushTopicSync
import org.chyavorec.core.AppClock
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.logFailure
import org.chyavorec.domain.model.RemoteFlags

/** Откъде идват дистанционните настройки (Firebase Remote Config — само в prod). */
interface RemoteConfigSource {
    val available: Boolean

    /** Зададените в конзолата стойности (без тези по подразбиране). Хвърля при липса на връзка. */
    suspend fun fetch(): Map<String, String>

    object None : RemoteConfigSource {
        override val available = false
        override suspend fun fetch(): Map<String, String> = emptyMap()
    }
}

/**
 * Дистанционните настройки: последно изтеглените се пазят при останалите настройки
 * ([org.chyavorec.app.data.local.AppSettings.remote]) и важат от първия кадър, без мрежа и без да чакат
 * Firebase. Питат се най-много веднъж на [MIN_INTERVAL_MS]; неуспех не променя нищо и се опитва пак след
 * [RETRY_MS]. Празен отговор (изтрити в конзолата) връща стойностите по подразбиране.
 */
class RemoteSettings(
    private val source: RemoteConfigSource,
    private val store: SettingsStore,
    private val clock: AppClock,
) {
    private val lock = Mutex()

    val available: Boolean get() = source.available

    suspend fun current(): RemoteFlags = store.current().remote

    /** @return новите настройки, ако са се променили; иначе `null`. */
    suspend fun refresh(): RemoteFlags? = lock.withLock {
        if (!source.available) return@withLock null
        val now = clock.now().toEpochMilli()
        val (fetchedAt, triedAt) = store.remoteTimes()
        if (now - fetchedAt in 0 until MIN_INTERVAL_MS || now - triedAt in 0 until RETRY_MS) return@withLock null
        store.setRemoteTried(now)
        val values = try {
            withTimeout(CALL_TIMEOUT_MS) { source.fetch() }
        } catch (e: TimeoutCancellationException) {
            Diagnostics.record("remote.fetch", e)
            return@withLock null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Diagnostics.record("remote.fetch", e)
            return@withLock null
        }
        val before = current()
        store.setRemote(RemoteFlags.encode(values), now)
        current().takeIf { it != before }
    }

    companion object {
        const val MIN_INTERVAL_MS = 12L * 60 * 60 * 1000
        internal const val RETRY_MS = 60L * 60 * 1000
        private const val CALL_TIMEOUT_MS = 30_000L

        /** Опреснява и прилага промяна, която не е само на екрана: темите за незабавните известия. */
        suspend fun refreshAndApply(context: Context, c: AppContainer) {
            val before = c.settings.current().remote.push
            val changed = c.remote.refresh() ?: return
            if (changed.push != before) runCatching { PushTopicSync.syncOrSchedule(context, c) }.logFailure("remote.push-topics")
        }
    }
}

/**
 * Настройките за украсата, прочетени при отварянето на приложението: нова стойност важи от следващото
 * отваряне, за да не се смени темата пред очите на читателя.
 */
val LocalRemoteLook = staticCompositionLocalOf { RemoteFlags.DEFAULT }
