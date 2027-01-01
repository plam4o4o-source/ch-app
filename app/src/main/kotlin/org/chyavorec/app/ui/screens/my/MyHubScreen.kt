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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.data.local.orOnDbError
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.AppOutlinedButton
import org.chyavorec.app.ui.components.AppSnackbarHost
import org.chyavorec.app.ui.components.AppTopBar
import org.chyavorec.app.ui.components.ButtonIcon
import org.chyavorec.app.ui.components.DemoBanner
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.GroupLabel
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.SecureScreen
import org.chyavorec.app.ui.components.TabReselectEffect
import org.chyavorec.app.ui.components.rememberIsTouchExplorationEnabled
import org.chyavorec.app.ui.components.rememberPersonalAreaOpen
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.ui.components.swipeIsNotATap
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.share.ShareCard
import org.chyavorec.app.ui.share.ShareImageHost
import org.chyavorec.app.ui.share.ShareImageRequest
import org.chyavorec.app.ui.share.rememberShareImageState
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.data.catalog.ReadingYear
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.LibraryValidity
import org.chyavorec.domain.model.ReaderProfile

@Composable
fun accountViewModel(): AccountViewModel = appViewModel(key = "account") { AccountViewModel(it) }

/*
 * „Моето“ (вълна 35, вълна 37): отгоре — картите на човека. Читателската карта на библиотеката и
 * членската карта на читалището са два отделни входа; с двете — портфейл ([CardWallet]: предната
 * цяла, задната се подава отгоре, плъзгане или превключвателят „Библиотека“ / „Читалище“ ги
 * разменя), а под него — съдържанието на предната: за библиотеката „Днес“ (срокове, „Удължи“),
 * бързите действия, „Сега чета“; за читалището — „Докосни за QR кода“ и един ред за
 * вноса. Когато картите се превъртят извън екрана, под лентата застава малка карта на предната
 * ([HubMiniCard]). За влязъл читател под картите има три раздела — „Днес“, „Четене“ и „Профил“
 * ([HubTabRow], вълна 42); без вход в библиотеката съдържанието е кратко и е без раздели. Само с
 * едната карта — тя и нейното съдържание (и покана за другата); без нито една — трите врати
 * ([GuestDoors]). Служителят с проверка вижда най-горе „Сканирай карта“ — за всеки раздел.
 * При „Искай отключване за личните екрани“ и заключена зона картите са без данни, а под тях е само „Отключи“
 * ([HubLocked]): името, номерът, баркодът и сроковете са същите като на екраните зад отключването.
 * Картите се появяват една след друга само при първото отваряне за деня ([hubEntrance]), а
 * дърпането надолу опреснява профила и заетите книги ([MyHubRefreshBox]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyHubScreen(navigate: (String) -> Unit) {
    val vm = accountViewModel()
    val auth by vm.authState.collectAsStateWithLifecycle()
    val capsStatus by vm.capabilitiesStatus.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val selfCard by vm.selfCard.collectAsStateWithLifecycle()
    val member = rememberMemberHub()
    var confirmLogout by remember { mutableStateOf(false) }
    val signedIn = auth is AuthState.SignedIn
    // Читател на библиотеката (с вход или с въведена карта) и член на читалището — поотделно.
    val hasLibrary = signedIn || selfCard != null
    val hasMember = member.signedIn
    val locked = (hasLibrary || hasMember) && !rememberPersonalAreaOpen()
    // Номерата на картите не бива да остават в „Скорошни“ и в снимки.
    if (hasLibrary || hasMember) SecureScreen()
    // Ако при първото зареждане сървърът не е отговорил, входът би останал скрит —
    // при всяко показване на „Моето“ питаме отново (без мрежа, ако вече е известно).
    LaunchedEffect(Unit) { vm.refreshCapabilities() }
    val scrollState = rememberScrollState()
    // Разделите „Днес“, „Четене“ и „Профил“ (само за влязъл читател).
    val tabs = rememberHubTabs()
    val scope = rememberCoroutineScope()
    val clock = LocalAppContainer.current.clock
    TabReselectEffect(Routes.MY) { scrollState.animateScrollTo(0) }
    // Малката карта под лентата — когато картите отгоре са превъртени извън екрана.
    val talkBack = rememberIsTouchExplorationEnabled()
    val mini = rememberHubMiniCard(scrollState, talkBack)
    val snackbar = remember { SnackbarHostState() }
    // Заетите книги на „Днес“ (без вход моделът не тегли нищо) и кешираните — за „Сега чета“ и др.
    val loans = hubLoansViewModel()
    val cachedLoans = appViewModel(key = "loan-summary") { LoanSummaryViewModel(it) }
    val refresh = rememberHubRefresh(vm, loans.takeIf { signedIn }, onDone = { cachedLoans.reload() })
    val entrance = rememberHubEntrance()
    val loansState by loans.state.collectAsStateWithLifecycle()
    val cachedLoanList by cachedLoans.loans.collectAsStateWithLifecycle()

    // „Сега чета“ е от запазените заемания: след първото им теглене (нов вход) се прочитат наново —
    // иначе рафтът се появяваше чак при следващото връщане в „Моето“.
    LaunchedEffect(loansState.data) { if (loansState.data != null) cachedLoans.reload() }

    // Портфейлът: кое е отпред — изборът на човека (пази се и при завъртане); иначе библиотеката,
    // ако читателят има заети книги (докато още не са прочетени — също), а без тях — читалището.
    val wallet = hasLibrary && hasMember
    var chosenFront by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var swapped by rememberSaveable { mutableStateOf(false) }
    val knownLoans = loansState.data ?: cachedLoanList
    val libraryByDefault = signedIn && (knownLoans?.isNotEmpty() ?: true)
    val memberFront = if (wallet) chosenFront ?: !libraryByDefault else hasMember
    val showFront: (Boolean) -> Unit = { m ->
        if (m != memberFront) {
            chosenFront = m
            swapped = true
        }
    }
    val swap = { showFront(!memberFront) }
    // Под картите — съдържанието на предната (или на единствената).
    val showLibrary = hasLibrary && !(wallet && memberFront)
    val showMember = hasMember && (!hasLibrary || memberFront)
    // Гост — едва когато е ясно, че няма и членски вход (иначе за миг биха се появили вратите).
    val guest = !hasLibrary && !hasMember && member.ready

    Scaffold(
        topBar = { AppTopBar(stringResource(R.string.tab_my), onSearch = { navigate(Routes.SEARCH) }) },
        snackbarHost = { AppSnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            // С екранен четец малката карта не покрива съдържанието — то ѝ прави място.
            val miniSpace = if (talkBack && mini.shown) with(LocalDensity.current) { mini.height.toDp() } else 0.dp
            MyHubRefreshBox(refresh, Modifier.fillMaxSize().padding(top = miniSpace)) {
                HubScrollColumn(mini) {
                    DemoBanner(vm.isDemo)
                    // На таблет (на цял екран) — колона с удобна за четене ширина в средата.
                    Column(
                        Modifier.widthIn(max = HubMaxWidth).fillMaxWidth().align(Alignment.CenterHorizontally).padding(top = 12.dp, bottom = 24.dp)
                            .then(mini.content),
                        verticalArrangement = Arrangement.spacedBy(BlockGap),
                    ) {
                        // Служител с достъп до проверката — „Сканирай карта“ над всичко.
                        if (member.verifier) StaffScanCard(onOpen = { navigate(Routes.MEMBER_VERIFY) }, modifier = Modifier.hubEntrance(entrance, 0))

                        // Читателската карта — докосване → картата с баркода (и „прелита“ в нея); в портфейла
                        // задната само се разменя с предната (и не е отделна за TalkBack).
                        val libraryCard: @Composable (Boolean, Modifier) -> Unit = { front, mod ->
                            val cardModifier = when {
                                !wallet -> mod
                                front -> mod.walletSwapAction(swap)
                                else -> mod.clearAndSetSemantics { }
                            }
                            val onOpen = if (!wallet || front) ({ navigate(Routes.CARD) }) else swap
                            val sharedKey = if (!wallet || front) LIBRARY_CARD_KEY else null
                            if (locked) {
                                ReaderHeaderCard(
                                    name = null, number = null, barcode = null, loading = false,
                                    onOpen = onOpen, modifier = cardModifier, sharedKey = sharedKey, locked = true,
                                )
                            } else if (signedIn) {
                                val p = profile.data
                                ReaderHeaderCard(
                                    name = p?.fullName,
                                    number = p?.cardNumber,
                                    barcode = p?.let { it.membership?.barcodePayload ?: it.cardNumber },
                                    loading = p == null && profile.error == null,
                                    onRetry = if (p == null && profile.error != null) ({ vm.loadProfile() }) else null,
                                    onOpen = onOpen,
                                    modifier = cardModifier,
                                    sharedKey = sharedKey,
                                )
                            } else {
                                selfCard?.let { card ->
                                    ReaderHeaderCard(
                                        name = card.holderName, number = card.cardNumber, barcode = card.cardNumber,
                                        loading = false, onOpen = onOpen, modifier = cardModifier, sharedKey = sharedKey,
                                    )
                                }
                            }
                        }
                        val openMemberCard = { navigate(Routes.MEMBER_CARD) }
                        // Неплатеният внос също е лично.
                        val duesUnpaid = member.duesUnpaid && !locked
                        when {
                            wallet -> {
                                CardWallet(
                                    memberFront = memberFront,
                                    onSwap = swap,
                                    library = { front -> libraryCard(front, Modifier) },
                                    member = { front ->
                                        MemberWalletCard(member, front, onOpen = openMemberCard, onSwap = swap, dot = !front && duesUnpaid, locked = locked)
                                    },
                                    modifier = mini.cards.hubEntrance(entrance, 0),
                                )
                                WalletSwitch(
                                    memberFront = memberFront, duesUnpaid = duesUnpaid, duesNote = if (locked) null else memberDuesText(member),
                                    swapped = swapped, onSelect = showFront, modifier = Modifier.hubEntrance(entrance, 1),
                                )
                            }
                            hasLibrary -> libraryCard(true, mini.cards.swipeIsNotATap().hubEntrance(entrance, 0))
                            hasMember -> Column(mini.cards.swipeIsNotATap().hubEntrance(entrance, 0), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                MemberWalletCard(member, front = true, onOpen = openMemberCard, locked = locked)
                                MemberQrHint(onOpen = openMemberCard)
                            }
                            // Без вход никъде: трите врати (след като е ясно, че няма и членски вход — без мигване).
                            member.ready -> GuestDoors(
                                capsStatus,
                                onLogin = { navigate(Routes.LOGIN) }, onAddCard = { navigate(Routes.CARD) }, onRetry = vm::refreshCapabilities,
                                onMember = openMemberCard, onJoin = { navigate(Routes.JOIN) },
                                modifier = Modifier.hubEntrance(entrance, 0),
                            )
                        }

                        // Влязъл читател — трите раздела под картите; без вход в библиотеката съдържанието е кратко.
                        if (locked) {
                            HubLocked(Modifier.hubEntrance(entrance, 1))
                            // Отворените и досега без отключване — списъкът на телефона и известията.
                            HubRowGroup(
                                listOf(HubRow(FolkIcons.Bookmark, stringResource(R.string.want_title), null) { navigate(Routes.WANT_TO_READ) }, notificationsRow(navigate)),
                                Modifier.hubEntrance(entrance, 2),
                            )
                        } else if (signedIn) {
                            PrepareReadingTab()
                            HubTabRow(
                                tabs.tab, mini,
                                onSelect = { tab ->
                                    if (tab != tabs.tab) {
                                        // Новият раздел — от началото си, без появяването от първото отваряне.
                                        entrance.play = false
                                        val start = mini.tabStart()
                                        tabs.select(tab, clock.today())
                                        scope.launch { scrollState.scrollTo(start) }
                                    }
                                },
                                modifier = Modifier.hubEntrance(entrance, 1),
                            )
                            HubTabContent(tabs.tab, mini, Arrangement.spacedBy(BlockGap)) { tab, restReady ->
                                when (tab) {
                                    HubTab.TODAY -> HubTodayTab(
                                        memberFront = memberFront, member = member, profile = profile.data, loans = loans,
                                        borrowed = loansState.data?.size, snackbar = snackbar, entrance = entrance, navigate = navigate,
                                        onRenewed = { cachedLoans.reload() }, restReady = restReady,
                                    )
                                    HubTab.READING -> HubReadingTab(navigate, restReady)
                                    HubTab.PROFILE -> HubProfileTab(member, navigate, onLogout = { confirmLogout = true })
                                }
                            }
                        } else {
                            if (showLibrary) {
                                LibraryValidityLabel(
                                    LibraryValidity.of(null, null, rememberToday()),
                                    onOpen = { navigate(Routes.MEMBERSHIP) },
                                    modifier = Modifier.hubEntrance(entrance, 1),
                                )
                                // Въведена карта без вход — поканата за вход (картата вече е горе).
                                GuestHero(
                                    capsStatus, hasCard = true,
                                    onLogin = { navigate(Routes.LOGIN) }, onAddCard = { navigate(Routes.CARD) }, onRetry = vm::refreshCapabilities,
                                    modifier = Modifier.hubEntrance(entrance, 1),
                                )
                            }
                            // Читалището: един ред за вноса (в портфейла — и „Докосни за QR кода“; сама картата го има под себе си).
                            if (showMember) MemberSection(member, navigate, Modifier.hubEntrance(entrance, 2), qrHint = wallet)

                            // Бързите действия без вход — „Карта“ и „Искам да прочета“ (книгите искат вход).
                            val wanted = rememberWantToReadCount().takeIf { it > 0 }
                            val wantedDescription = wanted?.let { pluralStringResource(R.plurals.my_want_count, it, it) }
                            if (showLibrary || guest) {
                                QuickActions(
                                    listOf(
                                        cardAction(navigate),
                                        QuickAction(
                                            FolkIcons.Bookmark, stringResource(R.string.want_title), badge = wanted, badgeDescription = wantedDescription,
                                        ) { navigate(Routes.WANT_TO_READ) },
                                    ),
                                    Modifier.hubEntrance(entrance, 4),
                                )
                            }

                            // Останалото — кратък списък (известията — за всички).
                            val more = buildList {
                                // Без бързите действия „Искам да прочета“ е ред (списъкът е на телефона, без вход).
                                if (hasMember && !showLibrary) {
                                    add(HubRow(FolkIcons.Bookmark, stringResource(R.string.want_title), wantedDescription) { navigate(Routes.WANT_TO_READ) })
                                }
                                add(notificationsRow(navigate))
                            }
                            HubRowGroup(more, Modifier.hubEntrance(entrance, 5))

                            // Свързана е само едната карта — покана за другата (скрива се с „×“).
                            if (member.ready && hasLibrary != hasMember) {
                                OtherCardHint(member = hasMember, navigate = navigate, modifier = Modifier.hubEntrance(entrance, MAX_STAGGERED))
                            }
                        }
                    }
                }
            }
            if (hasLibrary || hasMember) {
                // Само икона, без номер и без самия код — [HubMiniCard].
                HubMiniCard(
                    mini, member = showMember,
                    name = when {
                        locked -> null
                        showMember -> member.card?.fullName
                        signedIn -> profile.data?.fullName
                        else -> selfCard?.holderName
                    },
                    onOpen = { navigate(if (showMember) Routes.MEMBER_CARD else Routes.CARD) },
                )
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
internal val HubMaxWidth = 720.dp

/** Разстоянието между картите. */
private val BlockGap = AppSpacing.Large

