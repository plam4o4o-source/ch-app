package org.chyavorec.app.ui.screens.catalog

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.LivingBook
import org.chyavorec.app.ui.components.LocalNavAnimatedScope
import org.chyavorec.app.ui.components.LocalSharedScope
import org.chyavorec.core.book.LivingBookScene
import org.chyavorec.core.book.LivingBookVariant

/** Книгата, отворена от уиджета „Книга на деня“ — страницата ѝ я взима веднъж ([BookOfTheDayLabel]). */
object BookOfTheDayRequests {
    private var pending: Long? = null

    /** Връзката от уиджета води към [inv]; всяка друга връзка (`null`) забравя предишната. */
    fun request(inv: Long?) {
        pending = inv
    }

    fun isFor(inv: Long): Boolean = pending == inv

    fun taken() {
        pending = null
    }
}

/**
 * „Книга на деня“ над заглавката — само когато страницата на [inv] е отворена от уиджета: казва
 * защо се отваря точно тя, а малката книга до надписа се отваря веднъж (кратката „Жива книга“).
 * Страницата не я чака, а корицата остава на мястото си. Ако корицата долита от списъка (същата книга е
 * била пред очите и „се разгръща“ сама — [org.chyavorec.app.ui.components.bookCoverShared]), малката
 * е направо отворена: две отваряния наведнъж са едно в повече.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun BookOfTheDayLabel(inv: Long, modifier: Modifier = Modifier, stillProgress: Float? = null) {
    val fresh = remember(inv) { BookOfTheDayRequests.isFor(inv) }
    // След завъртане надписът остава, а книгата е отворена — не се отваря втори път.
    val shown by rememberSaveable(inv) { mutableStateOf(fresh) }
    var play by remember(inv) { mutableStateOf(fresh) }
    LaunchedEffect(inv) { if (fresh) BookOfTheDayRequests.taken() }
    if (!shown) return
    val shared = LocalSharedScope.current
    if (shared != null) {
        LaunchedEffect(shared, inv) {
            snapshotFlow { shared.isTransitionActive }.first { it }
            play = false
        }
    }
    // Тръгва, щом екранът застане — иначе половината минава, докато страницата още влиза.
    val entering = LocalNavAnimatedScope.current?.transition?.isRunning == true
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LivingBook(
            LivingBookVariant.MINI, Modifier.size(LabelBookWidth, LabelBookWidth / LivingBookScene.ASPECT),
            playing = !entering, stillProgress = stillProgress ?: if (play) null else 1f,
        )
        Text(stringResource(R.string.widget_book_label), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

private val LabelBookWidth = 72.dp
