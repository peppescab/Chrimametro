package ch.zu.chrimametro.ui.expense

import org.junit.Test
import org.junit.Assert.*
import kotlin.math.abs

class MonthWithdrawModelTest {

    /**
     * Test 1: Basic net calculation
     * Net = Salary - Expenses - FixedCosts
     */
    @Test
    fun testBasicNetCalculation() {
        val model = MonthWithdrawModel(
            name = "January",
            expenses = mutableListOf(100f, 50f, 75f),
            salary = 5000f,
            fixedCosts = 1000f
        )

        val expectedNet = 5000 - (100 + 50 + 75) - 1000
        val actualNet = model.getNet()

        assertEquals("Net should be 3775", 3775.0, actualNet, 0.01)
    }

    /**
     * Test 2: Zero expenses
     * Net should equal Salary - FixedCosts
     */
    @Test
    fun testZeroExpenses() {
        val model = MonthWithdrawModel(
            name = "February",
            expenses = mutableListOf(),
            salary = 4000f,
            fixedCosts = 1500f
        )

        val expectedNet = 4000 - 1500
        val actualNet = model.getNet()

        assertEquals("Net with zero expenses should be 2500", 2500.0, actualNet, 0.01)
    }

    /**
     * Test 3: Negative net (deficit)
     * Expenses + FixedCosts > Salary
     */
    @Test
    fun testNegativeNet() {
        val model = MonthWithdrawModel(
            name = "March",
            expenses = mutableListOf(1000f, 1500f, 800f),
            salary = 3000f,
            fixedCosts = 500f
        )

        val expectedNet = 3000 - (1000 + 1500 + 800) - 500
        val actualNet = model.getNet()

        assertEquals("Net should be -800", -800.0, actualNet, 0.01)
    }

    /**
     * Test 4: Total expenses calculation
     * Total = sum of all expenses
     */
    @Test
    fun testTotalExpensesCalculation() {
        val model = MonthWithdrawModel(
            name = "April",
            expenses = mutableListOf(250f, 300f, 150f, 100f),
            salary = 5000f,
            fixedCosts = 1000f
        )

        val expectedTotal = 250 + 300 + 150 + 100
        val actualTotal = model.getTotal()

        assertEquals("Total should be 800", 800.0, actualTotal, 0.01)
    }

    /**
     * Test 5: Cash flow percentage - Excellent (> 30%)
     * CashFlow% = (Net / Salary) * 100
     */
    @Test
    fun testCashFlowExcellent() {
        val model = MonthWithdrawModel(
            name = "May",
            expenses = mutableListOf(500f, 300f),
            salary = 5000f,
            fixedCosts = 1000f
        )

        // Net = 5000 - 800 - 1000 = 3200
        // CashFlow = (3200 / 5000) * 100 = 64%
        val expectedCashFlow = 64f
        val actualCashFlow = model.getPercentageCashFlow()

        assertEquals("Cash flow should be 64%", expectedCashFlow, actualCashFlow, 0.1f)
    }

    /**
     * Test 6: Cash flow percentage - Solid (15-30%)
     */
    @Test
    fun testCashFlowSolid() {
        val model = MonthWithdrawModel(
            name = "June",
            expenses = mutableListOf(800f, 700f),
            salary = 5000f,
            fixedCosts = 1000f
        )

        // Net = 5000 - 1500 - 1000 = 2500
        // CashFlow = (2500 / 5000) * 100 = 50%
        val expectedCashFlow = 50f
        val actualCashFlow = model.getPercentageCashFlow()

        assertEquals("Cash flow should be 50%", expectedCashFlow, actualCashFlow, 0.1f)
    }

    /**
     * Test 7: Cash flow percentage - Growing (0-15%)
     */
    @Test
    fun testCashFlowGrowing() {
        val model = MonthWithdrawModel(
            name = "July",
            expenses = mutableListOf(1000f, 1200f, 1300f),
            salary = 5000f,
            fixedCosts = 800f
        )

        // Net = 5000 - 3500 - 800 = 700
        // CashFlow = (700 / 5000) * 100 = 14%
        val expectedCashFlow = 14f
        val actualCashFlow = model.getPercentageCashFlow()

        assertEquals("Cash flow should be 14%", expectedCashFlow, actualCashFlow, 0.1f)
    }

    /**
     * Test 8: Cash flow percentage - In Deficit (< 0%)
     */
    @Test
    fun testCashFlowDeficit() {
        val model = MonthWithdrawModel(
            name = "August",
            expenses = mutableListOf(2000f, 1500f, 1200f),
            salary = 4000f,
            fixedCosts = 500f
        )

        // Net = 4000 - 4700 - 500 = -1200
        // CashFlow = (-1200 / 4000) * 100 = -30%
        val expectedCashFlow = -30f
        val actualCashFlow = model.getPercentageCashFlow()

        assertEquals("Cash flow should be -30%", expectedCashFlow, actualCashFlow, 0.1f)
    }

