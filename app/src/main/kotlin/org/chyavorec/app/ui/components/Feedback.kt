package org.chyavorec.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.chyavorec.app.R
import androidx.compose.foundation.BorderStroke
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.AppError
import org.chyavorec.core.Feature
import org.chyavorec.core.WaitDuration
import java.time.Instant

/**
 * Дали телефонът е с интернет, потвърден от системата. Тогава мрежова грешка значи, че сървърът не отговаря — „провери
 * връзката си“ би пратило човека да търси причината у себе си. `null` — не се знае (екран извън корена): като без интернет.
 */
val LocalOnline = compositionLocalOf<Boolean?> { null }

/** Мрежова грешка, макар телефонът да е с интернет ([LocalOnline]): сървърът не отговаря. */
@Composable
fun isServerSilent(error: AppError?): Boolean = error == AppError.Network && LocalOnline.current == true

/**
 * [isServerSilent] за отговора на едно действие (форма, прозорец). Там никой не опитва отново сам, затова причината остава
 * тази от времето на грешката: без интернет, дори за миг, — не е сървърът, и след като връзката се върне.
 */
@Composable
fun rememberServerSilent(error: AppError?): Boolean {
    var offline by rememberSaveable(error) { mutableStateOf(false) }
    if (LocalOnline.current != true) offline = true
    return error == AppError.Network && !offline
}

/**
 * [online] за текста на грешките: след върната връзка — чак след [ONLINE_SETTLE_MS]. Дотогава грешката на екрана още е от
 * времето без интернет, а екраните се презареждат сами — текстът не бива да се смени за миг на „сървърът не отговаря“.
 */
@Composable
internal fun rememberSettledOnline(online: Boolean): Boolean {
    var settled by remember { mutableStateOf(online) }
    LaunchedEffect(online) {
        if (online && !settled) delay(ONLINE_SETTLE_MS)
        settled = online
    }
    return settled
}

internal const val ONLINE_SETTLE_MS = 10_000L

/** Ясно, нетехническо съобщение за всяка грешка — без stack traces. [silent] — екраните, които опитват отново сами: [isServerSilent]. */
@Composable
fun errorMessage(error: AppError, subject: String? = null, silent: Boolean = rememberServerSilent(error)): String = when (error) {
    AppError.Network -> stringResource(if (silent) R.string.error_no_response else R.string.error_network)
    is AppError.Server, is AppError.Parse, is AppError.Unexpected ->
        if (subject != null) stringResource(R.string.error_temporary_subject, subject) else stringResource(R.string.error_temporary)
    AppError.Unauthorized -> stringResource(R.string.error_unauthorized)
    AppError.NotFound -> stringResource(R.string.error_not_found)
    AppError.Maintenance -> stringResource(R.string.error_maintenance)
    is AppError.RateLimited -> stringResource(R.string.error_rate_limited_wait, waitText(error.retryAfterSeconds))
    is AppError.NotAvailable -> notAvailableMessage(error.feature)
    is AppError.Conflict -> when (error.code) {
        AppError.Conflict.PENDING -> stringResource(R.string.renew_conflict_pending)
        AppError.Conflict.NOT_ALLOWED -> stringResource(R.string.renew_conflict_not_allowed)
        else -> stringResource(R.string.renew_conflict_other)
    }
}

/** „5 минути“, „около 1 час“ — оставащото време по човешки, а не в секунди ([WaitDuration]). */
@Composable
fun waitText(seconds: Long): String {
    val w = WaitDuration.of(seconds)
    val text = when (w.unit) {
        WaitDuration.Unit.SECONDS -> pluralStringResource(R.plurals.wait_seconds, w.amount, w.amount)
        WaitDuration.Unit.MINUTES -> pluralStringResource(R.plurals.wait_minutes, w.amount, w.amount)
        WaitDuration.Unit.HOURS -> pluralStringResource(R.plurals.wait_hours, w.amount, w.amount)
    }
    return if (w.approximate) stringResource(R.string.wait_about, text) else text
}

