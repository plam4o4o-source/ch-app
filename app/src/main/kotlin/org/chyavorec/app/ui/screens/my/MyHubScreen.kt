package org.chyavorec.app.ui.screens.my

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.AppTopBar
import org.chyavorec.app.ui.components.DemoBanner
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.SecureScreen
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.ui.components.TabReselectEffect
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.TileGrid
import org.chyavorec.app.ui.components.TileItem
import org.chyavorec.app.ui.components.MembershipPill
import org.chyavorec.app.ui.components.OnDarkSurfaceStatuses
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.data.catalog.ReadingYear
import org.chyavorec.data.repository.AuthState
import org.chyavorec.data.repository.CapabilitiesStatus
import org.chyavorec.domain.model.LoanSummary

@Composable
fun accountViewModel(): AccountViewModel = appViewModel(key = "account") { AccountViewModel(it) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyHubScreen(navigate: (String) -> Unit) {
    val vm = accountViewModel()
    val auth by vm.authState.collectAsStateWithLifecycle()
    val capsStatus by vm.capabilitiesStatus.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val selfCard by vm.selfCard.collectAsStateWithLifecycle()
    var confirmLogout by remember { mutableStateOf(false) }
    val signedIn = auth is AuthState.SignedIn
    // Номерът на картата (влязъл читател или въведена карта) не бива да остава в „Скорошни“ и в снимки.
    if (signedIn || selfCard != null) SecureScreen()
    // Ако при първото зареждане сървърът не е отговорил, входът би останал скрит —
    // при всяко показване на „Моето“ питаме отново (без мрежа, ако вече е известно).
    LaunchedEffect(Unit) { vm.refreshCapabilities() }
    val scrollState = rememberScrollState()
    TabReselectEffect(Routes.MY) { scrollState.animateScrollTo(0) }

    Scaffold(topBar = {
        AppTopBar(stringResource(R.string.tab_my), onSearch = { navigate(Routes.SEARCH) })
    }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(scrollState)) {
            DemoBanner(vm.isDemo)
            if (signedIn) {
                val p = profile.data
                Surface(
                    color = Brand.Ink, contentColor = Brand.Parchment, shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                ) {
                    Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = Brand.Gold, contentColor = Brand.Ink, modifier = Modifier.size(56.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text(p?.fullName?.takeIf { it.isNotBlank() }?.split(' ')?.mapNotNull { it.firstOrNull() }?.take(2)?.joinToString("") ?: "·",
                                    style = MaterialTheme.typography.headlineSmall)
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            val name = p?.fullName?.takeIf { it.isNotBlank() }
                            when {
                                name != null -> Text(name, style = MaterialTheme.typography.headlineSmall)
                                p != null -> Text(stringResource(R.string.my_profile), style = MaterialTheme.typography.headlineSmall)
                                profile.error != null -> TextButton(onClick = { vm.loadProfile() }) {
                                    Text(stringResource(R.string.action_retry), color = Brand.GoldLight)
                                }
                                else -> Text(stringResource(R.string.loading), style = MaterialTheme.typography.headlineSmall)
                            }
                            p?.let { Text(stringResource(R.string.reader_number, it.cardNumber), style = MaterialTheme.typography.bodyMedium, color = Brand.GoldLight) }
                            p?.membership?.let { OnDarkSurfaceStatuses { MembershipPill(it.status, Modifier.padding(top = 6.dp)) } }
                        }
                    }
                }
                // Именният ден на читателя: китка здравец и поздрав (само ако името е сред днешните).
                ReaderNameDayCard(p?.fullName, rememberToday(), Modifier.padding(bottom = 8.dp))
            } else {
                GuestCard(
                    capsStatus, hasCard = selfCard != null,
                    onLogin = { navigate(Routes.LOGIN) }, onAddCard = { navigate(Routes.CARD) }, onRetry = vm::refreshCapabilities,
                )
            }

            // „Моята читателска година“ — през декември и януари голяма, най-горе.
            if (signedIn) YearCards(prominent = true, navigate = navigate)

            SectionLabel(stringResource(R.string.my_section_library), Modifier.padding(start = ScreenGutter, top = 8.dp, bottom = 12.dp))
            val cachedLoans = rememberCachedLoans()
            val today = rememberToday()
            val booksLine = loanSummaryLine(remember(cachedLoans, today) { LoanSummary.of(cachedLoans, today) }, cachedLoans)
            val tiles = buildList {
                add(TileItem(FolkIcons.Card, stringResource(R.string.my_card),
                    if (signedIn) stringResource(R.string.my_card_desc) else if (selfCard != null) stringResource(R.string.my_card_self_desc) else stringResource(R.string.my_card_add_desc),
                    // След входа картата прелита тук; докато е показана примерната карта — ключът е неин.
                    sharedKey = if (signedIn || selfCard != null) LIBRARY_CARD_KEY else null) {
                    navigate(Routes.CARD)
                })
                // Влязъл читател — следващият срок / просрочените (от кеша); иначе общото описание.
                // Без вход описанието казва, че плочката иска вход („… · след вход“) — вътре е поканата.
                val booksDesc = booksLine ?: stringResource(if (signedIn) R.string.my_books_desc else R.string.my_books_guest_desc)
                add(TileItem(FolkIcons.Books, stringResource(R.string.my_books), booksDesc) { navigate(Routes.LOANS) })
                // „Искам да прочета“ — и без вход (списъкът е само на устройството).
                add(TileItem(FolkIcons.Bookmark, stringResource(R.string.want_title), wantToReadTileSubtitle()) { navigate(Routes.WANT_TO_READ) })
                add(TileItem(FolkIcons.Membership, stringResource(R.string.my_membership),
                    stringResource(if (signedIn) R.string.my_membership_desc else R.string.my_membership_guest_desc)) { navigate(Routes.MEMBERSHIP) })
                if (signedIn) add(TileItem(FolkIcons.History, stringResource(R.string.history_title), stringResource(R.string.my_history_desc)) { navigate(Routes.HISTORY) })
                if (signedIn) add(TileItem(FolkIcons.Profile, stringResource(R.string.my_profile), stringResource(R.string.my_profile_desc)) { navigate(Routes.PROFILE) })
                add(TileItem(FolkIcons.Notifications, stringResource(R.string.my_notifications), stringResource(R.string.my_notifications_desc)) { navigate(Routes.NOTIFICATIONS) })
            }
            TileGrid(tiles, motif = FolkMotif.RHOMBUS)
            Spacer(Modifier.height(8.dp))

            // Членската карта на ЧИТАЛИЩЕТО — отделно от библиотеката (свой вход: членски номер и ПИН),
            // и проверката ѝ от служителите (свой вход: код от администратора).
            SectionLabel(stringResource(R.string.my_section_centre), Modifier.padding(start = ScreenGutter, top = 8.dp, bottom = 12.dp))
            val members = LocalAppContainer.current.memberCardRepository
            val member by members.session.collectAsStateWithLifecycle()
            val verifiers = LocalAppContainer.current.memberVerifierRepository
            val verifier by verifiers.session.collectAsStateWithLifecycle()
            LaunchedEffect(members, verifiers) {
                members.ensureLoaded()
                verifiers.ensureLoaded()
            }
            TileGrid(
                listOf(
                    TileItem(FolkIcons.Chitalishte, stringResource(R.string.member_card_title),
                        stringResource(if (member != null) R.string.member_tile_desc_in else R.string.member_tile_desc_out)) {
                        navigate(Routes.MEMBER_CARD)
                    },
                    TileItem(FolkIcons.Scan, stringResource(R.string.verify_title),
                        stringResource(if (verifier != null) R.string.verify_tile_desc_in else R.string.verify_tile_desc_out)) {
                        navigate(Routes.MEMBER_VERIFY)
                    },
                ),
                motif = FolkMotif.RHOMBUS,
                firstIndex = tiles.size,
            )
            Spacer(Modifier.height(8.dp))

            // „Моето четене“ — само за влязъл читател с история (иначе нищо, без празно място).
            if (signedIn) ReadingSection(onOpenHistory = { navigate(Routes.HISTORY) }, navigate = navigate)

            if (signedIn) {
                OutlinedButton(onClick = { confirmLogout = true }, modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.action_logout))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    // Има ли какво да се пази в читателския дневник — питането е при отварянето на потвърждението.
    val hasDiary by produceState<Boolean?>(null, confirmLogout) { value = if (confirmLogout) vm.diaryHasEntries() else null }
    val diary = hasDiary
    if (confirmLogout && diary != null) {
        LogoutDialog(
            hasDiary = diary,
            onConfirm = { keepDiary -> confirmLogout = false; vm.logout(keepDiary) },
            onDismiss = { confirmLogout = false },
        )
    }
}

/**
 * Читател без вход: вместо плоска карта „Здравей!“ — примерната читателска карта (същата като
 * във въведението, [SampleCardPreview]) с „Така ще изглежда картата ти“ и под нея входът или
 * добавянето на карта. С вече въведена карта примерът не се показва (картата е в плочката).
 */
@Composable
private fun GuestCard(caps: CapabilitiesStatus, hasCard: Boolean, onLogin: () -> Unit, onAddCard: () -> Unit, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 12.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (!hasCard) {
            SampleCardPreview()
            Spacer(Modifier.height(16.dp))
        }
        when {
            caps is CapabilitiesStatus.Known && caps.caps.login -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(onClick = onLogin, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.AutoMirrored.Outlined.Login, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.action_login))
                }
                // Картата се въвежда и без онлайн вход.
                if (!hasCard) {
                    TextButton(onClick = onAddCard, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.action_add_card)) }
                }
            }
            // Без връзка не знаем дали входът е включен — не казваме „не е включен“. Картата
            // се добавя и без връзка, затова бутонът остава; бележката е кратка (лентата
            // „Няма интернет връзка“ вече казва останалото).
            caps is CapabilitiesStatus.Failed -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!hasCard) AddCardButton(onAddCard)
                InlineNotice(
                    Icons.Outlined.CloudOff, stringResource(R.string.login_caps_failed_short),
                    actionLabel = stringResource(R.string.action_retry), onAction = onRetry,
                )
            }
            // Входът не е включен: вместо вход — дигиталната карта (ако още не е въведена).
            caps is CapabilitiesStatus.Known -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!hasCard) AddCardButton(onAddCard)
                InlineNotice(Icons.Outlined.Info, stringResource(R.string.na_login))
            }
            // Още се пита (обикновено от кеша — за миг): без съобщение, вместо грешното „не е включен“.
            else -> Unit
        }
    }
}

