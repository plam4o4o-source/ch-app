package org.chyavorec.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.INK_TEXT_VEIL
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.photoVeil
import org.chyavorec.app.ui.components.sharedElementKey
import org.chyavorec.app.ui.components.shimmer
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.gallery.PhotoTile
import org.chyavorec.app.ui.screens.gallery.galleryPhotoKey
import org.chyavorec.app.ui.screens.gallery.rememberMissingPhotos
import org.chyavorec.app.ui.screens.gallery.PhotoMissStore
import org.chyavorec.app.ui.screens.gallery.withoutMissing
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.FolkTokens
import org.chyavorec.domain.model.GalleryAlbum
import org.chyavorec.domain.model.GalleryPhoto

/** Албумът и трите снимки за „Начало“ (първата — голямата); индексите са в албума, както в прегледа. */
internal data class GalleryPreview(val album: GalleryAlbum, val photos: List<GalleryPhoto>)

/**
 * Кой албум влиза в „Начало“. Сайтът не дава дати на албумите (те са страниците му), затова
 * „най-новият“ е първият в реда на самата галерия (както я показва екранът „Галерия“), който има
 * поне [PHOTOS] снимки. Без албума „Новини“ — неговите снимки са корите на новините, които
 * въртележката вече показва. [albums] — вече без липсващите на сайта снимки ([withoutMissing]),
 * за да съвпадат индексите с прегледа.
 */
internal object HomeGalleryPick {
    const val PHOTOS = 3

    fun pick(albums: List<GalleryAlbum>?): GalleryPreview? {
        val album = albums?.firstOrNull { it.name != GalleryAlbum.NEWS && it.photos.distinctBy { p -> p.id }.size >= PHOTOS } ?: return null
        return GalleryPreview(album, album.photos.distinctBy { it.id }.take(PHOTOS))
    }

    /** Височината на композицията за ширина [width]: ~2:3 от ширината, но не повече от [MAX_HEIGHT] (таблет). */
    fun height(width: Dp): Dp = (width * 0.62f).coerceIn(MIN_HEIGHT, MAX_HEIGHT)

    private val MIN_HEIGHT = 180.dp
    private val MAX_HEIGHT = 320.dp
}

/** Какво показва редът с галерията: снимките, мястото им (зарежда се) или нищо. */
internal sealed interface HomeGalleryState {
    data class Shown(val preview: GalleryPreview) : HomeGalleryState
    data object Loading : HomeGalleryState
    data object Hidden : HomeGalleryState
}

/**
 * Състоянието на реда с галерията: снимките — едва когато записаните пропуски са прочетени
 * (иначе индексът в прегледа би сочил друга снимка); докато се зарежда — място със същата
 * подредба; без кеш и без мрежа (или без подходящ албум) — нищо.
 */
@Composable
internal fun rememberHomeGallery(albums: List<GalleryAlbum>?, pending: Boolean): HomeGalleryState {
    // Записаните пропуски се четат едва когато има албуми — не в първия кадър при старт.
    val context = LocalContext.current
    val hasAlbums = albums != null
    LaunchedEffect(hasAlbums) { if (hasAlbums) PhotoMissStore.ensureLoaded(context) }
    val ready by PhotoMissStore.ready.collectAsStateWithLifecycle()
    val missing = rememberMissingPhotos()
    val preview = remember(albums, missing, ready) { if (ready) HomeGalleryPick.pick(albums?.withoutMissing(missing)) else null }
    return when {
        preview != null -> HomeGalleryState.Shown(preview)
        pending || (albums != null && !ready) -> HomeGalleryState.Loading
        else -> HomeGalleryState.Hidden
    }
}

/**
 * Снимки от галерията: една голяма и две малки една под друга (асиметрично), със заглавието на
 * албума върху голямата. Снимката отваря прегледа на албума на нея (и „израства“ от плочката —
 * общият ключ [galleryPhotoKey], както от мрежата на албума). Без собствена анимация — украсата
 * на „Начало“ е в заглавката.
 */