/** Колко книги има в „Искам да прочета“ (на телефона, и без вход) — числото върху бързото действие. */
@Composable
private fun rememberWantToReadCount(): Int {
    val c = LocalAppContainer.current
    val count by remember(c) { c.database.wantToRead().observeCount().orOnDbError(0) }.collectAsStateWithLifecycle(0)
    return count
}

/** Бързото действие „Карта“ (баркодът на цял екран). */
@Composable
private fun cardAction(navigate: (String) -> Unit) = QuickAction(FolkIcons.Card, stringResource(R.string.my35_action_card)) { navigate(Routes.CARD) }

@Composable
private fun notificationsRow(navigate: (String) -> Unit) =
    HubRow(FolkIcons.Notifications, stringResource(R.string.my_notifications), stringResource(R.string.my_notifications_desc)) { navigate(Routes.NOTIFICATIONS) }

/**
 * „Днес“ — какво чака сега: за предната карта (библиотеката — валидността, сроковете, бързите
 * действия и „Сега чета“; читалището — „Докосни за QR кода“ и вносът) и през декември и януари —
 * голямата карта „Моята читателска година“.
 */
@Composable
private fun ColumnScope.HubTodayTab(
    memberFront: Boolean,
    member: MemberHubUi,
    profile: ReaderProfile?,
    loans: LoansViewModel,
    borrowed: Int?,
    snackbar: SnackbarHostState,
    entrance: HubEntrance,
    navigate: (String) -> Unit,
    onRenewed: () -> Unit,
    restReady: Boolean,
) {
    if (memberFront) {
        MemberSection(member, navigate, Modifier.hubEntrance(entrance, 2), qrHint = true)
    } else {
        // Валидността на читателската карта — едно изречение („Валидна до …“, „Изтича след 9 дни“,
        // „Изтекла на …“) и „Как се подновява“ → „Членство в библиотеката“.
        val membership = profile?.membership
        LibraryValidityLabel(
            LibraryValidity.of(membership?.status, membership?.validUntil, rememberToday()),
            onOpen = { navigate(Routes.MEMBERSHIP) },
            modifier = Modifier.hubEntrance(entrance, 1),
        )
        // Именният ден на читателя: китка здравец и поздрав (само ако името е сред днешните).
        ReaderNameDayCard(profile?.fullName, rememberToday(), Modifier.hubEntrance(entrance, 1))
        // Просрочено / наближава (с „Удължи“) / „Всичко е наред“.
        MyTodaySection(loans, snackbar, onOpenLoans = { navigate(Routes.LOANS) }, modifier = Modifier.hubEntrance(entrance, 2), onRenewed = onRenewed)
        val count = borrowed?.takeIf { it > 0 }
        QuickActions(
            listOf(
                cardAction(navigate),
                QuickAction(
                    FolkIcons.Books, stringResource(R.string.my35_action_books), badge = count,
                    badgeDescription = count?.let { pluralStringResource(R.plurals.home_loans_total, it, it) },
                ) { navigate(Routes.LOANS) },
            ),
            Modifier.hubEntrance(entrance, 3),
        )
        // „Сега чета“ — заетите книги като корици с пръстен на срока (списъкът е в „Книги“).
        NowReadingShelf(navigate, Modifier.hubEntrance(entrance, 4))
    }
    if (restReady) YearCards(prominent = true, navigate = navigate)
}

