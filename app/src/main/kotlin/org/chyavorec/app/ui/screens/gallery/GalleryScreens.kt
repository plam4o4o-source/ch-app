package org.chyavorec.app.ui.screens.gallery

import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import kotlinx.coroutines.launch
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.AppOutlinedButton
import org.chyavorec.app.ui.components.LargeTitleTopBar
import org.chyavorec.app.ui.components.BLACK_TEXT_VEIL
import org.chyavorec.app.ui.components.largeTitleScroll
import org.chyavorec.app.ui.components.rememberLargeTitleBehavior
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import org.chyavorec.app.ui.components.LeafRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.network.HttpException
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.rememberIsTouchExplorationEnabled
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.photoVeil
import org.chyavorec.app.ui.theme.ImmersiveSystemBars
import org.chyavorec.app.ui.theme.SystemBarIcons
import kotlin.math.abs
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.EmptyView
import org.chyavorec.app.ui.components.SiteImage
import org.chyavorec.app.ui.components.adaptiveCellWidth
import org.chyavorec.app.ui.components.windowWidth
import org.chyavorec.app.ui.components.ScreenState
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.shimmer
import org.chyavorec.app.ui.components.StateContent
import org.chyavorec.app.ui.components.SyncBanner
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.donate.DonateEntry
import org.chyavorec.app.ui.screens.donate.DonateMemoryLink
import org.chyavorec.app.ui.screens.site.GalleryViewModel
import org.chyavorec.app.util.Intents
import org.chyavorec.domain.model.GalleryAlbum
import org.chyavorec.domain.model.GalleryPhoto
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalDensity
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.memory.MemoryCache
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.size.Precision
import org.chyavorec.app.ui.components.sitePhotoPlaceholderKey
import org.chyavorec.app.ui.components.sharedElementKey
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.first
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import org.chyavorec.app.ui.components.windowHeight
import org.chyavorec.data.site.SiteImageUrls

