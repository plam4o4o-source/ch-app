package org.chyavorec.app.ui.screens.catalog

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewModule
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AppDropdownMenu
import org.chyavorec.app.ui.components.appFilterChipColors
import org.chyavorec.domain.model.CatalogQuery
import org.chyavorec.domain.model.CatalogSort

/** Колко филтъра са избрани (годините „от–до“ са един) — числото върху „Филтри“. */
internal fun activeFilterCount(q: CatalogQuery): Int = listOf(
    q.docType != null,
    q.department != null,
    q.language != null,
    q.udcSection != null,
    q.yearFrom != null || q.yearTo != null,
    q.onlyAvailable,
).count { it }

/** „32 резултата · 60 екземпляра“ — броят на заглавията (редовете), а екземплярите — само ако са повече. */
@Composable
internal fun catalogCountText(titles: Int, copies: Int): String {
    val count = pluralStringResource(R.plurals.catalog_count, titles, titles)
    return if (copies > titles) count + "  ·  " + pluralStringResource(R.plurals.book_copies, copies, copies) else count
}

/**
 * Как се събират трите бутона в реда (виж [controlsFit]): кои иконки остават, разстоянието между
 * бутоните и дали редът се превърта (без превъртане надписът на подредбата, ако все пак не стига,
 * се скъсява с „…“).
 */
internal data class ControlsFit(
    val shelfIcon: Boolean,
    val filtersIcon: Boolean,
    val scroll: Boolean,
    /** Стрелката „▾“ на подредбата. */
    val sortArrow: Boolean = true,
    /** Разстоянието между бутоните: 8 dp, а без иконките на „Филтри“ и „Полица“ — 6 dp. */
    val gap: Dp = ControlsGap,
)

/** Отстъпите на реда отстрани и между бутоните (по-тясно — когато иконките вече са махнати). */
private val ControlsPadding = 16.dp
private val ControlsGap = 8.dp
private val ControlsGapCompact = 6.dp

/** Отстъпите на чип по Material 3: 16 dp откъм страна без иконка, 8 + иконка 18 + 8 откъм страна с иконка. */
private val ChipSide = 16.dp
private val ChipIconSide = 8.dp + 18.dp + 8.dp

/** Запас при сравнението (закръгляне до пиксел на устройството). */
private val ControlsSlack = 2.dp

/** Надписът на подредбата се скъсява с „…“ най-много дотолкова (иначе — превъртане). */
private const val SORT_MIN_SHARE = 0.85f

/**
 * Решава подредбата на реда по истинските ширини на надписите ([sort], [filters], [shelf]; [badge] —
 * числото върху „Филтри“ или `null`) в ширината [width] (с полетата). Целта — трите бутона с пълните
 * си надписи, без превъртане: първо отпада иконката на „Полица“, после тази на „Филтри“ (и бутоните
 * се сближават на 6 dp), после стрелката „▾“ на подредбата (бутонът пак отваря менюто); едва после
 * надписът на подредбата малко се скъсява; ако и така не стига (едър шрифт) — редът се превърта.
 */
internal fun controlsFit(width: Dp, sort: Dp, filters: Dp, shelf: Dp, badge: Dp?): ControlsFit {
    val inner = width - ControlsPadding * 2 - ControlsSlack
    val filtersEnd = if (badge != null) ChipIconSide - 18.dp + badge else ChipSide
    fun fits(fit: ControlsFit, sortLabel: Dp = sort): Boolean {
        val total = ChipSide + sortLabel + (if (fit.sortArrow) ChipIconSide else ChipSide) +
            (if (fit.filtersIcon) ChipIconSide else ChipSide) + filters + filtersEnd +
            (if (fit.shelfIcon) ChipIconSide else ChipSide) + shelf + ChipSide + fit.gap * 2
        return total <= inner
    }
    val compact = ControlsFit(shelfIcon = false, filtersIcon = false, scroll = false, gap = ControlsGapCompact)
    val candidates = listOf(
        ControlsFit(shelfIcon = true, filtersIcon = true, scroll = false),
        ControlsFit(shelfIcon = false, filtersIcon = true, scroll = false),
        compact,
        compact.copy(sortArrow = false),
    )
    return candidates.firstOrNull { fits(it) }
        ?: compact.takeIf { fits(it, sortLabel = sort * SORT_MIN_SHARE) }
        ?: ControlsFit(shelfIcon = true, filtersIcon = true, scroll = true)
}

