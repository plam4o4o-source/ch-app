package org.chyavorec.app.ui

import android.widget.Toast
import org.chyavorec.app.ui.components.HemState
import org.chyavorec.app.ui.components.LocalTouchExploration
import org.chyavorec.app.ui.components.observeTouchExploration
import org.chyavorec.app.ui.components.stitchedHem
import org.chyavorec.app.ui.components.ProvidePowerSaveMode
import org.chyavorec.app.ui.components.ShaderWarmup
import org.chyavorec.app.ui.components.LocalAppChromeHidden
import org.chyavorec.app.ui.components.LocalRailEmblemShown
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.saveable.rememberSaveable
import org.chyavorec.app.notifications.Notifier
import androidx.activity.BackEventCompat
import androidx.activity.compose.ReportDrawn
import org.chyavorec.app.diagnostics.TrackRoute
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavController
import org.chyavorec.app.ui.components.LocalSeasonalDecor
import org.chyavorec.app.remote.LocalRemoteLook
import org.chyavorec.app.ui.navigation.arg
import org.chyavorec.domain.model.RemoteSeason
import org.chyavorec.app.ui.components.LocalRequireUnlock
import org.chyavorec.app.ui.components.UnlockGate
import org.chyavorec.data.repository.AuthState
import org.chyavorec.app.ui.components.LocalSharedTransitionsEnabled
import org.chyavorec.app.ui.components.tabRosette
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.ui.graphics.Color
import org.chyavorec.app.ui.components.Emblem
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import org.chyavorec.app.ui.components.BrandIntro
import org.chyavorec.app.ui.components.LocalBookFold
import org.chyavorec.app.ui.components.LocalEnteringUnseen
import org.chyavorec.app.ui.components.LocalNavAnimatedScope
import org.chyavorec.app.ui.components.rememberBookFold
import org.chyavorec.app.ui.components.LocalOnline
import org.chyavorec.app.ui.components.LocalOnlineCovers
import org.chyavorec.app.ui.components.LocalCoverNetwork
import org.chyavorec.app.ui.components.observeCoverNetwork
import org.chyavorec.app.ui.components.ConfettiHost
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.observeReducedMotion
import org.chyavorec.app.ui.components.LocalSharedScope
import org.chyavorec.app.ui.components.LimitFontScale
import org.chyavorec.app.ui.components.LocalTabReselect
import org.chyavorec.app.ui.components.ListDetailPane
import org.chyavorec.app.ui.components.LocalDetailPane
import org.chyavorec.app.ui.components.LocalUnderBottomBar
import org.chyavorec.app.ui.components.LocalBottomBarAutoHide
import org.chyavorec.app.ui.components.rememberBottomBarAutoHide
import org.chyavorec.app.ui.components.NoBarPadding
import org.chyavorec.app.ui.components.followBottomBar
import org.chyavorec.app.ui.components.slidingBottomBar
import org.chyavorec.app.ui.components.LocalSearchShortcut
import org.chyavorec.app.ui.components.SearchShortcutBus
import org.chyavorec.app.ui.components.isTwoPaneWindow
import org.chyavorec.app.ui.components.TabReselectBus
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.rememberSettledOnline
import org.chyavorec.app.ui.theme.LocalExtendedColors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.messages.MessagesOnLaunch
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.navigation.KeyCommand
import org.chyavorec.app.ui.navigation.ListDetail
import org.chyavorec.app.ui.day.DayLinkHost
import org.chyavorec.app.ui.navigation.LinkTarget
import org.chyavorec.app.ui.screens.member.MemberCardScreen
import org.chyavorec.app.ui.screens.member.VerifierScreen
import org.chyavorec.app.ui.screens.member.MemberDuesScreen
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.navigation.TopTab
import org.chyavorec.app.ui.navigation.navigateTab
import org.chyavorec.app.ui.navigation.NavigationBackGuard
import org.chyavorec.app.ui.navigation.moveDetailIntoPane
import org.chyavorec.app.ui.navigation.navigationSettled
import org.chyavorec.app.ui.navigation.openDetail
import org.chyavorec.app.ui.navigation.openLinkTarget
import org.chyavorec.app.ui.navigation.openSiteLink
import org.chyavorec.app.ui.screens.catalog.BookOfTheDayRequests
import org.chyavorec.app.ui.screens.catalog.BookScreen
import org.chyavorec.app.ui.screens.catalog.CatalogScreen
import org.chyavorec.app.ui.screens.catalog.CatalogSearchRequests
import org.chyavorec.app.ui.screens.events.EventDetailScreen
import org.chyavorec.app.ui.screens.events.EventsScreen
import org.chyavorec.app.ui.screens.gallery.AlbumScreen
import org.chyavorec.app.ui.screens.gallery.GalleryScreen
import org.chyavorec.app.ui.screens.gallery.PhotoViewerScreen
import org.chyavorec.app.ui.screens.home.HomeScreen
import org.chyavorec.app.ui.screens.more.MoreScreen
import org.chyavorec.app.ui.screens.my.CardFullscreen
import org.chyavorec.app.ui.screens.my.CardScreen
import org.chyavorec.app.ui.screens.my.HistoryScreen
import org.chyavorec.app.ui.screens.my.LoansScreen
import org.chyavorec.app.ui.screens.my.LoginScreen
import org.chyavorec.app.ui.screens.my.MembershipScreen
import org.chyavorec.app.ui.screens.my.MyHubScreen
import org.chyavorec.app.ui.screens.my.ProfileScreen
import org.chyavorec.app.ui.screens.my.YearStoryScreen
import org.chyavorec.app.ui.screens.news.ArticleScreen
import org.chyavorec.app.ui.screens.news.NewsListScreen
import org.chyavorec.app.ui.screens.onboarding.OnboardingScreen
import org.chyavorec.app.ui.screens.search.SearchScreen
import org.chyavorec.app.ui.screens.yavora.YavoraScreen
import org.chyavorec.app.ui.screens.scan.ScanScreen
import org.chyavorec.app.ui.screens.settings.AboutAppScreen
import org.chyavorec.app.ui.screens.settings.DiagnosticsScreen
import org.chyavorec.app.ui.screens.settings.NotificationSettingsScreen
import org.chyavorec.app.ui.screens.settings.PrivacyScreen
import org.chyavorec.app.ui.screens.settings.SettingsScreen
import org.chyavorec.app.ui.screens.settings.TermsScreen
import org.chyavorec.core.Diagnostics
import org.chyavorec.core.logFailure
import org.chyavorec.app.ui.screens.site.AboutChitalishteScreen
import org.chyavorec.app.ui.screens.site.ActivitiesScreen
import org.chyavorec.app.ui.screens.site.ContactsScreen
import org.chyavorec.app.ui.screens.site.DocumentsScreen
import org.chyavorec.app.ui.screens.site.SitePageScreen
import org.chyavorec.app.util.Intents
import org.chyavorec.app.ui.components.OfflineBar
import org.chyavorec.app.ui.screens.messages.MessagesScreen
import kotlinx.coroutines.flow.first
import org.chyavorec.app.ui.theme.AppMotion

