package com.rishi.expensetracker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Light Theme Palette
val LightPrimary = Color(0xFF4F46E5)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE0E7FF)
val LightOnPrimaryContainer = Color(0xFF1E1B4B)
val LightSecondary = Color(0xFF14B8A6)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFCCFBF1)
val LightOnSecondaryContainer = Color(0xFF134E4A)
val LightBackground = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightElevatedSurface = Color(0xFFFFFFFF)
val LightText = Color(0xFF0F172A)
val LightMutedText = Color(0xFF64748B)
val LightOutline = Color(0xFFE2E8F0)

// Dark Theme Palette (True Dark, not grey)
val DarkPrimary = Color(0xFF818CF8)
val DarkOnPrimary = Color(0xFF0B1020)
val DarkPrimaryContainer = Color(0xFF282B54)
val DarkOnPrimaryContainer = Color(0xFFE0E7FF)
val DarkSecondary = Color(0xFF2DD4BF)
val DarkOnSecondary = Color(0xFF0B1020)
val DarkSecondaryContainer = Color(0xFF133A3B)
val DarkOnSecondaryContainer = Color(0xFFCCFBF1)
val DarkBackground = Color(0xFF0B1020)
val DarkSurface = Color(0xFF151B2E)
val DarkElevatedSurface = Color(0xFF1E2640)
val DarkText = Color(0xFFE5E7EB)
val DarkMutedText = Color(0xFF94A3B8)
val DarkOutline = Color(0xFF26314F)

// Semantic Status Colors
val StatusSuccess = Color(0xFF22C55E)
val StatusWarning = Color(0xFFF59E0B)
val StatusDanger = Color(0xFFEF4444)

// Hero Card Indigo-to-Violet Gradients
val HeroGradientStartLight = Color(0xFF4F46E5)
val HeroGradientEndLight = Color(0xFF7C3AED)
val HeroGradientStartDark = Color(0xFF3730A3)
val HeroGradientEndDark = Color(0xFF6D28D9)

// Default Category Colors
val CategoryFood = Color(0xFFF97316)
val CategoryTravel = Color(0xFF3B82F6)
val CategoryBills = Color(0xFFA855F7)
val CategoryShopping = Color(0xFFEC4899)
val CategoryHealth = Color(0xFFEF4444)
val CategoryEntertainment = Color(0xFFEAB308)
val CategoryEducation = Color(0xFF14B8A6)
val CategoryOther = Color(0xFF64748B)

val CuratedCategoryHexColors: List<String> = listOf(
    "#F97316",
    "#3B82F6",
    "#A855F7",
    "#EC4899",
    "#EF4444",
    "#EAB308",
    "#14B8A6",
    "#64748B",
    "#4F46E5",
    "#10B981",
    "#06B6D4",
    "#8B5CF6"
)

@Immutable
data class ExtendedColors(
    val success: Color,
    val warning: Color,
    val danger: Color,
    val elevatedSurface: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val subtleDivider: Color
)

val LightExtendedColors = ExtendedColors(
    success = StatusSuccess,
    warning = StatusWarning,
    danger = StatusDanger,
    elevatedSurface = LightElevatedSurface,
    heroGradientStart = HeroGradientStartLight,
    heroGradientEnd = HeroGradientEndLight,
    subtleDivider = Color(0xFFE2E8F0)
)

val DarkExtendedColors = ExtendedColors(
    success = StatusSuccess,
    warning = StatusWarning,
    danger = StatusDanger,
    elevatedSurface = DarkElevatedSurface,
    heroGradientStart = HeroGradientStartDark,
    heroGradientEnd = HeroGradientEndDark,
    subtleDivider = Color(0xFF232D4B)
)

fun parseHexColor(hex: String, fallback: Color = CategoryOther): Color {
    return runCatching {
        val cleaned = hex.removePrefix("#")
        val colorInt = when (cleaned.length) {
            6 -> (0xFF000000 or cleaned.toLong(16)).toInt()
            8 -> cleaned.toLong(16).toInt()
            else -> return fallback
        }
        Color(colorInt)
    }.getOrDefault(fallback)
}
