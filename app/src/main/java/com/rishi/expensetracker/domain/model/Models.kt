package com.rishi.expensetracker.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class Category(
    val id: Long,
    val name: String,
    val iconName: String,
    val colorHex: String,
    val isDefault: Boolean
)

@Immutable
data class ExpenseItem(
    val id: Long,
    val amountPaise: Long,
    val categoryId: Long,
    val categoryName: String,
    val categoryIconName: String,
    val categoryColorHex: String,
    val dateEpochDay: Long,
    val note: String,
    val createdAt: Long
)

@Immutable
data class ExpenseDayGroup(
    val dateEpochDay: Long,
    val dayTotalPaise: Long,
    val items: List<ExpenseItem>
)

@Immutable
data class CategorySpending(
    val categoryId: Long,
    val categoryName: String,
    val iconName: String,
    val colorHex: String,
    val totalPaise: Long,
    val expenseCount: Int,
    val percentage: Float
)

@Immutable
data class DailySpending(
    val dayOfMonth: Int,
    val dateEpochDay: Long,
    val totalPaise: Long
)

enum class BudgetStatus {
    NO_BUDGET,
    SAFE,
    WARNING,
    EXCEEDED
}

@Immutable
data class BudgetSummary(
    val spentPaise: Long,
    val budgetPaise: Long,
    val remainingPaise: Long,
    val progress: Float,
    val usedPercent: Int,
    val status: BudgetStatus
)
