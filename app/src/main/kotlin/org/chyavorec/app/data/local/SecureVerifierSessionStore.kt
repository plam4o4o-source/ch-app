package org.chyavorec.app.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.chyavorec.app.data.security.BytesCipher
import org.chyavorec.app.data.security.isUnreadableForever
import org.chyavorec.core.Diagnostics
import org.chyavorec.data.members.VerifierSession
import org.chyavorec.data.members.VerifierSessionStore
import java.io.File

/**
 * Сесията на служителя за „Проверка на членска карта“: токенът и ключовете за проверка без интернет
 * (AES ключът и публичният ключ) — шифровани с ключ от Android Keystore, в свой файл (отделно от
 * членската и от читателската сесия). Кодът за вход НЕ се пази. Файлът е в noBackupFilesDir — не се
 * архивира и не се прехвърля на друг телефон.
 *
 * Нечетим завинаги файл (сменен ключ, повреден) се изтрива — служителят влиза отново с кода; временна
 * грешка на Keystore — без сесия сега, но файлът остава.
 */
class SecureVerifierSessionStore(private val file: File, private val cipher: BytesCipher) : VerifierSessionStore {
    private val json = Json { ignoreUnknownKeys = true }
    @Volatile private var memory: VerifierSession? = null

    override suspend fun load(): VerifierSession? {
        memory?.let { return it }
        return withContext(Dispatchers.IO) {
            if (!file.exists()) return@withContext null
            runCatching { json.decodeFromString(VerifierSession.serializer(), String(cipher.decrypt(file.readBytes()), Charsets.UTF_8)) }
                // В дневника — само видът на грешката: съобщението на JSON грешка би съдържало част от токена.
                .onFailure { e -> Diagnostics.note("members.verifier-store", e.javaClass.name) }
                .onFailure { e -> if (isUnreadableForever(e)) file.delete() }
                .getOrNull()
                ?.also { memory = it }
        }
    }

    /**
     * Неуспешен запис (Keystore не отговаря, пълен диск) не проваля входа: сесията важи до края на
     * процеса, а старият файл (може да е на друг човек) се изтрива — после се влиза отново. При нови
     * ключове за същия вход старият файл остава: токенът в него е верен.
     */
    override suspend fun save(session: VerifierSession) {
        val sameLogin = memory?.accessToken == session.accessToken
        memory = session
        withContext(Dispatchers.IO) {
            // Атомарно: прекъснат запис не оставя повреден файл.
            runCatching { file.writeAtomically(cipher.encrypt(json.encodeToString(VerifierSession.serializer(), session).toByteArray(Charsets.UTF_8))) }
                .onFailure { e -> Diagnostics.note("members.verifier-store", e.javaClass.name) }
                .onFailure { if (!sameLogin) file.deleteWithTemp() }
        }
    }

    override suspend fun clear() {
        memory = null
        withContext(Dispatchers.IO) { file.deleteWithTemp() }
    }
}
