package org.chyavorec.data.members

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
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
import org.chyavorec.core.logFailure
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.domain.repository.PayloadCache
import java.time.LocalDate

/*
 * Електронна членска карта на читалището (НЕ читателската карта на библиотеката).
 * Мостът: chyavorec.org/api/members/{организация}/v1/… (site-yavorec, api/_lib/members/service.js).
 * Източникът е регистърът на членовете в CHITALIUM. Входът е отделен: членски номер + 6-цифрен ПИН.
 */

/** Сесия на член — шифрована на устройството ([MemberSessionStore]). */
@Serializable
data class MemberSession(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtMillis: Long,
    val memberNumber: String,
)

interface MemberSessionStore {
    suspend fun load(): MemberSession?
    /** Последното [load] е спряло на временна грешка (Keystore) — сесията е цяла и следващото може да я прочете. */
    suspend fun unreadableNow(): Boolean = false
    suspend fun save(session: MemberSession)
    suspend fun clear()
}

/** Само в паметта — за тестовете и когато няма шифроване. */
class InMemoryMemberSessionStore : MemberSessionStore {
    @Volatile private var value: MemberSession? = null
    override suspend fun load() = value
    override suspend fun save(session: MemberSession) { value = session }
    override suspend fun clear() { value = null }
}

/** QR код на картата: `CHM2:…` (виж [Chm2]) и до кога важи (ISO). */
@Serializable
data class MemberQr(val payload: String, val expiresAt: String) {
    val expiresAtMillis: Long? get() = runCatching { java.time.Instant.parse(expiresAt).toEpochMilli() }.getOrNull()
}

/**
 * Офлайн пропускът (`pass` от моста, 14 дни): пази се шифрован и се показва, когато няма връзка или
 * живият код е изтекъл. [savedAtMillis] — кога е получен (данните в него са към този момент).
 */
data class OfflinePass(val payload: String, val expiresAtMillis: Long, val savedAtMillis: Long) {
    fun validAt(nowMillis: Long): Boolean = expiresAtMillis > nowMillis
}

/**
 * Името на читалището от моста — `null`, ако липсва или е само вътрешният му код (напр. „yavorec“):
 * тогава екранът показва собственото си име на читалището.
 */
fun organizationNameOrNull(raw: String?): String? =
    raw?.trim()?.takeUnless { it.isEmpty() || ORGANIZATION_CODE.matches(it) }

private val ORGANIZATION_CODE = Regex("[a-z0-9_-]+")

/** Картата, както я връща мостът (`GET v1/me/card`). */
@Serializable
data class MemberCard(
    val organization: String,
    val memberNumber: String,
    val fullName: String,
    val kind: String,
    val kindText: String,
    val since: String,
    /** `active` | `inactive` */
    val status: String,
    val statusText: String,
    val duesYear: Int,
    /** `paid` | `unpaid` за [duesYear] */
    val duesStatus: String,
    /** Живият код (5 минути) — показва се, докато има връзка, и се подновява преди да изтече. */
    val qr: MemberQr? = null,
    /** Офлайн пропускът (14 дни) — виж [OfflinePass]. */
    val pass: MemberQr? = null,
    /** Кога CHITALIUM е изпратил данните (ISO). */
    val generated: String? = null,
) {
    val isActive: Boolean get() = status == "active"
    val duesPaid: Boolean get() = duesStatus == "paid"
}

@Serializable
data class DuesYear(val year: Int, val status: String, val amount: Double? = null, val paidOn: String? = null)

@Serializable
data class DuesPayment(val iban: String? = null, val holder: String? = null, val bank: String? = null, val reason: String = "")

/** Членският внос (`GET v1/me/dues`). Срокът за година Г е 31.12.Г. */
@Serializable
data class MemberDues(
    val year: Int,
    val amount: Double,
    val currency: String = "EUR",
    val deadline: String,
    /** `paid` | `unpaid` (текущата година, в срок) | `overdue` (има неплатени минали години) */
    val status: String,
    val overdueYears: List<Int> = emptyList(),
    val years: List<DuesYear> = emptyList(),
    val payment: DuesPayment = DuesPayment(),
    val generated: String? = null,
) {
    val currentYearPaid: Boolean get() = years.firstOrNull { it.year == year }?.status == "paid" || status == "paid"
}

