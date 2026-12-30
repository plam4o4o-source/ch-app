package org.chyavorec.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.catalog.CatalogSearchRequest
import org.chyavorec.app.ui.screens.catalog.CatalogSearchRequests
import org.chyavorec.app.ui.share.GreetingComposerSheet
import org.chyavorec.app.ui.share.ShareImageHost
import org.chyavorec.app.ui.share.nameDayAllNames
import org.chyavorec.app.ui.share.nameDayNames
import org.chyavorec.app.ui.share.rememberShareImageState
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.ShevitsaCalendar
import org.chyavorec.app.util.Formatters
import org.chyavorec.domain.occasion.ChitalishteBirthday
import org.chyavorec.domain.occasion.DayDecor
import org.chyavorec.domain.occasion.GreetingCards
import org.chyavorec.domain.occasion.HolidayCalendar
import org.chyavorec.domain.occasion.Occasion
import org.chyavorec.domain.occasion.OccasionLink
import org.chyavorec.domain.occasion.SiteOccasion
import org.chyavorec.app.remote.LocalRemoteLook
import org.chyavorec.domain.model.RemoteFlags
import org.chyavorec.domain.model.RemoteSeason
import org.chyavorec.domain.occasion.OccasionEffect
import java.time.LocalDate

/**
 * Украсата за днес (празници, сезони, обичаи и местните празници от сайта) или
 * [DayDecor.NONE], ако украсите са изключени в настройките.
 *
 * Настройката идва от корена ([LocalSeasonalDecor]) — вярна още в първия кадър; местните
 * празници [site] се зареждат от екрана (ViewModel-а му — кешът, после сайтът), а не тук
 * след първия кадър. [today] се опреснява при връщане към приложението и в полунощ.
 */
@Composable
fun rememberDayDecor(site: List<SiteOccasion>, today: LocalDate = rememberToday()): DayDecor {
    val enabled = rememberSeasonalEnabled()
    val look = LocalRemoteLook.current
    return remember(enabled, today, site, look) { if (enabled) decorFor(look, HolidayCalendar.decorFor(today, site)) else DayDecor.NONE }
}

/** Дистанционните настройки върху украсата за деня: без движение или със сняг извън Коледа — никога в тих ден. */
internal fun decorFor(look: RemoteFlags, day: DayDecor): DayDecor = when {
    !look.seasonalAnimations -> day.copy(effect = OccasionEffect.NONE)
    look.season == RemoteSeason.CHRISTMAS && !day.quiet && day.effect == OccasionEffect.NONE -> day.copy(effect = OccasionEffect.SNOW)
    else -> day
}

/**
 * Текстовете на поздрава: заглавие и ред под него. Чистият имен ден: заглавието е празникът
 * („Анинден“), а редът — кой има имен ден.
 */
@Composable
private fun greetingTexts(o: Occasion): Pair<String, String>? {
    o.custom?.let { c ->
        val bg = Formatters.isBulgarian(LocalContext.current)
        val en = c.titleEn
        return if (bg || en == null) c.titleBg to c.textBg else en to (c.textEn ?: "")
    }
    if (o.id == HolidayCalendar.NAMEDAY_ID) {
        val day = o.nameDay ?: return null
        val context = LocalContext.current
        return day.feast(english = !Formatters.isBulgarian(context)) to
            stringResource(R.string.nameday_card_line, nameDayNames(context, day, everyone = true))
    }
    if (o.id == ChitalishteBirthday.ID) {
        // Рожденият ден на читалището: „Честит рожден ден, читалище!“ и колко години навършва.
        val years = o.years ?: return null
        return stringResource(R.string.occ_chitalishte_birthday_title) to stringResource(R.string.occ_chitalishte_birthday_text, years)
    }
    val (title, text) = greetingRes(o.id) ?: return null
    return stringResource(title) to stringResource(text)
}

/** Има ли поводът текст за поздрав (готов, от сайта или — при чист имен ден — от имената). */
private fun hasGreetingText(o: Occasion): Boolean =
    o.custom != null || greetingRes(o.id) != null || (o.id == HolidayCalendar.NAMEDAY_ID && o.nameDay != null) ||
        (o.id == ChitalishteBirthday.ID && o.years != null)

/**
 * Заглавието на най-важния празник или повод на [date] (за листа на събитие) или `null`, ако
 * денят е обикновен. Периодите без поздрав (мартеничка, сняг…) не се броят; чистият имен ден
 * дава празника си („Анинден“).
 */
@Composable
fun rememberOccasionTitle(date: LocalDate): String? {
    val occasion = remember(date) {
        HolidayCalendar.occasionsOn(date).firstOrNull { it.greeting && hasGreetingText(it) }
    }
    return occasion?.let { greetingTexts(it)?.first }
}

