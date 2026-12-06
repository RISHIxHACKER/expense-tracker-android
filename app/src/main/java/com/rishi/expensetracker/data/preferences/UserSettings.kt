package com.rishi.expensetracker.data.preferences

import androidx.compose.runtime.Immutable

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Immutable
data class UserSettings(
    val monthlyBudgetPaise: Long = 25_000_00L, // ₹25,000.00 default
    val currencySymbol: String = "₹",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val budgetNotifiedMonth: String? = null
)
