package org.chyavorec.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import java.io.IOException

/** Отделен малък DataStore: какво от членската карта вече е показано с движение (само години). */
private val Context.memberMomentsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "member-moments",
    corruptionHandler = resetOnCorruption("member-moments"),
)

/**
 * „Вече показано“ за членската карта — всяко движение е веднъж: печатът „Платено“ на новоплатена
 * година и розетките за годините членство. Пазят се само годините на печатите и броят розетки, без
 * име и номер; изчистват се при изход на члена. Грешка при четене или запис — без движение (тихо).
 */
class MemberMomentsStore(private val context: Context) {
    private val stampsKey = stringSetPreferencesKey("stamps")
    private val rosettesKey = intPreferencesKey("rosettes")

    /** Годините, чиито печати членът вече е видял; `null` — още нищо не е записвано (първо отваряне). */
    suspend fun stamps(): Set<Int>? = read()?.get(stampsKey)?.mapNotNull { it.toIntOrNull() }?.toSet()

    /** Добавя видените печати. И празен списък се записва: следващата платена година вече е „нова“. */
    suspend fun addStamps(years: Collection<Int>) = write { prefs ->
        prefs[stampsKey] = prefs[stampsKey].orEmpty() + years.map { it.toString() }
    }

    /** Колко розетки вече са избродирани пред члена (0 — никоя; при грешка — всички). */
    suspend fun rosettes(): Int {
        val prefs = read() ?: return Int.MAX_VALUE
        return prefs[rosettesKey] ?: 0
    }

    suspend fun setRosettes(count: Int) = write { it[rosettesKey] = count }

    /** Изход (или друг член): следващият вижда своите. */
    suspend fun clear() = write { it.clear() }

    private suspend fun read(): Preferences? = try {
        context.memberMomentsDataStore.data.first()
    } catch (_: IOException) {
        null
    }

    private suspend fun write(change: (MutablePreferences) -> Unit) {
        try {
            context.memberMomentsDataStore.edit { change(it) }
        } catch (_: IOException) {
            // Без запис: в най-лошия случай движението ще се покаже още веднъж.
        }
    }
}
