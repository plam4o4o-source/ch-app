package org.chyavorec.app.ui.screens.site

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.BrandedImageFallback
import org.chyavorec.app.ui.components.ContentStats
import org.chyavorec.app.ui.components.Emblem
import org.chyavorec.app.ui.components.LargeTitleTopBar
import org.chyavorec.app.ui.components.LeafRefreshBox
import org.chyavorec.app.ui.components.PageEndMark
import org.chyavorec.app.ui.components.ReadingMaxWidth
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.SectionHeader
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.components.SiteImage
import org.chyavorec.app.ui.components.SkeletonCards
import org.chyavorec.app.ui.components.StateContent
import org.chyavorec.app.ui.components.SyncBanner
import org.chyavorec.app.ui.components.TabletMinSide
import org.chyavorec.app.ui.components.animateEntrance
import org.chyavorec.app.ui.components.appTonalButtonColors
import org.chyavorec.app.ui.components.centredColumn
import org.chyavorec.app.ui.components.largeTitleScroll
import org.chyavorec.app.ui.components.rememberLargeTitleBehavior
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Intents
import org.chyavorec.data.repository.AboutStoryLoader
import org.chyavorec.domain.about.AboutStory
import org.chyavorec.domain.about.StoryEntry
import org.chyavorec.domain.about.StoryPage
import org.chyavorec.domain.model.StoryCard
import org.chyavorec.domain.model.StoryImage
import org.chyavorec.domain.model.StoryMoment

/**
 * „За читалището“ (предложение 8, вълна 32): историята на читалището като една подредена страница —
 * само от страниците на сайта ([AboutStoryLoader]): увод и сградата, ключовите вехи (с връзка към
 * „Лента на времето“), групите и съставите, клубовете, постиженията, проектите и накрая „Стани
 * член“ и контактите. Част, която сайтът няма (или е спряна), просто липсва; „Отвори в сайта“ е
 * винаги в лентата. Старата връзка (`/about`) води тук.
 */
@Composable
fun AboutChitalishteScreen(onBack: () -> Unit, navigate: (String) -> Unit, openLink: (String) -> Unit) {
    val container = LocalAppContainer.current
    val vm = appViewModel { AboutStoryViewModel(AboutStoryLoader(it.siteRepository, it.config.siteBaseUrl)) }
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val aboutUrl = state.data?.aboutUrl ?: StoryPage.ABOUT.url(container.config.siteBaseUrl)
    val titleBar = rememberLargeTitleBehavior()
    Scaffold(topBar = {
        LargeTitleTopBar(stringResource(R.string.qa_about), onBack, titleBar, actions = {
            IconButton(onClick = { Intents.openUrl(context, aboutUrl) }) {
                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = stringResource(R.string.action_open_site))
            }
        })
    }) { padding ->
        LeafRefreshBox(state.refreshing, onRefresh = { vm.refresh() }, modifier = Modifier.padding(padding).fillMaxSize()) {
            StateContent(
                state = state, onRetry = { vm.refresh() }, isEmpty = { false },
                skeleton = { SkeletonCards() }, empty = {},
                errorSubject = stringResource(R.string.subject_page),
            ) { story ->
                AboutStoryContent(
                    story, navigate, openSite = { Intents.openUrl(context, it) },
                    modifier = Modifier.largeTitleScroll(titleBar),
                    banner = { SyncBanner(state.fromCache, state.syncedAt, state.refreshError) },
                )
            }
        }
    }
}

/** Най-широкото място за картите на таблет (две колони); текстът остава до [ReadingMaxWidth]. */
private val StoryMaxWidth = 880.dp
private val CardGap = 12.dp

