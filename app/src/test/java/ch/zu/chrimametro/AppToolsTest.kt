package ch.zu.chrimametro.ui

import androidx.compose.ui.graphics.Color
import org.junit.Test
import org.junit.Assert.*

class AppToolsTest {

    /**
     * Test 1: getCashFlowGradient - Excellent (> 30%)
     * Should return blue gradient
     */
    @Test
    fun testCashFlowGradientExcellent() {
        val gradient = getCashFlowGradient(35f)
        
        assertNotNull("Gradient should not be null", gradient)
        assertEquals("First color should be light blue", Color(0xFF64B5F6), gradient.first)
        assertEquals("Second color should be blue", Color(0xFF2196F3), gradient.second)
    }

    /**
     * Test 2: getCashFlowGradient - Solid (15-30%)
     * Should return green gradient
     */
    @Test
    fun testCashFlowGradientSolid() {
        val gradient = getCashFlowGradient(22f)
        
        assertNotNull("Gradient should not be null", gradient)
        assertEquals("First color should be light green", Color(0x81C784), gradient.first)
        assertEquals("Second color should be green", Color(0xFF4CAF50), gradient.second)
    }

    /**
     * Test 3: getCashFlowGradient - Growing (0-15%)
     * Should return dark yellow gradient
     */
    @Test
    fun testCashFlowGradientGrowing() {
        val gradient = getCashFlowGradient(10f)
        
        assertNotNull("Gradient should not be null", gradient)
        assertEquals("First color should be light dark yellow", Color(0xFFFFB74D), gradient.first)
        assertEquals("Second color should be dark yellow", Color(0xFFFFA000), gradient.second)
    }

    /**
     * Test 4: getCashFlowGradient - In Deficit (< 0%)
     * Should return red gradient
     */
    @Test
    fun testCashFlowGradientDeficit() {
        val gradient = getCashFlowGradient(-15f)
        
        assertNotNull("Gradient should not be null", gradient)
        assertEquals("First color should be light red", Color(0xFFEF5350), gradient.first)
        assertEquals("Second color should be red", Color(0xFFE53935), gradient.second)
    }

    /**
     * Test 5: getCashFlowGradient boundary at 30%
     * Exactly at 30% should return green (Solid)
     */
    @Test
    fun testCashFlowGradientBoundary30() {
        val gradient = getCashFlowGradient(30f)
        
        // At exactly 30, the condition is: percent in 15f..30f
        assertEquals("At 30%, should be in Solid range", Color(0x81C784), gradient.first)
        assertEquals("At 30%, should be in Solid range", Color(0xFF4CAF50), gradient.second)
    }

    /**
     * Test 6: getCashFlowGradient boundary at 15%
     * Exactly at 15% should return yellow (Growing)
     */
    @Test
    fun testCashFlowGradientBoundary15() {
        val gradient = getCashFlowGradient(15f)
        
        // At exactly 15, the condition is: percent in 15f..30f (overlaps)
        // But it should match Solid range
        assertEquals("At 15%, should be in Solid range", Color(0x81C784), gradient.first)
    }

    /**
     * Test 7: getCashFlowGradient boundary at 0%
     * Exactly at 0% should return yellow (Growing)
     */
    @Test
    fun testCashFlowGradientBoundary0() {
        val gradient = getCashFlowGradient(0f)
        
        // At exactly 0, the condition is: percent in 0f..15f
        assertEquals("At 0%, should be in Growing range", CASH_FLOW_GROWING_COLOR_LIGHT, gradient.first)
        assertEquals("At 0%, should be in Growing range", CASH_FLOW_GROWING_COLOR_PRIMARY, gradient.second)
    }

    /**
     * Test 8: getCashFlowBackground - High savings (3000+ CHF)
     * Should return green
     */
    @Test
    fun testCashFlowBackgroundHighSavings() {
        val color = getCashFlowBackground(3500.0)
        assertEquals("High savings should be green", Color(0xFF4CAF50), color)
    }

