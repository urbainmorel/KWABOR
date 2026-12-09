package com.kwabor.android.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.kwabor.android.design.KwaborSpacing
import com.kwabor.shared.domain.catalog.CatalogReviewSort
import com.kwabor.shared.i18n.CatalogDetailStrings
import com.kwabor.shared.i18n.KwaborStrings
import com.kwabor.shared.presentation.detail.CatalogReviewSectionUiState

internal fun LazyListScope.detailReviewItems(
    state: CatalogReviewSectionUiState,
    strings: KwaborStrings,
    actions: CatalogDetailSheetActions,
) {
    val padding = Modifier.padding(horizontal = KwaborSpacing.Xxl)
    val detail = strings.detail
    item {
        ReviewHeading(state.sort, detail, actions.onReviewSortSelected, padding)
    }
    items(state.items, key = { review -> "review-${review.id}" }) { review ->
        Column(padding, verticalArrangement = Arrangement.spacedBy(KwaborSpacing.Xs)) {
            Text(review.authorName ?: detail.reviewAnonymousAuthor, style = MaterialTheme.typography.titleSmall)
            Text("${review.rating} ${detail.ratingOutOfFive}", style = MaterialTheme.typography.bodySmall)
            Text(review.text, style = MaterialTheme.typography.bodyMedium)
        }
    }
    item {
        Column(padding) {
            when {
                state.isLoading -> LinearProgressIndicator()
                state.hasFailed -> {
                    Text(detail.reviewLoadFailed, style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = actions.onLoadReviewPage) { Text(strings.retry) }
                }
                state.hasMore -> TextButton(onClick = actions.onLoadReviewPage) { Text(detail.reviewShowMore) }
                state.items.isEmpty() -> Text(detail.reviewEmpty, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ReviewHeading(
    selectedSort: CatalogReviewSort,
    strings: CatalogDetailStrings,
    onSortSelected: (CatalogReviewSort) -> Unit,
    modifier: Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(KwaborSpacing.Sm)) {
        Text(
            text = strings.reviewSectionTitle,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(KwaborSpacing.Sm)) {
            items(CatalogReviewSort.entries, key = CatalogReviewSort::name) { sort ->
                val label = when (sort) {
                    CatalogReviewSort.Recent -> strings.reviewRecent
                    CatalogReviewSort.HighestRated -> strings.reviewHighestRated
                }
                FilterChip(selected = sort == selectedSort, onClick = { onSortSelected(sort) }, label = { Text(label) })
            }
        }
    }
}
