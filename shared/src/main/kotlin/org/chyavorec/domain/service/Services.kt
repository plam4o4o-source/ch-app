package org.chyavorec.domain.service

import org.chyavorec.core.AppError
import org.chyavorec.core.Feature
import org.chyavorec.core.Hashing
import org.chyavorec.core.Outcome
import org.chyavorec.core.map
import org.chyavorec.domain.model.ArticleDetail
import org.chyavorec.domain.model.AuthSession
import org.chyavorec.domain.model.BookStatus
import org.chyavorec.domain.model.CatalogSnapshot
import org.chyavorec.domain.model.Contacts
import org.chyavorec.domain.model.DailyFeast
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.GalleryPhoto
import org.chyavorec.domain.model.HistoryItem
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.Membership
import org.chyavorec.domain.model.NewsArticle
import org.chyavorec.domain.model.ReaderBundle
import org.chyavorec.domain.model.ReaderMessage
import org.chyavorec.domain.model.ReaderProfile
import org.chyavorec.domain.model.ServiceCapabilities
import org.chyavorec.domain.model.SiteDocument
import org.chyavorec.domain.model.SiteLink
import org.chyavorec.domain.model.SitePage
import org.chyavorec.domain.model.SiteSearchDoc

/*
 * Интерфейси към външните източници на данни. Всяка реализация е заменяема:
 * ако утре сайтът получи JSON API или InvLib — онлайн сървър, се сменя само
 * реализацията, не и репозиториите/UI.
 */

/** Публичният каталог на библиотеката (InvLib → katalog.json). */
interface CatalogService {
    /** Връща суровия JSON текст (за кеширане) и разчетения каталог. */
    suspend fun fetchCatalog(): Outcome<Pair<String, CatalogSnapshot>>

    /**
     * Като [fetchCatalog], но ако сваленото съдържание има SHA-256 [knownHash]
     * (т.е. е същото като кешираното), не се разчита повторно и се връща `null`.
     */
    suspend fun fetchCatalogIfChanged(knownHash: String?): Outcome<Pair<String, CatalogSnapshot>?> = fetchCatalog()

    /**
     * Условно сваляне спрямо копието на диска ([known] = `null` — няма копие).
     * Непромененото съдържание (304 по ETag или същия SHA-256) не се разчита.
     * По подразбиране — чрез [fetchCatalogIfChanged] (за по-прости реализации).
     */
    suspend fun fetchCatalogConditional(known: CatalogValidators?): Outcome<CatalogFetch> =
        when (val r = fetchCatalogIfChanged(known?.hash)) {
            is Outcome.Failure -> r
            is Outcome.Success -> {
                val fetched = r.value
                if (fetched == null) Outcome.Success(CatalogFetch.Unchanged(known?.etag, known?.etagUrl))
                else {
                    val raw = fetched.first.toByteArray(Charsets.UTF_8)
                    Outcome.Success(CatalogFetch.Changed(raw, fetched.second, Hashing.sha256Hex(raw), null, null))
                }
            }
        }
}

/** Какво се знае за кешираното копие на каталога — за условна заявка. */
data class CatalogValidators(
    /** SHA-256 (hex) на суровите байтове. */
    val hash: String?,
    val etag: String? = null,
    /** Адресът, от който е [etag] (ETag-ът на една CDN не важи за друга). */
    val etagUrl: String? = null,
    /**
     * Датата `generated` на кешираното копие (ISO) — копие от по-старото място (`main`) се
     * приема само ако не е по-старо от нея. `null` — неизвестна.
     */
    val generatedOn: String? = null,
)

sealed interface CatalogFetch {
    /** Съдържанието е същото като кешираното (тялото не е четено/разчитано). */
    data class Unchanged(val etag: String?, val etagUrl: String?) : CatalogFetch

    /** Ново съдържание: суровите байтове (за диска), разчетеният каталог и SHA-256 на байтовете. */
    class Changed(
        val raw: ByteArray,
        val snapshot: CatalogSnapshot,
        val hash: String,
        val etag: String?,
        val etagUrl: String?,
    ) : CatalogFetch
}

/**
 * Резултат от условно сваляне на файл с данни (news.json, index.json): суровото
 * съдържание е същото като вече разчетеното ([Unchanged] — не се разчита отново) или
 * е ново ([Changed] — разчетената стойност и SHA-256 на суровия текст).
 */
sealed interface Fetched<out T> {
    data object Unchanged : Fetched<Nothing>

    /** [hash] = `null` — стойността не бива да се помни като „същата“ (напр. непълни данни). */
    data class Changed<T>(val value: T, val hash: String?) : Fetched<T>
}

/** Новини от chyavorec.org (/data/news.json). */
interface NewsService {
    suspend fun fetchLatest(): Outcome<List<NewsArticle>>
    suspend fun fetchArticle(article: NewsArticle): Outcome<ArticleDetail>

    /**
     * Като [fetchLatest], но ако суровият news.json има SHA-256 [knownHash] (т.е. е
     * същият като вече разчетения), не се разчита и се връща [Fetched.Unchanged].
     */
    suspend fun fetchLatestIfChanged(knownHash: String?): Outcome<Fetched<List<NewsArticle>>> =
        fetchLatest().map { Fetched.Changed(it, null) }
}

/** Събития от календара на chyavorec.org. */
interface EventsService {
    suspend fun fetchEvents(): Outcome<List<Event>>

    /**
     * Като [fetchEvents], но непромененият index.json ([knownHash]) не се разчита. [fresh] — изрично
     * опресняване: пита се сайтът, а не краткият запас в паметта (нова проява, отворена от известие).
     */
    suspend fun fetchEventsIfChanged(knownHash: String?, fresh: Boolean = false): Outcome<Fetched<List<Event>>> =
        fetchEvents().map { Fetched.Changed(it, null) }
}

