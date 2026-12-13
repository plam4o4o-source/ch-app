package org.chyavorec.app.ui.screens.catalog

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.SwapVert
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
 * Бутоните с думи под търсенето в „Каталог“ (вместо иконки без надпис в лентата): подредбата
 * („Най-подходящи ▾“ — менюто с подредбите), „Филтри“ (с броя избрани) и „Полица“ (изгледът —
 * избран, когато книгите са на полица). Редът се превърта настрани, ако не се събира (едър шрифт).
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
    Row(
        modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        var sortMenu by remember { mutableStateOf(false) }
        val sortName = sortLabel(sort)
        val sortDescription = stringResource(R.string.catalog_sort_cd, sortName)
        Box {
            AssistChip(
                onClick = { sortMenu = true },
                label = { Text(sortName, maxLines = 1) },
                leadingIcon = { Icon(Icons.Outlined.SwapVert, null, Modifier.size(AssistChipDefaults.IconSize)) },
                trailingIcon = { Icon(Icons.Outlined.ArrowDropDown, null, Modifier.size(AssistChipDefaults.IconSize)) },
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
        val filters = stringResource(R.string.catalog_filters)
        val filtersDescription = if (filterCount > 0) pluralStringResource(R.plurals.catalog_filters_active, filterCount, filterCount) else filters
        // Бутон (отваря листа с филтрите), а не превключвател; с избрани филтри — в златния контейнер и с броя им.
        val c = MaterialTheme.colorScheme
        AssistChip(
            onClick = onFilters,
            label = { Text(filters, maxLines = 1) },
            leadingIcon = { Icon(Icons.Outlined.Tune, null, Modifier.size(AssistChipDefaults.IconSize)) },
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
            label = { Text(stringResource(R.string.catalog_view_shelf), maxLines = 1) },
            leadingIcon = { Icon(Icons.Outlined.ViewModule, null, Modifier.size(AssistChipDefaults.IconSize)) },
            colors = appFilterChipColors(),
        )
    }
}
