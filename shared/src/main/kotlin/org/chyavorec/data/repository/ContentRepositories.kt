package org.chyavorec.data.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import org.chyavorec.core.AppClock
import org.chyavorec.core.AppError
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.Hashing
import org.chyavorec.core.Outcome
import org.chyavorec.core.Timings
import org.chyavorec.core.timingResult
import org.chyavorec.core.map
import org.chyavorec.core.Synced
import org.chyavorec.domain.model.ArticleDetail
import org.chyavorec.domain.model.ArticleKeys
import org.chyavorec.domain.model.Contacts
import org.chyavorec.domain.model.DailyFeast
import org.chyavorec.data.site.QuickAnswer
import org.chyavorec.data.site.SiteOccasionEntry
import org.chyavorec.data.site.SiteOccasionsParser
import org.chyavorec.domain.occasion.SiteOccasion
import org.chyavorec.domain.model.SiteDocument
import org.chyavorec.domain.model.SiteSearchDoc
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventCalendar
import org.chyavorec.domain.model.GalleryAlbum
import org.chyavorec.domain.model.GalleryPhoto
import org.chyavorec.domain.model.NewsArticle
import org.chyavorec.domain.model.SiteLink
import org.chyavorec.domain.model.SitePage
import org.chyavorec.domain.model.DocumentKind
import org.chyavorec.domain.model.SiteMaintenance
import org.chyavorec.domain.repository.PayloadCache
import org.chyavorec.domain.service.EventsService
import org.chyavorec.domain.service.Fetched
import org.chyavorec.domain.service.NewsService
import org.chyavorec.domain.service.SiteContentService

private const val FIVE_MINUTES = 5 * 60 * 1000L
private const val ONE_HOUR = 60 * 60 * 1000L
private const val TEN_MINUTES = 10 * 60 * 1000L
private const val SIX_HOURS = 6 * ONE_HOUR
private const val TWELVE_HOURS = 12 * ONE_HOUR
private const val ONE_DAY = 24 * ONE_HOUR

internal fun cacheKey(prefix: String, value: String): String =
    prefix + Hashing.hex(Hashing.sha256(value.toByteArray()), 12)

class NewsRepository(
    private val service: NewsService,
    private val cache: PayloadCache,
    private val clock: AppClock,
    private val work: CoroutineDispatcher = Dispatchers.Default,
) {
    private val list = CachedResource(cache, "news:list", ListSerializer(NewsArticle.serializer()), clock, FIVE_MINUTES, work)

    suspend fun cached(): Synced<List<NewsArticle>>? = list.cached()

    /** Непромененият news.json (същият SHA-256) не се разчита — само се отбелязва времето. */
    suspend fun latest(force: Boolean = false): Outcome<Synced<List<NewsArticle>>> =
        list.loadIfChanged(force) { hash -> Timings.measure(Timings.Work.NEWS, { it.timingResult() }) { service.fetchLatestIfChanged(hash) } }

    suspend fun article(article: NewsArticle, force: Boolean = false): Outcome<Synced<ArticleDetail>> =
        CachedResource(cache, cacheKey("news:article:", article.url), ArticleDetail.serializer(), clock, ONE_HOUR, work)
            .load(force) { service.fetchArticle(article) }

    /** По идентификатор или по публичния адрес (/news/<slug>, нормализиран — [ArticleKeys]) — за вътрешните връзки. */
    suspend fun find(id: String): NewsArticle? = list.cached()?.data?.let { l ->
        l.firstOrNull { it.id == id } ?: l.firstOrNull { ArticleKeys.matches(it.id, it.url, id) }
    }
}

/**
 * Събитията от календара на сайта. Кешът пази проявите с истинските им дати (текущата и, от
 * октомври, следващата година); миналите се махат при всяко четене ([EventCalendar.current]) —
 * и стар кеш, прочетен в новата година, не връща отминали прояви. Нищо не се „превърта“.
 */
