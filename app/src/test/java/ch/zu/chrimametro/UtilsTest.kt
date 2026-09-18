package ch.zu.chrimametro

import org.junit.Test
import org.junit.Assert.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class UtilsTest {

    /**
     * Test 1: Add month basic case
     * Jan 2025 + 1 month = Feb 2025
     */
    @Test
    fun testAddMonthBasic() {
        val input = "Jan 2025"
        val expected = "Feb 2025"
        val result = Utils.addMonth(input)
        
        assertEquals("Adding month to Jan 2025 should give Feb 2025", expected, result)
    }

    /**
     * Test 2: Add month December to January (year rollover)
     * Dec 2024 + 1 month = Jan 2025
     */
    @Test
    fun testAddMonthYearRollover() {
        val input = "Dec 2024"
        val expected = "Jan 2025"
        val result = Utils.addMonth(input)
        
        assertEquals("December should roll over to next year", expected, result)
    }

    /**
     * Test 3: Add month multiple times
     * Jan 2025 + 12 months = Jan 2026
     */
    @Test
    fun testAddMonthMultipleTimes() {
        var current = "Jan 2025"
        repeat(12) {
            current = Utils.addMonth(current)
        }
        
        assertEquals("Adding 12 months should advance a full year", "Jan 2026", current)
    }

    /**
     * Test 4: Add month February (variable length)
     * Feb 2025 + 1 month = Mar 2025
     */
    @Test
    fun testAddMonthFebruary() {
        val input = "Feb 2025"
        val expected = "Mar 2025"
        val result = Utils.addMonth(input)
        
        assertEquals("February should advance to March", expected, result)
    }

    /**
     * Test 5: Add month through all months of year
     * Verify all month transitions
     */
    @Test
    fun testAddMonthAllTransitions() {
        val months = listOf(
            "Jan 2025", "Feb 2025", "Mar 2025", "Apr 2025", "May 2025", "Jun 2025",
            "Jul 2025", "Aug 2025", "Sep 2025", "Oct 2025", "Nov 2025", "Dec 2025"
        )

        for (i in 0 until months.size - 1) {
            val next = Utils.addMonth(months[i])
            assertEquals("Should transition from ${months[i]} to ${months[i + 1]}", 
                months[i + 1], next)
        }
    }

    /**
     * Test 6: Get current month format
     * Should return format like "Jan 2025"
     */
    @Test
    fun testGetCurrentMonth() {
        val currentMonth = Utils.getCurrentMonth()
        
        // Should match pattern "XXX YYYY"
        val pattern = Regex("[A-Z][a-z]{2} \\d{4}")
        assertTrue("Current month should match pattern 'XXX YYYY'", pattern.matches(currentMonth))
    }

    /**
     * Test 7: Get current month is not empty
     */
    @Test
    fun testGetCurrentMonthNotEmpty() {
        val currentMonth = Utils.getCurrentMonth()
        
        assertNotNull("Current month should not be null", currentMonth)
        assertTrue("Current month should not be empty", currentMonth.isNotEmpty())
    }

    /**
     * Test 8: Current month changes when time passes
     * This test may be flaky if run at month boundary, but generally should work
     */
    @Test
    fun testGetCurrentMonthConsistency() {
        val month1 = Utils.getCurrentMonth()
        val month2 = Utils.getCurrentMonth()
        
        // In the same test run, should be identical
        assertEquals("Multiple calls should return same month in same test", month1, month2)
    }

    /**
     * Test 9: Calculate percentage increase
     * Increase from 100 to 150 = 50%
     */
    @Test
    fun testCalculatePercentageIncrease() {
        val result = Utils.calculateThePercentage(150.0, 100.0)
        
        assertEquals("Increase from 100 to 150 should be 50%", "50.000", result)
    }

    /**
     * Test 10: Calculate percentage decrease
     * Decrease from 100 to 50 = -50%
     */
    @Test
    fun testCalculatePercentageDecrease() {
        val result = Utils.calculateThePercentage(50.0, 100.0)
        
        assertEquals("Decrease from 100 to 50 should be -50%", "-50.000", result)
    }

    /**
     * Test 11: Calculate percentage no change
     * No change should return empty string
     */
    @Test
    fun testCalculatePercentageNoChange() {
        val result = Utils.calculateThePercentage(100.0, 100.0)
        
        assertEquals("No change should return empty string", "", result)
    }

    /**
     * Test 12: Calculate percentage small change
     * 100 to 101 = 1%
     */
    @Test
    fun testCalculatePercentageSmallChange() {
        val result = Utils.calculateThePercentage(101.0, 100.0)
        
        assertEquals("1% increase should be formatted correctly", "1.000", result)
    }

    /**
     * Test 13: Calculate percentage decimal precision
     * Should return 3 decimal places
     */
    @Test
    fun testCalculatePercentagePrecision() {
        val result = Utils.calculateThePercentage(100.333, 100.0)
        
        // (100.333 - 100) / 100 * 100 = 0.333%
        assertEquals("Should have 3 decimal places", "0.333", result)
    }

    /**
     * Test 14: Calculate percentage negative to positive
     * -50 to 50 = 200%
     */
    @Test
    fun testCalculatePercentageNegativeToPositive() {
        val result = Utils.calculateThePercentage(50.0, -50.0)
        
        // (50 - (-50)) / (-50) * 100 = -200%
        assertTrue("Should handle negative initial values", result.contains("-200"))
    }

    /**
     * Test 15: Calculate percentage with large numbers
     * 1000000 to 1500000 = 50%
     */
    @Test
    fun testCalculatePercentageLargeNumbers() {
        val result = Utils.calculateThePercentage(1500000.0, 1000000.0)
        
        assertEquals("Should handle large numbers", "50.000", result)
    }

    /**
     * Test 16: Calculate percentage with decimals
     * 10.5 to 21 = 100%
     */
    @Test
    fun testCalculatePercentageWithDecimals() {
        val result = Utils.calculateThePercentage(21.0, 10.5)
        
        assertEquals("Should handle decimal inputs", "100.000", result)
    }

    /**
     * Test 17: Filter and sum - all values present
     */
    @Test
    fun testFilterAndSumAllPresent() {
        val list = listOf(10, 20, 30)
        val sum = list.fold(0) { acc, value -> acc + value }
        
        assertEquals("Sum should be 60", 60, sum)
    }

    /**
     * Test 18: Filter null values
     */
    @Test
    fun testFilterNullValues() {
        val list: List<Int?> = listOf(10, null, 30, null, 20)
        val sum = list.filterNotNull().sum()
        
        assertEquals("Nulls should be filtered", 60, sum)
    }

    /**
     * Test 19: Sum empty list
     */
    @Test
    fun testSumEmpty() {
        val list: List<Int?> = emptyList()
        val sum = list.filterNotNull().sum()
        
        assertEquals("Empty list sum should be 0", 0, sum)
    }

    /**
     * Test 20: Sum all nulls
     */
    @Test
    fun testSumAllNulls() {
        val list: List<Int?> = listOf(null, null, null)
        val sum = list.filterNotNull().sum()
        
        assertEquals("All nulls should sum to 0", 0, sum)
    }

    /**
     * Test 21: Map and sum with selector
     */
    @Test
    fun testMapAndSum() {
        data class Item(val value: Int?)
        val list = listOf(Item(10), Item(20), Item(null), Item(30))
        val sum = list.mapNotNull { it.value }.sum()
        
        assertEquals("Should sum values from objects", 60, sum)
    }

    /**
     * Test 22: Add month six months
     * Jun 2025 + 6 months = Dec 2025
     */
    @Test
    fun testAddMonthSixMonths() {
        var current = "Jun 2025"
        repeat(6) {
            current = Utils.addMonth(current)
        }
        
        assertEquals("June + 6 months should be December", "Dec 2025", current)
    }

    /**
     * Test 23: Add month three times year
     * Jan 2025 + 36 months = Jan 2028
     */
    @Test
    fun testAddMonthThreeYears() {
        var current = "Jan 2025"
        repeat(36) {
            current = Utils.addMonth(current)
        }
        
        assertEquals("36 months should advance 3 years", "Jan 2028", current)
    }

    /**
     * Test 24: Percentage calculation symmetry
     * If 100 to 150 is +50%, then 150 to 100 should be -33.333%
     */
    @Test
    fun testCalculatePercentageSymmetry() {
        val forward = Utils.calculateThePercentage(150.0, 100.0)
        val backward = Utils.calculateThePercentage(100.0, 150.0)
        
        assertEquals("Forward calculation should be 50%", "50.000", forward)
        assertTrue("Backward should be negative", backward.contains("-"))
    }

    /**
     * Test 25: Add month specific edge cases
     * Test March (31 days) to April (30 days)
     */
    @Test
    fun testAddMonthMarchToApril() {
        val input = "Mar 2025"
        val expected = "Apr 2025"
        val result = Utils.addMonth(input)
        
        assertEquals("March should transition to April", expected, result)
    }

    /**
     * Test 26: Calculate percentage very small numbers
     * 0.001 to 0.002 = 100%
     */
    @Test
    fun testCalculatePercentageVerySmallNumbers() {
        val result = Utils.calculateThePercentage(0.002, 0.001)
        
        assertEquals("Should handle very small numbers", "100.000", result)
    }

    /**
     * Test 27: Calculate percentage fractional change
     * 1000 to 1001.5 = 0.15%
     */
    @Test
    fun testCalculatePercentageFractionalChange() {
        val result = Utils.calculateThePercentage(1001.5, 1000.0)
        
        assertEquals("Should show fractional percentage", "0.150", result)
    }
}
