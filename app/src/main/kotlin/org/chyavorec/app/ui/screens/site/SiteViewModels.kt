package org.chyavorec.app.ui.screens.site

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.chyavorec.app.ui.RefreshOnReconnect
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.core.TrustedLinks
import org.chyavorec.data.http.FileDownloader
import org.chyavorec.data.repository.AboutStoryLoader
import org.chyavorec.data.repository.SiteRepository
import org.chyavorec.domain.about.AboutStory
import org.chyavorec.domain.model.Contacts
import org.chyavorec.domain.model.GalleryAlbum
import org.chyavorec.domain.model.SiteLink
import org.chyavorec.domain.model.SitePage

class LinksViewModel(private val repo: SiteRepository) : ViewModel(), RefreshOnReconnect {
    private val _state = MutableStateFlow(ScreenState<List<SiteLink>>())
    val state: StateFlow<ScreenState<List<SiteLink>>> = _state.asStateFlow()
    init { refresh(false) }
    fun refresh(force: Boolean = true) = viewModelScope.launch {
        _state.update { it.startRefresh() }
        val r = repo.links(force)
        _state.update { it.with(r) }
    }

    override val reconnectState: ScreenState<*> get() = _state.value
    override fun refreshOnReconnect() { refresh(false) }
}

class PageViewModel(private val url: String, private val repo: SiteRepository) : ViewModel(), RefreshOnReconnect {
    private val _state = MutableStateFlow(ScreenState<SitePage>())
    val state: StateFlow<ScreenState<SitePage>> = _state.asStateFlow()
    init { refresh(false) }
    fun refresh(force: Boolean = true) = viewModelScope.launch {
        _state.update { it.startRefresh() }
        val r = repo.page(url, force)
        _state.update { it.with(r) }
    }

    override val reconnectState: ScreenState<*> get() = _state.value
    override fun refreshOnReconnect() { refresh(false) }
}

/**
 * „За читалището“: разказът от страниците на сайта ([AboutStoryLoader] — през кеша на страниците).
 * Без връзка — каквото е в кеша (и сам се опреснява при връщане на връзката); без нищо — грешката.
 */
class AboutStoryViewModel(private val loader: AboutStoryLoader) : ViewModel(), RefreshOnReconnect {
    private val _state = MutableStateFlow(ScreenState<AboutStory>())
    val state: StateFlow<ScreenState<AboutStory>> = _state.asStateFlow()
    init { refresh(false) }
    fun refresh(force: Boolean = true) = viewModelScope.launch {
        _state.update { it.startRefresh() }
        val r = loader.load(force)
        _state.update { it.with(r) }
    }

    override val reconnectState: ScreenState<*> get() = _state.value
    override fun refreshOnReconnect() { refresh(false) }
}

/**
 * Контактите: от сайта, без връзка — последно заредените (с „Последна синхронизация“), а
 * без кеш (напр. първо пускане без интернет) — вградените [fallback] вместо грешка.
 */
class ContactsViewModel(private val repo: SiteRepository, private val fallback: Contacts) : ViewModel(), RefreshOnReconnect {
    private val _state = MutableStateFlow(ScreenState<Contacts>())
    val state: StateFlow<ScreenState<Contacts>> = _state.asStateFlow()
    init { refresh(false) }
    fun refresh(force: Boolean = true) = viewModelScope.launch {
        _state.update { it.startRefresh() }
        val r = repo.contacts(force)
        _state.update { s ->
            // refreshError — за да се опита пак при връщане на връзката (wantsReconnectRefresh).
            if (r is Outcome.Failure && s.data?.fromSite != true) ScreenState(data = fallback, loading = false, refreshError = r.error)
            else s.with(r)
        }
    }

    override val reconnectState: ScreenState<*> get() = _state.value
    override fun refreshOnReconnect() { refresh(false) }
}

/**
 * Албумите на галерията. Хранилището слива едновременните заявки и връща една и съща
 * (вече групирана) стойност на всички екрани. [load] = false — екранът не ползва албумите
 * (напр. преглед на отделни снимки по адрес) и галерията не се зарежда.
 *
 * Без никаква мрежа ([hasNetwork] = false) автоматичното зареждане не чака заявката (тя
 * виси до изтичане на timeout-а, а дотогава — скелет): веднага кешът или грешка с „Опитай
 * отново“; при връщане на връзката екранът се опреснява сам ([RefreshOnReconnect]).
 * Изричното опресняване („Опитай отново“, дърпане надолу) винаги пита мрежата — и на мрежа,
 * която системата не е потвърдила, но работи; при неуспех хранилището връща кеша.
 */
