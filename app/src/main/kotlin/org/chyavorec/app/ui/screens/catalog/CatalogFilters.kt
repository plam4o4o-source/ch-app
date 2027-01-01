package org.chyavorec.app.ui.screens.catalog

import org.chyavorec.app.ui.components.AppButton
import org.chyavorec.app.ui.theme.AppSpacing
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import org.chyavorec.app.ui.components.AppBottomSheet
import org.chyavorec.app.ui.components.rememberExpandedSheetState
import org.chyavorec.app.ui.components.appFilterChipColors
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.RangeSliderState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import org.chyavorec.app.util.rememberDataLabels
import org.chyavorec.app.util.UdcLabels
import org.chyavorec.domain.model.CatalogQuery

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun FiltersSheet(state: CatalogUiState, onDismiss: () -> Unit, onChange: ((CatalogQuery) -> CatalogQuery) -> Unit, onClear: () -> Unit) {
    val facets = state.facets ?: return
    val q = state.query
    AppBottomSheet(onDismissRequest = onDismiss, sheetState = rememberExpandedSheetState()) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.Sheet).padding(bottom = 32.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.catalog_filters), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f).semantics { heading() })
                TextButton(onClick = onClear, enabled = q.hasFilters) { Text(stringResource(R.string.action_clear_filters)) }
            }
            OnlyAvailableRow(q.onlyAvailable) { v -> onChange { it.copy(onlyAvailable = v) } }
            // Стойностите са от каталога (на български) — на английски се показват преведени познатите.
            val labels = rememberDataLabels()
            FacetGroup(stringResource(R.string.filter_doc_type), facets.docTypes, q.docType, label = labels::docType) { v -> onChange { it.copy(docType = v) } }
            val res = LocalResources.current
            FacetGroup(stringResource(R.string.filter_genre), facets.udcSections.map { it.toString() }, q.udcSection?.toString(),
                label = { res.getString(UdcLabels.res(it.toInt())) }) { v -> onChange { it.copy(udcSection = v?.toInt()) } }
            FacetGroup(stringResource(R.string.filter_department), facets.departments, q.department, label = labels::department) { v -> onChange { it.copy(department = v) } }
            FacetGroup(stringResource(R.string.filter_language), facets.languages, q.language, label = labels::language) { v -> onChange { it.copy(language = v) } }
            val min = facets.minYear
            val max = facets.maxYear
            if (min != null && max != null && max > min) {
                Text(stringResource(R.string.filter_year), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
                val from = (q.yearFrom ?: min).toFloat()
                val to = (q.yearTo ?: max).toFloat()
                Text("${from.toInt()} – ${to.toInt()}", style = MaterialTheme.typography.bodyMedium)
                YearRangeSlider(min, max, q.yearFrom, q.yearTo) { yearFrom, yearTo -> onChange { it.copy(yearFrom = yearFrom, yearTo = yearTo) } }
            }
            Spacer(Modifier.height(12.dp))
            AppButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), prominent = true) {
                Text(pluralStringResource(R.plurals.catalog_show_results, state.totalResults, state.totalResults))
            }
        }
    }
}

/**
 * Плъзгачът за годините във филтрите (от [min] до [max], без стъпки). Плъзгачите следват заявката
 * ([yearFrom]/[yearTo]; null — краят на обхвата), а [onChange] получава новите граници (краят на
 * обхвата — като null). Както отмененият RangeSlider(value = …): състоянието е за обхвата (ново при
 * други фасети), а стойностите му се нагласят при всяка композиция.
 */
@Composable
internal fun YearRangeSlider(min: Int, max: Int, yearFrom: Int?, yearTo: Int?, modifier: Modifier = Modifier, onChange: (Int?, Int?) -> Unit) {
    val years = min.toFloat()..max.toFloat()
    val state = remember(years) { RangeSliderState((yearFrom ?: min).toFloat(), (yearTo ?: max).toFloat(), steps = 0, trackRange = years) }
    state.startValue = (yearFrom ?: min).toFloat()
    state.endValue = (yearTo ?: max).toFloat()
    RangeSlider(
        state = state,
        onValueChange = { r -> onChange(r.start.toInt().takeIf { y -> y > min }, r.endInclusive.toInt().takeIf { y -> y < max }) },
        modifier = modifier,
    )
}

/**
 * „Само налични“: целият ред е един превключвател (TalkBack: „Само налични, превключвател,
 * изключен“), докосване и на текста превключва; поне 48 dp висок.
 */
@Composable
internal fun OnlyAvailableRow(checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.filter_only_available), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Switch(checked, onCheckedChange = null)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FacetGroup(title: String, values: List<String>, selected: String?, label: (String) -> String = { it }, onSelect: (String?) -> Unit) {
    if (values.isEmpty()) return
    val haptic = LocalHapticFeedback.current
    Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp, bottom = 6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        values.take(24).forEach { v ->
            FilterChip(
                selected == v,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onSelect(if (selected == v) null else v)
                },
                label = { Text(label(v)) },
                colors = appFilterChipColors(),
            )
        }
    }
}