@Serializable
private data class LoginBody(val memberNumber: String, val pin: String)

@Serializable
private data class RefreshBody(val refreshToken: String)

@Serializable
internal data class TokensDto(val accessToken: String, val refreshToken: String, val expiresIn: Long, val memberNumber: String)

/** HTTP клиент на моста. Не пази ПИН-а; без HTTP кеш (отговорите са лични — мостът връща и `no-store`). */
class MemberCardClient(private val http: HttpFetcher, baseUrl: String) {
    private val api = baseUrl.trimEnd('/')
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    internal suspend fun login(number: String, pin: String): Outcome<TokensDto> =
        post("/v1/auth/login", json.encodeToString(LoginBody.serializer(), LoginBody(number, pin)), TokensDto.serializer())

    internal suspend fun refresh(refreshToken: String): Outcome<TokensDto> =
        post("/v1/auth/refresh", json.encodeToString(RefreshBody.serializer(), RefreshBody(refreshToken)), TokensDto.serializer())

    suspend fun logout(session: MemberSession) {
        http.postJson(api + "/v1/auth/logout", json.encodeToString(RefreshBody.serializer(), RefreshBody(session.refreshToken)),
            mapOf("Authorization" to "Bearer ${session.accessToken}", "Cache-Control" to "no-store"))
    }

    suspend fun card(accessToken: String): Outcome<MemberCard> = get("/v1/me/card", accessToken, MemberCard.serializer())

    suspend fun dues(accessToken: String): Outcome<MemberDues> = get("/v1/me/dues", accessToken, MemberDues.serializer())

    private suspend fun <T> get(path: String, token: String, serializer: KSerializer<T>): Outcome<T> =
        when (val r = http.get(api + path, mapOf("Authorization" to "Bearer $token", "Cache-Control" to "no-store"))) {
            is Outcome.Failure -> r
            is Outcome.Success -> decode(r.value.text(), serializer)
        }

    private suspend fun <T> post(path: String, body: String, serializer: KSerializer<T>): Outcome<T> =
        when (val r = http.postJson(api + path, body, mapOf("Cache-Control" to "no-store"))) {
            is Outcome.Failure -> r
            is Outcome.Success -> {
                val reply = r.value
                // 429 — колко да се чака (Retry-After, 5 опита за номер на 15 минути); 503 — мостът още не е включен.
                if (!reply.isSuccessful) {
                    Outcome.Failure(HttpFetcher.mapHttpError(reply.code, reply.retryAfter, HttpFetcher.errorCode(reply.body)))
                } else decode(reply.body, serializer)
            }
        }

    private fun <T> decode(text: String, serializer: KSerializer<T>): Outcome<T> =
        runCatching { json.decodeFromString(serializer, text) }
            .fold({ Outcome.Success(it) }, { Outcome.Failure(AppError.Parse("members api")) })
}

/** Състояние на членския вход за UI. */
data class MemberCardData(val card: MemberCard?, val dues: MemberDues?, val fromCache: Boolean, val pass: OfflinePass? = null)

/**
 * Членският вход и данните на картата. Сесията е отделна от читателската ([MemberSessionStore]).
 * Изтекъл токен се подновява веднъж; ако и подновяването е отказано (отписан член, оттеглено
 * съгласие, нов ПИН) — сесията се изтрива и UI показва входа.
 * [cache] (шифрован) пази последната карта и вноса за показване без връзка — без живия QR код (важи 5 минути),
 * но с офлайн пропуска ([OfflinePass], 14 дни) — него членът показва, когато няма връзка.
 */
