package com.kwabor.shared.presentation.detail

import com.kwabor.shared.domain.catalog.CATALOG_REVIEW_ENDPOINT_UNAVAILABLE_ERROR_KEY
import com.kwabor.shared.domain.catalog.CatalogDetail
import com.kwabor.shared.domain.catalog.CatalogReview
import com.kwabor.shared.domain.catalog.CatalogReviewPage
import com.kwabor.shared.domain.catalog.CatalogReviewQuery
import com.kwabor.shared.domain.catalog.CatalogReviewSort
import com.kwabor.shared.domain.core.DomainResult
import com.kwabor.shared.i18n.KwaborStrings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class CatalogDetailRuntime(
    private val presenter: CatalogDetailPresenter,
    private val strings: KwaborStrings,
    coroutineScope: CoroutineScope,
    private val temporalTicks: Flow<Unit> = emptyFlow(),
) {
    private val runtimeJob = SupervisorJob(coroutineScope.coroutineContext[Job])
    private val runtimeScope = CoroutineScope(coroutineScope.coroutineContext + runtimeJob)
    private val lifecycleMutex = Mutex()
    private val intentChannel = Channel<CatalogDetailIntent>(capacity = Channel.UNLIMITED)
    private val mutableState = MutableStateFlow<CatalogDetailUiState>(CatalogDetailUiState.Closed)
    val state: StateFlow<CatalogDetailUiState> = mutableState.asStateFlow()

    private var loadJob: Job? = null
    private var temporalJob: Job? = null
    private var reviewJob: Job? = null
    private var sourceDetail: CatalogDetail? = null
    private var generation = 0L

    init {
        runtimeScope.launch {
            for (intent in intentChannel) {
                handle(intent)
            }
        }
    }

    fun dispatch(intent: CatalogDetailIntent) {
        intentChannel.trySend(intent)
    }

    fun close() {
        intentChannel.close()
        runtimeJob.cancel()
    }

    private suspend fun handle(intent: CatalogDetailIntent) {
        when (intent) {
            is CatalogDetailIntent.Open -> startLoad(intent.listingId)
            CatalogDetailIntent.Retry -> retry()
            CatalogDetailIntent.Close -> dismiss()
            is CatalogDetailIntent.SelectMedia -> selectMedia(intent.index)
            CatalogDetailIntent.ToggleDescription -> toggleDescription()
            is CatalogDetailIntent.SelectReviewSort -> lifecycleMutex.withLock {
                val content = mutableState.value as? CatalogDetailUiState.Content
                if (content?.reviews?.sort != intent.sort) startReviewPage(intent.sort)
            }
            CatalogDetailIntent.LoadReviewPage -> lifecycleMutex.withLock { startReviewPage() }
        }
    }

    private suspend fun startLoad(listingId: String) {
        val request = lifecycleMutex.withLock {
            loadJob?.cancel()
            temporalJob?.cancel()
            temporalJob = null
            reviewJob?.cancel()
            reviewJob = null
            val nextGeneration = ++generation
            sourceDetail = null
            mutableState.value = CatalogDetailUiState.Loading(listingId)
            LoadRequest(generation = nextGeneration, listingId = listingId)
        }
        loadJob = runtimeScope.launch {
            val presentation = presenter.loadPresentation(request.listingId, strings)
            lifecycleMutex.withLock {
                if (request.generation == generation && mutableState.value !is CatalogDetailUiState.Closed) {
                    sourceDetail = presentation.source
                    mutableState.value = presentation.state
                    loadJob = null
                    if (presentation.source != null) {
                        startTemporalRefresh()
                        startReviewPage(CatalogReviewSort.Recent)
                    }
                }
            }
        }
    }

    private suspend fun retry() {
        val listingId = lifecycleMutex.withLock {
            when (val current = mutableState.value) {
                is CatalogDetailUiState.Failure -> current.listingId
                is CatalogDetailUiState.NotFound -> current.listingId
                is CatalogDetailUiState.OfflineFailure -> current.listingId
                CatalogDetailUiState.Closed,
                is CatalogDetailUiState.Content,
                is CatalogDetailUiState.Loading,
                -> null
            }
        }
        if (listingId != null) {
            startLoad(listingId)
        }
    }

    private suspend fun dismiss() {
        lifecycleMutex.withLock {
            generation += 1
            loadJob?.cancel()
            loadJob = null
            temporalJob?.cancel()
            temporalJob = null
            reviewJob?.cancel()
            reviewJob = null
            sourceDetail = null
            mutableState.value = CatalogDetailUiState.Closed
        }
    }

    private suspend fun selectMedia(index: Int) {
        lifecycleMutex.withLock {
            val current = mutableState.value as? CatalogDetailUiState.Content ?: return@withLock
            if (current.model.media.isEmpty()) return@withLock
            mutableState.value = current.copy(
                selectedMediaIndex = index.coerceIn(0, current.model.media.lastIndex),
            )
        }
    }

    private suspend fun toggleDescription() {
        lifecycleMutex.withLock {
            val current = mutableState.value as? CatalogDetailUiState.Content ?: return@withLock
            mutableState.value = current.copy(isDescriptionExpanded = !current.isDescriptionExpanded)
        }
    }

    private fun startReviewPage(newSort: CatalogReviewSort? = null) {
        val content = mutableState.value as? CatalogDetailUiState.Content ?: return
        val current = content.reviews ?: return
        val canLoadPage = !current.isLoading && (current.hasMore || current.hasFailed)
        if (newSort == null && !canLoadPage) return
        reviewJob?.cancel()
        val loading = (newSort?.let { CatalogReviewSectionUiState(sort = it) } ?: current).copy(
            status = CatalogReviewLoadStatus.Loading,
        )
        mutableState.value = content.copy(reviews = loading)
        val query = CatalogReviewQuery(content.model.id, loading.sort, loading.cursor)
        reviewJob = runtimeScope.launch {
            val result = presenter.loadReviews(query)
            lifecycleMutex.withLock {
                if (reviewJob != coroutineContext[Job]) return@withLock
                val latest = mutableState.value as? CatalogDetailUiState.Content ?: return@withLock
                mutableState.value = latest.copy(reviews = loading.withPage(result))
                reviewJob = null
            }
        }
    }

    private suspend fun refreshTemporalState() {
        lifecycleMutex.withLock {
            val source = sourceDetail ?: return@withLock
            val current = mutableState.value as? CatalogDetailUiState.Content ?: return@withLock
            val refreshed = presenter.present(source, strings)
            mutableState.value = current.copy(model = refreshed.model)
        }
    }

    private fun startTemporalRefresh() {
        temporalJob?.cancel()
        temporalJob = runtimeScope.launch {
            temporalTicks.collect {
                refreshTemporalState()
            }
        }
    }
}

private fun CatalogReviewSectionUiState.withPage(
    result: DomainResult<CatalogReviewPage>,
): CatalogReviewSectionUiState? = when (result) {
    is DomainResult.Success -> copy(
        items = (items + result.value.reviews).distinctBy(CatalogReview::id),
        cursor = result.value.nextCursor?.takeUnless { it == cursor },
        status = CatalogReviewLoadStatus.Ready,
    )
    is DomainResult.Failure -> if (result.error.messageKey == CATALOG_REVIEW_ENDPOINT_UNAVAILABLE_ERROR_KEY) {
        null
    } else {
        copy(status = CatalogReviewLoadStatus.Failed)
    }
}

private data class LoadRequest(
    val generation: Long,
    val listingId: String,
)
