package org.chyavorec.app.ui.screens.my

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import org.chyavorec.app.ui.components.AppAlertDialog
import org.chyavorec.app.ui.components.AppButton
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.AppOutlinedButton
import org.chyavorec.app.ui.components.ButtonIcon
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.focusFrame
import org.chyavorec.app.ui.components.limitedInput
import org.chyavorec.app.ui.components.sharedTransitionsActive
import org.chyavorec.app.ui.components.InfoBanner
import org.chyavorec.app.ui.components.LivingShevitsa
import org.chyavorec.app.ui.components.ShevitsaPalettes
import androidx.compose.ui.text.TextStyle
import org.chyavorec.app.ui.components.sharedBoundsKey
import android.app.Activity
import android.view.WindowManager
import android.content.Context
import android.provider.Settings
import android.view.Window
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import org.chyavorec.app.ui.components.OnDarkSurfaceStatuses
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import kotlinx.coroutines.launch
import org.chyavorec.app.ui.components.rememberReducedMotion
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.DemoBanner
import org.chyavorec.app.ui.components.Emblem
import org.chyavorec.app.ui.components.LinearBarcode
import org.chyavorec.app.ui.components.MembershipPill
import org.chyavorec.app.ui.components.OrnamentFrame
import org.chyavorec.app.ui.components.QrCodeView
import org.chyavorec.app.ui.components.SecureScreen
import org.chyavorec.app.ui.components.SyncStamp
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.SystemBarIcons
import org.chyavorec.data.repository.AuthState
import org.chyavorec.data.catalog.PersonalShevitsa
import org.chyavorec.data.catalog.ReadingYear
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.ui.semantics.contentDescription
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.Month
import org.chyavorec.data.repository.SelfCardRepository
import org.chyavorec.data.repository.SelfCardSave
import org.chyavorec.domain.model.MembershipEvaluator
import org.chyavorec.domain.model.MembershipStatus

/** Данните, показвани върху картата. [verified] = идват от библиотечната система. */
data class CardData(
    val holder: String,
    val number: String,
    val barcode: String,
    val status: MembershipStatus?,
    val verified: Boolean,
)

@Composable
private fun rememberCardData(vm: AccountViewModel): CardData? {
    val auth by vm.authState.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val self by vm.selfCard.collectAsStateWithLifecycle()
    val today = LocalAppContainer.current.clock.today()
    val p = profile.data
    return when {
        auth is AuthState.SignedIn && p != null -> CardData(
            holder = p.fullName, number = p.cardNumber,
            barcode = p.membership?.barcodePayload ?: p.cardNumber,
            // Изтеклата по дата карта не е „Активно“ (и когато данните са запазени отпреди).
            status = p.membership?.let { MembershipEvaluator.effectiveStatus(it, today) }, verified = true,
        )
        self != null -> CardData(self!!.holderName, self!!.cardNumber, self!!.cardNumber, null, verified = false)
        else -> null
    }
}

/** Месецът на „Твоята шевица“ върху картата: декември — тази година, януари — току-що отминалата. */
internal fun cardBandYear(today: LocalDate): Int? = when (today.month) {
    Month.DECEMBER -> today.year
    Month.JANUARY -> today.year - 1
    else -> null
}

/**
 * Годината за лентата на картата ([cardBandYear]) — само за влязъл читател с книги през нея.
 * От паметта на „Моето“ ([ReadingYearMemo]) или от кешираната история (без мрежа), извън главната
 * нишка; изчислената година остава в паметта за историята и следващото отваряне.
 */
class CardBandViewModel(private val c: AppContainer) : ViewModel() {
    private val _band = MutableStateFlow<ReadingYear.Summary?>(null)
    val band: StateFlow<ReadingYear.Summary?> = _band.asStateFlow()

