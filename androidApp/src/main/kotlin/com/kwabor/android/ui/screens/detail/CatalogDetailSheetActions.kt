package com.kwabor.android.ui.screens.detail

import com.kwabor.android.detail.DetailExternalAction
import com.kwabor.android.detail.DetailExternalActionLauncher
import com.kwabor.android.media.ListingMediaUrlPolicy
import com.kwabor.shared.domain.catalog.CatalogReviewSort

data class CatalogDetailSheetActions(
    val onDismiss: () -> Unit,
    val onRetry: () -> Unit,
    val onMediaSelected: (Int) -> Unit,
    val onDescriptionToggle: () -> Unit,
    val onReviewSortSelected: (CatalogReviewSort) -> Unit,
    val onLoadReviewPage: () -> Unit,
)

internal data class CatalogDetailPlatformDependencies(
    val mediaUrlPolicy: ListingMediaUrlPolicy,
    val externalActionLauncher: DetailExternalActionLauncher,
)

internal data class CatalogDetailExternalActionCallbacks(
    val onLaunch: (DetailExternalAction) -> Unit,
    val onContactRequested: () -> Unit,
)

internal data class CatalogDetailExternalActionPresentation(
    val model: CatalogDetailExternalActionUiModel,
    val callbacks: CatalogDetailExternalActionCallbacks,
)
