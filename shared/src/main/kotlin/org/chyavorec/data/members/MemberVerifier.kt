package org.chyavorec.data.members

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.chyavorec.core.AppClock
import org.chyavorec.core.AppError
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.Outcome
import org.chyavorec.data.http.HttpFetcher
import java.time.Instant
import java.time.LocalDate

/*
 * „Проверка на членска карта“ — режимът за служителите на читалището (етап 2).
 * Служителят влиза с код от CHITALIUM (Настройки → Проверяващи; 16 знака, напр. 7K3M-Q9TX-2RWD-HB4P)
 * и получава токен (180 дни) и ключовете за проверка без интернет (до keysValidUntil, 30 дни).
 * Мостът: POST v1/verifier/login, GET v1/verifier/keys, POST v1/verifier/check
 * (site-yavorec, api/_lib/members/service.js).
 *
 * Поверителност: проверяващият вижда име, членски №, статус и внос — нищо от това (нито кодът за
 * вход, нито токенът, нито съдържанието на QR кода) не се записва в дневника или в статистика.
 */

@Serializable
data class VerifierInfo(val id: String, val name: String)

/** Сесията на служителя — шифрована на устройството ([VerifierSessionStore]), отделно от тази на члена. */
@Serializable
data class VerifierSession(
    val accessToken: String,
    val verifier: VerifierInfo,
    /** Името на читалището (за показване). */
    val organization: String = "",
    val keys: VerifierKeys,
    /** До кога (ISO) ключовете важат без връзка. */
    val keysValidUntil: String,
) {
    val keysValidUntilMillis: Long
        get() = runCatching { Instant.parse(keysValidUntil).toEpochMilli() }.getOrDefault(0L)

    fun keysUsable(nowMillis: Long): Boolean = keysValidUntilMillis > nowMillis
}

interface VerifierSessionStore {
    suspend fun load(): VerifierSession?
    /** Последното [load] е спряло на временна грешка (Keystore) — сесията е цяла и следващото може да я прочете. */
    suspend fun unreadableNow(): Boolean = false
    suspend fun save(session: VerifierSession)
    suspend fun clear()
}

/** Само в паметта — за тестовете. */
class InMemoryVerifierSessionStore : VerifierSessionStore {
    @Volatile private var value: VerifierSession? = null
    override suspend fun load() = value
    override suspend fun save(session: VerifierSession) { value = session }
    override suspend fun clear() { value = null }
}

/** Членът, както го вижда проверяващият (от моста — текущото състояние; без връзка — от кода). */
data class VerifiedMember(
    val memberNumber: String,
    val fullName: String,
    /** `regular` | `supporting` | `collective` (от кода; онлайн — `null`, има [kindText]). */
    val kind: String?,
    /** Видът с думи от моста (онлайн). */
    val kindText: String?,
    val active: Boolean,
    val duesYear: Int,
    val duesPaid: Boolean,
    val overdueYears: List<Int> = emptyList(),
)

/** Откъде е отговорът: от моста (текущото състояние по регистъра) или от самия код (данни към издаването му). */
enum class CheckSource { ONLINE, OFFLINE }

enum class InvalidReason {
    /** Не е членска карта на читалището или кодът е подправен. */
    NOT_A_CARD,
    /** Срокът на кода е минал. */
    EXPIRED,
    /** Членът вече не е в регистъра на електронната карта (оттеглено съгласие или отписан). */
    NOT_MEMBER,
    /** Кодът е с ключове, които телефонът няма (сменени) — а връзка няма. */
    UNKNOWN_KEY,
}

/** Резултатът от една проверка. */
sealed interface CardCheck {
    data class Valid(
        val member: VerifiedMember,
        /** Жив код (минути) или офлайн пропуск (дни). */
        val live: Boolean,
        /** Кога е издаден кодът. */
        val issuedAtMillis: Long?,
        /** Към кога са показаните данни: онлайн — снимката на регистъра; без връзка — издаването на кода. */
        val dataAsOfMillis: Long?,
        val source: CheckSource,
    ) : CardCheck