class EventsRepository(
    private val service: EventsService,
    cache: PayloadCache,
    private val clock: AppClock,
    work: CoroutineDispatcher = Dispatchers.Default,
    /**
     * Целият календар (и с миналите), току-що потвърден от сайта, и предишният (`null` — същият
     * или неизвестен) — за звънчетата на преместени и отпаднали прояви. Не се вика при грешка, от
     * кеша и при непълни данни (следващата година временно не се е изтеглила). Вика се преди
     * записа в кеша: прекъсване по средата го повтаря при следващото опресняване. Не бива да
     * чака [events].
     */
    private val onFresh: (suspend (fresh: List<Event>, previous: List<Event>?) -> Unit)? = null,
) {
    // Нов ключ: старият кеш („events:list“) е с „превъртени“ дати и позиционни id — не се чете като текущ.
    private val list = CachedResource(cache, "events:v2", ListSerializer(Event.serializer()), clock, FIVE_MINUTES, work)

    /** Кешът от по-стара версия — само за преназначаването на старите напомняния и преки пътища. */
    private val legacy = CachedResource(cache, LEGACY_KEY, ListSerializer(Event.serializer()), clock, FIVE_MINUTES, work)

    suspend fun cached(): Synced<List<Event>>? = list.cached()

    /** Актуалните прояви (без миналите), подредени. */
    suspend fun events(force: Boolean = false): Outcome<Synced<List<Event>>> =
        when (val r = list.loadIfChanged(force) { hash ->
            Timings.measure(Timings.Work.EVENTS, { it.timingResult() }) { service.fetchEventsIfChanged(hash, fresh = force) }.also { confirmed(it) }
        }) {
            is Outcome.Failure -> r
            is Outcome.Success -> Outcome.Success(r.value.map { current(it) })
        }

    private suspend fun confirmed(r: Outcome<Fetched<List<Event>>>) {
        val listener = onFresh ?: return
        val fetched = (r as? Outcome.Success)?.value ?: return
        val cached = list.cached()?.data
        try {
            when (fetched) {
                // Без хеш — непълни данни.
                is Fetched.Changed -> if (fetched.hash != null) listener(fetched.value, cached)
                Fetched.Unchanged -> if (cached != null) listener(cached, null)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Diagnostics.record("events.fresh", e)
        }
    }

    /** Актуалните прояви само от кеша (без мрежа) или `null`. */
    suspend fun cachedCurrent(): Synced<List<Event>>? = list.cached()?.map { current(it) }

    /** Старото име на [cachedCurrent] (търсенето още го ползва) — вече нищо не се „превърта“. */
    suspend fun cachedRolled(): Synced<List<Event>>? = cachedCurrent()

    private fun current(events: List<Event>): List<Event> = EventCalendar.current(events, clock.today())

    /** Проявата по стабилния ѝ ключ ([org.chyavorec.domain.model.EventKeys]); стар позиционен id — `null`. */
    suspend fun find(id: String): Event? = cachedCurrent()?.data?.firstOrNull { it.id == id }

    /** Предстоящите и текущите (от днес нататък), подредени по дата и час — независимо от реда на входа. */
    fun upcoming(events: List<Event>): List<Event> = current(events)

    /** Проявите от кеша на по-стара версия (дати „превъртени“ — валидни са денят и месецът) или `null`. */
    suspend fun legacyCached(): List<Event>? = runCatching { legacy.cached()?.data }.getOrNull()

    /** Старият кеш вече не трябва (преназначаването е минало). */
    suspend fun dropLegacyCache() {
        runCatching { legacy.clear() }
    }

    private companion object {
        const val LEGACY_KEY = "events:list"
    }
}


class SiteRepository(
    private val service: SiteContentService,
    private val cache: PayloadCache,
    private val clock: AppClock,
    /** Източник на вече свалените новини за албума „Новини“ (без повторно теглене). */
    private val news: NewsRepository? = null,
) {
    // Навигацията, контактите, документите и страниците се менят рядко — 6 ч.; галерията (10+ страници) — 12 ч.
    private val links = CachedResource(cache, "site:links", ListSerializer(SiteLink.serializer()), clock, SIX_HOURS)
    private val gallery = CachedResource(cache, "site:gallery", ListSerializer(GalleryPhoto.serializer()), clock, TWELVE_HOURS)
    private val contacts = CachedResource(cache, "site:contacts", Contacts.serializer(), clock, SIX_HOURS)
    private val libraryHoursCache = CachedResource(cache, "site:library-hours", ListSerializer(String.serializer()), clock, SIX_HOURS)
    private val documents = CachedResource(cache, "site:documents", ListSerializer(SiteDocument.serializer()), clock, SIX_HOURS)
    private val index = CachedResource(cache, "site:index", ListSerializer(SiteSearchDoc.serializer()), clock, ONE_HOUR)
    private val occasions = CachedResource(cache, "site:occasions", ListSerializer(SiteOccasionEntry.serializer()), clock, TWELVE_HOURS)
    // Бързите отговори в търсенето — като другите файлове с данни от сайта, 12 ч.; офлайн — от кеша.
    private val quickAnswers = CachedResource(cache, "site:quick-answers", ListSerializer(QuickAnswer.serializer()), clock, TWELVE_HOURS)
    // Режимът „поддръжка“ — малък файл, 10 мин. (на сайта — с кратък CDN кеш).
    private val maintenanceCache = CachedResource(cache, "site:maintenance", SiteMaintenance.serializer(), clock, TEN_MINUTES)

    /** Последно отворените страници — за да остане стойността им в паметта (вж. [CachedResource]). */
    private val pages = object : LinkedHashMap<String, CachedResource<SitePage>>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CachedResource<SitePage>>?) = size > RECENT_PAGES
    }

    private fun pageResource(url: String): CachedResource<SitePage> = synchronized(pages) {
        pages.getOrPut(url) { CachedResource(cache, cacheKey("site:page:", url), SitePage.serializer(), clock, SIX_HOURS) }
    }

    /** Албумите на последно върнатия списък снимки — общи за всички екрани на галерията. */
    @Volatile private var albumsMemo: Pair<List<GalleryPhoto>, List<GalleryAlbum>>? = null

    @Volatile private var oldFeastsCleared = false

    suspend fun links(force: Boolean = false): Outcome<Synced<List<SiteLink>>> = links.load(force) { service.discoverLinks() }

    /**
     * Кои страници админът е спрял ([SiteMaintenance]): от кеша до 10 мин., иначе от сайта.
     * Без връзка — последно известното; без него — нищо не е спряно (съдържанието остава достъпно).
     */
    suspend fun maintenance(force: Boolean = false): SiteMaintenance =
        (maintenanceCache.load(force) { service.fetchMaintenance() } as? Outcome.Success)?.value?.data ?: SiteMaintenance.NONE

    /** Спряна страница (или целият сайт) — [AppError.Maintenance], без старото съдържание от кеша. */
    suspend fun page(url: String, force: Boolean = false): Outcome<Synced<SitePage>> {
        if (maintenance(force).isOffUrl(url)) return Outcome.Failure(AppError.Maintenance)
        return pageResource(url).load(force) { service.fetchPage(url) }
    }

    suspend fun contacts(force: Boolean = false): Outcome<Synced<Contacts>> = contacts.load(force) {
        val l = (links(false) as? Outcome.Success)?.value?.data.orEmpty()
        when (val r = service.fetchContacts(l)) {
            // Неразчетена страница (вградените резервни данни) не заменя последно разчетените в кеша.
            is Outcome.Success -> if (r.value.fromSite) r else Outcome.Failure(AppError.Parse("contacts: page not parsed"))
            is Outcome.Failure -> r
        }
    }

    /** Контактите само от кеша (без мрежа) или `null` — напр. работното време на „Начало“. */
    suspend fun cachedContacts(): Synced<Contacts>? = contacts.cached()

    /**
     * Работното време на библиотеката (редовете от страницата „Библиотека“, 6 ч. кеш): различно от
     * това на читалището в [contacts]. Без връзка — последно запазеното.
     */
    suspend fun libraryHours(force: Boolean = false): Outcome<Synced<List<String>>> = libraryHoursCache.load(force) { service.fetchLibraryHours() }

    /** Работното време на библиотеката само от кеша (без мрежа) или `null`. */
    suspend fun cachedLibraryHours(): Synced<List<String>>? = libraryHoursCache.cached()

    /**
     * Албумите. Едновременните заявки (няколко екрана на галерията) се сливат в една, а
     * при непроменен списък снимки всички получават една и съща, вече групирана стойност.
     */
    suspend fun gallery(force: Boolean = false): Outcome<Synced<List<GalleryAlbum>>> {
        val off = maintenance(force)
        if (off.siteOff) return Outcome.Failure(AppError.Maintenance)
        return when (val r = gallery.load(force) { service.fetchGallery(newsForGallery()) }) {
            is Outcome.Failure -> r
            is Outcome.Success -> {
                // Албумът на спряна страница не се показва; ако са спрени всички — „в ремонт“.
                val shown = withoutStopped(r.value.data, off)
                if (shown.isEmpty() && r.value.data.isNotEmpty()) Outcome.Failure(AppError.Maintenance)
                else Outcome.Success(r.value.map { albumsOf(shown) })
            }
        }
    }

    /** Снимките без тези от спрени страници (същият списък, ако няма такива — за [albumsOf]). */
    private fun withoutStopped(photos: List<GalleryPhoto>, off: SiteMaintenance): List<GalleryPhoto> =
        if (off.pagesOff.isEmpty()) photos
        else photos.filterNot { it.album != GalleryAlbum.NEWS && off.isOffUrl(it.pageUrl) }

    /** Албумите само от кеша (без мрежа) или `null`. */
    suspend fun cachedGallery(): Synced<List<GalleryAlbum>>? = gallery.cached()?.map { albumsOf(it) }

    private fun albumsOf(photos: List<GalleryPhoto>): List<GalleryAlbum> {
        albumsMemo?.let { (p, a) -> if (p === photos) return a }
        return albums(photos).also { albumsMemo = photos to it }
    }

    /** Новините от кеша/мрежата на [news] (с неговия прозорец на свежест) или `null`. */
    private suspend fun newsForGallery(): List<NewsArticle>? {
        val repo = news ?: return null
        return (repo.latest(false) as? Outcome.Success)?.value?.data ?: repo.cached()?.data ?: emptyList()
    }

    /**
     * Документите („/load“) и историческите публикации („/istoricheski-publikacii“): частта на
     * спряна страница не се показва; ако не остане нищо (или е спрян целият сайт) — „в ремонт“.
     */
    suspend fun documents(force: Boolean = false): Outcome<Synced<List<SiteDocument>>> {
        val off = maintenance(force)
        if (off.siteOff) return Outcome.Failure(AppError.Maintenance)
        val r = documents.load(force) { service.fetchDocuments() }
        if (r !is Outcome.Success || off.pagesOff.isEmpty()) return r
        val docsOff = off.isOff(DOCUMENTS_PATH)
        val pubsOff = off.isOff(PUBLICATIONS_PATH)
        if (!docsOff && !pubsOff) return r
        val shown = r.value.data.filterNot { (it.kind == DocumentKind.DOCUMENT && docsOff) || (it.kind == DocumentKind.PUBLICATION && pubsOff) }
        return if (shown.isEmpty() && r.value.data.isNotEmpty()) Outcome.Failure(AppError.Maintenance) else Outcome.Success(r.value.map { shown })
    }

    suspend fun searchIndex(force: Boolean = false): Outcome<Synced<List<SiteSearchDoc>>> = index.loadIfChanged(force) { service.fetchSearchIndexIfChanged(it) }

    suspend fun cachedSearchIndex(): List<SiteSearchDoc>? = index.cached()?.data

    /**
     * Опреснява данните, от които отговарят търсенето и ЯВОРА: индексът (1 ч.) и бързите отговори (12 ч.). И двете
     * четат кеша, за да не чакат — затова при отваряне трябва да се пита и сайтът, иначе новото не стига до тях.
     */
    suspend fun refreshSearchData() {
        searchIndex(false)
        quickAnswers()
    }

    /**
     * Празникът за днес — кешира се за датата (`feast:ГГГГ-ММ-ДД`, 24 ч.), така че не се
     * тегли при всяко отваряне на началния екран и се показва и офлайн.
     */
    suspend fun feastToday(): DailyFeast? {
        val d = clock.today()
        if (!oldFeastsCleared) {
            oldFeastsCleared = true
            // Записите от предишните дни вече не трябват.
            for (back in 1L..7L) runCatching { cache.remove(feastKey(d.minusDays(back))) }
        }
        val res = CachedResource(cache, feastKey(d), DailyFeast.serializer(), clock, ONE_DAY)
        return (res.load(false) { service.fetchFeast("${d.year}-${d.monthValue}-${d.dayOfMonth}") } as? Outcome.Success)?.value?.data
    }

    private fun feastKey(date: java.time.LocalDate) = "feast:$date"

    /**
     * Местните празници от сайта за украсите (12 ч. кеш, офлайн — от кеша). Без
     * мрежа и кеш — няма местни празници, само общите от [HolidayCalendar].
     */
    suspend fun occasions(): List<SiteOccasion> {
        val entries = (occasions.load(false) { service.fetchOccasions() } as? Outcome.Success)?.value?.data
            ?: occasions.cached()?.data
            ?: return emptyList()
        return entries.mapNotNull { SiteOccasionsParser.toSiteOccasion(it) }
    }

    /**
     * Бързите отговори (12 ч. кеш). Без мрежа — последно свалените; без мрежа и кеш —
     * няма отговори (търсенето работи и без тях).
     */
    suspend fun quickAnswers(force: Boolean = false): List<QuickAnswer> =
        (quickAnswers.load(force) { service.fetchQuickAnswers() } as? Outcome.Success)?.value?.data
            ?: quickAnswers.cached()?.data
            ?: emptyList()

    /** Бързите отговори само от кеша (без мрежа) или `null`. */
    suspend fun cachedQuickAnswers(): List<QuickAnswer>? = quickAnswers.cached()?.data

    /** Местните празници само от кеша (без мрежа; `null` — няма кеш) — за първия кадър на началния екран. */
    suspend fun cachedOccasions(): List<SiteOccasion>? =
        occasions.cached()?.data?.mapNotNull { SiteOccasionsParser.toSiteOccasion(it) }

    fun albums(photos: List<GalleryPhoto>): List<GalleryAlbum> =
        photos.groupBy { it.album }.map { (name, list) -> GalleryAlbum(name, list) }
            .sortedBy { if (it.name == GalleryAlbum.NEWS) 1 else 0 }

    companion object {
        private const val RECENT_PAGES = 8
        /** Страниците на сайта с документите и с историческите публикации (за [SiteMaintenance]). */
        private const val DOCUMENTS_PATH = "/load"
        private const val PUBLICATIONS_PATH = "/istoricheski-publikacii"

        fun describe(error: AppError): String = error.toString()
    }
}