/**
 * Бутоните с думи под търсенето в „Каталог“ (вместо иконки без надпис в лентата): подредбата
 * („Най-подходящи ▾“ — менюто с подредбите), „Филтри“ (с броя избрани) и „Полица“ (изгледът —
 * избран, когато книгите са на полица). На телефон с обикновен шрифт трите се събират на ред с
 * поле 16 dp и отдясно (виж [controlsFit]: иконките отпред отпадат, ако не стигат); при едър шрифт
 * редът се превърта настрани — полетата са вътре в превъртаното (в края пак има 16 dp).
 */
@Composable
internal fun CatalogControls(
    sort: CatalogSort,
    filterCount: Int,
    shelf: Boolean,
    onSort: (CatalogSort) -> Unit,
    onFilters: () -> Unit,
    onShelf: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sortName = sortLabel(sort)
    val filters = stringResource(R.string.catalog_filters)
    val shelfName = stringResource(R.string.catalog_view_shelf)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val labelStyle = MaterialTheme.typography.labelLarge
    val badgeStyle = MaterialTheme.typography.labelSmall
    fun width(text: String, style: TextStyle): Dp = with(density) { measurer.measure(text, style, maxLines = 1).size.width.toDp() }
    BoxWithConstraints(modifier) {
        val fit = if (!constraints.hasBoundedWidth) ControlsFit(shelfIcon = true, filtersIcon = true, scroll = true) else controlsFit(
            maxWidth, width(sortName, labelStyle), width(filters, labelStyle), width(shelfName, labelStyle),
            badge = if (filterCount > 0) maxOf(16.dp, width(filterCount.toString(), badgeStyle) + 8.dp) else null,
        )
        Row(
            (if (fit.scroll) Modifier.horizontalScroll(rememberScrollState()) else Modifier.width(maxWidth))
                // Полетата — след превъртането, т.е. вътре в превъртаното съдържание (като contentPadding).
                .padding(horizontal = ControlsPadding),
            horizontalArrangement = Arrangement.spacedBy(fit.gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            var sortMenu by remember { mutableStateOf(false) }
            val sortDescription = stringResource(R.string.catalog_sort_cd, sortName)
            // Без превъртане подредбата взима остатъка: ако все пак не стига, надписът ѝ се скъсява с „…“.
            Box(if (fit.scroll) Modifier else Modifier.weight(1f, fill = false)) {
                AssistChip(
                    onClick = { sortMenu = true },
                    label = { Text(sortName, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                    // Без иконка отпред — стрелката „▾“ стига (и тя отпада, ако иначе надписът не се събира).
                    trailingIcon = if (fit.sortArrow) {
                        { Icon(Icons.Outlined.ArrowDropDown, null, Modifier.size(AssistChipDefaults.IconSize)) }
                    } else null,
                    modifier = Modifier.semantics { contentDescription = sortDescription },
                )
                AppDropdownMenu(sortMenu, onDismissRequest = { sortMenu = false }) {
                    CatalogSort.entries.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(sortLabel(s) + if (sort == s) "  ✓" else "") },
                            onClick = { onSort(s); sortMenu = false },
                        )
                    }
                }
            }
            val filtersDescription = if (filterCount > 0) pluralStringResource(R.plurals.catalog_filters_active, filterCount, filterCount) else filters
            // Бутон (отваря листа с филтрите), а не превключвател; с избрани филтри — в златния контейнер и с броя им.
            val c = MaterialTheme.colorScheme
            AssistChip(
                onClick = onFilters,
                label = { Text(filters, maxLines = 1, softWrap = false) },
                leadingIcon = if (fit.filtersIcon) {
                    { Icon(Icons.Outlined.Tune, null, Modifier.size(AssistChipDefaults.IconSize)) }
                } else null,
                trailingIcon = if (filterCount > 0) {
                    { Badge(containerColor = c.primary, contentColor = c.onPrimary) { Text(filterCount.toString()) } }
                } else null,
                colors = if (filterCount > 0) {
                    AssistChipDefaults.assistChipColors(
                        containerColor = c.primaryContainer, labelColor = c.onPrimaryContainer, leadingIconContentColor = c.onPrimaryContainer,
                    )
                } else AssistChipDefaults.assistChipColors(),
                border = if (filterCount > 0) null else AssistChipDefaults.assistChipBorder(enabled = true),
                modifier = Modifier.semantics { contentDescription = filtersDescription },
            )
            FilterChip(
                selected = shelf,
                onClick = { onShelf(!shelf) },
                label = { Text(shelfName, maxLines = 1, softWrap = false) },
                leadingIcon = if (fit.shelfIcon) {
                    { Icon(Icons.Outlined.ViewModule, null, Modifier.size(AssistChipDefaults.IconSize)) }
                } else null,
                colors = appFilterChipColors(),
            )
        }
    }
}