    data class Invalid(val reason: InvalidReason, val source: CheckSource) : CardCheck

    /** Няма връзка, а ключовете за проверка без интернет са изтекли — нужна е връзка. */
    data object KeysExpired : CardCheck
}

@Serializable
private data class CodeBody(val code: String)

@Serializable
private data class QrBody(val qr: String)

@Serializable
internal data class VerifierLoginDto(
    val accessToken: String,
    val verifier: VerifierInfo,
    val organization: String = "",
    val keys: VerifierKeys,
    val keysValidUntil: String,
)

@Serializable
internal data class VerifierKeysDto(
    val verifier: VerifierInfo? = null,
    val organization: String? = null,
    val keys: VerifierKeys,
    val keysValidUntil: String,
)

@Serializable
internal data class CheckMemberDto(
    val memberNumber: String,
    val fullName: String,
    val kindText: String? = null,
    val status: String = "",
    val statusText: String? = null,
    val duesYear: Int = 0,
    val duesStatus: String = "",
    val overdueYears: List<Int> = emptyList(),
)

@Serializable
internal data class CheckDto(
    val valid: Boolean,
    val live: Boolean = false,
    val issuedAt: String? = null,
    val member: CheckMemberDto? = null,
    val generated: String? = null,
    val reason: String? = null,
)

/** HTTP клиент на маршрутите за проверяващи. Без HTTP кеш; кодът — само в тялото на заявката. */
class MemberVerifierClient(private val http: HttpFetcher, baseUrl: String) {
    private val api = baseUrl.trimEnd('/')
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    internal suspend fun login(code: String): Outcome<VerifierLoginDto> =
        post("/v1/verifier/login", json.encodeToString(CodeBody.serializer(), CodeBody(code)), null, VerifierLoginDto.serializer())

    internal suspend fun keys(token: String): Outcome<VerifierKeysDto> =
        when (val r = http.get(api + "/v1/verifier/keys", mapOf("Authorization" to "Bearer $token", "Cache-Control" to "no-store"))) {
            is Outcome.Failure -> r
            is Outcome.Success -> decode(r.value.text(), VerifierKeysDto.serializer())
        }

    internal suspend fun check(token: String, qr: String): Outcome<CheckDto> =
        post("/v1/verifier/check", json.encodeToString(QrBody.serializer(), QrBody(qr)), token, CheckDto.serializer())

    private suspend fun <T> post(path: String, body: String, token: String?, serializer: KSerializer<T>): Outcome<T> {
        val headers = buildMap {
            put("Cache-Control", "no-store")
            if (token != null) put("Authorization", "Bearer $token")
        }
        return when (val r = http.postJson(api + path, body, headers)) {
            is Outcome.Failure -> r
            is Outcome.Success -> {
                val reply = r.value
                // 401 — грешен код / спрян достъп; 429 + Retry-After; 503 — данните още не са качени.
                if (!reply.isSuccessful) {
                    Outcome.Failure(HttpFetcher.mapHttpError(reply.code, reply.retryAfter, HttpFetcher.errorCode(reply.body)))
                } else decode(reply.body, serializer)
            }
        }
    }

    private fun <T> decode(text: String, serializer: KSerializer<T>): Outcome<T> =
        runCatching { json.decodeFromString(serializer, text) }
            .fold({ Outcome.Success(it) }, { Outcome.Failure(AppError.Parse("members verifier api")) })
}

/**
 * Входът на служителя, ключовете и проверката на кодовете. [organizationCode] — кодът на читалището в
 * адреса на моста (`yavorec`): с него е AAD-ът на шифъра и полето `o` в кода.
 *
 * Проверката: с връзка — мостът (`check`, текущото състояние по регистъра, вкл. оттеглено съгласие);
 * без връзка или при грешка на моста — самият код с ключовете ([Chm2]), докато те важат.
 * 401 от моста (служителят е махнат в CHITALIUM или кодът му е сменен) изтрива сесията и ключовете.
 */