    /**
     * Test 9: getCashFlowBackground - Good savings (2500+ CHF)
     * Should return light green
     */
    @Test
    fun testCashFlowBackgroundGoodSavings() {
        val color = getCashFlowBackground(2750.0)
        assertEquals("Good savings should be light green", Color(0xFF8BC34A), color)
    }

    /**
     * Test 10: getCashFlowBackground - Medium savings (2000+ CHF)
     * Should return yellow
     */
    @Test
    fun testCashFlowBackgroundMediumSavings() {
        val color = getCashFlowBackground(2200.0)
        assertEquals("Medium savings should be yellow", Color(0xFFFFEB3B), color)
    }

    /**
     * Test 11: getCashFlowBackground - Low savings (1500+ CHF)
     * Should return orange-yellow
     */
    @Test
    fun testCashFlowBackgroundLowSavings() {
        val color = getCashFlowBackground(1800.0)
        assertEquals("Low savings should be orange-yellow", Color(0xFFFF9800), color)
    }

    /**
     * Test 12: getCashFlowBackground - Very low savings (1000+ CHF)
     * Should return orange
     */
    @Test
    fun testCashFlowBackgroundVeryLowSavings() {
        val color = getCashFlowBackground(1200.0)
        assertEquals("Very low savings should be orange", Color(0xFFFF5722), color)
    }

    /**
     * Test 13: getCashFlowBackground - Critical savings (< 1000 CHF)
     * Should return red
     */
    @Test
    fun testCashFlowBackgroundCriticalSavings() {
        val color = getCashFlowBackground(500.0)
        assertEquals("Critical savings should be red", Color(0xFFE91E63), color)
    }

    /**
     * Test 14: getCashFlowBackground negative savings
     * Should return red
     */
    @Test
    fun testCashFlowBackgroundNegativeSavings() {
        val color = getCashFlowBackground(-1000.0)
        assertEquals("Negative savings should be red", Color(0xFFE91E63), color)
    }

    /**
     * Test 15: getWeatherColor - Excellent (>= 40%)
     * Should return green
     */
    @Test
    fun testWeatherColorExcellent() {
        val color = getWeatherColor(45f)
        assertEquals("Excellent weather should be green", Color(0xFF4CAF50), color)
    }

    /**
     * Test 16: getWeatherColor - Good (>= 25%)
     * Should return amber/yellow
     */
    @Test
    fun testWeatherColorGood() {
        val color = getWeatherColor(30f)
        assertEquals("Good weather should be amber", Color(0xFFFFC107), color)
    }

    /**
     * Test 17: getWeatherColor - Bad (>= 10%)
     * Should return orange
     */
    @Test
    fun testWeatherColorBad() {
        val color = getWeatherColor(15f)
        assertEquals("Bad weather should be orange", Color(0xFFFF7043), color)
    }

    /**
     * Test 18: getWeatherColor - Very bad (< 10%)
     * Should return red
     */
    @Test
    fun testWeatherColorVeryBad() {
        val color = getWeatherColor(5f)
        assertEquals("Very bad weather should be red", Color(0xFFE53935), color)
    }

    /**
     * Test 19: fromEmojiToColor - Sun emoji
     */
    @Test
    fun testFromEmojiToColorSun() {
        val color = fromEmojiToColor("☀️")
        assertEquals("Sun emoji should map to green", Color(0xFF4CAF50), color)
    }

    /**
     * Test 20: fromEmojiToColor - Sun+Cloud emoji
     */
    @Test
    fun testFromEmojiToColorSunCloud() {
        val color = fromEmojiToColor("🌤️")
        assertEquals("Sun+Cloud emoji should map to yellow", Color(0xFFFFEB3B), color)
    }

    /**
     * Test 21: fromEmojiToColor - Rain emoji
     */
    @Test
    fun testFromEmojiToColorRain() {
        val color = fromEmojiToColor("🌧️")
        assertEquals("Rain emoji should map to orange", WEATHER_BAD_COLOR, color)
    }

    /**
     * Test 22: fromEmojiToColor - Unknown emoji
     */
    @Test
    fun testFromEmojiToColorUnknown() {
        val color = fromEmojiToColor("❓")
        assertEquals("Unknown emoji should map to purple", Color(0xFF673AB7), color)
    }

