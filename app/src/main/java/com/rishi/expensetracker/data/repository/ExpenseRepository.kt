package com.rishi.expensetracker.data.repository

import androidx.room.withTransaction
import com.rishi.expensetracker.data.db.CategoryDao
import com.rishi.expensetracker.data.db.CategoryEntity
import com.rishi.expensetracker.data.db.DefaultCategories
import com.rishi.expensetracker.data.db.ExpenseDao
import com.rishi.expensetracker.data.db.ExpenseDatabase
import com.rishi.expensetracker.data.db.ExpenseEntity
import com.rishi.expensetracker.data.db.ExpenseWithCategoryRow
import com.rishi.expensetracker.data.preferences.SettingsDataStore
import com.rishi.expensetracker.data.preferences.ThemeMode
import com.rishi.expensetracker.data.preferences.UserSettings
import com.rishi.expensetracker.domain.model.Category
import com.rishi.expensetracker.domain.model.CategorySpending
import com.rishi.expensetracker.domain.model.DailySpending
import com.rishi.expensetracker.domain.model.ExpenseItem
import com.rishi.expensetracker.util.BudgetCalculator
import com.rishi.expensetracker.util.BudgetNotificationHelper
import com.rishi.expensetracker.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth

class ExpenseRepository(
    private val database: ExpenseDatabase,
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao,
    private val settingsDataStore: SettingsDataStore,
    private val notificationHelper: BudgetNotificationHelper
) {

    val userSettings: Flow<UserSettings> = settingsDataStore.settingsFlow

    val categories: Flow<List<Category>> = categoryDao.getAllCategories().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun ensureDefaultCategoriesSeeded() {
        if (categoryDao.countCategories() == 0) {
            categoryDao.insertAll(DefaultCategories.items)
        }
    }

    fun observeExpenses(
        query: String = "",
        categoryId: Long? = null,
        startEpochDay: Long? = null,
        endEpochDay: Long? = null
    ): Flow<List<ExpenseItem>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty() && categoryId == null && startEpochDay == null && endEpochDay == null) {
            expenseDao.getAllExpensesWithCategory()
        } else {
            expenseDao.searchExpenses(
                query = trimmed,
                categoryId = categoryId,
                startEpochDay = startEpochDay,
                endEpochDay = endEpochDay
            )
        }.map { rows -> rows.map { it.toDomain() } }
    }

    fun observeMonthlyTotalSpent(yearMonth: YearMonth): Flow<Long> {
        val (start, end) = DateUtils.monthRangeEpochDays(yearMonth)
        return expenseDao.getTotalSpentForRange(start, end)
    }

    fun observeCategoryTotalsForMonth(yearMonth: YearMonth): Flow<List<CategorySpending>> {
        val (start, end) = DateUtils.monthRangeEpochDays(yearMonth)
        return expenseDao.getTotalsPerCategoryForMonth(start, end).map { rows ->
            val monthTotal = rows.sumOf { it.totalPaise }.coerceAtLeast(1L)
            rows.map { row ->
                CategorySpending(
                    categoryId = row.categoryId,
                    categoryName = row.categoryName,
                    iconName = row.categoryIconName,
                    colorHex = row.categoryColorHex,
                    totalPaise = row.totalPaise,
                    expenseCount = row.expenseCount,
                    percentage = (row.totalPaise.toFloat() / monthTotal.toFloat()) * 100f
                )
            }
        }
    }

    fun observeDailyTotalsForMonth(yearMonth: YearMonth): Flow<List<DailySpending>> {
        val (start, end) = DateUtils.monthRangeEpochDays(yearMonth)
        val daysInMonth = yearMonth.lengthOfMonth()
        return expenseDao.getTotalsPerDayForMonth(start, end).map { rows ->
            val byEpochDay = rows.associate { it.dateEpochDay to it.totalPaise }
            (1..daysInMonth).map { dayOfMonth ->
                val epochDay = yearMonth.atDay(dayOfMonth).toEpochDay()
                DailySpending(
                    dayOfMonth = dayOfMonth,
                    dateEpochDay = epochDay,
                    totalPaise = byEpochDay[epochDay] ?: 0L
                )
            }
        }
    }

    suspend fun getExpenseById(id: Long): ExpenseEntity? = expenseDao.getExpenseById(id)

    suspend fun getAllExpensesSnapshot(): List<ExpenseItem> =
        expenseDao.getAllExpensesSnapshot().map { it.toDomain() }

    suspend fun saveExpense(
        id: Long? = null,
        amountPaise: Long,
        categoryId: Long,
        dateEpochDay: Long,
        note: String,
        createdAt: Long = System.currentTimeMillis()
    ): Long {
        val entity = ExpenseEntity(
            id = id ?: 0L,
            amountPaise = amountPaise,
            categoryId = categoryId,
            dateEpochDay = dateEpochDay,
            note = note.trim(),
            createdAt = createdAt
        )
        val savedId = if (id == null || id == 0L) {
            expenseDao.insertExpense(entity)
        } else {
            expenseDao.updateExpense(entity)
            id
        }
        checkAndNotifyBudgetThreshold(dateEpochDay)
        return savedId
    }

    suspend fun restoreExpense(item: ExpenseItem) {
        expenseDao.insertExpense(
            ExpenseEntity(
                id = item.id,
                amountPaise = item.amountPaise,
                categoryId = item.categoryId,
                dateEpochDay = item.dateEpochDay,
                note = item.note,
                createdAt = item.createdAt
            )
        )
    }

    suspend fun deleteExpenseById(id: Long) {
        expenseDao.deleteExpenseById(id)
    }

    suspend fun addCustomCategory(name: String, iconName: String, colorHex: String): Long {
        return categoryDao.insertCategory(
            CategoryEntity(
                name = name.trim(),
                iconName = iconName,
                colorHex = colorHex,
                isDefault = false
            )
        )
    }

    suspend fun deleteCustomCategory(categoryId: Long) {
        database.withTransaction {
            val fallbackId = categoryDao.getFallbackOtherCategoryId()
            if (fallbackId != null && fallbackId != categoryId) {
                expenseDao.reassignCategory(categoryId, fallbackId)
            }
            categoryDao.deleteCustomCategoryById(categoryId)
        }
    }

    suspend fun deleteAllData() {
        database.withTransaction {
            expenseDao.deleteAllExpenses()
            categoryDao.deleteAllCustomCategories()
            if (categoryDao.countCategories() == 0) {
                categoryDao.insertAll(DefaultCategories.items)
            }
        }
        settingsDataStore.clearBudgetNotificationFlag()
    }

    suspend fun updateMonthlyBudget(budgetPaise: Long) {
        settingsDataStore.setMonthlyBudgetPaise(budgetPaise)
        // Reset notification flag when budget changes so a newly tightened budget can alert accurately
        settingsDataStore.clearBudgetNotificationFlag()
    }

    suspend fun updateCurrencySymbol(symbol: String) {
        settingsDataStore.setCurrencySymbol(symbol)
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        settingsDataStore.setThemeMode(mode)
    }

    suspend fun updateUseDynamicColor(enabled: Boolean) {
        settingsDataStore.setUseDynamicColor(enabled)
    }

    private suspend fun checkAndNotifyBudgetThreshold(savedDateEpochDay: Long) {
        val currentMonth = DateUtils.currentYearMonth()
        val savedDate = LocalDate.ofEpochDay(savedDateEpochDay)
        if (YearMonth.from(savedDate) != currentMonth) return

        val settings = settingsDataStore.getCurrentSettings()
        if (settings.monthlyBudgetPaise <= 0L) return

        val (start, end) = DateUtils.monthRangeEpochDays(currentMonth)
        val totalSpent = expenseDao.getTotalSpentForRangeOnce(start, end)
        val monthKey = DateUtils.monthKey(currentMonth)

        val shouldNotify = BudgetCalculator.shouldTriggerExceededNotification(
            spentPaise = totalSpent,
            budgetPaise = settings.monthlyBudgetPaise,
            currentMonthKey = monthKey,
            lastNotifiedMonthKey = settings.budgetNotifiedMonth
        )
        if (shouldNotify) {
            val sent = notificationHelper.showBudgetCrossedNotification(
                spentPaise = totalSpent,
                budgetPaise = settings.monthlyBudgetPaise,
                currencySymbol = settings.currencySymbol
            )
            if (sent) {
                settingsDataStore.markBudgetNotifiedForMonth(monthKey)
            }
        }
    }

    private fun CategoryEntity.toDomain(): Category = Category(
        id = id,
        name = name,
        iconName = iconName,
        colorHex = colorHex,
        isDefault = isDefault
    )

    private fun ExpenseWithCategoryRow.toDomain(): ExpenseItem = ExpenseItem(
        id = id,
        amountPaise = amountPaise,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryIconName = categoryIconName,
        categoryColorHex = categoryColorHex,
        dateEpochDay = dateEpochDay,
        note = note,
        createdAt = createdAt
    )
}