/**
 * „Четене“ — „Искам да прочета“, „Прочетени книги“, „Моето четене“ (с тясната лента на годината),
 * целта, значките, „Преди година четеше…“ и „Следваща книга за теб“ — всяко само когато има какво да
 * покаже. Едно и също и за двете карти отпред. [restReady] — `false` в първия кадър след смяна на раздела: само
 * списъкът и редовете ([HubTabContent]).
 */
@Composable
private fun ColumnScope.HubReadingTab(navigate: (String) -> Unit, restReady: Boolean) {
    // Докато списъкът се чете (само при първото отваряне) — без рафта и без реда „Списъкът е празен“ (би мигнал).
    val wanted = rememberWantedBooks()
    if (wanted != null) WantToReadShelf(wanted, navigate)
    HubRowGroup(
        buildList {
            if (wanted?.isEmpty() == true) {
                add(HubRow(FolkIcons.Bookmark, stringResource(R.string.want_title), stringResource(R.string.want_empty)) { navigate(Routes.WANT_TO_READ) })
            }
            add(HubRow(FolkIcons.History, stringResource(R.string.history_title), stringResource(R.string.my_history_desc)) { navigate(Routes.HISTORY) })
        },
    )
    if (!restReady) return
    ReadingSection(onOpenHistory = { navigate(Routes.HISTORY) }, navigate = navigate)
    ReadingGoalCard()
    ReaderBadgesRow()
    OneYearAgoCard(navigate)
    NextBookForYouRow(navigate)
}