@Composable
internal fun HomeGalleryPhotos(state: HomeGalleryState, navigate: (String) -> Unit, modifier: Modifier = Modifier) {
    // Много едър шрифт: заглавието на албума — под снимките, на цялата ширина (върху голямата
    // снимка „Фотодокументална“ се пренасяше насред думата и закриваше снимката).
    val captionBelow = LocalDensity.current.fontScale > CAPTION_OVERLAY_MAX_FONT
    Column(modifier.fillMaxWidth().padding(horizontal = ScreenGutter)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val h = HomeGalleryPick.height(maxWidth)
            // Ширините на плочките — за адреса на миниатюрата (по-малкият вариант от srcset за малките).
            val largeWidth = (maxWidth - Gap) * LARGE_SHARE
            val smallWidth = maxWidth - Gap - largeWidth
            Row(Modifier.fillMaxWidth().height(h), horizontalArrangement = Arrangement.spacedBy(Gap)) {
                val large = Modifier.weight(LARGE_WEIGHT).fillMaxHeight()
                val side = Modifier.weight(1f).fillMaxHeight()
                when (state) {
                    is HomeGalleryState.Shown -> {
                        val (album, photos) = state.preview
                        Box(large.clip(LargeShape)) {
                            GalleryTile(album, photos[0], 0, largeWidth, LargeShape, navigate, Modifier.fillMaxSize())
                            if (!captionBelow) AlbumCaption(album, Modifier.align(Alignment.BottomStart))
                        }
                        Column(side, verticalArrangement = Arrangement.spacedBy(Gap)) {
                            photos.drop(1).forEachIndexed { i, p ->
                                GalleryTile(album, p, i + 1, smallWidth, SmallShape, navigate, Modifier.weight(1f).fillMaxWidth())
                            }
                        }
                    }
                    else -> {
                        val desc = stringResource(R.string.loading)
                        Box(large.clip(LargeShape).shimmer().semantics { contentDescription = desc })
                        Column(side.clearAndSetSemantics { }, verticalArrangement = Arrangement.spacedBy(Gap)) {
                            repeat(2) { Box(Modifier.weight(1f).fillMaxWidth().clip(SmallShape).shimmer()) }
                        }
                    }
                }
            }
        }
        if (captionBelow && state is HomeGalleryState.Shown) {
            val album = state.preview.album
            val count = album.photos.size
            Text(album.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal), modifier = Modifier.padding(top = 8.dp))
            Text(pluralStringResource(R.plurals.photos_count, count, count), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Една снимка — бутон към прегледа на албума на нея. */
@Composable
private fun GalleryTile(album: GalleryAlbum, photo: GalleryPhoto, index: Int, width: Dp, shape: Shape, navigate: (String) -> Unit, modifier: Modifier) {
    val label = photo.title.ifBlank { stringResource(R.string.photo_n, index + 1) }
    PhotoTile(
        photo.thumbUrl, width = width, contentDescription = label,
        modifier = modifier.sharedElementKey(galleryPhotoKey(photo)).clip(shape)
            .clickable(role = Role.Button) { navigate(Routes.viewer(album.name, index)) },
    )
}

/** Заглавието на албума и броят снимки — върху долния край на голямата снимка (под мастилен воал). */
@Composable
private fun AlbumCaption(album: GalleryAlbum, modifier: Modifier) {
    val count = album.photos.size
    Column(
        modifier.fillMaxWidth().photoVeil(Brand.Ink, fade = CaptionFade, text = INK_TEXT_VEIL, edge = 0.82f, up = true)
            .padding(start = 14.dp, end = 14.dp, top = CaptionFade, bottom = 12.dp),
    ) {
        Text(
            album.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal), color = Brand.Parchment,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
        Text(pluralStringResource(R.plurals.photos_count, count, count), style = MaterialTheme.typography.labelMedium, color = Brand.GoldLight, maxLines = 1)
    }
}

private val Gap = 8.dp

/** Над текста воалът прелива в снимката. */
private val CaptionFade = 28.dp

/** До този мащаб на шрифта заглавието на албума е върху голямата снимка, над него — под снимките. */
private const val CAPTION_OVERLAY_MAX_FONT = 1.3f
private const val LARGE_WEIGHT = 1.75f
private const val LARGE_SHARE = LARGE_WEIGHT / (LARGE_WEIGHT + 1f)
private val LargeShape = RoundedCornerShape(FolkTokens.RadiusCard)
private val SmallShape = FolkTokens.SmallShape
