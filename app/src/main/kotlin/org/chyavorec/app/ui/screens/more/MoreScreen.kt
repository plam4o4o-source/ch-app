package org.chyavorec.app.ui.screens.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AddHome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AppTopBar
import org.chyavorec.app.ui.components.FolkIconPlate
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkListPlate
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.LocalPaneSelection
import org.chyavorec.app.ui.components.PinSectionsSheet
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.components.TabReselectEffect
import org.chyavorec.app.ui.components.animateEntrance
import org.chyavorec.app.ui.components.rememberTabContentReady
import org.chyavorec.app.ui.navigation.PinnedShortcuts
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.home.quickActionsPerRow
import org.chyavorec.app.ui.screens.yavora.YavoraIcons
import org.chyavorec.app.ui.theme.FolkTokens
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.SiteLink
import org.chyavorec.domain.model.SiteSection

/**
 * Вход в „Още“: [route] — накъде води (и по него се отбелязва отвореният отдясно раздел на
 * таблета, [LocalPaneSelection]); [plate] — `false` за реда на приложението (обикновена икона).
 */
private class MoreEntry(
    val icon: ImageVector,
    val title: String,
    val subtitle: String?,
    val route: String?,
    val plate: Boolean = true,
    val onClick: () -> Unit,
)

/**
 * „Още“: четири бързи бутона отгоре (най-често търсеното — живото и практичното: съобщенията,
 * събитията, групите и клубовете, адресът и телефонът), под тях — стегнат списък по групи
 * (читалището, заниманията, приложението). Почти всичко се вижда на първия екран. На таблет
 * отвореният отдясно раздел е отбелязан и в списъка, и в бързите бутони.
 */