    init {
        viewModelScope.launch {
            if (c.authRepository.state.value is AuthState.Unknown) c.authRepository.restore()
            combine(c.authRepository.state, c.libraryRepository.historyVersion) { a, _ -> a }.collectLatest { a ->
                val year = cardBandYear(c.clock.today())
                if (a !is AuthState.SignedIn || year == null) {
                    _band.value = null
                    return@collectLatest
                }
                _band.value = withContext(Dispatchers.Default) {
                    try {
                        val version = c.libraryRepository.historyVersion.value
                        c.readingYears.get(version, year) ?: c.libraryRepository.cachedHistory()?.data?.takeIf { it.isNotEmpty() }?.let { history ->
                            ReadingYear.compute(history, readingBooks(c, history), year, c.clock.zone())?.also { c.readingYears.put(version, listOf(it)) }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        null
                    }
                }
            }
        }
    }
}

@Composable
private fun cardBandViewModel(): CardBandViewModel = appViewModel(key = "card-band") { CardBandViewModel(it) }

/** Ключ на shared element прехода „карта → карта на цял екран“ (и примерната карта → плочката на „Моето“, виж SampleCardPreview). */
internal const val LIBRARY_CARD_KEY = "library-card"

/**
 * Рамката на картата (размер ID-1, мастилено-бордо градиент, златен кант) — обща за двете страни.
 * Отдолу нагоре: градиентът, „живата шевица“ (приглушени конци със сноп светлина),
 * холографското фолио по наклона и съдържанието (баркодът е на бял фон над фолиото).
 * Шевицата и фолиото са в свои слоеве: наклонът прерисува само фолиото. [motion] — общ
 * наклон и „тъкане“ (на цял екран — за лицето и гърба); без него картата има свои.
 */
@Composable
private fun CardFrame(modifier: Modifier, large: Boolean, motion: CardMotion?, content: @Composable ColumnScope.() -> Unit) {
    val m = if (motion != null) motion else rememberCardMotion()
    Box(
        modifier
            .wakesTilt(m.tilt)
            .fillMaxWidth()
            .cardProportions()
            .shadow(12.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Brand.Ink, Color(0xFF3A1A18), Brand.Burgundy))),
        // Минималната височина (пропорциите) стига и до съдържанието — за разтягащите Spacer-и.
        propagateMinConstraints = true,
    ) {
        LivingShevitsa(ShevitsaPalettes.card, Modifier.matchParentSize(), cell = if (large) 3.dp else 2.4.dp, intensity = 0.9f, budget = m.budget)
        CardFoilLayer(m.tilt, Modifier.matchParentSize())
        Box(Modifier.matchParentSize().padding(2.dp).border(1.dp, Brand.Gold.copy(alpha = 0.45f), RoundedCornerShape(18.dp)))
        // На цял екран — и шевица по ъглите (ненатрапчива златна рамка).
        if (large) OrnamentFrame(Modifier.matchParentSize().padding(6.dp))
        // Пропорциите на картата се пазят: мащабът на шрифта вътре е ограничен до 1.3×.
        // Ако и така текстът не се събира (тесен екран), картата расте надолу — не реже текста.
        val density = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, fontScale = density.fontScale.coerceAtMost(1.3f)),
            LocalCardTilt provides m.tilt,
        ) {
            Column(Modifier.fillMaxWidth().padding(if (large) 24.dp else 18.dp), content = content)
        }
    }
}

/**
 * Пропорциите на ID-1 (85.6 × 54 мм) като МИНИМАЛНА височина спрямо ширината: картата
 * изглежда като истинска, но ако съдържанието е по-високо, расте с него (без рязане).
 */