/** Разказът; [banner] — лентата за синхронизацията (най-отгоре). */
@Composable
internal fun AboutStoryContent(
    story: AboutStory,
    navigate: (String) -> Unit,
    openSite: (String) -> Unit,
    modifier: Modifier = Modifier,
    banner: @Composable () -> Unit = {},
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= TabletMinSide
        val columns = if (wide) 2 else 1
        val inner = minOf(maxWidth, StoryMaxWidth) - ScreenGutter * 2
        val cardWidth = (inner - CardGap * (columns - 1)) / columns
        val column = Modifier.centredColumn(StoryMaxWidth).padding(horizontal = ScreenGutter)
        // Текстът — до [ReadingMaxWidth] (около 70 знака на ред), подравнен вляво с картите.
        val text = Modifier.centredColumn(StoryMaxWidth).padding(horizontal = ScreenGutter).wrapContentWidth(Alignment.Start).widthIn(max = ReadingMaxWidth)
        fun open(url: String, title: String) = navigate(Routes.page(url, title))
        LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
            item(key = "banner") { banner() }
            item(key = "hero") { Hero(story, inner, wide, column.padding(top = 4.dp).animateEntrance(0)) }
            story.intro?.let { intro ->
                item(key = "intro") {
                    Text(intro, style = MaterialTheme.typography.bodyLarge, modifier = text.padding(top = 16.dp).animateEntrance(1))
                }
            }
            if (story.stats.isNotEmpty()) item(key = "stats") { ContentStats(story.stats, column.padding(top = 16.dp).animateEntrance(2)) }
            if (story.isBare) item(key = "bare") {
                Column(text.padding(top = 20.dp)) {
                    Text(stringResource(R.string.about_story_bare), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FilledTonalButton(onClick = { openSite(story.aboutUrl) }, colors = appTonalButtonColors(), modifier = Modifier.padding(top = 12.dp)) {
                        Text(stringResource(R.string.action_open_site))
                    }
                }
            }

            story.history?.let { h ->
                item(key = "history") {
                    Column(Modifier.animateEntrance(3)) {
                        Header(R.string.about_story_history_label, R.string.about_story_history_title)
                        h.lead?.let { Text(it, style = MaterialTheme.typography.bodyLarge, modifier = text.padding(bottom = 12.dp)) }
                        Moments(h.moments, text)
                        FlowRow2(text.padding(top = 8.dp)) {
                            FilledTonalButton(onClick = { navigate(Routes.TIMELINE) }, colors = appTonalButtonColors(), modifier = Modifier.heightIn(min = 48.dp)) {
                                Text(stringResource(R.string.about_story_timeline))
                            }
                            TextButton(onClick = { open(h.url, h.title) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text(stringResource(R.string.about_story_read_page))
                            }
                        }
                    }
                }
            }
            story.archive?.let { a ->
                item(key = "archive") {
                    EntryCard(a, cardWidth, label = stringResource(R.string.about_story_archive_label), onOpen = { open(a.url, a.title) },
                        modifier = column.padding(top = 16.dp).animateEntrance(4), columns = columns)
                }
            }

            if (story.groups.isNotEmpty()) {
                item(key = "groups") {
                    Column(Modifier.animateEntrance(5)) {
                        Header(R.string.about_story_groups_label, R.string.about_story_groups_title)
                        // Хоро от шевица (Lottie, веднъж при появата; при намалено движение — последният кадър).
                        org.chyavorec.app.ui.components.FolkEnsembleAnimation(
                            Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp).size(width = 128.dp, height = 96.dp),
                        )
                        CardGrid(story.groups, columns, column) { g, m -> EntryCard(g, cardWidth, null, { open(g.url, g.title) }, m) }
                    }
                }
            }

            story.clubs?.let { c ->
                item(key = "clubs") {
                    Column(Modifier.animateEntrance(6)) {
                        Header(R.string.about_story_clubs_label, R.string.about_story_clubs_title)
                        c.lead?.let { Text(it, style = MaterialTheme.typography.bodyLarge, modifier = text.padding(bottom = 12.dp)) }
                        CardGrid(c.cards, columns, column) { card, m -> ClubCard(card, onOpen = { open(c.url, c.title) }, modifier = m) }
                        ReadPage(text) { open(c.url, c.title) }
                    }
                }
            }

            if (story.achievements.isNotEmpty()) {
                item(key = "achievements") {
                    Column(Modifier.animateEntrance(7)) {
                        Header(R.string.about_story_achievements_label, R.string.about_story_achievements_title)
                        Achievements(story.achievements, columns, column)
                    }
                }
            }

            story.projects?.let { p ->
                item(key = "projects") {
                    Column(Modifier.animateEntrance(8)) {
                        Header(R.string.about_story_projects_label, R.string.about_story_projects_title)
                        CardGrid(p.cards, columns, column) { card, m -> ProjectCard(card, cardWidth, onOpen = { open(p.url, p.title) }, modifier = m) }
                        ReadPage(text) { open(p.url, p.title) }
                    }
                }
            }

            item(key = "join") { JoinCard(story, navigate, openSite, column.padding(top = 28.dp).animateEntrance(9)) }
            item(key = "end") { PageEndMark(Modifier.centredColumn(StoryMaxWidth)) }
        }
    }
}

/** Заглавката на раздел: етикетът с трите бода и заглавието (heading за TalkBack). */
@Composable
private fun Header(label: Int, title: Int) {
    SectionHeader(
        stringResource(title), label = stringResource(label),
        modifier = Modifier.centredColumn(StoryMaxWidth).padding(top = 32.dp, bottom = 12.dp),
    )
}