/** Анимираното въведение се показва веднъж на процес (студен старт), не при всяко завъртане. */
private object IntroState { var shown = false }

@Composable
fun ChitalishteRoot(
    container: AppContainer,
    settings: AppSettings,
    deepLink: MutableStateFlow<String?>,
    showIntro: Boolean = true,
    keyCommands: Flow<KeyCommand> = emptyFlow(),
) {
    val scope = rememberCoroutineScope()
    // Въведението с логото — само при първото стартиране (после splash екранът е достатъчен).
    var intro by remember { mutableStateOf(showIntro && !IntroState.shown && !settings.introShown) }
    // „Размер на текста“ (Настройки): множител върху системния мащаб. Ограниченията по-надолу
    // (етикетите на лентата, картата) се смятат от този, ефективния мащаб.
    val density = LocalDensity.current
    val factor = settings.textScale.factor
    val scaled = remember(density, factor) { Density(density.density, fontScale = appFontScale(density.fontScale, factor)) }
    // Дистанционните настройки за вида — тези от отварянето; променените важат от следващото.
    val look = remember { settings.remote }
    CompositionLocalProvider(
        LocalDensity provides scaled,
        LocalAppContainer provides container,
        LocalAppSettings provides settings,
        LocalReducedMotion provides observeReducedMotion(),
        LocalTouchExploration provides observeTouchExploration(),
        LocalOnlineCovers provides settings.coversOnline,
        LocalCoverNetwork provides observeCoverNetwork(container.connectivity, settings.coversWifiOnly),
        // Украсите — от вече прочетените настройки: вярни още в първия кадър на началния екран.
        LocalSeasonalDecor provides (settings.seasonal && look.season != RemoteSeason.OFF),
        LocalRemoteLook provides look,
        LocalRequireUnlock provides settings.requireUnlock,
    ) {
        // Промяна в настройките, която не се е записала (пълна памет) — казва се, вместо само да се върне.
        val writeContext = LocalContext.current
        LaunchedEffect(container) {
            container.settings.writeFailures.collect { Toast.makeText(writeContext, R.string.settings_not_saved, Toast.LENGTH_LONG).show() }
        }
        // Един приемник за режима за пестене на батерията — за всички шевици под корена.
        ProvidePowerSaveMode {
        // Конфетито за успех (заявка, удължаване…) — над всички екрани, от мястото на докосването.
        ConfettiHost(Modifier.fillMaxSize()) {
            if (!settings.onboardingDone) {
                // Първо пускане: въведението е цялото съдържание — пълното показване е веднага.
                ReportDrawn()
                TrackRoute("onboarding")
                OnboardingScreen(onFinish = { link ->
                    scope.launch {
                        container.settings.setOnboardingDone()
                        if (link != null) deepLink.value = link
                    }
                })
            } else {
                // Въпросът за известията — едва след въведението с логото.
                MainScaffold(container, deepLink, canAskNotifications = !intro, keyCommands = keyCommands)
            }
            if (intro) BrandIntro(onFinished = {
                IntroState.shown = true
                intro = false
                scope.launch { container.settings.setIntroShown() }
            })
        }
        }
    }
}

private val topLevelRoutes = TopTab.entries.map { it.route }.toSet()

/** Екраните зад „Искай отключване за личните екрани“ (виж UnlockGate). */
private val personalRoutes = setOf(
    Routes.CARD, Routes.CARD_FULL, Routes.LOANS, Routes.HISTORY, Routes.YEAR, Routes.MESSAGES, Routes.MESSAGE,
    Routes.MEMBER_CARD, Routes.MEMBER_DUES, Routes.MEMBER_VERIFY, Routes.PROFILE, Routes.MEMBERSHIP,
)

/** Най-едрият мащаб на шрифта: нелинейните таблици на Android стигат до 2×, над него заглавията „избухват“. */
internal const val MAX_FONT_SCALE = 2f

/**
 * Ефективният мащаб на шрифта: системният × „Размер на текста“, но не над [MAX_FONT_SCALE]
 * (освен ако системният вече е по-едър — тогава остава той).
 */
internal fun appFontScale(system: Float, factor: Float): Float =
    (system * factor).coerceAtMost(maxOf(MAX_FONT_SCALE, system))

/** Лентата е с фиксирана височина: над 1.3× етикетите на разделите биха се рязали („Нача…“). */
private const val NAV_LABEL_MAX_FONT_SCALE = 1.3f

