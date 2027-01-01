package org.chyavorec.data.catalog

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.chyavorec.core.AppError
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.Hashing
import org.chyavorec.core.Outcome
import org.chyavorec.data.http.HttpFetcher
import org.chyavorec.domain.model.CatalogSnapshot
import org.chyavorec.domain.service.CatalogFetch
import org.chyavorec.domain.service.CatalogService
import org.chyavorec.domain.service.CatalogValidators
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap

/** SHA-256 (hex) на суровия текст на каталога (UTF-8) — за откриване на непроменено съдържание. */
internal fun katalogHash(text: String): String = katalogHash(text.toByteArray(Charsets.UTF_8))

/** SHA-256 (hex) на суровите байтове на каталога. */
internal fun katalogHash(bytes: ByteArray): String = Hashing.sha256Hex(bytes)

/**
 * Зарежда каталога от същите два адреса, които ползва и уеб страницата
 * „Електронен каталог“ на chyavorec.org (site/page-katalog.html в InvLib):
 * 1. raw.githubusercontent.com — основен път;
 * 2. cdn.jsdelivr.net — независим резервен път (друга CDN инфраструктура).
 *
 * Файлът (няколко MB) се пази само веднъж — в кеша на хранилището. Затова заявката
 * заобикаля HTTP кеша на OkHttp (`no-store`) и е ръчно условна (`If-None-Match` със
 * запазения ETag): при 304 тялото не се чете, а при същия SHA-256 — не се разчита.
 * Разчитането върви на [work], не на извикващата (главна) нишка.
 */
