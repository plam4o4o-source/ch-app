package org.chyavorec.app.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.chyavorec.app.data.security.BytesCipher
import org.chyavorec.core.Diagnostics
import org.chyavorec.data.members.MemberSession
import org.chyavorec.data.members.MemberSessionStore
import java.io.File

/**
 * Сесията на члена на читалището (електронната членска карта) — шифрована с ключ от Android
 * Keystore, в отделен файл от читателската ([SecureSessionStore]): двата входа са независими.
 * ПИН-ът НЕ се пази никъде — само токените от моста. Файлът е в noBackupFilesDir (не се архивира
 * и не се прехвърля, виж backup_rules / data_extraction_rules).
 *
 * Нечетим завинаги файл (сменен ключ, повреден) се изтрива — членът влиза отново; временна грешка
 * на Keystore — без сесия сега, но файлът остава за следващото четене ([unreadableNow], [SecureFileReader]).
 */
class SecureMemberSessionStore(
    private val file: File,
    private val cipher: BytesCipher,
    /** Изчакването преди втория опит при временна грешка (тестовете подават 0). */
    retryDelayMs: Long = 300,
) : MemberSessionStore {
    private val json = Json { ignoreUnknownKeys = true }
    @Volatile private var memory: MemberSession? = null
    private val reader = SecureFileReader(file, LOG, retryDelayMs) { json.decodeFromString(MemberSession.serializer(), String(cipher.decrypt(it), Charsets.UTF_8)) }

    override suspend fun load(): MemberSession? = memory ?: reader.read()?.also { memory = it }

    override suspend fun unreadableNow(): Boolean = reader.unreadableNow()

    /**
     * Неуспешен запис (Keystore не отговаря, пълен диск) не проваля входа: сесията важи до края на
     * процеса, а старият файл (може да е на друг човек) се изтрива — после се влиза отново.
     */
    override suspend fun save(session: MemberSession) {
        memory = session
        reader.forget()
        withContext(Dispatchers.IO) {
            // Атомарно: прекъснат запис не оставя повреден файл (и изход от картата при следващото пускане).
            runCatching { file.writeAtomically(cipher.encrypt(json.encodeToString(MemberSession.serializer(), session).toByteArray(Charsets.UTF_8))) }
                .onFailure { e -> Diagnostics.note(LOG, e.javaClass.name) }
                .onFailure { file.deleteWithTemp() }
        }
    }

    override suspend fun clear() {
        memory = null
        reader.forget()
        withContext(Dispatchers.IO) { file.deleteWithTemp() }
    }

    private companion object { const val LOG = "members.session-store" }
}