@Composable
fun notAvailableMessage(feature: Feature): String = when (feature) {
    Feature.LOGIN, Feature.PROFILE -> stringResource(R.string.na_login)
    Feature.LOANS -> stringResource(R.string.na_loans)
    Feature.MEMBERSHIP -> stringResource(R.string.na_membership)
    Feature.HOLDS -> stringResource(R.string.na_holds)
    Feature.RENEW -> stringResource(R.string.na_renew)
    Feature.PASSWORD_RESET -> stringResource(R.string.na_password_reset)
    Feature.ACCOUNT_DELETION -> stringResource(R.string.na_account_deletion)
    Feature.PUSH -> stringResource(R.string.na_push)
    Feature.HISTORY -> stringResource(R.string.na_history)
    Feature.MESSAGES -> stringResource(R.string.na_messages)
}

/** Илюстрация на празно състояние/грешка (всички в линейния стил на логото). */
enum class Illustration(val res: Int) {
    BOOK(R.drawable.ill_open_book),
    CALENDAR(R.drawable.ill_calendar_empty),
    SHELF(R.drawable.ill_shelf_empty),
}

/**
 * Илюстрацията според значката: календар за събития, празна полица за „няма
 * резултати“/„няма заемания“, иначе отворената книга.
 */
fun illustrationFor(icon: ImageVector): Illustration = when (icon) {
    Icons.Outlined.Event, Icons.Outlined.EventAvailable, Icons.Outlined.EventBusy -> Illustration.CALENDAR
    Icons.Outlined.SearchOff, Icons.Outlined.CollectionsBookmark -> Illustration.SHELF
    else -> Illustration.BOOK
}

/**
 * Lottie анимацията за значката (Lottie.kt) — само там, където добавя смисъл, а досега беше
 * обща статична книга: празната галерия (рамки и планина) и общата грешка (скъсан конец в
 * гергефа). Търсенето без резултати я подава само (SearchScreen); останалите празни състояния
 * пазят своите Canvas анимации (EmptyAnimations.kt) или илюстрацията. `null` — без Lottie.
 */
fun lottieFor(icon: ImageVector): LottieSpec? = when (icon) {
    Icons.Outlined.PhotoLibrary -> LottieSpec.EMPTY_GALLERY
    Icons.Outlined.ErrorOutline -> LottieSpec.ERROR_STATE
    else -> null
}

@Composable
fun MessageView(
    icon: ImageVector,
    title: String,
    message: String?,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    illustration: Illustration = illustrationFor(icon),
    /** Анимирана илюстрация вместо статичната картинка (виж Illustrations.kt). */
    animation: (@Composable () -> Unit)? = null,
    /** Lottie анимация (веднъж при появата, после кадърът в покой), ако няма [animation]. */
    lottie: LottieSpec? = lottieFor(icon),
    /** Лека анимация по значката (EmptyAnimations.kt), ако няма [animation] и [lottie]; `null` — статично. */
    motion: EmptyMotion? = emptyMotionFor(icon),
    /** Бродирана лента от ромбове под илюстрацията — избродира се веднъж при появата (празните състояния). */
    ornament: Boolean = false,
    /** Нисък прозорец (под [CompactMessageHeight]): само бродираният медальон със значката — без илюстрацията и лентата. */
    compact: Boolean = isCompactMessageHeight(windowHeight()),
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = if (compact) 16.dp else 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (compact) {
            // Не по-висок от екрана: значката в бродирания медальон и веднага заглавието.
            // Медальонът вече е шевицата — без лентата.
            EmbroideredMedallion(icon, size = 64.dp)
            Spacer(Modifier.height(12.dp))
        } else {
            // Илюстрация (в стила на логото) + значката в бродиран медальон (EmbroideredMedallion) —
            // освен ако рисунката вече е самата значка (виж [medallionBeside]): една ясна точка.
            Box(Modifier.size(160.dp, 120.dp)) {
                if (animation != null) {
                    Box(Modifier.fillMaxSize()) { animation() }
                } else if (lottie != null) {
                    // Докато файлът се чете (рядко повече от кадър) или ако не се прочете — илюстрацията
                    // (обща книга, полица…) и значката до нея, както без Lottie.
                    AppLottie(lottie, Modifier.fillMaxSize(), fallback = {
                        Box(Modifier.fillMaxSize()) {
                            StaticIllustration(illustration)
                            MessageMedallion(icon, Modifier.align(Alignment.BottomEnd))
                        }
                    })
                } else if (motion != null) {
                    EmptyAnimation(motion, Modifier.fillMaxSize())
                } else StaticIllustration(illustration)
                if (medallionBeside(hasAnimation = animation != null, lottie = lottie, motion = motion)) {
                    MessageMedallion(icon, Modifier.align(Alignment.BottomEnd))
                }
            }
        }
        if (!compact) {
            if (ornament) {
                Spacer(Modifier.height(8.dp))
                StitchInOrnament(EmptyBand, Modifier.size(width = 132.dp, height = 28.dp))
                Spacer(Modifier.height(10.dp))
            } else {
                Spacer(Modifier.height(20.dp))
            }
        }
        Text(
            title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite },
        )
        if (message != null) {
            Spacer(Modifier.height(8.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            AppTonalButton(onClick = onAction) {
                ButtonIcon(Icons.Outlined.Refresh)
                Text(actionLabel)
            }
        }
    }
}

