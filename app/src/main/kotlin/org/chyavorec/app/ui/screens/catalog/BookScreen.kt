package org.chyavorec.app.ui.screens.catalog

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import org.chyavorec.app.ui.components.AppButton
import org.chyavorec.app.ui.components.AppOutlinedButton
import org.chyavorec.app.ui.components.AppSnackbarHost
import org.chyavorec.app.ui.components.ButtonIcon
import org.chyavorec.app.ui.components.ContentHeading
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.showAnimated
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.domain.model.BookStatus
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import org.chyavorec.app.ui.components.AppAlertDialog
import org.chyavorec.app.ui.components.bookCoverShared
import org.chyavorec.app.ui.components.goldSheen
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModel
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.BookCover
import org.chyavorec.app.ui.theme.CoverTintedTheme
import org.chyavorec.app.ui.components.CopyStatus
import org.chyavorec.app.ui.components.ErrorView
import org.chyavorec.app.ui.components.PersonalCovers
import org.chyavorec.app.ui.components.SkeletonList
import org.chyavorec.app.ui.components.SyncBanner
import org.chyavorec.app.ui.components.SyncStamp
import org.chyavorec.app.ui.components.errorMessage
import org.chyavorec.app.ui.components.rememberSuccessFeedback
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.components.LibraryContactSheet
import org.chyavorec.app.ui.navigation.DeepLinks
import org.chyavorec.app.ui.screens.home.BookRow
import org.chyavorec.app.util.Formatters
import org.chyavorec.app.util.Intents
import org.chyavorec.app.util.rememberDataLabels
import org.chyavorec.core.AppError
import org.chyavorec.core.Outcome
import org.chyavorec.app.ui.share.ShareImageRequest
import org.chyavorec.app.ui.share.ShareCards
import org.chyavorec.app.ui.share.ShareActionButton
import org.chyavorec.app.ui.share.ShareImageHost
import org.chyavorec.app.ui.share.rememberShareImageState
import org.chyavorec.app.ui.components.openLibraryCoverUrl
import org.chyavorec.app.ui.components.LocalOnlineCovers
import androidx.compose.ui.platform.LocalDensity

/** Ширината до колоната със заглавието: отстъпите (2 × 20), корицата (124) и празното между тях (18). */
private val BookHeaderBeside = 172.dp

/** Под толкова „широчини на шрифта“ колоната до корицата не побира дълга дума от заглавието. */
private const val BookTitleMinEms = 6f

/**
 * Детайли за книга. Цветовете на екрана следват истинската корица (ако е заредена) —
 * виж [CoverTintedTheme]; без корица остават цветовете на приложението.
 * [personal] — отворена от личен списък (история, заемания, „За теб“): корицата остава
 * генерираната ([PersonalCovers]), иначе голямата корица по ISBN би издала избора на читателя;
 * същото важи и за книгите на автора, отворени оттук.
 * Отпред — наличността, отделът и лентата с фактите (година · сигнатура · раздел · език), едно
 * главно действие ([bookActionPlan]) и под него свързаните второстепенни; таблицата е свита.
 */
@Composable
fun BookScreen(inv: Long, onBack: () -> Unit, navigate: (String) -> Unit, personal: Boolean = false) {
    if (personal) {
        PersonalCovers { CoverTintedTheme(inv) { BookScreenContent(inv, onBack, navigate, personal = true) } }
    } else {
        CoverTintedTheme(inv) { BookScreenContent(inv, onBack, navigate, personal = false) }
    }
}

