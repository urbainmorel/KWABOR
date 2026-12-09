package com.kwabor.android.ui.screens.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import com.kwabor.android.design.KwaborColors
import com.kwabor.android.design.KwaborSizing
import com.kwabor.android.design.KwaborSpacing
import com.kwabor.shared.domain.explore.ExplorePriceRange
import com.kwabor.shared.i18n.ExploreFilterStrings
import com.kwabor.shared.i18n.KwaborStrings
import com.kwabor.shared.presentation.explore.ExploreEventPeriod
import com.kwabor.shared.presentation.explore.ExploreFilters
import com.kwabor.shared.presentation.explore.ExploreUiState
import com.kwabor.shared.presentation.explore.parseExplorePriceRange
import com.kwabor.shared.presentation.search.SearchUiState

@Composable
internal fun ExploreScreenSheets(model: ExploreScreenUiModel, strings: KwaborStrings, actions: ExploreScreenActions) {
    val state = model.state
    if (model.showsFilters) {
        ExploreFiltersSheet(
            state = state,
            strings = strings.exploreFilters,
            onDismiss = actions.onFiltersDismiss,
            onApply = { filters ->
                actions.onFiltersDismiss()
                actions.onFiltersApplied?.invoke(state.selectedTab, filters)
            },
        )
    } else if (state.isCitySelectorOpen) {
        ExploreCitySelectorSheet(state, strings, actions)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExploreFiltersSheet(
    state: ExploreUiState,
    strings: ExploreFilterStrings,
    onDismiss: () -> Unit,
    onApply: (ExploreFilters) -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        if (state.isEventsTabSelected) {
            ExploreEventFiltersForm(state.filters.eventPeriod, strings, onApply)
        } else {
            ExplorePriceFiltersForm(state.filters.priceRange, strings, onApply)
        }
    }
}

@Composable
private fun ExploreEventFiltersForm(
    selectedPeriod: ExploreEventPeriod,
    strings: ExploreFilterStrings,
    onApply: (ExploreFilters) -> Unit,
) {
    var period by rememberSaveable { mutableStateOf(selectedPeriod) }
    ExploreFiltersForm(strings, modifier = Modifier.selectableGroup()) {
        eventPeriodItems(period, strings) { period = it }
        item {
            ExploreFilterSheetActions(
                strings = strings,
                draft = ExploreFilters(eventPeriod = period),
                onReset = { period = ExploreEventPeriod.All },
                onApply = onApply,
            )
        }
    }
}

@Composable
private fun ExplorePriceFiltersForm(
    priceRange: ExplorePriceRange,
    strings: ExploreFilterStrings,
    onApply: (ExploreFilters) -> Unit,
) {
    var minimum by rememberSaveable { mutableStateOf(priceRange.minimumXof?.toString().orEmpty()) }
    var maximum by rememberSaveable { mutableStateOf(priceRange.maximumXof?.toString().orEmpty()) }
    val draft = parseExplorePriceRange(minimum, maximum)?.let { ExploreFilters(priceRange = it) }
    ExploreFiltersForm(strings) {
        item { ExplorePriceField(minimum, strings.minimumPrice, draft == null) { minimum = it } }
        item { ExplorePriceField(maximum, strings.maximumPrice, draft == null) { maximum = it } }
        if (draft == null) {
            item { Text(strings.invalidPrice, color = MaterialTheme.colorScheme.error) }
        }
        item {
            ExploreFilterSheetActions(
                strings = strings,
                draft = draft,
                onReset = {
                    minimum = ""
                    maximum = ""
                },
                onApply = onApply,
            )
        }
    }
}

@Composable
private fun ExploreFiltersForm(
    strings: ExploreFilterStrings,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = KwaborSpacing.Xxl, vertical = KwaborSpacing.Lg),
        verticalArrangement = Arrangement.spacedBy(KwaborSpacing.Sm),
    ) {
        item { Text(strings.title, style = MaterialTheme.typography.titleLarge) }
        content()
    }
}

@Composable
private fun ExploreFilterSheetActions(
    strings: ExploreFilterStrings,
    draft: ExploreFilters?,
    onReset: () -> Unit,
    onApply: (ExploreFilters) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onReset) { Text(strings.reset) }
        Button(enabled = draft != null, onClick = { draft?.let(onApply) }) { Text(strings.apply) }
    }
}

@Composable
internal fun ExploreSearchAndFilters(
    state: ExploreUiState,
    searchState: SearchUiState,
    strings: KwaborStrings,
    actions: ExploreScreenActions,
) {
    val onFiltersOpen = actions.onFiltersOpen
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KwaborSpacing.Sm),
    ) {
        Box(modifier = Modifier.weight(1f)) {
            ExploreSearchControl(searchState, strings, actions)
        }
        if (!searchState.isActive && !state.isPlacesTabSelected && onFiltersOpen != null) {
            ExploreFilterButton(state.filters.isActive, strings, onFiltersOpen)
        }
    }
}

@Composable
private fun ExploreFilterButton(isActive: Boolean, strings: KwaborStrings, onClick: () -> Unit) {
    val color = if (isActive) KwaborColors.SelectionSurface else MaterialTheme.colorScheme.surface
    val label = if (isActive) strings.exploreFilters.active else strings.exploreFilters.title
    val outline = if (isActive) {
        Modifier.border(KwaborSizing.Hairline, MaterialTheme.colorScheme.outline, CircleShape)
    } else {
        Modifier
    }
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(KwaborSizing.MinimumAccessibleTouchTarget)
            .background(color, CircleShape)
            .then(outline),
    ) {
        Icon(Icons.Filled.Tune, contentDescription = label)
    }
}

private fun LazyListScope.eventPeriodItems(
    period: ExploreEventPeriod,
    strings: ExploreFilterStrings,
    onSelect: (ExploreEventPeriod) -> Unit,
) {
    items(ExploreEventPeriod.entries) { option ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = KwaborSizing.MinimumAccessibleTouchTarget)
                .selectable(period == option, role = Role.RadioButton, onClick = { onSelect(option) }),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = period == option, onClick = null)
            Text(option.label(strings), modifier = Modifier.padding(start = KwaborSpacing.Sm))
        }
    }
}

@Composable
private fun ExplorePriceField(value: String, label: String, isError: Boolean, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        isError = isError,
    )
}
