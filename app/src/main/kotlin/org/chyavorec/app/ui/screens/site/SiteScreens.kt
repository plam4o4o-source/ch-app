package org.chyavorec.app.ui.screens.site

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Diversity3
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.Cottage
import androidx.compose.material.icons.outlined.PhotoAlbum
import androidx.compose.foundation.lazy.itemsIndexed
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.AppListItem
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.animateEntrance
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Rocket
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import org.chyavorec.app.ui.components.LeafRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.domain.model.ArticleDetail
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.ContentBlocksView
import org.chyavorec.app.ui.components.EmptyView
import org.chyavorec.app.ui.components.ReaderContent
import org.chyavorec.app.ui.components.ReaderModeButton
import org.chyavorec.app.ui.components.ReaderSettingsSheet
import org.chyavorec.app.ui.components.SkeletonCards
import org.chyavorec.app.ui.components.SkeletonList
import org.chyavorec.app.ui.components.StateContent
import org.chyavorec.app.ui.components.SyncBanner
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.donate.DonateEntry
import org.chyavorec.app.ui.screens.donate.DonateMemoryLink
import org.chyavorec.app.util.Intents
import org.chyavorec.core.TrustedLinks
import org.chyavorec.domain.model.SiteLink
import org.chyavorec.domain.model.SiteSection

fun sectionIcon(s: SiteSection): ImageVector = when (s) {
    SiteSection.ABOUT -> Icons.Outlined.AccountBalance
    SiteSection.HISTORY -> Icons.Outlined.History
    SiteSection.LIBRARY, SiteSection.CATALOG -> Icons.AutoMirrored.Outlined.MenuBook
    SiteSection.EVENTS -> Icons.Outlined.Event
    SiteSection.FOLKLORE -> Icons.Outlined.LibraryMusic
    SiteSection.ENSEMBLE -> Icons.Outlined.ChildCare
    SiteSection.DANCE -> Icons.Outlined.Diversity3
    SiteSection.CLUBS -> Icons.Outlined.Groups
    SiteSection.PROJECTS -> Icons.Outlined.Rocket
    SiteSection.DIGITAL_CLUB -> Icons.Outlined.Computer
    SiteSection.CONTACTS -> Icons.Outlined.Place
    SiteSection.GALLERY -> Icons.Outlined.Photo
    SiteSection.EXHIBITION -> Icons.Outlined.PhotoAlbum
    SiteSection.NEWS -> Icons.AutoMirrored.Outlined.Article
    SiteSection.DOCUMENTS, SiteSection.PUBLICATIONS -> Icons.Outlined.Folder
    SiteSection.DONATIONS -> Icons.Outlined.Favorite
    SiteSection.VILLAGE -> Icons.Outlined.Cottage
    SiteSection.NATURE -> Icons.Outlined.Landscape
    SiteSection.PRIVACY, SiteSection.TERMS -> Icons.Outlined.Policy
    SiteSection.ACCESSIBILITY -> Icons.Outlined.Accessibility
    SiteSection.OTHER -> Icons.Outlined.TheaterComedy
}

/** Страниците, които имат собствени екрани в приложението, не се дублират като „дейности“. */
private val nativeSections = setOf(
    SiteSection.NEWS, SiteSection.EVENTS, SiteSection.GALLERY, SiteSection.CONTACTS, SiteSection.CATALOG,
    SiteSection.PRIVACY, SiteSection.TERMS, SiteSection.DOCUMENTS, SiteSection.ACCESSIBILITY, SiteSection.PUBLICATIONS,
)

/** Отваря връзка от сайта: вътрешните страници — native, останалото — в Custom Tab. */
fun openSiteLink(link: SiteLink, navigate: (String) -> Unit, openExternal: (String) -> Unit) {
    when (link.kind) {
        SiteSection.NEWS -> navigate(Routes.NEWS)
        SiteSection.EVENTS -> navigate(Routes.EVENTS)
        SiteSection.GALLERY -> navigate(Routes.GALLERY)
        SiteSection.CONTACTS -> navigate(Routes.CONTACTS)
        SiteSection.CATALOG -> navigate(Routes.CATALOG)
        SiteSection.DOCUMENTS, SiteSection.PUBLICATIONS -> navigate(Routes.DOCUMENTS)
        // „За нас“ — разказът „За читалището“ (от същата и съседните страници), не самата страница.
        SiteSection.ABOUT -> navigate(Routes.ABOUT_CHITALISHTE)
        else -> navigate(Routes.page(link.url, link.title))
    }
}

@Composable
fun ActivitiesScreen(onBack: () -> Unit, navigate: (String) -> Unit, openExternal: (String) -> Unit) {
    val vm = appViewModel { LinksViewModel(it.siteRepository) }
    val state by vm.state.collectAsStateWithLifecycle()
    Scaffold(topBar = { BackTopBar(stringResource(R.string.activities_title), onBack) }) { padding ->
        LeafRefreshBox(state.refreshing, onRefresh = { vm.refresh() }, modifier = Modifier.padding(padding).fillMaxSize()) {
            StateContent(
                state = state.map { list -> list.filter { it.kind !in nativeSections } },
                onRetry = { vm.refresh() },
                isEmpty = { it.isEmpty() },
                skeleton = { SkeletonList(withImage = false) },
                empty = { EmptyView(stringResource(R.string.activities_empty), icon = Icons.Outlined.Diversity3) },
            ) { links ->
                LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                    item {
                        Text(stringResource(R.string.activities_intro), style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = ScreenGutter, vertical = 8.dp))
                    }
                    itemsIndexed(links, key = { _, l -> l.url }) { i, l ->
                        AppListItem(
                            headlineContent = { Text(l.title, style = MaterialTheme.typography.titleMedium) },
                            leadingContent = { Icon(sectionIcon(l.kind), null, tint = MaterialTheme.colorScheme.primary) },
                            trailingContent = { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null) },
                            modifier = Modifier.clickable { openSiteLink(l, navigate, openExternal) }.animateItem().animateEntrance(i),
                        )
                    }
                }
            }
        }
    }
}