    /**
     * Test 23: getWeatherGradient - Excellent (>= 40%)
     * Should return warm gold gradient
     */
    @Test
    fun testWeatherGradientExcellent() {
        val gradient = getWeatherGradient(50f)
        
        assertEquals("Excellent gradient start should be warm gold", Color(0xFFFCD34D), gradient.first)
        assertEquals("Excellent gradient end should be amber", Color(0xFFF59E0B), gradient.second)
    }

    /**
     * Test 24: getWeatherGradient - Good (>= 25%)
     * Should return sky blue gradient
     */
    @Test
    fun testWeatherGradientGood() {
        val gradient = getWeatherGradient(30f)
        
        assertEquals("Good gradient start should be light blue", Color(0xFF93C5FD), gradient.first)
        assertEquals("Good gradient end should be sky blue", Color(0xFF60A5FA), gradient.second)
    }

    /**
     * Test 25: getWeatherGradient - Bad (>= 10%)
     * Should return steel grey gradient
     */
    @Test
    fun testWeatherGradientBad() {
        val gradient = getWeatherGradient(15f)
        
        assertEquals("Bad gradient start should be steel grey", Color(0xFF64748B), gradient.first)
        assertEquals("Bad gradient end should be darker grey", Color(0xFF475569), gradient.second)
    }

    /**
     * Test 26: getWeatherGradient - Very bad (< 10%)
     * Should return near-black gradient
     */
    @Test
    fun testWeatherGradientVeryBad() {
        val gradient = getWeatherGradient(5f)
        
        assertEquals("Very bad gradient start should be dark grey", Color(0xFF374151), gradient.first)
        assertEquals("Very bad gradient end should be near-black", Color(0xFF111827), gradient.second)
    }

    /**
     * Test 27: Cash flow consistency across all tiers
     * Verify that all percentages map to correct tiers
     */
    @Test
    fun testCashFlowTierConsistency() {
        // Test all 4 tiers
        val excellentGradient = getCashFlowGradient(50f)  // > 30%
        val solidGradient = getCashFlowGradient(20f)      // 15-30%
        val growingGradient = getCashFlowGradient(8f)     // 0-15%
        val deficitGradient = getCashFlowGradient(-5f)    // < 0%

        // All should be different
        assertNotEquals("Excellent and Solid should differ", 
            excellentGradient.first, solidGradient.first)
        assertNotEquals("Solid and Growing should differ", 
            solidGradient.first, growingGradient.first)
        assertNotEquals("Growing and Deficit should differ", 
            growingGradient.first, deficitGradient.first)
    }

    /**
     * Test 28: Cash flow boundary transition (30% to 30.1%)
     * Should transition from Solid to Excellent
     */
    @Test
    fun testCashFlowBoundaryTransition30() {
        val at30 = getCashFlowGradient(30f)
        val above30 = getCashFlowGradient(30.1f)

        // At 30 should be Solid (green)
        assertEquals("At 30% should be Solid", Color(0x81C784), at30.first)
        
        // Above 30 should be Excellent (blue)
        assertEquals("Above 30% should be Excellent", Color(0xFF64B5F6), above30.first)
    }

    /**
     * Test 29: Negative percentage extremes
     * Very negative should still be handled correctly
     */
    @Test
    fun testNegativePercentageExtremes() {
        val gradient = getCashFlowGradient(-100f)
        
        assertEquals("Very negative should be red deficit", Color(0xFFEF5350), gradient.first)
        assertEquals("Very negative should be red deficit", Color(0xFFE53935), gradient.second)
    }

    /**
     * Test 30: Very high percentage
     * Very high should still be handled correctly
     */
    @Test
    fun testVeryHighPercentage() {
        val gradient = getCashFlowGradient(100f)
        
        assertEquals("Very high should be blue excellent", Color(0xFF64B5F6), gradient.first)
        assertEquals("Very high should be blue excellent", Color(0xFF2196F3), gradient.second)
    }
}