@Composable
private fun MainScaffold(
    container: AppContainer,
    deepLink: MutableStateFlow<String?>,
    canAskNotifications: Boolean = true,
    keyCommands: Flow<KeyCommand> = emptyFlow(),
) {
    // Известията са включени по подразбиране, но на Android 13+ без разрешение не излизат —
    // питаме веднъж след въведението (и веднъж при обновяване за старите инсталации): първо
    // кратко обяснение в приложението, а системният прозорец — само при „Да“.
    val notificationPermission = org.chyavorec.app.ui.screens.settings.rememberNotificationPermission()
    val permissionContext = LocalContext.current
    val askScope = rememberCoroutineScope()
    var askNotifications by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(canAskNotifications) {
        if (!canAskNotifications || container.config.environment == "test" || container.settings.notificationPermissionAsked()) return@LaunchedEffect
        val needed = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Notifier.canNotify(permissionContext)
        // Под Android 13 (или вече разрешени) — няма какво да се пита.
        if (needed) askNotifications = true else container.settings.setNotificationPermissionAsked()
    }
    if (askNotifications) {
        // Отговорът се помни (и „Не сега“) — по-късно известията се включват от Настройки › Известия.
        fun answered() {
            askNotifications = false
            askScope.launch { container.settings.setNotificationPermissionAsked() }
        }
        org.chyavorec.app.ui.screens.settings.NotificationRationaleDialog(
            onYes = { answered(); notificationPermission.requestWithResult { } },
            onLater = { answered() },
        )
    }
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    // Плавността (JankStats) — по маршрута, само шаблонът без аргументи (виж diagnostics/AppPerf).
    TrackRoute(route)
    val context = LocalContext.current
    val online by container.connectivity.online.collectAsStateWithLifecycle(initialValue = true)
    val link by deepLink.collectAsState()
    // Известието за празник/имен ден: листът за деня или честитката му (виж DayLinkHost).
    var dayLink by rememberSaveable { mutableStateOf<String?>(null) }
    val reselect = rememberSaveable(saver = TabReselectBus.Saver) { TabReselectBus() }
    val searchShortcut = remember { SearchShortcutBus() }
    // Таблет (хоризонтално): книгата/статията — отдясно на списъка си (виж ListDetailPane).
    val twoPane by rememberUpdatedState(isTwoPaneWindow())
    val haptic = LocalHapticFeedback.current
    val reduced = rememberReducedMotion()

    LaunchedEffect(link) {
        val target = link ?: return@LaunchedEffect
        // При студен старт (докосване на известие) графът на навигацията още не е
        // зададен в първия кадър — изчакваме първия екран, преди да навигираме.
        nav.currentBackStackEntryFlow.first()
        // От уиджета „Книга на деня“: страницата на книгата го казва (BookOfTheDayLabel).
        BookOfTheDayRequests.request(DeepLinks.bookOfTheDayInv(target))
        // Известие, пряк път или адрес от сайта (App Links): първо разделът отдолу, после
        // екранът над него — „Назад“ води към раздела, а не извън приложението.
        when (val t = DeepLinks.target(target, container.config.siteBaseUrl)) {
            // Без стария подстек на раздела (иначе екранът би се повторил) — виж openLinkTarget.
            // Неуспешна навигация не срива приложението — причината остава в локалния дневник.
            is LinkTarget.Screen -> {
                runCatching { nav.openLinkTarget(t, twoPane) }.logFailure("deeplink")
                // Оставеното превъртяно „Начало“ не показва нищо от известията — от началото му.
                if (target == DeepLinks.HOME) reselect.showFromTop(Routes.HOME)
            }
            LinkTarget.UpdatePrompt -> container.updater.showPrompt()
            // Листът за деня — над текущия екран; остаряла връзка само отваря приложението.
            is LinkTarget.Day -> if (t.isCurrent(container.clock.today())) dayLink = target
            // Адрес от сайта без native екран — в браузъра; непознатите връзки се пренебрегват (без самата връзка в дневника).
            null -> if (target.startsWith("https://")) Intents.openUrl(context, target) else Diagnostics.note("deeplink", "unknown link")
        }
        deepLink.value = null
    }

    LaunchedEffect(Unit) { container.updater.checkOnLaunch() }
    // Съобщенията (и известие за нови лични) — веднъж на процес, не при всяко показване на „Начало“.
    LaunchedEffect(Unit) { MessagesOnLaunch.run(context, container) }
    container.updater.Dialog()
    DayLinkHost(dayLink, onClose = { dayLink = null })

    /**
     * Таблет: [target] (книга, статия, раздел) отдясно на текущия списък, ако той го показва до себе
     * си. Връзка от самия детайл — над него в панела („Назад“ се връща към него, виж openDetail).
     */
    fun showInPane(target: String): Boolean {
        val top = nav.currentBackStackEntry ?: return false
        if (!twoPane || !ListDetail.accepts(top.destination.route, target)) return false
        top.savedStateHandle.openDetail(target)
        return true
    }

    // Преден план на приложението — за пазача на навигацията (виж navigationSettled).
    val appLifecycle = LocalLifecycleOwner.current.lifecycle
    fun settled(): Boolean = navigationSettled(nav.currentBackStackEntry?.lifecycle?.currentState, appLifecycle.currentState)

    /** Без пазача — за програмните преходи (панелът на цял екран, пренасочване), не за докосвания. */
    fun navigateNow(target: String) = when {
        showInPane(target) -> Unit
        // Търсене, поискано от друг екран: каталогът без стария си подстек (иначе би се
        // възстановил напр. екранът на книга над него, а не резултатите от търсенето).
        // Таблет, каталогът вече е отпред (автор от книгата отдясно): той сам поема търсенето вляво,
        // а отворената книга остава до него.
        target == Routes.CATALOG && CatalogSearchRequests.pending.value != null ->
            if (!twoPane || nav.currentDestination?.route != Routes.CATALOG) nav.openLinkTarget(LinkTarget.Screen(Routes.CATALOG)) else Unit
        // Събитията са сегментът „Календар“ на раздела „Новини и събития“ (не екран над Начало).
        target == Routes.EVENTS -> nav.openLinkTarget(DeepLinks.eventsTab())
        // „Всички новини“ — на сегмента „Новини“, дори ако разделът е оставен на „Календар“.
        target == Routes.NEWS -> nav.openLinkTarget(DeepLinks.newsTab())
        target in topLevelRoutes -> nav.navigateTab(target)
        else -> nav.navigate(target)
    }

    // Двоен тап по ред или бутон, докато екранът още си отива, не отваря втори екран (виж navigationSettled).
    fun navigate(target: String) {
        if (settled()) navigateNow(target)
    }

    /**
     * Връзка от съдържанието на сайта: вътрешна страница → native екран (над текущия, а
     * раздел — като от известие, виж openSiteLink); файл/външен адрес → Custom Tab.
     */
    fun openLink(url: String) {
        val t = DeepLinks.forUrl(url, container.config.siteBaseUrl) ?: return Intents.openUrl(context, url)
        if (!settled()) return
        if (t.stack.singleOrNull()?.let(::showInPane) == true) return
        nav.openSiteLink(t)
    }
    val openExternal: (String) -> Unit = { Intents.openUrl(context, it) }
    val backNow: () -> Unit = { if (!nav.popBackStack()) nav.navigateTab(Routes.HOME) }
    // Второ „Назад“ по време на прехода назад би махнало и екрана отдолу (до празен стек).
    val back: () -> Unit = { if (settled()) backNow() }

    // Сцена на цял екран над раздела (HideAppChrome) скрива лентите на приложението.
    val chromeHidden = remember { mutableStateOf(false) }
    val topLevel = route in topLevelRoutes && !chromeHidden.value
    val onTab: (TopTab, Boolean) -> Unit = { tab, selected ->
        if (selected) {
            // Повторно докосване на текущия раздел — към началото на списъка.
            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
            reselect.emit(tab.route)
        } else {
            nav.navigateTab(tab.route)
        }
    }

    // Долната лента се отдръпва при превъртане надолу в дългите списъци (каталогът, новините) и се
    // връща при смяна на екрана — виж BottomBarAutoHide.
    val bar = rememberBottomBarAutoHide(tabShown = topLevel)
    LaunchedEffect(bar, route, topLevel) { if (topLevel) bar.show() }

    // Клавиатура (таблет, Chromebook): Ctrl+F или „/“ — търсенето на раздела (на „Начало“ и в
    // каталога — полето им, другаде — екранът „Търсене“); Ctrl+1…5 — разделите. Esc — в активността.
    LaunchedEffect(keyCommands) {
        keyCommands.collect { command ->
            val current = nav.currentBackStackEntry?.destination?.route
            when (command) {
                // Без поле на екрана (напр. превъртяно извън него) — екранът „Търсене“.
                KeyCommand.Search -> if (current != null && !searchShortcut.emit(current) && current != Routes.SEARCH) nav.navigate(Routes.SEARCH)
                is KeyCommand.Tab -> TopTab.entries.getOrNull(command.index)
                    ?.takeIf { it.route != current }?.let { nav.navigateTab(it.route) }
                KeyCommand.Back -> Unit
            }
        }
    }

    // Телефон (изправен): долна лента. От 600 dp ширина (таблет, хоризонтално) —
    // странична навигационна лента (rail), а съдържанието заема останалата ширина.
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 600.dp
        // Страничната лента не се крие.
        val autoHide = !wide && bar.allowed
        // Телефон, хоризонтално (височина под 480 dp — WindowHeightSizeClass.COMPACT):
        // лентата е без емблемата (тя е и в заглавието на екрана), за да се съберат петте раздела.
        val compactHeight = maxHeight < 480.dp
        // Страничната лента поема отстъпа отляво (системната навигация, изрязването за камерата) —
        // екранът до нея не го прибавя втори път (TopAppBar и Scaffold на разделите).
        val railShown = wide && topLevel
        val railInsets = railWindowInsets()
        Row(Modifier.fillMaxSize()) {
            if (wide) {
                AnimatedVisibility(
                    visible = topLevel,
                    enter = if (reduced) EnterTransition.None else slideInHorizontally { -it } + fadeIn(),
                    exit = if (reduced) ExitTransition.None else slideOutHorizontally { -it } + fadeOut(),
                ) {
                    AppNavigationRail(route, reduced, onTab, compactHeight, railInsets)
                }
            }
            Scaffold(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                bottomBar = {
                    Column {
                        // Без долна лента под нея лентата „няма връзка“ сама отстъпва от системната навигация.
                        val barBelow = topLevel && !wide
                        // Сцена на цял екран (HideAppChrome) — лентата е тъмно хапче отгоре ѝ, не пергаментена ивица под нея.
                        AnimatedVisibility(
                            !online && !chromeHidden.value,
                            enter = if (reduced) EnterTransition.None else fadeIn() + expandVertically(),
                            exit = if (reduced) ExitTransition.None else fadeOut() + shrinkVertically(),
                            // Скрие ли се долната лента, тази слиза на мястото ѝ — до системната навигация.
                            modifier = if (barBelow) Modifier.followBottomBar(bar) else Modifier,
                        ) { OfflineBar(insetNavigation = !barBelow) }
                        if (!wide) {
                            AnimatedVisibility(
                                visible = topLevel,
                                enter = if (reduced) EnterTransition.None else slideInVertically { it } + fadeIn(),
                                // Вече скрита (отворена е книга от превъртян списък) — без празна ивица на мястото ѝ.
                                exit = if (reduced || bar.hidden) ExitTransition.None else slideOutVertically { it } + fadeOut(),
                                // Скритата я няма и в дървото за достъпност — без невидими раздели извън екрана.
                                modifier = Modifier.slidingBottomBar(bar).then(if (bar.hidden) Modifier.clearAndSetSemantics { } else Modifier),
                            ) {
                                AppNavigationBar(route, reduced, onTab)
                            }
                        }
                    }
                },
                contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
            ) { padding ->
                // Отстъпът за долната лента е на всеки екран поотделно (виж screen()): дългите списъци
                // минават под нея, за да не се мерят наново, когато тя се отдръпне.
                Box(
                    Modifier.nestedScroll(bar.connection)
                        .then(if (railShown) Modifier.consumeWindowInsets(railInsets.only(WindowInsetsSides.Start)) else Modifier)
                        .fillMaxSize(),
                ) {
                    CompositionLocalProvider(
                        LocalTabReselect provides reselect,
                        LocalSearchShortcut provides searchShortcut,
                        LocalAppChromeHidden provides chromeHidden,
                        LocalOnline provides rememberSettledOnline(online),
                        LocalBottomBarSpace provides BottomBarSpace(padding, autoHide),
                        LocalBottomBarAutoHide provides bar.takeIf { autoHide },
                        // Таблет: емблемата е в страничната лента — не и в заглавката на раздела.
                        LocalRailEmblemShown provides (wide && !compactHeight),
                    ) {
                        AppNavHost(nav, ::navigate, ::navigateNow, back, backNow, ::openLink, openExternal)
                    }
                    if (!online && chromeHidden.value) {
                        OfflineBar(insetNavigation = true, overDarkScene = true, modifier = Modifier.align(Alignment.BottomCenter).padding(padding))
                    }
                    // Веднъж след старта: шейдърите — подгрети във видеокартата (невидима точка).
                    ShaderWarmup()
                }
            }
        }
    }
}