@Composable
private fun BookScreenContent(inv: Long, onBack: () -> Unit, navigate: (String) -> Unit, personal: Boolean) {
    val container = LocalAppContainer.current
    val vm = appViewModel(key = "book-$inv") { BookViewModel(inv, it) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    val hold by vm.holdResult.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val b = ui.book
    // Пряк път „последната книга“ — само от публичния каталог и търсенето, не от личен списък.
    if (!personal) org.chyavorec.app.ui.navigation.PublicBookShortcutEffect(b)
    var askLibrary by rememberSaveable { mutableStateOf(false) }
    // „Искам да прочета“ / „Кажи ми“ — потвърждение и „Отмени“.
    val snackbar = remember { androidx.compose.material3.SnackbarHostState() }

    // Споделянето като картинка — на нивото на екрана (бутонът в лентата може да изчезне, докато се рисува).
    val share = rememberShareImageState()
    ShareImageHost(share)
    Scaffold(snackbarHost = { AppSnackbarHost(snackbar) }, topBar = {
        BackTopBar("", onBack, paneLabel = b?.title.orEmpty(), actions = {
            if (b != null) {
                // Връзката води до самата книга — в сайта или (App Link) в приложението.
                val bookUrl = DeepLinks.bookUrl(container.config.siteBaseUrl, b.inv)
                val text = listOf(b.title, b.author, resources.getString(R.string.share_book_footer, bookUrl)).filter { it.isNotBlank() }.joinToString("\n")
                // Истинската корица — само ако корици от интернет са позволени (не от личен списък).
                val onlineCovers = LocalOnlineCovers.current
                ShareActionButton(
                    onShareLink = { Intents.share(context, b.title, text) },
                    image = {
                        val cover = if (onlineCovers) b.coverUrl.ifBlank { null } ?: openLibraryCoverUrl(b.isbn, large = true) else null
                        ShareImageRequest(ShareCards.book(b, bookUrl, cover), b.title, text)
                    },
                    state = share,
                )
                // Закачен пряк път към книгата — не от личен списък (заглавието би издало избора).
                if (!personal) org.chyavorec.app.ui.components.PinShortcutMenu({ org.chyavorec.app.ui.navigation.PinnedShortcuts.book(context, b) }, snackbar)
            }
        })
    }) { padding ->
        if (b == null) {
            val error = ui.error
            when {
                // „Няма я“ — само когато каталогът е прочетен (и опреснен) и книгата наистина
                // липсва в него; „Опитай отново“ опреснява каталога пак.
                ui.loaded -> ErrorView(AppError.NotFound, onRetry = { vm.retry() }, modifier = Modifier.padding(padding))
                // Каталогът не е наличен (без връзка, още незареден) — с „Опитай отново“;
                // при връщане на връзката се опитва сам (RefreshOnReconnect).
                error != null -> ErrorView(error, onRetry = { vm.retry() }, modifier = Modifier.padding(padding), subject = stringResource(R.string.subject_catalog))
                else -> SkeletonList(rows = 1, modifier = Modifier.padding(padding))
            }
            return@Scaffold
        }
        // Заявка — според живата наличност, ако я има (каталогът може да е от вчера).
        val onShelf = ui.liveStatus?.let { it == org.chyavorec.domain.model.BookStatus.AVAILABLE } ?: b.available
        // Другите екземпляри на рафта (по каталога) — само когато този не е.
        val othersOnShelf = if (onShelf) 0 else ui.copies.count { it.available }
        val plan = bookActionPlan(ui.canHold, held = ui.heldAt != null, onShelf = onShelf, othersOnShelf = othersOnShelf)
        BoxWithConstraints(Modifier.padding(padding).consumeWindowInsets(padding)) {
            // Едър шрифт (от 1.5×) на телефон: до корицата заглавието би се късало насред дума
            // („детством / о“) — тогава е под корицата, на цялата ширина.
            val titleStyle = MaterialTheme.typography.headlineMedium
            val density = LocalDensity.current
            val titleBelow = density.fontScale >= 1.5f &&
                maxWidth - BookHeaderBeside < with(density) { titleStyle.fontSize.toDp() } * BookTitleMinEms
            val labels = rememberDataLabels()
            // imePadding: докато се пише бележка в дневника, полето се довежда над клавиатурата.
            Column(Modifier.imePadding().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
                // Лентата — само при неуспешно опресняване: кешът от диска сам по себе си не е „без интернет“.
                SyncBanner(ui.fromCache && ui.refreshError != null, ui.syncedAt, ui.refreshError)
                val header: @Composable (Modifier) -> Unit = { m ->
                    Column(m) {
                        // Заглавието „хваща светлина“ веднъж, щом корицата се разгърне на мястото си (goldSheen).
                        Text(b.title, style = titleStyle, modifier = Modifier.semantics { heading() }.goldSheen(b.inv))
                        if (b.subtitle.isNotBlank()) Text(b.subtitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (b.author.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            AuthorLink(b.author, style = MaterialTheme.typography.titleMedium) { CatalogSearchRequests.byAuthor(it, navigate) }
                        }
                        Spacer(Modifier.height(12.dp))
                        // Този екземпляр не е на рафта, но други от заглавието са — това е важното, не „няма я“.
                        CopyStatus(ui.liveStatus ?: b.status, othersOnShelf)
                        // Живата наличност (от библиотечния сървър) е „в момента“; иначе — към датата на каталога.
                        Text(
                            if (ui.liveStatus != null) stringResource(R.string.book_status_now)
                            else stringResource(R.string.book_status_as_of, Formatters.shortDate(LocalContext.current, ui.generatedOn) ?: "—"),
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                        // Къде е: отделът на библиотеката (сигнатурата — в лентата отдолу).
                        if (b.department.isNotBlank()) {
                            Text(
                                stringResource(R.string.book_department) + ": " + labels.department(b.department),
                                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        // До наличността — дали библиотеката е отворена сега (нейното работно време, не на читалището).
                        org.chyavorec.app.ui.components.OpenNowBadge(
                            org.chyavorec.app.ui.components.rememberLibraryHours(), Modifier.padding(top = 4.dp),
                        )
                    }
                }
                // Заглавката — върху лек преход от тона на корицата към фона (CoverTintedTheme).
                val hero = Modifier.background(
                    Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.background)),
                )
                // Отворена от уиджета „Книга на деня“ — надписът и малката книга над заглавката.
                BookOfTheDayLabel(
                    b.inv,
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(start = ScreenGutter, end = ScreenGutter, top = 8.dp),
                )
                if (titleBelow) {
                    Column(hero.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 12.dp, bottom = 16.dp)) {
                        BookCover(b, width = 124.dp, modifier = Modifier.bookCoverShared(b.inv), decorative = true)
                        Spacer(Modifier.height(16.dp))
                        header(Modifier.fillMaxWidth())
                    }
                } else {
                    Row(hero.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 12.dp, bottom = 16.dp), verticalAlignment = Alignment.Top) {
                        // Заглавието и наличността са текст до корицата — четат се оттам.
                        BookCover(b, width = 124.dp, modifier = Modifier.bookCoverShared(b.inv), decorative = true)
                        Spacer(Modifier.width(AppSpacing.Large))
                        header(Modifier.weight(1f))
                    }
                }
                // Година · сигнатура · раздел · език — с един поглед, без таблицата.
                BookFactStrip(b, Modifier.padding(horizontal = ScreenGutter))
                // Едно главно действие според състоянието; второстепенните — под него, свързани.
                val primaryModifier = Modifier.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 16.dp)
                when (plan.primary) {
                    // Вече заявена от този телефон — не втори път; обяснение какво следва.
                    BookPrimaryAction.HELD -> {
                        // Току-що заявена (от този екран) — лентичката пада и се завързва; иначе — завързаната панделка.
                        val fresh = rememberSaveable(b.inv) { ui.heldAt?.let { holdIsFresh(it, container.clock.now()) } ?: false }
                        HeldNotice(ui.heldAt?.let { Formatters.millisDate(context, it.toEpochMilli()) } ?: "—", primaryModifier, play = fresh)
                    }
                    BookPrimaryAction.HOLD -> AppButton(onClick = { vm.placeHold() }, modifier = primaryModifier, enabled = !ui.holding, prominent = true) {
                        ButtonIcon(Icons.Outlined.BookmarkAdd); Text(stringResource(R.string.book_hold))
                    }
                    BookPrimaryAction.WANT_TO_READ -> BookWantToReadButton(b, snackbar, primaryModifier)
                }
                val secondary = Modifier.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 8.dp)
                // Главното е заявката — „Искам да прочета“ остава под нея.
                if (plan.wantSecondary) BookWantToReadButton(b, snackbar, secondary, prominent = false)
                // Не е на рафта — не задънена улица: обаждане или имейл до библиотеката и известие,
                // когато е на рафта (мостът няма заявки за наличност — известието идва от каталога).
                if (plan.askAndNotify) {
                    ConnectedActions(listOf(stringResource(R.string.book_ask_short), stringResource(R.string.book_notify_short)), secondary) { i, slot, m ->
                        if (i == 0) BookAskButton({ vm.loadContacts(); askLibrary = true }, m, slot)
                        else BookNotifyButton(b, snackbar, m, slot = slot)
                    }
                } else if (plan.notifyWhileOn) {
                    // Друг екземпляр е на рафта, но включеното известие за този да може да се изключи и оттук.
                    BookNotifyButton(b, snackbar, secondary, onlyWhileOn = true)
                }
                // „Читателски дневник“ — само за книга, която влезлият читател е прочел (върната).
                org.chyavorec.app.ui.screens.my.BookDiarySection(b, share, Modifier.padding(top = 8.dp))
                if (b.annotation.isNotBlank()) {
                    ContentHeading(stringResource(R.string.book_description), Modifier.padding(start = ScreenGutter, end = ScreenGutter, top = 16.dp))
                    Text(b.annotation, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = ScreenGutter, vertical = 8.dp))
                }
                BookDetailsTable(b, labels, navigate, Modifier.padding(start = ScreenGutter, end = ScreenGutter, top = 12.dp, bottom = 8.dp))
                Column(Modifier.padding(horizontal = ScreenGutter)) {
                    HorizontalDivider(Modifier.padding(bottom = 8.dp))
                    Text(stringResource(R.string.book_availability_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    SyncStamp(ui.syncedAt, Modifier.padding(top = 4.dp), horizontalPadding = 0.dp)
                }
                if (ui.copies.isNotEmpty()) {
                    Text(
                        pluralStringResource(R.plurals.book_copies, ui.copies.size + 1, ui.copies.size + 1) + ": " +
                            pluralStringResource(R.plurals.book_available_copies, (ui.copies + b).count { it.available }, (ui.copies + b).count { it.available }),
                        style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = ScreenGutter, vertical = 8.dp),
                    )
                }
                if (ui.sameAuthor.isNotEmpty()) {
                    Row(Modifier.padding(start = ScreenGutter, end = 8.dp, top = 16.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Outlined.LibraryBooks, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        ContentHeading(stringResource(R.string.book_same_author), Modifier.weight(1f))
                        // Всички книги на автора — търсене в каталога по автор.
                        val allBooks = stringResource(R.string.all_author_books_cd)
                        TextButton(onClick = { CatalogSearchRequests.byAuthor(b.author, navigate) }) {
                            Text(stringResource(R.string.action_all), Modifier.clearAndSetSemantics { contentDescription = allBooks })
                        }
                    }
                    BookRow(ui.sameAuthor) { navigate(Routes.book(it.inv, personal)) }
                }
            }
        }
    }

    if (askLibrary && b != null) {
        val contacts by vm.contacts.collectAsStateWithLifecycle()
        val dash = "—"
        LibraryContactSheet(
            title = stringResource(R.string.book_ask_library),
            text = stringResource(R.string.book_ask_text),
            contacts = contacts,
            onDismiss = { askLibrary = false },
            emailSubject = stringResource(R.string.book_ask_subject, b.title),
            emailBody = stringResource(
                R.string.book_ask_body,
                b.title, b.author.ifBlank { dash }, b.callNumber.ifBlank { dash }, b.inv.toString(),
            ),
        )
    }

    // Изпратената заявка — успех: снекбар с избродираната отметка (Lottie), вибрация и шевичено
    // конфети (като удължаването); отказът се чете спокойно — в диалог.
    val success = rememberSuccessFeedback()
    val scope = rememberCoroutineScope()
    LaunchedEffect(hold) {
        if (hold !is Outcome.Success) return@LaunchedEffect
        vm.holdResult.value = null
        success()
        // Снекбарът — извън ефекта: изчистеният резултат го рестартира (и би затворил съобщението).
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            // Лентичката пада в книгата и се завързва на панделка (вместо общата отметка).
            snackbar.showAnimated(resources.getString(R.string.hold_ok), LottieSpec.HOLD_PLACED)
        }
    }
    (hold as? Outcome.Failure)?.let { result ->
        AppAlertDialog(
            onDismissRequest = { vm.holdResult.value = null },
            confirmButton = { TextButton(onClick = { vm.holdResult.value = null }) { Text(stringResource(R.string.action_ok)) } },
            title = { Text(stringResource(R.string.hold_error_title)) },
            text = {
                Text(if (result.error == AppError.Unauthorized) stringResource(R.string.hold_login_needed) else errorMessage(result.error))
            },
        )
    }
}