/** Страницата за селото („Яворец“) — по адреса ѝ в сайта (SiteLinkClassifier). */
internal fun isVillagePage(url: String): Boolean =
    org.chyavorec.data.site.SiteLinkClassifier.classify("", android.net.Uri.parse(url).path.orEmpty()) == SiteSection.VILLAGE

/** Височината на яворовото листо над страницата „Яворец“ — малък знак, не илюстрация. */
private val VillageLeafHeight = 64.dp

@Composable
fun SitePageScreen(
    url: String, title: String, onBack: () -> Unit, navigate: (String) -> Unit, openLink: (String) -> Unit,
    /** Връщане без докосване (чужд адрес — още при отварянето, по време на прехода). */
    onLeave: () -> Unit = onBack,
) {
    // Само страници от сайта се показват тук като „наши“; чужд адрес — във външния браузър.
    val siteBaseUrl = LocalAppContainer.current.config.siteBaseUrl
    if (!TrustedLinks.isSiteUrl(url, siteBaseUrl)) {
        val context = LocalContext.current
        LaunchedEffect(url) {
            Intents.openUrl(context, url)
            onLeave()
        }
        return
    }
    val vm = appViewModel(key = "page-$url") { PageViewModel(url, it.siteRepository) }
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var readerSheet by rememberSaveable { mutableStateOf(false) }
    Scaffold(topBar = {
        BackTopBar(title.ifBlank { state.data?.title.orEmpty() }, onBack, actions = {
            ReaderModeButton(onClick = { readerSheet = true })
            AppIconButton(
                Icons.AutoMirrored.Outlined.OpenInNew, stringResource(R.string.action_open_site),
                onClick = { Intents.openUrl(context, url) },
            )
        })
    }) { padding ->
        LeafRefreshBox(state.refreshing, onRefresh = { vm.refresh() }, modifier = Modifier.padding(padding).fillMaxSize()) {
            StateContent(
                state = state, onRetry = { vm.refresh() }, isEmpty = { it.blocks.isEmpty() },
                skeleton = { SkeletonCards() },
                empty = { EmptyView(stringResource(R.string.page_empty), icon = Icons.AutoMirrored.Outlined.Article) },
                errorSubject = stringResource(R.string.subject_page),
            ) { page ->
                // „Конецът“ на прочетеното, както в статия: по текста на страницата (елемент 1 — след
                // лентата за синхронизация), само за текст поне ~1.5 екрана. Имената — с пакета им
                // (без нови import-и тук).
                val list = androidx.compose.foundation.lazy.rememberLazyListState()
                val village = androidx.compose.runtime.remember(url) { isVillagePage(url) }
                val read = org.chyavorec.app.ui.screens.news.rememberReadingProgress(list, index = 1)
                Box(Modifier.fillMaxSize()) {
                    LazyColumn(state = list, contentPadding = PaddingValues(bottom = 32.dp)) {
                        item { SyncBanner(state.fromCache, state.syncedAt, state.refreshError) }
                        // „Яворец“: над текста за селото пада яворовото листо — знакът, на който е кръстено.
                        if (village) {
                            item {
                                org.chyavorec.app.ui.components.MapleLeafMark(
                                    Modifier.fillMaxWidth().padding(top = 12.dp).height(VillageLeafHeight),
                                )
                            }
                        }
                        item {
                            ReaderContent(Modifier.padding(horizontal = AppSpacing.Reading, vertical = 12.dp)) {
                                ContentBlocksView(
                                    page.blocks,
                                    onLink = openLink,
                                    onImage = { img ->
                                        val alts = ArticleDetail.altsOf(page.blocks)
                                        navigate(Routes.viewerUrls(page.images, page.images.indexOf(img), page.images.map { alts[it].orEmpty() }, page.url, title.ifBlank { page.title }))
                                    },
                                    imageFallbackDescription = title.ifBlank { page.title }.ifBlank { null },
                                )
                            }
                        }
                        // Фотодокументалната изложба: „Имаш стари снимки? Дари спомен“.
                        if (DonateEntry.isExhibitionPage(url)) {
                            item { DonateMemoryLink(onClick = { navigate(Routes.DONATE) }, Modifier.padding(horizontal = 8.dp)) }
                        }
                        item {
                            Text(stringResource(R.string.page_source, url), style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(20.dp))
                        }
                    }
                    if (read.long.value) {
                        org.chyavorec.app.ui.screens.news.ReadingThread(
                            progress = { read.fraction.value },
                            modifier = Modifier.align(Alignment.TopStart).fillMaxWidth()
                                .height(org.chyavorec.app.ui.screens.news.ArticleReading.THREAD_HEIGHT),
                        )
                    }
                }
            }
        }
    }
    if (readerSheet) ReaderSettingsSheet(onDismiss = { readerSheet = false })
}
