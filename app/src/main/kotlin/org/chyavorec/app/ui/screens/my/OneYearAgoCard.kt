package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.components.PersonalCovers
import org.chyavorec.app.ui.components.darkTopHighlight
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Formatters
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.HistoryItem
import org.chyavorec.domain.model.OneYearAgo

/*
 * Вълна 35 „shelf“: „Една година назад“ — малка картичка „Преди година четеше…“ в „Моето“ с
 * корицата и заглавието на книгата, взета около същата дата преди година ([OneYearAgo], shared).
 */

/**
 * Историята на четенето на влезлия читател — САМО от шифрования кеш, без мрежа (тегли я
 * „Моето четене“ / „Какво съм чел“); чете се наново при вход/изход и при всяка нова история.
 * `null` — няма вход или история.
 */
class CachedHistoryViewModel(private val c: AppContainer) : ViewModel() {
    private val _history = MutableStateFlow<List<HistoryItem>?>(null)
    val history: StateFlow<List<HistoryItem>?> = _history.asStateFlow()

    init {
        viewModelScope.launch {
            if (c.authRepository.state.value is AuthState.Unknown) c.authRepository.restore()
            combine(c.authRepository.state, c.libraryRepository.historyVersion) { a, _ -> a }.collectLatest { a ->
                _history.value = if (a is AuthState.SignedIn) runCatching { c.libraryRepository.cachedHistory()?.data }.getOrNull() else null
            }
        }
    }
}

/**
 * „Преди година четеше…“: книгата от историята, взета около днешната дата преди година
 * (± [OneYearAgo.WINDOW_DAYS] дни). Без вход, без история или без книга в този прозорец — нищо
 * (и без празно място). Докосване → книгата (ако я има в каталога), иначе „Прочетени книги“.
 * Корицата е само генерирана ([PersonalCovers]).
 */
@Composable
fun OneYearAgoCard(navigate: (String) -> Unit, modifier: Modifier = Modifier) {
    val vm = appViewModel(key = "cached-history") { CachedHistoryViewModel(it) }
    val history by vm.history.collectAsStateWithLifecycle()
    val today = rememberToday()
    val pick = remember(history, today) { OneYearAgo.pick(history, today) } ?: return
    val inv = pick.item.inv
    val catalog = rememberCatalogBooks(remember(inv) { setOfNotNull(inv) })
    val book = inv?.let { catalog[it] }
    PersonalCovers {
        OneYearAgoContent(
            pick, book,
            onClick = { navigate(if (inv != null && book != null) Routes.book(inv, personal = true) else Routes.HISTORY) },
            modifier = modifier,
        )
    }
}

/**
 * Картичката без данни от приложението — за [OneYearAgoCard] и снимките. [book] — каталожният
 * запис, ако е намерен: тогава докосването отваря книгата, иначе „Прочетени книги“ ([onClick]
 * решава къде; етикетът за екранния четец казва същото).
 */
@Composable
internal fun OneYearAgoContent(pick: OneYearAgo.Pick, book: CatalogBook?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val item = pick.item
    val context = LocalContext.current
    val cover = book ?: remember(item.loanId, item.title, item.author) {
        CatalogBook(inv = item.inv ?: 0L, author = item.author, title = item.title)
    }
    val shape = MaterialTheme.shapes.large
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = shape,
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp).darkTopHighlight(shape),
    ) {
        Row(
            Modifier
                .clickable(
                    onClickLabel = stringResource(if (book != null) R.string.loan_open_book else R.string.my_year_ago_open_history),
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCover(cover, width = 52.dp, showStatusDot = false, decorative = true)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.my_year_ago_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = Cormorant,
                    fontStyle = FontStyle.Italic,
                    color = LocalExtendedColors.current.gold,
                )
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
                if (item.author.isNotBlank()) {
                    Text(
                        item.author,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    stringResource(R.string.my_year_ago_borrowed, Formatters.date(context, pick.borrowedOn)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
                if (pick.more > 0) {
                    Text(
                        pluralStringResource(R.plurals.my_year_ago_more, pick.more, pick.more),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