@Composable
fun GalleryScreen(onBack: () -> Unit, navigate: (String) -> Unit) {
    val vm = appViewModel { GalleryViewModel(it.siteRepository, hasNetwork = it.connectivity::hasNetwork) }
    val state by vm.state.collectAsStateWithLifecycle()
    val reconnects = rememberReconnects()
    // Снимките, които сайтът няма (404/410), не се броят, а албум без снимки изчезва. Записаните
    // пропуски (и от предишен процес) — преди първия брой; непроверените снимки се проверяват тихо.
    val ready = rememberPhotoMissesReady()
    val missing = rememberMissingPhotos()
    ProbeAlbumPhotos(state.data, ready)
    val titleBar = rememberLargeTitleBehavior()
    Scaffold(topBar = { LargeTitleTopBar(stringResource(R.string.gallery_title), onBack, titleBar) }) { padding ->
        LeafRefreshBox(state.refreshing, onRefresh = { vm.refresh() }, modifier = Modifier.padding(padding).fillMaxSize()) {
            StateContent(
                state = state.map { it.withoutMissing(missing) }.untilReady(ready), onRetry = { vm.refresh() }, isEmpty = { it.isEmpty() },
                skeleton = { GallerySkeleton() },
                empty = { EmptyView(stringResource(R.string.gallery_empty), icon = Icons.Outlined.PhotoLibrary) },
                errorSubject = stringResource(R.string.subject_gallery),
            ) { albums ->
                // Ширината на клетка (без отстъпите на мрежата) — за размера на миниатюрите.
                val cell = adaptiveCellWidth(windowWidth() - 32.dp, minSize = 160.dp, spacing = 12.dp)
                LazyVerticalGrid(
                    modifier = Modifier.largeTitleScroll(titleBar),
                    columns = GridCells.Adaptive(160.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }, contentType = "banner") { SyncBanner(state.fromCache, state.syncedAt, state.refreshError) }
                    items(albums, key = { it.name }, contentType = { "album" }) { album ->
                        Column(Modifier.clickable { navigate(Routes.album(album.name)) }.animateItem()) {
                            Box {
                                PhotoTile(album.cover?.thumbUrl, width = cell, contentDescription = null, reload = reconnects,
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(MaterialTheme.shapes.medium))
                                Text(
                                    pluralStringResource(R.plurals.photos_count, album.photos.size, album.photos.size),
                                    style = MaterialTheme.typography.labelMedium, color = Color.White,
                                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                                        .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Text(albumTitle(album.name), style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Докато галерията (или албумът) се зарежда: стара снимка се проявява в тавата (Lottie, веднъж;
 * декоративна) над бледите плочки. Само заместител — показва се, докато данните ги няма, и не
 * задържа нищо: щом албумите дойдат, мрежата ги сменя веднага.
 */
@Composable
internal fun GallerySkeleton(modifier: Modifier = Modifier, stillProgress: Float? = null) {
    val desc = stringResource(R.string.loading)
    Column(
        modifier.fillMaxWidth().padding(16.dp).semantics { contentDescription = desc },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AppLottie(LottieSpec.PHOTO_DEVELOP, Modifier.padding(vertical = 8.dp).size(192.dp, 144.dp), stillProgress = stillProgress)
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(2) { Box(Modifier.weight(1f).aspectRatio(1f).clip(MaterialTheme.shapes.medium).shimmer()) }
            }
        }
    }
}

/** До зареждането на записаните пропуски — скелет (без брой, който после „скача“). */
private fun <T> ScreenState<T>.untilReady(ready: Boolean): ScreenState<T> =
    if (ready || data == null) this else copy(data = null, loading = true)

/** Името на албума: снимките от новините — на езика на интерфейса; другите са заглавия на страници от сайта. */
@Composable
private fun albumTitle(name: String): String = if (name == GalleryAlbum.NEWS) stringResource(R.string.tab_news) else name

/** Общият ключ на снимка от албум — плочката в мрежата и снимката в прегледа (shared element). */
internal fun galleryPhotoKey(p: GalleryPhoto): String = "gallery-photo-" + p.id

/**
 * Коя снимка е показана в прегледа на албума, за да се върне мрежата при „Назад“ към нейната
 * плочка (прегледът може да е прелистен до снимка, чиято плочка не се е виждала). В паметта на
 * процеса: само за връщането от прегледа, който е над мрежата на същия албум.
 */
internal object ViewerReturn {
    @Volatile private var album: String? = null
    @Volatile private var photo: String? = null

    /** Прегледът на [album] е отворен (или прелистен) на снимката [photoId]. */
    fun opened(album: String, photoId: String) {
        this.album = album
        photo = photoId
    }

    /** Мрежата на [album] се показва отново: показаната в прегледа снимка (веднъж) или `null`. */
    fun consume(album: String): String? {
        val id = photo.takeIf { this.album == album } ?: return null
        photo = null
        this.album = null
        return id
    }

    /** Трябва ли превъртане до плочката [index], ако сега се виждат плочките [visible]. */
    fun needsScroll(index: Int, visible: List<Int>): Boolean = index !in visible
}

@Composable
fun AlbumScreen(name: String, onBack: () -> Unit, navigate: (String) -> Unit) {
    val vm = appViewModel { GalleryViewModel(it.siteRepository, hasNetwork = it.connectivity::hasNetwork) }
    val state by vm.state.collectAsStateWithLifecycle()
    val reconnects = rememberReconnects()
    val ready = rememberPhotoMissesReady()
    val missing = rememberMissingPhotos()
    // Снимките на отворения албум се проверяват преди тези на другите.
    val opened = remember(state.data, name) { state.data?.filter { it.name == name } }
    ProbeAlbumPhotos(opened, ready, first = true)
    Scaffold(topBar = { BackTopBar(albumTitle(name), onBack) }) { padding ->
        StateContent(
            // Липсващите на сайта снимки (404/410) отпадат от мрежата; индексът в прегледа е в същия списък.
            state = state.map { albums -> albums.withoutMissing(missing).firstOrNull { it.name == name }?.photos.orEmpty() }.untilReady(ready),
            onRetry = { vm.refresh() }, isEmpty = { it.isEmpty() },
            skeleton = { GallerySkeleton() }, empty = { EmptyView(stringResource(R.string.gallery_empty), icon = Icons.Outlined.PhotoLibrary) },
            modifier = Modifier.padding(padding),
        ) { photos ->
            val cell = adaptiveCellWidth(windowWidth() - 8.dp, minSize = 110.dp)
            val grid = rememberLazyGridState()
            // Изложбата е с ред „Дари спомен“ над снимките — индексът в мрежата е с едно напред.
            val first = if (name == DonateEntry.EXHIBITION_ALBUM) 1 else 0
            // Връщане от прегледа, прелистен до друга снимка: видима плочка — снимката се прибира в нея;
            // плочка извън видимото — мрежата се превърта до нея веднага след първото разположение, а
            // прегледът само избледнява (миниатюрата ѝ може още да не е заредена — без „прелитане“ в
            // празна плочка). Виж [ViewerReturn].
            val returning = remember { ViewerReturn.consume(name) }
            var fadeOnly by remember { mutableStateOf<String?>(null) }
            LaunchedEffect(returning) {
                val index = returning?.let { id -> photos.indexOfFirst { it.id == id } }?.takeIf { it >= 0 } ?: return@LaunchedEffect
                val target = index + first
                val layout = snapshotFlow { grid.layoutInfo }.first { it.totalItemsCount > 0 }
                if (ViewerReturn.needsScroll(target, layout.visibleItemsInfo.map { it.index })) {
                    fadeOnly = returning
                    grid.scrollToItem(target)
                }
            }
            LazyVerticalGrid(GridCells.Adaptive(110.dp), state = grid, contentPadding = PaddingValues(4.dp)) {
                // Изложбата: „Имаш стари снимки? Дари спомен“ — тихо, над снимките.
                if (name == DonateEntry.EXHIBITION_ALBUM) {
                    item(key = "donate", span = { GridItemSpan(maxLineSpan) }, contentType = "donate") {
                        DonateMemoryLink(onClick = { navigate(Routes.DONATE) }, Modifier.padding(horizontal = 4.dp))
                    }
                }
                itemsIndexed(photos, key = { _, p -> p.id }, contentType = { _, _ -> "photo" }) { i, p ->
                    PhotoTile(
                        p.thumbUrl, width = cell, contentDescription = p.title.ifBlank { stringResource(R.string.photo_n, i + 1) }, reload = reconnects,
                        // Плочката „израства“ в прегледа на цял екран и при „Назад“ се прибира обратно в нея.
                        modifier = Modifier.aspectRatio(1f).padding(2.dp)
                            .then(if (p.id == fadeOnly) Modifier else Modifier.sharedElementKey(galleryPhotoKey(p)))
                            .clip(MaterialTheme.shapes.extraSmall).clickable {
                            ViewerReturn.opened(name, p.id)
                            navigate(Routes.viewer(name, i))
                        },
                    )
                }
            }
        }
    }
}

/**
 * Защо снимката не се зареди: липсва на сайта (HTTP 404/410) — окончателно; всичко друго (без
 * връзка, изтекло време, 5xx, „само от кеша“ без мрежа) — временно: опитва се пак.
 */
internal enum class PhotoFailure {
    Missing, Transient;

    companion object {
        fun of(error: Throwable?): PhotoFailure =
            if (error is HttpException && (error.response.code == 404 || error.response.code == 410)) Missing else Transient
    }
}

/**
 * Миниатюра от сайта. Липсва на сайта (404/410) — записва се в [PhotoMisses] (галерията и
 * албумът я махат от мрежата), а докато това стане — „Снимката липсва“ с икона (не празна
 * плочка, която изглежда като „още се зарежда“). Друга грешка (напр. без връзка) — неутрална
 * плочка с „Опитай отново“, която опитва и сама, щом връзката се върне ([reload] се смени).
 */
@Composable
internal fun PhotoTile(url: String?, width: Dp, contentDescription: String?, modifier: Modifier = Modifier, reload: Int = 0) {
    var failed by remember(url) { mutableStateOf<FailedLoad?>(null) }
    // Временният неуспех важи до следващото връщане на връзката — смята се тук, а не се нулира от
    // ефект: заявка без връзка понякога завършва още в първото измерване, преди ефектите, и такова
    // нулиране изтриваше неуспеха, а плочката оставаше празна — без „Опитай отново“.
    val failure = failed?.takeIf { it.kind == PhotoFailure.Missing || it.reload == reload }?.kind
    LaunchedEffect(failure, url) { if (failure == PhotoFailure.Missing) recordMissingPhoto(url) }
    when (failure) {
        PhotoFailure.Missing -> MissingPhoto(contentDescription, modifier)
        PhotoFailure.Transient -> UnloadedPhoto(contentDescription, modifier, onRetry = { failed = null })
        // Всеки нов опит е с ново изображение: вече показаното с грешка не прави нова заявка.
        null -> key(failed) {
            SiteImage(url, width = width, contentDescription = contentDescription, modifier = modifier, thumbnail = true,
                onFailure = { failed = FailedLoad(PhotoFailure.of(it), reload) })
        }
    }
}

/** Неуспешен опит за плочка: защо ([kind]) и при кое връщане на връзката ([reload]) е бил. */
private class FailedLoad(val kind: PhotoFailure, val reload: Int)

/** Липсва на сайта (до махането ѝ от мрежата): икона и „Снимката липсва“ — с името на снимката (и за екранния четец). */
@Composable
private fun MissingPhoto(title: String?, modifier: Modifier) {
    val label = stringResource(R.string.photo_unavailable)
    val spoken = if (title.isNullOrBlank()) label else stringResource(R.string.photo_unavailable_named, title)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh).clearAndSetSemantics { contentDescription = spoken }.padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Outlined.BrokenImage, contentDescription = null, tint = muted, modifier = Modifier.size(28.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = muted, textAlign = TextAlign.Center, maxLines = 2,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
        if (!title.isNullOrBlank()) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = muted, textAlign = TextAlign.Center, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Не се зареди по друга причина (най-често без връзка): неутрална плочка с „Опитай отново“. */
@Composable
private fun UnloadedPhoto(title: String?, modifier: Modifier, onRetry: () -> Unit) {
    val label = stringResource(R.string.photo_not_loaded)
    val spoken = if (title.isNullOrBlank()) label else stringResource(R.string.photo_not_loaded_named, title)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AppIconButton(Icons.Outlined.Refresh, stringResource(R.string.action_retry), onClick = onRetry, tint = muted)
        Text(label, style = MaterialTheme.typography.labelSmall, color = muted, textAlign = TextAlign.Center, maxLines = 2,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.clearAndSetSemantics { contentDescription = spoken })
    }
}

/** Колко пъти се е върнала връзката, докато екранът е показан — неуспелите миниатюри опитват пак. */
@Composable
private fun rememberReconnects(): Int {
    val reconnected = LocalAppContainer.current.reconnected
    var count by remember { mutableIntStateOf(0) }
    LaunchedEffect(reconnected) { reconnected.collect { count++ } }
    return count
}

/**
 * Преглед на снимки на цял екран: swipe между снимките, pinch/двоен тап за увеличение, споделяне.
 * Снимки по адрес (от статия/страница): [alts] — описанията им (в реда на [urls]), а
 * [pageUrl]/[pageTitle] — статията или страницата, която се споделя.
 */
@Composable
fun PhotoViewerScreen(
    album: String?,
    index: Int,
    urls: List<String>,
    onClose: () -> Unit,
    alts: List<String> = emptyList(),
    pageUrl: String = "",
    pageTitle: String = "",
) {
    // Отделни снимки по адрес (от статия/страница) не изискват зареждане на галерията.
    val vm = appViewModel { GalleryViewModel(it.siteRepository, load = !album.isNullOrBlank(), hasNetwork = it.connectivity::hasNetwork) }
    val state by vm.state.collectAsStateWithLifecycle()
    // Липсващите на сайта снимки — както ги е видяла мрежата на албума при отварянето (индексът е
    // в нея). Открити по-късно (и тук) не местят страниците, докато прегледът е отворен. След
    // смърт на процеса — едва когато записаните на диска са заредени (иначе „1 / 30“ вместо „1 / 9“
    // и индексът би сочил друга снимка).
    val ready = rememberPhotoMissesReady()
    val missingAtOpen = remember(ready) { if (ready) PhotoMisses.active() else null }
    val photos: List<GalleryPhoto> = if (!album.isNullOrBlank()) {
        missingAtOpen?.let { missing -> state.data?.withoutMissing(missing)?.firstOrNull { it.name == album }?.photos }.orEmpty()
    } else remember(urls, alts, pageUrl) { viewerPhotos(urls, alts, pageUrl) }
    if (photos.isNotEmpty()) PhotoViewer(photos, index, onClose, pageTitle)
    else Box(Modifier.fillMaxSize().background(Color.Black))
}

/**
 * Самият преглед. Тап — скрива/показва лентата отгоре (затвори, брояч, заглавие), плаващата
 * лента с действията долу ([ViewerToolbar]: споделяне, сайтът, описанието) и
 * системните ленти (потапящ режим). Плъзгане нагоре/надолу без увеличение — снимката следва
 * пръста, фонът избледнява, а след прага прегледът се затваря (иначе снимката се връща).
 * С екранен четец контролите не се крият.
 *
 * Снимка от албум „израства“ от плочката си в мрежата (общ елемент [galleryPhotoKey]), а фонът
 * потъмнява до черно; „Назад“ (и жестът — следва пръста) я прибира в плочката на показаната в
 * момента снимка. Ключът е само на текущата страница и не и при увеличение; при намалено движение
 * и извън навигацията — само избледняване (преходът е в ChitalishteRoot).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun PhotoViewer(photos: List<GalleryPhoto>, index: Int, onClose: () -> Unit, pageTitle: String = "") {
    val context = LocalContext.current
    val resources = LocalResources.current
    val density = LocalDensity.current
    val reduced = rememberReducedMotion()
    var controls by rememberSaveable { mutableStateOf(true) }
    // С екранен четец контролите на прегледа не се крият.
    val touchExploration = rememberIsTouchExplorationEnabled()
    val showControls = controls || touchExploration
    var zoomed by remember { mutableStateOf(false) }
    // „За снимката“: описанието на цял текст над плаващата лента.
    var info by rememberSaveable { mutableStateOf(false) }
    var height by remember { mutableIntStateOf(0) }
    // Изместването при плъзгане за затваряне.
    var dragY by remember { mutableFloatStateOf(0f) }
    val dragFraction = if (height > 0) (abs(dragY) / height).coerceIn(0f, 1f) else 0f

    // Черен фон: светли икони в лентите, а при скрити контроли — и самите ленти скрити.
    SystemBarIcons(darkStatusBackground = true, darkNavigationBackground = true)
    ImmersiveSystemBars(hidden = !showControls)
    // Жестът „назад“ е на навигацията: тя превърта прехода обратно (снимката се прибира в плочката си).

    // Името на екрана за TalkBack: статията/страницата или албумът — постоянно, а не при всяко
    // прелистване (номерът на снимката е в описанието ѝ).
    val subject = pageTitle.ifBlank { photos.getOrNull(index)?.album.orEmpty().let { if (it.isBlank()) it else albumTitle(it) } }
    val pane = if (subject.isBlank()) stringResource(R.string.gallery_title) else stringResource(R.string.photo_viewer_pane, subject)
    Box(
        Modifier.fillMaxSize().semantics { paneTitle = pane }.onSizeChanged { height = it.height }
            .background(Color.Black.copy(alpha = 1f - dragFraction * 0.75f)),
    ) {
        val pager = rememberPagerState(initialPage = index.coerceIn(0, photos.lastIndex)) { photos.size }
        // ←/→ от клавиатура прелистват. focusTarget, не focusable: без нова спирка за екранния четец.
        val keys = remember { FocusRequester() }
        val scope = rememberCoroutineScope()
        LaunchedEffect(Unit) { keys.requestFocus() }
        val threshold = height * DISMISS_FRACTION
        val fling = with(density) { DISMISS_VELOCITY.toPx() }
        HorizontalPager(
            pager, key = { photos[it].id }, beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize()
                .onKeyEvent { e ->
                    val step = when (e.key) {
                        Key.DirectionRight -> 1
                        Key.DirectionLeft -> -1
                        else -> return@onKeyEvent false
                    }
                    val to = (pager.targetPage + step).coerceIn(0, photos.lastIndex)
                    if (e.type == KeyEventType.KeyDown && to != pager.targetPage) {
                        scope.launch { if (reduced) pager.scrollToPage(to) else pager.animateScrollToPage(to) }
                    }
                    true
                }
                .focusRequester(keys)
                .focusTarget()
                // Само без увеличение — иначе вертикалното местене е на снимката.
                .draggable(
                    rememberDraggableState { dragY += it }, Orientation.Vertical, enabled = !zoomed,
                    onDragStopped = { velocity ->
                        when {
                            abs(dragY) > threshold || abs(velocity) > fling -> onClose()
                            reduced -> { dragY = 0f }
                            else -> animate(dragY, 0f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) { v, _ -> dragY = v }
                        }
                    },
                )
                // Изместването — в разположението (не в слоя): снимката, пусната по средата на
                // плъзгането, се прибира в плочката си от там, където е, а не от средата.
                .offset { IntOffset(0, dragY.roundToInt()) }
                .graphicsLayer {
                    val s = if (reduced) 1f else 1f - dragFraction * 0.15f
                    scaleX = s; scaleY = s
                },
        ) { page ->
            // Увеличението се нулира, когато страницата излезе от фокус (смяна на снимка).
            val photo = photos[page]
            ZoomableImage(
                photo, photoDescription(photo.title, page, photos.size, pageTitle), active = pager.settledPage == page,
                onTap = { controls = !controls }, onZoomChange = { zoomed = it },
                // Само текущата снимка от албум (не съседните страници и не увеличена) е общ елемент с плочката си.
                sharedKey = if (page == pager.currentPage && !zoomed && photo.album.isNotBlank()) galleryPhotoKey(photo) else null,
            )
        }
        // Прелистената снимка — към нея се връща мрежата на албума при „Назад“.
        LaunchedEffect(pager.currentPage) {
            photos.getOrNull(pager.currentPage)?.takeIf { it.album.isNotBlank() }?.let { ViewerReturn.opened(it.album, it.id) }
        }
        val current = photos[pager.currentPage.coerceIn(0, photos.lastIndex)]
        AnimatedVisibility(
            showControls,
            enter = if (reduced) EnterTransition.None else fadeIn(),
            exit = if (reduced) ExitTransition.None else fadeOut(),
            modifier = Modifier.graphicsLayer { alpha = 1f - (dragFraction * 4f).coerceAtMost(1f) },
        ) {
            Row(
                Modifier.fillMaxWidth().photoVeil(Color.Black, fade = ViewerVeilFade, text = BLACK_TEXT_VEIL, edge = 0.7f, up = false)
                    .statusBarsPadding().padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = ViewerVeilFade),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIconButton(Icons.Outlined.Close, stringResource(R.string.action_close), onClick = onClose, tint = Color.White)
                Text(
                    "${pager.currentPage + 1} / ${photos.size}" + if (current.title.isNotBlank()) "  ·  ${current.title}" else "",
                    color = Color.White, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        // Действията — в плаващата лента долу; скрива се заедно с горната.
        AnimatedVisibility(
            showControls,
            enter = if (reduced) EnterTransition.None else fadeIn() + slideInVertically { it / 2 },
            exit = if (reduced) ExitTransition.None else fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter).graphicsLayer { alpha = 1f - (dragFraction * 4f).coerceAtMost(1f) },
        ) {
            // „Отвори в сайта“: страницата на снимката (албумът, статията), иначе самата снимка.
            val link = current.pageUrl.ifBlank { current.fullUrl }.takeIf { it.startsWith("https://") }
            ViewerToolbar(
                caption = current.title,
                info = info,
                onInfo = { info = it },
                // Споделя се страницата (статията, албумът), а без нея — адресът на снимката.
                onShare = {
                    val share = PhotoShare.of(current, pageTitle, resources.getString(R.string.gallery_title))
                    Intents.share(context, share.subject, share.text)
                },
                onOpenSite = link?.let { { Intents.openUrl(context, it) } },
                reduced = reduced,
                modifier = Modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            )
        }
    }
}

/** Колко под бутоните избледнява воалът на горната лента. */
private val ViewerVeilFade = 32.dp

/** Снимките по адрес: описанието е заглавието им, а страницата — статията, от която са. */
internal fun viewerPhotos(urls: List<String>, alts: List<String>, pageUrl: String): List<GalleryPhoto> =
    urls.mapIndexed { i, u -> GalleryPhoto("u$i", alts.getOrNull(i).orEmpty().trim(), u, u, "", pageUrl) }

/** Какво се споделя от прегледа: темата и текстът (заглавие + адрес на страницата/снимката). */
internal data class PhotoShare(val subject: String, val text: String) {
    companion object {
        fun of(photo: GalleryPhoto, pageTitle: String, fallbackTitle: String): PhotoShare {
            val subject = pageTitle.ifBlank { photo.title }.ifBlank { photo.album }.ifBlank { fallbackTitle }
            val link = photo.pageUrl.ifBlank { photo.fullUrl }
            return PhotoShare(subject, if (subject == fallbackTitle) link else subject + "\n" + link)
        }
    }
}

/** Описанието за екранния четец: alt текстът, иначе „Снимка N от M“ (и статията, ако е известна). */
@Composable
private fun photoDescription(alt: String, index: Int, count: Int, pageTitle: String): String {
    if (alt.isNotBlank()) return alt
    val n = stringResource(R.string.photo_n_of_m, index + 1, count)
    return if (pageTitle.isBlank()) n else stringResource(R.string.photo_in, n, pageTitle)
}

/**
 * Снимка с pinch-to-zoom и местене; двоен тап — 2× / обратно; [active] = false нулира увеличението.
 *
 * Зарежда се оптимизираният вариант от сайта в около 2× размера на екрана (рязка и при 2×
 * увеличение); при по-голямо увеличение — оригиналът, но до 4× размера на екрана и без
 * запис в кеша в паметта. Докато идва, се вижда вече заредената миниатюра от мрежата/статията
 * (заместител от кеша в паметта), а не черен екран. Не се зареди нито един адрес — съобщение:
 * „липсва на сайта“ (404/410) или с „Опитай отново“ (без връзка и др.); неуспешен оригинал —
 * остава оптимизираният вариант. [onTap] — единичен тап; [onZoomChange] — дали е увеличена
 * (само докато е [active]).
 */
@Composable
internal fun ZoomableImage(
    photo: GalleryPhoto,
    description: String,
    active: Boolean,
    onTap: () -> Unit = {},
    onZoomChange: (Boolean) -> Unit = {},
    /** Ключът на общия елемент с плочката в албума ([galleryPhotoKey]) или `null`. */
    sharedKey: String? = null,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var bounds by remember { mutableStateOf(IntSize.Zero) }
    // Увеличено над 2× размера на зареждането — оригиналът; остава до нулирането.
    var original by remember { mutableStateOf(false) }
    var originalFailed by remember { mutableStateOf(false) }
    fun setTransform(t: ViewerTransform) {
        scale = t.scale; offset = t.offset
        if (scale > ORIGINAL_ABOVE && !originalFailed) original = true
    }
    // Увеличава се около пръстите, а не около центъра на снимката.
    val transform = rememberTransformableState { centroid, zoom, pan, _ ->
        setTransform(zoomAround(ViewerTransform(scale, offset), zoom, pan, centroid, bounds))
    }
    LaunchedEffect(active) {
        if (!active) { scale = 1f; offset = Offset.Zero; original = false }
    }
    val zoomed = scale > 1f
    LaunchedEffect(zoomed, active) { if (active) onZoomChange(zoomed) }
    val singleTap by rememberUpdatedState(onTap)
    val context = LocalContext.current
    val density = LocalDensity.current
    val screenW = with(density) { windowWidth().roundToPx() }
    val screenH = with(density) { windowHeight().roundToPx() }
    // Вече заредената миниатюра (мрежата на албума, статията) — заместител, докато идва голямата.
    val memory = remember(context) { SingletonImageLoader.get(context).memoryCache }
    val placeholder = remember(photo.thumbUrl, photo.fullUrl) {
        sitePhotoPlaceholderKey({ key -> memory?.get(MemoryCache.Key(key)) != null }, listOf(photo.thumbUrl, photo.fullUrl))
    }
    // Пропорцията на снимката (ширина/височина): от вече заредената миниатюра — още в първия кадър, за
    // да „израсне“ плочката точно до мястото на снимката; после — от заредената голяма снимка.
    var aspect by remember(photo.id) {
        mutableStateOf(placeholder?.let { memory?.get(MemoryCache.Key(it))?.image }?.let { ViewerAspect.of(it.width, it.height) })
    }
    val sources = remember(photo.fullUrl, photo.thumbUrl, screenW) { ViewerSources.of(photo.fullUrl, photo.thumbUrl, screenW * 2) }
    var attempt by remember(sources) { mutableIntStateOf(0) }
    // Всички адреси са без успех (и защо); [retry] — нов опит отначало (нова заявка, не от паметта на изгледа).
    var failure by remember(sources) { mutableStateOf<PhotoFailure?>(null) }
    var retry by remember(sources) { mutableIntStateOf(0) }
    val failed = failure
    if (failed != null) {
        PhotoLoadError(
            missing = failed == PhotoFailure.Missing,
            onRetry = { attempt = 0; originalFailed = false; failure = null; retry++ },
            modifier = Modifier.pointerInput(Unit) { detectTapGestures(onTap = { singleTap() }) },
        )
        return
    }
    val sized = sources.getOrElse(attempt) { photo.fullUrl }
    // Двата размера имат свои ключове в паметта: голямата снимка е заместител на оригинала.
    val request = remember(sized, original, placeholder, screenW, screenH, retry) {
        viewerRequest(context, if (original) photo.fullUrl else sized, sized, original, placeholder, screenW, screenH, retry > 0)
    }
    key(retry) {
        // Жестовете и увеличението — на целия екран (както досега); вътре — рамката на снимката в
        // пропорцията ѝ (с нея „прелита“ общият елемент), докато пропорцията не е известна — целият екран.
        Box(
            Modifier.fillMaxSize()
                .onSizeChanged { bounds = it }
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { singleTap() }, onDoubleTap = { tap ->
                        if (scale > 1f) {
                            scale = 1f; offset = Offset.Zero
                        } else {
                            // 2× около докоснатото място.
                            setTransform(zoomAround(ViewerTransform(1f, Offset.Zero), DOUBLE_TAP_ZOOM, Offset.Zero, tap, bounds))
                        }
                    })
                }
                // Жестът за мащабиране е активен само при увеличение, за да не пречи на swipe.
                .transformable(transform, lockRotationOnZoomPan = true, canPan = { scale > 1f })
                .graphicsLayer { scaleX = scale; scaleY = scale; translationX = offset.x; translationY = offset.y },
            contentAlignment = Alignment.Center,
        ) {
            val ratio = aspect
            AsyncImage(
                model = request,
                contentDescription = description,
                // В рамката на пропорцията — Crop (при прелитането от квадратната плочка снимката се
                // „отрязва“ плавно до цялата); без пропорция — Fit на целия екран.
                contentScale = if (ratio != null) ContentScale.Crop else ContentScale.Fit,
                onSuccess = { ViewerAspect.of(it.result.image.width, it.result.image.height)?.let { a -> aspect = a } },
                onError = {
                    when {
                        original -> { original = false; originalFailed = true }
                        attempt < sources.lastIndex -> attempt++
                        else -> failure = PhotoFailure.of(it.result.throwable).also { f ->
                            // Няма я и миниатюрата: в мрежата на албума вече няма да се показва.
                            if (f == PhotoFailure.Missing) recordMissingPhoto(photo.thumbUrl)
                        }
                    }
                },
                // Без собствен фон: при плъзгане за затваряне избледнява фонът на прегледа. Общият елемент —
                // преди размера (както корицата и снимката на новината): по време на прехода рамката се
                // мери в междинния размер.
                modifier = (if (sharedKey != null) Modifier.sharedElementKey(sharedKey) else Modifier)
                    .then(if (ratio != null) Modifier.aspectRatio(ratio) else Modifier.fillMaxSize()),
            )
        }
    }
}

/** Пропорцията на снимката за рамката ѝ в прегледа; `null` — неизвестна (нулев размер). */
internal object ViewerAspect {
    fun of(width: Int, height: Int): Float? = if (width > 0 && height > 0) width.toFloat() / height else null
}

/**
 * Заявката на прегледа за [data]: оптимизираният вариант [sized] в 2× размера на екрана, а
 * [original] — оригиналът до [ORIGINAL_SCREENS]× екрана. В ARGB_8888 (по подразбиране), не в
 * RGB_565 като миниатюрите: на цял екран и при увеличение преливанията се виждат.
 */
internal fun viewerRequest(
    context: Context,
    data: String,
    sized: String,
    original: Boolean,
    placeholder: String?,
    screenW: Int,
    screenH: Int,
    retry: Boolean,
): ImageRequest = ImageRequest.Builder(context)
    .data(data)
    .memoryCacheKey(data + if (original) ORIGINAL_KEY else VIEWER_KEY)
    .apply {
        // Повторният опит — от мрежата, не от диска.
        if (retry) diskCachePolicy(CachePolicy.WRITE_ONLY)
        if (original) {
            // До 4× екрана (увеличението е до 5×) и без запис в паметта: голям bitmap
            // само за този преглед не изтласква миниатюрите и кориците от кеша.
            size(screenW * ORIGINAL_SCREENS, screenH * ORIGINAL_SCREENS)
            precision(Precision.INEXACT)
            memoryCachePolicy(CachePolicy.READ_ONLY)
            placeholderMemoryCacheKey(sized + VIEWER_KEY)
        } else {
            size(screenW * 2, screenH * 2)
            precision(Precision.INEXACT)
            placeholder?.let { placeholderMemoryCacheKey(it) }
        }
    }
    .build()

/**
 * Снимката в прегледа не се зареди: ясно съобщение вместо черен екран — „липсва на сайта“
 * ([missing], без смисъл от нов опит) или общото с „Опитай отново“.
 */
@Composable
private fun PhotoLoadError(missing: Boolean, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Outlined.BrokenImage, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(48.dp))
        Text(
            stringResource(if (missing) R.string.photo_missing_on_site else R.string.photo_load_failed),
            color = Color.White, style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp),
        )
        if (!missing) {
            AppOutlinedButton(
                onClick = onRetry,
                modifier = Modifier.padding(top = 16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            ) { Text(stringResource(R.string.action_retry)) }
        }
    }
}

/** Увеличението и изместването на снимката в прегледа ([offset] — спрямо центъра, в пиксели). */
internal data class ViewerTransform(val scale: Float, val offset: Offset)

/**
 * Мащабиране с [zoom] около [centroid] (точката между пръстите в координатите на снимката преди
 * увеличението; неуказана — центърът) и местене с [pan]: точката под пръстите остава под тях.
 * Увеличението е от 1× до [MAX_ZOOM]; при 1× снимката е на мястото си.
 */
internal fun zoomAround(current: ViewerTransform, zoom: Float, pan: Offset, centroid: Offset, bounds: IntSize): ViewerTransform {
    val scale = (current.scale * zoom).coerceIn(1f, MAX_ZOOM)
    if (scale <= 1f) return ViewerTransform(1f, Offset.Zero)
    val center = Offset(bounds.width / 2f, bounds.height / 2f)
    val fromCenter = if (centroid.isSpecified) centroid - center else Offset.Zero
    // Точката под centroid при старото увеличение остава там и при новото, после — местенето.
    val offset = fromCenter + (current.offset - fromCenter) * (scale / current.scale) + pan
    return ViewerTransform(scale, clampToBounds(offset, scale, bounds))
}

/** Местенето не извежда снимката (увеличена [scale] пъти) извън екрана. */
internal fun clampToBounds(o: Offset, scale: Float, bounds: IntSize): Offset {
    val maxX = (bounds.width * (scale - 1f) / 2f).coerceAtLeast(0f)
    val maxY = (bounds.height * (scale - 1f) / 2f).coerceAtLeast(0f)
    return Offset(o.x.coerceIn(-maxX, maxX), o.y.coerceIn(-maxY, maxY))
}

private const val MAX_ZOOM = 5f
private const val DOUBLE_TAP_ZOOM = 2f
/** Над това увеличение се зарежда оригиналът (до 2× зареждането е рязко). */
private const val ORIGINAL_ABOVE = 2.05f
/** Оригиналът — най-много толкова пъти размера на екрана. */
private const val ORIGINAL_SCREENS = 4
private const val VIEWER_KEY = "#viewer"
private const val ORIGINAL_KEY = "#original"
/** Плъзгане за затваряне: след тази част от височината — или по-бързо от [DISMISS_VELOCITY]. */
private const val DISMISS_FRACTION = 0.18f
private val DISMISS_VELOCITY = 1500.dp

/**
 * Адресите за прегледа по ред на опитване: оптимизираният от сайта вариант в ширина
 * [widthPx] (≈ 2× екрана), после оригиналът, накрая миниатюрата (ако и той не се зареди).
 */
internal object ViewerSources {
    fun of(fullUrl: String, thumbUrl: String, widthPx: Int): List<String> =
        listOfNotNull(SiteImageUrls.optimized(fullUrl, widthPx), fullUrl, thumbUrl.takeIf { it.isNotBlank() }).distinct()
}
