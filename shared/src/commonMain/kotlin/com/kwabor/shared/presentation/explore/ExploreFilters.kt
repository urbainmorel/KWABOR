package com.kwabor.shared.presentation.explore

import com.kwabor.shared.domain.explore.ExploreEventWindow
import com.kwabor.shared.domain.explore.ExplorePriceRange
import com.kwabor.shared.i18n.ExploreFilterStrings
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

enum class ExploreEventPeriod {
    All,
    Today,
    Weekend,
    ThisWeek,
    ThisMonth,
    NextMonth,
    ;

    fun label(strings: ExploreFilterStrings): String = when (this) {
        All -> strings.allDates
        Today -> strings.today
        Weekend -> strings.weekend
        ThisWeek -> strings.thisWeek
        ThisMonth -> strings.thisMonth
        NextMonth -> strings.nextMonth
    }
}

data class ExploreFilters(
    val priceRange: ExplorePriceRange = ExplorePriceRange(),
    val eventPeriod: ExploreEventPeriod = ExploreEventPeriod.All,
) {
    val isActive: Boolean get() = !priceRange.isEmpty || eventPeriod != ExploreEventPeriod.All

    internal fun appliesTo(tab: ExploreTab): Boolean = when (tab) {
        ExploreTab.Places -> !isActive
        ExploreTab.Events -> priceRange.isEmpty
        ExploreTab.HotelsRestaurants -> eventPeriod == ExploreEventPeriod.All
    }
}

internal fun ExploreLoadRequest.withFilters(
    tab: ExploreTab,
    filters: ExploreFilters,
    currentCityId: String?,
): ExploreLoadRequest? {
    if (tab != selectedTab || !filters.appliesTo(tab) || filters == this.filters) return null
    return copy(filters = filters, selectedCityId = selectedCityId ?: currentCityId)
}

fun parseExplorePriceRange(minimum: String, maximum: String): ExplorePriceRange? {
    val min = minimum.trim()
    val max = maximum.trim()
    val minValue = min.toIntOrNull()
    val maxValue = max.toIntOrNull()
    if (min.isNotEmpty() && (minValue == null || minValue < 0)) return null
    if (max.isNotEmpty() && (maxValue == null || maxValue < 0)) return null
    if (minValue != null && maxValue != null && minValue > maxValue) return null
    return ExplorePriceRange(minimumXof = minValue, maximumXof = maxValue)
}

internal fun ExploreEventPeriod.windowAt(epochMilliseconds: Long): ExploreEventWindow? {
    if (this == ExploreEventPeriod.All) return null
    val today = Instant.fromEpochMilliseconds(epochMilliseconds).toLocalDateTime(EXPLORE_BENIN_TIME_ZONE).date
    val monday = today.plus(1 - today.dayOfWeek.isoDayNumber, DateTimeUnit.DAY)
    val monthStart = LocalDate(today.year, today.month, 1)
    val nextMonthStart = monthStart.plus(1, DateTimeUnit.MONTH)
    val (start, end) = when (this) {
        ExploreEventPeriod.All -> return null
        ExploreEventPeriod.Today -> today to today.plus(1, DateTimeUnit.DAY)
        ExploreEventPeriod.Weekend -> monday.plus(SATURDAY_OFFSET, DateTimeUnit.DAY) to monday.plus(
            DAYS_PER_WEEK,
            DateTimeUnit.DAY,
        )
        ExploreEventPeriod.ThisWeek -> monday to monday.plus(DAYS_PER_WEEK, DateTimeUnit.DAY)
        ExploreEventPeriod.ThisMonth -> monthStart to nextMonthStart
        ExploreEventPeriod.NextMonth -> nextMonthStart to nextMonthStart.plus(1, DateTimeUnit.MONTH)
    }
    return ExploreEventWindow(
        startAtEpochMilliseconds = start.atStartOfDayIn(EXPLORE_BENIN_TIME_ZONE).toEpochMilliseconds(),
        endExclusiveAtEpochMilliseconds = end.atStartOfDayIn(EXPLORE_BENIN_TIME_ZONE).toEpochMilliseconds(),
    )
}

private const val SATURDAY_OFFSET = 5
private const val DAYS_PER_WEEK = 7