private fun Modifier.cardProportions() = layout { measurable, constraints ->
    if (!constraints.hasBoundedWidth) {
        val p = measurable.measure(constraints)
        return@layout layout(p.width, p.height) { p.place(0, 0) }
    }
    var width = constraints.maxWidth
    var minHeight = (width / CARD_RATIO).roundToInt()
    // Ниско място (хоризонтално, на цял екран) — пропорциите по височината, както aspectRatio.
    if (constraints.hasBoundedHeight && minHeight > constraints.maxHeight) {
        minHeight = constraints.maxHeight
        width = (minHeight * CARD_RATIO).roundToInt().coerceAtMost(constraints.maxWidth)
    }
    // Без горна граница: разтягащите Spacer-и вътре делят само пропорционалната височина.
    val placeable = measurable.measure(Constraints(minWidth = width, maxWidth = width, minHeight = minHeight))
    val w = width.coerceIn(constraints.minWidth, constraints.maxWidth)
    layout(w, placeable.height.coerceIn(constraints.minHeight, constraints.maxHeight)) { placeable.place((w - width) / 2, 0) }
}

/** Размерът ID-1 на банковите и библиотечните карти: 85.6 × 54 мм. */
private const val CARD_RATIO = 1.586f

/** Бодът на „Твоята шевица“ върху картата — двойният на шевицата на фона на цял екран (3 dp). */
private val BAND_CELL = 6.dp

/**
 * Дигитална читателска карта — оформена като истинска библиотечна карта (лице с баркод).
 * [band] — годината на читателя: лентата „Твоята шевица“ като подгъв над баркода (декември–януари,
 * вж. [CardBandViewModel]) — само на цял екран ([large]); на малката карта бодовете биха били шум.
 * Неподвижна — картата в покой не рисува кадри.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LibraryCard(
    data: CardData,
    modifier: Modifier = Modifier,
    large: Boolean = false,
    motion: CardMotion? = null,
    band: ReadingYear.Summary? = null,
) {
    CardFrame(modifier, large, motion) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Emblem(if (large) 44.dp else 34.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.card_library_line), color = Brand.GoldLight, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(stringResource(R.string.org_short), color = Brand.Parchment, fontFamily = Cormorant, fontSize = if (large) 20.sp else 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        // С подгъва картата е по-висока от пропорциите — името пак не опира в заглавката.
        if (large && band != null) Spacer(Modifier.height(10.dp))
        Spacer(Modifier.weight(1f))
        EmbossedText(data.holder.ifBlank { "—" }, Brand.Parchment, TextStyle(fontFamily = Cormorant, fontSize = if (large) 28.sp else 22.sp))
        // Номерът не се съкращава: ако до него няма място за статуса, той минава на нов ред.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            EmbossedText(
                stringResource(R.string.reader_number, data.number), Brand.GoldLight, MaterialTheme.typography.labelMedium,
                Modifier.align(Alignment.CenterVertically),
            )
            data.status?.let { OnDarkSurfaceStatuses { MembershipPill(it) } }
        }
        if (large && band != null) {
            // „Твоята шевица“ — подгъв над баркода, с бод двойно по-едър от шевицата на фона; не опира
            // в белия фон на баркода (тихите му зони остават чисти). За екранния четец — с годината.
            val label = stringResource(R.string.card_band_cd, band.year)
            Spacer(Modifier.height(10.dp))
            PersonalBandStrip(
                band,
                Modifier.align(Alignment.CenterHorizontally).widthIn(max = BAND_CELL * PersonalShevitsa.COLUMNS)
                    .semantics { contentDescription = label },
            )
            Spacer(Modifier.height(8.dp))
        } else {
            Spacer(Modifier.height(8.dp))
        }
        Surface(color = Color.White, shape = MaterialTheme.shapes.extraSmall) {
            LinearBarcode(
                data.barcode,
                description = stringResource(R.string.card_barcode_desc, data.number),
                height = if (large) 70.dp else 44.dp,
                modifier = Modifier.padding(vertical = 6.dp),
            )
        }
    }
}

/**
 * Гърбът на картата: номерът едро (за диктуване или ръчно въвеждане на гишето),
 * името на читателя и библиотеката.
 */