private fun greetingRes(id: String): Pair<Int, Int>? = when (id) {
    "spring" -> R.string.occ_spring_title to R.string.occ_spring_text
    "summer" -> R.string.occ_summer_title to R.string.occ_summer_text
    "autumn" -> R.string.occ_autumn_title to R.string.occ_autumn_text
    "winter" -> R.string.occ_winter_title to R.string.occ_winter_text
    "new_year" -> R.string.occ_new_year_title to R.string.occ_new_year_text
    "liberation" -> R.string.occ_liberation_title to R.string.occ_liberation_text
    "labour" -> R.string.occ_labour_title to R.string.occ_labour_text
    "gergyovden" -> R.string.occ_gergyovden_title to R.string.occ_gergyovden_text
    "may24" -> R.string.occ_may24_title to R.string.occ_may24_text
    "unification" -> R.string.occ_unification_title to R.string.occ_unification_text
    "independence" -> R.string.occ_independence_title to R.string.occ_independence_text
    "good_friday" -> R.string.occ_good_friday_title to R.string.occ_good_friday_text
    "easter" -> R.string.occ_easter_title to R.string.occ_easter_text
    "christmas_eve" -> R.string.occ_christmas_eve_title to R.string.occ_christmas_eve_text
    "christmas" -> R.string.occ_christmas_title to R.string.occ_christmas_text
    "levski_memorial" -> R.string.occ_levski_memorial_title to R.string.occ_levski_memorial_text
    "levski_birth" -> R.string.occ_levski_birth_title to R.string.occ_levski_birth_text
    "botev" -> R.string.occ_botev_title to R.string.occ_botev_text
    "enlighteners" -> R.string.occ_enlighteners_title to R.string.occ_enlighteners_text
    "children_book" -> R.string.occ_children_book_title to R.string.occ_children_book_text
    "book_day" -> R.string.occ_book_day_title to R.string.occ_book_day_text
    "children_day" -> R.string.occ_children_day_title to R.string.occ_children_day_text
    "jordan" -> R.string.occ_jordan_title to R.string.occ_jordan_text
    "babinden" -> R.string.occ_babinden_title to R.string.occ_babinden_text
    "trifon" -> R.string.occ_trifon_title to R.string.occ_trifon_text
    "baba_marta" -> R.string.occ_baba_marta_title to R.string.occ_baba_marta_text
    "lazarovden" -> R.string.occ_lazarovden_title to R.string.occ_lazarovden_text
    "tsvetnitsa" -> R.string.occ_tsvetnitsa_title to R.string.occ_tsvetnitsa_text
    "forgiveness" -> R.string.occ_forgiveness_title to R.string.occ_forgiveness_text
    "ascension" -> R.string.occ_ascension_title to R.string.occ_ascension_text
    "enyovden" -> R.string.occ_enyovden_title to R.string.occ_enyovden_text
    "ilinden" -> R.string.occ_ilinden_title to R.string.occ_ilinden_text
    "assumption" -> R.string.occ_assumption_title to R.string.occ_assumption_text
    "dimitrovden" -> R.string.occ_dimitrovden_title to R.string.occ_dimitrovden_text
    "nikulden" -> R.string.occ_nikulden_title to R.string.occ_nikulden_text
    "ignazhden" -> R.string.occ_ignazhden_title to R.string.occ_ignazhden_text
    else -> null
}

/**
 * Дали поздравът за днес се вижда: има текст и не е скрит с „×“ ([dismissed] `null` — още
 * не е прочетено, поздравът още не е показан).
 */
fun isGreetingShown(decor: DayDecor, dismissed: String?, today: LocalDate): Boolean {
    val o = decor.greeting ?: return false
    if (!hasGreetingText(o)) return false
    return dismissed != null && dismissed != "$today|${o.id}"
}

/** Скритият с „×“ поздрав от настройките: `null` = още се чете; "" = нищо не е скрито. */
@Composable
fun rememberDismissedOccasion(): String? {
    val container = LocalAppContainer.current
    val flow = remember(container) { container.settings.dismissedOccasion.map { it.orEmpty() } }
    val dismissed by flow.collectAsStateWithLifecycle(initialValue = null)
    return dismissed
}

/**
 * Празничен поздрав под заглавката: затваря се с „×“ за деня; ако има връзка —
 * натискането отваря подходящите книги. В паметни дни ([quiet]) е в приглушени цветове.
 * „Изпрати честитка“ е кръгъл бутон с иконка отдясно (48 dp, с етикет за TalkBack), не цял
 * ред — в празник над въртележката има и без това герб, орнамент и шевица. Празникът за деня
 * от календара на Патриаршията тук не се показва: в празник е излишен ред, в обикновен ден е
 * под търсенето.
 *
 * Именни дни: в чист имен ден поздравът е самият имен ден („Анинден“ — кой празнува); в празник,
 * който е и имен ден, под текста на празника има ред „Имен ден: Никола, Николай…“. „Изпрати
 * честитка“ е и в двата случая.
 *
 * [dismissed] — скритият днес поздрав (`null` = още не е прочетен); началният екран го
 * държи в своя ViewModel, за да е известен още в първия кадър. Ако стане известен по-късно,
 * поздравът се разгъва плавно, вместо съдържанието под него да „скочи“.
 */
