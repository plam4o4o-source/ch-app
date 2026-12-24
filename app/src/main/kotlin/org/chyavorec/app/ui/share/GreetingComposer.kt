package org.chyavorec.app.ui.share

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AppBottomSheet
import org.chyavorec.app.ui.components.ConnectedButtonGroup
import org.chyavorec.app.ui.components.appFilterChipColors
import org.chyavorec.app.ui.components.limitedInput
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.ShevitsaMotif
import org.chyavorec.domain.occasion.GreetingCards
import org.chyavorec.domain.occasion.Occasion
import org.chyavorec.domain.occasion.OccasionOrnament
import java.time.LocalDate

/**
 * Малкият редактор на честитката: лист с преглед на картичката, избор „Празник“ / „Имен ден“ (ако
 * денят е и двете), буквата при имен ден, поле за личен ред и „Сподели“.
 * Картата се рисува на телефона през [share] (същият път като другите карти); листът се
 * затваря, щом споделянето приключи. [share] е на нивото на екрана (не в листа), за да не се
 * прекъсне рисуването, ако листът се затвори. [ornament] и [motif] вече не се рисуват — картичката
 * си има собствена рисунка по повода; остават заради повикващите.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun GreetingComposerSheet(
    occasion: Occasion,
    ornament: OccasionOrnament,
    motif: ShevitsaMotif,
    url: String,
    share: ShareImageState,
    date: LocalDate = rememberToday(),
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val line = rememberTextFieldState()
    var started by remember { mutableStateOf(false) }
    val busy = share.busy
    // Споделянето започна и приключи (картата е отворена в „Сподели“ или не се е получило) — листът се затваря.
    LaunchedEffect(busy) { if (started && !busy) onDismiss() }
    // Повод без текст за картичка (не бива да се стига дотук — виж GreetingCards.available): без празен лист.
    remember(occasion, date, url, context) { GreetingTexts.card(context, occasion, date, url, GreetingTexts.kinds(occasion).first()) } ?: return
    // Направо на цяла височина: прегледът е голям, а „Сподели“ е най-долу.
    AppBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        GreetingComposerBody(
            occasion = occasion, date = date, url = url, line = line, busy = busy,
            onShare = { card, kind ->
                started = true
                share.share(ShareImageRequest(card, card.title.replace('\n', ' '), GreetingTexts.shareText(context, card, occasion, kind)))
            },
        )
    }
}

/** Съдържанието на редактора — без листа и без споделянето (за тестовете и снимките). */
@Composable
fun GreetingComposerBody(
    occasion: Occasion,
    date: LocalDate,
    url: String,
    line: TextFieldState,
    busy: Boolean,
    onShare: (ShareCard.Greeting, GreetingKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    // Имен ден в първия ден на сезона: по избор — и картичката на сезона.
    val season = remember(occasion, date) { GreetingCards.season(occasion, date) }
    val kinds = remember(occasion, season) { if (season != null) listOf(GreetingKind.NAME_DAY, GreetingKind.HOLIDAY) else GreetingTexts.kinds(occasion) }
    val names = remember(occasion, context) { GreetingTexts.names(context, occasion) }
    val letter = remember(occasion) { GreetingCards.nameDay(occasion)?.let(GreetingTexts::hasLetter) == true }
    var kind by rememberSaveable(occasion.id) { mutableStateOf(kinds.first()) }
    var name by rememberSaveable(occasion.id) { mutableIntStateOf(0) }
    val clean = GreetingCards.sanitizeLine(line.text.toString())
    val card = remember(occasion, season, date, url, kind, name, clean, context) {
        GreetingTexts.card(context, season?.takeIf { kind == GreetingKind.HOLIDAY } ?: occasion, date, url, kind, name, clean)
    } ?: return
    // Празните знаци (поставен нов ред) стават интервал; непозволените (емоджита, символи) не се приемат.
    val input = remember { limitedInput(GreetingCards.MAX_LINE, map = { if (it.isWhitespace()) ' ' else it }, keep = GreetingCards::isAllowed) }
    Column(modifier.fillMaxWidth().imePadding().padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            Modifier.weight(1f, fill = false).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(R.string.greeting_composer_title), style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth().semantics { heading() },
            )
            Text(
                stringResource(R.string.greeting_composer_text), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(),
            )
            if (kinds.size > 1) {
                ConnectedButtonGroup(kinds, kind, { kind = it }, Modifier.fillMaxWidth()) { option, _ ->
                    val label = when {
                        option == GreetingKind.NAME_DAY -> R.string.greeting_kind_name_day
                        season != null -> R.string.greeting_kind_season
                        else -> R.string.greeting_kind_holiday
                    }
                    Text(stringResource(label))
                }
            }
            GreetingPreview(card)
            if (kind == GreetingKind.NAME_DAY && names.isNotEmpty()) NameChips(names, name, letter) { name = it }
            OutlinedTextField(
                state = line,
                inputTransformation = input,
                label = { Text(stringResource(R.string.greeting_line_label)) },
                placeholder = { Text(stringResource(R.string.greeting_line_placeholder)) },
                supportingText = {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.greeting_line_support), Modifier.weight(1f))
                        Text("${line.text.length}/${GreetingCards.MAX_LINE}")
                    }
                },
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        // Извън превъртането: прегледът е голям, а „Сподели“ е винаги под ръка.
        Button(onClick = { onShare(card, kind) }, enabled = !busy, modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth().heightIn(min = 48.dp)) {
            if (busy) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Icon(Icons.Outlined.Share, null, Modifier.size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.greeting_share))
        }
    }
}

