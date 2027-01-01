package org.chyavorec.app.ui.screens.home

import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.focus.onFocusChanged
import androidx.lifecycle.compose.LifecycleEventEffect
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.CounterColumns
import org.chyavorec.app.ui.components.CoverShape
import org.chyavorec.app.ui.components.PersonalCovers
import org.chyavorec.app.ui.components.bookCoverShared
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AnimatedCounter
import org.chyavorec.app.ui.components.focusFrame
import org.chyavorec.app.ui.components.prepareCountUpToday
import org.chyavorec.app.ui.components.rememberCountUpToday
import org.chyavorec.app.ui.components.FolkIconPlate
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.OrnamentFrame
import org.chyavorec.app.ui.components.Season
import org.chyavorec.app.ui.components.HolidayGreeting
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.rememberPersonalAreaOpen
import org.chyavorec.app.ui.components.windowHeight
import org.chyavorec.app.ui.components.windowWidth
import androidx.compose.ui.draw.blur
import org.chyavorec.app.ui.components.isGreetingShown
import org.chyavorec.app.ui.components.HolidayOrnament
import org.chyavorec.app.ui.components.FestiveOrnament
import org.chyavorec.app.ui.components.HolidaySky
import org.chyavorec.app.ui.components.rememberDayDecor
import org.chyavorec.app.ui.components.rememberToday
import kotlinx.coroutines.flow.map
import org.chyavorec.app.ui.screens.my.LockedLoanCard
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.domain.occasion.FestiveDay
import org.chyavorec.domain.occasion.FestiveDays
import org.chyavorec.domain.occasion.ChitalishteBirthday
import org.chyavorec.domain.occasion.SeasonScenes
import org.chyavorec.domain.occasion.YearSeason
import org.chyavorec.app.ui.components.SeasonScene
import org.chyavorec.app.ui.components.rememberSeasonalEnabled
import org.chyavorec.domain.occasion.OccasionEffect
import org.chyavorec.domain.occasion.OccasionOrnament
import org.chyavorec.app.ui.components.WheatEdge
import org.chyavorec.app.ui.components.rememberSeason
import org.chyavorec.app.ui.components.PagerDots
import org.chyavorec.app.ui.components.animateEntrance
import org.chyavorec.app.ui.components.darkTopHighlight
import org.chyavorec.app.ui.components.boldMarkdown
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.rememberIsTouchExplorationEnabled
import org.chyavorec.app.ui.components.MotionBudget
import org.chyavorec.app.ui.components.LivingShevitsa
import org.chyavorec.app.ui.components.ShevitsaPalettes
import org.chyavorec.app.ui.components.WeaveSession
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.domain.model.DailyFeast
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import org.chyavorec.app.ui.components.LeafRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.Badge as CountBadge
import androidx.compose.material3.BadgedBox
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.chyavorec.core.logFailure
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import org.chyavorec.app.R
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.components.BrandedImageFallback
import org.chyavorec.app.ui.components.TabReselectEffect
import org.chyavorec.app.ui.components.rememberTabContentReady
import org.chyavorec.app.ui.components.Emblem
import org.chyavorec.app.ui.components.ErrorView
import org.chyavorec.app.ui.components.SiteImage
import org.chyavorec.app.ui.components.SectionHeader
import org.chyavorec.app.ui.components.SyncBanner
import org.chyavorec.app.ui.components.shimmer
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.timeline.OnThisDayCard
import org.chyavorec.domain.timeline.OnThisDay
import org.chyavorec.app.ui.screens.events.EventCard
import org.chyavorec.app.ui.screens.events.StitchedRhombus
import org.chyavorec.app.ui.screens.news.NewsRow
import org.chyavorec.app.ui.screens.my.LoanDueCard
import org.chyavorec.app.ui.screens.my.rememberLoanSummary
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.util.Formatters
import org.chyavorec.app.util.rememberDataLabels
import org.chyavorec.domain.model.ShelfNames
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.NewsArticle
import java.time.LocalDate

/** [motif] — формата на плочката: ромб за библиотеката и „моето“, осморъка за читалището. */
internal data class QuickAction(val labelRes: Int, val icon: ImageVector, val route: String, val motif: FolkMotif = FolkMotif.RHOMBUS)

/** За кого са бързите действия: читател (влязъл или с въведена карта) или гост. */
internal enum class QuickActionsFor { READER, GUEST }

/**
 * Четири основни действия — останалите са в долната лента или в „Още“ (и при двете групи по
 * четири: редът не сменя височината си при смяна на групата).
 *
 * Читател — неговите преки пътища: „Моите книги“, картата, „Искам да прочета“, контактите (както
 * досега). Гост (без вход и без карта) — читалището, което иначе е скрито под „Още“: събитията
 * (целият календар — на „Начало“ са само следващите), галерията, „За читалището“ и контактите
 * (работно време, адрес, телефон — най-честият въпрос на посетител). Без „Каталог“ и „Сканирай“:
 * каталогът е в долната лента, а скенерът — в полето за търсене точно над действията.
 *
 * Член на читалището (вход с членски №, [member]) — и „Членска карта“, пак в четири: при читателя
 * до читателската карта (контактите отпадат — членът ги знае), при госта на мястото на „За
 * читалището“. Без вход като член — нищо ново (не трупа плочки на останалите).
 */
internal fun quickActions(target: QuickActionsFor, member: Boolean = false): List<QuickAction> {
    val memberCard = QuickAction(R.string.qa_member_card, FolkIcons.Chitalishte, Routes.MEMBER_CARD, FolkMotif.ROSETTE)
    return when (target) {
        QuickActionsFor.READER -> listOfNotNull(
            QuickAction(R.string.my_books, FolkIcons.Books, Routes.LOANS),
            QuickAction(R.string.qa_card, FolkIcons.Card, Routes.CARD),
            memberCard.takeIf { member },
            QuickAction(R.string.want_title, FolkIcons.Bookmark, Routes.WANT_TO_READ),
            QuickAction(R.string.qa_contacts, FolkIcons.Pin, Routes.CONTACTS, FolkMotif.ROSETTE).takeIf { !member },
        )
        QuickActionsFor.GUEST -> listOf(
            QuickAction(R.string.events_title, FolkIcons.Events, Routes.EVENTS, FolkMotif.ROSETTE),
            QuickAction(R.string.gallery_title, FolkIcons.Gallery, Routes.GALLERY, FolkMotif.ROSETTE),
            if (member) memberCard else QuickAction(R.string.qa_about, FolkIcons.Chitalishte, Routes.ABOUT_CHITALISHTE, FolkMotif.ROSETTE),
            QuickAction(R.string.qa_contacts, FolkIcons.Pin, Routes.CONTACTS, FolkMotif.ROSETTE),
        )
    }
}

/**
 * Групата бързи действия: читател — щом е известно, че е влязъл или има въведена карта; гост —
 * едва когато и входът, и картата са прочетени; `null` — още не се знае (тогава редът пази
 * мястото си невидим, вместо да покаже гостите и после да „прескочи“ към читателя).
 */
internal fun quickActionsFor(auth: AuthState, cardLoaded: Boolean, hasCard: Boolean): QuickActionsFor? = when {
    auth is AuthState.SignedIn || hasCard -> QuickActionsFor.READER
    auth is AuthState.Unknown || !cardLoaded -> null
    else -> QuickActionsFor.GUEST
}