/**
 * Иконата на раздела — „подскача“ при избор, а зад нея индикаторът „разцъфва“ от кръг в
 * осморъка ([tabRosette]; стандартният индикатор на лентата е прозрачен). Без анимация при
 * намалено движение.
 */
@Composable
private fun TabIcon(tab: TopTab, selected: Boolean, reduced: Boolean) {
    val iconSpec: AnimationSpec<Float> = if (reduced) snap() else AppMotion.fastSpatial()
    val iconScale by animateFloatAsState(if (selected) 1.15f else 1f, iconSpec, label = "tab-icon")
    Box(
        Modifier.tabRosette(
            selected, reduced,
            fill = MaterialTheme.colorScheme.primaryContainer,
            stitch = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.45f),
        ),
    ) {
        Icon(
            if (selected) tab.selectedIcon else tab.icon, contentDescription = null,
            modifier = Modifier.graphicsLayer { scaleX = iconScale; scaleY = iconScale },
        )
    }
}

/** Цветът на текста на избрания раздел — златно в тъмна тема, бордо в светла (не розово). */
@Composable
private fun selectedTabTextColor(): Color =
    if (LocalExtendedColors.current.isDark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary

@Composable
internal fun AppNavigationBar(route: String?, reduced: Boolean, onTab: (TopTab, Boolean) -> Unit) {
    // Избраният раздел — в златно/мастило от фирмената палитра (не розово в тъмна тема).
    val navColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = selectedTabTextColor(),
        // Индикаторът е розетката в TabIcon.
        indicatorColor = Color.Transparent,
    )
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        TopTab.entries.forEach { tab ->
            val selected = route == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = { onTab(tab, selected) },
                icon = { TabIcon(tab, selected, reduced) },
                label = { TabLabel(stringResource(tab.labelRes)) },
                colors = navColors,
            )
        }
    }
}

