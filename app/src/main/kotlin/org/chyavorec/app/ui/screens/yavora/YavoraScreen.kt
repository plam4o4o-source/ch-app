package org.chyavorec.app.ui.screens.yavora

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.data.local.YavoraConsent
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.ReadingMaxWidth
import org.chyavorec.app.ui.components.centredColumn
import org.chyavorec.app.ui.components.limitedInput
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.app.ui.theme.FolkTokens
import org.chyavorec.app.util.Formatters
import org.chyavorec.data.yavora.YavoraEngine
import java.time.LocalDate

/**
 * Разговорът с ЯВОРА. Състоянието му е в [YavoraController] (в приложението, не тук) — затова оцелява при
 * завъртане и смяна на екрана. Claude и BgGPT се споменават само ако са включени на сървъра и има връзка.
 */
@Composable
fun YavoraScreen(onBack: () -> Unit, navigate: (String) -> Unit, openLink: (String) -> Unit, openExternal: (String) -> Unit) {
    val c = LocalAppContainer.current
    val controller = c.yavora
    val ui by controller.ui.collectAsStateWithLifecycle()
    val consent by c.settings.yavoraConsent.collectAsStateWithLifecycle(initialValue = YavoraConsent())
    val online by c.connectivity.online.collectAsStateWithLifecycle(initialValue = true)
    // При отваряне и при върната връзка — кой е включен, и новото от сайта за следващите отговори.
    LaunchedEffect(controller, online) {
        if (!online) return@LaunchedEffect controller.offline()
        controller.checkReady()
        c.siteRepository.refreshSearchData()
    }
    val go by rememberUpdatedState(navigate)
    LaunchedEffect(ui.openSearch) {
        val query = ui.openSearch ?: return@LaunchedEffect
        controller.searchOpened()
        go(Routes.search(query))
    }
    val links = remember(navigate, openLink, openExternal) { YavoraLinks(navigate, openLink, openExternal) }
    YavoraContent(
        ui, consent, controller, links, today = rememberToday(), onBack = onBack,
        reportEmail = c.fallbackContacts.emails.firstOrNull().orEmpty(),
    )
}

/** Отваря разговора; с [question] (от търсенето) — и го задава. Въпросът минава през паметта, не през адреса на екрана. */
internal fun openYavora(container: AppContainer, question: String?, navigate: (String) -> Unit) {
    question?.trim()?.takeIf { it.isNotEmpty() }?.let(container.yavora::askOrKeep)
    navigate(Routes.YAVORA)
}

/** Един ред от списъка с разговора. */
private sealed interface YavoraRow {
    val key: String

    data object Greeting : YavoraRow { override val key get() = "greeting" }
    data class Message(val message: YavoraMessage) : YavoraRow { override val key get() = "m-" + message.id }
    data object Thinking : YavoraRow { override val key get() = "thinking" }
    data class Hints(val hints: List<String>, val after: Long) : YavoraRow { override val key get() = "hints-$after" }
    data class Panel(val panel: YavoraPanel) : YavoraRow {
        override val key get() = "panel-" + when (panel) {
            is YavoraPanel.Consent -> "consent-" + panel.id
            else -> panel.javaClass.simpleName
        }
    }
}

private fun rowsOf(ui: YavoraUi): List<YavoraRow> = buildList {
    add(YavoraRow.Greeting)
    ui.messages.forEach { add(YavoraRow.Message(it)) }
    if (ui.busy) add(YavoraRow.Thinking)
    val hints = YavoraSamples.of(ui)
    if (hints.isNotEmpty()) add(YavoraRow.Hints(hints, ui.messages.lastOrNull()?.id ?: 0L))
    // Предложението се появява и по-късно — щом се разбере, че е включен.
    ui.panel?.takeIf { ui.ready || it !is YavoraPanel.Offer }?.let { add(YavoraRow.Panel(it)) }
}