/** Последната известна група в процеса — при връщане към „Начало“ редът е готов още в първия кадър. */
internal object QuickActionsMemo {
    @Volatile var last: QuickActionsFor? = null
    /** Последното известно „има вход като член“ — при връщане „Членска карта“ е там от първия кадър. */
    @Volatile var member: Boolean = false
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navigate: (String) -> Unit, openExternal: (String) -> Unit = {}, openLink: (String) -> Unit = {}) {
    val vm = appViewModel {
        HomeViewModel(
            it.newsRepository, it.eventsRepository, it.catalogRepository, it.siteRepository, it.clock,
            it.libraryRepository, it.authRepository,
            seasonal = it.settings.settings.map { s -> s.seasonal }, dismissedOccasion = it.settings.dismissedOccasion,
            diaryRatings = { history -> org.chyavorec.app.data.local.ReadingDiaryStore(it.database.readingDiary(), it.clock).ratings(history) },
            hasNetwork = it.connectivity::hasNetwork,
        )
    }
    val state by vm.state.collectAsStateWithLifecycle()
    val dismissedGreeting by vm.dismissed.collectAsStateWithLifecycle()
    // Пълно показване (reportFullyDrawn) — при всеки старт: новините са на екрана (от кеша или
    // мрежата) или вместо тях — грешката/офлайн; или празникът и събитията са заели местата си.
    ReportDrawnWhen {
        val news = state.news
        news.data != null || news.error != null || !news.loading || (!state.feastPending && !state.eventsPending)
    }
    val listState = rememberLazyListState()
    // Покоят на снимката във въртележката — над списъка (редът ѝ излиза от композицията при превъртане).
    val heroAnchor = rememberHeroAnchor(listState)
    TabReselectEffect(Routes.HOME) { listState.animateScrollToItem(0) }
    // Смяна на раздел, списъкът е в началото: в първия кадър — заглавката, търсенето и въртележката,
    // бързите действия и останалото — в следващия (виж rememberTabContentReady). Превъртян списък —
    // целият веднага.
    val tabReady = rememberTabContentReady()
    val split = remember { !tabReady && listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0 }
    val restReady = tabReady || !split
    // Дали броячите „отброяват“ днес — прочита се отрано и извън главната нишка.
    val appContext = LocalContext.current.applicationContext
    LaunchedEffect(Unit) { prepareCountUpToday(appContext) }
    // Празници, сезони и обичаи: ефект, орнамент и поздрав за днес. Денят се опреснява при
    // връщане към приложението и в полунощ; местните празници са в ViewModel-а (без „скок“).
    val today = rememberToday()
    LaunchedEffect(today) { vm.onDay(today) }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { vm.onReturn() }
    val decor = rememberDayDecor(state.occasions, today)
    val seasonalEnabled = rememberSeasonalEnabled()
    // При показан поздрав празникът за деня е ред в него, а не отделен ред под търсенето.
    val greetingShown = isGreetingShown(decor, dismissedGreeting, today)
    val loanSummary = rememberLoanSummary()
    // „Искай отключване за личните екрани“: срокът и препоръките по прочетеното също са лични.
    val personalOpen = rememberPersonalAreaOpen()
    val notices = rememberRemoteNotices()
    // „Отворено сега“ до новите книги — на читалището (от запазените контакти) с кратко за библиотеката,
    // ако е с други часове (само от кеша/вграденото — без мрежа при старт).
    val centreHours = org.chyavorec.app.ui.components.rememberCentreHours()
    val libraryHours = org.chyavorec.app.ui.components.rememberLibraryHours(refresh = false)
    // TalkBack обявява раздела при отварянето му (другите раздели — с заглавката си, AppTopBar).
    val paneLabel = stringResource(R.string.tab_home)
    // Таблет: плакатите във въртележката са цели; широк прозорец — въртележката и до нея събитията и бързите действия.
    val layout = homeLayout(windowWidth(), windowHeight())
    // Редът със снимки от галерията (снимките, мястото им или нищо).
    val gallery = rememberHomeGallery(state.gallery, state.galleryPending)

    LeafRefreshBox(isRefreshing = state.news.refreshing, onRefresh = { vm.refresh() }, modifier = Modifier.fillMaxSize()) {
        // На таблет/хоризонтално съдържанието е центрирано и не по-широко от 840 dp (в две колони — от HomeSplitMaxWidth).
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 24.dp),
            // Хоризонтално: встрани е системната навигация (3 бутона) или изрязването за камерата —
            // отляво ги поема страничната лента (там вече са „изразходвани“), а без нея (тесен
            // телефон легнал) — и отляво, за да не е заглавката под изрязването.
            modifier = Modifier.align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .widthIn(max = if (layout == HomeLayout.SPLIT) HomeSplitMaxWidth else 840.dp).fillMaxSize()
                .heroList(heroAnchor)
                .semantics { paneTitle = paneLabel },
        ) {
            item("header") { Column {
                // Името в заглавката спрямо ефекта (неговия Box) — при превъртане не се променя;
                // координатите са едни и същи обекти, четат се само при рисуване.
                var titleCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
                var skyCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
                Box {
                    // Празничен/сезонен ефект (сняг, листа, фойерверки, букви…) само в заглавката —
                    // под нея и без мястото на името: буквите и листата не минават през текста.
                    if (decor.effect != OccasionEffect.NONE) {
                        HolidaySky(
                            decor.effect,
                            Modifier.matchParentSize()
                                .onPlaced { skyCoords = it }
                                .drawWithContent {
                                    val sky = skyCoords?.takeIf { it.isAttached }
                                    val title = titleCoords?.takeIf { it.isAttached }
                                    if (sky == null || title == null) {
                                        drawContent()
                                    } else {
                                        val r = sky.localBoundingBoxOf(title)
                                        val pad = 4.dp.toPx()
                                        clipRect(r.left - pad, r.top - pad, r.right + pad, r.bottom + pad, ClipOp.Difference) {
                                            this@drawWithContent.drawContent()
                                        }
                                    }
                                },
                            snowColor = if (LocalExtendedColors.current.isDark) Color.White else Color(0xFF7A93AB),
                            // Първото превъртане спира ефекта (чете се в анимацията, не в композицията).
                            stopWhen = { listState.isScrollInProgress || listState.firstVisibleItemIndex > 0 },
                        )
                    }
                    HomeHeader(
                        onMessages = { navigate(Routes.MESSAGES) }, ornament = decor.ornament, quiet = decor.quiet,
                        titleModifier = if (decor.effect != OccasionEffect.NONE) Modifier.onPlaced { titleCoords = it } else Modifier,
                        // Украсите изключени — няма и празнична анимация (тогава и орнаментът е NONE).
                        festive = if (decor.ornament != OccasionOrnament.NONE) FestiveDays.of(today) else null,
                        today = today,
                        // Обикновен ден: сезонната сцена; празник с орнамент или тих ден — нищо (виж SeasonScenes).
                        season = SeasonScenes.headerScene(today, decor, seasonalEnabled),
                    )
                }
                // „Добър ден, Мария“ — тих ред под заглавката (в празник — само личният, с име).
                HomeHello(holiday = greetingShown)
                // „Жива шевица“: тънка везана лента под заглавката; снопът светлина минава
                // ~24 s веднъж на процес и спира при първото превъртане.
                LivingShevitsa(
                    ShevitsaPalettes.ribbon(LocalExtendedColors.current.isDark, org.chyavorec.app.ui.theme.LocalThemeStyle.current.palette),
                    Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp).height(HomeBandHeight),
                    period = HOME_BAND_PERIOD, ribbon = true, budget = WeaveSession.home,
                    stopWhen = { listState.isScrollInProgress || listState.firstVisibleItemIndex > 0 },
                )
            } }
            // Съобщенията, зададени дистанционно (профилактика, банер, препоръчана версия) — обикновено няма.
            if (notices.isNotEmpty()) item("notices") { RemoteNoticeList(notices, openLink, Modifier.animateItem()) }
            // Ако поздравът дойде след първия кадър (местен празник от сайта), се появява плавно.
            if (decor.greeting != null) {
                item("greeting") {
                    // Без реда с празника за деня: в празник имения ден не показваме (виж FeastLine).
                    HolidayGreeting(decor, navigate, Modifier.animateItem(), dismissed = dismissedGreeting, today = today)
                }
            }
            // „На този ден“ — само на 17.12. и 17.03. (иначе нищо не се чете и не се рисува). На 17.12. —
            // рожденият ден на читалището: поздравът вече разказва основаването, вехата не се повтаря под него.
            val birthdayShown = greetingShown && decor.greeting?.id == ChitalishteBirthday.ID
            if (OnThisDay.mayHaveEntry(today) && !birthdayShown) item("on-this-day") { OnThisDayCard(today, navigate, Modifier.animateItem()) }
            item("search") {
                // Полето се разгръща в цялото търсене (със скенера в него) — виж HomeSearchBar.
                HomeSearchBar(navigate, openExternal, openLink, Modifier.padding(horizontal = ScreenGutter, vertical = 6.dp))
            }
            // „Следващ срок / Просрочено“ — само за влязъл читател със заети книги (от кеша, без мрежа).
            loanSummary?.let { s ->
                item("loans") {
                    val card = Modifier.animateItem().padding(horizontal = 16.dp, vertical = 6.dp)
                    if (personalOpen) LoanDueCard(s, onClick = { navigate(Routes.LOANS) }, modifier = card)
                    else LockedLoanCard(onClick = { navigate(Routes.LOANS) }, modifier = card)
                }
            }
            // Докато празникът се зарежда, редът е запазен (с датата) — не се вмъква после над рафтовете.
            if (!greetingShown && (state.feast != null || state.feastPending)) item("feast") { FeastLine(state.feast, Modifier.animateItem()) }
            item("sync") { SyncBanner(state.news.fromCache, state.news.syncedAt, state.news.refreshError) }
            item("hero") {
                val hero = @Composable {
                    val top = state.news.data?.take(5).orEmpty()
                    val windowH = windowHeight()
                    // В две колони картата е с постоянна височина (част от прозореца), иначе — по ширината.
                    val fixed = if (layout == HomeLayout.SPLIT) heroSplitHeight(windowH) else null
                    when {
                        top.isNotEmpty() -> HeroCarousel(
                            top, heroAnchor, poster = layout != HomeLayout.PHONE, fixedHeight = fixed,
                            onOpen = { navigate(Routes.article(it.id)) },
                        )
                        state.news.showSkeleton -> {
                            BoxWithConstraints(Modifier.padding(16.dp).fillMaxWidth()) {
                                val h = fixed ?: heroSkeletonHeight(maxWidth, windowH, LocalDensity.current.fontScale)
                                Box(Modifier.fillMaxWidth().height(h).clip(MaterialTheme.shapes.large).shimmer())
                                // Първото зареждане (без кеш): яворовото листо пада в мястото — едва след
                                // първия кадър и прехода от splash екрана (LoadingMapleLeaf), не при старта.
                                org.chyavorec.app.ui.components.LoadingMapleLeaf(Modifier.align(Alignment.Center).size(HomeLeafSize))
                            }
                        }
                        state.news.error != null -> ErrorView(state.news.error!!, onRetry = { vm.refresh() }, subject = stringResource(R.string.subject_news))
                    }
                }
                if (layout == HomeLayout.SPLIT) {
                    // Широк прозорец: дясната третина не стои празна — до въртележката са събитията и бързите действия.
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Box(Modifier.weight(HOME_SPLIT_HERO_WEIGHT)) { hero() }
                        Box(Modifier.weight(1f)) {
                            if (restReady) HomeSidePanel(state.upcoming, state.eventsPending, state.commonPlace, navigate)
                        }
                    }
                } else {
                    hero()
                }
            }
            if (!restReady) return@LazyColumn
            // В две колони събитията и бързите действия са до въртележката ([HomeSidePanel]).
            if (layout != HomeLayout.SPLIT) {
                item("actions") { QuickActionsGrid(rememberQuickActions(), navigate) }
                // Докато събитията се зареждат — заглавката и skeleton с височината на картите: щом
                // дойдат, заемат същото място, вместо да избутат надолу новите книги и „За теб“.
                if (state.upcoming.isNotEmpty() || state.eventsPending) {
                    item("events-h") { UpcomingHeader(navigate, Modifier.padding(top = 20.dp, bottom = 8.dp)) }
                    item("events") {
                        // При едър шрифт картата е по-широка и заглавието — до 3 реда (не „Ден на народните буди…“).
                        val scale = LocalDensity.current.fontScale.coerceIn(1f, 1.3f)
                        val cardWidth = 280.dp * scale
                        if (state.upcoming.isEmpty()) {
                            EventsSkeleton(cardWidth, EventSkeletonHeight * scale)
                        } else {
                            // Повторен id (стар кеш) хвърля „Key was already used“ — ключовете са уникални.
                            val upcoming = remember(state.upcoming) { state.upcoming.distinctBy { it.id } }
                            // Има ли снимка — всички карти в реда са еднакво високи (текстовите — със съдържанието по средата).
                            val rowHeight = if (upcoming.any { !it.imageUrl.isNullOrBlank() }) EventPhotoCardHeight * scale else Dp.Unspecified
                            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(upcoming, key = { it.id }) { e ->
                                    HomeEventCard(
                                        e, EventPlace.shown(e.place, state.commonPlace), onClick = { navigate(Routes.event(e.id)) },
                                        modifier = Modifier.width(cardWidth), minHeight = rowHeight,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            // Снимки от галерията — след новините и събитията, преди библиотеката. Докато се зареждат —
            // мястото им със същата подредба; без кеш и без мрежа — нищо.
            if (gallery != HomeGalleryState.Hidden) {
                item("gallery-h") {
                    SectionHeader(
                        stringResource(R.string.home_gallery_title), label = stringResource(R.string.gallery_title),
                        actionLabel = stringResource(R.string.home_gallery_all), onAction = { navigate(Routes.GALLERY) },
                        modifier = Modifier.animateItem().padding(top = 24.dp, bottom = 8.dp),
                    )
                }
                item("gallery") { HomeGalleryPhotos(gallery, navigate, Modifier.animateItem()) }
            }
            if (state.newBooks.isNotEmpty()) {
                item("new-h") {
                    SectionHeader(
                        stringResource(R.string.home_new_books), label = stringResource(R.string.label_library),
                        actionLabel = stringResource(R.string.action_catalog), onAction = { navigate(Routes.CATALOG) },
                        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
                    )
                    // Под „Библиотека · Нови книги“ — тих ред: „Читалище · Отворено до 16:30 · библиотеката до 12:00“; без работно време го няма.
                    org.chyavorec.app.ui.components.CentreOpenNowBadge(
                        centreHours, libraryHours, Modifier.padding(start = ScreenGutter, end = ScreenGutter, bottom = 8.dp),
                    )
                }
                item("new") { BookRow(state.newBooks) { navigate(Routes.book(it.inv)) } }
            }
            // „За теб“: по историята на влезлия читател, иначе „Най-четени и нови“. Изчислява се
            // във ViewModel-а след първия кадър — затова се появява плавно (animateItem).
            val byHistory = state.forYouPersonal && personalOpen
            val forYou = if (state.forYouPersonal && !personalOpen) state.forEveryone else state.forYou
            if (forYou.isNotEmpty()) {
                item("for-you-h") {
                    // Препоръките — с червейчето книгояд вдясно (върху реда, не под него).
                    org.chyavorec.app.ui.components.BookwormSectionHeader(
                        stringResource(R.string.home_for_you),
                        label = stringResource(if (byHistory) R.string.home_for_you_personal else R.string.home_for_you_popular),
                        modifier = Modifier.animateItem().padding(top = 24.dp, bottom = 8.dp),
                    )
                }
                // Подбрано по историята на читателя — без корици от Open Library (PersonalCovers).
                item("for-you") { PersonalCovers { BookRow(forYou, Modifier.animateItem()) { navigate(Routes.book(it.inv, personal = true)) } } }
            }
            state.shelves.distinctBy { it.first }.forEach { (name, books) ->
                item("shelf-$name") {
                    // Името на витрината е от каталога („най търсени“) — на български с тирето („Най-търсени“),
                    // на английски се превеждат познатите.
                    val title = rememberDataLabels().shelf(name)
                    val shelfTitle = title.replaceFirstChar { it.uppercase() }
                    val headerModifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
                    // „Книга на седмицата“, „Препоръчани“…: препоръка на библиотеката — с червейчето книгояд.
                    if (ShelfNames.isRecommendation(name)) {
                        org.chyavorec.app.ui.components.BookwormSectionHeader(shelfTitle, headerModifier, label = stringResource(R.string.label_shelf))
                    } else {
                        SectionHeader(shelfTitle, label = stringResource(R.string.label_shelf), modifier = headerModifier)
                    }
                    // „Най-търсени“ — класация с големи цифри (подредбата е на библиотекаря); другите — ред корици.
                    if (ShelfNames.isRanking(name)) RankedShelf(books) { navigate(Routes.book(it.inv)) }
                    else BookRow(books) { navigate(Routes.book(it.inv)) }
                }
            }
            val more = state.news.data?.drop(5)?.distinctBy { it.id }?.take(4).orEmpty()
            if (more.isNotEmpty()) {
                item("news-h") {
                    SectionHeader(
                        stringResource(R.string.home_latest_news), label = stringResource(R.string.label_news),
                        actionLabel = stringResource(R.string.action_all), onAction = { navigate(Routes.NEWS) },
                        actionDescription = stringResource(R.string.all_news_cd),
                        modifier = Modifier.padding(top = 24.dp, bottom = 4.dp),
                    )
                }
                itemsIndexed(more, key = { _, a -> "n-" + a.id }) { i, a ->
                    NewsRow(a, onClick = { navigate(Routes.article(a.id)) }, modifier = Modifier.animateEntrance(i))
                }
            }
            // Само числата — новини/рафтове не прекомпозират реда с броячите. Броят в каталога
            // е само тук (без повтарящ го ред отдолу).
            item("stats") { StatsRow(state.yearsSinceFounding, state.catalogCount, state.eventsThisMonth, onYears = { navigate(Routes.TIMELINE) }) }
        }
        // Началото няма горна лента: превъртяното съдържание минава под прозрачната лента на
        // състоянието — щом е превъртяно, под часовника и иконите се появява фон, за да се четат.
        val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0 } }
        // Плътен (1f): през полупрозрачния фон съдържанието се виждаше под часовника.
        val scrim by animateFloatAsState(if (scrolled) 1f else 0f, label = "status-scrim")
        Box(
            Modifier.align(Alignment.TopCenter).fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .graphicsLayer { alpha = scrim }
                .background(MaterialTheme.colorScheme.surface),
        )
    }
}

@Composable
private fun HomeHeader(
    onMessages: () -> Unit,
    ornament: OccasionOrnament = OccasionOrnament.NONE,
    quiet: Boolean = false,
    titleModifier: Modifier = Modifier,
    festive: FestiveDay? = null,
    today: LocalDate? = null,
    season: YearSeason? = null,
) {
    val center = LocalAppContainer.current.messages
    // Самото опресняване на съобщенията е веднъж на процес (MessagesOnLaunch в корена), не тук:
    // заглавката се показва наново при всяко връщане към „Начало“ и превъртане нагоре.
    val unread by center.unreadCount.collectAsStateWithLifecycle(initialValue = 0)
    // Значката „подскача“ при поява или нов брой непрочетени (без анимация при намалено движение).
    val reduced = rememberReducedMotion()
    val badgeScale = remember { Animatable(1f) }
    var lastUnread by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(unread) {
        val grew = unread > lastUnread
        lastUnread = unread
        if (grew && !reduced) {
            badgeScale.snapTo(0.3f)
            badgeScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        } else {
            badgeScale.snapTo(1f)
        }
    }
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(start = ScreenGutter, end = 8.dp, top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Целта на логото от splash екрана при стартиране (ui/splash/SplashHandoff).
        Emblem(50.dp, org.chyavorec.app.ui.splash.splashLogoTarget())
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }.then(titleModifier)) {
            // Пълното име трябва да се чете: до два реда, малко по-дребен шрифт.
            Text(
                stringResource(R.string.org_short),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 23.sp, lineBreak = LineBreak.Heading),
                maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            Text(stringResource(R.string.org_place), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        // В самия празник (1.01, 1.03, 3.03, Великден, 6.05, 24.05, 24.06, 1.11, 6.12, 25.12) — малката анимация
        // вместо неподвижния орнамент; в обикновен ден — сезонната сцена (кокичета, слънчогледи, листа, снежинки).
        if (festive != null && today != null && !quiet) FestiveOrnament(festive, today, ornament, Modifier.padding(end = 6.dp))
        else if (ornament != OccasionOrnament.NONE) HolidayOrnament(ornament, Modifier.padding(end = 6.dp), quiet = quiet)
        else if (season != null && today != null) SeasonScene(season, today, Modifier.padding(end = 6.dp))
        // Съобщенията от читалището — същата икона (високоговорител) като в „Още › Съобщения“;
        // звънчето в приложението е само за настройките на известията.
        val label = if (unread > 0) pluralStringResource(R.plurals.messages_unread, unread, unread) else stringResource(R.string.messages_title)
        AppIconButton(label, onClick = onMessages, modifier = Modifier.size(48.dp)) {
            BadgedBox(
                badge = {
                    if (unread > 0) {
                        CountBadge(Modifier.graphicsLayer { scaleX = badgeScale.value; scaleY = badgeScale.value }) {
                            Text(if (unread > 9) "9+" else unread.toString())
                        }
                    }
                },
            ) {
                Icon(Icons.Outlined.Campaign, contentDescription = label)
            }
        }
    }
}

/** Височината на везаната лента под заглавката и бодовете между два възела на мрежата. */
private val HomeBandHeight = 26.dp
private const val HOME_BAND_PERIOD = 10

/** Смяната на страницата във въртележката (сама и от действията на четеца на екрана). */
private const val CAROUSEL_PAGE_MS = AppMotion.LongMs + AppMotion.ShortMs

/**
 * Плочката на лентата, нарисувана предварително във фонова нишка (ChitalishteApp.warmUp) —
 * първият кадър на „Начало“ я взема от кеша, а не я рисува на главната нишка. Височината в px е
 * като при оразмеряването (dp × плътност, закръглено).
 */
internal fun prewarmHomeBand(density: Float, dark: Boolean) {
    val heightPx = Math.round(HomeBandHeight.value * density)
    org.chyavorec.app.ui.components.ShevitsaStill.prewarmRibbon(heightPx, HOME_BAND_PERIOD, ShevitsaPalettes.ribbon(dark))
}

/**
 * Въртяща се лента с последните новини — Material 3 „hero“ въртележка: голямата карта в
 * средата, съседните „надничат“ отстрани (маскирани). Автоматично превъртане на 6 s и
 * индикатор на страниците. Само превъртане спира след ~30 s ([MotionBudget.carouselAdvances]) и
 * щом човек я докосне или стигне до нея с клавиатурата, изчаква, докато приложението не е на
 * преден план, и изобщо не тръгва при намалено движение и с екранен четец (TalkBack).
 *
 * За екранния четец е само голямата карта (страничните са маскирани, а текстът им — прозрачен,
 * т.е. безименни бутони върху голямата); към съседните — с действията „Следваща“/„Предишна“.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HeroCarousel(
    items: List<NewsArticle>,
    anchor: HeroAnchor,
    /** Таблет: снимката (плакатът с надписите му) е цяла — върху размит фон от самата нея ([HeroPoster]). */
    poster: Boolean = false,
    /** Две колони: картата е с тази височина — снимката отгоре, надписът под нея. */
    fixedHeight: Dp? = null,
    onOpen: (NewsArticle) -> Unit,
) {
    val carousel = rememberCarouselState { items.size }
    val reduced = rememberReducedMotion()
    // Пръст върху лентата или фокус от клавиатурата: човекът я е поел — повече не се сменя сама (WCAG 2.2.2).
    var taken by rememberSaveable { mutableStateOf(false) }
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    // Колко пъти е превъртяла сама — пази се и при връщане към „Начало“.
    var advances by rememberSaveable { mutableIntStateOf(0) }
    val auto = MotionBudget.carouselAutoAdvance(
        reduced = reduced, taken = taken,
        resumed = lifecycleState.isAtLeast(Lifecycle.State.RESUMED),
        advancesDone = advances, itemCount = items.size,
        screenReader = rememberIsTouchExplorationEnabled(),
    )
    // Всяка пауза (фон) започва интервала отначало.
    LaunchedEffect(auto, advances, items.size) {
        if (!auto) return@LaunchedEffect
        delay(MotionBudget.CAROUSEL_INTERVAL_MS)
        carousel.animateScrollToItem((carousel.currentItem + 1) % items.size, animationSpec = tween(CAROUSEL_PAGE_MS))
        advances++
    }
    val windowH = windowHeight()
    val carouselLabel = stringResource(R.string.home_carousel)
    val current = carousel.currentItem
    val scope = rememberCoroutineScope()
    val nextLabel = stringResource(R.string.home_carousel_next)
    val prevLabel = stringResource(R.string.home_carousel_prev)
    val pageSpec: AnimationSpec<Float> = if (reduced) snap() else tween(CAROUSEL_PAGE_MS)
    val pageActions = { page: Int ->
        listOfNotNull(
            CustomAccessibilityAction(nextLabel) { scope.launch { carousel.animateScrollToItem(page + 1, pageSpec) }; true }
                .takeIf { page < items.lastIndex },
            CustomAccessibilityAction(prevLabel) { scope.launch { carousel.animateScrollToItem(page - 1, pageSpec) }; true }
                .takeIf { page > 0 },
        )
    }
    // При едър шрифт („Много голям“) заглавието е до 3 реда — картата расте, вместо да го реже.
    val titleLines = if (LocalDensity.current.fontScale >= 1.3f) 3 else 2
    val season = rememberSeason()
    val shape = MaterialTheme.shapes.large
    // Дълбочина като през прозорец: снимката е малко по-едра и се движи по-бавно от картата, а златната
    // рамка стои ([HeroParallax]); при намалено движение — без слой и без наблюдател.
    val parallax = !reduced
    // Ъглите на рамката се изрисуват веднъж за процеса (после — веднага цели).
    val frameReveal = remember { Animatable(if (reduced || HeroFrameReveal.played) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (frameReveal.value < 1f) {
            HeroFrameReveal.played = true
            delay(AppMotion.MediumMs.toLong())
            frameReveal.animateTo(1f, tween(AppMotion.StitchMs))
        }
    }
    Column {
        // Пропорция 1.6:1 по ширината на лентата (без полетата), не по по-тясната голяма карта —
        // височината е като досега; при едър шрифт картата расте, вместо заглавието да се отреже
        // ([heroMinHeight]: хоризонтално — по-ниска).
        BoxWithConstraints {
        val minHeight = fixedHeight ?: heroMinHeight(maxWidth - 32.dp, windowH)
        HorizontalCenteredHeroCarousel(
            state = carousel,
            contentPadding = PaddingValues(horizontal = 16.dp),
            itemSpacing = 8.dp,
            modifier = Modifier.padding(top = 12.dp).heroContainer(anchor, parallax)
                .semantics { contentDescription = carouselLabel; customActions = pageActions(current) }
                .onFocusChanged { if (it.hasFocus) taken = true }
                .pointerInput(Unit) {
                    // Само наблюдава (Initial, без consume) — докосването и плъзгането стигат до картите.
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        taken = true
                    }
                },
        ) { page ->
            val a = items[page]
            val shift = remember(page) { HeroShift() }
            val info = carouselItemDrawInfo
            // Текстът и украсата избледняват, докато картата се смалява встрани (маската я
            // реже) — четат се само в graphicsLayer, без прекомпозиция при плъзгане.
            val focal = {
                val range = info.maxSize - info.minSize
                if (range <= 0f) 1f else ((info.size - info.minSize) / range * 2f - 1f).coerceIn(0f, 1f)
            }
            // Картата се разполага с ширината на голямата (и маскирана, когато е встрани).
            BoxWithConstraints {
            // Ширината за снимката — същият адрес (ширина) като в статията: една заявка и един запис в кеша.
            val imageWidth = maxWidth.coerceAtMost(720.dp)
            // Снимката 16:9 и надписът под нея — или един до друг, ако двете не се събират в
            // ~половин прозорец (хоризонтално, таблет легнал): тогава картата е с височината отпреди.
            val sideBySide = fixedHeight == null && heroSideBySide(maxWidth, windowH, LocalDensity.current.fontScale)
            // Хоризонтално: снимката 16:9 по височината на картата, но не по-широка от 60 % от нея.
            val sidePhotoWidth = minOf(minHeight * 16f / 9f, maxWidth * 0.6f)
            Surface(
                onClick = { onOpen(a) },
                shape = shape,
                // Мастило; в тъмна тема — малко по-светло, за да не се слее с фона (и плоскостта с него).
                color = org.chyavorec.app.ui.theme.paletteHeroInk(org.chyavorec.app.ui.theme.LocalThemeStyle.current.palette, LocalExtendedColors.current.isDark),
                modifier = Modifier.fillMaxWidth().then(if (sideBySide || fixedHeight != null) Modifier.height(minHeight) else Modifier).maskClip(shape)
                    .heroTrack(anchor, shift, parallax)
                    .darkTopHighlight(shape)
                    .semantics { if (page == current) customActions = pageActions(page) else hideFromAccessibility() },
            ) {
                // Без снимка (или при грешка) — фирмен фон с воден знак.
                var imageFailed by remember(a.imageUrl) { mutableStateOf(false) }
                val branded = a.imageUrl.isNullOrBlank() || imageFailed
                // Снимката (плакатът) е цяла и чиста — заглавието не се пише върху нейния текст, а е
                // на плътна мастилена плоскост под нея ([HeroCaption]).
                val photo = @Composable { m: Modifier ->
                    Box(m.clipToBounds()) {
                        if (branded) {
                            BrandedImageFallback(Modifier.fillMaxSize())
                        } else if (poster) {
                            HeroPoster(a.imageUrl, imageWidth, shift, parallax, onFailure = { imageFailed = true })
                        } else {
                            SiteImage(
                                url = a.imageUrl,
                                width = imageWidth,
                                contentDescription = null,
                                containerColor = Brand.InkSoft,
                                onFailure = { imageFailed = true },
                                thumbnail = true,
                                // Без shared element: същият ключ има и списъкът „Новини“, а при смяна на
                                // таб двата източника биха се засекли.
                                modifier = Modifier.fillMaxSize().heroPhotoLayer(shift, parallax),
                            )
                        }
                    }
                }
                val caption = @Composable { m: Modifier ->
                    HeroCaption(a, titleLines, harvest = season == Season.HARVEST, visible = focal, modifier = m)
                }
                Box {
                    if (sideBySide) {
                        Row(Modifier.fillMaxSize()) {
                            photo(Modifier.fillMaxHeight().width(sidePhotoWidth))
                            caption(Modifier.weight(1f).fillMaxHeight())
                        }
                    } else if (fixedHeight != null) {
                        // Две колони: снимката заема каквото остане над надписа.
                        Column(Modifier.fillMaxSize()) {
                            photo(Modifier.fillMaxWidth().weight(1f))
                            caption(Modifier.fillMaxWidth())
                        }
                    } else {
                        Column {
                            photo(Modifier.fillMaxWidth().aspectRatio(16f / 9f))
                            caption(Modifier.fillMaxWidth())
                        }
                    }
                    // Златна шевица по ъглите (рамката стои, снимката се движи зад нея); страничните
                    // карти са притъмнени (45 % мастило) — голямата е в светлина. И двете — само при рисуване.
                    Box(
                        Modifier.matchParentSize().drawBehind {
                            val dim = HERO_SIDE_DIM * (1f - focal())
                            if (dim > 0f) drawRect(Brand.Ink, alpha = dim)
                        },
                    ) {
                        Box(Modifier.matchParentSize().graphicsLayer { alpha = focal() }) {
                            OrnamentFrame(Modifier.matchParentSize(), progress = { frameReveal.value })
                        }
                    }
                }
            }
            }
        }
        }
        PagerDots(items.size, carousel.currentItem, Modifier.padding(top = 8.dp))
    }
}