@Composable
private fun AppNavigationRail(route: String?, reduced: Boolean, onTab: (TopTab, Boolean) -> Unit, compactHeight: Boolean, insets: WindowInsets) {
    val railColors = NavigationRailItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = selectedTabTextColor(),
        indicatorColor = Color.Transparent,
    )
    // Нисък екран — без емблемата: тя е и в заглавието на екрана, а мястото е за разделите.
    val header: (@Composable ColumnScope.() -> Unit)? =
        if (compactHeight) null else ({ Emblem(40.dp, Modifier.padding(vertical = 8.dp)) })
    NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainer, header = header, windowInsets = insets) {
        // Разделите — по средата на лентата; ако пак не се съберат (напр. едър шрифт на нисък
        // екран), лентата се превърта, вместо „Още“ да остане извън екрана.
        BoxWithConstraints(Modifier.weight(1f)) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight).selectableGroup(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 4.dp else 12.dp, Alignment.CenterVertically),
            ) {
                TopTab.entries.forEach { tab ->
                    val selected = route == tab.route
                    NavigationRailItem(
                        selected = selected,
                        onClick = { onTab(tab, selected) },
                        icon = { TabIcon(tab, selected, reduced) },
                        label = { TabLabel(stringResource(tab.labelRes)) },
                        colors = railColors,
                    )
                }
            }
        }
    }
}

/**
 * Отстъпите на страничната лента: както по подразбиране (системните ленти отгоре, отдолу и
 * отляво), и изрязването за камерата отляво — хоризонтално то е до лентата, а не под иконите ѝ.
 */
@Composable
private fun railWindowInsets(): WindowInsets =
    WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Vertical + WindowInsetsSides.Start)

/**
 * Етикетът на раздела — на един ред. При едър шрифт (до [NAV_LABEL_MAX_FONT_SCALE]) по-дългият
 * етикет („Catalogue“, „My library“, „Каталог“) се смалява до [NAV_LABEL_MIN_SHARE], за да се
 * събере, вместо да се реже („Catalog…“); многоточие — само ако и така не стига. Отстъпът
 * [NAV_LABEL_GAP] от двете страни пази въздух между съседните етикети: смалени до ширината на
 * раздела, „Catalogue“ и „My library“ се допираха и се четяха като едно („Catalogue My library“).
 */
@Composable
private fun TabLabel(text: String) {
    val style = LocalTextStyle.current
    val max = if (style.fontSize.isSpecified) style.fontSize else 12.sp
    val color = LocalContentColor.current
    LimitFontScale(NAV_LABEL_MAX_FONT_SCALE) {
        BasicText(
            text,
            modifier = Modifier.padding(horizontal = NAV_LABEL_GAP),
            style = style.copy(color = color),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            autoSize = TextAutoSize.StepBased(minFontSize = max * NAV_LABEL_MIN_SHARE, maxFontSize = max, stepSize = 0.25.sp),
        )
    }
}

/** Въздухът от всяка страна на етикета на раздела (между два съседни — двойно плюс 8 dp на лентата). */
private val NAV_LABEL_GAP = 3.dp

/** До колко се смалява етикетът (от размера при [NAV_LABEL_MAX_FONT_SCALE]) — „Catalogue“ на 320 dp. */
private const val NAV_LABEL_MIN_SHARE = 0.6f

/** Навигацията — за [screen] (дали екранът е текущият). */
private val LocalNavController = staticCompositionLocalOf<NavController?> { null }

/**
 * Мястото на долната лента (и на „Няма интернет връзка“ над нея) за екраните: [padding] — отстъпът;
 * [autoHide] — лентата може да се отдръпва, затова дългите списъци минават под нея.
 */
private data class BottomBarSpace(val padding: PaddingValues, val autoHide: Boolean)

private val LocalBottomBarSpace = compositionLocalOf { BottomBarSpace(NoBarPadding, autoHide = false) }

/** Индексът на раздела от долната лента (−1 — не е раздел). */
private fun tabIndex(route: String?): Int = TopTab.entries.indexOfFirst { it.route == route }

/**
 * Прегледът на снимки изплува и изчезва (черният фон); снимката от албум „прелита“ отделно, като общ
 * елемент. И при намалено движение — избледняването не е движение. [linear] — за жеста „назад“
 * (следва пръста равномерно).
 */
private fun viewerFadeIn(duration: Int): EnterTransition = fadeIn(tween(duration, easing = LinearOutSlowInEasing))

private fun viewerFadeOut(duration: Int, linear: Boolean = false): ExitTransition =
    fadeOut(tween(duration, easing = if (linear) LinearEasing else FastOutLinearInEasing))

