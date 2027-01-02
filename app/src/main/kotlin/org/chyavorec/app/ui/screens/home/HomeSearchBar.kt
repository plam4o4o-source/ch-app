package org.chyavorec.app.ui.screens.home

import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.ExpandedFullScreenContainedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberContainedSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.chyavorec.domain.motion.BodMotions
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.rememberBodToggle
import org.chyavorec.app.ui.components.AnimatedBod
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appViewModelWithState
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.KeepDensity
import org.chyavorec.app.ui.components.LocalTabReselect
import org.chyavorec.app.ui.components.SearchShortcutEffect
import org.chyavorec.app.ui.components.TabReselectEffect
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.app.ui.screens.search.GlobalSearchContent
import org.chyavorec.app.ui.screens.search.GlobalSearchViewModel
import org.chyavorec.app.ui.screens.search.SearchScope
import org.chyavorec.app.ui.screens.yavora.YavoraIcons
import org.chyavorec.app.ui.screens.yavora.openYavora

/**
 * Полето за търсене на „Начало“ (Material 3 SearchBar): при докосване се разгръща в цялото
 * търсене (същото съдържание като екрана [Routes.SEARCH]) над екрана; „Назад“ (и жестът с
 * предсказуемо „назад“) го прибира. Иконата за скенера остава в полето.
 *
 * Търсенето (ViewModel-ът) се създава едва при първото разгъване — не бави „Начало“.
 * Отворен резултат прибира полето веднага (иначе прозорецът остава над новия екран), а при
 * „Назад“ към „Начало“ то се разгръща отново с резултатите — без фокус и клавиатура върху
 * тях (докосване на полето ги показва). Ако междувременно е отворен друг раздел — не.
 * Прибрано с „Назад“ (или жеста), полето се изчиства — отново с подсказката.
 *
 * Разгърнато, полето остава заоблено „хапче“ (като прибраното и [org.chyavorec.app.ui.components.SearchInput] в каталога и
 * на екрана „Търсене“) върху обичайния фон — вариантът „contained“ на Material 3 1.5. Обикновеният
 * ExpandedFullScreenSearchBar от 1.5 разпъва полето в плоска заглавна лента с разделителна линия.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeSearchBar(
    navigate: (String) -> Unit,
    openExternal: (String) -> Unit,
    openLink: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // При изключени анимации (Достъпност) — без преливане на полето в цял екран.
    val reduced = rememberReducedMotion()
    // „Contained“ състояние: фонът и резултатите се появяват с преливане, полето се плъзга нагоре.
    val state = if (reduced) {
        rememberContainedSearchBarState(
            animationSpecForExpand = snap(), animationSpecForCollapse = snap(),
            animationSpecForContentFadeIn = snap(), animationSpecForContentFadeOut = snap(),
        )
    } else {
        rememberContainedSearchBarState()
    }
    val text = rememberTextFieldState()
    val scope = rememberCoroutineScope()
    var reopen by rememberSaveable { mutableStateOf(false) }
    // Показванията на другите раздели при отварянето на резултата (виж TabReselectBus.visitsElsewhere).
    var reopenVisits by rememberSaveable { mutableIntStateOf(0) }
    // Разгърнато наново след резултат: полето не взима фокуса (без клавиатура върху резултатите).
    var quiet by remember { mutableStateOf(false) }
    val tabs = LocalTabReselect.current
    // За „Търси“ от клавиатурата (запомня търсенето) — ViewModel-ът е само в разгънатото поле.
    val searchVm = remember { mutableStateOf<GlobalSearchViewModel?>(null) }
    val expanded = state.currentValue == SearchBarValue.Expanded
    fun clear() {
        if (text.text.isNotEmpty()) text.clearText()
        searchVm.value?.setScope(SearchScope.ALL)
    }

    LifecycleResumeEffect(Unit) {
        if (reopen) {
            reopen = false
            if (tabs == null || tabs.visitsElsewhere(Routes.HOME) == reopenVisits) {
                quiet = true
                scope.launch { state.animateToExpanded() }
            } else {
                // Връщане през друг раздел — търсенето е приключило.
                text.clearText()
            }
        }
        onPauseOrDispose { }
    }

    // „Начало“ се показва от началото си (докоснат общ ред на известията): търсенето е приключило — и разгънатото, и
    // оставеното зад отворен резултат, което тепърва би се върнало отгоре.
    TabReselectEffect(Routes.HOME) {
        reopen = false
        quiet = false
        if (state.targetValue == SearchBarValue.Expanded) state.animateToCollapsed()
        clear()
    }

    // Ctrl+F или „/“ от клавиатурата — полето се разгръща и взима фокуса.
    SearchShortcutEffect(Routes.HOME) {
        quiet = false
        state.animateToExpanded()
    }

    // Android 8 (API 26–27): View.clearFocus() там веднага дава фокуса на първия елемент на прозореца
    // (rootViewRequestFocus) — това е пак полето, и прибраното търсене се разгръщаше отново (системното
    // „Назад“ само скриваше и показваше клавиатурата, стрелката — също). Докато се прибира и малко след
    // това полето не взима фокус; докосване, което го разгръща отново (targetValue → Expanded), — да.
    var settling by remember { mutableStateOf(false) }
    LaunchedEffect(state) {
        var previous = state.currentValue
        snapshotFlow { state.currentValue }.collectLatest { now ->
            val collapsed = previous == SearchBarValue.Expanded && now == SearchBarValue.Collapsed
            previous = now
            if (collapsed) {
                settling = true
                delay(COLLAPSE_SETTLE_MS)
            }
            settling = false
        }
    }

    // Прибрано („Назад“, жестът, стрелката) — без старото търсене; не и при отворен резултат.
    LaunchedEffect(state) {
        snapshotFlow { state.currentValue }.collect {
            if (it == SearchBarValue.Collapsed && !reopen) clear()
        }
    }

    // Към резултат: разгънатото поле се прибира без анимация, преди да се смени екранът.
    fun leave(open: (String) -> Unit): (String) -> Unit = { target ->
        if (state.currentValue == SearchBarValue.Expanded) {
            reopen = true
            reopenVisits = tabs?.visitsElsewhere(Routes.HOME) ?: 0
            scope.launch { state.snapTo(0f) }
        }
        open(target)
    }
    val go = leave(navigate)
    val goLink = leave(openLink)

    // Разгънатото поле е отделен прозорец — с мащаба на текста от приложението (виж AppDialogs).
    val density = LocalDensity.current
    val container = LocalAppContainer.current
    // Запълненото „хапче“ и в двете състояния (по подразбиране полето е прозрачно, а цветът е
    // на контейнера — разгърнат, той става целият екран и „хапчето“ изчезва).
    val pill = MaterialTheme.colorScheme.surfaceContainerHigh
    val fieldColors = SearchBarDefaults.inputFieldColors(
        focusedContainerColor = pill, unfocusedContainerColor = pill, disabledContainerColor = pill,
    )
    val inputField = @Composable {
        KeepDensity(density) {
            SearchBarDefaults.InputField(
                searchBarState = state,
                textFieldState = text,
                onSearch = { searchVm.value?.commit() },
                colors = fieldColors,
                modifier = Modifier.focusProperties {
                    val closing = state.targetValue == SearchBarValue.Collapsed &&
                        (settling || state.currentValue == SearchBarValue.Expanded)
                    canFocus = !quiet && !closing
                },
                placeholder = { Text(stringResource(R.string.home_search_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = {
                    // Лупата става стрелка „Назад“ още с тръгването на разгъването и се връща с прибирането.
                    // Разгънатото поле е втори екземпляр: влезе ли по време на разгъването (колкото и да е напреднало —
                    // прозорецът се строи няколко кадъра), тръгва от лупата; възстановено разгънато — направо със стрелката.
                    val lens = rememberBodToggle(
                        BodMotions.Kind.SEARCH_BACK, on = state.targetValue == SearchBarValue.Expanded,
                        startOn = remember { Snapshot.withoutReadObservation { !state.isAnimating && state.progress > 0.5f } },
                    )
                    if (expanded) {
                        val back = stringResource(R.string.action_back)
                        AppIconButton(back, onClick = { scope.launch { state.animateToCollapsed() } }) { AnimatedBod(lens, back) }
                    } else {
                        AnimatedBod(lens, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                trailingIcon = {
                    if (expanded && text.text.isNotEmpty()) {
                        AppIconButton(Icons.Outlined.Clear, stringResource(R.string.action_clear), onClick = { text.clearText() })
                    } else {
                        Row {
                            // Разгънато, поканата към ЯВОРА е първият ред под полето — тук само в прибраното.
                            if (!expanded) {
                                AppIconButton(
                                    YavoraIcons.Mono, stringResource(R.string.yavora_entry),
                                    onClick = { go(Routes.YAVORA) }, tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            // Скенер на баркодове: ISBN на книга или етикет с инвентарен номер.
                            AppIconButton(
                                FolkIcons.Scan, stringResource(R.string.scan_action),
                                onClick = { go(Routes.SCAN) }, tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
            )
        }
    }

    // Докато разгънатото е показано (и по време на прехода), прибраното поле не се рисува: „хапчето“ на
    // разгънатото тръгва точно от мястото му, а фонът се появява с преливане — иначе отдолу
    // прозира второ поле. Мястото му се мери както преди (graphicsLayer не мести нищо).
    SearchBar(
        state = state, inputField = inputField,
        modifier = modifier.fillMaxWidth().graphicsLayer { alpha = if (state.currentValue == SearchBarValue.Expanded) 0f else 1f },
        colors = SearchBarDefaults.colors(containerColor = pill, inputFieldColors = fieldColors),
    )
    // Разгърнато — върху обичайния фон на екраните, полето — със същото „хапче“ най-горе.
    ExpandedFullScreenContainedSearchBar(
        state = state, inputField = inputField,
        colors = SearchBarDefaults.colors(containerColor = MaterialTheme.colorScheme.background, inputFieldColors = fieldColors),
    ) {
        KeepDensity(density) {
            val vm = appViewModelWithState(key = "home-search") { c, saved -> GlobalSearchViewModel(c, saved) }
            // Полето е източникът на текста; търсенето го следва.
            LaunchedEffect(vm) { snapshotFlow { text.text.toString() }.collect { if (it != vm.ui.value.query) vm.setQuery(it) } }
            SideEffect { searchVm.value = vm }
            LaunchedEffect(vm) { vm.refresh() }
            // Полето може да взима фокуса едва след като разгъването е свършило (и опитът на
            // SearchBar да го фокусира при отваряне е минал) — докосването му после работи.
            LaunchedEffect(Unit) {
                if (!quiet) return@LaunchedEffect
                snapshotFlow { state.currentValue }.first { it == SearchBarValue.Expanded }
                withFrameNanos { }
                quiet = false
            }
            val ui by vm.ui.collectAsStateWithLifecycle()
            val recent by vm.recent.collectAsStateWithLifecycle()
            GlobalSearchContent(
                ui, recent, vm::setScope, onCommit = { vm.commit() }, onClearRecent = vm::clearRecent, onRestoreRecent = { vm.restoreRecent(it) },
                go, openExternal, goLink,
                onRecent = { q -> text.setTextAndPlaceCursorAtEnd(q) }, onYavora = { q -> openYavora(container, q, go) },
            )
        }
    }
}

/**
 * Толкова след прибирането полето не взима фокус (виж settling): с запас над закъснението, с което
 * Material 3 маха фокуса от прибраното поле (100 ms), и над смяната на фокуса на прозорците.
 */
private const val COLLAPSE_SETTLE_MS = 500L
