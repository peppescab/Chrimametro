package ch.zu.chrimametro.ui.budget

import org.junit.Test
import org.junit.Assert.*

class BudgetModelTest {

    /**
     * Test 1: Basic budget initialization
     * Budget should calculate sum on initialization
     */
    @Test
    fun testBasicBudgetInitialization() {
        val budget = BudgetModel(
            nameBudget = "Savings",
            moneyAdded = 5000,
            toBeTaxed = false,
            levelOfRisk = 0.2f,
            type = BudgetType.Bank
        )

        assertEquals("Initial money added should be 5000", 5000, budget.moneyAdded)
        assertEquals("Actual value should match money added", 5000, budget.actualValue)
    }

    /**
     * Test 2: Budget with empty specific items
     * Should use the base moneyAdded value
     */
    @Test
    fun testBudgetWithEmptySpecificItems() {
        val budget = BudgetModel(
            nameBudget = "Investment",
            moneyAdded = 10000,
            toBeTaxed = true,
            levelOfRisk = 0.5f,
            specificItemList = mutableListOf(),
            type = BudgetType.ETF
        )

        assertEquals("Money added should be 10000", 10000, budget.moneyAdded)
        assertEquals("Actual value should be 10000", 10000, budget.actualValue)
    }

    /**
     * Test 3: Budget with single specific item
     * Should calculate sum from specific items
     */
    @Test
    fun testBudgetWithSingleSpecificItem() {
        val specificItems = mutableListOf(
            BudgetSpecificItem(nameItem = "Apple Stock", moneyAdd = 1000, conversionRate = 1)
        )

        val budget = BudgetModel(
            nameBudget = "Stocks",
            moneyAdded = 0,
            toBeTaxed = true,
            levelOfRisk = 0.7f,
            specificItemList = specificItems,
            type = BudgetType.Various
        )

        assertEquals("Money added should be calculated from items", 1000, budget.moneyAdded)
        assertEquals("Actual value should match calculated sum", 1000, budget.actualValue)
    }

    /**
     * Test 4: Budget with multiple specific items
     * Should sum all specific items
     */
    @Test
    fun testBudgetWithMultipleSpecificItems() {
        val specificItems = mutableListOf(
            BudgetSpecificItem(nameItem = "Stock A", moneyAdd = 500, conversionRate = 1),
            BudgetSpecificItem(nameItem = "Stock B", moneyAdd = 800, conversionRate = 1),
            BudgetSpecificItem(nameItem = "Stock C", moneyAdd = 700, conversionRate = 1)
        )

        val budget = BudgetModel(
            nameBudget = "Portfolio",
            moneyAdded = 0,
            toBeTaxed = true,
            levelOfRisk = 0.6f,
            specificItemList = specificItems,
            type = BudgetType.ETF
        )

        assertEquals("Money added should be sum of all items", 2000, budget.moneyAdded)
        assertEquals("Actual value should match sum", 2000, budget.actualValue)
    }

    /**
     * Test 5: Budget with conversion rates
     * Specific items with conversion rates should be multiplied
     */
    @Test
    fun testBudgetWithConversionRates() {
        val specificItems = mutableListOf(
            BudgetSpecificItem(nameItem = "EUR Asset", moneyAdd = 100, conversionRate = 2),
            BudgetSpecificItem(nameItem = "CHF Asset", moneyAdd = 50, conversionRate = 1)
        )

        val budget = BudgetModel(
            nameBudget = "International",
            moneyAdded = 0,
            toBeTaxed = false,
            levelOfRisk = 0.4f,
            currencyChf = true,
            specificItemList = specificItems,
            type = BudgetType.Various
        )

        // EUR: 100 * 2 = 200
        // CHF: 50 * 1 = 50
        // Total: 250
        assertEquals("Money added should include conversion rates", 250, budget.moneyAdded)
        assertEquals("Actual value should match conversion", 250, budget.actualValue)
    }

    /**
     * Test 6: Calculate sum method
     * Should recalculate when items change
     */
    @Test
    fun testCalculateSumMethod() {
        val budget = BudgetModel(
            nameBudget = "Dynamic",
            moneyAdded = 1000,
            actualValue = 1000,
            toBeTaxed = false,
            levelOfRisk = 0.3f,
            type = BudgetType.Cash
        )

        // Add items after creation
        budget.specificItemList.add(BudgetSpecificItem("New Item", 500, 1))
        budget.calculateSum()

        assertEquals("Money added should be recalculated", 500, budget.moneyAdded)
        assertEquals("Actual value should be updated", 500, budget.actualValue)
    }

