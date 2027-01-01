package org.chyavorec.app.data.local

import java.security.MessageDigest

/**
 * Читателският дневник при „Изход“. По подразбиране се трие с останалите лични следи (телефонът
 * може да е общ); в потвърждението на изхода читателят може да го остави. Остава и когато сесията е
 * прекратена не от него (изтекла, отказана, нечетима): бележките са само на телефона и копие няма.
 * Оставеният дневник не се вижда без вход, показва се пак след вход на СЪЩИЯ читател, а при вход на друг се трие.
 */
object KeptDiary {
    /**
     * Има ли в дневника нещо, което си заслужава да се пази: оценка или бележка. Запис „Не сега“
     * (без оценка и без бележка) не се брои — тогава изходът не пита и просто трие.
     */
    fun hasEntries(entries: List<ReadingDiaryEntity>): Boolean = entries.any { it.rating > 0 || it.note.isNotBlank() }

    /** Отпечатък на читателя за [SettingsStore.keptDiaryOwner] — номерът му не се пази в настройките. */
    fun ownerKey(readerId: String): String = fingerprint("kept-diary", readerId)

    /** При вход: дневникът е оставен от друг читател ([keptOwner]) — трие се. */
    fun clearOnSignIn(keptOwner: String?, readerId: String): Boolean = keptOwner != null && keptOwner != ownerKey(readerId)
}

/** SHA-256 отпечатък на [id] за едно нещо в настройките ([purpose]): познава се чие е, без да се пази самият номер. */
internal fun fingerprint(purpose: String, id: String): String =
    MessageDigest.getInstance("SHA-256").digest("$purpose:$id".toByteArray()).joinToString("") { "%02x".format(it) }
