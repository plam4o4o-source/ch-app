package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.PersonalCovers
import org.chyavorec.app.ui.components.SectionHeader
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.home.BookRow
import org.chyavorec.domain.model.CatalogBook

/*
 * Вълна 35 „goals“ (18): „Следваща книга за теб“ в „Моето“ — три корици от личните препоръки на
 * „За теб“ ([NextBookViewModel]); докосване — книгата. Корици само генерирани ([PersonalCovers]):
 * подборът е по историята на читателя.
 */

/** Редът „Следваща книга за теб“; без препоръки (няма вход, история или каталог) — нищо. */
@Composable
fun NextBookForYouRow(navigate: (String) -> Unit, modifier: Modifier = Modifier) {
    val books by nextBookViewModel().books.collectAsStateWithLifecycle()
    NextBookForYouContent(books, onOpen = { navigate(Routes.book(it.inv, personal = true)) }, modifier)
}

@Composable
internal fun NextBookForYouContent(books: List<CatalogBook>, onOpen: (CatalogBook) -> Unit, modifier: Modifier = Modifier) {
    if (books.isEmpty()) return
    Column(modifier) {
        SectionHeader(
            stringResource(R.string.next_book_title),
            label = stringResource(R.string.home_for_you_personal),
            modifier = Modifier.padding(bottom = 4.dp),
        )
        PersonalCovers { BookRow(books, onClick = onOpen) }
    }
}
