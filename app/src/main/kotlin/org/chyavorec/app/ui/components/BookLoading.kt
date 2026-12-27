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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import org.chyavorec.app.data.local.CelebrationStore
import org.chyavorec.core.book.LivingBookScene
import org.chyavorec.core.book.LivingBookVariant
import org.chyavorec.domain.model.Celebrations

/** Коя книга стои над skeleton-а ([BookLoading]). */
enum class BookOpening {
    /** Обикновеното зареждане: малка книга, чиито листа се прелистват. */
    LOADING,

    /** Първото отваряне на каталога: мястото на голямата книга — тя тръгва само ако зареждането се усети. */
    FIRST_WAITING,

    /** … и самата тя: отваря се веднъж и остава отворена. */
    FIRST,
}

/**
 * Първото зареждане на каталога и новините: „Жива книга“ ([LivingBook]) и кратък надпис под нея
 * ([caption]). Листата се прелистват само докато [loading]; при намалено движение книгата е просто
 * отворена. Декоративна: „Зареждане…“ казва skeleton-ът под нея ([BookSkeletonList]) — TalkBack не
 * чете същото два пъти. [stillProgress] — точно този кадър (снимките в тестовете).
 */
@Composable
fun BookLoading(
    caption: String,
    modifier: Modifier = Modifier,
    opening: BookOpening = BookOpening.LOADING,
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
        modifier.fillMaxWidth().padding(top = 12.dp).clearAndSetSemantics { },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        val width = if (opening == BookOpening.LOADING) BookLoadingWidth else firstBookWidth(windowHeight())
        Box(Modifier.size(width, width / LivingBookScene.ASPECT)) {
            when (opening) {
                BookOpening.LOADING -> if (felt) {
                    LivingBook(LivingBookVariant.LOADING, Modifier.matchParentSize(), playing = loading, stillProgress = stillProgress)
                }
                BookOpening.FIRST -> LivingBook(LivingBookVariant.FULL, Modifier.matchParentSize(), stillProgress = stillProgress)
                BookOpening.FIRST_WAITING -> Unit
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

/** Голямата книга при първото отваряне: най-много [FirstBookWidth], а на нисък екран — до една трета от него. */
internal fun firstBookWidth(windowHeight: Dp): Dp =
    min(FirstBookWidth, windowHeight / 3 * LivingBookScene.ASPECT).coerceAtLeast(BookLoadingWidth)

private val FirstBookWidth = 240.dp

/** Толкова зареждане още не се усеща. */
private const val FELT_AFTER_MS = 200L

/**
 * Голямата книга — веднъж на инсталация, при първото отваряне на каталога, и само ако списъкът
 * още се зарежда: [store] помни, че е показана, чак когато тръгне. Списъкът не я чака — готов ли е,
 * застава на мястото ѝ.
 */
@Composable
internal fun rememberFirstOpening(store: CelebrationStore): BookOpening = rememberFirstOpening(
    seen = {
        try {
            Celebrations.FIRST_CATALOGUE in store.celebrated()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            true
        }
    },
    claim = { store.claim(Celebrations::firstCatalogue) != null },
)

/** Същото с [seen] („показана ли е“) и [claim] („отбележи я“ — вярно само за първия). */
@Composable
internal fun rememberFirstOpening(seen: suspend () -> Boolean, claim: suspend () -> Boolean): BookOpening {
    var opening by remember { mutableStateOf(BookOpening.LOADING) }
    LaunchedEffect(Unit) {
        if (seen()) return@LaunchedEffect
        opening = BookOpening.FIRST_WAITING
        delay(FELT_AFTER_MS)
        opening = if (claim()) BookOpening.FIRST else BookOpening.LOADING
    }
    return opening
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
    opening: BookOpening = BookOpening.LOADING,
    loading: Boolean = true,
    stillProgress: Float? = null,
) {
    Column(modifier.fillMaxWidth()) {
        BookLoading(caption, opening = opening, loading = loading, stillProgress = stillProgress)
        SkeletonList(rows = rows)
    }
}
