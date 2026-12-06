package com.rishi.expensetracker.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Query(
        """
        SELECT 
            e.id, e.amountPaise, e.categoryId, e.dateEpochDay, e.note, e.createdAt,
            c.name AS categoryName,
            c.iconName AS categoryIconName,
            c.colorHex AS categoryColorHex,
            c.isDefault AS categoryIsDefault
        FROM expenses e
        INNER JOIN categories c ON e.categoryId = c.id
        ORDER BY e.dateEpochDay DESC, e.createdAt DESC, e.id DESC
        """
    )
    fun getAllExpensesWithCategory(): Flow<List<ExpenseWithCategoryRow>>

    @Query(
        """
        SELECT 
            e.id, e.amountPaise, e.categoryId, e.dateEpochDay, e.note, e.createdAt,
            c.name AS categoryName,
            c.iconName AS categoryIconName,
            c.colorHex AS categoryColorHex,
            c.isDefault AS categoryIsDefault
        FROM expenses e
        INNER JOIN categories c ON e.categoryId = c.id
        WHERE e.dateEpochDay BETWEEN :startEpochDay AND :endEpochDay
        ORDER BY e.dateEpochDay DESC, e.createdAt DESC, e.id DESC
        """
    )
    fun getExpensesByMonth(
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<List<ExpenseWithCategoryRow>>

    @Query(
        """
        SELECT 
            c.id AS categoryId,
            c.name AS categoryName,
            c.iconName AS categoryIconName,
            c.colorHex AS categoryColorHex,
            SUM(e.amountPaise) AS totalPaise,
            COUNT(e.id) AS expenseCount
        FROM expenses e
        INNER JOIN categories c ON e.categoryId = c.id
        WHERE e.dateEpochDay BETWEEN :startEpochDay AND :endEpochDay
        GROUP BY c.id
        ORDER BY totalPaise DESC
        """
    )
    fun getTotalsPerCategoryForMonth(
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<List<CategoryTotalRow>>

    @Query(
        """
        SELECT 
            e.dateEpochDay AS dateEpochDay,
            SUM(e.amountPaise) AS totalPaise
        FROM expenses e
        WHERE e.dateEpochDay BETWEEN :startEpochDay AND :endEpochDay
        GROUP BY e.dateEpochDay
        ORDER BY e.dateEpochDay ASC
        """
    )
    fun getTotalsPerDayForMonth(
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<List<DailyTotalRow>>

    @Query(
        """
        SELECT 
            e.id, e.amountPaise, e.categoryId, e.dateEpochDay, e.note, e.createdAt,
            c.name AS categoryName,
            c.iconName AS categoryIconName,
            c.colorHex AS categoryColorHex,
            c.isDefault AS categoryIsDefault
        FROM expenses e
        INNER JOIN categories c ON e.categoryId = c.id
        WHERE (
            :query = '' 
            OR LOWER(e.note) LIKE '%' || LOWER(:query) || '%' 
            OR LOWER(c.name) LIKE '%' || LOWER(:query) || '%'
        )
        AND (:categoryId IS NULL OR e.categoryId = :categoryId)
        AND (:startEpochDay IS NULL OR e.dateEpochDay >= :startEpochDay)
        AND (:endEpochDay IS NULL OR e.dateEpochDay <= :endEpochDay)
        ORDER BY e.dateEpochDay DESC, e.createdAt DESC, e.id DESC
        """
    )
    fun searchExpenses(
        query: String,
        categoryId: Long?,
        startEpochDay: Long?,
        endEpochDay: Long?
    ): Flow<List<ExpenseWithCategoryRow>>

    @Query(
        """
        SELECT COALESCE(SUM(amountPaise), 0)
        FROM expenses
        WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay
        """
    )
    fun getTotalSpentForRange(startEpochDay: Long, endEpochDay: Long): Flow<Long>

    @Query(
        """
        SELECT COALESCE(SUM(amountPaise), 0)
        FROM expenses
        WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay
        """
    )
    suspend fun getTotalSpentForRangeOnce(startEpochDay: Long, endEpochDay: Long): Long

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getExpenseById(id: Long): ExpenseEntity?

    @Query(
        """
        SELECT 
            e.id, e.amountPaise, e.categoryId, e.dateEpochDay, e.note, e.createdAt,
            c.name AS categoryName,
            c.iconName AS categoryIconName,
            c.colorHex AS categoryColorHex,
            c.isDefault AS categoryIsDefault
        FROM expenses e
        INNER JOIN categories c ON e.categoryId = c.id
        ORDER BY e.dateEpochDay DESC, e.createdAt DESC
        """
    )
    suspend fun getAllExpensesSnapshot(): List<ExpenseWithCategoryRow>

    @Query("UPDATE expenses SET categoryId = :targetCategoryId WHERE categoryId = :sourceCategoryId")
    suspend fun reassignCategory(sourceCategoryId: Long, targetCategoryId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: Long)

    @Query("DELETE FROM expenses")
    suspend fun deleteAllExpenses()
}