/**
 * Най-малката височина на картата във въртележката: 1.6:1 по ширината (до 720 dp), но не
 * повече от ~половината прозорец — хоризонтално или в нисък прозорец снимката не заема
 * целия екран и под нея се виждат бързите действия.
 */
internal fun heroMinHeight(width: Dp, windowHeight: Dp): Dp =
    minOf(width.coerceAtMost(720.dp) / 1.6f, windowHeight * HERO_MAX_WINDOW_FRACTION)

private const val HERO_MAX_WINDOW_FRACTION = 0.48f

/** Горният отстъп на текста в картата през жътвата: 10 dp до житото + 22 dp негова височина + въздух. */
private val HeroWheatReserve = 38.dp

/** Колко мастило покрива страничните карти на въртележката (голямата е без). */
private const val HERO_SIDE_DIM = 0.45f

/** Приблизителната височина на надписа под снимката (категория и дата, две реда заглавие, полета) при шрифт 1. */
private val HeroCaptionHeight = 120.dp

/**
 * Дали снимката и надписът в картата на въртележката стоят един до друг: когато снимка 16:9 с
 * ширина [cardWidth] и надписът под нея биха заели повече от ~половин прозорец ([windowHeight]).
 */
internal fun heroSideBySide(cardWidth: Dp, windowHeight: Dp, fontScale: Float = 1f): Boolean =
    cardWidth * 9f / 16f + HeroCaptionHeight * fontScale.coerceAtLeast(1f) > windowHeight * HERO_MAX_WINDOW_FRACTION