/**
 * Посоката при смяна на раздел (+1 — към раздел вдясно, −1 — вляво), или null,
 * ако преходът не е между два раздела (тогава важат push/pop преходите).
 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabDirection(): Int? {
    val from = tabIndex(initialState.destination.route)
    val to = tabIndex(targetState.destination.route)
    if (from < 0 || to < 0 || from == to) return null
    return if (to > from) 1 else -1
}

// ExitTransition.KeepUntilTransitionsFinished: екранът под прегледа на снимки остава, докато трае преходът.
@OptIn(androidx.compose.animation.ExperimentalAnimationApi::class)
@Composable
private fun AppNavHost(
    nav: NavHostController,
    navigate: (String) -> Unit,
    /** Без пазача на [navigate] — за програмните преходи (виж ListDetailPane). */
    navigateNow: (String) -> Unit,
    back: () -> Unit,
    /** Без пазача на [back] — за пренасочване при отваряне на екрана (по време на прехода). */
    backNow: () -> Unit,
    openLink: (String) -> Unit,
    openExternal: (String) -> Unit,
) {
    val dur = AppMotion.MediumMs
    // При изключени анимации (Достъпност) екраните се сменят без преход.
    val reduced = rememberReducedMotion()
    // Детайлните екрани с shared element (корица/снимка) влизат с пружина — в
    // синхрон с „прелитащия“ елемент (виж Modifier.sharedElementKey).
    val detailRoutes = setOf(Routes.BOOK, Routes.ARTICLE, Routes.EVENT)
    val detailSpring = spring<Float>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)

    // Material „споделена ос X“ между разделите: 30 dp плъзгане по посока на индекса
    // на раздела; излизащият изчезва бързо, влизащият се появява след него.
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val axisPx = with(LocalDensity.current) { 30.dp.roundToPx() } * (if (rtl) -1 else 1)
    val axisSlide = tween<IntOffset>(AppMotion.MediumMs, easing = FastOutSlowInEasing)
    fun axisEnter(dir: Int): EnterTransition =
        slideInHorizontally(axisSlide) { dir * axisPx } + fadeIn(tween(AppMotion.MediumMs - AppMotion.QuickMs, delayMillis = AppMotion.QuickMs, easing = LinearOutSlowInEasing))
    fun axisExit(dir: Int): ExitTransition =
        slideOutHorizontally(axisSlide) { -dir * axisPx } + fadeOut(tween(AppMotion.QuickMs, easing = FastOutLinearInEasing))

    // Смяна на раздел → без shared element (виж LocalSharedTransitionsEnabled).
    var tabSwitch by remember { mutableStateOf(false) }
    val tabs = LocalTabReselect.current
    DisposableEffect(nav) {
        var last: String? = null
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            tabSwitch = last in topLevelRoutes && destination.route in topLevelRoutes
            last = destination.route
            destination.route?.takeIf { it in topLevelRoutes }?.let { tabs?.shown(it) }
        }
        nav.addOnDestinationChangedListener(listener)
        onDispose { nav.removeOnDestinationChangedListener(listener) }
    }

    // Отказано отключване: назад до първия неличен екран (напр. от цял екран и през картата под него).
    val leavePersonal: () -> Unit = {
        while (nav.currentDestination?.route in personalRoutes) {
            if (!nav.popBackStack()) {
                nav.navigateTab(Routes.HOME)
                break
            }
        }
    }
    val auth = LocalAppContainer.current.authRepository
    val signedIn = auth.state.collectAsState().value is AuthState.SignedIn
    val hubActions = HubPaneActions(
        navigate, openLink, openExternal,
        onLogin = { nav.navigate(Routes.LOGIN) }, onCardFullscreen = { nav.navigate(Routes.CARD_FULL) }, signedIn = signedIn,
    )

    SharedTransitionLayout {
    // На Android 8 (API 26–27) преходите със споделени елементи понякога хвърлят „layouts are not part of the same hierarchy“ — без тях там.
    CompositionLocalProvider(
        LocalSharedScope provides this,
        LocalSharedTransitionsEnabled provides (!tabSwitch && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P),
        LocalNavController provides nav,
    ) {
    NavHost(
        navController = nav,
        startDestination = Routes.HOME,
        enterTransition = {
            val dir = tabDirection()
            // Прегледът на снимки: черният фон изплува над екрана отдолу (той остава), а снимката
            // „израства“ от плочката си (общ елемент); при намалено движение — само изплуването.
            if (targetState.destination.route == Routes.VIEWER) viewerFadeIn(dur)
            else if (reduced) EnterTransition.None
            else if (dir != null) axisEnter(dir)
            else if (targetState.destination.route in topLevelRoutes) fadeIn(tween(dur)) + scaleIn(tween(dur), initialScale = 0.98f)
            else if (targetState.destination.route in detailRoutes) fadeIn(detailSpring) + scaleIn(detailSpring, initialScale = 0.96f)
            else slideInHorizontally(tween(dur)) { it / 5 } + fadeIn(tween(dur))
        },
        exitTransition = {
            val dir = tabDirection()
            if (targetState.destination.route == Routes.VIEWER) ExitTransition.KeepUntilTransitionsFinished
            else if (reduced) ExitTransition.None
            else if (dir != null) axisExit(dir)
            else fadeOut(tween(dur / 2))
        },
        // Връщане с бутон (без жест): предишният екран „израства“ от 0.9 с леко
        // плъзгане, а текущият се смалява и излиза надясно. Между раздели — оста X.
        popEnterTransition = {
            val dir = tabDirection()
            // Под затварящия се преглед екранът е на мястото си — снимката се прибира в плочката си.
            if (initialState.destination.route == Routes.VIEWER) EnterTransition.None
            else if (reduced) EnterTransition.None
            else if (dir != null) axisEnter(dir)
            else if (initialState.destination.route in topLevelRoutes) fadeIn(tween(dur))
            else fadeIn(tween(dur)) + scaleIn(tween(dur), initialScale = 0.9f) + slideInHorizontally(tween(dur)) { -it / 10 }
        },
        popExitTransition = {
            val dir = tabDirection()
            if (initialState.destination.route == Routes.VIEWER) viewerFadeOut(dur)
            else if (reduced) ExitTransition.None
            else if (dir != null) axisExit(dir)
            else if (initialState.destination.route in topLevelRoutes) fadeOut(tween(dur / 2)) + scaleOut(targetScale = 0.98f)
            else slideOutHorizontally(tween(dur)) { it / 10 } + scaleOut(tween(dur), targetScale = 0.9f) + fadeOut(tween(dur))
        },
        // Предсказуемо „назад“ (жест, Android 14+): NavHost следва прогреса на жеста.
        // Както в системата (Android 15): текущият екран се смалява до 90 % със
        // заоблени ъгли (виж screen()) и леко се измества към посоката на жеста;
        // предишният се плъзга отдолу. Избледняването е в края — след потвърждаване.
        predictivePopEnterTransition = { edge ->
            val dir = if (edge == BackEventCompat.EDGE_RIGHT) -1 else 1
            // Прегледът на снимки: жестът превърта прехода — снимката се прибира, а черното изсветлява.
            if (initialState.destination.route == Routes.VIEWER) EnterTransition.None
            else if (reduced) EnterTransition.None
            else slideInHorizontally(tween(dur, easing = LinearEasing)) { -dir * it / 8 } + fadeIn(tween(dur / 2, easing = LinearEasing), initialAlpha = 0.6f)
        },
        predictivePopExitTransition = { edge ->
            val dir = if (edge == BackEventCompat.EDGE_RIGHT) -1 else 1
            // Черното изсветлява през целия жест (колкото трае пружината на снимката), не само в началото му.
            if (initialState.destination.route == Routes.VIEWER) viewerFadeOut(AppMotion.LongMs, linear = true)
            else if (reduced) ExitTransition.None
            else scaleOut(tween(dur, easing = LinearEasing), targetScale = 0.9f) +
                slideOutHorizontally(tween(dur, easing = LinearEasing)) { dir * it / 20 } +
                fadeOut(tween(dur / 3, delayMillis = dur * 2 / 3, easing = LinearEasing))
        },
    ) {
        screen(Routes.HOME) { HomeScreen(navigate, openExternal, openLink) }
        screen(Routes.CATALOG, underBar = true) {
            // Широк екран: без избрана книга отдясно е тих знак — резултатите не се разтягат по целия таблет.
            ListDetailPane(it.savedStateHandle, navigateNow, detail = { r, close -> PaneDetail(r, close, navigate, openLink) }, placeholder = { CatalogPanePlaceholder() }) {
                CatalogScreen(navigate)
            }
        }
        // Таблет: разделите на „Моето“ и „Още“ — отдясно на плочките (виж HubPanes.kt).
        screen(Routes.MY) {
            ListDetailPane(it.savedStateHandle, navigateNow, detail = { r, close -> HubPaneDetail(r, close, hubActions) }, placeholder = { HubPanePlaceholder(Routes.MY) }) {
                MyHubScreen(navigate)
            }
        }
        screen(Routes.NEWS, underBar = true) {
            ListDetailPane(it.savedStateHandle, navigateNow, detail = { r, close -> PaneDetail(r, close, navigate, openLink) }) {
                NewsListScreen(navigate, it.savedStateHandle)
            }
        }
        screen(Routes.MORE) {
            ListDetailPane(it.savedStateHandle, navigateNow, detail = { r, close -> HubPaneDetail(r, close, hubActions) }, placeholder = { HubPanePlaceholder(Routes.MORE) }) {
                MoreScreen(navigate)
            }
        }

        screen(Routes.ARTICLE, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
            DetailIntoPane(nav, it)
            ArticleScreen(it.arg("id"), back, navigate, openLink)
        }
        screen(Routes.EVENTS) { EventsScreen(back, navigate) }
        screen(Routes.EVENT, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
            EventDetailScreen(it.arg("id"), back, openLink)
        }
        screen(
            Routes.BOOK,
            arguments = listOf(
                navArgument("inv") { type = NavType.LongType },
                navArgument("personal") { type = NavType.BoolType; defaultValue = false },
            ),
        ) {
            val inv = it.arguments?.getLong("inv") ?: 0L
            val personal = it.arguments?.getBoolean("personal") == true
            DetailIntoPane(nav, it)
            BookScreen(inv, back, navigate, personal = personal)
        }
        screen(Routes.SEARCH) { SearchScreen(back, navigate, openExternal, openLink) }
        screen(Routes.SEARCH_FOR, arguments = listOf(navArgument("q") { type = NavType.StringType })) {
            SearchScreen(back, navigate, openExternal, openLink, initialQuery = it.arg("q"))
        }
        screen(Routes.YAVORA) { YavoraScreen(back, navigate, openLink, openExternal) }
        screen(Routes.SCAN) { ScanScreen(back, navigate) }
        screen(Routes.LOGIN) {
            LoginScreen(back, onLoggedIn = { nav.popBackStack(); nav.navigateTab(Routes.MY) }, onAddCard = { nav.popBackStack(); nav.navigate(Routes.CARD) })
        }
        screen(Routes.PROFILE) { UnlockGate(leavePersonal) { ProfileScreen(back) } }
        screen(Routes.CARD) {
            UnlockGate(leavePersonal) { CardScreen(back, onFullscreen = { nav.navigate(Routes.CARD_FULL) }, onLogin = { nav.navigate(Routes.LOGIN) }) }
        }
        screen(Routes.CARD_FULL) { UnlockGate(leavePersonal) { CardFullscreen(onClose = back) } }
        screen(Routes.LOANS) {
            UnlockGate(leavePersonal) {
                LoansScreen(back, onLogin = { nav.navigate(Routes.LOGIN) }, onOpenBook = { navigate(Routes.book(it, personal = true)) }, onOpenHistory = { navigate(Routes.HISTORY) })
            }
        }
        screen(Routes.HISTORY) { UnlockGate(leavePersonal) { HistoryScreen(back, navigate, onLogin = { nav.navigate(Routes.LOGIN) }) } }
        screen(Routes.YEAR, arguments = listOf(navArgument("year") { type = NavType.IntType })) {
            val year = it.arguments?.getInt("year") ?: LocalAppContainer.current.clock.today().year
            UnlockGate(leavePersonal) { YearStoryScreen(year, onClose = back) }
        }
        screen(Routes.WANT_TO_READ) {
            ListDetailPane(it.savedStateHandle, navigateNow, detail = { r, close -> PaneDetail(r, close, navigate, openLink) }) {
                org.chyavorec.app.ui.screens.my.WantToReadScreen(back, navigate)
            }
        }
        screen(Routes.MEMBER_CARD) {
            UnlockGate(leavePersonal) { MemberCardScreen(back, onOpenDues = { navigate(Routes.MEMBER_DUES) }, navigate = navigate) }
        }
        screen(Routes.MEMBER_DUES) {
            // Без вход (сесията е приключила) — назад към картата, където е входът.
            UnlockGate(leavePersonal) { MemberDuesScreen(back, onSignIn = { nav.popBackStack() }) }
        }
        // Данни на членове на екрана — зад отключването, както картата.
        screen(Routes.MEMBER_VERIFY) { UnlockGate(leavePersonal) { VerifierScreen(back) } }
        // Без вход тук е поканата „Стани член“ — няма какво да се заключва.
        screen(Routes.MEMBERSHIP) {
            UnlockGate(leavePersonal, required = signedIn) { MembershipScreen(back, onLogin = { nav.navigate(Routes.LOGIN) }, onJoin = { navigate(Routes.JOIN) }) }
        }
        screen(Routes.NOTIFICATIONS) { NotificationSettingsScreen(back) }
        screen(Routes.ACTIVITIES) { ActivitiesScreen(back, navigate, openExternal) }
        screen(Routes.ABOUT_CHITALISHTE) { AboutChitalishteScreen(back, navigate, openLink) }
        screen(
            Routes.PAGE,
            arguments = listOf(
                navArgument("url") { type = NavType.StringType; defaultValue = "" },
                navArgument("title") { type = NavType.StringType; defaultValue = "" },
            ),
        ) {
            val url = it.arg("url")
            val title = it.arg("title")
            SitePageScreen(url, title, back, navigate, openLink, onLeave = backNow)
        }
        screen(Routes.GALLERY) { GalleryScreen(back, navigate) }
        screen(Routes.EMBROIDERY) { org.chyavorec.app.ui.screens.embroidery.EmbroideryScreen(back) }
        screen(Routes.ALBUM, arguments = listOf(navArgument("name") { type = NavType.StringType })) {
            AlbumScreen(it.arg("name"), back, navigate)
        }
        screen(
            Routes.VIEWER,
            // Без заоблените ъгли и подгъва на „картата“: прегледът само изплува и изчезва.
            card = false,
            arguments = listOf(
                navArgument("album") { type = NavType.StringType; defaultValue = "" },
                navArgument("index") { type = NavType.IntType; defaultValue = 0 },
                navArgument("url") { type = NavType.StringType; defaultValue = "" },
                navArgument("alt") { type = NavType.StringType; defaultValue = "" },
                navArgument("page") { type = NavType.StringType; defaultValue = "" },
                navArgument("title") { type = NavType.StringType; defaultValue = "" },
            ),
        ) {
            fun arg(name: String) = it.arg(name)
            val raw = arg("url").split('\n')
            // Описанията вървят в реда на адресите (празните адреси се махат заедно с тях).
            val alts = arg("alt").split('\n')
            val keep = raw.indices.filter { i -> raw[i].isNotBlank() }
            PhotoViewerScreen(
                arg("album"), it.arguments?.getInt("index") ?: 0, keep.map { i -> raw[i] }, back,
                alts = keep.map { i -> alts.getOrNull(i).orEmpty() }, pageUrl = arg("page"), pageTitle = arg("title"),
            )
        }
        screen(Routes.CONTACTS) { ContactsScreen(back) }
        screen(Routes.DOCUMENTS) { DocumentsScreen(back, openLink, navigate) }
        screen(Routes.NEWSPAPER) { org.chyavorec.app.ui.screens.newspaper.NewspaperScreen(back, navigate) }
        screen(
            Routes.NEWSPAPER_READ,
            arguments = listOf(
                navArgument("url") { type = NavType.StringType; defaultValue = "" },
                navArgument("title") { type = NavType.StringType; defaultValue = "" },
                navArgument("sub") { type = NavType.StringType; defaultValue = "" },
            ),
        ) {
            fun arg(name: String) = it.arg(name)
            org.chyavorec.app.ui.screens.newspaper.NewspaperReaderScreen(arg("url"), arg("title"), arg("sub"), back, openLink)
        }
        screen(Routes.TIMELINE) { org.chyavorec.app.ui.screens.timeline.TimelineScreen(back, navigate) }
        screen(Routes.QUIZ) { org.chyavorec.app.ui.screens.quiz.QuizScreen(back) }
        screen(Routes.DONATE) { org.chyavorec.app.ui.screens.donate.DonateMemoryScreen(back) }
        screen(Routes.JOIN) { org.chyavorec.app.ui.screens.membership.JoinScreen(back, navigate) }
        // Личните съобщения има само при вход — без него съобщенията са публични.
        screen(Routes.MESSAGES) { UnlockGate(leavePersonal, required = signedIn) { MessagesScreen(back, openLink) } }
        screen(Routes.MESSAGE, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
            UnlockGate(leavePersonal, required = signedIn) {
                MessagesScreen(back, openLink, focusId = it.arg("id").ifBlank { null })
            }
        }
        screen(Routes.SETTINGS) { SettingsScreen(back, navigate) }
        screen(Routes.PRIVACY) { PrivacyScreen(back, navigate) }
        screen(Routes.TERMS) { TermsScreen(back, navigate) }
        screen(Routes.ABOUT) { AboutAppScreen(back) }
        screen(Routes.DIAGNOSTICS) { DiagnosticsScreen(back) }
    }
    // Системното „Назад“ по време на преход — като стрелката (виж navigationSettled); след NavHost,
    // за да е с предимство пред обработчика му.
    NavigationBackGuard(nav)
    }
    }
}

