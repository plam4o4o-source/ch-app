package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import org.chyavorec.app.R
import org.chyavorec.app.data.local.WantToReadEntity
import org.chyavorec.app.data.local.orOnDbError
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.PersonalCovers
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.domain.model.CatalogBook

/*
 * Вълна 42 „hub“: „Искам да прочета“ в раздела „Четене“ на „Моето“ — кориците от списъка (последно
 * добавената първа). Наличността, „Кажи ми“ и махането са в целия списък („Всички“, [WantToReadScreen]).
 */

/**
 * Списъкът „Искам да прочета“ за раздела „Четене“ (само от телефона, без мрежа). Живее с „Моето“, не с раздела: при
 * връщане в него списъкът е готов още в първия кадър.
 */
internal class WantedBooksViewModel(c: AppContainer) : ViewModel() {
    /** `null` — още се чете. */
    val books: StateFlow<List<WantToReadEntity>?> =
        c.database.wantToRead().observeAll().orOnDbError(emptyList()).stateIn(viewModelScope, SharingStarted.Eagerly, null)
}

/** Книгите от списъка; `null` — още се чете. */
@Composable
internal fun rememberWantedBooks(): List<WantToReadEntity>? {
    val books by appViewModel(key = "wanted-books") { WantedBooksViewModel(it) }.books.collectAsStateWithLifecycle()
    return books
}

/** Подготвя данните на „Четене“ след първия кадър на „Моето“ — и първото отваряне на раздела заварва списъка прочетен. */
@Composable
internal fun PrepareReadingTab() {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        started = true
    }
    if (!started) return
    val books = rememberWantedBooks().orEmpty()
    rememberCatalogBooks(remember(books) { books.map { it.inv }.toSet() })
}

/** Кориците на [books]; докосване → страницата на книгата, „Всички“ → списъкът. Празен списък — нищо. */
@Composable
internal fun WantToReadShelf(books: List<WantToReadEntity>, navigate: (String) -> Unit, modifier: Modifier = Modifier) {
    if (books.isEmpty()) return
    val catalog = rememberCatalogBooks(remember(books) { books.map { it.inv }.toSet() })
    // Личен списък: корици само генерирани.
    PersonalCovers {
        WantToReadShelfContent(
            books, catalog,
            onOpen = { navigate(Routes.book(it.inv, personal = true)) },
            onAll = { navigate(Routes.WANT_TO_READ) },
            modifier = modifier,
        )
    }
}

/** Рафтът без данни от приложението — за [WantToReadShelf] и снимките. */
@Composable
internal fun WantToReadShelfContent(
    books: List<WantToReadEntity>,
    catalog: Map<Long, CatalogBook>,
    onOpen: (WantToReadEntity) -> Unit,
    onAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (books.isEmpty()) return
    val count = pluralStringResource(R.plurals.my_want_count, books.size, books.size)
    Column(modifier.fillMaxWidth()) {
        CoverShelfHeader(
            stringResource(R.string.want_title), stringResource(R.string.hub42_all_count, books.size),
            allDescription = stringResource(R.string.action_all) + ", " + count, onAll = onAll,
        )
        CoverCarousel(remember(books) { books.map { it.title } }, Modifier.padding(vertical = 4.dp)) { i, slot ->
            val b = books.getOrNull(i) ?: return@CoverCarousel
            val cover = catalog[b.inv] ?: remember(b.inv, b.title, b.author) { CatalogBook(b.inv, b.author, b.title, available = b.lastKnownAvailable) }
            CoverTile(slot, cover, title = b.title, author = b.author, clickLabel = stringResource(R.string.loan_open_book), onClick = { onOpen(b) })
        }
    }
}
