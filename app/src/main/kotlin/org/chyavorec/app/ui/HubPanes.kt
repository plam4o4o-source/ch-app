package org.chyavorec.app.ui

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.DetailPane
import org.chyavorec.app.ui.components.FolkIconPlate
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.LocalDetailPane
import org.chyavorec.app.ui.components.ShevitsaStrip
import org.chyavorec.app.ui.components.UnlockGate
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.gallery.GalleryScreen
import org.chyavorec.app.ui.screens.messages.MessagesScreen
import org.chyavorec.app.ui.screens.my.CardScreen
import org.chyavorec.app.ui.screens.my.HistoryScreen
import org.chyavorec.app.ui.screens.my.LoansScreen
import org.chyavorec.app.ui.screens.my.MembershipScreen
import org.chyavorec.app.ui.screens.my.ProfileScreen
import org.chyavorec.app.ui.screens.my.WantToReadScreen
import org.chyavorec.app.ui.screens.settings.AboutAppScreen
import org.chyavorec.app.ui.screens.settings.NotificationSettingsScreen
import org.chyavorec.app.ui.screens.settings.PrivacyScreen
import org.chyavorec.app.ui.screens.settings.SettingsScreen
import org.chyavorec.app.ui.screens.site.AboutChitalishteScreen
import org.chyavorec.app.ui.screens.site.ActivitiesScreen
import org.chyavorec.app.ui.screens.site.ContactsScreen
import org.chyavorec.app.ui.screens.site.DocumentsScreen
import org.chyavorec.app.ui.screens.site.SitePageScreen
import org.chyavorec.app.ui.screens.yavora.YavoraScreen
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.ShevitsaMotif

/*
 * „Още“ и „Моето“ на таблет (хоризонтално): плочките вляво, избраният раздел — вдясно
 * ([org.chyavorec.app.ui.components.ListDetailPane]). Кои раздели отиват отдясно казва
 * [org.chyavorec.app.ui.navigation.ListDetail]; тук е само как се показват. На телефон — както досега.
 */

/** Какво трябва на разделите отдясно от навигацията на приложението. */
internal class HubPaneActions(
    val navigate: (String) -> Unit,
    val openLink: (String) -> Unit,
    val openExternal: (String) -> Unit,
    val onLogin: () -> Unit,
    val onCardFullscreen: () -> Unit,
    val signedIn: Boolean,
) {
    /** Връзките от раздела в [pane]: друг раздел на панела — над този („Назад“ се връща), не вместо него. */
    fun inPane(pane: DetailPane?): HubPaneActions = if (pane == null) this else HubPaneActions(
        navigate = { r -> pane.fromDetail { this.navigate(r) } },
        openLink = { u -> pane.fromDetail { this.openLink(u) } },
        openExternal = openExternal, onLogin = onLogin, onCardFullscreen = onCardFullscreen, signedIn = signedIn,
    )
}

/**
 * Разделът [route] отдясно на плочките; „Назад“ в лентата му се връща към предишния раздел
 * на панела или го затваря ([close]). Личните екрани — зад отключването, както на цял екран
 * (отказът затваря детайла).
 */