/** Детайлът отдясно на списъка (таблет): книгата или статията по маршрута ѝ (както в навигацията). */
@Composable
internal fun PaneDetail(route: String, close: () -> Unit, navigate: (String) -> Unit, openLink: (String) -> Unit) {
    // Връзка от книгата към друга книга (от същия автор) — над нея в панела: „Назад“ се връща към
    // първата, а в списъка остава отбелязана избраната от него.
    val pane = LocalDetailPane.current
    PaneDetailContent(
        route, close,
        navigate = { r -> pane?.fromDetail { navigate(r) } ?: navigate(r) },
        openLink = { u -> pane?.fromDetail { openLink(u) } ?: openLink(u) },
    )
}

@Composable
private fun PaneDetailContent(route: String, close: () -> Unit, navigate: (String) -> Unit, openLink: (String) -> Unit) {
    val uri = Uri.parse(route)
    when (uri.pathSegments.firstOrNull()) {
        "book" -> BookScreen(
            uri.pathSegments.getOrNull(1)?.toLongOrNull() ?: 0L, close, navigate,
            personal = uri.getQueryParameter("personal") == "true",
        )
        "article" -> ArticleScreen(Uri.decode(route.substringAfter('/')), close, navigate, openLink)
    }
}

/**
 * Книга/статия на цял екран над списъка си (отворена на тесен прозорец), а прозорецът е вече
 * широк (завъртане, разгънат сгъваем телефон) — отива отдясно на списъка (виж moveDetailIntoPane).
 */