/**
 * Дали до илюстрацията на [MessageView] стои и значката в медальон. Не — когато рисунката сама
 * казва същото и втора икона до нея би била дубликат (две лупи, облак до облак): Lottie
 * анимацията (лупа над бодовете, скъсан конец, празни рамки) и облакът без сигнал ([EmptyMotion.OFFLINE]).
 * Да — до общата статична илюстрация и там, където значката добавя смисъл (лупата до
 * разлистваната книга, рупорът до плика…). Ако Lottie файлът не се прочете, резервната
 * илюстрация пак е със значката. Ниският прозорец показва само медальона.
 */
internal fun medallionBeside(hasAnimation: Boolean, lottie: LottieSpec?, motion: EmptyMotion?): Boolean = when {
    hasAnimation -> true
    lottie != null -> false
    else -> motion != EmptyMotion.OFFLINE
}

/** Значката в бродиран медальон: златният контейнер (като индикатора в лентата), в кръстат венец; в ъгъла на илюстрацията, без да я прави по-висока. */
@Composable
private fun MessageMedallion(icon: ImageVector, modifier: Modifier) = EmbroideredMedallion(icon, modifier, size = 56.dp)

/** Статичната илюстрация в линейния стил на логото, в златото на темата. */
@Composable
private fun StaticIllustration(illustration: Illustration) = androidx.compose.foundation.Image(
    painter = androidx.compose.ui.res.painterResource(illustration.res),
    contentDescription = null,
    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(LocalExtendedColors.current.gold),
    modifier = Modifier.fillMaxSize(),
)

@Composable
fun ErrorView(error: AppError, onRetry: (() -> Unit)?, modifier: Modifier = Modifier, subject: String? = null) {
    val silent = isServerSilent(error)
    val icon = when (error) {
        AppError.Network -> if (silent) Icons.Outlined.ErrorOutline else FolkIcons.Offline
        is AppError.NotAvailable -> Icons.Outlined.Lock
        AppError.Maintenance -> Icons.Outlined.Construction
        else -> Icons.Outlined.ErrorOutline
    }
    val title = when (error) {
        AppError.Network -> stringResource(if (silent) R.string.error_no_response_title else R.string.error_offline_title)
        is AppError.NotAvailable -> stringResource(R.string.na_title)
        AppError.Maintenance -> stringResource(R.string.error_maintenance_title)
        else -> stringResource(R.string.error_title)
    }
    MessageView(
        icon = icon,
        title = title,
        message = errorMessage(error, subject, silent),
        modifier = modifier,
        actionLabel = if (error is AppError.NotAvailable) null else stringResource(R.string.action_retry),
        onAction = onRetry,
        // Под филтрите на малък телефон съобщението с илюстрацията не се събира и „Опитай отново“ остава под екрана.
        compact = isCompactMessageHeight(windowHeight()) || onRetry != null && LocalMessageHeight.current < fullMessageHeight(),
    )
}

@Composable
fun EmptyView(
    title: String,
    message: String? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Info,
    illustration: Illustration = illustrationFor(icon),
    animation: (@Composable () -> Unit)? = null,
    lottie: LottieSpec? = lottieFor(icon),
    motion: EmptyMotion? = emptyMotionFor(icon),
    compact: Boolean = isCompactMessageHeight(windowHeight()),
) = MessageView(
    icon, title, message, modifier, illustration = illustration, animation = animation, lottie = lottie, motion = motion,
    ornament = true, compact = compact,
)

/** Лентата под илюстрацията на празните състояния: четири ромба (33×7 бода). */
private val EmptyBand: StitchChart = StitchCharts.band(4)