/** Чие име е на картичката: избраното сменя буквата ([letter]) или — при два слети дни — текста; дългият списък се плъзга. */
@Composable
private fun NameChips(names: List<String>, selected: Int, letter: Boolean, onSelect: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            stringResource(if (letter) R.string.greeting_letter else R.string.greeting_name_choice), style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            names.forEachIndexed { i, name ->
                FilterChip(
                    selected = i == selected, onClick = { onSelect(i) }, label = { Text(name) }, colors = appFilterChipColors(),
                    modifier = Modifier.semantics { role = Role.RadioButton },
                )
            }
        }
    }
}

/** Умалената картичка — точно това, което ще се сподели. За екранния четец — текстът ѝ. */
@Composable
private fun GreetingPreview(card: ShareCard.Greeting) {
    val texts = listOf(card.line, card.wish, card.fact, card.names).filter { it.isNotBlank() }.joinToString(". ") { it.trimEnd('.') }
    val description = stringResource(R.string.greeting_preview_cd, card.title.replace('\n', ' '), texts)
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val width = previewWidth(maxWidth)
        val height = width * (card.format.heightPx.toFloat() / card.format.widthPx)
        val shape = RoundedCornerShape(16.dp)
        val screen = LocalDensity.current
        Box(
            Modifier.size(width, height).clip(shape).border(1.dp, Brand.Gold.copy(alpha = 0.6f), shape)
                .clearAndSetSemantics { contentDescription = description },
        ) {
            // Цялата карта (360 картови dp) в [width]: по-малка плътност, без мащаб на шрифта.
            val scaled = remember(screen, width, card.format) { Density(screen.density * width.value / card.format.widthDp.value, 1f) }
            CompositionLocalProvider(LocalDensity provides scaled) {
                Box(Modifier.requiredSize(card.format.widthDp, card.format.heightDp)) { ShareCardContent(card, photo = null) }
            }
        }
    }
}

/** Около 4/5 от ширината на телефон (текстът се чете), но не повече от 300 dp на таблет. */
private fun previewWidth(available: Dp): Dp = (available * 0.82f).coerceIn(minOf(available, 160.dp), 300.dp)
