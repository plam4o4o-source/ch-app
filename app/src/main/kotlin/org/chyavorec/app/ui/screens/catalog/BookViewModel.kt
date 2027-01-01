package org.chyavorec.app.ui.screens.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.chyavorec.app.ui.RefreshOnReconnect
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.core.Synced
import org.chyavorec.data.catalog.CatalogSearcher
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.Contacts

class BookViewModel(private val inv: Long, private val container: org.chyavorec.app.di.AppContainer) : ViewModel(), RefreshOnReconnect {
    data class BookUi(
        val book: CatalogBook? = null,
        /** Каталогът е прочетен и книгата е потърсена в него (`book == null` — наистина я няма). */
        val loaded: Boolean = false,
        /** Каталогът не е наличен (първо пускане без връзка, уиджет/връзка преди зареждане). */
        val error: AppError? = null,
        val copies: List<CatalogBook> = emptyList(),
        val sameAuthor: List<CatalogBook> = emptyList(),
        val generatedOn: String? = null,
        val syncedAt: java.time.Instant? = null,
        val fromCache: Boolean = false,
        /** Защо последното опресняване на каталога не е успяло (за лентата — без лъжливо „няма интернет“). */
        val refreshError: AppError? = null,
        val canHold: Boolean = false,
        val liveStatus: org.chyavorec.domain.model.BookStatus? = null,
        /** Кога читателят е заявил книгата от телефона (вж. [org.chyavorec.data.repository.LibraryRepository.heldAt]). */
        val heldAt: java.time.Instant? = null,
        /** Заявката за книгата е на път. */
        val holding: Boolean = false,
    ) {
        val loading: Boolean get() = !loaded && error == null
    }

    val ui = MutableStateFlow(BookUi())
    val holdResult = MutableStateFlow<Outcome<Unit>?>(null)
    /** За „Попитай библиотеката“: контактите от сайта (кеша), иначе вградените резервни. */
    val contacts = MutableStateFlow<Contacts?>(null)

    init { load() }

    /**
     * „Опитай отново“ и връщане на връзката — ако каталогът не е бил наличен или книгата
     * я няма в него (тогава каталогът се опреснява наново, без ограничението за честота).
     */
    fun retry() {
        val u = ui.value
        if (u.loading || (u.loaded && u.book != null)) return
        load(retrying = u.loaded)
    }

    override val reconnectState: ScreenState<*>
        get() = ui.value.let { ScreenState(data = it.book, loading = it.loading, error = it.error) }

    override fun refreshOnReconnect() = retry()

    private fun load(retrying: Boolean = false) {
        ui.update { it.copy(error = null, loaded = false) }
        viewModelScope.launch {
            // През индекса в базата (без мрежа и без да се разчита целият каталог). Без
            // никакъв кеш — каталогът от мрежата; неуспехът е „няма данни“, а не „няма книга“.
            var synced = container.catalogRepository.lookupSearcher(network = false)
            if (synced == null) {
                when (val r = container.catalogRepository.catalog(false)) {
                    is Outcome.Failure -> {
                        ui.update { it.copy(error = r.error) }
                        return@launch
                    }
                    is Outcome.Success -> synced = container.catalogRepository.lookupSearcher(network = false)
                }
            }
            var found: Synced<CatalogSearcher> = synced ?: run {
                ui.update { it.copy(error = AppError.Parse("katalog.json")) }
                return@launch
            }
            var book = found.data.book(inv)
            // Споделена връзка към книга, добавена след последното сваляне на каталога: той се
            // опреснява веднъж (условна заявка) и книгата се търси пак — едва тогава „няма я“.
            if (book == null) {
                val fresh = container.catalogRepository.refreshForMissing(always = retrying)
                if (fresh != null) {
                    found = fresh
                    book = fresh.data.book(inv)
                }
            }
            val catalog = found.data
            ui.value = BookUi(
                book = book,
                loaded = true,
                copies = book?.let { catalog.copiesOf(it) }.orEmpty(),
                sameAuthor = book?.let { catalog.byAuthor(it.author, it.inv) }.orEmpty(),
                generatedOn = catalog.generatedOn,
                syncedAt = found.syncedAt,
                fromCache = found.fromCache,
                refreshError = found.refreshError,
            )
            if (book == null) return@launch
            val caps = container.authRepository.capabilities()
            // „Заяви книгата“ се показва САМО ако библиотечният сървър го поддържа.
            ui.update { it.copy(canHold = caps.holds) }
            if (caps.holds) container.libraryRepository.heldAt(inv)?.let { at -> ui.update { it.copy(heldAt = at) } }
            if (caps.availability) {
                (container.readerServices.reader.availability(inv) as? Outcome.Success)?.value?.let { s -> ui.update { it.copy(liveStatus = s) } }
            }
        }
    }

    /** Второ докосване, докато заявката тече, не праща втора: отказът ѝ би покрил успеха на първата. */
    fun placeHold() {
        var started = false
        ui.update { u ->
            started = u.heldAt == null && !u.holding
            if (started) u.copy(holding = true) else u
        }
        if (!started) return
        viewModelScope.launch {
            try {
                val r = container.libraryRepository.placeHold(inv)
                // Успех — бутонът става „Заявена“ (и остава такъв при следващо отваряне).
                if (r is Outcome.Success) {
                    val at = container.libraryRepository.heldAt(inv) ?: container.clock.now()
                    ui.update { it.copy(heldAt = at) }
                }
                holdResult.value = r
            } finally {
                ui.update { it.copy(holding = false) }
            }
        }
    }

    fun loadContacts() {
        if (contacts.value != null) return
        viewModelScope.launch {
            val fromSite = (container.siteRepository.contacts(false) as? Outcome.Success)?.value?.data
            contacts.value = fromSite ?: container.fallbackContacts
        }
    }
}