/** Делът на голямата карта от ширината на лентата (останалото — надничащите встрани). */
private const val HERO_LARGE_SHARE = 0.82f

/** Височината на мястото на въртележката, докато новините се зареждат — колкото ще е картата. */
internal fun heroSkeletonHeight(width: Dp, windowHeight: Dp, fontScale: Float = 1f): Dp {
    val card = width * HERO_LARGE_SHARE
    return if (heroSideBySide(card, windowHeight, fontScale)) heroMinHeight(width, windowHeight)
    else card * 9f / 16f + HeroCaptionHeight * fontScale.coerceAtLeast(1f)
}

/** Как е подредено „Начало“ според прозореца ([homeLayout]). */
internal enum class HomeLayout {
    /** Телефон (и хоризонтално) — както досега: снимката във въртележката е изрязана по картата. */
    PHONE,

    /** Таблет (по-късата страна ≥ 600 dp): една колона, но плакатите във въртележката са цели. */
    TABLET,

    /** Широк прозорец (като списък и детайл, [isTwoPaneWindow]): въртележката и до нея събитията и бързите действия. */
    SPLIT,
}

/**
 * Подредбата за прозорец [width] × [height]: две колони — от същия праг като панелите „списък и
 * детайл“ (≥ 840 × 480 dp); таблет — по-късата страна поне 600 dp (телефонът хоризонтално остава телефон).
 */
