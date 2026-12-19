package org.chyavorec.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.chyavorec.data.catalog.ReadingGoal
import java.security.MessageDigest
import java.time.LocalDate

/** Отделен малък DataStore: целта за годината ([ReadingGoal]) — само на телефона. */
private val Context.readingGoalDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "reading_goal",
    corruptionHandler = resetOnCorruption("reading_goal"),
)

/**
 * Целта за годината на влезлия читател: „2027=12“ за всяка година и отпечатъкът на читателя
 * (номерът не се пази). Целта е лична като читателския дневник и се държи като него:
 * - вижда я само читателят, който я е поставил (друг вход на същия телефон — нищо);
 * - при изход се трие, освен ако читателят е оставил дневника ([signOut]) — тогава остава за него;
 * - при вход на друг читател се трие ([signIn]).
 */
class ReadingGoalStore(private val context: Context) {
    private val ownerKey = stringPreferencesKey("owner")
    private val goalsKey = stringSetPreferencesKey("goals")

    /** Целите на [readerId] по години (празно — няма или са на друг читател). */
    fun goals(readerId: String): Flow<Map<Int, Int>> {
        val owner = ownerOf(readerId)
        return context.readingGoalDataStore.data
            .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
            .map { prefs -> if (prefs[ownerKey] == owner) ReadingGoal.decode(prefs[goalsKey].orEmpty()) else emptyMap() }
            .distinctUntilChanged()
    }

    /** Целта на [readerId] за [year]; целите на друг читател (ако някак са останали) се трият. */
    suspend fun set(readerId: String, year: Int, count: Int, today: LocalDate) {
        val owner = ownerOf(readerId)
        context.readingGoalDataStore.edit { prefs ->
            val current = if (prefs[ownerKey] == owner) ReadingGoal.decode(prefs[goalsKey].orEmpty()) else emptyMap()
            prefs[ownerKey] = owner
            prefs[goalsKey] = ReadingGoal.encode(ReadingGoal.prune(current + (year to ReadingGoal.clamp(count)), today))
        }
    }

    /** Премахва целта на [readerId] за [year]. */
    suspend fun remove(readerId: String, year: Int) {
        val owner = ownerOf(readerId)
        context.readingGoalDataStore.edit { prefs ->
            if (prefs[ownerKey] != owner) return@edit
            val left = ReadingGoal.decode(prefs[goalsKey].orEmpty()) - year
            if (left.isEmpty()) {
                prefs.remove(ownerKey)
                prefs.remove(goalsKey)
            } else {
                prefs[goalsKey] = ReadingGoal.encode(left)
            }
        }
    }

    /**
     * При изход: [keptFor] — читателят, оставил дневника си на телефона (тогава и целта му остава);
     * `null` — всичко се трие, както дневника.
     */
    suspend fun signOut(keptFor: String?) {
        val keep = keptFor?.let(::ownerOf)
        context.readingGoalDataStore.edit { prefs ->
            if (keep == null || prefs[ownerKey] != keep) {
                prefs.remove(ownerKey)
                prefs.remove(goalsKey)
            }
        }
    }

    /** При вход: целта на друг читател (оставена с дневника му) се трие. */
    suspend fun signIn(readerId: String) {
        val owner = ownerOf(readerId)
        context.readingGoalDataStore.edit { prefs ->
            val stored = prefs[ownerKey]
            if (stored != null && stored != owner) {
                prefs.remove(ownerKey)
                prefs.remove(goalsKey)
            }
        }
    }

    internal companion object {
        /** Отпечатък на читателя — номерът му не се пази в настройките. */
        fun ownerOf(readerId: String): String =
            MessageDigest.getInstance("SHA-256").digest(("reading-goal:" + readerId).toByteArray())
                .joinToString("") { "%02x".format(it) }
    }
}
