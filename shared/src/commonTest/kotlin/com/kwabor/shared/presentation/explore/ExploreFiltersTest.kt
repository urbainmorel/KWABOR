package com.kwabor.shared.presentation.explore

import com.kwabor.shared.domain.explore.ExploreEventWindow
import com.kwabor.shared.domain.explore.ExplorePriceRange
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class ExploreFiltersTest {
    @Test
    fun priceBoundsAllowZeroAndOpenEndsButRejectInvalidAmounts() {
        assertEquals(ExplorePriceRange(), parseExplorePriceRange("", ""))
        assertEquals(ExplorePriceRange(minimumXof = 0), parseExplorePriceRange("0", ""))
        assertEquals(ExplorePriceRange(maximumXof = 25_000), parseExplorePriceRange("", "25000"))
        assertEquals(ExplorePriceRange(500, 500), parseExplorePriceRange("500", "500"))
        assertNull(parseExplorePriceRange("2000", "1000"))
        assertNull(parseExplorePriceRange("-1", ""))
        assertNull(parseExplorePriceRange("", "2147483648"))
        assertNull(parseExplorePriceRange("12.5", ""))
    }

    @Test
    fun todayStartsAtMidnightInBeninEvenWhenUtcIsStillOnThePreviousDay() {
        assertEquals(
            window("2026-12-08T23:00:00Z", "2026-12-09T23:00:00Z"),
            ExploreEventPeriod.Today.windowAt(epoch("2026-12-08T23:10:00Z")),
        )
    }

    @Test
    fun weekendIncludesSaturdayAndSundayAndNextMonthHandlesYearRollover() {
        val sunday = epoch("2026-12-13T14:00:00Z")
        assertEquals(
            window("2026-12-11T23:00:00Z", "2026-12-13T23:00:00Z"),
            ExploreEventPeriod.Weekend.windowAt(sunday),
        )
        assertEquals(
            window("2026-12-06T23:00:00Z", "2026-12-13T23:00:00Z"),
            ExploreEventPeriod.ThisWeek.windowAt(sunday),
        )
        assertEquals(
            window("2026-12-31T23:00:00Z", "2027-01-31T23:00:00Z"),
            ExploreEventPeriod.NextMonth.windowAt(sunday),
        )
        assertNull(ExploreEventPeriod.All.windowAt(sunday))
    }
}

private fun window(start: String, end: String): ExploreEventWindow = ExploreEventWindow(epoch(start), epoch(end))

private fun epoch(isoDate: String): Long = Instant.parse(isoDate).toEpochMilliseconds()