internal fun homeLayout(width: Dp, height: Dp): HomeLayout = when {
    width >= 840.dp && height >= 480.dp -> HomeLayout.SPLIT
    minOf(width, height) >= 600.dp -> HomeLayout.TABLET
    else -> HomeLayout.PHONE
}

/** Най-широкото съдържание в две колони (таблет хоризонтално: 1280 dp без страничната лента). */
private val HomeSplitMaxWidth = 1240.dp

/** Делът на въртележката от реда в две колони (колоната до нея — 1). */
private const val HOME_SPLIT_HERO_WEIGHT = 1.65f

/** Колко събития има в колоната до въртележката. */
private const val HOME_SIDE_EVENTS = 3

/**
 * Височината на картата във въртележката в две колони: ~половин прозорец (снимката и надписът
 * под нея), за да се виждат над нея търсенето и празникът, а под нея — началото на новите книги.
 */
internal fun heroSplitHeight(windowHeight: Dp): Dp = (windowHeight * 0.56f).coerceIn(300.dp, 560.dp)

/**
 * Снимката на новината на таблет: цялата (ContentScale.Fit) — плакатите са с едри надписи („СЪБОР
 * 2026 / 30 АВГУСТ“), които изрязването по картата реже. Празното около нея е от същата снимка,
 * изрязана, размита (Android 12+; по-рано — само притъмнена) и под мастилен воал. Дълбочината
 * ([heroPhotoLayer]) е само на фона — самият плакат не се мащабира и не се реже. Една заявка:
 * двата изгледа са с един адрес и ширина (кешът в паметта е по адреса).
 */