@Composable
fun MoreScreen(navigate: (String) -> Unit) {
    val c = LocalAppContainer.current
    var digitalClub by remember { mutableStateOf<SiteLink?>(null) }
    val scrollState = rememberScrollState()
    TabReselectEffect(Routes.MORE) { scrollState.animateScrollTo(0) }
    // Смяна на раздел, екранът е в началото: в първия кадър — бързите бутони и читалището, заниманията и
    // приложението — в следващия (виж rememberTabContentReady). Превъртян — целият веднага (по-краткото
    // съдържание би изместило мястото).
    val tabReady = rememberTabContentReady()
    val split = remember { !tabReady && scrollState.value == 0 }
    LaunchedEffect(Unit) {
        // „Дигитален клуб“ се показва само ако страницата съществува на сайта.
        digitalClub = (c.siteRepository.links(false) as? Outcome.Success)?.value?.data?.firstOrNull { it.kind == SiteSection.DIGITAL_CLUB }
    }
    // „Добави на началния екран“ — само ако launcher-ът поддържа закачане.
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val canPin = PinnedShortcuts.rememberSupported(context)
    var pinSheet by remember { mutableStateOf(false) }
    val pinFailed = stringResource(R.string.pin_failed)
    if (pinSheet) PinSectionsSheet(onFailed = { scope.launch { snackbar.showSnackbar(pinFailed) } }, onDismiss = { pinSheet = false })
    val selected = LocalPaneSelection.current
    fun go(route: String): () -> Unit = { navigate(route) }
    Scaffold(topBar = { AppTopBar(stringResource(R.string.tab_more), onSearch = { navigate(Routes.SEARCH) }) }, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(scrollState)) {
            // Бързите бутони: живото (съобщения, събития), групите, към които човек се присъединява,
            // и практичното (адрес, телефон, работно време). Галерията (разглеждане, не нещо, към което
            // се връщаш за дата или час) е в списъка.
            val quick = listOf(
                MoreEntry(FolkIcons.Messages, stringResource(R.string.messages_title), stringResource(R.string.more_messages_desc), Routes.MESSAGES, onClick = go(Routes.MESSAGES)),
                MoreEntry(FolkIcons.Events, stringResource(R.string.events_title), stringResource(R.string.more_events_desc), Routes.EVENTS, onClick = go(Routes.EVENTS)),
                MoreEntry(FolkIcons.Activities, stringResource(R.string.activities_title), stringResource(R.string.more_activities_desc), Routes.ACTIVITIES, onClick = go(Routes.ACTIVITIES)),
                MoreEntry(FolkIcons.Pin, stringResource(R.string.contacts_title), stringResource(R.string.more_contacts_desc), Routes.CONTACTS, onClick = go(Routes.CONTACTS)),
            )
            QuickRow(quick, selected, Modifier.padding(top = 4.dp))
            // Читалището (осморъка — общността).
            val centre = buildList {
                add(MoreEntry(FolkIcons.Chitalishte, stringResource(R.string.qa_about), stringResource(R.string.more_about_desc), Routes.ABOUT_CHITALISHTE, onClick = go(Routes.ABOUT_CHITALISHTE)))
                // ЯВОРА — помощникът на читалището (и за тези, които не минават през търсенето).
                add(MoreEntry(YavoraIcons.Mono, stringResource(R.string.yavora_entry), stringResource(R.string.yavora_entry_desc), Routes.YAVORA, onClick = go(Routes.YAVORA)))
                // „Стани член“ — до „За читалището“: заявлението за членство (на цял екран, не в панела).
                add(MoreEntry(FolkIcons.Membership, stringResource(R.string.join_title), stringResource(R.string.more_join_desc), Routes.JOIN, onClick = go(Routes.JOIN)))
                digitalClub?.let { l ->
                    val route = Routes.page(l.url, l.title)
                    add(MoreEntry(FolkIcons.Computer, l.title, stringResource(R.string.more_digital_desc), route, onClick = go(route)))
                }
                add(MoreEntry(FolkIcons.Gallery, stringResource(R.string.gallery_title), stringResource(R.string.more_gallery_desc), Routes.GALLERY, onClick = go(Routes.GALLERY)))
                // „Дари спомен“ — до галерията: стари снимки за фотоархива (рамкираният портрет — старата снимка).
                add(MoreEntry(FolkIcons.Profile, stringResource(R.string.donate_title), stringResource(R.string.more_donate_desc), Routes.DONATE, onClick = go(Routes.DONATE)))
                add(MoreEntry(FolkIcons.Documents, stringResource(R.string.documents_title), stringResource(R.string.more_documents_desc), Routes.DOCUMENTS, onClick = go(Routes.DOCUMENTS)))
            }
            GroupLabel(stringResource(R.string.more_group_chitalishte), top = 16.dp)
            EntryGroup(centre, selected, firstIndex = quick.size)
            if (split && !tabReady) return@Column
            GroupLabel(stringResource(R.string.more_group_pastimes))
            val pastimes = listOf(
                MoreEntry(FolkIcons.Embroider, stringResource(R.string.embroidery_title), stringResource(R.string.more_embroidery_desc), Routes.EMBROIDERY, onClick = go(Routes.EMBROIDERY)),
                MoreEntry(FolkIcons.Newspaper, stringResource(R.string.newspaper_title), stringResource(R.string.more_newspaper_desc), Routes.NEWSPAPER, onClick = go(Routes.NEWSPAPER)),
                MoreEntry(FolkIcons.Timeline, stringResource(R.string.timeline_title), stringResource(R.string.more_timeline_desc), Routes.TIMELINE, onClick = go(Routes.TIMELINE)),
                MoreEntry(FolkIcons.Quiz, stringResource(R.string.quiz_title), stringResource(R.string.more_quiz_desc), Routes.QUIZ, onClick = go(Routes.QUIZ)),
            )
            EntryGroup(pastimes, selected, firstIndex = quick.size + centre.size)
            GroupLabel(stringResource(R.string.more_group_app))
            val app = buildList {
                add(MoreEntry(Icons.Outlined.Settings, stringResource(R.string.settings_title), null, Routes.SETTINGS, plate = false, onClick = go(Routes.SETTINGS)))
                add(MoreEntry(Icons.Outlined.PrivacyTip, stringResource(R.string.privacy_title), null, Routes.PRIVACY, plate = false, onClick = go(Routes.PRIVACY)))
                if (canPin) add(MoreEntry(Icons.Outlined.AddHome, stringResource(R.string.pin_add), null, null, plate = false) { pinSheet = true })
                add(MoreEntry(Icons.Outlined.Info, stringResource(R.string.about_title), null, Routes.ABOUT, plate = false, onClick = go(Routes.ABOUT)))
            }
            EntryGroup(app, selected, firstIndex = quick.size + centre.size + pastimes.size)
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** Етикетът на група (шевичените бодове и главни букви) — заглавие за TalkBack. */
@Composable
private fun GroupLabel(text: String, top: Dp = 24.dp) {
    SectionLabel(text, Modifier.padding(start = ScreenGutter, top = top, bottom = 10.dp).semantics { heading() })
}

/**
 * Четирите бързи бутона: плочка-осморъка и надпис под нея. При тесен ред спрямо шрифта (едър
 * шрифт, телефон хоризонтално с лента) — два по два, като бързите действия на „Начало“.
 */
@Composable
private fun QuickRow(entries: List<MoreEntry>, selected: String?, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        val perRow = quickActionsPerRow(maxWidth, LocalDensity.current.fontScale)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            entries.chunked(perRow).forEachIndexed { r, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    row.forEachIndexed { i, e ->
                        QuickCell(e, isSelected = e.route != null && e.route == selected, index = r * perRow + i, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickCell(entry: MoreEntry, isSelected: Boolean, index: Int, modifier: Modifier) {
    val shape = MaterialTheme.shapes.medium
    val cs = MaterialTheme.colorScheme
    Column(
        modifier
            .animateEntrance(index)
            .clip(shape)
            .then(if (isSelected) Modifier.background(cs.secondaryContainer).border(SelectedBorder, cs.primary, shape) else Modifier)
            // Отметнат (отворен отдясно) — „избран“ и за TalkBack.
            .clickable(role = Role.Button, onClick = entry.onClick)
            .then(if (isSelected) SelectedSemantics else Modifier)
            .heightIn(min = 48.dp)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FolkIconPlate(entry.icon, FolkMotif.ROSETTE, size = 52.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            entry.title, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center,
            color = if (isSelected) cs.onSecondaryContainer else cs.onSurface,
            maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Група редове като едно цяло: редовете са един под друг с тънка пролука, горният и долният —
 * със заоблените ъгли на картата, вътрешните — с малки.
 */
@Composable
private fun EntryGroup(entries: List<MoreEntry>, selected: String?, firstIndex: Int) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        entries.forEachIndexed { i, e ->
            val top = if (i == 0) FolkTokens.RadiusCard else InnerCorner
            val bottom = if (i == entries.lastIndex) FolkTokens.RadiusCard else InnerCorner
            EntryRow(
                e, isSelected = e.route != null && e.route == selected,
                shape = RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom),
                modifier = Modifier.animateEntrance(firstIndex + i),
            )
        }
    }
}

@Composable
private fun EntryRow(entry: MoreEntry, isSelected: Boolean, shape: RoundedCornerShape, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isSelected) cs.secondaryContainer else cs.surfaceContainerHigh)
            .then(if (isSelected) Modifier.border(BorderStroke(SelectedBorder, cs.primary), shape) else Modifier)
            .clickable(role = Role.Button, onClick = entry.onClick)
            .then(if (isSelected) SelectedSemantics else Modifier)
            .heightIn(min = 56.dp)
            .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (entry.plate) {
            FolkListPlate(entry.icon, FolkMotif.ROSETTE)
        } else {
            Icon(entry.icon, null, tint = cs.onSurfaceVariant, modifier = Modifier.padding(horizontal = 6.dp).size(24.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            val ink = if (isSelected) cs.onSecondaryContainer else cs.onSurface
            // На цялата ширина: едноредов текст с многоточие иначе е по-тесен от абзаца си (и се брои за отрязан).
            Text(entry.title, style = MaterialTheme.typography.titleMedium, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth())
            entry.subtitle?.let {
                Text(
                    it, style = MaterialTheme.typography.bodySmall,
                    color = if (isSelected) cs.onSecondaryContainer else cs.onSurfaceVariant,
                    maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = cs.onSurfaceVariant)
    }
}

/** Вътрешните ъгли на редовете в група (външните — като на картите). */
private val InnerCorner = 6.dp

/** Отвореният отдясно раздел е „избран“ за TalkBack (другите — без „не е избран“ на всеки ред). */
private val SelectedSemantics = Modifier.semantics { selected = true }

/** Рамката на отметнатия (отворен отдясно на таблета) вход. */
private val SelectedBorder = 1.5.dp