/**
 * Лента „Няма интернет връзка. Показваме последно наличните данни.“ (с интернет — „Временно не можем да
 * обновим данните“) + кога е последната синхронизация. Задължителна за кеширани данни — те не бива да
 * изглеждат като актуални.
 */
@Composable
fun SyncBanner(fromCache: Boolean, syncedAt: Instant?, refreshError: AppError?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val reduced = rememberReducedMotion()
    AnimatedVisibility(
        visible = fromCache,
        enter = if (reduced) EnterTransition.None else expandVertically() + fadeIn(),
        exit = if (reduced) ExitTransition.None else shrinkVertically() + fadeOut(),
        modifier = modifier,
    ) {
        // Като лентата „Няма интернет връзка“ (OfflineBar): неутрален контейнер и златна икона.
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(FolkIcons.Offline, contentDescription = null, tint = LocalExtendedColors.current.gold, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        if ((refreshError == AppError.Network || refreshError == null) && LocalOnline.current != true) stringResource(R.string.offline_banner)
                        else stringResource(R.string.stale_banner),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        stringResource(R.string.last_sync, Formatters.lastSynced(context, syncedAt)),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

/**
 * Единственият вид на проблем/бележка вътре в екран или карта (вход без връзка,
 * „картата е въведена ръчно“ …): неутрален контейнер, златна икона и — ако има —
 * тонален бутон (обикновено „Опитай отново“). Празните състояния и грешките на цял
 * екран са [MessageView]/[ErrorView]. [announce] — появява се след действие/проверка и
 * TalkBack да я каже, без да се мести фокусът.
 */
@Composable
fun InlineNotice(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    actionIcon: ImageVector? = Icons.Outlined.Refresh,
    onAction: (() -> Unit)? = null,
    announce: Boolean = false,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth().then(if (announce) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row {
                Icon(icon, contentDescription = null, tint = LocalExtendedColors.current.gold)
                Spacer(Modifier.width(12.dp))
                Text(text, style = MaterialTheme.typography.bodyMedium)
            }
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(12.dp))
                AppTonalButton(
                    onClick = onAction,
                    // Подравнен с текста (след иконата), не с ръба на лентата.
                    modifier = Modifier.padding(start = 36.dp),
                ) {
                    if (actionIcon != null) {
                        Icon(actionIcon, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(actionLabel)
                }
            }
        }
    }
}

/** Бележка без действие — [InlineNotice]. */
@Composable
fun InfoBanner(icon: ImageVector, text: String, modifier: Modifier = Modifier) = InlineNotice(icon, text, modifier)

/**
 * Лентата „Няма интернет връзка“ над долната навигация: заоблена, отделена с 12 dp
 * от краищата (като snackbar), в най-високия неутрален контейнер — а не ярка
 * inverseSurface ивица (в тъмна тема тя ставаше светъл пергамент на всеки екран).
 * [insetNavigation] — без долна лента под нея лентата сама отстъпва от системната навигация.
 * [overDarkScene] — над тъмна сцена на цял екран („Изненадай ме“): малко тъмно хапче по средата,
 * а не пергаментена ивица под сцената.
 */
@Composable
fun OfflineBar(insetNavigation: Boolean, modifier: Modifier = Modifier, overDarkScene: Boolean = false) {
    Surface(
        color = if (overDarkScene) Brand.InkRaised else MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = if (overDarkScene) Brand.Cream else MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.small,
        border = if (overDarkScene) BorderStroke(1.dp, Brand.Gold.copy(alpha = 0.35f)) else null,
        modifier = modifier
            .then(if (overDarkScene) Modifier else Modifier.fillMaxWidth())
            .then(if (insetNavigation) Modifier.navigationBarsPadding() else Modifier)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(FolkIcons.Offline, contentDescription = null, tint = LocalExtendedColors.current.gold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.offline_global), style = MaterialTheme.typography.labelMedium)
        }
    }
}

/**
 * Малък надпис „Последна синхронизация: …“ за критични библиотечни данни. [horizontalPadding] —
 * 0 в колона, която вече има собствен отстъп (иконата се подравнява с текста над нея).
 */
