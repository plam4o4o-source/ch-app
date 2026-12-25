package org.chyavorec.app.ui.screens.my

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.theme.AppMotion
import java.time.LocalDate

/*
 * Вълна 42 „hub“: трите раздела на „Моето“ за влезлия читател — „Днес“ (какво чака сега), „Четене“
 * (списъкът, прочетеното, целта, значките) и „Профил“ (данните, известията, членството, изходът).
 * Картите и превключвателят „Библиотека“ / „Читалище“ стоят над тях за всеки раздел. Редът с
 * разделите върви със съдържанието, а стигне ли горния край, остава под лентата (под малката карта,
 * [HubMiniCardState.tabsShift]). Сменят се само с докосване — плъзгането встрани е за картите.
 */

/** Разделите — в реда, в който стоят. */
internal enum class HubTab(@StringRes val title: Int) {
    TODAY(R.string.hub42_tab_today),
    READING(R.string.hub42_tab_reading),
    PROFILE(R.string.hub42_tab_profile),
}

/**
 * Избраният раздел и денят, в който е избран: пази се при завъртане и при връщане в „Моето“, а в
 * нов ден пак е „Днес“ ([onDay]).
 */
@Stable
internal class HubTabState(tab: HubTab, private var day: LocalDate) {
    var tab by mutableStateOf(tab)
        private set

    fun select(tab: HubTab, today: LocalDate) {
        this.tab = tab
        day = today
    }

    /** Екранът се показва в деня [today] — друг ден започва от „Днес“. */
    fun onDay(today: LocalDate) {
        if (day != today) select(HubTab.TODAY, today)
    }

    companion object {
        fun save(state: HubTabState): List<String> = listOf(state.tab.name, state.day.toString())

        /** Запазеното състояние, отворено в деня [today] (нечетимо — „Днес“). */
        fun restore(saved: List<String>, today: LocalDate): HubTabState {
            val tab = HubTab.entries.firstOrNull { it.name == saved.getOrNull(0) } ?: HubTab.TODAY
            val day = runCatching { LocalDate.parse(saved.getOrNull(1).orEmpty()) }.getOrDefault(today)
            return HubTabState(tab, day).apply { onDay(today) }
        }
    }
}

@Composable
internal fun rememberHubTabs(): HubTabState {
    val clock = LocalAppContainer.current.clock
    val state = rememberSaveable(saver = Saver(save = { HubTabState.save(it) }, restore = { HubTabState.restore(it, clock.today()) })) {
        HubTabState(HubTab.TODAY, clock.today())
    }
    // Връщане в приложението на другия ден (полунощ, докато екранът е отворен, не сменя раздела под пръста).
    LifecycleEventEffect(Lifecycle.Event.ON_START) { state.onDay(clock.today()) }
    return state
}

/**
 * Редът с трите раздела (Material 3). Непрозрачен е и е над съдържанието — когато остане горе,
 * то минава под него. При едър шрифт надписите се смаляват, вместо да се пренасят.
 */
@Composable
internal fun HubTabRow(selected: HubTab, mini: HubMiniCardState, onSelect: (HubTab) -> Unit, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.titleSmall
    PrimaryTabRow(
        selectedTabIndex = selected.ordinal,
        modifier = mini.tabs.zIndex(1f).graphicsLayer { translationY = mini.tabsShift }.then(modifier).fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        HubTab.entries.forEach { tab ->
            Tab(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                text = {
                    val color = LocalContentColor.current
                    BasicText(
                        stringResource(tab.title), style = style, color = { color }, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis,
                        autoSize = TextAutoSize.StepBased(minFontSize = style.fontSize * 0.6f, maxFontSize = style.fontSize),
                    )
                },
            )
        }
    }
}

/**
 * Съдържанието на избрания раздел с кратко преливане (без движение встрани; при намалено движение —
 * веднага). Поне толкова високо, колкото се вижда под реда с разделите: при смяна към кратък раздел
 * редът остава на мястото си, вместо страницата да подскочи.
 */
@Composable
internal fun HubTabContent(
    selected: HubTab,
    mini: HubMiniCardState,
    spacing: Arrangement.Vertical,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(HubTab) -> Unit,
) {
    val reduced = rememberReducedMotion()
    val saved = rememberSaveableStateHolder()
    AnimatedContent(
        selected,
        modifier = modifier.fillMaxWidth().layout { measurable, constraints ->
            val p = measurable.measure(constraints)
            layout(p.width, maxOf(p.height, mini.roomBelowTabs)) { p.place(0, 0) }
        },
        contentAlignment = Alignment.TopCenter,
        transitionSpec = {
            if (reduced) EnterTransition.None togetherWith ExitTransition.None using null
            else fadeIn(tween(AppMotion.ShortMs, delayMillis = AppMotion.StaggerMs)) togetherWith fadeOut(tween(AppMotion.QuickMs)) using
                SizeTransform(clip = false) { _, _ -> snap() }
        },
        label = "hub-tab",
    ) { tab ->
        saved.SaveableStateProvider(tab.name) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = spacing) { content(tab) }
        }
    }
}