/** Бутоните един до друг, а когато не се събират (едър шрифт) — един под друг. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRow2(modifier: Modifier, content: @Composable () -> Unit) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { content() }
}

@Composable
private fun ReadPage(modifier: Modifier, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = modifier.padding(top = 4.dp).heightIn(min = 48.dp)) {
        Text(stringResource(R.string.about_story_read_page))
    }
}

/** Карти по [columns] на ред (на таблет — по две, еднакво високи). */
@Composable
private fun <T> CardGrid(items: List<T>, columns: Int, modifier: Modifier, card: @Composable (T, Modifier) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(CardGap)) {
        items.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(CardGap)) {
                row.forEach { card(it, Modifier.weight(1f).fillMaxHeight()) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/**
 * Снимката на сградата с името отгоре — върху тъмна завеса (scrim) за четимост. Без снимка —
 * фирменият фон с логото. Височината расте с текста (едър шрифт), снимката я запълва.
 */
@Composable
private fun Hero(story: AboutStory, width: Dp, wide: Boolean, modifier: Modifier) {
    Box(modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)) {
        val image = story.heroImage
        if (image != null) {
            SiteImage(image.url, width = width, contentDescription = image.alt, modifier = Modifier.matchParentSize())
        } else {
            BrandedImageFallback(Modifier.matchParentSize())
        }
        Row(
            Modifier.fillMaxWidth().padding(top = if (wide) 200.dp else 140.dp).background(Scrim)
                .padding(start = 18.dp, end = 18.dp, top = 36.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Emblem(56.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.semantics(mergeDescendants = true) { heading() }) {
                Text(stringResource(R.string.about_story_org_label).uppercase(), style = MaterialTheme.typography.labelSmall, color = Brand.GoldLight)
                Text(stringResource(R.string.about_story_org_name), style = MaterialTheme.typography.headlineMedium, color = Brand.Parchment)
                val place = stringResource(R.string.about_story_place)
                val line = story.foundedYear?.let { "$place · " + stringResource(R.string.about_story_founded, it) } ?: place
                Text(line, style = MaterialTheme.typography.bodyMedium, color = Brand.GoldLight)
            }
        }
    }
}

/**
 * Завесата зад текста върху снимка: само под самия текст (колкото и да расте с едрия шрифт) —
 * отгоре прозрачна, под първия ред вече тъмна, отдолу почти черна.
 */
private val Scrim = Brush.verticalGradient(0f to Color.Transparent, 0.3f to Color.Black.copy(alpha = 0.55f), 1f to Color.Black.copy(alpha = 0.82f))

/** Ключовите вехи — като лента: година в Cormorant, златна нишка, събитието и снимка (ако има). */
@Composable
private fun Moments(moments: List<StoryMoment>, modifier: Modifier) {
    val gold = LocalExtendedColors.current.gold
    Column(modifier) {
        moments.forEachIndexed { i, m ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).semantics(mergeDescendants = true) {}) {
                Text(
                    m.label, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(MomentLabelWidth).padding(top = 2.dp),
                )
                // Нишката с възел: по цялата височина на вехата, без края след последната.
                Box(Modifier.width(20.dp).fillMaxHeight()) {
                    Box(Modifier.align(Alignment.TopCenter).padding(top = 10.dp).size(9.dp).background(gold, CircleShape))
                    if (i < moments.lastIndex) {
                        Box(Modifier.align(Alignment.TopCenter).padding(top = 22.dp).width(1.5.dp).fillMaxHeight().background(gold.copy(alpha = 0.5f)))
                    }
                }
                Column(Modifier.weight(1f).padding(start = 8.dp, bottom = 18.dp)) {
                    Text(m.title, style = MaterialTheme.typography.titleMedium)
                    m.text?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp)) }
                    m.image?.let { img ->
                        SiteImage(
                            img.url, width = 280.dp, contentDescription = img.alt,
                            modifier = Modifier.padding(top = 8.dp).widthIn(max = 280.dp).fillMaxWidth().aspectRatio(1.6f).clip(MaterialTheme.shapes.small),
                        )
                    }
                }
            }
        }
    }
}

private val MomentLabelWidth = 104.dp

