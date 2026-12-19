package org.chyavorec.app.ui.screens.my

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.data.local.orOnDbError
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.AppSnackbarHost
import org.chyavorec.app.ui.components.AppTopBar
import org.chyavorec.app.ui.components.DemoBanner
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.SecureScreen
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.components.TabReselectEffect
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.share.ShareCard
import org.chyavorec.app.ui.share.ShareImageHost
import org.chyavorec.app.ui.share.ShareImageRequest
import org.chyavorec.app.ui.share.rememberShareImageState
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.data.catalog.ReadingYear
import org.chyavorec.data.repository.AuthState

@Composable
fun accountViewModel(): AccountViewModel = appViewModel(key = "account") { AccountViewModel(it) }

/*
 * „Моето“ (вълна 35): отгоре — читателската карта (заглавката) и „Днес“ (какво има значение днес:
 * срокове, просрочени, „Удължи“); после трите бързи действия („Карта“, „Книги“, „Искам да
 * прочета“) и кратък списък (прочетени, профил, известия); „Моето четене“; членството на едно място
 * (библиотеката и читалището); изходът. Гостът вижда примерната карта, ползите от входа и един
 * „Вход“. Картите се появяват една след друга само при първото отваряне за деня ([hubEntrance]),
 * а дърпането надолу опреснява профила и заетите книги ([MyHubRefreshBox]).
 */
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
    val snackbar = remember { SnackbarHostState() }
    // Заетите книги на „Днес“ (без вход моделът не тегли нищо) и кешираните — за „Сега чета“ и др.
    val loans = hubLoansViewModel()
    val cachedLoans = appViewModel(key = "loan-summary") { LoanSummaryViewModel(it) }
    val refresh = rememberHubRefresh(vm, loans.takeIf { signedIn }, onDone = { cachedLoans.reload() })
    val entrance = rememberHubEntrance()

    Scaffold(
        topBar = { AppTopBar(stringResource(R.string.tab_my), onSearch = { navigate(Routes.SEARCH) }) },
        snackbarHost = { AppSnackbarHost(snackbar) },
    ) { padding ->
        MyHubRefreshBox(refresh, Modifier.padding(padding).fillMaxSize()) {
            Column(Modifier.fillMaxSize().verticalScroll(scrollState)) {
                DemoBanner(vm.isDemo)
                // На таблет (на цял екран) — колона с удобна за четене ширина в средата.
                Column(
                    Modifier.widthIn(max = HubMaxWidth).fillMaxWidth().align(Alignment.CenterHorizontally).padding(top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(BlockGap),
                ) {
                    if (signedIn) {
                        val p = profile.data
                        // Читателската карта — заглавката; докосване → картата с баркода (и „прелита“ в нея).
                        ReaderHeaderCard(
                            name = p?.fullName,
                            number = p?.cardNumber,
                            barcode = p?.let { it.membership?.barcodePayload ?: it.cardNumber },
                            status = p?.membership?.status,
                            loading = p == null && profile.error == null,
                            onRetry = if (p == null && profile.error != null) ({ vm.loadProfile() }) else null,
                            onOpen = { navigate(Routes.CARD) },
                            modifier = Modifier.hubEntrance(entrance, 0),
                        )
                        // Именният ден на читателя: китка здравец и поздрав (само ако името е сред днешните).
                        ReaderNameDayCard(p?.fullName, rememberToday(), Modifier.hubEntrance(entrance, 1))
                        // „Днес“: просрочено / наближава (с „Удължи“) / „Всичко е наред“.
                        MyTodaySection(
                            loans, snackbar, onOpenLoans = { navigate(Routes.LOANS) },
                            modifier = Modifier.hubEntrance(entrance, 2), onRenewed = { cachedLoans.reload() },
                        )
                        // „Сега чета“ — заетите книги като корици с пръстен на срока (заменя плочката „Моите книги“;
                        // списъкът остава в бързото действие „Книги“). Без заети книги — нищо.
                        NowReadingShelf(navigate, Modifier.hubEntrance(entrance, 3))
                    } else {
                        // Въведена карта (без вход) — тя е заглавката; иначе — примерната карта в поканата.
                        selfCard?.let { card ->
                            ReaderHeaderCard(
                                name = card.holderName, number = card.cardNumber, barcode = card.cardNumber, status = null,
                                loading = false, onOpen = { navigate(Routes.CARD) }, modifier = Modifier.hubEntrance(entrance, 0),
                            )
                        }
                        GuestHero(
                            capsStatus, hasCard = selfCard != null,
                            onLogin = { navigate(Routes.LOGIN) }, onAddCard = { navigate(Routes.CARD) }, onRetry = vm::refreshCapabilities,
                            modifier = Modifier.hubEntrance(entrance, 1),
                        )
                    }

                    // Трите бързи действия (за гост — „Карта“ и „Искам да прочета“: книгите искат вход).
                    val loansState by loans.state.collectAsStateWithLifecycle()
                    val borrowed = loansState.data?.size?.takeIf { signedIn && it > 0 }
                    val wanted = rememberWantToReadCount().takeIf { it > 0 }
                    val quick = buildList {
                        add(QuickAction(FolkIcons.Card, stringResource(R.string.my35_action_card)) { navigate(Routes.CARD) })
                        if (signedIn) {
                            add(
                                QuickAction(
                                    FolkIcons.Books, stringResource(R.string.my35_action_books), badge = borrowed,
                                    badgeDescription = borrowed?.let { pluralStringResource(R.plurals.home_loans_total, it, it) },
                                ) { navigate(Routes.LOANS) },
                            )
                        }
                        add(
                            QuickAction(
                                FolkIcons.Bookmark, stringResource(R.string.want_title), badge = wanted,
                                badgeDescription = wanted?.let { pluralStringResource(R.plurals.my_want_count, it, it) },
                            ) { navigate(Routes.WANT_TO_READ) },
                        )
                    }
                    QuickActions(quick, Modifier.hubEntrance(entrance, 4))

                    // Останалото — кратък списък под бързите действия.
                    val more = buildList {
                        if (signedIn) {
                            add(HubRow(FolkIcons.History, stringResource(R.string.history_title), stringResource(R.string.my_history_desc)) { navigate(Routes.HISTORY) })
                            add(HubRow(FolkIcons.Profile, stringResource(R.string.my_profile), stringResource(R.string.my_profile_desc)) { navigate(Routes.PROFILE) })
                        }
                        add(HubRow(FolkIcons.Notifications, stringResource(R.string.my_notifications), stringResource(R.string.my_notifications_desc)) { navigate(Routes.NOTIFICATIONS) })
                    }
                    HubRowGroup(more, Modifier.hubEntrance(entrance, 5))

                    // „Моята читателска година“ — през декември и януари голяма; иначе — тясна лента в „Моето четене“.
                    if (signedIn) YearCards(prominent = true, navigate = navigate)

                    // „Моето четене“ — само за влязъл читател с история (иначе нищо, без празно място).
                    if (signedIn) ReadingSection(onOpenHistory = { navigate(Routes.HISTORY) }, navigate = navigate)
                    // Целта за годината, значките, „Преди година четеше…“ и „Следваща книга за теб“ —
                    // всяко само за влязъл читател и само когато има какво да покаже.
                    if (signedIn) {
                        ReadingGoalCard(Modifier.hubEntrance(entrance, MAX_STAGGERED))
                        ReaderBadgesRow(Modifier.hubEntrance(entrance, MAX_STAGGERED))
                        OneYearAgoCard(navigate, Modifier.hubEntrance(entrance, MAX_STAGGERED))
                        NextBookForYouRow(navigate, Modifier.hubEntrance(entrance, MAX_STAGGERED))
                    }

                    // Членството — на едно място: на библиотеката и на читалището (свой вход: членски номер и ПИН).
                    val members = LocalAppContainer.current.memberCardRepository
                    val member by members.session.collectAsStateWithLifecycle()
                    // Проверката на членски карти от служителите — свой вход (код от администратора).
                    val verifiers = LocalAppContainer.current.memberVerifierRepository
                    val verifier by verifiers.session.collectAsStateWithLifecycle()
                    LaunchedEffect(members, verifiers) {
                        members.ensureLoaded()
                        verifiers.ensureLoaded()
                    }
                    Column(Modifier.hubEntrance(entrance, MAX_STAGGERED), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionLabel(stringResource(R.string.my35_section_membership), Modifier.padding(start = ScreenGutter, top = 4.dp))
                        HubRowGroup(
                            listOf(
                                HubRow(FolkIcons.Membership, stringResource(R.string.my_membership), stringResource(R.string.my35_membership_library)) {
                                    navigate(Routes.MEMBERSHIP)
                                },
                                HubRow(
                                    FolkIcons.Chitalishte, stringResource(R.string.member_card_title),
                                    stringResource(if (member != null) R.string.my35_membership_centre_in else R.string.my35_membership_centre_out),
                                    motif = FolkMotif.ROSETTE,
                                ) { navigate(Routes.MEMBER_CARD) },
                                HubRow(
                                    FolkIcons.Scan, stringResource(R.string.verify_title),
                                    stringResource(if (verifier != null) R.string.verify_tile_desc_in else R.string.verify_tile_desc_out),
                                ) { navigate(Routes.MEMBER_VERIFY) },
                            ),
                        )
                    }

                    if (signedIn) {
                        OutlinedButton(
                            onClick = { confirmLogout = true },
                            modifier = Modifier.hubEntrance(entrance, MAX_STAGGERED).fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp).heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Logout, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.action_logout))
                        }
                    }
                }
            }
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

