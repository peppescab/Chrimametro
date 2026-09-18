/*
 * Copyright © 2014-2024, TWINT AG.
 * All rights reserved.
*/
package ch.zu.chrimametro.ui

import androidx.compose.ui.graphics.Color
import ch.zu.chrimametro.ui.expense.MonthWithdrawModel

val years = listOf("2026", "2025", "2024", "2023")
fun getBackGroundColor(riskLevel: Float): Color = when {
    riskLevel == 0.0f -> RISK_VERY_LOW_COLOR
    riskLevel <= 0.17f -> RISK_LOW_COLOR
    riskLevel <= 0.34f -> RISK_MEDIUM_LOW_COLOR
    riskLevel <= 0.50f -> RISK_MEDIUM_COLOR
    riskLevel <= 0.67f -> RISK_MEDIUM_HIGH_COLOR
    riskLevel <= 0.84f -> RISK_HIGH_COLOR
    riskLevel <= 1f -> RISK_CRITICAL_COLOR
    else -> Color.Gray // Invalid risk level, handle accordingly
}

fun getExpensesBackground(money: Double): Color = when {
    money <= 2500.0 -> RISK_LOW_COLOR
    money <= 3000.0 -> RISK_MEDIUM_LOW_COLOR
    money <= 3500.0 -> RISK_MEDIUM_COLOR
    money <= 4000.0 -> RISK_MEDIUM_HIGH_COLOR
    money <= 4500.0 -> RISK_HIGH_COLOR
    else -> RISK_CRITICAL_COLOR
}

fun getCashFlowBackground(money: Double): Color = when {
    money >= 3000.0 -> CASH_FLOW_BACKGROUND_VERY_HIGH
    money >= 2500.0 -> CASH_FLOW_BACKGROUND_HIGH
    money >= 2000.0 -> CASH_FLOW_BACKGROUND_MEDIUM
    money >= 1500.0 -> CASH_FLOW_BACKGROUND_LOW_MEDIUM
    money >= 1000.0 -> CASH_FLOW_BACKGROUND_LOW
    else -> CASH_FLOW_BACKGROUND_CRITICAL
}

fun getCashFlowEmoji(percent: Float): String = when {
    percent >= 40 -> "☀️"   // eccellente
    percent >= 25 -> "🌤️"  // buono
    percent >= 10 -> "🌧️"   // negativo
    else -> "🌪️"           // molto negativo
}

/** Get emoji for the new cash flow quality tier system
 * Used for displaying quality status in cash flow metrics
 */
fun getCashFlowQualityEmoji(percent: Float): String = when {
    percent > CASH_FLOW_EXCELLENT_THRESHOLD -> "🔵"
    percent in CASH_FLOW_SOLID_MIN..CASH_FLOW_SOLID_MAX -> "🟢"
    percent in CASH_FLOW_GROWING_MIN..CASH_FLOW_GROWING_MAX -> "🟡"
    else -> "🔴"
}

/** Get label for the new cash flow quality tier system
 * Used for displaying quality status text
 */
fun getCashFlowQualityLabel(percent: Float): String = when {
    percent > CASH_FLOW_EXCELLENT_THRESHOLD -> "Excellent"
    percent in CASH_FLOW_SOLID_MIN..CASH_FLOW_SOLID_MAX -> "Solid"
    percent in CASH_FLOW_GROWING_MIN..CASH_FLOW_GROWING_MAX -> "Growing"
    else -> "In Deficit"
}

/** 4-tier color palette matching the 4 weather emojis. */
fun getWeatherColor(percent: Float): Color = when {
    percent >= 40 -> WEATHER_EXCELLENT_COLOR // sun · green
    percent >= 25 -> WEATHER_GOOD_COLOR // sun+cloud · amber
    percent >= 10 -> WEATHER_BAD_COLOR // rain · orange
    else -> WEATHER_CRITICAL_COLOR          // storm · red
}

/** Gradient pair for the hero card header, matching the 4 weather tiers. */
fun getWeatherGradient(percent: Float): Pair<Color, Color> = when {
    percent >= 40 -> Pair(WEATHER_EXCELLENT_GRADIENT_START, WEATHER_EXCELLENT_GRADIENT_END) // ☀️ warm gold – allegro tenue
    percent >= 25 -> Pair(WEATHER_GOOD_GRADIENT_START, WEATHER_GOOD_GRADIENT_END) // 🌤️ sky blue – medio
    percent >= 10 -> Pair(WEATHER_BAD_GRADIENT_START, WEATHER_BAD_GRADIENT_END) // 🌧️ steel grey – un po' peggiore
    else          -> Pair(WEATHER_CRITICAL_GRADIENT_START, WEATHER_CRITICAL_GRADIENT_END) // 🌪️ near-black – tetro
}

fun fromEmojiToColor(emoji: String): Color = when (emoji) {
    "☀️"  -> WEATHER_EXCELLENT_COLOR
    "🌤️" -> Color(0xFFFFEB3B)
    "🌧️" -> WEATHER_BAD_COLOR
    else  -> Color(0xFF673AB7)
}

/** Map cash flow quality emoji to color for pie chart
 * Used for the new cash flow tier system
 */
fun fromCashFlowEmojiToColor(emoji: String): Color = when (emoji) {
    "🔵" -> CASH_FLOW_EXCELLENT_COLOR_PRIMARY  // Excellent (> 30%)
    "🟢" -> CASH_FLOW_SOLID_COLOR_PRIMARY  // Solid (15-30%)
    "🟡" -> CASH_FLOW_GROWING_COLOR_PRIMARY  // Growing (0-15%) - dark yellow
    "🔴" -> CASH_FLOW_DEFICIT_COLOR_PRIMARY  // In Deficit (< 0%)
    else -> Color(0xFF673AB7)   // Default fallback
}