/** Снимка със завеса и заглавие върху нея — общото на групите, изложбата и проектите. */
@Composable
private fun PhotoHeader(image: StoryImage?, title: String, label: String?, width: Dp) {
    Box(Modifier.fillMaxWidth().heightIn(min = 190.dp)) {
        if (image != null) {
            SiteImage(image.url, width = width, contentDescription = image.alt, modifier = Modifier.matchParentSize())
        } else {
            BrandedImageFallback(Modifier.matchParentSize())
        }
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(top = 96.dp).background(Scrim)
                .padding(start = 16.dp, end = 16.dp, top = 32.dp, bottom = 14.dp),
        ) {
            label?.let { Text(it.uppercase(), style = MaterialTheme.typography.labelSmall, color = Brand.GoldLight) }
            Text(title, style = MaterialTheme.typography.headlineSmall, color = Brand.Parchment, modifier = Modifier.semantics { heading() })
        }
    }
}

/** Група или изложбата: снимка, заглавие и увод — докосването отваря страницата ѝ. */
@Composable
private fun EntryCard(entry: StoryEntry, width: Dp, label: String?, onOpen: () -> Unit, modifier: Modifier = Modifier, columns: Int = 1) {
    AppCard(modifier.fillMaxWidth(), onClick = onOpen, onClickLabel = stringResource(R.string.about_story_open)) {
        PhotoHeader(entry.image, entry.title, label, if (columns > 1) width * columns else width)
        entry.text?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp)) }
    }
}

/** Клуб: малка снимка вляво, етикетът („Клуб“/„Кръжок“), името и кратко описание. */
@Composable
private fun ClubCard(card: StoryCard, onOpen: () -> Unit, modifier: Modifier) {
    AppCard(modifier, onClick = onOpen, onClickLabel = stringResource(R.string.about_story_open)) {
        Row(Modifier.padding(12.dp)) {
            val img = card.image
            if (img != null) {
                SiteImage(img.url, width = 88.dp, contentDescription = img.alt, thumbnail = true,
                    modifier = Modifier.size(88.dp).clip(MaterialTheme.shapes.small))
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f)) {
                card.label?.let { Text(it.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary) }
                Text(card.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                card.text?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 4, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

/** Проект: снимка с етикета и името, после описанието, финансирането и състоянието. */
@Composable
private fun ProjectCard(card: StoryCard, width: Dp, onOpen: () -> Unit, modifier: Modifier) {
    AppCard(modifier, onClick = onOpen, onClickLabel = stringResource(R.string.about_story_open)) {
        PhotoHeader(card.image, card.title, card.label, width)
        Column(Modifier.padding(16.dp)) {
            card.text?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            card.note?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 10.dp)) }
            card.status?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp)) }
        }
    }
}

/** Постиженията — в една карта със златна рамка: купа, заглавие, текст и чие е („Клуб за народни танци · Разград · 2026“). */
@Composable
private fun Achievements(items: List<StoryCard>, columns: Int, modifier: Modifier) {
    AppCard(modifier.fillMaxWidth(), accent = true) {
        CardGrid(items, columns, Modifier.padding(vertical = 14.dp, horizontal = 14.dp)) { a, m ->
            Row(m.semantics(mergeDescendants = true) {}.padding(vertical = 4.dp)) {
                Icon(Icons.Outlined.EmojiEvents, null, tint = LocalExtendedColors.current.gold, modifier = Modifier.padding(top = 2.dp).size(22.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(a.title, style = MaterialTheme.typography.titleSmall)
                    a.text?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    val source = listOfNotNull(a.label, a.note).joinToString(" · ")
                    if (source.isNotEmpty()) Text(source, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
    }
}

/** Краят: „Стани член“, „Контакти“ и „Отвори в сайта“. */
@Composable
private fun JoinCard(story: AboutStory, navigate: (String) -> Unit, openSite: (String) -> Unit, modifier: Modifier) {
    AppCard(modifier.fillMaxWidth(), accent = true) {
        Column(Modifier.padding(20.dp)) {
            SectionLabel(stringResource(R.string.about_story_join_label))
            Text(
                stringResource(R.string.about_story_join_title), style = MaterialTheme.typography.headlineMedium,
                color = LocalExtendedColors.current.heading.takeIf { it.isSpecified } ?: MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp).semantics { heading() },
            )
            Text(stringResource(R.string.about_story_join_text), style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp, bottom = 14.dp))
            FlowRow2(Modifier.fillMaxWidth()) {
                Button(onClick = { navigate(Routes.JOIN) }, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.join_title)) }
                OutlinedButton(onClick = { navigate(Routes.CONTACTS) }, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.contacts_title)) }
                TextButton(onClick = { openSite(story.aboutUrl) }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.action_open_site))
                }
            }
        }
    }
}