/** Страници, навигация, контакти и галерия на chyavorec.org. */
interface SiteContentService {
    suspend fun discoverLinks(): Outcome<List<SiteLink>>
    suspend fun fetchPage(url: String): Outcome<SitePage>
    suspend fun fetchContacts(links: List<SiteLink>): Outcome<Contacts>
    /**
     * Работното време на библиотеката — редовете от раздела „Работно време“ на страницата
     * „Библиотека“ (различно от това на читалището в [fetchContacts]). Неразчетено — грешка.
     */
    suspend fun fetchLibraryHours(): Outcome<List<String>> = Outcome.Failure(AppError.NotFound)
    /** [news] — вече свалените новини (за албума „Новини“); `null` = свали ги сам. */
    suspend fun fetchGallery(news: List<NewsArticle>? = null): Outcome<List<GalleryPhoto>>
    suspend fun fetchDocuments(): Outcome<List<SiteDocument>>
    suspend fun fetchSearchIndex(): Outcome<List<SiteSearchDoc>>
    /** Като [fetchSearchIndex], но непромененият index.json ([knownHash]) не се разчита. */
    suspend fun fetchSearchIndexIfChanged(knownHash: String?): Outcome<Fetched<List<SiteSearchDoc>>> =
        fetchSearchIndex().map { Fetched.Changed(it, null) }
    /** [date] във формат Г-М-Д без водещи нули (както очаква сайтът). */
    suspend fun fetchFeast(date: String): Outcome<DailyFeast>
    /** Съобщенията до приложението (`/data/app-messages.json`); няма файл — [AppError.NotFound] (хранилището го прави празен списък, ако няма кеш). */
    suspend fun fetchMessages(): Outcome<List<org.chyavorec.domain.model.AppMessage>>
    /** Местните празници за украсите (`/data/app-occasions.json`); няма файл = няма празници. */
    suspend fun fetchOccasions(): Outcome<List<org.chyavorec.data.site.SiteOccasionEntry>> = Outcome.Success(emptyList())
    /** Режимът „поддръжка“ (`/data/maintenance.json`); няма файл = нищо не е спряно. */
    suspend fun fetchMaintenance(): Outcome<org.chyavorec.domain.model.SiteMaintenance> =
        Outcome.Success(org.chyavorec.domain.model.SiteMaintenance.NONE)
    /** Бързите отговори на ЯВОРА (`/javora/quick-answers.json`); няма файл = няма отговори. */
    suspend fun fetchQuickAnswers(): Outcome<List<org.chyavorec.data.site.QuickAnswer>> = Outcome.Success(emptyList())
}

/** Вход в читателския профил (InvLib — бъдещ онлайн API). */
interface AuthenticationService {
    suspend fun capabilities(): Outcome<ServiceCapabilities>
    suspend fun login(cardNumber: String, password: CharArray): Outcome<AuthSession>
    suspend fun refresh(session: AuthSession): Outcome<AuthSession>
    suspend fun logout(session: AuthSession): Outcome<Unit>
    suspend fun requestPasswordReset(cardNumber: String): Outcome<Unit>
}

/** Читателски данни (InvLib — бъдещ онлайн API). */
interface ReaderService {
    suspend fun profile(session: AuthSession): Outcome<ReaderProfile>
    suspend fun loans(session: AuthSession): Outcome<List<Loan>>
    suspend fun placeHold(session: AuthSession, inv: Long): Outcome<Unit>
    suspend fun renew(session: AuthSession, loanId: String): Outcome<Loan>
    suspend fun requestAccountDeletion(session: AuthSession): Outcome<Unit>
    /** Актуален статус на конкретен екземпляр (по-точен от katalog.json). */
    suspend fun availability(inv: Long): Outcome<BookStatus>
    /** История на четенето (най-новите първо, до 200) — само ако сървърът я поддържа. */
    suspend fun history(session: AuthSession): Outcome<List<HistoryItem>>

    /**
     * Лични съобщения от библиотеката (най-новите първо) — само ако сървърът ги поддържа.
     * По подразбиране: няма такава услуга (по-стари/демо реализации).
     */
    suspend fun messages(session: AuthSession): Outcome<List<ReaderMessage>> =
        Outcome.Failure(AppError.NotAvailable(Feature.MESSAGES))

    /** Отбелязва лично съобщение като прочетено (идемпотентно; сървърът отговаря 202). */
    suspend fun markMessageRead(session: AuthSession, messageId: String): Outcome<Unit> =
        Outcome.Failure(AppError.NotAvailable(Feature.MESSAGES))

    /**
     * „Прочетено“ за няколко лични съобщения наведнъж (capability `messagesBatchRead`).
     * По подразбиране: няма такава услуга — тогава се праща поотделно с [markMessageRead].
     */
    suspend fun markMessagesRead(session: AuthSession, messageIds: List<String>): Outcome<Unit> =
        Outcome.Failure(AppError.NotAvailable(Feature.MESSAGES))

    /**
     * Всички читателски данни с една заявка (capability `all`): профил, членство, заемания,
     * история и лични съобщения. По подразбиране: няма такава услуга (поотделни заявки).
     */
    suspend fun meAll(session: AuthSession): Outcome<ReaderBundle> =
        Outcome.Failure(AppError.NotAvailable(Feature.PROFILE))
}

/** Членство/регистрация (InvLib — бъдещ онлайн API). */
interface MembershipService {
    suspend fun membership(session: AuthSession): Outcome<Membership>
}