@Composable
fun HolidayGreeting(
    decor: DayDecor,
    navigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    dismissed: String? = rememberDismissedOccasion(),
    today: LocalDate = rememberToday(),
) {
    val occasion = decor.greeting ?: return
    val container = LocalAppContainer.current
    val key = "$today|${occasion.id}"
    val (title, text) = greetingTexts(occasion) ?: return
    val nameDay = occasion.nameDay?.takeIf { occasion.id != HolidayCalendar.NAMEDAY_ID && !decor.quiet }
    val namesLine = nameDay?.let { stringResource(R.string.nameday_home_line, nameDayNames(LocalContext.current, it)) }
    // Всички имена от календара — само ако са повече от показаните.
    val moreNames = occasion.nameDay?.takeIf { it.hasMore && !decor.quiet }
    val allNames = moreNames?.let { nameDayAllNames(LocalContext.current, it) }
    val allCount = moreNames?.all?.size ?: 0
    var showAll by rememberSaveable(key) { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val link = occasion.link
    val gold = LocalExtendedColors.current.gold
    val accent = if (decor.quiet) MaterialTheme.colorScheme.onSurfaceVariant else gold
    val reduced = rememberReducedMotion()
    // „Изпрати честитка“: редакторът и споделянето като картинка (извън анимираната карта).
    val canSend = remember(decor) { GreetingCards.available(decor) }
    var composer by remember { mutableStateOf(false) }
    val share = rememberShareImageState()
    ShareImageHost(share)
    if (composer) {
        GreetingComposerSheet(occasion, decor.ornament, ShevitsaCalendar.motifFor(today), container.config.siteBaseUrl, share) { composer = false }
    }
    AnimatedVisibility(
        visible = dismissed != null && dismissed != key,
        enter = if (reduced) EnterTransition.None else fadeIn() + expandVertically(expandFrom = Alignment.Top),
        exit = if (reduced) ExitTransition.None else fadeOut() + shrinkVertically(),
        modifier = modifier,
    ) {
        // Картата-акцент като навсякъде (златна рамка в празник, обикновена в паметен ден) и
        // плочката на читалището — осморъката с календара — вместо цветна черта.
        val openBooks = stringResource(R.string.occ_open_books)
        AppCard(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            onClick = if (link != null) ({ openOccasionLink(link, navigate) }) else null,
            onClickLabel = if (link != null) openBooks else null,
            accent = !decor.quiet,
            color = if (decor.quiet) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            // Рожденият ден на читалището: над текста перо изписва „1922“ и свещта се запалва.
            if (occasion.id == ChitalishteBirthday.ID) ChitalishteBirthdayBanner(today, Modifier.padding(top = 10.dp))
            Row(
                Modifier.padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FolkIconPlate(
                    if (occasion.id == HolidayCalendar.NAMEDAY_ID) FolkIcons.NameDay else FolkIcons.Events, FolkMotif.ROSETTE, size = 40.dp,
                    container = if (decor.quiet) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.primaryContainer,
                    content = if (decor.quiet) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    if (text.isNotEmpty()) {
                        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (namesLine != null) {
                        // Празник, който е и имен ден: кой празнува — кратък ред под текста на празника.
                        Text(
                            namesLine, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    if (allNames != null) {
                        // „Всички имена (N)“: целият списък от календара — разгъва се на място (без анимация).
                        if (showAll) {
                            Text(
                                allNames, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        TextButton(
                            onClick = { showAll = !showAll },
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                        ) {
                            Text(
                                if (showAll) stringResource(R.string.nameday_all_names_hide) else stringResource(R.string.nameday_all_names, allCount),
                                style = MaterialTheme.typography.labelMedium,
                            )
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                if (showAll) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown, null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    if (link != null) {
                        Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(openBooks, style = MaterialTheme.typography.labelMedium, color = if (decor.quiet) accent else MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = if (decor.quiet) accent else MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                if (canSend) {
                    // Златна плочка с подаръка — главното действие, но тихо: само иконка с етикет.
                    val send = stringResource(R.string.greeting_send)
                    AppTooltip(send) {
                        FilledTonalIconButton(
                            onClick = { composer = true },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = accent.copy(alpha = 0.16f), contentColor = if (decor.quiet) accent else MaterialTheme.colorScheme.primary,
                            ),
                        ) { Icon(FolkIcons.GreetingCard, contentDescription = send, modifier = Modifier.size(22.dp)) }
                    }
                }
                AppIconButton(
                    Icons.Outlined.Close, stringResource(R.string.occ_dismiss),
                    onClick = { scope.launch { container.settings.setDismissedOccasion(key) } }, tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Отваря каталога с търсенето/отдела/подредбата от поздрава. */
fun openOccasionLink(link: OccasionLink, navigate: (String) -> Unit) {
    CatalogSearchRequests.pending.value = CatalogSearchRequest(
        text = link.text.orEmpty(),
        departmentHint = link.departmentHint,
        newest = link.newest,
    )
    navigate(Routes.CATALOG)
}
