package com.kwabor.android.ui.screens.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.kwabor.android.design.KwaborSizing
import com.kwabor.android.design.KwaborSpacing
import com.kwabor.shared.i18n.ExploreFilterStrings
import com.kwabor.shared.presentation.explore.ExploreEventPeriod
import com.kwabor.shared.presentation.explore.ExploreFilters
import com.kwabor.shared.presentation.explore.ExploreUiState
import com.kwabor.shared.presentation.explore.parseExplorePriceRange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExploreFiltersSheet(
    state: ExploreUiState,
    strings: ExploreFilterStrings,
    onDismiss: () -> Unit,
    onApply: (ExploreFilters) -> Unit,
) {
    var period by rememberSaveable { mutableStateOf(state.filters.eventPeriod) }
    var minimum by rememberSaveable { mutableStateOf(state.filters.priceRange.minimumXof?.toString().orEmpty()) }
    var maximum by rememberSaveable { mutableStateOf(state.filters.priceRange.maximumXof?.toString().orEmpty()) }
    val priceRange = parseExplorePriceRange(minimum, maximum)
    val draft = if (state.isEventsTabSelected) {
        ExploreFilters(eventPeriod = period)
    } else {
        priceRange?.let { ExploreFilters(priceRange = it) }
    }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = KwaborSpacing.Xxl, vertical = KwaborSpacing.Lg)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(KwaborSpacing.Sm),
        ) {
            item { Text(strings.title, style = MaterialTheme.typography.titleLarge) }
            if (state.isEventsTabSelected) {
                eventPeriodItems(period, strings) { period = it }
            } else {
                item { ExplorePriceField(minimum, strings.minimumPrice, draft == null) { minimum = it } }
                item { ExplorePriceField(maximum, strings.maximumPrice, draft == null) { maximum = it } }
                if (draft == null) {
                    item { Text(strings.invalidPrice, color = MaterialTheme.colorScheme.error) }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = {
                        period = ExploreEventPeriod.All
                        minimum = ""
                        maximum = ""
                    }) { Text(strings.reset) }
                    Button(enabled = draft != null, onClick = { draft?.let(onApply) }) { Text(strings.apply) }
                }
            }
        }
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
