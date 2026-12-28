package org.chyavorec.app.data.local

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.chyavorec.domain.model.Celebrations

/** Отделен малък DataStore: кои постижения вече са отпразнувани (ключовете на [Celebrations]). */
private val Context.celebrationsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "celebrations",
    corruptionHandler = resetOnCorruption("celebrations"),
)

/**
 * Отпразнуваните постижения — всяко конфети веднъж (голямата книга в каталога — веднъж на ден): [claim] решава и записва в една транзакция
 * (две бързи отваряния на екрана не празнуват два пъти). Само числа и години, без заглавия.
 */
class CelebrationStore(private val context: Context) {
    private val key = stringSetPreferencesKey("celebrated")

    /** Последно прочетеното или записаното — за решение в първия кадър на екран (`null` — още не е четено). */
    @Volatile var known: Set<String>? = null
        private set

    suspend fun celebrated(): Set<String> = context.celebrationsDataStore.data.map { it[key].orEmpty() }.first().also { known = it }

    /**
     * Решението на [decide] над вече отпразнуваните и записът на новите му ключове — атомарно.
     * Връща какво да се празнува сега (`null` — нищо). Грешка при четене/запис — нищо (тихо).
     */
    suspend fun claim(decide: (Set<String>) -> Celebrations.Claim): Int? {
        var result: Int? = null
        return try {
            context.celebrationsDataStore.edit { prefs ->
                val claim = decide(prefs[key].orEmpty())
                result = claim.value
                if (claim.keys.isNotEmpty() || claim.drop.isNotEmpty()) prefs[key] = prefs[key].orEmpty() - claim.drop + claim.keys
            }.also { known = it[key].orEmpty() }
            result
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    /**
     * При изход на читателя: прочетените книги и годините са негови (следващият празнува своите).
     * Останалите ([Celebrations.isDeviceKey]) са на телефона: списъкът „Искам да прочета“ и книгата за деня в каталога.
     */
    suspend fun clearReader() {
        context.celebrationsDataStore.edit { prefs ->
            val kept = prefs[key].orEmpty().filter(Celebrations::isDeviceKey).toSet()
            if (kept.isEmpty()) prefs.remove(key) else prefs[key] = kept
        }.also { known = it[key].orEmpty() }
    }

    /** Като нова инсталация (DataStore е общ за тестовете в процеса). */
    @VisibleForTesting
    suspend fun forgetAll() {
        context.celebrationsDataStore.edit { it.remove(key) }
        known = null
    }
}