@Composable
fun SyncStamp(syncedAt: Instant?, modifier: Modifier = Modifier, horizontalPadding: Dp = 16.dp) {
    val context = LocalContext.current
    Row(modifier.padding(horizontal = horizontalPadding, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(6.dp))
        Text(
            stringResource(R.string.last_sync, Formatters.lastSynced(context, syncedAt)),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Лента „ДЕМО ДАННИ“ — само в dev build с USE_MOCK_DATA=true. */
@Composable
fun DemoBanner(visible: Boolean, modifier: Modifier = Modifier) {
    if (!visible) return
    Surface(
        color = LocalExtendedColors.current.warn,
        contentColor = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Science, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.demo_banner), style = MaterialTheme.typography.labelMedium)
        }
    }
}

private enum class StatePhase { SKELETON, ERROR, EMPTY, CONTENT }

/**
 * Контейнер: skeleton → грешка → празно → съдържание. Смяната между фазите е
 * плавна (skeleton-ът избледнява, а съдържанието „израства“ на мястото му), за
 * да не „изскача“; при намалено движение — мигновена. [instant] — също: когато нещо в skeleton-а
 * продължава на същото място в съдържанието (голямата книга в каталога).
 */
@Composable
fun <T> StateContent(
    state: ScreenState<T>,
    onRetry: () -> Unit,
    isEmpty: (T) -> Boolean,
    skeleton: @Composable () -> Unit,
    empty: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    errorSubject: String? = null,
    instant: Boolean = false,
    content: @Composable (T) -> Unit,
) {
    val reduced = rememberReducedMotion() || instant
    val data = state.data
    val phase = when {
        state.showSkeleton -> StatePhase.SKELETON
        data == null && state.error != null -> StatePhase.ERROR
        data != null && isEmpty(data) -> StatePhase.EMPTY
        data != null -> StatePhase.CONTENT
        else -> StatePhase.SKELETON
    }
    AnimatedContent(
        targetState = phase,
        modifier = modifier.fillMaxSize(),
        transitionSpec = {
            if (reduced) {
                (fadeIn(snap()) togetherWith fadeOut(snap())).using(SizeTransform(clip = false) { _, _ -> snap() })
            } else {
                (fadeIn(tween(AppMotion.MediumMs, delayMillis = AppMotion.StaggerMs)) + scaleIn(tween(AppMotion.MediumMs), initialScale = 0.985f))
                    .togetherWith(fadeOut(tween(AppMotion.ShortMs)))
                    .using(SizeTransform(clip = false) { _, _ -> tween(AppMotion.MediumMs) })
            }
        },
        label = "state",
    ) { target ->
        // Под скриващата се долна лента минава само самото съдържание (списъкът отстъпва от нея сам);
        // скелетът, грешката с „Опитай отново“ и празното състояние са над нея.
        Box(Modifier.fillMaxSize().then(if (target == StatePhase.CONTENT) Modifier else Modifier.padding(LocalUnderBottomBar.current))) {
            when (target) {
                StatePhase.SKELETON -> skeleton()
                StatePhase.ERROR -> state.error?.let { MessageArea(Alignment.Center) { ErrorView(it, onRetry, subject = errorSubject) } }
                StatePhase.EMPTY -> MessageArea(Alignment.TopCenter) { empty() }
                StatePhase.CONTENT -> data?.let { content(it) }
            }
        }
    }
}

/**
 * Мястото на съобщение (грешка, празно състояние). Не стигне ли височината — нисък или разделен екран, едър текст —
 * съобщението се превърта, за да се стига до „Опитай отново“. В колона, която вече се превърта („Членство“), е без
 * второ превъртане.
 */
@Composable
internal fun MessageArea(alignment: Alignment, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val height = if (constraints.hasBoundedHeight) maxHeight else Dp.Infinity
        val scroll = if (height != Dp.Infinity) Modifier.verticalScroll(rememberScrollState()).heightIn(min = height) else Modifier
        Box(scroll.fillMaxWidth(), contentAlignment = alignment) {
            CompositionLocalProvider(LocalMessageHeight provides height, content = content)
        }
    }
}

/** Височината на мястото за съобщението ([MessageArea]). */
private val LocalMessageHeight = compositionLocalOf { Dp.Infinity }

/** Колко заема съобщението с илюстрация, заглавие, два-три реда и бутон: отстъпите и рисунката — постоянни, останалото — по шрифта. */
@Composable
private fun fullMessageHeight(): Dp = 250.dp + 140.dp * LocalDensity.current.fontScale