@Composable
internal fun YavoraContent(
    ui: YavoraUi,
    consent: YavoraConsent,
    controller: YavoraController,
    links: YavoraLinks,
    today: LocalDate,
    onBack: () -> Unit,
    reportEmail: String,
) {
    // Полето е със собствено състояние (без закъснение при писане), а недописаното е в контролера —
    // само в паметта, затова не е rememberSaveable.
    val field = remember(controller) { TextFieldState(controller.draft) }
    LaunchedEffect(field) { snapshotFlow { field.text.toString() }.collect { controller.draft = it } }
    DisposableEffect(field) { onDispose { controller.draft = field.text.toString() } }
    val keyboard = LocalSoftwareKeyboardController.current
    // Кого пита този човек — според включеното на сървъра и приетото от него.
    val engine = consent.engine(ui.available.claude)
    fun send() {
        if (controller.ask(field.text.toString())) {
            field.clearText()
            keyboard?.hide()
        }
    }
    var reporting by rememberSaveable { mutableStateOf<Long?>(null) }
    Scaffold(topBar = {
        BackTopBar(stringResource(R.string.yavora_title), onBack, actions = {
            NewTalkAction(enabled = ui.messages.isNotEmpty() || field.text.isNotEmpty()) {
                controller.reset()
                field.clearText()
            }
        })
    }) { padding ->
        Column(
            Modifier.padding(padding).consumeWindowInsets(padding).imePadding()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)).fillMaxSize(),
        ) {
            val list = rememberLazyListState()
            val rows = remember(ui) { rowsOf(ui) }
            KeepLastInView(ui, rows, list)
            KeepEndWhenShorter(list)
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth().testTag(YAVORA_LIST_TAG), state = list,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Medium),
            ) {
                itemsIndexed(rows, key = { _, r -> r.key }, contentType = { _, r -> r.javaClass }) { _, row ->
                    val modifier = Modifier.centredColumn(ReadingMaxWidth)
                    when (row) {
                        YavoraRow.Greeting -> GreetingView(engine.takeIf { ui.ready }, tryLabel = ui.messages.isEmpty(), modifier)
                        is YavoraRow.Message -> when (val m = row.message) {
                            is YavoraMessage.Question -> QuestionBubble(m.text, modifier)
                            is YavoraMessage.Local -> YavoraLocalView(m, today, links, { controller.seen(m.id) }, modifier, onAsk = { controller.ask(it) })
                            is YavoraMessage.Ai -> YavoraAiCard(m, links, { controller.seen(m.id) }, { reporting = m.id }, modifier)
                        }
                        YavoraRow.Thinking -> YavoraThinking(
                            ui.step?.let { stepLabel(it, ui.asking) } ?: stringResource(R.string.yavora_searching), dots = ui.step != null, modifier,
                        )
                        is YavoraRow.Hints -> HintChips(row.hints, { controller.ask(it) }, modifier)
                        is YavoraRow.Panel -> YavoraPanelView(row.panel, engine, controller, links, modifier)
                    }
                }
            }
            InputBar(field, engine.maxQuestion, busy = ui.busy, onSend = ::send, onStop = controller::stop)
            // Превключвателят — под полето, след приети условия; над отворената клавиатура мястото е за разговора.
            if (ui.ready && consent.agreed(ui.available.claude) && !isImeOpen()) AutoSwitch(engine, consent.auto, controller::setAuto)
            Spacer(Modifier.height(8.dp))
        }
    }
    reporting?.let { id ->
        val message = ui.messages.firstOrNull { it.id == id } as? YavoraMessage.Ai
        val close = {
            controller.reportClosed(id)
            reporting = null
        }
        if (message == null) LaunchedEffect(id) { reporting = null }
        else YavoraReportSheet(message, reportEmail, onSend = { controller.report(id, it) }, onDismiss = close)
    }
}

/**
 * Новото се вижда: нов въпрос отива най-горе, с отговора под него; стъпките, условията и отговорът на
 * изкуствения интелект — цели над полето. След завъртане и връщане нищо не се мести ([rememberSaveable]).
 */
@Composable
private fun KeepLastInView(ui: YavoraUi, rows: List<YavoraRow>, list: LazyListState) {
    val reduced = rememberReducedMotion()
    val last = ui.messages.lastOrNull()
    val moment = listOf(last?.id, ui.step != null, ui.panel?.takeIf { it !is YavoraPanel.Offer }?.javaClass?.simpleName).joinToString("|")
    var placed by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(moment) {
        if (placed == moment) return@LaunchedEffect
        val first = placed == null
        placed = moment
        if (last == null) return@LaunchedEffect list.scrollToItem(0)
        val end = ui.step != null || last is YavoraMessage.Ai || (ui.panel != null && ui.panel !is YavoraPanel.Offer)
        val target = if (end) rows.lastIndex else rows.indexOfLast { (it as? YavoraRow.Message)?.message is YavoraMessage.Question }.coerceAtLeast(0)
        if (first || reduced) list.scrollToItem(target) else list.animateScrollToItem(target)
    }
}

/**
 * Клавиатурата скъсява списъка отдолу: ако краят на разговора се е виждал, остава видим над полето.
 * Прочетеното по-нагоре не се мести.
 */
@Composable
internal fun KeepEndWhenShorter(list: LazyListState) {
    LaunchedEffect(list) {
        var height = 0
        var atEnd = false
        snapshotFlow { list.layoutInfo.viewportSize.height to list.canScrollForward }.collect { (now, forward) ->
            val shorter = height - now
            // Без прекъсваема анимация: докосване по това време не спира следенето.
            if (shorter > 0 && atEnd) list.dispatchRawDelta(shorter.toFloat()) else atEnd = !forward
            height = now
        }
    }
}

@Composable
private fun NewTalkAction(enabled: Boolean, onClick: () -> Unit) {
    val label = stringResource(R.string.yavora_new)
    // При едър шрифт надписът не се събира до заглавието — остава иконата със същото име.
    if (LocalDensity.current.fontScale > NEW_LABEL_MAX_FONT_SCALE) {
        AppIconButton(Icons.Outlined.AddComment, label, onClick = onClick, enabled = enabled)
    } else {
        TextButton(onClick = onClick, enabled = enabled, modifier = Modifier.heightIn(min = 48.dp)) { Text(label) }
    }
}