/**
 * Съобщенията от читалището. [isMember] решава дали се виждат и тези „само за членове“.
 * Файлът е публичен — филтрирането е за удобство, не за сигурност (затова админ
 * панелът предупреждава да не се пишат лични данни).
 */
class MessagesRepository(
    private val service: SiteContentService,
    cache: PayloadCache,
    private val clock: AppClock,
) {
    private val list = CachedResource(cache, "site:messages", ListSerializer(org.chyavorec.domain.model.AppMessage.serializer()), clock, TEN_MINUTES)

    /**
     * 404 от сайта: с кеш — последно запазените (с грешката за опресняването), не празен списък;
     * без кеш — няма съобщения (празен списък, който не се записва).
     */
    suspend fun messages(isMember: Boolean, force: Boolean = false): Outcome<Synced<List<org.chyavorec.domain.model.AppMessage>>> {
        val r = list.load(force) { service.fetchMessages() }
        val loaded = if (r is Outcome.Failure && r.error == AppError.NotFound) Outcome.Success(Synced(emptyList(), clock.now())) else r
        return loaded.map { synced -> synced.map { visible(it, isMember) } }
    }

    suspend fun cached(isMember: Boolean): List<org.chyavorec.domain.model.AppMessage> =
        list.cached()?.data?.let { visible(it, isMember) }.orEmpty()

    private fun visible(all: List<org.chyavorec.domain.model.AppMessage>, isMember: Boolean) =
        org.chyavorec.data.site.AppMessagesParser.visible(all, isMember, clock.now().atZone(org.chyavorec.data.site.AppMessagesParser.SOFIA).toLocalDate())
}