@Composable
internal fun HubPaneDetail(route: String, close: () -> Unit, actions: HubPaneActions) {
    val pane = LocalDetailPane.current
    val a = remember(actions, pane) { actions.inPane(pane) }
    when (route.substringBefore('?')) {
        Routes.MESSAGES -> UnlockGate(close, required = a.signedIn) { MessagesScreen(close, a.openLink) }
        Routes.ACTIVITIES -> ActivitiesScreen(close, a.navigate, a.openExternal)
        Routes.ABOUT_CHITALISHTE -> AboutChitalishteScreen(close, a.navigate, a.openLink)
        Routes.GALLERY -> GalleryScreen(close, a.navigate)
        Routes.DOCUMENTS -> DocumentsScreen(close, a.openLink, a.navigate)
        Routes.CONTACTS -> ContactsScreen(close)
        Routes.EMBROIDERY -> org.chyavorec.app.ui.screens.embroidery.EmbroideryScreen(close)
        Routes.NEWSPAPER -> org.chyavorec.app.ui.screens.newspaper.NewspaperScreen(close, a.navigate)
        Routes.TIMELINE -> org.chyavorec.app.ui.screens.timeline.TimelineScreen(close, a.navigate)
        Routes.QUIZ -> org.chyavorec.app.ui.screens.quiz.QuizScreen(close)
        Routes.YAVORA -> YavoraScreen(close, a.navigate, a.openLink, a.openExternal)
        Routes.SETTINGS -> SettingsScreen(close, a.navigate)
        Routes.PRIVACY -> PrivacyScreen(close, a.navigate)
        Routes.ABOUT -> AboutAppScreen(close)
        "page" -> {
            val uri = Uri.parse(route)
            SitePageScreen(uri.getQueryParameter("url").orEmpty(), uri.getQueryParameter("title").orEmpty(), close, a.navigate, a.openLink)
        }
        Routes.CARD -> UnlockGate(close) { CardScreen(close, onFullscreen = a.onCardFullscreen, onLogin = a.onLogin) }
        Routes.LOANS -> UnlockGate(close) {
            LoansScreen(close, onLogin = a.onLogin, onOpenBook = { a.navigate(Routes.book(it, personal = true)) }, onOpenHistory = { a.navigate(Routes.HISTORY) })
        }
        Routes.HISTORY -> UnlockGate(close) { HistoryScreen(close, a.navigate, onLogin = a.onLogin) }
        // Като другите раздели на „Моето“ — в панела; книгата от него — над него в панела (виж ListDetail).
        Routes.WANT_TO_READ -> WantToReadScreen(close, a.navigate)
        Routes.MEMBERSHIP -> UnlockGate(close, required = a.signedIn) { MembershipScreen(close, onLogin = a.onLogin, onJoin = { a.navigate(Routes.JOIN) }) }
        Routes.PROFILE -> UnlockGate(close) { ProfileScreen(close) }
        Routes.NOTIFICATIONS -> NotificationSettingsScreen(close)
        else -> if (route.startsWith("book/")) PaneDetail(route, close, a.navigate, a.openLink)
    }
}

/**
 * Отдясно, докато няма избран раздел — тих знак на хъба вместо широки празни плочки: плочката
 * му (розетка за „Още“ — читалището, ромб за „Моето“ — библиотеката), един ред подсказка и
 * къса бледа лента шевица със същия мотив. Неподвижно — в покой не струва нищо.
 *
 * Защо не първият раздел: „Моето“ започва с личната карта (зад отключване и вход), а „Още“ — със
 * съобщенията (биха се отбелязали като видени); самото влизане в раздела би зареждало от мрежата,
 * а „Назад“ би затваряло нещо, което читателят не е избирал.
 */
@Composable
internal fun HubPanePlaceholder(hub: String) {
    val mine = hub == Routes.MY
    PanePlaceholder(
        icon = if (mine) FolkIcons.Books else FolkIcons.Chitalishte,
        motif = if (mine) FolkMotif.RHOMBUS else FolkMotif.ROSETTE,
        band = if (mine) ShevitsaMotif.RHOMBUS else ShevitsaMotif.ROSETTE,
        hint = stringResource(if (mine) R.string.hub_pane_hint_my else R.string.hub_pane_hint),
    )
}

/**
 * Каталогът на широк екран, докато няма избрана книга: резултатите вляво (а не разтеглени по целия
 * таблет), отдясно — същият тих знак (книга в ромб) и подсказка къде ще се отвори книгата.
 */
@Composable
internal fun CatalogPanePlaceholder() {
    PanePlaceholder(FolkIcons.Catalog, FolkMotif.RHOMBUS, ShevitsaMotif.RHOMBUS, stringResource(R.string.catalog_pane_hint))
}

/** Празният десен панел: плочка-знак, ред подсказка и къса бледа лента шевица. */
@Composable
private fun PanePlaceholder(icon: ImageVector, motif: FolkMotif, band: ShevitsaMotif, hint: String) {
    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Column(
                Modifier.widthIn(max = 360.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                FolkIconPlate(
                    icon, motif,
                    Modifier.clearAndSetSemantics { }, size = 72.dp,
                    container = MaterialTheme.colorScheme.surfaceContainerHigh, content = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    hint,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(20.dp))
                ShevitsaStrip(
                    band,
                    LocalExtendedColors.current.gold.copy(alpha = PLACEHOLDER_BAND_ALPHA),
                    Modifier.width(96.dp).height(10.dp),
                )
            }
        }
    }
}

/** Лентата под подсказката — по-бледа от знака в края на страница: само загатната. */
private const val PLACEHOLDER_BAND_ALPHA = 0.35f
