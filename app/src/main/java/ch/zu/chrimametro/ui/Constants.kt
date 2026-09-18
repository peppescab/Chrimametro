/*
 * Copyright © 2014-2025, TWINT AG.
 * All rights reserved.
 */
package ch.zu.chrimametro.ui

import androidx.compose.ui.graphics.Color

/**
 * Centralized constants for cash flow tiers and colors
 */

// Cash Flow Percentage Thresholds
const val CASH_FLOW_EXCELLENT_THRESHOLD = 30f
const val CASH_FLOW_SOLID_MIN = 15f
const val CASH_FLOW_SOLID_MAX = 30f
const val CASH_FLOW_GROWING_MIN = 0f
const val CASH_FLOW_GROWING_MAX = 15f

// Cash Flow Color Palette - Excellent (> 30%)
val CASH_FLOW_EXCELLENT_COLOR_PRIMARY = Color(0xFF2196F3)
val CASH_FLOW_EXCELLENT_COLOR_LIGHT = Color(0xFF64B5F6)

// Cash Flow Color Palette - Solid (15-30%)
val CASH_FLOW_SOLID_COLOR_PRIMARY = Color(0xFF4CAF50)
val CASH_FLOW_SOLID_COLOR_LIGHT = Color(0x81C784)

// Cash Flow Color Palette - Growing (0-15%)
val CASH_FLOW_GROWING_COLOR_PRIMARY = Color(0xFFFFA000)
val CASH_FLOW_GROWING_COLOR_LIGHT = Color(0xFFFFB74D)

// Cash Flow Color Palette - In Deficit (< 0%)
val CASH_FLOW_DEFICIT_COLOR_PRIMARY = Color(0xFFE53935)
val CASH_FLOW_DEFICIT_COLOR_LIGHT = Color(0xFFEF5350)

// Weather Color Palette (legacy)
val WEATHER_EXCELLENT_COLOR = Color(0xFF4CAF50)      // ☀️
val WEATHER_GOOD_COLOR = Color(0xFFFFC107)           // 🌤️
val WEATHER_BAD_COLOR = Color(0xFFFF7043)            // 🌧️
val WEATHER_CRITICAL_COLOR = Color(0xFFE53935)       // 🌪️

// Weather Gradient Palette (legacy)
val WEATHER_EXCELLENT_GRADIENT_START = Color(0xFFFCD34D)
val WEATHER_EXCELLENT_GRADIENT_END = Color(0xFFF59E0B)
val WEATHER_GOOD_GRADIENT_START = Color(0xFF93C5FD)
val WEATHER_GOOD_GRADIENT_END = Color(0xFF60A5FA)
val WEATHER_BAD_GRADIENT_START = Color(0xFF64748B)
val WEATHER_BAD_GRADIENT_END = Color(0xFF475569)
val WEATHER_CRITICAL_GRADIENT_START = Color(0xFF374151)
val WEATHER_CRITICAL_GRADIENT_END = Color(0xFF111827)

// Risk Level Colors
val RISK_VERY_LOW_COLOR = Color(0xFF4FC3F7)
val RISK_LOW_COLOR = Color(0xFF4CAF50)
val RISK_MEDIUM_LOW_COLOR = Color(0xFF8BC34A)
val RISK_MEDIUM_COLOR = Color(0xFFFFEB3B)
val RISK_MEDIUM_HIGH_COLOR = Color(0xFFFFC107)
val RISK_HIGH_COLOR = Color(0xFFFF5722)
val RISK_CRITICAL_COLOR = Color(0xFFE91E63)

// Cash Flow Background Colors (for money amounts)
val CASH_FLOW_BACKGROUND_VERY_HIGH = Color(0xFF4CAF50)  // >= 3000 CHF
val CASH_FLOW_BACKGROUND_HIGH = Color(0xFF8BC34A)       // >= 2500 CHF
val CASH_FLOW_BACKGROUND_MEDIUM = Color(0xFFFFEB3B)     // >= 2000 CHF
val CASH_FLOW_BACKGROUND_LOW_MEDIUM = Color(0xFFFF9800) // >= 1500 CHF
val CASH_FLOW_BACKGROUND_LOW = Color(0xFFFF5722)        // >= 1000 CHF
val CASH_FLOW_BACKGROUND_CRITICAL = Color(0xFFE91E63)   // < 1000 CHF

// Text Color - Dark theme
val TEXT_COLOR_DARK_HERO = Color(0xFF1A1A2E)
