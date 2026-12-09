package com.kwabor.shared.domain.catalog

import com.kwabor.shared.domain.core.DomainResult
import kotlin.time.Instant

internal const val CATALOG_REVIEW_ENDPOINT_UNAVAILABLE_ERROR_KEY = "error.catalog.review_endpoint_unavailable"

enum class CatalogReviewSort {
    Recent,
    HighestRated,
}

data class CatalogReview(
    val id: String,
    val rating: Int,
    val text: String,
    val authorName: String?,
    val createdAt: Instant,
)

data class CatalogReviewCursor(
    val reviewId: String,
    val createdAt: Instant,
    val rating: Int,
)

data class CatalogReviewQuery(
    val listingId: String,
    val sort: CatalogReviewSort,
    val cursor: CatalogReviewCursor? = null,
)

data class CatalogReviewPage(
    val reviews: List<CatalogReview>,
    val nextCursor: CatalogReviewCursor?,
)

fun interface CatalogReviewRepository {
    suspend fun listPublishedReviews(query: CatalogReviewQuery): DomainResult<CatalogReviewPage>
}