/**
 * „Заявена“: изключеният бутон (на мястото на „Заяви книгата“ — втора заявка няма) и под него
 * кога е заявена и какво следва — до книгата с лентичка и панделка (HOLD_PLACED). [play] — току-що
 * заявена: лентичката пада и се завързва (веднъж); иначе — само завързаната панделка.
 */
@Composable
internal fun HeldNotice(date: String, modifier: Modifier = Modifier, play: Boolean = false, stillProgress: Float? = null) {
    val note = stringResource(R.string.book_held_note, date)
    Column(modifier) {
        AppOutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
            ButtonIcon(Icons.Outlined.BookmarkAdded); Text(stringResource(R.string.book_held))
        }
        Row(Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            AppLottie(LottieSpec.HOLD_PLACED, Modifier.size(HeldRibbonSize), play = if (play) Unit else null, stillProgress = stillProgress)
            Spacer(Modifier.width(8.dp))
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private val HeldRibbonSize = 40.dp

/** Колко след заявката книгата още се смята за „току-що заявена“ (лентичката пада при показването). */
private val HoldFreshFor: java.time.Duration = java.time.Duration.ofSeconds(30)

/** Заявката е от последните [HoldFreshFor] — т.е. от този екран, не от по-рано. */
internal fun holdIsFresh(heldAt: java.time.Instant, now: java.time.Instant): Boolean =
    !heldAt.isAfter(now.plusSeconds(1)) && java.time.Duration.between(heldAt, now) < HoldFreshFor