class GalleryViewModel(
    private val repo: SiteRepository,
    load: Boolean = true,
    private val hasNetwork: () -> Boolean = { true },
) : ViewModel(), RefreshOnReconnect {
    private val _state = MutableStateFlow(ScreenState<List<GalleryAlbum>>())
    val state: StateFlow<ScreenState<List<GalleryAlbum>>> = _state.asStateFlow()
    init { if (load) refresh(false) }
    fun refresh(force: Boolean = true) = viewModelScope.launch {
        _state.update { it.startRefresh() }
        val result = if (force || hasNetwork()) repo.gallery(force)
        else repo.cachedGallery()?.let { Outcome.Success(it) } ?: Outcome.Failure(AppError.Network)
        _state.update { it.with(result) }
    }

    override val reconnectState: ScreenState<*> get() = _state.value
    override fun refreshOnReconnect() { refresh(false) }
}

class DocumentsViewModel(
    private val repo: SiteRepository,
    /** Свалянето на PDF за приложение на телефона (`null` — само отваряне в браузъра). */
    private val downloader: FileDownloader? = null,
    /** Базовият адрес на сайта — свалят се само документи от него. */
    private val siteBaseUrl: String = "https://" + TrustedLinks.SITE_HOST,
) : ViewModel(), RefreshOnReconnect {
    private val _state = MutableStateFlow(ScreenState<List<org.chyavorec.domain.model.SiteDocument>>())
    val state: StateFlow<ScreenState<List<org.chyavorec.domain.model.SiteDocument>>> = _state.asStateFlow()
    init { refresh(false) }
    fun refresh(force: Boolean = true) = viewModelScope.launch {
        _state.update { it.startRefresh() }
        val r = repo.documents(force)
        _state.update { it.with(r) }
    }

    override val reconnectState: ScreenState<*> get() = _state.value
    override fun refreshOnReconnect() { refresh(false) }

    /** Документът, който се сваля за приложение за PDF, и напредъкът (`null` — неизвестен размер). */
    data class PdfDownload(val url: String, val progress: Float?)

    /** Резултатът от свалянето: файлът за отваряне — или неуспех (тогава адресът се отваря в браузъра). */
    sealed interface PdfResult {
        val url: String
        data class Ready(override val url: String, val file: java.io.File) : PdfResult
        data class Failed(override val url: String) : PdfResult
    }

    private val _download = MutableStateFlow<PdfDownload?>(null)
    val download: StateFlow<PdfDownload?> = _download.asStateFlow()
    private val _results = kotlinx.coroutines.flow.MutableSharedFlow<PdfResult>(extraBufferCapacity = 1)
    val results: kotlinx.coroutines.flow.SharedFlow<PdfResult> = _results
    private val _downloaded = MutableStateFlow<Set<String>>(emptySet())
    /** Адресите, изтеглени успешно, докато екранът е отворен — бутонът им е с отметка. */
    val downloaded: StateFlow<Set<String>> = _downloaded.asStateFlow()
    private var job: kotlinx.coroutines.Job? = null

    /**
     * „Отвори с приложение за PDF“: сваля файла в кеша (само един наведнъж), после — за
     * отваряне. [title] — името на файла, което вижда приложението (иначе — от адреса).
     */
    fun openInPdfApp(url: String, title: String? = null) {
        val d = downloader
        if (d == null || !canDownload(url)) {
            _results.tryEmit(PdfResult.Failed(url))
            return
        }
        if (job?.isActive == true) return
        _download.value = PdfDownload(url, null)
        job = viewModelScope.launch {
            try {
                val r = d.download(url, title) { p -> _download.value = PdfDownload(url, p) }
                _downloaded.update { if (r is Outcome.Success) it + url else it - url }
                _results.emit(if (r is Outcome.Success) PdfResult.Ready(url, r.value) else PdfResult.Failed(url))
            } finally {
                _download.value = null
            }
        }
    }

    /** Отказ по време на свалянето — нищо не остава в кеша. */
    fun cancelDownload() { job?.cancel() }

    /** Бутонът „Отвори с приложение за PDF“ — само за PDF от сайта ([isPdf]). */
    fun canDownload(url: String): Boolean = isPdf(url, siteBaseUrl)

    companion object {
        /** PDF от сайта на читалището (по разширението в адреса); чужд адрес — само в браузъра. */
        fun isPdf(url: String, siteBaseUrl: String): Boolean =
            TrustedLinks.isSiteUrl(url, siteBaseUrl) && url.substringBefore('#').substringBefore('?').endsWith(".pdf", ignoreCase = true)
    }
}
