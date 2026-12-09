package com.kwabor.shared.presentation.detail

import com.kwabor.shared.domain.catalog.CATALOG_REVIEW_ENDPOINT_UNAVAILABLE_ERROR_KEY
import com.kwabor.shared.domain.catalog.CatalogReview
import com.kwabor.shared.domain.catalog.CatalogReviewCursor
import com.kwabor.shared.domain.catalog.CatalogReviewPage
import com.kwabor.shared.domain.catalog.CatalogReviewRepository
import com.kwabor.shared.domain.catalog.CatalogReviewSort
import com.kwabor.shared.domain.core.ClockProvider
import com.kwabor.shared.domain.core.DomainError
import com.kwabor.shared.domain.core.DomainResult
import com.kwabor.shared.domain.i18n.AppLocale
import com.kwabor.shared.i18n.stringsFor
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogDetailRuntimeTest {
    private val strings = stringsFor(AppLocale.French)

    @Test
    fun retry_reloadsTheSameListingAfterNetworkFailure() = runTest {
        var attempt = 0
        val repository = FakeDetailCatalogQueryRepository { listingId ->
            attempt += 1
            if (attempt == 1) {
                DomainResult.Failure(DomainError.NetworkUnavailable())
            } else {
                DomainResult.Success(catalogDetailFixture(id = listingId))
            }
        }
        val runtime = runtime(repository)

        runtime.dispatch(CatalogDetailIntent.Open("detail-retry"))
        advanceUntilIdle()
        assertIs<CatalogDetailUiState.OfflineFailure>(runtime.state.value)

        runtime.dispatch(CatalogDetailIntent.Retry)
        advanceUntilIdle()

        val content = assertIs<CatalogDetailUiState.Content>(runtime.state.value)
        assertEquals("detail-retry", content.model.id)
        assertEquals(listOf("detail-retry", "detail-retry"), repository.requestedListingIds)
        runtime.close()
    }

    @Test
    fun closeDuringRequest_keepsTheRuntimeClosedWhenTheRequestCompletes() = runTest {
        val requestStarted = CompletableDeferred<Unit>()
        val resultGate = CompletableDeferred<DomainResult<com.kwabor.shared.domain.catalog.CatalogDetail>>()
        val repository = FakeDetailCatalogQueryRepository {
            requestStarted.complete(Unit)
            resultGate.await()
        }
        val runtime = runtime(repository)

        runtime.dispatch(CatalogDetailIntent.Open("detail-slow"))
        runCurrent()
        assertTrue(requestStarted.isCompleted)
        assertIs<CatalogDetailUiState.Loading>(runtime.state.value)

        runtime.dispatch(CatalogDetailIntent.Close)
        runCurrent()
        resultGate.complete(DomainResult.Success(catalogDetailFixture(id = "detail-slow")))
        advanceUntilIdle()

        assertIs<CatalogDetailUiState.Closed>(runtime.state.value)
        runtime.close()
    }

    @Test
    fun secondOpenWinsOverTheEarlierInFlightRequest() = runTest {
        val firstRequestStarted = CompletableDeferred<Unit>()
        val firstResult = CompletableDeferred<DomainResult<com.kwabor.shared.domain.catalog.CatalogDetail>>()
        val firstResponseDelivered = CompletableDeferred<Unit>()
        val repository = FakeDetailCatalogQueryRepository { listingId ->
            if (listingId == "detail-first") {
                firstRequestStarted.complete(Unit)
                withContext(NonCancellable) {
                    val result = firstResult.await()
                    firstResponseDelivered.complete(Unit)
                    result
                }
            } else {
                DomainResult.Success(catalogDetailFixture(id = listingId))
            }
        }
        val runtime = runtime(repository)

        runtime.dispatch(CatalogDetailIntent.Open("detail-first"))
        runCurrent()
        assertTrue(firstRequestStarted.isCompleted)
        runtime.dispatch(CatalogDetailIntent.Open("detail-second"))
        advanceUntilIdle()

        var content = assertIs<CatalogDetailUiState.Content>(runtime.state.value)
        assertEquals("detail-second", content.model.id)

        firstResult.complete(DomainResult.Success(catalogDetailFixture(id = "detail-first")))
        advanceUntilIdle()

        assertTrue(firstResponseDelivered.isCompleted)
        content = assertIs<CatalogDetailUiState.Content>(runtime.state.value)
        assertEquals("detail-second", content.model.id)
        assertEquals(listOf("detail-first", "detail-second"), repository.requestedListingIds)
        runtime.close()
    }

    @Test
    fun temporalTick_refreshesOpeningAndEventStatusWithoutRefetching() = runTest {
        val initialNow = Instant.parse("2026-08-03T10:00:00Z").toEpochMilliseconds()
        val transitionNow = Instant.parse("2026-08-03T18:00:00Z").toEpochMilliseconds()
        val source = catalogDetailFixture(
            variant = DetailFixtureVariant.Event,
            eventSchedule = DetailEventSchedule(
                startsAtEpochMilliseconds = Instant.parse("2026-08-03T09:00:00Z").toEpochMilliseconds(),
                endsAtEpochMilliseconds = transitionNow,
            ),
        )
        val repository = FakeDetailCatalogQueryRepository { DomainResult.Success(source) }
        val clock = MutableDetailClock(initialNow)
        val ticks = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        val runtime = runtime(repository, clock, ticks)

        runtime.dispatch(CatalogDetailIntent.Open(source.common.id))
        advanceUntilIdle()

        val initial = assertIs<CatalogDetailUiState.Content>(runtime.state.value)
        assertEquals(strings.detail.openNow, initial.model.openingStatusLabel)
        assertFalse(assertIs<CatalogDetailContentUiModel.Event>(initial.model.content).isEnded)

        clock.nowEpochMilliseconds = transitionNow
        assertTrue(ticks.tryEmit(Unit))
        runCurrent()

        val refreshed = assertIs<CatalogDetailUiState.Content>(runtime.state.value)
        assertEquals(strings.detail.closedNow, refreshed.model.openingStatusLabel)
        assertTrue(assertIs<CatalogDetailContentUiModel.Event>(refreshed.model.content).isEnded)
        assertTrue(refreshed.model.contextLabel.endsWith(strings.detail.eventEnded))
        assertEquals(listOf(source.common.id), repository.requestedListingIds)
        runtime.close()
    }

    @Test
    fun selectMedia_isBoundedToTheOfficialImageCollection() = runTest {
        val repository = FakeDetailCatalogQueryRepository { listingId ->
            DomainResult.Success(catalogDetailFixture(id = listingId))
        }
        val runtime = runtime(repository)
        runtime.dispatch(CatalogDetailIntent.Open("detail-media"))
        advanceUntilIdle()

        var content = assertIs<CatalogDetailUiState.Content>(runtime.state.value)
        assertEquals(2, content.model.media.size)
        assertEquals(0, content.selectedMediaIndex)

        runtime.dispatch(CatalogDetailIntent.SelectMedia(-20))
        advanceUntilIdle()
        content = assertIs<CatalogDetailUiState.Content>(runtime.state.value)
        assertEquals(0, content.selectedMediaIndex)

        runtime.dispatch(CatalogDetailIntent.SelectMedia(20))
        advanceUntilIdle()
        content = assertIs<CatalogDetailUiState.Content>(runtime.state.value)
        assertEquals(1, content.selectedMediaIndex)
        runtime.close()
    }

    @Test
    fun toggleDescription_isReversibleAndPreservesTheLoadedModel() = runTest {
        val repository = FakeDetailCatalogQueryRepository { listingId ->
            DomainResult.Success(catalogDetailFixture(id = listingId))
        }
        val runtime = runtime(repository)
        runtime.dispatch(CatalogDetailIntent.Open("detail-description"))
        advanceUntilIdle()

        val initial = assertIs<CatalogDetailUiState.Content>(runtime.state.value)
        assertFalse(initial.isDescriptionExpanded)

        runtime.dispatch(CatalogDetailIntent.ToggleDescription)
        advanceUntilIdle()
        val expanded = assertIs<CatalogDetailUiState.Content>(runtime.state.value)
        assertTrue(expanded.isDescriptionExpanded)
        assertEquals(initial.model, expanded.model)

        runtime.dispatch(CatalogDetailIntent.ToggleDescription)
        advanceUntilIdle()
        val collapsed = assertIs<CatalogDetailUiState.Content>(runtime.state.value)
        assertFalse(collapsed.isDescriptionExpanded)
        assertEquals(initial.model, collapsed.model)
        runtime.close()
    }

    @Test
    fun retryingNextReviewPageKeepsThePublishedReviewsInView() = runTest {
        val first = CatalogReview("first", 4, "Un premier avis", "Afi", Instant.parse("2026-12-09T12:00:00Z"))
        val second = first.copy(id = "second", text = "Un autre avis")
        val cursor = CatalogReviewCursor(first.id, first.createdAt, first.rating)
        var failedOnce = false
        val repo = CatalogReviewRepository { query ->
            when {
                query.cursor == null -> DomainResult.Success(CatalogReviewPage(listOf(first), cursor))
                !failedOnce -> {
                    failedOnce = true
                    DomainResult.Failure(DomainError.NetworkUnavailable())
                }
                else -> DomainResult.Success(CatalogReviewPage(listOf(second), null))
            }
        }
        val runtime = runtime(
            FakeDetailCatalogQueryRepository { id -> DomainResult.Success(catalogDetailFixture(id = id)) },
            reviewRepository = repo,
        )

        runtime.dispatch(CatalogDetailIntent.Open("reviews"))
        advanceUntilIdle()
        runtime.dispatch(CatalogDetailIntent.LoadReviewPage)
        advanceUntilIdle()
        val failed = assertNotNull(assertIs<CatalogDetailUiState.Content>(runtime.state.value).reviews)
        assertEquals(listOf(first), failed.items)
        assertTrue(failed.hasFailed)
        runtime.dispatch(CatalogDetailIntent.LoadReviewPage)
        advanceUntilIdle()
        val loaded = assertNotNull(assertIs<CatalogDetailUiState.Content>(runtime.state.value).reviews)
        assertEquals(listOf(first, second), loaded.items)
        assertFalse(loaded.hasMore)
        runtime.close()
    }

    @Test
    fun aSlowerReviewResponseCannotReplaceTheNewSort() = runTest {
        val recentResponse = CompletableDeferred<CatalogReviewPage>()
        val highest = CatalogReview("highest", 5, "Très bien", "Afi", Instant.parse("2026-12-08T12:00:00Z"))
        val runtime = runtime(
            FakeDetailCatalogQueryRepository { id -> DomainResult.Success(catalogDetailFixture(id = id)) },
            reviewRepository = CatalogReviewRepository { query ->
                DomainResult.Success(
                    if (query.sort == CatalogReviewSort.Recent) {
                        withContext(NonCancellable) { recentResponse.await() }
                    } else {
                        CatalogReviewPage(listOf(highest), null)
                    },
                )
            },
        )

        runtime.dispatch(CatalogDetailIntent.Open("reviews"))
        runCurrent()
        runtime.dispatch(CatalogDetailIntent.SelectReviewSort(CatalogReviewSort.HighestRated))
        runCurrent()
        recentResponse.complete(CatalogReviewPage(emptyList(), null))
        advanceUntilIdle()
        val loaded = assertNotNull(assertIs<CatalogDetailUiState.Content>(runtime.state.value).reviews)
        assertEquals(CatalogReviewSort.HighestRated, loaded.sort)
        assertEquals(listOf(highest), loaded.items)
        runtime.close()
    }

    @Test
    fun aCatalogWithoutTheReviewEndpointStillShowsTheListing() = runTest {
        val runtime = runtime(
            FakeDetailCatalogQueryRepository { id -> DomainResult.Success(catalogDetailFixture(id = id)) },
            reviewRepository = CatalogReviewRepository {
                DomainResult.Failure(DomainError.NotFound(CATALOG_REVIEW_ENDPOINT_UNAVAILABLE_ERROR_KEY))
            },
        )

        runtime.dispatch(CatalogDetailIntent.Open("pre-reviews-listing"))
        advanceUntilIdle()
        val content = assertIs<CatalogDetailUiState.Content>(runtime.state.value)
        assertEquals("pre-reviews-listing", content.model.id)
        assertNull(content.reviews)
        runtime.close()
    }

    private fun TestScope.runtime(
        repository: FakeDetailCatalogQueryRepository,
        clock: ClockProvider = FixedDetailClock(DETAIL_TEST_NOW),
        temporalTicks: Flow<Unit> = emptyFlow(),
        reviewRepository: CatalogReviewRepository? = null,
    ): CatalogDetailRuntime = CatalogDetailRuntime(
        presenter = CatalogDetailPresenter(repository, clock, reviewRepository),
        strings = strings,
        coroutineScope = this,
        temporalTicks = temporalTicks,
    )
}

private class MutableDetailClock(
    var nowEpochMilliseconds: Long,
) : ClockProvider {
    override fun nowEpochMilliseconds(): Long = nowEpochMilliseconds
}
