package com.rishi.expensetracker.data.db

data class ExpenseWithCategoryRow(
    val id: Long,
    val amountPaise: Long,
    val categoryId: Long,
    val dateEpochDay: Long,
    val note: String,
    val createdAt: Long,
    val categoryName: String,
    val categoryIconName: String,
    val categoryColorHex: String,
    val categoryIsDefault: Boolean
)

data class CategoryTotalRow(
    val categoryId: Long,
    val categoryName: String,
    val categoryIconName: String,
    val categoryColorHex: String,
    val totalPaise: Long,
    val expenseCount: Int
)

data class DailyTotalRow(
    val dateEpochDay: Long,
    val totalPaise: Long
)