/** „Профил“ — данните, известията, членството и вносът, поканата за другата карта и изходът. */
@Composable
private fun ColumnScope.HubProfileTab(member: MemberHubUi, navigate: (String) -> Unit, onLogout: () -> Unit) {
    HubRowGroup(
        buildList {
            add(HubRow(FolkIcons.Profile, stringResource(R.string.my_profile), stringResource(R.string.my_profile_desc)) { navigate(Routes.PROFILE) })
            add(notificationsRow(navigate))
            add(HubRow(FolkIcons.Membership, stringResource(R.string.my_membership), stringResource(R.string.my_membership_desc)) { navigate(Routes.MEMBERSHIP) })
            if (member.signedIn) {
                add(
                    HubRow(FolkIcons.Membership, stringResource(R.string.member_dues_title), memberDuesText(member) ?: stringResource(R.string.hub37_dues_desc)) {
                        navigate(Routes.MEMBER_DUES)
                    },
                )
            }
        },
    )
    // Само с читателската карта — покана за членската (скрива се с „×“).
    if (member.ready && !member.signedIn) OtherCardHint(member = false, navigate = navigate)
    AppOutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenGutter, vertical = 8.dp)) {
        ButtonIcon(Icons.AutoMirrored.Outlined.Logout); Text(stringResource(R.string.action_logout))
    }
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
                GroupLabel(stringResource(R.string.reading_title), top = AppSpacing.Small)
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