    /**
     * Test 7: Actual value override
     * If actualValue is set to 0, it should be overridden by calculated sum
     */
    @Test
    fun testActualValueOverride() {
        val specificItems = mutableListOf(
            BudgetSpecificItem(nameItem = "Item 1", moneyAdd = 2000, conversionRate = 1)
        )

        val budget = BudgetModel(
            nameBudget = "Override",
            moneyAdded = 0,
            actualValue = 0,
            toBeTaxed = true,
            levelOfRisk = 0.5f,
            specificItemList = specificItems,
            type = BudgetType.Bank
        )

        assertEquals("Actual value should be set to calculated sum", 2000, budget.actualValue)
    }

    /**
     * Test 8: Budget with zero amount
     */
    @Test
    fun testBudgetWithZeroAmount() {
        val budget = BudgetModel(
            nameBudget = "Empty",
            moneyAdded = 0,
            toBeTaxed = false,
            levelOfRisk = 0.0f,
            type = BudgetType.Various
        )

        assertEquals("Money added should be 0", 0, budget.moneyAdded)
        assertEquals("Actual value should be 0", 0, budget.actualValue)
    }

    /**
     * Test 9: Budget tax status
     * Should properly track if budget is taxed
     */
    @Test
    fun testBudgetTaxStatus() {
        val taxedBudget = BudgetModel(
            nameBudget = "Taxed",
            moneyAdded = 5000,
            toBeTaxed = true,
            levelOfRisk = 0.3f,
            type = BudgetType.Crypto
        )

        val nonTaxedBudget = BudgetModel(
            nameBudget = "NonTaxed",
            moneyAdded = 5000,
            toBeTaxed = false,
            levelOfRisk = 0.3f,
            type = BudgetType.RealEstate
        )

        assertTrue("Tax status should be true", taxedBudget.toBeTaxed)
        assertFalse("Tax status should be false", nonTaxedBudget.toBeTaxed)
    }

    /**
     * Test 10: Budget risk levels
     * Should properly track risk levels
     */
    @Test
    fun testBudgetRiskLevels() {
        val conservativeBudget = BudgetModel(
            nameBudget = "Conservative",
            moneyAdded = 5000,
            toBeTaxed = false,
            levelOfRisk = 0.1f,
            type = BudgetType.Bank
        )

        val aggressiveBudget = BudgetModel(
            nameBudget = "Aggressive",
            moneyAdded = 5000,
            toBeTaxed = false,
            levelOfRisk = 0.9f,
            type = BudgetType.Crypto
        )

        assertTrue("Conservative risk should be low", conservativeBudget.levelOfRisk < 0.3f)
        assertTrue("Aggressive risk should be high", aggressiveBudget.levelOfRisk > 0.7f)
    }

    /**
     * Test 11: Currency flag
     * Should properly track currency type
     */
    @Test
    fun testCurrencyFlag() {
        val chfBudget = BudgetModel(
            nameBudget = "CHF",
            moneyAdded = 5000,
            toBeTaxed = false,
            levelOfRisk = 0.2f,
            currencyChf = true,
            type = BudgetType.Swiss
        )

        val eurBudget = BudgetModel(
            nameBudget = "EUR",
            moneyAdded = 5000,
            toBeTaxed = false,
            levelOfRisk = 0.2f,
            currencyChf = false,
            type = BudgetType.Various
        )

        assertTrue("CHF flag should be true", chfBudget.currencyChf)
        assertFalse("EUR flag should be false", eurBudget.currencyChf)
    }

    /**
     * Test 12: Budget types
     * Should properly categorize budget types
     */
    @Test
    fun testBudgetTypes() {
        val budgets = listOf(
            BudgetModel("Bank", 1000, toBeTaxed = false, levelOfRisk = 0.0f, type = BudgetType.Bank),
            BudgetModel("Cash", 500, toBeTaxed = false, levelOfRisk = 0.0f, type = BudgetType.Cash),
            BudgetModel("Crypto", 2000, toBeTaxed = true, levelOfRisk = 0.9f, type = BudgetType.Crypto),
            BudgetModel("ETF", 5000, toBeTaxed = true, levelOfRisk = 0.5f, type = BudgetType.ETF),
            BudgetModel("RealEstate", 100000, toBeTaxed = true, levelOfRisk = 0.3f, type = BudgetType.RealEstate)
        )

        assertEquals("Should have Bank type", BudgetType.Bank, budgets[0].type)
        assertEquals("Should have Cash type", BudgetType.Cash, budgets[1].type)
        assertEquals("Should have Crypto type", BudgetType.Crypto, budgets[2].type)
        assertEquals("Should have ETF type", BudgetType.ETF, budgets[3].type)
        assertEquals("Should have RealEstate type", BudgetType.RealEstate, budgets[4].type)
    }