@Composable
private fun HeroPoster(url: String?, width: Dp, shift: HeroShift, parallax: Boolean, onFailure: () -> Unit) {
    val blur = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    Box(Modifier.fillMaxSize()) {
        SiteImage(
            url = url, width = width, contentDescription = null, containerColor = Brand.InkSoft, thumbnail = true,
            modifier = Modifier.fillMaxSize().heroPhotoLayer(shift, parallax)
                .then(if (blur) Modifier.blur(HeroPosterBlur, androidx.compose.ui.draw.BlurredEdgeTreatment.Rectangle) else Modifier)
                .drawWithContent {
                    drawContent()
                    drawRect(Brand.Ink, alpha = if (blur) 0.42f else 0.62f)
                },
        )
        SiteImage(
            url = url, width = width, contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            containerColor = Color.Transparent, onFailure = { onFailure() }, thumbnail = true,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

private val HeroPosterBlur = 28.dp

/** „Календар · Предстоящи събития · Всички“ — над събитията на „Начало“ (в реда или в колоната до въртележката). */
@Composable
private fun UpcomingHeader(navigate: (String) -> Unit, modifier: Modifier = Modifier) {
    SectionHeader(
        stringResource(R.string.home_upcoming), label = stringResource(R.string.label_calendar),
        actionLabel = stringResource(R.string.action_all), onAction = { navigate(Routes.EVENTS) },
        actionDescription = stringResource(R.string.all_events_cd),
        modifier = modifier,
    )
}

/**
 * Колоната до въртележката в две колони: предстоящите събития (до [HOME_SIDE_EVENTS], докато се
 * зареждат — място с височината им) и бързите действия под тях — на телефона те са под въртележката.
 */
@Composable
private fun HomeSidePanel(upcoming: List<org.chyavorec.domain.model.Event>, pending: Boolean, commonPlace: String?, navigate: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        if (upcoming.isNotEmpty() || pending) {
            UpcomingHeader(navigate, Modifier.padding(top = 8.dp, bottom = 8.dp))
            val shown = remember(upcoming) { upcoming.distinctBy { it.id }.take(HOME_SIDE_EVENTS) }
            Column(Modifier.padding(horizontal = ScreenGutter), verticalArrangement = Arrangement.spacedBy(AppSpacing.Medium)) {
                if (shown.isEmpty()) {
                    val desc = stringResource(R.string.loading)
                    repeat(2) {
                        Box(
                            Modifier.fillMaxWidth().height(EventSkeletonHeight * 0.8f).clip(MaterialTheme.shapes.medium).shimmer()
                                .semantics { contentDescription = desc },
                        )
                    }
                } else {
                    val photoHeight = if (shown.any { !it.imageUrl.isNullOrBlank() }) EventPhotoCardHeight * LocalDensity.current.fontScale.coerceIn(1f, 1.3f) else Dp.Unspecified
                    shown.forEach { e ->
                        key(e.id) {
                            // В колоната — само картите със снимка са по-високи (текстовите не се разтягат).
                            HomeEventCard(
                                e, EventPlace.shown(e.place, commonPlace), onClick = { navigate(Routes.event(e.id)) }, modifier = Modifier.fillMaxWidth(),
                                minHeight = if (e.imageUrl.isNullOrBlank()) Dp.Unspecified else photoHeight, titleMaxLines = 2,
                            )
                        }
                    }
                }
            }
        }
        QuickActionsGrid(rememberQuickActions(), navigate)
    }
}

/**
 * Надписът на картата във въртележката — на плътна мастилена плоскост (под или до снимката, не
 * върху нея): категория и дата, после заглавието (винаги [titleLines] реда — картите са еднакво
 * високи). Избледнява, докато картата се смалява встрани ([visible], четено само при рисуване).
 * През жътвата житните класове са в горния ѝ край — над текста, не върху снимката.
 */
@Composable
private fun HeroCaption(a: NewsArticle, titleLines: Int, harvest: Boolean, visible: () -> Float, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    // Датата от най-пълната към най-кратката: „25 November 2026“, „25 Nov 2026“, „25 Nov“.
    val dates = remember(a.publishedAtMillis) {
        listOfNotNull(
            Formatters.millisDate(context, a.publishedAtMillis),
            Formatters.millisShortDate(context, a.publishedAtMillis),
            Formatters.millisDayMonth(context, a.publishedAtMillis),
        ).distinct()
    }
    val labels = rememberDataLabels()
    val category = (a.category?.let(labels::category) ?: stringResource(R.string.label_news)).uppercase()
    Box(modifier.graphicsLayer { alpha = visible() }) {
        if (harvest) WheatEdge(Modifier.align(Alignment.TopCenter).padding(top = 10.dp))
        Column(Modifier.padding(start = 18.dp, end = 18.dp, top = if (harvest) HeroWheatReserve else 14.dp, bottom = 18.dp)) {
            val dateStyle = MaterialTheme.typography.labelMedium
            val dateColor = Brand.Parchment.copy(alpha = 0.78f)
            HeroMetaRow(
                category = {
                    Text(category, style = MaterialTheme.typography.labelSmall, color = Brand.GoldLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                dates = dates.map { d -> @Composable { Text(" · $d", style = dateStyle, color = dateColor, maxLines = 1, overflow = TextOverflow.Ellipsis) } },
            )
            Spacer(Modifier.height(6.dp))
            // Най-едрото заглавие на екрана — над заглавките на разделите (sectionTitle).
            Text(
                a.title, style = MaterialTheme.typography.headlineMedium, color = Brand.Parchment,
                minLines = titleLines, maxLines = titleLines, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Редът „КАТЕГОРИЯ · дата“ в картата на въртележката. Категорията е с предимство (при едър шрифт
 * не става „БИБЛ…“); от [dates] (от най-пълната към най-кратката) се взема първата, която се
 * събира до нея, иначе най-кратката с многоточие. Категорията се реже само ако сама е по-широка от реда.
 */
@Composable
private fun HeroMetaRow(category: @Composable () -> Unit, dates: List<@Composable () -> Unit>) {
    Layout(contents = listOf(category) + dates) { all, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val c = all[0].first().measure(loose)
        val rest = if (loose.hasBoundedWidth) (loose.maxWidth - c.width).coerceAtLeast(0) else Constraints.Infinity
        val options = all.drop(1).mapNotNull { it.firstOrNull() }
        val chosen = options.firstOrNull { it.maxIntrinsicWidth(Constraints.Infinity) <= rest } ?: options.lastOrNull()
        val d = chosen?.measure(Constraints(maxWidth = rest))
        val h = maxOf(c.height, d?.height ?: 0)
        layout((c.width + (d?.width ?: 0)).coerceAtMost(loose.maxWidth), h) {
            c.placeRelative(0, (h - c.height) / 2)
            d?.placeRelative(c.width, (h - d.height) / 2)
        }
    }
}

/**
 * Православният празник за деня (имен ден) — един ред под търсенето (от /api/calendar на сайта);
 * само в ден без празничен поздрав ([HolidayGreeting]) — в празник над въртележката е тясно. Без [feast] (още се зарежда) —
 * само датата, с височината на два реда (колкото е обикновено празникът на телефон).
 */
@Composable
private fun FeastLine(feast: DailyFeast?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val today = LocalAppContainer.current.clock.today()
    val date = remember(today) { Formatters.date(context, today) }
    Row(
        modifier.fillMaxWidth().padding(horizontal = ScreenGutter, vertical = 6.dp).animateEntrance(0),
        verticalAlignment = Alignment.Top,
    ) {
        // Бродираното ромбче (като деня с проява в календара) — не искрица.
        StitchedRhombus(LocalExtendedColors.current.gold, Modifier.padding(top = 3.dp).size(14.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            if (feast != null) boldMarkdown("$date · ${feast.line}") else AnnotatedString(date),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            minLines = if (feast != null) 1 else 2, maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Приблизителната височина на картата на събитие ([EventCard]: заглавие и описание по два реда, раздел). */
private val EventSkeletonHeight = 124.dp

/** Яворовото листо над мястото на въртележката при първото зареждане (LoadingMapleLeaf). */
private val HomeLeafSize = 72.dp

/** Мястото на предстоящите събития, докато се зареждат — като реда с картите, без превъртане. */
@Composable
private fun EventsSkeleton(cardWidth: Dp, height: Dp) {
    val desc = stringResource(R.string.loading)
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false, modifier = Modifier.semantics { contentDescription = desc },
    ) {
        items(2) { Box(Modifier.width(cardWidth).height(height).clip(MaterialTheme.shapes.medium).shimmer()) }
    }
}

/** „Читалището в числа“ — анимирани броячи (като на сайта); нулите не се показват („0 събития“). */
@Composable
private fun StatsRow(yearsSinceFounding: Int, catalogCount: Int?, eventsThisMonth: Int?, onYears: () -> Unit = {}) {
    AppCard(Modifier.fillMaxWidth().padding(horizontal = ScreenGutter).padding(top = 24.dp, bottom = 8.dp)) {
        // Отброяване от 0 само при първото показване за деня; после — направо крайните стойности.
        // Докато настройката се чете (обикновено вече е прочетена), редът заема мястото си, но е невидим.
        val countUp = rememberCountUpToday()
        key(countUp) {
            CounterColumns(
                Modifier.fillMaxWidth().padding(vertical = 18.dp, horizontal = 8.dp).graphicsLayer { alpha = if (countUp == null) 0f else 1f },
            ) {
                val animate = countUp == true
                // „Години история“ отваря „Лентата на времето“.
                Box(
                    Modifier.heightIn(min = 48.dp).clip(MaterialTheme.shapes.small)
                        .clickable(onClickLabel = stringResource(R.string.timeline_open), role = Role.Button, onClick = onYears),
                    contentAlignment = Alignment.Center,
                ) { AnimatedCounter(yearsSinceFounding, stringResource(R.string.stat_years), animate = animate) }
                catalogCount?.takeIf { it > 0 }?.let { AnimatedCounter(it, pluralStringResource(R.plurals.stat_books, it), animate = animate) }
                // Събитията в следващите 30 дни (виж HomeViewModel.withEvents); без такива — без брояч.
                eventsThisMonth?.takeIf { it > 0 }?.let { AnimatedCounter(it, pluralStringResource(R.plurals.stat_events, it), animate = animate) }
            }
        }
    }
}

/**
 * Бързите действия за читателя или госта ([quickActionsFor]) — от локалното състояние, без мрежа;
 * `null`, докато входът и картата още се четат (и в процеса няма известна група).
 */
@Composable
private fun rememberQuickActions(): QuickActionsFor? {
    val c = LocalAppContainer.current
    val auth by c.authRepository.state.collectAsStateWithLifecycle()
    val selfCard by c.selfCardRepository.card.collectAsStateWithLifecycle()
    // Входът се възстановява от HomeViewModel / LoanSummaryViewModel; картата — тук.
    var cardLoaded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        runCatching { c.selfCardRepository.load() }
        cardLoaded = true
    }
    val known = quickActionsFor(auth, cardLoaded, selfCard != null)
    if (known != null) QuickActionsMemo.last = known
    return known ?: QuickActionsMemo.last
}

/**
 * Има ли вход като член на читалището (за „Членска карта“ в бързите действия). Хранилището (и
 * мрежовият му клиент) се създава извън главната нишка; без файл на сесията — без Keystore. До
 * отговора — последното известно в процеса (първия път: не).
 */
@Composable
private fun rememberMemberSignedIn(): Boolean {
    val c = LocalAppContainer.current
    val member by produceState(QuickActionsMemo.member, c) {
        val members = withContext(Dispatchers.IO) {
            runCatching { c.memberCardRepository.also { it.ensureLoaded() } }.logFailure("home.member").getOrNull()
        } ?: return@produceState
        members.session.collect { value = it != null }
    }
    QuickActionsMemo.member = member
    return member
}

@Composable
private fun QuickActionsGrid(target: QuickActionsFor?, navigate: (String) -> Unit) {
    val member = rememberMemberSignedIn()
    // При едър шрифт четирите в ред не се събират („Читателс/ка“ — пренасяне по букви) — 2 × 2.
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = ScreenGutter, vertical = 8.dp)) {
        val perRow = quickActionsPerRow(maxWidth, LocalDensity.current.fontScale)
        // Още неизвестно за кого — същата решетка невидима (запазва височината, без докосване и без TalkBack);
        // после — плочките с обичайната поява (key: новата група започва появата си отначало).
        key(target) {
            val hidden = target == null
            Column(if (hidden) Modifier.graphicsLayer { alpha = 0f }.clearAndSetSemantics { } else Modifier) {
                quickActions(target ?: QuickActionsFor.GUEST, member = member && target != null).chunked(perRow).forEachIndexed { r, row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEachIndexed { c, action -> QuickActionCell(action, r * perRow + c, navigate, enabled = !hidden) }
                    }
                }
            }
        }
    }
}

/**
 * Колко бързи действия в ред: 4, ако на всяко се падат поне [QuickActionMinWidth] (при
 * мащаб на шрифта 1) — „Читателска“ се събира на един ред; иначе 2.
 */
internal fun quickActionsPerRow(width: Dp, fontScale: Float): Int =
    if (width / 4 / fontScale.coerceAtLeast(1f) < QuickActionMinWidth) 2 else 4

private val QuickActionMinWidth = 80.dp

@Composable
private fun RowScope.QuickActionCell(action: QuickAction, i: Int, navigate: (String) -> Unit, enabled: Boolean = true) {
    Column(
        Modifier.weight(1f).then(if (enabled) Modifier.animateEntrance(i) else Modifier).clip(MaterialTheme.shapes.medium)
            .clickable(enabled = enabled) { navigate(action.route) }
            .semantics { role = Role.Button }
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FolkIconPlate(action.icon, action.motif)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(action.labelRes), style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

/**
 * Ред с корици: самите корици, без рамка на карта около тях и без запазено място за надпис —
 * генерираната корица носи заглавието и автора, а истинската (сканирана/Open Library) — своите;
 * екранният четец казва заглавието ([BookCover]). Натискането леко „смачква“ корицата.
 */
@Composable
fun BookRow(allBooks: List<CatalogBook>, modifier: Modifier = Modifier, onClick: (CatalogBook) -> Unit) {
    // Един инвентарен номер = една корица (повторен ключ срива списъка).
    val books = remember(allBooks) { allBooks.distinctBy { it.inv } }
    // Отгоре и отдолу — място за сянката на корицата (иначе редът я реже).
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = ScreenGutter, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(books, key = { it.inv }) { b -> PressableCover(b, onClick = { onClick(b) }) }
    }
}

/** Корица-бутон в [BookRow]: при натискане се смалява леко (както картите); при намалено движение — не. */
@Composable
private fun PressableCover(book: CatalogBook, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduced = rememberReducedMotion()
    val pressSpec: AnimationSpec<Float> = if (reduced) snap() else AppMotion.fastSpatial()
    val scale = animateFloatAsState(if (pressed && !reduced) 0.96f else 1f, pressSpec, label = "cover-press")
    Box(
        Modifier
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
    ) {
        BookCover(book, width = BookRowCoverWidth, modifier = Modifier.focusFrame(interaction, CoverShape).bookCoverShared(book.inv))
    }
}

/** Ширината на корицата в реда (досега 108 dp в рамка от 128 dp — сега малко по-едра, без рамката). */
private val BookRowCoverWidth = 116.dp