/** Поздравът стои в началото на разговора; примерите под него — само преди първия въпрос. */
@Composable
private fun GreetingView(engine: YavoraEngine?, tryLabel: Boolean, modifier: Modifier) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            YavoraAvatar(48.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.yavora_title), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
                Text(
                    if (engine != null) stringResource(R.string.yavora_subtitle_ai, engineName(engine)) else stringResource(R.string.yavora_subtitle),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(stringResource(R.string.yavora_greeting), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 12.dp))
        val muted = MaterialTheme.colorScheme.onSurfaceVariant
        if (engine != null) {
            val text = if (engine == YavoraEngine.CLAUDE) R.string.yavora_greeting_ai_claude else R.string.yavora_greeting_ai
            Text(stringResource(text, engineName(engine)), style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.padding(top = 8.dp))
        }
        if (!Formatters.isBulgarian(LocalContext.current)) {
            Text(stringResource(R.string.yavora_language_note), style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.padding(top = 8.dp))
        }
        if (tryLabel) Text(stringResource(R.string.yavora_greeting_try), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
    }
}

/** Въпросът на човека — вдясно, не по-широк от мястото за отговорите. */
@Composable
private fun QuestionBubble(text: String, modifier: Modifier) {
    val spoken = stringResource(R.string.yavora_you, text)
    Box(modifier.padding(start = 48.dp), contentAlignment = Alignment.CenterEnd) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shape = BubbleShape,
        ) {
            Text(
                text, style = MaterialTheme.typography.bodyLarge.bulgarian(),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp).semantics { contentDescription = spoken },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HintChips(hints: List<String>, onAsk: (String) -> Unit, modifier: Modifier) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        hints.forEach { h ->
            SuggestionChip(
                onClick = { onAsk(h) },
                label = { Text(h, style = MaterialTheme.typography.labelLarge.bulgarian(), modifier = Modifier.padding(vertical = 6.dp)) },
            )
        }
    }
}

/**
 * Полето за въпроса. Изпраща се с бутона, с „Изпрати“ на екранната клавиатура и с Enter на физическата.
 * Докато се отговаря, може да се пише следващият въпрос, но не и да се изпрати — на мястото на „Изпрати“ е „Спри“.
 */
@Composable
private fun InputBar(field: TextFieldState, maxLength: Int, busy: Boolean, onSend: () -> Unit, onStop: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val label = stringResource(R.string.yavora_input_label)
    TextField(
        state = field,
        placeholder = { Text(stringResource(R.string.yavora_input_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        trailingIcon = {
            if (busy) AppIconButton(Icons.Outlined.StopCircle, stringResource(R.string.yavora_stop), onClick = onStop)
            else AppIconButton(Icons.AutoMirrored.Outlined.Send, stringResource(R.string.action_send), onClick = onSend, enabled = field.text.isNotBlank())
        },
        inputTransformation = remember(maxLength) { limitedInput(maxLength, map = { if (it == '\n') ' ' else it }) },
        lineLimits = TextFieldLineLimits.MultiLine(1, INPUT_LINES),
        shape = MaterialTheme.shapes.large,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
        onKeyboardAction = { onSend() },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = cs.surfaceContainerHigh, unfocusedContainerColor = cs.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
            focusedTrailingIconColor = cs.primary, unfocusedTrailingIconColor = cs.primary,
            focusedPlaceholderColor = cs.onSurfaceVariant, unfocusedPlaceholderColor = cs.onSurfaceVariant,
        ),
        modifier = Modifier.padding(horizontal = 16.dp).centredColumn(ReadingMaxWidth).heightIn(min = 56.dp)
            .onPreviewKeyEvent { e ->
                val enter = (e.key == Key.Enter || e.key == Key.NumPadEnter) && !e.isShiftPressed
                if (enter && e.type == KeyEventType.KeyDown) onSend()
                enter
            }
            .semantics { contentDescription = label },
    )
}

/** „… се включва сам“ — изключен, отговаря само с бутона. */
@Composable
private fun AutoSwitch(engine: YavoraEngine, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.padding(horizontal = 16.dp).centredColumn(ReadingMaxWidth)
            .toggleable(value = on, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 48.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.yavora_auto, engineName(engine)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Switch(checked = on, onCheckedChange = null)
    }
}

/** Отворена ли е екранната клавиатура — прекомпозира само при отваряне и затваряне, не на всеки кадър. */
@Composable
private fun isImeOpen(): Boolean {
    val ime = WindowInsets.ime
    val density = LocalDensity.current
    val open by remember(ime, density) { derivedStateOf { ime.getBottom(density) > 0 } }
    return open
}

/** Балонът на въпроса: като картите, а ъгълът към човека е почти прав. */
private val BubbleShape = RoundedCornerShape(
    topStart = FolkTokens.RadiusCard, topEnd = FolkTokens.RadiusCard, bottomStart = FolkTokens.RadiusCard, bottomEnd = FolkTokens.PaperRadius,
)

internal const val YAVORA_LIST_TAG = "yavora-list"
private const val NEW_LABEL_MAX_FONT_SCALE = 1.3f
private const val INPUT_LINES = 4