@Composable
private fun AddCardButton(onClick: () -> Unit) {
    Button(onClick = onClick) {
        Icon(Icons.Outlined.Badge, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.action_add_card))
    }
    Spacer(Modifier.height(12.dp))
}

/** Графиките за четенето ([ReadingStatsCard]) под плочките; изчезват при изход. */
@Composable
private fun ReadingSection(onOpenHistory: () -> Unit, navigate: (String) -> Unit) {
    val vm = readingStatsViewModel()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val reduced = rememberReducedMotion()
    AnimatedVisibility(
        visible = stats != null,
        enter = if (reduced) EnterTransition.None else fadeIn() + expandVertically(),
        exit = if (reduced) ExitTransition.None else fadeOut() + shrinkVertically(),
    ) {
        stats?.let { s ->
            Column {
                SectionLabel(stringResource(R.string.reading_title), Modifier.padding(start = ScreenGutter, top = 12.dp, bottom = 12.dp))
                YearCards(prominent = false, navigate = navigate)
                ReadingStatsCard(s, onOpenHistory)
            }
        }
    }
}

@Composable
private fun readingStatsViewModel(): ReadingStatsViewModel = appViewModel(key = "reading-stats") { ReadingStatsViewModel(it) }

/**
 * Картите „Моята читателска година“ — само за години с книги ([ReadingStatsViewModel.years]).
 * Голяма ([prominent]) е през декември (текущата година) и януари (миналата); иначе — малка,
 * над графиките.
 */
@Composable
private fun YearCards(prominent: Boolean, navigate: (String) -> Unit) {
    val years by readingStatsViewModel().years.collectAsStateWithLifecycle()
    val today = rememberToday()
    val shown = years.filter { y -> isProminentYear(y.year, today) == prominent }
    shown.forEach { y ->
        YearStoryCard(
            y, prominent, onOpen = { navigate(Routes.year(y.year)) },
            modifier = Modifier.padding(top = if (prominent) 4.dp else 0.dp, bottom = if (prominent) 8.dp else 12.dp),
        )
    }
}

/** Декември — текущата година; януари — миналата (текущата тепърва започва). */
internal fun isProminentYear(year: Int, today: java.time.LocalDate): Boolean =
    ReadingYear.isSeason(today) && !(today.month == java.time.Month.JANUARY && year == today.year)
