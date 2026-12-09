package com.kwabor.shared.data.catalog

import com.kwabor.shared.data.core.isValidUuid
import com.kwabor.shared.domain.catalog.CatalogDetail
import com.kwabor.shared.domain.catalog.CatalogRepository
import com.kwabor.shared.domain.catalog.Category
import com.kwabor.shared.domain.catalog.City
import com.kwabor.shared.domain.catalog.ListingFilters
import com.kwabor.shared.domain.catalog.ListingPageRequest
import com.kwabor.shared.domain.catalog.ListingSearchQuery
import com.kwabor.shared.domain.catalog.ListingSuggestion
import com.kwabor.shared.domain.catalog.ListingSummaryPage
import com.kwabor.shared.domain.catalog.ListingViewerInteraction
import com.kwabor.shared.domain.core.DomainResult
import com.kwabor.shared.domain.interaction.AccountScopedListingLikeRepository
import com.kwabor.shared.domain.interaction.ListingLikeMutation

class DataCatalogRepository internal constructor(
    private val dataSource: CatalogDataSource,
    private val detailCache: DemoCatalogDetailCache? = null,
) : CatalogRepository, AccountScopedListingLikeRepository {
    override suspend fun listCities(): DomainResult<List<City>> = runDataCall {
        dataSource.listCities().map { item -> item.toDomain() }
    }

    override suspend fun listCategories(): DomainResult<List<Category>> = runDataCall {
        dataSource.listCategories().map { item -> item.toDomain() }
    }

    override suspend fun listListings(
        filters: ListingFilters,
        page: ListingPageRequest,
    ): DomainResult<ListingSummaryPage> = runDataCall {
        filters.requirePublishedOnly()
        dataSource.listListings(filters = filters, page = page)
            .toDomain()
    }

    override suspend fun searchListings(
        query: ListingSearchQuery,
        page: ListingPageRequest,
    ): DomainResult<ListingSummaryPage> = runDataCall {
        query.filters.requirePublishedOnly()
        dataSource.searchListings(query = query, page = page)
            .toDomain()
    }

    override suspend fun suggestListings(query: ListingSearchQuery): DomainResult<List<ListingSuggestion>> =
        runDataCall {
            val suggestions = dataSource.suggestListings(query)
            val invalidRow = suggestions.any { it.name.isBlank() || it.cityName.isBlank() || !it.id.isValidUuid() }
            if (suggestions.size > ListingSuggestion.LIMIT ||
                suggestions.distinctBy(ListingSuggestionDto::id).size != suggestions.size ||
                invalidRow
            ) {
                throw CatalogDataException.Unexpected(IllegalStateException("Invalid catalog suggestions."))
            }
            suggestions.map { ListingSuggestion(id = it.id, title = it.name, cityName = it.cityName) }
        }

    override suspend fun getListingDetail(listingId: String): DomainResult<CatalogDetail> = runDataCall {
        val id = listingId.toRequiredCanonicalListingId()
        val payload = try {
            dataSource.getListingDetail(id)
        } catch (exception: CatalogDataException.NetworkUnavailable) {
            return@runDataCall detailCache?.read(id) ?: throw exception
        } catch (exception: CatalogDataException.NotFound) {
            detailCache?.forget(id)
            throw exception
        }
        val detail = payload.toDomain()
        if (detail.common.id != id) {
            throw CatalogDataException.Unexpected(IllegalStateException("Catalog detail ID did not match the request."))
        }
        detailCache?.save(id, payload)
        detail
    }

    override suspend fun getListingViewerInteraction(listingId: String): DomainResult<ListingViewerInteraction> =
        runDataCall {
            dataSource.getListingViewerInteraction(listingId.toRequiredListingId()).toDomain()
        }

    override suspend fun listListingViewerInteractions(
        listingIds: List<String>,
    ): DomainResult<List<ListingViewerInteraction>> = runDataCall {
        val requestedListingIds = listingIds.toRequiredListingIds()
        if (requestedListingIds.isEmpty()) {
            emptyList()
        } else {
            dataSource.listListingViewerInteractions(requestedListingIds).map { item -> item.toDomain() }
        }
    }

    override suspend fun likeListing(listingId: String): DomainResult<ListingViewerInteraction> = runDataCall {
        dataSource.likeListing(listingId.toRequiredListingId()).toDomain()
    }

    override suspend fun unlikeListing(listingId: String): DomainResult<ListingViewerInteraction> = runDataCall {
        dataSource.unlikeListing(listingId.toRequiredListingId()).toDomain()
    }

    override suspend fun setListingLike(
        expectedAccountId: String,
        listingId: String,
        liked: Boolean,
    ): DomainResult<ListingLikeMutation> = runDataCall {
        val requiredAccountId = expectedAccountId.toRequiredCanonicalAccountId()
        val requiredListingId = listingId.toRequiredCanonicalListingId()
        dataSource.setListingLike(
            expectedAccountId = requiredAccountId,
            listingId = requiredListingId,
            liked = liked,
        )
            .toDomain(expectedListingId = requiredListingId, expectedLiked = liked)
    }
}

internal inline fun <T> runDataCall(block: () -> T): DomainResult<T> = try {
    DomainResult.Success(block())
} catch (exception: CatalogDataException) {
    DomainResult.Failure(exception.domainError)
}

private fun String.toRequiredListingId(): String {
    val value = trim()
    if (!value.isValidUuid()) {
        throw CatalogDataException.Validation("error.catalog.listing_id_invalid")
    }

    return value
}

internal fun String.toRequiredCanonicalListingId(): String = trim().lowercase().also { value ->
    if (!value.isValidUuid()) {
        throw CatalogDataException.Validation("error.catalog.listing_id_invalid")
    }
}

private fun String.toRequiredCanonicalAccountId(): String = trim().lowercase().also { value ->
    if (!value.isValidUuid()) {
        throw CatalogDataException.Validation("error.catalog.account_id_invalid")
    }
}

private fun List<String>.toRequiredListingIds(): List<String> = map { listingId -> listingId.toRequiredListingId() }
    .distinct()

private fun ListingFilters.requirePublishedOnly() {
    if (!onlyPublished) {
        throw CatalogDataException.Validation()
    }
}