@Composable
internal fun LibraryCardBack(data: CardData, modifier: Modifier = Modifier, large: Boolean = false, motion: CardMotion? = null) {
    CardFrame(modifier, large, motion) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Emblem(if (large) 32.dp else 26.dp)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.card_library_line), color = Brand.GoldLight, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.weight(1f))
        Text(stringResource(R.string.profile_reader_number), color = Brand.GoldLight, style = MaterialTheme.typography.labelMedium)
        // Дългите номера (до 32 знака) се смаляват, за да останат на един ред.
        val numberSize = when {
            data.number.length > 18 -> if (large) 22.sp else 18.sp
            data.number.length > 11 -> if (large) 30.sp else 24.sp
            else -> if (large) 44.sp else 34.sp
        }
        EmbossedText(data.number, Brand.Parchment, TextStyle(fontFamily = FontFamily.Monospace, fontSize = numberSize, letterSpacing = 2.sp))
        Spacer(Modifier.height(6.dp))
        EmbossedText(data.holder.ifBlank { "—" }, Brand.Parchment, TextStyle(fontFamily = Cormorant, fontSize = if (large) 24.sp else 20.sp))
        Spacer(Modifier.weight(1f))
        Text(
            stringResource(R.string.org_library_name), color = Brand.Parchment.copy(alpha = 0.8f),
            style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun CardScreen(onBack: () -> Unit, onFullscreen: () -> Unit, onLogin: () -> Unit) {
    // Баркодът на картата не бива да остава в „Скорошни“ и в снимки на екрана.
    SecureScreen()
    val vm = accountViewModel()
    val data = rememberCardData(vm)
    val auth by vm.authState.collectAsStateWithLifecycle()
    val caps by vm.capabilities.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    var editing by rememberSaveable { mutableStateOf(false) }
    var confirmRemove by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    Scaffold(topBar = { BackTopBar(stringResource(R.string.my_card), onBack) }) { padding ->
        Column(
            // Формата за карта — над клавиатурата (полетата и „Запази“ се превъртат до видимо).
            Modifier.padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(ScreenGutter).widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DemoBanner(vm.isDemo && data?.verified == true)
            if (data == null || editing) {
                SelfCardForm(
                    initialNumber = data?.takeIf { !it.verified }?.number.orEmpty(),
                    initialName = data?.takeIf { !it.verified }?.holder.orEmpty(),
                    onSave = { n, name, done ->
                        vm.saveSelfCard(n, name) { result ->
                            done(result)
                            if (result == SelfCardSave.SAVED) {
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                editing = false
                            }
                        }
                    },
                    onCancel = if (data != null) ({ editing = false }) else null,
                )
                if (caps?.login == true && auth !is AuthState.SignedIn) {
                    AppOutlinedButton(onClick = onLogin, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.card_login_instead)) }
                }
            } else {
                // Картата „прелита“ към екрана на цял екран (общи граници, виж CardFullscreen).
                LibraryCard(data, Modifier.sharedBoundsKey(LIBRARY_CARD_KEY).clickable(onClick = onFullscreen))
                AppButton(onClick = onFullscreen, modifier = Modifier.fillMaxWidth(), prominent = true) {
                    ButtonIcon(Icons.Outlined.Fullscreen); Text(stringResource(R.string.card_show))
                }
                if (data.verified) {
                    SyncStamp(profile.syncedAt)
                } else {
                    InfoBanner(Icons.Outlined.Info, stringResource(R.string.card_self_note))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppOutlinedButton(onClick = { editing = true }, modifier = Modifier.weight(1f)) {
                            ButtonIcon(Icons.Outlined.Edit); Text(stringResource(R.string.action_edit))
                        }
                        AppOutlinedButton(onClick = { confirmRemove = true }, modifier = Modifier.weight(1f)) {
                            ButtonIcon(Icons.Outlined.Delete); Text(stringResource(R.string.action_remove))
                        }
                    }
                }
                Text(stringResource(R.string.card_usage_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                // Картата и от бързите настройки — веднъж, само когато вече има карта.
                CardTilePrompt()
            }
        }
    }
    if (confirmRemove) {
        AppAlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(stringResource(R.string.card_remove_title)) },
            confirmButton = { TextButton(onClick = { confirmRemove = false; vm.removeSelfCard() }) { Text(stringResource(R.string.action_remove)) } },
            dismissButton = { TextButton(onClick = { confirmRemove = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun SelfCardForm(
    initialNumber: String,
    initialName: String,
    onSave: (String, String, (SelfCardSave) -> Unit) -> Unit,
    onCancel: (() -> Unit)?,
) {
    val number = rememberTextFieldState(initialNumber)
    val name = rememberTextFieldState(initialName)
    // Номерът, отхвърлен при запазване: грешката се вижда, докато не бъде поправен.
    var invalidFor by rememberSaveable { mutableStateOf<String?>(null) }
    val invalid = invalidFor != null && invalidFor == number.text.toString()
    // Записът не е станал (пълна памет, заето хранилище) — до следващото „Запази“.
    var failed by rememberSaveable { mutableStateOf(false) }
    // Знаците на Code 39 (главни букви), до 32; името — до 80.
    val numberInput = remember { limitedInput(32, map = Char::uppercaseChar, keep = { it in SelfCardRepository.CODE39_CHARS }) }
    val nameInput = remember { limitedInput(80) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.card_add_title), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        Text(stringResource(R.string.card_add_text), style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            state = number,
            inputTransformation = numberInput,
            label = { Text(stringResource(R.string.card_number_label)) },
            supportingText = { Text(stringResource(if (invalid) R.string.card_number_invalid else R.string.card_number_hint)) },
            isError = invalid,
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, keyboardType = KeyboardType.Ascii, autoCorrectEnabled = false),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            state = name, inputTransformation = nameInput,
            label = { Text(stringResource(R.string.card_name_label)) }, lineLimits = TextFieldLineLimits.SingleLine, modifier = Modifier.fillMaxWidth(),
        )
        if (failed) {
            Text(
                stringResource(R.string.card_save_failed), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (onCancel != null) AppOutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_cancel)) }
            AppButton(
                onClick = {
                    val n = number.text.toString()
                    onSave(n, name.text.toString()) { result ->
                        invalidFor = n.takeIf { result == SelfCardSave.INVALID }
                        failed = result == SelfCardSave.FAILED
                    }
                },
                enabled = number.text.isNotBlank(),
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

/**
 * Карта на цял екран за сканиране на гишето: яркостта плавно се вдига до
 * максимум, екранът не заспива, баркод + QR. Картата „влиза“ с 3D обръщане, а
 * докосване я обръща към гърба (номерът едро). При намалено движение — без анимации.
 */
@Composable
fun CardFullscreen(onClose: () -> Unit) {
    SecureScreen()
    // Белият фон (за четеца на баркода) — тъмни икони в лентите и при тъмна тема.
    SystemBarIcons(darkStatusBackground = false, darkNavigationBackground = false)
    val vm = accountViewModel()
    val data = rememberCardData(vm)
    val band by cardBandViewModel().band.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val reduced = rememberReducedMotion()
    // При shared element прехода картата „долита“ от предишния екран — без 3D влизане.
    val shared = sharedTransitionsActive()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val window = remember(context) { (context as? Activity)?.window }

    // Яркост: от текущата към максимална за ~0,3 s вместо рязък скок.
    val brightness = remember { Animatable(initialBrightness(context, window)) }
    DisposableEffect(window) {
        val old = window?.attributes?.screenBrightness
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.let {
                it.attributes = it.attributes.apply { screenBrightness = old ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE }
                it.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }
    LaunchedEffect(window) {
        val w = window ?: return@LaunchedEffect
        launch {
            snapshotFlow { brightness.value }.collect { v ->
                w.attributes = w.attributes.apply { screenBrightness = v }
            }
        }
        if (reduced) {
            brightness.snapTo(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL)
        } else {
            brightness.animateTo(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL, tween(AppMotion.MediumMs, easing = LinearEasing))
        }
    }

    // Влизане (90° → 0°) веднъж; обръщане 0° ↔ 180° при докосване. Оцеляват при завъртане.
    var entered by rememberSaveable { mutableStateOf(false) }
    var showBack by rememberSaveable { mutableStateOf(false) }
    val entry = remember { Animatable(if (entered || reduced || shared) 0f else 90f) }
    val flip = remember { Animatable(if (showBack) 180f else 0f) }
    val backVisible by remember { derivedStateOf { entry.value + flip.value > 90f } }
    val hasCard = data != null
    LaunchedEffect(hasCard) {
        if (!hasCard || entered) return@LaunchedEffect
        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        if (reduced || shared) entry.snapTo(0f) else entry.animateTo(0f, tween(AppMotion.MediumMs, easing = FastOutSlowInEasing))
        entered = true
    }
    val flipLabel = stringResource(R.string.card_flip)
    val flipInteraction = remember { MutableInteractionSource() }

    Box(Modifier.fillMaxSize().background(Color.White)) {
        AppIconButton(
            Icons.Outlined.Close, stringResource(R.string.action_close),
            onClick = onClose, modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 8.dp, end = 12.dp), tint = Color.Black,
        )
        if (data == null) return@Box
        // Наклонът и шевицата — общи за лицето и гърба: обръщането не ги започва отначало.
        val motion = rememberCardMotion()
        BoxWithConstraints(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            val landscape = maxWidth > maxHeight
            val content: @Composable () -> Unit = {
                Box(
                    Modifier
                        .widthIn(max = 520.dp)
                        .sharedBoundsKey(LIBRARY_CARD_KEY)
                        .graphicsLayer {
                            rotationY = entry.value + flip.value
                            cameraDistance = 12f * density
                        }
                        .focusFrame(flipInteraction, MaterialTheme.shapes.medium)
                        .clickable(
                            interactionSource = flipInteraction,
                            indication = null,
                            onClickLabel = flipLabel,
                            role = Role.Button,
                        ) {
                            showBack = !showBack
                            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            val target = if (showBack) 180f else 0f
                            scope.launch {
                                if (reduced) flip.snapTo(target) else flip.animateTo(target, tween(AppMotion.MediumMs + AppMotion.QuickMs, easing = FastOutSlowInEasing))
                            }
                        },
                ) {
                    if (backVisible) {
                        // Гърбът е завъртян още 180°, за да не се чете огледално.
                        LibraryCardBack(data, Modifier.graphicsLayer { rotationY = 180f }, large = true, motion = motion)
                    } else {
                        LibraryCard(data, large = true, motion = motion, band = band)
                    }
                }
            }
            if (landscape) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Box(Modifier.weight(1.4f)) { content() }
                    QrCodeView(data.barcode, stringResource(R.string.card_qr_desc), Modifier.weight(0.6f).aspectRatio(1f))
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(28.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        content()
                        Text(stringResource(R.string.card_flip_hint), style = MaterialTheme.typography.bodySmall, color = Color(0xFF5A4D3D))
                    }
                    QrCodeView(data.barcode, stringResource(R.string.card_qr_desc), Modifier.size(200.dp))
                    Text(data.number, fontFamily = FontFamily.Monospace, fontSize = 22.sp, color = Color.Black)
                }
            }
        }
    }
}

/** Текущата яркост (0..1): тази на прозореца, ако е зададена, иначе системната. */
private fun initialBrightness(context: Context, window: Window?): Float {
    val own = window?.attributes?.screenBrightness ?: -1f
    if (own >= 0f) return own.coerceIn(0f, 1f)
    val system = runCatching { Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS) }.getOrNull()
    return ((system ?: 128) / 255f).coerceIn(0.05f, 1f)
}
