package com.kwabor.shared.data.catalog

import com.kwabor.shared.data.core.isValidUuid
import com.kwabor.shared.domain.catalog.CATALOG_REVIEW_ENDPOINT_UNAVAILABLE_ERROR_KEY
import com.kwabor.shared.domain.catalog.CatalogReview
import com.kwabor.shared.domain.catalog.CatalogReviewCursor
import com.kwabor.shared.domain.catalog.CatalogReviewPage
import com.kwabor.shared.domain.catalog.CatalogReviewQuery
import com.kwabor.shared.domain.catalog.CatalogReviewRepository
import com.kwabor.shared.domain.catalog.CatalogReviewSort
import com.kwabor.shared.domain.core.DomainResult
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

internal class SupabaseCatalogReviewRepository(
    private val postgrest: Postgrest,
) : CatalogReviewRepository {
    override suspend fun listPublishedReviews(query: CatalogReviewQuery): DomainResult<CatalogReviewPage> =
        runDataCall {
            val listingId = query.listingId.toRequiredCanonicalListingId()
            val rows = runPostgrest {
                requestRows(listingId, query)
            }
            rows.toReviewPage()
        }

    private suspend fun requestRows(listingId: String, query: CatalogReviewQuery): List<CatalogReviewDto> = try {
        postgrest.rpc(
            function = "list_published_listing_reviews_v1",
            parameters = CatalogReviewRpcDto(
                listingId = listingId,
                sort = when (query.sort) {
                    CatalogReviewSort.Recent -> "recent"
                    CatalogReviewSort.HighestRated -> "highest_rated"
                },
                afterCreatedAt = query.cursor?.createdAt,
                afterId = query.cursor?.reviewId,
                afterRating = query.cursor?.rating?.takeIf { query.sort == CatalogReviewSort.HighestRated },
            ),
        ).decodeList()
    } catch (exception: PostgrestRestException) {
        if (exception.code == MISSING_RPC_SCHEMA_CODE) {
            throw CatalogDataException.NotFound(CATALOG_REVIEW_ENDPOINT_UNAVAILABLE_ERROR_KEY, exception)
        }
        throw exception
    }
}

@Serializable
private data class CatalogReviewRpcDto(
    @SerialName("p_listing_id") val listingId: String,
    @SerialName("p_sort") val sort: String,
    @SerialName("p_after_created_at") val afterCreatedAt: Instant?,
    @SerialName("p_after_id") val afterId: String?,
    @SerialName("p_after_rating") val afterRating: Int?,
)

@Serializable
private data class CatalogReviewDto(
    @SerialName("review_id") val id: String,
    val rating: Int,
    @SerialName("review_text") val text: String,
    @SerialName("author_name") val authorName: String?,
    @SerialName("created_at") val createdAt: Instant,
    @SerialName("has_more") val hasMore: Boolean,
)

private fun List<CatalogReviewDto>.toReviewPage(): CatalogReviewPage {
    val more = firstOrNull()?.hasMore == true
    val validPageSize = if (more) size == REVIEW_PAGE_SIZE else size <= REVIEW_PAGE_SIZE
    if (!validPageSize || distinctBy(CatalogReviewDto::id).size != size || any { !it.isValidReview(more) }) {
        throw CatalogDataException.Unexpected()
    }
    return CatalogReviewPage(
        reviews = map { CatalogReview(it.id, it.rating, it.text, it.authorName, it.createdAt) },
        nextCursor = lastOrNull()?.takeIf { more }?.let { CatalogReviewCursor(it.id, it.createdAt, it.rating) },
    )
}

private fun CatalogReviewDto.isValidReview(pageHasMore: Boolean): Boolean =
    id.isValidUuid() && rating in 1..MAX_REVIEW_RATING && text.isNotBlank() && hasMore == pageHasMore

private const val REVIEW_PAGE_SIZE = 3
private const val MAX_REVIEW_RATING = 5
private const val MISSING_RPC_SCHEMA_CODE = "PGRST202"