class MemberCardRepository(
    private val client: MemberCardClient,
    private val store: MemberSessionStore,
    private val clock: AppClock,
    private val cache: PayloadCache? = null,
    /** Където се прекратява сесията на сървъра след изход — надживява екрана; `null` — на място (тестовете). */
    private val revokeScope: CoroutineScope? = null,
) {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    /** Сесията и кешът на картата — само за кратко, никога през мрежова заявка (изходът не чака моста). */
    private val lock = Mutex()
    /** Едно подновяване наведнъж. Взима се преди [lock], никога обратното. */
    private val renewing = Mutex()
    private val _session = MutableStateFlow<MemberSession?>(null)
    @Volatile private var loaded = false

    /** Последното прочетено с [cached] — само в паметта, за първия кадър на екрана на картата. */
    @Volatile private var memory: MemberCardData? = null

    /** Последно показаните данни на влезлия член без четене от диска; `null` — няма (или е излязъл). */
    fun recent(): MemberCardData? = memory.takeIf { _session.value != null }

    /** Влезлият член (или `null`). Първо [ensureLoaded]. */
    val session: StateFlow<MemberSession?> = _session.asStateFlow()

    /**
     * Сесията от диска — веднъж за процеса. Веднъж започнато, четенето стига докрай, дори екранът, който пита,
     * да изчезне (иначе картата иска ПИН до края на процеса). След временна грешка се чете пак при следващото питане.
     */
    suspend fun ensureLoaded(): MemberSession? {
        if (!loaded) lock.withLock {
            if (!loaded) withContext(NonCancellable) {
                _session.value = runCatching { store.load() }
                    .onFailure { e -> Diagnostics.note("members.session-store", e.javaClass.name) }
                    .getOrNull()
                loaded = _session.value != null || !store.unreadableNow()
            }
        }
        return _session.value
    }

    suspend fun login(memberNumber: String, pin: String): Outcome<Unit> {
        val number = memberNumber.filter(Char::isDigit)
        if (number.isEmpty() || !PIN.matches(pin)) return Outcome.Failure(AppError.Unauthorized)
        return when (val r = client.login(number, pin)) {
            is Outcome.Failure -> r
            is Outcome.Success -> {
                lock.withLock {
                    // Нов вход (може и друг член на същия телефон) — без запазената карта на предишния.
                    forgetCached()
                    saveLocked(r.value)
                }
                Outcome.Success(Unit)
            }
        }
    }

    /**
     * Изход: сесията, картата, вносът и пропускът се изтриват веднага и докрай — дори екранът да е затворен
     * или в момента да тече подновяване. После сесията се прекратява и на сървъра, без да се чака.
     */
    suspend fun logout() = withContext(NonCancellable) {
        val s = ensureLoaded()
        lock.withLock {
            store.clear()
            _session.value = null
            loaded = true
            forgetCached()
        }
        if (s != null) revokeLater(s)
    }

    /** Прекратява [session] на сървъра; неуспехът не се показва (токените изтичат и сами). */
    private suspend fun revokeLater(session: MemberSession) {
        val scope = revokeScope
        if (scope == null) client.logout(session) else scope.launch { client.logout(session) }
    }

    suspend fun card(): Outcome<MemberCard> {
        val member = ensureLoaded()?.memberNumber
        return authorized { client.card(it) }.also { r ->
            if (r is Outcome.Success) keep(member) { c ->
                c.write(CARD_KEY, json.encodeToString(MemberCard.serializer(), r.value.copy(qr = null, pass = null)))
                // Новият пропуск замества стария; без пропуск в отговора старият остава до изтичането си.
                r.value.pass?.let { c.write(PASS_KEY, json.encodeToString(MemberQr.serializer(), it)) }
            }
        }
    }

    suspend fun dues(): Outcome<MemberDues> {
        val member = ensureLoaded()?.memberNumber
        return authorized { client.dues(it) }.also { r ->
            if (r is Outcome.Success) keep(member) { c -> c.write(DUES_KEY, json.encodeToString(MemberDues.serializer(), r.value)) }
        }
    }

    /**
     * Запазва отговора за [member]. Дошлият след изход или вход на друг член не се пази: картата на излезлия не
     * остава на телефона, а по вноса се решава [duesSettled]. Неуспешен запис (пълен диск, Keystore не отговаря)
     * не скрива отговора — само няма да го има без връзка.
     */
    private suspend fun keep(member: String?, write: suspend (PayloadCache) -> Unit) {
        val c = cache ?: return
        lock.withLock {
            if (member != null && _session.value?.memberNumber == member) runCatching { write(c) }.logFailure("members.cache")
        }
    }

    /**
     * Последният запазен внос на влезлия член казва, че [year] е платена — тогава мостът не се пита
     * пак само за напомнянето ([DuesReminder.settled]). Изчезва с кеша на картата (изход, друг член).
     */
    suspend fun duesSettled(year: Int): Boolean = cachedDues()?.let { DuesReminder.settled(it, year) } ?: false

    private suspend fun cachedDues(): MemberDues? =
        cache?.read(DUES_KEY)?.let { p -> runCatching { json.decodeFromString(MemberDues.serializer(), p.text) }.getOrNull() }

    /** Последните запазени данни (без живия QR, с офлайн пропуска) — за показване без връзка. */
    suspend fun cached(): MemberCardData? {
        val c = cache ?: return null
        val card = c.read(CARD_KEY)?.let { p -> runCatching { json.decodeFromString(MemberCard.serializer(), p.text) }.getOrNull() }
        val dues = cachedDues()
        val data = if (card == null && dues == null) null else MemberCardData(card, dues, fromCache = true, pass = offlinePass())
        if (_session.value != null) memory = data
        return data
    }

    /** Запазеният офлайн пропуск (и изтекъл — дали да се покаже, решава часовникът на екрана). */
    suspend fun offlinePass(): OfflinePass? {
        val p = cache?.read(PASS_KEY) ?: return null
        val qr = runCatching { json.decodeFromString(MemberQr.serializer(), p.text) }.getOrNull() ?: return null
        val until = qr.expiresAtMillis ?: return null
        return OfflinePass(qr.payload, until, p.savedAtMillis)
    }

    private suspend fun forgetCached() {
        memory = null
        cache?.remove(CARD_KEY)
        cache?.remove(DUES_KEY)
        cache?.remove(PASS_KEY)
    }

    /** Отговор, дошъл след изход или вход на друг член, се отхвърля — чуждата карта не бива да се покаже. */
    private suspend fun <T> authorized(call: suspend (String) -> Outcome<T>): Outcome<T> {
        val member = ensureLoaded()?.memberNumber
        val r = withRenewal(call)
        return if (r is Outcome.Success && _session.value?.memberNumber != member) Outcome.Failure(AppError.Unauthorized) else r
    }

    private suspend fun <T> withRenewal(call: suspend (String) -> Outcome<T>): Outcome<T> {
        var s = ensureLoaded() ?: return Outcome.Failure(AppError.Unauthorized)
        if (s.expiresAtMillis - EXPIRY_MARGIN_MS <= clock.now().toEpochMilli()) {
            s = when (val r = renew(s)) {
                is Outcome.Failure -> return r
                is Outcome.Success -> r.value
            }
        }
        val first = call(s.accessToken)
        if (first !is Outcome.Failure || first.error != AppError.Unauthorized) return first
        return when (val r = renew(s)) {
            is Outcome.Failure -> r
            is Outcome.Success -> call(r.value.accessToken)
        }
    }

    /**
     * Подновяване. При отказ (401 — отписан член, оттеглено съгласие, нов ПИН) сесията и кешът се
     * изтриват; при мрежова грешка или временна грешка на моста сесията остава (грешката се връща).
     * Излезе ли членът, докато мостът отговаря, новата сесия не се записва — прекратява се и на сървъра.
     */
    private suspend fun renew(old: MemberSession): Outcome<MemberSession> = renewing.withLock {
        val current = _session.value ?: return@withLock Outcome.Failure(AppError.Unauthorized) // междувременно изход
        if (current.accessToken != old.accessToken) return@withLock sameMember(current, old) // друг вече я поднови
        when (val r = client.refresh(old.refreshToken)) {
            // Старият токен е изхарчен — новият се записва, дори питащият екран вече да е затворен.
            is Outcome.Success -> withContext(NonCancellable) {
                val saved = lock.withLock { if (_session.value?.accessToken == old.accessToken) saveLocked(r.value) else null }
                if (saved != null) return@withContext Outcome.Success(saved)
                revokeLater(r.value.toSession())
                Outcome.Failure(AppError.Unauthorized)
            }
            is Outcome.Failure -> {
                if (r.error == AppError.Unauthorized) withContext(NonCancellable) {
                    lock.withLock {
                        if (_session.value?.accessToken == old.accessToken) {
                            store.clear()
                            _session.value = null
                            forgetCached()
                        }
                    }
                }
                r
            }
        }
    }

    /** Подновената междувременно сесия — само ако е на същия член (заявката на предишния не се повтаря от името на друг). */
    private fun sameMember(current: MemberSession, old: MemberSession): Outcome<MemberSession> =
        if (current.memberNumber == old.memberNumber) Outcome.Success(current) else Outcome.Failure(AppError.Unauthorized)

    private fun TokensDto.toSession() =
        MemberSession(accessToken, refreshToken, clock.now().toEpochMilli() + expiresIn * 1000, memberNumber)

    /** Под [lock]. */
    private suspend fun saveLocked(t: TokensDto): MemberSession {
        val s = t.toSession()
        store.save(s)
        _session.value = s
        loaded = true
        return s
    }

    companion object {
        private val PIN = Regex("^\\d{6}$")
        private const val EXPIRY_MARGIN_MS = 60_000L
        internal const val CARD_KEY = "members:card"
        internal const val DUES_KEY = "members:dues"
        internal const val PASS_KEY = "members:pass"
    }
}