/** Gradient pair for non-hero cards using the new cash flow tier system:
 * < 0%: In Deficit (rosso)
 * 0–15%: Growing (giallo scuro)
 * 15–30%: Solid (verde)
 * > 30%: Excellent (blue)
 */
fun getCashFlowGradient(percent: Float): Pair<Color, Color> = when {
    percent > CASH_FLOW_EXCELLENT_THRESHOLD -> Pair(CASH_FLOW_EXCELLENT_COLOR_LIGHT, CASH_FLOW_EXCELLENT_COLOR_PRIMARY) // blue – excellent
    percent in CASH_FLOW_SOLID_MIN..CASH_FLOW_SOLID_MAX -> Pair(CASH_FLOW_SOLID_COLOR_LIGHT, CASH_FLOW_SOLID_COLOR_PRIMARY) // green – solid
    percent in CASH_FLOW_GROWING_MIN..CASH_FLOW_GROWING_MAX -> Pair(CASH_FLOW_GROWING_COLOR_LIGHT, CASH_FLOW_GROWING_COLOR_PRIMARY) // dark yellow – growing
    else -> Pair(CASH_FLOW_DEFICIT_COLOR_LIGHT, CASH_FLOW_DEFICIT_COLOR_PRIMARY)              // red – deficit
}

/** Get quality color for cash flow percentage
 * Used for net value color in cards and charts
 */
fun getCashFlowQualityColor(percent: Float): Color = when {
    percent > CASH_FLOW_EXCELLENT_THRESHOLD -> CASH_FLOW_EXCELLENT_COLOR_PRIMARY
    percent in CASH_FLOW_SOLID_MIN..CASH_FLOW_SOLID_MAX -> CASH_FLOW_SOLID_COLOR_PRIMARY
    percent in CASH_FLOW_GROWING_MIN..CASH_FLOW_GROWING_MAX -> CASH_FLOW_GROWING_COLOR_PRIMARY
    else -> CASH_FLOW_DEFICIT_COLOR_PRIMARY
}

/** Extension functions for MonthWithdrawModel list operations */

/** Format Float as currency with 2 decimals (e.g. "123.45")
 * Uses default locale
 */
fun Float.toCurrency(): String = String.format(java.util.Locale.getDefault(), "%.2f", this)

/** Format Double as currency with 2 decimals (e.g. "123.45")
 * Uses default locale
 */
fun Double.toCurrency(): String = String.format(java.util.Locale.getDefault(), "%.2f", this)

/** Format Double as currency with no decimals (e.g. "123")
 * Uses default locale
 */
fun Double.toCurrencyNoDecimals(): String = String.format(java.util.Locale.getDefault(), "%.0f", this)

/** Format Float as currency with no decimals (e.g. "123")
 * Uses default locale
 */
fun Float.toCurrencyNoDecimals(): String = this.toDouble().toCurrencyNoDecimals()

/** Format Double as signed currency with 2 decimals (e.g. "+123.45" or "-123.45")
 * Uses default locale
 */
fun Double.toSignedFormat(): String = String.format("%+.2f", this)

/** Format Float as 2 decimal places (e.g. "123.45")
 * Generic format function
 */
fun Float.toFormat(): String = String.format("%.2f", args = arrayOf(this))

/** Format Double as 2 decimal places (e.g. "123.45")
 * Generic format function
 */
fun Double.toFormat(): String = this.toFloat().toFormat()

/** Get color for positive/negative values
 * Positive values get solid green, negative values get error color
 */
fun getPositiveNegativeColor(value: Double, positiveColor: Color = CASH_FLOW_SOLID_COLOR_PRIMARY): Color =
    if (value >= 0) positiveColor else Color.Red

/** Count months in Excellent tier (> 30%) */
fun List<MonthWithdrawModel>.countExcellent(): Int =
   count { it.getPercentageCashFlow() > CASH_FLOW_EXCELLENT_THRESHOLD }

/** Count months in Solid tier (15-30%) */
fun List<MonthWithdrawModel>.countSolid(): Int =
   count { it.getPercentageCashFlow() in CASH_FLOW_SOLID_MIN..CASH_FLOW_SOLID_MAX }

/** Count months in Growing tier (0-15%) */
fun List<MonthWithdrawModel>.countGrowing(): Int =
   count { it.getPercentageCashFlow() in CASH_FLOW_GROWING_MIN..CASH_FLOW_GROWING_MAX }

/** Count months in Deficit tier (< 0%) */
fun List<MonthWithdrawModel>.countDeficit(): Int =
   count { it.getPercentageCashFlow() < CASH_FLOW_GROWING_MIN }

/** Calculate average cash flow percentage */
fun List<MonthWithdrawModel>.averageCashFlow(): Float =
   if (isNotEmpty()) map { it.getPercentageCashFlow() }.average().toFloat() else 0f

/** Get tier counts as a data class */
data class CashFlowTierCounts(
   val excellent: Int,
   val solid: Int,
   val growing: Int,
   val deficit: Int
) {
   val total: Int get() = excellent + solid + growing + deficit
}

/** Get counts for all cash flow tiers */
fun List<MonthWithdrawModel>.getCashFlowTierCounts(): CashFlowTierCounts =
   CashFlowTierCounts(
       excellent = countExcellent(),
       solid = countSolid(),
       growing = countGrowing(),
       deficit = countDeficit()
   )

