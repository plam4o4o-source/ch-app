package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import kotlinx.coroutines.delay
import org.chyavorec.core.book.LivingBookScene
import org.chyavorec.core.book.LivingBookVariant

/**
 * Първото зареждане на каталога и новините: „Жива книга“ ([LivingBook]) и кратък надпис под нея
 * ([caption]). Листата се прелистват само докато [loading]; при намалено движение книгата е просто
 * отворена. Декоративна: „Зареждане…“ казва skeleton-ът под нея ([BookSkeletonList]) — TalkBack не
 * чете същото два пъти. [first] — първото отваряне на каталога: голямата книга ([FirstBook]) вместо
 * малката. [stillProgress] — точно този кадър (снимките в тестовете).
 */
@Composable
fun BookLoading(
    caption: String,
    modifier: Modifier = Modifier,
    first: LivingBookState? = null,
    loading: Boolean = true,
    stillProgress: Float? = null,
) {
    // Зареденото от телефона идва за миг — книга, която мигва и изчезва, само пречи.
    var felt by remember { mutableStateOf(stillProgress != null) }
    LaunchedEffect(Unit) {
        delay(FELT_AFTER_MS)
        felt = true
    }
    Column(
        modifier.fillMaxWidth().clearAndSetSemantics { },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (first != null) {
            FirstBook(first, playing = loading, stillProgress = stillProgress)
        } else {
            Box(Modifier.padding(top = BookTop).size(BookLoadingWidth, BookLoadingWidth / LivingBookScene.ASPECT)) {
                if (felt) LivingBook(LivingBookVariant.LOADING, Modifier.matchParentSize(), playing = loading, stillProgress = stillProgress)
            }
        }
        Text(
            caption,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

/** Книгата е малка — над списъка, не вместо него: skeleton-ът под нея показва подредбата. */
internal val BookLoadingWidth = 104.dp

/** Голямата книга при първото отваряне: най-много [FirstBookWidth], а на по-нисък екран — до една четвърт от него. */
internal fun firstBookWidth(windowHeight: Dp): Dp =
    min(FirstBookWidth, windowHeight / 4 * LivingBookScene.ASPECT).coerceAtLeast(BookLoadingWidth)

private val FirstBookWidth = 240.dp

/** Голямата книга няма семантика (украса) — тестовете я намират по това. */
internal const val FIRST_BOOK_TAG = "first-book"

/** Празното над книгата — еднакво над skeleton-а и в списъка. */
private val BookTop = 12.dp

/** Толкова зареждане още не се усеща. */
private const val FELT_AFTER_MS = 200L

/**
 * Голямата книга при първото отваряне на каталога — над skeleton-а и в началото на готовия списък
 * ([state] е общо: втората продължава от кадъра на първата). Изиграва се веднъж и остава отворена.
 */
@Composable
internal fun FirstBook(state: LivingBookState, playing: Boolean, modifier: Modifier = Modifier, stillProgress: Float? = null) {
    val width = firstBookWidth(windowHeight())
    Box(modifier.fillMaxWidth().padding(top = BookTop).testTag(FIRST_BOOK_TAG), contentAlignment = Alignment.TopCenter) {
        LivingBook(
            LivingBookVariant.FULL, Modifier.size(width, width / LivingBookScene.ASPECT), playing = playing || state.begun,
            stillProgress = stillProgress, state = state,
        )
    }
}

/**
 * Skeleton на списък (каталогът, новините) с книгата отгоре ([BookLoading]) — само при първото
 * зареждане (ScreenState.showSkeleton: още няма данни); опресняването на показан списък е с
 * дърпането ([LeafRefreshBox]). [loading] — зарежда ли се още: докато skeleton-ът избледнява зад
 * готовия списък, книгата вече е спряла.
 */
@Composable
fun BookSkeletonList(
    caption: String,
    modifier: Modifier = Modifier,
    rows: Int = 5,
    first: LivingBookState? = null,
    loading: Boolean = true,
    stillProgress: Float? = null,
) {
    Column(modifier.fillMaxWidth()) {
        BookLoading(caption, first = first, loading = loading, stillProgress = stillProgress)
        SkeletonList(rows = rows)
    }
}