/**
 * Напомняне за членския внос: срокът е 31.12 на годината. От 1 декември, ако вносът за текущата
 * година не е платен — едно известие годишно (и още едно от 20 декември, ако пак не е платен).
 */
object DuesReminder {
    /** Второто напомняне — от този ден на декември. */
    const val SECOND_FROM_DAY = 20

    /**
     * Най-много колко напомняния може да има към [today] (без данните за вноса): 0 извън декември,
     * 1 до 19 декември, 2 от 20-ти. По него фоновата задача решава дали изобщо да пита моста.
     */
    fun stepFor(today: LocalDate): Int = when {
        today.monthValue != 12 -> 0
        today.dayOfMonth >= SECOND_FROM_DAY -> 2
        else -> 1
    }

    /** Вносът за [year] е платен — за тази година няма повече какво да се напомня. */
    fun settled(dues: MemberDues, year: Int): Boolean = dues.year == year && dues.currentYearPaid

    /** Кое напомняне (1 или 2) се дължи днес, или `null`. [sent] — колко напомняния вече са пратени за [MemberDues.year]. */
    fun due(dues: MemberDues, today: LocalDate, sent: Int): Int? {
        if (dues.currentYearPaid || today.year != dues.year) return null
        val step = stepFor(today)
        return if (step > 0 && sent < step) step else null
    }
}