class GitHubCatalogService(
    private val http: HttpFetcher,
    private val urls: List<String>,
    private val work: CoroutineDispatcher = Dispatchers.Default,
    /**
     * Старото място (клон `main`), където InvLib обновява файла най-много веднъж на ден.
     * Ползва се САМО ако ВСИЧКИ основни адреси отговорят 404 (клонът `katalog` още не е
     * създаден от по-стар InvLib) — иначе мрежова грешка (или 404 само от едната CDN) би
     * върнала по-стар каталог върху по-новия. И тогава копие, по-старо от кешираното
     * ([CatalogValidators.generatedOn]), не се приема.
     */
    private val legacyUrls: List<String> = emptyList(),
    /**
     * Запазеният флаг „копията от по-старите версии вече са изтрити от HTTP кеша“ (в
     * приложението — в настройките): изтриването е еднократно, не при всяко пускане.
     */
    private val legacyCacheEvicted: LegacyCacheFlag = LegacyCacheFlag.NONE,
) : CatalogService {

    /** Еднократният флаг за изтриването на старите копия — четене и запис. */
    interface LegacyCacheFlag {
        suspend fun isSet(): Boolean
        suspend fun set()

        companion object {
            /** Без запазен флаг (тестове) — веднъж на процес. */
            val NONE = object : LegacyCacheFlag {
                override suspend fun isSet() = false
                override suspend fun set() = Unit
            }
        }
    }

    /** Отхвърленото по-старо копие на адрес: етикетът и датата му. */
    private class OlderCopy(val etag: String, val generatedOn: String)

    /**
     * Докато запазеният каталог е по-нов, за същото копие се пита само с етикета му — иначе няколкото мегабайта се теглят
     * при всяка проверка, само за да бъдат отхвърлени.
     */
    private val olderCopies = ConcurrentHashMap<String, OlderCopy>()

    /** Копията от по-старите версии (в HTTP кеша на OkHttp) — проверено/изтрито в този процес. */
    @Volatile private var httpCacheEvicted = false

    override suspend fun fetchCatalog(): Outcome<Pair<String, CatalogSnapshot>> =
        when (val r = fetchCatalogConditional(null)) {
            is Outcome.Failure -> r
            is Outcome.Success -> when (val f = r.value) {
                is CatalogFetch.Changed -> Outcome.Success(String(f.raw, Charsets.UTF_8) to f.snapshot)
                is CatalogFetch.Unchanged -> Outcome.Failure(AppError.Parse("katalog.json"))
            }
        }

    override suspend fun fetchCatalogIfChanged(knownHash: String?): Outcome<Pair<String, CatalogSnapshot>?> =
        when (val r = fetchCatalogConditional(knownHash?.let { CatalogValidators(it) })) {
            is Outcome.Failure -> r
            is Outcome.Success -> when (val f = r.value) {
                is CatalogFetch.Changed -> Outcome.Success(String(f.raw, Charsets.UTF_8) to f.snapshot)
                is CatalogFetch.Unchanged -> Outcome.Success(null)
            }
        }

    override suspend fun fetchCatalogConditional(known: CatalogValidators?): Outcome<CatalogFetch> {
        if (!httpCacheEvicted) {
            httpCacheEvicted = true
            // Файлът се тегли с no-store — копия в HTTP кеша има само от по-стари версии.
            // Веднъж изобщо (флагът) и с едно обхождане на кеша (до 30 MB) за всички адреси.
            if (!runCatching { legacyCacheEvicted.isSet() }.getOrDefault(false)) {
                http.evictFromHttpCache((urls + legacyUrls).toSet())
                runCatching { legacyCacheEvicted.set() }
            }
        }
        val primary = fetchFrom(urls, known)
        if (!primary.allNotFound || legacyUrls.isEmpty()) return primary.outcome
        val legacy = fetchFrom(legacyUrls, known, trustFirst = false)
        // По-старо копие от `main` не заменя по-новото кеширано — остава кешът (с грешката на основния адрес).
        return if (legacy.olderOnly) primary.outcome else legacy.outcome
    }

    /** [candidate] е по-стара дата от [cached] (или неразчетима при известна [cached]). */
    private fun isOlder(candidate: String, cached: String?): Boolean {
        val known = cached?.let(::isoDate) ?: return false
        val date = isoDate(candidate) ?: return true
        return date.isBefore(known)
    }

    private fun isoDate(text: String): LocalDate? = runCatching { LocalDate.parse(text.trim().take(10)) }.getOrNull()

    /** [allNotFound] — ВСИЧКИ адреси са отговорили 404 (клонът/файлът липсва навсякъде); [olderOnly] — намерено е само копие, по-старо от запазеното. */
    private class Fetched(val outcome: Outcome<CatalogFetch>, val allNotFound: Boolean = false, val olderOnly: Boolean = false)

    /** [trustFirst] — от първия адрес се приема и по-стар каталог (нарочно върнат); от останалите — не. */
    private suspend fun fetchFrom(list: List<String>, known: CatalogValidators?, trustFirst: Boolean = true): Fetched {
        var notFound = 0
        var older = false
        var lastError: AppError = AppError.Network
        for ((i, url) in list.withIndex()) {
            val rejected = olderCopies[url]?.takeIf { isOlder(it.generatedOn, known?.generatedOn) }
            val headers = buildMap {
                // no-store: без копие в HTTP кеша (файлът вече е на диска); заявката отива до сървъра.
                put("Cache-Control", "no-store")
                val etag = rejected?.etag ?: known?.etag?.takeIf { known.hash != null && known.etagUrl == url }
                if (etag != null) put("If-None-Match", etag)
            }
            when (val result = http.get(url, headers, skipBodyIfNotModified = true)) {
                is Outcome.Success -> {
                    val body = result.value
                    if (body.notModified) {
                        if (rejected != null) { // там още е същото по-старо копие
                            older = true
                            continue
                        }
                        if (known?.hash != null) return Fetched(Outcome.Success(CatalogFetch.Unchanged(body.etag ?: known.etag, url)))
                        lastError = AppError.Parse("katalog.json")
                        continue
                    }
                    val parsed: Result<CatalogFetch> = withContext(work) {
                        runCatching {
                            val hash = katalogHash(body.bytes)
                            if (known?.hash != null && hash == known.hash) CatalogFetch.Unchanged(body.etag, url)
                            else CatalogFetch.Changed(body.bytes, KatalogParser.parse(body.bytes), hash, body.etag, url)
                        }
                    }
                    val fetched = parsed.getOrNull()
                    if (fetched != null) {
                        // Резервният адрес (CDN) може да държи старо копие: по-старото не заменя кеша. Остава грешката на първия.
                        if ((i > 0 || !trustFirst) && fetched is CatalogFetch.Changed && isOlder(fetched.snapshot.generatedOn, known?.generatedOn)) {
                            older = true
                            body.etag?.let { olderCopies[url] = OlderCopy(it, fetched.snapshot.generatedOn) }
                            continue
                        }
                        olderCopies.remove(url)
                        return Fetched(Outcome.Success(fetched))
                    }
                    // Повреден/сменен katalog.json — причината остава в локалния дневник.
                    parsed.onFailure { Diagnostics.record("catalog.download", it) }
                    lastError = AppError.Parse("katalog.json")
                }
                is Outcome.Failure -> {
                    lastError = result.error
                    if (result.error == AppError.NotFound) notFound++
                }
            }
        }
        return Fetched(Outcome.Failure(lastError), allNotFound = list.isNotEmpty() && notFound == list.size, olderOnly = older)
    }
}