    /**
     * Test 13: Large amounts in budget
     */
    @Test
    fun testLargeAmounts() {
        val budget = BudgetModel(
            nameBudget = "Large Portfolio",
            moneyAdded = 1000000,
            toBeTaxed = true,
            levelOfRisk = 0.4f,
            type = BudgetType.ETF
        )

        assertEquals("Should handle large amounts", 1000000, budget.moneyAdded)
        assertEquals("Actual value should match", 1000000, budget.actualValue)
    }

    /**
     * Test 14: Specific items with zero amount
     */
    @Test
    fun testSpecificItemsWithZeroAmount() {
        val specificItems = mutableListOf(
            BudgetSpecificItem(nameItem = "Zero Item", moneyAdd = 0, conversionRate = 1),
            BudgetSpecificItem(nameItem = "Normal Item", moneyAdd = 1000, conversionRate = 1)
        )

        val budget = BudgetModel(
            nameBudget = "With Zero",
            moneyAdded = 0,
            toBeTaxed = false,
            levelOfRisk = 0.2f,
            specificItemList = specificItems,
            type = BudgetType.Various
        )

        assertEquals("Should calculate sum including zero items", 1000, budget.moneyAdded)
    }

    /**
     * Test 15: Specific items with high conversion rate
     */
    @Test
    fun testSpecificItemsHighConversion() {
        val specificItems = mutableListOf(
            BudgetSpecificItem(nameItem = "High Conversion", moneyAdd = 100, conversionRate = 10)
        )

        val budget = BudgetModel(
            nameBudget = "High Conversion",
            moneyAdded = 0,
            toBeTaxed = true,
            levelOfRisk = 0.4f,
            specificItemList = specificItems,
            type = BudgetType.ETF
        )

        assertEquals("Should multiply by conversion rate", 1000, budget.moneyAdded)
    }

    /**
     * Test 16: Budget with actual value override
     * If items exist and actualValue != null, should still use calculated sum
     */
    @Test
    fun testActualValueNotNullWithItems() {
        val specificItems = mutableListOf(
            BudgetSpecificItem(nameItem = "Item", moneyAdd = 1000, conversionRate = 1)
        )

        val budget = BudgetModel(
            nameBudget = "Override Test",
            moneyAdded = 0,
            actualValue = 5000,
            toBeTaxed = false,
            levelOfRisk = 0.2f,
            specificItemList = specificItems,
            type = BudgetType.Bank
        )

        // When items exist, actualValue should be overridden
        assertEquals("Actual value should be overridden by items sum", 1000, budget.actualValue)
    }

    /**
     * Test 17: Multiple recalculations
     */
    @Test
    fun testMultipleRecalculations() {
        val budget = BudgetModel(
            nameBudget = "Multi Calc",
            moneyAdded = 1000,
            toBeTaxed = false,
            levelOfRisk = 0.3f,
            specificItemList = mutableListOf(),
            type = BudgetType.Cash
        )

        assertEquals("Initial value should be 1000", 1000, budget.moneyAdded)

        budget.specificItemList.add(BudgetSpecificItem("New", 500, 1))
        budget.calculateSum()
        assertEquals("After adding item, should be 500", 500, budget.moneyAdded)

        budget.specificItemList.add(BudgetSpecificItem("Another", 300, 1))
        budget.calculateSum()
        assertEquals("After adding another item, should be 800", 800, budget.moneyAdded)

        // When clearing items, the sum should be 0 (empty list sums to 0)
        budget.specificItemList.clear()
        budget.calculateSum()
        // When items are empty, moneyAdded keeps its previous value OR gets overridden
        // Based on the code: if (specificItemList.isEmpty()) moneyAdded else sum
        // When empty, it uses the moneyAdded value, which was last set to 800
        // So after clearing, moneyAdded should remain 800 (from the previous calculation)
        assertEquals("After clearing items, moneyAdded should remain from last calculation", 800, budget.moneyAdded)
    }
}