class MemberVerifierRepository(
    private val client: MemberVerifierClient,
    private val store: VerifierSessionStore,
    private val clock: AppClock,
    private val organizationCode: String,
) {
    private val lock = Mutex()
    private val _session = MutableStateFlow<VerifierSession?>(null)
    @Volatile private var loaded = false

    /** Влезлият служител (или `null`). Първо [ensureLoaded]. */
    val session: StateFlow<VerifierSession?> = _session.asStateFlow()

    /** Сесията от диска — веднъж за процеса; започнатото четене стига докрай, а след временна грешка се повтаря. */
    suspend fun ensureLoaded(): VerifierSession? {
        if (!loaded) lock.withLock {
            if (!loaded) withContext(NonCancellable) {
                _session.value = runCatching { store.load() }
                    .onFailure { e -> Diagnostics.note("members.verifier-store", e.javaClass.name) }
                    .getOrNull()
                loaded = _session.value != null || !store.unreadableNow()
            }
        }
        return _session.value
    }

    /** Вход с кода. Непълен код — без заявка (не харчи опитите, които мостът брои). */
    suspend fun login(rawCode: String): Outcome<Unit> {
        val code = normalizeCode(rawCode)
        if (!isCodeComplete(code)) return Outcome.Failure(AppError.Unauthorized)
        return when (val r = client.login(code)) {
            is Outcome.Failure -> r
            is Outcome.Success -> {
                val d = r.value
                save(VerifierSession(d.accessToken, d.verifier, d.organization, d.keys, d.keysValidUntil))
                Outcome.Success(Unit)
            }
        }
    }

    /**
     * Нови ключове (при всяко отваряне на режима, ако има връзка). 401 — достъпът е спрян: сесията и
     * ключовете се изтриват. Мрежова или временна грешка — старите ключове остават.
     */
    suspend fun refreshKeys(): Outcome<Unit> {
        val s = ensureLoaded() ?: return Outcome.Failure(AppError.Unauthorized)
        return when (val r = client.keys(s.accessToken)) {
            is Outcome.Success -> {
                val d = r.value
                lock.withLock {
                    val current = _session.value
                    if (current != null && current.accessToken == s.accessToken) {
                        val next = current.copy(
                            verifier = d.verifier ?: current.verifier,
                            organization = d.organization ?: current.organization,
                            keys = d.keys,
                            keysValidUntil = d.keysValidUntil,
                        )
                        store.save(next)
                        _session.value = next
                    }
                }
                Outcome.Success(Unit)
            }
            is Outcome.Failure -> {
                if (r.error == AppError.Unauthorized) revoked(s)
                r
            }
        }
    }

    /** Изход: токенът и ключовете се изтриват от телефона (мостът няма какво да прекрати). */
    suspend fun signOut() = withContext(NonCancellable) {
        ensureLoaded()
        lock.withLock {
            store.clear()
            _session.value = null
            loaded = true
        }
    }

    /**
     * Проверка на сканиран код. `Failure(Unauthorized)` — няма сесия или достъпът е спрян (сесията е
     * изтрита); иначе винаги резултат: онлайн, а при липса на връзка/грешка на моста — без интернет.
     */
    suspend fun check(scanned: String): Outcome<CardCheck> {
        val s = ensureLoaded() ?: return Outcome.Failure(AppError.Unauthorized)
        val qr = scanned.trim()
        // Друг QR (адрес, книга) не отива до моста — и без връзка е ясно, че не е карта.
        if (!Chm2.looksLike(qr)) return Outcome.Success(CardCheck.Invalid(InvalidReason.NOT_A_CARD, CheckSource.OFFLINE))
        return when (val r = client.check(s.accessToken, qr)) {
            is Outcome.Success -> Outcome.Success(fromBridge(r.value))
            is Outcome.Failure -> {
                if (r.error == AppError.Unauthorized) {
                    revoked(s)
                    return r
                }
                var result = verifyOffline(s, qr)
                // Сменени ключове, а мостът е отговорил (не е мрежа) — нови ключове и пак.
                if (result is CardCheck.Invalid && result.reason == InvalidReason.UNKNOWN_KEY && r.error != AppError.Network) {
                    if (refreshKeys() is Outcome.Success) _session.value?.let { result = verifyOffline(it, qr) }
                }
                if (_session.value == null) Outcome.Failure(AppError.Unauthorized) else Outcome.Success(result)
            }
        }
    }

    /** Проверката без интернет — само докато ключовете важат. */
    fun verifyOffline(session: VerifierSession, qr: String): CardCheck {
        val now = clock.now().toEpochMilli()
        if (!session.keysUsable(now)) return CardCheck.KeysExpired
        return when (val r = Chm2.verify(qr, session.keys, organizationCode, now / 1000)) {
            is Chm2Result.Valid -> {
                val p = r.payload
                CardCheck.Valid(
                    member = VerifiedMember(
                        memberNumber = p.n.toString(), fullName = p.nm, kind = p.k.ifBlank { null }, kindText = null,
                        active = activeOn(clock.today(), active = p.ac == 1, duesYear = p.y, duesPaid = p.dp == 1),
                        duesYear = p.y, duesPaid = p.dp == 1,
                    ),
                    live = p.live,
                    issuedAtMillis = p.iat * 1000,
                    dataAsOfMillis = p.iat * 1000,
                    source = CheckSource.OFFLINE,
                )
            }
            is Chm2Result.Rejected -> CardCheck.Invalid(
                when (r.error) {
                    Chm2Error.EXPIRED -> InvalidReason.EXPIRED
                    Chm2Error.UNKNOWN_KEY -> InvalidReason.UNKNOWN_KEY
                    else -> InvalidReason.NOT_A_CARD
                },
                CheckSource.OFFLINE,
            )
        }
    }

    private fun fromBridge(d: CheckDto): CardCheck {
        val m = d.member
        if (!d.valid || m == null) {
            val reason = when (d.reason) {
                "expired" -> InvalidReason.EXPIRED
                "not_member" -> InvalidReason.NOT_MEMBER
                else -> InvalidReason.NOT_A_CARD
            }
            return CardCheck.Invalid(reason, CheckSource.ONLINE)
        }
        return CardCheck.Valid(
            member = VerifiedMember(
                memberNumber = m.memberNumber, fullName = m.fullName, kind = null, kindText = m.kindText?.ifBlank { null },
                active = m.status == "active", duesYear = m.duesYear, duesPaid = m.duesStatus == "paid", overdueYears = m.overdueYears,
            ),
            live = d.live,
            issuedAtMillis = d.issuedAt?.let(::parseMillis),
            dataAsOfMillis = d.generated?.let(::parseMillis),
            source = CheckSource.ONLINE,
        )
    }

    private suspend fun revoked(old: VerifierSession) = lock.withLock {
        if (_session.value?.accessToken == old.accessToken) {
            store.clear()
            _session.value = null
        }
    }

    private suspend fun save(s: VerifierSession) = lock.withLock {
        store.save(s)
        _session.value = s
        loaded = true
    }

    companion object {
        /** Дължината на кода от CHITALIUM (Crockford base32, ~80 бита). */
        const val CODE_LENGTH = 16

        /** Както в моста: главни букви, без тирета, интервали и всичко освен латински букви и цифри. */
        fun normalizeCode(raw: String): String = raw.uppercase().filter { it in '0'..'9' || it in 'A'..'Z' }

        fun isCodeComplete(normalized: String): Boolean = normalized.length == CODE_LENGTH

        /**
         * Активно ли е членството на [today] по код, издаден през [duesYear]. Правилото е на регистъра (`statusOf`
         * в моста): активен е платилият за миналата година или приетият тази. Кодът е за годината на издаването си,
         * затова след Нова година решава вносът в него, а не миналогодишният статус.
         */
        internal fun activeOn(today: LocalDate, active: Boolean, duesYear: Int, duesPaid: Boolean): Boolean =
            if (today.year == duesYear + 1) duesPaid else active

        private fun parseMillis(iso: String): Long? = runCatching { Instant.parse(iso).toEpochMilli() }.getOrNull()
    }
}