@Composable
private fun DetailIntoPane(nav: NavController, entry: NavBackStackEntry) {
    val twoPane = isTwoPaneWindow()
    LaunchedEffect(twoPane) {
        if (twoPane && nav.currentBackStackEntry?.id == entry.id) nav.moveDetailIntoPane()
    }
}

/**
 * Пренася AnimatedContentScope на дестинацията към shared element преходите и
 * заобля ъглите на екрана, докато той влиза/излиза (най-видимо при предсказуемо
 * „назад“ — смаленият екран е „карта“ като в системната анимация). Радиусът е
 * част от прехода на дестинацията — следва жеста и се чете само в слоя.
 */
private fun NavGraphBuilder.screen(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    /** false — екранът не става „карта“ със заоблени ъгли и подгъв при излизане (прегледът на снимки). */
    card: Boolean = true,
    /** Раздел с дълъг списък, който минава под скриващата се долна лента и сам отстъпва от нея ([LocalUnderBottomBar]). */
    underBar: Boolean = false,
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit,
) = composable(route, arguments) { entry ->
    val reduced = rememberReducedMotion()
    // Без „карта“ (прегледът на снимки) — ъглите остават прави и без подгъв, както при намалено движение.
    val flat = reduced || !card
    val corner = transition.animateDp(
        transitionSpec = { if (flat) snap() else tween(AppMotion.MediumMs) },
        label = "screen-corner",
    ) { state -> if (state == EnterExitState.Visible || flat) 0.dp else 28.dp }
    // Подгъв от бодове по ръба при излизане с жест „назад“ (Android 14+, вж. Hem.kt).
    val hem = remember { HemState() }
    val space = LocalBottomBarSpace.current
    val under = underBar && space.autoHide
    Box(
        Modifier.fillMaxSize()
            .then(if (under) Modifier else Modifier.padding(space.padding))
            // Долната лента вече е над системната навигация: отстъпът ѝ е „изразходван“ — иначе Scaffold-ът
            // на екрана го прибавя втори път (празна ивица ~20 dp при жестове, ~48 dp при три бутона).
            .consumeWindowInsets(space.padding)
            .graphicsLayer {
                val r = corner.value.toPx()
                if (r > 0.5f) {
                    shape = RoundedCornerShape(r)
                    clip = true
                } else {
                    clip = false
                }
            }.stitchedHem(
                hem,
                progress = { if (flat) 0f else corner.value.value / 28f },
                leaving = { transition.targetState == EnterExitState.PostExit },
                // Жестът държи прехода „на пауза“ (не тече анимация); след пускането анимацията тече, но подгъвът остава.
                seeking = { !transition.isRunning },
            ),
    ) {
        // Една стойност за „разгръщането“ на корицата на дестинация — не по една на корица.
        val fold = rememberBookFold(this@composable, active = !reduced && LocalSharedTransitionsEnabled.current)
        // Влиза с анимиран преход (виж LocalEnteringUnseen): в началото му е невидим. При жеста „назад“
        // екранът отгоре още е текущият в навигацията (изваждането е след пускането) и този се вижда веднага.
        val nav = LocalNavController.current
        val unseen = remember { !reduced && transition.currentState != EnterExitState.Visible && nav?.currentBackStackEntry?.id == entry.id }
        CompositionLocalProvider(
            LocalNavAnimatedScope provides this@composable,
            LocalBookFold provides fold,
            LocalEnteringUnseen provides unseen,
            LocalUnderBottomBar provides if (under) space.padding else NoBarPadding,
        ) { content(entry) }
    }
}