    /**
     * Test 9: Cash flow with zero salary (edge case)
     * Should handle gracefully or throw appropriate error
     */
    @Test
    fun testCashFlowZeroSalary() {
        val model = MonthWithdrawModel(
            name = "September",
            expenses = mutableListOf(500f),
            salary = 0f,
            fixedCosts = 100f
        )

        // This will result in NaN or Infinity - should be handled
        val cashFlow = model.getPercentageCashFlow()
        assertTrue("Cash flow with zero salary should be NaN or Infinity", 
            cashFlow.isNaN() || cashFlow.isInfinite())
    }

    /**
     * Test 10: Average expenses calculation
     */
    @Test
    fun testAverageExpenses() {
        val model = MonthWithdrawModel(
            name = "October",
            expenses = mutableListOf(100f, 200f, 300f, 400f),
            salary = 5000f,
            fixedCosts = 1000f
        )

        val expectedAverage = (100 + 200 + 300 + 400) / 4f
        val actualAverage = model.getAverage()

        assertEquals("Average should be 250", 250f, actualAverage, 0.01f)
    }

    /**
     * Test 11: Average with empty expenses
     */
    @Test
    fun testAverageEmptyExpenses() {
        val model = MonthWithdrawModel(
            name = "November",
            expenses = mutableListOf(),
            salary = 5000f,
            fixedCosts = 1000f
        )

        val expectedAverage = 0f
        val actualAverage = model.getAverage()

        assertEquals("Average with empty expenses should be 0", expectedAverage, actualAverage, 0.01f)
    }

    /**
     * Test 12: Net with house and insurance costs
     * FixedCosts = houseCost + insuranceCost
     */
    @Test
    fun testNetWithHouseAndInsuranceCosts() {
        val model = MonthWithdrawModel(
            name = "December",
            expenses = mutableListOf(300f, 200f),
            salary = 5000f,
            fixedCosts = 1500f,
            houseCost = 1000f,
            insuranceCost = 500f
        )

        // Net = 5000 - 500 - 1500 = 3000
        val expectedNet = 3000.0
        val actualNet = model.getNet()

        assertEquals("Net should be 3000", expectedNet, actualNet, 0.01)
    }

    /**
     * Test 13: Multiple months comparison
     * Verify calculations for multiple months don't interfere
     */
    @Test
    fun testMultipleMonthsIndependence() {
        val month1 = MonthWithdrawModel(
            name = "Month1",
            expenses = mutableListOf(100f),
            salary = 1000f,
            fixedCosts = 100f
        )

        val month2 = MonthWithdrawModel(
            name = "Month2",
            expenses = mutableListOf(500f),
            salary = 5000f,
            fixedCosts = 500f
        )

        val net1 = month1.getNet()
        val net2 = month2.getNet()

        assertEquals("Month1 net should be 800", 800.0, net1, 0.01)
        assertEquals("Month2 net should be 4000", 4000.0, net2, 0.01)
    }

    /**
     * Test 14: Very large amounts
     */
    @Test
    fun testLargeAmounts() {
        val model = MonthWithdrawModel(
            name = "Large",
            expenses = mutableListOf(10000f, 15000f, 20000f),
            salary = 100000f,
            fixedCosts = 10000f
        )

        val expectedNet = 100000 - (10000 + 15000 + 20000) - 10000
        val actualNet = model.getNet()

        assertEquals("Net with large amounts should be 45000", 45000.0, actualNet, 0.01)
    }

    /**
     * Test 15: Cash flow boundaries
     * Test values at exact boundaries: 0%, 15%, 30%
     */
    @Test
    fun testCashFlowBoundary0Percent() {
        // Net = 0, CashFlow = 0%
        val model = MonthWithdrawModel(
            name = "Boundary0",
            expenses = mutableListOf(1000f),
            salary = 3000f,
            fixedCosts = 2000f
        )

        val cashFlow = model.getPercentageCashFlow()
        assertEquals("Cash flow at boundary should be 0%", 0f, cashFlow, 0.1f)
    }

    /**
     * Test 16: Cash flow boundary 15%
     */
    @Test
    fun testCashFlowBoundary15Percent() {
        // Net = 750 (15% of 5000)
        val model = MonthWithdrawModel(
            name = "Boundary15",
            expenses = mutableListOf(800f),
            salary = 5000f,
            fixedCosts = 3450f
        )

        val cashFlow = model.getPercentageCashFlow()
        assertEquals("Cash flow at 15% boundary", 15f, cashFlow, 0.1f)
    }

    /**
     * Test 17: Cash flow boundary 30%
     */
    @Test
    fun testCashFlowBoundary30Percent() {
        // Net = 1500 (30% of 5000)
        val model = MonthWithdrawModel(
            name = "Boundary30",
            expenses = mutableListOf(1000f),
            salary = 5000f,
            fixedCosts = 2500f
        )

        val cashFlow = model.getPercentageCashFlow()
        assertEquals("Cash flow at 30% boundary", 30f, cashFlow, 0.1f)
    }
}