/** Най-голямата ширина на колоната на „Моето“ (таблет на цял екран). */
private val HubMaxWidth = 720.dp

/** Разстоянието между картите. */
private val BlockGap = 16.dp

/** Колко книги има в „Искам да прочета“ (на телефона, и без вход) — числото върху бързото действие. */
@Composable
private fun rememberWantToReadCount(): Int {
    val c = LocalAppContainer.current
    val count by remember(c) { c.database.wantToRead().observeCount().orOnDbError(0) }.collectAsStateWithLifecycle(0)
    return count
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
 * Голяма ([prominent]) е през декември (текущата година) и януари (миналата); иначе — тясна лента
 * ([YearBand]) над графиките. И двете — със „Сподели годината“: картинката с числата на годината от
 * историята ([ShareCard.Year], слайдът с книгите), без да се отваря историята.
 */
@Composable
private fun YearCards(prominent: Boolean, navigate: (String) -> Unit) {
    val years by readingStatsViewModel().years.collectAsStateWithLifecycle()
    val today = rememberToday()
    val shown = years.filter { y -> isProminentYear(y.year, today) == prominent }
    if (shown.isEmpty()) return
    val share = rememberShareImageState()
    val siteUrl = LocalAppContainer.current.config.siteBaseUrl
    // Картата за споделяне се рисува извън екрана — в Box, за да не мести картите над и под нея.
    Box {
        Column(
            Modifier.padding(bottom = if (prominent) 0.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (prominent) 12.dp else 8.dp),
        ) {
            shown.forEach { y ->
                val subject = stringResource(R.string.year_title_with, y.year)
                val text = stringResource(R.string.year_share_text, y.year, siteUrl)
                val onShare = { share.share(ShareImageRequest(ShareCard.Year(y, YearSlideKind.BOOKS, siteUrl), subject, text)) }
                val onOpen = { navigate(Routes.year(y.year)) }
                if (prominent) {
                    Box {
                        YearStoryCard(y, prominent = true, onOpen = onOpen)
                        YearShareButton(onShare, enabled = !share.busy, tint = Brand.GoldLight, modifier = Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 22.dp))
                    }
                } else {
                    YearBand(y, onOpen = onOpen, onShare = onShare, shareEnabled = !share.busy)
                }
            }
        }
        ShareImageHost(share)
    }
}

/** Декември — текущата година; януари — миналата (текущата тепърва започва). */
internal fun isProminentYear(year: Int, today: java.time.LocalDate): Boolean =
    ReadingYear.isSeason(today) && !(today.month == java.time.Month.JANUARY && year == today.year)
