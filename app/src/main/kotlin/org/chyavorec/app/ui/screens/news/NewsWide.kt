package org.chyavorec.app.ui.screens.news

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.BookmarkIcon
import org.chyavorec.app.ui.components.SiteImage
import org.chyavorec.app.ui.components.animateEntrance
import org.chyavorec.app.ui.components.rememberAppHaptics
import org.chyavorec.app.ui.components.sharedBoundsKey
import org.chyavorec.app.ui.components.sharedElementKey
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.domain.model.NewsArticle

/*
 * „Новини“ на таблет: карти в [columns] колони (виж listColumns) вместо редове с малка снимка.
 * Водещата новина е на целия ред — снимката и текстът една до друга. Същите записи и ключове
 * като в списъка на телефона: мястото на превъртане се пренася при смяна на подредбата.
 */

/** Разстоянието между колоните и отстъпът от краищата. */
private val GridGap = 16.dp
private val GridEdge = 16.dp

@Composable
internal fun NewsGrid(
    list: List<NewsArticle>,
    featured: Boolean,
    favoriteIds: Set<String>,
    columns: Int,
    width: Dp,
    state: LazyGridState,
    onOpen: (NewsArticle) -> Unit,
    onToggleFavorite: (NewsArticle, Boolean) -> Unit,
) {
    // Ширината на една карта — за размера на изтеглената снимка.
    val cell = (width - GridEdge * 2 - GridGap * (columns - 1)) / columns
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        state = state,
        contentPadding = PaddingValues(start = GridEdge, end = GridEdge, top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(GridGap),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        itemsIndexed(
            list, key = { _, a -> a.id },
            span = { index, _ -> GridItemSpan(if (index == 0 && featured) maxLineSpan else 1) },
            contentType = { index, _ -> if (index == 0 && featured) "featured" else "card" },
        ) { index, a ->
            if (index == 0 && featured) {
                WideFeaturedNews(a, imageWidth = (width - GridEdge * 2) * FEATURED_IMAGE_SHARE, onClick = { onOpen(a) })
            } else {
                val saved = a.id in favoriteIds
                NewsCard(
                    a, imageWidth = cell,
                    onClick = { onOpen(a) },
                    isFavorite = saved,
                    onToggleFavorite = { onToggleFavorite(a, saved) },
                    modifier = Modifier.animateItem().animateEntrance(index),
                )
            }
        }
    }
}

/** Делът на снимката от реда на водещата новина. */
private const val FEATURED_IMAGE_SHARE = 0.5f

/** Водещата новина на целия ред: снимката вляво, категорията, заглавието и началото — вдясно. */
@Composable
private fun WideFeaturedNews(a: NewsArticle, imageWidth: Dp, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SiteImage(
            a.imageUrl, width = imageWidth, contentDescription = null, thumbnail = true,
            modifier = Modifier.weight(FEATURED_IMAGE_SHARE).sharedElementKey("news-${a.id}").aspectRatio(16f / 10f).clip(MaterialTheme.shapes.large),
        )
        Spacer(Modifier.width(24.dp))
        Column(Modifier.weight(1f - FEATURED_IMAGE_SHARE)) {
            MetaLine(a.category, a.publishedAtMillis)
            Text(a.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 6.dp).sharedBoundsKey("news-title-${a.id}"))
            if (a.summary.isNotBlank()) {
                Text(
                    a.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 5, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 10.dp),
                )
            }
        }
    }
}

/** Карта на новина в мрежата: снимка 16:10, категория и дата, заглавие, начало и „Запази“. */
@Composable
private fun NewsCard(
    a: NewsArticle,
    imageWidth: Dp,
    onClick: () -> Unit,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).clickable(onClick = onClick).padding(bottom = 8.dp)) {
        SiteImage(
            a.imageUrl, width = imageWidth, contentDescription = null, thumbnail = true,
            modifier = Modifier.sharedElementKey("news-${a.id}").fillMaxWidth().aspectRatio(16f / 10f).clip(MaterialTheme.shapes.large),
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f).padding(start = 4.dp, top = 4.dp)) {
                MetaLine(a.category, a.publishedAtMillis)
                Text(
                    a.title, style = MaterialTheme.typography.titleMedium, maxLines = 3, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp).sharedBoundsKey("news-title-${a.id}"),
                )
                if (a.summary.isNotBlank()) {
                    Text(
                        a.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            val haptics = rememberAppHaptics()
            val save = stringResource(if (isFavorite) R.string.action_unsave_named else R.string.action_save_named, a.title)
            AppIconButton(save, onClick = { haptics.save(!isFavorite); onToggleFavorite() }) {
                BookmarkIcon(
                    isFavorite,
                    contentDescription = save,
                    tint = if (isFavorite) LocalExtendedColors.current.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