/**
 * Колко време е валиден QR кодът. Мостът казва до кога ([MemberQr.expiresAt], обикновено 5 минути);
 * ако часовникът на телефона е разминат с този на моста (срокът е минал или е твърде далеч),
 * се приема обичайният срок от получаването — така кодът не изчезва веднага, нито остава с часове.
 */
object MemberQrTiming {
    const val DEFAULT_LIFETIME_MS = 5 * 60_000L
    private const val MAX_LIFETIME_MS = 10 * 60_000L
    /** Новият код се иска толкова преди изтичането на стария. */
    const val RENEW_BEFORE_MS = 45_000L
    private const val MIN_RENEW_AFTER_MS = 15_000L

    fun lifetimeMillis(expiresAt: String, nowMillis: Long): Long {
        val until = runCatching { java.time.Instant.parse(expiresAt).toEpochMilli() }.getOrNull() ?: return DEFAULT_LIFETIME_MS
        val left = until - nowMillis
        return if (left in 1..MAX_LIFETIME_MS) left else DEFAULT_LIFETIME_MS
    }

    /** След колко време от получаването да се поиска нов код (преди изтичането, но не веднага). */
    fun renewAfterMillis(lifetimeMillis: Long): Long =
        (lifetimeMillis - RENEW_BEFORE_MS).coerceAtLeast(minOf(MIN_RENEW_AFTER_MS, lifetimeMillis / 2))
}
