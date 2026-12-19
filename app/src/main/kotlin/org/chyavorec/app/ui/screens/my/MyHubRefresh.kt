package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import org.chyavorec.app.ui.components.LeafRefreshBox

/*
 * „Дръпни за опресняване“ в „Моето“: вместо стандартния кръг — редът шевица, който се бродира бод
 * по бод с дърпането и по който после минава златен конец ([LeafRefreshBox] /
 * [org.chyavorec.app.ui.components.StitchRefreshIndicator]). Опреснява профила, заетите книги и
 * възможностите на сървъра (дали входът и удължаването са включени) — същите заявки като на
 * отделните екрани, без нови.
 */

/** Какво се опреснява и дали още тече. */
@Stable
internal class HubRefresh internal constructor(private val scope: CoroutineScope, private val work: () -> List<Job>, private val done: () -> Unit) {
    var refreshing by mutableStateOf(false)
        private set

    fun refresh() {
        if (refreshing) return
        refreshing = true
        scope.launch {
            try {
                work().joinAll()
                done()
            } finally {
                refreshing = false
            }
        }
    }
}

/**
 * [account] — профилът и възможностите; [loans] — заетите книги на „Днес“ (`null` — няма вход: само
 * възможностите). [onDone] — след опресняването (напр. кешираните заемания на „Моето“ се четат наново).
 */
@Composable
internal fun rememberHubRefresh(account: AccountViewModel, loans: LoansViewModel?, onDone: () -> Unit): HubRefresh {
    val scope = rememberCoroutineScope()
    val currentLoans by rememberUpdatedState(loans)
    val currentDone by rememberUpdatedState(onDone)
    return remember(account, scope) {
        HubRefresh(
            scope,
            work = {
                val l = currentLoans
                if (l == null) {
                    account.refreshCapabilities()
                    emptyList()
                } else {
                    // loadProfile пита и за възможностите.
                    listOf(account.loadProfile(force = true), l.refresh())
                }
            },
            done = { currentDone() },
        )
    }
}

/** Съдържанието на „Моето“ с дърпането за опресняване ([refresh]). */
@Composable
internal fun MyHubRefreshBox(refresh: HubRefresh, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    LeafRefreshBox(isRefreshing = refresh.refreshing, onRefresh = refresh::refresh, modifier = modifier, content = content)
}
