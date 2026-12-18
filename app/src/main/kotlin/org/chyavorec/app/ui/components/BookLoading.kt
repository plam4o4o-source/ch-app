package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Първото зареждане на каталога и новините: книга, чиито страници се прелистват една по една
 * ([LottieSpec.PAGE_FLIP] — веднъж, после остава отворена; при намалено движение — направо
 * отворената), и кратък надпис под нея ([caption]). Декоративна: „Зареждане…“ казва skeleton-ът
 * под нея ([BookSkeletonList]) — TalkBack не чете същото два пъти. [stillProgress] — точно този
 * кадър (снимките в тестовете).
 */
@Composable
fun BookLoading(caption: String, modifier: Modifier = Modifier, stillProgress: Float? = null) {
    Column(
        modifier.fillMaxWidth().padding(top = 12.dp).clearAndSetSemantics { },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        AppLottie(LottieSpec.PAGE_FLIP, Modifier.size(BookLoadingWidth, BookLoadingWidth * 3 / 4), stillProgress = stillProgress)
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
internal val BookLoadingWidth = 96.dp

/**
 * Skeleton на списък (каталогът, новините) с прелистващата се книга отгоре ([BookLoading]) —
 * само при първото зареждане (ScreenState.showSkeleton: още няма данни); опресняването на
 * показан списък е с дърпането ([LeafRefreshBox]).
 */
@Composable
fun BookSkeletonList(caption: String, modifier: Modifier = Modifier, rows: Int = 5, stillProgress: Float? = null) {
    Column(modifier.fillMaxWidth()) {
        BookLoading(caption, stillProgress = stillProgress)
        SkeletonList(rows = rows)
    }
}
